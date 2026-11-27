package com.example

import com.example.domain.ConfidenceLevel
import com.example.domain.ParsedIntentAction
import com.example.domain.QuantityForecaster
import com.example.domain.RecipeCatalog
import com.example.domain.RecipeMatcher
import com.example.domain.ShelfLifeCatalog
import com.example.domain.VoiceCommandParser
import com.example.model.AppetiteLevel
import com.example.model.EventStyle
import com.example.model.ItemStatus
import com.example.model.LeftoverLevel
import com.example.model.MealLog
import com.example.model.PantryItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QadrDomainEnginesTest {

    @Test
    fun shelfLifeCatalog_hasAtLeast150Entries_andBilingualSearchWorks() {
        assertTrue(ShelfLifeCatalog.entries.size >= 150)
        val arMatch = ShelfLifeCatalog.bestMatch("أرز بسمتي")
        val enMatch = ShelfLifeCatalog.bestMatch("Chicken Breast")
        assertNotNull(arMatch)
        assertNotNull(enMatch)
        assertEquals("GRAINS", arMatch!!.category)
        assertEquals("POULTRY", enMatch!!.category)
    }

    @Test
    fun recipeCatalog_has40PlusRecipes() {
        assertTrue(RecipeCatalog.builtInRecipes.size >= 40)
    }

    @Test
    fun quantityForecaster_adaptsDownwardAfterHighLeftoverHistory() {
        val kabsa = RecipeCatalog.builtInRecipes.first()
        val baseline = QuantityForecaster.forecast(
            recipe = kabsa,
            adultsCount = 2,
            teensCount = 0,
            childrenCount = 2,
            appetite = AppetiteLevel.NORMAL,
            guestMode = false,
            eventStyle = EventStyle.FAMILY_DINNER,
            safetyMarginPct = 0,
            historicalLogs = emptyList()
        )
        assertEquals(ConfidenceLevel.LOW, baseline.confidenceLevel)

        val logs = (1..6).map { i ->
            MealLog(
                id = "log_$i",
                recipeId = kabsa.id,
                leftoverLevel = LeftoverLevel.A_LOT.name,
                cookedEpochMs = 1_000_000L + i * 1000L
            )
        }
        val adapted = QuantityForecaster.forecast(
            recipe = kabsa,
            adultsCount = 2,
            teensCount = 0,
            childrenCount = 2,
            appetite = AppetiteLevel.NORMAL,
            guestMode = false,
            eventStyle = EventStyle.FAMILY_DINNER,
            safetyMarginPct = 0,
            historicalLogs = logs
        )

        assertEquals(ConfidenceLevel.HIGH, adapted.confidenceLevel)
        assertTrue(adapted.householdAdjustmentPct <= -10)
        assertTrue(adapted.ingredients.first().recommendedQty < baseline.ingredients.first().recommendedQty)
        assertTrue(adapted.explanationEn.contains("reduced"))
    }

    @Test
    fun recipeMatcher_deductsOldestExpiryFirst_FEFO() {
        val kabsa = RecipeCatalog.builtInRecipes.first()
        val firstIng = kabsa.ingredients.first()
        val now = System.currentTimeMillis()
        val olderBatch = PantryItem(
            id = "old_batch",
            nameAr = firstIng.nameAr,
            nameEn = firstIng.nameEn,
            quantity = 2.0,
            initialQuantity = 2.0,
            unit = firstIng.unit,
            expiryEpochMs = now + 2 * 86_400_000L,
            status = ItemStatus.ACTIVE.name
        )
        val newerBatch = PantryItem(
            id = "new_batch",
            nameAr = firstIng.nameAr,
            nameEn = firstIng.nameEn,
            quantity = 5.0,
            initialQuantity = 5.0,
            unit = firstIng.unit,
            expiryEpochMs = now + 100 * 86_400_000L,
            status = ItemStatus.ACTIVE.name
        )

        val plan = RecipeMatcher.buildFefoDeductionPlan(kabsa, listOf(newerBatch, olderBatch), kabsa.servings)
        val firstDeduct = plan.firstOrNull { it.pantryItem.nameEn == firstIng.nameEn }
        assertNotNull(firstDeduct)
        assertEquals("old_batch", firstDeduct!!.pantryItem.id)
    }

    @Test
    fun voiceCommandParser_parsesArabicAndEnglishCommands() {
        val arCmd = VoiceCommandParser.parse("أضف ٢ كيلو أرز بسمتي")
        assertNotNull(arCmd)
        assertEquals(ParsedIntentAction.ADD, arCmd!!.action)
        assertEquals(2.0, arCmd.quantity, 0.01)
        assertEquals("kg", arCmd.unit)
        assertEquals("Basmati Rice", arCmd.nameEn)

        val enUseCmd = VoiceCommandParser.parse("Used 500 g Chicken Breast")
        assertNotNull(enUseCmd)
        assertEquals(ParsedIntentAction.USE, enUseCmd!!.action)
        assertEquals(500.0, enUseCmd.quantity, 0.01)
        assertEquals("g", enUseCmd.unit)
    }
}
