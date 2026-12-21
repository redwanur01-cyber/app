package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY name ASC")
    fun observeAll(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): ProductEntity?

    @Query("SELECT COUNT(*) FROM products")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(product: ProductEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(products: List<ProductEntity>)

    @Update
    suspend fun update(product: ProductEntity)
}

@Dao
interface DealerDao {
    @Query("SELECT * FROM dealers ORDER BY dueBalance DESC, shopName ASC")
    fun observeAll(): Flow<List<DealerEntity>>

    @Query("SELECT * FROM dealers WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): DealerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(dealer: DealerEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(dealers: List<DealerEntity>)

    @Update
    suspend fun update(dealer: DealerEntity)
}

@Dao
interface OrderDao {
    @Query("SELECT * FROM orders ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): OrderEntity?

    @Query("SELECT * FROM order_items WHERE orderId = :orderId ORDER BY id ASC")
    fun observeItems(orderId: Long): Flow<List<OrderItemEntity>>

    @Query("SELECT * FROM order_items WHERE orderId = :orderId ORDER BY id ASC")
    suspend fun getItems(orderId: Long): List<OrderItemEntity>

    @Query("UPDATE orders SET syncStatus = :status WHERE id = :id")
    suspend fun updateSyncStatus(id: Long, status: String)

    @Query("UPDATE orders SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String)

    @Query("UPDATE orders SET syncStatus = :status WHERE syncStatus = :oldStatus")
    suspend fun markAllSynced(oldStatus: String = SyncStatus.PENDING_SYNC, status: String = SyncStatus.SYNCED)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(order: OrderEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(orders: List<OrderEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<OrderItemEntity>)

    @Update
    suspend fun update(order: OrderEntity)
}

@Dao
interface CollectionDao {
    @Query("SELECT * FROM collections ORDER BY collectedAt DESC")
    fun observeAll(): Flow<List<PaymentCollectionEntity>>

    @Query("UPDATE collections SET syncStatus = :status WHERE id = :id")
    suspend fun updateSyncStatus(id: Long, status: String)

    @Query("UPDATE collections SET syncStatus = :status WHERE syncStatus = :oldStatus")
    suspend fun markAllSynced(oldStatus: String = SyncStatus.PENDING_SYNC, status: String = SyncStatus.SYNCED)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(collection: PaymentCollectionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(collections: List<PaymentCollectionEntity>)
}

@Dao
interface StockMovementDao {
    @Query("SELECT * FROM stock_movements ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<StockMovementEntity>>

    @Query("UPDATE stock_movements SET syncStatus = :status WHERE syncStatus = :oldStatus")
    suspend fun markAllSynced(oldStatus: String = SyncStatus.PENDING_SYNC, status: String = SyncStatus.SYNCED)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(movement: StockMovementEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(movements: List<StockMovementEntity>)
}

@Dao
interface SalesRepDao {
    @Query("SELECT * FROM sales_reps ORDER BY achievedSales DESC")
    fun observeAll(): Flow<List<SalesRepEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(reps: List<SalesRepEntity>)
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<NotificationEntity>>

    @Query("SELECT COUNT(*) FROM notifications WHERE isRead = 0")
    fun observeUnreadCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(notification: NotificationEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(notifications: List<NotificationEntity>)

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markRead(id: Long)

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllRead()

    @Query("DELETE FROM notifications WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface SyncQueueDao {
    @Query("SELECT * FROM sync_queue ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<SyncQueueEntity>>

    @Query("SELECT * FROM sync_queue WHERE status = :status ORDER BY createdAt ASC")
    suspend fun getByStatus(status: String = SyncStatus.PENDING_SYNC): List<SyncQueueEntity>

    @Query("SELECT COUNT(*) FROM sync_queue WHERE status = :status")
    fun observePendingCount(status: String = SyncStatus.PENDING_SYNC): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: SyncQueueEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<SyncQueueEntity>)

    @Query("UPDATE sync_queue SET status = :status WHERE status = :oldStatus")
    suspend fun markAllSynced(oldStatus: String = SyncStatus.PENDING_SYNC, status: String = SyncStatus.SYNCED)

    @Query("DELETE FROM sync_queue WHERE status = :status")
    suspend fun clearSynced(status: String = SyncStatus.SYNCED)
}
