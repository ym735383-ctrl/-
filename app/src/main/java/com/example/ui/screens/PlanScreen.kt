package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.FefoDeductionPlanItem
import com.example.domain.RecipeAvailability
import com.example.domain.RecipeMatcher
import com.example.domain.UnitConverter
import com.example.localization.FormatUtils
import com.example.model.AppetiteLevel
import com.example.model.Household
import com.example.model.LeftoverLevel
import com.example.model.MealLog
import com.example.model.MealPlanEntry
import com.example.model.MealSlot
import com.example.model.PantryItem
import com.example.model.QadrRecipe
import com.example.model.RecipeIngredient
import com.example.model.UiState
import com.example.ui.theme.LocalDisplayPrefs
import com.example.ui.theme.LocalStrings

@Composable
fun PlanScreen(
    household: Household,
    recipes: List<QadrRecipe>,
    pantryItems: List<PantryItem>,
    mealPlans: List<MealPlanEntry>,
    mealLogs: List<MealLog>,
    canEdit: Boolean,
    initialSubTab: Int = 0,
    preselectedRecipeId: String? = null,
    parsedRecipeState: UiState<QadrRecipe>?,
    onClearExternalSelection: () -> Unit,
    onAddMissingToShopping: (RecipeAvailability) -> Unit,
    onCookWithFefo: (QadrRecipe, List<FefoDeductionPlanItem>, Int, Int, Int, AppetiteLevel, Boolean, LeftoverLevel) -> Unit,
    onSaveCustomRecipe: (QadrRecipe) -> Unit,
    onParseRecipeText: (String) -> Unit,
    onClearParsedRecipe: () -> Unit,
    onAssignMealPlan: (String, MealSlot, QadrRecipe, Int) -> Unit,
    onRemoveMealPlan: (String) -> Unit,
    onGenerateWeekShopping: () -> Unit,
    onLogMealFeedback: (QadrRecipe, Int, Int, Int, AppetiteLevel, Boolean, LeftoverLevel) -> Unit
) {
    val strings = LocalStrings.current
    var subTab by remember { mutableIntStateOf(initialSubTab) }

    LaunchedEffect(initialSubTab) {
        subTab = initialSubTab
    }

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
                    shape = SegmentedButtonDefaults.itemShape(0, 3),
                    modifier = Modifier.testTag("plan_tab_recipes")
                ) { Text(strings.tabRecipes, maxLines = 1) }
                SegmentedButton(
                    selected = subTab == 1,
                    onClick = { subTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(1, 3),
                    modifier = Modifier.testTag("plan_tab_forecast")
                ) { Text(strings.tabForecast, maxLines = 1) }
                SegmentedButton(
                    selected = subTab == 2,
                    onClick = { subTab = 2 },
                    shape = SegmentedButtonDefaults.itemShape(2, 3),
                    modifier = Modifier.testTag("plan_tab_weekly")
                ) { Text(strings.tabWeeklyPlan, maxLines = 1) }
            }

            when (subTab) {
                0 -> RecipesTab(
                    household = household,
                    recipes = recipes,
                    pantryItems = pantryItems,
                    canEdit = canEdit,
                    preselectedRecipeId = preselectedRecipeId,
                    parsedRecipeState = parsedRecipeState,
                    onClearExternalSelection = onClearExternalSelection,
                    onAddMissingToShopping = onAddMissingToShopping,
                    onCookWithFefo = onCookWithFefo,
                    onSaveCustomRecipe = onSaveCustomRecipe,
                    onParseRecipeText = onParseRecipeText,
                    onClearParsedRecipe = onClearParsedRecipe
                )
                1 -> ForecastTab(
                    household = household,
                    recipes = recipes,
                    mealLogs = mealLogs,
                    canEdit = canEdit,
                    onLogMealFeedback = onLogMealFeedback
                )
                else -> WeeklyPlanTab(
                    recipes = recipes,
                    mealPlans = mealPlans,
                    canEdit = canEdit,
                    onAssignMeal = onAssignMealPlan,
                    onRemoveMeal = onRemoveMealPlan,
                    onGenerateShoppingList = onGenerateWeekShopping
                )
            }
        }
    }
}

@Composable
private fun RecipesTab(
    household: Household,
    recipes: List<QadrRecipe>,
    pantryItems: List<PantryItem>,
    canEdit: Boolean,
    preselectedRecipeId: String?,
    parsedRecipeState: UiState<QadrRecipe>?,
    onClearExternalSelection: () -> Unit,
    onAddMissingToShopping: (RecipeAvailability) -> Unit,
    onCookWithFefo: (QadrRecipe, List<FefoDeductionPlanItem>, Int, Int, Int, AppetiteLevel, Boolean, LeftoverLevel) -> Unit,
    onSaveCustomRecipe: (QadrRecipe) -> Unit,
    onParseRecipeText: (String) -> Unit,
    onClearParsedRecipe: () -> Unit
) {
    val strings = LocalStrings.current
    val prefs = LocalDisplayPrefs.current
    var search by remember { mutableStateOf("") }
    var tagFilter by remember { mutableStateOf("ALL") }
    var selectedRecipe by remember { mutableStateOf<QadrRecipe?>(null) }
    var showImportSheet by remember { mutableStateOf(false) }

    LaunchedEffect(preselectedRecipeId, recipes) {
        if (!preselectedRecipeId.isNullOrBlank()) {
            selectedRecipe = recipes.firstOrNull { it.id == preselectedRecipeId }
            onClearExternalSelection()
        }
    }

    val ranked = remember(recipes, pantryItems, search, tagFilter) {
        val q = UnitConverter.normalizeText(search)
        recipes.filter { r ->
            val qMatch = q.isBlank() ||
                UnitConverter.normalizeText(r.titleAr).contains(q) ||
                UnitConverter.normalizeText(r.titleEn).contains(q) ||
                UnitConverter.normalizeText(r.cuisine).contains(q)
            val tMatch = when (tagFilter) {
                "ALL" -> true
                "QUICK" -> r.prepMinutes <= 25 || "QUICK" in r.tags
                else -> tagFilter in r.tags
            }
            qMatch && tMatch
        }.map { RecipeMatcher.evaluateRecipe(it, pantryItems, it.servings) }
            .sortedByDescending { it.usesExpiringCount * 35 + it.coveragePercent }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text(strings.searchRecipesHint, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("recipes_search_input")
            )
            if (canEdit) {
                FilledTonalButton(
                    onClick = { showImportSheet = true },
                    modifier = Modifier.height(52.dp).testTag("import_recipe_button")
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(strings.newRecipeBtn)
                }
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val tags = listOf(
                "ALL" to strings.allFilter,
                "QUICK" to (if (prefs.isArabic) "سريعة" else "Quick"),
                "VEGETARIAN" to (if (prefs.isArabic) "نباتي" else "Vegetarian"),
                "KID_FRIENDLY" to (if (prefs.isArabic) "للأطفال" else "Kid-friendly"),
                "HALAL" to (if (prefs.isArabic) "حلال" else "Halal")
            )
            items(tags) { (code, label) ->
                FilterChip(selected = tagFilter == code, onClick = { tagFilter = code }, label = { Text(label) })
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp, 4.dp, 16.dp, 88.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(ranked, key = { it.recipe.id }) { avail ->
                Card(
                    onClick = { selectedRecipe = avail.recipe },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = MaterialTheme.shapes.large
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(avail.recipe.localizedTitle(prefs.isArabic), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    "${if (prefs.isArabic) avail.recipe.cuisineAr else avail.recipe.cuisine} • ${FormatUtils.formatDigits(avail.recipe.prepMinutes.toString(), prefs.numeralStyle)} min",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                color = if (avail.coveragePercent >= 75) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                                shape = MaterialTheme.shapes.small
                            ) {
                                Text(
                                    text = "${FormatUtils.formatDigits("${avail.coveragePercent}%", prefs.numeralStyle)} ${strings.ingredientsAvailablePct}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        LinearProgressIndicator(
                            progress = { (avail.coveragePercent / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }

    selectedRecipe?.let { recipe ->
        RecipeDetailSheet(
            household = household,
            recipe = recipe,
            pantryItems = pantryItems,
            canEdit = canEdit,
            onDismiss = { selectedRecipe = null },
            onAddMissingToShopping = onAddMissingToShopping,
            onCookWithFefo = { deductions, servings, leftover ->
                onCookWithFefo(
                    recipe, deductions, household.adultCount.toInt(), 0,
                    household.childCount.toInt(), AppetiteLevel.NORMAL, false, leftover
                )
                selectedRecipe = null
            }
        )
    }

    if (showImportSheet) {
        ImportOrCreateRecipeSheet(
            parsedRecipeState = parsedRecipeState,
            onParseText = onParseRecipeText,
            onClearParsed = onClearParsedRecipe,
            onSaveRecipe = { r ->
                onSaveCustomRecipe(r)
                showImportSheet = false
            },
            onDismiss = {
                onClearParsedRecipe()
                showImportSheet = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RecipeDetailSheet(
    household: Household,
    recipe: QadrRecipe,
    pantryItems: List<PantryItem>,
    canEdit: Boolean,
    onDismiss: () -> Unit,
    onAddMissingToShopping: (RecipeAvailability) -> Unit,
    onCookWithFefo: (List<FefoDeductionPlanItem>, Int, LeftoverLevel) -> Unit
) {
    BackHandler(onBack = onDismiss)
    val strings = LocalStrings.current
    val prefs = LocalDisplayPrefs.current
    var targetServings by remember(recipe.id) { mutableIntStateOf(recipe.servings) }
    var showCookConfirm by remember { mutableStateOf(false) }

    val avail = remember(recipe, pantryItems, targetServings) {
        RecipeMatcher.evaluateRecipe(recipe, pantryItems, targetServings)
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
            Text(recipe.localizedTitle(prefs.isArabic), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                Text("${FormatUtils.formatDigits(recipe.prepMinutes.toString(), prefs.numeralStyle)} min")
                Text("•")
                Text("${strings.estimateNutritionLabel}: ~${FormatUtils.formatDigits(recipe.caloriesPerServing.toString(), prefs.numeralStyle)} kcal")
            }

            StepperTile(strings.servingsLabel, targetServings, 1, { targetServings = it }, Modifier.fillMaxWidth())

            avail.statuses.forEach { st ->
                Surface(
                    color = if (st.available) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                    else MaterialTheme.colorScheme.surfaceVariant,
                    shape = MaterialTheme.shapes.medium
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(if (prefs.isArabic) st.ingredient.nameAr else st.ingredient.nameEn, fontWeight = FontWeight.Medium)
                            Text(
                                "${FormatUtils.formatNumber(st.neededQty, prefs.numeralStyle)} ${UnitConverter.unitLabel(st.ingredient.unit, prefs.isArabic)}",
                                color = if (st.available) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (!st.available && (st.substitutionAr != null || st.substitutionEn != null)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Rounded.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.secondary)
                                Text(
                                    "${strings.substitutionsLabel}: ${if (prefs.isArabic) st.substitutionAr else st.substitutionEn}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }
            }

            if (canEdit && avail.missingIngredients.isNotEmpty()) {
                OutlinedButton(
                    onClick = { onAddMissingToShopping(avail) },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Rounded.ShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("${strings.addMissingToList} (${avail.missingIngredients.size})")
                }
            }

            HorizontalDivider()
            val steps = if (prefs.isArabic) recipe.stepsAr else recipe.stepsEn
            steps.forEachIndexed { idx, step ->
                Text("${FormatUtils.formatDigits((idx + 1).toString(), prefs.numeralStyle)}. $step", style = MaterialTheme.typography.bodyMedium)
            }

            if (canEdit) {
                Button(
                    onClick = { showCookConfirm = true },
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("cook_recipe_button")
                ) {
                    Icon(Icons.Rounded.Restaurant, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.cookThisBtn)
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    if (showCookConfirm) {
        val deductions = remember(recipe, pantryItems, targetServings) {
            RecipeMatcher.buildFefoDeductionPlan(recipe, pantryItems, targetServings)
        }
        var leftover by remember { mutableStateOf(LeftoverLevel.LITTLE) }
        AlertDialog(
            onDismissRequest = { showCookConfirm = false },
            title = { Text(strings.cookThisBtn) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(strings.confirmCookFefo, style = MaterialTheme.typography.bodyMedium)
                    deductions.forEach { d ->
                        Text(
                            "• ${d.pantryItem.localizedName(prefs.isArabic)}: -${FormatUtils.formatNumber(d.deductQty, prefs.numeralStyle)} ${UnitConverter.unitLabel(d.unit, prefs.isArabic)}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    HorizontalDivider()
                    Text(strings.leftoverQuestion, style = MaterialTheme.typography.labelLarge)
                    LeftoverLevel.entries.forEach { lvl ->
                        FilterChip(
                            selected = leftover == lvl,
                            onClick = { leftover = lvl },
                            label = { Text(FormatUtils.leftoverLabel(lvl, prefs.isArabic)) }
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    showCookConfirm = false
                    onCookWithFefo(deductions, targetServings, leftover)
                }) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(strings.confirm)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCookConfirm = false }) { Text(strings.cancel) }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ImportOrCreateRecipeSheet(
    parsedRecipeState: UiState<QadrRecipe>?,
    onParseText: (String) -> Unit,
    onClearParsed: () -> Unit,
    onSaveRecipe: (QadrRecipe) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    val strings = LocalStrings.current
    val prefs = LocalDisplayPrefs.current

    var rawText by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var servings by remember { mutableIntStateOf(4) }
    var prepMin by remember { mutableIntStateOf(30) }
    var manualIngName by remember { mutableStateOf("") }
    var manualIngQty by remember { mutableStateOf("1") }
    var parsedPreview by remember { mutableStateOf<QadrRecipe?>(null) }

    LaunchedEffect(parsedRecipeState) {
        if (parsedRecipeState is UiState.Success) {
            val r = parsedRecipeState.data
            parsedPreview = r
            title = r.localizedTitle(prefs.isArabic)
            servings = r.servings
            prepMin = r.prepMinutes
        }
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
            Text(strings.importRecipeText, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = rawText,
                onValueChange = { rawText = it },
                placeholder = { Text(strings.pasteRecipeHint) },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
            FilledTonalButton(
                onClick = { onParseText(rawText) },
                enabled = rawText.isNotBlank() && parsedRecipeState !is UiState.Loading,
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                if (parsedRecipeState is UiState.Loading) {
                    CircularProgressIndicator(Modifier.size(18.dp))
                } else {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.parseWithGemini)
                }
            }

            if (parsedRecipeState is UiState.Error) {
                Text(parsedRecipeState.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            HorizontalDivider()
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(strings.itemNameLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            if (parsedPreview == null) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = manualIngName,
                        onValueChange = { manualIngName = it },
                        label = { Text(strings.missingItemsLabel) },
                        modifier = Modifier.weight(2f)
                    )
                    OutlinedTextField(
                        value = manualIngQty,
                        onValueChange = { manualIngQty = it },
                        label = { Text(strings.quantityLabel) },
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                Text(
                    "${parsedPreview!!.ingredients.size} ${strings.ingredientsAvailablePct}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Button(
                onClick = {
                    val base = parsedPreview
                    val finalRecipe = base?.copy(
                        titleAr = if (prefs.isArabic) title.ifBlank { base.titleAr } else base.titleAr,
                        titleEn = if (!prefs.isArabic) title.ifBlank { base.titleEn } else base.titleEn
                    ) ?: QadrRecipe(
                        id = "custom_${System.currentTimeMillis()}",
                        titleAr = title,
                        titleEn = title,
                        cuisine = "Home",
                        cuisineAr = "منزلي",
                        servings = servings,
                        prepMinutes = prepMin,
                        tags = listOf("HALAL"),
                        allergens = emptyList(),
                        ingredients = listOf(
                            RecipeIngredient(
                                nameEn = manualIngName.ifBlank { "Mixed Ingredients" },
                                nameAr = manualIngName.ifBlank { "مكونات متنوعة" },
                                quantity = manualIngQty.toDoubleOrNull() ?: 1.0,
                                unit = "kg",
                                category = "OTHER"
                            )
                        ),
                        stepsAr = listOf("تُحضر المكونات وتُطهى حسب الذوق."),
                        stepsEn = listOf("Prepare ingredients and cook to taste."),
                        caloriesPerServing = 350,
                        isCustom = true
                    )
                    onClearParsed()
                    onSaveRecipe(finalRecipe)
                },
                enabled = title.isNotBlank(),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text(strings.save)
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
