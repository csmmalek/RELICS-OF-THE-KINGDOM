import {
  BoardShapeKind,
  GameLanguage,
  GravityDirection,
  NightmareScenario,
  ObstacleGoalKind,
  RelicBuffType
} from '../types/game';
import { getRemoteLevelCustomName } from '../data/levelCatalog';

export interface GameStrings {
  gameTitle: string;
  gameSubtitle: string;
  play: string;
  settings: string;
  levelMapTitle: string;
  nightmareModeTitle: string;
  nightmareModeSubtitle: string;
  nightmareDangerLabel: string;
  nightmareTimerLabel: string;
  skipNightmare: string;
  kingSavedTitle: string;
  kingDoomedTitle: string;
  levelPrefix: (n: number) => string;
  chapterNames: string[];
  moves: string;
  goals: string;
  score: string;
  bestScoreLabel: string;
  targetScore: string;
  pause: string;
  resume: string;
  restart: string;
  replay: string;
  mainMenu: string;
  nextLevel: string;
  retry: string;
  close: string;
  confirm: string;
  cancel: string;
  claim: string;
  claimed: string;
  buy: string;
  equip: string;
  unequip: string;
  equipped: string;
  restore: string;
  maxLevelLabel: string;
  locked: string;
  levelComplete: string;
  levelFailed: string;
  outOfMovesMessage: string;
  dangerOverwhelmedMessage: string;
  timerExpiredMessage: string;
  rewardsEarned: string;
  coinsLabel: string;
  ownedLabel: (count: number) => string;
  lockedLevelNote: (prev: number) => string;
  confirmExitTitle: string;
  confirmExitBody: string;
  confirmRestartBody: string;
  reshufflingNotice: string;
  targetingPrompt: (name: string) => string;
  cancelTargeting: string;
  comboCallout: (count: number) => string;
  comboTierCallout: (wave: number) => string | null;
  feverCallout: string;
  comboMeterLabel: string;
  specialCreatedCallout: (name: string) => string;
  // Meta Hubs
  shopTitle: string;
  dailyTitle: string;
  questsTitle: string;
  questsTab: string;
  achievementsTab: string;
  relicHallTitle: string;
  relicLoadoutHint: string;
  dayPrefix: (d: number) => string;
  dailyReadyBadge: string;
  dailyAlreadyClaimed: string;
  bundleName: string;
  bundleDesc: string;
  megaBundleName: string;
  megaBundleDesc: string;
  milestoneVaultTitle: string;
  milestoneVaultSubtitle: string;
  milestoneChestLabel: (lv: number) => string;
  milestoneUnlockNote: (lv: number) => string;
  magicSurgeBadge: (count: number) => string;
  treasureRushBadge: string;
  bossStageBadge: string;
  // Obstacles & Board Shapes & Gravity
  obstacleIce: string;
  obstacleCrate: string;
  obstacleLock: string;
  obstacleStone: string;
  obstacleSeal: string;
  obstacleMonster: string;
  obstacleFire: string;
  obstacleWater: string;
  obstacleChest: string;
  shapeName: (shape: BoardShapeKind) => string;
  gravityName: (g: GravityDirection) => string;
  obstacleGoalLabel: (kind: ObstacleGoalKind) => string;
  // Settings
  settingsTitle: string;
  masterVolume: string;
  musicVolume: string;
  sfxVolume: string;
  musicToggle: string;
  sfxToggle: string;
  vibrationToggle: string;
  languageLabel: string;
  arabicOption: string;
  englishOption: string;
  graphicsQualityLabel: string;
  qualityLow: string;
  qualityMedium: string;
  qualityHigh: string;
  resetSettings: string;
  backButton: string;
  // Powerups
  powerHammer: string;
  powerBomb: string;
  powerLightning: string;
  powerSeal: string;
  // Relics / Quests / Achievements / Nightmare Scenarios
  relicNames: Record<string, string>;
  relicBuffText: (type: RelicBuffType, v: number) => string;
  questTitles: Record<string, string>;
  achievementTitles: Record<string, string>;
  nightmareTitle: (s: NightmareScenario) => string;
  nightmareDesc: (s: NightmareScenario) => string;
  levelName: (n: number) => string;
  // Auth, Guest & Profile Avatars
  guestModeBadge: string;
  linkedGoogleBadge: string;
  guestTrialBanner: (maxLv: number) => string;
  linkGoogleTitle: string;
  linkGoogleBody: string;
  signInWithGoogle: string;
  continueAsGuest: string;
  signOut: string;
  displayNameLabel: string;
  saveIdentity: string;
  avatarsTitle: string;
  avatarUnlocked: string;
  avatarNames: Record<string, string>;
  avatarUnlockHints: Record<string, string>;
  accountSuspendedNotice: string;
  // Online Hub
  onlineHubTitle: string;
  leaderboardTab: string;
  clansTab: string;
  friendsTab: string;
  eventsTab: string;
  youTag: string;
  vipTag: string;
  devTag: string;
  createClanTitle: string;
  clanNameHint: string;
  clanDescHint: string;
  createClanButton: string;
  joinClanButton: string;
  leaveClanButton: string;
  openChatButton: string;
  myClanHeader: string;
  discoverClansHeader: string;
  membersLabel: (c: number) => string;
  pendingRequestsHeader: string;
  myFriendsHeader: string;
  discoverPlayersHeader: string;
  addFriendButton: string;
  friendPendingTag: string;
  acceptButton: string;
  declineButton: string;
  chatHint: string;
  sendButton: string;
  noMessagesYet: string;
  noEventsYet: string;
  eventDailyLabel: string;
  eventWeeklyLabel: string;
  eventSeasonalLabel: string;
  eventProgressLabel: (cur: number, tgt: number) => string;
  // Developer Control Panel
  devConsoleButton: string;
  devConsoleTitle: string;
  devTabConfig: string;
  devTabEvents: string;
  devTabAccounts: string;
  devGuestLimitLabel: (n: number) => string;
  devCoinMultLabel: (m: number) => string;
  devAnnouncementArHint: string;
  devAnnouncementEnHint: string;
  devSeasonArHint: string;
  devSeasonEnHint: string;
  devMaintenanceLabel: string;
  devSaveConfigButton: string;
  devSeedEventsButton: string;
  devAddEventTitle: string;
  devEventTitleArHint: string;
  devEventTitleEnHint: string;
  devEventDescArHint: string;
  devEventDescEnHint: string;
  devPublishEventButton: string;
  devGiftPlayerButton: string;
  devUnlockMaxButton: string;
  devSavedSuccess: string;
  loadingLabel: string;
  // GitHub OTA & Live Events
  liveEventsButton: string;
  liveEventsTitle: string;
  liveEventsSubtitle: string;
  serverSyncLabel: string;
  serverSourceGithub: string;
  serverSourceLocal: string;
  serverSourceCache: string;
  serverSyncing: string;
  serverOffline: string;
  syncNowButton: string;
  updateAvailableTitle: string;
  newContentArrivedBanner: (rev: number, levelsCount: number) => string;
  currentVersionLabel: string;
  latestVersionLabel: string;
  downloadUpdateButton: string;
  otaUpToDateNote: string;
  otaStagesLoadedLabel: (count: number) => string;
  otaEventsLoadedLabel: (count: number) => string;
  devTabGithubOta: string;
  devOtaUrlLabel: string;
  devSaveAndSyncOta: string;
  devAddStageTitle: string;
  devAddOtaEventTitle: string;
  devDownloadJsonButton: string;
  devCopyJsonButton: string;
  devCopiedJsonNotice: string;
  devOtaGuideText: string;
}

const ARABIC_CHAPTER_PLACES = [
  'ساحة القلعة',
  'أبراج السحر',
  'عرش الآثار',
  'وادي الفجر البلوري',
  'قاعات العاصفة',
  'معبد اللهب الأبدي',
  'الهاوية المتجمدة',
  'أبراج المجرة',
  'خزانة الياقوت',
  'القلعة السماوية'
];

const ENGLISH_CHAPTER_PLACES = [
  'Courtyard Bastions',
  'Arcane Spires',
  'Sunspire Throne',
  'Crystal Dawn Vale',
  'Storm Halls',
  'Flame Sanctum',
  'Glacial Abyss',
  'Starlight Keep',
  'Ruby Treasury',
  'Celestial Citadel'
];

function chapterIndexForLevel(n: number): number {
  if (n <= 10) return 0;
  if (n <= 20) return 1;
  if (n <= 30) return 2;
  if (n <= 50) return 3;
  if (n <= 75) return 4;
  if (n <= 100) return 5;
  if (n <= 125) return 6;
  if (n <= 150) return 7;
  if (n <= 175) return 8;
  return 9;
}

const ARABIC_LEVEL_NAMES = [
  'بوابة الساحة', 'ماسة الحرس', 'الكنوز الساقطة', 'كابوس: القلعة المحترقة', 'ممر الجليد الأيمن',
  'زاوية الصناديق', 'جزر البوابات', 'جسر الأقفال المقلوب', 'كابوس: ارتفاع المياه', 'حصن الوحوش',
  'قاعة المرايا', 'برج الصقيع', 'الجزيرة المزدوجة', 'كابوس: هجوم التنين', 'متاهة الكريستال',
  'أختام الساحر', 'نصل البوابات', 'كابوس: انهيار البرج', 'المخزن المعلق', 'حارس القمة',
  'عرش الشمس', 'كابوس: الفخ السام', 'جدار الصقيع', 'أقفال العرش', 'كابوس: الهروب من الحمم',
  'خزائن الذهب', 'قاعة الأسرار', 'كابوس: السجن الجليدي', 'التاج المفقود', 'كابوس: سقوط الصخور'
];

const ENGLISH_LEVEL_NAMES = [
  'Courtyard Gate', 'Diamond Guard', 'Sunken Chests', 'Nightmare: Burning Castle', 'Rightward Frost',
  'L-Bastion Crates', 'Portal Islands', 'Upside-Down Locks', 'Nightmare: Rising Water', 'Hollow Citadel',
  'Mirror Hall', 'Frost Spire', 'Twin Portals', 'Nightmare: Dragon Attack', 'Crystal Maze',
  'Wizard Seals', 'Portal Rampart', 'Nightmare: Collapsing Tower', 'Skyward Keep', 'Spire Guardian',
  'Sunspire Gate', 'Nightmare: Poisonous Trap', 'Wall of Frost', 'Throne Locks', 'Nightmare: Lava Escape',
  'Golden Vaults', 'Secret Sanctum', 'Nightmare: Frozen Prison', 'Lost Diadem', 'Nightmare: Falling Stones'
];

const ARABIC_EXTRA_NOUNS = [
  'بوابة الجواهر', 'حصن الياقوت', 'شلال الزمرد', 'برج البرق', 'جسر البوابات',
  'خزانة الملك', 'متاهة الصقيع', 'قاعة الأختام', 'تاج القمر', 'مرصد النجوم'
];

const ENGLISH_EXTRA_NOUNS = [
  'Jewel Gate', 'Ruby Bastion', 'Emerald Cascade', 'Lightning Spire', 'Portal Bridge',
  'Royal Treasury', 'Frost Labyrinth', 'Seal Chamber', 'Moonlight Crown', 'Star Observatory'
];

function getArabicLevelName(n: number): string {
  const remote = getRemoteLevelCustomName(n, 'ar');
  if (remote) return remote;
  if (n <= ARABIC_LEVEL_NAMES.length) return ARABIC_LEVEL_NAMES[n - 1];
  if (n > 200) return `مرحلة إضافية ${n}`;
  const ch = ARABIC_CHAPTER_PLACES[chapterIndexForLevel(n)];
  if ([50, 75, 100, 125, 150, 175, 200].includes(n)) {
    return `زعيم الفصل: ${ch}`;
  }
  if (n % 10 === 0) return `سباق الكنوز: ${ch}`;
  if (n % 5 === 0) return `اندفاع السحر: ${ch}`;
  const noun = ARABIC_EXTRA_NOUNS[(n - 31) % ARABIC_EXTRA_NOUNS.length];
  return `${noun} — ${ch}`;
}

function getEnglishLevelName(n: number): string {
  const remote = getRemoteLevelCustomName(n, 'en');
  if (remote) return remote;
  if (n <= ENGLISH_LEVEL_NAMES.length) return ENGLISH_LEVEL_NAMES[n - 1];
  if (n > 200) return `Bonus Stage ${n}`;
  const ch = ENGLISH_CHAPTER_PLACES[chapterIndexForLevel(n)];
  if ([50, 75, 100, 125, 150, 175, 200].includes(n)) {
    return `Chapter Boss: ${ch}`;
  }
  if (n % 10 === 0) return `Treasure Rush: ${ch}`;
  if (n % 5 === 0) return `Magic Surge: ${ch}`;
  const noun = ENGLISH_EXTRA_NOUNS[(n - 31) % ENGLISH_EXTRA_NOUNS.length];
  return `${noun} — ${ch}`;
}

function buildStrings(base: Omit<GameStrings, 'obstacleGoalLabel'>): GameStrings {
  return {
    ...base,
    obstacleGoalLabel(kind: ObstacleGoalKind): string {
      switch (kind) {
        case 'ICE':
          return base.obstacleIce;
        case 'CRATE':
          return base.obstacleCrate;
        case 'LOCK':
          return base.obstacleLock;
        case 'STONE':
          return base.obstacleStone;
        case 'SEAL':
          return base.obstacleSeal;
        case 'MONSTER':
          return base.obstacleMonster;
        case 'FIRE':
          return base.obstacleFire;
        case 'WATER':
          return base.obstacleWater;
        case 'CHEST':
          return base.obstacleChest;
        case 'SCORE':
          return base.targetScore;
      }
    }
  };
}

const ArabicStrings = buildStrings({
  gameTitle: 'آثار المملكة',
  gameSubtitle: 'النسخة الفائقة المتكاملة',
  play: 'العب الآن',
  settings: 'الإعدادات',
  levelMapTitle: 'خريطة المملكة',
  nightmareModeTitle: 'كابوس الملك',
  nightmareModeSubtitle: 'أنقذ الملك قبل فوات الأوان',
  nightmareDangerLabel: 'خطر الكابوس',
  nightmareTimerLabel: 'الوقت',
  skipNightmare: 'تخطي التحدي',
  kingSavedTitle: 'تم إنقاذ الملك!',
  kingDoomedTitle: 'فشل الإنقاذ!',
  levelPrefix: (n) => `المرحلة ${n}`,
  chapterNames: [
    'الفصل ١: ساحة القلعة',
    'الفصل ٢: أبراج السحر',
    'الفصل ٣: عرش الآثار',
    'الفصل ٤: وادي الفجر البلوري',
    'الفصل ٥: قاعات العاصفة',
    'الفصل ٦: معبد اللهب الأبدي',
    'الفصل ٧: الهاوية المتجمدة',
    'الفصل ٨: أبراج المجرة',
    'الفصل ٩: خزانة الياقوت',
    'الفصل ١٠: القلعة السماوية'
  ],
  moves: 'الحركات',
  goals: 'الأهداف',
  score: 'النقاط',
  bestScoreLabel: 'أفضل نتيجة',
  targetScore: 'نقاط الهدف',
  pause: 'إيقاف مؤقت',
  resume: 'استئناف',
  restart: 'إعادة المرحلة',
  replay: 'إعادة اللعب',
  mainMenu: 'القائمة الرئيسية',
  nextLevel: 'المرحلة التالية',
  retry: 'إعادة المحاولة',
  close: 'إغلاق',
  confirm: 'تأكيد',
  cancel: 'إلغاء',
  claim: 'استلام',
  claimed: 'تم الاستلام',
  buy: 'شراء',
  equip: 'تجهيز',
  unequip: 'إلغاء التجهيز',
  equipped: 'مجهز',
  restore: 'ترقية',
  maxLevelLabel: 'أقصى مستوى',
  locked: 'مقفل',
  levelComplete: 'اكتملت المرحلة!',
  levelFailed: 'انتهت المحاولة!',
  outOfMovesMessage: 'نفدت الحركات قبل إكمال جميع الأهداف الملكية.',
  dangerOverwhelmedMessage: 'بلغ الخطر ذروته قبل إتمام إنقاذ الملك!',
  timerExpiredMessage: 'انتهى الوقت المحدد قبل إنقاذ الملك!',
  rewardsEarned: 'المكافآت المكتسبة',
  coinsLabel: 'عملة',
  ownedLabel: (c) => `المملوك: ${c}`,
  lockedLevelNote: (prev) => `أكمل المرحلة ${prev} أولاً لفتح هذه المرحلة`,
  confirmExitTitle: 'مغادرة المرحلة؟',
  confirmExitBody: 'سيتم فقدان التقدم غير المحفوظ في هذه المرحلة.',
  confirmRestartBody: 'هل تريد إعادة تشغيل المرحلة من البداية؟',
  reshufflingNotice: 'لا توجد حركات متاحة — إعادة خلط اللوحة!',
  targetingPrompt: (name) => `اختر خانة لتفعيل: ${name}`,
  cancelTargeting: 'إلغاء',
  comboCallout: (count) => `تتابع ملكي ×${count}!`,
  comboTierCallout: (wave) => {
    if (wave === 2) return 'ممتاز! تتابع ×2';
    if (wave === 3) return 'رائع! تتابع ×3';
    if (wave === 4) return 'مذهل! تتابع ×4';
    if (wave === 5) return 'تتابع ملكي ×5!';
    if (wave >= 6) return `لا يُصدّق! تتابع ×${wave}!`;
    return null;
  },
  feverCallout: 'حمى التتابع الملكية! ×2 نقاط',
  comboMeterLabel: 'طاقة الكومبو',
  specialCreatedCallout: (name) => `تم صنع ${name}!`,
  shopTitle: 'متجر المملكة',
  dailyTitle: 'المكافآت اليومية',
  questsTitle: 'المهام والإنجازات',
  questsTab: 'المهام',
  achievementsTab: 'الإنجازات',
  relicHallTitle: 'قاعة الآثار الملكية',
  relicLoadoutHint: 'جهّز حتى أثرين لمنح قدرات دائمة داخل المراحل',
  dayPrefix: (d) => `اليوم ${d}`,
  dailyReadyBadge: 'مكافأة جاهزة!',
  dailyAlreadyClaimed: 'تم استلام مكافأة اليوم — عد غداً!',
  bundleName: 'صندوق الترسانة الملكي',
  bundleDesc: '+١ من كل أداة مساعدة',
  megaBundleName: 'حزمة الإمبراطور الماسية',
  megaBundleDesc: '+٣ من كل أداة مساعدة خارقة',
  milestoneVaultTitle: 'خزائن الكنوز الملكية',
  milestoneVaultSubtitle: 'افتح صناديق الجوائز الثمينة كل عدة مراحل حتى ٢٠٠',
  milestoneChestLabel: (lv) => `كنز المرحلة ${lv}`,
  milestoneUnlockNote: (lv) => `أكمل المرحلة ${lv} لفتح الخزنة`,
  magicSurgeBadge: (count) => `اندفاع سحري +${count}`,
  treasureRushBadge: 'سباق الكنوز',
  bossStageBadge: 'قلعة الزعيم',
  obstacleIce: 'الجليد',
  obstacleCrate: 'الصناديق',
  obstacleLock: 'الأقفال',
  obstacleStone: 'الصخور',
  obstacleSeal: 'الأختام',
  obstacleMonster: 'الوحوش',
  obstacleFire: 'النيران',
  obstacleWater: 'المياه',
  obstacleChest: 'الكنوز',
  shapeName: (shape) => {
    switch (shape) {
      case 'RECTANGLE': return 'لوحة مستطيلة';
      case 'VERTICAL': return 'لوحة عمودية';
      case 'HORIZONTAL': return 'لوحة أفقية';
      case 'DIAMOND': return 'لوحة ماسية';
      case 'CROSS': return 'لوحة متقاطعة';
      case 'L_SHAPE': return 'لوحة بشكل L';
      case 'T_SHAPE': return 'لوحة بشكل T';
      case 'PORTAL_ISLANDS': return 'جزر البوابات';
      case 'CITADEL_HOLED': return 'قلعة مجوفة';
      case 'TWIN_CHAMBERS': return 'القاعتان التوأم';
      case 'ROYAL_CROWN': return 'لوحة التاج الملكي';
      case 'OCTAGON_BASTION': return 'حصن المثمّن';
      case 'IRREGULAR': return 'مخطط ملكي خاص';
    }
  },
  gravityName: (g) => {
    switch (g) {
      case 'DOWN': return 'جاذبية للأسفل';
      case 'UP': return 'جاذبية للأعلى';
      case 'LEFT': return 'جاذبية لليسار';
      case 'RIGHT': return 'جاذبية لليمين';
    }
  },
  settingsTitle: 'الإعدادات',
  masterVolume: 'مستوى الصوت العام',
  musicVolume: 'مستوى الموسيقى',
  sfxVolume: 'مستوى المؤثرات',
  musicToggle: 'الموسيقى',
  sfxToggle: 'المؤثرات الصوتية',
  vibrationToggle: 'الاهتزاز',
  languageLabel: 'اللغة',
  arabicOption: 'العربية',
  englishOption: 'English',
  graphicsQualityLabel: 'جودة الرسوميات',
  qualityLow: 'منخفضة',
  qualityMedium: 'متوسطة',
  qualityHigh: 'عالية',
  resetSettings: 'إعادة ضبط الإعدادات',
  backButton: 'رجوع',
  powerHammer: 'المطرقة الملكية',
  powerBomb: 'قنبلة التاج',
  powerLightning: 'صاروخ البرق',
  powerSeal: 'الجرم القزحي',
  relicNames: {
    relic_crown_regent: 'تاج الوصي الأول',
    relic_frost_chalice: 'كأس الجليد الأزلي',
    relic_golden_compass: 'بوصلة الخزانة',
    relic_storm_blade: 'نصل العاصفة',
    relic_emerald_scepter: 'صولجان الزمرد',
    relic_iron_bastion: 'درع الحصن الحديدي',
    relic_astral_orb: 'كرة النجوم',
    relic_sun_diadem: 'إكليل الشمس الأعظم',
    relic_ruby_gauntlet: 'قفاز الياقوت الملكي',
    relic_sapphire_aegis: 'درع الزفير الأبدي',
    relic_galaxy_crown: 'تاج المجرة السماوي',
    relic_emperor_seal: 'ختم الإمبراطور الأعظم'
  },
  relicBuffText: (type, v) => {
    switch (type) {
      case 'EXTRA_MOVES': return `+${v} حركات إضافية في كل مرحلة`;
      case 'SCORE_BOOST_PERCENT': return `+${v}% نقاط إضافية للمطابقات`;
      case 'COIN_BOOST_PERCENT': return `+${v}% عملات إضافية عند الفوز`;
      case 'STARTING_SPECIAL': return `يبدأ المرحلة بـ ${v} قطعة خاصة`;
    }
  },
  questTitles: {
    q_match_80: 'طابق ٨٠ قطعة ملكية',
    q_special_10: 'اصنع ١٠ قطع خاصة',
    q_obs_20: 'حطّم ٢٠ عائقاً',
    q_win_3: 'أكمل ٣ مراحل بنجاح',
    q_match_250: 'طابق ٢٥٠ قطعة ملكية',
    q_obs_60: 'حطّم ٦٠ عائقاً في الحملة',
    q_win_15: 'انتصر في ١٥ مرحلة',
    q_special_40: 'اصنع ٤٠ قطعة خاصة خارقة',
    q_match_800: 'طابق ٨٠٠ جوهرة ملكية'
  },
  achievementTitles: {
    ach_stars_15: 'جامع النجوم (١٥ نجمة)',
    ach_stars_45: 'حارس النجوم (٤٥ نجمة)',
    ach_stars_150: 'أمير الكوكبة (١٥٠ نجمة)',
    ach_stars_300: 'سيد المجرة (٣٠٠ نجمة)',
    ach_stars_500: 'أسطورة السماء (٥٠٠ نجمة)',
    ach_lvl_10: 'فاتح ساحة القلعة',
    ach_lvl_20: 'فاتح أبراج السحر',
    ach_lvl_30: 'بطل عرش الآثار',
    ach_lvl_50: 'قاهر قلعة الزعيم ٥٠',
    ach_lvl_100: 'فاتح المئوية الملكية',
    ach_lvl_150: 'حامي خزانة الياقوت',
    ach_lvl_200: 'إمبراطور المراحل ٢٠٠',
    ach_nightmare_4: 'منقذ الملك (٤ كوابيس)',
    ach_nightmare_12: 'قاهر جميع أنواع الكوابيس'
  },
  nightmareTitle: (s) => {
    switch (s) {
      case 'BURNING_CASTLE': return 'القلعة المحترقة';
      case 'DRAGON_ATTACK': return 'هجوم التنين';
      case 'RISING_WATER': return 'ارتفاع المياه';
      case 'COLLAPSING_TOWER': return 'انهيار البرج';
      case 'POISONOUS_TRAP': return 'الفخ السام';
      case 'LAVA_ESCAPE': return 'الهروب من الحمم';
      case 'FROZEN_PRISON': return 'السجن الجليدي';
      case 'FALLING_STONES': return 'سقوط الصخور';
    }
  },
  nightmareDesc: (s) => {
    switch (s) {
      case 'BURNING_CASTLE': return 'أطفئ النيران وأنقذ القلعة قبل أن تحاصر الملك!';
      case 'DRAGON_ATTACK': return 'اهزم وحوش التنين واجمع الدروع لحماية الملك!';
      case 'RISING_WATER': return 'حطم الصناديق والأختام قبل أن يغمر الفيضان القاعة!';
      case 'COLLAPSING_TOWER': return 'كسّر الصخور والأقفال قبل انهيار البرج!';
      case 'POISONOUS_TRAP': return 'أزل الجرعات والأخطار المتحركة قبل نفاد الوقت!';
      case 'LAVA_ESCAPE': return 'أوصل صناديق الكنز عبر البوابات لإنقاذ الملك!';
      case 'FROZEN_PRISON': return 'حطم الجليد والأقفال لتحرير الملك المتجمد!';
      case 'FALLING_STONES': return 'فجّر الصخور المتساقطة قبل أن تسحق الملك!';
    }
  },
  levelName: (n) => getArabicLevelName(n),
  guestModeBadge: 'وضع الضيف',
  linkedGoogleBadge: 'متصل بحساب جوجل',
  guestTrialBanner: (maxLv) => `وضع الضيف: متاح حتى المرحلة ${maxLv} — اربط جوجل للحفظ واللعب أونلاين`,
  linkGoogleTitle: 'اربط حسابك بجوجل',
  linkGoogleBody: 'اكتملت فترة تجربة الضيف أو فتحت ميزة أونلاين! سجّل الدخول بحساب جوجل لحفظ تقدمك ومنافسة اللاعبين.',
  signInWithGoogle: 'تسجيل الدخول بحساب جوجل',
  continueAsGuest: 'متابعة كضيف',
  signOut: 'تسجيل الخروج',
  displayNameLabel: 'الاسم الملكي',
  saveIdentity: 'حفظ الهوية',
  avatarsTitle: 'صور البروفايل الملكية',
  avatarUnlocked: 'مفتوحة',
  avatarNames: {
    avatar_prince: 'الأمير الملكي',
    avatar_king: 'الملك المتوّج',
    avatar_knight: 'فارس الحصن',
    avatar_queen: 'ملكة الزمرد',
    avatar_sorceress: 'ساحرة البلاط',
    avatar_guardian: 'حارس الدرع',
    avatar_dragon: 'حامي التنين',
    avatar_emperor: 'إمبراطور الآثار'
  },
  avatarUnlockHints: {
    avatar_prince: 'متاحة منذ البداية',
    avatar_king: 'تُفتح بعد المرحلة ٣',
    avatar_knight: 'تُفتح بعد المرحلة ٥',
    avatar_queen: 'تُفتح بعد تجاوز ١ كابوس',
    avatar_sorceress: 'تُفتح بعد المرحلة ١١',
    avatar_guardian: 'تُفتح عند جمع ٢٥ نجمة',
    avatar_dragon: 'تُفتح بعد تجاوز ٤ كوابيس',
    avatar_emperor: 'تُفتح عند الوصول للمرحلة ٣٠'
  },
  accountSuspendedNotice: 'تم تعليق هذا الحساب مؤقتاً من لوحة المطور.',
  onlineHubTitle: 'المملكة أونلاين',
  leaderboardTab: 'التصنيف',
  clansTab: 'المجموعات',
  friendsTab: 'الأصدقاء',
  eventsTab: 'الأحداث',
  youTag: 'أنت',
  vipTag: 'VIP',
  devTag: 'المطور',
  createClanTitle: 'تأسيس مجموعة ملكية',
  clanNameHint: 'اسم المجموعة',
  clanDescHint: 'وصف المجموعة',
  createClanButton: 'إنشاء المجموعة',
  joinClanButton: 'انضمام',
  leaveClanButton: 'مغادرة',
  openChatButton: 'المراسلة',
  myClanHeader: 'مجموعتي',
  discoverClansHeader: 'استكشاف المجموعات',
  membersLabel: (c) => `${c} أعضاء`,
  pendingRequestsHeader: 'طلبات الصداقة الواردة',
  myFriendsHeader: 'أصدقائي',
  discoverPlayersHeader: 'لاعبون مقترحون',
  addFriendButton: 'إضافة صديق',
  friendPendingTag: 'معلّق',
  acceptButton: 'قبول',
  declineButton: 'رفض',
  chatHint: 'اكتب رسالة ملكية...',
  sendButton: 'إرسال',
  noMessagesYet: 'لا توجد رسائل بعد — ابدأ المحادثة!',
  noEventsYet: 'لا توجد أحداث نشطة حالياً — ترقّب التحديث القادم!',
  eventDailyLabel: 'حدث يومي',
  eventWeeklyLabel: 'حدث أسبوعي',
  eventSeasonalLabel: 'حدث موسمي',
  eventProgressLabel: (cur, tgt) => `التقدم: ${cur} / ${tgt}`,
  devConsoleButton: 'لوحة تحكم المطور',
  devConsoleTitle: 'لوحة تحكم المطور',
  devTabConfig: 'إعدادات اللعبة',
  devTabEvents: 'الأحداث الحية',
  devTabAccounts: 'حسابات اللاعبين',
  devGuestLimitLabel: (n) => `حد مراحل الضيف قبل جوجل: ${n}`,
  devCoinMultLabel: (m) => `مضاعف العملات العالمي: ×${m}`,
  devAnnouncementArHint: 'إعلان ملكي (عربي)',
  devAnnouncementEnHint: 'إعلان ملكي (إنجليزي)',
  devSeasonArHint: 'عنوان الموسم (عربي)',
  devSeasonEnHint: 'عنوان الموسم (إنجليزي)',
  devMaintenanceLabel: 'وضع الصيانة / تنبيه الخادم',
  devSaveConfigButton: 'حفظ الإعدادات السحابية',
  devSeedEventsButton: 'نشر أحداث يومية وأسبوعية وموسمية جاهزة',
  devAddEventTitle: 'إضافة حدث جديد',
  devEventTitleArHint: 'عنوان الحدث (عربي)',
  devEventTitleEnHint: 'عنوان الحدث (إنجليزي)',
  devEventDescArHint: 'وصف الحدث (عربي)',
  devEventDescEnHint: 'وصف الحدث (إنجليزي)',
  devPublishEventButton: 'نشر الحدث الآن',
  devGiftPlayerButton: '+٥٠٠ عملة و ترقية',
  devUnlockMaxButton: 'فتح ٢٠٠ مرحلة',
  devSavedSuccess: 'تم الحفظ في السحابة بنجاح!',
  loadingLabel: 'جاري التحميل...',
  liveEventsButton: 'الأحداث الحية',
  liveEventsTitle: 'أحداث المملكة المباشرة',
  liveEventsSubtitle: 'تُحدَّث الأحداث والجوائز تلقائياً من خادم GitHub عند توفر الإنترنت',
  serverSyncLabel: 'خادم GitHub',
  serverSourceGithub: 'متصل بـ GitHub المباشر',
  serverSourceLocal: 'الحزمة المحلية المباشرة',
  serverSourceCache: 'محفوظ للاستخدام دون إنترنت',
  serverSyncing: 'جاري التحقق من التحديثات...',
  serverOffline: 'وضع عدم الاتصال (محفوظ محلياً)',
  syncNowButton: 'مزامنة الآن',
  updateAvailableTitle: 'تحديث الخادم المباشر',
  newContentArrivedBanner: (rev, levelsCount) =>
    `وصل تحديث مباشر من السيرفر (نسخة #${rev}) • ${levelsCount} مرحلة سحابية متاحة!`,
  currentVersionLabel: 'الإصدار المثبت',
  latestVersionLabel: 'أحدث إصدار بالخادم',
  downloadUpdateButton: 'تنزيل التحديث الجديد',
  otaUpToDateNote: 'تطبيقك محدّث ومرتبط تلقائياً بمراحل وأحداث السيرفر',
  otaStagesLoadedLabel: (c) => `مراحل من الخادم: ${c}`,
  otaEventsLoadedLabel: (c) => `أحداث نشطة من الخادم: ${c}`,
  devTabGithubOta: 'سيرفر GitHub',
  devOtaUrlLabel: 'رابط ملف التحديثات (GitHub Raw JSON)',
  devSaveAndSyncOta: 'حفظ الرابط ومزامنة السيرفر',
  devAddStageTitle: 'إضافة مرحلة جديدة إلى ملف السيرفر',
  devAddOtaEventTitle: 'إضافة حدث مباشر إلى ملف السيرفر',
  devDownloadJsonButton: 'تنزيل live-content.json',
  devCopyJsonButton: 'نسخ JSON للنشر في GitHub',
  devCopiedJsonNotice: 'تم نسخ ملف live-content.json! ارفعه إلى مجلد public في مستودع GitHub ليصل تلقائياً لجميع اللاعبين.',
  devOtaGuideText: 'ارفع ملف live-content.json إلى مسار public/live-content.json في مستودع GitHub (أو عدّل الرابط أعلاه). كل تعديل على GitHub سيصل تلقائياً للاعبين عند اتصالهم بالإنترنت دون تحديث المتجر.'
});

const EnglishStrings = buildStrings({
  gameTitle: 'Relics of the Kingdom',
  gameSubtitle: 'Ultimate Royal Edition',
  play: 'Play',
  settings: 'Settings',
  levelMapTitle: 'Kingdom Map',
  nightmareModeTitle: "King's Nightmare",
  nightmareModeSubtitle: 'Rescue the King before danger strikes',
  nightmareDangerLabel: 'Danger',
  nightmareTimerLabel: 'Time',
  skipNightmare: 'Skip Stage',
  kingSavedTitle: 'The King Is Saved!',
  kingDoomedTitle: 'Rescue Failed!',
  levelPrefix: (n) => `Level ${n}`,
  chapterNames: [
    'Ch. 1: Courtyard Bastions',
    'Ch. 2: Arcane Spires',
    'Ch. 3: Sunspire Throne',
    'Ch. 4: Crystal Dawn Vale',
    'Ch. 5: Storm Halls',
    'Ch. 6: Flame Sanctum',
    'Ch. 7: Glacial Abyss',
    'Ch. 8: Starlight Keep',
    'Ch. 9: Ruby Treasury',
    'Ch. 10: Celestial Citadel'
  ],
  moves: 'Moves',
  goals: 'Goals',
  score: 'Score',
  bestScoreLabel: 'Best Score',
  targetScore: 'Goal Score',
  pause: 'Paused',
  resume: 'Resume',
  restart: 'Restart',
  replay: 'Replay',
  mainMenu: 'Main Menu',
  nextLevel: 'Next Level',
  retry: 'Retry',
  close: 'Close',
  confirm: 'Confirm',
  cancel: 'Cancel',
  claim: 'Claim',
  claimed: 'Claimed',
  buy: 'Buy',
  equip: 'Equip',
  unequip: 'Unequip',
  equipped: 'Equipped',
  restore: 'Upgrade',
  maxLevelLabel: 'Max Lv',
  locked: 'Locked',
  levelComplete: 'Level Complete!',
  levelFailed: 'Challenge Failed!',
  outOfMovesMessage: 'You ran out of moves before completing all royal objectives.',
  dangerOverwhelmedMessage: 'The hazard reached the King before the rescue finished!',
  timerExpiredMessage: 'Time expired before you could rescue the King!',
  rewardsEarned: 'Rewards Earned',
  coinsLabel: 'Coins',
  ownedLabel: (c) => `Owned: ${c}`,
  lockedLevelNote: (prev) => `Complete Level ${prev} to unlock this stage`,
  confirmExitTitle: 'Leave Level?',
  confirmExitBody: 'Current progress in this level will be lost.',
  confirmRestartBody: 'Restart this level from the beginning?',
  reshufflingNotice: 'No moves available — reshuffling board!',
  targetingPrompt: (name) => `Tap a tile to unleash: ${name}`,
  cancelTargeting: 'Cancel',
  comboCallout: (count) => `Royal Combo x${count}!`,
  comboTierCallout: (wave) => {
    if (wave === 2) return 'Good! Combo x2';
    if (wave === 3) return 'Great! Combo x3';
    if (wave === 4) return 'Amazing! Combo x4';
    if (wave === 5) return 'Royal! Combo x5!';
    if (wave >= 6) return `Unbelievable! x${wave}!`;
    return null;
  },
  feverCallout: 'ROYAL FEVER! x2 Score',
  comboMeterLabel: 'Combo Fever',
  specialCreatedCallout: (name) => `${name} Forged!`,
  shopTitle: 'Royal Shop',
  dailyTitle: 'Daily Rewards',
  questsTitle: 'Quests & Achievements',
  questsTab: 'Quests',
  achievementsTab: 'Achievements',
  relicHallTitle: 'Royal Relic Hall',
  relicLoadoutHint: 'Equip up to 2 Relics for permanent level buffs',
  dayPrefix: (d) => `Day ${d}`,
  dailyReadyBadge: 'Reward Ready!',
  dailyAlreadyClaimed: "Today's gift claimed — come back tomorrow!",
  bundleName: 'Royal Arsenal Chest',
  bundleDesc: '+1 of every Power-Up',
  megaBundleName: 'Emperor Diamond Mega Pack',
  megaBundleDesc: '+3 of every Power-Up booster',
  milestoneVaultTitle: 'Royal Milestone Vaults',
  milestoneVaultSubtitle: 'Unlock high-value treasure chests all the way to Level 200',
  milestoneChestLabel: (lv) => `Level ${lv} Vault`,
  milestoneUnlockNote: (lv) => `Complete Level ${lv} to unlock`,
  magicSurgeBadge: (count) => `Magic Surge +${count}`,
  treasureRushBadge: 'Treasure Rush',
  bossStageBadge: 'Chapter Boss',
  obstacleIce: 'Ice',
  obstacleCrate: 'Crates',
  obstacleLock: 'Locks',
  obstacleStone: 'Stones',
  obstacleSeal: 'Seals',
  obstacleMonster: 'Monsters',
  obstacleFire: 'Fire',
  obstacleWater: 'Water',
  obstacleChest: 'Chests',
  shapeName: (shape) => {
    switch (shape) {
      case 'RECTANGLE': return 'Rectangular Board';
      case 'VERTICAL': return 'Vertical Spire';
      case 'HORIZONTAL': return 'Horizontal Rampart';
      case 'DIAMOND': return 'Diamond Grid';
      case 'CROSS': return 'Cross Chamber';
      case 'L_SHAPE': return 'L-Shaped Bastion';
      case 'T_SHAPE': return 'T-Shaped Bridge';
      case 'PORTAL_ISLANDS': return 'Portal Islands';
      case 'CITADEL_HOLED': return 'Hollow Citadel';
      case 'TWIN_CHAMBERS': return 'Twin Chambers';
      case 'ROYAL_CROWN': return 'Royal Crown Grid';
      case 'OCTAGON_BASTION': return 'Octagon Bastion';
      case 'IRREGULAR': return 'Royal Custom Grid';
    }
  },
  gravityName: (g) => {
    switch (g) {
      case 'DOWN': return 'Downward Gravity';
      case 'UP': return 'Upward Gravity';
      case 'LEFT': return 'Leftward Gravity';
      case 'RIGHT': return 'Rightward Gravity';
    }
  },
  settingsTitle: 'Settings',
  masterVolume: 'Master Volume',
  musicVolume: 'Music Volume',
  sfxVolume: 'SFX Volume',
  musicToggle: 'Music',
  sfxToggle: 'Sound Effects',
  vibrationToggle: 'Vibration',
  languageLabel: 'Language',
  arabicOption: 'العربية',
  englishOption: 'English',
  graphicsQualityLabel: 'Graphics Quality',
  qualityLow: 'Low',
  qualityMedium: 'Medium',
  qualityHigh: 'High',
  resetSettings: 'Reset Settings',
  backButton: 'Back',
  powerHammer: 'Royal Hammer',
  powerBomb: 'Crowned Bomb',
  powerLightning: 'Lightning Rocket',
  powerSeal: 'Rainbow Orb',
  relicNames: {
    relic_crown_regent: "First Regent's Crown",
    relic_frost_chalice: 'Chalice of Permafrost',
    relic_golden_compass: 'Treasury Compass',
    relic_storm_blade: 'Tempest Greatsword',
    relic_emerald_scepter: 'Emerald Scepter',
    relic_iron_bastion: 'Iron Bastion Shield',
    relic_astral_orb: 'Astral Star Orb',
    relic_sun_diadem: 'Sunspire Diadem',
    relic_ruby_gauntlet: 'Ruby King Gauntlet',
    relic_sapphire_aegis: 'Sapphire Aegis',
    relic_galaxy_crown: 'Galaxy Crown',
    relic_emperor_seal: "Emperor's Grand Seal"
  },
  relicBuffText: (type, v) => {
    switch (type) {
      case 'EXTRA_MOVES': return `+${v} extra moves per level`;
      case 'SCORE_BOOST_PERCENT': return `+${v}% bonus match score`;
      case 'COIN_BOOST_PERCENT': return `+${v}% bonus victory coins`;
      case 'STARTING_SPECIAL': return `Start with ${v} special piece${v > 1 ? 's' : ''} on board`;
    }
  },
  questTitles: {
    q_match_80: 'Match 80 royal pieces',
    q_special_10: 'Forge 10 special pieces',
    q_obs_20: 'Break 20 board obstacles',
    q_win_3: 'Complete 3 levels',
    q_match_250: 'Match 250 royal pieces',
    q_obs_60: 'Clear 60 obstacles in campaign',
    q_win_15: 'Win 15 campaign levels',
    q_special_40: 'Forge 40 special gems',
    q_match_800: 'Match 800 royal gems'
  },
  achievementTitles: {
    ach_stars_15: 'Star Collector (15 Stars)',
    ach_stars_45: 'Star Guardian (45 Stars)',
    ach_stars_150: 'Star Constellation (150 Stars)',
    ach_stars_300: 'Galaxy Sovereign (300 Stars)',
    ach_stars_500: 'Celestial Legend (500 Stars)',
    ach_lvl_10: 'Courtyard Conqueror',
    ach_lvl_20: 'Arcane Spire Master',
    ach_lvl_30: 'Champion of the Throne',
    ach_lvl_50: 'Citadel Boss 50 Victor',
    ach_lvl_100: 'Centennial Kingdom Hero',
    ach_lvl_150: 'Ruby Treasury Warden',
    ach_lvl_200: 'Emperor of Level 200',
    ach_nightmare_4: "King's Savior (4 Nightmares)",
    ach_nightmare_12: 'Master of Every Nightmare'
  },
  nightmareTitle: (s) => {
    switch (s) {
      case 'BURNING_CASTLE': return 'The Burning Castle';
      case 'DRAGON_ATTACK': return 'Dragon Attack';
      case 'RISING_WATER': return 'Rising Water';
      case 'COLLAPSING_TOWER': return 'Collapsing Tower';
      case 'POISONOUS_TRAP': return 'Poisonous Trap';
      case 'LAVA_ESCAPE': return 'Lava Escape';
      case 'FROZEN_PRISON': return 'Frozen Prison';
      case 'FALLING_STONES': return 'Falling Stones';
    }
  },
  nightmareDesc: (s) => {
    switch (s) {
      case 'BURNING_CASTLE': return 'Extinguish spreading flames before fire engulfs the King!';
      case 'DRAGON_ATTACK': return 'Defeat dragon blockers and gather shields to defend the King!';
      case 'RISING_WATER': return 'Clear crates and drain seals before floodwaters overwhelm the room!';
      case 'COLLAPSING_TOWER': return 'Shatter stone barriers and locks before the tower collapses!';
      case 'POISONOUS_TRAP': return 'Eliminate cursed hazards and vials before the poison timer expires!';
      case 'LAVA_ESCAPE': return 'Guide escape chests through the portals before magma rises!';
      case 'FROZEN_PRISON': return 'Break the magical ice and chains to free the frozen King!';
      case 'FALLING_STONES': return 'Smash falling stone boulders before they crush the King!';
    }
  },
  levelName: (n) => getEnglishLevelName(n),
  guestModeBadge: 'Guest Mode',
  linkedGoogleBadge: 'Google Connected',
  guestTrialBanner: (maxLv) => `Guest trial active up to Level ${maxLv} — Link Google for Cloud & Online`,
  linkGoogleTitle: 'Link Google Account',
  linkGoogleBody: 'Guest trial complete or Online Kingdom selected! Sign in with Google to save progress and join players online.',
  signInWithGoogle: 'Sign in with Google',
  continueAsGuest: 'Continue as Guest',
  signOut: 'Sign Out',
  displayNameLabel: 'Royal Name',
  saveIdentity: 'Save Profile',
  avatarsTitle: 'Royal Profile Avatars',
  avatarUnlocked: 'Unlocked',
  avatarNames: {
    avatar_prince: 'Royal Prince',
    avatar_king: 'Crowned King',
    avatar_knight: 'Bastion Paladin',
    avatar_queen: 'Emerald Queen',
    avatar_sorceress: 'Court Archmage',
    avatar_guardian: 'Shield Sentinel',
    avatar_dragon: 'Dragon Warden',
    avatar_emperor: 'Relic Emperor'
  },
  avatarUnlockHints: {
    avatar_prince: 'Unlocked from start',
    avatar_king: 'Unlocks after Level 3',
    avatar_knight: 'Unlocks after Level 5',
    avatar_queen: 'Unlocks after 1 Nightmare',
    avatar_sorceress: 'Unlocks after Level 11',
    avatar_guardian: 'Unlocks at 25 Stars',
    avatar_dragon: 'Unlocks after 4 Nightmares',
    avatar_emperor: 'Unlocks at Level 30'
  },
  accountSuspendedNotice: 'This account is currently suspended by the Developer Console.',
  onlineHubTitle: 'Kingdom Online',
  leaderboardTab: 'Leaderboard',
  clansTab: 'Groups',
  friendsTab: 'Friends',
  eventsTab: 'Events',
  youTag: 'YOU',
  vipTag: 'VIP',
  devTag: 'DEV',
  createClanTitle: 'Found a Royal Group',
  clanNameHint: 'Group Name',
  clanDescHint: 'Group Motto',
  createClanButton: 'Create Group',
  joinClanButton: 'Join',
  leaveClanButton: 'Leave',
  openChatButton: 'Chat',
  myClanHeader: 'My Group',
  discoverClansHeader: 'Discover Royal Groups',
  membersLabel: (c) => `${c} Members`,
  pendingRequestsHeader: 'Incoming Friend Requests',
  myFriendsHeader: 'My Friends',
  discoverPlayersHeader: 'Suggested Players',
  addFriendButton: 'Add Friend',
  friendPendingTag: 'Pending',
  acceptButton: 'Accept',
  declineButton: 'Decline',
  chatHint: 'Write a royal message...',
  sendButton: 'Send',
  noMessagesYet: 'No messages yet — start the conversation!',
  noEventsYet: 'No live events right now — check back soon!',
  eventDailyLabel: 'Daily Event',
  eventWeeklyLabel: 'Weekly Event',
  eventSeasonalLabel: 'Seasonal Event',
  eventProgressLabel: (cur, tgt) => `Progress: ${cur} / ${tgt}`,
  devConsoleButton: 'Developer Control Panel',
  devConsoleTitle: 'Developer Control Panel',
  devTabConfig: 'Game Control',
  devTabEvents: 'Live Events',
  devTabAccounts: 'Player Accounts',
  devGuestLimitLabel: (n) => `Guest Level Cap Before Google: ${n}`,
  devCoinMultLabel: (m) => `Global Coin Multiplier: x${m}`,
  devAnnouncementArHint: 'Announcement (Arabic)',
  devAnnouncementEnHint: 'Announcement (English)',
  devSeasonArHint: 'Season Title (Arabic)',
  devSeasonEnHint: 'Season Title (English)',
  devMaintenanceLabel: 'Maintenance / Server Notice',
  devSaveConfigButton: 'Save Cloud Settings',
  devSeedEventsButton: 'Seed Daily, Weekly & Seasonal Events',
  devAddEventTitle: 'Create Live Event',
  devEventTitleArHint: 'Event Title (Arabic)',
  devEventTitleEnHint: 'Event Title (English)',
  devEventDescArHint: 'Description (Arabic)',
  devEventDescEnHint: 'Description (English)',
  devPublishEventButton: 'Publish Event Live',
  devGiftPlayerButton: '+500 Coins & Boost',
  devUnlockMaxButton: 'Unlock Lv 200',
  devSavedSuccess: 'Saved to Cloud!',
  loadingLabel: 'Loading...',
  liveEventsButton: 'Live Events',
  liveEventsTitle: 'Kingdom Live Events',
  liveEventsSubtitle: 'Events & stages sync automatically from GitHub whenever online',
  serverSyncLabel: 'GitHub Live Server',
  serverSourceGithub: 'Synced with GitHub Live',
  serverSourceLocal: 'Local Live Bundle',
  serverSourceCache: 'Cached for Offline Play',
  serverSyncing: 'Checking live updates...',
  serverOffline: 'Offline (using cached stages)',
  syncNowButton: 'Sync Now',
  updateAvailableTitle: 'Live Server & Updates',
  newContentArrivedBanner: (rev, levelsCount) =>
    `Live Server updated (Rev #${rev}) • ${levelsCount} live stage(s) synced!`,
  currentVersionLabel: 'Installed Version',
  latestVersionLabel: 'Latest Server Version',
  downloadUpdateButton: 'Get New Version',
  otaUpToDateNote: 'Synced automatically with live GitHub stages & events',
  otaStagesLoadedLabel: (c) => `Live Stages: ${c}`,
  otaEventsLoadedLabel: (c) => `Live Events: ${c}`,
  devTabGithubOta: 'GitHub Server',
  devOtaUrlLabel: 'GitHub Raw JSON Feed URL',
  devSaveAndSyncOta: 'Save Feed & Sync Server',
  devAddStageTitle: 'Append New Stage to Live Manifest',
  devAddOtaEventTitle: 'Append Live Event to Manifest',
  devDownloadJsonButton: 'Download live-content.json',
  devCopyJsonButton: 'Copy JSON for GitHub',
  devCopiedJsonNotice: 'Copied live-content.json! Commit it to public/live-content.json on GitHub and players will get it automatically.',
  devOtaGuideText: 'Push live-content.json to public/live-content.json in your GitHub repository (or point to any raw JSON URL). Players automatically pull new stages, events & updates whenever online.'
});

export function stringsFor(language: GameLanguage): GameStrings {
  return language === 'ar' ? ArabicStrings : EnglishStrings;
}
