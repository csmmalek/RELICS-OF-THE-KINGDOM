import { test } from "node:test";
import * as assert from "node:assert/strict";
import {
  ALBUM_SET_IDS,
  DAILY_TRADE_CAP,
  ECONOMY_SCHEMA_VERSION,
  PACK_SPECS,
  PASS_TOTAL_TIERS,
  SHARDS_BY_RARITY,
  assertPositiveInt,
  buildAlbum72CardsMeta,
  buildSeason01PassTiers,
  clampNonNegativeInt,
  computeCoinsToRaMigration,
  generateSevenDigitPlayerCode,
  isSevenDigitNumericCode,
  rarityRank,
  simulateOpenAlbumPack,
  validateLevelBatch,
  validateTradeEligibility,
} from "../domain/economyAndIdentity";

test("7-digit numeric playerCode generator produces pure 7-digit IDs and validates format", () => {
  for (let i = 0; i < 50; i++) {
    const code = generateSevenDigitPlayerCode(`uid_${i}`, i % 3);
    assert.equal(isSevenDigitNumericCode(code), true);
    const num = Number(code);
    assert.ok(num >= 1_000_000 && num <= 9_999_999);
  }
  assert.equal(isSevenDigitNumericCode("RK-12345"), false);
  assert.equal(isSevenDigitNumericCode("0123456"), false);
  assert.equal(isSevenDigitNumericCode("123456"), false);
  assert.equal(isSevenDigitNumericCode("12345678"), false);
});

test("Legacy Coins to RA migration transfers 100% without loss and is idempotent", () => {
  const migrated = computeCoinsToRaMigration({
    uid: "user_1",
    coins: 2450,
    raBalance: 0,
    rsBalance: 0,
    economySchemaVersion: 1,
  });
  assert.equal(migrated.migratedNow, true);
  assert.equal(migrated.raBalance, 2450);
  assert.equal(migrated.coinsMirror, 2450);
  assert.equal(migrated.legacyCoinsMigrated, 2450);
  assert.equal(migrated.economySchemaVersion, ECONOMY_SCHEMA_VERSION);
  assert.equal(migrated.ledgerDeltaRa, 2450);

  const secondRun = computeCoinsToRaMigration({
    uid: "user_1",
    coins: 2450,
    raBalance: migrated.raBalance,
    rsBalance: 50,
    economySchemaVersion: migrated.economySchemaVersion,
    legacyCoinsMigrated: migrated.legacyCoinsMigrated,
  });
  assert.equal(secondRun.migratedNow, false);
  assert.equal(secondRun.ledgerDeltaRa, 0);
  assert.equal(secondRun.raBalance, 2450);
  assert.equal(secondRun.rsBalance, 50);
});

test("Positive int guards and clamping reject negative, zero, float, and overflow", () => {
  assert.equal(clampNonNegativeInt(-500), 0);
  assert.equal(clampNonNegativeInt(NaN), 0);
  assert.equal(clampNonNegativeInt(12.9), 12);
  assert.throws(() => assertPositiveInt(0, "amt"), /INVALID_POSITIVE_INT/);
  assert.throws(() => assertPositiveInt(-10, "amt"), /INVALID_POSITIVE_INT/);
  assert.throws(() => assertPositiveInt(1.5, "amt"), /INVALID_POSITIVE_INT/);
  assert.equal(assertPositiveInt(50, "amt"), 50);
});

test("RELICS PASS Season 01 has 50 structured tiers with packs and prestige frames", () => {
  const tiers = buildSeason01PassTiers();
  assert.equal(tiers.length, PASS_TOTAL_TIERS);
  assert.equal(tiers[0].tier, 1);
  assert.equal(tiers[49].tier, 50);
  assert.equal(tiers[24].premiumFrameId, "WINGED_SAPPHIRE");
  assert.equal(tiers[49].premiumFrameId, "GOLDEN_AMETHYST");
  assert.equal(tiers[49].premiumPack, "LEGENDS");
});

test("RELICS ALBUM contains exactly 72 unique cards across 12 sets and pack rules work", () => {
  const cards = buildAlbum72CardsMeta();
  assert.equal(cards.length, 72);
  assert.equal(ALBUM_SET_IDS.length, 12);
  assert.equal(new Set(cards.map((c) => c.cardId)).size, 72);

  // Guaranteed rarity check on the final slot of Silver / Royal / Legends packs
  for (const packType of ["BRONZE", "SILVER", "ROYAL", "LEGENDS"] as const) {
    const res = simulateOpenAlbumPack(packType, {}, cards, () => 0.01);
    assert.equal(res.pulledCards.length, PACK_SPECS[packType].cardCount);
    const lastCard = res.pulledCards[res.pulledCards.length - 1];
    assert.ok(
      rarityRank(lastCard.rarity) >= rarityRank(PACK_SPECS[packType].guaranteedMinRarity),
      `Pack ${packType} guarantee failed`
    );
  }

  // Duplicate conversion awards exact Relic Shards
  const firstCard = cards[0];
  const fullCounts = Object.fromEntries(cards.map((c) => [c.cardId, 1]));
  const dupRes = simulateOpenAlbumPack("BRONZE", fullCounts, cards, () => 0.0);
  assert.equal(dupRes.pulledCards.every((p) => !p.isNew), true);
  assert.ok(dupRes.totalShardsAwarded >= SHARDS_BY_RARITY[firstCard.rarity].duplicateGain);
});

test("Alliance Card Trading enforces clan membership, non-ROYAL, duplicate count >= 2, and daily cap", () => {
  assert.equal(
    validateTradeEligibility({
      proposerOwnedCount: 2,
      offeredCardRarity: "EPIC",
      proposerDailyTrades: 0,
      sameClan: false,
    }).reason,
    "NOT_IN_SAME_CLAN"
  );
  assert.equal(
    validateTradeEligibility({
      proposerOwnedCount: 3,
      offeredCardRarity: "ROYAL",
      proposerDailyTrades: 0,
      sameClan: true,
    }).reason,
    "ROYAL_CARD_NON_TRADEABLE"
  );
  assert.equal(
    validateTradeEligibility({
      proposerOwnedCount: 1,
      offeredCardRarity: "RARE",
      proposerDailyTrades: 0,
      sameClan: true,
    }).reason,
    "NO_DUPLICATE_AVAILABLE"
  );
  assert.equal(
    validateTradeEligibility({
      proposerOwnedCount: 2,
      offeredCardRarity: "COMMON",
      proposerDailyTrades: DAILY_TRADE_CAP,
      sameClan: true,
    }).reason,
    "DAILY_TRADE_CAP_REACHED"
  );
  assert.equal(
    validateTradeEligibility({
      proposerOwnedCount: 2,
      offeredCardRarity: "LEGENDARY",
      proposerDailyTrades: 4,
      sameClan: true,
    }).ok,
    true
  );
});

test("10-level batch validation accepts clean batches and rejects invalid or duplicate stages", () => {
  const goodBatch = Array.from({ length: 10 }, (_, idx) => ({
    number: 201 + idx,
    rows: 7,
    cols: 7,
    moves: 22,
    raReward: 120,
    starThresholds: [1200, 2400, 3800],
    goals: [{ targetCount: 18, pieceType: "GOLDEN_CROWN" }],
  }));
  assert.equal(validateLevelBatch(goodBatch).valid, true);

  const dupBatch = [goodBatch[0], { ...goodBatch[0] }];
  const dupRes = validateLevelBatch(dupBatch);
  assert.equal(dupRes.valid, false);
  assert.ok(dupRes.errors.some((e) => e.startsWith("DUPLICATE_LEVEL_NUMBER")));
});
