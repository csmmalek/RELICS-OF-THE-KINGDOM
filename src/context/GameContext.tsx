import React, {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useRef,
  useState
} from 'react';
import { User } from 'firebase/auth';
import { computeUnlockedAvatars } from '../data/avatarCatalog';
import { isNightmareLevel, LEVEL_CATALOG, levelByNumber } from '../data/levelCatalog';
import {
  ACHIEVEMENT_CATALOG,
  DAILY_REWARD_CATALOG,
  MILESTONE_REWARDS,
  QUEST_CATALOG,
  RELIC_CATALOG,
  relicById,
  relicUpgradeCost
} from '../data/metaCatalog';
import {
  computeEquippedRelicBuffs,
  countClaimableMilestones,
  getCurrentEpochDay,
  isAchievementClaimable,
  isDailyRewardReady,
  isMilestoneClaimable,
  isQuestClaimable
} from '../data/metaProgression';
import {
  analyzeMatches,
  applyGravityAndRefill,
  applyObstacleDamage,
  area3x3,
  areAdjacent,
  canSwapCell,
  createInitialObstacles,
  expandSpecialChains,
  findFirstValidHint,
  generateInitialBoard,
  hasValidMoves,
  isInsideMask,
  isSolidBlocker,
  newPiece,
  reshuffleBoard,
  resolveSpecialSwap,
  shiftMovingHazards,
  spreadFireIfNeeded,
  swapPieces
} from '../engine/match3Logic';
import {
  isDeveloperUser,
  signInWithGooglePopup,
  signOutUser,
  subscribeAuthState
} from '../firebase/authHelper';
import { testConnection } from '../firebase/firebaseClient';
import {
  acceptFriendRequest,
  adminDeleteEvent,
  adminSaveConfig,
  adminSeedDefaultEvents,
  adminUpdatePlayerAccount,
  adminUpsertEvent,
  createClan,
  joinClan,
  leaveClan,
  removeFriendship,
  sendClanMessage,
  sendFriendMessage,
  sendFriendRequest,
  subscribeActiveEvents,
  subscribeAllEventsAdmin,
  subscribeAllUsersAdmin,
  subscribeClanMessages,
  subscribeFriendMessages,
  subscribeGameConfig,
  subscribeMyClans,
  subscribeMyFriendships,
  subscribeMyUserProfile,
  subscribeOpenClans,
  subscribePublicLeaderboard,
  syncProfileToCloud,
  updateIdentity
} from '../firebase/repository';
import { GameStrings, stringsFor } from '../i18n/gameStrings';
import { haptics } from '../services/haptics';
import { soundEngine } from '../services/soundEngine';
import {
  loadStoredProfile,
  loadStoredSettings,
  resetStoredSettings,
  saveStoredProfile,
  saveStoredSettings
} from '../services/storage';
import {
  ActiveLevelState,
  ALL_PIECE_TYPES,
  ALL_POWERUP_TYPES,
  BoardPiece,
  coordKey,
  GameSettings,
  getBestTotalScore,
  getTotalStars,
  GridCoord,
  LevelDefinition,
  LevelGoal,
  NightmareScenario,
  ObstacleGoalKind,
  ObstacleType,
  PieceType,
  PlayerProfile,
  PowerUpType,
  ScreenRoute,
  ShopOffer,
  VfxEvent,
  VfxKind
} from '../types/game';
import {
  AccountStatus,
  ChatMessage,
  Clan,
  CloudUiState,
  CloudUserProfile,
  DEFAULT_GAME_CONFIG,
  Friendship,
  GameConfig,
  LiveEvent,
  PublicPlayerCard,
  safeParseAccountStatus,
  safeParseEventGoalKind
} from '../types/online';

export interface BoardImpactEvent {
  id: number;
  trauma: number;
  scorePopup?: {
    row: number;
    col: number;
    amount: number;
    color?: string;
  };
}

interface GameContextValue {
  route: ScreenRoute;
  profile: PlayerProfile;
  settings: GameSettings;
  strings: GameStrings;
  activeLevel: ActiveLevelState | null;
  boardImpact: BoardImpactEvent | null;
  levelPreviewTarget: LevelDefinition | null;
  // Dialog flags
  showSettingsDialog: boolean;
  showPauseDialog: boolean;
  showExitConfirmDialog: boolean;
  showRestartConfirmDialog: boolean;
  showShopDialog: boolean;
  showDailyDialog: boolean;
  showQuestsDialog: boolean;
  showRelicHallDialog: boolean;
  showMilestoneVaultDialog: boolean;
  showAuthPromptDialog: boolean;
  showAvatarPickerDialog: boolean;
  showDevConsoleDialog: boolean;
  // Auth & remote state
  currentUser: User | null;
  isSignedIn: boolean;
  isDeveloper: boolean;
  isSigningIn: boolean;
  authErrorMessage: string | null;
  remoteConfig: GameConfig;
  guestMaxLevel: number;
  globalCoinMultiplier: number;
  announcementText: string;
  accountStatus: AccountStatus;
  isDailyReady: boolean;
  claimableTasksCount: number;
  claimableMilestonesCount: number;
  // Cloud social data
  leaderboardState: CloudUiState<PublicPlayerCard[]>;
  activeEventsState: CloudUiState<LiveEvent[]>;
  friendshipsState: CloudUiState<Friendship[]>;
  openClansState: CloudUiState<Clan[]>;
  myClansState: CloudUiState<Clan[]>;
  friendMessagesState: CloudUiState<ChatMessage[]>;
  clanMessagesState: CloudUiState<ChatMessage[]>;
  adminUsersState: CloudUiState<CloudUserProfile[]>;
  adminEventsState: CloudUiState<LiveEvent[]>;
  selectedFriendChatId: string | null;
  selectedClanId: string | null;
  onlineStatusBanner: string | null;
  // Actions
  playUiClick: () => void;
  openLevelMap: () => void;
  openNightmareHub: () => void;
  openOnlineHub: () => void;
  navigateToMainMenuDirect: () => void;
  openLevelPreview: (level: LevelDefinition) => void;
  dismissLevelPreview: () => void;
  startLevel: (levelNumber: number) => void;
  skipNightmareLevel: (levelNumber: number) => void;
  openSettings: () => void;
  closeSettings: () => void;
  openPause: () => void;
  closePause: () => void;
  requestExitLevel: () => void;
  dismissExitConfirm: () => void;
  requestRestartLevel: () => void;
  dismissRestartConfirm: () => void;
  confirmRestartLevel: () => void;
  openShop: () => void;
  closeShop: () => void;
  openDaily: () => void;
  closeDaily: () => void;
  openQuests: () => void;
  closeQuests: () => void;
  openRelicHall: () => void;
  closeRelicHall: () => void;
  openMilestoneVault: () => void;
  closeMilestoneVault: () => void;
  openAuthPrompt: () => void;
  dismissAuthPrompt: () => void;
  openAvatarPicker: () => void;
  closeAvatarPicker: () => void;
  openDevConsole: () => void;
  closeDevConsole: () => void;
  toggleQuickSound: () => void;
  updateSettings: (updater: (prev: GameSettings) => GameSettings) => void;
  playSettingsToggleSfx: () => void;
  resetSettings: () => void;
  selectPowerUp: (type: PowerUpType) => void;
  onTileTapped: (coord: GridCoord) => void;
  onSwipeSwap: (from: GridCoord, to: GridCoord) => void;
  buyShopOffer: (offer: ShopOffer) => void;
  claimDailyReward: () => void;
  claimQuest: (questId: string) => void;
  claimAchievement: (achievementId: string) => void;
  claimMilestoneReward: (levelNumber: number) => void;
  upgradeOrRestoreRelic: (relicId: string) => void;
  toggleEquipRelic: (relicId: string) => void;
  claimLiveEvent: (event: LiveEvent) => void;
  selectAvatarAndName: (avatarId: string, displayName: string) => void;
  triggerGoogleSignIn: () => Promise<void>;
  triggerSignOut: () => Promise<void>;
  // Social & Admin Actions
  selectFriendChat: (chatId: string | null) => void;
  selectClanChat: (clanId: string | null) => void;
  clearOnlineStatusBanner: () => void;
  sendFriendRequestAction: (myCard: PublicPlayerCard, target: PublicPlayerCard) => Promise<void>;
  acceptFriendRequestAction: (friendshipId: string) => Promise<void>;
  removeFriendshipAction: (friendshipId: string) => Promise<void>;
  sendFriendMessageAction: (chatId: string, myCard: PublicPlayerCard, memberUids: string[], text: string) => Promise<boolean>;
  createClanAction: (myCard: PublicPlayerCard, name: string, desc: string, emblemId: string) => Promise<boolean>;
  joinClanAction: (clan: Clan, myCard: PublicPlayerCard) => Promise<void>;
  leaveClanAction: (clan: Clan, myCard: PublicPlayerCard) => Promise<void>;
  sendClanMessageAction: (clanId: string, myCard: PublicPlayerCard, memberUids: string[], text: string) => Promise<boolean>;
  adminSaveConfigAction: (config: GameConfig, successMsg: string) => Promise<void>;
  adminUpsertEventAction: (event: LiveEvent, successMsg: string) => Promise<void>;
  adminDeleteEventAction: (eventId: string) => Promise<void>;
  adminSeedEventsAction: (successMsg: string) => Promise<void>;
  adminUpdatePlayerAction: (
    targetUser: CloudUserProfile,
    coins: number,
    highestLevel: number,
    status: AccountStatus,
    powerUpGift: number,
    successMsg: string
  ) => Promise<void>;
}

const GameContext = createContext<GameContextValue | null>(null);

function delay(ms: number): Promise<void> {
  return new Promise((resolve) => window.setTimeout(resolve, ms));
}

function isGoalMet(
  goal: LevelGoal,
  score: number,
  pieces: Partial<Record<PieceType, number>>,
  obstacles: Partial<Record<ObstacleGoalKind, number>>
): boolean {
  if (goal.pieceType) return (pieces[goal.pieceType] ?? 0) >= goal.targetCount;
  if (goal.obstacleKind === 'SCORE') return score >= goal.targetCount;
  if (goal.obstacleKind) return (obstacles[goal.obstacleKind] ?? 0) >= goal.targetCount;
  return true;
}

function unlockRelicsForProgress(
  existing: Record<string, number>,
  unlockedLevel: number
): Record<string, number> {
  const next = { ...existing };
  RELIC_CATALOG.forEach((relic) => {
    if (unlockedLevel >= relic.unlockAtLevel && next[relic.id] === undefined) {
      next[relic.id] = 1;
    }
  });
  return next;
}

function profileSyncSignature(p: PlayerProfile): string {
  const pu = ALL_POWERUP_TYPES.map((k) => `${k}:${p.powerUps[k] ?? 0}`).join(',');
  return [
    p.displayName,
    p.equippedAvatarId,
    p.highestUnlockedLevel,
    p.coins,
    getTotalStars(p),
    getBestTotalScore(p),
    p.clearedNightmares.length,
    p.totalLevelsWon,
    p.claimedEventIds.length,
    p.claimedMilestoneLevels.length,
    pu
  ].join('|');
}

function cloudSyncSignature(c: CloudUserProfile): string {
  const pu = ALL_POWERUP_TYPES.map((k) => `${k}:${c.powerUps?.[k] ?? 0}`).join(',');
  return [
    c.displayName,
    c.equippedAvatarId,
    c.highestUnlockedLevel,
    c.coins,
    c.totalStars,
    c.bestScore,
    c.nightmaresCleared,
    c.totalLevelsWon,
    c.claimedEventIds?.length ?? 0,
    c.claimedMilestoneLevels?.length ?? 0,
    pu
  ].join('|');
}

function cloudStamp(c: CloudUserProfile): string {
  const ts = c.updatedAt ? `${c.updatedAt.seconds ?? 0}.${c.updatedAt.nanoseconds ?? 0}` : 'none';
  return `${cloudSyncSignature(c)}|${safeParseAccountStatus(c.accountStatus)}|${ts}`;
}

const VALID_NIGHTMARE_SET = new Set<string>([
  'BURNING_CASTLE',
  'DRAGON_ATTACK',
  'RISING_WATER',
  'COLLAPSING_TOWER',
  'POISONOUS_TRAP',
  'LAVA_ESCAPE',
  'FROZEN_PRISON',
  'FALLING_STONES'
]);

export const GameProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [route, setRoute] = useState<ScreenRoute>('MAIN_MENU');
  const [profile, setProfile] = useState<PlayerProfile>(() => loadStoredProfile());
  const [settings, setSettings] = useState<GameSettings>(() => loadStoredSettings());
  const [activeLevel, setActiveLevel] = useState<ActiveLevelState | null>(null);
  const [boardImpact, setBoardImpact] = useState<BoardImpactEvent | null>(null);
  const [levelPreviewTarget, setLevelPreviewTarget] = useState<LevelDefinition | null>(null);

  // Dialogs
  const [showSettingsDialog, setShowSettingsDialog] = useState(false);
  const [showPauseDialog, setShowPauseDialog] = useState(false);
  const [showExitConfirmDialog, setShowExitConfirmDialog] = useState(false);
  const [showRestartConfirmDialog, setShowRestartConfirmDialog] = useState(false);
  const [showShopDialog, setShowShopDialog] = useState(false);
  const [showDailyDialog, setShowDailyDialog] = useState(false);
  const [showQuestsDialog, setShowQuestsDialog] = useState(false);
  const [showRelicHallDialog, setShowRelicHallDialog] = useState(false);
  const [showMilestoneVaultDialog, setShowMilestoneVaultDialog] = useState(false);
  const [showAuthPromptDialog, setShowAuthPromptDialog] = useState(false);
  const [showAvatarPickerDialog, setShowAvatarPickerDialog] = useState(false);
  const [showDevConsoleDialog, setShowDevConsoleDialog] = useState(false);

  // Auth & cloud state
  const [currentUser, setCurrentUser] = useState<User | null>(null);
  const [isSigningIn, setIsSigningIn] = useState(false);
  const [authErrorMessage, setAuthErrorMessage] = useState<string | null>(null);
  const [remoteConfig, setRemoteConfig] = useState<GameConfig>(DEFAULT_GAME_CONFIG);
  const [accountStatus, setAccountStatus] = useState<AccountStatus>('ACTIVE');

  const [leaderboardState, setLeaderboardState] = useState<CloudUiState<PublicPlayerCard[]>>({
    status: 'loading'
  });
  const [activeEventsState, setActiveEventsState] = useState<CloudUiState<LiveEvent[]>>({
    status: 'loading'
  });
  const [friendshipsState, setFriendshipsState] = useState<CloudUiState<Friendship[]>>({
    status: 'loading'
  });
  const [openClansState, setOpenClansState] = useState<CloudUiState<Clan[]>>({
    status: 'loading'
  });
  const [myClansState, setMyClansState] = useState<CloudUiState<Clan[]>>({ status: 'loading' });
  const [friendMessagesState, setFriendMessagesState] = useState<CloudUiState<ChatMessage[]>>({
    status: 'success',
    data: []
  });
  const [clanMessagesState, setClanMessagesState] = useState<CloudUiState<ChatMessage[]>>({
    status: 'success',
    data: []
  });
  const [adminUsersState, setAdminUsersState] = useState<CloudUiState<CloudUserProfile[]>>({
    status: 'success',
    data: []
  });
  const [adminEventsState, setAdminEventsState] = useState<CloudUiState<LiveEvent[]>>({
    status: 'success',
    data: []
  });

  const [selectedFriendChatId, setSelectedFriendChatId] = useState<string | null>(null);
  const [selectedClanId, setSelectedClanId] = useState<string | null>(null);
  const [onlineStatusBanner, setOnlineStatusBanner] = useState<string | null>(null);

  // Refs for cancellation-safe async state machine & timers
  const profileRef = useRef(profile);
  profileRef.current = profile;
  const settingsRef = useRef(settings);
  settingsRef.current = settings;
  const activeLevelRef = useRef(activeLevel);
  activeLevelRef.current = activeLevel;
  const remoteConfigRef = useRef(remoteConfig);
  remoteConfigRef.current = remoteConfig;
  const routeRef = useRef(route);
  routeRef.current = route;
  const isPausedOverlayRef = useRef(false);
  isPausedOverlayRef.current =
    showPauseDialog || showSettingsDialog || showExitConfirmDialog || showRestartConfirmDialog;

  const sessionIdRef = useRef(1);
  const vfxIdRef = useRef(1);
  const impactIdRef = useRef(1);
  const movesTakenRef = useRef(0);
  const hintTimerRef = useRef<number | null>(null);
  const nightmareTimerRef = useRef<number | null>(null);

  // Cloud sync bookkeeping per signed-in uid
  const initialSyncSettledRef = useRef(false);
  const [initialSyncSettled, setInitialSyncSettled] = useState(false);
  const lastCloudStampRef = useRef<string | null>(null);
  const lastPushedSignatureRef = useRef<string | null>(null);
  const lastCloudSignatureRef = useRef<string | null>(null);

  const isSignedIn = currentUser !== null;
  const isDeveloper = isDeveloperUser(currentUser);
  const strings = useMemo(() => stringsFor(settings.language), [settings.language]);
  const guestMaxLevel = Math.max(1, Math.min(LEVEL_CATALOG.length, remoteConfig.guestMaxLevel || 2));
  const globalCoinMultiplier = Math.max(1, Math.min(5, remoteConfig.globalCoinMultiplier || 1));
  const announcementText =
    settings.language === 'ar' ? remoteConfig.announcementAr : remoteConfig.announcementEn;

  const updateAndSaveProfile = useCallback((updater: (prev: PlayerProfile) => PlayerProfile) => {
    setProfile((prev) => {
      const next = updater(prev);
      saveStoredProfile(next);
      return next;
    });
  }, []);

  const updateSettings = useCallback((updater: (prev: GameSettings) => GameSettings) => {
    setSettings((prev) => {
      const next = updater(prev);
      saveStoredSettings(next);
      return next;
    });
  }, []);

  // Sync audio & haptics & HTML dir/lang with settings
  useEffect(() => {
    soundEngine.updateAudioConfig({
      master: settings.masterVolume,
      music: settings.musicVolume,
      sfx: settings.sfxVolume,
      musicOn: settings.musicEnabled,
      sfxOn: settings.sfxEnabled
    });
    haptics.enabled = settings.vibrationEnabled;
    if (typeof document !== 'undefined') {
      document.documentElement.lang = settings.language === 'ar' ? 'ar' : 'en';
      document.documentElement.dir = settings.language === 'ar' ? 'rtl' : 'ltr';
    }
  }, [settings]);

  // Boot connection check + audio gesture listener
  useEffect(() => {
    void testConnection();
    const cleanupAudio = soundEngine.initGestureListeners();
    const unsubAuth = subscribeAuthState((user) => {
      setCurrentUser(user);
      if (user) {
        setShowAuthPromptDialog(false);
        setAuthErrorMessage(null);
      } else {
        setAccountStatus('ACTIVE');
        setShowDevConsoleDialog(false);
        setSelectedFriendChatId(null);
        setSelectedClanId(null);
        if (routeRef.current === 'ONLINE_HUB') {
          setRoute('MAIN_MENU');
        }
      }
    });
    return () => {
      cleanupAudio();
      unsubAuth();
    };
  }, []);

  const mergeFromCloudSnapshot = useCallback(
    (cloud: CloudUserProfile, forceRemoteEconomy = false) => {
      setAccountStatus(safeParseAccountStatus(cloud.accountStatus));
      updateAndSaveProfile((cur) => {
        const mergedStars: Record<number, number> = { ...cur.levelStars };
        Object.entries(cloud.levelStars ?? {}).forEach(([k, v]) => {
          const lvl = Number(k);
          if (Number.isInteger(lvl) && lvl > 0) {
            mergedStars[lvl] = Math.max(mergedStars[lvl] ?? 0, Number(v) || 0);
          }
        });

        const mergedScores: Record<number, number> = { ...cur.levelBestScores };
        Object.entries(cloud.levelBestScores ?? {}).forEach(([k, v]) => {
          const lvl = Number(k);
          if (Number.isInteger(lvl) && lvl > 0) {
            mergedScores[lvl] = Math.max(mergedScores[lvl] ?? 0, Number(v) || 0);
          }
        });

        const mergedRelics: Record<string, number> = { ...cur.relicLevels };
        Object.entries(cloud.relicLevels ?? {}).forEach(([k, v]) => {
          const clamped = Math.max(1, Math.min(3, Number(v) || 1));
          mergedRelics[k] = Math.max(mergedRelics[k] ?? 0, clamped);
        });

        const mergedNightmares = Array.from(
          new Set<NightmareScenario>([
            ...cur.clearedNightmares,
            ...((cloud.clearedNightmares ?? []).filter((n) =>
              VALID_NIGHTMARE_SET.has(n)
            ) as NightmareScenario[])
          ])
        );

        const mergedPowerUps: Record<PowerUpType, number> = { ...cur.powerUps };
        ALL_POWERUP_TYPES.forEach((pu) => {
          const cv = Math.max(0, Number(cloud.powerUps?.[pu] ?? 0));
          const lv = Math.max(0, cur.powerUps[pu] ?? 0);
          mergedPowerUps[pu] = forceRemoteEconomy ? cv : Math.max(cv, lv);
        });

        const cloudHigh = Math.max(
          1,
          Math.min(LEVEL_CATALOG.length, Number(cloud.highestUnlockedLevel) || 1)
        );
        const highest = forceRemoteEconomy
          ? cloudHigh
          : Math.max(cur.highestUnlockedLevel, cloudHigh);
        const coins = Math.max(
          0,
          forceRemoteEconomy
            ? Number(cloud.coins) || 0
            : Math.max(cur.coins, Number(cloud.coins) || 0)
        );

        const mergedBase: PlayerProfile = {
          ...cur,
          highestUnlockedLevel: highest,
          levelStars: mergedStars,
          levelBestScores: mergedScores,
          skippedLevels: Array.from(
            new Set([...cur.skippedLevels, ...(cloud.skippedLevels ?? []).map(Number)])
          ),
          clearedNightmares: mergedNightmares,
          coins,
          powerUps: mergedPowerUps,
          totalPiecesMatched: Math.max(
            cur.totalPiecesMatched,
            Number(cloud.totalPiecesMatched) || 0
          ),
          totalSpecialsForged: Math.max(
            cur.totalSpecialsForged,
            Number(cloud.totalSpecialsForged) || 0
          ),
          totalObstaclesBroken: Math.max(
            cur.totalObstaclesBroken,
            Number(cloud.totalObstaclesBroken) || 0
          ),
          totalLevelsWon: Math.max(cur.totalLevelsWon, Number(cloud.totalLevelsWon) || 0),
          claimedQuestIds: Array.from(
            new Set([...cur.claimedQuestIds, ...(cloud.claimedQuestIds ?? [])])
          ),
          claimedAchievementIds: Array.from(
            new Set([...cur.claimedAchievementIds, ...(cloud.claimedAchievementIds ?? [])])
          ),
          claimedEventIds: Array.from(
            new Set([...cur.claimedEventIds, ...(cloud.claimedEventIds ?? [])])
          ),
          claimedMilestoneLevels: Array.from(
            new Set([
              ...cur.claimedMilestoneLevels,
              ...(cloud.claimedMilestoneLevels ?? []).map(Number).filter((n) => Number.isInteger(n) && n > 0)
            ])
          ),
          relicLevels: mergedRelics,
          displayName: cloud.displayName?.trim() ? cloud.displayName : cur.displayName,
          equippedAvatarId: cloud.equippedAvatarId?.trim()
            ? cloud.equippedAvatarId
            : cur.equippedAvatarId,
          unlockedAvatars: Array.from(
            new Set([...cur.unlockedAvatars, ...(cloud.unlockedAvatars ?? []), 'avatar_prince'])
          )
        };

        return {
          ...mergedBase,
          unlockedAvatars: computeUnlockedAvatars(mergedBase)
        };
      });
    },
    [updateAndSaveProfile]
  );

  // Attach authenticated Firestore listeners ONLY when currentUser !== null
  useEffect(() => {
    initialSyncSettledRef.current = false;
    setInitialSyncSettled(false);
    lastCloudStampRef.current = null;
    lastPushedSignatureRef.current = null;
    lastCloudSignatureRef.current = null;

    if (!currentUser) return;
    const uid = currentUser.uid;
    const fallbackName = currentUser.displayName || 'Hero';

    setLeaderboardState({ status: 'loading' });
    setActiveEventsState({ status: 'loading' });
    setFriendshipsState({ status: 'loading' });
    setOpenClansState({ status: 'loading' });
    setMyClansState({ status: 'loading' });

    const unsubs: Array<() => void> = [];

    unsubs.push(
      subscribeGameConfig(uid, (cfg) => {
        setRemoteConfig(cfg);
      })
    );

    unsubs.push(
      subscribeMyUserProfile(uid, (cloud) => {
        if (!initialSyncSettledRef.current) {
          if (!cloud) {
            const local = profileRef.current;
            lastPushedSignatureRef.current = profileSyncSignature(local);
            void syncProfileToCloud(local, fallbackName).catch((err) => {
              setOnlineStatusBanner(err instanceof Error ? err.message : String(err));
            });
            initialSyncSettledRef.current = true;
            setInitialSyncSettled(true);
          } else {
            lastCloudStampRef.current = cloudStamp(cloud);
            lastCloudSignatureRef.current = cloudSyncSignature(cloud);
            mergeFromCloudSnapshot(cloud, false);
            initialSyncSettledRef.current = true;
            setInitialSyncSettled(true);
          }
        } else if (cloud) {
          const stamp = cloudStamp(cloud);
          if (stamp !== lastCloudStampRef.current) {
            lastCloudStampRef.current = stamp;
            lastCloudSignatureRef.current = cloudSyncSignature(cloud);
            mergeFromCloudSnapshot(cloud, true);
          }
        }
      })
    );

    unsubs.push(
      subscribePublicLeaderboard(
        uid,
        (data) => setLeaderboardState({ status: 'success', data }),
        (msg) => setLeaderboardState({ status: 'error', message: msg })
      )
    );

    unsubs.push(
      subscribeActiveEvents(
        uid,
        (data) => setActiveEventsState({ status: 'success', data }),
        (msg) => setActiveEventsState({ status: 'error', message: msg })
      )
    );

    unsubs.push(
      subscribeMyFriendships(
        uid,
        (data) => setFriendshipsState({ status: 'success', data }),
        (msg) => setFriendshipsState({ status: 'error', message: msg })
      )
    );

    unsubs.push(
      subscribeOpenClans(
        uid,
        (data) => setOpenClansState({ status: 'success', data }),
        (msg) => setOpenClansState({ status: 'error', message: msg })
      )
    );

    unsubs.push(
      subscribeMyClans(
        uid,
        (data) => setMyClansState({ status: 'success', data }),
        (msg) => setMyClansState({ status: 'error', message: msg })
      )
    );

    if (isDeveloper) {
      setAdminUsersState({ status: 'loading' });
      setAdminEventsState({ status: 'loading' });
      unsubs.push(
        subscribeAllUsersAdmin(
          uid,
          (data) => setAdminUsersState({ status: 'success', data }),
          (msg) => setAdminUsersState({ status: 'error', message: msg })
        )
      );
      unsubs.push(
        subscribeAllEventsAdmin(
          uid,
          (data) => setAdminEventsState({ status: 'success', data }),
          (msg) => setAdminEventsState({ status: 'error', message: msg })
        )
      );
    } else {
      setAdminUsersState({ status: 'success', data: [] });
      setAdminEventsState({ status: 'success', data: [] });
    }

    return () => {
      unsubs.forEach((fn) => fn());
    };
  }, [currentUser, isDeveloper, mergeFromCloudSnapshot]);

  // Friend chat subscription
  useEffect(() => {
    if (!currentUser || !selectedFriendChatId) {
      setFriendMessagesState({ status: 'success', data: [] });
      return;
    }
    setFriendMessagesState({ status: 'loading' });
    return subscribeFriendMessages(
      selectedFriendChatId,
      currentUser.uid,
      (data) => setFriendMessagesState({ status: 'success', data }),
      (msg) => setFriendMessagesState({ status: 'error', message: msg })
    );
  }, [currentUser, selectedFriendChatId]);

  // Clan chat subscription
  useEffect(() => {
    if (!currentUser || !selectedClanId) {
      setClanMessagesState({ status: 'success', data: [] });
      return;
    }
    setClanMessagesState({ status: 'loading' });
    return subscribeClanMessages(
      selectedClanId,
      currentUser.uid,
      (data) => setClanMessagesState({ status: 'success', data }),
      (msg) => setClanMessagesState({ status: 'error', message: msg })
    );
  }, [currentUser, selectedClanId]);

  // Debounced cloud sync on local profile updates
  useEffect(() => {
    if (!currentUser || !initialSyncSettled) return;
    const sig = profileSyncSignature(profile);
    if (sig === lastPushedSignatureRef.current || sig === lastCloudSignatureRef.current) {
      return;
    }
    const timer = window.setTimeout(() => {
      lastPushedSignatureRef.current = sig;
      void syncProfileToCloud(profile, currentUser.displayName || 'Hero').catch((err) => {
        setOnlineStatusBanner(err instanceof Error ? err.message : String(err));
      });
    }, 300);
    return () => window.clearTimeout(timer);
  }, [profile, currentUser, initialSyncSettled]);

  // Helper generators
  const makeVfx = useCallback(
    (kind: VfxKind, row: number, col: number, pieceType: PieceType = 'GOLDEN_CROWN'): VfxEvent => ({
      id: vfxIdRef.current++,
      kind,
      row,
      col,
      pieceType,
      createdAtMs: Date.now()
    }),
    []
  );

  const triggerImpact = useCallback(
    (
      trauma: number,
      scorePopup?: { row: number; col: number; amount: number; color?: string }
    ) => {
      setBoardImpact({
        id: impactIdRef.current++,
        trauma: Math.min(1, Math.max(0.05, trauma)),
        scorePopup
      });
    },
    []
  );

  const stopLevelTimers = useCallback(() => {
    if (hintTimerRef.current !== null) {
      window.clearTimeout(hintTimerRef.current);
      hintTimerRef.current = null;
    }
    if (nightmareTimerRef.current !== null) {
      window.clearInterval(nightmareTimerRef.current);
      nightmareTimerRef.current = null;
    }
  }, []);

  const restartHintTimer = useCallback(() => {
    if (hintTimerRef.current !== null) {
      window.clearTimeout(hintTimerRef.current);
    }
    const session = sessionIdRef.current;
    hintTimerRef.current = window.setTimeout(() => {
      if (sessionIdRef.current !== session) return;
      const cur = activeLevelRef.current;
      if (
        cur &&
        cur.phase === 'IDLE' &&
        !cur.selectedCell &&
        !cur.activePowerUp
      ) {
        const hint = findFirstValidHint(cur.board, cur.obstacles, cur.level.cellMask);
        if (hint) {
          setActiveLevel((prev) => (prev && prev.phase === 'IDLE' ? { ...prev, hintPair: hint } : prev));
        }
      }
    }, 4500);
  }, []);

  const triggerDefeat = useCallback(
    (
      board: (BoardPiece | null)[][],
      obstacles: ObstacleType[][],
      movesLeft: number,
      pieces: Partial<Record<PieceType, number>>,
      obs: Partial<Record<ObstacleGoalKind, number>>,
      danger: number,
      reason: string
    ) => {
      stopLevelTimers();
      sessionIdRef.current++;
      soundEngine.play('DEFEAT');
      haptics.invalid();
      triggerImpact(0.45);
      setActiveLevel((prev) =>
        prev
          ? {
              ...prev,
              board,
              obstacles,
              movesLeft,
              collectedPieceGoals: pieces,
              collectedObstacleGoals: obs,
              dangerMeter: danger,
              phase: 'DEFEAT',
              failureReason: reason,
              bannerCallout: null,
              swappingCells: null,
              explodingCells: []
            }
          : null
      );
    },
    [stopLevelTimers, triggerImpact]
  );

  const persistVictory = useCallback(
    (
      level: LevelDefinition,
      finalScore: number,
      stars: number,
      coinsEarned: number,
      bonusPowerUp: PowerUpType | null
    ) => {
      updateAndSaveProfile((current) => {
        const nextStars = {
          ...current.levelStars,
          [level.number]: Math.max(current.levelStars[level.number] ?? 0, stars)
        };
        const nextScores = {
          ...current.levelBestScores,
          [level.number]: Math.max(current.levelBestScores[level.number] ?? 0, finalScore)
        };
        const nextUnlocked = Math.max(
          current.highestUnlockedLevel,
          Math.min(LEVEL_CATALOG.length, level.number + 1)
        );
        const nextPowerUps = { ...current.powerUps };
        if (bonusPowerUp) {
          const bonusAmt = level.isBossStage ? 2 : 1;
          nextPowerUps[bonusPowerUp] = (nextPowerUps[bonusPowerUp] ?? 0) + bonusAmt;
        }
        const nextNightmares = level.nightmareScenario
          ? Array.from(new Set([...current.clearedNightmares, level.nightmareScenario]))
          : current.clearedNightmares;
        const nextRelics = unlockRelicsForProgress(current.relicLevels, nextUnlocked);
        const updated: PlayerProfile = {
          ...current,
          highestUnlockedLevel: nextUnlocked,
          levelStars: nextStars,
          levelBestScores: nextScores,
          clearedNightmares: nextNightmares,
          coins: current.coins + coinsEarned,
          powerUps: nextPowerUps,
          totalLevelsWon: current.totalLevelsWon + 1,
          relicLevels: nextRelics
        };
        return {
          ...updated,
          unlockedAvatars: computeUnlockedAvatars(updated)
        };
      });
    },
    [updateAndSaveProfile]
  );

  // Nightmare countdown timer
  const startNightmareTimer = useCallback(() => {
    if (nightmareTimerRef.current !== null) {
      window.clearInterval(nightmareTimerRef.current);
    }
    const session = sessionIdRef.current;
    nightmareTimerRef.current = window.setInterval(() => {
      if (sessionIdRef.current !== session) return;
      if (routeRef.current !== 'GAMEPLAY') return;
      if (isPausedOverlayRef.current) return;
      const cur = activeLevelRef.current;
      if (!cur || cur.phase === 'VICTORY' || cur.phase === 'DEFEAT') return;
      if (cur.timeLeftSeconds === null) return;

      const curStrings = stringsFor(settingsRef.current.language);
      const nextTime = Math.max(0, cur.timeLeftSeconds - 1);
      const nextDanger = Math.min(1, cur.dangerMeter + 0.0085);

      if (nextTime <= 0) {
        triggerDefeat(
          cur.board,
          cur.obstacles,
          cur.movesLeft,
          cur.collectedPieceGoals,
          cur.collectedObstacleGoals,
          nextDanger,
          curStrings.timerExpiredMessage
        );
      } else if (nextDanger >= 1) {
        triggerDefeat(
          cur.board,
          cur.obstacles,
          cur.movesLeft,
          cur.collectedPieceGoals,
          cur.collectedObstacleGoals,
          1,
          curStrings.dangerOverwhelmedMessage
        );
      } else {
        setActiveLevel((prev) =>
          prev && prev.phase !== 'VICTORY' && prev.phase !== 'DEFEAT'
            ? { ...prev, timeLeftSeconds: nextTime, dangerMeter: nextDanger }
            : prev
        );
      }
    }, 1000);
  }, [triggerDefeat]);

  // Core Match-3 State Machine:
  // IDLE -> SWAPPING -> CHECKING_MATCHES -> EXPLODING -> FALLING -> CASCADING -> SETTLED -> VICTORY / DEFEAT / IDLE
  const resolveBoardWithClears = useCallback(
    async (
      session: number,
      initialBoard: (BoardPiece | null)[][],
      initialObstacles: ObstacleType[][],
      initialClearKeys: Set<string>,
      spawnedSpecials: Map<string, BoardPiece>,
      initialVfx: VfxEvent[],
      spendMove: boolean,
      forceStrongBlast: boolean
    ) => {
      const startState = activeLevelRef.current;
      if (!startState || sessionIdRef.current !== session) return;

      const level = startState.level;
      const curStrings = stringsFor(settingsRef.current.language);
      let workingBoard = initialBoard;
      let workingObstacles = initialObstacles;
      if (spendMove) movesTakenRef.current += 1;

      const movesLeft = spendMove ? Math.max(0, startState.movesLeft - 1) : startState.movesLeft;
      let score = startState.score;
      const collectedPieces: Partial<Record<PieceType, number>> = {
        ...startState.collectedPieceGoals
      };
      const collectedObstacles: Partial<Record<ObstacleGoalKind, number>> = {
        ...startState.collectedObstacleGoals
      };
      let comboFever = startState.comboFever;
      let feverActive = startState.feverActive;
      let dangerMeter = startState.dangerMeter;

      let turnPiecesMatched = 0;
      let turnSpecialsForged = 0;
      let turnObstaclesBroken = 0;
      let firstWaveStrongBlast = forceStrongBlast;

      let pendingClearKeys = initialClearKeys;
      let pendingSpawns = spawnedSpecials;
      let pendingVfx = initialVfx;
      let cascadeWave = 0;

      while (pendingClearKeys.size > 0) {
        if (sessionIdRef.current !== session) return;
        cascadeWave += 1;

        const expanded = expandSpecialChains(pendingClearKeys, workingBoard, level.cellMask);
        const allClearedKeys = expanded.allClearedKeys;
        const hasSpecialBlast =
          firstWaveStrongBlast ||
          expanded.bombCenters.length > 0 ||
          expanded.lightningRows.length > 0 ||
          expanded.lightningCols.length > 0 ||
          expanded.sealCoords.length > 0;
        firstWaveStrongBlast = false;

        // Sound + Haptics + Trauma Impulse
        if (expanded.sealCoords.length > 0) {
          soundEngine.play('POWERUP_SEAL');
          triggerImpact(0.62);
        } else if (expanded.bombCenters.length > 0) {
          soundEngine.play('POWERUP_BOMB');
          triggerImpact(0.52);
        } else if (expanded.lightningRows.length > 0 || expanded.lightningCols.length > 0) {
          soundEngine.play('POWERUP_LIGHTNING');
          triggerImpact(0.45);
        } else if (cascadeWave > 1) {
          soundEngine.play('CASCADE_COMBO', 1.0 + (cascadeWave - 1) * 0.08);
          triggerImpact(Math.min(0.48, 0.16 + cascadeWave * 0.06));
        } else if (allClearedKeys.size >= 5) {
          soundEngine.play('MATCH_5');
          triggerImpact(0.32);
        } else if (allClearedKeys.size === 4) {
          soundEngine.play('MATCH_4');
          triggerImpact(0.22);
        } else {
          soundEngine.play('MATCH_3');
          triggerImpact(0.11);
        }

        if (hasSpecialBlast) haptics.specialBlast();
        else haptics.match();

        // Hit-Stop freeze frame on impactful blasts (45ms) before explosion shatter
        if (hasSpecialBlast || allClearedKeys.size >= 4) {
          setActiveLevel((prev) =>
            prev
              ? {
                  ...prev,
                  phase: 'EXPLODING',
                  explodingCells: Array.from(allClearedKeys),
                  swappingCells: null
                }
              : null
          );
          await delay(48);
          if (sessionIdRef.current !== session) return;
        }

        // Apply obstacle damage
        const dmgResult = applyObstacleDamage(
          workingObstacles,
          level.cellMask,
          pendingClearKeys,
          allClearedKeys,
          hasSpecialBlast
        );
        workingObstacles = dmgResult.nextObstacles;
        (Object.entries(dmgResult.brokenCounts) as Array<[ObstacleGoalKind, number]>).forEach(
          ([kind, count]) => {
            collectedObstacles[kind] = (collectedObstacles[kind] ?? 0) + count;
            turnObstaclesBroken += count;
          }
        );

        if (dmgResult.brokenEntries.length > 0) {
          const hasIce = dmgResult.brokenEntries.some((e) => e.obstacle === 'ICE');
          soundEngine.play(hasIce ? 'ICE_BREAK' : 'CRATE_BREAK');
          if (isNightmareLevel(level)) {
            dangerMeter = Math.max(0.05, dangerMeter - 0.06 * dmgResult.brokenEntries.length);
          }
        }

        const vfxBurst: VfxEvent[] = [...pendingVfx];
        expanded.bombCenters.forEach((pt) =>
          vfxBurst.push(makeVfx('BOMB_BLAST', pt.row, pt.col))
        );
        expanded.lightningRows.forEach((r) =>
          vfxBurst.push(makeVfx('LIGHTNING_ROW', r, Math.floor(level.cols / 2)))
        );
        expanded.lightningCols.forEach((c) =>
          vfxBurst.push(makeVfx('LIGHTNING_COL', Math.floor(level.rows / 2), c))
        );
        expanded.sealCoords.forEach((pt) =>
          vfxBurst.push(makeVfx('SEAL_SURGE', pt.row, pt.col))
        );
        dmgResult.brokenEntries.forEach(({ coord, obstacle }) => {
          const kind: VfxKind =
            obstacle === 'ICE'
              ? 'ICE_SHATTER'
              : obstacle === 'FIRE_CELL'
              ? 'FIRE_EXTINGUISH'
              : 'CRATE_BREAK';
          if (vfxBurst.length < 28) {
            vfxBurst.push(makeVfx(kind, coord.row, coord.col));
          }
        });

        const clearedGrid = workingBoard.map((row) => [...row]);
        let waveScore = 0;
        let centerRow = Math.floor(level.rows / 2);
        let centerCol = Math.floor(level.cols / 2);
        let clearedPieceSampleCount = 0;

        for (const key of allClearedKeys) {
          const [rStr, cStr] = key.split(',');
          const r = Number(rStr);
          const c = Number(cStr);
          const piece = workingBoard[r]?.[c];
          if (piece && !piece.isChest) {
            waveScore += 30 * cascadeWave;
            turnPiecesMatched += 1;
            if (clearedPieceSampleCount === 0) {
              centerRow = r;
              centerCol = c;
            }
            clearedPieceSampleCount++;
            if (Object.prototype.hasOwnProperty.call(collectedPieces, piece.type)) {
              collectedPieces[piece.type] = (collectedPieces[piece.type] ?? 0) + 1;
            }
            if (vfxBurst.length < 26) {
              vfxBurst.push(makeVfx('SHATTER', r, c, piece.type));
            }
            clearedGrid[r][c] = null;
          }
        }

        let specialCallout: string | null = null;
        pendingSpawns.forEach((specialPiece, coordKeyStr) => {
          const [sr, sc] = coordKeyStr.split(',').map(Number);
          if (
            !isSolidBlocker(workingObstacles[sr][sc]) &&
            clearedGrid[sr][sc]?.isChest !== true
          ) {
            clearedGrid[sr][sc] = specialPiece;
            waveScore += 70;
            turnSpecialsForged += 1;
            if (specialPiece.special === 'LIGHTNING_H' || specialPiece.special === 'LIGHTNING_V') {
              specialCallout = curStrings.specialCreatedCallout(curStrings.powerLightning);
            } else if (specialPiece.special === 'SIEGE_BOMB') {
              specialCallout = curStrings.specialCreatedCallout(curStrings.powerBomb);
            } else if (specialPiece.special === 'KINGS_SEAL') {
              specialCallout = curStrings.specialCreatedCallout(curStrings.powerSeal);
            }
          }
        });

        comboFever = Math.min(1, Math.max(0, comboFever + 0.14 * cascadeWave));
        if (comboFever >= 1 && !feverActive) {
          feverActive = true;
          soundEngine.play('REWARD_COLLECT');
          vfxBurst.push(
            makeVfx('COMBO_STARS', Math.floor(level.rows / 2), Math.floor(level.cols / 2))
          );
        }

        const relicBoost = 1 + startState.scoreMultiplierPercent / 100;
        const feverMult = feverActive ? 2 : 1;
        const earnedWavePoints =
          Math.floor(waveScore * relicBoost * feverMult) + dmgResult.brokenEntries.length * 55;
        score += earnedWavePoints;

        if (earnedWavePoints > 0) {
          setBoardImpact({
            id: impactIdRef.current++,
            trauma: hasSpecialBlast ? 0.35 : 0.12,
            scorePopup: {
              row: centerRow,
              col: centerCol,
              amount: earnedWavePoints
            }
          });
        }

        const tierCallout = curStrings.comboTierCallout(cascadeWave);
        const callout =
          feverActive && cascadeWave === 1
            ? curStrings.feverCallout
            : specialCallout ?? tierCallout ?? (cascadeWave >= 2 ? curStrings.comboCallout(cascadeWave) : null);

        // EXPLODING phase
        setActiveLevel((prev) =>
          prev
            ? {
                ...prev,
                phase: 'EXPLODING',
                board: clearedGrid,
                obstacles: workingObstacles,
                movesLeft,
                score,
                collectedPieceGoals: { ...collectedPieces },
                collectedObstacleGoals: { ...collectedObstacles },
                comboCount: cascadeWave,
                comboFever,
                feverActive,
                dangerMeter,
                bannerCallout: callout,
                vfxEvents: vfxBurst,
                explodingCells: Array.from(allClearedKeys),
                swappingCells: null,
                newPieceIds: []
              }
            : null
        );
        await delay(190);
        if (sessionIdRef.current !== session) return;

        // FALLING phase (gravity & refill)
        const gravityResult = applyGravityAndRefill(clearedGrid, workingObstacles, level);
        if (gravityResult.chestsCollected > 0) {
          collectedObstacles.CHEST =
            (collectedObstacles.CHEST ?? 0) + gravityResult.chestsCollected;
          soundEngine.play('REWARD_COLLECT');
          score += gravityResult.chestsCollected * 250;
          if (isNightmareLevel(level)) {
            dangerMeter = Math.max(0.05, dangerMeter - 0.14);
          }
        }
        const warpVfx = gravityResult.portalWarps.map((pt) =>
          makeVfx('PORTAL_WARP', pt.row, pt.col)
        );
        soundEngine.play('PIECE_LAND');
        workingBoard = gravityResult.board;

        setActiveLevel((prev) =>
          prev
            ? {
                ...prev,
                phase: 'FALLING',
                board: workingBoard,
                collectedObstacleGoals: { ...collectedObstacles },
                score,
                dangerMeter,
                vfxEvents: warpVfx,
                explodingCells: [],
                newPieceIds: gravityResult.spawnedOrMovedIds
              }
            : null
        );
        await delay(210);
        if (sessionIdRef.current !== session) return;

        // CASCADING check
        setActiveLevel((prev) =>
          prev ? { ...prev, phase: 'CASCADING', newPieceIds: [] } : null
        );
        const nextAnalysis = analyzeMatches(workingBoard, level.cellMask);
        if (nextAnalysis.allMatchedKeys.size > 0) {
          const nextSpawns = new Map<string, BoardPiece>();
          nextAnalysis.clusters.forEach((cluster) => {
            if (cluster.spawnedSpecial !== 'NONE') {
              nextSpawns.set(
                coordKey(cluster.spawnCoord.row, cluster.spawnCoord.col),
                newPiece(cluster.pieceType, cluster.spawnedSpecial)
              );
            }
          });
          pendingClearKeys = nextAnalysis.allMatchedKeys;
          pendingSpawns = nextSpawns;
          pendingVfx = [];
        } else {
          pendingClearKeys = new Set();
        }
      }

      // SETTLED phase — hazards, reshuffle, quest counters, victory/defeat
      setActiveLevel((prev) => (prev ? { ...prev, phase: 'SETTLED' } : null));

      if (spendMove) {
        workingObstacles = shiftMovingHazards(workingObstacles, workingBoard, level.cellMask);
        if (isNightmareLevel(level)) {
          if (turnObstaclesBroken === 0) {
            dangerMeter = Math.min(1, dangerMeter + 0.08);
          }
          if (
            (level.nightmareScenario === 'BURNING_CASTLE' ||
              level.nightmareScenario === 'DRAGON_ATTACK') &&
            movesTakenRef.current % 2 === 0
          ) {
            workingObstacles = spreadFireIfNeeded(workingObstacles, workingBoard, level.cellMask);
          }
        }
        if (!feverActive) {
          comboFever = Math.max(0, comboFever - 0.08);
        } else {
          feverActive = false;
          comboFever = 0;
        }
      }

      if (!hasValidMoves(workingBoard, workingObstacles, level.cellMask)) {
        setActiveLevel((prev) =>
          prev ? { ...prev, bannerCallout: curStrings.reshufflingNotice } : null
        );
        await delay(420);
        if (sessionIdRef.current !== session) return;
        workingBoard = reshuffleBoard(workingBoard, workingObstacles, level);
        soundEngine.play('PANEL_OPEN');
      }

      if (turnPiecesMatched > 0 || turnSpecialsForged > 0 || turnObstaclesBroken > 0) {
        updateAndSaveProfile((prof) => ({
          ...prof,
          totalPiecesMatched: prof.totalPiecesMatched + turnPiecesMatched,
          totalSpecialsForged: prof.totalSpecialsForged + turnSpecialsForged,
          totalObstaclesBroken: prof.totalObstaclesBroken + turnObstaclesBroken
        }));
      }

      const allGoalsMet = level.goals.every((g) =>
        isGoalMet(g, score, collectedPieces, collectedObstacles)
      );

      if (allGoalsMet) {
        stopLevelTimers();
        sessionIdRef.current++;
        const moveBonus = movesLeft * 120;
        const finalScore = score + moveBonus;
        const stars =
          finalScore >= level.starThresholds[2]
            ? 3
            : finalScore >= level.starThresholds[1]
            ? 2
            : 1;
        const baseCoins = level.coinReward + stars * 20;
        const mult = Math.max(1, Math.min(5, remoteConfigRef.current.globalCoinMultiplier || 1));
        const coinsEarned = Math.floor(
          baseCoins * (1 + startState.coinBonusPercent / 100) * mult
        );
        const bonusPowerUp: PowerUpType | null =
          stars >= 2 || level.isBossStage || level.isTreasureRush
            ? ALL_POWERUP_TYPES[level.number % ALL_POWERUP_TYPES.length]
            : null;

        soundEngine.play('VICTORY');
        haptics.victory();
        triggerImpact(0.45);

        setActiveLevel((prev) =>
          prev
            ? {
                ...prev,
                board: workingBoard,
                obstacles: workingObstacles,
                score: finalScore,
                movesLeft,
                collectedPieceGoals: { ...collectedPieces },
                collectedObstacleGoals: { ...collectedObstacles },
                comboFever,
                feverActive,
                dangerMeter,
                phase: 'VICTORY',
                earnedStars: stars,
                coinsEarned,
                bonusPowerUpEarned: bonusPowerUp,
                bannerCallout: null,
                vfxEvents: [
                  makeVfx('COMBO_STARS', Math.floor(level.rows / 2), Math.floor(level.cols / 2))
                ],
                swappingCells: null,
                explodingCells: [],
                newPieceIds: []
              }
            : null
        );
        persistVictory(level, finalScore, stars, coinsEarned, bonusPowerUp);
      } else if (dangerMeter >= 1) {
        triggerDefeat(
          workingBoard,
          workingObstacles,
          movesLeft,
          collectedPieces,
          collectedObstacles,
          dangerMeter,
          curStrings.dangerOverwhelmedMessage
        );
      } else if (movesLeft <= 0) {
        triggerDefeat(
          workingBoard,
          workingObstacles,
          0,
          collectedPieces,
          collectedObstacles,
          dangerMeter,
          curStrings.outOfMovesMessage
        );
      } else {
        setActiveLevel((prev) =>
          prev
            ? {
                ...prev,
                board: workingBoard,
                obstacles: workingObstacles,
                phase: 'IDLE',
                movesLeft,
                collectedPieceGoals: { ...collectedPieces },
                collectedObstacleGoals: { ...collectedObstacles },
                comboCount: 0,
                comboFever,
                feverActive,
                dangerMeter,
                bannerCallout: null,
                vfxEvents: [],
                swappingCells: null,
                explodingCells: [],
                newPieceIds: []
              }
            : null
        );
        restartHintTimer();
      }
    },
    [
      makeVfx,
      persistVictory,
      restartHintTimer,
      stopLevelTimers,
      triggerDefeat,
      triggerImpact,
      updateAndSaveProfile
    ]
  );

  const attemptSwap = useCallback(
    async (a: GridCoord, b: GridCoord) => {
      const state = activeLevelRef.current;
      if (!state || state.phase !== 'IDLE') return;
      if (hintTimerRef.current !== null) {
        window.clearTimeout(hintTimerRef.current);
        hintTimerRef.current = null;
      }

      const session = sessionIdRef.current;
      const swappedBoard = swapPieces(state.board, a, b);
      soundEngine.play('VALID_SWAP');

      setActiveLevel((prev) =>
        prev
          ? {
              ...prev,
              phase: 'SWAPPING',
              board: swappedBoard,
              selectedCell: null,
              hintPair: null,
              swappingCells: [a, b]
            }
          : null
      );
      await delay(160);
      if (sessionIdRef.current !== session) return;

      setActiveLevel((prev) =>
        prev ? { ...prev, phase: 'CHECKING_MATCHES', swappingCells: null } : null
      );

      const specialCombo = resolveSpecialSwap(swappedBoard, state.level.cellMask, a, b);
      if (specialCombo) {
        haptics.specialBlast();
        const comboVfx: VfxEvent[] = [];
        specialCombo.triggeredBombs.forEach((pt) =>
          comboVfx.push(makeVfx('BOMB_BLAST', pt.row, pt.col))
        );
        specialCombo.triggeredRows.forEach((r) =>
          comboVfx.push(makeVfx('LIGHTNING_ROW', r, b.col))
        );
        specialCombo.triggeredCols.forEach((c) =>
          comboVfx.push(makeVfx('LIGHTNING_COL', b.row, c))
        );
        if (specialCombo.triggeredSealCoord) {
          comboVfx.push(
            makeVfx(
              'SEAL_SURGE',
              specialCombo.triggeredSealCoord.row,
              specialCombo.triggeredSealCoord.col
            )
          );
          soundEngine.play('POWERUP_SEAL');
        } else if (specialCombo.triggeredBombs.length > 0) {
          soundEngine.play('POWERUP_BOMB');
        } else {
          soundEngine.play('POWERUP_LIGHTNING');
        }

        await resolveBoardWithClears(
          session,
          swappedBoard,
          state.obstacles,
          specialCombo.clearedKeys,
          new Map(),
          comboVfx,
          true,
          true
        );
        return;
      }

      const preferred = new Set([coordKey(a.row, a.col), coordKey(b.row, b.col)]);
      const analysis = analyzeMatches(swappedBoard, state.level.cellMask, preferred);
      if (analysis.allMatchedKeys.size === 0) {
        soundEngine.play('INVALID_SWAP');
        haptics.invalid();
        triggerImpact(0.14);
        await delay(90);
        if (sessionIdRef.current !== session) return;
        setActiveLevel((prev) =>
          prev
            ? {
                ...prev,
                board: state.board,
                phase: 'IDLE',
                swappingCells: null
              }
            : null
        );
        restartHintTimer();
        return;
      }

      const spawned = new Map<string, BoardPiece>();
      analysis.clusters.forEach((cluster) => {
        if (cluster.spawnedSpecial !== 'NONE') {
          spawned.set(
            coordKey(cluster.spawnCoord.row, cluster.spawnCoord.col),
            newPiece(cluster.pieceType, cluster.spawnedSpecial)
          );
        }
      });

      await resolveBoardWithClears(
        session,
        swappedBoard,
        state.obstacles,
        analysis.allMatchedKeys,
        spawned,
        [],
        true,
        false
      );
    },
    [makeVfx, resolveBoardWithClears, restartHintTimer, triggerImpact]
  );

  const executePowerUpAt = useCallback(
    async (powerUp: PowerUpType, target: GridCoord) => {
      const state = activeLevelRef.current;
      const curProfile = profileRef.current;
      if (!state || state.phase !== 'IDLE') return;
      const remaining = curProfile.powerUps[powerUp] ?? 0;
      if (remaining <= 0) return;

      const level = state.level;
      const piece = state.board[target.row]?.[target.col];
      const obs = state.obstacles[target.row]?.[target.col] ?? 'NONE';
      if (!piece && obs === 'NONE') return;

      if (hintTimerRef.current !== null) {
        window.clearTimeout(hintTimerRef.current);
        hintTimerRef.current = null;
      }
      const session = sessionIdRef.current;

      updateAndSaveProfile((prev) => ({
        ...prev,
        powerUps: {
          ...prev.powerUps,
          [powerUp]: Math.max(0, (prev.powerUps[powerUp] ?? 0) - 1)
        }
      }));

      setActiveLevel((prev) =>
        prev
          ? {
              ...prev,
              phase: 'EXPLODING',
              activePowerUp: null,
              selectedCell: null,
              hintPair: null
            }
          : null
      );

      const initialKeys = new Set<string>();
      const newVfx: VfxEvent[] = [];
      const pieceTypeForVfx: PieceType = piece?.type ?? 'GOLDEN_CROWN';

      switch (powerUp) {
        case 'ROYAL_HAMMER':
          soundEngine.play('POWERUP_HAMMER');
          haptics.specialBlast();
          triggerImpact(0.42);
          initialKeys.add(coordKey(target.row, target.col));
          newVfx.push(makeVfx('SHATTER', target.row, target.col, pieceTypeForVfx));
          break;
        case 'SIEGE_BOMB':
          soundEngine.play('POWERUP_BOMB');
          haptics.specialBlast();
          triggerImpact(0.55);
          area3x3(target, level.cellMask).forEach((pt) =>
            initialKeys.add(coordKey(pt.row, pt.col))
          );
          newVfx.push(makeVfx('BOMB_BLAST', target.row, target.col, pieceTypeForVfx));
          break;
        case 'LIGHTNING_SWORD':
          soundEngine.play('POWERUP_LIGHTNING');
          haptics.specialBlast();
          triggerImpact(0.5);
          for (let c = 0; c < level.cols; c++) {
            if (isInsideMask(level.cellMask, target.row, c)) {
              initialKeys.add(coordKey(target.row, c));
            }
          }
          for (let r = 0; r < level.rows; r++) {
            if (isInsideMask(level.cellMask, r, target.col)) {
              initialKeys.add(coordKey(r, target.col));
            }
          }
          newVfx.push(makeVfx('LIGHTNING_ROW', target.row, target.col, pieceTypeForVfx));
          newVfx.push(makeVfx('LIGHTNING_COL', target.row, target.col, pieceTypeForVfx));
          break;
        case 'KINGS_SEAL': {
          soundEngine.play('POWERUP_SEAL');
          haptics.specialBlast();
          triggerImpact(0.65);
          const targetType =
            piece?.type ?? ALL_PIECE_TYPES[Math.floor(Math.random() * ALL_PIECE_TYPES.length)];
          for (let r = 0; r < level.rows; r++) {
            for (let c = 0; c < level.cols; c++) {
              const p = state.board[r][c];
              if (isInsideMask(level.cellMask, r, c) && p && !p.isChest && p.type === targetType) {
                initialKeys.add(coordKey(r, c));
              }
            }
          }
          initialKeys.add(coordKey(target.row, target.col));
          newVfx.push(makeVfx('SEAL_SURGE', target.row, target.col, targetType));
          break;
        }
      }

      await resolveBoardWithClears(
        session,
        state.board,
        state.obstacles,
        initialKeys,
        new Map(),
        newVfx,
        false,
        true
      );
    },
    [makeVfx, resolveBoardWithClears, triggerImpact, updateAndSaveProfile]
  );

  // Navigation & Game Actions
  const playUiClick = useCallback(() => {
    soundEngine.play('UI_CLICK');
    haptics.tap();
  }, []);

  const openLevelMap = useCallback(() => {
    soundEngine.play('LEVEL_SELECT');
    haptics.tap();
    setRoute('LEVEL_MAP');
  }, []);

  const openNightmareHub = useCallback(() => {
    soundEngine.play('LEVEL_SELECT');
    haptics.tap();
    const gMax = Math.max(1, Math.min(LEVEL_CATALOG.length, remoteConfigRef.current.guestMaxLevel || 2));
    if (!currentUser && gMax < 4) {
      setShowAuthPromptDialog(true);
      return;
    }
    setRoute('NIGHTMARE_HUB');
  }, [currentUser]);

  const openOnlineHub = useCallback(() => {
    soundEngine.play('LEVEL_SELECT');
    haptics.tap();
    if (!currentUser) {
      setShowAuthPromptDialog(true);
      return;
    }
    setRoute('ONLINE_HUB');
  }, [currentUser]);

  const navigateToMainMenuDirect = useCallback(() => {
    soundEngine.play('PANEL_CLOSE');
    haptics.tap();
    sessionIdRef.current++;
    stopLevelTimers();
    setShowPauseDialog(false);
    setShowExitConfirmDialog(false);
    setShowRestartConfirmDialog(false);
    setActiveLevel(null);
    setRoute('MAIN_MENU');
  }, [stopLevelTimers]);

  const openLevelPreview = useCallback((level: LevelDefinition) => {
    soundEngine.play('PANEL_OPEN');
    haptics.tap();
    setLevelPreviewTarget(level);
  }, []);

  const dismissLevelPreview = useCallback(() => {
    soundEngine.play('PANEL_CLOSE');
    setLevelPreviewTarget(null);
  }, []);

  const startLevel = useCallback(
    (levelNumber: number) => {
      const gMax = Math.max(1, Math.min(LEVEL_CATALOG.length, remoteConfigRef.current.guestMaxLevel || 2));
      if (!currentUser && levelNumber > gMax) {
        soundEngine.play('PANEL_OPEN');
        haptics.invalid();
        setLevelPreviewTarget(null);
        setShowAuthPromptDialog(true);
        return;
      }

      const level = levelByNumber(levelNumber);
      const curProfile = profileRef.current;
      const buffs = computeEquippedRelicBuffs(curProfile);

      soundEngine.play('LEVEL_SELECT');
      haptics.tap();
      sessionIdRef.current++;
      stopLevelTimers();
      setLevelPreviewTarget(null);
      setShowPauseDialog(false);
      setShowExitConfirmDialog(false);
      setShowRestartConfirmDialog(false);
      movesTakenRef.current = 0;

      const obstacles = createInitialObstacles(level);
      const initialBoard = generateInitialBoard(level, obstacles);

      const totalStartingSpecials = (level.startingSpecials ?? 0) + buffs.startingSpecials;
      if (totalStartingSpecials > 0) {
        const openCoords: GridCoord[] = [];
        for (let r = 0; r < level.rows; r++) {
          for (let c = 0; c < level.cols; c++) {
            const p = initialBoard[r][c];
            if (
              isInsideMask(level.cellMask, r, c) &&
              obstacles[r][c] === 'NONE' &&
              p &&
              !p.isChest &&
              p.special === 'NONE'
            ) {
              openCoords.push({ row: r, col: c });
            }
          }
        }
        // Shuffle openCoords
        for (let i = openCoords.length - 1; i > 0; i--) {
          const j = Math.floor(Math.random() * (i + 1));
          const tmp = openCoords[i];
          openCoords[i] = openCoords[j];
          openCoords[j] = tmp;
        }
        const specialRotation = ['LIGHTNING_H', 'SIEGE_BOMB', 'LIGHTNING_V', 'KINGS_SEAL'] as const;
        openCoords.slice(0, totalStartingSpecials).forEach((coord, idx) => {
          const cur = initialBoard[coord.row][coord.col];
          if (cur) {
            initialBoard[coord.row][coord.col] = {
              ...cur,
              special: specialRotation[idx % specialRotation.length]
            };
          }
        });
      }

      const pieceGoals: Partial<Record<PieceType, number>> = {};
      const obsGoals: Partial<Record<ObstacleGoalKind, number>> = {};
      level.goals.forEach((g) => {
        if (g.pieceType) pieceGoals[g.pieceType] = 0;
        if (g.obstacleKind) obsGoals[g.obstacleKind] = 0;
      });

      const initialState: ActiveLevelState = {
        level,
        board: initialBoard,
        obstacles,
        movesLeft: level.moves + buffs.extraMoves,
        timeLeftSeconds: level.timeLimitSeconds,
        dangerMeter: isNightmareLevel(level) ? 0.12 : 0,
        score: 0,
        collectedPieceGoals: pieceGoals,
        collectedObstacleGoals: obsGoals,
        selectedCell: null,
        activePowerUp: null,
        hintPair: null,
        phase: 'IDLE',
        comboCount: 0,
        comboFever: 0,
        feverActive: false,
        bannerCallout: null,
        failureReason: null,
        earnedStars: 0,
        coinsEarned: 0,
        bonusPowerUpEarned: null,
        vfxEvents: [],
        scoreMultiplierPercent: buffs.scoreBoostPercent,
        coinBonusPercent: buffs.coinBoostPercent,
        swappingCells: null,
        explodingCells: [],
        newPieceIds: []
      };

      setActiveLevel(initialState);
      setRoute('GAMEPLAY');
      restartHintTimer();
      if (level.timeLimitSeconds !== null) {
        startNightmareTimer();
      }
    },
    [currentUser, restartHintTimer, startNightmareTimer, stopLevelTimers]
  );

  const skipNightmareLevel = useCallback(
    (levelNumber: number) => {
      soundEngine.play('PANEL_CLOSE');
      haptics.tap();
      sessionIdRef.current++;
      stopLevelTimers();
      updateAndSaveProfile((current) => {
        const nextUnlocked = Math.max(
          current.highestUnlockedLevel,
          Math.min(LEVEL_CATALOG.length, levelNumber + 1)
        );
        return {
          ...current,
          highestUnlockedLevel: nextUnlocked,
          skippedLevels: Array.from(new Set([...current.skippedLevels, levelNumber])),
          relicLevels: unlockRelicsForProgress(current.relicLevels, nextUnlocked)
        };
      });
      setActiveLevel(null);
      setRoute('LEVEL_MAP');
    },
    [stopLevelTimers, updateAndSaveProfile]
  );

  const openSettings = useCallback(() => {
    soundEngine.play('PANEL_OPEN');
    haptics.tap();
    setShowSettingsDialog(true);
  }, []);
  const closeSettings = useCallback(() => {
    soundEngine.play('PANEL_CLOSE');
    setShowSettingsDialog(false);
  }, []);

  const openPause = useCallback(() => {
    const cur = activeLevelRef.current;
    if (!cur || cur.phase === 'VICTORY' || cur.phase === 'DEFEAT') return;
    soundEngine.play('PANEL_OPEN');
    haptics.tap();
    setShowPauseDialog(true);
  }, []);
  const closePause = useCallback(() => {
    soundEngine.play('PANEL_CLOSE');
    setShowPauseDialog(false);
  }, []);

  const requestExitLevel = useCallback(() => {
    const cur = activeLevelRef.current;
    if (cur && movesTakenRef.current > 0 && cur.phase === 'IDLE') {
      soundEngine.play('PANEL_OPEN');
      setShowExitConfirmDialog(true);
    } else {
      navigateToMainMenuDirect();
    }
  }, [navigateToMainMenuDirect]);
  const dismissExitConfirm = useCallback(() => {
    soundEngine.play('PANEL_CLOSE');
    setShowExitConfirmDialog(false);
  }, []);

  const requestRestartLevel = useCallback(() => {
    const cur = activeLevelRef.current;
    if (!cur) return;
    if (movesTakenRef.current > 0 && cur.phase === 'IDLE') {
      soundEngine.play('PANEL_OPEN');
      setShowRestartConfirmDialog(true);
    } else {
      startLevel(cur.level.number);
    }
  }, [startLevel]);
  const dismissRestartConfirm = useCallback(() => {
    soundEngine.play('PANEL_CLOSE');
    setShowRestartConfirmDialog(false);
  }, []);
  const confirmRestartLevel = useCallback(() => {
    const cur = activeLevelRef.current;
    if (cur) startLevel(cur.level.number);
  }, [startLevel]);

  const openShop = useCallback(() => {
    soundEngine.play('PANEL_OPEN');
    haptics.tap();
    setShowShopDialog(true);
  }, []);
  const closeShop = useCallback(() => {
    soundEngine.play('PANEL_CLOSE');
    setShowShopDialog(false);
  }, []);
  const openDaily = useCallback(() => {
    soundEngine.play('PANEL_OPEN');
    haptics.tap();
    setShowDailyDialog(true);
  }, []);
  const closeDaily = useCallback(() => {
    soundEngine.play('PANEL_CLOSE');
    setShowDailyDialog(false);
  }, []);
  const openQuests = useCallback(() => {
    soundEngine.play('PANEL_OPEN');
    haptics.tap();
    setShowQuestsDialog(true);
  }, []);
  const closeQuests = useCallback(() => {
    soundEngine.play('PANEL_CLOSE');
    setShowQuestsDialog(false);
  }, []);
  const openRelicHall = useCallback(() => {
    soundEngine.play('PANEL_OPEN');
    haptics.tap();
    setShowRelicHallDialog(true);
  }, []);
  const closeRelicHall = useCallback(() => {
    soundEngine.play('PANEL_CLOSE');
    setShowRelicHallDialog(false);
  }, []);
  const openMilestoneVault = useCallback(() => {
    soundEngine.play('PANEL_OPEN');
    haptics.tap();
    setShowMilestoneVaultDialog(true);
  }, []);
  const closeMilestoneVault = useCallback(() => {
    soundEngine.play('PANEL_CLOSE');
    setShowMilestoneVaultDialog(false);
  }, []);
  const openAuthPrompt = useCallback(() => {
    soundEngine.play('PANEL_OPEN');
    setAuthErrorMessage(null);
    setShowAuthPromptDialog(true);
  }, []);
  const dismissAuthPrompt = useCallback(() => {
    soundEngine.play('PANEL_CLOSE');
    setAuthErrorMessage(null);
    setShowAuthPromptDialog(false);
  }, []);
  const openAvatarPicker = useCallback(() => {
    soundEngine.play('PANEL_OPEN');
    haptics.tap();
    setShowAvatarPickerDialog(true);
  }, []);
  const closeAvatarPicker = useCallback(() => {
    soundEngine.play('PANEL_CLOSE');
    setShowAvatarPickerDialog(false);
  }, []);
  const openDevConsole = useCallback(() => {
    soundEngine.play('PANEL_OPEN');
    haptics.tap();
    setShowSettingsDialog(false);
    setShowDevConsoleDialog(true);
  }, []);
  const closeDevConsole = useCallback(() => {
    soundEngine.play('PANEL_CLOSE');
    setShowDevConsoleDialog(false);
  }, []);

  const toggleQuickSound = useCallback(() => {
    updateSettings((s) => {
      const anyOn = s.musicEnabled || s.sfxEnabled;
      return { ...s, musicEnabled: !anyOn, sfxEnabled: !anyOn };
    });
    soundEngine.play('SETTINGS_TOGGLE');
  }, [updateSettings]);

  const playSettingsToggleSfx = useCallback(() => {
    soundEngine.play('SETTINGS_TOGGLE');
    haptics.tap();
  }, []);

  const resetSettings = useCallback(() => {
    soundEngine.play('SETTINGS_TOGGLE');
    haptics.tap();
    setSettings(resetStoredSettings());
  }, []);

  const selectPowerUp = useCallback(
    (type: PowerUpType) => {
      const state = activeLevelRef.current;
      if (!state || state.phase !== 'IDLE') return;
      const count = profileRef.current.powerUps[type] ?? 0;
      if (count <= 0) {
        soundEngine.play('INVALID_SWAP');
        haptics.invalid();
        return;
      }
      soundEngine.play('UI_PRESS');
      haptics.tap();
      setActiveLevel((prev) =>
        prev && prev.phase === 'IDLE'
          ? {
              ...prev,
              activePowerUp: prev.activePowerUp === type ? null : type,
              selectedCell: null,
              hintPair: null
            }
          : prev
      );
      restartHintTimer();
    },
    [restartHintTimer]
  );

  const onTileTapped = useCallback(
    (coord: GridCoord) => {
      const state = activeLevelRef.current;
      if (!state || state.phase !== 'IDLE') return;
      if (!isInsideMask(state.level.cellMask, coord.row, coord.col)) return;

      if (state.activePowerUp) {
        void executePowerUpAt(state.activePowerUp, coord);
        return;
      }

      if (!canSwapCell(state.obstacles, state.level.cellMask, coord)) {
        soundEngine.play('INVALID_SWAP');
        haptics.invalid();
        return;
      }

      const currentSel = state.selectedCell;
      if (!currentSel) {
        soundEngine.play('PIECE_SELECT');
        haptics.tap();
        setActiveLevel((prev) =>
          prev && prev.phase === 'IDLE' ? { ...prev, selectedCell: coord, hintPair: null } : prev
        );
        restartHintTimer();
      } else if (currentSel.row === coord.row && currentSel.col === coord.col) {
        soundEngine.play('UI_CLICK');
        setActiveLevel((prev) =>
          prev && prev.phase === 'IDLE' ? { ...prev, selectedCell: null, hintPair: null } : prev
        );
        restartHintTimer();
      } else if (areAdjacent(currentSel, coord)) {
        void attemptSwap(currentSel, coord);
      } else {
        soundEngine.play('PIECE_SELECT');
        haptics.tap();
        setActiveLevel((prev) =>
          prev && prev.phase === 'IDLE' ? { ...prev, selectedCell: coord, hintPair: null } : prev
        );
        restartHintTimer();
      }
    },
    [attemptSwap, executePowerUpAt, restartHintTimer]
  );

  const onSwipeSwap = useCallback(
    (from: GridCoord, to: GridCoord) => {
      const state = activeLevelRef.current;
      if (!state || state.phase !== 'IDLE' || state.activePowerUp !== null) return;
      if (!areAdjacent(from, to)) return;
      if (
        !canSwapCell(state.obstacles, state.level.cellMask, from) ||
        !canSwapCell(state.obstacles, state.level.cellMask, to)
      ) {
        soundEngine.play('INVALID_SWAP');
        haptics.invalid();
        return;
      }
      void attemptSwap(from, to);
    },
    [attemptSwap]
  );

  // Meta Actions
  const buyShopOffer = useCallback(
    (offer: ShopOffer) => {
      const cur = profileRef.current;
      if (cur.coins < offer.coinCost) {
        soundEngine.play('INVALID_SWAP');
        haptics.invalid();
        return;
      }
      soundEngine.play('REWARD_COLLECT');
      haptics.match();
      updateAndSaveProfile((prev) => {
        if (prev.coins < offer.coinCost) return prev;
        const nextPowerUps = { ...prev.powerUps };
        const qty = Math.max(1, offer.quantity);
        if (offer.isBundle) {
          ALL_POWERUP_TYPES.forEach((pu) => {
            nextPowerUps[pu] = (nextPowerUps[pu] ?? 0) + qty;
          });
        } else if (offer.powerUp) {
          nextPowerUps[offer.powerUp] = (nextPowerUps[offer.powerUp] ?? 0) + qty;
        }
        return {
          ...prev,
          coins: prev.coins - offer.coinCost,
          powerUps: nextPowerUps
        };
      });
    },
    [updateAndSaveProfile]
  );

  const claimDailyReward = useCallback(() => {
    const today = getCurrentEpochDay();
    if (!isDailyRewardReady(profileRef.current, today)) return;
    soundEngine.play('REWARD_COLLECT');
    haptics.victory();
    updateAndSaveProfile((prev) => {
      if (!isDailyRewardReady(prev, today)) return prev;
      const idx = Math.max(0, Math.min(DAILY_REWARD_CATALOG.length - 1, prev.dailyStreakDay - 1));
      const tier = DAILY_REWARD_CATALOG[idx];
      const nextPowerUps = { ...prev.powerUps };
      if (tier.powerUp) {
        nextPowerUps[tier.powerUp] = (nextPowerUps[tier.powerUp] ?? 0) + 1;
      }
      return {
        ...prev,
        coins: prev.coins + tier.coins,
        powerUps: nextPowerUps,
        dailyStreakDay: prev.dailyStreakDay >= 7 ? 1 : prev.dailyStreakDay + 1,
        lastDailyClaimEpochDay: today
      };
    });
  }, [updateAndSaveProfile]);

  const claimQuest = useCallback(
    (questId: string) => {
      const quest = QUEST_CATALOG.find((q) => q.id === questId);
      if (!quest || !isQuestClaimable(profileRef.current, quest)) return;
      soundEngine.play('REWARD_COLLECT');
      haptics.victory();
      updateAndSaveProfile((prev) => {
        if (!isQuestClaimable(prev, quest)) return prev;
        const nextPowerUps = { ...prev.powerUps };
        if (quest.powerUpReward) {
          nextPowerUps[quest.powerUpReward] = (nextPowerUps[quest.powerUpReward] ?? 0) + 1;
        }
        return {
          ...prev,
          coins: prev.coins + quest.coinReward,
          powerUps: nextPowerUps,
          claimedQuestIds: Array.from(new Set([...prev.claimedQuestIds, quest.id]))
        };
      });
    },
    [updateAndSaveProfile]
  );

  const claimAchievement = useCallback(
    (achievementId: string) => {
      const ach = ACHIEVEMENT_CATALOG.find((a) => a.id === achievementId);
      if (!ach || !isAchievementClaimable(profileRef.current, ach)) return;
      soundEngine.play('REWARD_COLLECT');
      haptics.victory();
      updateAndSaveProfile((prev) => {
        if (!isAchievementClaimable(prev, ach)) return prev;
        return {
          ...prev,
          coins: prev.coins + ach.coinReward,
          claimedAchievementIds: Array.from(new Set([...prev.claimedAchievementIds, ach.id]))
        };
      });
    },
    [updateAndSaveProfile]
  );

  const claimMilestoneReward = useCallback(
    (levelNumber: number) => {
      const milestone = MILESTONE_REWARDS.find((m) => m.level === levelNumber);
      if (!milestone || !isMilestoneClaimable(profileRef.current, milestone)) return;
      soundEngine.play('RELIC_UNLOCK');
      haptics.victory();
      updateAndSaveProfile((prev) => {
        if (!isMilestoneClaimable(prev, milestone)) return prev;
        const nextPowerUps = { ...prev.powerUps };
        ALL_POWERUP_TYPES.forEach((pu) => {
          const add = milestone.powerUps[pu] ?? 0;
          if (add > 0) {
            nextPowerUps[pu] = (nextPowerUps[pu] ?? 0) + add;
          }
        });
        return {
          ...prev,
          coins: prev.coins + milestone.coins,
          powerUps: nextPowerUps,
          claimedMilestoneLevels: Array.from(
            new Set([...prev.claimedMilestoneLevels, milestone.level])
          )
        };
      });
    },
    [updateAndSaveProfile]
  );

  const upgradeOrRestoreRelic = useCallback(
    (relicId: string) => {
      const def = relicById(relicId);
      const cur = profileRef.current;
      if (!def) return;
      const curLv = cur.relicLevels[relicId] ?? 0;
      if (curLv >= 3 || cur.highestUnlockedLevel < def.unlockAtLevel) {
        soundEngine.play('INVALID_SWAP');
        return;
      }
      const cost = curLv === 0 ? def.restoreCostBase : relicUpgradeCost(def, curLv);
      if (cur.coins < cost) {
        soundEngine.play('INVALID_SWAP');
        haptics.invalid();
        return;
      }
      soundEngine.play('RELIC_UNLOCK');
      haptics.victory();
      updateAndSaveProfile((prev) => {
        const nextLv = Math.min(3, (prev.relicLevels[relicId] ?? 0) + 1);
        const nextEquipped =
          !prev.equippedRelicIds.includes(relicId) && prev.equippedRelicIds.length < 2
            ? [...prev.equippedRelicIds, relicId]
            : prev.equippedRelicIds;
        return {
          ...prev,
          coins: prev.coins - cost,
          relicLevels: { ...prev.relicLevels, [relicId]: nextLv },
          equippedRelicIds: nextEquipped
        };
      });
    },
    [updateAndSaveProfile]
  );

  const toggleEquipRelic = useCallback(
    (relicId: string) => {
      if (profileRef.current.relicLevels[relicId] === undefined) return;
      soundEngine.play('UI_PRESS');
      haptics.tap();
      updateAndSaveProfile((prev) => {
        const nextEquipped = prev.equippedRelicIds.includes(relicId)
          ? prev.equippedRelicIds.filter((id) => id !== relicId)
          : [...prev.equippedRelicIds, relicId].slice(-2);
        return { ...prev, equippedRelicIds: nextEquipped };
      });
    },
    [updateAndSaveProfile]
  );

  const claimLiveEvent = useCallback(
    (event: LiveEvent) => {
      const cur = profileRef.current;
      if (!event.id || cur.claimedEventIds.includes(event.id)) return;
      const goal = safeParseEventGoalKind(event.goalKind);
      const progress =
        goal === 'WIN_LEVELS'
          ? cur.totalLevelsWon
          : goal === 'COLLECT_STARS'
          ? getTotalStars(cur)
          : goal === 'CLEAR_NIGHTMARES'
          ? cur.clearedNightmares.length
          : cur.totalPiecesMatched;
      if (progress < event.targetCount) return;

      soundEngine.play('REWARD_COLLECT');
      haptics.victory();
      updateAndSaveProfile((prev) => {
        const nextPowerUps = { ...prev.powerUps };
        if (ALL_POWERUP_TYPES.includes(event.rewardPowerUp as PowerUpType)) {
          const pu = event.rewardPowerUp as PowerUpType;
          nextPowerUps[pu] = (nextPowerUps[pu] ?? 0) + 1;
        }
        return {
          ...prev,
          coins: prev.coins + Math.max(0, event.rewardCoins),
          powerUps: nextPowerUps,
          claimedEventIds: Array.from(new Set([...prev.claimedEventIds, event.id]))
        };
      });
    },
    [updateAndSaveProfile]
  );

  const selectAvatarAndName = useCallback(
    (avatarId: string, displayName: string) => {
      soundEngine.play('RELIC_UNLOCK');
      haptics.victory();
      const cur = profileRef.current;
      const cleanName = displayName.trim().slice(0, 40) || cur.displayName;
      const unlocked = computeUnlockedAvatars(cur);
      const safeAvatar = unlocked.includes(avatarId) ? avatarId : cur.equippedAvatarId;
      updateAndSaveProfile((prev) => ({
        ...prev,
        displayName: cleanName,
        equippedAvatarId: safeAvatar,
        unlockedAvatars: unlocked
      }));
      setShowAvatarPickerDialog(false);
      if (currentUser) {
        void updateIdentity(cleanName, safeAvatar).catch((err) => {
          setOnlineStatusBanner(err instanceof Error ? err.message : String(err));
        });
      }
    },
    [currentUser, updateAndSaveProfile]
  );

  const triggerGoogleSignIn = useCallback(async () => {
    if (isSigningIn) return;
    setIsSigningIn(true);
    setAuthErrorMessage(null);
    try {
      await signInWithGooglePopup();
      setShowAuthPromptDialog(false);
    } catch (err) {
      const code = (err as { code?: string })?.code;
      if (code !== 'auth/popup-closed-by-user' && code !== 'auth/cancelled-popup-request') {
        setAuthErrorMessage(err instanceof Error ? err.message : 'Google Sign-In failed');
      }
    } finally {
      setIsSigningIn(false);
    }
  }, [isSigningIn]);

  const triggerSignOut = useCallback(async () => {
    await signOutUser();
  }, []);

  // Social & Admin actions
  const clearOnlineStatusBanner = useCallback(() => setOnlineStatusBanner(null), []);

  const sendFriendRequestAction = useCallback(
    async (myCard: PublicPlayerCard, target: PublicPlayerCard) => {
      try {
        await sendFriendRequest(myCard, target);
      } catch (err) {
        setOnlineStatusBanner(err instanceof Error ? err.message : String(err));
      }
    },
    []
  );

  const acceptFriendRequestAction = useCallback(async (friendshipId: string) => {
    try {
      await acceptFriendRequest(friendshipId);
    } catch (err) {
      setOnlineStatusBanner(err instanceof Error ? err.message : String(err));
    }
  }, []);

  const removeFriendshipAction = useCallback(async (friendshipId: string) => {
    try {
      await removeFriendship(friendshipId);
    } catch (err) {
      setOnlineStatusBanner(err instanceof Error ? err.message : String(err));
    }
  }, []);

  const sendFriendMessageAction = useCallback(
    async (
      chatId: string,
      myCard: PublicPlayerCard,
      memberUids: string[],
      text: string
    ): Promise<boolean> => {
      try {
        await sendFriendMessage(chatId, myCard, memberUids, text);
        return true;
      } catch (err) {
        setOnlineStatusBanner(err instanceof Error ? err.message : String(err));
        return false;
      }
    },
    []
  );

  const createClanAction = useCallback(
    async (
      myCard: PublicPlayerCard,
      name: string,
      desc: string,
      emblemId: string
    ): Promise<boolean> => {
      try {
        const clanId = await createClan(myCard, name, desc, emblemId);
        setSelectedClanId(clanId);
        return true;
      } catch (err) {
        setOnlineStatusBanner(err instanceof Error ? err.message : String(err));
        return false;
      }
    },
    []
  );

  const joinClanAction = useCallback(async (clan: Clan, myCard: PublicPlayerCard) => {
    try {
      await joinClan(clan, myCard);
      setSelectedClanId(clan.id);
    } catch (err) {
      setOnlineStatusBanner(err instanceof Error ? err.message : String(err));
    }
  }, []);

  const leaveClanAction = useCallback(
    async (clan: Clan, myCard: PublicPlayerCard) => {
      try {
        await leaveClan(clan, myCard);
        if (selectedClanId === clan.id) setSelectedClanId(null);
      } catch (err) {
        setOnlineStatusBanner(err instanceof Error ? err.message : String(err));
      }
    },
    [selectedClanId]
  );

  const sendClanMessageAction = useCallback(
    async (
      clanId: string,
      myCard: PublicPlayerCard,
      memberUids: string[],
      text: string
    ): Promise<boolean> => {
      try {
        await sendClanMessage(clanId, myCard, memberUids, text);
        return true;
      } catch (err) {
        setOnlineStatusBanner(err instanceof Error ? err.message : String(err));
        return false;
      }
    },
    []
  );

  const adminSaveConfigAction = useCallback(async (config: GameConfig, successMsg: string) => {
    try {
      await adminSaveConfig(config);
      setOnlineStatusBanner(successMsg);
    } catch (err) {
      setOnlineStatusBanner(err instanceof Error ? err.message : String(err));
    }
  }, []);

  const adminUpsertEventAction = useCallback(async (event: LiveEvent, successMsg: string) => {
    try {
      await adminUpsertEvent(event);
      setOnlineStatusBanner(successMsg);
    } catch (err) {
      setOnlineStatusBanner(err instanceof Error ? err.message : String(err));
    }
  }, []);

  const adminDeleteEventAction = useCallback(async (eventId: string) => {
    try {
      await adminDeleteEvent(eventId);
    } catch (err) {
      setOnlineStatusBanner(err instanceof Error ? err.message : String(err));
    }
  }, []);

  const adminSeedEventsAction = useCallback(async (successMsg: string) => {
    try {
      await adminSeedDefaultEvents();
      setOnlineStatusBanner(successMsg);
    } catch (err) {
      setOnlineStatusBanner(err instanceof Error ? err.message : String(err));
    }
  }, []);

  const adminUpdatePlayerAction = useCallback(
    async (
      targetUser: CloudUserProfile,
      coins: number,
      highestLevel: number,
      status: AccountStatus,
      powerUpGift: number,
      successMsg: string
    ) => {
      try {
        await adminUpdatePlayerAccount(targetUser, coins, highestLevel, status, powerUpGift);
        setOnlineStatusBanner(successMsg);
      } catch (err) {
        setOnlineStatusBanner(err instanceof Error ? err.message : String(err));
      }
    },
    []
  );

  // Cleanup timers on unmount
  useEffect(() => {
    const sessionRef = sessionIdRef;
    return () => {
      sessionRef.current++;
      stopLevelTimers();
    };
  }, [stopLevelTimers]);

  const isDailyReady = useMemo(
    () => isDailyRewardReady(profile, getCurrentEpochDay()),
    [profile]
  );

  const claimableTasksCount = useMemo(
    () =>
      QUEST_CATALOG.filter((q) => isQuestClaimable(profile, q)).length +
      ACHIEVEMENT_CATALOG.filter((a) => isAchievementClaimable(profile, a)).length,
    [profile]
  );

  const claimableMilestonesCount = useMemo(
    () => countClaimableMilestones(profile),
    [profile]
  );

  const value: GameContextValue = {
    route,
    profile,
    settings,
    strings,
    activeLevel,
    boardImpact,
    levelPreviewTarget,
    showSettingsDialog,
    showPauseDialog,
    showExitConfirmDialog,
    showRestartConfirmDialog,
    showShopDialog,
    showDailyDialog,
    showQuestsDialog,
    showRelicHallDialog,
    showMilestoneVaultDialog,
    showAuthPromptDialog,
    showAvatarPickerDialog,
    showDevConsoleDialog,
    currentUser,
    isSignedIn,
    isDeveloper,
    isSigningIn,
    authErrorMessage,
    remoteConfig,
    guestMaxLevel,
    globalCoinMultiplier,
    announcementText,
    accountStatus,
    isDailyReady,
    claimableTasksCount,
    claimableMilestonesCount,
    leaderboardState,
    activeEventsState,
    friendshipsState,
    openClansState,
    myClansState,
    friendMessagesState,
    clanMessagesState,
    adminUsersState,
    adminEventsState,
    selectedFriendChatId,
    selectedClanId,
    onlineStatusBanner,
    playUiClick,
    openLevelMap,
    openNightmareHub,
    openOnlineHub,
    navigateToMainMenuDirect,
    openLevelPreview,
    dismissLevelPreview,
    startLevel,
    skipNightmareLevel,
    openSettings,
    closeSettings,
    openPause,
    closePause,
    requestExitLevel,
    dismissExitConfirm,
    requestRestartLevel,
    dismissRestartConfirm,
    confirmRestartLevel,
    openShop,
    closeShop,
    openDaily,
    closeDaily,
    openQuests,
    closeQuests,
    openRelicHall,
    closeRelicHall,
    openMilestoneVault,
    closeMilestoneVault,
    openAuthPrompt,
    dismissAuthPrompt,
    openAvatarPicker,
    closeAvatarPicker,
    openDevConsole,
    closeDevConsole,
    toggleQuickSound,
    updateSettings,
    playSettingsToggleSfx,
    resetSettings,
    selectPowerUp,
    onTileTapped,
    onSwipeSwap,
    buyShopOffer,
    claimDailyReward,
    claimQuest,
    claimAchievement,
    claimMilestoneReward,
    upgradeOrRestoreRelic,
    toggleEquipRelic,
    claimLiveEvent,
    selectAvatarAndName,
    triggerGoogleSignIn,
    triggerSignOut,
    selectFriendChat: setSelectedFriendChatId,
    selectClanChat: setSelectedClanId,
    clearOnlineStatusBanner,
    sendFriendRequestAction,
    acceptFriendRequestAction,
    removeFriendshipAction,
    sendFriendMessageAction,
    createClanAction,
    joinClanAction,
    leaveClanAction,
    sendClanMessageAction,
    adminSaveConfigAction,
    adminUpsertEventAction,
    adminDeleteEventAction,
    adminSeedEventsAction,
    adminUpdatePlayerAction
  };

  return <GameContext.Provider value={value}>{children}</GameContext.Provider>;
};

export function useGame(): GameContextValue {
  const ctx = useContext(GameContext);
  if (!ctx) throw new Error('useGame must be used inside GameProvider');
  return ctx;
}
