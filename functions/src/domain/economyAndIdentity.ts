import * as crypto from "node:crypto";

export type CurrencyKind = "RA" | "RS" | "SHARDS" | "ITEM";
export type SeasonLifecycleStatus = "SCHEDULED" | "ACTIVE" | "ENDED" | "ARCHIVED";
export type CardRarity = "COMMON" | "RARE" | "EPIC" | "LEGENDARY" | "ROYAL";
export type PackType = "BRONZE" | "SILVER" | "ROYAL" | "LEGENDS";

export const FIRESTORE_DATABASE_ID = "ai-studio-android-relicsof-7a7585ae-4621-4c27-ac62-e559a87dada0";
export const MAX_SAFE_BALANCE = 100_000_000;
export const ECONOMY_SCHEMA_VERSION = 2;
export const SEASON_01_ID = "season_01_save_the_king";
export const PASS_TOTAL_TIERS = 50;
export const PASS_XP_PER_TIER = 1000;
export const PASS_XP_WIN = 300;
export const PASS_XP_LOSS = 100;
export const PASS_XP_QUIT = 0;
export const PASS_PREMIUM_PRICE_RS = 500;
export const DAILY_TRADE_CAP = 5;

export function isSevenDigitNumericCode(code: unknown): code is string {
  return typeof code === "string" && /^[1-9][0-9]{6}$/.test(code.trim());
}

/**
 * Generates a deterministic pure 7-digit numeric ID (1000000..9999999) from UID + optional salt.
 * Used during initial account creation and legacy RK-* ID migration.
 */
export function generateSevenDigitPlayerCode(seed: string, attempt = 0): string {
  const input = `${seed.trim()}:${attempt}`;
  const digest = crypto.createHash("sha256").update(input).digest();
  const num = digest.readUInt32BE(0);
  const codeNum = 1_000_000 + (num % 9_000_000);
  return String(codeNum);
}

export interface EconomyMigrationInput {
  uid: string;
  coins?: number;
  raBalance?: number;
  rsBalance?: number;
  economySchemaVersion?: number;
  legacyCoinsMigrated?: number;
}

export interface EconomyMigrationResult {
  migratedNow: boolean;
  raBalance: number;
  rsBalance: number;
  coinsMirror: number;
  economySchemaVersion: number;
  legacyCoinsMigrated: number;
  idempotencyKey: string;
  ledgerDeltaRa: number;
}

export function computeCoinsToRaMigration(input: EconomyMigrationInput): EconomyMigrationResult {
  const safeCoins = clampNonNegativeInt(input.coins ?? 0, MAX_SAFE_BALANCE);
  const safeRa = clampNonNegativeInt(input.raBalance ?? 0, MAX_SAFE_BALANCE);
  const safeRs = clampNonNegativeInt(input.rsBalance ?? 0, MAX_SAFE_BALANCE);
  const currentSchema = clampNonNegativeInt(input.economySchemaVersion ?? 1, 100);
  const idempotencyKey = `mig_v2_${input.uid}`;

  if (currentSchema >= ECONOMY_SCHEMA_VERSION) {
    return {
      migratedNow: false,
      raBalance: safeRa,
      rsBalance: safeRs,
      coinsMirror: safeRa,
      economySchemaVersion: currentSchema,
      legacyCoinsMigrated: clampNonNegativeInt(input.legacyCoinsMigrated ?? safeCoins, MAX_SAFE_BALANCE),
      idempotencyKey,
      ledgerDeltaRa: 0,
    };
  }

  // Transfer 100% of legacy coins to RA without loss or double-crediting.
  const targetRa = Math.min(MAX_SAFE_BALANCE, Math.max(safeRa, safeCoins));
  const deltaRa = Math.max(0, targetRa - safeRa);
  return {
    migratedNow: true,
    raBalance: targetRa,
    rsBalance: safeRs,
    coinsMirror: targetRa,
    economySchemaVersion: ECONOMY_SCHEMA_VERSION,
    legacyCoinsMigrated: safeCoins,
    idempotencyKey,
    ledgerDeltaRa: deltaRa,
  };
}

export function clampNonNegativeInt(val: unknown, max = MAX_SAFE_BALANCE): number {
  if (typeof val !== "number" || !Number.isFinite(val)) return 0;
  return Math.max(0, Math.min(max, Math.floor(val)));
}

export function assertPositiveInt(val: unknown, label: string, max = MAX_SAFE_BALANCE): number {
  if (typeof val !== "number" || !Number.isInteger(val) || val <= 0 || val > max) {
    throw new Error(`INVALID_POSITIVE_INT:${label}`);
  }
  return val;
}

export interface PassRewardSpec {
  tier: number;
  freeRa: number;
  freePowerUp: string;
  freePack: PackType | null;
  premiumRa: number;
  premiumRs: number;
  premiumPowerUp: string;
  premiumPack: PackType | null;
  premiumFrameId: string | null;
}

export function buildSeason01PassTiers(): PassRewardSpec[] {
  const powerUps = ["ROYAL_HAMMER", "SIEGE_BOMB", "LIGHTNING_SWORD", "KINGS_SEAL"];
  const tiers: PassRewardSpec[] = [];
  for (let tier = 1; tier <= PASS_TOTAL_TIERS; tier++) {
    const pu = powerUps[(tier - 1) % powerUps.length];
    const freePack: PackType | null =
      tier % 10 === 0 ? "SILVER" : tier % 5 === 0 ? "BRONZE" : null;
    const premiumPack: PackType | null =
      tier === 50
        ? "LEGENDS"
        : tier % 10 === 0
        ? "ROYAL"
        : tier % 5 === 0
        ? "SILVER"
        : tier % 2 === 0
        ? "BRONZE"
        : null;
    const premiumFrameId =
      tier === 25 ? "WINGED_SAPPHIRE" : tier === 50 ? "GOLDEN_AMETHYST" : null;

    tiers.push({
      tier,
      freeRa: 60 + tier * 8,
      freePowerUp: tier % 3 === 0 ? pu : "NONE",
      freePack,
      premiumRa: 120 + tier * 14,
      premiumRs: tier % 5 === 0 ? 25 : 10,
      premiumPowerUp: pu,
      premiumPack,
      premiumFrameId,
    });
  }
  return tiers;
}

export interface AlbumCardMeta {
  cardId: string;
  setId: string;
  rarity: CardRarity;
}

export const ALBUM_SET_IDS = [
  "set_01", "set_02", "set_03", "set_04",
  "set_05", "set_06", "set_07", "set_08",
  "set_09", "set_10", "set_11", "set_12",
] as const;

export const SHARDS_BY_RARITY: Record<CardRarity, { duplicateGain: number; craftCost: number }> = {
  COMMON: { duplicateGain: 5, craftCost: 20 },
  RARE: { duplicateGain: 12, craftCost: 45 },
  EPIC: { duplicateGain: 25, craftCost: 90 },
  LEGENDARY: { duplicateGain: 50, craftCost: 180 },
  ROYAL: { duplicateGain: 90, craftCost: 350 },
};

export function buildAlbum72CardsMeta(): AlbumCardMeta[] {
  const raritiesPattern: CardRarity[] = [
    "COMMON",
    "COMMON",
    "RARE",
    "EPIC",
    "LEGENDARY",
    "ROYAL",
  ];
  const cards: AlbumCardMeta[] = [];
  ALBUM_SET_IDS.forEach((setId, setIdx) => {
    for (let slot = 1; slot <= 6; slot++) {
      const rarity =
        setIdx >= 10 && slot === 5 ? "LEGENDARY" : raritiesPattern[slot - 1];
      cards.push({
        cardId: `${setId}_c0${slot}`,
        setId,
        rarity,
      });
    }
  });
  return cards;
}

export const PACK_SPECS: Record<
  PackType,
  { cardCount: number; guaranteedMinRarity: CardRarity; weights: Record<CardRarity, number>; priceRa: number; priceRs: number }
> = {
  BRONZE: {
    cardCount: 3,
    guaranteedMinRarity: "COMMON",
    weights: { COMMON: 64, RARE: 24, EPIC: 9, LEGENDARY: 2, ROYAL: 1 },
    priceRa: 250,
    priceRs: 0,
  },
  SILVER: {
    cardCount: 5,
    guaranteedMinRarity: "RARE",
    weights: { COMMON: 45, RARE: 30, EPIC: 16, LEGENDARY: 6, ROYAL: 3 },
    priceRa: 600,
    priceRs: 0,
  },
  ROYAL: {
    cardCount: 7,
    guaranteedMinRarity: "EPIC",
    weights: { COMMON: 25, RARE: 30, EPIC: 25, LEGENDARY: 14, ROYAL: 6 },
    priceRa: 0,
    priceRs: 65,
  },
  LEGENDS: {
    cardCount: 5,
    guaranteedMinRarity: "LEGENDARY",
    weights: { COMMON: 10, RARE: 22, EPIC: 30, LEGENDARY: 26, ROYAL: 12 },
    priceRa: 0,
    priceRs: 110,
  },
};

const RARITY_ORDER: CardRarity[] = ["COMMON", "RARE", "EPIC", "LEGENDARY", "ROYAL"];

export function rarityRank(r: CardRarity): number {
  return RARITY_ORDER.indexOf(r);
}

export function drawWeightedRarity(
  weights: Record<CardRarity, number>,
  minRarity: CardRarity = "COMMON",
  rng: () => number = () => crypto.randomInt(0, 10_000) / 10_000
): CardRarity {
  const minRank = rarityRank(minRarity);
  const eligible = RARITY_ORDER.filter((r) => rarityRank(r) >= minRank);
  const total = eligible.reduce((acc, r) => acc + (weights[r] ?? 0), 0);
  if (total <= 0) return minRarity;
  let roll = rng() * total;
  for (const r of eligible) {
    roll -= weights[r] ?? 0;
    if (roll <= 0) return r;
  }
  return eligible[eligible.length - 1];
}

export interface PackOpenResult {
  pulledCards: Array<{ cardId: string; rarity: CardRarity; isNew: boolean; shardsAwarded: number }>;
  totalShardsAwarded: number;
  updatedOwnedCounts: Record<string, number>;
}

export function simulateOpenAlbumPack(
  packType: PackType,
  currentOwnedCounts: Record<string, number>,
  allCards: AlbumCardMeta[] = buildAlbum72CardsMeta(),
  rng: () => number = () => crypto.randomInt(0, 10_000) / 10_000
): PackOpenResult {
  const spec = PACK_SPECS[packType];
  const updated = { ...currentOwnedCounts };
  const pulledCards: PackOpenResult["pulledCards"] = [];
  let totalShardsAwarded = 0;

  for (let i = 0; i < spec.cardCount; i++) {
    const minRarity = i === spec.cardCount - 1 ? spec.guaranteedMinRarity : "COMMON";
    const rarity = drawWeightedRarity(spec.weights, minRarity, rng);
    const pool = allCards.filter((c) => c.rarity === rarity);
    const pick = pool[Math.floor(rng() * pool.length) % pool.length];
    const prevCount = clampNonNegativeInt(updated[pick.cardId] ?? 0, 999);
    const isNew = prevCount === 0;
    updated[pick.cardId] = prevCount + 1;
    const shardsAwarded = isNew ? 0 : SHARDS_BY_RARITY[pick.rarity].duplicateGain;
    totalShardsAwarded += shardsAwarded;
    pulledCards.push({
      cardId: pick.cardId,
      rarity: pick.rarity,
      isNew,
      shardsAwarded,
    });
  }

  return { pulledCards, totalShardsAwarded, updatedOwnedCounts: updated };
}

export function validateTradeEligibility(params: {
  proposerOwnedCount: number;
  offeredCardRarity: CardRarity;
  proposerDailyTrades: number;
  sameClan: boolean;
}): { ok: boolean; reason?: string } {
  if (!params.sameClan) return { ok: false, reason: "NOT_IN_SAME_CLAN" };
  if (params.offeredCardRarity === "ROYAL") return { ok: false, reason: "ROYAL_CARD_NON_TRADEABLE" };
  if (params.proposerOwnedCount < 2) return { ok: false, reason: "NO_DUPLICATE_AVAILABLE" };
  if (params.proposerDailyTrades >= DAILY_TRADE_CAP) return { ok: false, reason: "DAILY_TRADE_CAP_REACHED" };
  return { ok: true };
}

export interface BatchLevelInput {
  number: number;
  rows: number;
  cols: number;
  moves: number;
  coinReward?: number;
  raReward?: number;
  starThresholds?: number[];
  goals: Array<{ targetCount: number; pieceType?: string | null; obstacleKind?: string | null }>;
}

export function validateLevelBatch(levels: BatchLevelInput[]): { valid: boolean; errors: string[] } {
  const errors: string[] = [];
  if (!Array.isArray(levels) || levels.length === 0) {
    return { valid: false, errors: ["BATCH_EMPTY"] };
  }
  const seen = new Set<number>();
  for (const lv of levels) {
    if (!Number.isInteger(lv.number) || lv.number < 1 || lv.number > 2000) {
      errors.push(`INVALID_LEVEL_NUMBER:${lv.number}`);
    }
    if (seen.has(lv.number)) {
      errors.push(`DUPLICATE_LEVEL_NUMBER:${lv.number}`);
    }
    seen.add(lv.number);
    if (!Number.isInteger(lv.rows) || lv.rows < 6 || lv.rows > 9 || !Number.isInteger(lv.cols) || lv.cols < 6 || lv.cols > 9) {
      errors.push(`INVALID_GRID:${lv.number}`);
    }
    if (!Number.isInteger(lv.moves) || lv.moves < 5 || lv.moves > 80) {
      errors.push(`INVALID_MOVES:${lv.number}`);
    }
    if (!Array.isArray(lv.goals) || lv.goals.length === 0 || lv.goals.some((g) => !Number.isInteger(g.targetCount) || g.targetCount <= 0)) {
      errors.push(`INVALID_GOALS:${lv.number}`);
    }
    if (lv.starThresholds) {
      if (
        lv.starThresholds.length !== 3 ||
        !(lv.starThresholds[0] > 0 && lv.starThresholds[0] < lv.starThresholds[1] && lv.starThresholds[1] < lv.starThresholds[2])
      ) {
        errors.push(`INVALID_THRESHOLDS:${lv.number}`);
      }
    }
  }
  return { valid: errors.length === 0, errors };
}
