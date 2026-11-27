package com.example.domain

import com.example.model.ExpiryState
import com.example.model.ItemStatus
import com.example.model.PantryItem
import com.example.model.QadrRecipe
import com.example.model.RecipeIngredient

data class IngredientMatchStatus(
    val ingredient: RecipeIngredient,
    val neededQty: Double,
    val availableInPantryQty: Double,
    val matchedPantryItem: PantryItem?,
    val available: Boolean,
    val substitutionAr: String?,
    val substitutionEn: String?
)

data class RecipeAvailability(
    val recipe: QadrRecipe,
    val coveragePercent: Int,
    val usesExpiringCount: Int,
    val statuses: List<IngredientMatchStatus>,
    val missingIngredients: List<IngredientMatchStatus>,
    val reasonAr: String,
    val reasonEn: String
)

data class FefoDeductionPlanItem(
    val pantryItem: PantryItem,
    val deductQty: Double,
    val unit: String,
    val remainingAfter: Double
)

object RecipeMatcher {

    fun evaluateRecipe(
        recipe: QadrRecipe,
        pantryItems: List<PantryItem>,
        targetServings: Int = recipe.servings,
        alertDays: Int = 3
    ): RecipeAvailability {
        val active = pantryItems.filter { it.statusEnum() == ItemStatus.ACTIVE && it.quantity > 0.0 }
        val scale = targetServings.coerceAtLeast(1).toDouble() / recipe.servings.coerceAtLeast(1).toDouble()

        var matchedCount = 0
        var expiringUsed = 0
        val statuses = recipe.ingredients.map { ing ->
            val needed = UnitConverter.roundClean(ing.quantity * scale)
            val candidates = findMatchingPantryItems(ing, active)
                .sortedBy { it.expiryEpochMs ?: Long.MAX_VALUE } // FEFO order
            val primary = candidates.firstOrNull()
            var totalConverted = 0.0
            for (cand in candidates) {
                val conv = UnitConverter.convert(cand.quantity, cand.unit, ing.unit, ing.nameEn)
                    ?: if (cand.unit == ing.unit) cand.quantity else 0.0
                totalConverted += conv
            }
            val isAvail = totalConverted >= needed * 0.85 || (candidates.isNotEmpty() && totalConverted > 0.0 && needed <= 0.1)
            if (isAvail) matchedCount++
            if (candidates.any {
                    val state = it.expiryState(alertDays)
                    state == ExpiryState.USE_SOON || state == ExpiryState.EXPIRES_TODAY
                }) {
                expiringUsed++
            }
            val sub = if (!isAvail) SubstitutionCatalog.findFor(ing.nameEn) else null
            IngredientMatchStatus(
                ingredient = ing,
                neededQty = needed,
                availableInPantryQty = UnitConverter.roundClean(totalConverted),
                matchedPantryItem = primary,
                available = isAvail,
                substitutionAr = sub?.first,
                substitutionEn = sub?.second
            )
        }

        val pct = if (recipe.ingredients.isEmpty()) 100 else ((matchedCount.toDouble() / recipe.ingredients.size) * 100).toInt()
        val missing = statuses.filter { !it.available }

        val reasonAr = when {
            expiringUsed > 0 -> "تستفيد من $expiringUsed مكونات قريبة الانتهاء وتتوفر بنسبة $pct%"
            pct >= 80 -> "متوفرة في مطبخك بنسبة $pct% — جاهزة للطهي سريعاً"
            else -> "متوفرة بنسبة $pct% — تحتاج ${missing.size} مكونات إضافية"
        }
        val reasonEn = when {
            expiringUsed > 0 -> "Uses $expiringUsed expiring items and matches $pct% of your pantry"
            pct >= 80 -> "$pct% of ingredients are already in your pantry"
            else -> "$pct% on hand — ${missing.size} missing items"
        }

        return RecipeAvailability(
            recipe = recipe,
            coveragePercent = pct,
            usesExpiringCount = expiringUsed,
            statuses = statuses,
            missingIngredients = missing,
            reasonAr = reasonAr,
            reasonEn = reasonEn
        )
    }

    /**
     * Ranks recipes deterministically by:
     * 1) Expiring items rescued, 2) Pantry ingredient coverage %, 3) Favorite boost.
     */
    fun rankTodaysSuggestions(
        recipes: List<QadrRecipe>,
        pantryItems: List<PantryItem>,
        alertDays: Int = 3
    ): List<RecipeAvailability> {
        return recipes
            .map { evaluateRecipe(it, pantryItems, it.servings, alertDays) }
            .sortedByDescending { avail ->
                avail.usesExpiringCount * 40 + avail.coveragePercent + (if (avail.recipe.favorite) 10 else 0)
            }
    }

    /**
     * Plans ingredient deductions from active inventory sorted oldest-expiry-first (FEFO).
     */
    fun buildFefoDeductionPlan(
        recipe: QadrRecipe,
        pantryItems: List<PantryItem>,
        targetServings: Int
    ): List<FefoDeductionPlanItem> {
        val active = pantryItems.filter { it.statusEnum() == ItemStatus.ACTIVE && it.quantity > 0.0 }
        val scale = targetServings.coerceAtLeast(1).toDouble() / recipe.servings.coerceAtLeast(1).toDouble()
        val deductions = mutableListOf<FefoDeductionPlanItem>()
        val usedIds = mutableSetOf<String>()

        for (ing in recipe.ingredients) {
            var remainingNeededInRecipeUnit = ing.quantity * scale
            val candidates = findMatchingPantryItems(ing, active)
                .filter { it.id !in usedIds }
                .sortedBy { it.expiryEpochMs ?: Long.MAX_VALUE } // FEFO

            for (cand in candidates) {
                if (remainingNeededInRecipeUnit <= 0.001) break
                val neededInCandUnit = UnitConverter.convert(
                    remainingNeededInRecipeUnit,
                    ing.unit,
                    cand.unit,
                    ing.nameEn
                ) ?: if (cand.unit == ing.unit) remainingNeededInRecipeUnit else continue

                val take = minOf(cand.quantity, UnitConverter.roundClean(neededInCandUnit))
                if (take > 0.0) {
                    usedIds.add(cand.id)
                    deductions.add(
                        FefoDeductionPlanItem(
                            pantryItem = cand,
                            deductQty = take,
                            unit = cand.unit,
                            remainingAfter = UnitConverter.roundClean(maxOf(0.0, cand.quantity - take))
                        )
                    )
                    val takenInRecipeUnit = UnitConverter.convert(take, cand.unit, ing.unit, ing.nameEn) ?: take
                    remainingNeededInRecipeUnit -= takenInRecipeUnit
                }
            }
        }
        return deductions
    }

    private fun findMatchingPantryItems(ing: RecipeIngredient, pantry: List<PantryItem>): List<PantryItem> {
        val normEn = UnitConverter.normalizeText(ing.nameEn)
        val normAr = UnitConverter.normalizeText(ing.nameAr)
        val tokensEn = normEn.split(" ").filter { it.length >= 3 }
        val tokensAr = normAr.split(" ").filter { it.length >= 2 }

        return pantry.filter { item ->
            val pEn = UnitConverter.normalizeText(item.nameEn)
            val pAr = UnitConverter.normalizeText(item.nameAr)
            pEn == normEn || pAr == normAr ||
                pEn.contains(normEn) || normEn.contains(pEn) ||
                pAr.contains(normAr) || normAr.contains(pAr) ||
                (tokensEn.isNotEmpty() && tokensEn.all { pEn.contains(it) }) ||
                (tokensAr.isNotEmpty() && tokensAr.all { pAr.contains(it) })
        }
    }
}
