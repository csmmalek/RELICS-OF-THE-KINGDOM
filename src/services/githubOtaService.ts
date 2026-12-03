import {
  ALL_PIECE_TYPES,
  BoardShapeKind,
  GravityDirection,
  LevelGoal,
  MilestoneReward,
  NightmareScenario,
  ObstacleGoalKind,
  PieceType,
  PowerUpType
} from '../types/game';
import { LiveEvent, safeParseEventCategory, safeParseEventGoalKind } from '../types/online';
import {
  DEFAULT_GITHUB_OTA_URL,
  RemoteAppUpdate,
  RemoteChapterMeta,
  RemoteConfigOverride,
  RemoteLevelSpec,
  RemoteLiveContentPayload,
  RemoteObstaclePreset
} from '../types/ota';

const OTA_CACHE_KEY = 'relics_github_ota_cache_v1';
const OTA_URL_KEY = 'relics_github_ota_url_v1';
const OTA_SEEN_REV_KEY = 'relics_github_ota_seen_rev_v1';

const VALID_SHAPES = new Set<BoardShapeKind>([
  'RECTANGLE',
  'VERTICAL',
  'HORIZONTAL',
  'DIAMOND',
  'CROSS',
  'L_SHAPE',
  'T_SHAPE',
  'PORTAL_ISLANDS',
  'CITADEL_HOLED',
  'IRREGULAR',
  'TWIN_CHAMBERS',
  'ROYAL_CROWN',
  'OCTAGON_BASTION'
]);

const VALID_GRAVITIES = new Set<GravityDirection>(['DOWN', 'UP', 'LEFT', 'RIGHT']);

const VALID_NIGHTMARES = new Set<NightmareScenario>([
  'BURNING_CASTLE',
  'DRAGON_ATTACK',
  'RISING_WATER',
  'COLLAPSING_TOWER',
  'POISONOUS_TRAP',
  'LAVA_ESCAPE',
  'FROZEN_PRISON',
  'FALLING_STONES'
]);

const VALID_PRESETS = new Set<RemoteObstaclePreset>([
  'NONE',
  'ICE',
  'CRATES',
  'LOCKS',
  'ICE_AND_LOCKS',
  'STONES_AND_SEALS',
  'MONSTERS_AND_FIRE',
  'WATER_AND_CHESTS',
  'HAZARD_GAUNTLET'
]);

const VALID_OBS_GOALS = new Set<ObstacleGoalKind>([
  'ICE',
  'CRATE',
  'LOCK',
  'STONE',
  'SEAL',
  'MONSTER',
  'FIRE',
  'WATER',
  'CHEST',
  'SCORE'
]);

const VALID_PIECE_SET = new Set<PieceType>(ALL_PIECE_TYPES);
const VALID_POWERUPS = new Set<string>([
  'NONE',
  'ROYAL_HAMMER',
  'SIEGE_BOMB',
  'LIGHTNING_SWORD',
  'KINGS_SEAL'
]);

function clampInt(n: unknown, min: number, max: number, fallback: number): number {
  const num = Number(n);
  if (!Number.isFinite(num)) return fallback;
  return Math.max(min, Math.min(max, Math.round(num)));
}

function sanitizeGoal(raw: unknown): LevelGoal | null {
  if (!raw || typeof raw !== 'object') return null;
  const g = raw as Record<string, unknown>;
  const targetCount = clampInt(g.targetCount, 1, 999999, 12);
  if (typeof g.pieceType === 'string' && VALID_PIECE_SET.has(g.pieceType as PieceType)) {
    return { pieceType: g.pieceType as PieceType, targetCount };
  }
  if (typeof g.obstacleKind === 'string' && VALID_OBS_GOALS.has(g.obstacleKind as ObstacleGoalKind)) {
    return { obstacleKind: g.obstacleKind as ObstacleGoalKind, targetCount };
  }
  return null;
}

function sanitizeRemoteLevel(raw: unknown): RemoteLevelSpec | null {
  if (!raw || typeof raw !== 'object') return null;
  const r = raw as Record<string, unknown>;
  const number = clampInt(r.number, 1, 1000, 0);
  if (number < 1) return null;

  const chapter = clampInt(r.chapter, 1, 50, Math.ceil(number / 20));
  const rows = clampInt(r.rows, 6, 9, 9);
  const cols = clampInt(r.cols, 6, 9, 9);
  const shapeKind = VALID_SHAPES.has(r.shapeKind as BoardShapeKind)
    ? (r.shapeKind as BoardShapeKind)
    : 'RECTANGLE';
  const gravityDirection = VALID_GRAVITIES.has(r.gravityDirection as GravityDirection)
    ? (r.gravityDirection as GravityDirection)
    : 'DOWN';
  const nightmareScenario = VALID_NIGHTMARES.has(r.nightmareScenario as NightmareScenario)
    ? (r.nightmareScenario as NightmareScenario)
    : null;
  const obstaclePreset = VALID_PRESETS.has(r.obstaclePreset as RemoteObstaclePreset)
    ? (r.obstaclePreset as RemoteObstaclePreset)
    : 'ICE_AND_LOCKS';

  const goals = Array.isArray(r.goals)
    ? r.goals.map(sanitizeGoal).filter((g): g is LevelGoal => g !== null).slice(0, 4)
    : undefined;

  let starThresholds: [number, number, number] | undefined;
  if (Array.isArray(r.starThresholds) && r.starThresholds.length >= 3) {
    const s1 = clampInt(r.starThresholds[0], 500, 500000, 6000);
    const s2 = clampInt(r.starThresholds[1], s1 + 500, 750000, Math.round(s1 * 1.45));
    const s3 = clampInt(r.starThresholds[2], s2 + 500, 1000000, Math.round(s1 * 1.9));
    starThresholds = [s1, s2, s3];
  }

  return {
    number,
    chapter,
    nameAr: typeof r.nameAr === 'string' ? r.nameAr.slice(0, 80) : undefined,
    nameEn: typeof r.nameEn === 'string' ? r.nameEn.slice(0, 80) : undefined,
    rows,
    cols,
    shapeKind,
    gravityDirection,
    moves: clampInt(r.moves, 10, 60, 26),
    timeLimitSeconds:
      r.timeLimitSeconds === null || r.timeLimitSeconds === undefined
        ? nightmareScenario
          ? 125
          : null
        : clampInt(r.timeLimitSeconds, 30, 300, 125),
    nightmareScenario,
    coinReward: clampInt(r.coinReward, 50, 10000, 450),
    startingSpecials: clampInt(r.startingSpecials, 0, 6, 0),
    isTreasureRush: Boolean(r.isTreasureRush),
    isBossStage: Boolean(r.isBossStage),
    obstaclePreset,
    obstacleCount: clampInt(r.obstacleCount, 0, 24, 10),
    goals: goals && goals.length > 0 ? goals : undefined,
    starThresholds
  };
}

function sanitizeRemoteEvent(raw: unknown, idx: number): LiveEvent | null {
  if (!raw || typeof raw !== 'object') return null;
  const r = raw as Record<string, unknown>;
  const id = typeof r.id === 'string' && r.id.trim() ? r.id.trim().slice(0, 80) : `gh_evt_${idx + 1}`;
  const titleAr = typeof r.titleAr === 'string' ? r.titleAr.trim().slice(0, 80) : '';
  const titleEn = typeof r.titleEn === 'string' ? r.titleEn.trim().slice(0, 80) : '';
  if (!titleAr && !titleEn) return null;

  return {
    id,
    titleAr: titleAr || titleEn,
    titleEn: titleEn || titleAr,
    descriptionAr: typeof r.descriptionAr === 'string' ? r.descriptionAr.slice(0, 200) : '',
    descriptionEn: typeof r.descriptionEn === 'string' ? r.descriptionEn.slice(0, 200) : '',
    category: safeParseEventCategory(typeof r.category === 'string' ? r.category : 'WEEKLY'),
    goalKind: safeParseEventGoalKind(typeof r.goalKind === 'string' ? r.goalKind : 'WIN_LEVELS'),
    targetCount: clampInt(r.targetCount, 1, 100000, 5),
    rewardCoins: clampInt(r.rewardCoins, 0, 100000, 350),
    rewardPowerUp:
      typeof r.rewardPowerUp === 'string' && VALID_POWERUPS.has(r.rewardPowerUp)
        ? r.rewardPowerUp
        : 'ROYAL_HAMMER',
    activeFlag: r.activeFlag !== false,
    scheduleLabel:
      typeof r.scheduleLabel === 'string' && r.scheduleLabel.trim()
        ? r.scheduleLabel.slice(0, 60)
        : 'GITHUB LIVE'
  };
}

function sanitizeChapter(raw: unknown): RemoteChapterMeta | null {
  if (!raw || typeof raw !== 'object') return null;
  const r = raw as Record<string, unknown>;
  const chapter = clampInt(r.chapter, 1, 50, 0);
  if (chapter < 1) return null;
  const nameAr = typeof r.nameAr === 'string' ? r.nameAr.trim().slice(0, 80) : '';
  const nameEn = typeof r.nameEn === 'string' ? r.nameEn.trim().slice(0, 80) : '';
  if (!nameAr && !nameEn) return null;
  return {
    chapter,
    nameAr: nameAr || nameEn,
    nameEn: nameEn || nameAr
  };
}

function sanitizeMilestone(raw: unknown): MilestoneReward | null {
  if (!raw || typeof raw !== 'object') return null;
  const r = raw as Record<string, unknown>;
  const level = clampInt(r.level, 5, 1000, 0);
  if (level < 5) return null;
  const powerUps: Partial<Record<PowerUpType, number>> = {};
  if (r.powerUps && typeof r.powerUps === 'object') {
    (['ROYAL_HAMMER', 'SIEGE_BOMB', 'LIGHTNING_SWORD', 'KINGS_SEAL'] as PowerUpType[]).forEach(
      (pu) => {
        const val = clampInt((r.powerUps as Record<string, unknown>)[pu], 0, 10, 0);
        if (val > 0) powerUps[pu] = val;
      }
    );
  }
  return {
    level,
    coins: clampInt(r.coins, 50, 50000, 1000),
    powerUps,
    titleAr: typeof r.titleAr === 'string' ? r.titleAr.slice(0, 80) : `كنز المرحلة ${level}`,
    titleEn: typeof r.titleEn === 'string' ? r.titleEn.slice(0, 80) : `Level ${level} Vault`
  };
}

export function parseLiveContentPayload(raw: unknown): RemoteLiveContentPayload | null {
  if (!raw || typeof raw !== 'object') return null;
  const obj = raw as Record<string, unknown>;
  if (Number(obj.schemaVersion ?? 1) < 1) return null;

  let appUpdate: RemoteAppUpdate | undefined;
  if (obj.appUpdate && typeof obj.appUpdate === 'object') {
    const au = obj.appUpdate as Record<string, unknown>;
    if (typeof au.latestVersion === 'string' && au.latestVersion.trim()) {
      appUpdate = {
        latestVersion: au.latestVersion.trim().slice(0, 24),
        minRequiredVersion:
          typeof au.minRequiredVersion === 'string' ? au.minRequiredVersion.trim().slice(0, 24) : undefined,
        forceUpdate: Boolean(au.forceUpdate),
        titleAr: typeof au.titleAr === 'string' ? au.titleAr.slice(0, 80) : undefined,
        titleEn: typeof au.titleEn === 'string' ? au.titleEn.slice(0, 80) : undefined,
        notesAr: typeof au.notesAr === 'string' ? au.notesAr.slice(0, 320) : undefined,
        notesEn: typeof au.notesEn === 'string' ? au.notesEn.slice(0, 320) : undefined,
        downloadUrl:
          typeof au.downloadUrl === 'string' && /^https?:\/\//i.test(au.downloadUrl)
            ? au.downloadUrl.slice(0, 300)
            : undefined
      };
    }
  }

  let liveConfigOverride: RemoteConfigOverride | undefined;
  if (obj.liveConfigOverride && typeof obj.liveConfigOverride === 'object') {
    const cfg = obj.liveConfigOverride as Record<string, unknown>;
    liveConfigOverride = {
      guestMaxLevel:
        cfg.guestMaxLevel !== undefined ? clampInt(cfg.guestMaxLevel, 1, 1000, 2) : undefined,
      globalCoinMultiplier:
        cfg.globalCoinMultiplier !== undefined
          ? clampInt(cfg.globalCoinMultiplier, 1, 5, 1)
          : undefined,
      announcementAr:
        typeof cfg.announcementAr === 'string' ? cfg.announcementAr.slice(0, 180) : undefined,
      announcementEn:
        typeof cfg.announcementEn === 'string' ? cfg.announcementEn.slice(0, 180) : undefined,
      seasonTitleAr:
        typeof cfg.seasonTitleAr === 'string' ? cfg.seasonTitleAr.slice(0, 80) : undefined,
      seasonTitleEn:
        typeof cfg.seasonTitleEn === 'string' ? cfg.seasonTitleEn.slice(0, 80) : undefined,
      maintenanceMode:
        typeof cfg.maintenanceMode === 'boolean' ? cfg.maintenanceMode : undefined
    };
  }

  const chapters = Array.isArray(obj.chapters)
    ? obj.chapters.map(sanitizeChapter).filter((c): c is RemoteChapterMeta => c !== null)
    : [];

  const levels = Array.isArray(obj.levels)
    ? obj.levels.map(sanitizeRemoteLevel).filter((l): l is RemoteLevelSpec => l !== null)
    : [];

  const events = Array.isArray(obj.events)
    ? obj.events
        .map((e, i) => sanitizeRemoteEvent(e, i))
        .filter((e): e is LiveEvent => e !== null)
    : [];

  const milestoneRewards = Array.isArray(obj.milestoneRewards)
    ? obj.milestoneRewards
        .map(sanitizeMilestone)
        .filter((m): m is MilestoneReward => m !== null)
    : [];

  return {
    schemaVersion: clampInt(obj.schemaVersion, 1, 10, 1),
    contentRevision: clampInt(obj.contentRevision, 0, 9999999999, 1),
    updatedAtIso: typeof obj.updatedAtIso === 'string' ? obj.updatedAtIso.slice(0, 40) : undefined,
    appUpdate,
    liveConfigOverride,
    chapters,
    levels,
    events,
    milestoneRewards
  };
}

export function loadSavedGitHubOtaUrl(): string {
  if (typeof window === 'undefined') return DEFAULT_GITHUB_OTA_URL;
  try {
    const saved = window.localStorage.getItem(OTA_URL_KEY);
    if (saved && /^https?:\/\//i.test(saved.trim())) {
      return saved.trim();
    }
  } catch {
    // ignore
  }
  return DEFAULT_GITHUB_OTA_URL;
}

export function saveGitHubOtaUrl(url: string): string {
  const clean = url.trim();
  const safe = /^https?:\/\//i.test(clean) ? clean : DEFAULT_GITHUB_OTA_URL;
  if (typeof window !== 'undefined') {
    try {
      window.localStorage.setItem(OTA_URL_KEY, safe);
    } catch {
      // ignore
    }
  }
  return safe;
}

export function loadCachedOtaPayload(): RemoteLiveContentPayload | null {
  if (typeof window === 'undefined') return null;
  try {
    const raw = window.localStorage.getItem(OTA_CACHE_KEY);
    if (!raw) return null;
    return parseLiveContentPayload(JSON.parse(raw));
  } catch {
    return null;
  }
}

export function saveCachedOtaPayload(payload: RemoteLiveContentPayload): void {
  if (typeof window === 'undefined') return;
  try {
    window.localStorage.setItem(OTA_CACHE_KEY, JSON.stringify(payload));
  } catch {
    // ignore
  }
}

export function loadLastSeenOtaRevision(): number {
  if (typeof window === 'undefined') return 0;
  try {
    return Number(window.localStorage.getItem(OTA_SEEN_REV_KEY) ?? '0') || 0;
  } catch {
    return 0;
  }
}

export function saveLastSeenOtaRevision(rev: number): void {
  if (typeof window === 'undefined') return;
  try {
    window.localStorage.setItem(OTA_SEEN_REV_KEY, String(rev));
  } catch {
    // ignore
  }
}

async function fetchJsonWithTimeout(url: string, timeoutMs = 7500): Promise<unknown> {
  const controller = new AbortController();
  const timer = window.setTimeout(() => controller.abort(), timeoutMs);
  try {
    const sep = url.includes('?') ? '&' : '?';
    const busted = `${url}${sep}_cb=${Math.floor(Date.now() / 15000)}`;
    const res = await fetch(busted, {
      method: 'GET',
      cache: 'no-store',
      signal: controller.signal
    });
    if (!res.ok) {
      throw new Error(`HTTP ${res.status}`);
    }
    return await res.json();
  } finally {
    window.clearTimeout(timer);
  }
}

export async function fetchLiveContentFromGitHub(
  preferredUrl: string
): Promise<{
  payload: RemoteLiveContentPayload;
  source: 'github' | 'bundled';
}> {
  const cleanUrl = preferredUrl.trim() || DEFAULT_GITHUB_OTA_URL;
  let lastError: unknown = null;

  try {
    const raw = await fetchJsonWithTimeout(cleanUrl);
    const parsed = parseLiveContentPayload(raw);
    if (parsed) {
      saveCachedOtaPayload(parsed);
      return { payload: parsed, source: 'github' };
    }
  } catch (err) {
    lastError = err;
  }

  // Fallback to bundled ./live-content.json on app origin if GitHub repo file isn't published yet
  try {
    const bundledRaw = await fetchJsonWithTimeout('/live-content.json', 4000);
    const parsedBundled = parseLiveContentPayload(bundledRaw);
    if (parsedBundled) {
      saveCachedOtaPayload(parsedBundled);
      return { payload: parsedBundled, source: 'bundled' };
    }
  } catch (bundledErr) {
    lastError = lastError ?? bundledErr;
  }

  throw lastError instanceof Error ? lastError : new Error('Failed to sync live content');
}
