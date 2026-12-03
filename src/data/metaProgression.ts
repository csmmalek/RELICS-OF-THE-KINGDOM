import {
  AchievementDefinition,
  getTotalStars,
  MilestoneReward,
  PlayerProfile,
  QuestDefinition
} from '../types/game';
import { MILESTONE_REWARDS, relicById, relicValueAtLevel } from './metaCatalog';

export interface EquippedRelicBuffs {
  extraMoves: number;
  scoreBoostPercent: number;
  coinBoostPercent: number;
  startingSpecials: number;
}

export function getQuestProgress(profile: PlayerProfile, quest: QuestDefinition): number {
  switch (quest.kind) {
    case 'MATCH_PIECES':
      return profile.totalPiecesMatched;
    case 'FORGE_SPECIALS':
      return profile.totalSpecialsForged;
    case 'BREAK_OBSTACLES':
      return profile.totalObstaclesBroken;
    case 'WIN_LEVELS':
      return profile.totalLevelsWon;
  }
}

export function getAchievementProgress(profile: PlayerProfile, achievement: AchievementDefinition): number {
  switch (achievement.kind) {
    case 'TOTAL_STARS':
      return getTotalStars(profile);
    case 'HIGHEST_LEVEL':
      return profile.highestUnlockedLevel;
    case 'RELICS_OWNED':
      return Object.keys(profile.relicLevels).length;
    case 'NIGHTMARES_CLEARED':
      return profile.clearedNightmares.length;
  }
}

export function isQuestClaimable(profile: PlayerProfile, quest: QuestDefinition): boolean {
  return !profile.claimedQuestIds.includes(quest.id) && getQuestProgress(profile, quest) >= quest.target;
}

export function isAchievementClaimable(profile: PlayerProfile, achievement: AchievementDefinition): boolean {
  return !profile.claimedAchievementIds.includes(achievement.id) &&
    getAchievementProgress(profile, achievement) >= achievement.target;
}

export function isMilestoneClaimable(profile: PlayerProfile, milestone: MilestoneReward): boolean {
  const levelBeaten =
    (profile.levelStars[milestone.level] ?? 0) > 0 ||
    profile.highestUnlockedLevel > milestone.level ||
    (milestone.level === 200 && (profile.levelStars[200] ?? 0) > 0);
  return levelBeaten && !profile.claimedMilestoneLevels.includes(milestone.level);
}

export function countClaimableMilestones(profile: PlayerProfile): number {
  return MILESTONE_REWARDS.filter((m) => isMilestoneClaimable(profile, m)).length;
}

export function computeEquippedRelicBuffs(profile: PlayerProfile): EquippedRelicBuffs {
  let extraMoves = 0;
  let scoreBoostPercent = 0;
  let coinBoostPercent = 0;
  let startingSpecials = 0;

  profile.equippedRelicIds.slice(0, 2).forEach((relicId) => {
    const def = relicById(relicId);
    const lv = profile.relicLevels[relicId];
    if (!def || !lv) return;
    const value = relicValueAtLevel(def, lv);
    switch (def.buffType) {
      case 'EXTRA_MOVES':
        extraMoves += value;
        break;
      case 'SCORE_BOOST_PERCENT':
        scoreBoostPercent += value;
        break;
      case 'COIN_BOOST_PERCENT':
        coinBoostPercent += value;
        break;
      case 'STARTING_SPECIAL':
        startingSpecials += value;
        break;
    }
  });

  return {
    extraMoves,
    scoreBoostPercent,
    coinBoostPercent,
    startingSpecials
  };
}

export function getCurrentEpochDay(): number {
  const now = new Date();
  const utcMid = Date.UTC(now.getFullYear(), now.getMonth(), now.getDate());
  return Math.floor(utcMid / 86_400_000);
}

export function isDailyRewardReady(profile: PlayerProfile, todayEpochDay: number): boolean {
  return todayEpochDay > profile.lastDailyClaimEpochDay;
}
