import {
  AchievementDefinition,
  DailyRewardTier,
  KingdomRelicDefinition,
  MilestoneReward,
  QuestDefinition,
  RelicBuffType,
  ShopOffer
} from '../types/game';

export const RELIC_CATALOG: KingdomRelicDefinition[] = [
  { id: 'relic_crown_regent', iconPiece: 'GOLDEN_CROWN', unlockAtLevel: 1, buffType: 'SCORE_BOOST_PERCENT', baseValue: 10, restoreCostBase: 120 },
  { id: 'relic_frost_chalice', iconPiece: 'MAGIC_POTION', unlockAtLevel: 4, buffType: 'EXTRA_MOVES', baseValue: 1, restoreCostBase: 160 },
  { id: 'relic_golden_compass', iconPiece: 'ROYAL_SHIELD', unlockAtLevel: 8, buffType: 'COIN_BOOST_PERCENT', baseValue: 20, restoreCostBase: 170 },
  { id: 'relic_storm_blade', iconPiece: 'BATTLE_AXE', unlockAtLevel: 12, buffType: 'STARTING_SPECIAL', baseValue: 1, restoreCostBase: 210 },
  { id: 'relic_emerald_scepter', iconPiece: 'ROYAL_BANNER', unlockAtLevel: 16, buffType: 'SCORE_BOOST_PERCENT', baseValue: 20, restoreCostBase: 230 },
  { id: 'relic_iron_bastion', iconPiece: 'ROYAL_SHIELD', unlockAtLevel: 20, buffType: 'EXTRA_MOVES', baseValue: 2, restoreCostBase: 260 },
  { id: 'relic_astral_orb', iconPiece: 'MAGIC_POTION', unlockAtLevel: 24, buffType: 'COIN_BOOST_PERCENT', baseValue: 35, restoreCostBase: 290 },
  { id: 'relic_sun_diadem', iconPiece: 'ENERGY_FLAME', unlockAtLevel: 28, buffType: 'STARTING_SPECIAL', baseValue: 2, restoreCostBase: 340 },
  { id: 'relic_ruby_gauntlet', iconPiece: 'ENERGY_FLAME', unlockAtLevel: 45, buffType: 'SCORE_BOOST_PERCENT', baseValue: 35, restoreCostBase: 420 },
  { id: 'relic_sapphire_aegis', iconPiece: 'ROYAL_SHIELD', unlockAtLevel: 80, buffType: 'EXTRA_MOVES', baseValue: 3, restoreCostBase: 520 },
  { id: 'relic_galaxy_crown', iconPiece: 'GOLDEN_CROWN', unlockAtLevel: 125, buffType: 'COIN_BOOST_PERCENT', baseValue: 55, restoreCostBase: 640 },
  { id: 'relic_emperor_seal', iconPiece: 'MAGIC_POTION', unlockAtLevel: 175, buffType: 'STARTING_SPECIAL', baseValue: 3, restoreCostBase: 820 }
];

export function relicValueAtLevel(relic: KingdomRelicDefinition, level: number): number {
  const safe = Math.max(1, Math.min(3, level));
  switch (relic.buffType as RelicBuffType) {
    case 'EXTRA_MOVES':
      return relic.baseValue + (safe - 1);
    case 'SCORE_BOOST_PERCENT':
      return relic.baseValue + (safe - 1) * 10;
    case 'COIN_BOOST_PERCENT':
      return relic.baseValue + (safe - 1) * 15;
    case 'STARTING_SPECIAL':
      return Math.max(safe, relic.baseValue + (safe - 1));
  }
}

export function relicUpgradeCost(relic: KingdomRelicDefinition, currentLevel: number): number {
  return relic.restoreCostBase * currentLevel;
}

export function relicById(id: string): KingdomRelicDefinition | undefined {
  return RELIC_CATALOG.find((r) => r.id === id);
}

export const BASE_MILESTONE_REWARDS: MilestoneReward[] = [
  {
    level: 5,
    coins: 250,
    powerUps: { ROYAL_HAMMER: 1 },
    titleAr: 'كنز بوابة الحرس',
    titleEn: 'Guard Gate Vault'
  },
  {
    level: 10,
    coins: 400,
    powerUps: { SIEGE_BOMB: 1, ROYAL_HAMMER: 1 },
    titleAr: 'خزنة ساحة القلعة',
    titleEn: 'Courtyard Treasury'
  },
  {
    level: 15,
    coins: 500,
    powerUps: { LIGHTNING_SWORD: 1, SIEGE_BOMB: 1 },
    titleAr: 'صندوق برج الساحر',
    titleEn: 'Wizard Spire Chest'
  },
  {
    level: 20,
    coins: 650,
    powerUps: { KINGS_SEAL: 1, ROYAL_HAMMER: 1 },
    titleAr: 'كنز القمة السحرية',
    titleEn: 'Arcane Summit Cache'
  },
  {
    level: 30,
    coins: 900,
    powerUps: { KINGS_SEAL: 1, LIGHTNING_SWORD: 1, SIEGE_BOMB: 1 },
    titleAr: 'ذخيرة عرش الآثار',
    titleEn: 'Relic Throne Hoard'
  },
  {
    level: 40,
    coins: 1100,
    powerUps: { SIEGE_BOMB: 2, LIGHTNING_SWORD: 1 },
    titleAr: 'خزنة الفجر البلوري',
    titleEn: 'Crystal Dawn Vault'
  },
  {
    level: 50,
    coins: 1500,
    powerUps: { ROYAL_HAMMER: 2, SIEGE_BOMB: 2, KINGS_SEAL: 1 },
    titleAr: 'صندوق قلعة الزعيم ٥٠',
    titleEn: 'Citadel Boss 50 Trove'
  },
  {
    level: 60,
    coins: 1400,
    powerUps: { LIGHTNING_SWORD: 2, ROYAL_HAMMER: 2 },
    titleAr: 'كنز قاعات العاصفة',
    titleEn: 'Storm Hall Treasury'
  },
  {
    level: 75,
    coins: 1850,
    powerUps: { KINGS_SEAL: 2, SIEGE_BOMB: 2, LIGHTNING_SWORD: 1 },
    titleAr: 'تاج معبد اللهب ٧٥',
    titleEn: 'Flame Sanctum 75 Vault'
  },
  {
    level: 90,
    coins: 1700,
    powerUps: { ROYAL_HAMMER: 2, LIGHTNING_SWORD: 2 },
    titleAr: 'ذخيرة الهاوية المتجمدة',
    titleEn: 'Glacial Abyss Stash'
  },
  {
    level: 100,
    coins: 2500,
    powerUps: { ROYAL_HAMMER: 3, SIEGE_BOMB: 2, LIGHTNING_SWORD: 2, KINGS_SEAL: 2 },
    titleAr: 'خزنة المئوية الملكية',
    titleEn: 'Centennial Royal Vault'
  },
  {
    level: 120,
    coins: 2100,
    powerUps: { SIEGE_BOMB: 3, KINGS_SEAL: 1 },
    titleAr: 'صندوق أبراج المجرة',
    titleEn: 'Starlight Keep Chest'
  },
  {
    level: 140,
    coins: 2300,
    powerUps: { LIGHTNING_SWORD: 3, KINGS_SEAL: 2 },
    titleAr: 'كنز خزانة الياقوت',
    titleEn: 'Ruby Treasury Vault'
  },
  {
    level: 160,
    coins: 2600,
    powerUps: { ROYAL_HAMMER: 3, SIEGE_BOMB: 3, LIGHTNING_SWORD: 2 },
    titleAr: 'خزنة حراس العرش',
    titleEn: 'Throneguard Armory'
  },
  {
    level: 180,
    coins: 2900,
    powerUps: { KINGS_SEAL: 3, LIGHTNING_SWORD: 3 },
    titleAr: 'كنز القلعة السماوية',
    titleEn: 'Celestial Citadel Stash'
  },
  {
    level: 200,
    coins: 3500,
    powerUps: { ROYAL_HAMMER: 4, SIEGE_BOMB: 4, LIGHTNING_SWORD: 4, KINGS_SEAL: 3 },
    titleAr: 'التاج الإمبراطوري ٢٠٠',
    titleEn: 'Emperor 200 Grand Vault'
  }
];

export let MILESTONE_REWARDS: MilestoneReward[] = [...BASE_MILESTONE_REWARDS];

export function setDynamicMilestoneOverlay(extra: MilestoneReward[]): void {
  const map = new Map<number, MilestoneReward>();
  BASE_MILESTONE_REWARDS.forEach((m) => map.set(m.level, m));
  extra.forEach((m) => map.set(m.level, m));
  MILESTONE_REWARDS = Array.from(map.values()).sort((a, b) => a.level - b.level);
}

export const QUEST_CATALOG: QuestDefinition[] = [
  { id: 'q_match_80', kind: 'MATCH_PIECES', target: 80, coinReward: 90, powerUpReward: 'ROYAL_HAMMER' },
  { id: 'q_special_10', kind: 'FORGE_SPECIALS', target: 10, coinReward: 120, powerUpReward: 'LIGHTNING_SWORD' },
  { id: 'q_obs_20', kind: 'BREAK_OBSTACLES', target: 20, coinReward: 140, powerUpReward: 'SIEGE_BOMB' },
  { id: 'q_win_3', kind: 'WIN_LEVELS', target: 3, coinReward: 150, powerUpReward: 'KINGS_SEAL' },
  { id: 'q_match_250', kind: 'MATCH_PIECES', target: 250, coinReward: 220, powerUpReward: 'SIEGE_BOMB' },
  { id: 'q_obs_60', kind: 'BREAK_OBSTACLES', target: 60, coinReward: 280, powerUpReward: 'KINGS_SEAL' },
  { id: 'q_win_15', kind: 'WIN_LEVELS', target: 15, coinReward: 420, powerUpReward: 'LIGHTNING_SWORD' },
  { id: 'q_special_40', kind: 'FORGE_SPECIALS', target: 40, coinReward: 500, powerUpReward: 'KINGS_SEAL' },
  { id: 'q_match_800', kind: 'MATCH_PIECES', target: 800, coinReward: 650, powerUpReward: 'SIEGE_BOMB' }
];

export const ACHIEVEMENT_CATALOG: AchievementDefinition[] = [
  { id: 'ach_stars_15', kind: 'TOTAL_STARS', target: 15, coinReward: 150 },
  { id: 'ach_stars_45', kind: 'TOTAL_STARS', target: 45, coinReward: 350 },
  { id: 'ach_stars_150', kind: 'TOTAL_STARS', target: 150, coinReward: 700 },
  { id: 'ach_stars_300', kind: 'TOTAL_STARS', target: 300, coinReward: 1200 },
  { id: 'ach_stars_500', kind: 'TOTAL_STARS', target: 500, coinReward: 2200 },
  { id: 'ach_lvl_10', kind: 'HIGHEST_LEVEL', target: 11, coinReward: 200 },
  { id: 'ach_lvl_20', kind: 'HIGHEST_LEVEL', target: 21, coinReward: 320 },
  { id: 'ach_lvl_30', kind: 'HIGHEST_LEVEL', target: 30, coinReward: 500 },
  { id: 'ach_lvl_50', kind: 'HIGHEST_LEVEL', target: 51, coinReward: 750 },
  { id: 'ach_lvl_100', kind: 'HIGHEST_LEVEL', target: 101, coinReward: 1400 },
  { id: 'ach_lvl_150', kind: 'HIGHEST_LEVEL', target: 151, coinReward: 1900 },
  { id: 'ach_lvl_200', kind: 'HIGHEST_LEVEL', target: 200, coinReward: 2500 },
  { id: 'ach_nightmare_4', kind: 'NIGHTMARES_CLEARED', target: 4, coinReward: 340 },
  { id: 'ach_nightmare_12', kind: 'NIGHTMARES_CLEARED', target: 8, coinReward: 950 }
];

export const DAILY_REWARD_CATALOG: DailyRewardTier[] = [
  { day: 1, coins: 80 },
  { day: 2, coins: 120, powerUp: 'ROYAL_HAMMER' },
  { day: 3, coins: 170 },
  { day: 4, coins: 220, powerUp: 'SIEGE_BOMB' },
  { day: 5, coins: 280, powerUp: 'LIGHTNING_SWORD' },
  { day: 6, coins: 380 },
  { day: 7, coins: 600, powerUp: 'KINGS_SEAL' }
];

export const SHOP_OFFERS: ShopOffer[] = [
  { id: 'offer_hammer', powerUp: 'ROYAL_HAMMER', isBundle: false, quantity: 1, coinCost: 70 },
  { id: 'offer_bomb', powerUp: 'SIEGE_BOMB', isBundle: false, quantity: 1, coinCost: 100 },
  { id: 'offer_lightning', powerUp: 'LIGHTNING_SWORD', isBundle: false, quantity: 1, coinCost: 110 },
  { id: 'offer_seal', powerUp: 'KINGS_SEAL', isBundle: false, quantity: 1, coinCost: 150 },
  { id: 'offer_bundle', powerUp: null, isBundle: true, quantity: 1, coinCost: 340 },
  { id: 'offer_mega_bundle', powerUp: null, isBundle: true, quantity: 3, coinCost: 920 }
];

