package com.example.domain

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class CatalogProductResult(
    val barcode: String,
    val nameAr: String,
    val nameEn: String,
    val brand: String,
    val category: String,
    val defaultUnit: String,
    val fromRemote: Boolean
)

interface ProductCatalogProvider {
    suspend fun lookupBarcode(barcode: String): CatalogProductResult?
}

/**
 * Looks up products by barcode using local cache first, then Open Food Facts API v2,
 * with graceful fallback when offline or unknown.
 */
class HybridProductCatalogProvider : ProductCatalogProvider {
    private val client = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(6, TimeUnit.SECONDS)
        .build()

    private val localBarcodeFixtures = mapOf(
        "6281007041234" to CatalogProductResult("6281007041234", "حليب طازج كامل الدسم", "Fresh Whole Milk", "Almarai", "DAIRY", "L", false),
        "6281018001012" to CatalogProductResult("6281018001012", "أرز بسمتي هندي", "Indian Basmati Rice", "Al Walimah", "GRAINS", "kg", false),
        "8001120001234" to CatalogProductResult("8001120001234", "زيت زيتون بكر ممتاز", "Extra Virgin Olive Oil", "Al Jouf", "OILS", "bottle", false)
    )

    override suspend fun lookupBarcode(barcode: String): CatalogProductResult? = withContext(Dispatchers.IO) {
        val clean = barcode.trim()
        if (clean.isBlank()) return@withContext null
        localBarcodeFixtures[clean]?.let { return@withContext it }

        try {
            val req = Request.Builder()
                .url("https://world.openfoodfacts.org/api/v2/product/$clean.json")
                .header("User-Agent", "QadrAI-Android/1.0")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext null
                val body = resp.body?.string() ?: return@withContext null
                val root = JSONObject(body)
                if (root.optInt("status", 0) != 1) return@withContext null
                val product = root.optJSONObject("product") ?: return@withContext null
                val nameEn = product.optString("product_name_en")
                    .ifBlank { product.optString("product_name") }
                    .ifBlank { return@withContext null }
                val nameAr = product.optString("product_name_ar").ifBlank { nameEn }
                val brand = product.optString("brands").split(",").firstOrNull()?.trim().orEmpty()
                val kbMatch = ShelfLifeCatalog.bestMatch(nameEn)
                CatalogProductResult(
                    barcode = clean,
                    nameAr = kbMatch?.nameAr ?: nameAr,
                    nameEn = nameEn,
                    brand = brand,
                    category = kbMatch?.category ?: "OTHER",
                    defaultUnit = kbMatch?.defaultUnit ?: "pack",
                    fromRemote = true
                )
            }
        } catch (_: Exception) {
            null
        }
    }
}
