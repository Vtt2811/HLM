package com.example.data

import android.content.Context
import android.net.Uri
import com.example.reminder.ReminderScheduler
import kotlinx.coroutines.flow.Flow

class HerbaRepository(
    private val context: Context,
    private val database: AppDatabase,
    private val preferencesManager: PreferencesManager
) {
    private val productDao = database.productDao()
    private val orderDao = database.orderDao()
    private val downlineDao = database.downlineDao()
    private val workLogDao = database.downlineWorkLogDao()
    private val backupManager = BackupManager(context, database, preferencesManager)

    val productsFlow: Flow<List<ProductEntity>> = productDao.observeAll()
    val ordersFlow: Flow<List<OrderEntity>> = orderDao.observeAll()
    val downlinesFlow: Flow<List<DownlineEntity>> = downlineDao.observeAll()
    val workLogsFlow: Flow<List<DownlineWorkLogEntity>> = workLogDao.observeAll()
    val preferencesFlow: Flow<AppPreferences> = preferencesManager.preferencesFlow

    fun observeDownline(id: Long): Flow<DownlineEntity?> = downlineDao.observeById(id)
    fun observeWorkLogsForDownline(downlineId: Long): Flow<List<DownlineWorkLogEntity>> =
        workLogDao.observeForDownline(downlineId)

    // --- Stock / Products ---
    suspend fun saveProduct(product: ProductEntity): Long {
        return if (product.id == 0L) {
            productDao.insert(product.copy(updatedAt = System.currentTimeMillis()))
        } else {
            productDao.update(product.copy(updatedAt = System.currentTimeMillis()))
            product.id
        }
    }

    suspend fun adjustProductStock(productId: Long, delta: Int) {
        productDao.adjustQuantity(productId, delta, System.currentTimeMillis())
    }

    suspend fun deleteProduct(product: ProductEntity) {
        productDao.delete(product)
    }

    // --- Sales & Orders ---
    suspend fun saveOrder(
        order: OrderEntity,
        deductStock: Boolean,
        reminderTitle: String,
        reminderBody: String
    ): Long {
        val isNew = order.id == 0L
        val savedId = if (isNew) {
            val id = orderDao.insert(order)
            if (deductStock && order.productId != null && order.quantity > 0) {
                productDao.adjustQuantity(order.productId, -order.quantity, System.currentTimeMillis())
            }
            id
        } else {
            orderDao.update(order)
            order.id
        }

        val reminderAt = order.reminderAtMillis
        if (reminderAt != null && reminderAt > System.currentTimeMillis() && (order.isPaymentRemaining || order.isPendingOrder)) {
            ReminderScheduler.scheduleOrderReminder(
                context = context,
                orderId = savedId,
                triggerAtMillis = reminderAt,
                title = reminderTitle,
                message = reminderBody
            )
        } else {
            ReminderScheduler.cancelOrderReminder(context, savedId)
        }
        return savedId
    }

    suspend fun recordPayment(order: OrderEntity, additionalPayment: Double) {
        val newPaid = (order.paidAmount + additionalPayment).coerceAtMost(order.totalAmount)
        val updated = order.copy(paidAmount = newPaid)
        orderDao.update(updated)
        if (!updated.isPaymentRemaining && !updated.isPendingOrder) {
            ReminderScheduler.cancelOrderReminder(context, updated.id)
        }
    }

    suspend fun markOrderDelivered(order: OrderEntity) {
        val updated = order.copy(isDelivered = true)
        orderDao.update(updated)
        if (!updated.isPaymentRemaining) {
            ReminderScheduler.cancelOrderReminder(context, updated.id)
        }
    }

    suspend fun deleteOrder(order: OrderEntity) {
        ReminderScheduler.cancelOrderReminder(context, order.id)
        orderDao.delete(order)
    }

    // --- Downlines & Work Logs ---
    suspend fun saveDownline(downline: DownlineEntity): Long {
        return if (downline.id == 0L) {
            downlineDao.insert(downline)
        } else {
            downlineDao.update(downline)
            downline.id
        }
    }

    suspend fun deleteDownline(downline: DownlineEntity) {
        downlineDao.delete(downline)
    }

    suspend fun addWorkLog(log: DownlineWorkLogEntity): Long {
        return workLogDao.insert(log)
    }

    suspend fun deleteWorkLog(log: DownlineWorkLogEntity) {
        workLogDao.delete(log)
    }

    // --- Preferences ---
    suspend fun setLanguage(code: String) = preferencesManager.setLanguage(code)
    suspend fun setCurrency(symbol: String) = preferencesManager.setCurrency(symbol)
    suspend fun setLargeText(enabled: Boolean) = preferencesManager.setLargeText(enabled)
    suspend fun setHighContrast(enabled: Boolean) = preferencesManager.setHighContrast(enabled)
    suspend fun setThemeMode(mode: com.example.ui.theme.AppThemeMode) = preferencesManager.setThemeMode(mode)
    suspend fun setOwnerName(name: String) = preferencesManager.setOwnerName(name)

    // --- Backup & Restore ---
    fun defaultBackupFileName(): String = backupManager.defaultBackupFileName()
    suspend fun exportBackupToUri(uri: Uri): Result<BackupStats> = backupManager.exportToUri(uri)
    suspend fun createShareableBackup(): Result<Pair<Uri, BackupStats>> = backupManager.createShareableBackupUri()
    suspend fun parseBackupFromUri(uri: Uri): Result<HerbaBackupPayload> = backupManager.parseBackupFromUri(uri)
    suspend fun restoreBackupPayload(payload: HerbaBackupPayload): Result<BackupStats> =
        backupManager.restorePayload(payload)
}
