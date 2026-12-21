package com.example.data

import android.content.Context
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

data class DraftOrderLine(
    val product: ProductEntity,
    val qty: Int,
)

class DealerRepository(
    private val context: Context,
    private val db: AppDatabase,
    private val preferencesManager: PreferencesManager,
) {
    val products: Flow<List<ProductEntity>> = db.productDao().observeAll()
    val dealers: Flow<List<DealerEntity>> = db.dealerDao().observeAll()
    val orders: Flow<List<OrderEntity>> = db.orderDao().observeAll()
    val collections: Flow<List<PaymentCollectionEntity>> = db.collectionDao().observeAll()
    val stockMovements: Flow<List<StockMovementEntity>> = db.stockMovementDao().observeAll()
    val salesReps: Flow<List<SalesRepEntity>> = db.salesRepDao().observeAll()
    val notifications: Flow<List<NotificationEntity>> = db.notificationDao().observeAll()
    val unreadNotificationCount: Flow<Int> = db.notificationDao().observeUnreadCount()
    val syncQueue: Flow<List<SyncQueueEntity>> = db.syncQueueDao().observeAll()
    val pendingSyncCount: Flow<Int> = db.syncQueueDao().observePendingCount()
    val preferences: Flow<DmsPreferences> = preferencesManager.preferencesFlow

    fun observeOrderItems(orderId: Long): Flow<List<OrderItemEntity>> =
        db.orderDao().observeItems(orderId)

    suspend fun getOrderItems(orderId: Long): List<OrderItemEntity> =
        db.orderDao().getItems(orderId)

    suspend fun ensureSeeded() {
        seedIfEmpty(db)
    }

    suspend fun createOrder(
        dealer: DealerEntity,
        lines: List<DraftOrderLine>,
        discount: Double,
        paidAmount: Double,
        notes: String,
        isEffectivelyOnline: Boolean,
        currencySymbol: String,
        placedByRole: String = "COMPANY",
    ): Result<OrderEntity> = runCatching {
        require(lines.isNotEmpty()) { "Select at least one product." }
        val now = System.currentTimeMillis()
        val prefs = preferencesManager.preferencesFlow.first()

        val subtotal = lines.sumOf { it.product.dealerRate * it.qty }
        val appliedDiscount = discount.coerceIn(0.0, subtotal)
        val taxable = (subtotal - appliedDiscount).coerceAtLeast(0.0)
        val tax = taxable * 0.05 // 5% VAT / GST
        val total = taxable + tax
        val actualPaid = paidAmount.coerceIn(0.0, total)
        val due = (total - actualPaid).coerceAtLeast(0.0)

        val paymentStatus = when {
            due <= 0.01 -> PaymentStatus.PAID
            actualPaid > 0.0 -> PaymentStatus.PARTIAL
            else -> PaymentStatus.UNPAID
        }
        val requiresApproval = placedByRole == "DEALER" || placedByRole == "OFFICER"
        val orderStatus = if (requiresApproval) OrderStatus.PENDING_APPROVAL else OrderStatus.APPROVED
        val syncStatus = if (isEffectivelyOnline) SyncStatus.SYNCED else SyncStatus.PENDING_SYNC
        val invoiceNo = "FCS-2026-${1049 + (now % 900).toInt()}"

        val order = OrderEntity(
            invoiceNo = invoiceNo,
            dealerId = dealer.id,
            dealerName = dealer.shopName,
            territory = dealer.territory,
            srName = dealer.srName,
            createdAt = now,
            status = orderStatus,
            paymentStatus = paymentStatus,
            syncStatus = syncStatus,
            subtotal = subtotal,
            discount = appliedDiscount,
            tax = tax,
            totalAmount = total,
            paidAmount = actualPaid,
            notes = notes.ifBlank {
                if (requiresApproval) "Submitted by $placedByRole — awaiting Company approval"
                else if (isEffectivelyOnline) "Approved & billed by Company HQ"
                else "Saved offline awaiting sync"
            },
            itemCount = lines.size,
            placedByRole = placedByRole,
        )

        val orderId = db.orderDao().insert(order)
        val orderItems = lines.map { line ->
            OrderItemEntity(
                orderId = orderId,
                productId = line.product.id,
                productName = line.product.name,
                packSize = line.product.packSize,
                qty = line.qty,
                unitRate = line.product.dealerRate,
                lineTotal = line.product.dealerRate * line.qty,
            )
        }
        db.orderDao().insertItems(orderItems)

        if (!requiresApproval) {
            // Company direct order sells immediately: deduct stock & update dealer ledger
            finalizeOrderSale(order.copy(id = orderId), orderItems, dealer, prefs, currencySymbol, now)
        }

        if (!isEffectivelyOnline) {
            db.syncQueueDao().insert(
                SyncQueueEntity(
                    entityType = "ORDER",
                    entityId = orderId,
                    summary = "Order $invoiceNo • ${dealer.shopName}",
                    operation = "CREATE",
                    createdAt = now,
                    status = SyncStatus.PENDING_SYNC,
                ),
            )
        }

        if (requiresApproval) {
            val roleName = if (placedByRole == "DEALER") "Dealer" else "Officer"
            val notifTitle = "Approval Needed: $invoiceNo"
            val notifBody = "$roleName placed an order for ${dealer.shopName} ($currencySymbol${formatAmount(total)}). Approve in Company portal to sell."
            insertAndDispatchNotification(
                title = notifTitle,
                message = notifBody,
                category = NotificationCategory.ORDER,
                actionTab = "orders",
                referenceId = invoiceNo,
                prefs = prefs,
                targetRole = "COMPANY",
            )
        } else {
            insertAndDispatchNotification(
                title = "Order Approved & Sold: $invoiceNo",
                message = "${dealer.shopName} • $currencySymbol${formatAmount(total)} stock deducted.",
                category = NotificationCategory.ORDER,
                actionTab = "orders",
                referenceId = invoiceNo,
                prefs = prefs,
                targetRole = "ALL",
            )
        }

        order.copy(id = orderId)
    }

    suspend fun approveOrder(
        orderId: Long,
        currencySymbol: String,
    ): Result<OrderEntity> = runCatching {
        val order = db.orderDao().getById(orderId) ?: error("Order not found.")
        require(order.status == OrderStatus.PENDING_APPROVAL || order.status == OrderStatus.DRAFT) {
            "Order is already ${order.status}."
        }
        val items = db.orderDao().getItems(orderId)
        val dealer = db.dealerDao().getById(order.dealerId) ?: error("Dealer not found.")
        val prefs = preferencesManager.preferencesFlow.first()
        val now = System.currentTimeMillis()

        val updated = order.copy(status = OrderStatus.APPROVED)
        db.orderDao().update(updated)
        finalizeOrderSale(updated, items, dealer, prefs, currencySymbol, now)

        insertAndDispatchNotification(
            title = "Order Approved & Sold: ${order.invoiceNo}",
            message = "${dealer.shopName} • $currencySymbol${formatAmount(order.totalAmount)} approved by Company. Stock deducted.",
            category = NotificationCategory.ORDER,
            actionTab = "orders",
            referenceId = order.invoiceNo,
            prefs = prefs,
            targetRole = order.placedByRole,
        )
        updated
    }

    suspend fun rejectOrder(orderId: Long): Result<OrderEntity> = runCatching {
        val order = db.orderDao().getById(orderId) ?: error("Order not found.")
        val prefs = preferencesManager.preferencesFlow.first()
        val updated = order.copy(status = OrderStatus.CANCELLED)
        db.orderDao().update(updated)
        insertAndDispatchNotification(
            title = "Order Rejected: ${order.invoiceNo}",
            message = "${order.dealerName} order was rejected by Company. No stock was deducted.",
            category = NotificationCategory.ORDER,
            actionTab = "orders",
            referenceId = order.invoiceNo,
            prefs = prefs,
            targetRole = order.placedByRole,
        )
        updated
    }

    suspend fun sendDueReminderNotification(
        dealer: DealerEntity,
        currencySymbol: String,
        isBangla: Boolean,
    ) {
        val prefs = preferencesManager.preferencesFlow.first()
        val title = if (isBangla) {
            "বকেয়া পরিশোধ রিমাইন্ডার: ${dealer.shopName}"
        } else {
            "Due Reminder Sent: ${dealer.shopName}"
        }
        val body = if (isBangla) {
            "বর্তমান বকেয়া ${currencySymbol}${formatAmount(dealer.dueBalance)} — অনুগ্রহ করে পরিশোধ করুন।"
        } else {
            "Outstanding balance ${currencySymbol}${formatAmount(dealer.dueBalance)} reminder dispatched."
        }
        insertAndDispatchNotification(
            title = title,
            message = body,
            category = NotificationCategory.PAYMENT,
            actionTab = "dealers",
            referenceId = dealer.code,
            prefs = prefs,
            targetRole = "DEALER",
        )
    }

    private suspend fun finalizeOrderSale(
        order: OrderEntity,
        items: List<OrderItemEntity>,
        dealer: DealerEntity,
        prefs: DmsPreferences,
        currencySymbol: String,
        now: Long,
    ) {
        for (line in items) {
            val current = db.productDao().getById(line.productId) ?: continue
            val newQty = (current.stockQty - line.qty).coerceAtLeast(0)
            db.productDao().update(current.copy(stockQty = newQty))
            db.stockMovementDao().insert(
                StockMovementEntity(
                    productId = current.id,
                    productName = current.name,
                    type = "OUT",
                    qtyDelta = -line.qty,
                    stockAfter = newQty,
                    reason = "Sold via ${order.invoiceNo}",
                    referenceNo = order.invoiceNo,
                    timestamp = now,
                    syncStatus = order.syncStatus,
                ),
            )
            if (newQty <= current.lowStockThreshold) {
                val title = if (newQty == 0) "Out of Stock: ${current.name}" else "Low Stock: ${current.name}"
                val msg = "$newQty ${current.unitLabel} left after ${order.invoiceNo} (safety level ${current.lowStockThreshold})."
                insertAndDispatchNotification(title, msg, NotificationCategory.STOCK, "inventory", current.sku, prefs, "COMPANY")
            }
        }

        val latestDealer = db.dealerDao().getById(dealer.id) ?: dealer
        db.dealerDao().update(
            latestDealer.copy(
                dueBalance = latestDealer.dueBalance + order.dueAmount,
                totalPurchases = latestDealer.totalPurchases + order.totalAmount,
                lastOrderDate = now,
            ),
        )

        if (order.paidAmount > 0.0) {
            val receiptNo = "RCP-${9042 + (now % 900).toInt()}"
            db.collectionDao().insert(
                PaymentCollectionEntity(
                    receiptNo = receiptNo,
                    dealerId = dealer.id,
                    dealerName = dealer.shopName,
                    amount = order.paidAmount,
                    paymentMode = PaymentMode.CASH,
                    referenceNo = "ON-ORDER-${order.invoiceNo}",
                    balanceBefore = latestDealer.dueBalance + order.totalAmount,
                    balanceAfter = latestDealer.dueBalance + order.dueAmount,
                    collectedAt = now,
                    collectedBy = dealer.srName,
                    syncStatus = order.syncStatus,
                    notes = "Payment on approved ${order.invoiceNo}",
                ),
            )
        }
    }

    suspend fun collectPayment(
        dealer: DealerEntity,
        amount: Double,
        paymentMode: String,
        referenceNo: String,
        notes: String,
        isEffectivelyOnline: Boolean,
        currencySymbol: String,
    ): Result<PaymentCollectionEntity> = runCatching {
        require(amount > 0.0) { "Enter a valid amount." }
        val now = System.currentTimeMillis()
        val prefs = preferencesManager.preferencesFlow.first()
        val latest = db.dealerDao().getById(dealer.id) ?: dealer
        val balanceBefore = latest.dueBalance
        val balanceAfter = (balanceBefore - amount).coerceAtLeast(0.0)
        val syncStatus = if (isEffectivelyOnline) SyncStatus.SYNCED else SyncStatus.PENDING_SYNC
        val receiptNo = "RCP-${9042 + (now % 900).toInt()}"

        val collection = PaymentCollectionEntity(
            receiptNo = receiptNo,
            dealerId = dealer.id,
            dealerName = dealer.shopName,
            amount = amount,
            paymentMode = paymentMode,
            referenceNo = referenceNo.ifBlank { "${paymentMode.take(4).uppercase()}-${(now % 9999)}" },
            balanceBefore = balanceBefore,
            balanceAfter = balanceAfter,
            collectedAt = now,
            collectedBy = dealer.srName,
            syncStatus = syncStatus,
            notes = notes,
        )
        val colId = db.collectionDao().insert(collection)
        db.dealerDao().update(latest.copy(dueBalance = balanceAfter))

        if (!isEffectivelyOnline) {
            db.syncQueueDao().insert(
                SyncQueueEntity(
                    entityType = "COLLECTION",
                    entityId = colId,
                    summary = "Payment $receiptNo • ${dealer.shopName} ($currencySymbol${formatAmount(amount)})",
                    operation = "CREATE",
                    createdAt = now,
                    status = SyncStatus.PENDING_SYNC,
                ),
            )
        }

        val title = if (isEffectivelyOnline) "Payment Collected: $receiptNo" else "Offline Payment Queued"
        val body = "$currencySymbol${formatAmount(amount)} from ${dealer.shopName} via $paymentMode. New due: $currencySymbol${formatAmount(balanceAfter)}."
        insertAndDispatchNotification(title, body, NotificationCategory.PAYMENT, "dealers", receiptNo, prefs)

        collection.copy(id = colId)
    }

    suspend fun adjustStock(
        product: ProductEntity,
        type: String, // "IN", "RETURN", "DAMAGE", "ADJUST"
        qty: Int,
        reason: String,
        isEffectivelyOnline: Boolean,
    ): Result<Unit> = runCatching {
        require(qty > 0) { "Quantity must be greater than zero." }
        val now = System.currentTimeMillis()
        val prefs = preferencesManager.preferencesFlow.first()
        val latest = db.productDao().getById(product.id) ?: product
        val delta = when (type) {
            "IN", "RETURN" -> qty
            "DAMAGE", "OUT" -> -qty
            else -> qty
        }
        val newQty = (latest.stockQty + delta).coerceAtLeast(0)
        val syncStatus = if (isEffectivelyOnline) SyncStatus.SYNCED else SyncStatus.PENDING_SYNC
        val refNo = "${type}-${(now % 9000 + 1000)}"

        db.productDao().update(latest.copy(stockQty = newQty))
        val movId = db.stockMovementDao().insert(
            StockMovementEntity(
                productId = latest.id,
                productName = latest.name,
                type = type,
                qtyDelta = delta,
                stockAfter = newQty,
                reason = reason.ifBlank { "Manual stock $type" },
                referenceNo = refNo,
                timestamp = now,
                syncStatus = syncStatus,
            ),
        )

        if (!isEffectivelyOnline) {
            db.syncQueueDao().insert(
                SyncQueueEntity(
                    entityType = "STOCK",
                    entityId = movId,
                    summary = "Stock $type • ${latest.name} (${if (delta > 0) "+$delta" else "$delta"})",
                    operation = "ADJUST",
                    createdAt = now,
                    status = SyncStatus.PENDING_SYNC,
                ),
            )
        }

        if (newQty <= latest.lowStockThreshold && delta < 0) {
            insertAndDispatchNotification(
                "Low Stock Alert: ${latest.name}",
                "Current stock dropped to $newQty ${latest.unitLabel}. Threshold is ${latest.lowStockThreshold}.",
                NotificationCategory.STOCK,
                "inventory",
                latest.sku,
                prefs,
            )
        }
    }

    suspend fun addDealer(
        shopName: String,
        ownerName: String,
        territory: String,
        phone: String,
        address: String,
        tier: String,
        creditLimit: Double,
        srName: String,
    ): Result<DealerEntity> = runCatching {
        val now = System.currentTimeMillis()
        val dealer = DealerEntity(
            code = "DL-${140 + (now % 500).toInt()}",
            shopName = shopName.trim(),
            ownerName = ownerName.trim(),
            territory = territory.trim(),
            phone = phone.trim(),
            address = address.trim(),
            tier = tier,
            creditLimit = creditLimit,
            dueBalance = 0.0,
            totalPurchases = 0.0,
            lastOrderDate = now,
            srName = srName,
        )
        val id = db.dealerDao().insert(dealer)
        dealer.copy(id = id)
    }

    suspend fun updateOrderStatus(orderId: Long, newStatus: String) {
        db.orderDao().updateStatus(orderId, newStatus)
        val order = db.orderDao().getById(orderId) ?: return
        val prefs = preferencesManager.preferencesFlow.first()
        insertAndDispatchNotification(
            "Order ${order.invoiceNo} $newStatus",
            "${order.dealerName} order status updated to $newStatus.",
            NotificationCategory.ORDER,
            "orders",
            order.invoiceNo,
            prefs,
        )
    }

    suspend fun syncPendingQueue(): Int {
        val pending = db.syncQueueDao().getByStatus(SyncStatus.PENDING_SYNC)
        delay(900)
        db.orderDao().markAllSynced()
        db.collectionDao().markAllSynced()
        db.stockMovementDao().markAllSynced()
        db.syncQueueDao().markAllSynced()
        val now = System.currentTimeMillis()
        preferencesManager.setLastSyncTimestamp(now)

        val prefs = preferencesManager.preferencesFlow.first()
        if (pending.isNotEmpty()) {
            insertAndDispatchNotification(
                "Sync Complete (${pending.size} items)",
                "All offline orders, collections, and stock updates are now synced with Fortune Crop Science.",
                NotificationCategory.SYNC,
                "more",
                "",
                prefs,
            )
        }
        return pending.size
    }

    suspend fun clearSyncedHistory() {
        db.syncQueueDao().clearSynced()
    }

    suspend fun markNotificationRead(id: Long) = db.notificationDao().markRead(id)
    suspend fun markAllNotificationsRead() = db.notificationDao().markAllRead()
    suspend fun deleteNotification(id: Long) = db.notificationDao().deleteById(id)

    suspend fun sendTestPushAlert() {
        val prefs = preferencesManager.preferencesFlow.first()
        insertAndDispatchNotification(
            "Fortune Crop Science Alert",
            "Push notifications and offline sync alerts are active on this device.",
            NotificationCategory.ADVISORY,
            "alerts",
            "TEST",
            prefs,
        )
    }

    private suspend fun insertAndDispatchNotification(
        title: String,
        message: String,
        category: String,
        actionTab: String,
        referenceId: String,
        prefs: DmsPreferences,
        targetRole: String = "ALL",
    ) {
        db.notificationDao().insert(
            NotificationEntity(
                title = title,
                message = message,
                category = category,
                timestamp = System.currentTimeMillis(),
                isRead = false,
                actionTab = actionTab,
                referenceId = referenceId,
                targetRole = targetRole,
            ),
        )
        NotificationHelper.sendNotification(context, title, message, category, prefs)
    }

    private fun formatAmount(amount: Double): String = "%,.0f".format(amount)
}
