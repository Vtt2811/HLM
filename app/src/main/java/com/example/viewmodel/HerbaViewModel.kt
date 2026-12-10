package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.AppPreferences
import com.example.data.DownlineEntity
import com.example.data.DownlineWorkLogEntity
import com.example.data.HerbaBackupPayload
import com.example.data.HerbaRepository
import com.example.data.OrderEntity
import com.example.data.PreferencesManager
import com.example.data.ProductEntity
import com.example.ui.theme.AppThemeMode
import com.example.util.Formatters
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DownlineSummary(
    val member: DownlineEntity,
    val totalSales: Double,
    val totalVp: Double,
    val monthSales: Double,
    val monthVp: Double,
    val logCount: Int,
    val lastWorkDateMillis: Long?
)

data class HerbaUiState(
    val products: List<ProductEntity> = emptyList(),
    val orders: List<OrderEntity> = emptyList(),
    val downlines: List<DownlineEntity> = emptyList(),
    val workLogs: List<DownlineWorkLogEntity> = emptyList(),
    val downlineSummaries: List<DownlineSummary> = emptyList(),
    val preferences: AppPreferences = AppPreferences(),
    val todaySalesTotal: Double = 0.0,
    val todayOrdersCount: Int = 0,
    val monthSalesTotal: Double = 0.0,
    val totalPaymentRemaining: Double = 0.0,
    val pendingPaymentOrdersCount: Int = 0,
    val pendingDeliveryOrdersCount: Int = 0,
    val lowStockProducts: List<ProductEntity> = emptyList(),
    val followUpOrders: List<OrderEntity> = emptyList(),
    val activeDownlinesCount: Int = 0,
    val monthTeamSales: Double = 0.0,
    val monthTeamVp: Double = 0.0,
    val totalStockUnits: Int = 0,
    val totalStockValue: Double = 0.0
)

class HerbaViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getInstance(application)
    private val preferencesManager = PreferencesManager(application)
    private val repository = HerbaRepository(application, database, preferencesManager)

    val uiState: StateFlow<HerbaUiState> = combine(
        repository.productsFlow,
        repository.ordersFlow,
        repository.downlinesFlow,
        repository.workLogsFlow,
        repository.preferencesFlow
    ) { products, orders, downlines, workLogs, prefs ->
        val todayOrders = orders.filter { Formatters.isToday(it.orderDateMillis) }
        val monthOrders = orders.filter { Formatters.isCurrentMonth(it.orderDateMillis) }
        val paymentDueOrders = orders.filter { it.isPaymentRemaining }
        val pendingDeliveryOrders = orders.filter { it.isPendingOrder }
        val lowStock = products.filter { it.isLowStock }.sortedBy { it.quantity }

        val followUps = orders
            .filter { it.isPaymentRemaining || it.isPendingOrder || (it.reminderAtMillis != null && it.reminderAtMillis > 0L) }
            .sortedWith(
                compareBy<OrderEntity>(
                    { it.reminderAtMillis ?: Long.MAX_VALUE },
                    { -it.remainingAmount }
                )
            )

        val logsByMember = workLogs.groupBy { it.downlineId }
        val summaries = downlines.map { member ->
            val memberLogs = logsByMember[member.id].orEmpty()
            val monthLogs = memberLogs.filter { Formatters.isCurrentMonth(it.dateMillis) }
            DownlineSummary(
                member = member,
                totalSales = memberLogs.sumOf { it.salesAmount },
                totalVp = memberLogs.sumOf { it.volumePoints },
                monthSales = monthLogs.sumOf { it.salesAmount },
                monthVp = monthLogs.sumOf { it.volumePoints },
                logCount = memberLogs.size,
                lastWorkDateMillis = memberLogs.maxOfOrNull { it.dateMillis }
            )
        }

        val monthWorkLogs = workLogs.filter { Formatters.isCurrentMonth(it.dateMillis) }

        HerbaUiState(
            products = products,
            orders = orders,
            downlines = downlines,
            workLogs = workLogs,
            downlineSummaries = summaries,
            preferences = prefs,
            todaySalesTotal = todayOrders.sumOf { it.totalAmount },
            todayOrdersCount = todayOrders.size,
            monthSalesTotal = monthOrders.sumOf { it.totalAmount },
            totalPaymentRemaining = paymentDueOrders.sumOf { it.remainingAmount },
            pendingPaymentOrdersCount = paymentDueOrders.size,
            pendingDeliveryOrdersCount = pendingDeliveryOrders.size,
            lowStockProducts = lowStock,
            followUpOrders = followUps,
            activeDownlinesCount = downlines.count { it.isActive },
            monthTeamSales = monthWorkLogs.sumOf { it.salesAmount },
            monthTeamVp = monthWorkLogs.sumOf { it.volumePoints },
            totalStockUnits = products.sumOf { it.quantity },
            totalStockValue = products.sumOf { it.quantity * it.sellingPrice }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HerbaUiState()
    )

    private val _pendingRestorePayload = MutableStateFlow<HerbaBackupPayload?>(null)
    val pendingRestorePayload: StateFlow<HerbaBackupPayload?> = _pendingRestorePayload.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _shareBackupUri = MutableStateFlow<Uri?>(null)
    val shareBackupUri: StateFlow<Uri?> = _shareBackupUri.asStateFlow()

    fun consumeSnackbar() {
        _snackbarMessage.value = null
    }

    fun consumeShareBackupUri() {
        _shareBackupUri.value = null
    }

    fun dismissRestorePreview() {
        _pendingRestorePayload.value = null
    }

    fun defaultBackupFileName(): String = repository.defaultBackupFileName()

    // --- Stock actions ---
    fun saveProduct(product: ProductEntity) {
        viewModelScope.launch { repository.saveProduct(product) }
    }

    fun adjustStock(productId: Long, delta: Int) {
        viewModelScope.launch { repository.adjustProductStock(productId, delta) }
    }

    fun deleteProduct(product: ProductEntity) {
        viewModelScope.launch { repository.deleteProduct(product) }
    }

    // --- Order / Sales actions ---
    fun saveOrder(
        order: OrderEntity,
        deductStock: Boolean,
        reminderTitle: String,
        reminderBody: String
    ) {
        viewModelScope.launch {
            repository.saveOrder(order, deductStock, reminderTitle, reminderBody)
        }
    }

    fun recordPayment(order: OrderEntity, amount: Double) {
        if (amount <= 0.0) return
        viewModelScope.launch { repository.recordPayment(order, amount) }
    }

    fun markDelivered(order: OrderEntity) {
        viewModelScope.launch { repository.markOrderDelivered(order) }
    }

    fun deleteOrder(order: OrderEntity) {
        viewModelScope.launch { repository.deleteOrder(order) }
    }

    // --- Downline actions ---
    fun saveDownline(downline: DownlineEntity) {
        viewModelScope.launch { repository.saveDownline(downline) }
    }

    fun deleteDownline(downline: DownlineEntity) {
        viewModelScope.launch { repository.deleteDownline(downline) }
    }

    fun addWorkLog(log: DownlineWorkLogEntity) {
        viewModelScope.launch { repository.addWorkLog(log) }
    }

    fun deleteWorkLog(log: DownlineWorkLogEntity) {
        viewModelScope.launch { repository.deleteWorkLog(log) }
    }

    // --- Preferences actions ---
    fun setLanguage(code: String) {
        viewModelScope.launch { repository.setLanguage(code) }
    }

    fun setCurrency(symbol: String) {
        viewModelScope.launch { repository.setCurrency(symbol) }
    }

    fun setLargeText(enabled: Boolean) {
        viewModelScope.launch { repository.setLargeText(enabled) }
    }

    fun setHighContrast(enabled: Boolean) {
        viewModelScope.launch { repository.setHighContrast(enabled) }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { repository.setThemeMode(mode) }
    }

    fun setOwnerName(name: String) {
        viewModelScope.launch { repository.setOwnerName(name) }
    }

    // --- Offline Backup & Restore ---
    fun exportBackupToUri(uri: Uri, successMsg: String, errorMsg: String) {
        viewModelScope.launch {
            val result = repository.exportBackupToUri(uri)
            _snackbarMessage.value = if (result.isSuccess) successMsg else errorMsg
        }
    }

    fun createShareableBackup(errorMsg: String) {
        viewModelScope.launch {
            val result = repository.createShareableBackup()
            result.onSuccess { (uri, _) ->
                _shareBackupUri.value = uri
            }.onFailure {
                _snackbarMessage.value = errorMsg
            }
        }
    }

    fun inspectBackupUri(uri: Uri, errorMsg: String) {
        viewModelScope.launch {
            val result = repository.parseBackupFromUri(uri)
            result.onSuccess { payload ->
                _pendingRestorePayload.value = payload
            }.onFailure {
                _snackbarMessage.value = errorMsg
            }
        }
    }

    fun confirmRestore(successMsg: String, errorMsg: String) {
        val payload = _pendingRestorePayload.value ?: return
        _pendingRestorePayload.value = null
        viewModelScope.launch {
            val result = repository.restoreBackupPayload(payload)
            _snackbarMessage.value = if (result.isSuccess) successMsg else errorMsg
        }
    }
}
