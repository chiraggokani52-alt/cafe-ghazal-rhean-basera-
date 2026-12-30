const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_cafe_owner";
const BOB_UID = "bob_other_user";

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

const pastDate = () => new Date(Date.now() - 5000);
const futureDate = () => new Date(Date.now() + 60000);

test("Unauthenticated users cannot read or write any Cafe Ghazal subcollections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/tables`).get());
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/orderItems`).get());
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/menuItems`).get());
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/meta`).doc("pos_config").get());
  await assertFails(
    unauthDb.collection(`users/${ALICE_UID}/tables`).doc("i-1").set({
      name: "I-01",
      zone: "I",
      status: "vacant",
      paid: false,
      guestNote: "",
      sortOrder: 0,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
});

test("Cross-user isolation blocks Bob from reading or writing Alice's cafe data", async () => {
  const created = pastDate();
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection(`users/${ALICE_UID}/tables`).doc("i-1").set({
      name: "I-01",
      zone: "I",
      status: "occupied",
      paid: false,
      guestNote: "",
      sortOrder: 0,
      createdAt: created,
      updatedAt: created,
    });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection(`users/${ALICE_UID}/tables`).get());
  await assertFails(bobDb.collection(`users/${ALICE_UID}/tables`).doc("i-1").get());
  await assertFails(
    bobDb.collection(`users/${ALICE_UID}/tables`).doc("i-1").update({
      status: "vacant",
      updatedAt: pastDate(),
    })
  );
  await assertFails(bobDb.collection(`users/${ALICE_UID}/tables`).doc("i-1").delete());
});

test("Tables CRUD, partial updates, and schema/immutability guards", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = pastDate();
  const tableRef = aliceDb.collection(`users/${ALICE_UID}/tables`).doc("i-1");

  // Valid create (no 'id' field in payload)
  await assertSucceeds(
    tableRef.set({
      name: "I-01",
      zone: "I",
      status: "vacant",
      paid: false,
      guestNote: "",
      sortOrder: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid list & get
  await assertSucceeds(aliceDb.collection(`users/${ALICE_UID}/tables`).get());
  await assertSucceeds(tableRef.get());

  // Valid partial update (mark occupied & paid)
  await assertSucceeds(
    tableRef.update({
      status: "occupied",
      paid: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field shadow update
  await assertFails(
    tableRef.update({
      status: "vacant",
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject createdAt mutation
  await assertFails(
    tableRef.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp & redundant 'id' field on fresh doc
  await assertFails(
    aliceDb.collection(`users/${ALICE_UID}/tables`).doc("i-2").set({
      id: "i-2",
      name: "I-02",
      zone: "I",
      status: "vacant",
      paid: false,
      guestNote: "",
      sortOrder: 1,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    aliceDb.collection(`users/${ALICE_UID}/tables`).doc("i-3").set({
      name: "I-03",
      zone: "I",
      status: "vacant",
      paid: false,
      guestNote: "",
      sortOrder: 2,
      createdAt: futureDate(),
      updatedAt: futureDate(),
    })
  );
});

test("OrderLineItems KDS status progression, qty update, table shift, and cancel", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = pastDate();
  const itemRef = aliceDb.collection(`users/${ALICE_UID}/orderItems`).doc("ord-1");

  await assertSucceeds(
    itemRef.set({
      tableId: "i-2",
      menuItemId: "m-4",
      name: "Kyoto Slow Drip",
      price: 240,
      qty: 1,
      station: "Barista",
      modifiers: ["Less Ice"],
      status: "pending",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Action 1: Adjust qty
  await assertSucceeds(itemRef.update({ qty: 2, updatedAt: new Date(Date.now() - 1000) }));

  // Action 2: Advance KDS status
  await assertSucceeds(itemRef.update({ status: "preparing", updatedAt: new Date(Date.now() - 800) }));
  await assertSucceeds(itemRef.update({ status: "ready", updatedAt: new Date(Date.now() - 600) }));

  // Action 3: Shift table
  await assertSucceeds(itemRef.update({ tableId: "o-1", updatedAt: new Date(Date.now() - 400) }));

  // Reject price tampering (not an allowed update action)
  await assertFails(itemRef.update({ price: 0, updatedAt: new Date(Date.now() - 200) }));

  // Reject invalid status
  await assertFails(itemRef.update({ status: "hacked", updatedAt: new Date(Date.now() - 200) }));

  // Cancel / delete item
  await assertSucceeds(itemRef.delete());
});

test("Categories, MenuItems, StockItems, SOPs, CustomShers, and PosMetaConfig CRUD", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = pastDate();

  // Category
  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/categories`).doc("cat-espresso").set({
      name: "Espresso Bar",
      station: "Barista",
      colorHex: "#D97706",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Menu Item
  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/menuItems`).doc("m-1").set({
      name: "Cortado",
      price: 160,
      categoryId: "cat-espresso",
      note: "Double ristretto + silky steamed milk",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Stock Item
  const stockRef = aliceDb.collection(`users/${ALICE_UID}/stockItems`).doc("s-1");
  await assertSucceeds(
    stockRef.set({
      name: "Specialty Coffee Beans",
      qty: "3.5 kg",
      lowStock: false,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(stockRef.update({ lowStock: true, updatedAt: new Date(Date.now() - 500) }));

  // SOP Item
  const sopRef = aliceDb.collection(`users/${ALICE_UID}/sops`).doc("sop-1");
  await assertSucceeds(
    sopRef.set({
      type: "Opening",
      text: "Espresso machine boiler pressure check",
      completed: false,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(sopRef.update({ completed: true, updatedAt: new Date(Date.now() - 500) }));

  // Custom Sher
  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/shers`).doc("sher-1").set({
      text: "हज़ारों ख़्वाहिशें ऐसी कि हर ख़्वाहिश पे दम निकले",
      poet: "मिर्ज़ा ग़ालिब",
      createdAt: created,
      updatedAt: created,
    })
  );

  // PosMetaConfig
  const metaRef = aliceDb.collection(`users/${ALICE_UID}/meta`).doc("pos_config");
  await assertSucceeds(
    metaRef.set({
      upiSales: 2450,
      cashSales: 1120,
      billsCount: 9,
      paperSize: "80mm",
      modifiers: ["Less Sugar", "No Sugar", "Extra Hot"],
      seeded: true,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    metaRef.update({
      upiSales: 2930,
      cashSales: 1120,
      billsCount: 10,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    metaRef.update({
      paperSize: "58mm",
      updatedAt: new Date(Date.now() - 400),
    })
  );
  await assertSucceeds(
    metaRef.update({
      modifiers: ["Less Sugar", "No Sugar", "Oat Milk"],
      updatedAt: new Date(Date.now() - 300),
    })
  );
  await assertFails(
    metaRef.update({
      paperSize: "120mm",
      updatedAt: new Date(Date.now() - 200),
    })
  );
});
