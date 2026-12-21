package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.CompanyLogoHelper
import com.example.data.DealerEntity
import com.example.data.DealerRepository
import com.example.data.DmsPreferences
import com.example.data.DraftOrderLine
import com.example.data.NetworkMonitor
import com.example.data.NotificationEntity
import com.example.data.OrderEntity
import com.example.data.OrderItemEntity
import com.example.data.PaymentCollectionEntity
import com.example.data.PreferencesManager
import com.example.data.ProductEntity
import com.example.data.SalesRepEntity
import com.example.data.StockMovementEntity
import com.example.data.SyncQueueEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DailyMetric(
    val label: String,
    val sales: Double,
    val collections: Double,
)

data class DmsUiState(
    val isLoading: Boolean = true,
    val products: List<ProductEntity> = emptyList(),
    val dealers: List<DealerEntity> = emptyList(),
    val orders: List<OrderEntity> = emptyList(),
    val collections: List<PaymentCollectionEntity> = emptyList(),
    val stockMovements: List<StockMovementEntity> = emptyList(),
    val salesReps: List<SalesRepEntity> = emptyList(),
    val notifications: List<NotificationEntity> = emptyList(),
    val unreadCount: Int = 0,
    val syncQueue: List<SyncQueueEntity> = emptyList(),
    val pendingSyncCount: Int = 0,
    val preferences: DmsPreferences = DmsPreferences(),
    val isDeviceOnline: Boolean = true,
    val isSyncing: Boolean = false,
) {
    val isEffectivelyOnline: Boolean get() = isDeviceOnline && !preferences.forceOfflineMode
    val totalSalesValue: Double get() = orders
        .filter { it.status != "Cancelled" && it.status != "Pending Approval" }
        .sumOf { it.totalAmount }
    val totalCollectionsValue: Double get() = collections.sumOf { it.amount }
    val totalPendingDues: Double get() = dealers.sumOf { it.dueBalance }
    val pendingApprovalOrders: List<OrderEntity> get() = orders.filter { it.status == "Pending Approval" }
    val lowStockProducts: List<ProductEntity> get() = products.filter { it.stockQty <= it.lowStockThreshold }
    val stockValuation: Double get() = products.sumOf { it.stockQty * it.dealerRate }
    val activeSrCount: Int get() = salesReps.count { it.isActive }
    val totalTodayOrders: Int get() = orders.count {
        System.currentTimeMillis() - it.createdAt < 24 * 3_600_000L
    }
    val todaySales: Double get() = orders
        .filter {
            System.currentTimeMillis() - it.createdAt < 24 * 3_600_000L &&
                it.status != "Cancelled" && it.status != "Pending Approval"
        }
        .sumOf { it.totalAmount }
    val todayCollections: Double get() = collections
        .filter { System.currentTimeMillis() - it.collectedAt < 24 * 3_600_000L }
        .sumOf { it.amount }

    val sixDayTrend: List<DailyMetric>
        get() {
            val now = System.currentTimeMillis()
            val dayMs = 24 * 3_600_000L
            val dayLabels = listOf("D-5", "D-4", "D-3", "D-2", "Yest", "Today")
            return (5 downTo 0).mapIndexed { idx, daysAgo ->
                val start = now - (daysAgo + 1) * dayMs
                val end = now - daysAgo * dayMs
                val sales = orders
                    .filter { it.createdAt in start..end && it.status != "Cancelled" }
                    .sumOf { it.totalAmount }
                val col = collections
                    .filter { it.collectedAt in start..end }
                    .sumOf { it.amount }
                DailyMetric(dayLabels[idx], sales, col)
            }
        }
}

class DealerViewModel(application: Application) : AndroidViewModel(application) {
    private val preferencesManager = PreferencesManager(application)
    private val database = AppDatabase.getInstance(application)
    private val repository = DealerRepository(application, database, preferencesManager)
    private val networkMonitor = NetworkMonitor(application)

    private val isSyncing = MutableStateFlow(false)
    private val selectedOrderItems = MutableStateFlow<List<OrderItemEntity>>(emptyList())
    val orderItems: StateFlow<List<OrderItemEntity>> = selectedOrderItems

    private val messageFlow = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = messageFlow

    private val dataGroupA = combine(
        repository.products,
        repository.dealers,
        repository.orders,
        repository.collections,
        repository.stockMovements,
    ) { products, dealers, orders, collections, movements ->
        DataGroupA(products, dealers, orders, collections, movements)
    }

    private val dataGroupB = combine(
        repository.salesReps,
        repository.notifications,
        repository.unreadNotificationCount,
        repository.syncQueue,
        repository.pendingSyncCount,
    ) { reps, notifications, unread, queue, pending ->
        DataGroupB(reps, notifications, unread, queue, pending)
    }

    private val systemGroup = combine(
        repository.preferences,
        networkMonitor.isOnline,
        isSyncing,
    ) { prefs, online, syncing ->
        SystemGroup(prefs, online, syncing)
    }

    val uiState: StateFlow<DmsUiState> = combine(
        dataGroupA,
        dataGroupB,
        systemGroup,
    ) { a, b, sys ->
        DmsUiState(
            isLoading = false,
            products = a.products,
            dealers = a.dealers,
            orders = a.orders,
            collections = a.collections,
            stockMovements = a.movements,
            salesReps = b.salesReps,
            notifications = b.notifications,
            unreadCount = b.unreadCount,
            syncQueue = b.syncQueue,
            pendingSyncCount = b.pendingCount,
            preferences = sys.preferences,
            isDeviceOnline = sys.online,
            isSyncing = sys.syncing,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DmsUiState(isLoading = true),
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun loadOrderItems(orderId: Long) {
        viewModelScope.launch {
            selectedOrderItems.value = repository.getOrderItems(orderId)
        }
    }

    fun consumeMessage() {
        messageFlow.value = null
    }

    fun createOrder(
        dealer: DealerEntity,
        lines: List<DraftOrderLine>,
        discount: Double,
        paidAmount: Double,
        notes: String,
        onSuccess: (OrderEntity) -> Unit = {},
    ) {
        viewModelScope.launch {
            val state = uiState.value
            val result = repository.createOrder(
                dealer = dealer,
                lines = lines,
                discount = discount,
                paidAmount = paidAmount,
                notes = notes,
                isEffectivelyOnline = state.isEffectivelyOnline,
                currencySymbol = state.preferences.currencySymbol,
                placedByRole = state.preferences.userRole,
            )
            result.onSuccess { order ->
                messageFlow.value = when {
                    order.status == "Pending Approval" ->
                        "Order ${order.invoiceNo} sent to Company for approval"
                    state.isEffectivelyOnline ->
                        "Order ${order.invoiceNo} approved & sold"
                    else ->
                        "Order ${order.invoiceNo} saved offline for sync"
                }
                onSuccess(order)
            }.onFailure { err ->
                messageFlow.value = err.message ?: "Could not create order"
            }
        }
    }

    fun approveOrder(orderId: Long, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            val state = uiState.value
            repository.approveOrder(orderId, state.preferences.currencySymbol)
                .onSuccess { order ->
                    messageFlow.value = "Approved & sold: ${order.invoiceNo} (stock updated)"
                    onSuccess()
                }
                .onFailure { err ->
                    messageFlow.value = err.message ?: "Approval failed"
                }
        }
    }

    fun rejectOrder(orderId: Long, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            repository.rejectOrder(orderId)
                .onSuccess { order ->
                    messageFlow.value = "Rejected order ${order.invoiceNo}"
                    onSuccess()
                }
                .onFailure { err ->
                    messageFlow.value = err.message ?: "Reject failed"
                }
        }
    }

    fun sendDueReminderNotification(dealer: DealerEntity) {
        viewModelScope.launch {
            val state = uiState.value
            val isBangla = state.preferences.languageCode == "BN"
            repository.sendDueReminderNotification(
                dealer = dealer,
                currencySymbol = state.preferences.currencySymbol,
                isBangla = isBangla,
            )
            messageFlow.value = if (isBangla) {
                "${dealer.shopName}-কে বকেয়া রিমাইন্ডার পাঠানো হয়েছে"
            } else {
                "Due reminder notification sent to ${dealer.shopName}"
            }
        }
    }

    fun collectPayment(
        dealer: DealerEntity,
        amount: Double,
        paymentMode: String,
        referenceNo: String,
        notes: String,
        onSuccess: () -> Unit = {},
    ) {
        viewModelScope.launch {
            val state = uiState.value
            val result = repository.collectPayment(
                dealer = dealer,
                amount = amount,
                paymentMode = paymentMode,
                referenceNo = referenceNo,
                notes = notes,
                isEffectivelyOnline = state.isEffectivelyOnline,
                currencySymbol = state.preferences.currencySymbol,
            )
            result.onSuccess { receipt ->
                messageFlow.value = if (state.isEffectivelyOnline) {
                    "Receipt ${receipt.receiptNo} recorded"
                } else {
                    "Receipt ${receipt.receiptNo} queued offline"
                }
                onSuccess()
            }.onFailure { err ->
                messageFlow.value = err.message ?: "Payment failed"
            }
        }
    }

    fun adjustStock(
        product: ProductEntity,
        type: String,
        qty: Int,
        reason: String,
        onSuccess: () -> Unit = {},
    ) {
        viewModelScope.launch {
            val state = uiState.value
            val result = repository.adjustStock(
                product = product,
                type = type,
                qty = qty,
                reason = reason,
                isEffectivelyOnline = state.isEffectivelyOnline,
            )
            result.onSuccess {
                messageFlow.value = if (state.isEffectivelyOnline) {
                    "Stock updated for ${product.name}"
                } else {
                    "Stock change queued offline"
                }
                onSuccess()
            }.onFailure { err ->
                messageFlow.value = err.message ?: "Stock update failed"
            }
        }
    }

    fun addDealer(
        shopName: String,
        ownerName: String,
        territory: String,
        phone: String,
        address: String,
        tier: String,
        creditLimit: Double,
        srName: String,
        onSuccess: () -> Unit = {},
    ) {
        viewModelScope.launch {
            repository.addDealer(shopName, ownerName, territory, phone, address, tier, creditLimit, srName)
                .onSuccess {
                    messageFlow.value = "Dealer ${it.shopName} added"
                    onSuccess()
                }
                .onFailure {
                    messageFlow.value = it.message ?: "Could not add dealer"
                }
        }
    }

    fun updateOrderStatus(orderId: Long, status: String) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, status)
            messageFlow.value = "Order updated to $status"
        }
    }

    fun syncNow() {
        viewModelScope.launch {
            val state = uiState.value
            if (!state.isEffectivelyOnline) {
                messageFlow.value = "Currently offline — disable Offline Mode or reconnect to sync."
                return@launch
            }
            if (isSyncing.value) return@launch
            isSyncing.value = true
            try {
                val syncedCount = repository.syncPendingQueue()
                messageFlow.value = if (syncedCount > 0) {
                    "Synced $syncedCount offline record${if (syncedCount == 1) "" else "s"}"
                } else {
                    "Everything is up to date"
                }
            } finally {
                isSyncing.value = false
            }
        }
    }

    fun setForceOffline(offline: Boolean) {
        viewModelScope.launch {
            preferencesManager.setForceOffline(offline)
            val state = uiState.value
            if (!offline && state.isDeviceOnline && state.preferences.autoSyncOnReconnect && state.pendingSyncCount > 0) {
                syncNow()
            } else {
                messageFlow.value = if (offline) {
                    "Offline Mode enabled — changes will queue locally"
                } else {
                    "Back online"
                }
            }
        }
    }

    fun clearSyncedHistory() {
        viewModelScope.launch {
            repository.clearSyncedHistory()
            messageFlow.value = "Cleared synced queue logs"
        }
    }

    fun markNotificationRead(id: Long) {
        viewModelScope.launch { repository.markNotificationRead(id) }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsRead()
            messageFlow.value = "All alerts marked read"
        }
    }

    fun deleteNotification(id: Long) {
        viewModelScope.launch { repository.deleteNotification(id) }
    }

    fun setNotificationToggle(category: String, enabled: Boolean) {
        viewModelScope.launch { preferencesManager.setNotificationToggle(category, enabled) }
    }

    fun setPushEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesManager.setPushEnabled(enabled) }
    }

    fun setAutoSync(enabled: Boolean) {
        viewModelScope.launch { preferencesManager.setAutoSync(enabled) }
    }

    fun setCurrencySymbol(symbol: String) {
        viewModelScope.launch {
            preferencesManager.setCurrencySymbol(symbol)
            messageFlow.value = "Currency updated to $symbol"
        }
    }

    fun setThemeMode(mode: String) {
        viewModelScope.launch { preferencesManager.setThemeMode(mode) }
    }

    fun setLanguage(code: String) {
        viewModelScope.launch {
            preferencesManager.setLanguage(code)
            messageFlow.value = if (code == "BN") "ভাষা বাংলায় পরিবর্তিত হয়েছে" else "Language switched to English"
        }
    }

    fun login(role: String, identifier: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            val state = uiState.value
            val displayName = when (role) {
                "DEALER" -> {
                    state.dealers.firstOrNull {
                        it.code.equals(identifier, ignoreCase = true) ||
                            it.phone.contains(identifier.takeLast(6))
                    }?.shopName ?: "Padma Krishi Bhandar"
                }
                "OFFICER" -> {
                    state.salesReps.firstOrNull {
                        it.code.equals(identifier, ignoreCase = true) ||
                            it.phone.contains(identifier.takeLast(6))
                    }?.name ?: "Tanvir Ahmed"
                }
                else -> "Fortune Crop HQ"
            }
            preferencesManager.saveSession(
                role = role,
                displayName = displayName,
                identifier = identifier.trim(),
            )
            onSuccess()
        }
    }

    fun logout() {
        viewModelScope.launch {
            preferencesManager.clearSession()
        }
    }

    fun updateCompanyProfile(name: String, address: String, phone: String, email: String) {
        viewModelScope.launch {
            preferencesManager.saveCompanyProfile(name, address, phone, email)
            val isBangla = uiState.value.preferences.languageCode == "BN"
            messageFlow.value = if (isBangla) {
                "কোম্পানির নাম ও ঠিকানা সেভ হয়েছে"
            } else {
                "Company profile & address saved"
            }
        }
    }

    fun updateCompanyLogoFromUri(uri: Uri) {
        viewModelScope.launch {
            val oldPath = uiState.value.preferences.companyLogoPath
            val savedPath = CompanyLogoHelper.saveLogoFromUri(getApplication(), uri, oldPath)
            val isBangla = uiState.value.preferences.languageCode == "BN"
            if (savedPath != null) {
                preferencesManager.saveCompanyLogoPath(savedPath)
                messageFlow.value = if (isBangla) "কোম্পানি লোগো আপডেট হয়েছে" else "Company logo updated"
            } else {
                messageFlow.value = if (isBangla) "লোগো সেভ করা যায়নি" else "Could not load selected logo"
            }
        }
    }

    fun clearCompanyLogo() {
        viewModelScope.launch {
            val oldPath = uiState.value.preferences.companyLogoPath
            CompanyLogoHelper.deleteLogoFile(getApplication(), oldPath)
            preferencesManager.saveCompanyLogoPath("")
            val isBangla = uiState.value.preferences.languageCode == "BN"
            messageFlow.value = if (isBangla) "ডিফল্ট লোগো ফিরিয়ে আনা হয়েছে" else "Reset to default logo"
        }
    }

    fun sendTestPushAlert() {
        viewModelScope.launch {
            repository.sendTestPushAlert()
            messageFlow.value = "Push alert sent & added to Alerts"
        }
    }

    private data class DataGroupA(
        val products: List<ProductEntity>,
        val dealers: List<DealerEntity>,
        val orders: List<OrderEntity>,
        val collections: List<PaymentCollectionEntity>,
        val movements: List<StockMovementEntity>,
    )

    private data class DataGroupB(
        val salesReps: List<SalesRepEntity>,
        val notifications: List<NotificationEntity>,
        val unreadCount: Int,
        val syncQueue: List<SyncQueueEntity>,
        val pendingCount: Int,
    )

    private data class SystemGroup(
        val preferences: DmsPreferences,
        val online: Boolean,
        val syncing: Boolean,
    )
}
