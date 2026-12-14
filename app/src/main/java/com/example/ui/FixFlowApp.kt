package com.example.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.local.entity.AppNotificationEntity
import com.example.data.local.entity.UserEntity
import com.example.data.local.entity.UserRole
import com.example.notifications.FixFlowNotificationManager
import com.example.ui.components.NotificationsBottomSheet
import com.example.ui.screens.auth.LoginScreen
import com.example.ui.screens.auth.RegisterScreen
import com.example.ui.screens.auth.WelcomeScreen
import com.example.ui.screens.provider.ProviderDashboardScreen
import com.example.ui.screens.provider.ProviderRequestsScreen
import com.example.ui.screens.provider.ProviderServicesScreen
import com.example.ui.screens.provider.ServiceEditorScreen
import com.example.ui.screens.requester.CreateRequestScreen
import com.example.ui.screens.requester.RequesterHomeScreen
import com.example.ui.screens.requester.RequesterRequestsScreen
import com.example.ui.screens.requester.ServiceCatalogScreen
import com.example.ui.screens.requester.ServiceDetailScreen
import com.example.ui.screens.shared.PaymentConfirmationScreen
import com.example.ui.screens.shared.PaymentMethodScreen
import com.example.ui.screens.shared.ProfileScreen
import com.example.ui.screens.shared.RequestDetailScreen
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.BrandTealSoft
import com.example.ui.theme.CanvasBackground
import com.example.ui.theme.CardSurface
import com.example.ui.theme.TextSecondary

object FixFlowRoutes {
    const val ROUTE_WELCOME = "welcome"
    const val ROUTE_LOGIN = "login"
    const val ROUTE_REGISTER = "register"

    const val ROUTE_REQ_HOME = "requester_home"
    const val ROUTE_REQ_CATALOG = "requester_catalog"
    const val ROUTE_REQ_REQUESTS = "requester_requests"
    const val ROUTE_SERVICE_DETAIL = "service_detail"
    const val ROUTE_CREATE_REQUEST = "create_request"

    const val ROUTE_PROV_HOME = "provider_home"
    const val ROUTE_PROV_SERVICES = "provider_services"
    const val ROUTE_PROV_REQUESTS = "provider_requests"
    const val ROUTE_SERVICE_EDITOR = "service_editor"

    const val ROUTE_REQUEST_DETAIL = "request_detail"
    const val ROUTE_PAYMENT_METHOD = "payment_method"
    const val ROUTE_PAYMENT_CONFIRMATION = "payment_confirmation"
    const val ROUTE_PROFILE = "profile"
}

private data class BottomTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
fun FixFlowApp(
    viewModel: FixFlowViewModel = viewModel()
) {
    val context = LocalContext.current
    val sessionState by viewModel.sessionState.collectAsStateWithLifecycle()
    val notifications by viewModel.userNotifications.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val feedbackMessage by viewModel.feedbackMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var hasNotificationPermission by remember {
        mutableStateOf(FixFlowNotificationManager.hasPermission(context))
    }
    var requestedNotificationOnce by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotificationPermission = granted
        if (granted) {
            viewModel.dispatchPendingSystemNotificationsForActiveUser()
        }
    }

    LaunchedEffect(sessionState) {
        if (sessionState is SessionUiState.Authenticated) {
            val currentGranted = FixFlowNotificationManager.hasPermission(context)
            hasNotificationPermission = currentGranted
            if (currentGranted) {
                viewModel.dispatchPendingSystemNotificationsForActiveUser()
            } else if (!requestedNotificationOnce && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                requestedNotificationOnce = true
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    LaunchedEffect(feedbackMessage) {
        val msg = feedbackMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    val requestNotificationPermission: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            hasNotificationPermission = true
            viewModel.dispatchPendingSystemNotificationsForActiveUser()
        }
    }

    when (val state = sessionState) {
        SessionUiState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BrandTeal),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Build,
                            contentDescription = "FixFlow",
                            tint = BrandTeal,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.padding(top = 20.dp)
                    )
                }
            }
        }

        SessionUiState.Unauthenticated -> {
            AuthNavFlow(
                isBusy = isBusy,
                onLogin = viewModel::login,
                onRegister = viewModel::register
            )
        }

        is SessionUiState.Authenticated -> {
            val user = state.user
            key(user.id) {
                when (UserRole.fromDb(user.role)) {
                    UserRole.REQUESTER -> RequesterAppScaffold(
                        user = user,
                        viewModel = viewModel,
                        notifications = notifications,
                        hasNotificationPermission = hasNotificationPermission,
                        onRequestNotificationPermission = requestNotificationPermission,
                        isBusy = isBusy,
                        snackbarHostState = snackbarHostState
                    )

                    UserRole.SERVICE_PROVIDER -> ProviderAppScaffold(
                        user = user,
                        viewModel = viewModel,
                        notifications = notifications,
                        hasNotificationPermission = hasNotificationPermission,
                        onRequestNotificationPermission = requestNotificationPermission,
                        isBusy = isBusy,
                        snackbarHostState = snackbarHostState
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthNavFlow(
    isBusy: Boolean,
    onLogin: (String, String, (String) -> Unit) -> Unit,
    onRegister: (String, String, String, UserRole, (String) -> Unit) -> Unit
) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = FixFlowRoutes.ROUTE_WELCOME
    ) {
        composable(FixFlowRoutes.ROUTE_WELCOME) {
            WelcomeScreen(
                onNavigateLogin = { navController.navigate(FixFlowRoutes.ROUTE_LOGIN) },
                onNavigateRegister = { navController.navigate(FixFlowRoutes.ROUTE_REGISTER) }
            )
        }
        composable(FixFlowRoutes.ROUTE_LOGIN) {
            LoginScreen(
                isBusy = isBusy,
                onBack = { navController.popBackStack() },
                onLogin = onLogin,
                onNavigateRegister = {
                    navController.navigate(FixFlowRoutes.ROUTE_REGISTER) {
                        launchSingleTop = true
                    }
                }
            )
        }
        composable(FixFlowRoutes.ROUTE_REGISTER) {
            RegisterScreen(
                isBusy = isBusy,
                onBack = { navController.popBackStack() },
                onRegister = onRegister,
                onNavigateLogin = {
                    navController.navigate(FixFlowRoutes.ROUTE_LOGIN) {
                        launchSingleTop = true
                    }
                }
            )
        }
    }
}

@Composable
private fun RequesterAppScaffold(
    user: UserEntity,
    viewModel: FixFlowViewModel,
    notifications: List<AppNotificationEntity>,
    hasNotificationPermission: Boolean,
    onRequestNotificationPermission: () -> Unit,
    isBusy: Boolean,
    snackbarHostState: SnackbarHostState
) {
    val navController = rememberNavController()
    val activeCatalog by viewModel.activeCatalog.collectAsStateWithLifecycle()
    val requesterRequests by viewModel.requesterRequests.collectAsStateWithLifecycle()
    var showNotificationsSheet by remember { mutableStateOf(false) }
    val unreadCount = remember(notifications) { notifications.count { it.isRead == 0 } }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val tabs = remember {
        listOf(
            BottomTab(
                route = FixFlowRoutes.ROUTE_REQ_HOME,
                label = "Inicio",
                selectedIcon = Icons.Rounded.Home,
                unselectedIcon = Icons.Outlined.Home,
                testTag = "tab_requester_home"
            ),
            BottomTab(
                route = "${FixFlowRoutes.ROUTE_REQ_CATALOG}?category={category}",
                label = "Catálogo",
                selectedIcon = Icons.Rounded.GridView,
                unselectedIcon = Icons.Outlined.GridView,
                testTag = "tab_requester_catalog"
            ),
            BottomTab(
                route = FixFlowRoutes.ROUTE_REQ_REQUESTS,
                label = "Solicitudes",
                selectedIcon = Icons.Rounded.Assignment,
                unselectedIcon = Icons.Outlined.Assignment,
                testTag = "tab_requester_requests"
            ),
            BottomTab(
                route = FixFlowRoutes.ROUTE_PROFILE,
                label = "Perfil",
                selectedIcon = Icons.Rounded.Person,
                unselectedIcon = Icons.Outlined.Person,
                testTag = "tab_requester_profile"
            )
        )
    }

    val showBottomBar = tabs.any { it.route == currentRoute }

    Scaffold(
        containerColor = CanvasBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = CardSurface,
                    windowInsets = WindowInsets.navigationBars
                ) {
                    tabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                val target = if (tab.route.startsWith(FixFlowRoutes.ROUTE_REQ_CATALOG)) {
                                    FixFlowRoutes.ROUTE_REQ_CATALOG
                                } else {
                                    tab.route
                                }
                                navController.navigate(target) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label
                                )
                            },
                            label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = BrandTeal,
                                selectedTextColor = BrandTeal,
                                indicatorColor = BrandTealSoft,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            ),
                            modifier = Modifier.testTag(tab.testTag)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = FixFlowRoutes.ROUTE_REQ_HOME,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(FixFlowRoutes.ROUTE_REQ_HOME) {
                RequesterHomeScreen(
                    user = user,
                    services = activeCatalog,
                    requests = requesterRequests,
                    unreadNotificationsCount = unreadCount,
                    onOpenNotifications = { showNotificationsSheet = true },
                    onOpenCatalog = { category ->
                        val route = if (category != null) {
                            "${FixFlowRoutes.ROUTE_REQ_CATALOG}?category=$category"
                        } else {
                            FixFlowRoutes.ROUTE_REQ_CATALOG
                        }
                        navController.navigate(route)
                    },
                    onOpenServiceDetail = { serviceId ->
                        navController.navigate("${FixFlowRoutes.ROUTE_SERVICE_DETAIL}/$serviceId")
                    },
                    onOpenRequests = {
                        navController.navigate(FixFlowRoutes.ROUTE_REQ_REQUESTS)
                    },
                    onOpenRequestDetail = { requestId ->
                        navController.navigate("${FixFlowRoutes.ROUTE_REQUEST_DETAIL}/$requestId")
                    }
                )
            }

            composable(
                route = "${FixFlowRoutes.ROUTE_REQ_CATALOG}?category={category}",
                arguments = listOf(
                    navArgument("category") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { entry ->
                val cat = entry.arguments?.getString("category")
                ServiceCatalogScreen(
                    services = activeCatalog,
                    unreadNotificationsCount = unreadCount,
                    onOpenNotifications = { showNotificationsSheet = true },
                    initialCategory = cat,
                    onOpenServiceDetail = { serviceId ->
                        navController.navigate("${FixFlowRoutes.ROUTE_SERVICE_DETAIL}/$serviceId")
                    }
                )
            }

            composable(
                route = "${FixFlowRoutes.ROUTE_SERVICE_DETAIL}/{serviceId}",
                arguments = listOf(navArgument("serviceId") { type = NavType.StringType })
            ) { entry ->
                val serviceId = entry.arguments?.getString("serviceId").orEmpty()
                val service by viewModel.observeServiceDetail(serviceId)
                    .collectAsStateWithLifecycle(initialValue = null)
                ServiceDetailScreen(
                    service = service,
                    onBack = { navController.popBackStack() },
                    onRequestService = { id ->
                        navController.navigate("${FixFlowRoutes.ROUTE_CREATE_REQUEST}/$id")
                    }
                )
            }

            composable(
                route = "${FixFlowRoutes.ROUTE_CREATE_REQUEST}/{serviceId}",
                arguments = listOf(navArgument("serviceId") { type = NavType.StringType })
            ) { entry ->
                val serviceId = entry.arguments?.getString("serviceId").orEmpty()
                val service by viewModel.observeServiceDetail(serviceId)
                    .collectAsStateWithLifecycle(initialValue = null)
                CreateRequestScreen(
                    service = service,
                    isBusy = isBusy,
                    onBack = { navController.popBackStack() },
                    onSubmit = { sId, desc, sched, loc, onError ->
                        viewModel.createRequest(
                            serviceId = sId,
                            description = desc,
                            preferredSchedule = sched,
                            location = loc,
                            onSuccess = { newReqId ->
                                navController.navigate("${FixFlowRoutes.ROUTE_REQUEST_DETAIL}/$newReqId") {
                                    popUpTo(FixFlowRoutes.ROUTE_REQ_HOME)
                                }
                            },
                            onError = onError
                        )
                    }
                )
            }

            composable(FixFlowRoutes.ROUTE_REQ_REQUESTS) {
                RequesterRequestsScreen(
                    requests = requesterRequests,
                    unreadNotificationsCount = unreadCount,
                    onOpenNotifications = { showNotificationsSheet = true },
                    onOpenRequestDetail = { requestId ->
                        navController.navigate("${FixFlowRoutes.ROUTE_REQUEST_DETAIL}/$requestId")
                    },
                    onExploreCatalog = {
                        navController.navigate(FixFlowRoutes.ROUTE_REQ_CATALOG)
                    }
                )
            }

            composable(
                route = "${FixFlowRoutes.ROUTE_REQUEST_DETAIL}/{requestId}",
                arguments = listOf(navArgument("requestId") { type = NavType.StringType })
            ) { entry ->
                val requestId = entry.arguments?.getString("requestId").orEmpty()
                val request by viewModel.observeAuthorizedRequestDetail(requestId)
                    .collectAsStateWithLifecycle(initialValue = null)
                val history by viewModel.observeAuthorizedHistory(requestId)
                    .collectAsStateWithLifecycle(initialValue = emptyList())
                RequestDetailScreen(
                    currentUser = user,
                    request = request,
                    history = history,
                    isBusy = isBusy,
                    onBack = { navController.popBackStack() },
                    onTransition = { action ->
                        viewModel.transitionRequest(requestId, action)
                    },
                    onUpdateAmount = { newAmount, note, onSuccess, onError ->
                        viewModel.updateRequestAmount(requestId, newAmount, note, onSuccess, onError)
                    },
                    onOpenPaymentMethod = { rId ->
                        navController.navigate("${FixFlowRoutes.ROUTE_PAYMENT_METHOD}/$rId")
                    },
                    onOpenPaymentConfirmation = { rId ->
                        navController.navigate("${FixFlowRoutes.ROUTE_PAYMENT_CONFIRMATION}/$rId")
                    }
                )
            }

            composable(
                route = "${FixFlowRoutes.ROUTE_PAYMENT_METHOD}/{requestId}",
                arguments = listOf(navArgument("requestId") { type = NavType.StringType })
            ) { entry ->
                val requestId = entry.arguments?.getString("requestId").orEmpty()
                val request by viewModel.observeAuthorizedRequestDetail(requestId)
                    .collectAsStateWithLifecycle(initialValue = null)
                PaymentMethodScreen(
                    request = request,
                    isBusy = isBusy,
                    onBack = { navController.popBackStack() },
                    onConfirmPaymentMethod = { method, ref, onError ->
                        viewModel.submitPayment(
                            requestId = requestId,
                            method = method,
                            reference = ref,
                            onSuccess = {
                                navController.navigate("${FixFlowRoutes.ROUTE_PAYMENT_CONFIRMATION}/$requestId") {
                                    popUpTo("${FixFlowRoutes.ROUTE_REQUEST_DETAIL}/$requestId")
                                }
                            },
                            onError = onError
                        )
                    }
                )
            }

            composable(
                route = "${FixFlowRoutes.ROUTE_PAYMENT_CONFIRMATION}/{requestId}",
                arguments = listOf(navArgument("requestId") { type = NavType.StringType })
            ) { entry ->
                val requestId = entry.arguments?.getString("requestId").orEmpty()
                val request by viewModel.observeAuthorizedRequestDetail(requestId)
                    .collectAsStateWithLifecycle(initialValue = null)
                PaymentConfirmationScreen(
                    currentUser = user,
                    request = request,
                    isBusy = isBusy,
                    onBack = { navController.popBackStack() },
                    onUpdateAmount = { newAmount, note, onError ->
                        viewModel.updateRequestAmount(requestId, newAmount, note, {}, onError)
                    },
                    onConfirmPaymentReceived = { _, _, _ -> }
                )
            }

            composable(FixFlowRoutes.ROUTE_PROFILE) {
                ProfileScreen(
                    user = user,
                    requesterRequests = requesterRequests,
                    providerServices = emptyList(),
                    providerRequests = emptyList(),
                    unreadNotificationsCount = unreadCount,
                    onOpenNotifications = { showNotificationsSheet = true },
                    hasNotificationPermission = hasNotificationPermission,
                    onRequestNotificationPermission = onRequestNotificationPermission,
                    onSendTestNotification = viewModel::sendTestSystemNotification,
                    onLogout = viewModel::logout
                )
            }
        }
    }

    if (showNotificationsSheet) {
        NotificationsBottomSheet(
            notifications = notifications,
            onDismiss = { showNotificationsSheet = false },
            onMarkAllRead = viewModel::markAllNotificationsRead,
            onNotificationClick = { item ->
                viewModel.markNotificationRead(item.id)
                showNotificationsSheet = false
                when {
                    !item.relatedRequestId.isNullOrBlank() -> {
                        navController.navigate("${FixFlowRoutes.ROUTE_REQUEST_DETAIL}/${item.relatedRequestId}")
                    }
                    !item.relatedServiceId.isNullOrBlank() -> {
                        navController.navigate("${FixFlowRoutes.ROUTE_SERVICE_DETAIL}/${item.relatedServiceId}")
                    }
                }
            }
        )
    }
}

@Composable
private fun ProviderAppScaffold(
    user: UserEntity,
    viewModel: FixFlowViewModel,
    notifications: List<AppNotificationEntity>,
    hasNotificationPermission: Boolean,
    onRequestNotificationPermission: () -> Unit,
    isBusy: Boolean,
    snackbarHostState: SnackbarHostState
) {
    val navController = rememberNavController()
    val providerServices by viewModel.providerServices.collectAsStateWithLifecycle()
    val providerRequests by viewModel.providerRequests.collectAsStateWithLifecycle()
    var showNotificationsSheet by remember { mutableStateOf(false) }
    val unreadCount = remember(notifications) { notifications.count { it.isRead == 0 } }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val tabs = remember {
        listOf(
            BottomTab(
                route = FixFlowRoutes.ROUTE_PROV_HOME,
                label = "Inicio",
                selectedIcon = Icons.Rounded.Home,
                unselectedIcon = Icons.Outlined.Home,
                testTag = "tab_provider_home"
            ),
            BottomTab(
                route = FixFlowRoutes.ROUTE_PROV_SERVICES,
                label = "Servicios",
                selectedIcon = Icons.Rounded.Build,
                unselectedIcon = Icons.Outlined.Build,
                testTag = "tab_provider_services"
            ),
            BottomTab(
                route = FixFlowRoutes.ROUTE_PROV_REQUESTS,
                label = "Recibidas",
                selectedIcon = Icons.Rounded.Inbox,
                unselectedIcon = Icons.Outlined.Inbox,
                testTag = "tab_provider_requests"
            ),
            BottomTab(
                route = FixFlowRoutes.ROUTE_PROFILE,
                label = "Perfil",
                selectedIcon = Icons.Rounded.Person,
                unselectedIcon = Icons.Outlined.Person,
                testTag = "tab_provider_profile"
            )
        )
    }

    val showBottomBar = tabs.any { it.route == currentRoute }

    Scaffold(
        containerColor = CanvasBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = CardSurface,
                    windowInsets = WindowInsets.navigationBars
                ) {
                    tabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label
                                )
                            },
                            label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = BrandTeal,
                                selectedTextColor = BrandTeal,
                                indicatorColor = BrandTealSoft,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            ),
                            modifier = Modifier.testTag(tab.testTag)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = FixFlowRoutes.ROUTE_PROV_HOME,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(FixFlowRoutes.ROUTE_PROV_HOME) {
                ProviderDashboardScreen(
                    user = user,
                    services = providerServices,
                    requests = providerRequests,
                    unreadNotificationsCount = unreadCount,
                    onOpenNotifications = { showNotificationsSheet = true },
                    onOpenReceivedRequests = {
                        navController.navigate(FixFlowRoutes.ROUTE_PROV_REQUESTS)
                    },
                    onCreateService = {
                        navController.navigate(FixFlowRoutes.ROUTE_SERVICE_EDITOR)
                    },
                    onOpenRequestDetail = { requestId ->
                        navController.navigate("${FixFlowRoutes.ROUTE_REQUEST_DETAIL}/$requestId")
                    }
                )
            }

            composable(FixFlowRoutes.ROUTE_PROV_SERVICES) {
                ProviderServicesScreen(
                    services = providerServices,
                    unreadNotificationsCount = unreadCount,
                    onOpenNotifications = { showNotificationsSheet = true },
                    onToggleActive = viewModel::toggleServiceActive,
                    onEditService = { serviceId ->
                        navController.navigate("${FixFlowRoutes.ROUTE_SERVICE_EDITOR}?serviceId=$serviceId")
                    },
                    onNewService = {
                        navController.navigate(FixFlowRoutes.ROUTE_SERVICE_EDITOR)
                    },
                    onSaveServiceOffer = { serviceId, discountPercent, promoTitle, promoValidUntil, onSuccess, onError ->
                        viewModel.setServiceOffer(
                            serviceId = serviceId,
                            discountPercent = discountPercent,
                            promoTitle = promoTitle,
                            promoValidUntil = promoValidUntil,
                            onSuccess = onSuccess,
                            onError = onError
                        )
                    }
                )
            }

            composable(
                route = "${FixFlowRoutes.ROUTE_SERVICE_EDITOR}?serviceId={serviceId}",
                arguments = listOf(
                    navArgument("serviceId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { entry ->
                val editingId = entry.arguments?.getString("serviceId")
                val existing = editingId?.let { id ->
                    providerServices.firstOrNull { it.id == id }
                }
                ServiceEditorScreen(
                    existingService = existing,
                    isBusy = isBusy,
                    onCancel = { navController.popBackStack() },
                    onSave = { id, title, desc, cat, price, active, discountPct, promoTitle, promoValidUntil, onError ->
                        viewModel.saveService(
                            editingServiceId = id,
                            title = title,
                            description = desc,
                            category = cat,
                            referencePrice = price,
                            isActive = active,
                            discountPercent = discountPct,
                            promoTitle = promoTitle,
                            promoValidUntil = promoValidUntil,
                            onSuccess = { navController.popBackStack() },
                            onError = onError
                        )
                    }
                )
            }

            composable(FixFlowRoutes.ROUTE_PROV_REQUESTS) {
                ProviderRequestsScreen(
                    requests = providerRequests,
                    unreadNotificationsCount = unreadCount,
                    onOpenNotifications = { showNotificationsSheet = true },
                    onOpenRequestDetail = { requestId ->
                        navController.navigate("${FixFlowRoutes.ROUTE_REQUEST_DETAIL}/$requestId")
                    }
                )
            }

            composable(
                route = "${FixFlowRoutes.ROUTE_REQUEST_DETAIL}/{requestId}",
                arguments = listOf(navArgument("requestId") { type = NavType.StringType })
            ) { entry ->
                val requestId = entry.arguments?.getString("requestId").orEmpty()
                val request by viewModel.observeAuthorizedRequestDetail(requestId)
                    .collectAsStateWithLifecycle(initialValue = null)
                val history by viewModel.observeAuthorizedHistory(requestId)
                    .collectAsStateWithLifecycle(initialValue = emptyList())
                RequestDetailScreen(
                    currentUser = user,
                    request = request,
                    history = history,
                    isBusy = isBusy,
                    onBack = { navController.popBackStack() },
                    onTransition = { action ->
                        viewModel.transitionRequest(requestId, action)
                    },
                    onUpdateAmount = { newAmount, note, onSuccess, onError ->
                        viewModel.updateRequestAmount(requestId, newAmount, note, onSuccess, onError)
                    },
                    onOpenPaymentMethod = { },
                    onOpenPaymentConfirmation = { rId ->
                        navController.navigate("${FixFlowRoutes.ROUTE_PAYMENT_CONFIRMATION}/$rId")
                    }
                )
            }

            composable(
                route = "${FixFlowRoutes.ROUTE_PAYMENT_CONFIRMATION}/{requestId}",
                arguments = listOf(navArgument("requestId") { type = NavType.StringType })
            ) { entry ->
                val requestId = entry.arguments?.getString("requestId").orEmpty()
                val request by viewModel.observeAuthorizedRequestDetail(requestId)
                    .collectAsStateWithLifecycle(initialValue = null)
                PaymentConfirmationScreen(
                    currentUser = user,
                    request = request,
                    isBusy = isBusy,
                    onBack = { navController.popBackStack() },
                    onUpdateAmount = { newAmount, note, onError ->
                        viewModel.updateRequestAmount(requestId, newAmount, note, {}, onError)
                    },
                    onConfirmPaymentReceived = { adjustedAmount, note, onError ->
                        viewModel.confirmPayment(
                            requestId = requestId,
                            adjustedAmount = adjustedAmount,
                            note = note,
                            onSuccess = {},
                            onError = onError
                        )
                    }
                )
            }

            composable(FixFlowRoutes.ROUTE_PROFILE) {
                ProfileScreen(
                    user = user,
                    requesterRequests = emptyList(),
                    providerServices = providerServices,
                    providerRequests = providerRequests,
                    unreadNotificationsCount = unreadCount,
                    onOpenNotifications = { showNotificationsSheet = true },
                    hasNotificationPermission = hasNotificationPermission,
                    onRequestNotificationPermission = onRequestNotificationPermission,
                    onSendTestNotification = viewModel::sendTestSystemNotification,
                    onSaveServiceOffer = { serviceId, discountPercent, promoTitle, promoValidUntil, onSuccess, onError ->
                        viewModel.setServiceOffer(
                            serviceId = serviceId,
                            discountPercent = discountPercent,
                            promoTitle = promoTitle,
                            promoValidUntil = promoValidUntil,
                            onSuccess = onSuccess,
                            onError = onError
                        )
                    },
                    onLogout = viewModel::logout
                )
            }
        }
    }

    if (showNotificationsSheet) {
        NotificationsBottomSheet(
            notifications = notifications,
            onDismiss = { showNotificationsSheet = false },
            onMarkAllRead = viewModel::markAllNotificationsRead,
            onNotificationClick = { item ->
                viewModel.markNotificationRead(item.id)
                showNotificationsSheet = false
                when {
                    !item.relatedRequestId.isNullOrBlank() -> {
                        navController.navigate("${FixFlowRoutes.ROUTE_REQUEST_DETAIL}/${item.relatedRequestId}")
                    }
                    !item.relatedServiceId.isNullOrBlank() -> {
                        navController.navigate(FixFlowRoutes.ROUTE_PROV_SERVICES)
                    }
                }
            }
        )
    }
}
