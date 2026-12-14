package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.FixFlowDatabase
import com.example.data.local.SessionPreferences
import com.example.data.local.entity.AppNotificationEntity
import com.example.data.local.entity.PaymentMethod
import com.example.data.local.entity.RequestAction
import com.example.data.local.entity.RequestHistoryItem
import com.example.data.local.entity.RequestSummaryItem
import com.example.data.local.entity.ServiceWithProvider
import com.example.data.local.entity.UserEntity
import com.example.data.local.entity.UserRole
import com.example.data.repository.FixFlowRepository
import com.example.notifications.FixFlowNotificationManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface SessionUiState {
    data object Loading : SessionUiState
    data object Unauthenticated : SessionUiState
    data class Authenticated(val user: UserEntity) : SessionUiState
}

class FixFlowViewModel(application: Application) : AndroidViewModel(application) {
    private val db = FixFlowDatabase.getInstance(application)
    private val sessionPrefs = SessionPreferences(application)
    private val repository = FixFlowRepository(db, sessionPrefs)

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    val sessionState: StateFlow<SessionUiState> = repository.observeCurrentUser()
        .onStart { repository.ensureSeeded() }
        .map { user ->
            if (user == null) SessionUiState.Unauthenticated
            else SessionUiState.Authenticated(user)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SessionUiState.Loading
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val userNotifications: StateFlow<List<AppNotificationEntity>> = sessionState
        .flatMapLatest { state ->
            val user = (state as? SessionUiState.Authenticated)?.user
            if (user == null) flowOf(emptyList())
            else repository.observeUserNotifications(user.id)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    init {
        FixFlowNotificationManager.ensureChannels(application)
        viewModelScope.launch {
            repository.ensureSeeded()
        }
        viewModelScope.launch {
            userNotifications.collectLatest { list ->
                val user = (sessionState.value as? SessionUiState.Authenticated)?.user ?: return@collectLatest
                if (list.any { it.isPushed == 0 }) {
                    dispatchPendingSystemNotifications(user.id)
                }
            }
        }
    }

    fun dispatchPendingSystemNotificationsForActiveUser() {
        val user = (sessionState.value as? SessionUiState.Authenticated)?.user ?: return
        viewModelScope.launch {
            dispatchPendingSystemNotifications(user.id)
        }
    }

    private suspend fun dispatchPendingSystemNotifications(userId: String) {
        val app = getApplication<Application>()
        if (!FixFlowNotificationManager.hasPermission(app)) return
        val unpushed = repository.consumeUnpushedNotifications(userId)
        unpushed.forEach { item ->
            val channel = if (item.type == "PROMO") {
                FixFlowNotificationManager.CHANNEL_PROMOS
            } else {
                FixFlowNotificationManager.CHANNEL_REQUESTS
            }
            FixFlowNotificationManager.showSystemNotification(
                context = app,
                notificationId = item.id.hashCode(),
                channelId = channel,
                title = item.title,
                body = item.body
            )
        }
    }

    fun sendTestSystemNotification() {
        val app = getApplication<Application>()
        val user = (sessionState.value as? SessionUiState.Authenticated)?.user ?: return
        val role = UserRole.fromDb(user.role)
        val title = if (role == UserRole.REQUESTER) {
            "FixFlow • Notificaciones activas"
        } else {
            "FixFlow Técnico • Alertas activas"
        }
        val body = if (role == UserRole.REQUESTER) {
            "Recibirás avisos de tus solicitudes, pagos y nuevas promociones con descuento."
        } else {
            "Recibirás avisos inmediatos de nuevas solicitudes, pagos y ofertas publicadas."
        }
        FixFlowNotificationManager.showSystemNotification(
            context = app,
            notificationId = 9001,
            channelId = FixFlowNotificationManager.CHANNEL_REQUESTS,
            title = title,
            body = body
        )
        _feedbackMessage.value = "Notificación enviada a la pantalla del teléfono."
    }

    fun markNotificationRead(notificationId: String) {
        val user = (sessionState.value as? SessionUiState.Authenticated)?.user ?: return
        viewModelScope.launch {
            repository.markNotificationRead(user.id, notificationId)
        }
    }

    fun markAllNotificationsRead() {
        val user = (sessionState.value as? SessionUiState.Authenticated)?.user ?: return
        viewModelScope.launch {
            repository.markAllNotificationsRead(user.id)
        }
    }

    val activeCatalog: StateFlow<List<ServiceWithProvider>> = repository.observeActiveCatalog()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val requesterRequests: StateFlow<List<RequestSummaryItem>> = sessionState
        .flatMapLatest { state ->
            val user = (state as? SessionUiState.Authenticated)?.user
            if (user != null && user.role == UserRole.REQUESTER.dbValue) {
                repository.observeRequesterRequests(user.id)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val providerServices: StateFlow<List<ServiceWithProvider>> = sessionState
        .flatMapLatest { state ->
            val user = (state as? SessionUiState.Authenticated)?.user
            if (user != null && user.role == UserRole.SERVICE_PROVIDER.dbValue) {
                repository.observeProviderServices(user.id)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val providerRequests: StateFlow<List<RequestSummaryItem>> = sessionState
        .flatMapLatest { state ->
            val user = (state as? SessionUiState.Authenticated)?.user
            if (user != null && user.role == UserRole.SERVICE_PROVIDER.dbValue) {
                repository.observeProviderRequests(user.id)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun observeServiceDetail(serviceId: String): Flow<ServiceWithProvider?> =
        repository.observeServiceDetail(serviceId)

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeAuthorizedRequestDetail(requestId: String): Flow<RequestSummaryItem?> =
        sessionState.flatMapLatest { state ->
            val user = (state as? SessionUiState.Authenticated)?.user
            if (user == null) flowOf(null)
            else repository.observeAuthorizedRequestDetail(requestId, user.id)
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeAuthorizedHistory(requestId: String): Flow<List<RequestHistoryItem>> =
        sessionState.flatMapLatest { state ->
            val user = (state as? SessionUiState.Authenticated)?.user
            if (user == null) flowOf(emptyList())
            else repository.observeAuthorizedHistory(requestId, user.id)
        }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun login(email: String, password: String, onError: (String) -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.login(email, password)
            _isBusy.value = false
            result.onFailure { err ->
                onError(err.message ?: "No se pudo iniciar sesión.")
            }
        }
    }

    fun register(
        fullName: String,
        email: String,
        password: String,
        role: UserRole,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.register(fullName, email, password, role)
            _isBusy.value = false
            result.onFailure { err ->
                onError(err.message ?: "No se pudo crear la cuenta.")
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
        }
    }

    fun createRequest(
        serviceId: String,
        description: String,
        preferredSchedule: String,
        location: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val user = (sessionState.value as? SessionUiState.Authenticated)?.user ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.createServiceRequest(
                requesterId = user.id,
                serviceId = serviceId,
                descriptionInput = description,
                preferredScheduleInput = preferredSchedule,
                locationInput = location
            )
            _isBusy.value = false
            result.onSuccess { newRequestId ->
                _feedbackMessage.value = "Solicitud enviada con éxito. Estado inicial: Pendiente."
                onSuccess(newRequestId)
            }.onFailure { err ->
                onError(err.message ?: "Error al enviar solicitud.")
            }
        }
    }

    fun transitionRequest(
        requestId: String,
        action: RequestAction,
        note: String? = null
    ) {
        val user = (sessionState.value as? SessionUiState.Authenticated)?.user ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.transitionRequest(
                actorUserId = user.id,
                requestId = requestId,
                action = action,
                customNote = note
            )
            _isBusy.value = false
            result.onSuccess {
                _feedbackMessage.value = when (action) {
                    RequestAction.CANCEL -> "Solicitud cancelada."
                    RequestAction.ACCEPT -> "Solicitud aceptada."
                    RequestAction.REJECT -> "Solicitud rechazada."
                    RequestAction.START -> "Trabajo iniciado."
                    RequestAction.COMPLETE -> "Trabajo marcado como completado."
                }
            }.onFailure { err ->
                _feedbackMessage.value = err.message ?: "No se pudo actualizar el estado."
            }
        }
    }

    fun saveService(
        editingServiceId: String?,
        title: String,
        description: String,
        category: String,
        referencePrice: Double,
        isActive: Boolean,
        discountPercent: Int = 0,
        promoTitle: String? = null,
        promoValidUntil: String? = null,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val user = (sessionState.value as? SessionUiState.Authenticated)?.user ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.saveProviderService(
                providerId = user.id,
                editingServiceId = editingServiceId,
                titleInput = title,
                descriptionInput = description,
                category = category,
                referencePrice = referencePrice,
                isActive = isActive,
                discountPercent = discountPercent,
                promoTitleInput = promoTitle,
                promoValidUntilInput = promoValidUntil
            )
            _isBusy.value = false
            result.onSuccess {
                _feedbackMessage.value = if (editingServiceId == null) {
                    "Servicio publicado correctamente."
                } else {
                    "Servicio actualizado correctamente."
                }
                onSuccess()
            }.onFailure { err ->
                onError(err.message ?: "No se pudo guardar el servicio.")
            }
        }
    }

    fun setServiceOffer(
        serviceId: String,
        discountPercent: Int,
        promoTitle: String?,
        promoValidUntil: String?,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit
    ) {
        val user = (sessionState.value as? SessionUiState.Authenticated)?.user ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.setServiceOffer(
                providerId = user.id,
                serviceId = serviceId,
                discountPercent = discountPercent,
                promoTitleInput = promoTitle,
                promoValidUntilInput = promoValidUntil
            )
            _isBusy.value = false
            result.onSuccess {
                _feedbackMessage.value = if (discountPercent > 0) {
                    "Oferta del $discountPercent% OFF publicada para tus clientes."
                } else {
                    "Oferta promocional removida."
                }
                onSuccess()
            }.onFailure { err ->
                onError(err.message ?: "No se pudo actualizar la oferta.")
            }
        }
    }

    fun toggleServiceActive(serviceId: String, active: Boolean) {
        val user = (sessionState.value as? SessionUiState.Authenticated)?.user ?: return
        viewModelScope.launch {
            val result = repository.setServiceActive(
                providerId = user.id,
                serviceId = serviceId,
                isActive = active
            )
            result.onSuccess {
                _feedbackMessage.value = if (active) {
                    "Servicio activado en el catálogo."
                } else {
                    "Servicio pausado del catálogo."
                }
            }.onFailure { err ->
                _feedbackMessage.value = err.message ?: "Error al cambiar visibilidad."
            }
        }
    }

    fun updateRequestAmount(
        requestId: String,
        newAmount: Double,
        note: String?,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit
    ) {
        val user = (sessionState.value as? SessionUiState.Authenticated)?.user ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.updateRequestAmount(
                providerId = user.id,
                requestId = requestId,
                newAmount = newAmount,
                amountNoteInput = note
            )
            _isBusy.value = false
            result.onSuccess {
                _feedbackMessage.value = "Monto actualizado correctamente."
                onSuccess()
            }.onFailure { err ->
                onError(err.message ?: "No se pudo modificar el monto.")
            }
        }
    }

    fun submitPayment(
        requestId: String,
        method: PaymentMethod,
        reference: String?,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val user = (sessionState.value as? SessionUiState.Authenticated)?.user ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.submitPayment(
                requesterId = user.id,
                requestId = requestId,
                method = method,
                referenceInput = reference
            )
            _isBusy.value = false
            result.onSuccess { ref ->
                _feedbackMessage.value = "Método de pago registrado ($ref). Pendiente de confirmación del técnico."
                onSuccess()
            }.onFailure { err ->
                onError(err.message ?: "No se pudo registrar el pago.")
            }
        }
    }

    fun confirmPayment(
        requestId: String,
        adjustedAmount: Double? = null,
        note: String? = null,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit
    ) {
        val user = (sessionState.value as? SessionUiState.Authenticated)?.user ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.confirmPayment(
                providerId = user.id,
                requestId = requestId,
                adjustedAmount = adjustedAmount,
                amountNoteInput = note
            )
            _isBusy.value = false
            result.onSuccess {
                _feedbackMessage.value = "Pago confirmado. Cierre completado."
                onSuccess()
            }.onFailure { err ->
                onError(err.message ?: "No se pudo confirmar el pago.")
            }
        }
    }
}
