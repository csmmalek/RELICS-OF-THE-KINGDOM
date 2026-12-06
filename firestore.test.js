const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "gen-lang-client-0408081149";
const ALICE_UID = "alice_uid_1";
const BOB_UID = "bob_uid_2";
const ADMIN_UID = "admin_uid_0";
const ADMIN_EMAIL = "zmalqpgg77@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function starterUserPayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    playerCode: uid === ALICE_UID ? "1045231" : "2098745",
    displayName: "الأمير الملكي",
    nameLocked: true,
    nameChangeCards: 0,
    bannedUntilEpochMs: 0,
    banReason: "",
    readPublicMailIds: [],
    claimedPublicMailIds: [],
    redeemedGiftCodes: [],
    equippedAvatarId: "avatar_prince",
    equippedFrameId: "",
    xp: 0,
    unlockedFrames: [],
    frameShards: {},
    claimedFrameRewardIds: [],
    publicVisible: true,
    blockedUids: [],
    highestUnlockedLevel: 1,
    coins: 0,
    raBalance: 0,
    rsBalance: 0,
    economySchemaVersion: 2,
    totalStars: 0,
    bestScore: 0,
    nightmaresCleared: 0,
    totalPiecesMatched: 0,
    totalSpecialsForged: 0,
    totalObstaclesBroken: 0,
    totalLevelsWon: 0,
    dailyStreakDay: 1,
    lastDailyClaimEpochDay: 0,
    accountStatus: "ACTIVE",
    powerUps: {
      ROYAL_HAMMER: 2,
      SIEGE_BOMB: 1,
      LIGHTNING_SWORD: 1,
      KINGS_SEAL: 1,
    },
    levelStars: {},
    levelBestScores: {},
    relicLevels: {},
    equippedRelicIds: [],
    unlockedAvatars: ["avatar_prince"],
    claimedQuestIds: [],
    claimedAchievementIds: [],
    claimedEventIds: [],
    skippedLevels: [],
    clearedNightmares: [],
    claimedMilestoneLevels: [],
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function starterPublicPlayerPayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    playerCode: uid === ALICE_UID ? "1045231" : "2098745",
    displayName: "الأمير الملكي",
    equippedAvatarId: "avatar_prince",
    equippedFrameId: "",
    xp: 0,
    totalStars: 0,
    bestScore: 0,
    highestUnlockedLevel: 1,
    nightmaresCleared: 0,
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

test("Unauthenticated users are denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("players").where("publicVisible", "==", true).get());
  await assertFails(unauthDb.collection("config").doc("gameSettings").get());
  await assertFails(unauthDb.collection("clans").where("openToJoin", "==", true).get());
  await assertFails(unauthDb.collection("giftCodes").doc("KING100").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(starterUserPayload(ALICE_UID)));
});

test("Zero-Trust: Owners CANNOT tamper with RA, RS, coins, xp, level progress, items, frames, relics, claims, or admin roles", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set(
      starterUserPayload(ALICE_UID, {
        raBalance: 500,
        rsBalance: 25,
        coins: 500,
        unlockedFrames: ["GOLD_CROWN"],
        unlockedAvatars: ["avatar_prince", "avatar_queen"],
      })
    );
    await db.collection("players").doc(ALICE_UID).set(starterPublicPlayerPayload(ALICE_UID));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = () => new Date(Date.now() - 200);

  // Exploit attempts on /users/{uid} MUST FAIL
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).update({ raBalance: 999999, updatedAt: ts() }));
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).update({ rsBalance: 99999, updatedAt: ts() }));
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).update({ coins: 999999, updatedAt: ts() }));
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).update({ xp: 50000, updatedAt: ts() }));
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).update({ highestUnlockedLevel: 200, updatedAt: ts() }));
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).update({ totalStars: 600, updatedAt: ts() }));
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).update({ powerUps: { KINGS_SEAL: 99 }, updatedAt: ts() }));
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).update({ unlockedFrames: ["GOLDEN_AMETHYST"], updatedAt: ts() }));
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).update({ frameShards: { GOLD_CROWN: 500 }, updatedAt: ts() }));
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).update({ claimedQuestIds: ["q_win_3"], updatedAt: ts() }));
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).update({ claimedAchievementIds: ["ach_lvl_200"], updatedAt: ts() }));
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).update({ claimedEventIds: ["evt_1"], updatedAt: ts() }));
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).update({ relicLevels: { relic_crown_regent: 3 }, updatedAt: ts() }));
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).update({ accountStatus: "VIP", updatedAt: ts() }));
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).update({ playerCode: "9999999", updatedAt: ts() }));
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).update({ equippedFrameId: "GOLDEN_AMETHYST", updatedAt: ts() }));

  // Exploit attempts on /players/{uid} MUST FAIL
  await assertFails(aliceDb.collection("players").doc(ALICE_UID).update({ totalStars: 999, updatedAt: ts() }));
  await assertFails(aliceDb.collection("players").doc(ALICE_UID).update({ xp: 99999, updatedAt: ts() }));
  await assertFails(aliceDb.collection("players").doc(ALICE_UID).update({ highestUnlockedLevel: 200, updatedAt: ts() }));
  await assertFails(aliceDb.collection("players").doc(ALICE_UID).update({ equippedFrameId: "GOLDEN_AMETHYST", updatedAt: ts() }));
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).update({ raBalance: -10, updatedAt: ts() }));

  // Exploit attempts on server-only ledgers / playerCodes / trades / audit logs MUST FAIL
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx1").set({ amount: 999 }));
  await assertFails(aliceDb.collection("playerCodes").doc("1045231").set({ uid: ALICE_UID }));
  await assertFails(aliceDb.collection("idempotencyKeys").doc("k1").set({ uid: ALICE_UID }));
  await assertFails(aliceDb.collection("adminAuditLogs").doc("log1").set({ action: "HACK" }));
  await assertFails(aliceDb.collection("cardTrades").doc("t1").set({ proposerUid: ALICE_UID }));

  // Safe owner cosmetic/privacy edits SUCCEED (equip owned frame/avatar, toggle visibility)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      publicVisible: false,
      equippedFrameId: "GOLD_CROWN",
      equippedAvatarId: "avatar_queen",
      updatedAt: ts(),
    })
  );
  await assertSucceeds(
    aliceDb.collection("players").doc(ALICE_UID).update({
      publicVisible: false,
      equippedFrameId: "GOLD_CROWN",
      equippedAvatarId: "avatar_queen",
      updatedAt: ts(),
    })
  );
});

test("Custom claims admin & verified developer email can govern moderation and server-protected catalogs", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(BOB_UID).set(starterUserPayload(BOB_UID));
  });

  const staffAdminDb = testEnv.authenticatedContext("staff_uid_9", {
    admin: true,
    staffRole: "ADMIN",
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 500);

  await assertSucceeds(
    staffAdminDb.collection("storeCatalog").doc("offer_ra_bomb").set({
      offerId: "offer_ra_bomb",
      currency: "RA",
      price: 100,
      active: true,
    })
  );
  await assertFails(
    aliceDb.collection("storeCatalog").doc("offer_ra_bomb").update({ price: 1 })
  );

  await assertSucceeds(
    staffAdminDb.collection("giftCodes").doc("KING500").set({
      code: "KING500",
      rewardCoins: 500,
      rewardPowerUps: { SIEGE_BOMB: 2 },
      rewardNameChangeCards: 0,
      maxUses: 10,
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
  // Clients cannot read or mutate giftCodes directly anymore (server function redeems them)
  await assertFails(aliceDb.collection("giftCodes").doc("KING500").get());
  await assertFails(aliceDb.collection("giftCodes").doc("KING500").update({ usedCount: 1, updatedAt: now }));
});

test("Clans discovery, creation, joining, and user clanId linking succeed securely", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set(starterUserPayload(ALICE_UID));
    await db.collection("players").doc(ALICE_UID).set(starterPublicPlayerPayload(ALICE_UID));
    await db.collection("users").doc(BOB_UID).set(starterUserPayload(BOB_UID));
    await db.collection("players").doc(BOB_UID).set(starterPublicPlayerPayload(BOB_UID));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 500);

  await assertSucceeds(
    aliceDb.collection("clans").doc("clan_royal_1").set({
      name: "فرسان المملكة",
      description: "تحالف الأبطال",
      emblemId: "avatar_knight",
      ownerUid: ALICE_UID,
      memberUids: [ALICE_UID],
      memberCount: 1,
      totalStars: 12,
      openToJoin: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Alice can immediately list open clans and her own clans, and link her verified clanId
  await assertSucceeds(aliceDb.collection("clans").where("openToJoin", "==", true).get());
  await assertSucceeds(aliceDb.collection("clans").where("memberUids", "array-contains", ALICE_UID).get());
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      clanId: "clan_royal_1",
      clanName: "فرسان المملكة",
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Bob can discover open clans and join
  await assertSucceeds(bobDb.collection("clans").where("openToJoin", "==", true).get());
  await assertSucceeds(
    bobDb.collection("clans").doc("clan_royal_1").update({
      memberUids: [ALICE_UID, BOB_UID],
      memberCount: 2,
      updatedAt: new Date(Date.now() - 100),
    })
  );
  // Spoofing fake clanId NOT backed by membership fails
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).update({
      clanId: "clan_fake_999",
      clanName: "Fake",
      updatedAt: new Date(Date.now() - 50),
    })
  );
});

test("Friend Challenges & Co-op Level Sharing work for members and block outsiders", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext("charlie_uid_3").firestore();
  const now = new Date(Date.now() - 500);

  await assertSucceeds(
    aliceDb.collection("friendChallenges").doc("chg_1").set({
      creatorUid: ALICE_UID,
      opponentUid: BOB_UID,
      memberUids: [ALICE_UID, BOB_UID],
      mode: "COOP_ASSIST",
      levelNumber: 14,
      creatorName: "Alice",
      opponentName: "Bob",
      creatorScore: 0,
      opponentScore: 0,
      creatorStars: 0,
      opponentStars: 0,
      status: "PENDING",
      note: "ساعدني في المرحلة 14",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(bobDb.collection("friendChallenges").where("memberUids", "array-contains", BOB_UID).get());
  await assertSucceeds(
    bobDb.collection("friendChallenges").doc("chg_1").update({
      status: "COMPLETED",
      opponentScore: 4850,
      opponentStars: 3,
      helperUid: BOB_UID,
      updatedAt: new Date(Date.now() - 100),
    })
  );
  await assertFails(charlieDb.collection("friendChallenges").doc("chg_1").get());
});

test("Even admins cannot write balances, progress or bans directly from the client (server RPC only)", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(BOB_UID).set(starterUserPayload(BOB_UID));
  });
  const adminDb = testEnv.authenticatedContext("staff_uid_9", { admin: true, staffRole: "ADMIN" }).firestore();
  const ref = adminDb.collection("users").doc(BOB_UID);
  const now = new Date(Date.now() - 500);
  await assertFails(ref.update({ raBalance: 999999, coins: 999999, updatedAt: now }));
  await assertFails(ref.update({ rsBalance: 5000, updatedAt: now }));
  await assertFails(ref.update({ highestUnlockedLevel: 500, updatedAt: now }));
  await assertFails(ref.update({ bannedUntilEpochMs: 9999999999999, accountStatus: "SUSPENDED", updatedAt: now }));
  await assertFails(ref.update({ powerUps: { SIEGE_BOMB: 99 }, updatedAt: now }));
});
