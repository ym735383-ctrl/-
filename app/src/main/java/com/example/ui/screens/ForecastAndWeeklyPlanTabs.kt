package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.ConfidenceLevel
import com.example.domain.QuantityForecaster
import com.example.domain.UnitConverter
import com.example.localization.FormatUtils
import com.example.model.AppetiteLevel
import com.example.model.EventStyle
import com.example.model.Household
import com.example.model.LeftoverLevel
import com.example.model.MealLog
import com.example.model.MealPlanEntry
import com.example.model.MealSlot
import com.example.model.QadrRecipe
import com.example.ui.theme.LocalDisplayPrefs
import com.example.ui.theme.LocalStrings
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ForecastTab(
    household: Household,
    recipes: List<QadrRecipe>,
    mealLogs: List<MealLog>,
    canEdit: Boolean,
    onLogMealFeedback: (
        recipe: QadrRecipe,
        adults: Int,
        teens: Int,
        children: Int,
        appetite: AppetiteLevel,
        guestMode: Boolean,
        leftover: LeftoverLevel
    ) -> Unit
) {
    val strings = LocalStrings.current
    val prefs = LocalDisplayPrefs.current

    var selectedRecipe by remember(recipes) { mutableStateOf(recipes.first()) }
    var adults by remember(household.id) { mutableIntStateOf(household.adultCount.toInt().coerceAtLeast(1)) }
    var teens by remember { mutableIntStateOf(0) }
    var children by remember(household.id) { mutableIntStateOf(household.childCount.toInt()) }
    var appetite by remember { mutableStateOf(AppetiteLevel.NORMAL) }
    var guestMode by remember { mutableStateOf(false) }
    var eventStyle by remember { mutableStateOf(EventStyle.FAMILY_DINNER) }
    var safetyMarginPct by remember { mutableIntStateOf(10) }

    val forecast = remember(
        selectedRecipe, adults, teens, children, appetite, guestMode, eventStyle, safetyMarginPct, mealLogs
    ) {
        QuantityForecaster.forecast(
            recipe = selectedRecipe,
            adultsCount = adults,
            teensCount = teens,
            childrenCount = children,
            appetite = appetite,
            guestMode = guestMode,
            eventStyle = eventStyle,
            safetyMarginPct = if (guestMode) safetyMarginPct else 0,
            historicalLogs = mealLogs
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 88.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(strings.forecastTitle, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }

        // Dish selector
        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                recipes.take(10).forEach { r ->
                    FilterChip(
                        selected = selectedRecipe.id == r.id,
                        onClick = { selectedRecipe = r },
                        label = { Text(r.localizedTitle(prefs.isArabic)) }
                    )
                }
            }
        }

        // People steppers
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StepperTile(strings.adultsLabel, adults, 1, { adults = it }, Modifier.weight(1f))
                StepperTile(strings.teensLabel, teens, 0, { teens = it }, Modifier.weight(1f))
                StepperTile(strings.childrenLabel, children, 0, { children = it }, Modifier.weight(1f))
            }
        }

        // Appetite & Guest / Event Mode
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.large
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(strings.appetiteLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppetiteLevel.entries.forEach { lvl ->
                            FilterChip(
                                selected = appetite == lvl,
                                onClick = { appetite = lvl },
                                label = { Text(FormatUtils.appetiteLabel(lvl, prefs.isArabic)) }
                            )
                        }
                    }

                    HorizontalDivider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Groups, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(strings.guestModeToggle, style = MaterialTheme.typography.titleSmall)
                        }
                        Switch(checked = guestMode, onCheckedChange = { guestMode = it })
                    }

                    if (guestMode) {
                        Text(strings.eventStyleLabel, style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            EventStyle.entries.forEach { st ->
                                FilterChip(
                                    selected = eventStyle == st,
                                    onClick = { eventStyle = st },
                                    label = { Text(FormatUtils.eventStyleLabel(st, prefs.isArabic)) }
                                )
                            }
                        }
                        Text(
                            "${strings.safetyMarginLabel}: ${FormatUtils.formatDigits("$safetyMarginPct%", prefs.numeralStyle)}",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Slider(
                            value = safetyMarginPct.toFloat(),
                            onValueChange = { safetyMarginPct = it.roundToInt() },
                            valueRange = 0f..30f
                        )
                    }
                }
            }
        }

        // Forecast Result + Confidence + Why Explanation
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
                shape = MaterialTheme.shapes.large
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Calculate, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = if (prefs.isArabic) forecast.recipeTitleAr else forecast.recipeTitleEn,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        val confColor = when (forecast.confidenceLevel) {
                            ConfidenceLevel.HIGH -> MaterialTheme.colorScheme.primary
                            ConfidenceLevel.MEDIUM -> MaterialTheme.colorScheme.secondary
                            ConfidenceLevel.LOW -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                        Surface(color = confColor.copy(alpha = 0.16f), shape = MaterialTheme.shapes.small) {
                            Text(
                                text = "${strings.confidenceLabel} ${FormatUtils.formatDigits("${forecast.confidencePercent}%", prefs.numeralStyle)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = confColor,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Surface(color = MaterialTheme.colorScheme.surface, shape = MaterialTheme.shapes.medium) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Text(
                                text = if (prefs.isArabic) forecast.explanationAr else forecast.explanationEn,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }

                    forecast.ingredients.forEach { ing ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(if (prefs.isArabic) ing.nameAr else ing.nameEn, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                text = "${FormatUtils.formatNumber(ing.recommendedQty, prefs.numeralStyle)} ${UnitConverter.unitLabel(ing.unit, prefs.isArabic)}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // 1-Tap Post-Meal Leftover Feedback Loop
        if (canEdit) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = MaterialTheme.shapes.large
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Text(strings.logMealFeedbackTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Text(strings.leftoverQuestion, style = MaterialTheme.typography.bodyMedium)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            LeftoverLevel.entries.forEach { lvl ->
                                FilledTonalButton(
                                    onClick = {
                                        onLogMealFeedback(selectedRecipe, adults, teens, children, appetite, guestMode, lvl)
                                    },
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text(FormatUtils.leftoverLabel(lvl, prefs.isArabic))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeeklyPlanTab(
    recipes: List<QadrRecipe>,
    mealPlans: List<MealPlanEntry>,
    canEdit: Boolean,
    onAssignMeal: (dayKey: String, slot: MealSlot, recipe: QadrRecipe, servings: Int) -> Unit,
    onRemoveMeal: (String) -> Unit,
    onGenerateShoppingList: () -> Unit
) {
    val strings = LocalStrings.current
    val prefs = LocalDisplayPrefs.current

    val next7Days = remember(prefs.isArabic) {
        val cal = Calendar.getInstance()
        val keyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val dispFmt = SimpleDateFormat("EEE d MMM", if (prefs.isArabic) Locale("ar") else Locale.ENGLISH)
        (0 until 7).map { offset ->
            val c = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, offset) }
            keyFmt.format(c.time) to FormatUtils.formatDigits(dispFmt.format(c.time), prefs.numeralStyle)
        }
    }

    var pickTarget by remember { mutableStateOf<Pair<String, MealSlot>?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 88.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(strings.weeklyPlanTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                if (canEdit) {
                    Button(
                        onClick = onGenerateShoppingList,
                        modifier = Modifier.height(48.dp).testTag("weekly_plan_generate_shop")
                    ) {
                        Icon(Icons.Rounded.ShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.generateWeekShoppingList)
                    }
                }
            }
        }

        items(next7Days, key = { it.first }) { (dayKey, dayLabel) ->
            val dayEntries = mealPlans.filter { it.dayKey == dayKey }
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.large
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(dayLabel, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    listOf(MealSlot.BREAKFAST, MealSlot.LUNCH, MealSlot.DINNER).forEach { slot ->
                        val entry = dayEntries.firstOrNull { it.slotEnum() == slot }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    FormatUtils.mealSlotLabel(slot, prefs.isArabic),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = entry?.let { if (prefs.isArabic) it.recipeTitleAr else it.recipeTitleEn } ?: "—",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                            if (canEdit) {
                                if (entry != null) {
                                    IconButton(onClick = { onRemoveMeal(entry.id) }, modifier = Modifier.size(48.dp)) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = strings.deleteAction, tint = MaterialTheme.colorScheme.error)
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = { pickTarget = dayKey to slot },
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(strings.assignRecipe)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    pickTarget?.let { (dayKey, slot) ->
        BackHandler { pickTarget = null }
        ModalBottomSheet(
            onDismissRequest = { pickTarget = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "${strings.assignRecipe} • ${FormatUtils.mealSlotLabel(slot, prefs.isArabic)}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                recipes.forEach { recipe ->
                    Surface(
                        onClick = {
                            onAssignMeal(dayKey, slot, recipe, recipe.servings)
                            pickTarget = null
                        },
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(recipe.localizedTitle(prefs.isArabic), style = MaterialTheme.typography.titleMedium)
                                Text(
                                    if (prefs.isArabic) recipe.cuisineAr else recipe.cuisine,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text("${FormatUtils.formatDigits(recipe.servings.toString(), prefs.numeralStyle)} ${strings.servingsLabel}")
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
