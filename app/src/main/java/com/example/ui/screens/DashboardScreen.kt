package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.OrderEntity
import com.example.data.ProductEntity
import com.example.i18n.appStrings
import com.example.ui.components.HerbaCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalHerbaColors
import com.example.util.Formatters
import com.example.viewmodel.HerbaUiState

@Composable
fun DashboardScreen(
    state: HerbaUiState,
    showNotificationPrompt: Boolean,
    onRequestNotificationPermission: () -> Unit,
    onQuickNewSale: () -> Unit,
    onQuickAddStock: () -> Unit,
    onQuickAddDownline: () -> Unit,
    onQuickBackup: () -> Unit,
    onOpenPaymentDueSales: () -> Unit,
    onOpenPendingDeliverySales: () -> Unit,
    onOpenLowStock: () -> Unit,
    onOpenTeam: () -> Unit,
    onOpenAllSales: () -> Unit,
    onCollectPayment: (OrderEntity) -> Unit,
    onMarkDelivered: (OrderEntity) -> Unit,
    onQuickRestock: (ProductEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = appStrings()
    val extra = LocalHerbaColors.current
    val context = LocalContext.current
    val currency = state.preferences.currencySymbol

    val greeting = when (Formatters.greetingSlot()) {
        0 -> strings.goodMorning
        1 -> strings.goodAfternoon
        else -> strings.goodEvening
    }
    val ownerTitle = state.preferences.ownerName.ifBlank { strings.defaultOwnerGreeting }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Executive Summary Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(MaterialTheme.colorScheme.primary)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_dashboard_banner_1796898827310),
                    contentDescription = null,
                    modifier = Modifier.matchParentSize(),
                    contentScale = ContentScale.Crop,
                    alpha = 0.14f
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.96f),
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.84f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = greeting,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f)
                            )
                            Text(
                                text = ownerTitle,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.14f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.OfflinePin,
                                    contentDescription = strings.offlineReady,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = strings.offlineReady,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.15f))
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.todaySales,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = Formatters.currency(state.todaySalesTotal, currency),
                                style = MaterialTheme.typography.displaySmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.14f)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    text = strings.ordersToday,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                                )
                                Text(
                                    text = "${state.todayOrdersCount}",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Optional Notification Permission Prompt
        if (showNotificationPrompt) {
            item {
                HerbaCard(containerColor = extra.warningBg) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.NotificationsActive,
                            contentDescription = null,
                            tint = extra.warningInk
                        )
                        Text(
                            text = strings.notificationPermissionBanner,
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.warningInk,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = onRequestNotificationPermission,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("enable_notifications_button")
                        ) {
                            Text(strings.enableNotificationsBtn)
                        }
                    }
                }
            }
        }

        // 2. Clean 2x2 Quick Actions (Big, Spacious, Effortless to Tap)
        item {
            SectionHeader(title = strings.quickActions)
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ExecutiveQuickActionCard(
                        label = strings.newSaleAction,
                        icon = Icons.Filled.AddShoppingCart,
                        iconBg = MaterialTheme.colorScheme.primaryContainer,
                        iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                        onClick = onQuickNewSale,
                        testTag = "quick_new_sale_btn",
                        modifier = Modifier.weight(1f)
                    )
                    ExecutiveQuickActionCard(
                        label = strings.addStockAction,
                        icon = Icons.Filled.AddBox,
                        iconBg = extra.paidBg,
                        iconTint = extra.paidInk,
                        onClick = onQuickAddStock,
                        testTag = "quick_add_stock_btn",
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ExecutiveQuickActionCard(
                        label = strings.addDownlineAction,
                        icon = Icons.Filled.PersonAdd,
                        iconBg = extra.warningBg,
                        iconTint = extra.warningInk,
                        onClick = onQuickAddDownline,
                        testTag = "quick_add_downline_btn",
                        modifier = Modifier.weight(1f)
                    )
                    ExecutiveQuickActionCard(
                        label = strings.backupAction,
                        icon = Icons.Filled.Backup,
                        iconBg = extra.pendingBg,
                        iconTint = extra.pendingInk,
                        onClick = onQuickBackup,
                        testTag = "quick_backup_btn",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 3. Key Business Metrics Grid (2x2 Executive KPI Tiles)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ExecutiveMetricTile(
                        title = strings.paymentDue,
                        value = Formatters.currency(state.totalPaymentRemaining, currency),
                        subtitle = "${state.pendingPaymentOrdersCount} ${strings.navSales}",
                        icon = Icons.Filled.Payments,
                        accentBg = if (state.totalPaymentRemaining > 0) extra.pendingBg else extra.paidBg,
                        accentInk = if (state.totalPaymentRemaining > 0) extra.pendingInk else extra.paidInk,
                        onClick = onOpenPaymentDueSales,
                        testTag = "metric_payment_due",
                        modifier = Modifier.weight(1f)
                    )
                    ExecutiveMetricTile(
                        title = strings.pendingOrders,
                        value = "${state.pendingDeliveryOrdersCount}",
                        subtitle = strings.pendingDeliveryLabel,
                        icon = Icons.Filled.LocalShipping,
                        accentBg = if (state.pendingDeliveryOrdersCount > 0) extra.warningBg else extra.paidBg,
                        accentInk = if (state.pendingDeliveryOrdersCount > 0) extra.warningInk else extra.paidInk,
                        onClick = onOpenPendingDeliverySales,
                        testTag = "metric_pending_orders",
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ExecutiveMetricTile(
                        title = strings.lowStock,
                        value = "${state.lowStockProducts.size}",
                        subtitle = "${state.totalStockUnits} ${strings.unitsLeft}",
                        icon = Icons.Filled.Inventory2,
                        accentBg = if (state.lowStockProducts.isNotEmpty()) extra.alertBg else extra.paidBg,
                        accentInk = if (state.lowStockProducts.isNotEmpty()) extra.alertInk else extra.paidInk,
                        onClick = onOpenLowStock,
                        testTag = "metric_low_stock",
                        modifier = Modifier.weight(1f)
                    )
                    ExecutiveMetricTile(
                        title = strings.activeMembers,
                        value = "${state.activeDownlinesCount}",
                        subtitle = Formatters.vp(state.monthTeamVp),
                        icon = Icons.Filled.Groups,
                        accentBg = MaterialTheme.colorScheme.primaryContainer,
                        accentInk = MaterialTheme.colorScheme.onPrimaryContainer,
                        onClick = onOpenTeam,
                        testTag = "metric_team_overview",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 4. Reminders & Pending Follow-Ups
        item {
            SectionHeader(
                title = strings.remindersSection,
                actionLabel = if (state.followUpOrders.isNotEmpty()) strings.viewAll else null,
                onActionClick = onOpenAllSales
            )
        }

        if (state.followUpOrders.isEmpty()) {
            item {
                HerbaCard(containerColor = MaterialTheme.colorScheme.surface) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = strings.noRemindersYet,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(state.followUpOrders.take(4), key = { "rem_${it.id}" }) { order ->
                DashboardFollowUpCard(
                    order = order,
                    currency = currency,
                    onCollectPayment = { onCollectPayment(order) },
                    onMarkDelivered = { onMarkDelivered(order) },
                    onCall = { Formatters.dialPhone(context, order.customerPhone) }
                )
            }
        }

        // 5. Low Stock Alerts Section
        if (state.lowStockProducts.isNotEmpty()) {
            item {
                SectionHeader(
                    title = strings.lowStockSection,
                    actionLabel = strings.viewAll,
                    onActionClick = onOpenLowStock
                )
            }
            items(state.lowStockProducts.take(3), key = { "low_${it.id}" }) { product ->
                HerbaCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(extra.alertBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.WarningAmber,
                                contentDescription = null,
                                tint = extra.alertInk,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = listOf(product.name, product.flavor)
                                    .filter { it.isNotBlank() }
                                    .joinToString(" • "),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (product.quantity == 0) strings.outOfStock
                                else "${product.quantity} ${strings.unitsLeft}",
                                style = MaterialTheme.typography.bodySmall,
                                color = extra.alertInk,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        FilledTonalButton(
                            onClick = { onQuickRestock(product) },
                            modifier = Modifier.testTag("dashboard_restock_${product.id}")
                        ) {
                            Text("+5")
                        }
                    }
                }
            }
        }

        // 6. Downline Team Summary Card
        item {
            SectionHeader(
                title = strings.teamOverviewSection,
                actionLabel = strings.viewAll,
                onActionClick = onOpenTeam
            )
            Spacer(modifier = Modifier.height(6.dp))
            HerbaCard(onClick = onOpenTeam) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TeamStatMini(
                        label = strings.activeMembers,
                        value = "${state.activeDownlinesCount}/${state.downlines.size}",
                        modifier = Modifier.weight(1f)
                    )
                    TeamStatMini(
                        label = strings.monthTeamSales,
                        value = Formatters.currency(state.monthTeamSales, currency),
                        modifier = Modifier.weight(1f)
                    )
                    TeamStatMini(
                        label = strings.monthTeamVp,
                        value = Formatters.vp(state.monthTeamVp),
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun ExecutiveQuickActionCard(
    label: String,
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    HerbaCard(
        onClick = onClick,
        modifier = modifier.testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ExecutiveMetricTile(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accentBg: Color,
    accentInk: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    HerbaCard(
        onClick = onClick,
        modifier = modifier.testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(accentBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentInk,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = accentInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DashboardFollowUpCard(
    order: OrderEntity,
    currency: String,
    onCollectPayment: () -> Unit,
    onMarkDelivered: () -> Unit,
    onCall: () -> Unit
) {
    val strings = appStrings()
    val extra = LocalHerbaColors.current
    val now = System.currentTimeMillis()
    val reminderAt = order.reminderAtMillis
    val isOverdue = reminderAt != null && reminderAt < now

    HerbaCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = order.customerName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${order.productName} × ${order.quantity}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (order.customerPhone.isNotBlank()) {
                    IconButton(onClick = onCall) {
                        Icon(
                            imageVector = Icons.Filled.Call,
                            contentDescription = strings.callCustomerBtn,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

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
                }
                if (order.isPendingOrder) {
                    StatusPill(
                        text = strings.pendingDeliveryLabel,
                        backgroundColor = extra.warningBg,
                        contentColor = extra.warningInk,
                        icon = Icons.Filled.LocalShipping
                    )
                }
                if (reminderAt != null) {
                    StatusPill(
                        text = if (isOverdue) strings.overdue else Formatters.shortDate(reminderAt),
                        backgroundColor = if (isOverdue) extra.alertBg else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (isOverdue) extra.alertInk else MaterialTheme.colorScheme.onSurfaceVariant,
                        icon = Icons.Filled.NotificationsActive
                    )
                }
            }

            if (order.reminderNote.isNotBlank()) {
                Text(
                    text = order.reminderNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (order.isPaymentRemaining) {
                    Button(
                        onClick = onCollectPayment,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dash_collect_${order.id}"),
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
                        onClick = onMarkDelivered,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dash_deliver_${order.id}")
                    ) {
                        Text(strings.markDeliveredBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

@Composable
private fun TeamStatMini(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.Start) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
