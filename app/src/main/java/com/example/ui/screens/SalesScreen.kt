package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.OrderEntity
import com.example.data.ProductEntity
import com.example.i18n.appStrings
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyLedgerCard
import com.example.ui.components.HerbaCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalHerbaColors
import com.example.util.Formatters
import com.example.viewmodel.HerbaUiState
import java.util.Calendar
import kotlin.math.max

enum class SalesFilter { ALL, TODAY, PAYMENT_DUE, PENDING_DELIVERY, COMPLETED }

@Composable
fun SalesScreen(
    state: HerbaUiState,
    initialFilter: SalesFilter,
    onConsumeInitialFilter: () -> Unit,
    onOpenAddOrder: () -> Unit,
    onEditOrder: (OrderEntity) -> Unit,
    onRecordPayment: (OrderEntity, Double) -> Unit,
    onMarkDelivered: (OrderEntity) -> Unit,
    onDeleteOrder: (OrderEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = appStrings()
    val extra = LocalHerbaColors.current
    val context = LocalContext.current
    val currency = state.preferences.currencySymbol

    var activeFilter by remember(initialFilter) { mutableStateOf(initialFilter) }
    var collectTarget by remember { mutableStateOf<OrderEntity?>(null) }
    var deleteTarget by remember { mutableStateOf<OrderEntity?>(null) }

    val filteredOrders = remember(state.orders, activeFilter) {
        when (activeFilter) {
            SalesFilter.ALL -> state.orders
            SalesFilter.TODAY -> state.orders.filter { Formatters.isToday(it.orderDateMillis) }
            SalesFilter.PAYMENT_DUE -> state.orders.filter { it.isPaymentRemaining }
            SalesFilter.PENDING_DELIVERY -> state.orders.filter { it.isPendingOrder }
            SalesFilter.COMPLETED -> state.orders.filter { it.isFullyPaid && it.isDelivered }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Summary Card
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HerbaCard(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = strings.todaySales,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = Formatters.currency(state.todaySalesTotal, currency),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                HerbaCard(
                    containerColor = if (state.totalPaymentRemaining > 0) extra.pendingBg else extra.paidBg,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = strings.paymentDue,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (state.totalPaymentRemaining > 0) extra.pendingInk else extra.paidInk
                        )
                        Text(
                            text = Formatters.currency(state.totalPaymentRemaining, currency),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (state.totalPaymentRemaining > 0) extra.pendingInk else extra.paidInk
                        )
                    }
                }
            }
        }

        // Filter Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val options = listOf(
                    SalesFilter.ALL to strings.filterAll,
                    SalesFilter.TODAY to strings.filterToday,
                    SalesFilter.PAYMENT_DUE to "${strings.filterPaymentDue} (${state.pendingPaymentOrdersCount})",
                    SalesFilter.PENDING_DELIVERY to "${strings.filterPendingDelivery} (${state.pendingDeliveryOrdersCount})",
                    SalesFilter.COMPLETED to strings.filterCompleted
                )
                items(options) { (filter, label) ->
                    FilterChip(
                        selected = activeFilter == filter,
                        onClick = {
                            activeFilter = filter
                            onConsumeInitialFilter()
                        },
                        label = { Text(label) }
                    )
                }
            }
        }

        if (filteredOrders.isEmpty()) {
            item {
                EmptyLedgerCard(
                    title = strings.salesEmptyTitle,
                    subtitle = strings.salesEmptySubtitle,
                    actionLabel = strings.newSaleAction,
                    actionIcon = Icons.Filled.AddShoppingCart,
                    onActionClick = onOpenAddOrder,
                    testTag = "empty_add_sale_button"
                )
            }
        } else {
            items(filteredOrders, key = { it.id }) { order ->
                OrderCard(
                    order = order,
                    currency = currency,
                    onCollectClick = { collectTarget = order },
                    onDeliverClick = { onMarkDelivered(order) },
                    onCallClick = { Formatters.dialPhone(context, order.customerPhone) },
                    onShareClick = { Formatters.shareOrderSummary(context, order, currency) },
                    onEditClick = { onEditOrder(order) },
                    onDeleteClick = { deleteTarget = order }
                )
            }
        }
    }

    collectTarget?.let { order ->
        CollectPaymentDialog(
            order = order,
            currency = currency,
            onDismiss = { collectTarget = null },
            onConfirm = { paidNow ->
                onRecordPayment(order, paidNow)
                collectTarget = null
            }
        )
    }

    deleteTarget?.let { order ->
        ConfirmDeleteDialog(
            itemName = "${order.customerName} • ${order.productName}",
            onDismiss = { deleteTarget = null },
            onConfirm = {
                onDeleteOrder(order)
                deleteTarget = null
            }
        )
    }
}

@Composable
private fun OrderCard(
    order: OrderEntity,
    currency: String,
    onCollectClick: () -> Unit,
    onDeliverClick: () -> Unit,
    onCallClick: () -> Unit,
    onShareClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val strings = appStrings()
    val extra = LocalHerbaColors.current

    HerbaCard(modifier = Modifier.testTag("order_card_${order.id}")) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = order.customerName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${order.productName} × ${order.quantity}  •  ${Formatters.shortDate(order.orderDateMillis)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = Formatters.currency(order.totalAmount, currency),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // Status Badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (order.isPaymentRemaining) {
                    StatusPill(
                        text = "${strings.remainingBadge}: ${Formatters.currency(order.remainingAmount, currency)}",
                        backgroundColor = extra.pendingBg,
                        contentColor = extra.pendingInk,
                        icon = Icons.Filled.Payments
                    )
                } else {
                    StatusPill(
                        text = strings.paidBadge,
                        backgroundColor = extra.paidBg,
                        contentColor = extra.paidInk,
                        icon = Icons.Filled.CheckCircle
                    )
                }

                StatusPill(
                    text = if (order.isDelivered) strings.deliveredLabel else strings.pendingDeliveryLabel,
                    backgroundColor = if (order.isDelivered) MaterialTheme.colorScheme.surfaceVariant else extra.warningBg,
                    contentColor = if (order.isDelivered) MaterialTheme.colorScheme.onSurfaceVariant else extra.warningInk,
                    icon = Icons.Filled.LocalShipping
                )
            }

            // Reminder chip if active
            val remAt = order.reminderAtMillis
            if (remAt != null && (order.isPaymentRemaining || order.isPendingOrder)) {
                val overdue = remAt < System.currentTimeMillis()
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.NotificationsActive,
                        contentDescription = null,
                        tint = if (overdue) extra.alertInk else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = buildString {
                            append(if (overdue) "${strings.overdue} • " else "")
                            append(Formatters.fullDateTime(remAt))
                            if (order.reminderNote.isNotBlank()) append(" — ${order.reminderNote}")
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (overdue) extra.alertInk else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (order.notes.isNotBlank()) {
                Text(
                    text = order.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Action Buttons for pending payments/deliveries
            if (order.isPaymentRemaining || order.isPendingOrder) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (order.isPaymentRemaining) {
                        Button(
                            onClick = onCollectClick,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("collect_payment_${order.id}"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = MaterialTheme.colorScheme.onSecondary
                            )
                        ) {
                            Text(strings.collectPaymentBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    if (order.isPendingOrder) {
                        FilledTonalButton(
                            onClick = onDeliverClick,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("mark_delivered_${order.id}")
                        ) {
                            Text(strings.markDeliveredBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (order.customerPhone.isNotBlank()) {
                    IconButton(onClick = onCallClick) {
                        Icon(
                            Icons.Filled.Call,
                            contentDescription = strings.callCustomerBtn,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                IconButton(onClick = onShareClick) {
                    Icon(
                        Icons.Filled.Share,
                        contentDescription = strings.shareReceiptBtn,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = onEditClick) {
                    Icon(
                        Icons.Filled.Edit,
                        contentDescription = strings.editBtn,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDeleteClick) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = strings.deleteBtn,
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
fun CollectPaymentDialog(
    order: OrderEntity,
    currency: String,
    onDismiss: () -> Unit,
    onConfirm: (Double) -> Unit
) {
    val strings = appStrings()
    var amountText by remember { mutableStateOf(order.remainingAmount.toLong().toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.collectPaymentTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "${order.customerName} • ${strings.remainingLabel}: ${Formatters.currency(order.remainingAmount, currency)}",
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text(strings.amountReceivedLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("collect_amount_input")
                )
                AssistChip(
                    onClick = { amountText = order.remainingAmount.toString() },
                    label = { Text("${strings.payFullRemainingBtn} (${Formatters.currency(order.remainingAmount, currency)})") }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountText.toDoubleOrNull() ?: 0.0
                    if (amt > 0.0) onConfirm(amt)
                },
                modifier = Modifier.testTag("confirm_collect_payment_btn")
            ) {
                Text(strings.saveBtn)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancelBtn) }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditOrderSheet(
    existing: OrderEntity?,
    products: List<ProductEntity>,
    currency: String,
    onDismiss: () -> Unit,
    onSave: (order: OrderEntity, deductStock: Boolean, reminderTitle: String, reminderBody: String) -> Unit
) {
    val strings = appStrings()
    val extra = LocalHerbaColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var customerName by remember { mutableStateOf(existing?.customerName ?: "") }
    var customerPhone by remember { mutableStateOf(existing?.customerPhone ?: "") }
    var selectedProductId by remember { mutableStateOf(existing?.productId) }
    var productName by remember { mutableStateOf(existing?.productName ?: "") }
    var quantityText by remember { mutableStateOf((existing?.quantity ?: 1).toString()) }
    var unitPriceText by remember { mutableStateOf(if ((existing?.unitPrice ?: 0.0) > 0) existing!!.unitPrice.toString() else "") }
    var paidAmountText by remember { mutableStateOf(if (existing != null) existing.paidAmount.toString() else "") }
    var deductStock by remember { mutableStateOf(existing == null) }
    var isDelivered by remember { mutableStateOf(existing?.isDelivered ?: true) }
    var reminderChoice by remember {
        mutableIntStateOf(if (existing?.reminderAtMillis != null) 2 else 0)
    }
    var reminderNote by remember { mutableStateOf(existing?.reminderNote ?: "") }
    var notes by remember { mutableStateOf(existing?.notes ?: "") }

    val qty = (quantityText.toIntOrNull() ?: 1).coerceAtLeast(1)
    val unitPrice = unitPriceText.toDoubleOrNull() ?: 0.0
    val totalAmount = unitPrice * qty
    val paidAmount = (paidAmountText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
    val remaining = max(0.0, totalAmount - paidAmount)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (existing == null) strings.addSaleTitle else strings.editSaleTitle,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = customerName,
                onValueChange = { customerName = it },
                label = { Text("${strings.customerNameLabel} *") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("order_customer_input")
            )

            OutlinedTextField(
                value = customerPhone,
                onValueChange = { customerPhone = it },
                label = { Text(strings.customerPhoneLabel) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Pick Product from Stock
            if (products.isNotEmpty()) {
                Text(
                    text = strings.selectProductLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(products, key = { it.id }) { prod ->
                        val label = listOf(prod.name, prod.flavor).filter { it.isNotBlank() }.joinToString(" ")
                        FilterChip(
                            selected = selectedProductId == prod.id,
                            onClick = {
                                selectedProductId = prod.id
                                productName = label
                                if (prod.sellingPrice > 0) {
                                    unitPriceText = prod.sellingPrice.toString()
                                    if (paidAmountText.isBlank()) {
                                        paidAmountText = (prod.sellingPrice * qty).toString()
                                    }
                                }
                            },
                            label = { Text("$label (${prod.quantity})") }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = productName,
                onValueChange = {
                    productName = it
                    selectedProductId = null
                },
                label = { Text("${strings.customProductOption} *") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("order_product_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = quantityText,
                    onValueChange = { quantityText = it.filter(Char::isDigit) },
                    label = { Text(strings.quantityLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = unitPriceText,
                    onValueChange = { unitPriceText = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text(strings.unitPriceLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("order_price_input")
                )
            }

            if (existing == null && selectedProductId != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = strings.deductFromStockLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(checked = deductStock, onCheckedChange = { deductStock = it })
                }
            }

            // Payment Breakdown Box
            HerbaCard(
                containerColor = if (remaining > 0.01) extra.pendingBg else extra.paidBg
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(strings.totalAmountLabel, style = MaterialTheme.typography.labelMedium)
                        Text(
                            text = Formatters.currency(totalAmount, currency),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(strings.remainingLabel, style = MaterialTheme.typography.labelMedium)
                        Text(
                            text = Formatters.currency(remaining, currency),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (remaining > 0.01) extra.pendingInk else extra.paidInk
                        )
                    }
                }
            }

            OutlinedTextField(
                value = paidAmountText,
                onValueChange = { paidAmountText = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text(strings.paidAmountLabel) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("order_paid_input")
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(
                    onClick = { paidAmountText = totalAmount.toString() },
                    label = { Text(strings.fullPaidQuickBtn) }
                )
                AssistChip(
                    onClick = { paidAmountText = "0" },
                    label = { Text(strings.unpaidQuickBtn) }
                )
            }

            // Order Delivery Status
            Text(
                text = strings.deliveryStatusLabel,
                style = MaterialTheme.typography.labelLarge
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(
                    selected = isDelivered,
                    onClick = { isDelivered = true },
                    label = { Text(strings.deliveredLabel) }
                )
                FilterChip(
                    selected = !isDelivered,
                    onClick = { isDelivered = false },
                    label = { Text(strings.pendingDeliveryLabel) }
                )
            }

            // Reminder Presets
            Text(
                text = strings.setReminderLabel,
                style = MaterialTheme.typography.labelLarge
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val presets = listOf(
                    0 to strings.noReminder,
                    1 to strings.reminderInHours,
                    2 to strings.reminderTomorrow,
                    3 to strings.reminderIn3Days,
                    4 to strings.reminderIn7Days
                )
                items(presets) { (id, label) ->
                    FilterChip(
                        selected = reminderChoice == id,
                        onClick = { reminderChoice = id },
                        label = { Text(label) }
                    )
                }
            }

            if (reminderChoice != 0) {
                OutlinedTextField(
                    value = reminderNote,
                    onValueChange = { reminderNote = it },
                    label = { Text(strings.reminderNoteLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(strings.notesLabel) },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 2
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Text(strings.cancelBtn)
                }
                Button(
                    onClick = {
                        if (customerName.isNotBlank() && productName.isNotBlank()) {
                            val reminderMillis = computeReminderMillis(reminderChoice, existing?.reminderAtMillis)
                            val order = OrderEntity(
                                id = existing?.id ?: 0L,
                                customerName = customerName.trim(),
                                customerPhone = customerPhone.trim(),
                                productId = selectedProductId,
                                productName = productName.trim(),
                                quantity = qty,
                                unitPrice = unitPrice,
                                totalAmount = totalAmount,
                                paidAmount = paidAmount.coerceAtMost(totalAmount),
                                isDelivered = isDelivered,
                                orderDateMillis = existing?.orderDateMillis ?: System.currentTimeMillis(),
                                reminderAtMillis = reminderMillis,
                                reminderNote = reminderNote.trim(),
                                notes = notes.trim()
                            )
                            val remTitle = "${strings.appName}: ${order.customerName}"
                            val remBody = buildString {
                                append("${order.productName} × ${order.quantity}")
                                if (order.isPaymentRemaining) {
                                    append(" • ${strings.remainingBadge}: ${Formatters.currency(order.remainingAmount, currency)}")
                                }
                                if (order.isPendingOrder) {
                                    append(" • ${strings.pendingDeliveryLabel}")
                                }
                                if (order.reminderNote.isNotBlank()) {
                                    append(" (${order.reminderNote})")
                                }
                            }
                            onSave(order, deductStock, remTitle, remBody)
                        }
                    },
                    enabled = customerName.isNotBlank() && productName.isNotBlank(),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("save_order_button")
                ) {
                    Text(strings.saveBtn)
                }
            }
        }
    }
}

private fun computeReminderMillis(choice: Int, existingMillis: Long?): Long? {
    val cal = Calendar.getInstance()
    return when (choice) {
        0 -> null
        1 -> System.currentTimeMillis() + 3L * 60L * 60L * 1000L
        2 -> {
            if (existingMillis != null && existingMillis > System.currentTimeMillis()) {
                existingMillis
            } else {
                cal.add(Calendar.DAY_OF_YEAR, 1)
                cal.set(Calendar.HOUR_OF_DAY, 10)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.timeInMillis
            }
        }
        3 -> {
            cal.add(Calendar.DAY_OF_YEAR, 3)
            cal.set(Calendar.HOUR_OF_DAY, 10)
            cal.set(Calendar.MINUTE, 0)
            cal.timeInMillis
        }
        4 -> {
            cal.add(Calendar.DAY_OF_YEAR, 7)
            cal.set(Calendar.HOUR_OF_DAY, 10)
            cal.set(Calendar.MINUTE, 0)
            cal.timeInMillis
        }
        else -> null
    }
}
