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

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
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

// --- UNAUTHENTICATED & CROSS-USER ISOLATION ---

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 1000);

  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("custom_categories").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("custom_items").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("item_cross_refs").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("custom_categories")
      .doc("cat_1")
      .set({
        name: "Bakery",
        badgeIcon: "🥖",
        accentKey: "CITRUS",
        createdAt: ts,
        updatedAt: ts,
      })
  );
});

test("Cross-user access is strictly denied across all user subcollections", async () => {
  const ts = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db
      .collection("users")
      .doc(BOB_UID)
      .collection("custom_categories")
      .doc("bob_cat")
      .set({
        name: "Deli",
        badgeIcon: "🧀",
        accentKey: "CITRUS",
        createdAt: ts,
        updatedAt: ts,
      });
    await db
      .collection("users")
      .doc(BOB_UID)
      .collection("custom_items")
      .doc("bob_item")
      .set({
        name: "Sourdough Loaf",
        variety: "Artisan",
        categoryKey: "custom:bob_cat",
        unit: "EACH",
        primaryCode: "012345678905",
        crossRefUpcs: ["098765432109"],
        badgeIcon: "🥖",
        imageUri: "",
        organicSupported: false,
        createdAt: ts,
        updatedAt: ts,
      });
    await db
      .collection("users")
      .doc(BOB_UID)
      .collection("item_cross_refs")
      .doc("4011")
      .set({
        plu: "4011",
        crossRefUpcs: ["033383200279"],
        customBadgeIcon: "",
        customImageUri: "",
        createdAt: ts,
        updatedAt: ts,
      });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("custom_categories").get()
  );
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("custom_items").doc("bob_item").get()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("custom_items")
      .doc("bob_item")
      .update({ name: "Hijacked", updatedAt: new Date(Date.now() - 1000) })
  );
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("item_cross_refs").doc("4011").delete()
  );
});

// --- CUSTOM CATEGORIES CRUD & VALIDATION ---

test("Owner can create, list, update, and delete custom_categories; invalid payloads rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const col = aliceDb.collection("users").doc(ALICE_UID).collection("custom_categories");

  await assertSucceeds(col.get());

  await assertSucceeds(
    col.doc("cat_bakery").set({
      name: "Fresh Bakery",
      badgeIcon: "🥖",
      accentKey: "CITRUS",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update allowed
  await assertSucceeds(
    col.doc("cat_bakery").update({
      name: "Artisan Bakery",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    col.doc("cat_bakery").update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field / @DocumentId 'id' field
  await assertFails(
    col.doc("cat_ghost").set({
      id: "cat_ghost",
      name: "Ghost",
      badgeIcon: "🥗",
      accentKey: "EMERALD",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject invalid accentKey enum and future timestamp
  await assertFails(
    col.doc("cat_bad_enum").set({
      name: "Bad",
      badgeIcon: "🥗",
      accentKey: "NEON_PINK",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    col.doc("cat_future").set({
      name: "Future",
      badgeIcon: "🥗",
      accentKey: "EMERALD",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: created,
    })
  );

  await assertSucceeds(col.doc("cat_bakery").delete());
});

// --- CUSTOM ITEMS CRUD & CROSS-REFERENCE UPC VALIDATION ---

test("Owner can create, update, list, and delete custom_items with crossRefUpcs", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const col = aliceDb.collection("users").doc(ALICE_UID).collection("custom_items");

  await assertSucceeds(col.get());

  await assertSucceeds(
    col.doc("item_berries_1").set({
      name: "Organic Strawberries",
      variety: "Driscoll 16oz Clamshell",
      categoryKey: "BERRIES_MELONS",
      unit: "EACH",
      primaryCode: "033383200279",
      crossRefUpcs: ["071575610001", "000000940287"],
      badgeIcon: "🍓",
      imageUri: "",
      organicSupported: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    col.doc("item_berries_1").update({
      crossRefUpcs: ["071575610001", "000000940287", "033383200286"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject non-numeric primaryCode
  await assertFails(
    col.doc("item_bad_code").set({
      name: "Bad Code",
      variety: "",
      categoryKey: "FRUITS",
      unit: "LB",
      primaryCode: "ABC123",
      crossRefUpcs: [],
      badgeIcon: "🍎",
      imageUri: "",
      organicSupported: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject oversized crossRefUpcs (> 15)
  await assertFails(
    col.doc("item_too_many").set({
      name: "Too Many UPCs",
      variety: "",
      categoryKey: "FRUITS",
      unit: "LB",
      primaryCode: "4011",
      crossRefUpcs: Array.from({ length: 16 }, (_, i) => `0000000401${String(i).padStart(2, "0")}`),
      badgeIcon: "🍎",
      imageUri: "",
      organicSupported: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(col.doc("item_berries_1").delete());
});

// --- BUILT-IN ITEM CROSS-REFERENCES CRUD & VALIDATION ---

test("Owner can manage item_cross_refs for built-in catalog items", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const col = aliceDb.collection("users").doc(ALICE_UID).collection("item_cross_refs");

  await assertSucceeds(col.get());

  await assertSucceeds(
    col.doc("4028").set({
      plu: "4028",
      crossRefUpcs: ["033383200279", "071575610001"],
      customBadgeIcon: "🍓",
      customImageUri: "",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    col.doc("4028").update({
      crossRefUpcs: ["033383200279"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject mismatched plu field vs doc ID
  await assertFails(
    col.doc("4011").set({
      plu: "4028",
      crossRefUpcs: ["033383200279"],
      customBadgeIcon: "",
      customImageUri: "",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(col.doc("4028").delete());
});
