package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Kitchen
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Kitchen
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.ExpiryState
import com.example.model.Household
import com.example.model.ItemStatus
import com.example.model.ThemeMode
import com.example.model.UiState
import com.example.ui.components.OfflineStatusBanner
import com.example.ui.components.QadrBrandMark
import com.example.ui.theme.LocalDisplayPrefs
import com.example.ui.theme.LocalStrings
import com.example.viewmodel.AiAssistantViewModel
import com.example.viewmodel.QadrSessionPort

private enum class QadrTab {
    HOME, PANTRY, PLAN, SHOP, INSIGHTS
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainShellScreen(
    household: Household,
    allHouseholds: List<Household>,
    session: QadrSessionPort,
    aiVm: AiAssistantViewModel,
    isOnline: Boolean,
    onLanguageChange: (String) -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onConnectGoogle: (() -> Unit)? = null,
    onSignOut: () -> Unit
) {
    val strings = LocalStrings.current
    val prefs = LocalDisplayPrefs.current

    val userProfileState by session.userProfileState.collectAsStateWithLifecycle()
    val pantryState by session.pantryItemsState.collectAsStateWithLifecycle()
    val eventsState by session.pantryEventsState.collectAsStateWithLifecycle()
    val shoppingState by session.shoppingItemsState.collectAsStateWithLifecycle()
    val purchasesState by session.purchasesState.collectAsStateWithLifecycle()
    val mealPlansState by session.mealPlansState.collectAsStateWithLifecycle()
    val mealLogsState by session.mealLogsState.collectAsStateWithLifecycle()
    val allRecipes by session.allRecipes.collectAsStateWithLifecycle()
    val rankedSuggestions by session.rankedSuggestions.collectAsStateWithLifecycle()
    val barcodeLookup by session.barcodeLookupResult.collectAsStateWithLifecycle()

    val ocrState by aiVm.ocrState.collectAsStateWithLifecycle()
    val parsedRecipeState by aiVm.parsedRecipeState.collectAsStateWithLifecycle()
    val aiChatState by aiVm.chatResponse.collectAsStateWithLifecycle()

    val userProfile = (userProfileState as? UiState.Success)?.data
    val pantryItems = (pantryState as? UiState.Success)?.data ?: emptyList()
    val events = (eventsState as? UiState.Success)?.data ?: emptyList()
    val shoppingItems = (shoppingState as? UiState.Success)?.data ?: emptyList()
    val purchases = (purchasesState as? UiState.Success)?.data ?: emptyList()
    val mealPlans = (mealPlansState as? UiState.Success)?.data ?: emptyList()
    val mealLogs = (mealLogsState as? UiState.Success)?.data ?: emptyList()

    val canEdit = remember(household, session.currentUserId) {
        household.canEdit(session.currentUserId)
    }
    val alertDays = (userProfile?.expiryAlertDays ?: 3L).toInt()
    val nowMs = remember { System.currentTimeMillis() }
    val urgentCount = remember(pantryItems, alertDays) {
        pantryItems.count {
            it.statusEnum() == ItemStatus.ACTIVE && it.quantity > 0.0 &&
                (it.snoozedUntilEpochMs?.let { s -> s <= nowMs } ?: true) &&
                it.expiryState(alertDays, nowMs) != ExpiryState.FRESH
        }
    }

    var currentTab by rememberSaveable { mutableStateOf(QadrTab.HOME) }
    var planSubTab by remember { mutableIntStateOf(0) }
    var preselectedRecipeId by remember { mutableStateOf<String?>(null) }
    var openAddItemSheet by remember { mutableStateOf(false) }
    var openReceiptScanner by remember { mutableStateOf(false) }

    var showNotifications by remember { mutableStateOf(false) }
    var showAiCompanion by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showFabMenu by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(session) {
        session.snackbarEvents.collect { msg ->
            val text = if (prefs.isArabic) msg.messageAr else msg.messageEn
            val action = msg.undoTicket?.let { if (prefs.isArabic) it.labelAr else it.labelEn }
            val result = snackbarHostState.showSnackbar(
                message = text,
                actionLabel = action,
                duration = if (msg.undoTicket != null) SnackbarDuration.Long else SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed && msg.undoTicket != null) {
                session.performUndo(msg.undoTicket)
            }
        }
    }

    val navItems = listOf(
        Triple(QadrTab.HOME, strings.navHome, Icons.Rounded.Home to Icons.Outlined.Home),
        Triple(QadrTab.PANTRY, strings.navPantry, Icons.Rounded.Kitchen to Icons.Outlined.Kitchen),
        Triple(QadrTab.PLAN, strings.navPlan, Icons.Rounded.CalendarMonth to Icons.Outlined.CalendarMonth),
        Triple(QadrTab.SHOP, strings.navShop, Icons.Rounded.ShoppingCart to Icons.Outlined.ShoppingCart),
        Triple(QadrTab.INSIGHTS, strings.navInsights, Icons.Rounded.Analytics to Icons.Outlined.Analytics)
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            QadrBrandMark(size = 34.dp, showWordmark = false)
                            Surface(
                                onClick = { showSettings = true },
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                                shape = MaterialTheme.shapes.small
                            ) {
                                Text(
                                    text = household.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { showAiCompanion = true },
                            modifier = Modifier.size(48.dp).testTag("topbar_ai_button")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = strings.aiKitchenCompanion, tint = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(
                            onClick = { showNotifications = true },
                            modifier = Modifier.size(48.dp).testTag("topbar_notifications_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (urgentCount > 0) {
                                        Badge { Text(urgentCount.toString()) }
                                    }
                                }
                            ) {
                                Icon(Icons.Rounded.Notifications, contentDescription = strings.notificationsTitle)
                            }
                        }
                        IconButton(
                            onClick = { showSettings = true },
                            modifier = Modifier.size(48.dp).testTag("topbar_settings_button")
                        ) {
                            Icon(Icons.Rounded.Settings, contentDescription = strings.settingsTitle)
                        }
                    }
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp
                    ) {
                        navItems.forEach { (tab, label, icons) ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) icons.first else icons.second,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label, maxLines = 1) },
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                if (canEdit) {
                    Box {
                        FloatingActionButton(
                            onClick = { showFabMenu = true },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.testTag("quick_action_fab")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = strings.addItem)
                        }
                        DropdownMenu(expanded = showFabMenu, onDismissRequest = { showFabMenu = false }) {
                            DropdownMenuItem(
                                text = { Text(strings.addItem) },
                                leadingIcon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                                onClick = {
                                    showFabMenu = false
                                    currentTab = QadrTab.PANTRY
                                    openAddItemSheet = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(strings.scanReceipt) },
                                leadingIcon = { Icon(Icons.Rounded.DocumentScanner, contentDescription = null) },
                                onClick = {
                                    showFabMenu = false
                                    currentTab = QadrTab.SHOP
                                    openReceiptScanner = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(strings.forecastMeal) },
                                leadingIcon = { Icon(Icons.Rounded.Calculate, contentDescription = null) },
                                onClick = {
                                    showFabMenu = false
                                    planSubTab = 1
                                    currentTab = QadrTab.PLAN
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(strings.shoppingList) },
                                leadingIcon = { Icon(Icons.Rounded.ShoppingCart, contentDescription = null) },
                                onClick = {
                                    showFabMenu = false
                                    currentTab = QadrTab.SHOP
                                }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(modifier = Modifier.fillMaxHeight()) {
                        Spacer(Modifier.size(8.dp))
                        navItems.forEach { (tab, label, icons) ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) icons.first else icons.second,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) }
                            )
                        }
                    }
                }

                Column(modifier = Modifier.fillMaxSize()) {
                    OfflineStatusBanner(isOnline = isOnline)
                    if (session.isLocalMode) {
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = strings.localModeBanner,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(
                                    onClick = { onConnectGoogle?.invoke() },
                                    modifier = Modifier.testTag("local_banner_connect_google")
                                ) {
                                    Text(
                                        strings.connectGoogleBtn,
                                        color = MaterialTheme.colorScheme.tertiary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        when (currentTab) {
                            QadrTab.HOME -> HomeScreen(
                                household = household,
                                userProfile = userProfile,
                                pantryState = pantryState,
                                eventsState = eventsState,
                                rankedSuggestions = rankedSuggestions,
                                canEdit = canEdit,
                                onAddItemClick = {
                                    currentTab = QadrTab.PANTRY
                                    openAddItemSheet = true
                                },
                                onScanReceiptClick = {
                                    currentTab = QadrTab.SHOP
                                    openReceiptScanner = true
                                },
                                onForecastClick = {
                                    planSubTab = 1
                                    currentTab = QadrTab.PLAN
                                },
                                onOpenShopClick = { currentTab = QadrTab.SHOP },
                                onUseItem = { session.useItemQuantity(it, if (it.quantity > 1.0) 0.5 else it.quantity) },
                                onSnoozeAlert = { item, days -> session.snoozeItemAlert(item, days) },
                                onAddLowStockToShop = { session.addShoppingItem(it) },
                                onOpenRecipePlan = { recipeId ->
                                    planSubTab = 0
                                    preselectedRecipeId = recipeId
                                    currentTab = QadrTab.PLAN
                                },
                                onOpenAiCompanion = { showAiCompanion = true }
                            )
                            QadrTab.PANTRY -> PantryScreen(
                                pantryState = pantryState,
                                eventsState = eventsState,
                                alertDays = alertDays,
                                canEdit = canEdit,
                                barcodeLookupResult = barcodeLookup,
                                showAddSheetExternal = openAddItemSheet,
                                onDismissAddSheetExternal = { openAddItemSheet = false },
                                onQuickCommand = { session.parseAndExecuteQuickCommand(it) },
                                onAddItem = { session.addPantryItem(it) },
                                onUpdateItem = { item, map -> session.updatePantryItem(item, map) },
                                onUseItem = { item, qty -> session.useItemQuantity(item, qty) },
                                onFreezeItem = { session.freezeItem(it) },
                                onMoveItem = { item, loc -> session.moveItem(item, loc) },
                                onDiscardItem = { item, reason -> session.discardAsWaste(item, reason) },
                                onDeleteItem = { session.deletePantryItem(it) },
                                onLookupBarcode = { session.lookupBarcode(it) },
                                onClearBarcodeResult = { session.clearBarcodeLookup() }
                            )
                            QadrTab.PLAN -> PlanScreen(
                                household = household,
                                recipes = allRecipes,
                                pantryItems = pantryItems,
                                mealPlans = mealPlans,
                                mealLogs = mealLogs,
                                canEdit = canEdit,
                                initialSubTab = planSubTab,
                                preselectedRecipeId = preselectedRecipeId,
                                parsedRecipeState = parsedRecipeState,
                                onClearExternalSelection = { preselectedRecipeId = null },
                                onAddMissingToShopping = { session.addMissingIngredientsToShoppingList(it) },
                                onCookWithFefo = { recipe, ded, a, t, c, app, gm, lo ->
                                    session.cookRecipeWithFefo(recipe, ded, a, t, c, app, gm, lo)
                                },
                                onSaveCustomRecipe = { session.saveCustomRecipe(it) },
                                onParseRecipeText = { aiVm.parseRecipeText(it) },
                                onClearParsedRecipe = { aiVm.clearParsedRecipe() },
                                onAssignMealPlan = { d, s, r, sv -> session.assignMealPlan(d, s, r, sv) },
                                onRemoveMealPlan = { session.removeMealPlan(it) },
                                onGenerateWeekShopping = { session.generateShoppingListFromWeeklyPlan() },
                                onLogMealFeedback = { r, a, t, c, app, gm, lo ->
                                    session.logMealFeedback(r, a, t, c, app, gm, lo)
                                }
                            )
                            QadrTab.SHOP -> ShopScreen(
                                shoppingItems = shoppingItems,
                                purchases = purchases,
                                canEdit = canEdit,
                                ocrState = ocrState,
                                openReceiptScannerExternal = openReceiptScanner,
                                onDismissReceiptExternal = { openReceiptScanner = false },
                                onAddShoppingItem = { session.addShoppingItem(it) },
                                onToggleChecked = { session.toggleShoppingChecked(it) },
                                onDeleteShoppingItem = { session.deleteShoppingItem(it) },
                                onCompleteTrip = { store, items -> session.completeShoppingTrip(store, items) },
                                onRunGeminiOcr = { bmp -> aiVm.runGeminiOcr(bmp, prefs.isArabic) },
                                onRunDemoOcr = { aiVm.runDemoOcr(prefs.isArabic) },
                                onClearOcr = { aiVm.clearOcrState() },
                                onCommitReceipt = { store, src, items, tot ->
                                    session.commitReceiptToPantry(store, src, items, tot)
                                }
                            )
                            QadrTab.INSIGHTS -> InsightsScreen(
                                household = household,
                                pantryItems = pantryItems,
                                events = events,
                                purchases = purchases
                            )
                        }
                    }
                }
            }
        }
    }

    if (showNotifications) {
        NotificationCenterSheet(
            pantryItems = pantryItems,
            alertDays = alertDays,
            canEdit = canEdit,
            onSnooze = { item, days -> session.snoozeItemAlert(item, days) },
            onAddLowStockToShop = { session.addShoppingItem(it) },
            onDismiss = { showNotifications = false }
        )
    }

    if (showAiCompanion) {
        AiKitchenCompanionSheet(
            pantryItems = pantryItems,
            chatState = aiChatState,
            onAsk = { q -> aiVm.askKitchen(q, pantryItems, prefs.isArabic) },
            onDismiss = { showAiCompanion = false }
        )
    }

    if (showSettings) {
        SettingsAndHouseholdSheet(
            household = household,
            allHouseholds = allHouseholds,
            currentUid = session.currentUserId,
            userProfile = userProfile,
            isLocalMode = session.isLocalMode,
            onJoinHousehold = { code, onErr -> session.joinHousehold(code, onErr) },
            onConnectGoogle = onConnectGoogle,
            onSwitchHousehold = { session.switchHousehold(it) },
            onUpdateRole = { uid, role -> session.updateMemberRole(uid, role) },
            onRemoveMember = { uid -> session.removeMember(uid) },
            onLanguageChange = { lang ->
                onLanguageChange(lang)
                session.updateUserPrefs(mapOf("language" to lang))
            },
            onThemeChange = { mode ->
                onThemeChange(mode)
                session.updateUserPrefs(mapOf("themeMode" to mode.name))
            },
            onUpdateUserPrefs = { session.updateUserPrefs(it) },
            onSignOut = {
                showSettings = false
                onSignOut()
            },
            onWipeAccount = {
                session.wipeAccountAndData {
                    showSettings = false
                    onSignOut()
                }
            },
            onDismiss = { showSettings = false }
        )
    }
}
