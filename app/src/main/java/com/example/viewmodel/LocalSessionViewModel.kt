package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.CatalogProductResult
import com.example.domain.FefoDeductionPlanItem
import com.example.domain.HybridProductCatalogProvider
import com.example.domain.ParsedIntentAction
import com.example.domain.RecipeAvailability
import com.example.domain.RecipeCatalog
import com.example.domain.RecipeMatcher
import com.example.domain.ShelfLifeCatalog
import com.example.domain.UnitConverter
import com.example.domain.VoiceCommandParser
import com.example.model.AppetiteLevel
import com.example.model.Household
import com.example.model.HouseholdRole
import com.example.model.ItemStatus
import com.example.model.LeftoverLevel
import com.example.model.MealLog
import com.example.model.MealPlanEntry
import com.example.model.MealSlot
import com.example.model.NumeralStyle
import com.example.model.PantryEvent
import com.example.model.PantryEventType
import com.example.model.PantryItem
import com.example.model.PurchaseRecord
import com.example.model.PurchaseSource
import com.example.model.QadrRecipe
import com.example.model.ShoppingItem
import com.example.model.ShoppingSource
import com.example.model.StorageLocation
import com.example.model.ThemeMode
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.model.WasteReason
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * Pure in-memory session for instant zero-login preview inside the emulator or quick try-out.
 * Makes zero Firestore reads or writes; Google Sign-In remains strictly required for cloud sync.
 */
class LocalSessionViewModel(initialLanguage: String = "ar") : ViewModel(), QadrSessionPort {

    override val currentUserId: String = "local_preview_user"
    override val isLocalMode: Boolean = true

    private val catalogProvider = HybridProductCatalogProvider()
    private val dayMs = 86_400_000L
    private val now = System.currentTimeMillis()

    private val _snackbarEvents = MutableSharedFlow<SnackbarMessage>(extraBufferCapacity = 8)
    override val snackbarEvents: SharedFlow<SnackbarMessage> = _snackbarEvents.asSharedFlow()

    private val _barcodeLookupResult = MutableStateFlow<CatalogProductResult?>(null)
    override val barcodeLookupResult: StateFlow<CatalogProductResult?> = _barcodeLookupResult.asStateFlow()

    private val _household = MutableStateFlow(
        Household(
            id = "local_hh",
            ownerId = currentUserId,
            name = if (initialLanguage == "ar") "مطبخنا" else "Our Kitchen",
            inviteCode = "LOCAL",
            memberUids = listOf(currentUserId),
            editorUids = listOf(currentUserId),
            memberRoles = mapOf(currentUserId to HouseholdRole.OWNER.name),
            memberNames = mapOf(currentUserId to if (initialLanguage == "ar") "مستخدم محلي" else "Local User"),
            adultCount = 2L,
            childCount = 2L,
            currency = "SAR",
            useHijri = true,
            zeroWasteStreakWeeks = 2L
        )
    )
    val localHousehold: StateFlow<Household> = _household.asStateFlow()

    private val _userProfile = MutableStateFlow<UiState<UserProfile?>>(
        UiState.Success(
            UserProfile(
                id = currentUserId,
                userId = currentUserId,
                displayName = if (initialLanguage == "ar") "مطبخنا" else "Guest",
                activeHouseholdId = "local_hh",
                language = initialLanguage,
                themeMode = ThemeMode.LIGHT.name,
                numeralStyle = NumeralStyle.WESTERN.name,
                currency = "SAR",
                useHijri = true,
                expiryAlertDays = 3L
            )
        )
    )
    override val userProfileState: StateFlow<UiState<UserProfile?>> = _userProfile.asStateFlow()

    private val _pantry = MutableStateFlow(seedPantryItems())
    override val pantryItemsState: StateFlow<UiState<List<PantryItem>>> =
        _pantry.map<List<PantryItem>, UiState<List<PantryItem>>> { UiState.Success(it) }
            .stateIn(viewModelScope, SharingStarted.Eagerly, UiState.Success(_pantry.value))

    private val _events = MutableStateFlow(seedEvents())
    override val pantryEventsState: StateFlow<UiState<List<PantryEvent>>> =
        _events.map<List<PantryEvent>, UiState<List<PantryEvent>>> { UiState.Success(it) }
            .stateIn(viewModelScope, SharingStarted.Eagerly, UiState.Success(_events.value))

    private val _shopping = MutableStateFlow(seedShoppingItems())
    override val shoppingItemsState: StateFlow<UiState<List<ShoppingItem>>> =
        _shopping.map<List<ShoppingItem>, UiState<List<ShoppingItem>>> { UiState.Success(it) }
            .stateIn(viewModelScope, SharingStarted.Eagerly, UiState.Success(_shopping.value))

    private val _purchases = MutableStateFlow(
        listOf(
            PurchaseRecord(
                id = "lp_1",
                householdId = "local_hh",
                storeName = if (initialLanguage == "ar") "أسواق التميمي" else "Tamimi Markets",
                purchaseEpochMs = now - 3 * dayMs,
                totalAmount = 148.50,
                itemCount = 6,
                source = PurchaseSource.MANUAL.name,
                lineItemsSummary = listOf("Basmati Rice (5 kg)", "Chicken Breast (1.5 kg)", "Tomatoes (2 kg)")
            )
        )
    )
    override val purchasesState: StateFlow<UiState<List<PurchaseRecord>>> =
        _purchases.map<List<PurchaseRecord>, UiState<List<PurchaseRecord>>> { UiState.Success(it) }
            .stateIn(viewModelScope, SharingStarted.Eagerly, UiState.Success(_purchases.value))

    private val _customRecipes = MutableStateFlow<List<QadrRecipe>>(emptyList())
    override val allRecipes: StateFlow<List<QadrRecipe>> =
        _customRecipes.map { it + RecipeCatalog.builtInRecipes }
            .stateIn(viewModelScope, SharingStarted.Eagerly, RecipeCatalog.builtInRecipes)

    private val _mealPlans = MutableStateFlow<List<MealPlanEntry>>(emptyList())
    override val mealPlansState: StateFlow<UiState<List<MealPlanEntry>>> =
        _mealPlans.map<List<MealPlanEntry>, UiState<List<MealPlanEntry>>> { UiState.Success(it) }
            .stateIn(viewModelScope, SharingStarted.Eagerly, UiState.Success(emptyList()))

    private val _mealLogs = MutableStateFlow<List<MealLog>>(emptyList())
    override val mealLogsState: StateFlow<UiState<List<MealLog>>> =
        _mealLogs.map<List<MealLog>, UiState<List<MealLog>>> { UiState.Success(it) }
            .stateIn(viewModelScope, SharingStarted.Eagerly, UiState.Success(emptyList()))

    override val rankedSuggestions: StateFlow<List<RecipeAvailability>> = combine(
        allRecipes,
        _pantry,
        _userProfile
    ) { recipes, items, profState ->
        val alertDays = ((profState as? UiState.Success)?.data?.expiryAlertDays ?: 3L).toInt()
        RecipeMatcher.rankTodaysSuggestions(recipes, items, alertDays)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    override fun updateUserPrefs(updates: Map<String, Any>) {
        val current = (_userProfile.value as? UiState.Success)?.data ?: return
        val updated = current.copy(
            language = (updates["language"] as? String) ?: current.language,
            themeMode = (updates["themeMode"] as? String) ?: current.themeMode,
            numeralStyle = (updates["numeralStyle"] as? String) ?: current.numeralStyle,
            currency = (updates["currency"] as? String) ?: current.currency,
            useHijri = (updates["useHijri"] as? Boolean) ?: current.useHijri,
            expiryAlertDays = (updates["expiryAlertDays"] as? Long) ?: current.expiryAlertDays,
            quietHoursEnabled = (updates["quietHoursEnabled"] as? Boolean) ?: current.quietHoursEnabled
        )
        _userProfile.value = UiState.Success(updated)
        _household.value = _household.value.copy(currency = updated.currency, useHijri = updated.useHijri)
    }

    override fun switchHousehold(householdId: String) = Unit
    override fun joinHousehold(code: String, onError: (String) -> Unit) {
        onError("Sign in with Google to join a shared household.")
    }
    override fun updateMemberRole(targetUid: String, role: HouseholdRole) = Unit
    override fun removeMember(targetUid: String) = Unit

    override fun addPantryItem(item: PantryItem) {
        val id = UUID.randomUUID().toString()
        val created = item.copy(id = id, householdId = "local_hh", status = ItemStatus.ACTIVE.name)
        _pantry.value = listOf(created) + _pantry.value
        appendEvent(created, PantryEventType.ADD, created.quantity)
        emitMsg("تمت إضافة ${created.nameAr}", "Added ${created.nameEn}")
    }

    override fun parseAndExecuteQuickCommand(rawText: String) {
        val parsed = VoiceCommandParser.parse(rawText) ?: run {
            emitMsg("جرّب: أضف 2 كيلو أرز أو Add 2 kg rice", "Try: Add 2 kg rice")
            return
        }
        if (parsed.action == ParsedIntentAction.ADD) {
            val kb = parsed.catalogMatch
            val loc = kb?.defaultLocation ?: StorageLocation.PANTRY
            val days = kb?.suggestedDays(loc, false) ?: 14
            addPantryItem(
                PantryItem(
                    nameAr = parsed.nameAr,
                    nameEn = parsed.nameEn,
                    category = kb?.category ?: "OTHER",
                    storageLocation = loc.name,
                    quantity = parsed.quantity,
                    initialQuantity = parsed.quantity,
                    lowStockThreshold = kb?.lowStockThreshold ?: 0.5,
                    unit = parsed.unit,
                    purchaseEpochMs = System.currentTimeMillis(),
                    expiryEpochMs = if (days > 0) System.currentTimeMillis() + days * dayMs else null,
                    expirySuggested = days > 0,
                    pricePaid = kb?.avgPrice
                )
            )
        } else {
            val target = _pantry.value.firstOrNull {
                it.statusEnum() == ItemStatus.ACTIVE &&
                    (UnitConverter.normalizeText(it.nameAr).contains(UnitConverter.normalizeText(parsed.nameAr)) ||
                        UnitConverter.normalizeText(it.nameEn).contains(UnitConverter.normalizeText(parsed.nameEn)))
            }
            if (target != null) useItemQuantity(target, parsed.quantity)
            else emitMsg("لم يُعثر على ${parsed.nameAr}", "Could not find ${parsed.nameEn}")
        }
    }

    override fun useItemQuantity(item: PantryItem, delta: Double) {
        val nextQty = UnitConverter.roundClean((item.quantity - delta).coerceAtLeast(0.0))
        val nextStatus = if (nextQty <= 0.001) ItemStatus.FINISHED.name else ItemStatus.ACTIVE.name
        _pantry.value = _pantry.value.map {
            if (it.id == item.id) it.copy(quantity = nextQty, status = nextStatus) else it
        }
        appendEvent(item, if (nextQty <= 0.001) PantryEventType.FINISH else PantryEventType.USE, -delta)
        _snackbarEvents.tryEmit(
            SnackbarMessage(
                "تم تحديث ${item.nameAr}",
                "Updated ${item.nameEn}",
                UndoTicket("تراجع", "Undo", item, _household.value)
            )
        )
    }

    override fun freezeItem(item: PantryItem) {
        val kb = ShelfLifeCatalog.bestMatch(item.nameEn.ifBlank { item.nameAr })
        val freezerDays = (kb?.freezerDays ?: 120).coerceAtLeast(60)
        val newExp = System.currentTimeMillis() + freezerDays * dayMs
        _pantry.value = _pantry.value.map {
            if (it.id == item.id) it.copy(
                storageLocation = StorageLocation.FREEZER.name,
                expiryEpochMs = newExp,
                expirySuggested = true
            ) else it
        }
        appendEvent(item, PantryEventType.FREEZE, 0.0)
        _snackbarEvents.tryEmit(
            SnackbarMessage(
                "تم تجميد ${item.nameAr}",
                "Moved ${item.nameEn} to Freezer",
                UndoTicket("تراجع", "Undo", item, _household.value)
            )
        )
    }

    override fun moveItem(item: PantryItem, location: StorageLocation) {
        _pantry.value = _pantry.value.map {
            if (it.id == item.id) it.copy(storageLocation = location.name) else it
        }
        appendEvent(item, PantryEventType.MOVE, 0.0)
        _snackbarEvents.tryEmit(
            SnackbarMessage(
                "تم نقل ${item.nameAr}",
                "Moved ${item.nameEn}",
                UndoTicket("تراجع", "Undo", item, _household.value)
            )
        )
    }

    override fun discardAsWaste(item: PantryItem, reason: WasteReason) {
        val ratio = if (item.initialQuantity > 0.0) (item.quantity / item.initialQuantity).coerceIn(0.0, 1.0) else 1.0
        val cost = UnitConverter.roundClean((item.pricePaid ?: 0.0) * ratio)
        _pantry.value = _pantry.value.map {
            if (it.id == item.id) it.copy(quantity = 0.0, status = ItemStatus.DISCARDED.name) else it
        }
        appendEvent(item, PantryEventType.DISCARD_WASTE, -item.quantity, reason, cost)
        _snackbarEvents.tryEmit(
            SnackbarMessage(
                "تم تسجيل استبعاد ${item.nameAr}",
                "Logged discard for ${item.nameEn}",
                UndoTicket("تراجع", "Undo", item, _household.value)
            )
        )
    }

    override fun snoozeItemAlert(item: PantryItem, days: Int) {
        val until = System.currentTimeMillis() + days * dayMs
        _pantry.value = _pantry.value.map {
            if (it.id == item.id) it.copy(snoozedUntilEpochMs = until) else it
        }
        emitMsg("تم تأجيل التنبيه لـ $days أيام", "Alert snoozed for $days days")
    }

    override fun updatePantryItem(item: PantryItem, updates: Map<String, Any>) {
        _pantry.value = _pantry.value.map { cur ->
            if (cur.id != item.id) cur
            else cur.copy(
                nameAr = (updates["nameAr"] as? String) ?: cur.nameAr,
                nameEn = (updates["nameEn"] as? String) ?: cur.nameEn,
                category = (updates["category"] as? String) ?: cur.category,
                storageLocation = (updates["storageLocation"] as? String) ?: cur.storageLocation,
                quantity = (updates["quantity"] as? Double) ?: cur.quantity,
                unit = (updates["unit"] as? String) ?: cur.unit,
                expiryEpochMs = (updates["expiryEpochMs"] as? Long) ?: cur.expiryEpochMs,
                pricePaid = (updates["pricePaid"] as? Double) ?: cur.pricePaid,
                brand = (updates["brand"] as? String) ?: cur.brand,
                notes = (updates["notes"] as? String) ?: cur.notes
            )
        }
        emitMsg("تم حفظ التعديلات", "Item updated")
    }

    override fun deletePantryItem(item: PantryItem) {
        _pantry.value = _pantry.value.filterNot { it.id == item.id }
        emitMsg("تم حذف ${item.nameAr}", "Deleted ${item.nameEn}")
    }

    override fun performUndo(ticket: UndoTicket) {
        val snap = ticket.itemSnapshot
        _pantry.value = _pantry.value.map { if (it.id == snap.id) snap else it }
        emitMsg("تم التراجع عن الإجراء", "Action undone")
    }

    override fun addShoppingItem(item: ShoppingItem) {
        _shopping.value = listOf(item.copy(id = UUID.randomUUID().toString())) + _shopping.value
        emitMsg("أُضيف ${item.nameAr} لقائمة التسوق", "Added ${item.nameEn} to list")
    }

    override fun addMissingIngredientsToShoppingList(recipeAvail: RecipeAvailability) {
        val added = recipeAvail.missingIngredients.map { st ->
            val kb = ShelfLifeCatalog.bestMatch(st.ingredient.nameEn)
            ShoppingItem(
                id = UUID.randomUUID().toString(),
                nameAr = st.ingredient.nameAr,
                nameEn = st.ingredient.nameEn,
                category = st.ingredient.category,
                storeSection = kb?.category ?: st.ingredient.category,
                quantity = st.neededQty.coerceAtLeast(0.5),
                unit = st.ingredient.unit,
                estimatedPrice = kb?.avgPrice ?: 8.0,
                source = ShoppingSource.RECIPE.name
            )
        }
        _shopping.value = added + _shopping.value
        emitMsg("أُضيفت النواقص لقائمة التسوق", "Missing items added to shopping list")
    }

    override fun toggleShoppingChecked(item: ShoppingItem) {
        _shopping.value = _shopping.value.map {
            if (it.id == item.id) it.copy(checked = !it.checked) else it
        }
    }

    override fun deleteShoppingItem(item: ShoppingItem) {
        _shopping.value = _shopping.value.filterNot { it.id == item.id }
    }

    override fun completeShoppingTrip(storeName: String, checkedItems: List<ShoppingItem>) {
        if (checkedItems.isEmpty()) return
        val newItems = checkedItems.map { s ->
            val kb = ShelfLifeCatalog.bestMatch(s.nameEn)
            val loc = kb?.defaultLocation ?: StorageLocation.PANTRY
            val days = kb?.suggestedDays(loc, false) ?: 14
            PantryItem(
                id = UUID.randomUUID().toString(),
                nameAr = s.nameAr,
                nameEn = s.nameEn,
                category = s.category,
                storageLocation = loc.name,
                quantity = s.quantity,
                initialQuantity = s.quantity,
                unit = s.unit,
                purchaseEpochMs = System.currentTimeMillis(),
                expiryEpochMs = if (days > 0) System.currentTimeMillis() + days * dayMs else null,
                expirySuggested = days > 0,
                pricePaid = s.estimatedPrice
            )
        }
        _pantry.value = newItems + _pantry.value
        val checkedIds = checkedItems.map { it.id }.toSet()
        _shopping.value = _shopping.value.filterNot { it.id in checkedIds }
        val total = checkedItems.sumOf { it.estimatedPrice }
        _purchases.value = listOf(
            PurchaseRecord(
                id = UUID.randomUUID().toString(),
                storeName = storeName,
                purchaseEpochMs = System.currentTimeMillis(),
                totalAmount = total,
                itemCount = checkedItems.size.toLong(),
                source = PurchaseSource.SHOPPING_TRIP.name
            )
        ) + _purchases.value
        emitMsg("تم نقل المشتريات للمخزون", "Moved ${checkedItems.size} items to pantry")
    }

    override fun commitReceiptToPantry(
        storeName: String,
        source: PurchaseSource,
        items: List<PantryItem>,
        totalAmount: Double
    ) {
        if (items.isEmpty()) return
        val prepared = items.map { it.copy(id = UUID.randomUUID().toString(), status = ItemStatus.ACTIVE.name) }
        _pantry.value = prepared + _pantry.value
        _purchases.value = listOf(
            PurchaseRecord(
                id = UUID.randomUUID().toString(),
                storeName = storeName,
                purchaseEpochMs = System.currentTimeMillis(),
                totalAmount = totalAmount,
                itemCount = items.size.toLong(),
                source = source.name
            )
        ) + _purchases.value
        emitMsg("تم حفظ الفاتورة وإضافة ${items.size} أصناف", "Receipt saved (${items.size} items added)")
    }

    override fun cookRecipeWithFefo(
        recipe: QadrRecipe,
        deductions: List<FefoDeductionPlanItem>,
        adults: Int,
        teens: Int,
        children: Int,
        appetite: AppetiteLevel,
        guestMode: Boolean,
        leftover: LeftoverLevel
    ) {
        val dedMap = deductions.associateBy { it.pantryItem.id }
        _pantry.value = _pantry.value.map { item ->
            val d = dedMap[item.id] ?: return@map item
            val st = if (d.remainingAfter <= 0.001) ItemStatus.FINISHED.name else ItemStatus.ACTIVE.name
            appendEvent(item, PantryEventType.COOK_DEDUCT, -d.deductQty)
            item.copy(quantity = d.remainingAfter, status = st)
        }
        _mealLogs.value = listOf(
            MealLog(
                id = UUID.randomUUID().toString(),
                recipeId = recipe.id,
                dishTitleAr = recipe.titleAr,
                dishTitleEn = recipe.titleEn,
                adultsCount = adults.toLong(),
                teensCount = teens.toLong(),
                childrenCount = children.toLong(),
                appetiteLevel = appetite.name,
                guestMode = guestMode,
                leftoverLevel = leftover.name,
                cookedEpochMs = System.currentTimeMillis()
            )
        ) + _mealLogs.value
        emitMsg("بالعافية! تم خصم المكونات وتسجيل الوجبة", "Cooked! Inventory deducted (FEFO) & meal logged")
    }

    override fun saveCustomRecipe(recipe: QadrRecipe) {
        _customRecipes.value = listOf(recipe) + _customRecipes.value
        emitMsg("تم حفظ الوصفة", "Recipe saved")
    }

    override fun assignMealPlan(dayKey: String, slot: MealSlot, recipe: QadrRecipe, servings: Int) {
        _mealPlans.value = _mealPlans.value + MealPlanEntry(
            id = UUID.randomUUID().toString(),
            dayKey = dayKey,
            slot = slot.name,
            recipeId = recipe.id,
            recipeTitleAr = recipe.titleAr,
            recipeTitleEn = recipe.titleEn,
            servings = servings.toLong()
        )
        emitMsg("تمت إضافة الوجبة للجدول", "Added to weekly plan")
    }

    override fun removeMealPlan(planId: String) {
        _mealPlans.value = _mealPlans.value.filterNot { it.id == planId }
    }

    override fun generateShoppingListFromWeeklyPlan() {
        val plans = _mealPlans.value.filter { !it.cooked }
        if (plans.isEmpty()) {
            emitMsg("أضف وجبات لجدول الأسبوع أولاً", "Add meals to your weekly plan first")
            return
        }
        val map = allRecipes.value.associateBy { it.id }
        val newItems = mutableListOf<ShoppingItem>()
        plans.forEach { entry ->
            val recipe = map[entry.recipeId] ?: return@forEach
            val avail = RecipeMatcher.evaluateRecipe(recipe, _pantry.value, entry.servings.toInt())
            avail.missingIngredients.forEach { miss ->
                newItems.add(
                    ShoppingItem(
                        id = UUID.randomUUID().toString(),
                        nameAr = miss.ingredient.nameAr,
                        nameEn = miss.ingredient.nameEn,
                        category = miss.ingredient.category,
                        storeSection = miss.ingredient.category,
                        quantity = miss.neededQty,
                        unit = miss.ingredient.unit,
                        estimatedPrice = ShelfLifeCatalog.bestMatch(miss.ingredient.nameEn)?.avgPrice ?: 8.0,
                        source = ShoppingSource.MEAL_PLAN.name
                    )
                )
            }
        }
        _shopping.value = newItems + _shopping.value
        emitMsg("تم توليد ${newItems.size} أصناف ناقصة", "Generated ${newItems.size} missing items")
    }

    override fun logMealFeedback(
        recipe: QadrRecipe,
        adults: Int,
        teens: Int,
        children: Int,
        appetite: AppetiteLevel,
        guestMode: Boolean,
        leftover: LeftoverLevel
    ) {
        _mealLogs.value = listOf(
            MealLog(
                id = UUID.randomUUID().toString(),
                recipeId = recipe.id,
                dishTitleAr = recipe.titleAr,
                dishTitleEn = recipe.titleEn,
                adultsCount = adults.toLong(),
                teensCount = teens.toLong(),
                childrenCount = children.toLong(),
                appetiteLevel = appetite.name,
                guestMode = guestMode,
                leftoverLevel = leftover.name,
                cookedEpochMs = System.currentTimeMillis()
            )
        ) + _mealLogs.value
        emitMsg("شكراً! سيتعلّم قَدْر من تقييمك للوجبة القادمة", "Feedback saved! Future forecasts will adapt.")
    }

    override fun lookupBarcode(barcode: String) {
        viewModelScope.launch {
            _barcodeLookupResult.value = catalogProvider.lookupBarcode(barcode)
        }
    }

    override fun clearBarcodeLookup() {
        _barcodeLookupResult.value = null
    }

    override fun wipeAccountAndData(onComplete: () -> Unit) {
        _pantry.value = emptyList()
        _shopping.value = emptyList()
        _events.value = emptyList()
        onComplete()
    }

    private fun appendEvent(
        item: PantryItem,
        type: PantryEventType,
        delta: Double,
        wasteReason: WasteReason? = null,
        cost: Double = 0.0
    ) {
        _events.value = listOf(
            PantryEvent(
                id = UUID.randomUUID().toString(),
                householdId = "local_hh",
                itemId = item.id,
                itemNameAr = item.nameAr,
                itemNameEn = item.nameEn,
                category = item.category,
                eventType = type.name,
                deltaQuantity = delta,
                unit = item.unit,
                wasteReason = wasteReason?.name.orEmpty(),
                estimatedCost = cost
            )
        ) + _events.value
    }

    private fun emitMsg(ar: String, en: String) {
        _snackbarEvents.tryEmit(SnackbarMessage(ar, en))
    }

    private fun seedPantryItems(): List<PantryItem> = listOf(
        PantryItem("loc_1", "local_hh", nameAr = "أرز بسمتي", nameEn = "Basmati Rice", category = "GRAINS", storageLocation = StorageLocation.PANTRY.name, quantity = 3.5, initialQuantity = 5.0, lowStockThreshold = 1.0, unit = "kg", purchaseEpochMs = now - 5 * dayMs, expiryEpochMs = now + 180 * dayMs, expirySuggested = true, pricePaid = 38.0),
        PantryItem("loc_2", "local_hh", nameAr = "صدور دجاج", nameEn = "Chicken Breast", category = "POULTRY", storageLocation = StorageLocation.FRIDGE.name, quantity = 1.0, initialQuantity = 1.5, lowStockThreshold = 0.5, unit = "kg", purchaseEpochMs = now - 1 * dayMs, expiryEpochMs = now + 2 * dayMs, expirySuggested = true, pricePaid = 28.0),
        PantryItem("loc_3", "local_hh", nameAr = "طماطم", nameEn = "Tomatoes", category = "VEGETABLES", storageLocation = StorageLocation.FRIDGE.name, quantity = 1.2, initialQuantity = 2.0, lowStockThreshold = 0.5, unit = "kg", purchaseEpochMs = now - 3 * dayMs, expiryEpochMs = now + 2 * dayMs, expirySuggested = true, pricePaid = 9.0),
        PantryItem("loc_4", "local_hh", nameAr = "حليب طازج", nameEn = "Fresh Milk", category = "DAIRY", storageLocation = StorageLocation.FRIDGE.name, quantity = 0.5, initialQuantity = 2.0, lowStockThreshold = 0.5, unit = "L", purchaseEpochMs = now - 4 * dayMs, expiryEpochMs = now + 1 * dayMs, expirySuggested = true, pricePaid = 14.0),
        PantryItem("loc_5", "local_hh", nameAr = "بصل", nameEn = "Onions", category = "VEGETABLES", storageLocation = StorageLocation.PANTRY.name, quantity = 1.5, initialQuantity = 2.0, lowStockThreshold = 0.5, unit = "kg", purchaseEpochMs = now - 6 * dayMs, expiryEpochMs = now + 25 * dayMs, expirySuggested = true, pricePaid = 8.0),
        PantryItem("loc_6", "local_hh", nameAr = "زيت زيتون بكر", nameEn = "Extra Virgin Olive Oil", category = "OILS", storageLocation = StorageLocation.PANTRY.name, quantity = 1.0, initialQuantity = 1.0, lowStockThreshold = 0.2, unit = "bottle", purchaseEpochMs = now - 10 * dayMs, expiryEpochMs = now + 365 * dayMs, expirySuggested = true, pricePaid = 36.0)
    )

    private fun seedEvents(): List<PantryEvent> = listOf(
        PantryEvent("ev_1", "local_hh", itemId = "loc_1", itemNameAr = "أرز بسمتي", itemNameEn = "Basmati Rice", category = "GRAINS", eventType = PantryEventType.COOK_DEDUCT.name, deltaQuantity = -1.5, unit = "kg"),
        PantryEvent("ev_2", "local_hh", itemId = "loc_4", itemNameAr = "حليب طازج", itemNameEn = "Fresh Milk", category = "DAIRY", eventType = PantryEventType.USE.name, deltaQuantity = -1.5, unit = "L")
    )

    private fun seedShoppingItems(): List<ShoppingItem> = listOf(
        ShoppingItem("sh_1", "local_hh", nameAr = "حليب طازج", nameEn = "Fresh Milk", category = "DAIRY", storeSection = "DAIRY", quantity = 2.0, unit = "L", estimatedPrice = 14.0, source = ShoppingSource.LOW_STOCK.name),
        ShoppingItem("sh_2", "local_hh", nameAr = "خبز عربي", nameEn = "Arabic Pita Bread", category = "BAKERY", storeSection = "BAKERY", quantity = 2.0, unit = "pack", estimatedPrice = 4.0, source = ShoppingSource.MANUAL.name)
    )
}
