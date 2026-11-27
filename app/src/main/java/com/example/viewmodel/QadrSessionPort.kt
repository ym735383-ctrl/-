package com.example.viewmodel

import com.example.domain.CatalogProductResult
import com.example.domain.FefoDeductionPlanItem
import com.example.domain.RecipeAvailability
import com.example.model.AppetiteLevel
import com.example.model.Household
import com.example.model.HouseholdRole
import com.example.model.LeftoverLevel
import com.example.model.MealLog
import com.example.model.MealPlanEntry
import com.example.model.MealSlot
import com.example.model.PantryEvent
import com.example.model.PantryItem
import com.example.model.PurchaseRecord
import com.example.model.PurchaseSource
import com.example.model.QadrRecipe
import com.example.model.ShoppingItem
import com.example.model.StorageLocation
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.model.WasteReason
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Unified session contract shared by the Firestore-backed HouseholdViewModel
 * (authenticated via Google Sign-In) and LocalSessionViewModel (zero-Firestore instant preview).
 */
interface QadrSessionPort {
    val currentUserId: String
    val isLocalMode: Boolean
    val snackbarEvents: SharedFlow<SnackbarMessage>
    val userProfileState: StateFlow<UiState<UserProfile?>>
    val pantryItemsState: StateFlow<UiState<List<PantryItem>>>
    val pantryEventsState: StateFlow<UiState<List<PantryEvent>>>
    val shoppingItemsState: StateFlow<UiState<List<ShoppingItem>>>
    val purchasesState: StateFlow<UiState<List<PurchaseRecord>>>
    val mealPlansState: StateFlow<UiState<List<MealPlanEntry>>>
    val mealLogsState: StateFlow<UiState<List<MealLog>>>
    val allRecipes: StateFlow<List<QadrRecipe>>
    val rankedSuggestions: StateFlow<List<RecipeAvailability>>
    val barcodeLookupResult: StateFlow<CatalogProductResult?>

    fun updateUserPrefs(updates: Map<String, Any>)
    fun switchHousehold(householdId: String)
    fun joinHousehold(code: String, onError: (String) -> Unit)
    fun updateMemberRole(targetUid: String, role: HouseholdRole)
    fun removeMember(targetUid: String)
    fun addPantryItem(item: PantryItem)
    fun parseAndExecuteQuickCommand(rawText: String)
    fun useItemQuantity(item: PantryItem, delta: Double)
    fun freezeItem(item: PantryItem)
    fun moveItem(item: PantryItem, location: StorageLocation)
    fun discardAsWaste(item: PantryItem, reason: WasteReason)
    fun snoozeItemAlert(item: PantryItem, days: Int)
    fun updatePantryItem(item: PantryItem, updates: Map<String, Any>)
    fun deletePantryItem(item: PantryItem)
    fun performUndo(ticket: UndoTicket)
    fun addShoppingItem(item: ShoppingItem)
    fun addMissingIngredientsToShoppingList(recipeAvail: RecipeAvailability)
    fun toggleShoppingChecked(item: ShoppingItem)
    fun deleteShoppingItem(item: ShoppingItem)
    fun completeShoppingTrip(storeName: String, checkedItems: List<ShoppingItem>)
    fun commitReceiptToPantry(storeName: String, source: PurchaseSource, items: List<PantryItem>, totalAmount: Double)
    fun cookRecipeWithFefo(
        recipe: QadrRecipe,
        deductions: List<FefoDeductionPlanItem>,
        adults: Int,
        teens: Int,
        children: Int,
        appetite: AppetiteLevel,
        guestMode: Boolean,
        leftover: LeftoverLevel
    )
    fun saveCustomRecipe(recipe: QadrRecipe)
    fun assignMealPlan(dayKey: String, slot: MealSlot, recipe: QadrRecipe, servings: Int)
    fun removeMealPlan(planId: String)
    fun generateShoppingListFromWeeklyPlan()
    fun logMealFeedback(
        recipe: QadrRecipe,
        adults: Int,
        teens: Int,
        children: Int,
        appetite: AppetiteLevel,
        guestMode: Boolean,
        leftover: LeftoverLevel
    )
    fun lookupBarcode(barcode: String)
    fun clearBarcodeLookup()
    fun wipeAccountAndData(onComplete: () -> Unit)
}
