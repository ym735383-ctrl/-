package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.domain.FoodKnowledgeEntry
import com.example.model.Household
import com.example.model.HouseholdRole
import com.example.model.ItemStatus
import com.example.model.NumeralStyle
import com.example.model.ThemeMode
import com.example.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

class HouseholdCoreRepository(
    val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    fun requireUserId(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("User must be signed in with Google.")

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Session UID mismatch" }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    val fe = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fe == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fe ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeHouseholds(userId: String): Flow<List<Household>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Session UID mismatch" }
        val path = "households"
        emitAll(
            db.collection("households")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Household::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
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

    suspend fun ensureUserProfile(defaultLanguage: String): Result<UserProfile> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (snap.exists()) {
                val existing = snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                if (existing != null) return Result.success(existing)
            }
            val user = auth.currentUser
            val name = (user?.displayName ?: user?.email?.substringBefore("@") ?: "QADR User").take(80).ifBlank { "QADR User" }
            val email = (user?.email ?: "").take(150)
            val lang = if (defaultLanguage == "en") "en" else "ar"
            val payload = mapOf(
                "userId" to uid,
                "displayName" to name,
                "email" to email,
                "activeHouseholdId" to "",
                "language" to lang,
                "themeMode" to ThemeMode.LIGHT.name,
                "numeralStyle" to NumeralStyle.WESTERN.name,
                "currency" to "SAR",
                "useHijri" to true,
                "defaultAdults" to 2L,
                "defaultChildren" to 2L,
                "expiryAlertDays" to 3L,
                "quietHoursEnabled" to true,
                "quietStartHour" to 22L,
                "quietEndHour" to 7L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            val created = docRef.get().await().toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: UserProfile(id = uid, userId = uid, displayName = name, email = email, language = lang)
            Result.success(created)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateUserPreferences(updates: Map<String, Any>): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            val safeUpdates = updates.toMutableMap().apply {
                this["updatedAt"] = FieldValue.serverTimestamp()
            }
            db.collection("users").document(uid).update(safeUpdates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createHousehold(
        name: String,
        adultCount: Int,
        childCount: Int,
        currency: String,
        useHijri: Boolean,
        dietaryPrefs: List<String>,
        allergens: List<String>,
        starterStaples: List<FoodKnowledgeEntry>
    ): Result<String> {
        var path = "households"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim().take(80).ifBlank { "My Home" }
            val user = auth.currentUser
            val memberName = (user?.displayName ?: user?.email?.substringBefore("@") ?: "Owner").take(60)
            val hhRef = db.collection("households").document()
            val hhId = hhRef.id
            path = hhRef.path

            val inviteCode = generateInviteCode()
            val hhPayload = mapOf(
                "ownerId" to uid,
                "name" to cleanName,
                "inviteCode" to inviteCode,
                "memberUids" to listOf(uid),
                "editorUids" to listOf(uid),
                "memberRoles" to mapOf(uid to HouseholdRole.OWNER.name),
                "memberNames" to mapOf(uid to memberName),
                "adultCount" to adultCount.coerceIn(1, 50).toLong(),
                "childCount" to childCount.coerceIn(0, 50).toLong(),
                "currency" to currency.take(8).ifBlank { "SAR" },
                "useHijri" to useHijri,
                "dietaryPrefs" to dietaryPrefs.take(15),
                "allergens" to allergens.take(15),
                "zeroWasteStreakWeeks" to 1L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            hhRef.set(hhPayload).await()

            val inviteRef = db.collection("household_invites").document(inviteCode)
            inviteRef.set(
                mapOf(
                    "householdId" to hhId,
                    "householdName" to cleanName,
                    "ownerId" to uid,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            // Seed selected starter staples
            val nowMs = System.currentTimeMillis()
            if (starterStaples.isNotEmpty()) {
                val batch = db.batch()
                starterStaples.take(20).forEach { food ->
                    val itemRef = hhRef.collection("pantry_items").document()
                    val days = food.suggestedDays(food.defaultLocation, opened = false)
                    val expiryMs = if (days > 0) nowMs + days * 86_400_000L else null
                    val itemMap = mapOf(
                        "householdId" to hhId,
                        "createdBy" to uid,
                        "memberUids" to listOf(uid),
                        "nameAr" to food.nameAr,
                        "nameEn" to food.nameEn,
                        "category" to food.category,
                        "storageLocation" to food.defaultLocation.name,
                        "quantity" to 1.0,
                        "initialQuantity" to 1.0,
                        "lowStockThreshold" to food.lowStockThreshold,
                        "unit" to food.defaultUnit,
                        "purchaseEpochMs" to nowMs,
                        "expiryEpochMs" to expiryMs,
                        "expirySuggested" to (expiryMs != null),
                        "opened" to false,
                        "pricePaid" to food.avgPrice,
                        "status" to ItemStatus.ACTIVE.name,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ).filterValues { it != null } as Map<String, Any>
                    batch.set(itemRef, itemMap)
                }
                batch.commit().await()
            }

            db.collection("users").document(uid).update(
                mapOf(
                    "activeHouseholdId" to hhId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(hhId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun joinHouseholdByInviteCode(codeInput: String): Result<String> {
        val code = codeInput.trim().uppercase().replace(Regex("[^A-Z0-9]"), "")
        if (code.length < 6) return Result.failure(IllegalArgumentException("Invalid invite code"))
        var path = "household_invites/$code"
        return try {
            val uid = requireUserId()
            val inviteSnap = db.collection("household_invites").document(code).get().await()
            if (!inviteSnap.exists()) {
                return Result.failure(IllegalArgumentException("Invite code not found"))
            }
            val hhId = inviteSnap.getString("householdId") ?: return Result.failure(IllegalStateException("Malformed invite"))
            path = "households/$hhId"
            val hhRef = db.collection("households").document(hhId)

            val user = auth.currentUser
            val memberName = (user?.displayName ?: user?.email?.substringBefore("@") ?: "Member").take(60)
            val hhSnap = hhRef.get().await()
            val hh = hhSnap.toObject(Household::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: return Result.failure(IllegalStateException("Household not found"))

            if (uid !in hh.memberUids) {
                val newMembers = (hh.memberUids + uid).distinct().take(15)
                val newEditors = (hh.editorUids + uid).distinct().take(15)
                val newRoles = hh.memberRoles.toMutableMap().apply { put(uid, HouseholdRole.MEMBER.name) }
                val newNames = hh.memberNames.toMutableMap().apply { put(uid, memberName) }
                hhRef.update(
                    mapOf(
                        "memberUids" to newMembers,
                        "editorUids" to newEditors,
                        "memberRoles" to newRoles,
                        "memberNames" to newNames,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()

                // Sync memberUids onto subcollections so shared member can list immediately
                syncSubcollectionMembership(hhId, newMembers)
            }

            db.collection("users").document(uid).update(
                mapOf(
                    "activeHouseholdId" to hhId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(hhId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateMemberRole(household: Household, targetUid: String, newRole: HouseholdRole): Result<Unit> {
        val path = "households/${household.id}"
        return try {
            val uid = requireUserId()
            check(household.ownerId == uid) { "Only the household owner can change member roles." }
            check(targetUid != household.ownerId) { "Owner role cannot be downgraded." }

            val newRoles = household.memberRoles.toMutableMap().apply { put(targetUid, newRole.name) }
            val newEditors = household.memberUids.filter { member ->
                val r = newRoles[member] ?: HouseholdRole.VIEWER.name
                r != HouseholdRole.VIEWER.name
            }
            db.collection("households").document(household.id).update(
                mapOf(
                    "memberRoles" to newRoles,
                    "editorUids" to newEditors,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun removeMember(household: Household, targetUid: String): Result<Unit> {
        val path = "households/${household.id}"
        return try {
            val uid = requireUserId()
            check(household.ownerId == uid && targetUid != uid) { "Only owner can remove other members." }
            val newMembers = household.memberUids.filterNot { it == targetUid }
            val newEditors = household.editorUids.filterNot { it == targetUid }
            val newRoles = household.memberRoles.toMutableMap().apply { remove(targetUid) }
            val newNames = household.memberNames.toMutableMap().apply { remove(targetUid) }

            db.collection("households").document(household.id).update(
                mapOf(
                    "memberUids" to newMembers,
                    "editorUids" to newEditors,
                    "memberRoles" to newRoles,
                    "memberNames" to newNames,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            syncSubcollectionMembership(household.id, newMembers)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun wipeUserAccountAndData(household: Household?): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.success(Unit)
        val path = "users/$uid"
        return try {
            if (household != null) {
                val hhRef = db.collection("households").document(household.id)
                if (household.ownerId == uid) {
                    db.collection("household_invites").document(household.inviteCode).delete().await()
                    hhRef.delete().await()
                } else if (uid in household.memberUids) {
                    val newMembers = household.memberUids.filterNot { it == uid }
                    val newEditors = household.editorUids.filterNot { it == uid }
                    val newRoles = household.memberRoles.toMutableMap().apply { remove(uid) }
                    val newNames = household.memberNames.toMutableMap().apply { remove(uid) }
                    hhRef.update(
                        mapOf(
                            "memberUids" to newMembers,
                            "editorUids" to newEditors,
                            "memberRoles" to newRoles,
                            "memberNames" to newNames,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            db.collection("users").document(uid).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private suspend fun syncSubcollectionMembership(householdId: String, newMembers: List<String>) {
        val uid = requireUserId()
        val hhRef = db.collection("households").document(householdId)
        val subcols = listOf("pantry_items", "pantry_events", "shopping_items", "purchases", "recipes", "meal_plans", "meal_logs")
        val batch = db.batch()
        var ops = 0
        for (sub in subcols) {
            val docs = hhRef.collection(sub).whereArrayContains("memberUids", uid).get().await()
            for (d in docs.documents) {
                if (ops >= 450) break
                val updateMap = if (sub in setOf("pantry_events", "purchases", "meal_logs")) {
                    mapOf("memberUids" to newMembers)
                } else {
                    mapOf("memberUids" to newMembers, "updatedAt" to FieldValue.serverTimestamp())
                }
                batch.update(d.reference, updateMap)
                ops++
            }
        }
        if (ops > 0) batch.commit().await()
    }

    private fun generateInviteCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return "QADR" + (1..4).map { chars[Random.nextInt(chars.length)] }.joinToString("")
    }
}
