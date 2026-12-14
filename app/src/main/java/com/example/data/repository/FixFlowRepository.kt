package com.example.data.repository

import android.util.Patterns
import androidx.room.withTransaction
import com.example.data.local.FixFlowDatabase
import com.example.data.local.FixFlowSeeder
import com.example.data.local.PasswordHasher
import com.example.data.local.SessionPreferences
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
        isActive: Boolean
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

        val now = Formatters.nowIsoUtc()
        val activeInt = if (isActive) 1 else 0

        if (editingServiceId == null) {
            serviceDao.insert(
                ServiceEntity(
                    id = UUID.randomUUID().toString(),
                    providerId = providerId,
                    title = title,
                    description = description,
                    category = category,
                    referencePrice = referencePrice,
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
                isActive = activeInt,
                updatedAt = now
            )
            if (updated == 0) {
                throw IllegalStateException("No tienes permiso para editar este servicio.")
            }
        }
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
        }
    }
}
