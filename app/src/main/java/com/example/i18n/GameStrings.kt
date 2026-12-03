package com.example.i18n

import com.example.model.BoardShapeKind
import com.example.model.GravityDirection
import com.example.model.NightmareScenario
import com.example.model.ObstacleGoalKind
import com.example.model.RelicBuffType

enum class GameLanguage(val code: String) {
    ARABIC("ar"),
    ENGLISH("en")
}

data class GameStrings(
    val gameTitle: String,
    val gameSubtitle: String,
    val play: String,
    val settings: String,
    val levelMapTitle: String,
    val nightmareModeTitle: String,
    val nightmareModeSubtitle: String,
    val nightmareDangerLabel: String,
    val nightmareTimerLabel: String,
    val skipNightmare: String,
    val kingSavedTitle: String,
    val kingDoomedTitle: String,
    val levelPrefix: (Int) -> String,
    val chapterNames: List<String>,
    val moves: String,
    val goals: String,
    val score: String,
    val bestScoreLabel: String,
    val targetScore: String,
    val pause: String,
    val resume: String,
    val restart: String,
    val replay: String,
    val mainMenu: String,
    val nextLevel: String,
    val retry: String,
    val close: String,
    val confirm: String,
    val cancel: String,
    val claim: String,
    val claimed: String,
    val buy: String,
    val equip: String,
    val unequip: String,
    val equipped: String,
    val restore: String,
    val maxLevelLabel: String,
    val locked: String,
    val levelComplete: String,
    val levelFailed: String,
    val outOfMovesMessage: String,
    val dangerOverwhelmedMessage: String,
    val timerExpiredMessage: String,
    val rewardsEarned: String,
    val coinsLabel: String,
    val lockedLevelNote: (Int) -> String,
    val confirmExitTitle: String,
    val confirmExitBody: String,
    val confirmRestartBody: String,
    val reshufflingNotice: String,
    val targetingPrompt: (String) -> String,
    val cancelTargeting: String,
    val comboCallout: (Int) -> String,
    val feverCallout: String,
    val comboMeterLabel: String,
    val specialCreatedCallout: (String) -> String,
    // Meta Hubs
    val shopTitle: String,
    val dailyTitle: String,
    val questsTitle: String,
    val questsTab: String,
    val achievementsTab: String,
    val relicHallTitle: String,
    val relicLoadoutHint: String,
    val dayPrefix: (Int) -> String,
    val dailyReadyBadge: String,
    val dailyAlreadyClaimed: String,
    val bundleName: String,
    val bundleDesc: String,
    // Obstacles & Board Shapes & Gravity
    val obstacleIce: String,
    val obstacleCrate: String,
    val obstacleLock: String,
    val obstacleStone: String,
    val obstacleSeal: String,
    val obstacleMonster: String,
    val obstacleFire: String,
    val obstacleWater: String,
    val obstacleChest: String,
    val shapeName: (BoardShapeKind) -> String,
    val gravityName: (GravityDirection) -> String,
    // Settings
    val settingsTitle: String,
    val masterVolume: String,
    val musicVolume: String,
    val sfxVolume: String,
    val musicToggle: String,
    val sfxToggle: String,
    val vibrationToggle: String,
    val languageLabel: String,
    val arabicOption: String,
    val englishOption: String,
    val graphicsQualityLabel: String,
    val qualityLow: String,
    val qualityMedium: String,
    val qualityHigh: String,
    val resetSettings: String,
    val backButton: String,
    // Powerups
    val powerHammer: String,
    val powerBomb: String,
    val powerLightning: String,
    val powerSeal: String,
    // Relics / Quests / Achievements / Nightmare Scenarios
    val relicNames: Map<String, String>,
    val relicBuffText: (RelicBuffType, Int) -> String,
    val questTitles: Map<String, String>,
    val achievementTitles: Map<String, String>,
    val nightmareTitle: (NightmareScenario) -> String,
    val nightmareDesc: (NightmareScenario) -> String,
    val levelName: (Int) -> String,
    // Auth, Guest & Profile Avatars
    val guestModeBadge: String,
    val signedInBadge: String,
    val guestTrialBanner: (Int) -> String,
    val accountTitle: String,
    val accountBody: String,
    val signInButton: String,
    val createAccountButton: String,
    val switchToCreateAccount: String,
    val switchToSignIn: String,
    val forgotPassword: String,
    val emailLabel: String,
    val passwordLabel: String,
    val passwordResetSent: String,
    val authErrNotConfigured: String,
    val authErrInvalidEmail: String,
    val authErrWeakPassword: String,
    val authErrWrongCredentials: String,
    val authErrEmailInUse: String,
    val authErrNetwork: String,
    val authErrGeneric: String,
    val continueAsGuest: String,
    val signOut: String,
    val displayNameLabel: String,
    val saveIdentity: String,
    val avatarsTitle: String,
    val avatarUnlocked: String,
    val avatarNames: Map<String, String>,
    val avatarUnlockHints: Map<String, String>,
    val accountSuspendedNotice: String,
    // Online Hub: Leaderboard, Clans, Friends, Chat, Events
    val onlineHubTitle: String,
    val leaderboardTab: String,
    val clansTab: String,
    val friendsTab: String,
    val eventsTab: String,
    val youTag: String,
    val vipTag: String,
    val devTag: String,
    val createClanTitle: String,
    val clanNameHint: String,
    val clanDescHint: String,
    val createClanButton: String,
    val joinClanButton: String,
    val leaveClanButton: String,
    val openChatButton: String,
    val myClanHeader: String,
    val discoverClansHeader: String,
    val membersLabel: (Int) -> String,
    val pendingRequestsHeader: String,
    val myFriendsHeader: String,
    val discoverPlayersHeader: String,
    val addFriendButton: String,
    val friendPendingTag: String,
    val acceptButton: String,
    val declineButton: String,
    val chatHint: String,
    val sendButton: String,
    val noMessagesYet: String,
    val noEventsYet: String,
    val eventDailyLabel: String,
    val eventWeeklyLabel: String,
    val eventSeasonalLabel: String,
    val eventProgressLabel: (Int, Int) -> String,
    // Developer Control Panel
    val devConsoleButton: String,
    val devConsoleTitle: String,
    val devTabConfig: String,
    val devTabEvents: String,
    val devTabAccounts: String,
    val devGuestLimitLabel: (Int) -> String,
    val devCoinMultLabel: (Int) -> String,
    val devAnnouncementArHint: String,
    val devAnnouncementEnHint: String,
    val devSeasonArHint: String,
    val devSeasonEnHint: String,
    val devMaintenanceLabel: String,
    val devSaveConfigButton: String,
    val devSeedEventsButton: String,
    val devAddEventTitle: String,
    val devEventTitleArHint: String,
    val devEventTitleEnHint: String,
    val devEventDescArHint: String,
    val devEventDescEnHint: String,
    val devPublishEventButton: String,
    val devGiftPlayerButton: String,
    val devUnlockMaxButton: String,
    val devSavedSuccess: String,
    val updateTitle: String,
    val updateBody: (String) -> String,
    val updateNow: String,
    val updateLater: String,
    val updateDownloading: (Int) -> String,
    val updateFailed: String,
    val updateAllowInstall: String,
    val loadingLabel: String
) {
    fun obstacleGoalLabel(kind: ObstacleGoalKind): String = when (kind) {
        ObstacleGoalKind.ICE -> obstacleIce
        ObstacleGoalKind.CRATE -> obstacleCrate
        ObstacleGoalKind.LOCK -> obstacleLock
        ObstacleGoalKind.STONE -> obstacleStone
        ObstacleGoalKind.SEAL -> obstacleSeal
        ObstacleGoalKind.MONSTER -> obstacleMonster
        ObstacleGoalKind.FIRE -> obstacleFire
        ObstacleGoalKind.WATER -> obstacleWater
        ObstacleGoalKind.CHEST -> obstacleChest
        ObstacleGoalKind.SCORE -> targetScore
    }
}

private val ArabicStrings = GameStrings(
    gameTitle = "آثار المملكة",
    gameSubtitle = "النسخة الفائقة المتكاملة",
    play = "العب الآن",
    settings = "الإعدادات",
    levelMapTitle = "خريطة المملكة",
    nightmareModeTitle = "كابوس الملك",
    nightmareModeSubtitle = "أنقذ الملك قبل فوات الأوان",
    nightmareDangerLabel = "خطر الكابوس",
    nightmareTimerLabel = "الوقت",
    skipNightmare = "تخطي التحدي",
    kingSavedTitle = "تم إنقاذ الملك!",
    kingDoomedTitle = "فشل الإنقاذ!",
    levelPrefix = { n -> "المرحلة $n" },
    chapterNames = listOf(
        "الفصل ١: ساحة القلعة",
        "الفصل ٢: أبراج السحر",
        "الفصل ٣: عرش الآثار"
    ),
    moves = "الحركات",
    goals = "الأهداف",
    score = "النقاط",
    bestScoreLabel = "أفضل نتيجة",
    targetScore = "نقاط الهدف",
    pause = "إيقاف مؤقت",
    resume = "استئناف",
    restart = "إعادة المرحلة",
    replay = "إعادة اللعب",
    mainMenu = "القائمة الرئيسية",
    nextLevel = "المرحلة التالية",
    retry = "إعادة المحاولة",
    close = "إغلاق",
    confirm = "تأكيد",
    cancel = "إلغاء",
    claim = "استلام",
    claimed = "تم الاستلام",
    buy = "شراء",
    equip = "تجهيز",
    unequip = "إلغاء التجهيز",
    equipped = "مجهز",
    restore = "ترقية",
    maxLevelLabel = "أقصى مستوى",
    locked = "مقفل",
    levelComplete = "اكتملت المرحلة!",
    levelFailed = "انتهت المحاولة!",
    outOfMovesMessage = "نفدت الحركات قبل إكمال جميع الأهداف الملكية.",
    dangerOverwhelmedMessage = "بلغ الخطر ذروته قبل إتمام إنقاذ الملك!",
    timerExpiredMessage = "انتهى الوقت المحدد قبل إنقاذ الملك!",
    rewardsEarned = "المكافآت المكتسبة",
    coinsLabel = "عملة",
    lockedLevelNote = { prev -> "أكمل المرحلة $prev أولاً لفتح هذه المرحلة" },
    confirmExitTitle = "مغادرة المرحلة؟",
    confirmExitBody = "سيتم فقدان التقدم غير المحفوظ في هذه المرحلة.",
    confirmRestartBody = "هل تريد إعادة تشغيل المرحلة من البداية؟",
    reshufflingNotice = "لا توجد حركات متاحة — إعادة خلط اللوحة!",
    targetingPrompt = { name -> "اختر خانة لتفعيل: $name" },
    cancelTargeting = "إلغاء",
    comboCallout = { count -> "تتابع ملكي ×$count!" },
    feverCallout = "حمى التتابع الملكية! ×2 نقاط",
    comboMeterLabel = "طاقة الكومبو",
    specialCreatedCallout = { name -> "تم صنع $name!" },
    shopTitle = "متجر المملكة",
    dailyTitle = "المكافآت اليومية",
    questsTitle = "المهام والإنجازات",
    questsTab = "المهام",
    achievementsTab = "الإنجازات",
    relicHallTitle = "قاعة الآثار الملكية",
    relicLoadoutHint = "جهّز حتى أثرين لمنح قدرات دائمة داخل المراحل",
    dayPrefix = { d -> "اليوم $d" },
    dailyReadyBadge = "مكافأة جاهزة!",
    dailyAlreadyClaimed = "تم استلام مكافأة اليوم — عد غداً!",
    bundleName = "صندوق الترسانة الملكي",
    bundleDesc = "+١ من كل أداة مساعدة",
    obstacleIce = "الجليد",
    obstacleCrate = "الصناديق",
    obstacleLock = "الأقفال",
    obstacleStone = "الصخور",
    obstacleSeal = "الأختام",
    obstacleMonster = "الوحوش",
    obstacleFire = "النيران",
    obstacleWater = "المياه",
    obstacleChest = "الكنوز",
    shapeName = { shape ->
        when (shape) {
            BoardShapeKind.RECTANGLE -> "لوحة مستطيلة"
            BoardShapeKind.VERTICAL -> "لوحة عمودية"
            BoardShapeKind.HORIZONTAL -> "لوحة أفقية"
            BoardShapeKind.DIAMOND -> "لوحة ماسية"
            BoardShapeKind.CROSS -> "لوحة متقاطعة"
            BoardShapeKind.L_SHAPE -> "لوحة بشكل L"
            BoardShapeKind.T_SHAPE -> "لوحة بشكل T"
            BoardShapeKind.PORTAL_ISLANDS -> "جزر البوابات"
            BoardShapeKind.CITADEL_HOLED -> "قلعة مجوفة"
            BoardShapeKind.IRREGULAR -> "مخطط ملكي خاص"
        }
    },
    gravityName = { g ->
        when (g) {
            GravityDirection.DOWN -> "جاذبية للأسفل"
            GravityDirection.UP -> "جاذبية للأعلى"
            GravityDirection.LEFT -> "جاذبية لليسار"
            GravityDirection.RIGHT -> "جاذبية لليمين"
        }
    },
    settingsTitle = "الإعدادات",
    masterVolume = "مستوى الصوت العام",
    musicVolume = "مستوى الموسيقى",
    sfxVolume = "مستوى المؤثرات",
    musicToggle = "الموسيقى",
    sfxToggle = "المؤثرات الصوتية",
    vibrationToggle = "الاهتزاز",
    languageLabel = "اللغة",
    arabicOption = "العربية",
    englishOption = "English",
    graphicsQualityLabel = "جودة الرسوميات",
    qualityLow = "منخفضة",
    qualityMedium = "متوسطة",
    qualityHigh = "عالية",
    resetSettings = "إعادة ضبط الإعدادات",
    backButton = "رجوع",
    powerHammer = "المطرقة الملكية",
    powerBomb = "قنبلة الحصار",
    powerLightning = "سيف البرق",
    powerSeal = "ختم الملك",
    relicNames = mapOf(
        "relic_crown_regent" to "تاج الوصي الأول",
        "relic_frost_chalice" to "كأس الجليد الأزلي",
        "relic_golden_compass" to "بوصلة الخزانة",
        "relic_storm_blade" to "نصل العاصفة",
        "relic_emerald_scepter" to "صولجان الزمرد",
        "relic_iron_bastion" to "درع الحصن الحديدي",
        "relic_astral_orb" to "كرة النجوم",
        "relic_sun_diadem" to "إكليل الشمس الأعظم"
    ),
    relicBuffText = { type, v ->
        when (type) {
            RelicBuffType.EXTRA_MOVES -> "+$v حركات إضافية في كل مرحلة"
            RelicBuffType.SCORE_BOOST_PERCENT -> "+$v% نقاط إضافية للمطابقات"
            RelicBuffType.COIN_BOOST_PERCENT -> "+$v% عملات إضافية عند الفوز"
            RelicBuffType.STARTING_SPECIAL -> "يبدأ المرحلة بـ $v قطعة خاصة"
        }
    },
    questTitles = mapOf(
        "q_match_80" to "طابق ٨٠ قطعة ملكية",
        "q_special_10" to "اصنع ١٠ قطع خاصة",
        "q_obs_20" to "حطّم ٢٠ عائقاً",
        "q_win_3" to "أكمل ٣ مراحل بنجاح",
        "q_match_250" to "طابق ٢٥٠ قطعة ملكية",
        "q_obs_60" to "حطّم ٦٠ عائقاً في الحملة"
    ),
    achievementTitles = mapOf(
        "ach_stars_15" to "جامع النجوم (١٥ نجمة)",
        "ach_stars_45" to "حارس النجوم (٤٥ نجمة)",
        "ach_lvl_10" to "فاتح ساحة القلعة",
        "ach_lvl_20" to "فاتح أبراج السحر",
        "ach_lvl_30" to "بطل عرش الآثار",
        "ach_nightmare_4" to "منقذ الملك (٤ كوابيس)"
    ),
    nightmareTitle = { s ->
        when (s) {
            NightmareScenario.BURNING_CASTLE -> "القلعة المحترقة"
            NightmareScenario.DRAGON_ATTACK -> "هجوم التنين"
            NightmareScenario.RISING_WATER -> "ارتفاع المياه"
            NightmareScenario.COLLAPSING_TOWER -> "انهيار البرج"
            NightmareScenario.POISONOUS_TRAP -> "الفخ السام"
            NightmareScenario.LAVA_ESCAPE -> "الهروب من الحمم"
            NightmareScenario.FROZEN_PRISON -> "السجن الجليدي"
            NightmareScenario.FALLING_STONES -> "سقوط الصخور"
        }
    },
    nightmareDesc = { s ->
        when (s) {
            NightmareScenario.BURNING_CASTLE -> "أطفئ النيران وأنقذ القلعة قبل أن تحاصر الملك!"
            NightmareScenario.DRAGON_ATTACK -> "اهزم وحوش التنين واجمع الدروع لحماية الملك!"
            NightmareScenario.RISING_WATER -> "حطم الصناديق والأختام قبل أن يغمر الفيضان القاعة!"
            NightmareScenario.COLLAPSING_TOWER -> "كسّر الصخور والأقفال قبل انهيار البرج!"
            NightmareScenario.POISONOUS_TRAP -> "أزل الجرعات والأخطار المتحركة قبل نفاد الوقت!"
            NightmareScenario.LAVA_ESCAPE -> "أوصل صناديق الكنز عبر البوابات لإنقاذ الملك!"
            NightmareScenario.FROZEN_PRISON -> "حطم الجليد والأقفال لتحرير الملك المتجمد!"
            NightmareScenario.FALLING_STONES -> "فجّر الصخور المتساقطة قبل أن تسحق الملك!"
        }
    },
    levelName = { n ->
        val names = listOf(
            "بوابة الساحة", "ماسة الحرس", "الكنوز الساقطة", "كابوس: القلعة المحترقة", "ممر الجليد الأيمن",
            "زاوية الصناديق", "جزر البوابات", "جسر الأقفال المقلوب", "كابوس: ارتفاع المياه", "حصن الوحوش",
            "قاعة المرايا", "برج الصقيع", "الجزيرة المزدوجة", "كابوس: هجوم التنين", "متاهة الكريستال",
            "أختام الساحر", "نصل البوابات", "كابوس: انهيار البرج", "المخزن المعلق", "حارس القمة",
            "عرش الشمس", "كابوس: الفخ السام", "جدار الصقيع", "أقفال العرش", "كابوس: الهروب من الحمم",
            "خزائن الذهب", "قاعة الأسرار", "كابوس: السجن الجليدي", "التاج المفقود", "كابوس: سقوط الصخور"
        )
        names.getOrElse(n - 1) { "المرحلة $n" }
    },
    guestModeBadge = "وضع الضيف",
    signedInBadge = "مسجّل الدخول",
    guestTrialBanner = { maxLv -> "وضع الضيف: متاح حتى المرحلة $maxLv — سجّل بالبريد للحفظ واللعب أونلاين" },
    accountTitle = "حسابك الملكي",
    accountBody = "اكتملت فترة تجربة الضيف أو فتحت ميزة أونلاين! سجّل الدخول ببريدك الإلكتروني لحفظ تقدمك ومنافسة اللاعبين.",
    signInButton = "تسجيل الدخول",
    createAccountButton = "إنشاء حساب",
    switchToCreateAccount = "ليس لديك حساب؟ أنشئ حساباً",
    switchToSignIn = "لديك حساب؟ سجّل الدخول",
    forgotPassword = "نسيت كلمة المرور؟",
    emailLabel = "البريد الإلكتروني",
    passwordLabel = "كلمة المرور (6 أحرف على الأقل)",
    passwordResetSent = "أرسلنا رابط استعادة كلمة المرور إلى بريدك.",
    authErrNotConfigured = "الخدمة السحابية غير مفعّلة في هذه النسخة.",
    authErrInvalidEmail = "صيغة البريد الإلكتروني غير صحيحة.",
    authErrWeakPassword = "كلمة المرور ضعيفة: استخدم 6 أحرف على الأقل.",
    authErrWrongCredentials = "البريد أو كلمة المرور غير صحيحة.",
    authErrEmailInUse = "هذا البريد مسجّل مسبقاً؛ سجّل الدخول بدلاً من إنشاء حساب.",
    authErrNetwork = "لا يوجد اتصال بالإنترنت.",
    authErrGeneric = "تعذّر تسجيل الدخول. حاول مرة أخرى.",
    continueAsGuest = "متابعة كضيف",
    signOut = "تسجيل الخروج",
    displayNameLabel = "الاسم الملكي",
    saveIdentity = "حفظ الهوية",
    avatarsTitle = "صور البروفايل الملكية",
    avatarUnlocked = "مفتوحة",
    avatarNames = mapOf(
        "avatar_prince" to "الأمير الملكي",
        "avatar_king" to "الملك المتوّج",
        "avatar_knight" to "فارس الحصن",
        "avatar_queen" to "ملكة الزمرد",
        "avatar_sorceress" to "ساحرة البلاط",
        "avatar_guardian" to "حارس الدرع",
        "avatar_dragon" to "حامي التنين",
        "avatar_emperor" to "إمبراطور الآثار"
    ),
    avatarUnlockHints = mapOf(
        "avatar_prince" to "متاحة منذ البداية",
        "avatar_king" to "تُفتح بعد المرحلة ٣",
        "avatar_knight" to "تُفتح بعد المرحلة ٥",
        "avatar_queen" to "تُفتح بعد تجاوز ١ كابوس",
        "avatar_sorceress" to "تُفتح بعد المرحلة ١١",
        "avatar_guardian" to "تُفتح عند جمع ٢٥ نجمة",
        "avatar_dragon" to "تُفتح بعد تجاوز ٤ كوابيس",
        "avatar_emperor" to "تُفتح عند الوصول للمرحلة ٣٠"
    ),
    accountSuspendedNotice = "تم تعليق هذا الحساب مؤقتاً من لوحة المطور.",
    onlineHubTitle = "المملكة أونلاين",
    leaderboardTab = "التصنيف",
    clansTab = "المجموعات",
    friendsTab = "الأصدقاء",
    eventsTab = "الأحداث",
    youTag = "أنت",
    vipTag = "VIP",
    devTag = "المطور",
    createClanTitle = "تأسيس مجموعة ملكية",
    clanNameHint = "اسم المجموعة",
    clanDescHint = "وصف المجموعة",
    createClanButton = "إنشاء المجموعة",
    joinClanButton = "انضمام",
    leaveClanButton = "مغادرة",
    openChatButton = "المراسلة",
    myClanHeader = "مجموعتي",
    discoverClansHeader = "استكشاف المجموعات",
    membersLabel = { c -> "$c أعضاء" },
    pendingRequestsHeader = "طلبات الصداقة الواردة",
    myFriendsHeader = "أصدقائي",
    discoverPlayersHeader = "لاعبون مقترحون",
    addFriendButton = "إضافة صديق",
    friendPendingTag = "معلّق",
    acceptButton = "قبول",
    declineButton = "رفض",
    chatHint = "اكتب رسالة ملكية...",
    sendButton = "إرسال",
    noMessagesYet = "لا توجد رسائل بعد — ابدأ المحادثة!",
    noEventsYet = "لا توجد أحداث نشطة حالياً — ترقّب التحديث القادم!",
    eventDailyLabel = "حدث يومي",
    eventWeeklyLabel = "حدث أسبوعي",
    eventSeasonalLabel = "حدث موسمي",
    eventProgressLabel = { cur, tgt -> "التقدم: $cur / $tgt" },
    devConsoleButton = "لوحة تحكم المطور",
    devConsoleTitle = "لوحة تحكم المطور",
    devTabConfig = "إعدادات اللعبة",
    devTabEvents = "الأحداث الحية",
    devTabAccounts = "حسابات اللاعبين",
    devGuestLimitLabel = { n -> "حد مراحل الضيف قبل التسجيل: $n" },
    devCoinMultLabel = { m -> "مضاعف العملات العالمي: ×$m" },
    devAnnouncementArHint = "إعلان ملكي (عربي)",
    devAnnouncementEnHint = "إعلان ملكي (إنجليزي)",
    devSeasonArHint = "عنوان الموسم (عربي)",
    devSeasonEnHint = "عنوان الموسم (إنجليزي)",
    devMaintenanceLabel = "وضع الصيانة / تنبيه الخادم",
    devSaveConfigButton = "حفظ الإعدادات السحابية",
    devSeedEventsButton = "نشر أحداث يومية وأسبوعية وموسمية جاهزة",
    devAddEventTitle = "إضافة حدث جديد",
    devEventTitleArHint = "عنوان الحدث (عربي)",
    devEventTitleEnHint = "عنوان الحدث (إنجليزي)",
    devEventDescArHint = "وصف الحدث (عربي)",
    devEventDescEnHint = "وصف الحدث (إنجليزي)",
    devPublishEventButton = "نشر الحدث الآن",
    devGiftPlayerButton = "+٥٠٠ عملة و ترقية",
    devUnlockMaxButton = "فتح ٣٠ مرحلة",
    devSavedSuccess = "تم الحفظ في السحابة بنجاح!",
    updateTitle = "يرجى التحديث إلى آخر إصدار",
    updateBody = { v -> "يتوفر إصدار جديد من اللعبة ($v). حدّث الآن للحصول على آخر التحسينات." },
    updateNow = "تحديث الآن",
    updateLater = "لاحقاً",
    updateDownloading = { p -> "جارٍ تنزيل التحديث… $p٪" },
    updateFailed = "تعذّر تنزيل التحديث. تحقق من الإنترنت وحاول مجدداً.",
    updateAllowInstall = "اسمح للعبة بتثبيت التطبيقات في الصفحة التالية، ثم ارجع واضغط «تحديث الآن».",
    loadingLabel = "جاري التحميل..."
)

private val EnglishStrings = GameStrings(
    gameTitle = "Relics of the Kingdom",
    gameSubtitle = "Ultimate Royal Edition",
    play = "Play",
    settings = "Settings",
    levelMapTitle = "Kingdom Map",
    nightmareModeTitle = "King's Nightmare",
    nightmareModeSubtitle = "Rescue the King before danger strikes",
    nightmareDangerLabel = "Danger",
    nightmareTimerLabel = "Time",
    skipNightmare = "Skip Stage",
    kingSavedTitle = "The King Is Saved!",
    kingDoomedTitle = "Rescue Failed!",
    levelPrefix = { n -> "Level $n" },
    chapterNames = listOf(
        "Ch. 1: Courtyard Bastions",
        "Ch. 2: Arcane Spires",
        "Ch. 3: Sunspire Throne"
    ),
    moves = "Moves",
    goals = "Goals",
    score = "Score",
    bestScoreLabel = "Best Score",
    targetScore = "Goal Score",
    pause = "Paused",
    resume = "Resume",
    restart = "Restart",
    replay = "Replay",
    mainMenu = "Main Menu",
    nextLevel = "Next Level",
    retry = "Retry",
    close = "Close",
    confirm = "Confirm",
    cancel = "Cancel",
    claim = "Claim",
    claimed = "Claimed",
    buy = "Buy",
    equip = "Equip",
    unequip = "Unequip",
    equipped = "Equipped",
    restore = "Upgrade",
    maxLevelLabel = "Max Lv",
    locked = "Locked",
    levelComplete = "Level Complete!",
    levelFailed = "Challenge Failed!",
    outOfMovesMessage = "You ran out of moves before completing all royal objectives.",
    dangerOverwhelmedMessage = "The hazard reached the King before the rescue finished!",
    timerExpiredMessage = "Time expired before you could rescue the King!",
    rewardsEarned = "Rewards Earned",
    coinsLabel = "Coins",
    lockedLevelNote = { prev -> "Complete Level $prev to unlock this stage" },
    confirmExitTitle = "Leave Level?",
    confirmExitBody = "Current progress in this level will be lost.",
    confirmRestartBody = "Restart this level from the beginning?",
    reshufflingNotice = "No moves available — reshuffling board!",
    targetingPrompt = { name -> "Tap a tile to unleash: $name" },
    cancelTargeting = "Cancel",
    comboCallout = { count -> "Royal Combo x$count!" },
    feverCallout = "ROYAL FEVER! x2 Score",
    comboMeterLabel = "Combo Fever",
    specialCreatedCallout = { name -> "$name Forged!" },
    shopTitle = "Royal Shop",
    dailyTitle = "Daily Rewards",
    questsTitle = "Quests & Achievements",
    questsTab = "Quests",
    achievementsTab = "Achievements",
    relicHallTitle = "Royal Relic Hall",
    relicLoadoutHint = "Equip up to 2 Relics for permanent level buffs",
    dayPrefix = { d -> "Day $d" },
    dailyReadyBadge = "Reward Ready!",
    dailyAlreadyClaimed = "Today's gift claimed — come back tomorrow!",
    bundleName = "Royal Arsenal Chest",
    bundleDesc = "+1 of every Power-Up",
    obstacleIce = "Ice",
    obstacleCrate = "Crates",
    obstacleLock = "Locks",
    obstacleStone = "Stones",
    obstacleSeal = "Seals",
    obstacleMonster = "Monsters",
    obstacleFire = "Fire",
    obstacleWater = "Water",
    obstacleChest = "Chests",
    shapeName = { shape ->
        when (shape) {
            BoardShapeKind.RECTANGLE -> "Rectangular Board"
            BoardShapeKind.VERTICAL -> "Vertical Spire"
            BoardShapeKind.HORIZONTAL -> "Horizontal Rampart"
            BoardShapeKind.DIAMOND -> "Diamond Grid"
            BoardShapeKind.CROSS -> "Cross Chamber"
            BoardShapeKind.L_SHAPE -> "L-Shaped Bastion"
            BoardShapeKind.T_SHAPE -> "T-Shaped Bridge"
            BoardShapeKind.PORTAL_ISLANDS -> "Portal Islands"
            BoardShapeKind.CITADEL_HOLED -> "Hollow Citadel"
            BoardShapeKind.IRREGULAR -> "Royal Custom Grid"
        }
    },
    gravityName = { g ->
        when (g) {
            GravityDirection.DOWN -> "Downward Gravity"
            GravityDirection.UP -> "Upward Gravity"
            GravityDirection.LEFT -> "Leftward Gravity"
            GravityDirection.RIGHT -> "Rightward Gravity"
        }
    },
    settingsTitle = "Settings",
    masterVolume = "Master Volume",
    musicVolume = "Music Volume",
    sfxVolume = "SFX Volume",
    musicToggle = "Music",
    sfxToggle = "Sound Effects",
    vibrationToggle = "Vibration",
    languageLabel = "Language",
    arabicOption = "العربية",
    englishOption = "English",
    graphicsQualityLabel = "Graphics Quality",
    qualityLow = "Low",
    qualityMedium = "Medium",
    qualityHigh = "High",
    resetSettings = "Reset Settings",
    backButton = "Back",
    powerHammer = "Royal Hammer",
    powerBomb = "Siege Bomb",
    powerLightning = "Lightning Sword",
    powerSeal = "King's Seal",
    relicNames = mapOf(
        "relic_crown_regent" to "First Regent's Crown",
        "relic_frost_chalice" to "Chalice of Permafrost",
        "relic_golden_compass" to "Treasury Compass",
        "relic_storm_blade" to "Tempest Greatsword",
        "relic_emerald_scepter" to "Emerald Scepter",
        "relic_iron_bastion" to "Iron Bastion Shield",
        "relic_astral_orb" to "Astral Star Orb",
        "relic_sun_diadem" to "Sunspire Diadem"
    ),
    relicBuffText = { type, v ->
        when (type) {
            RelicBuffType.EXTRA_MOVES -> "+$v extra moves per level"
            RelicBuffType.SCORE_BOOST_PERCENT -> "+$v% bonus match score"
            RelicBuffType.COIN_BOOST_PERCENT -> "+$v% bonus victory coins"
            RelicBuffType.STARTING_SPECIAL -> "Start with $v special piece${if (v > 1) "s" else ""} on board"
        }
    },
    questTitles = mapOf(
        "q_match_80" to "Match 80 royal pieces",
        "q_special_10" to "Forge 10 special pieces",
        "q_obs_20" to "Break 20 board obstacles",
        "q_win_3" to "Complete 3 levels",
        "q_match_250" to "Match 250 royal pieces",
        "q_obs_60" to "Clear 60 obstacles in campaign"
    ),
    achievementTitles = mapOf(
        "ach_stars_15" to "Star Collector (15 Stars)",
        "ach_stars_45" to "Star Guardian (45 Stars)",
        "ach_lvl_10" to "Courtyard Conqueror",
        "ach_lvl_20" to "Arcane Spire Master",
        "ach_lvl_30" to "Champion of the Throne",
        "ach_nightmare_4" to "King's Savior (4 Nightmares)"
    ),
    nightmareTitle = { s ->
        when (s) {
            NightmareScenario.BURNING_CASTLE -> "The Burning Castle"
            NightmareScenario.DRAGON_ATTACK -> "Dragon Attack"
            NightmareScenario.RISING_WATER -> "Rising Water"
            NightmareScenario.COLLAPSING_TOWER -> "Collapsing Tower"
            NightmareScenario.POISONOUS_TRAP -> "Poisonous Trap"
            NightmareScenario.LAVA_ESCAPE -> "Lava Escape"
            NightmareScenario.FROZEN_PRISON -> "Frozen Prison"
            NightmareScenario.FALLING_STONES -> "Falling Stones"
        }
    },
    nightmareDesc = { s ->
        when (s) {
            NightmareScenario.BURNING_CASTLE -> "Extinguish spreading flames before fire engulfs the King!"
            NightmareScenario.DRAGON_ATTACK -> "Defeat dragon blockers and gather shields to defend the King!"
            NightmareScenario.RISING_WATER -> "Clear crates and drain seals before floodwaters overwhelm the room!"
            NightmareScenario.COLLAPSING_TOWER -> "Shatter stone barriers and locks before the tower collapses!"
            NightmareScenario.POISONOUS_TRAP -> "Eliminate cursed hazards and vials before the poison timer expires!"
            NightmareScenario.LAVA_ESCAPE -> "Guide escape chests through the portals before magma rises!"
            NightmareScenario.FROZEN_PRISON -> "Break the magical ice and chains to free the frozen King!"
            NightmareScenario.FALLING_STONES -> "Smash falling stone boulders before they crush the King!"
        }
    },
    levelName = { n ->
        val names = listOf(
            "Courtyard Gate", "Diamond Guard", "Sunken Chests", "Nightmare: Burning Castle", "Rightward Frost",
            "L-Bastion Crates", "Portal Islands", "Upside-Down Locks", "Nightmare: Rising Water", "Hollow Citadel",
            "Mirror Hall", "Frost Spire", "Twin Portals", "Nightmare: Dragon Attack", "Crystal Maze",
            "Wizard Seals", "Portal Rampart", "Nightmare: Collapsing Tower", "Skyward Keep", "Spire Guardian",
            "Sunspire Gate", "Nightmare: Poisonous Trap", "Wall of Frost", "Throne Locks", "Nightmare: Lava Escape",
            "Golden Vaults", "Secret Sanctum", "Nightmare: Frozen Prison", "Lost Diadem", "Nightmare: Falling Stones"
        )
        names.getOrElse(n - 1) { "Level $n" }
    },
    guestModeBadge = "Guest Mode",
    signedInBadge = "Signed In",
    guestTrialBanner = { maxLv -> "Guest trial active up to Level $maxLv — Sign in for Cloud & Online" },
    accountTitle = "Your Royal Account",
    accountBody = "Guest trial complete or Online Kingdom selected! Sign in with your email to save progress and join players online.",
    signInButton = "Sign In",
    createAccountButton = "Create Account",
    switchToCreateAccount = "No account? Create one",
    switchToSignIn = "Already have an account? Sign in",
    forgotPassword = "Forgot password?",
    emailLabel = "Email",
    passwordLabel = "Password (min. 6 characters)",
    passwordResetSent = "We sent a password reset link to your email.",
    authErrNotConfigured = "Cloud services are not enabled in this build.",
    authErrInvalidEmail = "That email address is not valid.",
    authErrWeakPassword = "Password too weak: use at least 6 characters.",
    authErrWrongCredentials = "Wrong email or password.",
    authErrEmailInUse = "This email is already registered; sign in instead.",
    authErrNetwork = "No internet connection.",
    authErrGeneric = "Sign-in failed. Please try again.",
    continueAsGuest = "Continue as Guest",
    signOut = "Sign Out",
    displayNameLabel = "Royal Name",
    saveIdentity = "Save Profile",
    avatarsTitle = "Royal Profile Avatars",
    avatarUnlocked = "Unlocked",
    avatarNames = mapOf(
        "avatar_prince" to "Royal Prince",
        "avatar_king" to "Crowned King",
        "avatar_knight" to "Bastion Paladin",
        "avatar_queen" to "Emerald Queen",
        "avatar_sorceress" to "Court Archmage",
        "avatar_guardian" to "Shield Sentinel",
        "avatar_dragon" to "Dragon Warden",
        "avatar_emperor" to "Relic Emperor"
    ),
    avatarUnlockHints = mapOf(
        "avatar_prince" to "Unlocked from start",
        "avatar_king" to "Unlocks after Level 3",
        "avatar_knight" to "Unlocks after Level 5",
        "avatar_queen" to "Unlocks after 1 Nightmare",
        "avatar_sorceress" to "Unlocks after Level 11",
        "avatar_guardian" to "Unlocks at 25 Stars",
        "avatar_dragon" to "Unlocks after 4 Nightmares",
        "avatar_emperor" to "Unlocks at Level 30"
    ),
    accountSuspendedNotice = "This account is currently suspended by the Developer Console.",
    onlineHubTitle = "Kingdom Online",
    leaderboardTab = "Leaderboard",
    clansTab = "Groups",
    friendsTab = "Friends",
    eventsTab = "Events",
    youTag = "YOU",
    vipTag = "VIP",
    devTag = "DEV",
    createClanTitle = "Found a Royal Group",
    clanNameHint = "Group Name",
    clanDescHint = "Group Motto",
    createClanButton = "Create Group",
    joinClanButton = "Join",
    leaveClanButton = "Leave",
    openChatButton = "Chat",
    myClanHeader = "My Group",
    discoverClansHeader = "Discover Royal Groups",
    membersLabel = { c -> "$c Members" },
    pendingRequestsHeader = "Incoming Friend Requests",
    myFriendsHeader = "My Friends",
    discoverPlayersHeader = "Suggested Players",
    addFriendButton = "Add Friend",
    friendPendingTag = "Pending",
    acceptButton = "Accept",
    declineButton = "Decline",
    chatHint = "Write a royal message...",
    sendButton = "Send",
    noMessagesYet = "No messages yet — start the conversation!",
    noEventsYet = "No live events right now — check back soon!",
    eventDailyLabel = "Daily Event",
    eventWeeklyLabel = "Weekly Event",
    eventSeasonalLabel = "Seasonal Event",
    eventProgressLabel = { cur, tgt -> "Progress: $cur / $tgt" },
    devConsoleButton = "Developer Control Panel",
    devConsoleTitle = "Developer Control Panel",
    devTabConfig = "Game Control",
    devTabEvents = "Live Events",
    devTabAccounts = "Player Accounts",
    devGuestLimitLabel = { n -> "Guest Level Cap Before Sign-In: $n" },
    devCoinMultLabel = { m -> "Global Coin Multiplier: x$m" },
    devAnnouncementArHint = "Announcement (Arabic)",
    devAnnouncementEnHint = "Announcement (English)",
    devSeasonArHint = "Season Title (Arabic)",
    devSeasonEnHint = "Season Title (English)",
    devMaintenanceLabel = "Maintenance / Server Notice",
    devSaveConfigButton = "Save Cloud Settings",
    devSeedEventsButton = "Seed Daily, Weekly & Seasonal Events",
    devAddEventTitle = "Create Live Event",
    devEventTitleArHint = "Event Title (Arabic)",
    devEventTitleEnHint = "Event Title (English)",
    devEventDescArHint = "Description (Arabic)",
    devEventDescEnHint = "Description (English)",
    devPublishEventButton = "Publish Event Live",
    devGiftPlayerButton = "+500 Coins & Boost",
    devUnlockMaxButton = "Unlock Lv 30",
    devSavedSuccess = "Saved to Cloud!",
    updateTitle = "Please update to the latest version",
    updateBody = { v -> "A new version of the game ($v) is available. Update now to get the latest improvements." },
    updateNow = "Update now",
    updateLater = "Later",
    updateDownloading = { p -> "Downloading update… $p%" },
    updateFailed = "Could not download the update. Check your connection and try again.",
    updateAllowInstall = "Allow the game to install apps on the next page, then come back and tap “Update now”.",
    loadingLabel = "Loading..."
)

fun stringsFor(language: GameLanguage): GameStrings = when (language) {
    GameLanguage.ARABIC -> ArabicStrings
    GameLanguage.ENGLISH -> EnglishStrings
}
