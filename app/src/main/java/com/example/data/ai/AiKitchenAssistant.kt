package com.example.data.ai

import android.util.Log
import com.example.domain.ShelfLifeCatalog
import com.example.domain.UnitConverter
import com.example.model.PantryItem
import com.example.model.QadrRecipe
import com.example.model.RecipeIngredient
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

class AiKitchenAssistant {

    private val recipeImportSchema = Schema.obj(
        properties = mapOf(
            "titleAr" to Schema.string(description = "Recipe title in Arabic"),
            "titleEn" to Schema.string(description = "Recipe title in English"),
            "cuisine" to Schema.string(description = "Cuisine name e.g. Gulf, Levantine, Italian"),
            "servings" to Schema.integer(description = "Number of servings"),
            "prepMinutes" to Schema.integer(description = "Total preparation and cooking minutes"),
            "caloriesPerServing" to Schema.integer(description = "Estimated calories per serving"),
            "tags" to Schema.array(items = Schema.string(), description = "Tags like HALAL, VEGETARIAN, QUICK"),
            "ingredients" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "nameAr" to Schema.string(),
                        "nameEn" to Schema.string(),
                        "quantity" to Schema.double(),
                        "unit" to Schema.string(description = "kg, g, L, ml, cup, tbsp, tsp, piece, pack, can, bottle")
                    )
                )
            ),
            "stepsAr" to Schema.array(items = Schema.string()),
            "stepsEn" to Schema.array(items = Schema.string())
        )
    )

    private val structuredRecipeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = recipeImportSchema
            }
        )
    }

    private val chatModel by lazy {
        Firebase.ai.generativeModel("gemini-3.8-flash")
    }

    suspend fun parseRecipeText(rawText: String): Result<QadrRecipe> {
        if (rawText.isBlank()) {
            return Result.failure(IllegalArgumentException("Recipe text cannot be empty."))
        }
        return try {
            val response = withTimeout(60_000L) {
                structuredRecipeModel.generateContent(
                    "Parse the following recipe text into a bilingual Arabic & English structured recipe. " +
                        "Normalize units to: kg, g, L, ml, cup, tbsp, tsp, piece, pack, can, bottle. " +
                        "Recipe text:\n$rawText"
                )
            }
            val jsonText = response.text ?: error("Model returned an empty response.")
            val json = JSONObject(jsonText)
            val ingArray = json.optJSONArray("ingredients")
            val ingredients = buildList {
                if (ingArray != null) {
                    for (i in 0 until ingArray.length()) {
                        val obj = ingArray.getJSONObject(i)
                        val nameEn = obj.optString("nameEn").ifBlank { obj.optString("nameAr") }
                        val nameAr = obj.optString("nameAr").ifBlank { nameEn }
                        val kb = ShelfLifeCatalog.bestMatch(nameEn) ?: ShelfLifeCatalog.bestMatch(nameAr)
                        add(
                            RecipeIngredient(
                                nameEn = nameEn,
                                nameAr = nameAr,
                                quantity = obj.optDouble("quantity", 1.0).coerceAtLeast(0.05),
                                unit = UnitConverter.normalizeUnitCode(obj.optString("unit", "piece")),
                                category = kb?.category ?: "OTHER"
                            )
                        )
                    }
                }
            }
            val tagsArr = json.optJSONArray("tags")
            val tags = buildList {
                if (tagsArr != null) {
                    for (i in 0 until tagsArr.length()) add(tagsArr.getString(i))
                }
            }.ifEmpty { listOf("HALAL") }

            val stepsArArr = json.optJSONArray("stepsAr")
            val stepsAr = buildList {
                if (stepsArArr != null) {
                    for (i in 0 until stepsArArr.length()) add(stepsArArr.getString(i))
                }
            }
            val stepsEnArr = json.optJSONArray("stepsEn")
            val stepsEn = buildList {
                if (stepsEnArr != null) {
                    for (i in 0 until stepsEnArr.length()) add(stepsEnArr.getString(i))
                }
            }

            Result.success(
                QadrRecipe(
                    id = "custom_${System.currentTimeMillis()}",
                    titleAr = json.optString("titleAr").ifBlank { json.optString("titleEn", "وصفة مخصصة") },
                    titleEn = json.optString("titleEn").ifBlank { json.optString("titleAr", "Custom Recipe") },
                    cuisine = json.optString("cuisine", "Arabic"),
                    cuisineAr = json.optString("cuisine", "عربي"),
                    servings = json.optInt("servings", 4).coerceIn(1, 50),
                    prepMinutes = json.optInt("prepMinutes", 30).coerceIn(1, 720),
                    tags = tags,
                    allergens = emptyList(),
                    ingredients = ingredients,
                    stepsAr = stepsAr.ifEmpty { stepsEn },
                    stepsEn = stepsEn.ifEmpty { stepsAr },
                    caloriesPerServing = json.optInt("caloriesPerServing", 350).coerceIn(0, 5000),
                    isCustom = true
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Recipe import timed out", e)
            Result.failure(Exception("Recipe parsing timed out after 60s.", e))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Recipe import failed", e)
            Result.failure(e)
        }
    }

    fun askKitchenStream(
        question: String,
        pantryItems: List<PantryItem>,
        isArabic: Boolean
    ): Flow<String> = flow {
        val inventorySummary = pantryItems.take(25).joinToString(", ") {
            val days = it.daysUntilExpiry()
            val exp = if (days != null) " (${days}d)" else ""
            "${it.localizedName(isArabic)}: ${it.quantity} ${it.unit}$exp"
        }
        val langInstruction = if (isArabic) "أجب بالعربية بلطف ووضوح واختصار." else "Respond concisely and warmly in English."
        val prompt = """
            You are QADR AI (قَدْر), a calm household food-waste reduction kitchen companion.
            $langInstruction
            Current household pantry: [$inventorySummary]
            User question: $question
            Remember: never invent fridge sensors or exact nutrition lab values; label estimates as estimates.
        """.trimIndent()

        val sb = StringBuilder()
        withTimeout(60_000L) {
            chatModel.generateContentStream(prompt).collect { chunk ->
                val piece = chunk.text.orEmpty()
                if (piece.isNotEmpty()) {
                    sb.append(piece)
                    emit(sb.toString())
                }
            }
        }
        if (sb.isBlank()) {
            error("Model returned an empty response.")
        }
    }

    private companion object {
        const val TAG = "AiKitchenAssistant"
    }
}
