package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class ThemeMode { SYSTEM, LIGHT, DARK }
enum class NumeralStyle { WESTERN, EASTERN }
enum class HouseholdRole { OWNER, MANAGER, MEMBER, VIEWER }
enum class StorageLocation { FRIDGE, FREEZER, PANTRY, OTHER }
enum class ItemStatus { ACTIVE, FINISHED, DISCARDED }
enum class ExpiryState { FRESH, USE_SOON, EXPIRES_TODAY, EXPIRED }

enum class PantryEventType {
    ADD, USE, FINISH, DISCARD_WASTE, MOVE, FREEZE, EDIT, COOK_DEDUCT
}

enum class WasteReason {
    EXPIRED, SPOILED, LEFTOVERS_UNEATEN, OVERCOOKED, OTHER
}

enum class ShoppingSource { MANUAL, LOW_STOCK, RECIPE, MEAL_PLAN }
enum class PurchaseSource { MANUAL, SHOPPING_TRIP, OCR_GEMINI, OCR_DEMO }
enum class MealSlot { BREAKFAST, LUNCH, DINNER, SNACK }
enum class AppetiteLevel { LIGHT, NORMAL, HEARTY }
enum class LeftoverLevel { NONE, LITTLE, MODERATE, A_LOT }
enum class EventStyle { FAMILY_DINNER, BUFFET, PLATED }

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val activeHouseholdId: String = "",
    val language: String = "ar",
    val themeMode: String = ThemeMode.LIGHT.name,
    val numeralStyle: String = NumeralStyle.WESTERN.name,
    val currency: String = "SAR",
    val useHijri: Boolean = true,
    val defaultAdults: Long = 2L,
    val defaultChildren: Long = 2L,
    val expiryAlertDays: Long = 3L,
    val quietHoursEnabled: Boolean = true,
    val quietStartHour: Long = 22L,
    val quietEndHour: Long = 7L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun themeModeEnum(): ThemeMode =
        enumValues<ThemeMode>().firstOrNull { it.name == themeMode } ?: ThemeMode.LIGHT

    fun numeralStyleEnum(): NumeralStyle =
        enumValues<NumeralStyle>().firstOrNull { it.name == numeralStyle } ?: NumeralStyle.WESTERN
}

@Keep
@IgnoreExtraProperties
data class Household(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val name: String = "",
    val inviteCode: String = "",
    val memberUids: List<String> = emptyList(),
    val editorUids: List<String> = emptyList(),
    val memberRoles: Map<String, String> = emptyMap(),
    val memberNames: Map<String, String> = emptyMap(),
    val adultCount: Long = 2L,
    val childCount: Long = 2L,
    val currency: String = "SAR",
    val useHijri: Boolean = true,
    val dietaryPrefs: List<String> = listOf("HALAL"),
    val allergens: List<String> = emptyList(),
    val zeroWasteStreakWeeks: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun roleOf(uid: String): HouseholdRole {
        val raw = memberRoles[uid] ?: if (uid == ownerId) "OWNER" else "VIEWER"
        return enumValues<HouseholdRole>().firstOrNull { it.name == raw } ?: HouseholdRole.VIEWER
    }

    fun canEdit(uid: String): Boolean = roleOf(uid) != HouseholdRole.VIEWER
}

@Keep
@IgnoreExtraProperties
data class PantryItem(
    @DocumentId val id: String = "",
    val householdId: String = "",
    val createdBy: String = "",
    val memberUids: List<String> = emptyList(),
    val nameAr: String = "",
    val nameEn: String = "",
    val category: String = "OTHER",
    val storageLocation: String = StorageLocation.PANTRY.name,
    val quantity: Double = 1.0,
    val initialQuantity: Double = 1.0,
    val lowStockThreshold: Double = 0.5,
    val unit: String = "piece",
    val purchaseEpochMs: Long = 0L,
    val expiryEpochMs: Long? = null,
    val openedEpochMs: Long? = null,
    val expirySuggested: Boolean = false,
    val opened: Boolean = false,
    val pricePaid: Double? = null,
    val brand: String = "",
    val notes: String = "",
    val barcode: String = "",
    val status: String = ItemStatus.ACTIVE.name,
    val snoozedUntilEpochMs: Long? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun locationEnum(): StorageLocation =
        enumValues<StorageLocation>().firstOrNull { it.name == storageLocation } ?: StorageLocation.PANTRY

    fun statusEnum(): ItemStatus =
        enumValues<ItemStatus>().firstOrNull { it.name == status } ?: ItemStatus.ACTIVE

    fun localizedName(isArabic: Boolean): String =
        if (isArabic) nameAr.ifBlank { nameEn } else nameEn.ifBlank { nameAr }

    fun daysUntilExpiry(nowMs: Long = System.currentTimeMillis()): Int? {
        val exp = expiryEpochMs ?: return null
        val diff = exp - nowMs
        return kotlin.math.floor(diff.toDouble() / 86_400_000.0).toInt()
    }

    fun expiryState(alertDays: Int = 3, nowMs: Long = System.currentTimeMillis()): ExpiryState {
        val days = daysUntilExpiry(nowMs) ?: return ExpiryState.FRESH
        return when {
            days < 0 -> ExpiryState.EXPIRED
            days == 0 -> ExpiryState.EXPIRES_TODAY
            days <= alertDays -> ExpiryState.USE_SOON
            else -> ExpiryState.FRESH
        }
    }

    fun isLowStock(): Boolean = statusEnum() == ItemStatus.ACTIVE && quantity <= lowStockThreshold
}

@Keep
@IgnoreExtraProperties
data class PantryEvent(
    @DocumentId val id: String = "",
    val householdId: String = "",
    val createdBy: String = "",
    val memberUids: List<String> = emptyList(),
    val itemId: String = "",
    val itemNameAr: String = "",
    val itemNameEn: String = "",
    val category: String = "OTHER",
    val eventType: String = PantryEventType.ADD.name,
    val deltaQuantity: Double = 0.0,
    val unit: String = "piece",
    val wasteReason: String = "",
    val estimatedCost: Double = 0.0,
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun eventTypeEnum(): PantryEventType =
        enumValues<PantryEventType>().firstOrNull { it.name == eventType } ?: PantryEventType.EDIT

    fun wasteReasonEnum(): WasteReason? =
        enumValues<WasteReason>().firstOrNull { it.name == wasteReason }
}

@Keep
@IgnoreExtraProperties
data class ShoppingItem(
    @DocumentId val id: String = "",
    val householdId: String = "",
    val createdBy: String = "",
    val memberUids: List<String> = emptyList(),
    val nameAr: String = "",
    val nameEn: String = "",
    val category: String = "OTHER",
    val storeSection: String = "Pantry",
    val quantity: Double = 1.0,
    val unit: String = "piece",
    val estimatedPrice: Double = 0.0,
    val checked: Boolean = false,
    val source: String = ShoppingSource.MANUAL.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun localizedName(isArabic: Boolean): String =
        if (isArabic) nameAr.ifBlank { nameEn } else nameEn.ifBlank { nameAr }
}

@Keep
@IgnoreExtraProperties
data class PurchaseRecord(
    @DocumentId val id: String = "",
    val householdId: String = "",
    val createdBy: String = "",
    val memberUids: List<String> = emptyList(),
    val storeName: String = "",
    val purchaseEpochMs: Long = 0L,
    val totalAmount: Double = 0.0,
    val itemCount: Long = 0L,
    val source: String = PurchaseSource.MANUAL.name,
    val lineItemsSummary: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CustomRecipe(
    @DocumentId val id: String = "",
    val householdId: String = "",
    val createdBy: String = "",
    val memberUids: List<String> = emptyList(),
    val titleAr: String = "",
    val titleEn: String = "",
    val cuisine: String = "Arabic",
    val servings: Long = 4L,
    val prepMinutes: Long = 30L,
    val tags: List<String> = emptyList(),
    val ingredients: List<String> = emptyList(), // Format: "nameEn|nameAr|qty|unit|category"
    val stepsAr: List<String> = emptyList(),
    val stepsEn: List<String> = emptyList(),
    val caloriesPerServing: Long = 350L,
    val favorite: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MealPlanEntry(
    @DocumentId val id: String = "",
    val householdId: String = "",
    val createdBy: String = "",
    val memberUids: List<String> = emptyList(),
    val dayKey: String = "", // yyyy-MM-dd
    val slot: String = MealSlot.LUNCH.name,
    val recipeId: String = "",
    val recipeTitleAr: String = "",
    val recipeTitleEn: String = "",
    val servings: Long = 4L,
    val cooked: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun slotEnum(): MealSlot =
        enumValues<MealSlot>().firstOrNull { it.name == slot } ?: MealSlot.LUNCH
}

@Keep
@IgnoreExtraProperties
data class MealLog(
    @DocumentId val id: String = "",
    val householdId: String = "",
    val createdBy: String = "",
    val memberUids: List<String> = emptyList(),
    val recipeId: String = "",
    val dishTitleAr: String = "",
    val dishTitleEn: String = "",
    val adultsCount: Long = 2L,
    val teensCount: Long = 0L,
    val childrenCount: Long = 0L,
    val appetiteLevel: String = AppetiteLevel.NORMAL.name,
    val guestMode: Boolean = false,
    val leftoverLevel: String = LeftoverLevel.LITTLE.name,
    val cookedEpochMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun leftoverEnum(): LeftoverLevel =
        enumValues<LeftoverLevel>().firstOrNull { it.name == leftoverLevel } ?: LeftoverLevel.LITTLE
}

data class RecipeIngredient(
    val nameEn: String,
    val nameAr: String,
    val quantity: Double,
    val unit: String,
    val category: String
)

data class QadrRecipe(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val cuisine: String,
    val cuisineAr: String,
    val servings: Int,
    val prepMinutes: Int,
    val tags: List<String>,
    val allergens: List<String>,
    val ingredients: List<RecipeIngredient>,
    val stepsAr: List<String>,
    val stepsEn: List<String>,
    val caloriesPerServing: Int,
    val proteinG: Int = 18,
    val carbsG: Int = 42,
    val fatG: Int = 12,
    val isCustom: Boolean = false,
    val favorite: Boolean = false
) {
    fun localizedTitle(isArabic: Boolean): String = if (isArabic) titleAr else titleEn
}

data class OcrReceiptLine(
    val name: String,
    val quantity: Double,
    val unit: String,
    val price: Double,
    val confidence: Int, // 0..100
    val matchedCatalogNameAr: String = "",
    val matchedCatalogNameEn: String = "",
    val category: String = "OTHER"
)

data class OcrReceiptResult(
    val storeName: String,
    val dateText: String,
    val total: Double,
    val lines: List<OcrReceiptLine>,
    val isDemo: Boolean
)
