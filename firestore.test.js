const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";
const CHARLIE_UID = "charlie_789";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

function nowPast(offsetMs = 2000) {
  return new Date(Date.now() - offsetMs);
}

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("households").get());
  await assertFails(unauthDb.collection("household_invites").doc("QADR1234").get());
  await assertFails(
    unauthDb.collection("households").doc("hh_1").collection("pantry_items").get()
  );
});

test("User profile isolation and strict schema validation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = nowPast();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Amina",
      email: "amina@example.com",
      activeHouseholdId: "hh_1",
      language: "ar",
      themeMode: "SYSTEM",
      numeralStyle: "WESTERN",
      currency: "SAR",
      useHijri: true,
      defaultAdults: 2,
      defaultChildren: 2,
      expiryAlertDays: 3,
      quietHoursEnabled: true,
      quietStartHour: 22,
      quietEndHour: 7,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Partial update allowed
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      language: "en",
      updatedAt: nowPast(500),
    })
  );

  // Bob cannot read or overwrite Alice's profile
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({ displayName: "Hacked", updatedAt: nowPast(200) })
  );

  // Reject ghost field & future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: nowPast(200),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      language: "ar",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Household creation, invite lookup (no list), join flow, and viewer role enforcement", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const ts = nowPast(5000);

  await assertSucceeds(
    aliceDb.collection("households").doc("hh_1").set({
      ownerId: ALICE_UID,
      name: "Al-Mansoor Home",
      inviteCode: "QADR4829",
      memberUids: [ALICE_UID],
      editorUids: [ALICE_UID],
      memberRoles: { [ALICE_UID]: "OWNER" },
      memberNames: { [ALICE_UID]: "Amina" },
      adultCount: 2,
      childCount: 2,
      currency: "SAR",
      useHijri: true,
      dietaryPrefs: ["HALAL"],
      allergens: [],
      zeroWasteStreakWeeks: 2,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("household_invites").doc("QADR4829").set({
      householdId: "hh_1",
      householdName: "Al-Mansoor Home",
      ownerId: ALICE_UID,
      createdAt: ts,
    })
  );

  // Invite list scraping must fail, exact get succeeds
  await assertFails(bobDb.collection("household_invites").get());
  await assertSucceeds(bobDb.collection("household_invites").doc("QADR4829").get());

  // Unfiltered household list fails; filtered list succeeds
  await assertFails(aliceDb.collection("households").get());
  await assertSucceeds(
    aliceDb.collection("households").where("memberUids", "array-contains", ALICE_UID).get()
  );

  // Bob joins as MEMBER
  await assertSucceeds(
    bobDb.collection("households").doc("hh_1").update({
      memberUids: [ALICE_UID, BOB_UID],
      editorUids: [ALICE_UID, BOB_UID],
      memberRoles: { [ALICE_UID]: "OWNER", [BOB_UID]: "MEMBER" },
      memberNames: { [ALICE_UID]: "Amina", [BOB_UID]: "Omar" },
      updatedAt: nowPast(1000),
    })
  );

  // Bob creates a pantry item (no @DocumentId `id` key)
  await assertSucceeds(
    bobDb.collection("households").doc("hh_1").collection("pantry_items").doc("item_1").set({
      householdId: "hh_1",
      createdBy: BOB_UID,
      memberUids: [ALICE_UID, BOB_UID],
      nameAr: "أرز بسمتي",
      nameEn: "Basmati Rice",
      category: "GRAINS",
      storageLocation: "PANTRY",
      quantity: 5.0,
      initialQuantity: 5.0,
      lowStockThreshold: 1.0,
      unit: "kg",
      purchaseEpochMs: Date.now() - 86400000,
      expiryEpochMs: Date.now() + 86400000 * 180,
      expirySuggested: true,
      opened: false,
      pricePaid: 32.5,
      status: "ACTIVE",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Charlie (non-member) cannot read or query
  await assertFails(
    charlieDb.collection("households").doc("hh_1").collection("pantry_items").doc("item_1").get()
  );
  await assertFails(
    charlieDb.collection("households").doc("hh_1").collection("pantry_items")
      .where("memberUids", "array-contains", ALICE_UID).get()
  );

  // Alice downgrades Bob to VIEWER (removes Bob from editorUids)
  await assertSucceeds(
    aliceDb.collection("households").doc("hh_1").update({
      editorUids: [ALICE_UID],
      memberRoles: { [ALICE_UID]: "OWNER", [BOB_UID]: "VIEWER" },
      updatedAt: nowPast(500),
    })
  );

  // Bob (VIEWER) can still list with memberUids filter, but CANNOT edit or create
  await assertSucceeds(
    bobDb.collection("households").doc("hh_1").collection("pantry_items")
      .where("memberUids", "array-contains", BOB_UID).get()
  );
  await assertFails(
    bobDb.collection("households").doc("hh_1").collection("pantry_items").doc("item_1").update({
      quantity: 2.0,
      updatedAt: nowPast(200),
    })
  );
  await assertFails(
    bobDb.collection("households").doc("hh_1").collection("shopping_items").doc("shop_1").set({
      householdId: "hh_1",
      createdBy: BOB_UID,
      memberUids: [ALICE_UID, BOB_UID],
      nameAr: "حليب",
      nameEn: "Milk",
      category: "DAIRY",
      storeSection: "Dairy",
      quantity: 2.0,
      unit: "L",
      estimatedPrice: 12.0,
      checked: false,
      source: "MANUAL",
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("Pantry events, shopping, purchases, recipes, meal plans, and meal logs parity", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = nowPast(5000);

  await assertSucceeds(
    aliceDb.collection("households").doc("hh_2").set({
      ownerId: ALICE_UID,
      name: "Home 2",
      inviteCode: "QADR9999",
      memberUids: [ALICE_UID],
      editorUids: [ALICE_UID],
      memberRoles: { [ALICE_UID]: "OWNER" },
      memberNames: { [ALICE_UID]: "Amina" },
      adultCount: 2,
      childCount: 0,
      currency: "SAR",
      useHijri: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  const hhRef = aliceDb.collection("households").doc("hh_2");

  // PantryEvent (immutable log)
  await assertSucceeds(
    hhRef.collection("pantry_events").doc("ev_1").set({
      householdId: "hh_2",
      createdBy: ALICE_UID,
      memberUids: [ALICE_UID],
      itemId: "item_1",
      itemNameAr: "حليب طازج",
      itemNameEn: "Fresh Milk",
      category: "DAIRY",
      eventType: "DISCARD_WASTE",
      deltaQuantity: -1.0,
      unit: "L",
      wasteReason: "EXPIRED",
      estimatedCost: 7.5,
      note: "Expired yesterday",
      createdAt: ts,
    })
  );
  // Cannot tamper with eventType/deltaQuantity on immutable PantryEvent
  await assertFails(
    hhRef.collection("pantry_events").doc("ev_1").update({
      estimatedCost: 0.0,
    })
  );

  // ShoppingItem + PurchaseRecord + MealPlanEntry + MealLog
  await assertSucceeds(
    hhRef.collection("shopping_items").doc("s_1").set({
      householdId: "hh_2",
      createdBy: ALICE_UID,
      memberUids: [ALICE_UID],
      nameAr: "طماطم",
      nameEn: "Tomatoes",
      category: "VEGETABLES",
      storeSection: "Produce",
      quantity: 1.5,
      unit: "kg",
      estimatedPrice: 9.0,
      checked: false,
      source: "MANUAL",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    hhRef.collection("purchases").doc("p_1").set({
      householdId: "hh_2",
      createdBy: ALICE_UID,
      memberUids: [ALICE_UID],
      storeName: "Tamimi Markets",
      purchaseEpochMs: Date.now() - 1000,
      totalAmount: 145.5,
      itemCount: 8,
      source: "SHOPPING_TRIP",
      lineItemsSummary: ["Tomatoes 1.5 kg", "Milk 2 L"],
      createdAt: ts,
    })
  );

  await assertSucceeds(
    hhRef.collection("meal_plans").doc("mp_1").set({
      householdId: "hh_2",
      createdBy: ALICE_UID,
      memberUids: [ALICE_UID],
      dayKey: "2026-11-27",
      slot: "LUNCH",
      recipeId: "kabsa_chicken",
      recipeTitleAr: "كبسة دجاج",
      recipeTitleEn: "Chicken Kabsa",
      servings: 6,
      cooked: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    hhRef.collection("meal_logs").doc("ml_1").set({
      householdId: "hh_2",
      createdBy: ALICE_UID,
      memberUids: [ALICE_UID],
      recipeId: "kabsa_chicken",
      dishTitleAr: "كبسة دجاج",
      dishTitleEn: "Chicken Kabsa",
      adultsCount: 4,
      teensCount: 0,
      childrenCount: 2,
      appetiteLevel: "NORMAL",
      guestMode: false,
      leftoverLevel: "A_LOT",
      cookedEpochMs: Date.now() - 3600000,
      createdAt: ts,
    })
  );

  // Queries with memberUids filter succeed
  await assertSucceeds(
    hhRef.collection("meal_logs").where("memberUids", "array-contains", ALICE_UID).get()
  );
  // Reject invalid @DocumentId `id` injection
  await assertFails(
    hhRef.collection("shopping_items").doc("s_bad").set({
      id: "s_bad",
      householdId: "hh_2",
      createdBy: ALICE_UID,
      memberUids: [ALICE_UID],
      nameAr: "خبز",
      nameEn: "Bread",
      category: "BAKERY",
      storeSection: "Bakery",
      quantity: 1.0,
      unit: "pack",
      estimatedPrice: 5.0,
      checked: false,
      source: "MANUAL",
      createdAt: ts,
      updatedAt: ts,
    })
  );
});
