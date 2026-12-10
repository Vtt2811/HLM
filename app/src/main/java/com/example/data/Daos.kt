package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY name ASC, flavor ASC")
    fun observeAll(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products ORDER BY id ASC")
    suspend fun getAllSnapshot(): List<ProductEntity>

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): ProductEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(product: ProductEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(products: List<ProductEntity>)

    @Update
    suspend fun update(product: ProductEntity)

    @Delete
    suspend fun delete(product: ProductEntity)

    @Query("UPDATE products SET quantity = MAX(0, quantity + :delta), updatedAt = :updatedAt WHERE id = :id")
    suspend fun adjustQuantity(id: Long, delta: Int, updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM products")
    suspend fun deleteAll()
}

@Dao
interface OrderDao {
    @Query("SELECT * FROM orders ORDER BY orderDateMillis DESC, id DESC")
    fun observeAll(): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders ORDER BY id ASC")
    suspend fun getAllSnapshot(): List<OrderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(order: OrderEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(orders: List<OrderEntity>)

    @Update
    suspend fun update(order: OrderEntity)

    @Delete
    suspend fun delete(order: OrderEntity)

    @Query("DELETE FROM orders")
    suspend fun deleteAll()
}

@Dao
interface DownlineDao {
    @Query("SELECT * FROM downlines ORDER BY isActive DESC, name ASC")
    fun observeAll(): Flow<List<DownlineEntity>>

    @Query("SELECT * FROM downlines WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<DownlineEntity?>

    @Query("SELECT * FROM downlines ORDER BY id ASC")
    suspend fun getAllSnapshot(): List<DownlineEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(downline: DownlineEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(downlines: List<DownlineEntity>)

    @Update
    suspend fun update(downline: DownlineEntity)

    @Delete
    suspend fun delete(downline: DownlineEntity)

    @Query("DELETE FROM downlines")
    suspend fun deleteAll()
}

@Dao
interface DownlineWorkLogDao {
    @Query("SELECT * FROM downline_work_logs ORDER BY dateMillis DESC, id DESC")
    fun observeAll(): Flow<List<DownlineWorkLogEntity>>

    @Query("SELECT * FROM downline_work_logs WHERE downlineId = :downlineId ORDER BY dateMillis DESC, id DESC")
    fun observeForDownline(downlineId: Long): Flow<List<DownlineWorkLogEntity>>

    @Query("SELECT * FROM downline_work_logs ORDER BY id ASC")
    suspend fun getAllSnapshot(): List<DownlineWorkLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: DownlineWorkLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(logs: List<DownlineWorkLogEntity>)

    @Delete
    suspend fun delete(log: DownlineWorkLogEntity)

    @Query("DELETE FROM downline_work_logs")
    suspend fun deleteAll()
}
