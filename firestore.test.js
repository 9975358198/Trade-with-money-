const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_trader_01";
const BOB_UID = "bob_trader_02";
const ADMIN_EMAIL = "salimmohd07860786@gmail.com";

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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

function nowPast() {
  return new Date(Date.now() - 2000);
}

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("withdrawals").get());
  await assertFails(unauth.collection("funding_records").get());
  await assertFails(unauth.collection("support_tickets").get());
  await assertFails(unauth.collection("app_config").doc("platform").get());
});

test("User profile enforces realBalanceInr=0, kycStatus=NOT_SUBMITTED, and blocks self-escalation", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const ts = nowPast();

  // Reject inflated initial balance
  await assertFails(
    alice.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      kycStatus: "NOT_SUBMITTED",
      paperCashUsd: 100000,
      realBalanceInr: 5000,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Valid create payload mirroring Kotlin repository
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      kycStatus: "NOT_SUBMITTED",
      paperCashUsd: 100000,
      realBalanceInr: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Allowed profile & paper cash update (including valid HTTPS photoUrl)
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      displayName: "Alice Trader",
      phone: "+919999999999",
      country: "India",
      photoUrl: "https://lh3.googleusercontent.com/a/example-photo",
      paperCashUsd: 95000,
      updatedAt: nowPast(),
    })
  );

  // Reject non-HTTPS photoUrl
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      photoUrl: "content://media/external/images/123",
      updatedAt: nowPast(),
    })
  );

  // Reject self-modifying realBalanceInr or kycStatus
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      realBalanceInr: 50000,
      updatedAt: nowPast(),
    })
  );
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      kycStatus: "VERIFIED",
      updatedAt: nowPast(),
    })
  );
  // Reject cross-user profile read
  const bob = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();
  await assertFails(bob.collection("users").doc(ALICE_UID).get());
});

test("Watchlist, paper positions, and immutable trades stay owner-isolated", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = nowPast();

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("watchlist").doc("AAPL").set({
      userId: ALICE_UID,
      symbol: "AAPL",
      name: "Apple Inc.",
      exchange: "NASDAQ",
      createdAt: ts,
    })
  );
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("watchlist").get()
  );
  await assertFails(
    bob.collection("users").doc(ALICE_UID).collection("watchlist").get()
  );

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("positions").doc("AAPL").set({
      userId: ALICE_UID,
      symbol: "AAPL",
      name: "Apple Inc.",
      exchange: "NASDAQ",
      quantity: 10,
      avgEntryPrice: 224.5,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("trades").doc("tr_1").set({
      userId: ALICE_UID,
      symbol: "AAPL",
      name: "Apple Inc.",
      exchange: "NASDAQ",
      side: "BUY",
      orderType: "MARKET",
      quantity: 10,
      price: 224.5,
      totalUsd: 2245.0,
      status: "FILLED",
      mode: "PAPER",
      createdAt: ts,
    })
  );
  // Paper trade history is immutable
  await assertFails(
    alice.collection("users").doc(ALICE_UID).collection("trades").doc("tr_1").update({
      price: 100.0,
    })
  );
});

test("Withdrawals and funding records enforce PENDING/INFO_REQUESTED and owner-filtered queries", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const spoofAdmin = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
  const realAdmin = testEnv.authenticatedContext("admin_uid", {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const ts = nowPast();

  // Reject self-approved withdrawal
  await assertFails(
    alice.collection("withdrawals").doc("wd_bad").set({
      userId: ALICE_UID,
      requestCode: "TWS-WD-BAD1",
      amountInr: 1000,
      status: "APPROVED",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Valid PENDING withdrawal
  await assertSucceeds(
    alice.collection("withdrawals").doc("wd_1").set({
      userId: ALICE_UID,
      requestCode: "TWS-WD-1001",
      amountInr: 1000,
      payoutNote: "UPI verification pending",
      status: "PENDING",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Filtered query succeeds, unfiltered query denied for non-admin
  await assertSucceeds(
    alice.collection("withdrawals").where("userId", "==", ALICE_UID).get()
  );
  await assertFails(alice.collection("withdrawals").get());

  // User cannot approve own withdrawal
  await assertFails(
    alice.collection("withdrawals").doc("wd_1").update({
      status: "COMPLETED",
      updatedAt: nowPast(),
    })
  );

  // Unverified spoofed admin email cannot approve withdrawal
  await assertFails(
    spoofAdmin.collection("withdrawals").doc("wd_1").update({
      status: "UNDER_REVIEW",
      updatedAt: nowPast(),
    })
  );

  // Verified admin can review withdrawal and log audit event
  await assertSucceeds(
    realAdmin.collection("withdrawals").doc("wd_1").update({
      status: "UNDER_REVIEW",
      adminNote: "Queued for verification",
      updatedAt: nowPast(),
    })
  );
  await assertSucceeds(
    realAdmin.collection("audit_logs").doc("log_1").set({
      actorUid: "admin_uid",
      action: "WITHDRAWAL_STATUS",
      targetPath: "withdrawals/wd_1",
      details: "Moved to UNDER_REVIEW",
      createdAt: nowPast(),
    })
  );

  // Reject future timestamp
  await assertFails(
    alice.collection("funding_records").doc("fr_future").set({
      userId: ALICE_UID,
      referenceCode: "TWS-FD-9999",
      amountInr: 5000,
      channel: "WHATSAPP_INQUIRY",
      status: "INFO_REQUESTED",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Platform config keeps realTradingEnabled locked false", async () => {
  const realAdmin = testEnv.authenticatedContext("admin_uid", {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  await assertFails(
    realAdmin.collection("app_config").doc("platform").set({
      proposedFundingInr: 5000,
      marketDataMode: "DEMO",
      realTradingEnabled: true,
      updatedAt: nowPast(),
    })
  );
  await assertSucceeds(
    realAdmin.collection("app_config").doc("platform").set({
      proposedFundingInr: 5000,
      marketDataMode: "DEMO",
      realTradingEnabled: false,
      updatedAt: nowPast(),
    })
  );
});
