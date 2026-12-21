package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.DealerEntity
import com.example.data.NotificationHelper
import com.example.data.OrderEntity
import com.example.data.ProductEntity
import com.example.ui.DealerViewModel
import com.example.ui.components.CompanyLogoMark
import com.example.ui.components.SyncStatusBadge
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.UserRole
import com.example.ui.i18n.stringsFor
import com.example.ui.screens.AlertsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DealersScreen
import com.example.ui.screens.InventoryScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MoreScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.theme.FortuneCropTheme

private data class NavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NotificationHelper.createChannels(this)
        enableEdgeToEdge()
        val initialTab = intent?.getStringExtra("open_tab") ?: "dashboard"
        setContent {
            val viewModel: DealerViewModel = viewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val useDarkTheme = when (state.preferences.themeMode) {
                "DARK" -> true
                "LIGHT" -> false
                else -> systemDark
            }
            val appStrings = remember(state.preferences.languageCode) {
                stringsFor(state.preferences.languageCode)
            }

            CompositionLocalProvider(LocalAppStrings provides appStrings) {
                FortuneCropTheme(
                    darkTheme = useDarkTheme,
                    languageCode = state.preferences.languageCode,
                ) {
                    if (!state.preferences.isLoggedIn) {
                        LoginScreen(
                            isOnline = state.isEffectivelyOnline,
                            initialRole = state.preferences.userRole,
                            companyName = state.preferences.companyName,
                            companyAddress = state.preferences.companyAddress,
                            companyLogoPath = state.preferences.companyLogoPath,
                            onLanguageChange = { viewModel.setLanguage(it) },
                            onSignIn = { role, identifier ->
                                viewModel.login(role, identifier)
                            },
                        )
                    } else {
                        FortuneCropApp(
                            viewModel = viewModel,
                            initialTab = initialTab,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FortuneCropApp(
    viewModel: DealerViewModel,
    initialTab: String = "dashboard",
) {
    val s = LocalAppStrings.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val orderItems by viewModel.orderItems.collectAsStateWithLifecycle()
    val message by viewModel.toastMessage.collectAsStateWithLifecycle()

    val primaryTabs = remember(s) {
        listOf(
            NavTab("dashboard", s.navHome, Icons.Rounded.Dashboard, Icons.Outlined.Dashboard),
            NavTab("inventory", s.navStock, Icons.Rounded.Inventory2, Icons.Outlined.Inventory2),
            NavTab("orders", s.navOrders, Icons.Rounded.ReceiptLong, Icons.Outlined.ReceiptLong),
            NavTab("dealers", s.navDealers, Icons.Rounded.Storefront, Icons.Outlined.Storefront),
            NavTab("more", s.navSync, Icons.Rounded.Sync, Icons.Outlined.Sync),
        )
    }

    var currentTab by remember { mutableStateOf(initialTab) }
    var showNewOrderSheet by remember { mutableStateOf(false) }
    var selectedOrder by remember { mutableStateOf<OrderEntity?>(null) }
    var stockSheetProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var collectSheetDealer by remember { mutableStateOf<DealerEntity?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(message) {
        if (message != null) {
            snackbarHostState.showSnackbar(message!!)
            viewModel.consumeMessage()
        }
    }

    if (currentTab != "dashboard") {
        BackHandler { currentTab = "dashboard" }
    }

    val roleLabel = when (state.preferences.userRole) {
        UserRole.DEALER -> s.roleDealer
        UserRole.OFFICER -> s.roleOfficer
        else -> s.roleCompany
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 680.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                    navigationIcon = {
                        if (currentTab == "alerts") {
                            IconButton(onClick = { currentTab = "dashboard" }) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                            }
                        }
                    },
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            if (currentTab != "alerts") {
                                CompanyLogoMark(
                                    logoPath = state.preferences.companyLogoPath,
                                    size = 34.dp,
                                    cornerRadius = 10.dp,
                                )
                            }
                            Column {
                                Text(
                                    text = if (currentTab == "alerts") s.alertsCenterTitle else state.preferences.companyName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${state.preferences.userDisplayName} • $roleLabel",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    },
                    actions = {
                        SyncStatusBadge(
                            isOnline = state.isEffectivelyOnline,
                            isSyncing = state.isSyncing,
                            pendingCount = state.pendingSyncCount,
                            onClick = { currentTab = "more" },
                            modifier = Modifier.testTag("topbar_sync_badge"),
                        )
                        IconButton(
                            onClick = { currentTab = "alerts" },
                            modifier = Modifier.testTag("topbar_notifications_button"),
                        ) {
                            BadgedBox(
                                badge = {
                                    if (state.unreadCount > 0) {
                                        Badge { Text("${state.unreadCount}") }
                                    }
                                },
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Notifications,
                                    contentDescription = stringResource(R.string.content_desc_notifications),
                                )
                            }
                        }
                    },
                )
            },
            bottomBar = {
                if (!isWide) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp,
                    ) {
                        primaryTabs.forEach { tab ->
                            val selected = currentTab == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab.route },
                                modifier = Modifier.testTag("nav_${tab.route}"),
                                icon = {
                                    val icon = if (selected) tab.selectedIcon else tab.unselectedIcon
                                    if (tab.route == "more" && state.pendingSyncCount > 0) {
                                        BadgedBox(badge = { Badge { Text("${state.pendingSyncCount}") } }) {
                                            Icon(icon, contentDescription = tab.label)
                                        }
                                    } else {
                                        Icon(icon, contentDescription = tab.label)
                                    }
                                },
                                label = { Text(tab.label, maxLines = 1) },
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (isWide) {
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight(),
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        Spacer(modifier = Modifier.padding(top = 12.dp))
                        primaryTabs.forEach { tab ->
                            val selected = currentTab == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab.route },
                                icon = {
                                    Icon(
                                        if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label) },
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Crossfade(
                        targetState = currentTab,
                        modifier = Modifier.widthIn(max = 840.dp),
                        label = "screen_crossfade",
                    ) { tab ->
                        when (tab) {
                            "dashboard" -> DashboardScreen(
                                state = state,
                                onNavigateTab = { currentTab = it },
                                onOpenNewOrder = {
                                    currentTab = "orders"
                                    showNewOrderSheet = true
                                },
                                onOpenCollectPayment = {
                                    currentTab = "dealers"
                                    collectSheetDealer = state.dealers.firstOrNull { it.dueBalance > 0 } ?: state.dealers.firstOrNull()
                                },
                                onOpenStockIn = {
                                    currentTab = "inventory"
                                    stockSheetProduct = state.lowStockProducts.firstOrNull() ?: state.products.firstOrNull()
                                },
                                onSyncNow = { viewModel.syncNow() },
                                onOpenOrderDetail = { order ->
                                    selectedOrder = order
                                    viewModel.loadOrderItems(order.id)
                                    currentTab = "orders"
                                },
                            )
                            "inventory" -> InventoryScreen(
                                state = state,
                                openStockSheetProduct = stockSheetProduct,
                                onSelectProductForStock = { stockSheetProduct = it },
                                onAdjustStock = { product, type, qty, reason ->
                                    viewModel.adjustStock(product, type, qty, reason)
                                },
                            )
                            "orders" -> OrdersScreen(
                                state = state,
                                showNewOrderSheet = showNewOrderSheet,
                                selectedOrder = selectedOrder,
                                selectedOrderItems = orderItems,
                                onToggleNewOrderSheet = { showNewOrderSheet = it },
                                onSelectOrder = { order ->
                                    selectedOrder = order
                                    if (order != null) viewModel.loadOrderItems(order.id)
                                },
                                onCreateOrder = { dealer, lines, discount, paid, notes ->
                                    viewModel.createOrder(dealer, lines, discount, paid, notes)
                                },
                                onApproveOrder = { id ->
                                    viewModel.approveOrder(id)
                                },
                                onRejectOrder = { id ->
                                    viewModel.rejectOrder(id)
                                },
                                onUpdateOrderStatus = { id, status ->
                                    viewModel.updateOrderStatus(id, status)
                                },
                            )
                            "dealers" -> DealersScreen(
                                state = state,
                                collectSheetDealer = collectSheetDealer,
                                onOpenCollectForDealer = { collectSheetDealer = it },
                                onCollectPayment = { dealer, amount, mode, ref, notes ->
                                    viewModel.collectPayment(dealer, amount, mode, ref, notes)
                                },
                                onAddDealer = { shop, owner, terr, phone, addr, tier, limit, sr ->
                                    viewModel.addDealer(shop, owner, terr, phone, addr, tier, limit, sr)
                                },
                                onSendDueReminder = { dealer ->
                                    viewModel.sendDueReminderNotification(dealer)
                                },
                            )
                            "alerts" -> AlertsScreen(
                                state = state,
                                onMarkRead = { viewModel.markNotificationRead(it) },
                                onMarkAllRead = { viewModel.markAllNotificationsRead() },
                                onDeleteNotification = { viewModel.deleteNotification(it) },
                                onNavigateTab = { currentTab = it },
                                onSendTestAlert = { viewModel.sendTestPushAlert() },
                            )
                            else -> MoreScreen(
                                state = state,
                                onSyncNow = { viewModel.syncNow() },
                                onClearSyncedQueue = { viewModel.clearSyncedHistory() },
                                onToggleForceOffline = { viewModel.setForceOffline(it) },
                                onToggleAutoSync = { viewModel.setAutoSync(it) },
                                onTogglePushEnabled = { viewModel.setPushEnabled(it) },
                                onToggleNotificationCategory = { cat, on -> viewModel.setNotificationToggle(cat, on) },
                                onSelectCurrency = { viewModel.setCurrencySymbol(it) },
                                onSelectTheme = { viewModel.setThemeMode(it) },
                                onSelectLanguage = { viewModel.setLanguage(it) },
                                onLogout = { viewModel.logout() },
                                onUpdateCompanyProfile = { name, addr, phone, email ->
                                    viewModel.updateCompanyProfile(name, addr, phone, email)
                                },
                                onUploadCompanyLogo = { uri ->
                                    viewModel.updateCompanyLogoFromUri(uri)
                                },
                                onResetCompanyLogo = { viewModel.clearCompanyLogo() },
                                onSendTestPush = { viewModel.sendTestPushAlert() },
                                onOpenAlerts = { currentTab = "alerts" },
                            )
                        }
                    }
                }
            }
        }
    }
}
