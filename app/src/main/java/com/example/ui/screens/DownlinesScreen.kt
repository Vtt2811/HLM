package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddTask
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WorkHistory
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DownlineEntity
import com.example.data.DownlineRanks
import com.example.data.DownlineWorkLogEntity
import com.example.data.WorkActivityTypes
import com.example.i18n.appStrings
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyLedgerCard
import com.example.ui.components.HerbaCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalHerbaColors
import com.example.util.Formatters
import com.example.viewmodel.DownlineSummary
import com.example.viewmodel.HerbaUiState

@Composable
fun DownlinesScreen(
    state: HerbaUiState,
    onOpenAddDownline: () -> Unit,
    onSelectDownline: (Long) -> Unit,
    onLogWorkForDownline: (DownlineEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = appStrings()
    val context = LocalContext.current
    val currency = state.preferences.currencySymbol

    var searchQuery by remember { mutableStateOf("") }

    val filtered = remember(state.downlineSummaries, searchQuery) {
        state.downlineSummaries.filter { summary ->
            searchQuery.isBlank() ||
                summary.member.name.contains(searchQuery, ignoreCase = true) ||
                summary.member.city.contains(searchQuery, ignoreCase = true) ||
                summary.member.rank.contains(searchQuery, ignoreCase = true) ||
                summary.member.memberCode.contains(searchQuery, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Team Summary Banner
        item {
            HerbaCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(horizontalAlignment = Alignment.Start) {
                        Text(
                            text = strings.activeMembers,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "${state.activeDownlinesCount}/${state.downlines.size}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = strings.monthTeamSales,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = Formatters.currency(state.monthTeamSales, currency),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = strings.monthTeamVp,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = Formatters.vp(state.monthTeamVp),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }

        // Search Bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("team_search_input"),
                placeholder = { Text(strings.searchTeamHint) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )
        }

        if (filtered.isEmpty()) {
            item {
                EmptyLedgerCard(
                    title = strings.teamEmptyTitle,
                    subtitle = strings.teamEmptySubtitle,
                    actionLabel = strings.addDownlineAction,
                    actionIcon = Icons.Filled.PersonAdd,
                    onActionClick = onOpenAddDownline,
                    testTag = "empty_add_downline_button"
                )
            }
        } else {
            items(filtered, key = { it.member.id }) { summary ->
                DownlineMemberCard(
                    summary = summary,
                    currency = currency,
                    onClick = { onSelectDownline(summary.member.id) },
                    onLogWorkClick = { onLogWorkForDownline(summary.member) },
                    onCallClick = { Formatters.dialPhone(context, summary.member.phone) }
                )
            }
        }
    }
}

@Composable
private fun DownlineMemberCard(
    summary: DownlineSummary,
    currency: String,
    onClick: () -> Unit,
    onLogWorkClick: () -> Unit,
    onCallClick: () -> Unit
) {
    val strings = appStrings()
    val extra = LocalHerbaColors.current
    val member = summary.member
    val initials = member.name.trim().split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "M" }

    HerbaCard(
        onClick = onClick,
        modifier = Modifier.testTag("downline_card_${member.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = member.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    val meta = listOf(member.rank, member.city).filter { it.isNotBlank() }.joinToString(" • ")
                    Text(
                        text = meta,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                StatusPill(
                    text = if (member.isActive) strings.activeBadge else strings.inactiveBadge,
                    backgroundColor = if (member.isActive) extra.paidBg else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (member.isActive) extra.paidInk else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Monthly Work Stats
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${strings.totalSalesLabel}: ${Formatters.currency(summary.monthSales, currency)}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = Formatters.vp(summary.monthVp),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (member.monthlyTargetSales > 0) {
                val progress = (summary.monthSales / member.monthlyTargetSales).toFloat().coerceIn(0f, 1f)
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(50))
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalButton(
                    onClick = onLogWorkClick,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("log_work_btn_${member.id}")
                ) {
                    Icon(Icons.Filled.AddTask, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.logWorkBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                if (member.phone.isNotBlank()) {
                    OutlinedButton(onClick = onCallClick) {
                        Icon(Icons.Filled.Call, contentDescription = strings.callCustomerBtn, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.callCustomerBtn)
                    }
                }
            }
        }
    }
}

@Composable
fun DownlineDetailScreen(
    summary: DownlineSummary?,
    workLogs: List<DownlineWorkLogEntity>,
    currency: String,
    onBack: () -> Unit,
    onEditMember: (DownlineEntity) -> Unit,
    onDeleteMember: (DownlineEntity) -> Unit,
    onAddWorkLog: (DownlineEntity) -> Unit,
    onDeleteWorkLog: (DownlineWorkLogEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val strings = appStrings()
    val extra = LocalHerbaColors.current
    val context = LocalContext.current
    var showDeleteMember by remember { mutableStateOf(false) }

    if (summary == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Button(onClick = onBack) { Text(strings.cancelBtn) }
        }
        return
    }
    val member = summary.member

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header Row with Back, Edit, Delete
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("downline_detail_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Text(
                        text = strings.memberDetailsTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row {
                    IconButton(onClick = { onEditMember(member) }) {
                        Icon(Icons.Filled.Edit, contentDescription = strings.editBtn, tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { showDeleteMember = true }) {
                        Icon(Icons.Filled.Delete, contentDescription = strings.deleteBtn, tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        // Profile Card
        item {
            HerbaCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = member.name,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = member.rank,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        StatusPill(
                            text = if (member.isActive) strings.activeBadge else strings.inactiveBadge,
                            backgroundColor = if (member.isActive) extra.paidBg else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (member.isActive) extra.paidInk else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    if (member.memberCode.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.Badge, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${strings.memberIdLabel}: ${member.memberCode}", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    if (member.city.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(member.city, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    if (member.phone.isNotBlank()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(member.phone, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            FilledTonalButton(onClick = { Formatters.dialPhone(context, member.phone) }) {
                                Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.callCustomerBtn)
                            }
                        }
                    }
                    if (member.notes.isNotBlank()) {
                        Text(
                            text = member.notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Performance Metrics Card
        item {
            HerbaCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(strings.totalSalesLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Text(
                                text = Formatters.currency(summary.totalSales, currency),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(strings.totalVpLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Text(
                                text = Formatters.vp(summary.totalVp),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    if (member.monthlyTargetSales > 0) {
                        val salesProg = (summary.monthSales / member.monthlyTargetSales).toFloat().coerceIn(0f, 1f)
                        Text(
                            text = "${strings.monthlyProgressLabel}: ${Formatters.currency(summary.monthSales, currency)} / ${Formatters.currency(member.monthlyTargetSales, currency)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        LinearProgressIndicator(
                            progress = { salesProg },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                        )
                    }
                }
            }
        }

        // Log Work CTA
        item {
            Button(
                onClick = { onAddWorkLog(member) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("detail_log_work_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Filled.AddTask, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.addWorkLogTitle, style = MaterialTheme.typography.labelLarge)
            }
        }

        // Work History Section
        item {
            SectionHeader(title = "${strings.workHistoryTitle} (${workLogs.size})")
        }

        if (workLogs.isEmpty()) {
            item {
                HerbaCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Filled.WorkHistory, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = strings.noWorkLogsYet,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(workLogs, key = { it.id }) { log ->
                HerbaCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusPill(
                                    text = log.activityType,
                                    backgroundColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = Formatters.fullDate(log.dateMillis),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                if (log.salesAmount > 0) {
                                    Text(
                                        text = Formatters.currency(log.salesAmount, currency),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                if (log.volumePoints > 0) {
                                    Text(
                                        text = Formatters.vp(log.volumePoints),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            if (log.notes.isNotBlank()) {
                                Text(
                                    text = log.notes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(onClick = { onDeleteWorkLog(log) }) {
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

    if (showDeleteMember) {
        ConfirmDeleteDialog(
            itemName = member.name,
            onDismiss = { showDeleteMember = false },
            onConfirm = {
                showDeleteMember = false
                onDeleteMember(member)
                onBack()
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditDownlineSheet(
    existing: DownlineEntity?,
    onDismiss: () -> Unit,
    onSave: (DownlineEntity) -> Unit
) {
    val strings = appStrings()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var name by remember { mutableStateOf(existing?.name ?: "") }
    var phone by remember { mutableStateOf(existing?.phone ?: "") }
    var memberCode by remember { mutableStateOf(existing?.memberCode ?: "") }
    var rank by remember { mutableStateOf(existing?.rank ?: DownlineRanks.ALL[1]) }
    var city by remember { mutableStateOf(existing?.city ?: "") }
    var targetSales by remember { mutableStateOf(if ((existing?.monthlyTargetSales ?: 0.0) > 0) existing!!.monthlyTargetSales.toString() else "") }
    var targetVp by remember { mutableStateOf(if ((existing?.monthlyTargetVp ?: 0.0) > 0) existing!!.monthlyTargetVp.toString() else "") }
    var isActive by remember { mutableStateOf(existing?.isActive ?: true) }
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
                text = if (existing == null) strings.addDownlineTitle else strings.editDownlineTitle,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("${strings.memberNameLabel} *") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("downline_name_input")
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text(strings.phoneLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = memberCode,
                    onValueChange = { memberCode = it },
                    label = { Text(strings.memberIdLabel) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Text(text = strings.rankLabel, style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(DownlineRanks.ALL) { r ->
                    FilterChip(
                        selected = rank == r,
                        onClick = { rank = r },
                        label = { Text(r) }
                    )
                }
            }

            OutlinedTextField(
                value = city,
                onValueChange = { city = it },
                label = { Text(strings.cityLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = targetSales,
                    onValueChange = { targetSales = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text(strings.monthlySalesTargetLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = targetVp,
                    onValueChange = { targetVp = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text(strings.monthlyVpTargetLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(strings.activeMemberToggle, style = MaterialTheme.typography.bodyLarge)
                Switch(checked = isActive, onCheckedChange = { isActive = it })
            }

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
                                DownlineEntity(
                                    id = existing?.id ?: 0L,
                                    name = name.trim(),
                                    phone = phone.trim(),
                                    memberCode = memberCode.trim(),
                                    rank = rank,
                                    city = city.trim(),
                                    joinDateMillis = existing?.joinDateMillis ?: System.currentTimeMillis(),
                                    monthlyTargetSales = targetSales.toDoubleOrNull() ?: 0.0,
                                    monthlyTargetVp = targetVp.toDoubleOrNull() ?: 0.0,
                                    isActive = isActive,
                                    notes = notes.trim()
                                )
                            )
                        }
                    },
                    enabled = name.isNotBlank(),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("save_downline_button")
                ) {
                    Text(strings.saveBtn)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddWorkLogSheet(
    member: DownlineEntity,
    onDismiss: () -> Unit,
    onSave: (DownlineWorkLogEntity) -> Unit
) {
    val strings = appStrings()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var activityType by remember { mutableStateOf(WorkActivityTypes.ALL.first()) }
    var salesAmount by remember { mutableStateOf("") }
    var vp by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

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
                text = "${strings.addWorkLogTitle}: ${member.name}",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Text(text = strings.activityTypeLabel, style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(WorkActivityTypes.ALL) { type ->
                    FilterChip(
                        selected = activityType == type,
                        onClick = { activityType = type },
                        label = { Text(type) }
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = salesAmount,
                    onValueChange = { salesAmount = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text(strings.salesAmountLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("worklog_sales_input")
                )
                OutlinedTextField(
                    value = vp,
                    onValueChange = { vp = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text(strings.volumePointsLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("worklog_vp_input")
                )
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(strings.workNotesLabel) },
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
                        onSave(
                            DownlineWorkLogEntity(
                                downlineId = member.id,
                                activityType = activityType,
                                salesAmount = salesAmount.toDoubleOrNull() ?: 0.0,
                                volumePoints = vp.toDoubleOrNull() ?: 0.0,
                                dateMillis = System.currentTimeMillis(),
                                notes = notes.trim()
                            )
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("save_worklog_button")
                ) {
                    Text(strings.saveBtn)
                }
            }
        }
    }
}
