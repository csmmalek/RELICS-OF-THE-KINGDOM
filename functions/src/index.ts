import { onRequest } from "firebase-functions/v2/https";
import * as logger from "firebase-functions/logger";
import { initializeApp, getApps } from "firebase-admin/app";
import { getAuth, DecodedIdToken } from "firebase-admin/auth";
import { getFirestore, FieldValue, FieldPath } from "firebase-admin/firestore";
import {
  ALBUM_SET_IDS,
  BatchLevelInput,
  CardRarity,
  EconomyMigrationInput,
  ECONOMY_SCHEMA_VERSION,
  FIRESTORE_DATABASE_ID,
  MAX_SAFE_BALANCE,
  PACK_SPECS,
  PASS_PREMIUM_PRICE_RS,
  PASS_XP_WIN,
  PASS_XP_LOSS,
  PASS_TOTAL_TIERS,
  PASS_XP_PER_TIER,
  PackType,
  SEASON_01_ID,
  SHARDS_BY_RARITY,
  assertPositiveInt,
  buildAlbum72CardsMeta,
  buildSeason01PassTiers,
  clampNonNegativeInt,
  computeCoinsToRaMigration,
  generateSevenDigitPlayerCode,
  isSevenDigitNumericCode,
  simulateOpenAlbumPack,
  validateLevelBatch,
  validateTradeEligibility,
} from "./domain/economyAndIdentity";

if (getApps().length === 0) {
  initializeApp();
}

const db = getFirestore(FIRESTORE_DATABASE_ID);

const DEVELOPER_EMAILS = new Set([
  "zmalqpgg77@gmail.com",
  "zmalqpgg7777@gmail.com",
]);

function isVerifiedAdmin(token: DecodedIdToken): boolean {
  if ((token as Record<string, unknown>).admin === true) return true;
  const role = (token as Record<string, unknown>).staffRole;
  if (role === "OWNER" || role === "ADMIN") return true;
  const email = (token.email || "").toLowerCase();
  return token.email_verified === true && DEVELOPER_EMAILS.has(email);
}

interface RelicServerSpec {
  id: string;
  unlockAtLevel: number;
  restoreCostBase: number;
}

const RELIC_SPECS: Record<string, RelicServerSpec> = {
  relic_crown_regent: { id: "relic_crown_regent", unlockAtLevel: 1, restoreCostBase: 120 },
  relic_frost_chalice: { id: "relic_frost_chalice", unlockAtLevel: 4, restoreCostBase: 160 },
  relic_golden_compass: { id: "relic_golden_compass", unlockAtLevel: 8, restoreCostBase: 170 },
  relic_storm_blade: { id: "relic_storm_blade", unlockAtLevel: 12, restoreCostBase: 210 },
  relic_emerald_scepter: { id: "relic_emerald_scepter", unlockAtLevel: 16, restoreCostBase: 230 },
  relic_iron_bastion: { id: "relic_iron_bastion", unlockAtLevel: 20, restoreCostBase: 260 },
  relic_astral_orb: { id: "relic_astral_orb", unlockAtLevel: 24, restoreCostBase: 290 },
  relic_sun_diadem: { id: "relic_sun_diadem", unlockAtLevel: 28, restoreCostBase: 340 },
  relic_ruby_gauntlet: { id: "relic_ruby_gauntlet", unlockAtLevel: 45, restoreCostBase: 420 },
  relic_sapphire_aegis: { id: "relic_sapphire_aegis", unlockAtLevel: 80, restoreCostBase: 520 },
  relic_galaxy_crown: { id: "relic_galaxy_crown", unlockAtLevel: 125, restoreCostBase: 640 },
  relic_emperor_seal: { id: "relic_emperor_seal", unlockAtLevel: 175, restoreCostBase: 820 },
};

const MILESTONE_SPECS: Record<number, { ra: number; powerUps: Record<string, number> }> = {
  5: { ra: 250, powerUps: { ROYAL_HAMMER: 1 } },
  10: { ra: 400, powerUps: { SIEGE_BOMB: 1, ROYAL_HAMMER: 1 } },
  15: { ra: 500, powerUps: { LIGHTNING_SWORD: 1, SIEGE_BOMB: 1 } },
  20: { ra: 650, powerUps: { KINGS_SEAL: 1, ROYAL_HAMMER: 1 } },
  30: { ra: 900, powerUps: { KINGS_SEAL: 1, LIGHTNING_SWORD: 1, SIEGE_BOMB: 1 } },
  40: { ra: 1100, powerUps: { SIEGE_BOMB: 2, LIGHTNING_SWORD: 1 } },
  50: { ra: 1500, powerUps: { ROYAL_HAMMER: 2, SIEGE_BOMB: 2, KINGS_SEAL: 1 } },
  60: { ra: 1400, powerUps: { LIGHTNING_SWORD: 2, ROYAL_HAMMER: 2 } },
  75: { ra: 1850, powerUps: { KINGS_SEAL: 2, SIEGE_BOMB: 2, LIGHTNING_SWORD: 1 } },
  90: { ra: 1700, powerUps: { ROYAL_HAMMER: 2, LIGHTNING_SWORD: 2 } },
  100: { ra: 2500, powerUps: { ROYAL_HAMMER: 3, SIEGE_BOMB: 2, LIGHTNING_SWORD: 2, KINGS_SEAL: 2 } },
  120: { ra: 2100, powerUps: { SIEGE_BOMB: 3, KINGS_SEAL: 1 } },
  140: { ra: 2300, powerUps: { LIGHTNING_SWORD: 3, KINGS_SEAL: 2 } },
  160: { ra: 2600, powerUps: { ROYAL_HAMMER: 3, SIEGE_BOMB: 3, LIGHTNING_SWORD: 2 } },
  180: { ra: 2900, powerUps: { KINGS_SEAL: 3, LIGHTNING_SWORD: 3 } },
  200: { ra: 3500, powerUps: { ROYAL_HAMMER: 4, SIEGE_BOMB: 4, LIGHTNING_SWORD: 4, KINGS_SEAL: 3 } },
};

const FRAME_REQUIRED_SHARDS: Record<string, number> = {
  GOLD_CROWN: 10,
  ARCANE_VIOLET: 12,
  ICE_CRYSTAL: 12,
  NATURE_BLOSSOM: 10,
  FLAME_DRAGON: 15,
  LUNAR_CRESCENT: 12,
  WINGED_SAPPHIRE: 14,
  CYBER_PRISM: 12,
  COSMIC_VORTEX: 16,
  GOLDEN_AMETHYST: 18,
};

interface ShardSourceSpec {
  claimId: string;
  frameId: string;
  shards: number;
  kind: string;
  target: number;
}

/** مصادر شظايا الإطارات المعتمدة على الخادم (مطابقة لـ AvatarFrameCatalog.getShardSources في التطبيق). */
const SHARD_SOURCES: ShardSourceSpec[] = [
  { claimId: "shard_gold_lvl_5", frameId: "GOLD_CROWN", shards: 3, kind: "LEVEL_MILESTONE", target: 5 },
  { claimId: "shard_gold_stars_15", frameId: "GOLD_CROWN", shards: 3, kind: "STARS_MILESTONE", target: 15 },
  { claimId: "shard_gold_stars_45", frameId: "GOLD_CROWN", shards: 4, kind: "STARS_MILESTONE", target: 45 },
  { claimId: "shard_nature_quests_2", frameId: "NATURE_BLOSSOM", shards: 3, kind: "QUESTS_CLAIMED", target: 2 },
  { claimId: "shard_nature_quests_5", frameId: "NATURE_BLOSSOM", shards: 3, kind: "QUESTS_CLAIMED", target: 5 },
  { claimId: "shard_nature_lvl_20", frameId: "NATURE_BLOSSOM", shards: 4, kind: "LEVEL_MILESTONE", target: 20 },
  { claimId: "shard_ice_weekly_{WEEK}_top20", frameId: "ICE_CRYSTAL", shards: 6, kind: "WEEKLY_RANK_TIER", target: 20 },
  { claimId: "shard_ice_stars_30", frameId: "ICE_CRYSTAL", shards: 3, kind: "STARS_MILESTONE", target: 30 },
  { claimId: "shard_ice_lvl_35", frameId: "ICE_CRYSTAL", shards: 3, kind: "LEVEL_MILESTONE", target: 35 },
  { claimId: "shard_arcane_event_1", frameId: "ARCANE_VIOLET", shards: 4, kind: "SEASON_EVENTS_CLAIMED", target: 1 },
  { claimId: "shard_arcane_nightmare_2", frameId: "ARCANE_VIOLET", shards: 4, kind: "NIGHTMARE_CLEAR", target: 2 },
  { claimId: "shard_arcane_stars_75", frameId: "ARCANE_VIOLET", shards: 4, kind: "STARS_MILESTONE", target: 75 },
  { claimId: "shard_flame_nightmare_4", frameId: "FLAME_DRAGON", shards: 5, kind: "NIGHTMARE_CLEAR", target: 4 },
  { claimId: "shard_flame_monthly_{MONTH}_top10", frameId: "FLAME_DRAGON", shards: 5, kind: "MONTHLY_RANK_TIER", target: 10 },
  { claimId: "shard_flame_lvl_60", frameId: "FLAME_DRAGON", shards: 5, kind: "LEVEL_MILESTONE", target: 60 },
  { claimId: "shard_lunar_lvl_12", frameId: "LUNAR_CRESCENT", shards: 4, kind: "LEVEL_MILESTONE", target: 12 },
  { claimId: "shard_lunar_quests_4", frameId: "LUNAR_CRESCENT", shards: 4, kind: "QUESTS_CLAIMED", target: 4 },
  { claimId: "shard_lunar_stars_60", frameId: "LUNAR_CRESCENT", shards: 4, kind: "STARS_MILESTONE", target: 60 },
  { claimId: "shard_winged_rescue_1", frameId: "WINGED_SAPPHIRE", shards: 4, kind: "NIGHTMARE_CLEAR", target: 1 },
  { claimId: "shard_winged_lvl_25", frameId: "WINGED_SAPPHIRE", shards: 5, kind: "LEVEL_MILESTONE", target: 25 },
  { claimId: "shard_winged_stars_90", frameId: "WINGED_SAPPHIRE", shards: 5, kind: "STARS_MILESTONE", target: 90 },
  { claimId: "shard_cyber_quests_6", frameId: "CYBER_PRISM", shards: 4, kind: "QUESTS_CLAIMED", target: 6 },
  { claimId: "shard_cyber_events_2", frameId: "CYBER_PRISM", shards: 4, kind: "SEASON_EVENTS_CLAIMED", target: 2 },
  { claimId: "shard_cyber_lvl_45", frameId: "CYBER_PRISM", shards: 4, kind: "LEVEL_MILESTONE", target: 45 },
  { claimId: "shard_cosmic_weekly_{WEEK}_top10", frameId: "COSMIC_VORTEX", shards: 6, kind: "WEEKLY_RANK_TIER", target: 10 },
  { claimId: "shard_cosmic_stars_120", frameId: "COSMIC_VORTEX", shards: 5, kind: "STARS_MILESTONE", target: 120 },
  { claimId: "shard_cosmic_lvl_80", frameId: "COSMIC_VORTEX", shards: 5, kind: "LEVEL_MILESTONE", target: 80 },
  { claimId: "shard_amethyst_rescue_6", frameId: "GOLDEN_AMETHYST", shards: 6, kind: "NIGHTMARE_CLEAR", target: 6 },
  { claimId: "shard_amethyst_monthly_{MONTH}_top5", frameId: "GOLDEN_AMETHYST", shards: 6, kind: "MONTHLY_RANK_TIER", target: 5 },
  { claimId: "shard_amethyst_lvl_100", frameId: "GOLDEN_AMETHYST", shards: 6, kind: "LEVEL_MILESTONE", target: 100 },
];

function isoWeekKey(d: Date): string {
  const t = new Date(Date.UTC(d.getUTCFullYear(), d.getUTCMonth(), d.getUTCDate()));
  const day = t.getUTCDay() || 7;
  t.setUTCDate(t.getUTCDate() + 4 - day);
  const yearStart = Date.UTC(t.getUTCFullYear(), 0, 1);
  const week = Math.ceil(((t.getTime() - yearStart) / 86_400_000 + 1) / 7);
  return `${t.getUTCFullYear()}-W${String(week).padStart(2, "0")}`;
}

function monthKeyOf(d: Date): string {
  return `${d.getUTCFullYear()}-${String(d.getUTCMonth() + 1).padStart(2, "0")}`;
}

/** ترتيب اللاعب كما تعرضه قائمة المتصدرين: نجوم ثم أفضل نتيجة ثم أعلى مرحلة، بين اللاعبين الظاهرين فقط. */
async function serverLeaderboardRank(uid: string): Promise<number | null> {
  const snap = await db.collection("players").orderBy("totalStars", "desc").limit(200).get();
  const list = snap.docs
    .filter((d) => d.data().publicVisible === true)
    .map((d) => ({
      id: d.id,
      stars: clampNonNegativeInt(d.data().totalStars ?? 0),
      best: clampNonNegativeInt(d.data().bestScore ?? 0, Number.MAX_SAFE_INTEGER),
      lvl: clampNonNegativeInt(d.data().highestUnlockedLevel ?? 1, 2000),
    }))
    .sort((a, b) => b.stars - a.stars || b.best - a.best || b.lvl - a.lvl)
    .slice(0, 100);
  const idx = list.findIndex((x) => x.id === uid);
  return idx >= 0 ? idx + 1 : null;
}

interface QuestServerSpec {
  id: string;
  metric: "PIECES" | "SPECIALS" | "OBSTACLES" | "WINS";
  target: number;
  rewardRa: number;
  powerUp?: string;
}

const QUEST_SPECS: Record<string, QuestServerSpec> = {
  q_match_80: { id: "q_match_80", metric: "PIECES", target: 80, rewardRa: 90, powerUp: "ROYAL_HAMMER" },
  q_special_10: { id: "q_special_10", metric: "SPECIALS", target: 10, rewardRa: 120, powerUp: "LIGHTNING_SWORD" },
  q_obs_20: { id: "q_obs_20", metric: "OBSTACLES", target: 20, rewardRa: 140, powerUp: "SIEGE_BOMB" },
  q_win_3: { id: "q_win_3", metric: "WINS", target: 3, rewardRa: 150, powerUp: "KINGS_SEAL" },
  q_match_250: { id: "q_match_250", metric: "PIECES", target: 250, rewardRa: 220, powerUp: "SIEGE_BOMB" },
  q_obs_60: { id: "q_obs_60", metric: "OBSTACLES", target: 60, rewardRa: 280, powerUp: "KINGS_SEAL" },
  q_win_15: { id: "q_win_15", metric: "WINS", target: 15, rewardRa: 420, powerUp: "LIGHTNING_SWORD" },
  q_special_40: { id: "q_special_40", metric: "SPECIALS", target: 40, rewardRa: 500, powerUp: "KINGS_SEAL" },
  q_match_800: { id: "q_match_800", metric: "PIECES", target: 800, rewardRa: 650, powerUp: "SIEGE_BOMB" },
};

interface AchievementServerSpec {
  id: string;
  metric: "STARS" | "LEVEL" | "RESCUES";
  target: number;
  rewardRa: number;
  rewardRs: number;
}

const ACHIEVEMENT_SPECS: Record<string, AchievementServerSpec> = {
  ach_stars_15: { id: "ach_stars_15", metric: "STARS", target: 15, rewardRa: 150, rewardRs: 5 },
  ach_stars_45: { id: "ach_stars_45", metric: "STARS", target: 45, rewardRa: 350, rewardRs: 10 },
  ach_stars_150: { id: "ach_stars_150", metric: "STARS", target: 150, rewardRa: 700, rewardRs: 15 },
  ach_stars_300: { id: "ach_stars_300", metric: "STARS", target: 300, rewardRa: 1200, rewardRs: 25 },
  ach_stars_500: { id: "ach_stars_500", metric: "STARS", target: 500, rewardRa: 2200, rewardRs: 40 },
  ach_lvl_10: { id: "ach_lvl_10", metric: "LEVEL", target: 11, rewardRa: 200, rewardRs: 5 },
  ach_lvl_20: { id: "ach_lvl_20", metric: "LEVEL", target: 21, rewardRa: 320, rewardRs: 10 },
  ach_lvl_30: { id: "ach_lvl_30", metric: "LEVEL", target: 30, rewardRa: 500, rewardRs: 15 },
  ach_lvl_50: { id: "ach_lvl_50", metric: "LEVEL", target: 51, rewardRa: 750, rewardRs: 20 },
  ach_lvl_100: { id: "ach_lvl_100", metric: "LEVEL", target: 101, rewardRa: 1400, rewardRs: 35 },
  ach_lvl_150: { id: "ach_lvl_150", metric: "LEVEL", target: 151, rewardRa: 1900, rewardRs: 50 },
  ach_lvl_200: { id: "ach_lvl_200", metric: "LEVEL", target: 200, rewardRa: 2500, rewardRs: 80 },
  ach_nightmare_4: { id: "ach_nightmare_4", metric: "RESCUES", target: 4, rewardRa: 340, rewardRs: 10 },
  ach_nightmare_12: { id: "ach_nightmare_12", metric: "RESCUES", target: 8, rewardRa: 950, rewardRs: 20 },
};

const DAILY_REWARDS = [
  { day: 1, ra: 80, powerUp: null },
  { day: 2, ra: 120, powerUp: "ROYAL_HAMMER" },
  { day: 3, ra: 170, powerUp: null },
  { day: 4, ra: 220, powerUp: "SIEGE_BOMB" },
  { day: 5, ra: 280, powerUp: "LIGHTNING_SWORD" },
  { day: 6, ra: 380, powerUp: null },
  { day: 7, ra: 600, powerUp: "KINGS_SEAL" },
];

interface BuiltInStoreOffer {
  offerId: string;
  currency: "RA" | "RS";
  price: number;
  powerUp?: string;
  quantity?: number;
  isBundle?: boolean;
  packType?: PackType;
  grantsPassPremium?: boolean;
  grantsRa?: number;
}

const BUILT_IN_STORE_OFFERS: Record<string, BuiltInStoreOffer> = {
  shop_hammer: { offerId: "shop_hammer", currency: "RA", price: 120, powerUp: "ROYAL_HAMMER", quantity: 1 },
  shop_bomb: { offerId: "shop_bomb", currency: "RA", price: 160, powerUp: "SIEGE_BOMB", quantity: 1 },
  shop_lightning: { offerId: "shop_lightning", currency: "RA", price: 180, powerUp: "LIGHTNING_SWORD", quantity: 1 },
  shop_seal: { offerId: "shop_seal", currency: "RA", price: 240, powerUp: "KINGS_SEAL", quantity: 1 },
  shop_bundle: { offerId: "shop_bundle", currency: "RA", price: 540, isBundle: true, quantity: 1 },
  shop_mega_bundle: { offerId: "shop_mega_bundle", currency: "RA", price: 1450, isBundle: true, quantity: 3 },
  rs_bundle_royal_chest: { offerId: "rs_bundle_royal_chest", currency: "RS", price: 90, isBundle: true, quantity: 3 },
  rs_pass_premium: { offerId: "rs_pass_premium", currency: "RS", price: PASS_PREMIUM_PRICE_RS, grantsPassPremium: true },
  rs_ra_pouch: { offerId: "rs_ra_pouch", currency: "RS", price: 45, grantsRa: 900 },
  pack_bronze_ra: { offerId: "pack_bronze_ra", currency: "RA", price: PACK_SPECS.BRONZE.priceRa, packType: "BRONZE" },
  pack_silver_ra: { offerId: "pack_silver_ra", currency: "RA", price: PACK_SPECS.SILVER.priceRa, packType: "SILVER" },
  pack_royal_rs: { offerId: "pack_royal_rs", currency: "RS", price: PACK_SPECS.ROYAL.priceRs, packType: "ROYAL" },
  pack_legends_rs: { offerId: "pack_legends_rs", currency: "RS", price: PACK_SPECS.LEGENDS.priceRs, packType: "LEGENDS" },
};

const ALL_72_CARDS = buildAlbum72CardsMeta();
const CARDS_BY_ID = Object.fromEntries(ALL_72_CARDS.map((c) => [c.cardId, c]));
const PASS_50_TIERS = buildSeason01PassTiers();

function todayEpochDay(): number {
  return Math.floor(Date.now() / 86_400_000);
}

function defaultPowerUps(starter = true): Record<string, number> {
  return starter
    ? { ROYAL_HAMMER: 2, SIEGE_BOMB: 1, LIGHTNING_SWORD: 1, KINGS_SEAL: 1 }
    : { ROYAL_HAMMER: 0, SIEGE_BOMB: 0, LIGHTNING_SWORD: 0, KINGS_SEAL: 0 };
}

function asStringMap(raw: unknown): Record<string, number> {
  if (!raw || typeof raw !== "object" || Array.isArray(raw)) return {};
  const out: Record<string, number> = {};
  for (const [k, v] of Object.entries(raw as Record<string, unknown>)) {
    out[k] = clampNonNegativeInt(v);
  }
  return out;
}

function asStringArray(raw: unknown): string[] {
  return Array.isArray(raw) ? raw.filter((v): v is string => typeof v === "string") : [];
}

function asIntArray(raw: unknown): number[] {
  return Array.isArray(raw) ? raw.filter((v): v is number => typeof v === "number" && Number.isInteger(v)) : [];
}

async function allocateUniquePlayerCode(
  tx: FirebaseFirestore.Transaction,
  uid: string,
  preferred?: string
): Promise<string> {
  if (isSevenDigitNumericCode(preferred)) {
    const codeRef = db.collection("playerCodes").doc(preferred);
    const snap = await tx.get(codeRef);
    if (!snap.exists || snap.data()?.uid === uid) {
      return preferred;
    }
  }
  for (let attempt = 0; attempt < 24; attempt++) {
    const candidate = generateSevenDigitPlayerCode(uid, attempt);
    const codeRef = db.collection("playerCodes").doc(candidate);
    const snap = await tx.get(codeRef);
    if (!snap.exists || snap.data()?.uid === uid) {
      return candidate;
    }
  }
  throw new Error("PLAYER_CODE_ALLOCATION_EXHAUSTED");
}

function writeLedgerTx(
  tx: FirebaseFirestore.Transaction,
  uid: string,
  txId: string,
  entry: {
    type: string;
    currency: "RA" | "RS" | "SHARDS" | "ITEM";
    amount: number;
    balanceAfterRa: number;
    balanceAfterRs: number;
    reason: string;
    metadata?: Record<string, unknown>;
  }
) {
  const ref = db.collection("users").doc(uid).collection("transactions").doc(txId);
  tx.set(ref, {
    txId,
    uid,
    type: entry.type,
    currency: entry.currency,
    amount: entry.amount,
    balanceAfterRa: entry.balanceAfterRa,
    balanceAfterRs: entry.balanceAfterRs,
    reason: entry.reason,
    metadata: entry.metadata ?? {},
    createdAt: FieldValue.serverTimestamp(),
  });
}

function computeUnlockedAvatarsServer(data: {
  highestUnlockedLevel: number;
  totalStars: number;
  nightmaresCleared: number;
}): string[] {
  const unlocked = ["avatar_prince"];
  if (data.nightmaresCleared >= 1) unlocked.push("avatar_queen");
  if (data.highestUnlockedLevel >= 5) unlocked.push("avatar_knight");
  if (data.highestUnlockedLevel >= 12) unlocked.push("avatar_sorceress");
  if (data.highestUnlockedLevel >= 18) unlocked.push("avatar_wizard");
  if (data.nightmaresCleared >= 3) unlocked.push("avatar_dragon");
  if (data.totalStars >= 25) unlocked.push("avatar_guardian");
  if (data.totalStars >= 45) unlocked.push("avatar_adventurer");
  if (data.nightmaresCleared >= 5) unlocked.push("avatar_wolf");
  if (data.highestUnlockedLevel >= 30) unlocked.push("avatar_shadow");
  return unlocked;
}

function makeTxId(prefix: string, uid: string, key?: string): string {
  const raw = key ? `${prefix}_${uid}_${key}` : `${prefix}_${uid}_${Date.now()}_${Math.floor(Math.random() * 10000)}`;
  return raw.replace(/[^a-zA-Z0-9_-]/g, "_").slice(0, 120);
}

async function handleBootstrapPlayerProfile(uid: string, token: DecodedIdToken, payload: Record<string, unknown>) {
  const requestedName =
    typeof payload.displayName === "string" && payload.displayName.trim().length >= 2
      ? payload.displayName.trim().slice(0, 40)
      : (token.name || "الأمير الملكي").slice(0, 40);

  return db.runTransaction(async (tx) => {
    const userRef = db.collection("users").doc(uid);
    const playerRef = db.collection("players").doc(uid);
    const userSnap = await tx.get(userRef);

    if (!userSnap.exists) {
      const code = await allocateUniquePlayerCode(tx, uid);
      const codeRef = db.collection("playerCodes").doc(code);
      const starterRa = 250;
      const starterPowerUps = defaultPowerUps(true);
      const profileDoc: Record<string, unknown> = {
        userId: uid,
        playerCode: code,
        legacyPlayerCode: "",
        displayName: requestedName,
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
        coins: starterRa,
        raBalance: starterRa,
        rsBalance: 0,
        earnedCoins: starterRa,
        purchasedCoins: 0,
        economySchemaVersion: ECONOMY_SCHEMA_VERSION,
        legacyCoinsMigrated: 0,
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
        powerUps: starterPowerUps,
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
        relicShards: 0,
        passState: {
          seasonId: SEASON_01_ID,
          xp: 0,
          premiumOwned: false,
          claimedFreeTiers: [],
          claimedPremiumTiers: [],
        },
        albumState: {
          seasonId: SEASON_01_ID,
          ownedCounts: {},
          claimedSetIds: [],
          grandRewardClaimed: false,
          dailyTradesCount: 0,
          dailyTradesEpochDay: 0,
        },
        clanId: "",
        clanName: "",
        createdAt: FieldValue.serverTimestamp(),
        updatedAt: FieldValue.serverTimestamp(),
      };

      tx.set(userRef, profileDoc);
      tx.set(playerRef, {
        userId: uid,
        playerCode: code,
        displayName: requestedName,
        equippedAvatarId: "avatar_prince",
        equippedFrameId: "",
        xp: 0,
        totalStars: 0,
        bestScore: 0,
        highestUnlockedLevel: 1,
        nightmaresCleared: 0,
        accountStatus: "ACTIVE",
        publicVisible: true,
        clanId: "",
        clanName: "",
        createdAt: FieldValue.serverTimestamp(),
        updatedAt: FieldValue.serverTimestamp(),
      });
      tx.set(codeRef, {
        uid,
        playerCode: code,
        displayName: requestedName,
        createdAt: FieldValue.serverTimestamp(),
      });
      writeLedgerTx(tx, uid, `bootstrap_${uid}`, {
        type: "STARTER_GRANT",
        currency: "RA",
        amount: starterRa,
        balanceAfterRa: starterRa,
        balanceAfterRs: 0,
        reason: "Initial royal account creation starter RA",
      });
      return { playerCode: code, raBalance: starterRa, rsBalance: 0, migratedNow: false };
    }

    const data = userSnap.data() || {};
    const existingCode = typeof data.playerCode === "string" ? data.playerCode : "";
    let finalCode = existingCode;
    let legacyCode = typeof data.legacyPlayerCode === "string" ? data.legacyPlayerCode : "";
    let codeMigrated = false;

    if (!isSevenDigitNumericCode(existingCode)) {
      legacyCode = existingCode;
      finalCode = await allocateUniquePlayerCode(tx, uid);
      codeMigrated = true;
    }

    const migrationInput: EconomyMigrationInput = {
      uid,
      coins: clampNonNegativeInt(data.coins ?? 0),
      raBalance: clampNonNegativeInt(data.raBalance ?? 0),
      rsBalance: clampNonNegativeInt(data.rsBalance ?? 0),
      economySchemaVersion: clampNonNegativeInt(data.economySchemaVersion ?? 1, 100),
      legacyCoinsMigrated: clampNonNegativeInt(data.legacyCoinsMigrated ?? 0),
    };
    const migration = computeCoinsToRaMigration(migrationInput);
    const idempRef = db.collection("idempotencyKeys").doc(migration.idempotencyKey);
    const idempSnap = await tx.get(idempRef);

    const updates: Record<string, unknown> = {
      updatedAt: FieldValue.serverTimestamp(),
    };

    if (codeMigrated) {
      updates.playerCode = finalCode;
      updates.legacyPlayerCode = legacyCode;
      tx.set(db.collection("playerCodes").doc(finalCode), {
        uid,
        playerCode: finalCode,
        legacyPlayerCode: legacyCode,
        displayName: data.displayName || requestedName,
        migratedAt: FieldValue.serverTimestamp(),
      });
    } else {
      const codeDocRef = db.collection("playerCodes").doc(finalCode);
      const codeDocSnap = await tx.get(codeDocRef);
      if (!codeDocSnap.exists) {
        tx.set(codeDocRef, {
          uid,
          playerCode: finalCode,
          displayName: data.displayName || requestedName,
          createdAt: FieldValue.serverTimestamp(),
        });
      }
    }

    if (migration.migratedNow && !idempSnap.exists) {
      updates.raBalance = migration.raBalance;
      updates.rsBalance = migration.rsBalance;
      updates.coins = migration.coinsMirror;
      updates.economySchemaVersion = migration.economySchemaVersion;
      updates.legacyCoinsMigrated = migration.legacyCoinsMigrated;
      tx.set(idempRef, {
        uid,
        action: "ECONOMY_MIGRATION_V2",
        createdAt: FieldValue.serverTimestamp(),
      });
      writeLedgerTx(tx, uid, migration.idempotencyKey, {
        type: "COINS_TO_RA_MIGRATION",
        currency: "RA",
        amount: migration.ledgerDeltaRa,
        balanceAfterRa: migration.raBalance,
        balanceAfterRs: migration.rsBalance,
        reason: "100% legacy Coins migration to RA balance",
        metadata: { legacyCoins: migration.legacyCoinsMigrated },
      });
    }

    if (!data.passState) {
      updates.passState = {
        seasonId: SEASON_01_ID,
        xp: 0,
        premiumOwned: false,
        claimedFreeTiers: [],
        claimedPremiumTiers: [],
      };
    }
    if (!data.albumState) {
      updates.albumState = {
        seasonId: SEASON_01_ID,
        ownedCounts: {},
        claimedSetIds: [],
        grandRewardClaimed: false,
        dailyTradesCount: 0,
        dailyTradesEpochDay: 0,
      };
    }

    tx.update(userRef, updates);
    tx.set(
      playerRef,
      {
        userId: uid,
        playerCode: finalCode,
        displayName: data.displayName || requestedName,
        equippedAvatarId: data.equippedAvatarId || "avatar_prince",
        equippedFrameId: data.equippedFrameId || "",
        xp: clampNonNegativeInt(data.xp ?? 0),
        totalStars: clampNonNegativeInt(data.totalStars ?? 0, 6000),
        bestScore: clampNonNegativeInt(data.bestScore ?? 0),
        highestUnlockedLevel: Math.max(1, clampNonNegativeInt(data.highestUnlockedLevel ?? 1, 2000)),
        nightmaresCleared: clampNonNegativeInt(data.nightmaresCleared ?? 0, 100),
        accountStatus: data.accountStatus || "ACTIVE",
        publicVisible: data.publicVisible !== false,
        updatedAt: FieldValue.serverTimestamp(),
      },
      { merge: true }
    );

    return {
      playerCode: finalCode,
      legacyPlayerCode: legacyCode,
      raBalance: migration.raBalance,
      rsBalance: migration.rsBalance,
      migratedNow: migration.migratedNow && !idempSnap.exists,
    };
  });
}

const NAME_CHANGE_COST_RA_DEFAULT = 3000;

async function handleUpdateDisplayName(uid: string, token: DecodedIdToken, payload: Record<string, unknown>) {
  // أحرف التحكم والمسافات المتكررة تُنظَّف قبل التحقق.
  const newName = typeof payload.displayName === "string"
    ? payload.displayName.replace(/[\u0000-\u001f\u007f]/g, "").replace(/\s+/g, " ").trim().slice(0, 40)
    : "";
  if (newName.length < 2) {
    throw new Error("INVALID_DISPLAY_NAME");
  }
  const payWith = payload.payWith === "RA" ? "RA" : "CARD";
  const admin = isVerifiedAdmin(token);

  return db.runTransaction(async (tx) => {
    const userRef = db.collection("users").doc(uid);
    const cfgRef = db.collection("config").doc("gameSettings");
    const [snap, cfgSnap] = await Promise.all([tx.get(userRef), tx.get(cfgRef)]);
    if (!snap.exists) throw new Error("USER_NOT_FOUND");
    const data = snap.data()!;
    if (data.accountStatus === "SUSPENDED") throw new Error("ACCOUNT_SUSPENDED");

    const curName = typeof data.displayName === "string" ? data.displayName : "";
    const nameLocked = data.nameLocked === true;
    let cards = clampNonNegativeInt(data.nameChangeCards ?? 0, 999);
    const costRaRaw = cfgSnap.exists ? cfgSnap.data()?.nameChangeCostRa : undefined;
    const costRa = typeof costRaRaw === "number" && costRaRaw >= 1 && costRaRaw <= 1_000_000
      ? Math.trunc(costRaRaw) : NAME_CHANGE_COST_RA_DEFAULT;
    const ra0 = clampNonNegativeInt(data.raBalance ?? data.coins ?? 0);
    const rs0 = clampNonNegativeInt(data.rsBalance ?? 0);
    let ra1 = ra0;

    if (newName === curName) {
      return { displayName: newName, nameChangeCards: cards, nameLocked, raBalance: ra0, costRa, changed: false };
    }

    let ledgerType: "FREE" | "CARD" | "RA" | "ADMIN" = "FREE";
    if (nameLocked && !admin) {
      if (payWith === "RA") {
        if (ra0 < costRa) throw new Error("INSUFFICIENT_RA");
        ra1 = ra0 - costRa;
        ledgerType = "RA";
      } else {
        if (cards <= 0) throw new Error("NAME_LOCKED_NO_CARD");
        cards -= 1;
        ledgerType = "CARD";
      }
    } else if (nameLocked) {
      ledgerType = "ADMIN";
    }

    const upd: Record<string, unknown> = {
      displayName: newName,
      nameLocked: true,
      nameChangeCards: cards,
      updatedAt: FieldValue.serverTimestamp(),
    };
    if (ra1 !== ra0) {
      upd.raBalance = ra1;
      upd.coins = ra1;
    }
    tx.update(userRef, upd);
    tx.set(db.collection("players").doc(uid), { displayName: newName, updatedAt: FieldValue.serverTimestamp() }, { merge: true });
    if (isSevenDigitNumericCode(data.playerCode)) {
      tx.set(
        db.collection("playerCodes").doc(data.playerCode),
        { displayName: newName, updatedAt: FieldValue.serverTimestamp() },
        { merge: true }
      );
    }
    if (ledgerType === "CARD" || ledgerType === "RA") {
      writeLedgerTx(tx, uid, makeTxId("rename", uid), {
        type: "NAME_CHANGE",
        currency: ledgerType === "RA" ? "RA" : "ITEM",
        amount: ledgerType === "RA" ? -costRa : -1,
        balanceAfterRa: ra1,
        balanceAfterRs: rs0,
        reason: `Renamed profile to ${newName} (${ledgerType})`,
      });
    }
    return { displayName: newName, nameChangeCards: cards, nameLocked: true, raBalance: ra1, costRa, changed: true };
  });
}

const VICTORY_MAX_PIECES = 600;
const VICTORY_MAX_SPECIALS = 80;
const VICTORY_MAX_OBSTACLES = 200;
const VICTORY_MIN_INTERVAL_MS = 8_000;
const VICTORY_MAX_PER_HOUR = 80;

async function handleRecordLevelVictory(uid: string, payload: Record<string, unknown>) {
  const levelNumber = assertPositiveInt(payload.levelNumber, "levelNumber", 2000);
  const stars = assertPositiveInt(payload.stars, "stars", 3);
  const score = clampNonNegativeInt(payload.score ?? 0, 5_000_000);
  // قيم مستوى واحد فقط (وليست مجاميع العمر): سقوف معقولة لمستوى واحد.
  const piecesMatched = clampNonNegativeInt(payload.piecesMatched ?? 0, VICTORY_MAX_PIECES);
  const specialsForged = clampNonNegativeInt(payload.specialsForged ?? 0, VICTORY_MAX_SPECIALS);
  const obstaclesBroken = clampNonNegativeInt(payload.obstaclesBroken ?? 0, VICTORY_MAX_OBSTACLES);
  const relicBonusPct = clampNonNegativeInt(payload.coinBonusPercent ?? 0, 60);
  const nightmareScenario = typeof payload.nightmareScenario === "string" ? payload.nightmareScenario : null;
  const idempotencyKey = typeof payload.idempotencyKey === "string" ? payload.idempotencyKey.trim() : "";
  if (!idempotencyKey) throw new Error("MISSING_IDEMPOTENCY_KEY");

  const fullIdempKey = `${uid}_win_${idempotencyKey}`;

  return db.runTransaction(async (tx) => {
    const idempRef = db.collection("idempotencyKeys").doc(fullIdempKey);
    const idempSnap = await tx.get(idempRef);
    if (idempSnap.exists) {
      return idempSnap.data()?.result ?? { alreadyProcessed: true };
    }

    const userRef = db.collection("users").doc(uid);
    const cfgRef = db.collection("config").doc("gameSettings");
    const [userSnap, cfgSnap] = await Promise.all([tx.get(userRef), tx.get(cfgRef)]);
    if (!userSnap.exists) throw new Error("USER_NOT_FOUND");
    const u = userSnap.data()!;
    if (u.accountStatus === "SUSPENDED") throw new Error("ACCOUNT_SUSPENDED");

    // لا يمكن الفوز إلا بمرحلة مفتوحة فعلاً (يمنع القفز إلى المرحلة ٢٠٠٠).
    const unlockedNow = clampNonNegativeInt(u.highestUnlockedLevel ?? 1, 2000) || 1;
    if (levelNumber > unlockedNow) throw new Error("LEVEL_NOT_UNLOCKED");

    // حد سرعة: لا فوزان خلال ثوانٍ، وسقف ساعي (يمنع حلقات الاستدعاء الآلية).
    const nowMs = Date.now();
    const lastWinMs = clampNonNegativeInt(u.lastVictoryAtMs ?? 0, Number.MAX_SAFE_INTEGER);
    if (nowMs - lastWinMs < VICTORY_MIN_INTERVAL_MS) throw new Error("VICTORY_TOO_FAST");
    const win = (u.victoryWindow as Record<string, unknown>) || {};
    let winStart = clampNonNegativeInt(win.startMs ?? 0, Number.MAX_SAFE_INTEGER);
    let winCount = clampNonNegativeInt(win.count ?? 0, 100_000);
    if (nowMs - winStart >= 3_600_000) {
      winStart = nowMs;
      winCount = 0;
    }
    if (winCount >= VICTORY_MAX_PER_HOUR) throw new Error("VICTORY_RATE_LIMIT");

    const globalMult = cfgSnap.exists
      ? Math.max(1, Math.min(5, clampNonNegativeInt(cfgSnap.data()?.globalCoinMultiplier ?? 1, 5)))
      : 1;

    const baseLevelReward = 45 + Math.min(levelNumber, 300) * 2;
    const raEarned = Math.min(
      50_000,
      Math.floor((baseLevelReward + stars * 20) * (1 + relicBonusPct / 100) * globalMult)
    );
    const xpEarned = 40 + stars * 15 + (nightmareScenario ? 35 : 0);
    const passXpEarned = PASS_XP_WIN;

    const curRa = clampNonNegativeInt(u.raBalance ?? u.coins ?? 0);
    const curRs = clampNonNegativeInt(u.rsBalance ?? 0);
    const nextRa = Math.min(MAX_SAFE_BALANCE, curRa + raEarned);
    const nextXp = Math.min(MAX_SAFE_BALANCE, clampNonNegativeInt(u.xp ?? 0) + xpEarned);

    const levelStars = asStringMap(u.levelStars);
    const isFirstLv10 = levelNumber === 10 && !levelStars["10"];
    const prevStars = levelStars[String(levelNumber)] ?? 0;
    levelStars[String(levelNumber)] = Math.max(prevStars, stars);
    const totalStars = Math.min(6000, Object.values(levelStars).reduce((a, b) => a + b, 0));

    const levelBestScores = asStringMap(u.levelBestScores);
    levelBestScores[String(levelNumber)] = Math.max(levelBestScores[String(levelNumber)] ?? 0, score);
    const bestScore = Math.min(MAX_SAFE_BALANCE, Object.values(levelBestScores).reduce((a, b) => a + b, 0));

    const nextHighest = Math.max(clampNonNegativeInt(u.highestUnlockedLevel ?? 1, 2000), Math.min(2000, levelNumber + 1));

    const clearedNightmares = asStringArray(u.clearedNightmares);
    if (nightmareScenario && !clearedNightmares.includes(nightmareScenario)) {
      clearedNightmares.push(nightmareScenario);
    }

    const powerUps = asStringMap(u.powerUps);
    let bonusPowerUp: string | null = null;
    if (stars >= 2 || levelNumber % 10 === 0) {
      const pool = ["ROYAL_HAMMER", "SIEGE_BOMB", "LIGHTNING_SWORD", "KINGS_SEAL"];
      bonusPowerUp = pool[levelNumber % pool.length];
      const qty = levelNumber % 25 === 0 ? 2 : 1;
      powerUps[bonusPowerUp] = Math.min(9999, (powerUps[bonusPowerUp] ?? 0) + qty);
    }

    const nameCards = clampNonNegativeInt(u.nameChangeCards ?? 0, 999) + (isFirstLv10 ? 1 : 0);
    const unlockedAvatars = computeUnlockedAvatarsServer({
      highestUnlockedLevel: nextHighest,
      totalStars,
      nightmaresCleared: clearedNightmares.length,
    });

    const passState = (u.passState as Record<string, unknown>) || {
      seasonId: SEASON_01_ID,
      xp: 0,
      premiumOwned: false,
      claimedFreeTiers: [],
      claimedPremiumTiers: [],
    };
    const nextPassXp = clampNonNegativeInt(passState.xp ?? 0, 50_000) + passXpEarned;

    tx.update(userRef, {
      highestUnlockedLevel: nextHighest,
      levelStars,
      levelBestScores,
      totalStars,
      bestScore,
      nightmaresCleared: clearedNightmares.length,
      clearedNightmares,
      raBalance: nextRa,
      coins: nextRa,
      xp: nextXp,
      powerUps,
      nameChangeCards: nameCards,
      unlockedAvatars,
      totalPiecesMatched: clampNonNegativeInt(u.totalPiecesMatched ?? 0) + piecesMatched,
      totalSpecialsForged: clampNonNegativeInt(u.totalSpecialsForged ?? 0) + specialsForged,
      totalObstaclesBroken: clampNonNegativeInt(u.totalObstaclesBroken ?? 0) + obstaclesBroken,
      totalLevelsWon: clampNonNegativeInt(u.totalLevelsWon ?? 0) + 1,
      "passState.xp": nextPassXp,
      lastVictoryAtMs: nowMs,
      victoryWindow: { startMs: winStart, count: winCount + 1 },
      updatedAt: FieldValue.serverTimestamp(),
    });

    tx.set(
      db.collection("players").doc(uid),
      {
        totalStars,
        bestScore,
        highestUnlockedLevel: nextHighest,
        nightmaresCleared: clearedNightmares.length,
        xp: nextXp,
        updatedAt: FieldValue.serverTimestamp(),
      },
      { merge: true }
    );

    writeLedgerTx(tx, uid, makeTxId("win", uid, idempotencyKey), {
      type: "LEVEL_VICTORY",
      currency: "RA",
      amount: raEarned,
      balanceAfterRa: nextRa,
      balanceAfterRs: curRs,
      reason: `Cleared Level #${levelNumber} (${stars}★)`,
      metadata: { levelNumber, stars, xpEarned, passXpEarned, bonusPowerUp },
    });

    const result = {
      raEarned,
      raBalance: nextRa,
      rsBalance: curRs,
      xp: nextXp,
      passXp: nextPassXp,
      highestUnlockedLevel: nextHighest,
      totalStars,
      bonusPowerUp,
      firstLevel10Card: isFirstLv10,
    };
    tx.set(idempRef, { uid, action: "LEVEL_VICTORY", result, createdAt: FieldValue.serverTimestamp() });
    return result;
  });
}

async function handleClaimReward(uid: string, payload: Record<string, unknown>) {
  const rewardType = typeof payload.rewardType === "string" ? payload.rewardType : "";
  const targetId = typeof payload.targetId === "string" ? payload.targetId.trim() : "";
  const idempotencyKey = typeof payload.idempotencyKey === "string" ? payload.idempotencyKey.trim() : "";
  if (!rewardType || !idempotencyKey) throw new Error("INVALID_CLAIM_ARGS");

  const fullIdempKey = `${uid}_claim_${idempotencyKey}`;

  return db.runTransaction(async (tx) => {
    const idempRef = db.collection("idempotencyKeys").doc(fullIdempKey);
    const idempSnap = await tx.get(idempRef);
    if (idempSnap.exists) return idempSnap.data()?.result ?? { alreadyProcessed: true };

    const userRef = db.collection("users").doc(uid);
    const userSnap = await tx.get(userRef);
    if (!userSnap.exists) throw new Error("USER_NOT_FOUND");
    const u = userSnap.data()!;
    if (u.accountStatus === "SUSPENDED") throw new Error("ACCOUNT_SUSPENDED");

    let raDelta = 0;
    let rsDelta = 0;
    let xpDelta = 0;
    let nameCardDelta = 0;
    const powerUps = asStringMap(u.powerUps);
    const updates: Record<string, unknown> = { updatedAt: FieldValue.serverTimestamp() };
    let pulledCards: Array<{ cardId: string; rarity: CardRarity; isNew: boolean; shardsAwarded: number }> = [];
    let shardsGain = 0;

    const grantPack = (packType: PackType | null | undefined) => {
      if (!packType) return;
      const albumState = (u.albumState as Record<string, unknown>) || {
        seasonId: SEASON_01_ID,
        ownedCounts: {},
        claimedSetIds: [],
        grandRewardClaimed: false,
      };
      const owned = asStringMap(albumState.ownedCounts);
      const packRes = simulateOpenAlbumPack(packType, owned, ALL_72_CARDS);
      pulledCards = pulledCards.concat(packRes.pulledCards);
      shardsGain += packRes.totalShardsAwarded;
      updates["albumState.ownedCounts"] = packRes.updatedOwnedCounts;
    };

    if (rewardType === "DAILY") {
      const today = todayEpochDay();
      const last = clampNonNegativeInt(u.lastDailyClaimEpochDay ?? 0);
      if (today <= last) throw new Error("DAILY_ALREADY_CLAIMED");
      const streak = Math.max(1, Math.min(7, clampNonNegativeInt(u.dailyStreakDay ?? 1, 7)));
      const spec = DAILY_REWARDS[streak - 1];
      raDelta = spec.ra;
      xpDelta = 25;
      if (spec.powerUp) powerUps[spec.powerUp] = (powerUps[spec.powerUp] ?? 0) + 1;
      updates.dailyStreakDay = streak >= 7 ? 1 : streak + 1;
      updates.lastDailyClaimEpochDay = today;
    } else if (rewardType === "QUEST") {
      const q = QUEST_SPECS[targetId];
      if (!q) throw new Error("QUEST_NOT_FOUND");
      const claimed = asStringArray(u.claimedQuestIds);
      if (claimed.includes(q.id)) throw new Error("ALREADY_CLAIMED");
      const val =
        q.metric === "PIECES"
          ? clampNonNegativeInt(u.totalPiecesMatched ?? 0)
          : q.metric === "SPECIALS"
          ? clampNonNegativeInt(u.totalSpecialsForged ?? 0)
          : q.metric === "OBSTACLES"
          ? clampNonNegativeInt(u.totalObstaclesBroken ?? 0)
          : clampNonNegativeInt(u.totalLevelsWon ?? 0);
      if (val < q.target) throw new Error("QUEST_NOT_COMPLETED");
      raDelta = q.rewardRa;
      xpDelta = 35;
      if (q.powerUp) powerUps[q.powerUp] = (powerUps[q.powerUp] ?? 0) + 1;
      updates.claimedQuestIds = [...claimed, q.id];
    } else if (rewardType === "ACHIEVEMENT") {
      const a = ACHIEVEMENT_SPECS[targetId];
      if (!a) throw new Error("ACHIEVEMENT_NOT_FOUND");
      const claimed = asStringArray(u.claimedAchievementIds);
      if (claimed.includes(a.id)) throw new Error("ALREADY_CLAIMED");
      const val =
        a.metric === "STARS"
          ? clampNonNegativeInt(u.totalStars ?? 0)
          : a.metric === "LEVEL"
          ? clampNonNegativeInt(u.highestUnlockedLevel ?? 1)
          : clampNonNegativeInt(u.nightmaresCleared ?? 0);
      if (val < a.target) throw new Error("ACHIEVEMENT_NOT_UNLOCKED");
      raDelta = a.rewardRa;
      rsDelta = a.rewardRs;
      xpDelta = 50;
      updates.claimedAchievementIds = [...claimed, a.id];
    } else if (rewardType === "GIFT_CODE") {
      const code = targetId.toUpperCase().replace(/\s+/g, "");
      const redeemed = asStringArray(u.redeemedGiftCodes);
      if (redeemed.includes(code)) throw new Error("CODE_ALREADY_REDEEMED");
      const codeRef = db.collection("giftCodes").doc(code);
      const codeSnap = await tx.get(codeRef);
      if (!codeSnap.exists) throw new Error("CODE_NOT_FOUND");
      const c = codeSnap.data()!;
      const usedCount = clampNonNegativeInt(c.usedCount ?? 0);
      const maxUses = clampNonNegativeInt(c.maxUses ?? 1);
      const expiresAtMs = clampNonNegativeInt(c.expiresAtMs ?? 0, Number.MAX_SAFE_INTEGER);
      if (!c.active || usedCount >= maxUses || (expiresAtMs > 0 && Date.now() > expiresAtMs)) {
        throw new Error("CODE_EXPIRED_OR_EXHAUSTED");
      }
      raDelta = clampNonNegativeInt(c.rewardCoins ?? c.rewardRa ?? 0, 500_000);
      rsDelta = clampNonNegativeInt(c.rewardRs ?? 0, 50_000);
      nameCardDelta = clampNonNegativeInt(c.rewardNameChangeCards ?? 0, 20);
      const codePowers = asStringMap(c.rewardPowerUps);
      for (const [k, qty] of Object.entries(codePowers)) {
        if (qty > 0) powerUps[k] = (powerUps[k] ?? 0) + qty;
      }
      // مكافآت إضافية يحددها المطور: RS، شظايا الآثار، XP، إطار، حزمة بطاقات، XP للباص.
      shardsGain += clampNonNegativeInt(c.rewardRelicShards ?? 0, 1000);
      xpDelta += clampNonNegativeInt(c.rewardXp ?? 0, 100_000);
      const codePassXp = clampNonNegativeInt(c.rewardPassXp ?? 0, 5000);
      if (codePassXp > 0) {
        const ps = (u.passState as Record<string, unknown>) || {};
        updates["passState.xp"] = Math.min(50_000, clampNonNegativeInt(ps.xp ?? 0, 50_000) + codePassXp);
      }
      const codeFrame = typeof c.rewardFrameId === "string" ? c.rewardFrameId.trim() : "";
      if (codeFrame) {
        if (!FRAME_REQUIRED_SHARDS[codeFrame]) throw new Error("FRAME_NOT_FOUND");
        const uf = asStringArray(u.unlockedFrames);
        if (!uf.includes(codeFrame)) updates.unlockedFrames = [...uf, codeFrame];
      }
      const codePack = typeof c.rewardPackType === "string" ? c.rewardPackType : "";
      if (codePack === "BRONZE" || codePack === "SILVER" || codePack === "ROYAL" || codePack === "LEGENDS") {
        grantPack(codePack as PackType);
      }
      tx.update(codeRef, { usedCount: usedCount + 1, updatedAt: FieldValue.serverTimestamp() });
      updates.redeemedGiftCodes = [...redeemed, code].slice(-200);
    } else if (rewardType === "MAIL_GIFT") {
      const mailSnap = await tx.get(db.collection("publicMail").doc(targetId));
      if (!mailSnap.exists) throw new Error("MAIL_NOT_FOUND");
      const m = mailSnap.data()!;
      const claimedMail = asStringArray(u.claimedPublicMailIds);
      if (claimedMail.includes(targetId)) throw new Error("MAIL_ALREADY_CLAIMED");
      raDelta = clampNonNegativeInt(m.rewardCoins ?? 0, 100_000);
      rsDelta = clampNonNegativeInt(m.rewardRs ?? 0, 10_000);
      nameCardDelta = clampNonNegativeInt(m.rewardNameChangeCards ?? 0, 10);
      const pu = typeof m.rewardPowerUp === "string" ? m.rewardPowerUp : "NONE";
      const qty = clampNonNegativeInt(m.rewardPowerUpCount ?? 0, 20);
      if (pu !== "NONE" && qty > 0) powerUps[pu] = (powerUps[pu] ?? 0) + qty;
      const readMail = asStringArray(u.readPublicMailIds);
      updates.readPublicMailIds = Array.from(new Set([...readMail, targetId])).slice(-200);
      updates.claimedPublicMailIds = [...claimedMail, targetId].slice(-200);
    } else if (rewardType === "EVENT") {
      const evtSnap = await tx.get(db.collection("events").doc(targetId));
      if (!evtSnap.exists) throw new Error("EVENT_NOT_FOUND");
      const ev = evtSnap.data()!;
      const claimedEv = asStringArray(u.claimedEventIds);
      if (claimedEv.includes(targetId)) throw new Error("ALREADY_CLAIMED");
      raDelta = clampNonNegativeInt(ev.rewardRa ?? ev.rewardCoins ?? 0, 100_000);
      rsDelta = clampNonNegativeInt(ev.rewardRs ?? 0, 10_000);
      xpDelta = 55;
      const pu = typeof ev.rewardPowerUp === "string" ? ev.rewardPowerUp : "NONE";
      if (pu !== "NONE") powerUps[pu] = (powerUps[pu] ?? 0) + 1;
      updates.claimedEventIds = [...claimedEv, targetId].slice(-200);
    } else if (rewardType === "PASS_TIER" || rewardType === "PASS_TIER_PREMIUM") {
      const tierNum = assertPositiveInt(Number(targetId), "tier", PASS_TOTAL_TIERS);
      const spec = PASS_50_TIERS[tierNum - 1];
      const passState = (u.passState as Record<string, unknown>) || {};
      const passXp = clampNonNegativeInt(passState.xp ?? 0, 50_000);
      const reqXp = tierNum * PASS_XP_PER_TIER;
      if (passXp < reqXp) throw new Error("PASS_TIER_LOCKED");

      if (rewardType === "PASS_TIER") {
        const freeClaimed = asIntArray(passState.claimedFreeTiers);
        if (freeClaimed.includes(tierNum)) throw new Error("ALREADY_CLAIMED");
        raDelta = spec.freeRa;
        if (spec.freePowerUp !== "NONE") {
          powerUps[spec.freePowerUp] = (powerUps[spec.freePowerUp] ?? 0) + 1;
        }
        grantPack(spec.freePack);
        updates["passState.claimedFreeTiers"] = [...freeClaimed, tierNum];
      } else {
        if (passState.premiumOwned !== true) throw new Error("PASS_PREMIUM_NOT_OWNED");
        const premClaimed = asIntArray(passState.claimedPremiumTiers);
        if (premClaimed.includes(tierNum)) throw new Error("ALREADY_CLAIMED");
        raDelta = spec.premiumRa;
        rsDelta = spec.premiumRs;
        powerUps[spec.premiumPowerUp] = (powerUps[spec.premiumPowerUp] ?? 0) + 1;
        grantPack(spec.premiumPack);
        if (spec.premiumFrameId) {
          const unlockedFrames = asStringArray(u.unlockedFrames);
          if (!unlockedFrames.includes(spec.premiumFrameId)) {
            updates.unlockedFrames = [...unlockedFrames, spec.premiumFrameId];
          }
        }
        updates["passState.claimedPremiumTiers"] = [...premClaimed, tierNum];
      }
    } else if (rewardType === "ALBUM_SET") {
      if (!(ALBUM_SET_IDS as readonly string[]).includes(targetId)) {
        throw new Error("INVALID_SET_ID");
      }
      const albumState = (u.albumState as Record<string, unknown>) || {};
      const owned = asStringMap(albumState.ownedCounts);
      const claimedSets = asStringArray(albumState.claimedSetIds);
      if (claimedSets.includes(targetId)) throw new Error("ALREADY_CLAIMED");
      const setCards = ALL_72_CARDS.filter((c) => c.setId === targetId);
      if (!setCards.every((c) => (owned[c.cardId] ?? 0) >= 1)) {
        throw new Error("SET_INCOMPLETE");
      }
      raDelta = 450;
      rsDelta = 20;
      powerUps.SIEGE_BOMB = (powerUps.SIEGE_BOMB ?? 0) + 2;
      updates["albumState.claimedSetIds"] = [...claimedSets, targetId];
    } else if (rewardType === "ALBUM_GRAND") {
      const albumState = (u.albumState as Record<string, unknown>) || {};
      if (albumState.grandRewardClaimed === true) throw new Error("ALREADY_CLAIMED");
      const owned = asStringMap(albumState.ownedCounts);
      if (!ALL_72_CARDS.every((c) => (owned[c.cardId] ?? 0) >= 1)) {
        throw new Error("ALBUM_INCOMPLETE");
      }
      raDelta = 5000;
      rsDelta = 250;
      const unlockedFrames = asStringArray(u.unlockedFrames);
      if (!unlockedFrames.includes("GOLDEN_AMETHYST")) {
        updates.unlockedFrames = [...unlockedFrames, "GOLDEN_AMETHYST"];
      }
      updates["albumState.grandRewardClaimed"] = true;
    } else if (rewardType === "MILESTONE") {
      const lvl = assertPositiveInt(Number(targetId), "level", 2000);
      const spec = MILESTONE_SPECS[lvl];
      if (!spec) throw new Error("MILESTONE_NOT_FOUND");
      const claimedMs = asIntArray(u.claimedMilestoneLevels);
      if (claimedMs.includes(lvl)) throw new Error("ALREADY_CLAIMED");
      const levelStars = asStringMap(u.levelStars);
      const highestLvl = clampNonNegativeInt(u.highestUnlockedLevel ?? 1, 2000);
      if ((levelStars[String(lvl)] ?? 0) <= 0 && highestLvl <= lvl) {
        throw new Error("MILESTONE_LOCKED");
      }
      raDelta = spec.ra;
      xpDelta = 60;
      for (const [pu, qty] of Object.entries(spec.powerUps)) {
        powerUps[pu] = (powerUps[pu] ?? 0) + qty;
      }
      updates.claimedMilestoneLevels = [...claimedMs, lvl].sort((a, b) => a - b);
    } else if (rewardType === "FRAME_UNLOCK") {
      const reqShards = FRAME_REQUIRED_SHARDS[targetId];
      if (!reqShards) throw new Error("FRAME_NOT_FOUND");
      const unlockedFrames = asStringArray(u.unlockedFrames);
      if (unlockedFrames.includes(targetId)) throw new Error("ALREADY_UNLOCKED");
      const frameShards = asStringMap(u.frameShards);
      if ((frameShards[targetId] ?? 0) < reqShards) throw new Error("INSUFFICIENT_FRAME_SHARDS");
      xpDelta = 120;
      updates.unlockedFrames = [...unlockedFrames, targetId];
    } else if (rewardType === "FRAME_SHARD") {
      // المصدر يُحدَّد من جدول الخادم فقط: معرّف المطالبة وعدد الشظايا والإطار والشرط كلها من الخادم، لا من العميل.
      const now = new Date();
      const resolvedId = targetId;
      const src = SHARD_SOURCES.find(
        (x) => x.claimId.replace("{WEEK}", isoWeekKey(now)).replace("{MONTH}", monthKeyOf(now)) === resolvedId
      );
      if (!src) throw new Error("SHARD_SOURCE_NOT_FOUND");
      const claimedFrameIds = asStringArray(u.claimedFrameRewardIds);
      if (claimedFrameIds.includes(resolvedId)) throw new Error("ALREADY_CLAIMED");
      const reqShards = FRAME_REQUIRED_SHARDS[src.frameId];
      if (!reqShards) throw new Error("FRAME_NOT_FOUND");
      let progress = 0;
      switch (src.kind) {
        case "STARS_MILESTONE": progress = clampNonNegativeInt(u.totalStars ?? 0); break;
        case "LEVEL_MILESTONE": progress = clampNonNegativeInt(u.highestUnlockedLevel ?? 1, 2000); break;
        case "NIGHTMARE_CLEAR": progress = clampNonNegativeInt(u.nightmaresCleared ?? 0); break;
        case "QUESTS_CLAIMED": progress = asStringArray(u.claimedQuestIds).length; break;
        case "SEASON_EVENTS_CLAIMED": progress = asStringArray(u.claimedEventIds).length; break;
        case "WEEKLY_RANK_TIER":
        case "MONTHLY_RANK_TIER": {
          const rank = await serverLeaderboardRank(uid);
          progress = rank !== null && rank <= src.target ? src.target : 0;
          break;
        }
        default: throw new Error("SHARD_SOURCE_NOT_FOUND");
      }
      if (progress < src.target) throw new Error("SHARD_SOURCE_NOT_ELIGIBLE");
      const frameShards = asStringMap(u.frameShards);
      const nextFrameShards = Math.min(reqShards * 2, (frameShards[src.frameId] ?? 0) + src.shards);
      frameShards[src.frameId] = nextFrameShards;
      updates.frameShards = frameShards;
      updates.claimedFrameRewardIds = [...claimedFrameIds, resolvedId].slice(-200);
      const unlockedFrames = asStringArray(u.unlockedFrames);
      if (nextFrameShards >= reqShards && !unlockedFrames.includes(src.frameId)) {
        updates.unlockedFrames = [...unlockedFrames, src.frameId];
      }
      xpDelta = src.shards * 25;
    } else {
      throw new Error("UNSUPPORTED_REWARD_TYPE");
    }

    const curRa = clampNonNegativeInt(u.raBalance ?? u.coins ?? 0);
    const curRs = clampNonNegativeInt(u.rsBalance ?? 0);
    const nextRa = Math.min(MAX_SAFE_BALANCE, curRa + raDelta);
    const nextRs = Math.min(MAX_SAFE_BALANCE, curRs + rsDelta);
    const nextShards = Math.min(10_000_000, clampNonNegativeInt(u.relicShards ?? 0) + shardsGain);

    updates.raBalance = nextRa;
    updates.coins = nextRa;
    updates.rsBalance = nextRs;
    updates.xp = Math.min(MAX_SAFE_BALANCE, clampNonNegativeInt(u.xp ?? 0) + xpDelta);
    updates.powerUps = powerUps;
    updates.relicShards = nextShards;
    if (nameCardDelta > 0) {
      updates.nameChangeCards = Math.min(999, clampNonNegativeInt(u.nameChangeCards ?? 0, 999) + nameCardDelta);
    }

    tx.update(userRef, updates);
    writeLedgerTx(tx, uid, makeTxId("claim", uid, idempotencyKey), {
      type: `CLAIM_${rewardType}`,
      currency: rsDelta > 0 && raDelta === 0 ? "RS" : "RA",
      amount: rsDelta > 0 && raDelta === 0 ? rsDelta : raDelta,
      balanceAfterRa: nextRa,
      balanceAfterRs: nextRs,
      reason: `Claimed ${rewardType}:${targetId}`,
      metadata: { raDelta, rsDelta, shardsGain, pulledCount: pulledCards.length },
    });

    const result = {
      raBalance: nextRa,
      rsBalance: nextRs,
      relicShards: nextShards,
      pulledCards,
      raDelta,
      rsDelta,
      xp: updates.xp,
      powerUps,
      nameChangeCards: updates.nameChangeCards ?? clampNonNegativeInt(u.nameChangeCards ?? 0, 999),
      nameCardDelta,
    };
    tx.set(idempRef, { uid, action: `CLAIM_${rewardType}`, result, createdAt: FieldValue.serverTimestamp() });
    return result;
  });
}

const DEFEAT_MIN_INTERVAL_MS = 20_000;
const DEFEAT_MAX_PER_HOUR = 60;

/** خسارة مرحلة = +100 XP للباص (الانسحاب = 0 ولا يُرسل شيئاً). محدود بسرعة وعدد في الساعة لمنع التزوير. */
async function handleRecordLevelDefeat(uid: string, payload: Record<string, unknown>) {
  const levelNumber = assertPositiveInt(payload.levelNumber, "levelNumber", 2000);
  return db.runTransaction(async (tx) => {
    const userRef = db.collection("users").doc(uid);
    const snap = await tx.get(userRef);
    if (!snap.exists) throw new Error("USER_NOT_FOUND");
    const u = snap.data()!;
    if (u.accountStatus === "SUSPENDED") throw new Error("ACCOUNT_SUSPENDED");
    const unlocked = clampNonNegativeInt(u.highestUnlockedLevel ?? 1, 2000) || 1;
    if (levelNumber > unlocked) throw new Error("LEVEL_NOT_UNLOCKED");

    const nowMs = Date.now();
    const lastMs = clampNonNegativeInt(u.lastDefeatAtMs ?? 0, Number.MAX_SAFE_INTEGER);
    if (nowMs - lastMs < DEFEAT_MIN_INTERVAL_MS) throw new Error("DEFEAT_TOO_FAST");
    const win = (u.defeatWindow as Record<string, unknown>) || {};
    let winStart = clampNonNegativeInt(win.startMs ?? 0, Number.MAX_SAFE_INTEGER);
    let winCount = clampNonNegativeInt(win.count ?? 0, 100_000);
    if (nowMs - winStart >= 3_600_000) {
      winStart = nowMs;
      winCount = 0;
    }
    if (winCount >= DEFEAT_MAX_PER_HOUR) throw new Error("DEFEAT_RATE_LIMIT");

    const passState = (u.passState as Record<string, unknown>) || {};
    const nextPassXp = Math.min(50_000, clampNonNegativeInt(passState.xp ?? 0, 50_000) + PASS_XP_LOSS);
    tx.update(userRef, {
      "passState.xp": nextPassXp,
      lastDefeatAtMs: nowMs,
      defeatWindow: { startMs: winStart, count: winCount + 1 },
      updatedAt: FieldValue.serverTimestamp(),
    });
    return { passXp: nextPassXp, passXpEarned: PASS_XP_LOSS };
  });
}

/** يدفع اللاعب PASS_PREMIUM_PRICE_RS من رصيده ويفتح التذكرة الملكية للاعب آخر برمزه. */
async function handleGiftPassPremium(uid: string, payload: Record<string, unknown>) {
  const targetCode = typeof payload.targetPlayerCode === "string" ? payload.targetPlayerCode.trim() : "";
  const idempotencyKey = typeof payload.idempotencyKey === "string" ? payload.idempotencyKey.trim() : "";
  if (!isSevenDigitNumericCode(targetCode) || !idempotencyKey) throw new Error("INVALID_GIFT_ARGS");

  return db.runTransaction(async (tx) => {
    const idempRef = db.collection("idempotencyKeys").doc(`${uid}_giftpass_${idempotencyKey}`);
    const idempSnap = await tx.get(idempRef);
    if (idempSnap.exists) return idempSnap.data()?.result ?? { alreadyProcessed: true };

    const codeSnap = await tx.get(db.collection("playerCodes").doc(targetCode));
    const targetUid = codeSnap.exists ? String(codeSnap.data()?.uid ?? "") : "";
    if (!targetUid) throw new Error("TARGET_NOT_FOUND");
    if (targetUid === uid) throw new Error("CANNOT_GIFT_SELF");

    const payerRef = db.collection("users").doc(uid);
    const targetRef = db.collection("users").doc(targetUid);
    const [payerSnap, targetSnap] = await Promise.all([tx.get(payerRef), tx.get(targetRef)]);
    if (!payerSnap.exists || !targetSnap.exists) throw new Error("TARGET_NOT_FOUND");
    const payer = payerSnap.data()!;
    const target = targetSnap.data()!;
    if (payer.accountStatus === "SUSPENDED") throw new Error("ACCOUNT_SUSPENDED");
    if (target.accountStatus === "SUSPENDED") throw new Error("TARGET_NOT_FOUND");
    const tPass = (target.passState as Record<string, unknown>) || {};
    if (tPass.premiumOwned === true) throw new Error("TARGET_ALREADY_OWNS_PASS");

    const rs0 = clampNonNegativeInt(payer.rsBalance ?? 0);
    if (rs0 < PASS_PREMIUM_PRICE_RS) throw new Error("INSUFFICIENT_RS");
    const rs1 = rs0 - PASS_PREMIUM_PRICE_RS;
    const ra = clampNonNegativeInt(payer.raBalance ?? payer.coins ?? 0);

    tx.update(payerRef, { rsBalance: rs1, updatedAt: FieldValue.serverTimestamp() });
    tx.update(targetRef, { "passState.premiumOwned": true, updatedAt: FieldValue.serverTimestamp() });
    writeLedgerTx(tx, uid, makeTxId("giftpass", uid, idempotencyKey), {
      type: "GIFT_PASS_SENT",
      currency: "RS",
      amount: -PASS_PREMIUM_PRICE_RS,
      balanceAfterRa: ra,
      balanceAfterRs: rs1,
      reason: `Gifted Royal Pass to ${targetCode}`,
      metadata: { targetUid },
    });
    writeLedgerTx(tx, targetUid, makeTxId("giftpass_in", targetUid, `${uid}_${idempotencyKey}`), {
      type: "GIFT_PASS_RECEIVED",
      currency: "ITEM",
      amount: 1,
      balanceAfterRa: clampNonNegativeInt(target.raBalance ?? target.coins ?? 0),
      balanceAfterRs: clampNonNegativeInt(target.rsBalance ?? 0),
      reason: "Received Royal Pass gift",
      metadata: { fromUid: uid },
    });
    const result = { rsBalance: rs1, giftedTo: targetCode };
    tx.set(idempRef, { uid, action: "GIFT_PASS", result, createdAt: FieldValue.serverTimestamp() });
    return result;
  });
}

async function handlePurchaseStoreOffer(uid: string, payload: Record<string, unknown>) {
  const offerId = typeof payload.offerId === "string" ? payload.offerId.trim() : "";
  const idempotencyKey = typeof payload.idempotencyKey === "string" ? payload.idempotencyKey.trim() : "";
  if (!offerId || !idempotencyKey) throw new Error("INVALID_PURCHASE_ARGS");

  const fullIdempKey = `${uid}_buy_${idempotencyKey}`;

  return db.runTransaction(async (tx) => {
    const idempRef = db.collection("idempotencyKeys").doc(fullIdempKey);
    const idempSnap = await tx.get(idempRef);
    if (idempSnap.exists) return idempSnap.data()?.result ?? { alreadyProcessed: true };

    const userRef = db.collection("users").doc(uid);
    const catalogRef = db.collection("storeCatalog").doc(offerId);
    const [userSnap, catalogSnap] = await Promise.all([tx.get(userRef), tx.get(catalogRef)]);
    if (!userSnap.exists) throw new Error("USER_NOT_FOUND");
    const u = userSnap.data()!;
    if (u.accountStatus === "SUSPENDED") throw new Error("ACCOUNT_SUSPENDED");

    const offer: BuiltInStoreOffer | undefined = catalogSnap.exists
      ? {
          offerId,
          currency: catalogSnap.data()?.currency === "RS" ? "RS" : "RA",
          price: clampNonNegativeInt(catalogSnap.data()?.price ?? 0),
          powerUp: catalogSnap.data()?.powerUp,
          quantity: clampNonNegativeInt(catalogSnap.data()?.quantity ?? 1, 50),
          isBundle: catalogSnap.data()?.isBundle === true,
          packType: catalogSnap.data()?.packType,
          grantsPassPremium: catalogSnap.data()?.grantsPassPremium === true,
          grantsRa: clampNonNegativeInt(catalogSnap.data()?.grantsRa ?? 0),
        }
      : BUILT_IN_STORE_OFFERS[offerId];

    if (!offer || offer.price <= 0) throw new Error("OFFER_NOT_FOUND");

    let curRa = clampNonNegativeInt(u.raBalance ?? u.coins ?? 0);
    let curRs = clampNonNegativeInt(u.rsBalance ?? 0);

    if (offer.currency === "RA") {
      if (curRa < offer.price) throw new Error("INSUFFICIENT_RA");
      curRa -= offer.price;
    } else {
      if (curRs < offer.price) throw new Error("INSUFFICIENT_RS");
      curRs -= offer.price;
    }

    const powerUps = asStringMap(u.powerUps);
    const updates: Record<string, unknown> = {
      updatedAt: FieldValue.serverTimestamp(),
    };

    if (offer.isBundle && offer.quantity) {
      for (const pu of ["ROYAL_HAMMER", "SIEGE_BOMB", "LIGHTNING_SWORD", "KINGS_SEAL"]) {
        powerUps[pu] = Math.min(9999, (powerUps[pu] ?? 0) + offer.quantity);
      }
    } else if (offer.powerUp && offer.quantity) {
      powerUps[offer.powerUp] = Math.min(9999, (powerUps[offer.powerUp] ?? 0) + offer.quantity);
    }

    if (offer.grantsRa && offer.grantsRa > 0) {
      curRa = Math.min(MAX_SAFE_BALANCE, curRa + offer.grantsRa);
    }

    if (offer.grantsPassPremium) {
      const passState = (u.passState as Record<string, unknown>) || {};
      if (passState.premiumOwned === true) throw new Error("PASS_ALREADY_OWNED");
      updates["passState.premiumOwned"] = true;
    }

    let pulledCards: PackOpenPayload[] = [];
    let shardsGain = 0;
    if (offer.packType && PACK_SPECS[offer.packType]) {
      const albumState = (u.albumState as Record<string, unknown>) || {};
      const owned = asStringMap(albumState.ownedCounts);
      const packRes = simulateOpenAlbumPack(offer.packType, owned, ALL_72_CARDS);
      pulledCards = packRes.pulledCards;
      shardsGain = packRes.totalShardsAwarded;
      updates["albumState.ownedCounts"] = packRes.updatedOwnedCounts;
    }

    const nextShards = Math.min(10_000_000, clampNonNegativeInt(u.relicShards ?? 0) + shardsGain);
    updates.raBalance = curRa;
    updates.coins = curRa;
    updates.rsBalance = curRs;
    updates.powerUps = powerUps;
    updates.relicShards = nextShards;

    tx.update(userRef, updates);
    writeLedgerTx(tx, uid, makeTxId("buy", uid, idempotencyKey), {
      type: "STORE_PURCHASE",
      currency: offer.currency,
      amount: -offer.price,
      balanceAfterRa: curRa,
      balanceAfterRs: curRs,
      reason: `Purchased ${offerId}`,
      metadata: { offerId, pulledCount: pulledCards.length, shardsGain },
    });

    const result = {
      offerId,
      raBalance: curRa,
      rsBalance: curRs,
      relicShards: nextShards,
      pulledCards,
      passPremiumOwned: offer.grantsPassPremium === true ? true : undefined,
    };
    tx.set(idempRef, { uid, action: "STORE_PURCHASE", result, createdAt: FieldValue.serverTimestamp() });
    return result;
  });
}

type PackOpenPayload = { cardId: string; rarity: CardRarity; isNew: boolean; shardsAwarded: number };

async function handleUpgradeRelic(uid: string, payload: Record<string, unknown>) {
  const relicId = typeof payload.relicId === "string" ? payload.relicId.trim() : "";
  const idempotencyKey = typeof payload.idempotencyKey === "string" ? payload.idempotencyKey.trim() : "";
  const spec = RELIC_SPECS[relicId];
  if (!spec || !idempotencyKey) throw new Error("INVALID_RELIC_UPGRADE");

  return db.runTransaction(async (tx) => {
    const idempRef = db.collection("idempotencyKeys").doc(`${uid}_relic_${idempotencyKey}`);
    const idempSnap = await tx.get(idempRef);
    if (idempSnap.exists) return idempSnap.data()?.result ?? { alreadyProcessed: true };

    const userRef = db.collection("users").doc(uid);
    const userSnap = await tx.get(userRef);
    if (!userSnap.exists) throw new Error("USER_NOT_FOUND");
    const u = userSnap.data()!;
    if (clampNonNegativeInt(u.highestUnlockedLevel ?? 1, 2000) < spec.unlockAtLevel) {
      throw new Error("RELIC_LOCKED");
    }
    const relicLevels = asStringMap(u.relicLevels);
    const curLv = relicLevels[relicId] ?? 0;
    if (curLv >= 3) throw new Error("RELIC_MAX_LEVEL");

    const cost = curLv === 0 ? spec.restoreCostBase : spec.restoreCostBase * curLv;
    const curRa = clampNonNegativeInt(u.raBalance ?? u.coins ?? 0);
    if (curRa < cost) throw new Error("INSUFFICIENT_RA");

    const nextRa = curRa - cost;
    const curRs = clampNonNegativeInt(u.rsBalance ?? 0);
    relicLevels[relicId] = curLv + 1;
    const equipped = asStringArray(u.equippedRelicIds);
    const nextEquipped = curLv === 0 && equipped.length < 2 && !equipped.includes(relicId) ? [...equipped, relicId] : equipped;

    tx.update(userRef, {
      raBalance: nextRa,
      coins: nextRa,
      relicLevels,
      equippedRelicIds: nextEquipped,
      updatedAt: FieldValue.serverTimestamp(),
    });
    writeLedgerTx(tx, uid, makeTxId("relic", uid, idempotencyKey), {
      type: "RELIC_UPGRADE",
      currency: "RA",
      amount: -cost,
      balanceAfterRa: nextRa,
      balanceAfterRs: curRs,
      reason: `Upgraded ${relicId} to Lv.${curLv + 1}`,
    });

    const result = { relicId, newLevel: curLv + 1, raBalance: nextRa };
    tx.set(idempRef, { uid, action: "RELIC_UPGRADE", result, createdAt: FieldValue.serverTimestamp() });
    return result;
  });
}

async function handleOpenAlbumPack(uid: string, payload: Record<string, unknown>) {
  const packType = typeof payload.packType === "string" ? (payload.packType.toUpperCase() as PackType) : ("" as PackType);
  const idempotencyKey = typeof payload.idempotencyKey === "string" ? payload.idempotencyKey.trim() : "";
  const spec = PACK_SPECS[packType];
  if (!spec || !idempotencyKey) throw new Error("INVALID_PACK_ARGS");

  return db.runTransaction(async (tx) => {
    const idempRef = db.collection("idempotencyKeys").doc(`${uid}_pack_${idempotencyKey}`);
    const idempSnap = await tx.get(idempRef);
    if (idempSnap.exists) return idempSnap.data()?.result ?? { alreadyProcessed: true };

    const userRef = db.collection("users").doc(uid);
    const userSnap = await tx.get(userRef);
    if (!userSnap.exists) throw new Error("USER_NOT_FOUND");
    const u = userSnap.data()!;
    if (u.accountStatus === "SUSPENDED") throw new Error("ACCOUNT_SUSPENDED");

    let curRa = clampNonNegativeInt(u.raBalance ?? u.coins ?? 0);
    let curRs = clampNonNegativeInt(u.rsBalance ?? 0);
    if (spec.priceRa > 0) {
      if (curRa < spec.priceRa) throw new Error("INSUFFICIENT_RA");
      curRa -= spec.priceRa;
    }
    if (spec.priceRs > 0) {
      if (curRs < spec.priceRs) throw new Error("INSUFFICIENT_RS");
      curRs -= spec.priceRs;
    }

    const albumState = (u.albumState as Record<string, unknown>) || {};
    const owned = asStringMap(albumState.ownedCounts);
    const packRes = simulateOpenAlbumPack(packType, owned, ALL_72_CARDS);
    const nextShards = Math.min(10_000_000, clampNonNegativeInt(u.relicShards ?? 0) + packRes.totalShardsAwarded);

    tx.update(userRef, {
      raBalance: curRa,
      coins: curRa,
      rsBalance: curRs,
      relicShards: nextShards,
      "albumState.ownedCounts": packRes.updatedOwnedCounts,
      updatedAt: FieldValue.serverTimestamp(),
    });
    writeLedgerTx(tx, uid, makeTxId("pack", uid, idempotencyKey), {
      type: "ALBUM_PACK_OPEN",
      currency: spec.priceRs > 0 ? "RS" : "RA",
      amount: -(spec.priceRs > 0 ? spec.priceRs : spec.priceRa),
      balanceAfterRa: curRa,
      balanceAfterRs: curRs,
      reason: `Opened ${packType} Pack (${packRes.pulledCards.length} cards, +${packRes.totalShardsAwarded} shards)`,
    });

    const result = {
      packType,
      pulledCards: packRes.pulledCards,
      totalShardsAwarded: packRes.totalShardsAwarded,
      raBalance: curRa,
      rsBalance: curRs,
      relicShards: nextShards,
    };
    tx.set(idempRef, { uid, action: "ALBUM_PACK_OPEN", result, createdAt: FieldValue.serverTimestamp() });
    return result;
  });
}

async function handleCraftAlbumCard(uid: string, payload: Record<string, unknown>) {
  const cardId = typeof payload.cardId === "string" ? payload.cardId.trim() : "";
  const idempotencyKey = typeof payload.idempotencyKey === "string" ? payload.idempotencyKey.trim() : "";
  const meta = CARDS_BY_ID[cardId];
  if (!meta || !idempotencyKey) throw new Error("CARD_NOT_FOUND");

  const cost = SHARDS_BY_RARITY[meta.rarity].craftCost;

  return db.runTransaction(async (tx) => {
    const idempRef = db.collection("idempotencyKeys").doc(`${uid}_craft_${idempotencyKey}`);
    const idempSnap = await tx.get(idempRef);
    if (idempSnap.exists) return idempSnap.data()?.result ?? { alreadyProcessed: true };

    const userRef = db.collection("users").doc(uid);
    const userSnap = await tx.get(userRef);
    if (!userSnap.exists) throw new Error("USER_NOT_FOUND");
    const u = userSnap.data()!;
    const shards = clampNonNegativeInt(u.relicShards ?? 0);
    if (shards < cost) throw new Error("INSUFFICIENT_SHARDS");

    const albumState = (u.albumState as Record<string, unknown>) || {};
    const owned = asStringMap(albumState.ownedCounts);
    owned[cardId] = Math.min(999, (owned[cardId] ?? 0) + 1);
    const nextShards = shards - cost;

    tx.update(userRef, {
      relicShards: nextShards,
      "albumState.ownedCounts": owned,
      updatedAt: FieldValue.serverTimestamp(),
    });
    writeLedgerTx(tx, uid, makeTxId("craft", uid, idempotencyKey), {
      type: "ALBUM_CARD_CRAFT",
      currency: "SHARDS",
      amount: -cost,
      balanceAfterRa: clampNonNegativeInt(u.raBalance ?? u.coins ?? 0),
      balanceAfterRs: clampNonNegativeInt(u.rsBalance ?? 0),
      reason: `Crafted ${cardId} (${meta.rarity})`,
    });

    const result = { cardId, newCount: owned[cardId], relicShards: nextShards };
    tx.set(idempRef, { uid, action: "ALBUM_CARD_CRAFT", result, createdAt: FieldValue.serverTimestamp() });
    return result;
  });
}

async function handleProposeCardTrade(uid: string, payload: Record<string, unknown>) {
  const recipientUid = typeof payload.recipientUid === "string" ? payload.recipientUid.trim() : "";
  const offeredCardId = typeof payload.offeredCardId === "string" ? payload.offeredCardId.trim() : "";
  const requestedCardId = typeof payload.requestedCardId === "string" ? payload.requestedCardId.trim() : "";
  const offeredMeta = CARDS_BY_ID[offeredCardId];
  const requestedMeta = CARDS_BY_ID[requestedCardId];
  if (!recipientUid || recipientUid === uid || !offeredMeta || !requestedMeta) {
    throw new Error("INVALID_TRADE_REQUEST");
  }

  return db.runTransaction(async (tx) => {
    const proposerRef = db.collection("users").doc(uid);
    const recipientRef = db.collection("users").doc(recipientUid);
    const [pSnap, rSnap] = await Promise.all([tx.get(proposerRef), tx.get(recipientRef)]);
    if (!pSnap.exists || !rSnap.exists) throw new Error("USER_NOT_FOUND");
    const p = pSnap.data()!;
    const r = rSnap.data()!;

    const pClan = typeof p.clanId === "string" ? p.clanId : "";
    const rClan = typeof r.clanId === "string" ? r.clanId : "";
    const sameClan = pClan.length > 0 && pClan === rClan;

    const pAlbum = (p.albumState as Record<string, unknown>) || {};
    const owned = asStringMap(pAlbum.ownedCounts);
    const today = todayEpochDay();
    const dailyCount = clampNonNegativeInt(pAlbum.dailyTradesEpochDay) === today
      ? clampNonNegativeInt(pAlbum.dailyTradesCount)
      : 0;

    const check = validateTradeEligibility({
      proposerOwnedCount: owned[offeredCardId] ?? 0,
      offeredCardRarity: offeredMeta.rarity,
      proposerDailyTrades: dailyCount,
      sameClan,
    });
    if (!check.ok) throw new Error(check.reason || "TRADE_NOT_ELIGIBLE");
    if (requestedMeta.rarity === "ROYAL") throw new Error("ROYAL_CARD_NON_TRADEABLE");

    owned[offeredCardId] = (owned[offeredCardId] ?? 0) - 1;
    tx.update(proposerRef, {
      "albumState.ownedCounts": owned,
      "albumState.dailyTradesCount": dailyCount + 1,
      "albumState.dailyTradesEpochDay": today,
      updatedAt: FieldValue.serverTimestamp(),
    });

    const tradeRef = db.collection("cardTrades").doc();
    tx.set(tradeRef, {
      tradeId: tradeRef.id,
      clanId: pClan,
      proposerUid: uid,
      proposerName: p.displayName || "Hero",
      recipientUid,
      recipientName: r.displayName || "Ally",
      memberUids: [uid, recipientUid],
      offeredCardId,
      offeredRarity: offeredMeta.rarity,
      requestedCardId,
      requestedRarity: requestedMeta.rarity,
      status: "PENDING",
      createdAt: FieldValue.serverTimestamp(),
      updatedAt: FieldValue.serverTimestamp(),
    });

    return { tradeId: tradeRef.id, status: "PENDING" };
  });
}

async function handleRespondCardTrade(uid: string, payload: Record<string, unknown>) {
  const tradeId = typeof payload.tradeId === "string" ? payload.tradeId.trim() : "";
  const accept = payload.accept === true;
  if (!tradeId) throw new Error("INVALID_TRADE_ID");

  return db.runTransaction(async (tx) => {
    const tradeRef = db.collection("cardTrades").doc(tradeId);
    const tradeSnap = await tx.get(tradeRef);
    if (!tradeSnap.exists) throw new Error("TRADE_NOT_FOUND");
    const t = tradeSnap.data()!;
    if (t.status !== "PENDING") throw new Error("TRADE_ALREADY_RESOLVED");
    if (t.recipientUid !== uid && (accept || t.proposerUid !== uid)) {
      throw new Error("NOT_AUTHORIZED_FOR_TRADE");
    }

    const proposerRef = db.collection("users").doc(t.proposerUid);
    const recipientRef = db.collection("users").doc(t.recipientUid);
    const [pSnap, rSnap] = await Promise.all([tx.get(proposerRef), tx.get(recipientRef)]);
    if (!pSnap.exists || !rSnap.exists) throw new Error("USER_NOT_FOUND");
    const p = pSnap.data()!;
    const r = rSnap.data()!;

    const pOwned = asStringMap((p.albumState as Record<string, unknown>)?.ownedCounts);
    const rOwned = asStringMap((r.albumState as Record<string, unknown>)?.ownedCounts);

    if (!accept) {
      pOwned[t.offeredCardId] = (pOwned[t.offeredCardId] ?? 0) + 1;
      tx.update(proposerRef, {
        "albumState.ownedCounts": pOwned,
        updatedAt: FieldValue.serverTimestamp(),
      });
      tx.update(tradeRef, {
        status: uid === t.proposerUid ? "CANCELLED" : "DECLINED",
        updatedAt: FieldValue.serverTimestamp(),
      });
      return { tradeId, status: "DECLINED" };
    }

    if ((rOwned[t.requestedCardId] ?? 0) < 2) {
      throw new Error("RECIPIENT_MISSING_DUPLICATE");
    }

    rOwned[t.requestedCardId] = (rOwned[t.requestedCardId] ?? 0) - 1;
    rOwned[t.offeredCardId] = (rOwned[t.offeredCardId] ?? 0) + 1;
    pOwned[t.requestedCardId] = (pOwned[t.requestedCardId] ?? 0) + 1;

    tx.update(proposerRef, {
      "albumState.ownedCounts": pOwned,
      updatedAt: FieldValue.serverTimestamp(),
    });
    tx.update(recipientRef, {
      "albumState.ownedCounts": rOwned,
      updatedAt: FieldValue.serverTimestamp(),
    });
    tx.update(tradeRef, {
      status: "COMPLETED",
      updatedAt: FieldValue.serverTimestamp(),
    });
    return { tradeId, status: "COMPLETED" };
  });
}

async function handleAdminAction(uid: string, token: DecodedIdToken, payload: Record<string, unknown>) {
  if (!isVerifiedAdmin(token)) throw new Error("ADMIN_REQUIRED");
  const subAction = typeof payload.subAction === "string" ? payload.subAction : "";
  const actorEmail = token.email || uid;

  if (subAction === "UPDATE_PLAYER_ECONOMY") {
    const targetUid = typeof payload.targetUid === "string" ? payload.targetUid.trim() : "";
    if (!targetUid) throw new Error("MISSING_TARGET_UID");
    const raDelta = typeof payload.raDelta === "number" ? Math.trunc(payload.raDelta) : 0;
    const rsDelta = typeof payload.rsDelta === "number" ? Math.trunc(payload.rsDelta) : 0;
    const shardsDelta = typeof payload.shardsDelta === "number" ? Math.trunc(payload.shardsDelta) : 0;
    const nameCardsDelta = typeof payload.nameCardsDelta === "number" ? Math.trunc(payload.nameCardsDelta) : 0;
    const adminReason = typeof payload.reason === "string" ? payload.reason.trim().slice(0, 200) : "";
    const ADMIN_MAX_DELTA = 10_000_000;
    for (const d of [raDelta, rsDelta, shardsDelta]) {
      if (Math.abs(d) > ADMIN_MAX_DELTA) throw new Error("DELTA_OUT_OF_RANGE");
    }
    if (Math.abs(nameCardsDelta) > 999) throw new Error("DELTA_OUT_OF_RANGE");
    const puDeltasRaw = (payload.powerUpDeltas && typeof payload.powerUpDeltas === "object")
      ? (payload.powerUpDeltas as Record<string, unknown>) : {};
    const puDeltas: Record<string, number> = {};
    for (const [k, v] of Object.entries(puDeltasRaw)) {
      if (!/^[A-Z_]{2,32}$/.test(k) || typeof v !== "number") throw new Error("BAD_POWERUP_DELTA");
      puDeltas[k] = Math.max(-999, Math.min(999, Math.trunc(v)));
    }

    return db.runTransaction(async (tx) => {
      const userRef = db.collection("users").doc(targetUid);
      const snap = await tx.get(userRef);
      if (!snap.exists) throw new Error("TARGET_NOT_FOUND");
      const u = snap.data()!;
      const curRa = clampNonNegativeInt(u.raBalance ?? u.coins ?? 0);
      const curRs = clampNonNegativeInt(u.rsBalance ?? 0);
      const curShards = clampNonNegativeInt(u.relicShards ?? 0);
      const nextRa = Math.max(0, Math.min(MAX_SAFE_BALANCE, curRa + raDelta));
      const nextRs = Math.max(0, Math.min(MAX_SAFE_BALANCE, curRs + rsDelta));
      const nextShards = Math.max(0, Math.min(10_000_000, curShards + shardsDelta));

      const updates: Record<string, unknown> = {
        raBalance: nextRa,
        coins: nextRa,
        rsBalance: nextRs,
        relicShards: nextShards,
        updatedAt: FieldValue.serverTimestamp(),
      };
      if (typeof payload.accountStatus === "string" && ["ACTIVE", "VIP", "SUSPENDED"].includes(payload.accountStatus)) {
        updates.accountStatus = payload.accountStatus;
      }
      if (typeof payload.highestUnlockedLevel === "number") {
        updates.highestUnlockedLevel = Math.max(1, Math.min(2000, Math.trunc(payload.highestUnlockedLevel)));
      }
      if (typeof payload.bannedUntilEpochMs === "number") {
        updates.bannedUntilEpochMs = Math.max(0, Math.trunc(payload.bannedUntilEpochMs));
      }
      if (typeof payload.banReason === "string") {
        updates.banReason = payload.banReason.slice(0, 200);
      }
      if (typeof payload.displayName === "string") {
        const nm = payload.displayName.trim();
        if (nm.length < 1 || nm.length > 40) throw new Error("BAD_DISPLAY_NAME");
        updates.displayName = nm;
      }
      if (nameCardsDelta !== 0) {
        updates.nameChangeCards = Math.max(0, Math.min(999, clampNonNegativeInt(u.nameChangeCards ?? 0, 999) + nameCardsDelta));
      }
      if (Object.keys(puDeltas).length > 0) {
        const curPu = (u.powerUps as Record<string, unknown>) || {};
        const nextPu: Record<string, number> = {};
        for (const [k, v] of Object.entries(curPu)) nextPu[k] = clampNonNegativeInt(v ?? 0, 999999);
        for (const [k, d] of Object.entries(puDeltas)) nextPu[k] = Math.max(0, Math.min(999999, (nextPu[k] ?? 0) + d));
        updates.powerUps = nextPu;
      }

      tx.update(userRef, updates);
      // مرآة الحقول العامة في players حتى لا يختلف الحظر/المستوى/الاسم بين الوثيقتين.
      const pubUpdates: Record<string, unknown> = { updatedAt: FieldValue.serverTimestamp() };
      for (const k of ["accountStatus", "highestUnlockedLevel", "displayName"]) {
        if (k in updates) pubUpdates[k] = updates[k];
      }
      if (Object.keys(pubUpdates).length > 1) {
        tx.set(db.collection("players").doc(targetUid), pubUpdates, { merge: true });
      }
      if (raDelta !== 0) {
        writeLedgerTx(tx, targetUid, makeTxId("adm_ra", targetUid), {
          type: "ADMIN_ADJUSTMENT",
          currency: "RA",
          amount: nextRa - curRa,
          balanceAfterRa: nextRa,
          balanceAfterRs: nextRs,
          reason: `Admin adjustment by ${actorEmail}`,
        });
      }
      if (rsDelta !== 0) {
        writeLedgerTx(tx, targetUid, makeTxId("adm_rs", targetUid), {
          type: "ADMIN_ADJUSTMENT",
          currency: "RS",
          amount: nextRs - curRs,
          balanceAfterRa: nextRa,
          balanceAfterRs: nextRs,
          reason: `Admin RS adjustment by ${actorEmail}`,
        });
      }
      const logRef = db.collection("adminAuditLogs").doc();
      tx.set(logRef, {
        actorUid: uid,
        actorEmail,
        targetUid,
        subAction,
        raDelta,
        rsDelta,
        shardsDelta,
        nameCardsDelta,
        powerUpDeltas: puDeltas,
        reason: adminReason,
        result: "OK",
        createdAt: FieldValue.serverTimestamp(),
      });
      return { targetUid, raBalance: nextRa, rsBalance: nextRs, relicShards: nextShards };
    });
  }

  if (subAction === "BROADCAST_GIFT") {
    const broadcastId = typeof payload.broadcastId === "string" ? payload.broadcastId.trim() : "";
    if (!/^[a-zA-Z0-9_\-]{8,64}$/.test(broadcastId)) throw new Error("BAD_BROADCAST_ID");
    const raBonus = Math.max(0, Math.min(100_000, typeof payload.raBonus === "number" ? Math.trunc(payload.raBonus) : 0));
    const cardBonus = Math.max(0, Math.min(10, typeof payload.nameCardBonus === "number" ? Math.trunc(payload.nameCardBonus) : 0));
    const puName = typeof payload.powerUpName === "string" && /^[A-Z_]{2,32}$/.test(payload.powerUpName) ? payload.powerUpName : "";
    const puQty = puName ? Math.max(0, Math.min(50, typeof payload.powerUpQty === "number" ? Math.trunc(payload.powerUpQty) : 0)) : 0;
    if (raBonus === 0 && cardBonus === 0 && puQty === 0) throw new Error("EMPTY_GIFT");

    const markerRef = db.collection("adminBroadcasts").doc(broadcastId);
    try {
      await markerRef.create({ actorUid: uid, actorEmail, raBonus, cardBonus, puName, puQty, startedAt: FieldValue.serverTimestamp() });
    } catch {
      throw new Error("BROADCAST_ALREADY_SENT");
    }

    let count = 0;
    let last: FirebaseFirestore.QueryDocumentSnapshot | undefined;
    for (;;) {
      let q = db.collection("users").orderBy(FieldPath.documentId()).limit(300);
      if (last) q = q.startAfter(last.id);
      const page = await q.get();
      if (page.empty) break;
      const wb = db.batch();
      for (const d of page.docs) {
        const x = d.data();
        if (x.accountStatus === "SUSPENDED") continue;
        const ra0 = clampNonNegativeInt(x.raBalance ?? x.coins ?? 0);
        const ra1 = Math.min(MAX_SAFE_BALANCE, ra0 + raBonus);
        const upd: Record<string, unknown> = { updatedAt: FieldValue.serverTimestamp() };
        if (raBonus > 0) {
          upd.raBalance = ra1;
          upd.coins = ra1;
        }
        if (cardBonus > 0) upd.nameChangeCards = Math.min(999, clampNonNegativeInt(x.nameChangeCards ?? 0, 999) + cardBonus);
        if (puQty > 0) upd[`powerUps.${puName}`] = FieldValue.increment(puQty);
        wb.update(d.ref, upd);
        if (raBonus > 0) {
          writeLedgerTx(wb as unknown as FirebaseFirestore.Transaction, d.id, `bc_${broadcastId}`, {
            type: "ADMIN_BROADCAST",
            currency: "RA",
            amount: ra1 - ra0,
            balanceAfterRa: ra1,
            balanceAfterRs: clampNonNegativeInt(x.rsBalance ?? 0),
            reason: `Broadcast ${broadcastId} by ${actorEmail}`,
          });
        }
        count++;
      }
      await wb.commit();
      last = page.docs[page.docs.length - 1];
      if (page.size < 300) break;
    }
    await markerRef.update({ recipients: count, finishedAt: FieldValue.serverTimestamp() });
    await db.collection("adminAuditLogs").add({
      actorUid: uid, actorEmail, subAction, broadcastId, raBonus, cardBonus, puName, puQty,
      recipients: count, result: "OK", createdAt: FieldValue.serverTimestamp(),
    });
    return { recipients: count };
  }

  if (subAction === "SEED_SEASON_01_ALL") {
    const batch = db.batch();
    batch.set(db.collection("seasons").doc(SEASON_01_ID), {
      seasonId: SEASON_01_ID,
      titleAr: "الموسم 01: إنقاذ الملك",
      titleEn: "Season 01: Save the King",
      status: "ACTIVE",
      totalTiers: PASS_TOTAL_TIERS,
      premiumPriceRs: PASS_PREMIUM_PRICE_RS,
      updatedAt: FieldValue.serverTimestamp(),
    });
    for (const tier of PASS_50_TIERS) {
      batch.set(
        db.collection("seasons").doc(SEASON_01_ID).collection("passTiers").doc(`tier_${String(tier.tier).padStart(2, "0")}`),
        tier
      );
    }
    batch.set(db.collection("albumSeasons").doc(SEASON_01_ID), {
      seasonId: SEASON_01_ID,
      titleAr: "ألبوم الآثار — إنقاذ الملك",
      titleEn: "Relics Album — Save the King",
      status: "ACTIVE",
      totalCards: ALL_72_CARDS.length,
      totalSets: ALBUM_SET_IDS.length,
      updatedAt: FieldValue.serverTimestamp(),
    });
    for (const card of ALL_72_CARDS) {
      batch.set(
        db.collection("albumSeasons").doc(SEASON_01_ID).collection("cards").doc(card.cardId),
        card
      );
    }
    for (const offer of Object.values(BUILT_IN_STORE_OFFERS)) {
      batch.set(db.collection("storeCatalog").doc(offer.offerId), {
        ...offer,
        active: true,
        updatedAt: FieldValue.serverTimestamp(),
      });
    }
    batch.set(db.collection("adminAuditLogs").doc(), {
      actorUid: uid,
      actorEmail,
      subAction,
      createdAt: FieldValue.serverTimestamp(),
    });
    await batch.commit();
    return { seededTiers: PASS_50_TIERS.length, seededCards: ALL_72_CARDS.length };
  }

  if (subAction === "PUBLISH_LEVEL_BATCH") {
    const batchId = typeof payload.batchId === "string" ? payload.batchId.trim() : `batch_${Date.now()}`;
    const levels = Array.isArray(payload.levels) ? (payload.levels as BatchLevelInput[]) : [];
    const check = validateLevelBatch(levels);
    if (!check.valid) {
      throw new Error(`INVALID_LEVEL_BATCH:${check.errors.join(",")}`);
    }
    await db.collection("levelBatches").doc(batchId).set({
      batchId,
      status: "ACTIVE",
      levelCount: levels.length,
      levels,
      publishedBy: actorEmail,
      updatedAt: FieldValue.serverTimestamp(),
    });
    await db.collection("adminAuditLogs").add({
      actorUid: uid,
      actorEmail,
      subAction,
      batchId,
      levelCount: levels.length,
      createdAt: FieldValue.serverTimestamp(),
    });
    return { batchId, status: "ACTIVE", levelCount: levels.length };
  }

  if (subAction === "ROLLBACK_LEVEL_BATCH") {
    const batchId = typeof payload.batchId === "string" ? payload.batchId.trim() : "";
    if (!batchId) throw new Error("MISSING_BATCH_ID");
    await db.collection("levelBatches").doc(batchId).set(
      {
        status: "ROLLED_BACK",
        rolledBackBy: actorEmail,
        updatedAt: FieldValue.serverTimestamp(),
      },
      { merge: true }
    );
    await db.collection("adminAuditLogs").add({
      actorUid: uid,
      actorEmail,
      subAction,
      batchId,
      createdAt: FieldValue.serverTimestamp(),
    });
    return { batchId, status: "ROLLED_BACK" };
  }

  throw new Error("UNSUPPORTED_ADMIN_ACTION");
}

export const relicsRpc = onRequest({ cors: true }, async (req, res) => {
  if (req.method === "OPTIONS") {
    res.status(204).send("");
    return;
  }
  if (req.method !== "POST") {
    res.status(405).json({ ok: false, error: "METHOD_NOT_ALLOWED" });
    return;
  }

  try {
    const authHeader = req.headers.authorization || "";
    const idToken = authHeader.startsWith("Bearer ") ? authHeader.slice(7).trim() : "";
    if (!idToken) {
      res.status(401).json({ ok: false, error: "UNAUTHENTICATED" });
      return;
    }

    const decoded = await getAuth().verifyIdToken(idToken);
    const uid = decoded.uid;
    const body = (req.body && typeof req.body === "object" ? req.body : {}) as Record<string, unknown>;
    const action = typeof body.action === "string" ? body.action : "";
    const payload = (body.payload && typeof body.payload === "object" ? body.payload : {}) as Record<string, unknown>;
    if (typeof body.idempotencyKey === "string" && !payload.idempotencyKey) {
      payload.idempotencyKey = body.idempotencyKey;
    }

    let data: unknown;
    switch (action) {
      case "bootstrapPlayerProfile":
        data = await handleBootstrapPlayerProfile(uid, decoded, payload);
        break;
      case "updatePlayerDisplayName":
        data = await handleUpdateDisplayName(uid, decoded, payload);
        break;
      case "recordLevelVictory":
        data = await handleRecordLevelVictory(uid, payload);
        break;
      case "claimReward":
        data = await handleClaimReward(uid, payload);
        break;
      case "recordLevelDefeat":
        data = await handleRecordLevelDefeat(uid, payload);
        break;
      case "giftPassPremium":
        data = await handleGiftPassPremium(uid, payload);
        break;
      case "purchaseStoreOffer":
        data = await handlePurchaseStoreOffer(uid, payload);
        break;
      case "upgradeRelic":
        data = await handleUpgradeRelic(uid, payload);
        break;
      case "toggleEquipRelic": {
        const relicId = typeof payload.relicId === "string" ? payload.relicId.trim() : "";
        if (!RELIC_SPECS[relicId]) throw new Error("INVALID_RELIC");
        data = await db.runTransaction(async (tx) => {
          const userRef = db.collection("users").doc(uid);
          const snap = await tx.get(userRef);
          if (!snap.exists) throw new Error("USER_NOT_FOUND");
          const u = snap.data()!;
          const relicLevels = asStringMap(u.relicLevels);
          if ((relicLevels[relicId] ?? 0) <= 0) throw new Error("RELIC_NOT_RESTORED");
          const eq = asStringArray(u.equippedRelicIds);
          const nextEq = eq.includes(relicId)
            ? eq.filter((x) => x !== relicId)
            : [...(eq.length >= 2 ? eq.slice(1) : eq), relicId];
          tx.update(userRef, { equippedRelicIds: nextEq, updatedAt: FieldValue.serverTimestamp() });
          return { equippedRelicIds: nextEq };
        });
        break;
      }
      case "consumeGameplayPowerUp": {
        const pu = typeof payload.powerUp === "string" ? payload.powerUp.trim() : "";
        if (!["ROYAL_HAMMER", "SIEGE_BOMB", "LIGHTNING_SWORD", "KINGS_SEAL"].includes(pu)) {
          throw new Error("INVALID_POWERUP");
        }
        data = await db.runTransaction(async (tx) => {
          const userRef = db.collection("users").doc(uid);
          const snap = await tx.get(userRef);
          if (!snap.exists) throw new Error("USER_NOT_FOUND");
          const u = snap.data()!;
          const powerUps = asStringMap(u.powerUps);
          const cur = powerUps[pu] ?? 0;
          if (cur <= 0) throw new Error("INSUFFICIENT_POWERUP");
          powerUps[pu] = cur - 1;
          tx.update(userRef, { powerUps, updatedAt: FieldValue.serverTimestamp() });
          return { powerUp: pu, remaining: powerUps[pu] };
        });
        break;
      }
      case "openAlbumPack":
        data = await handleOpenAlbumPack(uid, payload);
        break;
      case "craftAlbumCard":
        data = await handleCraftAlbumCard(uid, payload);
        break;
      case "proposeCardTrade":
        data = await handleProposeCardTrade(uid, payload);
        break;
      case "respondCardTrade":
        data = await handleRespondCardTrade(uid, payload);
        break;
      case "adminAction":
        data = await handleAdminAction(uid, decoded, payload);
        break;
      default:
        res.status(400).json({ ok: false, error: `UNKNOWN_ACTION:${action}` });
        return;
    }

    res.status(200).json({ ok: true, data });
  } catch (err) {
    const message = err instanceof Error ? err.message : "INTERNAL_ERROR";
    logger.error("relicsRpc failed", { error: message });
    const status = message === "ADMIN_REQUIRED" ? 403 : 400;
    res.status(status).json({ ok: false, error: message });
  }
});
