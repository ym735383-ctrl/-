package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.domain.FefoDeductionPlanItem
import com.example.domain.ShelfLifeCatalog
import com.example.model.AppetiteLevel
import com.example.model.CustomRecipe
import com.example.model.Household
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
import com.example.model.WasteReason
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class PantryAndPlanRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("User must be signed in with Google.")

    private fun <T> observeSubcollection(
        householdId: String,
        subcollection: String,
        clazz: Class<T>,
        orderByField: String? = null,
        descending: Boolean = true
    ): Flow<List<T>> = flow {
        val uid = requireUserId()
        val path = "households/$householdId/$subcollection"
        var query: Query = db.collection("households").document(householdId)
            .collection(subcollection)
            .whereArrayContains("memberUids", uid)
        if (orderByField != null) {
            query = query.orderBy(
                orderByField,
                if (descending) Query.Direction.DESCENDING else Query.Direction.ASCENDING
            )
        }
        emitAll(
            query.snapshots()
                .map { snap -> snap.toObjects(clazz, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fe = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fe == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fe ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observePantryItems(householdId: String): Flow<List<PantryItem>> =
        observeSubcollection(householdId, "pantry_items", PantryItem::class.java)

    fun observePantryEvents(householdId: String): Flow<List<PantryEvent>> =
        observeSubcollection(householdId, "pantry_events", PantryEvent::class.java)

    fun observeShoppingItems(householdId: String): Flow<List<ShoppingItem>> =
        observeSubcollection(householdId, "shopping_items", ShoppingItem::class.java)

    fun observePurchases(householdId: String): Flow<List<PurchaseRecord>> =
        observeSubcollection(householdId, "purchases", PurchaseRecord::class.java)

    fun observeCustomRecipes(householdId: String): Flow<List<CustomRecipe>> =
        observeSubcollection(householdId, "recipes", CustomRecipe::class.java)

    fun observeMealPlans(householdId: String): Flow<List<MealPlanEntry>> =
        observeSubcollection(householdId, "meal_plans", MealPlanEntry::class.java)

    fun observeMealLogs(householdId: String): Flow<List<MealLog>> =
        observeSubcollection(householdId, "meal_logs", MealLog::class.java)

    suspend fun addPantryItem(household: Household, item: PantryItem): Result<String> {
        val path = "households/${household.id}/pantry_items"
        return try {
            val uid = requireUserId()
            val hhRef = db.collection("households").document(household.id)
            val docRef = hhRef.collection("pantry_items").document()
            val payload = mapOf(
                "householdId" to household.id,
                "createdBy" to uid,
                "memberUids" to household.memberUids,
                "nameAr" to item.nameAr.trim().take(120).ifBlank { item.nameEn.trim().take(120) },
                "nameEn" to item.nameEn.trim().take(120).ifBlank { item.nameAr.trim().take(120) },
                "category" to item.category.take(40).ifBlank { "OTHER" },
                "storageLocation" to item.storageLocation,
                "quantity" to item.quantity.coerceIn(0.0, 100_000.0),
                "initialQuantity" to item.initialQuantity.coerceIn(0.0, 100_000.0),
                "lowStockThreshold" to item.lowStockThreshold.coerceIn(0.0, 100_000.0),
                "unit" to item.unit.take(24).ifBlank { "piece" },
                "purchaseEpochMs" to item.purchaseEpochMs,
                "expiryEpochMs" to item.expiryEpochMs,
                "openedEpochMs" to item.openedEpochMs,
                "expirySuggested" to item.expirySuggested,
                "opened" to item.opened,
                "pricePaid" to item.pricePaid,
                "brand" to item.brand.take(80).ifBlank { null },
                "notes" to item.notes.take(400).ifBlank { null },
                "barcode" to item.barcode.take(64).ifBlank { null },
                "status" to ItemStatus.ACTIVE.name,
                "snoozedUntilEpochMs" to item.snoozedUntilEpochMs,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>

            val eventRef = hhRef.collection("pantry_events").document()
            val eventPayload = buildEventMap(
                household = household,
                uid = uid,
                itemId = docRef.id,
                nameAr = payload["nameAr"] as String,
                nameEn = payload["nameEn"] as String,
                category = payload["category"] as String,
                eventType = PantryEventType.ADD,
                deltaQty = item.quantity,
                unit = item.unit,
                estimatedCost = item.pricePaid ?: 0.0
            )
            val batch = db.batch()
            batch.set(docRef, payload)
            batch.set(eventRef, eventPayload)
            batch.commit().await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePantryItemFields(
        household: Household,
        item: PantryItem,
        updates: Map<String, Any>,
        eventType: PantryEventType,
        deltaQty: Double = 0.0,
        wasteReason: WasteReason? = null,
        estimatedCost: Double = 0.0,
        note: String = ""
    ): Result<Unit> {
        val path = "households/${household.id}/pantry_items/${item.id}"
        return try {
            val uid = requireUserId()
            val hhRef = db.collection("households").document(household.id)
            val itemRef = hhRef.collection("pantry_items").document(item.id)
            val safeUpdates = updates.toMutableMap().apply {
                this["updatedAt"] = FieldValue.serverTimestamp()
            }
            val eventRef = hhRef.collection("pantry_events").document()
            val eventPayload = buildEventMap(
                household = household,
                uid = uid,
                itemId = item.id,
                nameAr = (updates["nameAr"] as? String) ?: item.nameAr,
                nameEn = (updates["nameEn"] as? String) ?: item.nameEn,
                category = (updates["category"] as? String) ?: item.category,
                eventType = eventType,
                deltaQty = deltaQty,
                unit = (updates["unit"] as? String) ?: item.unit,
                wasteReason = wasteReason?.name ?: "",
                estimatedCost = estimatedCost,
                note = note
            )
            val batch = db.batch()
            batch.update(itemRef, safeUpdates)
            batch.set(eventRef, eventPayload)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deletePantryItem(householdId: String, itemId: String): Result<Unit> {
        val path = "households/$householdId/pantry_items/$itemId"
        return try {
            requireUserId()
            db.collection("households").document(householdId)
                .collection("pantry_items").document(itemId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun addShoppingItem(household: Household, item: ShoppingItem): Result<Unit> {
        val path = "households/${household.id}/shopping_items"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("households").document(household.id)
                .collection("shopping_items").document()
            val payload = mapOf(
                "householdId" to household.id,
                "createdBy" to uid,
                "memberUids" to household.memberUids,
                "nameAr" to item.nameAr.trim().take(120).ifBlank { item.nameEn.trim().take(120) },
                "nameEn" to item.nameEn.trim().take(120).ifBlank { item.nameAr.trim().take(120) },
                "category" to item.category.take(40).ifBlank { "OTHER" },
                "storeSection" to item.storeSection.take(40).ifBlank { "Pantry" },
                "quantity" to item.quantity.coerceIn(0.05, 100_000.0),
                "unit" to item.unit.take(24).ifBlank { "piece" },
                "estimatedPrice" to item.estimatedPrice.coerceIn(0.0, 1_000_000.0),
                "checked" to item.checked,
                "source" to item.source,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleShoppingChecked(householdId: String, itemId: String, checked: Boolean): Result<Unit> {
        val path = "households/$householdId/shopping_items/$itemId"
        return try {
            requireUserId()
            db.collection("households").document(householdId)
                .collection("shopping_items").document(itemId)
                .update(mapOf("checked" to checked, "updatedAt" to FieldValue.serverTimestamp()))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteShoppingItem(householdId: String, itemId: String): Result<Unit> {
        val path = "households/$householdId/shopping_items/$itemId"
        return try {
            requireUserId()
            db.collection("households").document(householdId)
                .collection("shopping_items").document(itemId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    /**
     * Completes a shopping trip or receipt import atomically:
     * creates N pantry items + N ADD events + 1 PurchaseRecord, and removes checked shopping items.
     */
    suspend fun commitPurchaseAndPantryBatch(
        household: Household,
        storeName: String,
        source: PurchaseSource,
        itemsToAdd: List<PantryItem>,
        shoppingItemIdsToRemove: List<String>,
        totalAmount: Double
    ): Result<Unit> {
        val path = "households/${household.id}/purchases"
        return try {
            val uid = requireUserId()
            val hhRef = db.collection("households").document(household.id)
            val batch = db.batch()
            val nowMs = System.currentTimeMillis()
            val summary = mutableListOf<String>()

            itemsToAdd.take(100).forEach { item ->
                val pRef = hhRef.collection("pantry_items").document()
                val kb = ShelfLifeCatalog.bestMatch(item.nameEn.ifBlank { item.nameAr })
                val loc = item.locationEnum()
                val expiry = item.expiryEpochMs ?: kb?.let {
                    val d = it.suggestedDays(loc, opened = false)
                    if (d > 0) nowMs + d * 86_400_000L else null
                }
                val pMap = mapOf(
                    "householdId" to household.id,
                    "createdBy" to uid,
                    "memberUids" to household.memberUids,
                    "nameAr" to item.nameAr.trim().take(120).ifBlank { item.nameEn },
                    "nameEn" to item.nameEn.trim().take(120).ifBlank { item.nameAr },
                    "category" to item.category.take(40).ifBlank { kb?.category ?: "OTHER" },
                    "storageLocation" to loc.name,
                    "quantity" to item.quantity.coerceIn(0.05, 100_000.0),
                    "initialQuantity" to item.quantity.coerceIn(0.05, 100_000.0),
                    "lowStockThreshold" to (kb?.lowStockThreshold ?: 0.5),
                    "unit" to item.unit.take(24).ifBlank { "piece" },
                    "purchaseEpochMs" to nowMs,
                    "expiryEpochMs" to expiry,
                    "expirySuggested" to (item.expiryEpochMs == null && expiry != null),
                    "opened" to false,
                    "pricePaid" to item.pricePaid,
                    "status" to ItemStatus.ACTIVE.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null } as Map<String, Any>
                batch.set(pRef, pMap)

                val evRef = hhRef.collection("pantry_events").document()
                batch.set(
                    evRef,
                    buildEventMap(
                        household = household,
                        uid = uid,
                        itemId = pRef.id,
                        nameAr = pMap["nameAr"] as String,
                        nameEn = pMap["nameEn"] as String,
                        category = pMap["category"] as String,
                        eventType = PantryEventType.ADD,
                        deltaQty = item.quantity,
                        unit = item.unit,
                        estimatedCost = item.pricePaid ?: 0.0
                    )
                )
                summary.add("${item.nameEn.ifBlank { item.nameAr }} (${item.quantity} ${item.unit})")
            }

            shoppingItemIdsToRemove.forEach { sid ->
                batch.delete(hhRef.collection("shopping_items").document(sid))
            }

            val purchaseRef = hhRef.collection("purchases").document()
            batch.set(
                purchaseRef,
                mapOf(
                    "householdId" to household.id,
                    "createdBy" to uid,
                    "memberUids" to household.memberUids,
                    "storeName" to storeName.trim().take(100).ifBlank { "Grocery Store" },
                    "purchaseEpochMs" to nowMs,
                    "totalAmount" to totalAmount.coerceIn(0.0, 1_000_000.0),
                    "itemCount" to itemsToAdd.size.toLong(),
                    "source" to source.name,
                    "lineItemsSummary" to summary.take(100),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    /**
     * Executes FEFO cooking deductions + records a MealLog.
     */
    suspend fun cookRecipeFefo(
        household: Household,
        recipe: QadrRecipe,
        deductions: List<FefoDeductionPlanItem>,
        adultsCount: Int,
        teensCount: Int,
        childrenCount: Int,
        appetite: AppetiteLevel,
        guestMode: Boolean,
        leftoverLevel: LeftoverLevel
    ): Result<Unit> {
        val path = "households/${household.id}/meal_logs"
        return try {
            val uid = requireUserId()
            val hhRef = db.collection("households").document(household.id)
            val batch = db.batch()

            for (d in deductions) {
                val pRef = hhRef.collection("pantry_items").document(d.pantryItem.id)
                val newStatus = if (d.remainingAfter <= 0.001) ItemStatus.FINISHED.name else ItemStatus.ACTIVE.name
                batch.update(
                    pRef,
                    mapOf(
                        "quantity" to d.remainingAfter,
                        "status" to newStatus,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                val evRef = hhRef.collection("pantry_events").document()
                batch.set(
                    evRef,
                    buildEventMap(
                        household = household,
                        uid = uid,
                        itemId = d.pantryItem.id,
                        nameAr = d.pantryItem.nameAr,
                        nameEn = d.pantryItem.nameEn,
                        category = d.pantryItem.category,
                        eventType = PantryEventType.COOK_DEDUCT,
                        deltaQty = -d.deductQty,
                        unit = d.unit,
                        estimatedCost = 0.0,
                        note = recipe.titleEn
                    )
                )
            }

            val logRef = hhRef.collection("meal_logs").document()
            batch.set(
                logRef,
                mapOf(
                    "householdId" to household.id,
                    "createdBy" to uid,
                    "memberUids" to household.memberUids,
                    "recipeId" to recipe.id,
                    "dishTitleAr" to recipe.titleAr.take(140),
                    "dishTitleEn" to recipe.titleEn.take(140),
                    "adultsCount" to adultsCount.coerceIn(0, 100).toLong(),
                    "teensCount" to teensCount.coerceIn(0, 100).toLong(),
                    "childrenCount" to childrenCount.coerceIn(0, 100).toLong(),
                    "appetiteLevel" to appetite.name,
                    "guestMode" to guestMode,
                    "leftoverLevel" to leftoverLevel.name,
                    "cookedEpochMs" to System.currentTimeMillis(),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveCustomRecipe(household: Household, recipe: QadrRecipe): Result<Unit> {
        val path = "households/${household.id}/recipes"
        return try {
            val uid = requireUserId()
            val ref = db.collection("households").document(household.id).collection("recipes").document()
            val serializedIngredients = recipe.ingredients.take(60).map {
                "${it.nameEn}|${it.nameAr}|${it.quantity}|${it.unit}|${it.category}"
            }
            ref.set(
                mapOf(
                    "householdId" to household.id,
                    "createdBy" to uid,
                    "memberUids" to household.memberUids,
                    "titleAr" to recipe.titleAr.take(140).ifBlank { recipe.titleEn },
                    "titleEn" to recipe.titleEn.take(140).ifBlank { recipe.titleAr },
                    "cuisine" to recipe.cuisine.take(50).ifBlank { "Arabic" },
                    "servings" to recipe.servings.coerceIn(1, 100).toLong(),
                    "prepMinutes" to recipe.prepMinutes.coerceIn(1, 1440).toLong(),
                    "tags" to recipe.tags.take(15),
                    "ingredients" to serializedIngredients,
                    "stepsAr" to recipe.stepsAr.take(40),
                    "stepsEn" to recipe.stepsEn.take(40),
                    "caloriesPerServing" to recipe.caloriesPerServing.coerceIn(0, 10000).toLong(),
                    "favorite" to recipe.favorite,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun addMealPlanEntry(
        household: Household,
        dayKey: String,
        slot: MealSlot,
        recipe: QadrRecipe,
        servings: Int
    ): Result<Unit> {
        val path = "households/${household.id}/meal_plans"
        return try {
            val uid = requireUserId()
            val ref = db.collection("households").document(household.id).collection("meal_plans").document()
            ref.set(
                mapOf(
                    "householdId" to household.id,
                    "createdBy" to uid,
                    "memberUids" to household.memberUids,
                    "dayKey" to dayKey,
                    "slot" to slot.name,
                    "recipeId" to recipe.id,
                    "recipeTitleAr" to recipe.titleAr.take(140),
                    "recipeTitleEn" to recipe.titleEn.take(140),
                    "servings" to servings.coerceIn(1, 100).toLong(),
                    "cooked" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteMealPlanEntry(householdId: String, planId: String): Result<Unit> {
        val path = "households/$householdId/meal_plans/$planId"
        return try {
            requireUserId()
            db.collection("households").document(householdId)
                .collection("meal_plans").document(planId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun logQuickMealFeedback(
        household: Household,
        recipe: QadrRecipe,
        adults: Int,
        teens: Int,
        children: Int,
        appetite: AppetiteLevel,
        guestMode: Boolean,
        leftover: LeftoverLevel
    ): Result<Unit> = cookRecipeFefo(
        household = household,
        recipe = recipe,
        deductions = emptyList(),
        adultsCount = adults,
        teensCount = teens,
        childrenCount = children,
        appetite = appetite,
        guestMode = guestMode,
        leftoverLevel = leftover
    )

    private fun buildEventMap(
        household: Household,
        uid: String,
        itemId: String,
        nameAr: String,
        nameEn: String,
        category: String,
        eventType: PantryEventType,
        deltaQty: Double,
        unit: String,
        wasteReason: String = "",
        estimatedCost: Double = 0.0,
        note: String = ""
    ): Map<String, Any> {
        return mapOf(
            "householdId" to household.id,
            "createdBy" to uid,
            "memberUids" to household.memberUids,
            "itemId" to itemId,
            "itemNameAr" to nameAr.take(120),
            "itemNameEn" to nameEn.take(120),
            "category" to category.take(40),
            "eventType" to eventType.name,
            "deltaQuantity" to deltaQty,
            "unit" to unit.take(24),
            "wasteReason" to wasteReason.take(40).ifBlank { null },
            "estimatedCost" to estimatedCost.coerceIn(0.0, 1_000_000.0),
            "note" to note.take(300).ifBlank { null },
            "createdAt" to FieldValue.serverTimestamp()
        ).filterValues { it != null } as Map<String, Any>
    }
}
