package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.withTransaction

@Database(
    entities = [
        ProductEntity::class,
        OrderEntity::class,
        DownlineEntity::class,
        DownlineWorkLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun orderDao(): OrderDao
    abstract fun downlineDao(): DownlineDao
    abstract fun downlineWorkLogDao(): DownlineWorkLogDao

    suspend fun replaceAllData(
        products: List<ProductEntity>,
        orders: List<OrderEntity>,
        downlines: List<DownlineEntity>,
        workLogs: List<DownlineWorkLogEntity>
    ) {
        withTransaction {
            downlineWorkLogDao().deleteAll()
            orderDao().deleteAll()
            downlineDao().deleteAll()
            productDao().deleteAll()

            if (products.isNotEmpty()) productDao().insertAll(products)
            if (downlines.isNotEmpty()) downlineDao().insertAll(downlines)
            if (orders.isNotEmpty()) orderDao().insertAll(orders)
            if (workLogs.isNotEmpty()) downlineWorkLogDao().insertAll(workLogs)
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "herbadesk_offline.db"
                ).build().also { INSTANCE = it }
            }
        }

        @androidx.annotation.VisibleForTesting
        fun resetForTest() {
            synchronized(this) {
                INSTANCE?.close()
                INSTANCE = null
            }
        }
    }
}
