export type GameLanguage = 'ar' | 'en';

export type PieceType =
  | 'ROYAL_SHIELD'
  | 'GOLDEN_CROWN'
  | 'BATTLE_AXE'
  | 'MAGIC_POTION'
  | 'ROYAL_BANNER'
  | 'ENERGY_FLAME';

export const ALL_PIECE_TYPES: PieceType[] = [
  'ROYAL_SHIELD',
  'GOLDEN_CROWN',
  'BATTLE_AXE',
  'MAGIC_POTION',
  'ROYAL_BANNER',
  'ENERGY_FLAME'
];

export type SpecialType =
  | 'NONE'
  | 'LIGHTNING_H'
  | 'LIGHTNING_V'
  | 'SIEGE_BOMB'
  | 'KINGS_SEAL';

export type GravityDirection = 'DOWN' | 'UP' | 'LEFT' | 'RIGHT';

export type BoardShapeKind =
  | 'RECTANGLE'
  | 'VERTICAL'
  | 'HORIZONTAL'
  | 'DIAMOND'
  | 'CROSS'
  | 'L_SHAPE'
  | 'T_SHAPE'
  | 'PORTAL_ISLANDS'
  | 'CITADEL_HOLED'
  | 'IRREGULAR'
  | 'TWIN_CHAMBERS'
  | 'ROYAL_CROWN'
  | 'OCTAGON_BASTION';

export type ObstacleType =
  | 'NONE'
  | 'ICE'
  | 'CRATE_1'
  | 'CRATE_2'
  | 'ROYAL_LOCK'
  | 'STONE_BARRIER'
  | 'MAGICAL_SEAL'
  | 'FIRE_CELL'
  | 'WATER_CELL'
  | 'MONSTER_BLOCKER'
  | 'MOVING_HAZARD';

export type ObstacleGoalKind =
  | 'ICE'
  | 'CRATE'
  | 'LOCK'
  | 'STONE'
  | 'SEAL'
  | 'MONSTER'
  | 'FIRE'
  | 'WATER'
  | 'CHEST'
  | 'SCORE';

export type NightmareScenario =
  | 'BURNING_CASTLE'
  | 'DRAGON_ATTACK'
  | 'RISING_WATER'
  | 'COLLAPSING_TOWER'
  | 'POISONOUS_TRAP'
  | 'LAVA_ESCAPE'
  | 'FROZEN_PRISON'
  | 'FALLING_STONES';

export const NIGHTMARE_SCENARIO_NUMBER: Record<NightmareScenario, number> = {
  BURNING_CASTLE: 1,
  DRAGON_ATTACK: 2,
  RISING_WATER: 3,
  COLLAPSING_TOWER: 4,
  POISONOUS_TRAP: 5,
  LAVA_ESCAPE: 6,
  FROZEN_PRISON: 7,
  FALLING_STONES: 8
};

export type PowerUpType =
  | 'ROYAL_HAMMER'
  | 'SIEGE_BOMB'
  | 'LIGHTNING_SWORD'
  | 'KINGS_SEAL';

export const ALL_POWERUP_TYPES: PowerUpType[] = [
  'ROYAL_HAMMER',
  'SIEGE_BOMB',
  'LIGHTNING_SWORD',
  'KINGS_SEAL'
];

export type GraphicsQuality = 'LOW' | 'MEDIUM' | 'HIGH';

export interface GridCoord {
  row: number;
  col: number;
}

export interface HintPair {
  a: GridCoord;
  b: GridCoord;
}

export interface BoardPiece {
  id: number;
  type: PieceType;
  special: SpecialType;
  isChest: boolean;
}

export interface LevelGoal {
  pieceType?: PieceType;
  obstacleKind?: ObstacleGoalKind;
  targetCount: number;
}

export interface LevelDefinition {
  number: number;
  chapter: number;
  rows: number;
  cols: number;
  shapeKind: BoardShapeKind;
  cellMask: boolean[][];
  gravityDirection: GravityDirection;
  portals: Record<string, GridCoord>;
  chestDropCoords: string[];
  initialChestCoords: string[];
  initialObstacles: Record<string, ObstacleType>;
  moves: number;
  timeLimitSeconds: number | null;
  nightmareScenario: NightmareScenario | null;
  starThresholds: [number, number, number];
  goals: LevelGoal[];
  coinReward: number;
  startingSpecials?: number;
  isTreasureRush?: boolean;
  isBossStage?: boolean;
}

export interface MilestoneReward {
  level: number;
  coins: number;
  powerUps: Partial<Record<PowerUpType, number>>;
  titleAr: string;
  titleEn: string;
}

export type RelicBuffType =
  | 'EXTRA_MOVES'
  | 'SCORE_BOOST_PERCENT'
  | 'COIN_BOOST_PERCENT'
  | 'STARTING_SPECIAL';

export interface KingdomRelicDefinition {
  id: string;
  iconPiece: PieceType;
  unlockAtLevel: number;
  buffType: RelicBuffType;
  baseValue: number;
  restoreCostBase: number;
}

export type QuestKind =
  | 'MATCH_PIECES'
  | 'FORGE_SPECIALS'
  | 'BREAK_OBSTACLES'
  | 'WIN_LEVELS';

export interface QuestDefinition {
  id: string;
  kind: QuestKind;
  target: number;
  coinReward: number;
  powerUpReward?: PowerUpType;
}

export type AchievementKind =
  | 'TOTAL_STARS'
  | 'HIGHEST_LEVEL'
  | 'RELICS_OWNED'
  | 'NIGHTMARES_CLEARED';

export interface AchievementDefinition {
  id: string;
  kind: AchievementKind;
  target: number;
  coinReward: number;
}

export interface DailyRewardTier {
  day: number;
  coins: number;
  powerUp?: PowerUpType;
}

export interface ShopOffer {
  id: string;
  powerUp: PowerUpType | null;
  isBundle: boolean;
  quantity: number;
  coinCost: number;
}

export type VfxKind =
  | 'SHATTER'
  | 'BOMB_BLAST'
  | 'LIGHTNING_ROW'
  | 'LIGHTNING_COL'
  | 'SEAL_SURGE'
  | 'COMBO_STARS'
  | 'ICE_SHATTER'
  | 'CRATE_BREAK'
  | 'PORTAL_WARP'
  | 'FIRE_EXTINGUISH';

export interface VfxEvent {
  id: number;
  kind: VfxKind;
  row: number;
  col: number;
  pieceType: PieceType;
  createdAtMs: number;
}

export interface GameSettings {
  masterVolume: number;
  musicVolume: number;
  sfxVolume: number;
  musicEnabled: boolean;
  sfxEnabled: boolean;
  vibrationEnabled: boolean;
  language: GameLanguage;
  graphicsQuality: GraphicsQuality;
}

export interface PlayerProfile {
  highestUnlockedLevel: number;
  levelStars: Record<number, number>;
  levelBestScores: Record<number, number>;
  skippedLevels: number[];
  clearedNightmares: NightmareScenario[];
  coins: number;
  powerUps: Record<PowerUpType, number>;
  dailyStreakDay: number;
  lastDailyClaimEpochDay: number;
  totalPiecesMatched: number;
  totalSpecialsForged: number;
  totalObstaclesBroken: number;
  totalLevelsWon: number;
  claimedQuestIds: string[];
  claimedAchievementIds: string[];
  relicLevels: Record<string, number>;
  equippedRelicIds: string[];
  displayName: string;
  equippedAvatarId: string;
  unlockedAvatars: string[];
  claimedEventIds: string[];
  claimedMilestoneLevels: number[];
}

export type ScreenRoute =
  | 'MAIN_MENU'
  | 'LEVEL_MAP'
  | 'NIGHTMARE_HUB'
  | 'GAMEPLAY'
  | 'ONLINE_HUB';

export type BoardPhase =
  | 'IDLE'
  | 'SWAPPING'
  | 'CHECKING_MATCHES'
  | 'EXPLODING'
  | 'FALLING'
  | 'CASCADING'
  | 'SETTLED'
  | 'VICTORY'
  | 'DEFEAT';

export interface ActiveLevelState {
  level: LevelDefinition;
  board: (BoardPiece | null)[][];
  obstacles: ObstacleType[][];
  movesLeft: number;
  timeLeftSeconds: number | null;
  dangerMeter: number;
  score: number;
  collectedPieceGoals: Partial<Record<PieceType, number>>;
  collectedObstacleGoals: Partial<Record<ObstacleGoalKind, number>>;
  selectedCell: GridCoord | null;
  activePowerUp: PowerUpType | null;
  hintPair: HintPair | null;
  phase: BoardPhase;
  comboCount: number;
  comboFever: number;
  feverActive: boolean;
  bannerCallout: string | null;
  failureReason: string | null;
  earnedStars: number;
  coinsEarned: number;
  bonusPowerUpEarned: PowerUpType | null;
  vfxEvents: VfxEvent[];
  scoreMultiplierPercent: number;
  coinBonusPercent: number;
  swappingCells: [GridCoord, GridCoord] | null;
  explodingCells: string[];
  newPieceIds: number[];
}

export function getTotalStars(profile: PlayerProfile): number {
  return Object.values(profile.levelStars).reduce((sum, v) => sum + (v || 0), 0);
}

export function getBestTotalScore(profile: PlayerProfile): number {
  return Object.values(profile.levelBestScores).reduce((sum, v) => sum + (v || 0), 0);
}

export function coordKey(row: number, col: number): string {
  return `${row},${col}`;
}

export function parseCoordKey(key: string): GridCoord {
  const [r, c] = key.split(',').map(Number);
  return { row: r, col: c };
}
