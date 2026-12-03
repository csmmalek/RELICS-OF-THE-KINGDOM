import { GameSettings, PlayerProfile } from '../types/game';

const PROFILE_STORAGE_KEY = 'relics_kingdom_profile_v1';
const SETTINGS_STORAGE_KEY = 'relics_kingdom_settings_v1';

export const DEFAULT_PROFILE: PlayerProfile = {
  highestUnlockedLevel: 1,
  levelStars: {},
  levelBestScores: {},
  skippedLevels: [],
  clearedNightmares: [],
  coins: 150,
  powerUps: {
    ROYAL_HAMMER: 2,
    SIEGE_BOMB: 1,
    LIGHTNING_SWORD: 1,
    KINGS_SEAL: 1
  },
  dailyStreakDay: 1,
  lastDailyClaimEpochDay: 0,
  totalPiecesMatched: 0,
  totalSpecialsForged: 0,
  totalObstaclesBroken: 0,
  totalLevelsWon: 0,
  claimedQuestIds: [],
  claimedAchievementIds: [],
  relicLevels: { relic_crown_regent: 1 },
  equippedRelicIds: ['relic_crown_regent'],
  displayName: 'بطل المملكة',
  equippedAvatarId: 'avatar_prince',
  unlockedAvatars: ['avatar_prince'],
  claimedEventIds: [],
  claimedMilestoneLevels: []
};

export const DEFAULT_SETTINGS: GameSettings = {
  masterVolume: 0.85,
  musicVolume: 0.7,
  sfxVolume: 0.9,
  musicEnabled: true,
  sfxEnabled: true,
  vibrationEnabled: true,
  language: 'ar',
  graphicsQuality: 'HIGH'
};

export function loadStoredProfile(): PlayerProfile {
  if (typeof window === 'undefined') return DEFAULT_PROFILE;
  try {
    const raw = window.localStorage.getItem(PROFILE_STORAGE_KEY);
    if (!raw) return DEFAULT_PROFILE;
    const parsed = JSON.parse(raw) as Partial<PlayerProfile>;
    return {
      ...DEFAULT_PROFILE,
      ...parsed,
      powerUps: {
        ...DEFAULT_PROFILE.powerUps,
        ...(parsed.powerUps ?? {})
      },
      levelStars: parsed.levelStars ?? {},
      levelBestScores: parsed.levelBestScores ?? {},
      skippedLevels: Array.isArray(parsed.skippedLevels) ? parsed.skippedLevels : [],
      clearedNightmares: Array.isArray(parsed.clearedNightmares) ? parsed.clearedNightmares : [],
      claimedQuestIds: Array.isArray(parsed.claimedQuestIds) ? parsed.claimedQuestIds : [],
      claimedAchievementIds: Array.isArray(parsed.claimedAchievementIds) ? parsed.claimedAchievementIds : [],
      relicLevels: parsed.relicLevels && Object.keys(parsed.relicLevels).length > 0
        ? parsed.relicLevels
        : DEFAULT_PROFILE.relicLevels,
      equippedRelicIds: Array.isArray(parsed.equippedRelicIds)
        ? parsed.equippedRelicIds
        : DEFAULT_PROFILE.equippedRelicIds,
      unlockedAvatars: Array.isArray(parsed.unlockedAvatars) && parsed.unlockedAvatars.length > 0
        ? parsed.unlockedAvatars
        : DEFAULT_PROFILE.unlockedAvatars,
      claimedEventIds: Array.isArray(parsed.claimedEventIds) ? parsed.claimedEventIds : [],
      claimedMilestoneLevels: Array.isArray(parsed.claimedMilestoneLevels)
        ? parsed.claimedMilestoneLevels.filter((n) => Number.isInteger(n))
        : []
    };
  } catch {
    return DEFAULT_PROFILE;
  }
}

export function saveStoredProfile(profile: PlayerProfile): void {
  if (typeof window === 'undefined') return;
  try {
    window.localStorage.setItem(PROFILE_STORAGE_KEY, JSON.stringify(profile));
  } catch {
    // ignore storage quota failure
  }
}

export function loadStoredSettings(): GameSettings {
  if (typeof window === 'undefined') return DEFAULT_SETTINGS;
  try {
    const raw = window.localStorage.getItem(SETTINGS_STORAGE_KEY);
    if (!raw) return DEFAULT_SETTINGS;
    const parsed = JSON.parse(raw) as Partial<GameSettings>;
    return {
      ...DEFAULT_SETTINGS,
      ...parsed
    };
  } catch {
    return DEFAULT_SETTINGS;
  }
}

export function saveStoredSettings(settings: GameSettings): void {
  if (typeof window === 'undefined') return;
  try {
    window.localStorage.setItem(SETTINGS_STORAGE_KEY, JSON.stringify(settings));
  } catch {
    // ignore
  }
}

export function resetStoredSettings(): GameSettings {
  saveStoredSettings(DEFAULT_SETTINGS);
  return DEFAULT_SETTINGS;
}
