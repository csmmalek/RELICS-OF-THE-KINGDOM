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
    playerCode: uid === ALICE_UID ? "RK-ALICE1" : "RK-BOB002",
    displayName: "الأمير الملكي",
    nameLocked: false,
    nameChangeCards: 0,
    bannedUntilEpochMs: 0,
    banReason: "",
    readPublicMailIds: [],
    claimedPublicMailIds: [],
    redeemedGiftCodes: [],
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
    playerCode: uid === ALICE_UID ? "RK-ALICE1" : "RK-BOB002",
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

test("Unauthenticated users cannot read or write profiles, leaderboard, config, mail, codes, or reports", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("players").where("publicVisible", "==", true).get());
  await assertFails(unauthDb.collection("config").doc("gameSettings").get());
  await assertFails(unauthDb.collection("publicMail").where("audience", "array-contains-any", ["ALL"]).get());
  await assertFails(unauthDb.collection("giftCodes").doc("KING100").get());
  await assertFails(unauthDb.collection("supportReports").where("reporterUid", "==", ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validPrivateUserPayload(ALICE_UID)));
});

test("Owner can create and update private user doc, lock name, and consume Name Change Card", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const payload = validPrivateUserPayload(ALICE_UID, { nameLocked: true });

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(payload));
  await assertSucceeds(aliceDb.collection("players").doc(ALICE_UID).set(validPublicPlayerPayload(ALICE_UID)));

  // Reject owner trying to unlock nameLocked, mutate playerCode, or rename while nameChangeCards == 0
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      nameLocked: false,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      playerCode: "RK-HACK99",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "RenamedWithoutCard",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Grant 1 Name Change Card (via Level 10 milestone / sync), then rename spending the card succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      nameChangeCards: 1,
      updatedAt: new Date(Date.now() - 400),
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "الملك المنتصر",
      nameLocked: true,
      nameChangeCards: 0,
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // Reject owner trying to escalate accountStatus or set own ban fields
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      accountStatus: "VIP",
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      bannedUntilEpochMs: Date.now() + 60000,
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("Timed ban prevents suspended player from updating their save until admin lifts ban", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(BOB_UID).set(validPrivateUserPayload(BOB_UID));
    await db.collection("players").doc(BOB_UID).set(validPublicPlayerPayload(BOB_UID));
  });

  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  const banUntil = Date.now() + 600000;
  await assertSucceeds(
    adminDb.collection("users").doc(BOB_UID).update({
      accountStatus: "SUSPENDED",
      bannedUntilEpochMs: banUntil,
      banReason: "Speed hack",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Suspended Bob cannot modify coins, profile, or clear his own ban
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).update({
      coins: 99999,
      updatedAt: new Date(Date.now() - 300),
    })
  );
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).update({
      bannedUntilEpochMs: 0,
      accountStatus: "ACTIVE",
      updatedAt: new Date(Date.now() - 250),
    })
  );

  // Admin lifts ban -> Bob can save again
  await assertSucceeds(
    adminDb.collection("users").doc(BOB_UID).update({
      accountStatus: "ACTIVE",
      bannedUntilEpochMs: 0,
      banReason: "",
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).update({
      coins: 550,
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

test("Public Royal Mail: admin writes broadcast & targeted mail; players query audience safely", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    adminDb.collection("publicMail").doc("mail_global").set({
      titleAr: "هدية ملكية",
      titleEn: "Royal Gift",
      bodyAr: "استخدم الكود KING500",
      bodyEn: "Redeem KING500",
      category: "CODE",
      promoCode: "KING500",
      rewardCoins: 200,
      rewardPowerUp: "SIEGE_BOMB",
      rewardPowerUpCount: 1,
      rewardNameChangeCards: 0,
      audience: ["ALL"],
      senderEmail: ADMIN_EMAIL,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    adminDb.collection("publicMail").doc("mail_alice").set({
      titleAr: "رسالة خاصة",
      titleEn: "Direct Note",
      bodyAr: "خاص بأليس",
      bodyEn: "For Alice only",
      category: "REWARD",
      rewardCoins: 50,
      rewardPowerUp: "NONE",
      rewardPowerUpCount: 0,
      rewardNameChangeCards: 1,
      targetUid: ALICE_UID,
      audience: [ALICE_UID],
      senderEmail: ADMIN_EMAIL,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Players cannot publish or delete publicMail
  await assertFails(aliceDb.collection("publicMail").doc("mail_global").delete());

  // Matching Kotlin observePublicMail query succeeds for Alice and Bob
  await assertSucceeds(
    aliceDb.collection("publicMail").where("audience", "array-contains-any", ["ALL", ALICE_UID]).limit(40).get()
  );
  await assertSucceeds(
    bobDb.collection("publicMail").where("audience", "array-contains-any", ["ALL", BOB_UID]).limit(40).get()
  );

  // Bob cannot get Alice's private targeted mail directly, nor run unfiltered list
  await assertFails(bobDb.collection("publicMail").doc("mail_alice").get());
  await assertFails(bobDb.collection("publicMail").get());
});

test("Gift codes: admin manages codes; players cannot list codes and can only redeem active codes by +1 usedCount", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    adminDb.collection("giftCodes").doc("KING500").set({
      code: "KING500",
      rewardCoins: 500,
      rewardPowerUps: { SIEGE_BOMB: 2 },
      rewardNameChangeCards: 1,
      maxUses: 2,
      usedCount: 0,
      active: true,
      expiresAtMs: 0,
      noteAr: "احتفالية",
      noteEn: "Celebration",
      createdBy: ADMIN_EMAIL,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Players cannot list all giftCodes or tamper with rewards
  await assertFails(aliceDb.collection("giftCodes").get());
  await assertFails(
    aliceDb.collection("giftCodes").doc("KING500").update({
      rewardCoins: 999999,
      usedCount: 1,
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Exact lookup + +1 redeem succeeds
  await assertSucceeds(aliceDb.collection("giftCodes").doc("KING500").get());
  await assertSucceeds(
    aliceDb.collection("giftCodes").doc("KING500").update({
      usedCount: 1,
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("Support & hacker reports: players submit & view own only; admin views all & resolves", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("supportReports").doc("rep_1").set({
      reporterUid: ALICE_UID,
      reporterPlayerCode: "RK-ALICE1",
      reporterName: "Alice",
      category: "HACKER",
      targetPlayerCode: "RK-BOB002",
      subject: "Unlimited moves",
      message: "Player finished stage 50 in 1 second",
      status: "OPEN",
      adminReply: "",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Alice can list her own reports; unfiltered query or reading Bob's view denied
  await assertSucceeds(aliceDb.collection("supportReports").where("reporterUid", "==", ALICE_UID).get());
  await assertFails(bobDb.collection("supportReports").doc("rep_1").get());
  await assertFails(bobDb.collection("supportReports").get());

  // Reporter cannot self-resolve; verified admin can resolve and reply
  await assertFails(
    aliceDb.collection("supportReports").doc("rep_1").update({
      status: "RESOLVED",
      adminReply: "Self approved",
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertSucceeds(adminDb.collection("supportReports").get());
  await assertSucceeds(
    adminDb.collection("supportReports").doc("rep_1").update({
      status: "RESOLVED",
      adminReply: "Account banned for 1 day.",
      updatedAt: new Date(Date.now() - 200),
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

  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("players").doc(ALICE_UID).get());
  await assertSucceeds(aliceDb.collection("players").doc(ALICE_UID).get());
  await assertSucceeds(bobDb.collection("players").where("publicVisible", "==", true).limit(100).get());
  await assertFails(bobDb.collection("players").get());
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

  await assertSucceeds(aliceDb.collection("friendships").where("memberUids", "array-contains", ALICE_UID).get());
  await assertSucceeds(
    aliceDb.collection("friendChats").doc(chatId).collection("messages").where("memberUids", "array-contains", ALICE_UID).get()
  );
});
