package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DriveFileMove
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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
import com.example.domain.CatalogProductResult
import com.example.domain.LeftoverReuseCatalog
import com.example.domain.ShelfLifeCatalog
import com.example.domain.UnitConverter
import com.example.localization.FormatUtils
import com.example.model.ExpiryState
import com.example.model.ItemStatus
import com.example.model.PantryEvent
import com.example.model.PantryItem
import com.example.model.StorageLocation
import com.example.model.UiState
import com.example.model.WasteReason
import com.example.ui.components.AnimatedQuantityRing
import com.example.ui.components.CategoryAccentBadge
import com.example.ui.components.ExpiryStatusPill
import com.example.ui.components.QadrEmptyStateCard
import com.example.ui.components.SkeletonListPlaceholder
import com.example.ui.theme.LocalDisplayPrefs
import com.example.ui.theme.LocalStrings

private enum class PantryFilter {
    ALL, EXPIRING, LOW_STOCK, FRIDGE, FREEZER, PANTRY
}

@Composable
fun PantryScreen(
    pantryState: UiState<List<PantryItem>>,
    eventsState: UiState<List<PantryEvent>>,
    alertDays: Int,
    canEdit: Boolean,
    barcodeLookupResult: CatalogProductResult?,
    showAddSheetExternal: Boolean,
    onDismissAddSheetExternal: () -> Unit,
    onQuickCommand: (String) -> Unit,
    onAddItem: (PantryItem) -> Unit,
    onUpdateItem: (PantryItem, Map<String, Any>) -> Unit,
    onUseItem: (PantryItem, Double) -> Unit,
    onFreezeItem: (PantryItem) -> Unit,
    onMoveItem: (PantryItem, StorageLocation) -> Unit,
    onDiscardItem: (PantryItem, WasteReason) -> Unit,
    onDeleteItem: (PantryItem) -> Unit,
    onLookupBarcode: (String) -> Unit,
    onClearBarcodeResult: () -> Unit
) {
    val strings = LocalStrings.current
    val prefs = LocalDisplayPrefs.current

    var searchQuery by remember { mutableStateOf("") }
    var quickCommand by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(PantryFilter.ALL) }
    var gridMode by remember { mutableStateOf(false) }
    var bulkMode by remember { mutableStateOf(false) }
    val selectedIds = remember { mutableStateListOf<String>() }

    var detailItem by remember { mutableStateOf<PantryItem?>(null) }
    var editingItem by remember { mutableStateOf<PantryItem?>(null) }
    var showAddSheet by remember { mutableStateOf(false) }
    var wasteTarget by remember { mutableStateOf<PantryItem?>(null) }
    var moveTarget by remember { mutableStateOf<PantryItem?>(null) }

    LaunchedEffect(showAddSheetExternal) {
        if (showAddSheetExternal) {
            editingItem = null
            showAddSheet = true
            onDismissAddSheetExternal()
        }
    }

    val allItems = (pantryState as? UiState.Success)?.data ?: emptyList()
    val events = (eventsState as? UiState.Success)?.data ?: emptyList()

    val filtered = remember(allItems, searchQuery, filter, alertDays) {
        val active = allItems.filter { it.statusEnum() == ItemStatus.ACTIVE && it.quantity > 0.0 }
        val qNorm = UnitConverter.normalizeText(searchQuery)
        active.filter { item ->
            val matchesQuery = qNorm.isBlank() ||
                UnitConverter.normalizeText(item.nameAr).contains(qNorm) ||
                UnitConverter.normalizeText(item.nameEn).contains(qNorm) ||
                UnitConverter.normalizeText(item.category).contains(qNorm)
            val matchesFilter = when (filter) {
                PantryFilter.ALL -> true
                PantryFilter.EXPIRING -> item.expiryState(alertDays) != ExpiryState.FRESH
                PantryFilter.LOW_STOCK -> item.isLowStock()
                PantryFilter.FRIDGE -> item.locationEnum() == StorageLocation.FRIDGE
                PantryFilter.FREEZER -> item.locationEnum() == StorageLocation.FREEZER
                PantryFilter.PANTRY -> item.locationEnum() == StorageLocation.PANTRY
            }
            matchesQuery && matchesFilter
        }.sortedBy { it.expiryEpochMs ?: Long.MAX_VALUE }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 820.dp)
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (!canEdit) {
                Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = MaterialTheme.shapes.medium) {
                    Text(
                        text = strings.viewerReadOnlyNotice,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.fillMaxWidth().padding(12.dp)
                    )
                }
            }

            // Quick NL / Voice-style add bar
            if (canEdit) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = quickCommand,
                        onValueChange = { quickCommand = it },
                        placeholder = { Text(strings.voiceOrQuickAdd, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        leadingIcon = { Icon(Icons.Rounded.Mic, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pantry_quick_command_input")
                    )
                    FilledTonalButton(
                        onClick = {
                            if (quickCommand.isNotBlank()) {
                                onQuickCommand(quickCommand)
                                quickCommand = ""
                            }
                        },
                        modifier = Modifier.height(52.dp).testTag("pantry_quick_command_submit")
                    ) {
                        Text(strings.parseAndAdd)
                    }
                }
            }

            // Search + view toggle + bulk toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(strings.searchPantryHint, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("pantry_search_input")
                )
                IconButton(
                    onClick = { gridMode = !gridMode },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = if (gridMode) Icons.AutoMirrored.Rounded.ViewList else Icons.Rounded.GridView,
                        contentDescription = "Toggle Grid"
                    )
                }
                if (canEdit) {
                    IconButton(
                        onClick = {
                            bulkMode = !bulkMode
                            if (!bulkMode) selectedIds.clear()
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = if (bulkMode) Icons.Rounded.Close else Icons.Rounded.Checklist,
                            contentDescription = strings.bulkSelect,
                            tint = if (bulkMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Filter Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val chips = listOf(
                    PantryFilter.ALL to strings.allFilter,
                    PantryFilter.EXPIRING to strings.expiringSoonFilter,
                    PantryFilter.LOW_STOCK to strings.lowStockFilter,
                    PantryFilter.FRIDGE to FormatUtils.locationLabel(StorageLocation.FRIDGE, prefs.isArabic),
                    PantryFilter.FREEZER to FormatUtils.locationLabel(StorageLocation.FREEZER, prefs.isArabic),
                    PantryFilter.PANTRY to FormatUtils.locationLabel(StorageLocation.PANTRY, prefs.isArabic)
                )
                items(chips) { (f, label) ->
                    FilterChip(
                        selected = filter == f,
                        onClick = { filter = f },
                        label = { Text(label) }
                    )
                }
            }

            // Bulk Action Bar
            AnimatedVisibility(visible = bulkMode && selectedIds.isNotEmpty() && canEdit) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${FormatUtils.formatDigits(selectedIds.size.toString(), prefs.numeralStyle)} ${strings.bulkSelectedCount}",
                            fontWeight = FontWeight.Bold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            TextButton(onClick = {
                                filtered.filter { it.id in selectedIds }.forEach { onFreezeItem(it) }
                                selectedIds.clear()
                                bulkMode = false
                            }) { Text(strings.freezeAction) }
                            TextButton(onClick = {
                                filtered.filter { it.id in selectedIds }.forEach { onUseItem(it, it.quantity) }
                                selectedIds.clear()
                                bulkMode = false
                            }) { Text(strings.finishAction) }
                            TextButton(onClick = {
                                filtered.filter { it.id in selectedIds }.forEach { onDeleteItem(it) }
                                selectedIds.clear()
                                bulkMode = false
                            }) { Text(strings.deleteAction, color = MaterialTheme.colorScheme.error) }
                        }
                    }
                }
            }

            // Content list / grid
            when (pantryState) {
                is UiState.Loading -> SkeletonListPlaceholder(5)
                is UiState.Error -> Surface(color = MaterialTheme.colorScheme.errorContainer, shape = MaterialTheme.shapes.medium) {
                    Text(pantryState.message, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp))
                }
                is UiState.Success -> {
                    if (filtered.isEmpty()) {
                        QadrEmptyStateCard(
                            title = strings.emptyPantryTitle,
                            description = strings.emptyPantryDesc,
                            actionLabel = strings.addItem,
                            onAction = {
                                editingItem = null
                                showAddSheet = true
                            }
                        )
                    } else if (gridMode) {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(170.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 80.dp)
                        ) {
                            items(filtered, key = { it.id }) { item ->
                                PantryGridTile(
                                    item = item,
                                    alertDays = alertDays,
                                    bulkMode = bulkMode,
                                    selected = item.id in selectedIds,
                                    onClick = {
                                        if (bulkMode) {
                                            if (item.id in selectedIds) selectedIds.remove(item.id) else selectedIds.add(item.id)
                                        } else detailItem = item
                                    },
                                    onLongClick = {
                                        if (canEdit) {
                                            bulkMode = true
                                            if (item.id !in selectedIds) selectedIds.add(item.id)
                                        }
                                    }
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 80.dp)
                        ) {
                            items(filtered, key = { it.id }) { item ->
                                PantryListCard(
                                    item = item,
                                    alertDays = alertDays,
                                    canEdit = canEdit,
                                    bulkMode = bulkMode,
                                    selected = item.id in selectedIds,
                                    onToggleSelect = {
                                        if (item.id in selectedIds) selectedIds.remove(item.id) else selectedIds.add(item.id)
                                    },
                                    onOpenDetail = { detailItem = item },
                                    onUseStep = {
                                        val step = if (item.quantity > 1.0) 0.5 else item.quantity
                                        onUseItem(item, step)
                                    },
                                    onFreeze = { onFreezeItem(item) },
                                    onMove = { moveTarget = item },
                                    onDiscard = { wasteTarget = item }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Detail Sheet
    detailItem?.let { item ->
        val itemEvents = remember(events, item.id) { events.filter { it.itemId == item.id }.take(15) }
        ItemDetailSheet(
            item = item,
            events = itemEvents,
            alertDays = alertDays,
            canEdit = canEdit,
            onDismiss = { detailItem = null },
            onEdit = {
                editingItem = item
                detailItem = null
                showAddSheet = true
            },
            onUse = { qty ->
                onUseItem(item, qty)
                detailItem = null
            },
            onFreeze = {
                onFreezeItem(item)
                detailItem = null
            },
            onDiscard = {
                wasteTarget = item
                detailItem = null
            },
            onDelete = {
                onDeleteItem(item)
                detailItem = null
            }
        )
    }

    // Add / Edit Sheet
    if (showAddSheet) {
        AddOrEditPantryItemSheet(
            initialItem = editingItem,
            barcodeLookupResult = barcodeLookupResult,
            onLookupBarcode = onLookupBarcode,
            onClearBarcode = onClearBarcodeResult,
            onDismiss = {
                showAddSheet = false
                editingItem = null
            },
            onSave = { savedItem ->
                if (editingItem == null) {
                    onAddItem(savedItem)
                } else {
                    val updates = mutableMapOf<String, Any>(
                        "nameAr" to savedItem.nameAr,
                        "nameEn" to savedItem.nameEn,
                        "category" to savedItem.category,
                        "storageLocation" to savedItem.storageLocation,
                        "quantity" to savedItem.quantity,
                        "unit" to savedItem.unit,
                        "opened" to savedItem.opened
                    )
                    savedItem.expiryEpochMs?.let { updates["expiryEpochMs"] = it }
                    savedItem.pricePaid?.let { updates["pricePaid"] = it }
                    if (savedItem.brand.isNotBlank()) updates["brand"] = savedItem.brand
                    if (savedItem.notes.isNotBlank()) updates["notes"] = savedItem.notes
                    onUpdateItem(editingItem!!, updates)
                }
                showAddSheet = false
                editingItem = null
            }
        )
    }

    // Move Location Dialog
    moveTarget?.let { item ->
        AlertDialog(
            onDismissRequest = { moveTarget = null },
            title = { Text("${strings.moveAction}: ${item.localizedName(prefs.isArabic)}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StorageLocation.entries.forEach { loc ->
                        OutlinedButton(
                            onClick = {
                                onMoveItem(item, loc)
                                moveTarget = null
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text(FormatUtils.locationLabel(loc, prefs.isArabic))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { moveTarget = null }) { Text(strings.cancel) }
            }
        )
    }

    // Waste Reason Dialog
    wasteTarget?.let { item ->
        AlertDialog(
            onDismissRequest = { wasteTarget = null },
            title = { Text(strings.discardWasteAction) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(strings.wasteReasonPrompt, style = MaterialTheme.typography.bodyMedium)
                    WasteReason.entries.forEach { reason ->
                        OutlinedButton(
                            onClick = {
                                onDiscardItem(item, reason)
                                wasteTarget = null
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text(FormatUtils.wasteReasonLabel(reason, prefs.isArabic))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { wasteTarget = null }) { Text(strings.cancel) }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PantryListCard(
    item: PantryItem,
    alertDays: Int,
    canEdit: Boolean,
    bulkMode: Boolean,
    selected: Boolean,
    onToggleSelect: () -> Unit,
    onOpenDetail: () -> Unit,
    onUseStep: () -> Unit,
    onFreeze: () -> Unit,
    onMove: () -> Unit,
    onDiscard: () -> Unit
) {
    val strings = LocalStrings.current
    val prefs = LocalDisplayPrefs.current

    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.surface
        ),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = { if (bulkMode) onToggleSelect() else onOpenDetail() },
                onLongClick = { if (canEdit) onToggleSelect() }
            )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (bulkMode) {
                    Checkbox(checked = selected, onCheckedChange = { onToggleSelect() })
                }
                AnimatedQuantityRing(current = item.quantity, initial = item.initialQuantity, size = 48.dp)
                CategoryAccentBadge(category = item.category, size = 34.dp)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = item.localizedName(prefs.isArabic),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${FormatUtils.formatNumber(item.quantity, prefs.numeralStyle)} ${UnitConverter.unitLabel(item.unit, prefs.isArabic)} • ${FormatUtils.locationLabel(item.locationEnum(), prefs.isArabic)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                ExpiryStatusPill(
                    daysLeft = item.daysUntilExpiry(),
                    state = item.expiryState(alertDays),
                    suggested = item.expirySuggested
                )
            }

            if (canEdit && !bulkMode) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilledTonalButton(
                        onClick = onUseStep,
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.useAction, maxLines = 1)
                    }
                    if (item.locationEnum() != StorageLocation.FREEZER) {
                        IconButton(onClick = onFreeze, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Rounded.AcUnit, contentDescription = strings.freezeAction)
                        }
                    }
                    IconButton(onClick = onMove, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Rounded.DriveFileMove, contentDescription = strings.moveAction)
                    }
                    IconButton(onClick = onDiscard, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = strings.discardWasteAction, tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PantryGridTile(
    item: PantryItem,
    alertDays: Int,
    bulkMode: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val prefs = LocalDisplayPrefs.current
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.surface
        ),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                CategoryAccentBadge(category = item.category, size = 32.dp)
                if (bulkMode) Checkbox(checked = selected, onCheckedChange = { onClick() })
            }
            AnimatedQuantityRing(current = item.quantity, initial = item.initialQuantity, size = 54.dp)
            Text(
                text = item.localizedName(prefs.isArabic),
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            ExpiryStatusPill(daysLeft = item.daysUntilExpiry(), state = item.expiryState(alertDays), suggested = false)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ItemDetailSheet(
    item: PantryItem,
    events: List<PantryEvent>,
    alertDays: Int,
    canEdit: Boolean,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onUse: (Double) -> Unit,
    onFreeze: () -> Unit,
    onDiscard: () -> Unit,
    onDelete: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    val strings = LocalStrings.current
    val prefs = LocalDisplayPrefs.current
    val reuseTip = remember(item.nameEn) { LeftoverReuseCatalog.suggestFor(item.nameEn) }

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AnimatedQuantityRing(current = item.quantity, initial = item.initialQuantity, size = 60.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(item.localizedName(prefs.isArabic), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(
                        "${FormatUtils.categoryLabel(item.category, prefs.isArabic)} • ${FormatUtils.locationLabel(item.locationEnum(), prefs.isArabic)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                ExpiryStatusPill(item.daysUntilExpiry(), item.expiryState(alertDays), item.expirySuggested)
            }

            if (reuseTip != null) {
                Surface(color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f), shape = MaterialTheme.shapes.medium) {
                    Text(
                        text = if (prefs.isArabic) reuseTip.ideaAr else reuseTip.ideaEn,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.fillMaxWidth().padding(12.dp)
                    )
                }
            }

            if (canEdit) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { onUse(item.quantity) },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.finishAction)
                    }
                    OutlinedButton(onClick = onFreeze, modifier = Modifier.height(48.dp)) {
                        Icon(Icons.Rounded.AcUnit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.freezeAction)
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onEdit, modifier = Modifier.weight(1f).height(48.dp)) {
                        Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.editAction)
                    }
                    OutlinedButton(onClick = onDiscard, modifier = Modifier.weight(1f).height(48.dp)) {
                        Text(strings.discardWasteAction, color = MaterialTheme.colorScheme.error)
                    }
                    TextButton(onClick = onDelete, modifier = Modifier.height(48.dp)) {
                        Text(strings.deleteAction, color = MaterialTheme.colorScheme.error)
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(strings.historyTimeline, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }

            events.forEach { ev ->
                Surface(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f), shape = MaterialTheme.shapes.small) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(FormatUtils.eventTypeLabel(ev.eventTypeEnum(), prefs.isArabic), fontWeight = FontWeight.Medium)
                        Text(
                            "${FormatUtils.formatNumber(ev.deltaQuantity, prefs.numeralStyle)} ${UnitConverter.unitLabel(ev.unit, prefs.isArabic)}",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AddOrEditPantryItemSheet(
    initialItem: PantryItem?,
    barcodeLookupResult: CatalogProductResult?,
    onLookupBarcode: (String) -> Unit,
    onClearBarcode: () -> Unit,
    onDismiss: () -> Unit,
    onSave: (PantryItem) -> Unit
) {
    BackHandler(onBack = onDismiss)
    val strings = LocalStrings.current
    val prefs = LocalDisplayPrefs.current

    var nameText by remember(initialItem) {
        mutableStateOf(initialItem?.localizedName(prefs.isArabic).orEmpty())
    }
    var altNameText by remember(initialItem) {
        mutableStateOf(
            if (initialItem == null) "" else if (prefs.isArabic) initialItem.nameEn else initialItem.nameAr
        )
    }
    var qtyText by remember(initialItem) { mutableStateOf(initialItem?.quantity?.toString() ?: "1") }
    var unit by remember(initialItem) { mutableStateOf(initialItem?.unit ?: "kg") }
    var location by remember(initialItem) { mutableStateOf(initialItem?.locationEnum() ?: StorageLocation.PANTRY) }
    var category by remember(initialItem) { mutableStateOf(initialItem?.category ?: "OTHER") }
    var daysOutText by remember(initialItem) {
        mutableStateOf(initialItem?.daysUntilExpiry()?.coerceAtLeast(1)?.toString() ?: "14")
    }
    var expirySuggested by remember(initialItem) { mutableStateOf(initialItem?.expirySuggested ?: true) }
    var showAdvanced by remember { mutableStateOf(false) }
    var priceText by remember(initialItem) { mutableStateOf(initialItem?.pricePaid?.toString().orEmpty()) }
    var brandText by remember(initialItem) { mutableStateOf(initialItem?.brand.orEmpty()) }
    var notesText by remember(initialItem) { mutableStateOf(initialItem?.notes.orEmpty()) }
    var barcodeText by remember(initialItem) { mutableStateOf(initialItem?.barcode.orEmpty()) }

    LaunchedEffect(barcodeLookupResult) {
        barcodeLookupResult?.let { res ->
            nameText = if (prefs.isArabic) res.nameAr else res.nameEn
            altNameText = if (prefs.isArabic) res.nameEn else res.nameAr
            category = res.category
            unit = res.defaultUnit
            brandText = res.brand
            val kb = ShelfLifeCatalog.bestMatch(res.nameEn)
            if (kb != null) {
                location = kb.defaultLocation
                daysOutText = kb.suggestedDays(kb.defaultLocation, false).coerceAtLeast(1).toString()
            }
            onClearBarcode()
        }
    }

    val suggestions = remember(nameText) {
        if (nameText.length >= 2) ShelfLifeCatalog.search(nameText, limit = 5) else emptyList()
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
            Text(
                text = if (initialItem == null) strings.addItem else strings.editAction,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = nameText,
                onValueChange = { nameText = it },
                label = { Text(strings.itemNameLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("pantry_form_name_input")
            )

            if (suggestions.isNotEmpty() && initialItem == null) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(suggestions, key = { it.key }) { kb ->
                        AssistChip(
                            onClick = {
                                nameText = if (prefs.isArabic) kb.nameAr else kb.nameEn
                                altNameText = if (prefs.isArabic) kb.nameEn else kb.nameAr
                                category = kb.category
                                unit = kb.defaultUnit
                                location = kb.defaultLocation
                                daysOutText = kb.suggestedDays(kb.defaultLocation, false).coerceAtLeast(1).toString()
                                expirySuggested = true
                                if (priceText.isBlank()) priceText = kb.avgPrice.toString()
                            },
                            label = { Text(if (prefs.isArabic) kb.nameAr else kb.nameEn) }
                        )
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = qtyText,
                    onValueChange = { qtyText = it },
                    label = { Text(strings.quantityLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("pantry_form_qty_input")
                )
                OutlinedTextField(
                    value = daysOutText,
                    onValueChange = { daysOutText = it; expirySuggested = false },
                    label = { Text(strings.expiryDateLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Text(strings.unitLabel, style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                UnitConverter.units.forEach { u ->
                    FilterChip(
                        selected = unit == u.code,
                        onClick = { unit = u.code },
                        label = { Text(if (prefs.isArabic) u.labelAr else u.labelEn) }
                    )
                }
            }

            Text(strings.locationLabel, style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StorageLocation.entries.forEach { loc ->
                    FilterChip(
                        selected = location == loc,
                        onClick = {
                            location = loc
                            ShelfLifeCatalog.bestMatch(nameText)?.let { kb ->
                                daysOutText = kb.suggestedDays(loc, false).coerceAtLeast(1).toString()
                                expirySuggested = true
                            }
                        },
                        label = { Text(FormatUtils.locationLabel(loc, prefs.isArabic)) }
                    )
                }
            }

            // Expandable Advanced Details + Barcode lookup
            TextButton(onClick = { showAdvanced = !showAdvanced }) {
                Icon(if (showAdvanced) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text(strings.advancedDetails)
            }

            AnimatedVisibility(visible = showAdvanced) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = barcodeText,
                            onValueChange = { barcodeText = it },
                            label = { Text(strings.barcodeOptionalLabel) },
                            leadingIcon = { Icon(Icons.Rounded.QrCodeScanner, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        FilledTonalButton(
                            onClick = { if (barcodeText.isNotBlank()) onLookupBarcode(barcodeText) },
                            modifier = Modifier.height(50.dp)
                        ) { Text(strings.lookupBarcode) }
                    }
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it },
                        label = { Text(strings.priceOptionalLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = brandText,
                        onValueChange = { brandText = it },
                        label = { Text(strings.brandOptionalLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = notesText,
                        onValueChange = { notesText = it },
                        label = { Text(strings.notesOptionalLabel) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Button(
                onClick = {
                    val qty = qtyText.toDoubleOrNull()?.coerceAtLeast(0.05) ?: 1.0
                    val days = daysOutText.toIntOrNull()?.coerceAtLeast(0) ?: 14
                    val now = System.currentTimeMillis()
                    val nameAr = if (prefs.isArabic) nameText.trim() else altNameText.trim().ifBlank { nameText.trim() }
                    val nameEn = if (prefs.isArabic) altNameText.trim().ifBlank { nameText.trim() } else nameText.trim()
                    onSave(
                        PantryItem(
                            id = initialItem?.id.orEmpty(),
                            nameAr = nameAr,
                            nameEn = nameEn,
                            category = category,
                            storageLocation = location.name,
                            quantity = qty,
                            initialQuantity = initialItem?.initialQuantity?.coerceAtLeast(qty) ?: qty,
                            unit = unit,
                            purchaseEpochMs = initialItem?.purchaseEpochMs?.takeIf { it > 0L } ?: now,
                            expiryEpochMs = if (days > 0) now + days * 86_400_000L else null,
                            expirySuggested = expirySuggested,
                            pricePaid = priceText.toDoubleOrNull(),
                            brand = brandText.trim(),
                            notes = notesText.trim(),
                            barcode = barcodeText.trim()
                        )
                    )
                },
                enabled = nameText.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("pantry_form_save_button")
            ) {
                Text(strings.save)
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
