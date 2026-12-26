const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_officer_1";
const BOB_UID = "bob_officer_2";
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

function sampleApp(uid, overrides = {}) {
  const now = new Date(Date.now() - 5000);
  return {
    userId: uid,
    customerName: "BUDI SANTOSO",
    nik: "1508011205600001",
    nopen: "1234567890",
    mitraBayar: "TASPEN",
    jenisPinjaman: "NEW",
    plafon: 50000000,
    status: "DRAFT",
    payload: {
      namaLengkap: "BUDI SANTOSO",
      tempatLahir: "Muara Bungo",
      tglLahir: "12-05-1960",
    },
    selectedForms: ["APLIKASI", "PEMBUKAAN_REK", "TTU"],
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

test("Unauthenticated user cannot read or write applications or branch defaults", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("applications").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("applications").doc("app_1").set(sampleApp(ALICE_UID))
  );
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("config").doc("branch").get());
});

test("Owner can create, read, list, partially update, and delete loan application", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ref = aliceDb.collection("users").doc(ALICE_UID).collection("applications").doc("app_001");

  await assertSucceeds(ref.set(sampleApp(ALICE_UID)));
  await assertSucceeds(ref.get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("applications").get());

  await assertSucceeds(
    ref.update({
      customerName: "BUDI SANTOSO SH",
      status: "READY",
      plafon: 75000000,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Immutable createdAt cannot be overwritten
  await assertFails(
    ref.update({
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Ghost field must be rejected
  await assertFails(
    ref.update({
      isAdminVerified: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(ref.delete());
});

test("Cross-user access is strictly denied for applications and config", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(BOB_UID).collection("applications").doc("bob_app").set(sampleApp(BOB_UID));
    await ctx.firestore().collection("users").doc(BOB_UID).collection("config").doc("branch").set({
      userId: BOB_UID,
      kotaCabang: "Muara Bungo",
      updatedAt: new Date(Date.now() - 5000),
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("applications").doc("bob_app").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("applications").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("applications").doc("bob_app").delete());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("config").doc("branch").get());
});

test("Schema validation rejects @DocumentId field, future timestamps, bad enums, and oversized names", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const apps = aliceDb.collection("users").doc(ALICE_UID).collection("applications");

  await assertFails(apps.doc("bad_id_field").set(sampleApp(ALICE_UID, { id: "bad_id_field" })));
  await assertFails(apps.doc("bad_future").set(sampleApp(ALICE_UID, { updatedAt: new Date(Date.now() + 60000) })));
  await assertFails(apps.doc("bad_enum").set(sampleApp(ALICE_UID, { jenisPinjaman: "UNKNOWN" })));
  await assertFails(apps.doc("bad_status").set(sampleApp(ALICE_UID, { status: "DELETED" })));
  await assertFails(apps.doc("bad_name").set(sampleApp(ALICE_UID, { customerName: "A".repeat(121) })));
  await assertFails(apps.doc("bad_uid").set(sampleApp(BOB_UID)));
});

test("Branch defaults create and update work for owner only", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const branchRef = aliceDb.collection("users").doc(ALICE_UID).collection("config").doc("branch");

  await assertSucceeds(
    branchRef.set({
      userId: ALICE_UID,
      kotaCabang: "Muara Bungo",
      namaCabang: "KCP Muara Bungo",
      petugasNama: "Petugas Satu",
      mengetahuiNama: "JON EKA SAPUTRA",
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  await assertSucceeds(
    branchRef.update({
      kotaCabang: "Jambi",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    branchRef.update({
      extraField: "hack",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});
