package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.DownlineEntity
import com.example.data.OrderEntity
import com.example.data.ProductEntity
import com.example.i18n.LocalStrings
import com.example.i18n.SupportedLanguages
import com.example.i18n.appStrings
import com.example.i18n.stringsForLanguage
import com.example.reminder.ReminderScheduler
import com.example.ui.screens.AddEditDownlineSheet
import com.example.ui.screens.AddEditOrderSheet
import com.example.ui.screens.AddEditProductSheet
import com.example.ui.screens.AddWorkLogSheet
import com.example.ui.screens.CollectPaymentDialog
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DownlineDetailScreen
import com.example.ui.screens.DownlinesScreen
import com.example.ui.screens.RestoreBackupConfirmDialog
import com.example.ui.screens.SalesFilter
import com.example.ui.screens.SalesScreen
import com.example.ui.screens.SettingsBackupScreen
import com.example.ui.screens.StockScreen
import com.example.ui.theme.HerbaDeskTheme
import com.example.util.Formatters
import com.example.viewmodel.HerbaViewModel

object Routes {
    const val HOME = "home"
    const val STOCK = "stock"
    const val SALES = "sales"
    const val TEAM = "team"
    const val SETTINGS = "settings"
    const val DOWNLINE_DETAIL = "downline_detail/{memberId}"
    fun downlineDetail(memberId: Long) = "downline_detail/$memberId"
}

private data class NavDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ReminderScheduler.ensureChannel(this)
        setContent {
            HerbaDeskApp()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HerbaDeskApp(viewModel: HerbaViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val pendingRestore by viewModel.pendingRestorePayload.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val shareBackupUri by viewModel.shareBackupUri.collectAsStateWithLifecycle()

    val strings = remember(state.preferences.languageCode) {
        stringsForLanguage(state.preferences.languageCode)
    }

    CompositionLocalProvider(LocalStrings provides strings) {
        HerbaDeskTheme(
            themeMode = state.preferences.themeMode,
            largeText = state.preferences.largeText,
            highContrast = state.preferences.highContrast
        ) {
            HerbaDeskShell(
                state = state,
                viewModel = viewModel,
                pendingRestore = pendingRestore,
                snackbarMessage = snackbarMessage,
                shareBackupUri = shareBackupUri
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HerbaDeskShell(
    state: com.example.viewmodel.HerbaUiState,
    viewModel: HerbaViewModel,
    pendingRestore: com.example.data.HerbaBackupPayload?,
    snackbarMessage: String?,
    shareBackupUri: android.net.Uri?
) {
    val strings = appStrings()
    val context = LocalContext.current
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    // Notification Permission state for Android 13+
    var hasNotificationPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        )
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotificationPermission = granted
    }

    // SAF Launchers for zero-permission offline JSON Backup & Restore
    val createBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            viewModel.exportBackupToUri(
                uri = uri,
                successMsg = strings.backupSavedMsg,
                errorMsg = strings.backupErrorMsg
            )
        }
    }

    val openBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.inspectBackupUri(uri = uri, errorMsg = strings.backupErrorMsg)
        }
    }

    LaunchedEffect(snackbarMessage) {
        if (!snackbarMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(snackbarMessage)
            viewModel.consumeSnackbar()
        }
    }

    LaunchedEffect(shareBackupUri) {
        if (shareBackupUri != null) {
            Formatters.shareBackupFile(context, shareBackupUri)
            viewModel.consumeShareBackupUri()
        }
    }

    // Modal sheet & dialog states
    var showProductSheet by remember { mutableStateOf(false) }
    var editingProduct by remember { mutableStateOf<ProductEntity?>(null) }

    var showOrderSheet by remember { mutableStateOf(false) }
    var editingOrder by remember { mutableStateOf<OrderEntity?>(null) }
    var dashboardCollectOrder by remember { mutableStateOf<OrderEntity?>(null) }

    var showDownlineSheet by remember { mutableStateOf(false) }
    var editingDownline by remember { mutableStateOf<DownlineEntity?>(null) }
    var workLogTargetMember by remember { mutableStateOf<DownlineEntity?>(null) }
    var showLanguageMenu by remember { mutableStateOf(false) }

    // Cross-tab quick filters from Dashboard tiles
    var initialStockLowOnly by remember { mutableStateOf(false) }
    var initialSalesFilter by remember { mutableStateOf(SalesFilter.ALL) }

    val navItems = listOf(
        NavDestination(Routes.HOME, strings.navHome, Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
        NavDestination(Routes.STOCK, strings.navStock, Icons.Filled.Inventory2, Icons.Outlined.Inventory2),
        NavDestination(Routes.SALES, strings.navSales, Icons.Filled.ReceiptLong, Icons.Outlined.ReceiptLong),
        NavDestination(Routes.TEAM, strings.navTeam, Icons.Filled.Groups, Icons.Outlined.Groups),
        NavDestination(Routes.SETTINGS, strings.navSettings, Icons.Filled.Settings, Icons.Outlined.Settings)
    )

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.HOME

    fun navigateTopTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val topBarTitle = when {
        currentRoute == Routes.STOCK -> strings.stockTitle
        currentRoute == Routes.SALES -> strings.salesTitle
        currentRoute == Routes.TEAM -> strings.teamTitle
        currentRoute == Routes.SETTINGS -> strings.settingsTitle
        currentRoute.startsWith("downline_detail") -> strings.memberDetailsTitle
        else -> strings.appName
    }

    val currentLangShort = remember(state.preferences.languageCode) {
        when (state.preferences.languageCode) {
            "hi" -> "हिं"
            "gu" -> "ગુજ"
            "mr" -> "मरा"
            "es" -> "ES"
            else -> "EN"
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            topBar = {
                if (!currentRoute.startsWith("downline_detail")) {
                    Column {
                        TopAppBar(
                            title = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(9.dp))
                                            .background(MaterialTheme.colorScheme.primary)
                                            .padding(horizontal = 9.dp, vertical = 4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "HLM",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                    }
                                    if (currentRoute != Routes.HOME) {
                                        Text(
                                            text = topBarTitle,
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            },
                            actions = {
                                Box(modifier = Modifier.padding(end = 10.dp)) {
                                    Surface(
                                        onClick = { showLanguageMenu = true },
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier.testTag("topbar_language_button")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Language,
                                                contentDescription = strings.languageSection,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = currentLangShort,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                    DropdownMenu(
                                        expanded = showLanguageMenu,
                                        onDismissRequest = { showLanguageMenu = false }
                                    ) {
                                        SupportedLanguages.forEach { lang ->
                                            val isSelected = state.preferences.languageCode == lang.code
                                            DropdownMenuItem(
                                                text = {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        Text(
                                                            text = "${lang.nativeName} (${lang.englishName})",
                                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                                        )
                                                    }
                                                },
                                                trailingIcon = if (isSelected) {
                                                    {
                                                        Icon(
                                                            imageVector = Icons.Filled.Check,
                                                            contentDescription = null,
                                                            tint = MaterialTheme.colorScheme.primary,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                } else null,
                                                onClick = {
                                                    viewModel.setLanguage(lang.code)
                                                    showLanguageMenu = false
                                                }
                                            )
                                        }
                                    }
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            },
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useNavRail && !currentRoute.startsWith("downline_detail")) {
                    Column {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp
                        ) {
                            navItems.forEach { item ->
                                val selected = currentRoute == item.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopTab(item.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = item.label,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    modifier = Modifier.testTag("nav_${item.route}")
                                )
                            }
                        }
                    }
                }
            },
            floatingActionButton = {
                when (currentRoute) {
                    Routes.STOCK -> {
                        ExtendedFloatingActionButton(
                            onClick = {
                                editingProduct = null
                                showProductSheet = true
                            },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                            text = { Text(strings.addStockAction) },
                            modifier = Modifier.testTag("fab_add_stock")
                        )
                    }
                    Routes.SALES -> {
                        ExtendedFloatingActionButton(
                            onClick = {
                                editingOrder = null
                                showOrderSheet = true
                            },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                            text = { Text(strings.newSaleAction) },
                            modifier = Modifier.testTag("fab_add_sale")
                        )
                    }
                    Routes.TEAM -> {
                        ExtendedFloatingActionButton(
                            onClick = {
                                editingDownline = null
                                showDownlineSheet = true
                            },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                            text = { Text(strings.addDownlineAction) },
                            modifier = Modifier.testTag("fab_add_downline")
                        )
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        navItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopTab(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label, maxLines = 1) }
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.HOME,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 680.dp)
                    ) {
                        composable(Routes.HOME) {
                            DashboardScreen(
                                state = state,
                                showNotificationPrompt = !hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU,
                                onRequestNotificationPermission = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                },
                                onQuickNewSale = {
                                    editingOrder = null
                                    showOrderSheet = true
                                },
                                onQuickAddStock = {
                                    editingProduct = null
                                    showProductSheet = true
                                },
                                onQuickAddDownline = {
                                    editingDownline = null
                                    showDownlineSheet = true
                                },
                                onQuickBackup = {
                                    createBackupLauncher.launch(viewModel.defaultBackupFileName())
                                },
                                onOpenPaymentDueSales = {
                                    initialSalesFilter = SalesFilter.PAYMENT_DUE
                                    navigateTopTab(Routes.SALES)
                                },
                                onOpenPendingDeliverySales = {
                                    initialSalesFilter = SalesFilter.PENDING_DELIVERY
                                    navigateTopTab(Routes.SALES)
                                },
                                onOpenLowStock = {
                                    initialStockLowOnly = true
                                    navigateTopTab(Routes.STOCK)
                                },
                                onOpenTeam = { navigateTopTab(Routes.TEAM) },
                                onOpenAllSales = {
                                    initialSalesFilter = SalesFilter.ALL
                                    navigateTopTab(Routes.SALES)
                                },
                                onCollectPayment = { order -> dashboardCollectOrder = order },
                                onMarkDelivered = { order -> viewModel.markDelivered(order) },
                                onQuickRestock = { product -> viewModel.adjustStock(product.id, 5) }
                            )
                        }

                        composable(Routes.STOCK) {
                            StockScreen(
                                state = state,
                                initialLowStockOnly = initialStockLowOnly,
                                onConsumeInitialFilter = { initialStockLowOnly = false },
                                onOpenAddProduct = {
                                    editingProduct = null
                                    showProductSheet = true
                                },
                                onEditProduct = { product ->
                                    editingProduct = product
                                    showProductSheet = true
                                },
                                onAdjustStock = { id, delta -> viewModel.adjustStock(id, delta) },
                                onDeleteProduct = { viewModel.deleteProduct(it) }
                            )
                        }

                        composable(Routes.SALES) {
                            SalesScreen(
                                state = state,
                                initialFilter = initialSalesFilter,
                                onConsumeInitialFilter = { initialSalesFilter = SalesFilter.ALL },
                                onOpenAddOrder = {
                                    editingOrder = null
                                    showOrderSheet = true
                                },
                                onEditOrder = { order ->
                                    editingOrder = order
                                    showOrderSheet = true
                                },
                                onRecordPayment = { order, amt -> viewModel.recordPayment(order, amt) },
                                onMarkDelivered = { viewModel.markDelivered(it) },
                                onDeleteOrder = { viewModel.deleteOrder(it) }
                            )
                        }

                        composable(Routes.TEAM) {
                            DownlinesScreen(
                                state = state,
                                onOpenAddDownline = {
                                    editingDownline = null
                                    showDownlineSheet = true
                                },
                                onSelectDownline = { memberId ->
                                    navController.navigate(Routes.downlineDetail(memberId))
                                },
                                onLogWorkForDownline = { member ->
                                    workLogTargetMember = member
                                }
                            )
                        }

                        composable(
                            route = Routes.DOWNLINE_DETAIL,
                            arguments = listOf(navArgument("memberId") { type = NavType.LongType })
                        ) { entry ->
                            val memberId = entry.arguments?.getLong("memberId") ?: 0L
                            val summary = state.downlineSummaries.firstOrNull { it.member.id == memberId }
                            val memberLogs = state.workLogs.filter { it.downlineId == memberId }
                            DownlineDetailScreen(
                                summary = summary,
                                workLogs = memberLogs,
                                currency = state.preferences.currencySymbol,
                                onBack = { navController.popBackStack() },
                                onEditMember = { member ->
                                    editingDownline = member
                                    showDownlineSheet = true
                                },
                                onDeleteMember = { viewModel.deleteDownline(it) },
                                onAddWorkLog = { member -> workLogTargetMember = member },
                                onDeleteWorkLog = { viewModel.deleteWorkLog(it) }
                            )
                        }

                        composable(Routes.SETTINGS) {
                            SettingsBackupScreen(
                                state = state,
                                onUpdateOwnerName = { viewModel.setOwnerName(it) },
                                onSelectLanguage = { viewModel.setLanguage(it) },
                                onToggleLargeText = { viewModel.setLargeText(it) },
                                onToggleHighContrast = { viewModel.setHighContrast(it) },
                                onSelectThemeMode = { viewModel.setThemeMode(it) },
                                onSelectCurrency = { viewModel.setCurrency(it) },
                                onSaveBackupFile = {
                                    createBackupLauncher.launch(viewModel.defaultBackupFileName())
                                },
                                onShareBackupCopy = {
                                    viewModel.createShareableBackup(strings.backupErrorMsg)
                                },
                                onRestoreBackupFile = {
                                    openBackupLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // --- Modal Bottom Sheets & Dialogs ---
    if (showProductSheet) {
        AddEditProductSheet(
            existing = editingProduct,
            onDismiss = {
                showProductSheet = false
                editingProduct = null
            },
            onSave = { product ->
                viewModel.saveProduct(product)
                showProductSheet = false
                editingProduct = null
            }
        )
    }

    if (showOrderSheet) {
        AddEditOrderSheet(
            existing = editingOrder,
            products = state.products,
            currency = state.preferences.currencySymbol,
            onDismiss = {
                showOrderSheet = false
                editingOrder = null
            },
            onSave = { order, deductStock, remTitle, remBody ->
                viewModel.saveOrder(order, deductStock, remTitle, remBody)
                showOrderSheet = false
                editingOrder = null
            }
        )
    }

    dashboardCollectOrder?.let { order ->
        CollectPaymentDialog(
            order = order,
            currency = state.preferences.currencySymbol,
            onDismiss = { dashboardCollectOrder = null },
            onConfirm = { amount ->
                viewModel.recordPayment(order, amount)
                dashboardCollectOrder = null
            }
        )
    }

    if (showDownlineSheet) {
        AddEditDownlineSheet(
            existing = editingDownline,
            onDismiss = {
                showDownlineSheet = false
                editingDownline = null
            },
            onSave = { member ->
                viewModel.saveDownline(member)
                showDownlineSheet = false
                editingDownline = null
            }
        )
    }

    workLogTargetMember?.let { member ->
        AddWorkLogSheet(
            member = member,
            onDismiss = { workLogTargetMember = null },
            onSave = { log ->
                viewModel.addWorkLog(log)
                workLogTargetMember = null
            }
        )
    }

    pendingRestore?.let { payload ->
        RestoreBackupConfirmDialog(
            payload = payload,
            onDismiss = { viewModel.dismissRestorePreview() },
            onConfirm = {
                viewModel.confirmRestore(
                    successMsg = strings.backupRestoredMsg,
                    errorMsg = strings.backupErrorMsg
                )
            }
        )
    }
}
