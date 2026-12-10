package com.example.data

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@JsonClass(generateAdapter = true)
data class BackupProduct(
    val id: Long,
    val name: String,
    val flavor: String = "",
    val category: String = "Shake",
    val sku: String = "",
    val quantity: Int = 0,
    val lowStockThreshold: Int = 3,
    val costPrice: Double = 0.0,
    val sellingPrice: Double = 0.0,
    val volumePoints: Double = 0.0,
    val notes: String = "",
    val updatedAt: Long = 0L
)

@JsonClass(generateAdapter = true)
data class BackupOrder(
    val id: Long,
    val customerName: String,
    val customerPhone: String = "",
    val productId: Long? = null,
    val productName: String,
    val quantity: Int = 1,
    val unitPrice: Double = 0.0,
    val totalAmount: Double = 0.0,
    val paidAmount: Double = 0.0,
    val isDelivered: Boolean = true,
    val orderDateMillis: Long = 0L,
    val reminderAtMillis: Long? = null,
    val reminderNote: String = "",
    val notes: String = ""
)

@JsonClass(generateAdapter = true)
data class BackupDownline(
    val id: Long,
    val name: String,
    val phone: String = "",
    val memberCode: String = "",
    val rank: String = "Distributor",
    val city: String = "",
    val joinDateMillis: Long = 0L,
    val monthlyTargetSales: Double = 0.0,
    val monthlyTargetVp: Double = 0.0,
    val isActive: Boolean = true,
    val notes: String = ""
)

@JsonClass(generateAdapter = true)
data class BackupWorkLog(
    val id: Long,
    val downlineId: Long,
    val activityType: String = "Order",
    val salesAmount: Double = 0.0,
    val volumePoints: Double = 0.0,
    val dateMillis: Long = 0L,
    val notes: String = ""
)

@JsonClass(generateAdapter = true)
data class HerbaBackupPayload(
    val version: Int = 1,
    val exportedAtMillis: Long = System.currentTimeMillis(),
    val ownerName: String = "",
    val currencySymbol: String = "₹",
    val languageCode: String = "en",
    val products: List<BackupProduct> = emptyList(),
    val orders: List<BackupOrder> = emptyList(),
    val downlines: List<BackupDownline> = emptyList(),
    val workLogs: List<BackupWorkLog> = emptyList()
)

data class BackupStats(
    val productCount: Int,
    val orderCount: Int,
    val downlineCount: Int,
    val workLogCount: Int,
    val timestampMillis: Long
)

class BackupManager(
    private val context: Context,
    private val database: AppDatabase,
    private val preferencesManager: PreferencesManager
) {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val adapter = moshi.adapter(HerbaBackupPayload::class.java).indent("  ")

    private suspend fun buildPayload(): HerbaBackupPayload {
        val prefs = preferencesManager.preferencesFlow.first()
        val products = database.productDao().getAllSnapshot().map {
            BackupProduct(
                id = it.id,
                name = it.name,
                flavor = it.flavor,
                category = it.category,
                sku = it.sku,
                quantity = it.quantity,
                lowStockThreshold = it.lowStockThreshold,
                costPrice = it.costPrice,
                sellingPrice = it.sellingPrice,
                volumePoints = it.volumePoints,
                notes = it.notes,
                updatedAt = it.updatedAt
            )
        }
        val orders = database.orderDao().getAllSnapshot().map {
            BackupOrder(
                id = it.id,
                customerName = it.customerName,
                customerPhone = it.customerPhone,
                productId = it.productId,
                productName = it.productName,
                quantity = it.quantity,
                unitPrice = it.unitPrice,
                totalAmount = it.totalAmount,
                paidAmount = it.paidAmount,
                isDelivered = it.isDelivered,
                orderDateMillis = it.orderDateMillis,
                reminderAtMillis = it.reminderAtMillis,
                reminderNote = it.reminderNote,
                notes = it.notes
            )
        }
        val downlines = database.downlineDao().getAllSnapshot().map {
            BackupDownline(
                id = it.id,
                name = it.name,
                phone = it.phone,
                memberCode = it.memberCode,
                rank = it.rank,
                city = it.city,
                joinDateMillis = it.joinDateMillis,
                monthlyTargetSales = it.monthlyTargetSales,
                monthlyTargetVp = it.monthlyTargetVp,
                isActive = it.isActive,
                notes = it.notes
            )
        }
        val workLogs = database.downlineWorkLogDao().getAllSnapshot().map {
            BackupWorkLog(
                id = it.id,
                downlineId = it.downlineId,
                activityType = it.activityType,
                salesAmount = it.salesAmount,
                volumePoints = it.volumePoints,
                dateMillis = it.dateMillis,
                notes = it.notes
            )
        }
        return HerbaBackupPayload(
            version = 1,
            exportedAtMillis = System.currentTimeMillis(),
            ownerName = prefs.ownerName,
            currencySymbol = prefs.currencySymbol,
            languageCode = prefs.languageCode,
            products = products,
            orders = orders,
            downlines = downlines,
            workLogs = workLogs
        )
    }

    suspend fun exportToUri(uri: Uri): Result<BackupStats> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = buildPayload()
            val json = adapter.toJson(payload)
            context.contentResolver.openOutputStream(uri)?.use { stream ->
                stream.write(json.toByteArray(Charsets.UTF_8))
                stream.flush()
            } ?: error("Unable to open destination file")
            preferencesManager.setLastBackupMillis(payload.exportedAtMillis)
            BackupStats(
                productCount = payload.products.size,
                orderCount = payload.orders.size,
                downlineCount = payload.downlines.size,
                workLogCount = payload.workLogs.size,
                timestampMillis = payload.exportedAtMillis
            )
        }
    }

    suspend fun createShareableBackupUri(): Result<Pair<Uri, BackupStats>> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = buildPayload()
            val json = adapter.toJson(payload)
            val backupsDir = File(context.cacheDir, "backups").apply { mkdirs() }
            val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date(payload.exportedAtMillis))
            val outFile = File(backupsDir, "HLM_Backup_$stamp.json")
            outFile.writeText(json, Charsets.UTF_8)
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )
            preferencesManager.setLastBackupMillis(payload.exportedAtMillis)
            uri to BackupStats(
                productCount = payload.products.size,
                orderCount = payload.orders.size,
                downlineCount = payload.downlines.size,
                workLogCount = payload.workLogs.size,
                timestampMillis = payload.exportedAtMillis
            )
        }
    }

    suspend fun parseBackupFromUri(uri: Uri): Result<HerbaBackupPayload> = withContext(Dispatchers.IO) {
        runCatching {
            val json = context.contentResolver.openInputStream(uri)?.use { stream ->
                stream.bufferedReader(Charsets.UTF_8).readText()
            } ?: error("Unable to read backup file")
            adapter.fromJson(json) ?: error("Invalid backup file format")
        }
    }

    suspend fun restorePayload(payload: HerbaBackupPayload): Result<BackupStats> = withContext(Dispatchers.IO) {
        runCatching {
            val products = payload.products.map {
                ProductEntity(
                    id = it.id,
                    name = it.name,
                    flavor = it.flavor,
                    category = it.category,
                    sku = it.sku,
                    quantity = it.quantity,
                    lowStockThreshold = it.lowStockThreshold,
                    costPrice = it.costPrice,
                    sellingPrice = it.sellingPrice,
                    volumePoints = it.volumePoints,
                    notes = it.notes,
                    updatedAt = it.updatedAt
                )
            }
            val orders = payload.orders.map {
                OrderEntity(
                    id = it.id,
                    customerName = it.customerName,
                    customerPhone = it.customerPhone,
                    productId = it.productId,
                    productName = it.productName,
                    quantity = it.quantity,
                    unitPrice = it.unitPrice,
                    totalAmount = it.totalAmount,
                    paidAmount = it.paidAmount,
                    isDelivered = it.isDelivered,
                    orderDateMillis = it.orderDateMillis,
                    reminderAtMillis = it.reminderAtMillis,
                    reminderNote = it.reminderNote,
                    notes = it.notes
                )
            }
            val downlines = payload.downlines.map {
                DownlineEntity(
                    id = it.id,
                    name = it.name,
                    phone = it.phone,
                    memberCode = it.memberCode,
                    rank = it.rank,
                    city = it.city,
                    joinDateMillis = it.joinDateMillis,
                    monthlyTargetSales = it.monthlyTargetSales,
                    monthlyTargetVp = it.monthlyTargetVp,
                    isActive = it.isActive,
                    notes = it.notes
                )
            }
            val validDownlineIds = downlines.map { it.id }.toSet()
            val workLogs = payload.workLogs
                .filter { it.downlineId in validDownlineIds }
                .map {
                    DownlineWorkLogEntity(
                        id = it.id,
                        downlineId = it.downlineId,
                        activityType = it.activityType,
                        salesAmount = it.salesAmount,
                        volumePoints = it.volumePoints,
                        dateMillis = it.dateMillis,
                        notes = it.notes
                    )
                }

            database.replaceAllData(products, orders, downlines, workLogs)
            if (payload.ownerName.isNotBlank()) preferencesManager.setOwnerName(payload.ownerName)
            if (payload.currencySymbol.isNotBlank()) preferencesManager.setCurrency(payload.currencySymbol)
            if (payload.languageCode.isNotBlank()) preferencesManager.setLanguage(payload.languageCode)

            BackupStats(
                productCount = products.size,
                orderCount = orders.size,
                downlineCount = downlines.size,
                workLogCount = workLogs.size,
                timestampMillis = System.currentTimeMillis()
            )
        }
    }

    fun defaultBackupFileName(): String {
        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
        return "HLM_Backup_$stamp.json"
    }
}
