package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

object ProductCategory {
    const val INSECTICIDE = "Insecticide"
    const val FUNGICIDE = "Fungicide"
    const val HERBICIDE = "Herbicide"
    const val PGR = "PGR"
    const val MICRONUTRIENT = "Micronutrient"

    val ALL = listOf(INSECTICIDE, FUNGICIDE, HERBICIDE, PGR, MICRONUTRIENT)
}

object OrderStatus {
    const val PENDING_APPROVAL = "Pending Approval"
    const val APPROVED = "Approved"
    const val DRAFT = "Draft"
    const val PENDING = "Pending"
    const val DELIVERED = "Delivered"
    const val CANCELLED = "Cancelled"

    val ALL = listOf(PENDING_APPROVAL, APPROVED, DRAFT, PENDING, DELIVERED, CANCELLED)
}

object PaymentStatus {
    const val PAID = "Paid"
    const val PARTIAL = "Partial"
    const val UNPAID = "Unpaid"
}

object PaymentMode {
    const val CASH = "Cash"
    const val MOBILE = "Mobile Banking"
    const val BANK = "Bank Transfer"
    const val CHEQUE = "Cheque"

    val ALL = listOf(CASH, MOBILE, BANK, CHEQUE)
}

object SyncStatus {
    const val SYNCED = "SYNCED"
    const val PENDING_SYNC = "PENDING_SYNC"
}

object NotificationCategory {
    const val ORDER = "ORDER"
    const val STOCK = "STOCK"
    const val PAYMENT = "PAYMENT"
    const val SYNC = "SYNC"
    const val ADVISORY = "ADVISORY"
}

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sku: String,
    val name: String,
    val formulation: String,
    val category: String,
    val packSize: String,
    val batchNo: String,
    val expiryDate: String,
    val dealerRate: Double,
    val mrp: Double,
    val stockQty: Int,
    val lowStockThreshold: Int,
    val reorderQty: Int,
    val unitLabel: String = "pcs",
    val targetCrops: String = "",
) {
    val isLowStock: Boolean get() = stockQty in 1..lowStockThreshold
    val isOutOfStock: Boolean get() = stockQty <= 0
}

@Entity(tableName = "dealers")
data class DealerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val code: String,
    val shopName: String,
    val ownerName: String,
    val territory: String,
    val phone: String,
    val address: String,
    val tier: String,
    val creditLimit: Double,
    val dueBalance: Double,
    val totalPurchases: Double,
    val lastOrderDate: Long,
    val srName: String,
) {
    val creditUtilization: Float
        get() = if (creditLimit <= 0.0) 0f else (dueBalance / creditLimit).toFloat().coerceIn(0f, 1.5f)
}

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val invoiceNo: String,
    val dealerId: Long,
    val dealerName: String,
    val territory: String,
    val srName: String,
    val createdAt: Long,
    val status: String,
    val paymentStatus: String,
    val syncStatus: String,
    val subtotal: Double,
    val discount: Double,
    val tax: Double,
    val totalAmount: Double,
    val paidAmount: Double,
    val notes: String = "",
    val itemCount: Int = 0,
    val placedByRole: String = "COMPANY", // COMPANY, DEALER, OFFICER
) {
    val dueAmount: Double get() = (totalAmount - paidAmount).coerceAtLeast(0.0)
}

@Entity(tableName = "order_items")
data class OrderItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderId: Long,
    val productId: Long,
    val productName: String,
    val packSize: String,
    val qty: Int,
    val unitRate: Double,
    val lineTotal: Double,
)

@Entity(tableName = "collections")
data class PaymentCollectionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val receiptNo: String,
    val dealerId: Long,
    val dealerName: String,
    val amount: Double,
    val paymentMode: String,
    val referenceNo: String,
    val balanceBefore: Double,
    val balanceAfter: Double,
    val collectedAt: Long,
    val collectedBy: String,
    val syncStatus: String,
    val notes: String = "",
)

@Entity(tableName = "stock_movements")
data class StockMovementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productId: Long,
    val productName: String,
    val type: String, // "IN", "OUT", "RETURN", "DAMAGE", "ADJUST"
    val qtyDelta: Int,
    val stockAfter: Int,
    val reason: String,
    val referenceNo: String,
    val timestamp: Long,
    val syncStatus: String,
)

@Entity(tableName = "sales_reps")
data class SalesRepEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val code: String,
    val name: String,
    val territory: String,
    val phone: String,
    val monthlyTarget: Double,
    val achievedSales: Double,
    val visitsPlanned: Int,
    val visitsCompleted: Int,
    val activeDealers: Int,
    val ordersToday: Int,
    val isActive: Boolean = true,
) {
    val targetProgress: Float
        get() = if (monthlyTarget <= 0.0) 0f else (achievedSales / monthlyTarget).toFloat().coerceIn(0f, 1.5f)
}

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val message: String,
    val category: String,
    val timestamp: Long,
    val isRead: Boolean = false,
    val actionTab: String = "dashboard",
    val referenceId: String = "",
    val targetRole: String = "ALL", // ALL, COMPANY, DEALER, OFFICER
)

@Entity(tableName = "sync_queue")
data class SyncQueueEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val entityType: String, // "ORDER", "COLLECTION", "STOCK"
    val entityId: Long,
    val summary: String,
    val operation: String,
    val createdAt: Long,
    val status: String = SyncStatus.PENDING_SYNC,
    val retryCount: Int = 0,
)
