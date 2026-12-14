package com.example.data.repository

import android.util.Patterns
import androidx.room.withTransaction
import com.example.data.local.FixFlowDatabase
import com.example.data.local.FixFlowSeeder
import com.example.data.local.PasswordHasher
import com.example.data.local.SessionPreferences
import com.example.data.local.entity.AppNotificationEntity
import com.example.data.local.entity.PaymentMethod
import com.example.data.local.entity.PaymentStatus
import com.example.data.local.entity.RequestAction
import com.example.data.local.entity.RequestHistoryItem
import com.example.data.local.entity.RequestStatus
import com.example.data.local.entity.RequestStatusHistoryEntity
import com.example.data.local.entity.RequestSummaryItem
import com.example.data.local.entity.ServiceEntity
import com.example.data.local.entity.ServiceRequestEntity
import com.example.data.local.entity.ServiceWithProvider
import com.example.data.local.entity.UserEntity
import com.example.data.local.entity.UserRole
import com.example.util.Formatters
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import java.util.UUID

class FixFlowRepository(
    private val db: FixFlowDatabase,
    private val sessionPrefs: SessionPreferences
) {
    private val userDao = db.userDao()
    private val serviceDao = db.serviceDao()
    private val requestDao = db.serviceRequestDao()
    private val historyDao = db.requestStatusHistoryDao()
    private val notificationDao = db.notificationDao()

    suspend fun ensureSeeded() {
        db.withTransaction {
            FixFlowSeeder.seedIfEmpty(db)
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeCurrentUser(): Flow<UserEntity?> {
        return sessionPrefs.currentUserId.flatMapLatest { userId ->
            if (userId.isNullOrBlank()) flowOf(null)
            else userDao.observeById(userId)
        }
    }

    fun observeActiveCatalog(): Flow<List<ServiceWithProvider>> = serviceDao.observeActiveCatalog()

    fun observeServiceDetail(serviceId: String): Flow<ServiceWithProvider?> =
        serviceDao.observeServiceDetail(serviceId)

    fun observeProviderServices(providerId: String): Flow<List<ServiceWithProvider>> =
        serviceDao.observeProviderServices(providerId)

    fun observeRequesterRequests(requesterId: String): Flow<List<RequestSummaryItem>> =
        requestDao.observeRequesterRequests(requesterId)

    fun observeProviderRequests(providerId: String): Flow<List<RequestSummaryItem>> =
        requestDao.observeProviderRequests(providerId)

    fun observeAuthorizedRequestDetail(requestId: String, userId: String): Flow<RequestSummaryItem?> =
        requestDao.observeAuthorizedRequestDetail(requestId, userId)

    fun observeAuthorizedHistory(requestId: String, userId: String): Flow<List<RequestHistoryItem>> =
        historyDao.observeAuthorizedHistory(requestId, userId)

    fun observeUserNotifications(userId: String): Flow<List<AppNotificationEntity>> =
        notificationDao.observeUserNotifications(userId)

    suspend fun consumeUnpushedNotifications(userId: String): List<AppNotificationEntity> =
        db.withTransaction {
            val pending = notificationDao.getUnpushedNotifications(userId)
            if (pending.isNotEmpty()) {
                notificationDao.markPushed(pending.map { it.id })
            }
            pending
        }

    suspend fun markNotificationRead(userId: String, notificationId: String) {
        notificationDao.markRead(notificationId, userId)
    }

    suspend fun markAllNotificationsRead(userId: String) {
        notificationDao.markAllRead(userId)
    }

    suspend fun login(emailInput: String, password: String): Result<UserEntity> = runCatching {
        ensureSeeded()
        val normalizedEmail = emailInput.trim().lowercase()
        require(normalizedEmail.isNotBlank()) { "Ingresa tu correo electrónico." }
        require(password.isNotBlank()) { "Ingresa tu contraseña." }

        val user = userDao.findByEmail(normalizedEmail)
            ?: throw IllegalArgumentException("Credenciales incorrectas. Verifica tu correo y contraseña.")

        if (!PasswordHasher.verify(password, user.passwordHash)) {
            throw IllegalArgumentException("Credenciales incorrectas. Verifica tu correo y contraseña.")
        }

        sessionPrefs.setCurrentUserId(user.id)
        user
    }

    suspend fun register(
        fullNameInput: String,
        emailInput: String,
        password: String,
        role: UserRole
    ): Result<UserEntity> = runCatching {
        ensureSeeded()
        val fullName = fullNameInput.trim()
        val email = emailInput.trim().lowercase()

        require(fullName.isNotBlank()) { "El nombre completo es obligatorio." }
        require(fullName.length <= 120) { "El nombre completo no puede superar 120 caracteres." }
        require(email.isNotBlank() && email.length <= 254 && Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            "Ingresa un correo electrónico válido."
        }
        require(password.length >= 6) { "La contraseña debe tener al menos 6 caracteres." }

        val existing = userDao.findByEmail(email)
        if (existing != null) {
            throw IllegalStateException("Ya existe una cuenta registrada con este correo electrónico.")
        }

        val user = UserEntity(
            id = UUID.randomUUID().toString(),
            fullName = fullName,
            email = email,
            passwordHash = PasswordHasher.hash(password),
            role = role.dbValue,
            createdAt = Formatters.nowIsoUtc()
        )
        userDao.insert(user)
        sessionPrefs.setCurrentUserId(user.id)
        user
    }

    suspend fun logout() {
        sessionPrefs.clearSession()
    }

    suspend fun saveProviderService(
        providerId: String,
        editingServiceId: String?,
        titleInput: String,
        descriptionInput: String,
        category: String,
        referencePrice: Double,
        isActive: Boolean,
        discountPercent: Int = 0,
        promoTitleInput: String? = null,
        promoValidUntilInput: String? = null
    ): Result<Unit> = runCatching {
        val provider = userDao.findById(providerId)
            ?: throw IllegalStateException("Sesión no válida.")
        require(provider.role == UserRole.SERVICE_PROVIDER.dbValue) {
            "Solo las cuentas de tipo Prestador pueden gestionar servicios."
        }

        val title = titleInput.trim()
        val description = descriptionInput.trim()
        require(title.isNotBlank() && title.length <= 120) {
            "El título debe tener entre 1 y 120 caracteres."
        }
        require(description.isNotBlank()) { "La descripción es obligatoria." }
        require(referencePrice >= 0.0) { "La tarifa referencial no puede ser negativa." }
        require(discountPercent in 0..90) { "El descuento debe estar entre 0% y 90%." }

        val cleanPromoTitle = if (discountPercent > 0) {
            promoTitleInput?.trim()?.takeIf { it.isNotEmpty() } ?: "Oferta especial"
        } else null
        val cleanValidUntil = if (discountPercent > 0) {
            promoValidUntilInput?.trim()?.takeIf { it.isNotEmpty() }
        } else null

        val now = Formatters.nowIsoUtc()
        val activeInt = if (isActive) 1 else 0

        db.withTransaction {
            val serviceId = editingServiceId ?: UUID.randomUUID().toString()
            if (editingServiceId == null) {
                serviceDao.insert(
                    ServiceEntity(
                        id = serviceId,
                        providerId = providerId,
                        title = title,
                        description = description,
                        category = category,
                        referencePrice = referencePrice,
                        discountPercent = discountPercent,
                        promoTitle = cleanPromoTitle,
                        promoValidUntil = cleanValidUntil,
                        isActive = activeInt,
                        createdAt = now,
                        updatedAt = now
                    )
                )
            } else {
                val updated = serviceDao.updateOwnedService(
                    serviceId = editingServiceId,
                    providerId = providerId,
                    title = title,
                    description = description,
                    category = category,
                    referencePrice = referencePrice,
                    discountPercent = discountPercent,
                    promoTitle = cleanPromoTitle,
                    promoValidUntil = cleanValidUntil,
                    isActive = activeInt,
                    updatedAt = now
                )
                if (updated == 0) {
                    throw IllegalStateException("No tienes permiso para editar este servicio.")
                }
            }

            if (discountPercent > 0 && isActive) {
                notifyRequestersOfOffer(
                    providerName = provider.fullName,
                    serviceId = serviceId,
                    serviceTitle = title,
                    discountPercent = discountPercent,
                    promoTitle = cleanPromoTitle,
                    now = now
                )
            }
        }
    }

    suspend fun setServiceOffer(
        providerId: String,
        serviceId: String,
        discountPercent: Int,
        promoTitleInput: String?,
        promoValidUntilInput: String?
    ): Result<Unit> = runCatching {
        require(discountPercent in 0..90) { "El porcentaje de descuento debe estar entre 0% y 90%." }
        db.withTransaction {
            val provider = userDao.findById(providerId)
                ?: throw IllegalStateException("Sesión no válida.")
            require(provider.role == UserRole.SERVICE_PROVIDER.dbValue) {
                "Solo los prestadores pueden configurar ofertas."
            }
            val service = serviceDao.findById(serviceId)
                ?: throw IllegalStateException("Servicio no encontrado.")
            if (service.providerId != providerId) {
                throw IllegalAccessException("No tienes permisos sobre este servicio.")
            }

            val cleanPromoTitle = if (discountPercent > 0) {
                promoTitleInput?.trim()?.takeIf { it.isNotEmpty() } ?: "Oferta por tiempo limitado"
            } else null
            val cleanValidUntil = if (discountPercent > 0) {
                promoValidUntilInput?.trim()?.takeIf { it.isNotEmpty() }
            } else null

            val now = Formatters.nowIsoUtc()
            serviceDao.updateServiceOffer(
                serviceId = serviceId,
                providerId = providerId,
                discountPercent = discountPercent,
                promoTitle = cleanPromoTitle,
                promoValidUntil = cleanValidUntil,
                updatedAt = now
            )

            if (discountPercent > 0 && service.isActive == 1) {
                notifyRequestersOfOffer(
                    providerName = provider.fullName,
                    serviceId = service.id,
                    serviceTitle = service.title,
                    discountPercent = discountPercent,
                    promoTitle = cleanPromoTitle,
                    now = now
                )
            }
        }
    }

    private suspend fun notifyRequestersOfOffer(
        providerName: String,
        serviceId: String,
        serviceTitle: String,
        discountPercent: Int,
        promoTitle: String?,
        now: String
    ) {
        val requesterIds = userDao.findIdsByRole(UserRole.REQUESTER.dbValue)
        if (requesterIds.isEmpty()) return
        val label = promoTitle?.let { " ($it)" }.orEmpty()
        val list = requesterIds.map { reqId ->
            AppNotificationEntity(
                id = UUID.randomUUID().toString(),
                userId = reqId,
                title = "¡$discountPercent% OFF en $serviceTitle!",
                body = "$providerName publicó una nueva oferta$label. Aprovecha la tarifa promocional.",
                type = "PROMO",
                relatedServiceId = serviceId,
                isRead = 0,
                isPushed = 0,
                createdAt = now
            )
        }
        notificationDao.insertAll(list)
    }

    suspend fun setServiceActive(
        providerId: String,
        serviceId: String,
        isActive: Boolean
    ): Result<Unit> = runCatching {
        val provider = userDao.findById(providerId)
            ?: throw IllegalStateException("Sesión no válida.")
        require(provider.role == UserRole.SERVICE_PROVIDER.dbValue) {
            "Acción permitida solo para prestadores."
        }
        val updated = serviceDao.updateServiceStatus(
            serviceId = serviceId,
            providerId = providerId,
            isActive = if (isActive) 1 else 0,
            updatedAt = Formatters.nowIsoUtc()
        )
        if (updated == 0) {
            throw IllegalStateException("Servicio no encontrado o sin permisos.")
        }
    }

    suspend fun createServiceRequest(
        requesterId: String,
        serviceId: String,
        descriptionInput: String,
        preferredScheduleInput: String,
        locationInput: String
    ): Result<String> = runCatching {
        val requester = userDao.findById(requesterId)
            ?: throw IllegalStateException("Sesión no válida.")
        require(requester.role == UserRole.REQUESTER.dbValue) {
            "Solo los solicitantes pueden crear solicitudes de servicio."
        }

        val description = descriptionInput.trim()
        require(description.length >= 15) {
            "Describe lo que necesitas con al menos 15 caracteres."
        }

        val schedule = preferredScheduleInput.trim().ifBlank { null }
        val location = locationInput.trim().ifBlank { null }

        db.withTransaction {
            val service = serviceDao.findById(serviceId)
                ?: throw IllegalStateException("El servicio seleccionado no existe.")

            if (service.isActive != 1) {
                throw IllegalStateException("Este servicio fue pausado por el prestador y no admite nuevas solicitudes.")
            }

            val nextNumber = 101 + requestDao.countAll()
            val folio = "#FX-$nextNumber"
            val requestId = UUID.randomUUID().toString()
            val now = Formatters.nowIsoUtc()

            val hasPromo = service.discountPercent in 1..90
            val initialAmount = if (hasPromo) {
                service.referencePrice * (1.0 - service.discountPercent / 100.0)
            } else {
                service.referencePrice
            }
            val initialAmountNote = if (hasPromo) {
                val promoDesc = service.promoTitle?.let { " ($it)" }.orEmpty()
                "Aplica promoción ${service.discountPercent}% OFF$promoDesc"
            } else null

            requestDao.insert(
                ServiceRequestEntity(
                    id = requestId,
                    folio = folio,
                    serviceId = serviceId,
                    requesterId = requesterId,
                    description = description,
                    preferredSchedule = schedule,
                    location = location,
                    status = RequestStatus.PENDING.dbValue,
                    finalAmount = initialAmount,
                    amountNote = initialAmountNote,
                    paymentStatus = PaymentStatus.UNPAID.dbValue,
                    createdAt = now,
                    updatedAt = now
                )
            )
            historyDao.insert(
                RequestStatusHistoryEntity(
                    id = UUID.randomUUID().toString(),
                    requestId = requestId,
                    eventNumber = 1,
                    previousStatus = null,
                    newStatus = RequestStatus.PENDING.dbValue,
                    changedByUserId = requesterId,
                    changedAt = now,
                    note = "Solicitud creada por el solicitante y enviada al prestador."
                )
            )

            // Queue notification for the Provider AND confirmation notification for Requester
            notificationDao.insertAll(
                listOf(
                    AppNotificationEntity(
                        id = UUID.randomUUID().toString(),
                        userId = service.providerId,
                        title = "Nueva solicitud $folio",
                        body = "${requester.fullName} solicitó ${service.title}. Toca para revisar y responder.",
                        type = "REQUEST",
                        relatedRequestId = requestId,
                        isRead = 0,
                        isPushed = 0,
                        createdAt = now
                    ),
                    AppNotificationEntity(
                        id = UUID.randomUUID().toString(),
                        userId = requesterId,
                        title = "Solicitud $folio enviada",
                        body = "Tu solicitud de ${service.title} está Pendiente de respuesta del técnico.",
                        type = "REQUEST",
                        relatedRequestId = requestId,
                        isRead = 0,
                        isPushed = 0,
                        createdAt = now
                    )
                )
            )

            requestId
        }
    }

    suspend fun transitionRequest(
        actorUserId: String,
        requestId: String,
        action: RequestAction,
        customNote: String? = null
    ): Result<Unit> = runCatching {
        db.withTransaction {
            val actor = userDao.findById(actorUserId)
                ?: throw IllegalStateException("Sesión no válida.")
            val request = requestDao.findById(requestId)
                ?: throw IllegalStateException("Solicitud no encontrada.")
            val service = serviceDao.findById(request.serviceId)
                ?: throw IllegalStateException("Servicio asociado no encontrado.")

            val currentStatus = RequestStatus.fromDb(request.status)
            val actorRole = UserRole.fromDb(actor.role)

            val (nextStatus, defaultNote) = when (action) {
                RequestAction.CANCEL -> {
                    if (actorRole != UserRole.REQUESTER || request.requesterId != actorUserId) {
                        throw IllegalAccessException("Solo el solicitante dueño puede cancelar esta solicitud.")
                    }
                    if (currentStatus != RequestStatus.PENDING) {
                        throw IllegalStateException("Solo puedes cancelar una solicitud mientras esté Pendiente.")
                    }
                    RequestStatus.CANCELLED to "Solicitud cancelada por el solicitante."
                }
                RequestAction.ACCEPT -> {
                    if (actorRole != UserRole.SERVICE_PROVIDER || service.providerId != actorUserId) {
                        throw IllegalAccessException("Solo el prestador del servicio puede aceptar la solicitud.")
                    }
                    if (currentStatus != RequestStatus.PENDING) {
                        throw IllegalStateException("Solo se pueden aceptar solicitudes en estado Pendiente.")
                    }
                    RequestStatus.ACCEPTED to "Solicitud aceptada por el prestador."
                }
                RequestAction.REJECT -> {
                    if (actorRole != UserRole.SERVICE_PROVIDER || service.providerId != actorUserId) {
                        throw IllegalAccessException("Solo el prestador del servicio puede rechazar la solicitud.")
                    }
                    if (currentStatus != RequestStatus.PENDING) {
                        throw IllegalStateException("Solo se pueden rechazar solicitudes en estado Pendiente.")
                    }
                    RequestStatus.REJECTED to "Solicitud rechazada por el prestador."
                }
                RequestAction.START -> {
                    if (actorRole != UserRole.SERVICE_PROVIDER || service.providerId != actorUserId) {
                        throw IllegalAccessException("Solo el prestador puede iniciar el trabajo.")
                    }
                    if (currentStatus != RequestStatus.ACCEPTED) {
                        throw IllegalStateException("Solo se puede iniciar una solicitud Aceptada.")
                    }
                    RequestStatus.IN_PROGRESS to "Trabajo técnico iniciado."
                }
                RequestAction.COMPLETE -> {
                    if (actorRole != UserRole.SERVICE_PROVIDER || service.providerId != actorUserId) {
                        throw IllegalAccessException("Solo el prestador puede completar el trabajo.")
                    }
                    if (currentStatus != RequestStatus.IN_PROGRESS) {
                        throw IllegalStateException("Solo se puede completar una solicitud En progreso.")
                    }
                    RequestStatus.COMPLETED to "Servicio completado satisfactoriamente."
                }
            }

            val now = Formatters.nowIsoUtc()
            requestDao.updateStatus(
                requestId = requestId,
                newStatus = nextStatus.dbValue,
                updatedAt = now
            )

            val nextEvent = historyDao.maxEventNumber(requestId) + 1
            historyDao.insert(
                RequestStatusHistoryEntity(
                    id = UUID.randomUUID().toString(),
                    requestId = requestId,
                    eventNumber = nextEvent,
                    previousStatus = currentStatus.dbValue,
                    newStatus = nextStatus.dbValue,
                    changedByUserId = actorUserId,
                    changedAt = now,
                    note = customNote?.trim()?.takeIf { it.isNotEmpty() } ?: defaultNote
                )
            )

            val targetUserId = if (actorUserId == request.requesterId) service.providerId else request.requesterId
            val notifTitle = when (nextStatus) {
                RequestStatus.ACCEPTED -> "Solicitud aceptada (${request.folio})"
                RequestStatus.REJECTED -> "Solicitud rechazada (${request.folio})"
                RequestStatus.IN_PROGRESS -> "Trabajo iniciado (${request.folio})"
                RequestStatus.COMPLETED -> "Servicio completado (${request.folio})"
                RequestStatus.CANCELLED -> "Solicitud cancelada (${request.folio})"
                RequestStatus.PENDING -> "Actualización (${request.folio})"
            }
            val notifBody = when (nextStatus) {
                RequestStatus.COMPLETED -> "${actor.fullName} completó ${service.title}. Ya puedes elegir tu método de pago."
                RequestStatus.CANCELLED -> "${actor.fullName} canceló la solicitud de ${service.title}."
                else -> "${actor.fullName} actualizó ${service.title} a ${nextStatus.displayLabel}."
            }
            notificationDao.insertAll(
                listOf(
                    AppNotificationEntity(
                        id = UUID.randomUUID().toString(),
                        userId = targetUserId,
                        title = notifTitle,
                        body = notifBody,
                        type = if (nextStatus == RequestStatus.COMPLETED) "PAYMENT" else "REQUEST",
                        relatedRequestId = requestId,
                        isRead = 0,
                        isPushed = 0,
                        createdAt = now
                    ),
                    AppNotificationEntity(
                        id = UUID.randomUUID().toString(),
                        userId = actorUserId,
                        title = notifTitle,
                        body = "Estado actualizado a ${nextStatus.displayLabel} en ${service.title}.",
                        type = "REQUEST",
                        relatedRequestId = requestId,
                        isRead = 1,
                        isPushed = 0,
                        createdAt = now
                    )
                )
            )
        }
    }

    suspend fun updateRequestAmount(
        providerId: String,
        requestId: String,
        newAmount: Double,
        amountNoteInput: String?
    ): Result<Unit> = runCatching {
        require(newAmount > 0.0) { "El monto debe ser mayor a RD$ 0." }
        db.withTransaction {
            val provider = userDao.findById(providerId)
                ?: throw IllegalStateException("Sesión no válida.")
            if (UserRole.fromDb(provider.role) != UserRole.SERVICE_PROVIDER) {
                throw IllegalAccessException("Solo el prestador puede modificar el monto del servicio.")
            }
            val request = requestDao.findById(requestId)
                ?: throw IllegalStateException("Solicitud no encontrada.")
            val service = serviceDao.findById(request.serviceId)
                ?: throw IllegalStateException("Servicio asociado no encontrado.")
            if (service.providerId != providerId) {
                throw IllegalAccessException("No tienes permisos sobre esta solicitud.")
            }
            val currentStatus = RequestStatus.fromDb(request.status)
            if (currentStatus != RequestStatus.IN_PROGRESS && currentStatus != RequestStatus.COMPLETED) {
                throw IllegalStateException("Solo puedes ajustar el monto cuando el trabajo está En progreso o Completado.")
            }
            if (PaymentStatus.fromDb(request.paymentStatus) == PaymentStatus.CONFIRMED) {
                throw IllegalStateException("El pago ya fue confirmado y el monto no puede modificarse.")
            }

            val now = Formatters.nowIsoUtc()
            val cleanNote = amountNoteInput?.trim()?.takeIf { it.isNotEmpty() }
            requestDao.updateFinalAmount(
                requestId = requestId,
                finalAmount = newAmount,
                amountNote = cleanNote,
                updatedAt = now
            )

            val nextEvent = historyDao.maxEventNumber(requestId) + 1
            val formattedAmount = Formatters.formatCurrencyRd(newAmount)
            val auditNote = if (cleanNote != null) {
                "Monto ajustado a $formattedAmount ($cleanNote)."
            } else {
                "Monto del servicio actualizado a $formattedAmount."
            }
            historyDao.insert(
                RequestStatusHistoryEntity(
                    id = UUID.randomUUID().toString(),
                    requestId = requestId,
                    eventNumber = nextEvent,
                    previousStatus = currentStatus.dbValue,
                    newStatus = currentStatus.dbValue,
                    changedByUserId = providerId,
                    changedAt = now,
                    note = auditNote
                )
            )

            notificationDao.insert(
                AppNotificationEntity(
                    id = UUID.randomUUID().toString(),
                    userId = request.requesterId,
                    title = "Monto actualizado (${request.folio})",
                    body = "${provider.fullName} ajustó el monto de ${service.title} a $formattedAmount${cleanNote?.let { ": $it" } ?: "."}",
                    type = "PAYMENT",
                    relatedRequestId = requestId,
                    isRead = 0,
                    isPushed = 0,
                    createdAt = now
                )
            )
        }
    }

    suspend fun submitPayment(
        requesterId: String,
        requestId: String,
        method: PaymentMethod,
        referenceInput: String?
    ): Result<String> = runCatching {
        db.withTransaction {
            val requester = userDao.findById(requesterId)
                ?: throw IllegalStateException("Sesión no válida.")
            if (UserRole.fromDb(requester.role) != UserRole.REQUESTER) {
                throw IllegalAccessException("Solo el solicitante puede registrar el pago.")
            }
            val request = requestDao.findById(requestId)
                ?: throw IllegalStateException("Solicitud no encontrada.")
            if (request.requesterId != requesterId) {
                throw IllegalAccessException("Solo el dueño de la solicitud puede realizar el pago.")
            }
            val currentStatus = RequestStatus.fromDb(request.status)
            if (currentStatus != RequestStatus.COMPLETED) {
                throw IllegalStateException("Solo puedes realizar el pago cuando el servicio esté Completado.")
            }
            if (PaymentStatus.fromDb(request.paymentStatus) == PaymentStatus.CONFIRMED) {
                throw IllegalStateException("Este pago ya fue confirmado por el prestador.")
            }

            val cleanRef = referenceInput?.trim()?.takeIf { it.isNotEmpty() }
            if ((method == PaymentMethod.BANK_TRANSFER || method == PaymentMethod.CARD) && cleanRef == null) {
                throw IllegalArgumentException("Ingresa el número de referencia o últimos dígitos para ${method.title}.")
            }

            val finalReference = cleanRef ?: "FF-EF-${(1000..9999).random()}"
            val now = Formatters.nowIsoUtc()

            requestDao.submitPayment(
                requestId = requestId,
                paymentMethod = method.dbValue,
                paymentStatus = PaymentStatus.SUBMITTED.dbValue,
                paymentReference = finalReference,
                submittedAt = now,
                updatedAt = now
            )

            val service = serviceDao.findById(request.serviceId)
                ?: throw IllegalStateException("Servicio asociado no encontrado.")
            val amountToShow = if (request.finalAmount > 0.0) request.finalAmount else service.referencePrice
            val nextEvent = historyDao.maxEventNumber(requestId) + 1
            historyDao.insert(
                RequestStatusHistoryEntity(
                    id = UUID.randomUUID().toString(),
                    requestId = requestId,
                    eventNumber = nextEvent,
                    previousStatus = currentStatus.dbValue,
                    newStatus = currentStatus.dbValue,
                    changedByUserId = requesterId,
                    changedAt = now,
                    note = "Pago registrado por cliente: ${method.title} (${Formatters.formatCurrencyRd(amountToShow)} • Ref: $finalReference)."
                )
            )

            notificationDao.insertAll(
                listOf(
                    AppNotificationEntity(
                        id = UUID.randomUUID().toString(),
                        userId = service.providerId,
                        title = "Pago registrado (${request.folio})",
                        body = "${requester.fullName} registró ${Formatters.formatCurrencyRd(amountToShow)} vía ${method.title}. Confirma la recepción.",
                        type = "PAYMENT",
                        relatedRequestId = requestId,
                        isRead = 0,
                        isPushed = 0,
                        createdAt = now
                    ),
                    AppNotificationEntity(
                        id = UUID.randomUUID().toString(),
                        userId = requesterId,
                        title = "Pago enviado (${request.folio})",
                        body = "Registramos tu pago por ${method.title} (${Formatters.formatCurrencyRd(amountToShow)}). Esperando confirmación del técnico.",
                        type = "PAYMENT",
                        relatedRequestId = requestId,
                        isRead = 0,
                        isPushed = 0,
                        createdAt = now
                    )
                )
            )
            finalReference
        }
    }

    suspend fun confirmPayment(
        providerId: String,
        requestId: String,
        adjustedAmount: Double? = null,
        amountNoteInput: String? = null
    ): Result<Unit> = runCatching {
        db.withTransaction {
            val provider = userDao.findById(providerId)
                ?: throw IllegalStateException("Sesión no válida.")
            if (UserRole.fromDb(provider.role) != UserRole.SERVICE_PROVIDER) {
                throw IllegalAccessException("Solo el prestador puede confirmar el pago.")
            }
            val request = requestDao.findById(requestId)
                ?: throw IllegalStateException("Solicitud no encontrada.")
            val service = serviceDao.findById(request.serviceId)
                ?: throw IllegalStateException("Servicio asociado no encontrado.")
            if (service.providerId != providerId) {
                throw IllegalAccessException("No tienes permisos sobre esta solicitud.")
            }
            val currentStatus = RequestStatus.fromDb(request.status)
            if (currentStatus != RequestStatus.COMPLETED) {
                throw IllegalStateException("El servicio debe estar Completado antes de confirmar el pago.")
            }
            if (PaymentStatus.fromDb(request.paymentStatus) != PaymentStatus.SUBMITTED) {
                throw IllegalStateException("El solicitante aún no ha registrado el método de pago.")
            }

            val finalAmount = adjustedAmount ?: if (request.finalAmount > 0.0) request.finalAmount else service.referencePrice
            require(finalAmount > 0.0) { "El monto final debe ser mayor a RD$ 0." }
            val cleanNote = amountNoteInput?.trim()?.takeIf { it.isNotEmpty() } ?: request.amountNote
            val now = Formatters.nowIsoUtc()

            requestDao.confirmPayment(
                requestId = requestId,
                finalAmount = finalAmount,
                amountNote = cleanNote,
                paymentStatus = PaymentStatus.CONFIRMED.dbValue,
                confirmedAt = now,
                updatedAt = now
            )

            val nextEvent = historyDao.maxEventNumber(requestId) + 1
            val methodLabel = PaymentMethod.fromDb(request.paymentMethod)?.title ?: "Pago"
            historyDao.insert(
                RequestStatusHistoryEntity(
                    id = UUID.randomUUID().toString(),
                    requestId = requestId,
                    eventNumber = nextEvent,
                    previousStatus = currentStatus.dbValue,
                    newStatus = currentStatus.dbValue,
                    changedByUserId = providerId,
                    changedAt = now,
                    note = "Pago confirmado por el prestador (${Formatters.formatCurrencyRd(finalAmount)} • $methodLabel)."
                )
            )

            notificationDao.insertAll(
                listOf(
                    AppNotificationEntity(
                        id = UUID.randomUUID().toString(),
                        userId = request.requesterId,
                        title = "Pago confirmado (${request.folio})",
                        body = "${provider.fullName} confirmó el pago de ${Formatters.formatCurrencyRd(finalAmount)} vía $methodLabel.",
                        type = "PAYMENT",
                        relatedRequestId = requestId,
                        isRead = 0,
                        isPushed = 0,
                        createdAt = now
                    ),
                    AppNotificationEntity(
                        id = UUID.randomUUID().toString(),
                        userId = providerId,
                        title = "Cobro confirmado (${request.folio})",
                        body = "Confirmaste la recepción de ${Formatters.formatCurrencyRd(finalAmount)} ($methodLabel).",
                        type = "PAYMENT",
                        relatedRequestId = requestId,
                        isRead = 1,
                        isPushed = 0,
                        createdAt = now
                    )
                )
            )
        }
    }
}
