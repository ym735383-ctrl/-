package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TableView
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.export.ExportManager
import com.example.localization.FormatUtils
import com.example.model.Household
import com.example.model.ItemStatus
import com.example.model.PantryEvent
import com.example.model.PantryEventType
import com.example.model.PantryItem
import com.example.model.PurchaseRecord
import com.example.model.WasteReason
import com.example.ui.components.SavedBadge
import com.example.ui.theme.LocalDisplayPrefs
import com.example.ui.theme.LocalStrings

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InsightsScreen(
    household: Household,
    pantryItems: List<PantryItem>,
    events: List<PantryEvent>,
    purchases: List<PurchaseRecord>
) {
    val strings = LocalStrings.current
    val prefs = LocalDisplayPrefs.current
    val context = LocalContext.current

    val activeCount = remember(pantryItems) {
        pantryItems.count { it.statusEnum() == ItemStatus.ACTIVE && it.quantity > 0.0 }
    }
    val wasteEvents = remember(events) {
        events.filter { it.eventTypeEnum() == PantryEventType.DISCARD_WASTE }
    }
    val usedEvents = remember(events) {
        events.filter {
            it.eventTypeEnum() == PantryEventType.USE ||
                it.eventTypeEnum() == PantryEventType.COOK_DEDUCT ||
                it.eventTypeEnum() == PantryEventType.FINISH
        }
    }
    val wasteCost = remember(wasteEvents) { wasteEvents.sumOf { it.estimatedCost } }
    val totalSpent = remember(purchases) { purchases.sumOf { it.totalAmount } }
    val avgItemCost = remember(pantryItems) {
        pantryItems.mapNotNull { it.pricePaid }.average().takeIf { !it.isNaN() } ?: 10.0
    }
    val estimatedSaved = remember(usedEvents, avgItemCost) { usedEvents.size * avgItemCost * 0.35 }

    val wasteByReason = remember(wasteEvents) {
        WasteReason.entries.map { reason ->
            reason to wasteEvents.count { it.wasteReasonEnum() == reason }
        }
    }
    val maxReasonCount = (wasteByReason.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)

    val topWasteCategories = remember(wasteEvents) {
        wasteEvents.groupBy { it.category }.mapValues { it.value.size }.entries.sortedByDescending { it.value }.take(4)
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 820.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 88.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(strings.overviewTitle, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            }

            // KPI Grid
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiCard(
                        title = strings.savedThisMonth,
                        value = FormatUtils.formatCurrency(estimatedSaved, prefs.currency, prefs.isArabic, prefs.numeralStyle),
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                        accentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    KpiCard(
                        title = strings.spendingTrendTitle,
                        value = FormatUtils.formatCurrency(totalSpent, prefs.currency, prefs.isArabic, prefs.numeralStyle),
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.78f),
                        accentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiCard(
                        title = if (prefs.isArabic) "تكلفة الفاقد المسجل" else "Logged Waste Cost",
                        value = FormatUtils.formatCurrency(wasteCost, prefs.currency, prefs.isArabic, prefs.numeralStyle),
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.78f),
                        accentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    KpiCard(
                        title = if (prefs.isArabic) "أصناف مستهلكة بنجاح" else "Items Used / Rescued",
                        value = FormatUtils.formatDigits(usedEvents.size.toString(), prefs.numeralStyle),
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        accentColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Gentle Streak Card
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = MaterialTheme.shapes.large
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.Eco, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                            Column {
                                Text(strings.zeroWasteStreakTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    if (prefs.isArabic) "تقدّم هادئ دون ضغط — كل صنف يُستخدم يصنع فرقاً"
                                    else "Calm progress — every item used makes a difference",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        SavedBadge(
                            if (prefs.isArabic) "${household.zeroWasteStreakWeeks} أسابيع"
                            else "${household.zeroWasteStreakWeeks}w streak"
                        )
                    }
                }
            }

            // Waste Breakdown Custom Canvas Chart
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = MaterialTheme.shapes.large
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.AutoGraph, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Text(strings.wasteBreakdownTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }

                        if (wasteEvents.isEmpty()) {
                            Text(
                                if (prefs.isArabic) "لا توجد سجلات هدر حتى الآن — بداية رائعة!"
                                else "No discarded waste logged yet — great start!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            val barColor = MaterialTheme.colorScheme.secondary
                            val trackColor = MaterialTheme.colorScheme.surfaceVariant
                            wasteByReason.forEach { (reason, count) ->
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(FormatUtils.wasteReasonLabel(reason, prefs.isArabic), style = MaterialTheme.typography.bodyMedium)
                                        Text(FormatUtils.formatDigits(count.toString(), prefs.numeralStyle), fontWeight = FontWeight.Bold)
                                    }
                                    Canvas(modifier = Modifier.fillMaxWidth().height(12.dp)) {
                                        val ratio = (count.toFloat() / maxReasonCount.toFloat()).coerceIn(0f, 1f)
                                        drawRoundRect(
                                            color = trackColor,
                                            topLeft = Offset.Zero,
                                            size = size,
                                            cornerRadius = CornerRadius(12f, 12f)
                                        )
                                        if (ratio > 0f) {
                                            drawRoundRect(
                                                color = barColor,
                                                topLeft = Offset.Zero,
                                                size = Size(size.width * ratio, size.height),
                                                cornerRadius = CornerRadius(12f, 12f)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (topWasteCategories.isNotEmpty()) {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                topWasteCategories.forEach { (cat, cnt) ->
                                    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.small) {
                                        Text(
                                            text = "${FormatUtils.categoryLabel(cat, prefs.isArabic)}: ${FormatUtils.formatDigits(cnt.toString(), prefs.numeralStyle)}",
                                            style = MaterialTheme.typography.labelMedium,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Export Actions (JSON, CSV, Monthly Report)
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = MaterialTheme.shapes.large
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    val summary = ExportManager.buildMonthlySummaryText(
                                        household, activeCount, wasteCost, estimatedSaved, totalSpent, prefs.isArabic
                                    )
                                    ExportManager.shareText(context, strings.shareSummaryBtn, summary)
                                },
                                modifier = Modifier.height(48.dp).testTag("export_summary_button")
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.shareSummaryBtn)
                            }
                            FilledTonalButton(
                                onClick = {
                                    val json = ExportManager.buildJsonExport(household, pantryItems, events, purchases)
                                    ExportManager.shareText(context, "QADR JSON Export", json)
                                },
                                modifier = Modifier.height(48.dp).testTag("export_json_button")
                            ) {
                                Icon(Icons.Rounded.Code, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.exportJsonBtn)
                            }
                            OutlinedButton(
                                onClick = {
                                    val csv = ExportManager.buildCsvExport(pantryItems)
                                    ExportManager.shareText(context, "QADR CSV Export", csv)
                                },
                                modifier = Modifier.height(48.dp).testTag("export_csv_button")
                            ) {
                                Icon(Icons.Rounded.TableView, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.exportCsvBtn)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiCard(
    title: String,
    value: String,
    containerColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = MaterialTheme.shapes.large
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = accentColor)
        }
    }
}
