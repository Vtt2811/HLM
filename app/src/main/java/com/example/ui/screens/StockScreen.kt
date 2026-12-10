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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ProductCategories
import com.example.data.ProductEntity
import com.example.i18n.appStrings
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyLedgerCard
import com.example.ui.components.HerbaCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalHerbaColors
import com.example.util.Formatters
import com.example.viewmodel.HerbaUiState

@Composable
fun StockScreen(
    state: HerbaUiState,
    initialLowStockOnly: Boolean,
    onConsumeInitialFilter: () -> Unit,
    onOpenAddProduct: () -> Unit,
    onEditProduct: (ProductEntity) -> Unit,
    onAdjustStock: (Long, Int) -> Unit,
    onDeleteProduct: (ProductEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = appStrings()
    val extra = LocalHerbaColors.current
    val currency = state.preferences.currencySymbol

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var lowStockOnly by remember(initialLowStockOnly) { mutableStateOf(initialLowStockOnly) }
    var restockTarget by remember { mutableStateOf<ProductEntity?>(null) }
    var deleteTarget by remember { mutableStateOf<ProductEntity?>(null) }

    val filteredProducts = remember(state.products, searchQuery, selectedCategory, lowStockOnly) {
        state.products.filter { product ->
            val matchesQuery = searchQuery.isBlank() ||
                product.name.contains(searchQuery, ignoreCase = true) ||
                product.flavor.contains(searchQuery, ignoreCase = true) ||
                product.category.contains(searchQuery, ignoreCase = true)
            val matchesCat = selectedCategory == null || product.category == selectedCategory
            val matchesLow = !lowStockOnly || product.isLowStock
            matchesQuery && matchesCat && matchesLow
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Summary Ribbon
        item {
            HerbaCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = strings.totalItemsLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "${state.totalStockUnits} ${strings.unitsLeft}",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = strings.stockValueLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = Formatters.currency(state.totalStockValue, currency),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }

        // Search field
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("stock_search_input"),
                placeholder = { Text(strings.searchStockHint) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )
        }

        // Filter Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = lowStockOnly,
                        onClick = {
                            lowStockOnly = !lowStockOnly
                            onConsumeInitialFilter()
                        },
                        label = { Text("${strings.lowStockOnly} (${state.lowStockProducts.size})") },
                        leadingIcon = if (lowStockOnly) {
                            { Icon(Icons.Filled.WarningAmber, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null
                    )
                }
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text(strings.allCategories) }
                    )
                }
                items(ProductCategories.ALL) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                        label = { Text(cat) }
                    )
                }
            }
        }

        if (filteredProducts.isEmpty()) {
            item {
                EmptyLedgerCard(
                    title = strings.stockEmptyTitle,
                    subtitle = strings.stockEmptySubtitle,
                    actionLabel = strings.addStockAction,
                    actionIcon = Icons.Filled.Inventory2,
                    onActionClick = onOpenAddProduct,
                    testTag = "empty_add_stock_button"
                )
            }
        } else {
            items(filteredProducts, key = { it.id }) { product ->
                ProductStockCard(
                    product = product,
                    currency = currency,
                    onDecrement = { onAdjustStock(product.id, -1) },
                    onIncrement = { onAdjustStock(product.id, 1) },
                    onRestockClick = { restockTarget = product },
                    onEditClick = { onEditProduct(product) },
                    onDeleteClick = { deleteTarget = product }
                )
            }
        }
    }

    restockTarget?.let { product ->
        RestockDialog(
            product = product,
            onDismiss = { restockTarget = null },
            onConfirmAdd = { addQty ->
                onAdjustStock(product.id, addQty)
                restockTarget = null
            }
        )
    }

    deleteTarget?.let { product ->
        ConfirmDeleteDialog(
            itemName = listOf(product.name, product.flavor).filter { it.isNotBlank() }.joinToString(" - "),
            onDismiss = { deleteTarget = null },
            onConfirm = {
                onDeleteProduct(product)
                deleteTarget = null
            }
        )
    }
}

@Composable
private fun ProductStockCard(
    product: ProductEntity,
    currency: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    onRestockClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val strings = appStrings()
    val extra = LocalHerbaColors.current

    val stockBg = when {
        product.quantity == 0 -> extra.alertBg
        product.isLowStock -> extra.warningBg
        else -> extra.paidBg
    }
    val stockInk = when {
        product.quantity == 0 -> extra.alertInk
        product.isLowStock -> extra.warningInk
        else -> extra.paidInk
    }

    HerbaCard(modifier = Modifier.testTag("product_card_${product.id}")) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    val subtitleParts = listOf(product.flavor, product.category)
                        .filter { it.isNotBlank() }
                        .joinToString(" • ")
                    if (subtitleParts.isNotBlank()) {
                        Text(
                            text = subtitleParts,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                StatusPill(
                    text = if (product.quantity == 0) strings.outOfStock else "${product.quantity} ${strings.unitsLeft}",
                    backgroundColor = stockBg,
                    contentColor = stockInk
                )
            }

            // Pricing & VP row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${strings.sellLabel}: ${Formatters.currency(product.sellingPrice, currency)}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (product.costPrice > 0) {
                    Text(
                        text = "${strings.profitLabel}: ${Formatters.currency(product.profitPerUnit, currency)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                if (product.volumePoints > 0) {
                    Text(
                        text = Formatters.vp(product.volumePoints),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Action Controls (big friendly touch targets!)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilledTonalIconButton(
                        onClick = onDecrement,
                        enabled = product.quantity > 0,
                        modifier = Modifier.testTag("stock_dec_${product.id}")
                    ) {
                        Icon(Icons.Filled.Remove, contentDescription = "Decrease stock")
                    }
                    Text(
                        text = "${product.quantity}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    )
                    FilledTonalIconButton(
                        onClick = onIncrement,
                        modifier = Modifier.testTag("stock_inc_${product.id}")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Increase stock")
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    OutlinedButton(
                        onClick = onRestockClick,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("stock_restock_${product.id}")
                    ) {
                        Text(strings.restockBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    IconButton(onClick = onEditClick) {
                        Icon(
                            Icons.Filled.Edit,
                            contentDescription = strings.editBtn,
                            tint = MaterialTheme.colorScheme.primary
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
}

@Composable
private fun RestockDialog(
    product: ProductEntity,
    onDismiss: () -> Unit,
    onConfirmAdd: (Int) -> Unit
) {
    val strings = appStrings()
    var qtyText by remember { mutableStateOf("5") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${strings.restockBtn}: ${product.name}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = qtyText,
                    onValueChange = { qtyText = it.filter(Char::isDigit) },
                    label = { Text(strings.quantityLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(2, 5, 10, 20).forEach { preset ->
                        AssistChip(
                            onClick = { qtyText = preset.toString() },
                            label = { Text("+$preset") }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val add = qtyText.toIntOrNull() ?: 0
                    if (add > 0) onConfirmAdd(add)
                }
            ) { Text(strings.saveBtn) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancelBtn) }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditProductSheet(
    existing: ProductEntity?,
    onDismiss: () -> Unit,
    onSave: (ProductEntity) -> Unit
) {
    val strings = appStrings()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var name by remember { mutableStateOf(existing?.name ?: "") }
    var flavor by remember { mutableStateOf(existing?.flavor ?: "") }
    var category by remember { mutableStateOf(existing?.category ?: ProductCategories.ALL.first()) }
    var quantity by remember { mutableStateOf((existing?.quantity ?: 5).toString()) }
    var lowStockAt by remember { mutableStateOf((existing?.lowStockThreshold ?: 3).toString()) }
    var costPrice by remember { mutableStateOf(if ((existing?.costPrice ?: 0.0) > 0) existing!!.costPrice.toString() else "") }
    var sellingPrice by remember { mutableStateOf(if ((existing?.sellingPrice ?: 0.0) > 0) existing!!.sellingPrice.toString() else "") }
    var vp by remember { mutableStateOf(if ((existing?.volumePoints ?: 0.0) > 0) existing!!.volumePoints.toString() else "") }
    var notes by remember { mutableStateOf(existing?.notes ?: "") }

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
                text = if (existing == null) strings.addProductTitle else strings.editProductTitle,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            // Quick-fill suggestions for Herbalife items when adding new stock
            if (existing == null) {
                Text(
                    text = strings.quickPickProduct,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ProductCategories.QUICK_SUGGESTIONS) { (pName, pFlavor, pCat) ->
                        AssistChip(
                            onClick = {
                                name = pName
                                flavor = pFlavor
                                category = pCat
                            },
                            label = { Text("$pName ($pFlavor)") }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("${strings.productNameLabel} *") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("product_name_input")
            )

            OutlinedTextField(
                value = flavor,
                onValueChange = { flavor = it },
                label = { Text(strings.flavorLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = strings.categoryLabel,
                style = MaterialTheme.typography.labelLarge
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ProductCategories.ALL) { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = quantity,
                    onValueChange = { quantity = it.filter(Char::isDigit) },
                    label = { Text(strings.quantityLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("product_quantity_input")
                )
                OutlinedTextField(
                    value = lowStockAt,
                    onValueChange = { lowStockAt = it.filter(Char::isDigit) },
                    label = { Text(strings.lowStockAlertAt) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = costPrice,
                    onValueChange = { costPrice = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text(strings.costPriceLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = sellingPrice,
                    onValueChange = { sellingPrice = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text(strings.sellingPriceLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("product_price_input")
                )
            }

            OutlinedTextField(
                value = vp,
                onValueChange = { vp = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text(strings.volumePointsLabel) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(strings.notesLabel) },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3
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
                        if (name.isNotBlank()) {
                            onSave(
                                ProductEntity(
                                    id = existing?.id ?: 0L,
                                    name = name.trim(),
                                    flavor = flavor.trim(),
                                    category = category,
                                    sku = existing?.sku ?: "",
                                    quantity = quantity.toIntOrNull() ?: 0,
                                    lowStockThreshold = lowStockAt.toIntOrNull() ?: 3,
                                    costPrice = costPrice.toDoubleOrNull() ?: 0.0,
                                    sellingPrice = sellingPrice.toDoubleOrNull() ?: 0.0,
                                    volumePoints = vp.toDoubleOrNull() ?: 0.0,
                                    notes = notes.trim()
                                )
                            )
                        }
                    },
                    enabled = name.isNotBlank(),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("save_product_button")
                ) {
                    Text(strings.saveBtn)
                }
            }
        }
    }
}
