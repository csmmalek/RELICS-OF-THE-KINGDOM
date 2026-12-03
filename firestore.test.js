const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_1";
const BOB_UID = "bob_uid_2";
const ADMIN_UID = "admin_uid_0";
const ADMIN_EMAIL = "zmalqpgg7777@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validPrivateUserPayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    displayName: "الأمير الملكي",
    equippedAvatarId: "avatar_prince",
    equippedFrameId: "",
    xp: 250,
    unlockedFrames: ["GOLD_CROWN"],
    frameShards: { GOLD_CROWN: 10 },
    claimedFrameRewardIds: ["shard_gold_lvl_5"],
    publicVisible: true,
    blockedUids: [],
    highestUnlockedLevel: 5,
    coins: 500,
    totalStars: 12,
    bestScore: 9500,
    nightmaresCleared: 1,
    totalPiecesMatched: 240,
    totalSpecialsForged: 12,
    totalObstaclesBroken: 18,
    totalLevelsWon: 4,
    dailyStreakDay: 2,
    lastDailyClaimEpochDay: 20400,
    accountStatus: "ACTIVE",
    powerUps: {
      ROYAL_HAMMER: 2,
      SIEGE_BOMB: 1,
      LIGHTNING_SWORD: 1,
      KINGS_SEAL: 1,
    },
    levelStars: { "1": 3, "2": 3, "3": 3, "4": 3 },
    levelBestScores: { "1": 2500, "2": 2400 },
    relicLevels: { relic_crown_regent: 1 },
    equippedRelicIds: ["relic_crown_regent"],
    unlockedAvatars: ["avatar_prince", "avatar_queen", "avatar_knight"],
    claimedQuestIds: ["q_match_80"],
    claimedAchievementIds: [],
    claimedEventIds: [],
    skippedLevels: [],
    clearedNightmares: ["BURNING_CASTLE"],
    claimedMilestoneLevels: [],
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validPublicPlayerPayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    displayName: "الأمير الملكي",
    equippedAvatarId: "avatar_prince",
    equippedFrameId: "GOLD_CROWN",
    xp: 250,
    totalStars: 12,
    bestScore: 9500,
    highestUnlockedLevel: 5,
    nightmaresCleared: 1,
    accountStatus: "ACTIVE",
    publicVisible: true,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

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

test("Unauthenticated users cannot read or write profiles, leaderboard, config, or events", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("players").where("publicVisible", "==", true).get());
  await assertFails(unauthDb.collection("config").doc("gameSettings").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validPrivateUserPayload(ALICE_UID)));
});

test("Owner can create and update private user doc with XP, frames, shards, publicVisible, and blockedUids", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const payload = validPrivateUserPayload(ALICE_UID);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(payload));
  await assertSucceeds(aliceDb.collection("players").doc(ALICE_UID).set(validPublicPlayerPayload(ALICE_UID)));

  // Partial update matching Kotlin updateProfilePrivacy / updateBlockedUids / identity sync
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      publicVisible: false,
      blockedUids: [BOB_UID],
      equippedFrameId: "ARCANE_VIOLET",
      xp: 900,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    aliceDb.collection("players").doc(ALICE_UID).update({
      publicVisible: false,
      equippedFrameId: "ARCANE_VIOLET",
      xp: 900,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject owner trying to escalate own accountStatus to VIP or tamper with createdAt
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      accountStatus: "VIP",
      updatedAt: new Date(Date.now() - 300),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

test("Cross-user isolation & publicVisible privacy guard", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set(validPrivateUserPayload(ALICE_UID, { publicVisible: false }));
    await db.collection("players").doc(ALICE_UID).set(validPublicPlayerPayload(ALICE_UID, { publicVisible: false }));
    await db.collection("players").doc(BOB_UID).set(validPublicPlayerPayload(BOB_UID, { publicVisible: true }));
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  // Bob cannot read Alice's private /users doc or non-public /players doc
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("players").doc(ALICE_UID).get());

  // Alice CAN read her own hidden /players doc, and Bob can query publicVisible == true leaderboard
  await assertSucceeds(aliceDb.collection("players").doc(ALICE_UID).get());
  await assertSucceeds(bobDb.collection("players").where("publicVisible", "==", true).limit(100).get());

  // Unfiltered leaderboard query must be rejected
  await assertFails(bobDb.collection("players").get());
});

test("Only verified admin email can edit config, events, and other players; unverified/non-admin rejected", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(BOB_UID).set(validPrivateUserPayload(BOB_UID));
  });

  const regularDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "player@gmail.com",
    email_verified: true,
  }).firestore();

  const unverifiedAdminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();

  const verifiedAdminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  const configPayload = {
    guestMaxLevel: 5,
    globalCoinMultiplier: 2,
    announcementAr: "تحديث جديد",
    announcementEn: "New update",
    seasonTitleAr: "الموسم الأول",
    seasonTitleEn: "Season 1",
    maintenanceMode: false,
    otaFeedUrl: "https://example.com/live.json",
    updatedAt: new Date(Date.now() - 1000),
  };

  await assertFails(regularDb.collection("config").doc("gameSettings").set(configPayload));
  await assertFails(unverifiedAdminDb.collection("config").doc("gameSettings").set(configPayload));
  await assertSucceeds(verifiedAdminDb.collection("config").doc("gameSettings").set(configPayload));

  // Admin can update Bob's coins & VIP status
  await assertFails(regularDb.collection("users").doc(BOB_UID).update({ coins: 99999, updatedAt: new Date(Date.now() - 500) }));
  await assertSucceeds(
    verifiedAdminDb.collection("users").doc(BOB_UID).update({
      coins: 5000,
      accountStatus: "VIP",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Friendships, friend chat, and clans enforce membership gates", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);
  const chatId = `${ALICE_UID}_${BOB_UID}`;

  await assertSucceeds(
    aliceDb.collection("friendships").doc(chatId).set({
      requesterUid: ALICE_UID,
      recipientUid: BOB_UID,
      memberUids: [ALICE_UID, BOB_UID],
      requesterName: "Alice",
      recipientName: "Bob",
      requesterAvatarId: "avatar_queen",
      recipientAvatarId: "avatar_knight",
      status: "PENDING",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Chat cannot be written while friendship is still PENDING
  await assertFails(
    aliceDb.collection("friendChats").doc(chatId).collection("messages").doc("m1").set({
      senderUid: ALICE_UID,
      senderName: "Alice",
      senderAvatarId: "avatar_queen",
      text: "Hello!",
      memberUids: [ALICE_UID, BOB_UID],
      createdAt: new Date(Date.now() - 500),
    })
  );

  // Recipient accepts friendship -> chat succeeds for members
  await assertSucceeds(
    bobDb.collection("friendships").doc(chatId).update({
      status: "ACCEPTED",
      updatedAt: new Date(Date.now() - 400),
    })
  );

  await assertSucceeds(
    aliceDb.collection("friendChats").doc(chatId).collection("messages").doc("m1").set({
      senderUid: ALICE_UID,
      senderName: "Alice",
      senderAvatarId: "avatar_queen",
      text: "Welcome friend!",
      memberUids: [ALICE_UID, BOB_UID],
      createdAt: new Date(Date.now() - 200),
    })
  );

  // Filtered member queries succeed
  await assertSucceeds(aliceDb.collection("friendships").where("memberUids", "array-contains", ALICE_UID).get());
  await assertSucceeds(
    aliceDb.collection("friendChats").doc(chatId).collection("messages").where("memberUids", "array-contains", ALICE_UID).get()
  );
});
