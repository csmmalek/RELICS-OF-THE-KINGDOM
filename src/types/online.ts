export type AccountStatus = 'ACTIVE' | 'VIP' | 'SUSPENDED';

export function safeParseAccountStatus(raw?: string | null): AccountStatus {
  if (raw === 'VIP' || raw === 'SUSPENDED' || raw === 'ACTIVE') return raw;
  return 'ACTIVE';
}

export type EventCategory = 'DAILY' | 'WEEKLY' | 'SEASONAL';

export function safeParseEventCategory(raw?: string | null): EventCategory {
  if (raw === 'WEEKLY' || raw === 'SEASONAL' || raw === 'DAILY') return raw;
  return 'DAILY';
}

export type EventGoalKind =
  | 'WIN_LEVELS'
  | 'COLLECT_STARS'
  | 'CLEAR_NIGHTMARES'
  | 'MATCH_PIECES';

export function safeParseEventGoalKind(raw?: string | null): EventGoalKind {
  if (
    raw === 'WIN_LEVELS' ||
    raw === 'COLLECT_STARS' ||
    raw === 'CLEAR_NIGHTMARES' ||
    raw === 'MATCH_PIECES'
  ) {
    return raw;
  }
  return 'WIN_LEVELS';
}

export type FriendshipStatus = 'PENDING' | 'ACCEPTED';

export function safeParseFriendshipStatus(raw?: string | null): FriendshipStatus {
  if (raw === 'ACCEPTED') return 'ACCEPTED';
  return 'PENDING';
}

export type AvatarUnlockKind =
  | 'DEFAULT'
  | 'REACH_LEVEL'
  | 'CLEAR_NIGHTMARES'
  | 'TOTAL_STARS';

export interface KingdomAvatar {
  id: string;
  imageUrl: string;
  unlockKind: AvatarUnlockKind;
  unlockTarget: number;
}

export interface TimestampLike {
  seconds: number;
  nanoseconds: number;
  toMillis?: () => number;
}

export interface CloudUserProfile {
  id: string;
  userId: string;
  displayName: string;
  equippedAvatarId: string;
  highestUnlockedLevel: number;
  coins: number;
  totalStars: number;
  bestScore: number;
  nightmaresCleared: number;
  totalPiecesMatched: number;
  totalSpecialsForged: number;
  totalObstaclesBroken: number;
  totalLevelsWon: number;
  dailyStreakDay: number;
  lastDailyClaimEpochDay: number;
  accountStatus: string;
  powerUps: Record<string, number>;
  levelStars: Record<string, number>;
  levelBestScores: Record<string, number>;
  relicLevels: Record<string, number>;
  equippedRelicIds: string[];
  unlockedAvatars: string[];
  claimedQuestIds: string[];
  claimedAchievementIds: string[];
  claimedEventIds: string[];
  skippedLevels: number[];
  clearedNightmares: string[];
  claimedMilestoneLevels?: number[];
  clanId?: string | null;
  clanName?: string | null;
  createdAt?: TimestampLike | null;
  updatedAt?: TimestampLike | null;
}

export interface PublicPlayerCard {
  id: string;
  userId: string;
  displayName: string;
  equippedAvatarId: string;
  totalStars: number;
  bestScore: number;
  highestUnlockedLevel: number;
  nightmaresCleared: number;
  accountStatus: string;
  publicVisible: boolean;
  clanId?: string | null;
  clanName?: string | null;
  createdAt?: TimestampLike | null;
  updatedAt?: TimestampLike | null;
}

export interface GameConfig {
  id: string;
  guestMaxLevel: number;
  globalCoinMultiplier: number;
  announcementAr: string;
  announcementEn: string;
  seasonTitleAr: string;
  seasonTitleEn: string;
  maintenanceMode: boolean;
  otaFeedUrl?: string;
  updatedAt?: TimestampLike | null;
}

export const DEFAULT_GAME_CONFIG: GameConfig = {
  id: 'gameSettings',
  guestMaxLevel: 2,
  globalCoinMultiplier: 1,
  announcementAr: '',
  announcementEn: '',
  seasonTitleAr: 'الموسم الأول: تاج النور',
  seasonTitleEn: 'Season 1: Crown of Light',
  maintenanceMode: false,
  otaFeedUrl: ''
};

export interface LiveEvent {
  id: string;
  titleAr: string;
  titleEn: string;
  descriptionAr: string;
  descriptionEn: string;
  category: string;
  goalKind: string;
  targetCount: number;
  rewardCoins: number;
  rewardPowerUp: string;
  activeFlag: boolean;
  scheduleLabel: string;
  createdAt?: TimestampLike | null;
  updatedAt?: TimestampLike | null;
}

export interface Friendship {
  id: string;
  requesterUid: string;
  recipientUid: string;
  memberUids: string[];
  requesterName: string;
  recipientName: string;
  requesterAvatarId: string;
  recipientAvatarId: string;
  status: string;
  createdAt?: TimestampLike | null;
  updatedAt?: TimestampLike | null;
}

export interface Clan {
  id: string;
  name: string;
  description: string;
  emblemId: string;
  ownerUid: string;
  memberUids: string[];
  memberCount: number;
  totalStars: number;
  openToJoin: boolean;
  createdAt?: TimestampLike | null;
  updatedAt?: TimestampLike | null;
}

export interface ChatMessage {
  id: string;
  senderUid: string;
  senderName: string;
  senderAvatarId: string;
  text: string;
  memberUids: string[];
  createdAt?: TimestampLike | null;
}

export type CloudUiState<T> =
  | { status: 'loading' }
  | { status: 'success'; data: T }
  | { status: 'error'; message: string };
