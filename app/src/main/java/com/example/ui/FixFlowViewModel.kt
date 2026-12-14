package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.FixFlowDatabase
import com.example.data.local.SessionPreferences
import com.example.data.local.entity.RequestAction
import com.example.data.local.entity.RequestHistoryItem
import com.example.data.local.entity.RequestSummaryItem
import com.example.data.local.entity.ServiceWithProvider
import com.example.data.local.entity.UserEntity
import com.example.data.local.entity.UserRole
import com.example.data.repository.FixFlowRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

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
                isActive = isActive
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
}
