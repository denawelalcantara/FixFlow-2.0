package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.ElectricalServices
import androidx.compose.material.icons.rounded.Kitchen
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Plumbing
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.entity.AppNotificationEntity
import com.example.data.local.entity.RequestStatus
import com.example.data.local.entity.ServiceCategory
import com.example.data.local.entity.ServiceWithProvider
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.BrandTealSoft
import com.example.ui.theme.CanvasBackground
import com.example.ui.theme.CardSurface
import com.example.ui.theme.DangerBg
import com.example.ui.theme.DangerRed
import com.example.ui.theme.StatusAcceptedBg
import com.example.ui.theme.StatusAcceptedText
import com.example.ui.theme.StatusClosedBg
import com.example.ui.theme.StatusClosedText
import com.example.ui.theme.StatusCompletedBg
import com.example.ui.theme.StatusCompletedText
import com.example.ui.theme.StatusInProgressBg
import com.example.ui.theme.StatusInProgressText
import com.example.ui.theme.StatusPendingBg
import com.example.ui.theme.StatusPendingText
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.Terracotta
import com.example.ui.theme.TerracottaSoft
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.util.Formatters

@Composable
fun FixFlowBrandTopBar(
    roleLabel: String,
    unreadNotificationsCount: Int = 0,
    onOpenNotifications: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        color = CardSurface,
        shadowElevation = 0.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(BrandTeal),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Build,
                            contentDescription = "FixFlow",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = "FixFlow",
                        style = MaterialTheme.typography.titleLarge,
                        color = BrandTeal,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (onOpenNotifications != null) {
                        IconButton(
                            onClick = onOpenNotifications,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("top_notifications_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (unreadNotificationsCount > 0) {
                                        Badge(
                                            containerColor = Terracotta,
                                            contentColor = Color.White
                                        ) {
                                            Text(
                                                text = if (unreadNotificationsCount > 9) "9+" else "$unreadNotificationsCount",
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = if (unreadNotificationsCount > 0) {
                                        Icons.Rounded.Notifications
                                    } else {
                                        Icons.Rounded.NotificationsNone
                                    },
                                    contentDescription = "Notificaciones",
                                    tint = BrandTeal
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = BrandTealSoft,
                        border = BorderStroke(1.dp, BrandTeal.copy(alpha = 0.15f))
                    ) {
                        Text(
                            text = roleLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = BrandTeal,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(BorderSubtle)
            )
        }
    }
}

@Composable
fun DiscountBadge(
    discountPercent: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = Terracotta,
        modifier = modifier
    ) {
        Text(
            text = "-$discountPercent% OFF",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun PriceDisplayWithDiscount(
    referencePrice: Double,
    discountedPrice: Double,
    hasDiscount: Boolean,
    accentColor: Color = BrandTeal
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (hasDiscount) {
            Text(
                text = Formatters.formatCurrencyRd(referencePrice),
                style = MaterialTheme.typography.bodySmall.copy(
                    textDecoration = TextDecoration.LineThrough
                ),
                color = TextTertiary
            )
        }
        Text(
            text = Formatters.formatCurrencyRd(if (hasDiscount) discountedPrice else referencePrice),
            style = MaterialTheme.typography.labelLarge,
            color = if (hasDiscount) Terracotta else accentColor,
            fontWeight = FontWeight.Bold
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsBottomSheet(
    notifications: List<AppNotificationEntity>,
    onDismiss: () -> Unit,
    onMarkAllRead: () -> Unit,
    onNotificationClick: (AppNotificationEntity) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = CardSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Notificaciones",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary
                )
                if (notifications.any { it.isRead == 0 }) {
                    TextButton(onClick = onMarkAllRead) {
                        Text("Marcar leídas", color = BrandTeal)
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))

            if (notifications.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Rounded.NotificationsNone,
                    title = "Sin notificaciones",
                    subtitle = "Tus avisos de solicitudes, pagos y ofertas aparecerán aquí."
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp),
                    contentPadding = PaddingValues(vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(notifications, key = { it.id }) { item ->
                        val unread = item.isRead == 0
                        val icon = when (item.type) {
                            "PROMO" -> Icons.Rounded.LocalOffer
                            "PAYMENT" -> Icons.Rounded.Payments
                            else -> Icons.Rounded.Notifications
                        }
                        val iconBg = when (item.type) {
                            "PROMO" -> TerracottaSoft
                            "PAYMENT" -> StatusCompletedBg
                            else -> BrandTealSoft
                        }
                        val iconTint = when (item.type) {
                            "PROMO" -> Terracotta
                            "PAYMENT" -> StatusCompletedText
                            else -> BrandTeal
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (unread) BrandTealSoft.copy(alpha = 0.45f) else CanvasBackground,
                            border = BorderStroke(
                                1.dp,
                                if (unread) BrandTeal.copy(alpha = 0.25f) else BorderSubtle
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNotificationClick(item) }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(iconBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = iconTint,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = TextPrimary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (unread) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(Terracotta)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = item.body,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = Formatters.formatDateTime(item.createdAt),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextTertiary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FixFlowSubTopBar(
    title: String,
    onBack: () -> Unit,
    roleBadge: String? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        color = CardSurface,
        modifier = modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Volver",
                        tint = TextPrimary
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (roleBadge != null) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = BrandTealSoft,
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text(
                            text = roleBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = BrandTeal,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(BorderSubtle)
            )
        }
    }
}

@Composable
fun StatusBadge(
    status: RequestStatus,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (status) {
        RequestStatus.PENDING -> StatusPendingBg to StatusPendingText
        RequestStatus.ACCEPTED -> StatusAcceptedBg to StatusAcceptedText
        RequestStatus.IN_PROGRESS -> StatusInProgressBg to StatusInProgressText
        RequestStatus.COMPLETED -> StatusCompletedBg to StatusCompletedText
        RequestStatus.REJECTED, RequestStatus.CANCELLED -> StatusClosedBg to StatusClosedText
    }
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = bg,
        modifier = modifier
    ) {
        Text(
            text = status.displayLabel,
            style = MaterialTheme.typography.labelMedium,
            color = fg,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun InitialsAvatar(
    fullName: String,
    size: Dp = 44.dp,
    bgColor: Color = BrandTealSoft,
    textColor: Color = BrandTeal,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(bgColor),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = Formatters.initialsOf(fullName),
            style = if (size >= 60.dp) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.labelLarge,
            color = textColor,
            fontWeight = FontWeight.Bold
        )
    }
}

fun categoryIcon(category: String): ImageVector = when (category) {
    ServiceCategory.CLIMATIZACION.label -> Icons.Rounded.AcUnit
    ServiceCategory.ELECTRICIDAD.label -> Icons.Rounded.ElectricalServices
    ServiceCategory.COMPUTO.label -> Icons.Rounded.Computer
    ServiceCategory.PLOMERIA.label -> Icons.Rounded.Plumbing
    ServiceCategory.ELECTRODOMESTICOS.label -> Icons.Rounded.Kitchen
    else -> Icons.Rounded.Build
}

@DrawableRes
fun serviceHeroDrawable(category: String): Int = when (category) {
    ServiceCategory.CLIMATIZACION.label -> R.drawable.img_service_ac_1797267226691
    ServiceCategory.ELECTRICIDAD.label -> R.drawable.img_service_electric_1797267227617
    ServiceCategory.COMPUTO.label -> R.drawable.img_service_computer_1797267226545
    else -> R.drawable.img_service_plumbing_1797267227953
}

@Composable
fun RequestProgressStepper(
    currentStatus: RequestStatus,
    modifier: Modifier = Modifier
) {
    if (currentStatus == RequestStatus.REJECTED || currentStatus == RequestStatus.CANCELLED) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (currentStatus == RequestStatus.REJECTED) DangerBg else StatusClosedBg,
            border = BorderStroke(
                1.dp,
                if (currentStatus == RequestStatus.REJECTED) DangerRed.copy(alpha = 0.25f) else BorderSubtle
            ),
            modifier = modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatusBadge(status = currentStatus)
                Text(
                    text = if (currentStatus == RequestStatus.REJECTED) {
                        "Esta solicitud fue rechazada por el prestador. Puedes explorar otros servicios activos."
                    } else {
                        "Esta solicitud fue cancelada por el solicitante y su flujo quedó cerrado."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (currentStatus == RequestStatus.REJECTED) DangerRed else TextSecondary
                )
            }
        }
        return
    }

    val steps = listOf(
        RequestStatus.PENDING to "Pendiente",
        RequestStatus.ACCEPTED to "Aceptada",
        RequestStatus.IN_PROGRESS to "En progreso",
        RequestStatus.COMPLETED to "Completada"
    )
    val currentIndex = steps.indexOfFirst { it.first == currentStatus }.coerceAtLeast(0)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                steps.forEachIndexed { index, (_, label) ->
                    val reached = index <= currentIndex
                    val isCurrent = index == currentIndex
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        currentStatus == RequestStatus.COMPLETED -> StatusCompletedText
                                        reached -> BrandTeal
                                        else -> SurfaceMuted
                                    }
                                )
                                .border(
                                    width = if (isCurrent) 2.dp else 0.dp,
                                    color = if (isCurrent) BrandTeal.copy(alpha = 0.25f) else Color.Transparent,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (index < currentIndex || currentStatus == RequestStatus.COMPLETED) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = label,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            } else {
                                Text(
                                    text = "${index + 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (reached) Color.White else TextTertiary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (reached) TextPrimary else TextTertiary,
                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (index < steps.lastIndex) {
                        Box(
                            modifier = Modifier
                                .width(18.dp)
                                .height(2.dp)
                                .padding(bottom = 18.dp)
                                .background(if (index < currentIndex) BrandTeal else BorderSubtle)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(BrandTealSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = BrandTeal,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = onAction,
                    colors = ButtonDefaults.buttonColors(containerColor = Terracotta),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("empty_state_action_button")
                ) {
                    Text(actionLabel, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
fun SkeletonServiceCard(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "skeleton")
    val alpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(
            animation = tween(750),
            repeatMode = RepeatMode.Reverse
        ),
        label = "skeleton_alpha"
    )
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.55f)
                    .height(18.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(BorderSubtle.copy(alpha = alpha))
            )
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(BorderSubtle.copy(alpha = alpha))
            )
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.75f)
                    .height(14.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(BorderSubtle.copy(alpha = alpha))
            )
        }
    }
}

@Composable
fun ServiceOfferDialog(
    services: List<ServiceWithProvider>,
    initialServiceId: String? = null,
    allowServiceSelection: Boolean = false,
    onDismiss: () -> Unit,
    onSave: (
        serviceId: String,
        discountPercent: Int,
        promoTitle: String?,
        promoValidUntil: String?,
        onError: (String) -> Unit
    ) -> Unit
) {
    if (services.isEmpty()) return

    var selectedServiceId by remember(initialServiceId, services) {
        mutableStateOf(
            services.firstOrNull { it.id == initialServiceId }?.id ?: services.first().id
        )
    }
    val selectedService = services.firstOrNull { it.id == selectedServiceId } ?: services.first()

    var discountPercentText by remember(selectedService.id) {
        mutableStateOf(
            if (selectedService.discountPercent > 0) selectedService.discountPercent.toString() else "15"
        )
    }
    var selectedPreset by remember(selectedService.id) {
        mutableIntStateOf(selectedService.discountPercent.takeIf { it > 0 } ?: 15)
    }
    var promoTitle by remember(selectedService.id) {
        mutableStateOf(selectedService.promoTitle.orEmpty())
    }
    var promoValidUntil by remember(selectedService.id) {
        mutableStateOf(selectedService.promoValidUntil.orEmpty())
    }
    var errorMessage by remember(selectedService.id) { mutableStateOf<String?>(null) }

    val parsedPercent = discountPercentText.toIntOrNull() ?: 0
    val previewPrice = if (parsedPercent in 1..90) {
        selectedService.referencePrice * (1.0 - parsedPercent / 100.0)
    } else {
        selectedService.referencePrice
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (allowServiceSelection && services.size > 1) {
                    "Crear promoción para clientes"
                } else {
                    "Promoción en ${selectedService.title}"
                },
                style = MaterialTheme.typography.titleMedium
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (allowServiceSelection && services.size > 1) {
                    Text(
                        text = "Elige el servicio que tendrá descuento:",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(services, key = { it.id }) { svc ->
                            val selected = svc.id == selectedService.id
                            FilterChip(
                                selected = selected,
                                onClick = { selectedServiceId = svc.id },
                                label = {
                                    Text(
                                        text = svc.title,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BrandTeal,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }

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
                    label = { Text("Etiqueta de la promoción") },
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
                        onSave(selectedService.id, pct, promoTitle, promoValidUntil) { msg ->
                            errorMessage = msg
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Terracotta),
                modifier = Modifier.testTag("offer_dialog_save_button")
            ) {
                Text("Publicar promoción")
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (selectedService.hasDiscount) {
                    TextButton(
                        onClick = {
                            onSave(selectedService.id, 0, null, null) { msg ->
                                errorMessage = msg
                            }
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

