package com.example.domain

import com.example.model.AppetiteLevel
import com.example.model.EventStyle
import com.example.model.LeftoverLevel
import com.example.model.MealLog
import com.example.model.QadrRecipe
import com.example.model.RecipeIngredient
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

enum class ConfidenceLevel { LOW, MEDIUM, HIGH }

data class ForecastIngredient(
    val nameAr: String,
    val nameEn: String,
    val baselineQty: Double,
    val recommendedQty: Double,
    val unit: String,
    val category: String
)

data class ForecastResult(
    val recipeTitleAr: String,
    val recipeTitleEn: String,
    val effectiveServings: Double,
    val householdAdjustmentPct: Int, // e.g. -12 means reduced 12%
    val confidenceLevel: ConfidenceLevel,
    val confidencePercent: Int,
    val basedOnMealsCount: Int,
    val explanationAr: String,
    val explanationEn: String,
    val ingredients: List<ForecastIngredient>
)

/**
 * Deterministic + Adaptive Meal-Quantity Forecasting Engine.
 * Adjusts base recipe portions by household demographics (adults, teens, children),
 * appetite, hospitality event style, safety margin, and learned MealLog leftover signals.
 */
object QuantityForecaster {

    fun forecast(
        recipe: QadrRecipe,
        adultsCount: Int,
        teensCount: Int,
        childrenCount: Int,
        appetite: AppetiteLevel,
        guestMode: Boolean,
        eventStyle: EventStyle,
        safetyMarginPct: Int,
        historicalLogs: List<MealLog>
    ): ForecastResult {
        val adultEquiv = adultsCount * 1.0 + teensCount * 1.15 + childrenCount * 0.60
        val appetiteMult = when (appetite) {
            AppetiteLevel.LIGHT -> 0.85
            AppetiteLevel.NORMAL -> 1.0
            AppetiteLevel.HEARTY -> 1.18
        }
        val eventMult = if (!guestMode) 1.0 else when (eventStyle) {
            EventStyle.FAMILY_DINNER -> 1.08
            EventStyle.BUFFET -> 1.15
            EventStyle.PLATED -> 1.0
        }
        val safetyMult = 1.0 + (safetyMarginPct.coerceIn(0, 35) / 100.0)

        // Adaptive household learning from MealLog leftover feedback
        val dishLogs = historicalLogs.filter { it.recipeId == recipe.id }
        val relevantLogs = if (dishLogs.isNotEmpty()) dishLogs else historicalLogs
        val learningMultiplier = computeLearningMultiplier(relevantLogs)
        val adjustmentPct = ((learningMultiplier - 1.0) * 100.0).roundToInt()

        val baseEffectivePeople = max(0.5, adultEquiv * appetiteMult * eventMult * safetyMult)
        val adaptedPeople = max(0.5, baseEffectivePeople * learningMultiplier)
        val baseRecipeServings = max(1, recipe.servings).toDouble()

        val scaledIngredients = recipe.ingredients.map { ing ->
            val rawBase = (ing.quantity / baseRecipeServings) * baseEffectivePeople
            val rawAdapted = (ing.quantity / baseRecipeServings) * adaptedPeople
            ForecastIngredient(
                nameAr = ing.nameAr,
                nameEn = ing.nameEn,
                baselineQty = UnitConverter.roundClean(rawBase),
                recommendedQty = UnitConverter.roundClean(rawAdapted),
                unit = ing.unit,
                category = ing.category
            )
        }

        val logCount = relevantLogs.size
        val (confLevel, confPct) = when {
            dishLogs.size >= 5 -> ConfidenceLevel.HIGH to minOf(95, 78 + dishLogs.size * 3)
            logCount >= 5 -> ConfidenceLevel.HIGH to minOf(90, 72 + logCount * 2)
            logCount >= 2 -> ConfidenceLevel.MEDIUM to (55 + logCount * 7)
            else -> ConfidenceLevel.LOW to 42
        }

        val (expAr, expEn) = buildExplanation(
            adultsCount = adultsCount,
            teensCount = teensCount,
            childrenCount = childrenCount,
            guestMode = guestMode,
            dishLogsCount = dishLogs.size,
            totalLogsCount = relevantLogs.size,
            adjustmentPct = adjustmentPct,
            safetyMarginPct = safetyMarginPct
        )

        return ForecastResult(
            recipeTitleAr = recipe.titleAr,
            recipeTitleEn = recipe.titleEn,
            effectiveServings = UnitConverter.roundClean(adaptedPeople),
            householdAdjustmentPct = adjustmentPct,
            confidenceLevel = confLevel,
            confidencePercent = confPct,
            basedOnMealsCount = logCount,
            explanationAr = expAr,
            explanationEn = expEn,
            ingredients = scaledIngredients
        )
    }

    private fun computeLearningMultiplier(logs: List<MealLog>): Double {
        if (logs.isEmpty()) return 1.0
        val sorted = logs.sortedByDescending { it.cookedEpochMs }.take(12)
        var weightedSum = 0.0
        var weightTotal = 0.0
        sorted.forEachIndexed { idx, log ->
            val weight = 1.0 / (1.0 + idx * 0.25)
            val signal = when (log.leftoverEnum()) {
                LeftoverLevel.NONE -> 1.06
                LeftoverLevel.LITTLE -> 1.00
                LeftoverLevel.MODERATE -> 0.92
                LeftoverLevel.A_LOT -> 0.85
            }
            weightedSum += signal * weight
            weightTotal += weight
        }
        return (weightedSum / weightTotal).coerceIn(0.75, 1.15)
    }

    private fun buildExplanation(
        adultsCount: Int,
        teensCount: Int,
        childrenCount: Int,
        guestMode: Boolean,
        dishLogsCount: Int,
        totalLogsCount: Int,
        adjustmentPct: Int,
        safetyMarginPct: Int
    ): Pair<String, String> {
        val peopleAr = buildString {
            append("$adultsCount بالغ")
            if (teensCount > 0) append("، $teensCount يافع")
            if (childrenCount > 0) append("، $childrenCount طفل")
            if (guestMode) append(" (بوضع الضيوف +$safetyMarginPct% أمان)")
        }
        val peopleEn = buildString {
            append("$adultsCount adults")
            if (teensCount > 0) append(", $teensCount teens")
            if (childrenCount > 0) append(", $childrenCount children")
            if (guestMode) append(" (Guest mode +$safetyMarginPct% margin)")
        }

        if (totalLogsCount == 0) {
            return "تقدير مبدئي لـ $peopleAr وفق حصص قياسية. سجّل تقييم الفائض بعد الوجبة لتتعلم أذواق منزلكم." to
                "Baseline estimate for $peopleEn using standard portions. Log leftover feedback after cooking so QADR adapts to your home."
        }

        val absAdj = abs(adjustmentPct)
        val sourceAr = if (dishLogsCount > 0) "$dishLogsCount وجبات مسجلة لهذا الطبق" else "$totalLogsCount وجبات سابقة في المنزل"
        val sourceEn = if (dishLogsCount > 0) "$dishLogsCount logged meals of this dish" else "$totalLogsCount household meals"

        val adjAr = when {
            adjustmentPct <= -3 -> "كان هناك فائض متكرر، لذا تم خفض المقادير بنسبة $absAdj%"
            adjustmentPct >= 3 -> "الوجبات السابقة انتهت بالكامل، لذا تم زيادة المقادير بنسبة $absAdj%"
            else -> "توازن الفائض كان مثالياً، لذا حُفظت المقادير كما هي"
        }
        val adjEn = when {
            adjustmentPct <= -3 -> "leftovers were frequently high, so quantities were reduced by $absAdj%"
            adjustmentPct >= 3 -> "plates were consistently cleared, so quantities were increased by $absAdj%"
            else -> "portion balance has been spot-on, keeping standard proportions"
        }

        return "بناءً على $sourceAr لـ $peopleAr: $adjAr." to
            "Based on $sourceEn for $peopleEn: $adjEn."
    }
}
