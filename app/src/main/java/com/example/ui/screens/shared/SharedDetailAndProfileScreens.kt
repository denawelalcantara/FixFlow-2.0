package com.example.ui.screens.shared

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.RequestAction
import com.example.data.local.entity.RequestHistoryItem
import com.example.data.local.entity.RequestStatus
import com.example.data.local.entity.RequestSummaryItem
import com.example.data.local.entity.ServiceWithProvider
import com.example.data.local.entity.UserEntity
import com.example.data.local.entity.UserRole
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FixFlowBrandTopBar
import com.example.ui.components.FixFlowSubTopBar
import com.example.ui.components.InitialsAvatar
import com.example.ui.components.RequestProgressStepper
import com.example.ui.components.StatusBadge
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.BrandTealSoft
import com.example.ui.theme.CanvasBackground
import com.example.ui.theme.CardSurface
import com.example.ui.theme.DangerBg
import com.example.ui.theme.DangerRed
import com.example.ui.theme.StatusCompletedText
import com.example.ui.theme.StatusPendingBg
import com.example.ui.theme.StatusPendingText
import com.example.ui.theme.Terracotta
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.util.Formatters

@Composable
fun RequestDetailScreen(
    currentUser: UserEntity,
    request: RequestSummaryItem?,
    history: List<RequestHistoryItem>,
    isBusy: Boolean,
    onBack: () -> Unit,
    onTransition: (RequestAction) -> Unit
) {
    val role = UserRole.fromDb(currentUser.role)
    var pendingConfirmAction by remember { mutableStateOf<RequestAction?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBackground)
    ) {
        FixFlowSubTopBar(
            title = if (request != null) "Solicitud ${request.folio}" else "Detalle de solicitud",
            onBack = onBack,
            roleBadge = role.displayLabel
        )

        if (request == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                EmptyStateCard(
                    icon = Icons.Rounded.SearchOff,
                    title = "Solicitud no accesible",
                    subtitle = "No tienes permisos para visualizar esta solicitud o no existe."
                )
            }
            return
        }

        val status = request.statusEnum
        val isRequesterOwner = role == UserRole.REQUESTER && request.requesterId == currentUser.id
        val isProviderOwner = role == UserRole.SERVICE_PROVIDER && request.providerId == currentUser.id

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (isProviderOwner && status == RequestStatus.PENDING) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = StatusPendingBg,
                        border = BorderStroke(1.dp, StatusPendingText.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = StatusPendingText
                            )
                            Column {
                                Text(
                                    text = "¡Tienes una nueva solicitud!",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = StatusPendingText
                                )
                                Text(
                                    text = "Revisa los detalles y decide si aceptas el trabajo.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = StatusPendingText
                                )
                            }
                        }
                    }
                }

                // Header summary card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusBadge(status = status)
                            Text(
                                text = Formatters.formatDateTime(request.createdAt),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextTertiary
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = request.serviceTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${request.serviceCategory} • Tarifa ref. ${Formatters.formatCurrencyRd(request.referencePrice)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = BrandTeal,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                RequestProgressStepper(currentStatus = status)

                // Description, schedule & location
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (isProviderOwner) "Lo que necesita el cliente" else "Descripción de la solicitud",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        Text(
                            text = request.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )

                        if (!request.preferredSchedule.isNullOrBlank()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = BrandTeal,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = request.preferredSchedule,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary
                                )
                            }
                        }
                        if (!request.location.isNullOrBlank()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = BrandTeal,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = request.location,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                }

                // Participants
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Participantes",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        ParticipantRow(
                            roleLabel = "Solicitante",
                            fullName = request.requesterName,
                            showVerifiedBadge = isProviderOwner
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(BorderSubtle)
                        )
                        ParticipantRow(
                            roleLabel = "Prestador",
                            fullName = request.providerName,
                            showVerifiedBadge = false
                        )
                    }
                }

                // Immutable Timeline History
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Historial de estados (Inmutable)",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        history.forEachIndexed { index, event ->
                            TimelineEventRow(
                                event = event,
                                isLast = index == history.lastIndex
                            )
                        }
                    }
                }
            }
        }

        // Strict Role + State Machine Action Bar
        val hasRequesterCancel = isRequesterOwner && status == RequestStatus.PENDING
        val hasProviderActions = isProviderOwner && !status.isTerminal

        if (hasRequesterCancel || hasProviderActions) {
            Surface(
                color = CardSurface,
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    when {
                        hasRequesterCancel -> {
                            Button(
                                onClick = { pendingConfirmAction = RequestAction.CANCEL },
                                enabled = !isBusy,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DangerBg,
                                    contentColor = DangerRed
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("cancel_request_button")
                            ) {
                                Text("Cancelar solicitud", style = MaterialTheme.typography.titleSmall)
                            }
                        }

                        isProviderOwner && status == RequestStatus.PENDING -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { pendingConfirmAction = RequestAction.REJECT },
                                    enabled = !isBusy,
                                    border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.45f)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                        .testTag("reject_request_button")
                                ) {
                                    Text("Rechazar", color = DangerRed)
                                }
                                Button(
                                    onClick = { pendingConfirmAction = RequestAction.ACCEPT },
                                    enabled = !isBusy,
                                    colors = ButtonDefaults.buttonColors(containerColor = Terracotta),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                        .testTag("accept_request_button")
                                ) {
                                    Text("Aceptar", color = Color.White)
                                }
                            }
                        }

                        isProviderOwner && status == RequestStatus.ACCEPTED -> {
                            Button(
                                onClick = { pendingConfirmAction = RequestAction.START },
                                enabled = !isBusy,
                                colors = ButtonDefaults.buttonColors(containerColor = BrandTeal),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("start_request_button")
                            ) {
                                Text("Iniciar trabajo", style = MaterialTheme.typography.titleSmall)
                            }
                        }

                        isProviderOwner && status == RequestStatus.IN_PROGRESS -> {
                            Button(
                                onClick = { pendingConfirmAction = RequestAction.COMPLETE },
                                enabled = !isBusy,
                                colors = ButtonDefaults.buttonColors(containerColor = StatusCompletedText),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("complete_request_button")
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Marcar como completado", style = MaterialTheme.typography.titleSmall)
                            }
                        }
                    }
                }
            }
        }
    }

    val confirmAction = pendingConfirmAction
    if (confirmAction != null) {
        val (title, body, confirmLabel) = when (confirmAction) {
            RequestAction.CANCEL -> Triple(
                "Cancelar solicitud",
                "Esta acción cerrará la solicitud y quedará registrada en el historial.",
                "Sí, cancelar"
            )
            RequestAction.REJECT -> Triple(
                "Rechazar solicitud",
                "¿Confirmas que no podrás atender esta solicitud?",
                "Rechazar"
            )
            RequestAction.ACCEPT -> Triple(
                "Aceptar solicitud",
                "La solicitud pasará a estado Aceptada y se notificará en el historial.",
                "Aceptar"
            )
            RequestAction.START -> Triple(
                "Iniciar trabajo",
                "El estado cambiará a En progreso.",
                "Iniciar ahora"
            )
            RequestAction.COMPLETE -> Triple(
                "Completar servicio",
                "Al marcar como completado, la solicitud quedará finalizada y cerrada.",
                "Completar"
            )
        }
        AlertDialog(
            onDismissRequest = { pendingConfirmAction = null },
            title = { Text(title, style = MaterialTheme.typography.titleMedium) },
            text = { Text(body, style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                Button(
                    onClick = {
                        pendingConfirmAction = null
                        onTransition(confirmAction)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (confirmAction == RequestAction.CANCEL || confirmAction == RequestAction.REJECT) {
                            DangerRed
                        } else {
                            BrandTeal
                        }
                    )
                ) {
                    Text(confirmLabel)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingConfirmAction = null }) {
                    Text("Volver")
                }
            }
        )
    }
}

@Composable
private fun ParticipantRow(
    roleLabel: String,
    fullName: String,
    showVerifiedBadge: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        InitialsAvatar(fullName = fullName, size = 38.dp)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = roleLabel,
                style = MaterialTheme.typography.labelSmall,
                color = TextTertiary
            )
            Text(
                text = fullName,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary
            )
        }
        if (showVerifiedBadge) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = BrandTealSoft
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = null,
                        tint = BrandTeal,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "Verificada",
                        style = MaterialTheme.typography.labelSmall,
                        color = BrandTeal
                    )
                }
            }
        }
    }
}

@Composable
private fun TimelineEventRow(
    event: RequestHistoryItem,
    isLast: Boolean
) {
    val newStatus = RequestStatus.fromDb(event.newStatus)
    val prevLabel = event.previousStatus?.let { RequestStatus.fromDb(it).displayLabel }
    val actorRole = UserRole.fromDb(event.changedByRole).displayLabel

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(BrandTeal),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${event.eventNumber}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(48.dp)
                        .background(BorderSubtle)
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (isLast) 0.dp else 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (prevLabel != null) {
                        "$prevLabel → ${newStatus.displayLabel}"
                    } else {
                        "Creación → ${newStatus.displayLabel}"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
            }
            Text(
                text = "${Formatters.formatDateTime(event.changedAt)} • ${event.changedByName} ($actorRole)",
                style = MaterialTheme.typography.bodySmall,
                color = TextTertiary
            )
            if (!event.note.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = event.note,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
fun ProfileScreen(
    user: UserEntity,
    requesterRequests: List<RequestSummaryItem>,
    providerServices: List<ServiceWithProvider>,
    providerRequests: List<RequestSummaryItem>,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val role = UserRole.fromDb(user.role)
    var showLogoutDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasBackground)
    ) {
        FixFlowBrandTopBar(roleLabel = role.displayLabel)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        InitialsAvatar(fullName = user.fullName, size = 72.dp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = user.fullName,
                            style = MaterialTheme.typography.headlineSmall,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = BrandTealSoft
                        ) {
                            Text(
                                text = role.displayLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = BrandTeal,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                // Read-only account data (strictly NO role switching)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        ProfileInfoRow(
                            icon = Icons.Rounded.Email,
                            label = "Correo electrónico",
                            value = user.email
                        )
                        ProfileInfoRow(
                            icon = Icons.Rounded.Lock,
                            label = "Rol de la cuenta",
                            value = "${role.displayLabel} • Rol fijo (solo lectura)"
                        )
                        ProfileInfoRow(
                            icon = Icons.Rounded.CalendarToday,
                            label = "Fecha de registro",
                            value = Formatters.formatShortDate(user.createdAt)
                        )
                    }
                }

                // Role-specific activity summary
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (role == UserRole.REQUESTER) "Resumen de actividad" else "Resumen de servicios",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        if (role == UserRole.REQUESTER) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ProfileStatBox(
                                    label = "Total",
                                    value = requesterRequests.size.toString(),
                                    modifier = Modifier.weight(1f)
                                )
                                ProfileStatBox(
                                    label = "Activas",
                                    value = requesterRequests.count { !it.statusEnum.isTerminal }.toString(),
                                    modifier = Modifier.weight(1f)
                                )
                                ProfileStatBox(
                                    label = "Completadas",
                                    value = requesterRequests.count { it.statusEnum == RequestStatus.COMPLETED }.toString(),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ProfileStatBox(
                                    label = "Publicados",
                                    value = providerServices.size.toString(),
                                    modifier = Modifier.weight(1f)
                                )
                                ProfileStatBox(
                                    label = "Activos",
                                    value = providerServices.count { it.active }.toString(),
                                    modifier = Modifier.weight(1f)
                                )
                                ProfileStatBox(
                                    label = "Completados",
                                    value = providerRequests.count { it.statusEnum == RequestStatus.COMPLETED }.toString(),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = { showLogoutDialog = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DangerBg,
                        contentColor = DangerRed
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("logout_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Cerrar sesión", style = MaterialTheme.typography.titleSmall)
                }
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Cerrar sesión", style = MaterialTheme.typography.titleMedium) },
            text = {
                Text(
                    "¿Deseas salir de tu cuenta actual? Podrás volver a iniciar sesión con tu correo o con otra cuenta.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) {
                    Text("Cerrar sesión")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun ProfileInfoRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(CanvasBackground),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = BrandTeal,
                modifier = Modifier.size(18.dp)
            )
        }
        Column {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextTertiary)
            Text(text = value, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
        }
    }
}

@Composable
private fun ProfileStatBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = CanvasBackground,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = BrandTeal,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
    }
}
