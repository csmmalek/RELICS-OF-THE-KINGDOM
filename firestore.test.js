const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_01";
const BOB_UID = "bob_uid_02";
const CHARLIE_UID = "charlie_uid_03";
const ADMIN_UID = "admin_uid_99";
const ADMIN_EMAIL_1 = "zmalqpgg7777@gmail.com";
const ADMIN_EMAIL_2 = "zmalqpgg77@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(offsetMs = 5000) {
  return new Date(Date.now() - offsetMs);
}

function validUserPayload(uid, overrides = {}) {
  const now = pastDate(10000);
  return {
    userId: uid,
    displayName: "Royal Knight",
    equippedAvatarId: "avatar_prince",
    highestUnlockedLevel: 2,
    coins: 250,
    totalStars: 5,
    bestScore: 2400,
    nightmaresCleared: 0,
    totalPiecesMatched: 60,
    totalSpecialsForged: 2,
    totalObstaclesBroken: 8,
    totalLevelsWon: 2,
    dailyStreakDay: 1,
    lastDailyClaimEpochDay: 20400,
    accountStatus: "ACTIVE",
    powerUps: { ROYAL_HAMMER: 3, SIEGE_BOMB: 3, LIGHTNING_SWORD: 3, KINGS_SEAL: 2 },
    levelStars: { "1": 3, "2": 2 },
    levelBestScores: { "1": 1500, "2": 2400 },
    relicLevels: { relic_crown_regent: 1 },
    equippedRelicIds: ["relic_crown_regent"],
    unlockedAvatars: ["avatar_prince"],
    claimedQuestIds: [],
    claimedAchievementIds: [],
    claimedEventIds: [],
    skippedLevels: [],
    clearedNightmares: [],
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validPlayerCardPayload(uid, overrides = {}) {
  const now = pastDate(10000);
  return {
    userId: uid,
    displayName: "Royal Knight",
    equippedAvatarId: "avatar_prince",
    totalStars: 5,
    bestScore: 2400,
    highestUnlockedLevel: 2,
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

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID)));
  await assertFails(unauthDb.collection("players").where("publicVisible", "==", true).get());
  await assertFails(unauthDb.collection("config").doc("gameSettings").get());
  await assertFails(unauthDb.collection("events").where("activeFlag", "==", true).get());
  await assertFails(unauthDb.collection("clans").where("openToJoin", "==", true).get());
});

test("Private user save: owner create/update succeed; privilege escalation, shadow fields, and cross-user fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();

  // Valid create
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID)));

  // Reject self-assigning VIP on fresh create
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set(validUserPayload(BOB_UID, { accountStatus: "VIP" }))
  );

  // Reject @DocumentId 'id' ghost field
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set(validUserPayload(BOB_UID, { id: BOB_UID }))
  );

  // Valid partial update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      coins: 400,
      highestUnlockedLevel: 3,
      updatedAt: pastDate(1000),
    })
  );

  // Reject self-escalation on update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      accountStatus: "VIP",
      updatedAt: pastDate(500),
    })
  );

  // Reject future timestamp skew
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      coins: 500,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject cross-user read, list, update
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ coins: 9999, updatedAt: pastDate(500) }));
});

test("Admin security: spoofed unverified email rejected; verified developer emails can manage accounts, config, and events", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID)));

  // Unverified spoofed admin token MUST fail
  const spoofDb = testEnv.authenticatedContext("spoof_uid", { email: ADMIN_EMAIL_1, email_verified: false }).firestore();
  await assertFails(spoofDb.collection("users").get());
  await assertFails(
    spoofDb.collection("config").doc("gameSettings").set({
      guestMaxLevel: 5,
      globalCoinMultiplier: 2,
      announcementAr: "اختراق",
      announcementEn: "Hack",
      seasonTitleAr: "موسم",
      seasonTitleEn: "Season",
      maintenanceMode: false,
      updatedAt: pastDate(1000),
    })
  );

  // Verified developer email #1 & #2 MUST succeed
  const adminDb1 = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL_1, email_verified: true }).firestore();
  const adminDb2 = testEnv.authenticatedContext("admin_uid_alt", { email: ADMIN_EMAIL_2, email_verified: true }).firestore();

  await assertSucceeds(adminDb1.collection("users").get());
  await assertSucceeds(
    adminDb1.collection("config").doc("gameSettings").set({
      guestMaxLevel: 2,
      globalCoinMultiplier: 2,
      announcementAr: "أهلاً بكم في الموسم الملكي!",
      announcementEn: "Welcome to the Royal Season!",
      seasonTitleAr: "الموسم الأول",
      seasonTitleEn: "Season 1",
      maintenanceMode: false,
      updatedAt: pastDate(2000),
    })
  );

  await assertSucceeds(
    adminDb2.collection("events").doc("evt_daily_1").set({
      titleAr: "تحدي النصر اليومي",
      titleEn: "Daily Victory Rush",
      descriptionAr: "اربح 3 مراحل اليوم",
      descriptionEn: "Win 3 levels today",
      category: "DAILY",
      goalKind: "WIN_LEVELS",
      targetCount: 3,
      rewardCoins: 200,
      rewardPowerUp: "SIEGE_BOMB",
      activeFlag: true,
      scheduleLabel: "24h",
      createdAt: pastDate(2000),
      updatedAt: pastDate(2000),
    })
  );

  // Admin suspends Alice; Alice can no longer update her save
  await assertSucceeds(
    adminDb1.collection("users").doc(ALICE_UID).update({
      coins: 1000,
      accountStatus: "SUSPENDED",
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      coins: 1200,
      updatedAt: pastDate(500),
    })
  );
});

test("Public leaderboard players & live events enforce aligned list queries", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL_1, email_verified: true }).firestore();

  await assertSucceeds(aliceDb.collection("players").doc(ALICE_UID).set(validPlayerCardPayload(ALICE_UID)));
  await assertSucceeds(
    adminDb.collection("events").doc("evt_active").set({
      titleAr: "مهرجان الصيف",
      titleEn: "Summer Festival",
      descriptionAr: "اجمع 15 نجمة",
      descriptionEn: "Collect 15 stars",
      category: "SEASONAL",
      goalKind: "COLLECT_STARS",
      targetCount: 15,
      rewardCoins: 500,
      rewardPowerUp: "KINGS_SEAL",
      activeFlag: true,
      scheduleLabel: "Season 1",
      createdAt: pastDate(2000),
      updatedAt: pastDate(2000),
    })
  );

  // Filtered queries match rules and succeed
  await assertSucceeds(aliceDb.collection("players").where("publicVisible", "==", true).get());
  await assertSucceeds(aliceDb.collection("events").where("activeFlag", "==", true).get());

  // Unfiltered list queries by non-admin MUST fail
  await assertFails(aliceDb.collection("players").get());
  await assertFails(aliceDb.collection("events").get());

  // Non-admin cannot create or modify config/events
  await assertFails(
    aliceDb.collection("events").doc("evt_hack").set({
      titleAr: "مفبرك",
      titleEn: "Fake",
      descriptionAr: "لا",
      descriptionEn: "No",
      category: "DAILY",
      goalKind: "WIN_LEVELS",
      targetCount: 1,
      rewardCoins: 9999,
      rewardPowerUp: "NONE",
      activeFlag: true,
      scheduleLabel: "Now",
      createdAt: pastDate(1000),
      updatedAt: pastDate(1000),
    })
  );
});

test("Friendships and direct chat enforce acceptance, member isolation, and aligned queries", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const pairId = `${ALICE_UID}_${BOB_UID}`;

  // Cannot send direct message before friendship accepted
  await assertFails(
    aliceDb.collection("friendChats").doc(pairId).collection("messages").doc("msg1").set({
      senderUid: ALICE_UID,
      senderName: "Alice",
      senderAvatarId: "avatar_prince",
      text: "Hello!",
      memberUids: [ALICE_UID, BOB_UID],
      createdAt: pastDate(1000),
    })
  );

  // Alice sends PENDING friend request
  await assertSucceeds(
    aliceDb.collection("friendships").doc(pairId).set({
      requesterUid: ALICE_UID,
      recipientUid: BOB_UID,
      memberUids: [ALICE_UID, BOB_UID],
      requesterName: "Alice",
      recipientName: "Bob",
      requesterAvatarId: "avatar_prince",
      recipientAvatarId: "avatar_knight",
      status: "PENDING",
      createdAt: pastDate(3000),
      updatedAt: pastDate(3000),
    })
  );

  // Alice cannot self-accept; Charlie cannot read or update
  await assertFails(
    aliceDb.collection("friendships").doc(pairId).update({ status: "ACCEPTED", updatedAt: pastDate(1000) })
  );
  await assertFails(charlieDb.collection("friendships").doc(pairId).get());

  // Bob accepts
  await assertSucceeds(
    bobDb.collection("friendships").doc(pairId).update({ status: "ACCEPTED", updatedAt: pastDate(2000) })
  );

  // Now Alice & Bob can message & query with memberUids filter
  await assertSucceeds(
    aliceDb.collection("friendChats").doc(pairId).collection("messages").doc("msg1").set({
      senderUid: ALICE_UID,
      senderName: "Alice",
      senderAvatarId: "avatar_prince",
      text: "Greetings comrade!",
      memberUids: [ALICE_UID, BOB_UID],
      createdAt: pastDate(1000),
    })
  );
  await assertSucceeds(
    bobDb.collection("friendChats").doc(pairId).collection("messages")
      .where("memberUids", "array-contains", BOB_UID)
      .get()
  );

  // Charlie cannot read or write to Alice-Bob chat
  await assertFails(
    charlieDb.collection("friendChats").doc(pairId).collection("messages").doc("msg1").get()
  );
  await assertFails(
    charlieDb.collection("friendChats").doc(pairId).collection("messages").doc("msg2").set({
      senderUid: CHARLIE_UID,
      senderName: "Charlie",
      senderAvatarId: "avatar_prince",
      text: "Spying",
      memberUids: [ALICE_UID, BOB_UID, CHARLIE_UID],
      createdAt: pastDate(500),
    })
  );
});

test("Clans and clan chat enforce membership rules and aligned queries", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const clanId = "clan_royal_guard";

  // Alice creates clan
  await assertSucceeds(
    aliceDb.collection("clans").doc(clanId).set({
      name: "Royal Guard",
      description: "Defenders of the Crown",
      emblemId: "avatar_knight",
      ownerUid: ALICE_UID,
      memberUids: [ALICE_UID],
      memberCount: 1,
      totalStars: 5,
      openToJoin: true,
      createdAt: pastDate(5000),
      updatedAt: pastDate(5000),
    })
  );

  // Non-member Bob cannot send clan chat message before joining
  await assertFails(
    bobDb.collection("clans").doc(clanId).collection("messages").doc("m0").set({
      senderUid: BOB_UID,
      senderName: "Bob",
      senderAvatarId: "avatar_prince",
      text: "Let me in",
      memberUids: [ALICE_UID, BOB_UID],
      createdAt: pastDate(1000),
    })
  );

  // Bob joins clan cleanly
  await assertSucceeds(
    bobDb.collection("clans").doc(clanId).update({
      memberUids: [ALICE_UID, BOB_UID],
      memberCount: 2,
      totalStars: 10,
      updatedAt: pastDate(2000),
    })
  );

  // Bob sends clan message and queries with memberUids filter
  await assertSucceeds(
    bobDb.collection("clans").doc(clanId).collection("messages").doc("m1").set({
      senderUid: BOB_UID,
      senderName: "Bob",
      senderAvatarId: "avatar_knight",
      text: "Hail the King!",
      memberUids: [ALICE_UID, BOB_UID],
      createdAt: pastDate(1000),
    })
  );
  await assertSucceeds(
    aliceDb.collection("clans").doc(clanId).collection("messages")
      .where("memberUids", "array-contains", ALICE_UID)
      .get()
  );

  // Charlie cannot read Alice/Bob's clan message directly, unfiltered, or by filtering for Alice
  await assertFails(
    charlieDb.collection("clans").doc(clanId).collection("messages").doc("m1").get()
  );
  await assertFails(
    charlieDb.collection("clans").doc(clanId).collection("messages").get()
  );
  await assertFails(
    charlieDb.collection("clans").doc(clanId).collection("messages")
      .where("memberUids", "array-contains", ALICE_UID)
      .get()
  );

  // Bob leaves clan cleanly
  await assertSucceeds(
    bobDb.collection("clans").doc(clanId).update({
      memberUids: [ALICE_UID],
      memberCount: 1,
      totalStars: 5,
      updatedAt: pastDate(500),
    })
  );
});
