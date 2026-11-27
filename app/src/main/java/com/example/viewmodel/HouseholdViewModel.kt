package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.HouseholdCoreRepository
import com.example.data.firebase.PantryAndPlanRepository
import com.example.domain.FefoDeductionPlanItem
import com.example.domain.FoodKnowledgeEntry
import com.example.domain.HybridProductCatalogProvider
import com.example.domain.CatalogProductResult
import com.example.domain.ParsedIntentAction
import com.example.domain.RecipeAvailability
import com.example.domain.RecipeCatalog
import com.example.domain.RecipeMatcher
import com.example.domain.ShelfLifeCatalog
import com.example.domain.UnitConverter
import com.example.domain.VoiceCommandParser
import com.example.model.AppetiteLevel
import com.example.model.CustomRecipe
import com.example.model.ExpiryState
import com.example.model.Household
import com.example.model.HouseholdRole
import com.example.model.ItemStatus
import com.example.model.LeftoverLevel
import com.example.model.MealLog
import com.example.model.MealPlanEntry
import com.example.model.MealSlot
import com.example.model.PantryEvent
import com.example.model.PantryEventType
import com.example.model.PantryItem
import com.example.model.PurchaseRecord
import com.example.model.PurchaseSource
import com.example.model.QadrRecipe
import com.example.model.ShoppingItem
import com.example.model.ShoppingSource
import com.example.model.StorageLocation
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.model.WasteReason
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class UndoTicket(
    val labelAr: String,
    val labelEn: String,
    val itemSnapshot: PantryItem,
    val household: Household
)

data class SnackbarMessage(
    val messageAr: String,
    val messageEn: String,
    val undoTicket: UndoTicket? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class HouseholdViewModel(
    private val coreRepo: HouseholdCoreRepository,
    private val pantryRepo: PantryAndPlanRepository,
    override val currentUserId: String,
    initialLanguage: String = "ar"
) : ViewModel(), QadrSessionPort {

    override val isLocalMode: Boolean = false
    private var autoProvisionAttempted = false

    private val catalogProvider = HybridProductCatalogProvider()

    private val _snackbarEvents = MutableSharedFlow<SnackbarMessage>(extraBufferCapacity = 8)
    override val snackbarEvents: SharedFlow<SnackbarMessage> = _snackbarEvents.asSharedFlow()

    private val _actionBusy = MutableStateFlow(false)
    val actionBusy: StateFlow<Boolean> = _actionBusy.asStateFlow()

    private val _autoSetupError = MutableStateFlow<String?>(null)
    val autoSetupError: StateFlow<String?> = _autoSetupError.asStateFlow()

    private val _barcodeLookupResult = MutableStateFlow<CatalogProductResult?>(null)
    override val barcodeLookupResult: StateFlow<CatalogProductResult?> = _barcodeLookupResult.asStateFlow()

    init {
        viewModelScope.launch {
            coreRepo.ensureUserProfile(initialLanguage)
        }
    }

    private fun <T> Flow<T>.toUiStateFlow(): Flow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val fe = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fe == null && error is CancellationException) throw error
                val root = fe ?: error
                emit(UiState.Error(root.message ?: "Failed to load data"))
            }

    override val userProfileState: StateFlow<UiState<UserProfile?>> =
        coreRepo.observeUserProfile(currentUserId)
            .toUiStateFlow()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val householdsState: StateFlow<UiState<List<Household>>> =
        coreRepo.observeHouseholds(currentUserId)
            .toUiStateFlow()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val activeHousehold: StateFlow<Household?> = combine(userProfileState, householdsState) { profState, hhState ->
        val list = (hhState as? UiState.Success)?.data ?: emptyList()
        val preferredId = (profState as? UiState.Success)?.data?.activeHouseholdId.orEmpty()
        list.firstOrNull { it.id == preferredId } ?: list.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    override val pantryItemsState: StateFlow<UiState<List<PantryItem>>> = activeHousehold
        .flatMapLatest { hh ->
            if (hh == null) flowOf(UiState.Success(emptyList()))
            else pantryRepo.observePantryItems(hh.id).toUiStateFlow()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    override val pantryEventsState: StateFlow<UiState<List<PantryEvent>>> = activeHousehold
        .flatMapLatest { hh ->
            if (hh == null) flowOf(UiState.Success(emptyList()))
            else pantryRepo.observePantryEvents(hh.id).toUiStateFlow()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    override val shoppingItemsState: StateFlow<UiState<List<ShoppingItem>>> = activeHousehold
        .flatMapLatest { hh ->
            if (hh == null) flowOf(UiState.Success(emptyList()))
            else pantryRepo.observeShoppingItems(hh.id).toUiStateFlow()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    override val purchasesState: StateFlow<UiState<List<PurchaseRecord>>> = activeHousehold
        .flatMapLatest { hh ->
            if (hh == null) flowOf(UiState.Success(emptyList()))
            else pantryRepo.observePurchases(hh.id).toUiStateFlow()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val customRecipesState: StateFlow<UiState<List<CustomRecipe>>> = activeHousehold
        .flatMapLatest { hh ->
            if (hh == null) flowOf(UiState.Success(emptyList()))
            else pantryRepo.observeCustomRecipes(hh.id).toUiStateFlow()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    override val mealPlansState: StateFlow<UiState<List<MealPlanEntry>>> = activeHousehold
        .flatMapLatest { hh ->
            if (hh == null) flowOf(UiState.Success(emptyList()))
            else pantryRepo.observeMealPlans(hh.id).toUiStateFlow()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    override val mealLogsState: StateFlow<UiState<List<MealLog>>> = activeHousehold
        .flatMapLatest { hh ->
            if (hh == null) flowOf(UiState.Success(emptyList()))
            else pantryRepo.observeMealLogs(hh.id).toUiStateFlow()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    override val allRecipes: StateFlow<List<QadrRecipe>> = customRecipesState.map { state ->
        val custom = (state as? UiState.Success)?.data?.map { RecipeCatalog.fromCustom(it) } ?: emptyList()
        custom + RecipeCatalog.builtInRecipes
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), RecipeCatalog.builtInRecipes)

    override val rankedSuggestions: StateFlow<List<RecipeAvailability>> = combine(
        allRecipes,
        pantryItemsState,
        userProfileState
    ) { recipes, pantryState, profState ->
        val items = (pantryState as? UiState.Success)?.data ?: emptyList()
        val alertDays = ((profState as? UiState.Success)?.data?.expiryAlertDays ?: 3L).toInt()
        RecipeMatcher.rankTodaysSuggestions(recipes, items, alertDays)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    fun ensureDefaultHouseholdIfEmpty(language: String) {
        if (autoProvisionAttempted || _actionBusy.value) return
        autoProvisionAttempted = true
        _autoSetupError.value = null
        createHousehold(
            name = if (language == "ar") "منزلنا" else "Our Home",
            adults = 2,
            children = 2,
            currency = "SAR",
            useHijri = true,
            starterStaples = ShelfLifeCatalog.starterStaples.take(6),
            onError = { err -> _autoSetupError.value = err }
        )
    }

    fun createHousehold(
        name: String,
        adults: Int,
        children: Int,
        currency: String,
        useHijri: Boolean,
        starterStaples: List<FoodKnowledgeEntry>,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            _actionBusy.value = true
            val res = coreRepo.createHousehold(
                name = name,
                adultCount = adults,
                childCount = children,
                currency = currency,
                useHijri = useHijri,
                dietaryPrefs = listOf("HALAL"),
                allergens = emptyList(),
                starterStaples = starterStaples
            )
            _actionBusy.value = false
            res.onFailure { onError(it.localizedMessage ?: "Failed to create household") }
        }
    }

    override fun joinHousehold(code: String, onError: (String) -> Unit) {
        viewModelScope.launch {
            _actionBusy.value = true
            val res = coreRepo.joinHouseholdByInviteCode(code)
            _actionBusy.value = false
            res.onFailure { onError(it.localizedMessage ?: "Failed to join household") }
        }
    }

    override fun updateUserPrefs(updates: Map<String, Any>) {
        viewModelScope.launch {
            coreRepo.updateUserPreferences(updates).onFailure {
                emitMessage("تعذر حفظ الإعدادات", "Failed to save preference")
            }
        }
    }

    override fun switchHousehold(householdId: String) {
        updateUserPrefs(mapOf("activeHouseholdId" to householdId))
    }

    override fun updateMemberRole(targetUid: String, role: HouseholdRole) {
        val hh = activeHousehold.value ?: return
        viewModelScope.launch {
            coreRepo.updateMemberRole(hh, targetUid, role)
                .onSuccess { emitMessage("تم تحديث الدور", "Member role updated") }
                .onFailure { emitMessage("تعذر تحديث الدور", it.localizedMessage ?: "Role update failed") }
        }
    }

    override fun removeMember(targetUid: String) {
        val hh = activeHousehold.value ?: return
        viewModelScope.launch {
            coreRepo.removeMember(hh, targetUid)
                .onSuccess { emitMessage("تمت إزالة العضو", "Member removed") }
                .onFailure { emitMessage("تعذر إزالة العضو", it.localizedMessage ?: "Remove failed") }
        }
    }

    override fun addPantryItem(item: PantryItem) {
        val hh = activeHousehold.value ?: return
        viewModelScope.launch {
            pantryRepo.addPantryItem(hh, item)
                .onSuccess { emitMessage("تمت إضافة ${item.nameAr}", "Added ${item.nameEn}") }
                .onFailure { emitMessage("تعذر إضافة الصنف", it.localizedMessage ?: "Add failed") }
        }
    }

    override fun parseAndExecuteQuickCommand(rawText: String) {
        val hh = activeHousehold.value ?: return
        val parsed = VoiceCommandParser.parse(rawText)
        if (parsed == null) {
            emitMessage("جرّب: أضف 2 كيلو أرز أو Add 2 kg rice", "Try: Add 2 kg rice or 3 bottles milk")
            return
        }
        viewModelScope.launch {
            if (parsed.action == ParsedIntentAction.ADD) {
                val kb = parsed.catalogMatch
                val loc = kb?.defaultLocation ?: StorageLocation.PANTRY
                val now = System.currentTimeMillis()
                val days = kb?.suggestedDays(loc, false) ?: 14
                val item = PantryItem(
                    nameAr = parsed.nameAr,
                    nameEn = parsed.nameEn,
                    category = kb?.category ?: "OTHER",
                    storageLocation = loc.name,
                    quantity = parsed.quantity,
                    initialQuantity = parsed.quantity,
                    lowStockThreshold = kb?.lowStockThreshold ?: 0.5,
                    unit = parsed.unit,
                    purchaseEpochMs = now,
                    expiryEpochMs = if (days > 0) now + days * 86_400_000L else null,
                    expirySuggested = days > 0,
                    pricePaid = kb?.avgPrice
                )
                pantryRepo.addPantryItem(hh, item)
                    .onSuccess { emitMessage("تمت إضافة ${parsed.quantity} ${parsed.nameAr}", "Added ${parsed.quantity} ${parsed.unit} ${parsed.nameEn}") }
            } else {
                val items = (pantryItemsState.value as? UiState.Success)?.data ?: emptyList()
                val target = items.firstOrNull {
                    it.statusEnum() == ItemStatus.ACTIVE &&
                        (UnitConverter.normalizeText(it.nameAr).contains(UnitConverter.normalizeText(parsed.nameAr)) ||
                            UnitConverter.normalizeText(it.nameEn).contains(UnitConverter.normalizeText(parsed.nameEn)))
                }
                if (target != null) {
                    useItemQuantity(target, parsed.quantity)
                } else {
                    emitMessage("لم يُعثر على ${parsed.nameAr} في المخزون", "Could not find ${parsed.nameEn} in pantry")
                }
            }
        }
    }

    override fun useItemQuantity(item: PantryItem, delta: Double) {
        val hh = activeHousehold.value ?: return
        val nextQty = UnitConverter.roundClean((item.quantity - delta).coerceAtLeast(0.0))
        val nextStatus = if (nextQty <= 0.001) ItemStatus.FINISHED.name else ItemStatus.ACTIVE.name
        val eventType = if (nextQty <= 0.001) PantryEventType.FINISH else PantryEventType.USE
        viewModelScope.launch {
            pantryRepo.updatePantryItemFields(
                household = hh,
                item = item,
                updates = mapOf("quantity" to nextQty, "status" to nextStatus),
                eventType = eventType,
                deltaQty = -delta
            ).onSuccess {
                _snackbarEvents.tryEmit(
                    SnackbarMessage(
                        messageAr = "تم تحديث ${item.nameAr}",
                        messageEn = "Updated ${item.nameEn}",
                        undoTicket = UndoTicket("تراجع", "Undo", item, hh)
                    )
                )
            }
        }
    }

    override fun freezeItem(item: PantryItem) {
        val hh = activeHousehold.value ?: return
        val kb = ShelfLifeCatalog.bestMatch(item.nameEn.ifBlank { item.nameAr })
        val freezerDays = (kb?.freezerDays ?: 120).coerceAtLeast(60)
        val newExpiry = System.currentTimeMillis() + freezerDays * 86_400_000L
        viewModelScope.launch {
            pantryRepo.updatePantryItemFields(
                household = hh,
                item = item,
                updates = mapOf(
                    "storageLocation" to StorageLocation.FREEZER.name,
                    "expiryEpochMs" to newExpiry,
                    "expirySuggested" to true
                ),
                eventType = PantryEventType.FREEZE
            ).onSuccess {
                _snackbarEvents.tryEmit(
                    SnackbarMessage(
                        messageAr = "تم تجميد ${item.nameAr} وتحديث الصلاحية",
                        messageEn = "Moved ${item.nameEn} to Freezer & updated expiry",
                        undoTicket = UndoTicket("تراجع", "Undo", item, hh)
                    )
                )
            }
        }
    }

    override fun moveItem(item: PantryItem, location: StorageLocation) {
        val hh = activeHousehold.value ?: return
        viewModelScope.launch {
            pantryRepo.updatePantryItemFields(
                household = hh,
                item = item,
                updates = mapOf("storageLocation" to location.name),
                eventType = PantryEventType.MOVE
            ).onSuccess {
                _snackbarEvents.tryEmit(
                    SnackbarMessage(
                        messageAr = "تم نقل ${item.nameAr}",
                        messageEn = "Moved ${item.nameEn}",
                        undoTicket = UndoTicket("تراجع", "Undo", item, hh)
                    )
                )
            }
        }
    }

    override fun discardAsWaste(item: PantryItem, reason: WasteReason) {
        val hh = activeHousehold.value ?: return
        val unitRatio = if (item.initialQuantity > 0.0) (item.quantity / item.initialQuantity).coerceIn(0.0, 1.0) else 1.0
        val wastedCost = UnitConverter.roundClean((item.pricePaid ?: 0.0) * unitRatio)
        viewModelScope.launch {
            pantryRepo.updatePantryItemFields(
                household = hh,
                item = item,
                updates = mapOf("quantity" to 0.0, "status" to ItemStatus.DISCARDED.name),
                eventType = PantryEventType.DISCARD_WASTE,
                deltaQty = -item.quantity,
                wasteReason = reason,
                estimatedCost = wastedCost
            ).onSuccess {
                _snackbarEvents.tryEmit(
                    SnackbarMessage(
                        messageAr = "تم تسجيل استبعاد ${item.nameAr}",
                        messageEn = "Logged discard for ${item.nameEn}",
                        undoTicket = UndoTicket("تراجع", "Undo", item, hh)
                    )
                )
            }
        }
    }

    override fun snoozeItemAlert(item: PantryItem, days: Int) {
        val hh = activeHousehold.value ?: return
        val until = System.currentTimeMillis() + days * 86_400_000L
        viewModelScope.launch {
            pantryRepo.updatePantryItemFields(
                household = hh,
                item = item,
                updates = mapOf("snoozedUntilEpochMs" to until),
                eventType = PantryEventType.EDIT,
                note = "Snoozed ${days}d"
            ).onSuccess {
                emitMessage("تم تأجيل التنبيه لـ $days أيام", "Alert snoozed for $days days")
            }
        }
    }

    override fun updatePantryItem(item: PantryItem, updates: Map<String, Any>) {
        val hh = activeHousehold.value ?: return
        viewModelScope.launch {
            pantryRepo.updatePantryItemFields(
                household = hh,
                item = item,
                updates = updates,
                eventType = PantryEventType.EDIT
            ).onSuccess { emitMessage("تم حفظ التعديلات", "Item updated") }
        }
    }

    override fun deletePantryItem(item: PantryItem) {
        val hh = activeHousehold.value ?: return
        viewModelScope.launch {
            pantryRepo.deletePantryItem(hh.id, item.id)
                .onSuccess { emitMessage("تم حذف ${item.nameAr}", "Deleted ${item.nameEn}") }
        }
    }

    override fun performUndo(ticket: UndoTicket) {
        val snap = ticket.itemSnapshot
        val restoreMap = mutableMapOf<String, Any>(
            "quantity" to snap.quantity,
            "status" to snap.status,
            "storageLocation" to snap.storageLocation
        )
        snap.expiryEpochMs?.let { restoreMap["expiryEpochMs"] = it }
        viewModelScope.launch {
            pantryRepo.updatePantryItemFields(
                household = ticket.household,
                item = snap,
                updates = restoreMap,
                eventType = PantryEventType.EDIT,
                note = "Undo"
            ).onSuccess { emitMessage("تم التراجع عن الإجراء", "Action undone") }
        }
    }

    override fun addShoppingItem(item: ShoppingItem) {
        val hh = activeHousehold.value ?: return
        viewModelScope.launch {
            pantryRepo.addShoppingItem(hh, item)
                .onSuccess { emitMessage("أُضيف ${item.nameAr} لقائمة التسوق", "Added ${item.nameEn} to list") }
        }
    }

    override fun addMissingIngredientsToShoppingList(recipeAvail: RecipeAvailability) {
        val hh = activeHousehold.value ?: return
        viewModelScope.launch {
            recipeAvail.missingIngredients.forEach { st ->
                val kb = ShelfLifeCatalog.bestMatch(st.ingredient.nameEn)
                pantryRepo.addShoppingItem(
                    hh,
                    ShoppingItem(
                        nameAr = st.ingredient.nameAr,
                        nameEn = st.ingredient.nameEn,
                        category = st.ingredient.category,
                        storeSection = kb?.category ?: st.ingredient.category,
                        quantity = st.neededQty.coerceAtLeast(0.5),
                        unit = st.ingredient.unit,
                        estimatedPrice = kb?.avgPrice ?: 8.0,
                        source = ShoppingSource.RECIPE.name
                    )
                )
            }
            emitMessage("أُضيفت النواقص لقائمة التسوق", "Missing items added to shopping list")
        }
    }

    override fun toggleShoppingChecked(item: ShoppingItem) {
        val hh = activeHousehold.value ?: return
        viewModelScope.launch {
            pantryRepo.toggleShoppingChecked(hh.id, item.id, !item.checked)
        }
    }

    override fun deleteShoppingItem(item: ShoppingItem) {
        val hh = activeHousehold.value ?: return
        viewModelScope.launch {
            pantryRepo.deleteShoppingItem(hh.id, item.id)
        }
    }

    override fun completeShoppingTrip(storeName: String, checkedItems: List<ShoppingItem>) {
        val hh = activeHousehold.value ?: return
        if (checkedItems.isEmpty()) return
        val pantryItems = checkedItems.map { s ->
            PantryItem(
                nameAr = s.nameAr,
                nameEn = s.nameEn,
                category = s.category,
                storageLocation = (ShelfLifeCatalog.bestMatch(s.nameEn)?.defaultLocation ?: StorageLocation.PANTRY).name,
                quantity = s.quantity,
                initialQuantity = s.quantity,
                unit = s.unit,
                pricePaid = s.estimatedPrice
            )
        }
        val total = checkedItems.sumOf { it.estimatedPrice }
        viewModelScope.launch {
            pantryRepo.commitPurchaseAndPantryBatch(
                household = hh,
                storeName = storeName,
                source = PurchaseSource.SHOPPING_TRIP,
                itemsToAdd = pantryItems,
                shoppingItemIdsToRemove = checkedItems.map { it.id },
                totalAmount = total
            ).onSuccess {
                emitMessage("تم نقل ${checkedItems.size} أصناف للمخزون وتسجيل المشتريات", "Moved ${checkedItems.size} items to pantry")
            }
        }
    }

    override fun commitReceiptToPantry(
        storeName: String,
        source: PurchaseSource,
        items: List<PantryItem>,
        totalAmount: Double
    ) {
        val hh = activeHousehold.value ?: return
        if (items.isEmpty()) return
        viewModelScope.launch {
            pantryRepo.commitPurchaseAndPantryBatch(
                household = hh,
                storeName = storeName,
                source = source,
                itemsToAdd = items,
                shoppingItemIdsToRemove = emptyList(),
                totalAmount = totalAmount
            ).onSuccess {
                emitMessage("تم حفظ الفاتورة وإضافة ${items.size} أصناف للمخزون", "Receipt saved (${items.size} items added)")
            }
        }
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
        val hh = activeHousehold.value ?: return
        viewModelScope.launch {
            pantryRepo.cookRecipeFefo(hh, recipe, deductions, adults, teens, children, appetite, guestMode, leftover)
                .onSuccess {
                    emitMessage("بالعافية! تم خصم المكونات وتسجيل الوجبة", "Cooked! Inventory deducted (FEFO) & meal logged")
                }
        }
    }

    override fun saveCustomRecipe(recipe: QadrRecipe) {
        val hh = activeHousehold.value ?: return
        viewModelScope.launch {
            pantryRepo.saveCustomRecipe(hh, recipe)
                .onSuccess { emitMessage("تم حفظ الوصفة في مكتبة المنزل", "Recipe saved to household library") }
        }
    }

    override fun assignMealPlan(dayKey: String, slot: MealSlot, recipe: QadrRecipe, servings: Int) {
        val hh = activeHousehold.value ?: return
        viewModelScope.launch {
            pantryRepo.addMealPlanEntry(hh, dayKey, slot, recipe, servings)
                .onSuccess { emitMessage("تمت إضافة الوجبة للجدول", "Added to weekly plan") }
        }
    }

    override fun removeMealPlan(planId: String) {
        val hh = activeHousehold.value ?: return
        viewModelScope.launch {
            pantryRepo.deleteMealPlanEntry(hh.id, planId)
        }
    }

    override fun generateShoppingListFromWeeklyPlan() {
        val hh = activeHousehold.value ?: return
        val plans = (mealPlansState.value as? UiState.Success)?.data ?: emptyList()
        val pantry = (pantryItemsState.value as? UiState.Success)?.data ?: emptyList()
        val recipes = allRecipes.value.associateBy { it.id }

        if (plans.isEmpty()) {
            emitMessage("أضف وجبات لجدول الأسبوع أولاً", "Add meals to your weekly plan first")
            return
        }

        viewModelScope.launch {
            val missingAgg = mutableMapOf<String, ShoppingItem>()
            plans.filter { !it.cooked }.forEach { entry ->
                val recipe = recipes[entry.recipeId] ?: return@forEach
                val avail = RecipeMatcher.evaluateRecipe(recipe, pantry, entry.servings.toInt())
                avail.missingIngredients.forEach { miss ->
                    val key = UnitConverter.normalizeText(miss.ingredient.nameEn)
                    val kb = ShelfLifeCatalog.bestMatch(miss.ingredient.nameEn)
                    val prev = missingAgg[key]
                    if (prev == null) {
                        missingAgg[key] = ShoppingItem(
                            nameAr = miss.ingredient.nameAr,
                            nameEn = miss.ingredient.nameEn,
                            category = miss.ingredient.category,
                            storeSection = miss.ingredient.category,
                            quantity = miss.neededQty,
                            unit = miss.ingredient.unit,
                            estimatedPrice = kb?.avgPrice ?: 8.0,
                            source = ShoppingSource.MEAL_PLAN.name
                        )
                    } else {
                        missingAgg[key] = prev.copy(quantity = UnitConverter.roundClean(prev.quantity + miss.neededQty))
                    }
                }
            }
            missingAgg.values.forEach { pantryRepo.addShoppingItem(hh, it) }
            emitMessage(
                "تم توليد ${missingAgg.size} أصناف ناقصة في قائمة التسوق",
                "Generated ${missingAgg.size} net missing items to shopping list"
            )
        }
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
        val hh = activeHousehold.value ?: return
        viewModelScope.launch {
            pantryRepo.logQuickMealFeedback(hh, recipe, adults, teens, children, appetite, guestMode, leftover)
                .onSuccess {
                    emitMessage("شكراً! سيتعلّم قَدْر من تقييمك للوجبة القادمة", "Feedback saved! Future forecasts will adapt.")
                }
        }
    }

    override fun lookupBarcode(barcode: String) {
        viewModelScope.launch {
            _actionBusy.value = true
            _barcodeLookupResult.value = catalogProvider.lookupBarcode(barcode)
            _actionBusy.value = false
        }
    }

    override fun clearBarcodeLookup() {
        _barcodeLookupResult.value = null
    }

    override fun wipeAccountAndData(onComplete: () -> Unit) {
        val hh = activeHousehold.value
        viewModelScope.launch {
            coreRepo.wipeUserAccountAndData(hh).onSuccess { onComplete() }
        }
    }

    private fun emitMessage(ar: String, en: String) {
        _snackbarEvents.tryEmit(SnackbarMessage(ar, en))
    }
}
