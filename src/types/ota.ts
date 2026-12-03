import {
  BoardShapeKind,
  GravityDirection,
  LevelGoal,
  MilestoneReward,
  NightmareScenario
} from './game';
import { LiveEvent } from './online';

export const APP_VERSION = '1.0.0';

export const DEFAULT_GITHUB_OWNER = 'csmmalek';
export const DEFAULT_GITHUB_REPO = 'RELICS-OF-THE-KINGDOM';
export const DEFAULT_GITHUB_BRANCH = 'main';
export const DEFAULT_GITHUB_PATH = 'public/live-content.json';

export const DEFAULT_GITHUB_OTA_URL =
  `https://raw.githubusercontent.com/${DEFAULT_GITHUB_OWNER}/${DEFAULT_GITHUB_REPO}/${DEFAULT_GITHUB_BRANCH}/${DEFAULT_GITHUB_PATH}`;

export interface RemoteChapterMeta {
  chapter: number;
  nameAr: string;
  nameEn: string;
}

export type RemoteObstaclePreset =
  | 'NONE'
  | 'ICE'
  | 'CRATES'
  | 'LOCKS'
  | 'ICE_AND_LOCKS'
  | 'STONES_AND_SEALS'
  | 'MONSTERS_AND_FIRE'
  | 'WATER_AND_CHESTS'
  | 'HAZARD_GAUNTLET';

export interface RemoteLevelSpec {
  number: number;
  chapter: number;
  nameAr?: string;
  nameEn?: string;
  rows?: number;
  cols?: number;
  shapeKind?: BoardShapeKind;
  gravityDirection?: GravityDirection;
  moves?: number;
  timeLimitSeconds?: number | null;
  nightmareScenario?: NightmareScenario | null;
  coinReward?: number;
  startingSpecials?: number;
  isTreasureRush?: boolean;
  isBossStage?: boolean;
  obstaclePreset?: RemoteObstaclePreset;
  obstacleCount?: number;
  goals?: LevelGoal[];
  starThresholds?: [number, number, number];
}

export interface RemoteAppUpdate {
  latestVersion: string;
  minRequiredVersion?: string;
  forceUpdate?: boolean;
  titleAr?: string;
  titleEn?: string;
  notesAr?: string;
  notesEn?: string;
  downloadUrl?: string;
}

export interface RemoteConfigOverride {
  guestMaxLevel?: number;
  globalCoinMultiplier?: number;
  announcementAr?: string;
  announcementEn?: string;
  seasonTitleAr?: string;
  seasonTitleEn?: string;
  maintenanceMode?: boolean;
}

export interface RemoteLiveContentPayload {
  schemaVersion: number;
  contentRevision: number;
  updatedAtIso?: string;
  appUpdate?: RemoteAppUpdate;
  liveConfigOverride?: RemoteConfigOverride;
  chapters?: RemoteChapterMeta[];
  levels?: RemoteLevelSpec[];
  events?: LiveEvent[];
  milestoneRewards?: MilestoneReward[];
}

export type OtaSyncPhase = 'idle' | 'syncing' | 'synced' | 'offline' | 'error';

export interface OtaClientState {
  phase: OtaSyncPhase;
  feedUrl: string;
  revision: number;
  lastSyncedAtMs: number | null;
  sourceLabel: 'github' | 'bundled' | 'cache' | 'none';
  errorMessage: string | null;
  appUpdate: RemoteAppUpdate | null;
  hasNewerAppVersion: boolean;
  remoteLevelsCount: number;
  remoteEventsCount: number;
}

export function compareSemver(a: string, b: string): number {
  const pa = a.replace(/^v/i, '').split('.').map((n) => parseInt(n, 10) || 0);
  const pb = b.replace(/^v/i, '').split('.').map((n) => parseInt(n, 10) || 0);
  const len = Math.max(pa.length, pb.length, 3);
  for (let i = 0; i < len; i++) {
    const da = pa[i] ?? 0;
    const db = pb[i] ?? 0;
    if (da > db) return 1;
    if (da < db) return -1;
  }
  return 0;
}

export function buildGitHubRawUrl(
  owner: string,
  repo: string,
  branch = 'main',
  path = 'public/live-content.json'
): string {
  const cleanOwner = owner.trim().replace(/^\/+|\/+$/g, '');
  const cleanRepo = repo.trim().replace(/^\/+|\/+$/g, '');
  const cleanBranch = branch.trim().replace(/^\/+|\/+$/g, '') || 'main';
  const cleanPath = path.trim().replace(/^\/+/, '') || 'public/live-content.json';
  return `https://raw.githubusercontent.com/${cleanOwner}/${cleanRepo}/${cleanBranch}/${cleanPath}`;
}
