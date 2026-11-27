package com.example.data.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.domain.ShelfLifeCatalog
import com.example.domain.UnitConverter
import com.example.model.OcrReceiptLine
import com.example.model.OcrReceiptResult
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

interface OcrProvider {
    suspend fun extractReceipt(bitmap: Bitmap?, isArabic: Boolean): Result<OcrReceiptResult>
}

class DemoOcrProvider : OcrProvider {
    override suspend fun extractReceipt(bitmap: Bitmap?, isArabic: Boolean): Result<OcrReceiptResult> {
        val lines = listOf(
            OcrReceiptLine("أرز بسمتي 5 كغ / Basmati Rice", 5.0, "kg", 39.50, 96, "أرز بسمتي", "Basmati Rice", "GRAINS"),
            OcrReceiptLine("حليب طازج / Fresh Milk", 2.0, "L", 14.00, 94, "حليب طازج", "Fresh Milk", "DAIRY"),
            OcrReceiptLine("صدور دجاج طازجة / Chicken Breast", 1.0, "kg", 28.00, 91, "صدور دجاج", "Chicken Breast", "POULTRY"),
            OcrReceiptLine("طماطم / Tomatoes", 1.5, "kg", 9.00, 88, "طماطم", "Tomatoes", "VEGETABLES"),
            OcrReceiptLine("زيت زيتون بكر / Olive Oil", 1.0, "bottle", 36.00, 84, "زيت زيتون بكر", "Extra Virgin Olive Oil", "OILS"),
            OcrReceiptLine("بيض طازج / Eggs 30pc", 12.0, "piece", 12.00, 78, "بيض", "Eggs", "DAIRY")
        )
        return Result.success(
            OcrReceiptResult(
                storeName = if (isArabic) "أسواق التميمي (تجريبي)" else "Tamimi Markets (Demo)",
                dateText = "2026-11-27",
                total = 138.50,
                lines = lines,
                isDemo = true
            )
        )
    }
}

class GeminiVisionOcrProvider : OcrProvider {

    private val receiptSchema = Schema.obj(
        properties = mapOf(
            "storeName" to Schema.string(description = "Store or supermarket name"),
            "dateText" to Schema.string(description = "Receipt date in YYYY-MM-DD"),
            "total" to Schema.double(description = "Receipt grand total"),
            "items" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "name" to Schema.string(description = "Item name"),
                        "quantity" to Schema.double(description = "Numeric quantity"),
                        "unit" to Schema.string(description = "Unit: kg, g, L, ml, piece, pack, can, bottle"),
                        "price" to Schema.double(description = "Line item price"),
                        "confidence" to Schema.integer(description = "OCR confidence 0-100")
                    )
                )
            )
        ),
        optionalProperties = listOf("dateText", "total")
    )

    private val model by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = receiptSchema
            }
        )
    }

    override suspend fun extractReceipt(bitmap: Bitmap?, isArabic: Boolean): Result<OcrReceiptResult> {
        if (bitmap == null) {
            return Result.failure(IllegalArgumentException("Please select a receipt image first."))
        }
        return try {
            val scaled = downscaleIfNeeded(bitmap, maxDim = 1600)
            val response = withTimeout(60_000L) {
                model.generateContent(
                    content {
                        image(scaled)
                        text(
                            "Extract grocery receipt store name, date, total, and line items. " +
                                "Normalize units to one of: kg, g, L, ml, piece, pack, can, bottle. " +
                                "Provide realistic per-line confidence 0..100."
                        )
                    }
                )
            }
            val rawJson = response.text ?: error("Model returned empty OCR response.")
            val json = JSONObject(rawJson)
            val store = json.optString("storeName", "Grocery Store")
            val dateText = json.optString("dateText", "")
            val total = json.optDouble("total", 0.0)
            val itemsArr = json.optJSONArray("items")
            val lines = buildList {
                if (itemsArr != null) {
                    for (i in 0 until itemsArr.length()) {
                        val obj = itemsArr.getJSONObject(i)
                        val name = obj.optString("name", "").trim()
                        if (name.isBlank()) continue
                        val kbMatch = ShelfLifeCatalog.bestMatch(name)
                        add(
                            OcrReceiptLine(
                                name = name,
                                quantity = obj.optDouble("quantity", 1.0).coerceAtLeast(0.1),
                                unit = UnitConverter.normalizeUnitCode(obj.optString("unit", kbMatch?.defaultUnit ?: "piece")),
                                price = obj.optDouble("price", 0.0).coerceAtLeast(0.0),
                                confidence = obj.optInt("confidence", 80).coerceIn(10, 100),
                                matchedCatalogNameAr = kbMatch?.nameAr ?: name,
                                matchedCatalogNameEn = kbMatch?.nameEn ?: name,
                                category = kbMatch?.category ?: "OTHER"
                            )
                        )
                    }
                }
            }
            Result.success(
                OcrReceiptResult(
                    storeName = store,
                    dateText = dateText,
                    total = if (total > 0.0) total else lines.sumOf { it.price },
                    lines = lines,
                    isDemo = false
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Receipt OCR timed out", e)
            Result.failure(Exception("Receipt analysis timed out after 60s. Please retry.", e))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Receipt OCR failed", e)
            Result.failure(e)
        }
    }

    private fun downscaleIfNeeded(src: Bitmap, maxDim: Int): Bitmap {
        val maxSide = maxOf(src.width, src.height)
        if (maxSide <= maxDim) return src
        val ratio = maxDim.toFloat() / maxSide.toFloat()
        return Bitmap.createScaledBitmap(
            src,
            (src.width * ratio).toInt().coerceAtLeast(1),
            (src.height * ratio).toInt().coerceAtLeast(1),
            true
        )
    }

    private companion object {
        const val TAG = "GeminiVisionOcr"
    }
}
