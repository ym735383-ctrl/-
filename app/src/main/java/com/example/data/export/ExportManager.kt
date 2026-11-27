package com.example.data.export

import android.content.Context
import android.content.Intent
import com.example.model.Household
import com.example.model.PantryEvent
import com.example.model.PantryItem
import com.example.model.PurchaseRecord
import org.json.JSONArray
import org.json.JSONObject

object ExportManager {

    fun buildJsonExport(
        household: Household?,
        pantry: List<PantryItem>,
        events: List<PantryEvent>,
        purchases: List<PurchaseRecord>
    ): String {
        val root = JSONObject()
        root.put("exportedAt", System.currentTimeMillis())
        root.put("householdName", household?.name ?: "QADR Household")
        root.put("currency", household?.currency ?: "SAR")

        val itemsArr = JSONArray()
        pantry.forEach { item ->
            itemsArr.put(JSONObject().apply {
                put("nameAr", item.nameAr)
                put("nameEn", item.nameEn)
                put("category", item.category)
                put("location", item.storageLocation)
                put("quantity", item.quantity)
                put("unit", item.unit)
                put("status", item.status)
                put("expiryEpochMs", item.expiryEpochMs)
                put("pricePaid", item.pricePaid)
            })
        }
        root.put("pantryItems", itemsArr)

        val eventsArr = JSONArray()
        events.forEach { ev ->
            eventsArr.put(JSONObject().apply {
                put("itemNameEn", ev.itemNameEn)
                put("eventType", ev.eventType)
                put("deltaQuantity", ev.deltaQuantity)
                put("unit", ev.unit)
                put("wasteReason", ev.wasteReason)
                put("estimatedCost", ev.estimatedCost)
            })
        }
        root.put("events", eventsArr)

        val purchasesArr = JSONArray()
        purchases.forEach { p ->
            purchasesArr.put(JSONObject().apply {
                put("storeName", p.storeName)
                put("totalAmount", p.totalAmount)
                put("itemCount", p.itemCount)
                put("source", p.source)
            })
        }
        root.put("purchases", purchasesArr)
        return root.toString(2)
    }

    fun buildCsvExport(pantry: List<PantryItem>): String {
        val sb = StringBuilder()
        sb.appendLine("NameAr,NameEn,Category,Location,Quantity,Unit,Status,PricePaid")
        pantry.forEach { item ->
            sb.appendLine(
                listOf(
                    csvSafe(item.nameAr),
                    csvSafe(item.nameEn),
                    csvSafe(item.category),
                    csvSafe(item.storageLocation),
                    item.quantity.toString(),
                    csvSafe(item.unit),
                    csvSafe(item.status),
                    (item.pricePaid ?: 0.0).toString()
                ).joinToString(",")
            )
        }
        return sb.toString()
    }

    fun buildMonthlySummaryText(
        household: Household?,
        pantryCount: Int,
        wasteCost: Double,
        savedCost: Double,
        totalSpent: Double,
        isArabic: Boolean
    ): String {
        val cur = household?.currency ?: "SAR"
        val name = household?.name ?: "QADR"
        return if (isArabic) {
            """
            تقرير قَدْر الشهري — $name
            • الأصناف النشطة في المخزون: $pantryCount
            • إجمالي المشتريات المسجلة: ${"%.2f".format(totalSpent)} $cur
            • قيمة الطعام المهدور: ${"%.2f".format(wasteCost)} $cur
            • التوفير التقديري من استخدام الأصناف قبل الانتهاء: ${"%.2f".format(savedCost)} $cur
            """.trimIndent()
        } else {
            """
            QADR AI Monthly Summary — $name
            • Active pantry items: $pantryCount
            • Recorded grocery spend: ${"%.2f".format(totalSpent)} $cur
            • Logged food waste cost: ${"%.2f".format(wasteCost)} $cur
            • Estimated savings from rescued items: ${"%.2f".format(savedCost)} $cur
            """.trimIndent()
        }
    }

    fun shareText(context: Context, subject: String, content: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, content)
        }
        val chooser = Intent.createChooser(intent, subject).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    private fun csvSafe(s: String): String = "\"${s.replace("\"", "\"\"")}\""
}
