package com.example

import com.example.domain.LeftoverReuseCatalog
import com.example.domain.SubstitutionCatalog
import com.example.localization.FormatUtils
import com.example.model.ExpiryState
import com.example.model.NumeralStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FormatUtilsTest {

    @Test
    fun arabicPlurals_handleZeroOneTwoFewMany() {
        assertEquals("لا توجد أصناف", FormatUtils.pluralItems(0, true, NumeralStyle.WESTERN))
        assertEquals("صنف واحد", FormatUtils.pluralItems(1, true, NumeralStyle.WESTERN))
        assertEquals("صنفان", FormatUtils.pluralItems(2, true, NumeralStyle.WESTERN))
        assertEquals("5 أصناف", FormatUtils.pluralItems(5, true, NumeralStyle.WESTERN))
        assertEquals("14 صنفاً", FormatUtils.pluralItems(14, true, NumeralStyle.WESTERN))
        assertEquals("5 items", FormatUtils.pluralItems(5, false, NumeralStyle.WESTERN))
    }

    @Test
    fun numeralsToggle_convertsWesternAndEasternDigits() {
        assertEquals("25.5", FormatUtils.formatNumber(25.5, NumeralStyle.WESTERN))
        assertEquals("٢٥.٥", FormatUtils.formatNumber(25.5, NumeralStyle.EASTERN))
        assertEquals("12.00 ر.س", FormatUtils.formatCurrency(12.0, "SAR", true, NumeralStyle.WESTERN))
        assertEquals("١٢.٠٠ ر.س", FormatUtils.formatCurrency(12.0, "SAR", true, NumeralStyle.EASTERN))
    }

    @Test
    fun expiryLabels_andSubstitutions_areBilingual() {
        assertEquals("ينتهي اليوم", FormatUtils.expiryLabel(0, ExpiryState.EXPIRES_TODAY, true, NumeralStyle.WESTERN))
        assertEquals("Expires today", FormatUtils.expiryLabel(0, ExpiryState.EXPIRES_TODAY, false, NumeralStyle.WESTERN))
        assertNotNull(SubstitutionCatalog.findFor("Cooking Cream"))
        assertNotNull(LeftoverReuseCatalog.suggestFor("Basmati Rice"))
        assertTrue(SubstitutionCatalog.findFor("ghee")!!.second.contains("butter"))
    }
}
