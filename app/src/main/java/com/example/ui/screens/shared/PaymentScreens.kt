package com.example.ui.screens.shared

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.PaymentMethod
import com.example.data.local.entity.PaymentStatus
import com.example.data.local.entity.RequestSummaryItem
import com.example.data.local.entity.UserEntity
import com.example.data.local.entity.UserRole
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FixFlowSubTopBar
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
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.Terracotta
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.util.Formatters

@Composable
fun PaymentMethodScreen(
    request: RequestSummaryItem?,
    isBusy: Boolean,
    onBack: () -> Unit,
    onConfirmPaymentMethod: (
        method: PaymentMethod,
        reference: String?,
        onError: (String) -> Unit
    ) -> Unit
) {
    var selectedMethod by rememberSaveable { mutableStateOf(PaymentMethod.CASH) }
    var referenceText by rememberSaveable { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBackground)
    ) {
        FixFlowSubTopBar(
            title = "Método de pago",
            onBack = onBack,
            roleBadge = "Solicitante"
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
                    title = "Solicitud no encontrada",
                    subtitle = "No pudimos cargar la información de pago de esta solicitud."
                )
            }
            return
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Service + Amount Summary Card (Stitch Screen 15)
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
                                text = request.folio,
                                style = MaterialTheme.typography.labelLarge,
                                color = BrandTeal,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = StatusCompletedBg
                            ) {
                                Text(
                                    text = "Servicio completado",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StatusCompletedText,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Text(
                            text = request.serviceTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "Prestador: ${request.providerName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(BorderSubtle)
                        )

                        if (request.effectiveAmount != request.referencePrice || !request.amountNote.isNullOrBlank()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Tarifa base referencial",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                Text(
                                    text = Formatters.formatCurrencyRd(request.referencePrice),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            if (!request.amountNote.isNullOrBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = BrandTealSoft,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Detalle de ajuste: ${request.amountNote}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = BrandTeal,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Total a pagar",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                            Text(
                                text = Formatters.formatCurrencyRd(request.effectiveAmount),
                                style = MaterialTheme.typography.headlineSmall,
                                color = BrandTeal,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Text(
                    text = "Elige cómo realizar el pago",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )

                PaymentMethodOptionCard(
                    icon = Icons.Rounded.Payments,
                    method = PaymentMethod.CASH,
                    selected = selectedMethod == PaymentMethod.CASH,
                    onClick = {
                        selectedMethod = PaymentMethod.CASH
                        errorMessage = null
                    },
                    testTag = "payment_method_cash"
                )

                PaymentMethodOptionCard(
                    icon = Icons.Rounded.AccountBalance,
                    method = PaymentMethod.BANK_TRANSFER,
                    selected = selectedMethod == PaymentMethod.BANK_TRANSFER,
                    onClick = {
                        selectedMethod = PaymentMethod.BANK_TRANSFER
                        errorMessage = null
                    },
                    testTag = "payment_method_transfer"
                )

                PaymentMethodOptionCard(
                    icon = Icons.Rounded.CreditCard,
                    method = PaymentMethod.CARD,
                    selected = selectedMethod == PaymentMethod.CARD,
                    onClick = {
                        selectedMethod = PaymentMethod.CARD
                        errorMessage = null
                    },
                    testTag = "payment_method_card"
                )

                AnimatedVisibility(
                    visible = selectedMethod == PaymentMethod.BANK_TRANSFER || selectedMethod == PaymentMethod.CARD
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = CardSurface,
                        border = BorderStroke(1.dp, BorderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (selectedMethod == PaymentMethod.BANK_TRANSFER) {
                                    "Referencia de transferencia"
                                } else {
                                    "Referencia de pago con tarjeta"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                            OutlinedTextField(
                                value = referenceText,
                                onValueChange = {
                                    referenceText = it
                                    errorMessage = null
                                },
                                label = {
                                    Text(
                                        if (selectedMethod == PaymentMethod.BANK_TRANSFER) {
                                            "Número de comprobante o referencia *"
                                        } else {
                                            "Últimos 4 dígitos y autorización *"
                                        }
                                    )
                                },
                                placeholder = {
                                    Text(
                                        if (selectedMethod == PaymentMethod.BANK_TRANSFER) {
                                            "Ej. TRF-894210"
                                        } else {
                                            "Ej. VISA •••• 4521 - AUT 8832"
                                        }
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = BrandTeal,
                                    unfocusedBorderColor = BorderSubtle
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("payment_reference_input")
                            )
                        }
                    }
                }

                if (errorMessage != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = DangerBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMessage!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = DangerRed,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }

        Surface(
            color = CardSurface,
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Button(
                    onClick = {
                        onConfirmPaymentMethod(
                            selectedMethod,
                            referenceText.takeIf { selectedMethod != PaymentMethod.CASH }
                        ) { msg -> errorMessage = msg }
                    },
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = Terracotta),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("confirm_payment_method_button")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Confirmar método de pago", style = MaterialTheme.typography.titleSmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun PaymentMethodOptionCard(
    icon: ImageVector,
    method: PaymentMethod,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) BrandTealSoft else CardSurface,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) BrandTeal else BorderSubtle
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (selected) BrandTeal else CanvasBackground),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = method.title,
                    tint = if (selected) Color.White else BrandTeal,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = method.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = method.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            RadioButton(
                selected = selected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(selectedColor = BrandTeal)
            )
        }
    }
}

@Composable
fun PaymentConfirmationScreen(
    currentUser: UserEntity,
    request: RequestSummaryItem?,
    isBusy: Boolean,
    onBack: () -> Unit,
    onUpdateAmount: (newAmount: Double, note: String?, onError: (String) -> Unit) -> Unit,
    onConfirmPaymentReceived: (adjustedAmount: Double?, note: String?, onError: (String) -> Unit) -> Unit
) {
    val role = UserRole.fromDb(currentUser.role)
    val isProviderOwner = request != null &&
        role == UserRole.SERVICE_PROVIDER &&
        request.providerId == currentUser.id

    var showAmountEditor by rememberSaveable { mutableStateOf(false) }
    var editedAmountText by rememberSaveable(request?.id, request?.effectiveAmount) {
        mutableStateOf(request?.effectiveAmount?.toInt()?.toString().orEmpty())
    }
    var editedAmountNote by rememberSaveable(request?.id, request?.amountNote) {
        mutableStateOf(request?.amountNote.orEmpty())
    }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showConfirmDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBackground)
    ) {
        FixFlowSubTopBar(
            title = "Estado del pago",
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
                    title = "Pago no disponible",
                    subtitle = "No tienes acceso a la información de pago de esta solicitud."
                )
            }
            return
        }

        val paymentStatus = request.paymentStatusEnum
        val paymentMethod = request.paymentMethodEnum

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Hero Status & Amount Card (Stitch Screen 16)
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
                        val (iconBg, iconTint, pillBg, pillText, pillLabel) = when (paymentStatus) {
                            PaymentStatus.CONFIRMED -> Quintuple(
                                StatusCompletedBg,
                                StatusCompletedText,
                                StatusCompletedBg,
                                StatusCompletedText,
                                "Pago confirmado"
                            )
                            PaymentStatus.SUBMITTED -> Quintuple(
                                StatusPendingBg,
                                StatusPendingText,
                                StatusPendingBg,
                                StatusPendingText,
                                "Por confirmar"
                            )
                            PaymentStatus.UNPAID -> Quintuple(
                                SurfaceMuted,
                                TextSecondary,
                                SurfaceMuted,
                                TextSecondary,
                                "Pendiente de pago"
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(iconBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (paymentStatus == PaymentStatus.CONFIRMED) {
                                    Icons.Rounded.CheckCircle
                                } else {
                                    Icons.Rounded.HourglassTop
                                },
                                contentDescription = pillLabel,
                                tint = iconTint,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = pillBg
                        ) {
                            Text(
                                text = pillLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = pillText,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = Formatters.formatCurrencyRd(request.effectiveAmount),
                            style = MaterialTheme.typography.displaySmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        val timestampText = request.paymentConfirmedAt ?: request.paymentSubmittedAt
                        if (!timestampText.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = Formatters.formatDateTime(timestampText),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextTertiary,
                                textAlign = TextAlign.Center
                            )
                        }
                        if (!request.amountNote.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = BrandTealSoft
                            ) {
                                Text(
                                    text = request.amountNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BrandTeal,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                // Details Card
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
                        DetailKeyValueRow("Folio", request.folio)
                        DetailKeyValueRow("Método elegido", paymentMethod?.title ?: "Aún sin seleccionar")
                        DetailKeyValueRow("Referencia", request.paymentReference ?: "—")
                        DetailKeyValueRow("Servicio", request.serviceTitle)
                        DetailKeyValueRow(
                            label = if (isProviderOwner) "Cliente (Solicitante)" else "Prestador",
                            value = if (isProviderOwner) request.requesterName else request.providerName
                        )
                        DetailKeyValueRow(
                            label = "Tarifa base",
                            value = Formatters.formatCurrencyRd(request.referencePrice)
                        )
                    }
                }

                // Provider Extra Amount Modification Panel (when not yet confirmed)
                if (isProviderOwner && paymentStatus != PaymentStatus.CONFIRMED) {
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
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "¿Hubo trabajo o repuesto extra?",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "Modifica la cantidad final antes de confirmar el pago.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                                TextButton(
                                    onClick = { showAmountEditor = !showAmountEditor },
                                    modifier = Modifier.testTag("toggle_edit_amount_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = BrandTeal
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (showAmountEditor) "Ocultar" else "Modificar",
                                        color = BrandTeal
                                    )
                                }
                            }

                            AnimatedVisibility(visible = showAmountEditor) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedTextField(
                                        value = editedAmountText,
                                        onValueChange = { input ->
                                            if (input.all { it.isDigit() || it == '.' }) {
                                                editedAmountText = input
                                                errorMessage = null
                                            }
                                        },
                                        label = { Text("Monto final (RD$)") },
                                        prefix = { Text("RD$ ") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = BrandTeal,
                                            unfocusedBorderColor = BorderSubtle
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("edit_amount_input")
                                    )
                                    OutlinedTextField(
                                        value = editedAmountNote,
                                        onValueChange = {
                                            editedAmountNote = it
                                            errorMessage = null
                                        },
                                        label = { Text("Motivo del ajuste / trabajo extra") },
                                        placeholder = { Text("Ej. Cambio de válvula adicional y sellador") },
                                        minLines = 2,
                                        maxLines = 3,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = BrandTeal,
                                            unfocusedBorderColor = BorderSubtle
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("edit_amount_note_input")
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            val parsed = editedAmountText.toDoubleOrNull()
                                            if (parsed == null || parsed <= 0.0) {
                                                errorMessage = "Ingresa un monto válido mayor a 0."
                                            } else {
                                                onUpdateAmount(parsed, editedAmountNote) { msg ->
                                                    errorMessage = msg
                                                }
                                                showAmountEditor = false
                                            }
                                        },
                                        enabled = !isBusy,
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, BrandTeal),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("save_adjusted_amount_button")
                                    ) {
                                        Text("Guardar nuevo monto", color = BrandTeal)
                                    }
                                }
                            }
                        }
                    }
                }

                if (errorMessage != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = DangerBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMessage!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = DangerRed,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                // Registro del cierre (3-step checklist matching Stitch Screen 16)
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
                            text = "Registro del cierre",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        ClosureChecklistItem(
                            done = true,
                            title = "Servicio completado",
                            subtitle = "Trabajo técnico finalizado y verificado"
                        )
                        ClosureChecklistItem(
                            done = paymentStatus != PaymentStatus.UNPAID,
                            title = if (paymentMethod != null) {
                                "Pago registrado por cliente (${paymentMethod.title})"
                            } else {
                                "Pago registrado por cliente"
                            },
                            subtitle = request.paymentSubmittedAt?.let { Formatters.formatDateTime(it) }
                                ?: "En espera de que el solicitante seleccione método de pago"
                        )
                        ClosureChecklistItem(
                            done = paymentStatus == PaymentStatus.CONFIRMED,
                            title = "Pago confirmado por técnico",
                            subtitle = request.paymentConfirmedAt?.let { Formatters.formatDateTime(it) }
                                ?: "Pendiente de confirmación de recepción por el prestador"
                        )
                    }
                }
            }
        }

        Surface(
            color = CardSurface,
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (isProviderOwner && paymentStatus == PaymentStatus.SUBMITTED) {
                    Button(
                        onClick = { showConfirmDialog = true },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = StatusCompletedText),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("provider_confirm_payment_button")
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Confirmar pago recibido", style = MaterialTheme.typography.titleSmall)
                        }
                    }
                }

                Button(
                    onClick = onBack,
                    colors = ButtonDefaults.buttonColors(containerColor = BrandTeal),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("payment_back_to_detail_button")
                ) {
                    Text("Volver al detalle", style = MaterialTheme.typography.titleSmall)
                }
            }
        }
    }

    if (showConfirmDialog && request != null) {
        val parsedAmount = editedAmountText.toDoubleOrNull()?.takeIf { it > 0.0 } ?: request.effectiveAmount
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = { Text("Confirmar pago recibido", style = MaterialTheme.typography.titleMedium) },
            text = {
                Text(
                    "¿Confirmas la recepción de ${Formatters.formatCurrencyRd(parsedAmount)} mediante ${request.paymentMethodEnum?.title ?: "el método elegido"}?",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmDialog = false
                        onConfirmPaymentReceived(parsedAmount, editedAmountNote) { msg ->
                            errorMessage = msg
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusCompletedText)
                ) {
                    Text("Sí, confirmar pago")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun EditAmountDialog(
    currentAmount: Double,
    currentNote: String?,
    referencePrice: Double,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSave: (newAmount: Double, note: String?, onError: (String) -> Unit) -> Unit
) {
    var amountText by rememberSaveable { mutableStateOf(currentAmount.toInt().toString()) }
    var noteText by rememberSaveable { mutableStateOf(currentNote.orEmpty()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Modificar monto del servicio", style = MaterialTheme.typography.titleMedium) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Tarifa base: ${Formatters.formatCurrencyRd(referencePrice)}. Ajusta la cantidad si realizaste trabajo o repuestos adicionales.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { input ->
                        if (input.all { it.isDigit() || it == '.' }) {
                            amountText = input
                            errorMessage = null
                        }
                    },
                    label = { Text("Monto total (RD$)") },
                    prefix = { Text("RD$ ") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_amount_input")
                )
                OutlinedTextField(
                    value = noteText,
                    onValueChange = {
                        noteText = it
                        errorMessage = null
                    },
                    label = { Text("Detalle del extra o ajuste") },
                    placeholder = { Text("Ej. Repuesto adicional o mano de obra extra") },
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_amount_note_input")
                )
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
                    val parsed = amountText.toDoubleOrNull()
                    if (parsed == null || parsed <= 0.0) {
                        errorMessage = "Ingresa un monto válido mayor a 0."
                    } else {
                        onSave(parsed, noteText) { msg -> errorMessage = msg }
                    }
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = BrandTeal),
                modifier = Modifier.testTag("dialog_save_amount_button")
            ) {
                Text("Guardar monto")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
private fun DetailKeyValueRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = TextPrimary,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun ClosureChecklistItem(
    done: Boolean,
    title: String,
    subtitle: String
) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (done) StatusCompletedText else TextTertiary,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(18.dp)
        )
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = if (done) TextPrimary else TextSecondary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextTertiary
            )
        }
    }
}

private data class Quintuple<A, B, C, D, E>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D,
    val fifth: E
)
