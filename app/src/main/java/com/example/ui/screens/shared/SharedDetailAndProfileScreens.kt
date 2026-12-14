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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.PaymentStatus
import com.example.data.local.entity.RequestAction
import com.example.data.local.entity.RequestHistoryItem
import com.example.data.local.entity.RequestStatus
import com.example.data.local.entity.RequestSummaryItem
import com.example.data.local.entity.ServiceWithProvider
import com.example.data.local.entity.UserEntity
import com.example.data.local.entity.UserRole
import com.example.ui.components.DiscountBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FixFlowBrandTopBar
import com.example.ui.components.FixFlowSubTopBar
import com.example.ui.components.InitialsAvatar
import com.example.ui.components.PriceDisplayWithDiscount
import com.example.ui.components.RequestProgressStepper
import com.example.ui.components.StatusBadge
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.BrandTealSoft
import com.example.ui.theme.CanvasBackground
import com.example.ui.theme.CardSurface
import com.example.ui.theme.DangerBg
import com.example.ui.theme.DangerRed
import com.example.ui.theme.StatusCompletedBg
import com.example.ui.theme.StatusCompletedText
import com.example.ui.theme.StatusPendingBg
import com.example.ui.theme.StatusPendingText
import com.example.ui.theme.Terracotta
import com.example.ui.theme.TerracottaSoft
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
    onTransition: (RequestAction) -> Unit,
    onUpdateAmount: (newAmount: Double, note: String?, onSuccess: () -> Unit, onError: (String) -> Unit) -> Unit,
    onOpenPaymentMethod: (String) -> Unit,
    onOpenPaymentConfirmation: (String) -> Unit
) {
    val role = UserRole.fromDb(currentUser.role)
    var pendingConfirmAction by remember { mutableStateOf<RequestAction?>(null) }
    var showEditAmountDialog by remember { mutableStateOf(false) }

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

                // Monto del servicio & Estado de pago
                val paymentStatus = request.paymentStatusEnum
                val canProviderEditAmount = isProviderOwner &&
                    (status == RequestStatus.IN_PROGRESS ||
                        (status == RequestStatus.COMPLETED && paymentStatus != PaymentStatus.CONFIRMED))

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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Monto y pago",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                            if (status == RequestStatus.COMPLETED) {
                                val (pBg, pFg) = when (paymentStatus) {
                                    PaymentStatus.CONFIRMED -> Color(0xFFDCFCE7) to StatusCompletedText
                                    PaymentStatus.SUBMITTED -> StatusPendingBg to StatusPendingText
                                    PaymentStatus.UNPAID -> Color(0xFFF1F5F9) to TextSecondary
                                }
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = pBg
                                ) {
                                    Text(
                                        text = paymentStatus.displayLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = pFg,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (request.effectiveAmount != request.referencePrice) {
                                        "Monto final acordado"
                                    } else {
                                        "Tarifa del servicio"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                if (request.effectiveAmount != request.referencePrice) {
                                    Text(
                                        text = "Tarifa base: ${Formatters.formatCurrencyRd(request.referencePrice)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextTertiary
                                    )
                                }
                            }
                            Text(
                                text = Formatters.formatCurrencyRd(request.effectiveAmount),
                                style = MaterialTheme.typography.headlineSmall,
                                color = BrandTeal,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (!request.amountNote.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = BrandTealSoft,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Extra / ajuste: ${request.amountNote}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BrandTeal,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        if (request.paymentMethodEnum != null) {
                            Text(
                                text = "Método: ${request.paymentMethodEnum!!.title} • Ref: ${request.paymentReference ?: "—"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }

                        if (canProviderEditAmount) {
                            OutlinedButton(
                                onClick = { showEditAmountDialog = true },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, BrandTeal.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("modify_amount_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = null,
                                    tint = BrandTeal,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Modificar cantidad (trabajo extra)",
                                    color = BrandTeal,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }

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

        // Strict Role + State Machine Action Bar (including Payment CTAs once COMPLETED)
        val paymentStatus = request.paymentStatusEnum
        val hasRequesterCancel = isRequesterOwner && status == RequestStatus.PENDING
        val hasRequesterPaymentCta = isRequesterOwner && status == RequestStatus.COMPLETED
        val hasProviderActions = isProviderOwner && !status.isTerminal
        val hasProviderPaymentCta = isProviderOwner && status == RequestStatus.COMPLETED

        if (hasRequesterCancel || hasRequesterPaymentCta || hasProviderActions || hasProviderPaymentCta) {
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

                        hasRequesterPaymentCta -> {
                            if (paymentStatus == PaymentStatus.UNPAID) {
                                Button(
                                    onClick = { onOpenPaymentMethod(request.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Terracotta),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("go_to_payment_button")
                                ) {
                                    Icon(Icons.Rounded.Payments, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Realizar pago (${Formatters.formatCurrencyRd(request.effectiveAmount)})",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                }
                            } else {
                                Button(
                                    onClick = { onOpenPaymentConfirmation(request.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = BrandTeal),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("view_payment_status_button")
                                ) {
                                    Icon(Icons.Rounded.Payments, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (paymentStatus == PaymentStatus.CONFIRMED) {
                                            "Ver comprobante de pago"
                                        } else {
                                            "Ver estado del pago"
                                        },
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                }
                            }
                        }

                        hasProviderPaymentCta -> {
                            Button(
                                onClick = { onOpenPaymentConfirmation(request.id) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (paymentStatus == PaymentStatus.SUBMITTED) {
                                        StatusCompletedText
                                    } else {
                                        BrandTeal
                                    }
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("provider_payment_screen_button")
                            ) {
                                Icon(Icons.Rounded.Payments, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = when (paymentStatus) {
                                        PaymentStatus.SUBMITTED -> "Confirmar pago recibido"
                                        PaymentStatus.UNPAID -> "Gestionar monto y pago"
                                        PaymentStatus.CONFIRMED -> "Ver comprobante de pago"
                                    },
                                    style = MaterialTheme.typography.titleSmall
                                )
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

    if (showEditAmountDialog && request != null) {
        EditAmountDialog(
            currentAmount = request.effectiveAmount,
            currentNote = request.amountNote,
            referencePrice = request.referencePrice,
            isBusy = isBusy,
            onDismiss = { showEditAmountDialog = false },
            onSave = { newAmount, note, onError ->
                onUpdateAmount(
                    newAmount,
                    note,
                    { showEditAmountDialog = false },
                    onError
                )
            }
        )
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
    unreadNotificationsCount: Int,
    onOpenNotifications: () -> Unit,
    hasNotificationPermission: Boolean,
    onRequestNotificationPermission: () -> Unit,
    onSendTestNotification: () -> Unit,
    onSaveServiceOffer: (
        serviceId: String,
        discountPercent: Int,
        promoTitle: String?,
        promoValidUntil: String?,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) -> Unit = { _, _, _, _, _, _ -> },
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val role = UserRole.fromDb(user.role)
    var showLogoutDialog by remember { mutableStateOf(false) }
    var editingOfferService by remember { mutableStateOf<ServiceWithProvider?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasBackground)
    ) {
        FixFlowBrandTopBar(
            roleLabel = role.displayLabel,
            unreadNotificationsCount = unreadNotificationsCount,
            onOpenNotifications = onOpenNotifications
        )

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

                // Phone notifications card (Requester + Provider)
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (hasNotificationPermission) StatusCompletedBg else StatusPendingBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (hasNotificationPermission) {
                                        Icons.Rounded.NotificationsActive
                                    } else {
                                        Icons.Rounded.NotificationsOff
                                    },
                                    contentDescription = null,
                                    tint = if (hasNotificationPermission) StatusCompletedText else StatusPendingText,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Notificaciones en el teléfono",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                                Text(
                                    text = if (hasNotificationPermission) {
                                        "Activas • Recibirás alertas en pantalla ($unreadNotificationsCount sin leer)"
                                    } else {
                                        "Permiso pendiente para mostrar alertas en la barra del teléfono"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }

                        if (!hasNotificationPermission) {
                            Button(
                                onClick = onRequestNotificationPermission,
                                colors = ButtonDefaults.buttonColors(containerColor = Terracotta),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("profile_enable_notifications_button")
                            ) {
                                Text("Activar permisos de notificación")
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onOpenNotifications,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, BorderSubtle),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("profile_open_notifications_button")
                            ) {
                                Text("Ver avisos", color = BrandTeal)
                            }
                            Button(
                                onClick = {
                                    if (hasNotificationPermission) {
                                        onSendTestNotification()
                                    } else {
                                        onRequestNotificationPermission()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = BrandTeal),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("profile_test_notification_button")
                            ) {
                                Text("Probar en pantalla")
                            }
                        }
                    }
                }

                // Technician promotional offers manager directly inside Profile
                if (role == UserRole.SERVICE_PROVIDER) {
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
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(TerracottaSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalOffer,
                                        contentDescription = null,
                                        tint = Terracotta,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Ofertas para potenciales clientes",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "Agrega descuentos en tus servicios; los clientes recibirán una notificación y verán la promo en su Inicio.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }

                            if (providerServices.isEmpty()) {
                                Text(
                                    text = "Publica al menos un servicio en la pestaña Servicios para lanzar promociones.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextTertiary
                                )
                            } else {
                                providerServices.forEach { svc ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (svc.hasDiscount) TerracottaSoft.copy(alpha = 0.55f) else CanvasBackground,
                                        border = BorderStroke(
                                            1.dp,
                                            if (svc.hasDiscount) Terracotta.copy(alpha = 0.28f) else BorderSubtle
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .padding(end = 10.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = svc.title,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = TextPrimary
                                                )
                                                PriceDisplayWithDiscount(
                                                    referencePrice = svc.referencePrice,
                                                    discountedPrice = svc.discountedPrice,
                                                    hasDiscount = svc.hasDiscount
                                                )
                                                if (svc.hasDiscount) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        DiscountBadge(discountPercent = svc.discountPercent)
                                                        if (!svc.promoTitle.isNullOrBlank()) {
                                                            Text(
                                                                text = svc.promoTitle,
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = TextSecondary
                                                            )
                                                        }
                                                    }
                                                } else {
                                                    Text(
                                                        text = "Sin oferta activa",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = TextTertiary
                                                    )
                                                }
                                            }

                                            OutlinedButton(
                                                onClick = { editingOfferService = svc },
                                                shape = RoundedCornerShape(10.dp),
                                                border = BorderStroke(1.dp, Terracotta.copy(alpha = 0.5f)),
                                                modifier = Modifier.testTag("profile_offer_service_${svc.id}")
                                            ) {
                                                Text(
                                                    text = if (svc.hasDiscount) "Editar" else "Oferta",
                                                    color = Terracotta,
                                                    style = MaterialTheme.typography.labelLarge
                                                )
                                            }
                                        }
                                    }
                                }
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

    val targetOfferService = editingOfferService
    if (targetOfferService != null) {
        ServiceOfferDialog(
            service = targetOfferService,
            onDismiss = { editingOfferService = null },
            onSave = { discountPct, title, validUntil, onError ->
                onSaveServiceOffer(
                    targetOfferService.id,
                    discountPct,
                    title,
                    validUntil,
                    { editingOfferService = null },
                    onError
                )
            }
        )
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
private fun ServiceOfferDialog(
    service: ServiceWithProvider,
    onDismiss: () -> Unit,
    onSave: (
        discountPercent: Int,
        promoTitle: String?,
        promoValidUntil: String?,
        onError: (String) -> Unit
    ) -> Unit
) {
    var discountPercentText by remember(service.id) {
        mutableStateOf(
            if (service.discountPercent > 0) service.discountPercent.toString() else "15"
        )
    }
    var selectedPreset by remember(service.id) {
        mutableIntStateOf(service.discountPercent.takeIf { it > 0 } ?: 15)
    }
    var promoTitle by remember(service.id) {
        mutableStateOf(service.promoTitle.orEmpty())
    }
    var promoValidUntil by remember(service.id) {
        mutableStateOf(service.promoValidUntil.orEmpty())
    }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val parsedPercent = discountPercentText.toIntOrNull() ?: 0
    val previewPrice = if (parsedPercent in 1..90) {
        service.referencePrice * (1.0 - parsedPercent / 100.0)
    } else {
        service.referencePrice
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Oferta en ${service.title}", style = MaterialTheme.typography.titleMedium)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Selecciona o escribe el descuento (%). Los clientes recibirán una notificación en su teléfono.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf(10, 15, 20, 25, 30)) { pct ->
                        FilterChip(
                            selected = selectedPreset == pct && discountPercentText == pct.toString(),
                            onClick = {
                                selectedPreset = pct
                                discountPercentText = pct.toString()
                                errorMessage = null
                            },
                            label = { Text("$pct%") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Terracotta,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
                OutlinedTextField(
                    value = discountPercentText,
                    onValueChange = { input ->
                        if (input.all { it.isDigit() } && input.length <= 2) {
                            discountPercentText = input
                            errorMessage = null
                        }
                    },
                    label = { Text("Descuento (1 - 90%)") },
                    suffix = { Text("%") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Terracotta,
                        unfocusedBorderColor = BorderSubtle
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("offer_dialog_percent_input")
                )
                OutlinedTextField(
                    value = promoTitle,
                    onValueChange = { promoTitle = it },
                    label = { Text("Etiqueta de la oferta") },
                    placeholder = { Text("Ej. Promo de fin de semana") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("offer_dialog_title_input")
                )
                OutlinedTextField(
                    value = promoValidUntil,
                    onValueChange = { promoValidUntil = it },
                    label = { Text("Válida hasta (opcional)") },
                    placeholder = { Text("Ej. Domingo 8:00 PM") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("offer_dialog_valid_input")
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = BrandTealSoft,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Precio con oferta:",
                            style = MaterialTheme.typography.labelMedium,
                            color = BrandTeal
                        )
                        Text(
                            text = Formatters.formatCurrencyRd(previewPrice),
                            style = MaterialTheme.typography.titleSmall,
                            color = Terracotta,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = DangerRed
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val pct = discountPercentText.toIntOrNull()
                    if (pct == null || pct !in 1..90) {
                        errorMessage = "Ingresa un descuento válido entre 1% y 90%."
                    } else {
                        onSave(pct, promoTitle, promoValidUntil) { msg -> errorMessage = msg }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Terracotta),
                modifier = Modifier.testTag("offer_dialog_save_button")
            ) {
                Text("Publicar oferta")
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (service.hasDiscount) {
                    TextButton(
                        onClick = {
                            onSave(0, null, null) { msg -> errorMessage = msg }
                        },
                        modifier = Modifier.testTag("offer_dialog_remove_button")
                    ) {
                        Text("Quitar", color = DangerRed)
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancelar")
                }
            }
        }
    )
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
