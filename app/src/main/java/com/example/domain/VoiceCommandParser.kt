package com.example.domain

enum class ParsedIntentAction { ADD, USE }

data class ParsedQuickCommand(
    val action: ParsedIntentAction,
    val quantity: Double,
    val unit: String,
    val nameAr: String,
    val nameEn: String,
    val catalogMatch: FoodKnowledgeEntry?
)

/**
 * Rule-based bilingual Arabic & English quick-add / voice command parser.
 * Example inputs:
 * - "أضف 2 كيلو أرز بسمتي"
 * - "Add 3 bottles milk"
 * - "استخدمت 500 غ دجاج"
 * - "2 kg tomatoes"
 */
object VoiceCommandParser {

    private val addVerbs = setOf("اضف", "اضافه", "اشتر", "شراء", "زود", "add", "buy", "bought", "put")
    private val useVerbs = setOf("استخدم", "استخدمت", "استعمل", "خصم", "use", "used", "consume", "cooked")

    private val numberWords = mapOf(
        "واحد" to 1.0, "واحده" to 1.0, "حبه" to 1.0, "one" to 1.0, "a" to 1.0, "an" to 1.0,
        "اثنين" to 2.0, "اثنان" to 2.0, "حبتين" to 2.0, "two" to 2.0,
        "ثلاث" to 3.0, "ثلاثه" to 3.0, "three" to 3.0,
        "اربع" to 4.0, "اربعه" to 4.0, "four" to 4.0,
        "خمس" to 5.0, "خمسه" to 5.0, "five" to 5.0,
        "نصف" to 0.5, "نص" to 0.5, "half" to 0.5,
        "ربع" to 0.25, "quarter" to 0.25
    )

    private val unitKeywords = setOf(
        "g", "gr", "gram", "grams", "غ", "جم", "غرام", "جرام",
        "kg", "kilo", "kilos", "kilogram", "كغ", "كيلو", "كيلوغرام", "كيلوجرام",
        "ml", "مل", "l", "liter", "liters", "litre", "لتر", "ل",
        "cup", "cups", "كوب", "اكواب", "كاس", "كاسة",
        "tbsp", "tsp",
        "piece", "pieces", "pc", "pcs", "حبه", "حبات", "قطعه",
        "pack", "packs", "bag", "box", "عبوه", "كيس", "باكيت", "ربطه",
        "can", "cans", "علبه", "علب",
        "bottle", "bottles", "زجاجه", "قاروره", "غرشه"
    )

    fun parse(rawInput: String): ParsedQuickCommand? {
        val cleanedDigits = convertEasternToWestern(rawInput.trim())
        val norm = UnitConverter.normalizeText(cleanedDigits)
        if (norm.isBlank()) return null

        val tokens = norm.split(" ").filter { it.isNotBlank() }.toMutableList()
        if (tokens.isEmpty()) return null

        var action = ParsedIntentAction.ADD
        if (tokens.first() in useVerbs) {
            action = ParsedIntentAction.USE
            tokens.removeAt(0)
        } else if (tokens.first() in addVerbs) {
            tokens.removeAt(0)
        }

        // Extract quantity
        var quantity = 1.0
        val qtyIdx = tokens.indexOfFirst { it.toDoubleOrNull() != null || it in numberWords }
        if (qtyIdx >= 0) {
            val tok = tokens[qtyIdx]
            quantity = tok.toDoubleOrNull() ?: numberWords[tok] ?: 1.0
            tokens.removeAt(qtyIdx)
        }

        // Extract unit if present
        var unit: String? = null
        val unitIdx = tokens.indexOfFirst { it in unitKeywords }
        if (unitIdx >= 0) {
            unit = UnitConverter.normalizeUnitCode(tokens[unitIdx])
            tokens.removeAt(unitIdx)
        }

        // Strip common Arabic/English connectors ("من", "of")
        val remaining = tokens.filterNot { it == "من" || it == "of" }
        val itemText = remaining.joinToString(" ").trim()
        if (itemText.isBlank()) return null

        val match = ShelfLifeCatalog.bestMatch(itemText)
        val resolvedUnit = unit ?: match?.defaultUnit ?: "piece"
        val nameAr = match?.nameAr ?: itemText
        val nameEn = match?.nameEn ?: itemText.replaceFirstChar { it.uppercase() }

        return ParsedQuickCommand(
            action = action,
            quantity = quantity,
            unit = resolvedUnit,
            nameAr = nameAr,
            nameEn = nameEn,
            catalogMatch = match
        )
    }

    private fun convertEasternToWestern(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                in '٠'..'٩' -> sb.append(('0' + (ch - '٠')))
                '٫', ',' -> sb.append('.')
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }
}
