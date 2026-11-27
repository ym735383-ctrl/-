package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.domain.ShelfLifeCatalog
import com.example.domain.UnitConverter
import com.example.localization.FormatUtils
import com.example.model.OcrReceiptLine
import com.example.model.OcrReceiptResult
import com.example.model.PantryItem
import com.example.model.PurchaseRecord
import com.example.model.PurchaseSource
import com.example.model.ShoppingItem
import com.example.model.ShoppingSource
import com.example.model.StorageLocation
import com.example.model.UiState
import com.example.ui.components.DemoModeBadge
import com.example.ui.components.QadrEmptyStateCard
import com.example.ui.theme.LocalDisplayPrefs
import com.example.ui.theme.LocalStrings

@Composable
fun ShopScreen(
    shoppingItems: List<ShoppingItem>,
    purchases: List<PurchaseRecord>,
    canEdit: Boolean,
    ocrState: UiState<OcrReceiptResult>?,
    openReceiptScannerExternal: Boolean,
    onDismissReceiptExternal: () -> Unit,
    onAddShoppingItem: (ShoppingItem) -> Unit,
    onToggleChecked: (ShoppingItem) -> Unit,
    onDeleteShoppingItem: (ShoppingItem) -> Unit,
    onCompleteTrip: (storeName: String, checkedItems: List<ShoppingItem>) -> Unit,
    onRunGeminiOcr: (Bitmap) -> Unit,
    onRunDemoOcr: () -> Unit,
    onClearOcr: () -> Unit,
    onCommitReceipt: (storeName: String, source: PurchaseSource, items: List<PantryItem>, total: Double) -> Unit
) {
    val strings = LocalStrings.current
    val prefs = LocalDisplayPrefs.current
    val context = LocalContext.current

    var subTab by remember { mutableIntStateOf(0) } // 0 = List, 1 = History
    var quickInput by remember { mutableStateOf("") }
    var showTripConfirm by remember { mutableStateOf(false) }
    var showManualReceipt by remember { mutableStateOf(false) }
    var showScanChooser by remember { mutableStateOf(false) }

    LaunchedEffect(openReceiptScannerExternal) {
        if (openReceiptScannerExternal) {
            showScanChooser = true
            onDismissReceiptExternal()
        }
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val bmp = decodeBitmapForOcr(context, uri)
            if (bmp != null) onRunGeminiOcr(bmp)
        }
    }

    val checkedItems = remember(shoppingItems) { shoppingItems.filter { it.checked } }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 820.dp)
                .fillMaxSize()
        ) {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                SegmentedButton(
                    selected = subTab == 0,
                    onClick = { subTab = 0 },
                    shape = SegmentedButtonDefaults.itemShape(0, 2)
                ) { Text(strings.shoppingList) }
                SegmentedButton(
                    selected = subTab == 1,
                    onClick = { subTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(1, 2)
                ) { Text(strings.purchaseHistoryTitle) }
            }

            if (subTab == 0) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (canEdit) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = quickInput,
                                onValueChange = { quickInput = it },
                                placeholder = { Text(strings.addShoppingItemHint) },
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("shop_quick_add_input")
                            )
                            Button(
                                onClick = {
                                    if (quickInput.isNotBlank()) {
                                        val kb = ShelfLifeCatalog.bestMatch(quickInput)
                                        onAddShoppingItem(
                                            ShoppingItem(
                                                nameAr = kb?.nameAr ?: quickInput.trim(),
                                                nameEn = kb?.nameEn ?: quickInput.trim(),
                                                category = kb?.category ?: "OTHER",
                                                storeSection = kb?.category ?: "Pantry",
                                                quantity = 1.0,
                                                unit = kb?.defaultUnit ?: "piece",
                                                estimatedPrice = kb?.avgPrice ?: 8.0,
                                                source = ShoppingSource.MANUAL.name
                                            )
                                        )
                                        quickInput = ""
                                    }
                                },
                                modifier = Modifier.height(52.dp).testTag("shop_quick_add_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = strings.addItem)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilledTonalButton(
                                onClick = { showScanChooser = true },
                                modifier = Modifier.weight(1f).height(48.dp).testTag("shop_scan_receipt_btn")
                            ) {
                                Icon(Icons.Rounded.DocumentScanner, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.scanReceipt)
                            }
                            OutlinedButton(
                                onClick = { showManualReceipt = true },
                                modifier = Modifier.weight(1f).height(48.dp).testTag("shop_manual_receipt_btn")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.ReceiptLong, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.manualReceiptBtn)
                            }
                        }
                    }

                    if (ocrState is UiState.Loading) {
                        Surface(color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f), shape = MaterialTheme.shapes.medium) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CircularProgressIndicator(Modifier.size(22.dp))
                                Text(strings.loading)
                            }
                        }
                    } else if (ocrState is UiState.Error) {
                        Surface(color = MaterialTheme.colorScheme.errorContainer, shape = MaterialTheme.shapes.medium) {
                            Text(ocrState.message, color = MaterialTheme.colorScheme.error, modifier = Modifier.fillMaxWidth().padding(12.dp))
                        }
                    }

                    if (shoppingItems.isEmpty()) {
                        QadrEmptyStateCard(
                            title = strings.emptyShopTitle,
                            description = strings.emptyShopDesc,
                            actionLabel = strings.scanReceipt,
                            onAction = { showScanChooser = true }
                        )
                    } else {
                        val grouped = shoppingItems.groupBy { it.storeSection }
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(bottom = 88.dp)
                        ) {
                            grouped.forEach { (section, list) ->
                                item(key = "hdr_$section") {
                                    Text(
                                        text = FormatUtils.categoryLabel(section, prefs.isArabic),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(top = 6.dp)
                                    )
                                }
                                items(list, key = { it.id }) { item ->
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        shape = MaterialTheme.shapes.medium
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Checkbox(
                                                checked = item.checked,
                                                onCheckedChange = { if (canEdit) onToggleChecked(item) }
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = item.localizedName(prefs.isArabic),
                                                    style = MaterialTheme.typography.bodyLarge.copy(
                                                        textDecoration = if (item.checked) TextDecoration.LineThrough else TextDecoration.None
                                                    )
                                                )
                                                Text(
                                                    "${FormatUtils.formatNumber(item.quantity, prefs.numeralStyle)} ${UnitConverter.unitLabel(item.unit, prefs.isArabic)} • ${FormatUtils.formatCurrency(item.estimatedPrice, prefs.currency, prefs.isArabic, prefs.numeralStyle)}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            if (canEdit) {
                                                IconButton(
                                                    onClick = { onDeleteShoppingItem(item) },
                                                    modifier = Modifier.size(48.dp)
                                                ) {
                                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = strings.deleteAction)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            if (canEdit && checkedItems.isNotEmpty()) {
                                item {
                                    Button(
                                        onClick = { showTripConfirm = true },
                                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("complete_trip_button")
                                    ) {
                                        Icon(Icons.Rounded.ShoppingBag, contentDescription = null)
                                        Spacer(Modifier.width(8.dp))
                                        Text("${strings.completeTripBtn} (${checkedItems.size})")
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Purchase & Price History
                LazyColumn(
                    contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 88.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(purchases, key = { it.id }) { p ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = MaterialTheme.shapes.large
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(p.storeName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(
                                        FormatUtils.formatCurrency(p.totalAmount, prefs.currency, prefs.isArabic, prefs.numeralStyle),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        FormatUtils.formatDate(p.purchaseEpochMs, prefs.isArabic, prefs.useHijri, prefs.numeralStyle),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (p.source == PurchaseSource.OCR_DEMO.name) {
                                        DemoModeBadge()
                                    }
                                }
                                if (p.lineItemsSummary.isNotEmpty()) {
                                    Text(
                                        p.lineItemsSummary.joinToString(" • "),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Complete Trip Dialog
    if (showTripConfirm) {
        var storeName by remember { mutableStateOf(if (prefs.isArabic) "السوبرماركت" else "Grocery Market") }
        AlertDialog(
            onDismissRequest = { showTripConfirm = false },
            title = { Text(strings.confirmTripTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = storeName,
                        onValueChange = { storeName = it },
                        label = { Text(strings.storeNameLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        FormatUtils.pluralItems(checkedItems.size, prefs.isArabic, prefs.numeralStyle),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onCompleteTrip(storeName, checkedItems)
                    showTripConfirm = false
                }) { Text(strings.confirm) }
            },
            dismissButton = {
                TextButton(onClick = { showTripConfirm = false }) { Text(strings.cancel) }
            }
        )
    }

    // Scan Receipt Chooser (Photo Picker -> Gemini AI OR Honest Demo Mode)
    if (showScanChooser) {
        AlertDialog(
            onDismissRequest = { showScanChooser = false },
            title = { Text(strings.scanReceipt) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            showScanChooser = false
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("ocr_photo_picker_btn")
                    ) {
                        Icon(Icons.Rounded.DocumentScanner, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.receiptOcrGeminiBtn)
                    }
                    OutlinedButton(
                        onClick = {
                            showScanChooser = false
                            onRunDemoOcr()
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("ocr_demo_mode_btn")
                    ) {
                        Icon(Icons.Rounded.Science, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.receiptOcrDemoBtn)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showScanChooser = false }) { Text(strings.cancel) }
            }
        )
    }

    // Manual Receipt Entry Dialog
    if (showManualReceipt) {
        ManualReceiptSheet(
            onDismiss = { showManualReceipt = false },
            onCommit = { store, items, total ->
                onCommitReceipt(store, PurchaseSource.MANUAL, items, total)
                showManualReceipt = false
            }
        )
    }

    // OCR Review Sheet
    if (ocrState is UiState.Success) {
        ReviewOcrReceiptSheet(
            result = ocrState.data,
            onDismiss = onClearOcr,
            onCommit = { store, items, total ->
                val src = if (ocrState.data.isDemo) PurchaseSource.OCR_DEMO else PurchaseSource.OCR_GEMINI
                onCommitReceipt(store, src, items, total)
                onClearOcr()
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReviewOcrReceiptSheet(
    result: OcrReceiptResult,
    onDismiss: () -> Unit,
    onCommit: (store: String, items: List<PantryItem>, total: Double) -> Unit
) {
    BackHandler(onBack = onDismiss)
    val strings = LocalStrings.current
    val prefs = LocalDisplayPrefs.current
    var storeName by remember(result) { mutableStateOf(result.storeName) }
    val lines = remember(result) { mutableStateListOf<OcrReceiptLine>().apply { addAll(result.lines) } }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(strings.reviewReceiptTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                if (result.isDemo) DemoModeBadge()
            }

            OutlinedTextField(
                value = storeName,
                onValueChange = { storeName = it },
                label = { Text(strings.storeNameLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            lines.forEachIndexed { idx, line ->
                Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.medium) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                if (prefs.isArabic) line.matchedCatalogNameAr.ifBlank { line.name }
                                else line.matchedCatalogNameEn.ifBlank { line.name },
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                "${FormatUtils.formatNumber(line.quantity, prefs.numeralStyle)} ${UnitConverter.unitLabel(line.unit, prefs.isArabic)} • " +
                                    "${FormatUtils.formatCurrency(line.price, prefs.currency, prefs.isArabic, prefs.numeralStyle)} • " +
                                    "${strings.confidenceLabel} ${line.confidence}%",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { lines.removeAt(idx) }, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = strings.deleteAction)
                        }
                    }
                }
            }

            val total = lines.sumOf { it.price }
            Button(
                onClick = {
                    val pantryItems = lines.map { line ->
                        val kb = ShelfLifeCatalog.bestMatch(line.matchedCatalogNameEn.ifBlank { line.name })
                        val loc = kb?.defaultLocation ?: StorageLocation.PANTRY
                        PantryItem(
                            nameAr = line.matchedCatalogNameAr.ifBlank { line.name },
                            nameEn = line.matchedCatalogNameEn.ifBlank { line.name },
                            category = line.category,
                            storageLocation = loc.name,
                            quantity = line.quantity,
                            initialQuantity = line.quantity,
                            unit = line.unit,
                            pricePaid = line.price
                        )
                    }
                    onCommit(storeName, pantryItems, total)
                },
                enabled = lines.isNotEmpty(),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("commit_ocr_receipt_button")
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("${strings.confirm} (${FormatUtils.formatCurrency(total, prefs.currency, prefs.isArabic, prefs.numeralStyle)})")
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ManualReceiptSheet(
    onDismiss: () -> Unit,
    onCommit: (store: String, items: List<PantryItem>, total: Double) -> Unit
) {
    BackHandler(onBack = onDismiss)
    val strings = LocalStrings.current
    val prefs = LocalDisplayPrefs.current
    var store by remember { mutableStateOf("") }
    var itemName by remember { mutableStateOf("") }
    var qty by remember { mutableStateOf("1") }
    var price by remember { mutableStateOf("10") }
    val draftItems = remember { mutableStateListOf<PantryItem>() }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(strings.manualReceiptBtn, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            OutlinedTextField(value = store, onValueChange = { store = it }, label = { Text(strings.storeNameLabel) }, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = itemName, onValueChange = { itemName = it }, label = { Text(strings.itemNameLabel) }, modifier = Modifier.weight(2f))
                OutlinedTextField(
                    value = qty,
                    onValueChange = { qty = it },
                    label = { Text(strings.quantityLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text(prefs.currency) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
            }
            OutlinedButton(
                onClick = {
                    if (itemName.isNotBlank()) {
                        val kb = ShelfLifeCatalog.bestMatch(itemName)
                        val q = qty.toDoubleOrNull()?.coerceAtLeast(0.1) ?: 1.0
                        draftItems.add(
                            PantryItem(
                                nameAr = kb?.nameAr ?: itemName.trim(),
                                nameEn = kb?.nameEn ?: itemName.trim(),
                                category = kb?.category ?: "OTHER",
                                storageLocation = (kb?.defaultLocation ?: StorageLocation.PANTRY).name,
                                quantity = q,
                                initialQuantity = q,
                                unit = kb?.defaultUnit ?: "piece",
                                pricePaid = price.toDoubleOrNull() ?: 0.0
                            )
                        )
                        itemName = ""
                    }
                },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text(strings.addItem)
            }
            HorizontalDivider()
            draftItems.forEach { d ->
                Text("• ${d.localizedName(prefs.isArabic)} (${d.quantity} ${d.unit})")
            }
            val total = draftItems.sumOf { it.pricePaid ?: 0.0 }
            Button(
                onClick = { onCommit(store.ifBlank { "Market" }, draftItems.toList(), total) },
                enabled = draftItems.isNotEmpty(),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) { Text(strings.save) }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Suppress("DEPRECATION")
private fun decodeBitmapForOcr(context: android.content.Context, uri: Uri): Bitmap? = try {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val source = ImageDecoder.createSource(context.contentResolver, uri)
        ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
        }
    } else {
        MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
    }
} catch (_: Exception) {
    null
}
