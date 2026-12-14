package com.example.ui.screens.requester

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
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
import com.example.ui.components.InitialsAvatar
import com.example.ui.components.PriceDisplayWithDiscount
import com.example.ui.components.StatusBadge
import com.example.ui.components.categoryIcon
import com.example.ui.components.serviceHeroDrawable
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
fun RequesterHomeScreen(
    user: UserEntity,
    services: List<ServiceWithProvider>,
    requests: List<RequestSummaryItem>,
    unreadNotificationsCount: Int,
    onOpenNotifications: () -> Unit,
    onOpenCatalog: (category: String?) -> Unit,
    onOpenServiceDetail: (String) -> Unit,
    onOpenRequests: () -> Unit,
    onOpenRequestDetail: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("Todos") }

    val categories = remember { listOf("Todos") + ServiceCategory.allLabels }
    val promos = remember(services) {
        services.filter { it.hasDiscount }
    }
    val filteredServices = remember(services, searchQuery, selectedCategory) {
        services.filter { svc ->
            val matchesCategory = selectedCategory == "Todos" || svc.category == selectedCategory
            val q = searchQuery.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                svc.title.lowercase().contains(q) ||
                svc.description.lowercase().contains(q) ||
                svc.category.lowercase().contains(q) ||
                svc.providerName.lowercase().contains(q)
            matchesCategory && matchesQuery
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasBackground)
    ) {
        FixFlowBrandTopBar(
            roleLabel = "Solicitante",
            unreadNotificationsCount = unreadNotificationsCount,
            onOpenNotifications = onOpenNotifications
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CardSurface)
                        .padding(horizontal = 20.dp, vertical = 18.dp)
                ) {
                    Text(
                        text = "Hola, ${Formatters.firstNameOf(user.fullName)}",
                        style = MaterialTheme.typography.titleSmall,
                        color = BrandTeal
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "¿Qué necesitas reparar hoy?",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Buscar aire, electricidad, PC...") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Buscar",
                                tint = TextTertiary
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Limpiar")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrandTeal,
                            unfocusedBorderColor = BorderSubtle,
                            focusedContainerColor = CanvasBackground,
                            unfocusedContainerColor = CanvasBackground
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_search_input")
                    )
                }
            }

            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categories) { category ->
                        val selected = selectedCategory == category
                        FilterChip(
                            selected = selected,
                            onClick = { selectedCategory = category },
                            label = {
                                Text(
                                    text = category,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrandTeal,
                                selectedLabelColor = Color.White,
                                containerColor = CardSurface,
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

            // Promociones con descuentos en servicios
            if (promos.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalOffer,
                                    contentDescription = null,
                                    tint = Terracotta,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Promociones con descuento",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = TerracottaSoft
                            ) {
                                Text(
                                    text = "${promos.size} activas",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Terracotta,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }

                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(promos, key = { "promo_${it.id}" }) { promoService ->
                                PromoServiceCard(
                                    service = promoService,
                                    onClick = { onOpenServiceDetail(promoService.id) }
                                )
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Explorar servicios",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    TextButton(onClick = { onOpenCatalog(if (selectedCategory == "Todos") null else selectedCategory) }) {
                        Text(
                            text = "${filteredServices.size} disponibles",
                            style = MaterialTheme.typography.labelLarge,
                            color = BrandTeal
                        )
                    }
                }
            }

            if (filteredServices.isEmpty()) {
                item {
                    Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                        EmptyStateCard(
                            icon = Icons.Rounded.SearchOff,
                            title = "Sin servicios coincidentes",
                            subtitle = "Prueba con otra palabra clave o selecciona la categoría Todos.",
                            actionLabel = "Ver todo el catálogo",
                            onAction = {
                                searchQuery = ""
                                selectedCategory = "Todos"
                            }
                        )
                    }
                }
            } else {
                items(filteredServices.take(4), key = { it.id }) { service ->
                    FeaturedServiceCard(
                        service = service,
                        onClick = { onOpenServiceDetail(service.id) },
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Solicitudes recientes",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    TextButton(onClick = onOpenRequests) {
                        Text(
                            text = "Ver todas",
                            style = MaterialTheme.typography.labelLarge,
                            color = BrandTeal
                        )
                    }
                }
            }

            if (requests.isEmpty()) {
                item {
                    Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                        EmptyStateCard(
                            icon = Icons.AutoMirrored.Rounded.Assignment,
                            title = "Aún no tienes solicitudes",
                            subtitle = "Explora el catálogo de técnicos y envía tu primera solicitud.",
                            actionLabel = "Explorar catálogo",
                            onAction = { onOpenCatalog(null) }
                        )
                    }
                }
            } else {
                items(requests.take(3), key = { it.id }) { req ->
                    RequestCompactRow(
                        request = req,
                        onClick = { onOpenRequestDetail(req.id) },
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PromoServiceCard(
    service: ServiceWithProvider,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, Terracotta.copy(alpha = 0.3f)),
        modifier = Modifier
            .width(250.dp)
            .clickable(onClick = onClick)
            .testTag("promo_card_${service.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
            ) {
                Image(
                    painter = painterResource(id = serviceHeroDrawable(service.category)),
                    contentDescription = service.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                DiscountBadge(
                    discountPercent = service.discountPercent,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                )
                if (!service.promoValidUntil.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.Black.copy(alpha = 0.65f),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = "Hasta ${service.promoValidUntil}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = service.promoTitle ?: "Oferta especial",
                    style = MaterialTheme.typography.labelSmall,
                    color = Terracotta,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = service.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PriceDisplayWithDiscount(
                        referencePrice = service.referencePrice,
                        discountedPrice = service.discountedPrice,
                        hasDiscount = service.hasDiscount
                    )
                    Text(
                        text = Formatters.firstNameOf(service.providerName),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun FeaturedServiceCard(
    service: ServiceWithProvider,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("featured_service_card_${service.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(144.dp)
            ) {
                Image(
                    painter = painterResource(id = serviceHeroDrawable(service.category)),
                    contentDescription = service.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = BrandTeal.copy(alpha = 0.92f)
                    ) {
                        Text(
                            text = service.category,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    if (service.hasDiscount) {
                        DiscountBadge(discountPercent = service.discountPercent)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = CardSurface.copy(alpha = 0.96f),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                ) {
                    Box(modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)) {
                        PriceDisplayWithDiscount(
                            referencePrice = service.referencePrice,
                            discountedPrice = service.discountedPrice,
                            hasDiscount = service.hasDiscount
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = service.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = service.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        InitialsAvatar(fullName = service.providerName, size = 28.dp)
                        Text(
                            text = service.providerName,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Ver detalle",
                        tint = TextTertiary
                    )
                }
            }
        }
    }
}

@Composable
fun ServiceCatalogScreen(
    services: List<ServiceWithProvider>,
    unreadNotificationsCount: Int,
    onOpenNotifications: () -> Unit,
    initialCategory: String? = null,
    onOpenServiceDetail: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var query by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable(initialCategory) {
        mutableStateOf(initialCategory ?: "Todos")
    }

    val categories = remember { listOf("Todos") + ServiceCategory.allLabels }
    val filtered = remember(services, query, selectedCategory) {
        services.filter { svc ->
            val catOk = selectedCategory == "Todos" || svc.category == selectedCategory
            val q = query.trim().lowercase()
            val qOk = q.isEmpty() ||
                svc.title.lowercase().contains(q) ||
                svc.description.lowercase().contains(q) ||
                svc.providerName.lowercase().contains(q) ||
                svc.category.lowercase().contains(q)
            catOk && qOk
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasBackground)
    ) {
        FixFlowBrandTopBar(
            roleLabel = "Solicitante",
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
                text = "Catálogo de servicios",
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Buscar servicio o técnico...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Buscar", tint = TextTertiary) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Limpiar")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BrandTeal,
                    unfocusedBorderColor = BorderSubtle,
                    focusedContainerColor = CanvasBackground,
                    unfocusedContainerColor = CanvasBackground
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("catalog_search_input")
            )
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { category ->
                val selected = selectedCategory == category
                FilterChip(
                    selected = selected,
                    onClick = { selectedCategory = category },
                    label = { Text(category, style = MaterialTheme.typography.labelMedium) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = BrandTeal,
                        selectedLabelColor = Color.White,
                        containerColor = CardSurface,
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

        Text(
            text = "${filtered.size} servicios activos disponibles",
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (filtered.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.SearchOff,
                        title = "No encontramos servicios",
                        subtitle = "Intenta limpiando los filtros o probando con otro término de búsqueda.",
                        actionLabel = "Mostrar todos",
                        onAction = {
                            query = ""
                            selectedCategory = "Todos"
                        }
                    )
                }
            } else {
                items(filtered, key = { it.id }) { svc ->
                    CatalogServiceRowCard(
                        service = svc,
                        onClick = { onOpenServiceDetail(svc.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CatalogServiceRowCard(
    service: ServiceWithProvider,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, if (service.hasDiscount) Terracotta.copy(alpha = 0.3f) else BorderSubtle),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("catalog_service_card_${service.id}")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(BrandTealSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = categoryIcon(service.category),
                    contentDescription = service.category,
                    tint = BrandTeal,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = service.category,
                            style = MaterialTheme.typography.labelSmall,
                            color = BrandTeal
                        )
                        if (service.hasDiscount) {
                            DiscountBadge(discountPercent = service.discountPercent)
                        }
                    }
                    PriceDisplayWithDiscount(
                        referencePrice = service.referencePrice,
                        discountedPrice = service.discountedPrice,
                        hasDiscount = service.hasDiscount
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = service.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = service.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    InitialsAvatar(fullName = service.providerName, size = 22.dp)
                    Text(
                        text = service.providerName,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun ServiceDetailScreen(
    service: ServiceWithProvider?,
    onBack: () -> Unit,
    onRequestService: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBackground)
    ) {
        FixFlowSubTopBar(
            title = "Detalle de servicio",
            onBack = onBack,
            roleBadge = "Solicitante"
        )

        if (service == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                EmptyStateCard(
                    icon = Icons.Rounded.SearchOff,
                    title = "Servicio no disponible",
                    subtitle = "Es posible que este servicio haya sido pausado o eliminado."
                )
            }
            return
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 24.dp)
            ) {
                Box {
                    Image(
                        painter = painterResource(id = serviceHeroDrawable(service.category)),
                        contentDescription = service.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                    )
                    if (service.hasDiscount) {
                        DiscountBadge(
                            discountPercent = service.discountPercent,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(14.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .widthIn(max = 600.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (service.active) StatusCompletedBg else Color(0xFFF1F5F9)
                        ) {
                            Text(
                                text = if (service.active) "Servicio activo" else "Pausado",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (service.active) StatusCompletedText else TextSecondary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                        Text(
                            text = "Publicado ${Formatters.formatShortDate(service.createdAt)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextTertiary
                        )
                    }

                    Text(
                        text = service.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )

                    if (service.hasDiscount) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = TerracottaSoft,
                            border = BorderStroke(1.dp, Terracotta.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalOffer,
                                    contentDescription = null,
                                    tint = Terracotta
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${service.promoTitle ?: "Oferta activa"} • ${service.discountPercent}% de descuento",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Terracotta
                                    )
                                    if (!service.promoValidUntil.isNullOrBlank()) {
                                        Text(
                                            text = "Válido hasta ${service.promoValidUntil}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = BrandTealSoft,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (service.hasDiscount) "Tarifa promocional" else "Tarifa base referencial",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BrandTeal
                                )
                                Text(
                                    text = service.category,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                if (service.hasDiscount) {
                                    Text(
                                        text = Formatters.formatCurrencyRd(service.referencePrice),
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            textDecoration = TextDecoration.LineThrough
                                        ),
                                        color = TextTertiary
                                    )
                                }
                                Text(
                                    text = Formatters.formatCurrencyRd(service.discountedPrice),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = if (service.hasDiscount) Terracotta else BrandTeal,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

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
                                text = "Descripción del servicio",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                            Text(
                                text = service.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            HighlightBullet("Atención residencial y comercial")
                            HighlightBullet("Diagnóstico técnico en la primera visita")
                            HighlightBullet("Seguimiento paso a paso en FixFlow")
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = CardSurface,
                        border = BorderStroke(1.dp, BorderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            InitialsAvatar(fullName = service.providerName, size = 48.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Prestador asignado",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextTertiary
                                )
                                Text(
                                    text = service.providerName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = "Verificado",
                                tint = BrandTeal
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
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Button(
                    onClick = { onRequestService(service.id) },
                    enabled = service.active,
                    colors = ButtonDefaults.buttonColors(containerColor = Terracotta),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("request_service_button")
                ) {
                    Text(
                        text = if (service.active) "Solicitar servicio" else "Servicio pausado",
                        style = MaterialTheme.typography.titleSmall
                    )
                }
            }
        }
    }
}

@Composable
private fun HighlightBullet(text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = BrandTeal,
            modifier = Modifier.size(16.dp)
        )
        Text(text = text, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
    }
}

@Composable
fun CreateRequestScreen(
    service: ServiceWithProvider?,
    isBusy: Boolean,
    onBack: () -> Unit,
    onSubmit: (
        serviceId: String,
        description: String,
        preferredSchedule: String,
        location: String,
        onError: (String) -> Unit
    ) -> Unit
) {
    var description by rememberSaveable { mutableStateOf("") }
    var preferredSchedule by rememberSaveable { mutableStateOf("") }
    var location by rememberSaveable { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBackground)
    ) {
        FixFlowSubTopBar(
            title = "Nueva solicitud",
            onBack = onBack,
            roleBadge = "Solicitante"
        )

        if (service == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                EmptyStateCard(
                    icon = Icons.Rounded.SearchOff,
                    title = "Servicio no encontrado",
                    subtitle = "Vuelve al catálogo para seleccionar otro servicio activo."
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
                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = BrandTealSoft,
                    border = BorderStroke(1.dp, BrandTeal.copy(alpha = 0.2f)),
                    modifier = Modifier.fillMaxWidth()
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
                                .background(BrandTeal),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = categoryIcon(service.category),
                                contentDescription = service.category,
                                tint = Color.White
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = service.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                            Text(
                                text = "Prestador: ${service.providerName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            PriceDisplayWithDiscount(
                                referencePrice = service.referencePrice,
                                discountedPrice = service.discountedPrice,
                                hasDiscount = service.hasDiscount
                            )
                        }
                        if (service.hasDiscount) {
                            DiscountBadge(discountPercent = service.discountPercent)
                        }
                    }
                }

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
                        OutlinedTextField(
                            value = description,
                            onValueChange = {
                                description = it
                                errorMessage = null
                            },
                            label = { Text("Describe lo que necesitas *") },
                            placeholder = { Text("Detalla el problema, síntomas, modelo o equipo...") },
                            supportingText = {
                                Text("Mínimo 15 caracteres (${description.trim().length}/15)")
                            },
                            minLines = 4,
                            maxLines = 6,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandTeal,
                                unfocusedBorderColor = BorderSubtle
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("create_request_description_input")
                        )

                        OutlinedTextField(
                            value = preferredSchedule,
                            onValueChange = { preferredSchedule = it },
                            label = { Text("Disponibilidad / Horario preferido") },
                            placeholder = { Text("Ej. Mañana entre 2:00 PM y 5:00 PM") },
                            leadingIcon = { Icon(Icons.Rounded.Schedule, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandTeal,
                                unfocusedBorderColor = BorderSubtle
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("create_request_schedule_input")
                        )

                        OutlinedTextField(
                            value = location,
                            onValueChange = { location = it },
                            label = { Text("Dirección o sector") },
                            placeholder = { Text("Ej. Ensanche Naco, Calle Principal #12") },
                            leadingIcon = { Icon(Icons.Rounded.LocationOn, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandTeal,
                                unfocusedBorderColor = BorderSubtle
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("create_request_location_input")
                        )

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = StatusPendingBg,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Info,
                                    contentDescription = null,
                                    tint = StatusPendingText,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Tu solicitud iniciará en estado Pendiente hasta que el prestador la revise y acepte.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = StatusPendingText
                                )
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
                        onSubmit(service.id, description, preferredSchedule, location) { msg ->
                            errorMessage = msg
                        }
                    },
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = Terracotta),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("submit_request_button")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Enviar solicitud", style = MaterialTheme.typography.titleSmall)
                    }
                }
            }
        }
    }
}

enum class RequestFilterTab(val label: String) {
    ALL("Todas"),
    PENDING("Pendientes"),
    ACTIVE("En curso"),
    FINISHED("Finalizadas")
}

@Composable
fun RequesterRequestsScreen(
    requests: List<RequestSummaryItem>,
    unreadNotificationsCount: Int,
    onOpenNotifications: () -> Unit,
    onOpenRequestDetail: (String) -> Unit,
    onExploreCatalog: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by rememberSaveable { mutableStateOf(RequestFilterTab.ALL) }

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
            roleLabel = "Solicitante",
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
                text = "Mis solicitudes",
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(10.dp))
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
                        icon = Icons.AutoMirrored.Rounded.Assignment,
                        title = "Aún no tienes solicitudes aquí",
                        subtitle = "Explora el catálogo de técnicos en FixFlow y envía tu solicitud en segundos.",
                        actionLabel = "Explorar catálogo",
                        onAction = onExploreCatalog
                    )
                }
            } else {
                items(filtered, key = { it.id }) { req ->
                    RequestCompactRow(
                        request = req,
                        onClick = { onOpenRequestDetail(req.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun RequestCompactRow(
    request: RequestSummaryItem,
    onClick: () -> Unit,
    showRequesterName: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("request_card_${request.folio}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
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
                StatusBadge(status = request.statusEnum)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = request.serviceTitle,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (showRequesterName) {
                        "Cliente: ${request.requesterName}"
                    } else {
                        "Prestador: ${request.providerName}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Text(
                    text = Formatters.formatShortDate(request.createdAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextTertiary
                )
            }
        }
    }
}
