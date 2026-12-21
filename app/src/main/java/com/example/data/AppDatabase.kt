package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        ProductEntity::class,
        DealerEntity::class,
        OrderEntity::class,
        OrderItemEntity::class,
        PaymentCollectionEntity::class,
        StockMovementEntity::class,
        SalesRepEntity::class,
        NotificationEntity::class,
        SyncQueueEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun dealerDao(): DealerDao
    abstract fun orderDao(): OrderDao
    abstract fun collectionDao(): CollectionDao
    abstract fun stockMovementDao(): StockMovementDao
    abstract fun salesRepDao(): SalesRepDao
    abstract fun notificationDao(): NotificationDao
    abstract fun syncQueueDao(): SyncQueueDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "fortune_crop_dms.db",
                )
                    .addCallback(SeedCallback(context.applicationContext))
                    .fallbackToDestructiveMigration(true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class SeedCallback(private val appContext: Context) : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            CoroutineScope(Dispatchers.IO).launch {
                val database = getInstance(appContext)
                seedIfEmpty(database)
            }
        }
    }
}

suspend fun seedIfEmpty(database: AppDatabase) {
    if (database.productDao().count() > 0) return
    val now = System.currentTimeMillis()
    database.productDao().insertAll(SeedData.products())
    database.dealerDao().insertAll(SeedData.dealers(now))
    database.salesRepDao().insertAll(SeedData.salesReps())
    database.orderDao().insertAll(SeedData.orders(now))
    database.orderDao().insertItems(SeedData.orderItems())
    database.collectionDao().insertAll(SeedData.collections(now))
    database.stockMovementDao().insertAll(SeedData.stockMovements(now))
    database.notificationDao().insertAll(SeedData.notifications(now))
    database.syncQueueDao().insertAll(SeedData.syncQueue(now))
}
