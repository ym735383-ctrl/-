package com.example.domain

import kotlin.math.roundToInt

enum class UnitDimension { MASS, VOLUME, COUNT }

data class UnitDef(
    val code: String,
    val labelAr: String,
    val labelEn: String,
    val dimension: UnitDimension,
    val toCanonicalFactor: Double // grams for MASS, ml for VOLUME, 1.0 for COUNT
)

object UnitConverter {
    val units: List<UnitDef> = listOf(
        UnitDef("g", "غ", "g", UnitDimension.MASS, 1.0),
        UnitDef("kg", "كغ", "kg", UnitDimension.MASS, 1000.0),
        UnitDef("ml", "مل", "ml", UnitDimension.VOLUME, 1.0),
        UnitDef("L", "لتر", "L", UnitDimension.VOLUME, 1000.0),
        UnitDef("cup", "كوب", "cup", UnitDimension.VOLUME, 240.0),
        UnitDef("tbsp", "ملعقة كبيرة", "tbsp", UnitDimension.VOLUME, 15.0),
        UnitDef("tsp", "ملعقة صغيرة", "tsp", UnitDimension.VOLUME, 5.0),
        UnitDef("piece", "حبة", "piece", UnitDimension.COUNT, 1.0),
        UnitDef("pack", "عبوة", "pack", UnitDimension.COUNT, 1.0),
        UnitDef("can", "علبة", "can", UnitDimension.COUNT, 1.0),
        UnitDef("bottle", "زجاجة", "bottle", UnitDimension.COUNT, 1.0)
    )

    private val unitMap = units.associateBy { it.code.lowercase() }

    // Grams per 1 cup (240ml) for common culinary ingredients
    private val gramsPerCupByKeyword: Map<String, Double> = mapOf(
        "rice" to 185.0, "أرز" to 185.0, "رز" to 185.0, "basmati" to 185.0,
        "flour" to 125.0, "دقيق" to 125.0, "طحين" to 125.0,
        "sugar" to 200.0, "سكر" to 200.0,
        "oil" to 216.0, "olive oil" to 216.0, "زيت" to 216.0,
        "butter" to 227.0, "ghee" to 220.0, "سمن" to 220.0, "زبدة" to 227.0,
        "milk" to 245.0, "حليب" to 245.0, "لبن" to 245.0,
        "yogurt" to 245.0, "زبادي" to 245.0, "روب" to 245.0,
        "lentils" to 192.0, "عدس" to 192.0,
        "chickpeas" to 200.0, "حمص" to 200.0,
        "oats" to 90.0, "شوفان" to 90.0,
        "honey" to 340.0, "عسل" to 340.0,
        "tomato paste" to 260.0, "معجون طماطم" to 260.0,
        "dates" to 150.0, "تمر" to 150.0,
        "bulgur" to 170.0, "برغل" to 170.0,
        "pasta" to 110.0, "مكرونة" to 110.0,
        "cheese" to 120.0, "جبن" to 120.0,
        "water" to 240.0, "ماء" to 240.0,
        "tahini" to 240.0, "طحينة" to 240.0,
        "nuts" to 140.0, "مكسرات" to 140.0, "almonds" to 140.0,
        "fava" to 185.0, "فول" to 185.0,
        "quinoa" to 170.0, "كينوا" to 170.0,
        "semolina" to 165.0, "سميد" to 165.0,
        "cocoa" to 100.0, "كاكاو" to 100.0,
        "salt" to 288.0, "ملح" to 288.0,
        "spice" to 110.0, "بهارات" to 110.0
    )

    fun normalizeUnitCode(raw: String): String {
        val clean = normalizeText(raw)
        return when (clean) {
            "g", "gr", "gram", "grams", "غ", "جم", "غرام", "جرام" -> "g"
            "kg", "kilo", "kilos", "kilogram", "كغ", "كيلو", "كيلوغرام", "كيلوجرام" -> "kg"
            "ml", "milliliter", "مل", "مليلتر" -> "ml"
            "l", "liter", "liters", "litre", "لتر", "ل" -> "L"
            "cup", "cups", "كوب", "اكواب", "كاس", "كاسة" -> "cup"
            "tbsp", "tablespoon", "tablespoons", "ملعقه كبيره", "م ك", "ملعقه طعام" -> "tbsp"
            "tsp", "teaspoon", "teaspoons", "ملعقه صغيره", "م ص" -> "tsp"
            "piece", "pieces", "pc", "pcs", "حبه", "حبات", "قطعه", "بيضه" -> "piece"
            "pack", "packs", "packet", "bag", "box", "عبوه", "كيس", "باكيت", "ربطه" -> "pack"
            "can", "cans", "tin", "علبه", "علب" -> "can"
            "bottle", "bottles", "زجاجه", "قاروره", "غرشه" -> "bottle"
            else -> raw.ifBlank { "piece" }
        }
    }

    fun unitLabel(code: String, isArabic: Boolean): String {
        val normalized = normalizeUnitCode(code)
        val def = unitMap[normalized.lowercase()]
        return if (def != null) {
            if (isArabic) def.labelAr else def.labelEn
        } else code
    }

    fun densityGramsPerCup(ingredientHint: String): Double? {
        val normalized = normalizeText(ingredientHint)
        for ((key, value) in gramsPerCupByKeyword) {
            if (normalized.contains(normalizeText(key))) return value
        }
        return null
    }

    /**
     * Converts [amount] from [fromUnit] to [toUnit].
     * Supports intra-dimension conversions (g<->kg, ml<->L<->cup<->tbsp<->tsp),
     * plus cross-dimension mass<->volume using ingredient density tables (default 240g/cup if liquid-like or keyword match).
     * Returns null if incompatible (e.g. piece <-> kg without count-weight hint).
     */
    fun convert(
        amount: Double,
        fromUnit: String,
        toUnit: String,
        ingredientHint: String = ""
    ): Double? {
        val fromDef = unitMap[normalizeUnitCode(fromUnit).lowercase()] ?: return null
        val toDef = unitMap[normalizeUnitCode(toUnit).lowercase()] ?: return null
        if (fromDef.code == toDef.code) return amount

        if (fromDef.dimension == toDef.dimension) {
            if (fromDef.dimension == UnitDimension.COUNT) {
                return if (fromDef.code == toDef.code) amount else null
            }
            val base = amount * fromDef.toCanonicalFactor
            return base / toDef.toCanonicalFactor
        }

        // Cross-dimension MASS <-> VOLUME via culinary density
        if (fromDef.dimension != UnitDimension.COUNT && toDef.dimension != UnitDimension.COUNT) {
            val gPerCup = densityGramsPerCup(ingredientHint) ?: 240.0
            val gPerMl = gPerCup / 240.0
            return if (fromDef.dimension == UnitDimension.VOLUME && toDef.dimension == UnitDimension.MASS) {
                val ml = amount * fromDef.toCanonicalFactor
                val grams = ml * gPerMl
                grams / toDef.toCanonicalFactor
            } else {
                val grams = amount * fromDef.toCanonicalFactor
                val ml = grams / gPerMl
                ml / toDef.toCanonicalFactor
            }
        }

        return null
    }

    fun roundClean(value: Double): Double = (value * 100.0).roundToInt() / 100.0

    /**
     * Bilingual Arabic/English normalization:
     * removes Arabic diacritics (tashkeel), tatweel, normalizes alef/hamza, ta-marbuta, alef-maksura.
     */
    fun normalizeText(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input.lowercase().trim()) {
            when (ch) {
                in '\u064B'..'\u065F', '\u0670', '\u0640' -> Unit // strip tashkeel & tatweel
                'أ', 'إ', 'آ', 'ٱ' -> sb.append('ا')
                'ة' -> sb.append('ه')
                'ى' -> sb.append('ي')
                'ؤ' -> sb.append('و')
                'ئ' -> sb.append('ي')
                else -> if (ch.isLetterOrDigit() || ch == ' ') sb.append(ch) else sb.append(' ')
            }
        }
        return sb.toString().replace(Regex("\\s+"), " ").trim()
    }
}
