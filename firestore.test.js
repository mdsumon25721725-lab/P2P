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

test("Guest (unauthenticated): can browse public listings and p2pOffers, cannot write", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    const ts = new Date(Date.now() - 5000);
    await db.collection("listings").doc("lst_1").set({
      sellerUid: ALICE_UID,
      title: "Cotton Panjabi",
      description: "Premium cotton",
      category: "CLOTHING",
      price: 2450,
      currency: "BDT",
      sellerName: "Loom Studio",
      sellerRating: 4.9,
      sellerVerified: true,
      deliveryTime: "1-2 days",
      imageKey: "clothing",
      createdAt: ts,
      updatedAt: ts,
    });
    await db.collection("p2pOffers").doc("p2p_1").set({
      merchantUid: ALICE_UID,
      side: "BUY",
      baseCurrency: "USD",
      quoteCurrency: "BDT",
      rate: 119.5,
      minLimit: 10,
      maxLimit: 500,
      availableAmount: 1000,
      merchantName: "TrustFX",
      completionRate: 99.4,
      totalTrades: 500,
      verified: true,
      paymentMethods: ["bKash", "Nagad"],
      avgReleaseMins: 6,
      createdAt: ts,
      updatedAt: ts,
    });
  });

  const guestDb = testEnv.unauthenticatedContext().firestore();
  await assertSucceeds(guestDb.collection("listings").get());
  await assertSucceeds(guestDb.collection("listings").doc("lst_1").get());
  await assertSucceeds(guestDb.collection("p2pOffers").get());

  // Guest cannot create/update/delete listings or read private user data
  const ts = new Date(Date.now() - 1000);
  await assertFails(
    guestDb.collection("listings").doc("lst_guest").set({
      sellerUid: "guest",
      title: "Hack",
      description: "Nope",
      category: "CLOTHING",
      price: 100,
      currency: "BDT",
      sellerName: "Guest",
      sellerRating: 5,
      sellerVerified: false,
      deliveryTime: "Now",
      imageKey: "clothing",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(guestDb.collection("users").doc(ALICE_UID).get());
  await assertFails(guestDb.collection("users").doc(ALICE_UID).collection("orders").get());
});

test("Authenticated owner: valid listing create, update, and cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("listings").doc("lst_alice").set({
      sellerUid: ALICE_UID,
      title: "Valorant ID",
      description: "Verified account",
      category: "GAME_IDS",
      price: 95,
      currency: "USD",
      sellerName: "Alice Hub",
      sellerRating: 4.8,
      sellerVerified: true,
      deliveryTime: "15 mins",
      imageKey: "game_ids",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Reject spoofed sellerUid
  await assertFails(
    bobDb.collection("listings").doc("lst_spoof").set({
      sellerUid: ALICE_UID,
      title: "Spoof",
      description: "Bad",
      category: "GAME_IDS",
      price: 50,
      currency: "USD",
      sellerName: "Bob",
      sellerRating: 4,
      sellerVerified: false,
      deliveryTime: "10m",
      imageKey: "game_ids",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Reject Bob editing Alice's listing
  await assertFails(
    bobDb.collection("listings").doc("lst_alice").update({
      price: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject extra @DocumentId `id` field
  await assertFails(
    aliceDb.collection("listings").doc("lst_bad_id").set({
      id: "lst_bad_id",
      sellerUid: ALICE_UID,
      title: "Bad ID key",
      description: "Should fail",
      category: "CLOTHING",
      price: 500,
      currency: "BDT",
      sellerName: "Alice",
      sellerRating: 5,
      sellerVerified: false,
      deliveryTime: "1d",
      imageKey: "clothing",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("listings").doc("lst_future").set({
      sellerUid: ALICE_UID,
      title: "Future",
      description: "Bad ts",
      category: "CLOTHING",
      price: 500,
      currency: "BDT",
      sellerName: "Alice",
      sellerRating: 5,
      sellerVerified: false,
      deliveryTime: "1d",
      imageKey: "clothing",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Private user profile & escrow order lifecycle + terminal state lock", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      shopName: "Alice Shop",
      phoneNumber: "+8801700000000",
      sellerCategories: ["CLOTHING"],
      sellerVerified: true,
      availableBdt: 85000,
      lockedEscrowBdt: 0,
      refundedBdt: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Bob cannot read Alice's PII profile
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());

  // Alice creates escrow order
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc("esc_1").set({
      userId: ALICE_UID,
      title: "Cotton Panjabi",
      orderType: "Marketplace",
      counterpartyName: "Loom Studio",
      amount: 2450,
      currency: "BDT",
      bdtEquivalent: 2450,
      status: "HELD_IN_VAULT",
      refundReviewed: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Alice reads her own order list (empty or populated)
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("orders").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("orders").get());

  // Update status to REFUNDED (valid)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc("esc_1").update({
      status: "REFUNDED",
      disputeReason: "Not delivered",
      disputeNote: "Reviewed",
      refundReviewed: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Terminal state lock: cannot edit REFUNDED order
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc("esc_1").update({
      status: "COMPLETED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cannot delete escrow audit order
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc("esc_1").delete()
  );
});
