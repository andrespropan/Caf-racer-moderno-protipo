const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_rider_1";
const BOB_UID = "bob_rider_2";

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

function makeValidProfile(uid) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    riderName: "Lucas Grau",
    cash: 4500,
    reputation: 0,
    selectedBikeId: "cg_160_titan",
    bestWheelieMeters: 0.0,
    bestComboScore: 0,
    topSpeedKmh: 0.0,
    totalDistanceKm: 0.0,
    bestZeroToHundredSec: 0.0,
    bestQuarterMileSec: 0.0,
    createdAt: now,
    updatedAt: now,
  };
}

function makeValidBike(bikeId) {
  const now = new Date(Date.now() - 2000);
  return {
    bikeId,
    unlocked: true,
    engineLevel: 1,
    exhaustLevel: 1,
    ecuLevel: 1,
    suspensionLevel: 1,
    brakesLevel: 1,
    sprocketLevel: 1,
    compressionStage: 1,
    exhaustBrandId: "STOCK",
    tireCompound: "COMMUTER",
    sprocketSetup: "STANDARD",
    camProfileId: "STOCK",
    fuelSystemId: "STOCK",
    clutchPackId: "STOCK",
    fuelLiters: 14.5,
    oilHealthPct: 100,
    tireHealthPct: 100,
    chainHealthPct: 100,
    sparkPlugHealthPct: 100,
    odometerKm: 0.0,
    primaryColorHex: "#FF5500",
    accentColorHex: "#FFFFFF",
    rimColorHex: "#FFB300",
    finishType: "GLOSS",
    underglowHex: "NONE",
    tailTidy: false,
    headlightTint: "CLEAR",
    customNumber: "24",
    tankStyle: "STOCK",
    seatStyle: "STOCK",
    fairingStyle: "STOCK",
    fenderStyle: "STOCK",
    handlebarStyle: "STOCK",
    headlightStyle: "STOCK",
    mirrorStyle: "STOCK",
    createdAt: now,
    updatedAt: now,
  };
}

test("Unauthenticated user cannot read or write any profile, garage, or run", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(makeValidProfile(ALICE_UID))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("garage").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("runs").get()
  );
});

test("Owner can create and update RiderProfile with valid fields and immutable createdAt", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const profileRef = aliceDb.collection("users").doc(ALICE_UID);

  await assertSucceeds(profileRef.set(makeValidProfile(ALICE_UID)));
  await assertSucceeds(
    profileRef.update({
      cash: 5200,
      reputation: 350,
      bestWheelieMeters: 145.5,
      bestZeroToHundredSec: 3.12,
      bestQuarterMileSec: 10.64,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject tampering createdAt
  await assertFails(
    profileRef.update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Reject ghost field
  await assertFails(
    profileRef.update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Reject future timestamp
  await assertFails(
    profileRef.update({
      cash: 9999,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Owner can manage garage bikes, real exhausts, cam/carb/clutch, modular 3D parts & rejects invalid bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const garageCol = aliceDb.collection("users").doc(ALICE_UID).collection("garage");

  await assertSucceeds(garageCol.doc("cg_160_titan").set(makeValidBike("cg_160_titan")));
  await assertSucceeds(garageCol.get());

  await assertSucceeds(
    garageCol.doc("cg_160_titan").update({
      engineLevel: 3,
      ecuLevel: 2,
      compressionStage: 3,
      exhaustBrandId: "AKRAPOVIC_TI_FULL",
      tireCompound: "SPORT_STREET",
      sprocketSetup: "SHORT_STUNT",
      camProfileId: "STAGE2_STREET",
      fuelSystemId: "CARB_FLATSLIDE",
      clutchPackId: "SLIPPER_RACING",
      tankStyle: "CAFE_RACER",
      seatStyle: "CAFE_COWL",
      fairingStyle: "CAFE_BULLET",
      fenderStyle: "SHORT_CARBON",
      handlebarStyle: "CLIP_ON",
      headlightStyle: "ROUND_CAFE",
      mirrorStyle: "BAR_END_CAFE",
      fuelLiters: 9.2,
      oilHealthPct: 84,
      tireHealthPct: 91,
      chainHealthPct: 88,
      sparkPlugHealthPct: 93,
      odometerKm: 42.6,
      tailTidy: true,
      underglowHex: "#00E5FF",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject invalid exhaust brand
  await assertFails(
    garageCol.doc("cg_160_titan").update({
      exhaustBrandId: "FAKE_PIPE",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject invalid cam profile or compression stage > 3
  await assertFails(
    garageCol.doc("cg_160_titan").update({
      camProfileId: "NITRO_CAM",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    garageCol.doc("cg_160_titan").update({
      compressionStage: 5,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject invalid modular style
  await assertFails(
    garageCol.doc("cg_160_titan").update({
      tankStyle: "SPACESHIP",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject fuel > 40 liters
  await assertFails(
    garageCol.doc("cg_160_titan").update({
      fuelLiters: 120.0,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject oil health > 100
  await assertFails(
    garageCol.doc("cg_160_titan").update({
      oilHealthPct: 150,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject upgrade level > 5
  await assertFails(
    garageCol.doc("cg_160_titan").update({
      engineLevel: 99,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject @DocumentId 'id' leakage in document payload
  const withId = makeValidBike("honda_crf450_motard");
  withId.id = "honda_crf450_motard";
  await assertFails(garageCol.doc("honda_crf450_motard").set(withId));
});

test("Owner can create immutable StuntRunRecord but cannot update it", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const runsCol = aliceDb.collection("users").doc(ALICE_UID).collection("runs");

  await assertSucceeds(
    runsCol.doc("run_001").set({
      bikeId: "cg_160_titan",
      bikeName: "Honda CG 160 Titan",
      trackId: "pista_abierta_cr",
      gameMode: "ENDLESS_TRAFFIC",
      score: 12800,
      maxWheelieMeters: 210.4,
      maxAngleDeg: 74.2,
      topSpeedKmh: 118.6,
      zeroToHundredSec: 11.4,
      cashEarned: 840,
      createdAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(runsCol.get());

  // Runs are immutable
  await assertFails(runsCol.doc("run_001").update({ score: 999999 }));
});

test("Cross-user isolation blocks Bob from reading or modifying Alice's garage and profile", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(ALICE_UID).set(makeValidProfile(ALICE_UID));
    await db
      .collection("users")
      .doc(ALICE_UID)
      .collection("garage")
      .doc("cg_160_titan")
      .set(makeValidBike("cg_160_titan"));
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("garage").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("garage")
      .doc("cg_160_titan")
      .update({ engineLevel: 5, updatedAt: new Date(Date.now() - 500) })
  );
});
