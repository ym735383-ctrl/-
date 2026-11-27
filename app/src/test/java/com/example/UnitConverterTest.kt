package com.example

import com.example.domain.UnitConverter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class UnitConverterTest {

    @Test
    fun intraDimensionConversions_areAccurate() {
        assertEquals(1500.0, UnitConverter.convert(1.5, "kg", "g")!!, 0.01)
        assertEquals(2.0, UnitConverter.convert(2000.0, "ml", "L")!!, 0.01)
        assertEquals(480.0, UnitConverter.convert(2.0, "cup", "ml")!!, 0.01)
        assertEquals(3.0, UnitConverter.convert(1.0, "tbsp", "tsp")!!, 0.01)
    }

    @Test
    fun densityAwareVolumeToMass_worksForRiceFlourOil() {
        // 2 cups Basmati rice = 2 * 185g = 370g
        val riceGrams = UnitConverter.convert(2.0, "cup", "g", "Basmati Rice")
        assertNotNull(riceGrams)
        assertEquals(370.0, riceGrams!!, 0.5)

        // 1 cup flour = 125g
        val flourGrams = UnitConverter.convert(1.0, "cup", "g", "دقيق أبيض")
        assertNotNull(flourGrams)
        assertEquals(125.0, flourGrams!!, 0.5)

        // 1 cup olive oil = 216g
        val oilGrams = UnitConverter.convert(1.0, "cup", "g", "Olive Oil")
        assertNotNull(oilGrams)
        assertEquals(216.0, oilGrams!!, 0.5)
    }

    @Test
    fun incompatibleCountAndMass_returnsNull() {
        assertNull(UnitConverter.convert(2.0, "piece", "kg"))
    }

    @Test
    fun arabicNormalization_stripsDiacriticsAndUnifiesAlef() {
        val raw = "أَرُزٌّ بَسْمَتِيّ"
        val normalized = UnitConverter.normalizeText(raw)
        assertEquals("ارز بسمتي", normalized)
    }
}
