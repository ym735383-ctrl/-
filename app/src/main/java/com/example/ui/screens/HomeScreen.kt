package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Snooze
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.RecipeAvailability
import com.example.domain.ShelfLifeCatalog
import com.example.localization.FormatUtils
import com.example.model.ExpiryState
import com.example.model.Household
import com.example.model.ItemStatus
import com.example.model.PantryEvent
import com.example.model.PantryEventType
import com.example.model.PantryItem
import com.example.model.ShoppingItem
import com.example.model.ShoppingSource
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.ui.components.AnimatedQuantityRing
import com.example.ui.components.CategoryAccentBadge
import com.example.ui.components.ExpiryStatusPill
import com.example.ui.components.QadrEmptyStateCard
import com.example.ui.components.QadrHeroGradientCard
import com.example.ui.components.SavedBadge
import com.example.ui.components.SkeletonListPlaceholder
import com.example.ui.theme.LocalDisplayPrefs
import com.example.ui.theme.LocalStrings
import java.util.Calendar

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    household: Household,
    userProfile: UserProfile?,
    pantryState: UiState<List<PantryItem>>,
    eventsState: UiState<List<PantryEvent>>,
    rankedSuggestions: List<RecipeAvailability>,
    canEdit: Boolean,
    onAddItemClick: () -> Unit,
    onScanReceiptClick: () -> Unit,
    onForecastClick: () -> Unit,
    onOpenShopClick: () -> Unit,
    onUseItem: (PantryItem) -> Unit,
    onSnoozeAlert: (PantryItem, Int) -> Unit,
    onAddLowStockToShop: (ShoppingItem) -> Unit,
    onOpenRecipePlan: (String) -> Unit,
    onOpenAiCompanion: () -> Unit
) {
    val strings = LocalStrings.current
    val prefs = LocalDisplayPrefs.current
    val nowMs = remember { System.currentTimeMillis() }
    val alertDays = (userProfile?.expiryAlertDays ?: 3L).toInt()

    val greeting = remember(strings) {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when {
            hour < 12 -> strings.greetingMorning
            hour < 17 -> strings.greetingAfternoon
            else -> strings.greetingEvening
        }
    }

    val pantryItems = (pantryState as? UiState.Success)?.data ?: emptyList()
    val events = (eventsState as? UiState.Success)?.data ?: emptyList()

    val activeItems = remember(pantryItems) {
        pantryItems.filter { it.statusEnum() == ItemStatus.ACTIVE && it.quantity > 0.0 }
    }

    val urgentItems = remember(activeItems, alertDays, nowMs) {
        activeItems.filter { item ->
            val snoozed = item.snoozedUntilEpochMs?.let { it > nowMs } ?: false
            val st = item.expiryState(alertDays, nowMs)
            !snoozed && (st == ExpiryState.EXPIRED || st == ExpiryState.EXPIRES_TODAY || st == ExpiryState.USE_SOON)
        }.sortedBy { it.expiryEpochMs ?: Long.MAX_VALUE }
    }

    val lowStockItems = remember(activeItems) {
        activeItems.filter { it.isLowStock() }
    }

    val (estimatedSaved, rescuedCount) = remember(events, pantryItems) {
        val usedEvents = events.filter {
            it.eventTypeEnum() == PantryEventType.USE ||
                it.eventTypeEnum() == PantryEventType.COOK_DEDUCT ||
                it.eventTypeEnum() == PantryEventType.FINISH
        }
        val avgPrice = pantryItems.mapNotNull { it.pricePaid }.average().takeIf { !it.isNaN() } ?: 10.0
        val savedMoney = (usedEvents.size * avgPrice * 0.35).coerceAtLeast(0.0)
        savedMoney to usedEvents.size
    }

    var showWhySuggestion by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Greeting + Date
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "$greeting${userProfile?.displayName?.takeIf { it.isNotBlank() }?.let { "، $it" } ?: ""}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = FormatUtils.formatDate(nowMs, prefs.isArabic, prefs.useHijri, prefs.numeralStyle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Hero Savings & Quick Actions Card
            item {
                QadrHeroGradientCard {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = household.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White.copy(alpha = 0.9f),
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = FormatUtils.pluralItems(activeItems.size, prefs.isArabic, prefs.numeralStyle),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Surface(
                                color = Color.White.copy(alpha = 0.18f),
                                shape = MaterialTheme.shapes.medium
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.End
                                ) {
                                    Text(
                                        text = strings.savedThisMonth,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                    Text(
                                        text = FormatUtils.formatCurrency(
                                            estimatedSaved,
                                            prefs.currency,
                                            prefs.isArabic,
                                            prefs.numeralStyle
                                        ),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (canEdit) {
                                QuickHeroPill(
                                    icon = Icons.Rounded.Add,
                                    label = strings.addItem,
                                    testTag = "home_quick_add_item",
                                    onClick = onAddItemClick
                                )
                                QuickHeroPill(
                                    icon = Icons.Rounded.DocumentScanner,
                                    label = strings.scanReceipt,
                                    testTag = "home_quick_scan_receipt",
                                    onClick = onScanReceiptClick
                                )
                            }
                            QuickHeroPill(
                                icon = Icons.Rounded.Calculate,
                                label = strings.forecastMeal,
                                testTag = "home_quick_forecast",
                                onClick = onForecastClick
                            )
                            QuickHeroPill(
                                icon = Icons.Rounded.ShoppingCart,
                                label = strings.shoppingList,
                                testTag = "home_quick_shop",
                                onClick = onOpenShopClick
                            )
                            QuickHeroPill(
                                icon = Icons.Rounded.AutoAwesome,
                                label = strings.aiKitchenCompanion,
                                testTag = "home_quick_ai",
                                onClick = onOpenAiCompanion
                            )
                        }
                    }
                }
            }

            // Loading / Empty Pantry handling
            if (pantryState is UiState.Loading) {
                item { SkeletonListPlaceholder(3) }
            } else if (activeItems.isEmpty()) {
                item {
                    QadrEmptyStateCard(
                        title = strings.emptyPantryTitle,
                        description = strings.emptyPantryDesc,
                        actionLabel = strings.addItem,
                        onAction = onAddItemClick
                    )
                }
            } else {
                // Expiring soon carousel
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.useSoonTitle,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            if (urgentItems.isNotEmpty()) {
                                Text(
                                    text = FormatUtils.formatDigits(urgentItems.size.toString(), prefs.numeralStyle),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }

                        if (urgentItems.isEmpty()) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Text(strings.allFreshMessage, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        } else {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(urgentItems, key = { it.id }) { item ->
                                    UrgentPantryCard(
                                        item = item,
                                        alertDays = alertDays,
                                        canEdit = canEdit,
                                        onUse = { onUseItem(item) },
                                        onSnooze = { onSnoozeAlert(item, 1) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Today's Recipe Suggestion
            val topSuggestion = rankedSuggestions.firstOrNull()
            if (topSuggestion != null) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box {
                                Image(
                                    painter = painterResource(id = R.drawable.img_qadr_meal_banner),
                                    contentDescription = topSuggestion.recipe.localizedTitle(prefs.isArabic),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(145.dp)
                                        .clip(MaterialTheme.shapes.large),
                                    contentScale = ContentScale.Crop
                                )
                                Surface(
                                    color = MaterialTheme.colorScheme.primary,
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(12.dp)
                                ) {
                                    Text(
                                        text = "${strings.todaysSuggestionTitle} • ${FormatUtils.formatDigits("${topSuggestion.coveragePercent}%", prefs.numeralStyle)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = topSuggestion.recipe.localizedTitle(prefs.isArabic),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    AssistChip(
                                        onClick = { showWhySuggestion = !showWhySuggestion },
                                        label = { Text(strings.whyThisSuggestion) },
                                        trailingIcon = {
                                            Icon(
                                                imageVector = if (showWhySuggestion) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                                contentDescription = null
                                            )
                                        }
                                    )
                                    if (topSuggestion.usesExpiringCount > 0) {
                                        SavedBadge(
                                            if (prefs.isArabic) "ينقذ ${topSuggestion.usesExpiringCount} مكونات"
                                            else "Rescues ${topSuggestion.usesExpiringCount} items"
                                        )
                                    }
                                }
                                AnimatedVisibility(visible = showWhySuggestion) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        shape = MaterialTheme.shapes.medium,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = if (prefs.isArabic) topSuggestion.reasonAr else topSuggestion.reasonEn,
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 12.dp),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Button(
                                        onClick = { onOpenRecipePlan(topSuggestion.recipe.id) },
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("home_open_suggested_recipe")
                                    ) {
                                        Icon(Icons.Rounded.Restaurant, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(strings.canICookThis)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Low-stock strip
            if (lowStockItems.isNotEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = strings.lowStockTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            lowStockItems.take(5).forEach { item ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.localizedName(prefs.isArabic), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                        Text(
                                            "${FormatUtils.formatNumber(item.quantity, prefs.numeralStyle)} ${com.example.domain.UnitConverter.unitLabel(item.unit, prefs.isArabic)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (canEdit) {
                                        OutlinedButton(
                                            onClick = {
                                                val kb = ShelfLifeCatalog.bestMatch(item.nameEn)
                                                onAddLowStockToShop(
                                                    ShoppingItem(
                                                        nameAr = item.nameAr,
                                                        nameEn = item.nameEn,
                                                        category = item.category,
                                                        storeSection = item.category,
                                                        quantity = item.initialQuantity.coerceAtLeast(1.0),
                                                        unit = item.unit,
                                                        estimatedPrice = item.pricePaid ?: kb?.avgPrice ?: 8.0,
                                                        source = ShoppingSource.LOW_STOCK.name
                                                    )
                                                )
                                            },
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(strings.shoppingList)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Weekly summary tile
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.weeklySummaryTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                if (prefs.isArabic) "عمليات استخدام ومشاركة منسّقة للمنزل" else "Logged household consumption actions",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = FormatUtils.formatDigits(rescuedCount.toString(), prefs.numeralStyle),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.tertiary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickHeroPill(
    icon: ImageVector,
    label: String,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = Color.White.copy(alpha = 0.20f),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, color = Color.White)
        }
    }
}

@Composable
private fun UrgentPantryCard(
    item: PantryItem,
    alertDays: Int,
    canEdit: Boolean,
    onUse: () -> Unit,
    onSnooze: () -> Unit
) {
    val strings = LocalStrings.current
    val prefs = LocalDisplayPrefs.current
    val state = item.expiryState(alertDays)

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.width(235.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AnimatedQuantityRing(current = item.quantity, initial = item.initialQuantity, size = 44.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.localizedName(prefs.isArabic),
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = FormatUtils.locationLabel(item.locationEnum(), prefs.isArabic),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                CategoryAccentBadge(category = item.category, size = 34.dp)
            }

            ExpiryStatusPill(daysLeft = item.daysUntilExpiry(), state = state, suggested = item.expirySuggested)

            if (canEdit) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = onUse,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text(strings.useAction, maxLines = 1)
                    }
                    IconButton(
                        onClick = onSnooze,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Rounded.Snooze, contentDescription = strings.snooze1d)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationCenterSheet(
    pantryItems: List<PantryItem>,
    alertDays: Int,
    canEdit: Boolean,
    onSnooze: (PantryItem, Int) -> Unit,
    onAddLowStockToShop: (ShoppingItem) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    val strings = LocalStrings.current
    val prefs = LocalDisplayPrefs.current
    val nowMs = remember { System.currentTimeMillis() }

    val alertItems = remember(pantryItems, alertDays) {
        pantryItems.filter { item ->
            item.statusEnum() == ItemStatus.ACTIVE && item.quantity > 0.0 &&
                (item.snoozedUntilEpochMs?.let { it <= nowMs } ?: true) &&
                item.expiryState(alertDays, nowMs) != ExpiryState.FRESH
        }
    }
    val lowItems = remember(pantryItems) {
        pantryItems.filter { it.isLowStock() }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.NotificationsNone, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(strings.notificationsTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }

            if (alertItems.isEmpty() && lowItems.isEmpty()) {
                Text(strings.allFreshMessage, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(vertical = 16.dp))
            }

            alertItems.forEach { item ->
                Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.medium) {
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(item.localizedName(prefs.isArabic), style = MaterialTheme.typography.titleMedium)
                            ExpiryStatusPill(item.daysUntilExpiry(), item.expiryState(alertDays, nowMs), item.expirySuggested)
                        }
                        if (canEdit) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(onClick = { onSnooze(item, 1) }) { Text(strings.snooze1d) }
                                TextButton(onClick = { onSnooze(item, 3) }) { Text(strings.snooze3d) }
                            }
                        }
                    }
                }
            }

            lowItems.forEach { item ->
                Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.medium) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.localizedName(prefs.isArabic), style = MaterialTheme.typography.titleMedium)
                            Text(strings.lowStockTitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                        }
                        if (canEdit) {
                            FilledTonalButton(
                                onClick = {
                                    onAddLowStockToShop(
                                        ShoppingItem(
                                            nameAr = item.nameAr,
                                            nameEn = item.nameEn,
                                            category = item.category,
                                            storeSection = item.category,
                                            quantity = item.initialQuantity.coerceAtLeast(1.0),
                                            unit = item.unit,
                                            estimatedPrice = item.pricePaid ?: 8.0,
                                            source = ShoppingSource.LOW_STOCK.name
                                        )
                                    )
                                }
                            ) { Text(strings.shoppingList) }
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AiKitchenCompanionSheet(
    pantryItems: List<PantryItem>,
    chatState: UiState<String>?,
    onAsk: (String) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    val strings = LocalStrings.current
    val prefs = LocalDisplayPrefs.current
    var prompt by remember { mutableStateOf("") }

    val quickPrompts = if (prefs.isArabic) {
        listOf(
            "اقترح عشاءً سريعاً مما أوشك على الانتهاء",
            "ما بديل كريمة الطبخ في المطبخ؟",
            "كيف أستفيد من بقايا الأرز والدجاج؟"
        )
    } else {
        listOf(
            "Suggest a dinner using items expiring soon",
            "What can substitute cooking cream?",
            "Ideas to repurpose leftover rice & chicken"
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(strings.aiKitchenCompanion, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                quickPrompts.forEach { q ->
                    AssistChip(
                        onClick = {
                            prompt = q
                            onAsk(q)
                        },
                        label = { Text(q) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = prompt,
                    onValueChange = { prompt = it },
                    placeholder = { Text(strings.askAiHint) },
                    modifier = Modifier.weight(1f).testTag("ai_companion_input")
                )
                IconButton(
                    onClick = { if (prompt.isNotBlank()) onAsk(prompt) },
                    modifier = Modifier.size(48.dp).testTag("ai_companion_send")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = strings.aiKitchenCompanion, tint = MaterialTheme.colorScheme.primary)
                }
            }

            when (chatState) {
                is UiState.Loading -> {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        CircularProgressIndicator(Modifier.size(20.dp))
                        Text(strings.loading)
                    }
                }
                is UiState.Success -> {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = chatState.data,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
                is UiState.Error -> {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = chatState.message,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
                null -> Unit
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
