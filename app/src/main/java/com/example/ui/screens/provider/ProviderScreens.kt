package com.example.ui.screens.provider

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.RequestStatus
import com.example.data.local.entity.RequestSummaryItem
import com.example.data.local.entity.ServiceCategory
import com.example.data.local.entity.ServiceWithProvider
import com.example.data.local.entity.UserEntity
import com.example.ui.components.DiscountBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FixFlowBrandTopBar
import com.example.ui.components.FixFlowSubTopBar
import com.example.ui.components.PriceDisplayWithDiscount
import com.example.ui.components.ServiceOfferDialog
import com.example.ui.components.categoryIcon
import com.example.ui.screens.requester.RequestCompactRow
import com.example.ui.screens.requester.RequestFilterTab
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.BrandTealSoft
import com.example.ui.theme.CanvasBackground
import com.example.ui.theme.CardSurface
import com.example.ui.theme.DangerBg
import com.example.ui.theme.DangerRed
import com.example.ui.theme.StatusCompletedBg
import com.example.ui.theme.StatusCompletedText
import com.example.ui.theme.StatusInProgressBg
import com.example.ui.theme.StatusInProgressText
import com.example.ui.theme.StatusPendingBg
import com.example.ui.theme.StatusPendingText
import com.example.ui.theme.Terracotta
import com.example.ui.theme.TerracottaSoft
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.Formatters

@Composable
fun ProviderDashboardScreen(
    user: UserEntity,
    services: List<ServiceWithProvider>,
    requests: List<RequestSummaryItem>,
    unreadNotificationsCount: Int,
    onOpenNotifications: () -> Unit,
    onOpenReceivedRequests: () -> Unit,
    onCreateService: () -> Unit,
    onOpenRequestDetail: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val pendingCount = requests.count { it.statusEnum == RequestStatus.PENDING }
    val inProgressCount = requests.count {
        it.statusEnum == RequestStatus.ACCEPTED || it.statusEnum == RequestStatus.IN_PROGRESS
    }
    val activeServicesCount = services.count { it.active }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasBackground)
    ) {
        FixFlowBrandTopBar(
            roleLabel = "Prestador",
            unreadNotificationsCount = unreadNotificationsCount,
            onOpenNotifications = onOpenNotifications
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Hola, ${Formatters.firstNameOf(user.fullName)}",
                        style = MaterialTheme.typography.titleSmall,
                        color = BrandTeal
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Panel del prestador",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                }
            }

            if (pendingCount > 0) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = StatusPendingBg,
                        border = BorderStroke(1.dp, StatusPendingText.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenReceivedRequests)
                            .testTag("pending_alert_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(StatusPendingText.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsActive,
                                    contentDescription = null,
                                    tint = StatusPendingText
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (pendingCount == 1) {
                                        "Tienes 1 solicitud pendiente"
                                    } else {
                                        "Tienes $pendingCount solicitudes pendientes"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = StatusPendingText
                                )
                                Text(
                                    text = "Toca para responder al solicitante.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = StatusPendingText.copy(alpha = 0.85f)
                                )
                            }
                            Text(
                                text = "Ver",
                                style = MaterialTheme.typography.labelLarge,
                                color = StatusPendingText
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProviderMetricCard(
                        value = pendingCount.toString(),
                        label = "Pendientes",
                        bgColor = StatusPendingBg,
                        accentColor = StatusPendingText,
                        modifier = Modifier.weight(1f)
                    )
                    ProviderMetricCard(
                        value = inProgressCount.toString(),
                        label = "En curso",
                        bgColor = StatusInProgressBg,
                        accentColor = StatusInProgressText,
                        modifier = Modifier.weight(1f)
                    )
                    ProviderMetricCard(
                        value = activeServicesCount.toString(),
                        label = "Activos",
                        bgColor = BrandTealSoft,
                        accentColor = BrandTeal,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Button(
                    onClick = onCreateService,
                    colors = ButtonDefaults.buttonColors(containerColor = Terracotta),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("dashboard_publish_service_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Publicar servicio", style = MaterialTheme.typography.titleSmall)
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Solicitudes recientes",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    TextButton(onClick = onOpenReceivedRequests) {
                        Text("Ver todas", color = BrandTeal)
                    }
                }
            }

            if (requests.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Inbox,
                        title = "Sin solicitudes recibidas",
                        subtitle = "Asegúrate de tener servicios activos en tu catálogo para recibir nuevas solicitudes."
                    )
                }
            } else {
                items(requests.take(4), key = { it.id }) { req ->
                    RequestCompactRow(
                        request = req,
                        showRequesterName = true,
                        onClick = { onOpenRequestDetail(req.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ProviderMetricCard(
    value: String,
    label: String,
    bgColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = bgColor
            ) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge,
                    color = accentColor,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ProviderServicesScreen(
    services: List<ServiceWithProvider>,
    unreadNotificationsCount: Int,
    onOpenNotifications: () -> Unit,
    onToggleActive: (serviceId: String, active: Boolean) -> Unit,
    onEditService: (String) -> Unit,
    onNewService: () -> Unit,
    onSaveServiceOffer: (
        serviceId: String,
        discountPercent: Int,
        promoTitle: String?,
        promoValidUntil: String?,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) -> Unit = { _, _, _, _, _, _ -> },
    modifier: Modifier = Modifier
) {
    var showPromoDialog by remember { mutableStateOf(false) }
    var promoTargetServiceId by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasBackground)
    ) {
        FixFlowBrandTopBar(
            roleLabel = "Prestador",
            unreadNotificationsCount = unreadNotificationsCount,
            onOpenNotifications = onOpenNotifications
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(CardSurface)
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Text(
                text = "Mis servicios",
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Activa o pausa tus servicios en el catálogo en cualquier momento.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            if (services.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = {
                        promoTargetServiceId = null
                        showPromoDialog = true
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Terracotta.copy(alpha = 0.45f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = TerracottaSoft,
                        contentColor = Terracotta
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("create_promotion_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalOffer,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Crear promoción para clientes",
                        style = MaterialTheme.typography.titleSmall
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (services.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Build,
                        title = "Aún no tienes servicios publicados",
                        subtitle = "Crea tu primer servicio técnico para aparecer en el catálogo.",
                        actionLabel = "Nuevo servicio",
                        onAction = onNewService
                    )
                }
            } else {
                items(services, key = { it.id }) { svc ->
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
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(BrandTealSoft),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = categoryIcon(svc.category),
                                            contentDescription = svc.category,
                                            tint = BrandTeal,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = svc.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = svc.category,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                        PriceDisplayWithDiscount(
                                            referencePrice = svc.referencePrice,
                                            discountedPrice = svc.discountedPrice,
                                            hasDiscount = svc.hasDiscount
                                        )
                                    }
                                }

                                Column(
                                    horizontalAlignment = Alignment.End,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (svc.active) StatusCompletedBg else Color(0xFFF1F5F9)
                                    ) {
                                        Text(
                                            text = if (svc.active) "Activo" else "Pausado",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (svc.active) StatusCompletedText else TextSecondary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    if (svc.hasDiscount) {
                                        DiscountBadge(discountPercent = svc.discountPercent)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = svc.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (svc.hasDiscount && !svc.promoTitle.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Oferta activa: ${svc.promoTitle}${svc.promoValidUntil?.let { " • Hasta $it" }.orEmpty()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Terracotta
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Switch(
                                        checked = svc.active,
                                        onCheckedChange = { checked ->
                                            onToggleActive(svc.id, checked)
                                        },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = Color.White,
                                            checkedTrackColor = BrandTeal
                                        ),
                                        modifier = Modifier.testTag("switch_service_${svc.id}")
                                    )
                                    Text(
                                        text = if (svc.active) "Visible" else "Oculto",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextSecondary
                                    )
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            promoTargetServiceId = svc.id
                                            showPromoDialog = true
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, Terracotta.copy(alpha = 0.45f)),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier.testTag("service_promo_button_${svc.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.LocalOffer,
                                            contentDescription = null,
                                            modifier = Modifier.size(15.dp),
                                            tint = Terracotta
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (svc.hasDiscount) "Oferta" else "Promo",
                                            color = Terracotta
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = { onEditService(svc.id) },
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, BorderSubtle),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier.testTag("edit_service_${svc.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Edit,
                                            contentDescription = null,
                                            modifier = Modifier.size(15.dp),
                                            tint = BrandTeal
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Editar", color = BrandTeal)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(CardSurface)
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Button(
                onClick = onNewService,
                colors = ButtonDefaults.buttonColors(containerColor = Terracotta),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("new_service_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Nuevo servicio", style = MaterialTheme.typography.titleSmall)
            }
        }
    }

    if (showPromoDialog && services.isNotEmpty()) {
        ServiceOfferDialog(
            services = services,
            initialServiceId = promoTargetServiceId,
            allowServiceSelection = promoTargetServiceId == null,
            onDismiss = {
                showPromoDialog = false
                promoTargetServiceId = null
            },
            onSave = { serviceId, discountPct, title, validUntil, onError ->
                onSaveServiceOffer(
                    serviceId,
                    discountPct,
                    title,
                    validUntil,
                    {
                        showPromoDialog = false
                        promoTargetServiceId = null
                    },
                    onError
                )
            }
        )
    }
}

@Composable
fun ServiceEditorScreen(
    existingService: ServiceWithProvider?,
    isBusy: Boolean,
    onCancel: () -> Unit,
    onSave: (
        editingId: String?,
        title: String,
        description: String,
        category: String,
        price: Double,
        isActive: Boolean,
        discountPercent: Int,
        promoTitle: String?,
        promoValidUntil: String?,
        onError: (String) -> Unit
    ) -> Unit
) {
    val isEdit = existingService != null
    var title by rememberSaveable(existingService?.id) {
        mutableStateOf(existingService?.title.orEmpty())
    }
    var category by rememberSaveable(existingService?.id) {
        mutableStateOf(existingService?.category ?: ServiceCategory.CLIMATIZACION.label)
    }
    var priceText by rememberSaveable(existingService?.id) {
        mutableStateOf(
            existingService?.referencePrice?.takeIf { it > 0 }?.toInt()?.toString().orEmpty()
        )
    }
    var description by rememberSaveable(existingService?.id) {
        mutableStateOf(existingService?.description.orEmpty())
    }
    var isActive by rememberSaveable(existingService?.id) {
        mutableStateOf(existingService?.active ?: true)
    }
    var hasPromo by rememberSaveable(existingService?.id) {
        mutableStateOf((existingService?.discountPercent ?: 0) > 0)
    }
    var discountPercent by rememberSaveable(existingService?.id) {
        mutableIntStateOf(existingService?.discountPercent?.takeIf { it > 0 } ?: 15)
    }
    var promoTitle by rememberSaveable(existingService?.id) {
        mutableStateOf(existingService?.promoTitle.orEmpty())
    }
    var promoValidUntil by rememberSaveable(existingService?.id) {
        mutableStateOf(existingService?.promoValidUntil.orEmpty())
    }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBackground)
    ) {
        FixFlowSubTopBar(
            title = if (isEdit) "Editar servicio" else "Nuevo servicio",
            onBack = onCancel,
            roleBadge = "Prestador"
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            if (it.length <= 120) {
                                title = it
                                errorMessage = null
                            }
                        },
                        label = { Text("Título del servicio") },
                        placeholder = { Text("Ej. Reparación de aire acondicionado") },
                        supportingText = {
                            Text(
                                text = "${title.length}/120",
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.End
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
                            .testTag("editor_title_input")
                    )

                    Text(
                        text = "Categoría",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ServiceCategory.allLabels) { cat ->
                            val selected = category == cat
                            FilterChip(
                                selected = selected,
                                onClick = { category = cat },
                                label = { Text(cat, style = MaterialTheme.typography.labelMedium) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BrandTeal,
                                    selectedLabelColor = Color.White,
                                    containerColor = CanvasBackground,
                                    labelColor = TextSecondary
                                ),
                                shape = RoundedCornerShape(999.dp)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { input ->
                            if (input.all { it.isDigit() || it == '.' }) {
                                priceText = input
                                errorMessage = null
                            }
                        },
                        label = { Text("Tarifa referencial (RD$)") },
                        placeholder = { Text("Ej. 1500") },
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
                            .testTag("editor_price_input")
                    )

                    OutlinedTextField(
                        value = description,
                        onValueChange = {
                            description = it
                            errorMessage = null
                        },
                        label = { Text("Descripción completa") },
                        placeholder = { Text("Explica qué incluye el servicio, diagnóstico, alcance...") },
                        minLines = 4,
                        maxLines = 7,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrandTeal,
                            unfocusedBorderColor = BorderSubtle
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("editor_description_input")
                    )

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CanvasBackground,
                        border = BorderStroke(1.dp, BorderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Servicio activo",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Visible en el catálogo para que solicitantes puedan pedirlo.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            Switch(
                                checked = isActive,
                                onCheckedChange = { isActive = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = BrandTeal
                                ),
                                modifier = Modifier.testTag("editor_active_switch")
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (hasPromo) TerracottaSoft else CanvasBackground,
                        border = BorderStroke(1.dp, if (hasPromo) Terracotta.copy(alpha = 0.35f) else BorderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalOffer,
                                        contentDescription = null,
                                        tint = Terracotta
                                    )
                                    Column {
                                        Text(
                                            text = "Incluir oferta promocional",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = "Destaca el servicio en el inicio del cliente.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                }
                                Switch(
                                    checked = hasPromo,
                                    onCheckedChange = { hasPromo = it },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = Terracotta
                                    ),
                                    modifier = Modifier.testTag("editor_promo_switch")
                                )
                            }

                            if (hasPromo) {
                                Text(
                                    text = "Porcentaje de descuento",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TextPrimary
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(listOf(10, 15, 20, 25, 30)) { pct ->
                                        val selected = discountPercent == pct
                                        FilterChip(
                                            selected = selected,
                                            onClick = { discountPercent = pct },
                                            label = { Text("$pct% OFF") },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = Terracotta,
                                                selectedLabelColor = Color.White,
                                                containerColor = CardSurface,
                                                labelColor = TextPrimary
                                            )
                                        )
                                    }
                                }
                                OutlinedTextField(
                                    value = promoTitle,
                                    onValueChange = { promoTitle = it },
                                    label = { Text("Título de la oferta") },
                                    placeholder = { Text("Ej. Promo de temporada") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("editor_promo_title_input")
                                )
                                OutlinedTextField(
                                    value = promoValidUntil,
                                    onValueChange = { promoValidUntil = it },
                                    label = { Text("Vigencia (opcional)") },
                                    placeholder = { Text("Ej. 30 de este mes") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("editor_promo_valid_input")
                                )
                            }
                        }
                    }

                    if (errorMessage != null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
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
        }

        Surface(
            color = CardSurface,
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onCancel,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("editor_cancel_button")
                ) {
                    Text("Cancelar", color = TextPrimary)
                }
                Button(
                    onClick = {
                        val parsedPrice = priceText.toDoubleOrNull() ?: 0.0
                        onSave(
                            existingService?.id,
                            title,
                            description,
                            category,
                            parsedPrice,
                            isActive,
                            if (hasPromo) discountPercent else 0,
                            if (hasPromo) promoTitle else null,
                            if (hasPromo) promoValidUntil else null
                        ) { msg -> errorMessage = msg }
                    },
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = BrandTeal),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("editor_save_button")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Guardar", style = MaterialTheme.typography.titleSmall)
                    }
                }
            }
        }
    }
}

@Composable
fun ProviderRequestsScreen(
    requests: List<RequestSummaryItem>,
    unreadNotificationsCount: Int,
    onOpenNotifications: () -> Unit,
    onOpenRequestDetail: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by rememberSaveable { mutableStateOf(RequestFilterTab.ALL) }
    val pendingCount = requests.count { it.statusEnum == RequestStatus.PENDING }

    val filtered = remember(requests, selectedTab) {
        requests.filter { item ->
            when (selectedTab) {
                RequestFilterTab.ALL -> true
                RequestFilterTab.PENDING -> item.statusEnum == RequestStatus.PENDING
                RequestFilterTab.ACTIVE -> item.statusEnum == RequestStatus.ACCEPTED ||
                    item.statusEnum == RequestStatus.IN_PROGRESS
                RequestFilterTab.FINISHED -> item.statusEnum.isTerminal
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasBackground)
    ) {
        FixFlowBrandTopBar(
            roleLabel = "Prestador",
            unreadNotificationsCount = unreadNotificationsCount,
            onOpenNotifications = onOpenNotifications
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(CardSurface)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Solicitudes recibidas",
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (pendingCount > 0) StatusPendingBg else BrandTealSoft,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (pendingCount > 0) {
                            "$pendingCount solicitudes pendientes de respuesta"
                        } else {
                            "No tienes solicitudes pendientes por responder"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = if (pendingCount > 0) StatusPendingText else BrandTeal
                    )
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(RequestFilterTab.entries) { tab ->
                    val selected = selectedTab == tab
                    FilterChip(
                        selected = selected,
                        onClick = { selectedTab = tab },
                        label = { Text(tab.label, style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrandTeal,
                            selectedLabelColor = Color.White,
                            containerColor = CanvasBackground,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = BorderSubtle
                        ),
                        shape = RoundedCornerShape(999.dp)
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (filtered.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Inbox,
                        title = "Sin solicitudes en esta vista",
                        subtitle = "Las nuevas solicitudes de clientes para tus servicios aparecerán aquí."
                    )
                }
            } else {
                items(filtered, key = { it.id }) { req ->
                    RequestCompactRow(
                        request = req,
                        showRequesterName = true,
                        onClick = { onOpenRequestDetail(req.id) }
                    )
                }
            }
        }
    }
}
