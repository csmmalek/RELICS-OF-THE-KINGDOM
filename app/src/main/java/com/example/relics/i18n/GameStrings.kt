package com.example.relics.i18n

import androidx.compose.runtime.Immutable
import com.example.relics.data.LevelCatalog
import com.example.relics.model.BoardShapeKind
import com.example.relics.model.GameLanguage
import com.example.relics.model.GravityDirection
import com.example.relics.model.NightmareScenario
import com.example.relics.model.ObstacleGoalKind
import com.example.relics.model.RelicBuffType

@Immutable
interface GameStrings {
    val gameTitle: String
    val gameSubtitle: String
    val play: String
    val settings: String
    val levelMapTitle: String
    val nightmareModeTitle: String
    val nightmareModeSubtitle: String
    val nightmareDangerLabel: String
    val nightmareTimerLabel: String
    val skipNightmare: String
    val kingSavedTitle: String
    val kingDoomedTitle: String
    val levelPrefix: (Int) -> String
    val chapterNames: List<String>
    val moves: String
    val goals: String
    val score: String
    val bestScoreLabel: String
    val targetScore: String
    val pause: String
    val resume: String
    val restart: String
    val replay: String
    val mainMenu: String
    val nextLevel: String
    val retry: String
    val close: String
    val confirm: String
    val cancel: String
    val claim: String
    val claimed: String
    val buy: String
    val equip: String
    val unequip: String
    val equipped: String
    val restore: String
    val maxLevelLabel: String
    val locked: String
    val levelComplete: String
    val levelFailed: String
    val outOfMovesMessage: String
    val dangerOverwhelmedMessage: String
    val timerExpiredMessage: String
    val rewardsEarned: String
    val coinsLabel: String
    val ownedLabel: (Int) -> String
    val lockedLevelNote: (Int) -> String
    val confirmExitTitle: String
    val confirmExitBody: String
    val confirmRestartBody: String
    val reshufflingNotice: String
    val targetingPrompt: (String) -> String
    val cancelTargeting: String
    val comboCallout: (Int) -> String
    val comboTierCallout: (Int) -> String?
    val feverCallout: String
    val comboMeterLabel: String
    val specialCreatedCallout: (String) -> String
    val shopTitle: String
    val dailyTitle: String
    val questsTitle: String
    val questsTab: String
    val achievementsTab: String
    val relicHallTitle: String
    val relicLoadoutHint: String
    val dayPrefix: (Int) -> String
    val dailyReadyBadge: String
    val dailyAlreadyClaimed: String
    val bundleName: String
    val bundleDesc: String
    val megaBundleName: String
    val megaBundleDesc: String
    val milestoneVaultTitle: String
    val milestoneVaultSubtitle: String
    val milestoneChestLabel: (Int) -> String
    val milestoneUnlockNote: (Int) -> String
    val magicSurgeBadge: (Int) -> String
    val treasureRushBadge: String
    val bossStageBadge: String
    val obstacleIce: String
    val obstacleCrate: String
    val obstacleLock: String
    val obstacleStone: String
    val obstacleSeal: String
    val obstacleMonster: String
    val obstacleFire: String
    val obstacleWater: String
    val obstacleChest: String
    val shapeName: (BoardShapeKind) -> String
    val gravityName: (GravityDirection) -> String
    val settingsTitle: String
    val masterVolume: String
    val musicVolume: String
    val sfxVolume: String
    val musicToggle: String
    val sfxToggle: String
    val vibrationToggle: String
    val languageLabel: String
    val arabicOption: String
    val englishOption: String
    val graphicsQualityLabel: String
    val qualityLow: String
    val qualityMedium: String
    val qualityHigh: String
    val resetSettings: String
    val backButton: String
    val powerHammer: String
    val powerBomb: String
    val powerLightning: String
    val powerSeal: String
    val powerPropeller: String
    val relicNames: Map<String, String>
    val relicBuffText: (RelicBuffType, Int) -> String
    val questTitles: Map<String, String>
    val achievementTitles: Map<String, String>
    val nightmareTitle: (NightmareScenario) -> String
    val nightmareDesc: (NightmareScenario) -> String
    val levelName: (Int) -> String
    val guestModeBadge: String
    val signedInBadge: String
    val guestTrialBanner: (Int) -> String
    val accountTitle: String
    val accountBody: String
    val signInButton: String
    val createAccountButton: String
    val switchToCreateAccount: String
    val switchToSignIn: String
    val forgotPassword: String
    val emailLabel: String
    val passwordLabel: String
    val passwordResetSent: String
    val authErrInvalidEmail: String
    val authErrWeakPassword: String
    val authErrWrongCredentials: String
    val authErrEmailInUse: String
    val authErrOperationNotAllowed: String
    val authErrTooManyRequests: String
    val authErrNetwork: String
    val authErrNotConfigured: String
    val authErrGeneric: String
    val devUnverifiedTitle: String
    val devUnverifiedBody: (String) -> String
    val resendVerificationButton: String
    val refreshVerificationButton: String
    val verificationSentNotice: String
    val verificationStillPendingNotice: String
    val verificationSuccessNotice: String
    val continueAsGuest: String
    val signOut: String
    val displayNameLabel: String
    val saveIdentity: String
    val avatarsTitle: String
    val avatarUnlocked: String
    val avatarNames: Map<String, String>
    val avatarUnlockHints: Map<String, String>
    val accountSuspendedNotice: String
    val onlineHubTitle: String
    val leaderboardTab: String
    val clansTab: String
    val friendsTab: String
    val eventsTab: String
    val youTag: String
    val vipTag: String
    val devTag: String
    val createClanTitle: String
    val clanNameHint: String
    val clanDescHint: String
    val createClanButton: String
    val joinClanButton: String
    val leaveClanButton: String
    val openChatButton: String
    val myClanHeader: String
    val discoverClansHeader: String
    val membersLabel: (Int) -> String
    val pendingRequestsHeader: String
    val myFriendsHeader: String
    val discoverPlayersHeader: String
    val addFriendButton: String
    val friendPendingTag: String
    val acceptButton: String
    val declineButton: String
    val chatHint: String
    val sendButton: String
    val noMessagesYet: String
    val noEventsYet: String
    val eventDailyLabel: String
    val eventWeeklyLabel: String
    val eventSeasonalLabel: String
    val eventProgressLabel: (Int, Int) -> String
    val devConsoleButton: String
    val devConsoleTitle: String
    val devTabConfig: String
    val devTabEvents: String
    val devTabAccounts: String
    val devGuestLimitLabel: (Int) -> String
    val devCoinMultLabel: (Int) -> String
    val devAnnouncementArHint: String
    val devAnnouncementEnHint: String
    val devSeasonArHint: String
    val devSeasonEnHint: String
    val devMaintenanceLabel: String
    val devSaveConfigButton: String
    val devSeedEventsButton: String
    val devAddEventTitle: String
    val devEventTitleArHint: String
    val devEventTitleEnHint: String
    val devEventDescArHint: String
    val devEventDescEnHint: String
    val devPublishEventButton: String
    val devGiftPlayerButton: String
    val devUnlockMaxButton: String
    val devSavedSuccess: String
    val loadingLabel: String
    val liveEventsButton: String
    val liveEventsTitle: String
    val liveEventsSubtitle: String
    val serverSyncLabel: String
    val serverSourceGithub: String
    val serverSourceLocal: String
    val serverSourceCache: String
    val serverSyncing: String
    val serverOffline: String
    val syncNowButton: String
    val updateAvailableTitle: String
    val newContentArrivedBanner: (Int, Int) -> String
    val currentVersionLabel: String
    val latestVersionLabel: String
    val downloadUpdateButton: String
    val otaUpToDateNote: String
    val otaStagesLoadedLabel: (Int) -> String
    val otaEventsLoadedLabel: (Int) -> String
    val devTabGithubOta: String
    val devOtaUrlLabel: String
    val devSaveAndSyncOta: String
    val devAddStageTitle: String
    val devAddOtaEventTitle: String
    val devDownloadJsonButton: String
    val devCopyJsonButton: String
    val devCopiedJsonNotice: String
    val devOtaGuideText: String
    val reduceMotionLabel: String
    val reduceMotionHint: String
    val playerProfileTitle: String
    val profileOverviewTab: String
    val profileAvatarsTab: String
    val profileFramesTab: String
    val profileAchievementsTab: String
    val profileFriendsTab: String
    val xpProgressLabel: (Int, Int, Int) -> String
    val changeAvatarButton: String
    val changeFrameButton: String
    val previewFrameButton: String
    val clearFrameButton: String
    val profilePublicPrivacyLabel: String
    val profilePublicPrivacyHint: String
    val shareProfileSummaryButton: String
    val frameStatusLocked: String
    val frameStatusCollecting: String
    val frameStatusReady: String
    val frameStatusOwned: String
    val shardsProgressLabel: (Int, Int) -> String
    val unlockFrameButton: String
    val nonBuyableFrameBadge: String
    val shardSourcesTitle: String
    val blockUserButton: String
    val unblockUserButton: String
    val blockedUsersLabel: String
    val inspectProfileTitle: String
    val leaderboardGlobalTab: String
    val leaderboardWeeklyTab: String
    val leaderboardMonthlyTab: String
    val leaderboardSeasonalTab: String
    val offlineNoticeHonest: String
    val localScopeBadge: String
    val cloudScopeBadge: String
    val devConsoleOpenStudioButton: String
    val editorPlaytestBanner: String
    val editorReturnButton: String
    val serverSourceLocalFile: String
    val inGameUpdateTitle: String
    val inGameUpdateSubtitle: String
    val inGameUpdateInstallButton: String
    val inGameUpdateLaterButton: String
    val inGameUpdateInstalling: String
    val inGameUpdateConfigChanged: String
    val inGameUpdateSizeLabel: (String) -> String
    val inGameUpdateAddedLevels: (Int) -> String
    val inGameUpdateAddedEvents: (Int) -> String
    val inGameUpdateAddedExtras: (Int) -> String
    val inGameUpdateSuccessBanner: (Int, Int, Int) -> String
    val internalUpdateTitle: String
    val internalUpdateDesc: String
    val internalUpdatePickButton: String
    val internalUpdateMergeTitle: String
    val internalUpdateMergeHint: String
    val internalUpdateApplyButton: String
    val internalUpdateExportButton: String
    val internalUpdateStagedSuccess: (String, Int) -> String
    val internalUpdateAppliedNotice: (Int, Int) -> String
    val featuredEventRewardsTrackTitle: String
    val featuredEventStagesTitle: String
    val featuredEventMissionsTitle: String
    val featuredEventClaimTierButton: String
    val featuredEventPlayStageButton: String
    val featuredEventTierGoalLabel: (Int, Int) -> String
    val inGameUpdateMajorEvent: (String) -> String
    val copyAiPromptButton: String
    val copyAiPromptNotice: String
    val playerIdLabel: String
    val copyPlayerIdButton: String
    val copiedPlayerIdNotice: String
    val registrationNameLabel: String
    val nameLockedHint: String
    val nameChangeCardLabel: String
    val nameChangeCardsCountLabel: (Int) -> String
    val useNameChangeCardAction: String
    val level10NameCardRewardNotice: String
    val renameSuccessNotice: String
    val nameChangeNotEnoughRa: String
    val nameChangeInvalid: String
    fun renameWithRaAction(cost: Int): String
    val bannedTitle: String
    val bannedUntilLabel: String
    val banReasonLabel: String
    val banRemainingLabel: String
    val banSignOutButton: String
    val mailboxTitle: String
    val mailboxButton: String
    val mailboxEmpty: String
    val mailboxClaimReward: String
    val mailboxClaimed: String
    val mailboxCopyCode: String
    val redeemCodeTitle: String
    val redeemCodeHint: String
    val redeemCodeButton: String
    val redeemCodeSuccess: (String) -> String
    val redeemCodeInvalid: String
    val supportReportTitle: String
    val supportReportButton: String
    val reportCategoryLabel: String
    val reportCatSupport: String
    val reportCatHacker: String
    val reportCatBug: String
    val reportTargetIdHint: String
    val reportSubjectHint: String
    val reportMessageHint: String
    val submitReportButton: String
    val reportSubmittedNotice: String
    val myReportsTitle: String
    val devServerOnline: String
    val devWelcomeTitle: String
    val devWelcomeSubtitle: String
    val devPublishGithubButton: String
    val devGithubPatLabel: String
    val devGiftAllPlayersButton: String
    val devBanPlayerTitle: String
    val devUnbanPlayerButton: String
    val devReportsInboxTitle: String
    val devReplyHint: String
    val devResolveReportButton: String
    val devPublishMailButton: String
    val devCreateCodeButton: String
    val devTabGiftCodes: String
    val devTabPublicMail: String
    val devTabStagesGithub: String
    val devTabAnalyticsBackup: String
    val raCurrencyLabel: String
    val rsCurrencyLabel: String
    val relicShardsLabel: String
    val transactionLedgerTitle: String
    val transactionLedgerEmpty: String
    val relicsPassTitle: String
    val relicsPassSubtitle: String
    val relicsPassFreeTrack: String
    val relicsPassPremiumTrack: String
    val relicsPassUnlockPremium: (Int) -> String
    val relicsPassPremiumActive: String
    val relicsPassGiftTitle: String
    val relicsPassGiftHint: String
    val relicsPassGiftSent: String
    val relicsPassGiftNotEnoughRs: String
    val relicsPassGiftTargetNotFound: String
    val relicsPassGiftAlreadyOwned: String
    val relicsPassGiftSelf: String
    val relicsPassGiftAction: (Int) -> String
    val relicsAlbumTitle: String
    val relicsAlbumSubtitle: String
    val albumDownloadGateTitle: String
    val albumDownloadGateDesc: String
    val albumDownloadRetry: String
    val resourcesTitle: String
    val resourcesDesc: String
    val resourcesDownload: String
    val resourcesDownloading: String
    val resourcesDone: String
    val resourcesFailed: String
    val resourcesStatusFormat: String
    val albumSetsTab: String
    val albumPacksTab: String
    val albumTradeTab: String
    val albumCraftButton: (Int) -> String
    val albumDuplicatesCount: (Int) -> String
    val albumDailyTradeCap: (Int, Int) -> String
    val albumGrandRewardTitle: String
    val clanSearchHint: String
    val clanMembersTitle: String
    val searchBySevenDigitIdHint: String
    val searchPlayerButton: String
    val playerNotFoundNotice: String
    val friendChallengesTitle: String
    val challengeDuelLabel: String
    val challengeCoopLabel: String
    val challengeInviteButton: String
    val challengePlayButton: String
    val securitySelfTestTitle: String
    val securitySelfTestRunButton: String
    val securitySelfTestBlockedNotice: String
    val devSeedSeason01Button: String
    val devPublishBatchButton: String
    val devRollbackBatchButton: String
    val devCloudAuditTitle: String
    val devEconomyDeltaTitle: String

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

object StringsProvider {
    private val ARABIC_CHAPTER_PLACES = listOf(
        "ساحة القلعة", "أبراج السحر", "عرش الآثار", "وادي الفجر البلوري", "قاعات العاصفة",
        "معبد اللهب الأبدي", "الهاوية المتجمدة", "أبراج المجرة", "خزانة الياقوت", "القلعة السماوية"
    )

    private val ENGLISH_CHAPTER_PLACES = listOf(
        "Courtyard Bastions", "Arcane Spires", "Sunspire Throne", "Crystal Dawn Vale", "Storm Halls",
        "Flame Sanctum", "Glacial Abyss", "Starlight Keep", "Ruby Treasury", "Celestial Citadel"
    )

    private fun chapterIndexForLevel(n: Int): Int = when {
        n <= 10 -> 0
        n <= 20 -> 1
        n <= 30 -> 2
        n <= 50 -> 3
        n <= 75 -> 4
        n <= 100 -> 5
        n <= 125 -> 6
        n <= 150 -> 7
        n <= 175 -> 8
        else -> 9
    }

    private val ARABIC_LEVEL_NAMES = listOf(
        "بوابة الساحة", "ماسة الحرس", "الكنوز الساقطة", "إنقاذ الملك: القلعة المحترقة", "ممر الجليد الأيمن",
        "زاوية الصناديق", "جزر البوابات", "جسر الأقفال المقلوب", "إنقاذ الملك: ارتفاع المياه", "حصن الوحوش",
        "قاعة المرايا", "برج الصقيع", "الجزيرة المزدوجة", "إنقاذ الملك: هجوم التنين", "متاهة الكريستال",
        "أختام الساحر", "نصل البوابات", "إنقاذ الملك: انهيار البرج", "المخزن المعلق", "حارس القمة",
        "عرش الشمس", "إنقاذ الملك: الفخ السام", "جدار الصقيع", "أقفال العرش", "إنقاذ الملك: الهروب من الحمم",
        "خزائن الذهب", "قاعة الأسرار", "إنقاذ الملك: السجن الجليدي", "التاج المفقود", "إنقاذ الملك: سقوط الصخور"
    )

    private val ENGLISH_LEVEL_NAMES = listOf(
        "Courtyard Gate", "Diamond Guard", "Sunken Chests", "King's Rescue: Burning Castle", "Rightward Frost",
        "L-Bastion Crates", "Portal Islands", "Upside-Down Locks", "King's Rescue: Rising Water", "Hollow Citadel",
        "Mirror Hall", "Frost Spire", "Twin Portals", "King's Rescue: Dragon Attack", "Crystal Maze",
        "Wizard Seals", "Portal Rampart", "King's Rescue: Collapsing Tower", "Skyward Keep", "Spire Guardian",
        "Sunspire Gate", "King's Rescue: Poisonous Trap", "Wall of Frost", "Throne Locks", "King's Rescue: Lava Escape",
        "Golden Vaults", "Secret Sanctum", "King's Rescue: Frozen Prison", "Lost Diadem", "King's Rescue: Falling Stones"
    )

    private val ARABIC_EXTRA_NOUNS = listOf(
        "بوابة الجواهر", "حصن الياقوت", "شلال الزمرد", "برج البرق", "جسر البوابات",
        "خزانة الملك", "متاهة الصقيع", "قاعة الأختام", "تاج القمر", "مرصد النجوم"
    )

    private val ENGLISH_EXTRA_NOUNS = listOf(
        "Jewel Gate", "Ruby Bastion", "Emerald Cascade", "Lightning Spire", "Portal Bridge",
        "Royal Treasury", "Frost Labyrinth", "Seal Chamber", "Moonlight Crown", "Star Observatory"
    )

    private fun getArabicLevelName(n: Int): String {
        LevelCatalog.getRemoteLevelCustomName(n, GameLanguage.AR)?.let { return it }
        if (n <= ARABIC_LEVEL_NAMES.size) return ARABIC_LEVEL_NAMES[n - 1]
        if (n > 200) return "مرحلة إضافية $n"
        val ch = ARABIC_CHAPTER_PLACES[chapterIndexForLevel(n)]
        if (n in setOf(50, 75, 100, 125, 150, 175, 200)) return "زعيم الفصل: $ch"
        if (n % 10 == 0) return "سباق الكنوز: $ch"
        if (n % 5 == 0) return "اندفاع السحر: $ch"
        val noun = ARABIC_EXTRA_NOUNS[(n - 31) % ARABIC_EXTRA_NOUNS.size]
        return "$noun — $ch"
    }

    private fun getEnglishLevelName(n: Int): String {
        LevelCatalog.getRemoteLevelCustomName(n, GameLanguage.EN)?.let { return it }
        if (n <= ENGLISH_LEVEL_NAMES.size) return ENGLISH_LEVEL_NAMES[n - 1]
        if (n > 200) return "Bonus Stage $n"
        val ch = ENGLISH_CHAPTER_PLACES[chapterIndexForLevel(n)]
        if (n in setOf(50, 75, 100, 125, 150, 175, 200)) return "Chapter Boss: $ch"
        if (n % 10 == 0) return "Treasure Rush: $ch"
        if (n % 5 == 0) return "Magic Surge: $ch"
        val noun = ENGLISH_EXTRA_NOUNS[(n - 31) % ENGLISH_EXTRA_NOUNS.size]
        return "$noun — $ch"
    }

    val Arabic: GameStrings = object : GameStrings {
        override val gameTitle = "آثار المملكة"
        override val gameSubtitle = "النسخة الفائقة المتكاملة"
        override val play = "العب الآن"
        override val settings = "الإعدادات"
        override val levelMapTitle = "خريطة المملكة"
        override val nightmareModeTitle = "إنقاذ الملك"
        override val nightmareModeSubtitle = "أنقذ الملك من الفخاخ قبل فوات الأوان"
        override val nightmareDangerLabel = "خطر الساحة"
        override val nightmareTimerLabel = "الوقت"
        override val skipNightmare = "تخطي التحدي"
        override val kingSavedTitle = "تم إنقاذ الملك!"
        override val kingDoomedTitle = "فشل الإنقاذ!"
        override val levelPrefix: (Int) -> String = { n -> "المرحلة $n" }
        override val chapterNames = listOf(
            "الفصل ١: ساحة القلعة", "الفصل ٢: أبراج السحر", "الفصل ٣: عرش الآثار",
            "الفصل ٤: وادي الفجر البلوري", "الفصل ٥: قاعات العاصفة", "الفصل ٦: معبد اللهب الأبدي",
            "الفصل ٧: الهاوية المتجمدة", "الفصل ٨: أبراج المجرة", "الفصل ٩: خزانة الياقوت",
            "الفصل ١٠: القلعة السماوية"
        )
        override val moves = "الحركات"
        override val goals = "الأهداف"
        override val score = "النقاط"
        override val bestScoreLabel = "أفضل نتيجة"
        override val targetScore = "نقاط الهدف"
        override val pause = "إيقاف مؤقت"
        override val resume = "استئناف"
        override val restart = "إعادة المرحلة"
        override val replay = "إعادة اللعب"
        override val mainMenu = "القائمة الرئيسية"
        override val nextLevel = "المرحلة التالية"
        override val retry = "إعادة المحاولة"
        override val close = "إغلاق"
        override val confirm = "تأكيد"
        override val cancel = "إلغاء"
        override val claim = "استلام"
        override val claimed = "تم الاستلام"
        override val buy = "شراء"
        override val equip = "تجهيز"
        override val unequip = "إلغاء التجهيز"
        override val equipped = "مجهز"
        override val restore = "ترقية"
        override val maxLevelLabel = "أقصى مستوى"
        override val locked = "مقفل"
        override val levelComplete = "اكتملت المرحلة!"
        override val levelFailed = "انتهت المحاولة!"
        override val outOfMovesMessage = "نفدت الحركات قبل إكمال جميع الأهداف الملكية."
        override val dangerOverwhelmedMessage = "بلغ الخطر ذروته قبل إتمام إنقاذ الملك!"
        override val timerExpiredMessage = "انتهى الوقت المحدد قبل إنقاذ الملك!"
        override val rewardsEarned = "المكافآت المكتسبة"
        override val coinsLabel = "عملة"
        override val ownedLabel: (Int) -> String = { c -> "المملوك: $c" }
        override val lockedLevelNote: (Int) -> String = { prev -> "أكمل المرحلة $prev أولاً لفتح هذه المرحلة" }
        override val confirmExitTitle = "مغادرة المرحلة؟"
        override val confirmExitBody = "سيتم فقدان التقدم غير المحفوظ في هذه المرحلة."
        override val confirmRestartBody = "هل تريد إعادة تشغيل المرحلة من البداية؟"
        override val reshufflingNotice = "لا توجد حركات متاحة — إعادة خلط اللوحة!"
        override val targetingPrompt: (String) -> String = { name -> "اختر خانة لتفعيل: $name" }
        override val cancelTargeting = "إلغاء"
        override val comboCallout: (Int) -> String = { count -> "تتابع ملكي ×$count!" }
        override val comboTierCallout: (Int) -> String? = { wave ->
            when {
                wave == 2 -> "ممتاز! تتابع ×2"
                wave == 3 -> "رائع! تتابع ×3"
                wave == 4 -> "مذهل! تتابع ×4"
                wave == 5 -> "تتابع ملكي ×5!"
                wave >= 6 -> "لا يُصدّق! تتابع ×$wave!"
                else -> null
            }
        }
        override val feverCallout = "حمى التتابع الملكية! ×2 نقاط"
        override val comboMeterLabel = "طاقة الكومبو"
        override val specialCreatedCallout: (String) -> String = { name -> "تم صنع $name!" }
        override val shopTitle = "متجر المملكة"
        override val dailyTitle = "المكافآت اليومية"
        override val questsTitle = "المهام والإنجازات"
        override val questsTab = "المهام"
        override val achievementsTab = "الإنجازات"
        override val relicHallTitle = "قاعة الآثار الملكية"
        override val relicLoadoutHint = "جهّز حتى أثرين لمنح قدرات دائمة داخل المراحل"
        override val dayPrefix: (Int) -> String = { d -> "اليوم $d" }
        override val dailyReadyBadge = "مكافأة جاهزة!"
        override val dailyAlreadyClaimed = "تم استلام مكافأة اليوم — عد غداً!"
        override val bundleName = "صندوق الترسانة الملكي"
        override val bundleDesc = "+١ من كل أداة مساعدة"
        override val megaBundleName = "حزمة الإمبراطور الماسية"
        override val megaBundleDesc = "+٣ من كل أداة مساعدة خارقة"
        override val milestoneVaultTitle = "خزائن الكنوز الملكية"
        override val milestoneVaultSubtitle = "افتح صناديق الجوائز الثمينة كل عدة مراحل حتى ٢٠٠"
        override val milestoneChestLabel: (Int) -> String = { lv -> "كنز المرحلة $lv" }
        override val milestoneUnlockNote: (Int) -> String = { lv -> "أكمل المرحلة $lv لفتح الخزنة" }
        override val magicSurgeBadge: (Int) -> String = { count -> "اندفاع سحري +$count" }
        override val treasureRushBadge = "سباق الكنوز"
        override val bossStageBadge = "قلعة الزعيم"
        override val obstacleIce = "الجليد"
        override val obstacleCrate = "الصناديق"
        override val obstacleLock = "الأقفال"
        override val obstacleStone = "الصخور"
        override val obstacleSeal = "الأختام"
        override val obstacleMonster = "الوحوش"
        override val obstacleFire = "النيران"
        override val obstacleWater = "المياه"
        override val obstacleChest = "الكنوز"
        override val shapeName: (BoardShapeKind) -> String = { shape ->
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
                BoardShapeKind.TWIN_CHAMBERS -> "القاعتان التوأم"
                BoardShapeKind.ROYAL_CROWN -> "لوحة التاج الملكي"
                BoardShapeKind.OCTAGON_BASTION -> "حصن المثمّن"
                BoardShapeKind.IRREGULAR -> "مخطط ملكي خاص"
            }
        }
        override val gravityName: (GravityDirection) -> String = { g ->
            when (g) {
                GravityDirection.DOWN -> "جاذبية للأسفل"
                GravityDirection.UP -> "جاذبية للأعلى"
                GravityDirection.LEFT -> "جاذبية لليسار"
                GravityDirection.RIGHT -> "جاذبية لليمين"
            }
        }
        override val settingsTitle = "الإعدادات"
        override val masterVolume = "مستوى الصوت العام"
        override val musicVolume = "مستوى الموسيقى"
        override val sfxVolume = "مستوى المؤثرات"
        override val musicToggle = "الموسيقى"
        override val sfxToggle = "المؤثرات الصوتية"
        override val vibrationToggle = "الاهتزاز"
        override val languageLabel = "اللغة"
        override val arabicOption = "العربية"
        override val englishOption = "English"
        override val graphicsQualityLabel = "جودة الرسوميات"
        override val qualityLow = "منخفضة"
        override val qualityMedium = "متوسطة"
        override val qualityHigh = "عالية"
        override val resetSettings = "إعادة ضبط الإعدادات"
        override val backButton = "رجوع"
        override val powerHammer = "المطرقة الملكية"
        override val powerBomb = "قنبلة التاج"
        override val powerLightning = "صاروخ البرق"
        override val powerSeal = "الجرم القزحي"
        override val powerPropeller = "الكرة الطائرة"
        override val relicNames = mapOf(
            "relic_crown_regent" to "تاج الوصي الأول",
            "relic_frost_chalice" to "كأس الجليد الأزلي",
            "relic_golden_compass" to "بوصلة الخزانة",
            "relic_storm_blade" to "نصل العاصفة",
            "relic_emerald_scepter" to "صولجان الزمرد",
            "relic_iron_bastion" to "درع الحصن الحديدي",
            "relic_astral_orb" to "كرة النجوم",
            "relic_sun_diadem" to "إكليل الشمس الأعظم",
            "relic_ruby_gauntlet" to "قفاز الياقوت الملكي",
            "relic_sapphire_aegis" to "درع الزفير الأبدي",
            "relic_galaxy_crown" to "تاج المجرة السماوي",
            "relic_emperor_seal" to "ختم الإمبراطور الأعظم"
        )
        override val relicBuffText: (RelicBuffType, Int) -> String = { type, v ->
            when (type) {
                RelicBuffType.EXTRA_MOVES -> "+$v حركات إضافية في كل مرحلة"
                RelicBuffType.SCORE_BOOST_PERCENT -> "+$v% نقاط إضافية للمطابقات"
                RelicBuffType.COIN_BOOST_PERCENT -> "+$v% عملات إضافية عند الفوز"
                RelicBuffType.STARTING_SPECIAL -> "يبدأ المرحلة بـ $v قطعة خاصة"
            }
        }
        override val questTitles = mapOf(
            "q_match_80" to "طابق ٨٠ قطعة ملكية",
            "q_special_10" to "اصنع ١٠ قطع خاصة",
            "q_obs_20" to "حطّم ٢٠ عائقاً",
            "q_win_3" to "أكمل ٣ مراحل بنجاح",
            "q_match_250" to "طابق ٢٥٠ قطعة ملكية",
            "q_obs_60" to "حطّم ٦٠ عائقاً في الحملة",
            "q_win_15" to "انتصر في ١٥ مرحلة",
            "q_special_40" to "اصنع ٤٠ قطعة خاصة خارقة",
            "q_match_800" to "طابق ٨٠٠ جوهرة ملكية"
        )
        override val achievementTitles = mapOf(
            "ach_stars_15" to "جامع النجوم (١٥ نجمة)",
            "ach_stars_45" to "حارس النجوم (٤٥ نجمة)",
            "ach_stars_150" to "أمير الكوكبة (١٥٠ نجمة)",
            "ach_stars_300" to "سيد المجرة (٣٠٠ نجمة)",
            "ach_stars_500" to "أسطورة السماء (٥٠٠ نجمة)",
            "ach_lvl_10" to "فاتح ساحة القلعة",
            "ach_lvl_20" to "فاتح أبراج السحر",
            "ach_lvl_30" to "بطل عرش الآثار",
            "ach_lvl_50" to "قاهر قلعة الزعيم ٥٠",
            "ach_lvl_100" to "فاتح المئوية الملكية",
            "ach_lvl_150" to "حامي خزانة الياقوت",
            "ach_lvl_200" to "إمبراطور المراحل ٢٠٠",
            "ach_nightmare_4" to "منقذ الملك (٤ مهام إنقاذ)",
            "ach_nightmare_12" to "قاهر جميع تحديات إنقاذ الملك"
        )
        override val nightmareTitle: (NightmareScenario) -> String = { s ->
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
        }
        override val nightmareDesc: (NightmareScenario) -> String = { s ->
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
        }
        override val levelName: (Int) -> String = ::getArabicLevelName
        override val guestModeBadge = "وضع الضيف"
        override val signedInBadge = "مسجّل الدخول"
        override val guestTrialBanner: (Int) -> String = { maxLv -> "وضع الضيف: متاح حتى المرحلة $maxLv — سجّل بالبريد للحفظ واللعب أونلاين" }
        override val accountTitle = "حسابك الملكي"
        override val accountBody = "اكتملت فترة تجربة الضيف أو فتحت ميزة أونلاين! سجّل الدخول ببريدك الإلكتروني لحفظ تقدمك ومنافسة اللاعبين."
        override val signInButton = "تسجيل الدخول"
        override val createAccountButton = "إنشاء حساب"
        override val switchToCreateAccount = "ليس لديك حساب؟ أنشئ حساباً"
        override val switchToSignIn = "لديك حساب؟ سجّل الدخول"
        override val forgotPassword = "نسيت كلمة المرور؟"
        override val emailLabel = "البريد الإلكتروني"
        override val passwordLabel = "كلمة المرور (6 أحرف على الأقل)"
        override val passwordResetSent = "أرسلنا رابط استعادة كلمة المرور إلى بريدك."
        override val authErrInvalidEmail = "صيغة البريد الإلكتروني غير صحيحة."
        override val authErrWeakPassword = "كلمة المرور ضعيفة: استخدم 6 أحرف على الأقل."
        override val authErrWrongCredentials = "البريد أو كلمة المرور غير صحيحة (إذا كان مسجّلاً مسبقاً بجوجل استخدم «نسيت كلمة المرور؟» لتعيين كلمة مرور جديدة)."
        override val authErrEmailInUse = "هذا البريد مسجّل مسبقاً؛ بدّل إلى «تسجيل الدخول» أو استخدم «نسيت كلمة المرور؟» لتعيين كلمة مرور."
        override val authErrOperationNotAllowed = "مزود البريد الإلكتروني وكلمة المرور غير مفعّل في Firebase Console (Authentication → Sign-in method)."
        override val authErrTooManyRequests = "محاولات كثيرة متتالية؛ انتظر قليلاً ثم أعد المحاولة."
        override val authErrNetwork = "لا يوجد اتصال بالإنترنت."
        override val authErrNotConfigured = "التسجيل السحابي غير مفعّل في هذا البناء (ينقصه ملف google-services.json)."
        override val authErrGeneric = "تعذّر تسجيل الدخول. حاول مرة أخرى."
        override val devUnverifiedTitle = "بانتظار تأكيد بريد المطور"
        override val devUnverifiedBody: (String) -> String = { email ->
            "الحساب ($email) مسجّل كبريد مطوّر معتمد، لكن يلزم تأكيده من رابط التفعيل المرسل إلى بريدك في Gmail لفتح لوحة السحابة، ثم اضغط تحديث."
        }
        override val resendVerificationButton = "إرسال رابط التفعيل"
        override val refreshVerificationButton = "تحديث حالة التفعيل"
        override val verificationSentNotice = "تم إرسال رابط التفعيل إلى بريدك (تفقّد البريد الوارد و Spam) ثم افتح الرابط واضغط تحديث."
        override val verificationStillPendingNotice = "لم يتم تأكيد البريد بعد — افتح الرابط في Gmail أولاً ثم اضغط تحديث."
        override val verificationSuccessNotice = "تم تأكيد بريد المطور بنجاح! تم فتح صلاحيات السحابة."
        override val continueAsGuest = "متابعة كضيف"
        override val signOut = "تسجيل الخروج"
        override val displayNameLabel = "الاسم الملكي"
        override val saveIdentity = "حفظ الهوية"
        override val avatarsTitle = "صور البروفايل الملكية"
        override val avatarUnlocked = "مفتوحة"
        override val avatarNames = mapOf(
            "avatar_prince" to "الملك المتوّج",
            "avatar_queen" to "ملكة الزمرد",
            "avatar_knight" to "فارس الحصن",
            "avatar_sorceress" to "ساحرة البلاط",
            "avatar_wizard" to "الساحر الحكيم",
            "avatar_dragon" to "حامي التنين",
            "avatar_guardian" to "الحارس المدرّع",
            "avatar_adventurer" to "بطلة المغامرة",
            "avatar_wolf" to "ذئب الصقيع الحارس",
            "avatar_shadow" to "بطل الظلال الغامض"
        )
        override val avatarUnlockHints = mapOf(
            "avatar_prince" to "متاحة منذ البداية",
            "avatar_queen" to "تُفتح بعد ١ مرحلة إنقاذ ملك",
            "avatar_knight" to "تُفتح بعد المرحلة ٥",
            "avatar_sorceress" to "تُفتح بعد المرحلة ١٢",
            "avatar_wizard" to "تُفتح بعد المرحلة ١٨",
            "avatar_dragon" to "تُفتح بعد ٣ مراحل إنقاذ ملك",
            "avatar_guardian" to "تُفتح عند جمع ٢٥ نجمة",
            "avatar_adventurer" to "تُفتح عند جمع ٤٥ نجمة",
            "avatar_wolf" to "تُفتح بعد ٥ مراحل إنقاذ ملك",
            "avatar_shadow" to "تُفتح عند الوصول للمرحلة ٣٠"
        )
        override val accountSuspendedNotice = "تم تعليق هذا الحساب مؤقتاً من لوحة المطور."
        override val onlineHubTitle = "المملكة أونلاين"
        override val leaderboardTab = "التصنيف"
        override val clansTab = "التحالفات"
        override val friendsTab = "الأصدقاء"
        override val eventsTab = "الأحداث"
        override val youTag = "أنت"
        override val vipTag = "VIP"
        override val devTag = "المطور"
        override val createClanTitle = "تأسيس تحالف ملكي"
        override val clanNameHint = "اسم التحالف"
        override val clanDescHint = "وصف التحالف"
        override val createClanButton = "إنشاء التحالف"
        override val joinClanButton = "انضمام"
        override val leaveClanButton = "مغادرة"
        override val openChatButton = "المراسلة"
        override val myClanHeader = "تحالفي"
        override val discoverClansHeader = "استكشاف التحالفات"
        override val membersLabel: (Int) -> String = { c -> "$c أعضاء" }
        override val pendingRequestsHeader = "طلبات الصداقة الواردة"
        override val myFriendsHeader = "أصدقائي"
        override val discoverPlayersHeader = "لاعبون مقترحون"
        override val addFriendButton = "إضافة صديق"
        override val friendPendingTag = "معلّق"
        override val acceptButton = "قبول"
        override val declineButton = "رفض"
        override val chatHint = "اكتب رسالة ملكية..."
        override val sendButton = "إرسال"
        override val noMessagesYet = "لا توجد رسائل بعد — ابدأ المحادثة!"
        override val noEventsYet = "لا توجد أحداث نشطة حالياً — ترقّب التحديث القادم!"
        override val eventDailyLabel = "حدث يومي"
        override val eventWeeklyLabel = "حدث أسبوعي"
        override val eventSeasonalLabel = "حدث موسمي"
        override val eventProgressLabel: (Int, Int) -> String = { cur, tgt -> "التقدم: $cur / $tgt" }
        override val devConsoleButton = "لوحة تحكم المطور"
        override val devConsoleTitle = "لوحة تحكم المطور"
        override val devTabConfig = "إعدادات اللعبة"
        override val devTabEvents = "الأحداث الحية"
        override val devTabAccounts = "حسابات اللاعبين"
        override val devGuestLimitLabel: (Int) -> String = { n -> "حد مراحل الضيف قبل التسجيل: $n" }
        override val devCoinMultLabel: (Int) -> String = { m -> "مضاعف العملات العالمي: ×$m" }
        override val devAnnouncementArHint = "إعلان ملكي (عربي)"
        override val devAnnouncementEnHint = "إعلان ملكي (إنجليزي)"
        override val devSeasonArHint = "عنوان الموسم (عربي)"
        override val devSeasonEnHint = "عنوان الموسم (إنجليزي)"
        override val devMaintenanceLabel = "وضع الصيانة / تنبيه الخادم"
        override val devSaveConfigButton = "حفظ الإعدادات السحابية"
        override val devSeedEventsButton = "نشر أحداث يومية وأسبوعية وموسمية جاهزة"
        override val devAddEventTitle = "إضافة حدث جديد"
        override val devEventTitleArHint = "عنوان الحدث (عربي)"
        override val devEventTitleEnHint = "عنوان الحدث (إنجليزي)"
        override val devEventDescArHint = "وصف الحدث (عربي)"
        override val devEventDescEnHint = "وصف الحدث (إنجليزي)"
        override val devPublishEventButton = "نشر الحدث الآن"
        override val devGiftPlayerButton = "+٥٠٠ عملة و ترقية"
        override val devUnlockMaxButton = "فتح ٢٠٠ مرحلة"
        override val devSavedSuccess = "تم الحفظ في السحابة بنجاح!"
        override val loadingLabel = "جاري التحميل..."
        override val liveEventsButton = "الأحداث الحية"
        override val liveEventsTitle = "أحداث المملكة المباشرة"
        override val liveEventsSubtitle = "تُحدَّث الأحداث والجوائز تلقائياً من خادم GitHub عند توفر الإنترنت"
        override val serverSyncLabel = "خادم GitHub"
        override val serverSourceGithub = "متصل بـ GitHub المباشر"
        override val serverSourceLocal = "الحزمة المحلية المباشرة"
        override val serverSourceCache = "محفوظ للاستخدام دون إنترنت"
        override val serverSyncing = "جاري التحقق من التحديثات..."
        override val serverOffline = "وضع عدم الاتصال (محفوظ محلياً)"
        override val syncNowButton = "مزامنة الآن"
        override val updateAvailableTitle = "تحديث الخادم المباشر"
        override val newContentArrivedBanner: (Int, Int) -> String = { rev, count -> "وصل تحديث مباشر من السيرفر (نسخة #$rev) • $count مرحلة سحابية متاحة!" }
        override val currentVersionLabel = "الإصدار المثبت"
        override val latestVersionLabel = "أحدث إصدار بالخادم"
        override val downloadUpdateButton = "تنزيل التحديث الجديد"
        override val otaUpToDateNote = "تطبيقك محدّث ومرتبط تلقائياً بمراحل وأحداث السيرفر"
        override val otaStagesLoadedLabel: (Int) -> String = { c -> "مراحل من الخادم: $c" }
        override val otaEventsLoadedLabel: (Int) -> String = { c -> "أحداث نشطة من الخادم: $c" }
        override val devTabGithubOta = "سيرفر GitHub"
        override val devOtaUrlLabel = "رابط ملف التحديثات (GitHub Raw JSON)"
        override val devSaveAndSyncOta = "حفظ الرابط ومزامنة السيرفر"
        override val devAddStageTitle = "إضافة مرحلة جديدة إلى ملف السيرفر"
        override val devAddOtaEventTitle = "إضافة حدث مباشر إلى ملف السيرفر"
        override val devDownloadJsonButton = "حفظ live-content.json"
        override val devCopyJsonButton = "نسخ JSON للنشر في GitHub"
        override val devCopiedJsonNotice = "تم نسخ ملف live-content.json! ارفعه إلى مجلد public في مستودع GitHub ليصل تلقائياً لجميع اللاعبين."
        override val devOtaGuideText = "ارفع ملف live-content.json إلى مسار public/live-content.json في مستودع GitHub (أو عدّل الرابط أعلاه). كل تعديل على GitHub سيصل تلقائياً للاعبين عند اتصالهم بالإنترنت دون تحديث المتجر."
        override val reduceMotionLabel = "تقليل حركة الإطارات والمؤثرات"
        override val reduceMotionHint = "لتوفير البطارية وتقليل التوهج المتحرك"
        override val playerProfileTitle = "الملف الشخصي الملكي"
        override val profileOverviewTab = "الإحصائيات"
        override val profileAvatarsTab = "الصور (١٠)"
        override val profileFramesTab = "الإطارات (١٠)"
        override val profileAchievementsTab = "الإنجازات"
        override val profileFriendsTab = "الأصدقاء"
        override val xpProgressLabel: (Int, Int, Int) -> String = { lv, cur, next -> "المستوى $lv • $cur / $next XP" }
        override val changeAvatarButton = "تغيير الصورة"
        override val changeFrameButton = "تغيير الإطار"
        override val previewFrameButton = "معاينة"
        override val clearFrameButton = "بدون إطار"
        override val profilePublicPrivacyLabel = "إظهار ملفي في التصنيف والبحث العام"
        override val profilePublicPrivacyHint = "عند الإيقاف يختفي ملفك من قوائم التصنيف العامة"
        override val shareProfileSummaryButton = "نسخ ومشاركة الملخص"
        override val frameStatusLocked = "مقفل"
        override val frameStatusCollecting = "قيد التجميع"
        override val frameStatusReady = "جاهز للفتح!"
        override val frameStatusOwned = "مملوك"
        override val shardsProgressLabel: (Int, Int) -> String = { cur, req -> "الشظايا: $cur / $req" }
        override val unlockFrameButton = "فتح الإطار الآن"
        override val nonBuyableFrameBadge = "مكافأة استحقاق • غير قابل للشراء"
        override val shardSourcesTitle = "مصادر شظايا وبطاقات الإطارات"
        override val blockUserButton = "حظر"
        override val unblockUserButton = "إلغاء الحظر"
        override val blockedUsersLabel = "قائمة المحظورين"
        override val inspectProfileTitle = "ملف اللاعب"
        override val leaderboardGlobalTab = "العالمي"
        override val leaderboardWeeklyTab = "الأسبوعي"
        override val leaderboardMonthlyTab = "الشهري"
        override val leaderboardSeasonalTab = "قواعد الموسم"
        override val offlineNoticeHonest = "وضع غير متصل / ضيف: الأصدقاء والتصنيف والتحالفات تتطلب تسجيل الدخول بالبريد واتصال Firebase."
        override val localScopeBadge = "جهاز محلي"
        override val cloudScopeBadge = "خادم سحابي"
        override val devConsoleOpenStudioButton = "مركز المطور واستوديو المراحل (محلي + سحابي)"
        override val editorPlaytestBanner = "وضع اختبار المحرر — لن يؤثر على تقدم الحملة"
        override val editorReturnButton = "العودة للمحرر"
        override val serverSourceLocalFile = "ملف تحديث داخلي"
        override val inGameUpdateTitle = "يتوفر تحديث جديد للمملكة!"
        override val inGameUpdateSubtitle = "سيتم تنزيل الإضافات الجديدة فقط دون إعادة تحميل اللعبة"
        override val inGameUpdateInstallButton = "تنزيل وتثبيت التحديث"
        override val inGameUpdateLaterButton = "لاحقاً"
        override val inGameUpdateInstalling = "جاري تنزيل الإضافات وتثبيتها..."
        override val inGameUpdateConfigChanged = "تحديث إعدادات الموسم والمكافآت"
        override val inGameUpdateSizeLabel: (String) -> String = { sz -> "حجم الإضافة: $sz فقط" }
        override val inGameUpdateAddedLevels: (Int) -> String = { c -> "+$c مراحل جديدة / محدّثة" }
        override val inGameUpdateAddedEvents: (Int) -> String = { c -> "+$c أحداث حية جديدة" }
        override val inGameUpdateAddedExtras: (Int) -> String = { c -> "+$c فصول وخزائن كنوز" }
        override val inGameUpdateSuccessBanner: (Int, Int, Int) -> String = { rev, lvls, evts ->
            "تم تثبيت التحديث (نسخة #$rev) بنجاح! (+$lvls مراحل، +$evts أحداث)"
        }
        override val internalUpdateTitle = "إضافة ملف تحديث داخلي (JSON / ZIP)"
        override val internalUpdateDesc = "اختر ملف تحديث من جهازك (live-content.json أو حزمة مراحل أو ملف مرحلة) لتطبيقه فوراً دون تحديث APK."
        override val internalUpdatePickButton = "اختيار ملف تحديث داخلي"
        override val internalUpdateMergeTitle = "دمج الإضافات فقط (تحديث تزايدي)"
        override val internalUpdateMergeHint = "يضيف المراحل والأحداث الجديدة فوق الحالية دون حذفها"
        override val internalUpdateApplyButton = "تثبيت التحديث الداخلي الآن"
        override val internalUpdateExportButton = "تصدير ملف التحديث المدمج"
        override val internalUpdateStagedSuccess: (String, Int) -> String = { name, count ->
            "تم فحص «$name» بنجاح ($count عنصر إضافي/محدّث جاهز للتثبيت)."
        }
        override val internalUpdateAppliedNotice: (Int, Int) -> String = { rev, count ->
            "تم تطبيق التحديث الداخلي (نسخة #$rev • $count عنصر) بنجاح!"
        }
        override val featuredEventRewardsTrackTitle = "مسار مكافآت الحدث"
        override val featuredEventStagesTitle = "مراحل الحدث الخاصة"
        override val featuredEventMissionsTitle = "مهام الحدث الحية"
        override val featuredEventClaimTierButton = "استلام المكافأة"
        override val featuredEventPlayStageButton = "العب الآن"
        override val featuredEventTierGoalLabel: (Int, Int) -> String = { cur, tgt -> "التقدم: $cur / $tgt" }
        override val inGameUpdateMajorEvent: (String) -> String = { name -> "واجهة حدث كبير جديدة: $name" }
        override val copyAiPromptButton = "نسخ قالب التحديث لأي AI"
        override val copyAiPromptNotice = "تم نسخ قالب التحديث! ألصقه لأي ذكاء اصطناعي واطلب منه الحدث أو المراحل، ثم استورد الملف الناتج."
        override val playerIdLabel = "معرّف اللاعب (ID)"
        override val copyPlayerIdButton = "نسخ ID"
        override val copiedPlayerIdNotice = "تم نسخ معرّف اللاعب بنجاح!"
        override val registrationNameLabel = "اسم اللاعب في المملكة"
        override val nameLockedHint = "الاسم مقفل بعد التسجيل — لتغييره يلزمك بطاقة تغيير الاسم (تُمنح في المرحلة ١٠)"
        override val nameChangeCardLabel = "بطاقة تغيير الاسم"
        override val nameChangeCardsCountLabel: (Int) -> String = { c -> "بطاقات تغيير الاسم: $c" }
        override val useNameChangeCardAction = "استخدام بطاقة لتغيير الاسم"
        override val level10NameCardRewardNotice = "مبروك! لإتمام المرحلة ١٠ حصلت على بطاقة تغيير الاسم!"
        override val renameSuccessNotice = "تم تغيير اسمك الملكي بنجاح!"
        override val nameChangeNotEnoughRa = "رصيد RA غير كافٍ لتغيير الاسم"
        override val nameChangeInvalid = "الاسم غير صالح (حرفان على الأقل)"
        override fun renameWithRaAction(cost: Int) = "تغيير الاسم بـ $cost RA"
        override val bannedTitle = "الحساب محظور مؤقتاً"
        override val bannedUntilLabel = "ينتهي الحظر في"
        override val banReasonLabel = "سبب الحظر"
        override val banRemainingLabel = "الوقت المتبقي لفك الحظر"
        override val banSignOutButton = "تسجيل الخروج"
        override val mailboxTitle = "البريد العام للمملكة"
        override val mailboxButton = "البريد العام"
        override val mailboxEmpty = "لا توجد رسائل أو إعلانات حالياً"
        override val mailboxClaimReward = "استلام الهدية"
        override val mailboxClaimed = "تم الاستلام"
        override val mailboxCopyCode = "نسخ الكود"
        override val redeemCodeTitle = "استرداد كود هدية"
        override val redeemCodeHint = "أدخل الكود الملكي (مثال: KING2026)"
        override val redeemCodeButton = "تفعيل الكود"
        override val redeemCodeSuccess: (String) -> String = { msg -> "تم استلام مكافأة الكود: $msg" }
        override val redeemCodeInvalid = "الكود غير صالح أو منتهي الصلاحية أو مستخدم مسبقاً"
        override val supportReportTitle = "الدعم الفني وبلاغات الهكر"
        override val supportReportButton = "الدعم والبلاغات"
        override val reportCategoryLabel = "نوع البلاغ"
        override val reportCatSupport = "دعم فني"
        override val reportCatHacker = "إبلاغ عن هكر / غش"
        override val reportCatBug = "خطأ في اللعبة"
        override val reportTargetIdHint = "ID اللاعب المخالف (اختياري)"
        override val reportSubjectHint = "عنوان المشكلة أو البلاغ"
        override val reportMessageHint = "اكتب التفاصيل كاملة هنا..."
        override val submitReportButton = "إرسال للإدارة"
        override val reportSubmittedNotice = "تم إرسال بلاغك بنجاح إلى لوحة المطور!"
        override val myReportsTitle = "بلاغاتي السابقة"
        override val devServerOnline = "الخادم متصل"
        override val devWelcomeTitle = "مرحباً بك، المطوّر"
        override val devWelcomeSubtitle = "تحكم كامل في لعبتك وبيانات اللاعبين"
        override val devPublishGithubButton = "نشر مباشرة إلى GitHub"
        override val devGithubPatLabel = "توكن GitHub (يُحفظ محلياً بجهازك فقط)"
        override val devGiftAllPlayersButton = "إرسال هدية جماعية للجميع"
        override val devBanPlayerTitle = "إدارة الحظر (باند)"
        override val devUnbanPlayerButton = "فك الحظر"
        override val devReportsInboxTitle = "صندوق الدعم وبلاغات الهكر"
        override val devReplyHint = "اكتب رد الإدارة..."
        override val devResolveReportButton = "اعتماد والرد"
        override val devPublishMailButton = "نشر في البريد العام"
        override val devCreateCodeButton = "إنشاء كود هدية"
        override val devTabGiftCodes = "أكواد الهدايا"
        override val devTabPublicMail = "البريد العام"
        override val devTabStagesGithub = "المراحل و GitHub"
        override val devTabAnalyticsBackup = "الإحصائيات والنسخ"
        override val raCurrencyLabel = "عملات RA"
        override val rsCurrencyLabel = "جواهر RS"
        override val relicShardsLabel = "شظايا الآثار"
        override val transactionLedgerTitle = "سجل المعاملات المالية"
        override val transactionLedgerEmpty = "لا توجد معاملات مسجّلة بعد."
        override val relicsPassTitle = "تذكرة الآثار — إنقاذ الملك"
        override val relicsPassSubtitle = "الموسم الأول: SAVE THE KING • ٥٠ مستوى"
        override val relicsPassFreeTrack = "المسار المجاني"
        override val relicsPassPremiumTrack = "المسار الملكي RS"
        override val relicsPassUnlockPremium: (Int) -> String = { price -> "ترقية التذكرة الملكية ($price RS)" }
        override val relicsPassPremiumActive = "التذكرة الملكية مفعّلة!"
        override val relicsPassGiftTitle = "أهدِ التذكرة الملكية للاعب آخر"
        override val relicsPassGiftHint = "رمز اللاعب (٧ أرقام)"
        override val relicsPassGiftSent = "تم إهداء التذكرة الملكية بنجاح!"
        override val relicsPassGiftNotEnoughRs = "رصيد RS غير كافٍ"
        override val relicsPassGiftTargetNotFound = "لا يوجد لاعب بهذا الرمز"
        override val relicsPassGiftAlreadyOwned = "اللاعب يملك التذكرة الملكية بالفعل"
        override val relicsPassGiftSelf = "لا يمكنك إهداء التذكرة لنفسك"
        override val relicsPassGiftAction: (Int) -> String = { price -> "إهداء ($price RS)" }
        override val relicsAlbumTitle = "ألبوم الآثار — إنقاذ الملك"
        override val relicsAlbumSubtitle = "١٢ مجموعة • ٧٢ بطاقة قابلة للجمع والتبديل"
        override val albumDownloadGateTitle = "موارد الألبوم غير محمّلة"
        override val albumDownloadGateDesc = "صور الألبوم لا تأتي مع التطبيق. افتح الإعدادات واضغط «تنزيل الموارد» مرة واحدة، ثم يعمل الألبوم."
        override val albumDownloadRetry = "فتح الإعدادات"
        override val resourcesTitle = "الموارد السحابية"
        override val resourcesDesc = "صور بطاقات الألبوم وخلفيات المراحل لا تأتي مع التطبيق ولا تُنزَّل تلقائياً. نزّلها من هنا مرة واحدة (حوالي ١٠٠ ميغابايت، يُفضّل واي فاي)."
        override val resourcesDownload = "تنزيل الموارد"
        override val resourcesDownloading = "جارٍ التنزيل…"
        override val resourcesDone = "كل الموارد محمّلة"
        override val resourcesFailed = "تعذّر إكمال التنزيل. تحقق من الاتصال وأعد المحاولة."
        override val resourcesStatusFormat = "صور الألبوم: %1\$s • الخلفيات: %2\$s / %3\$s"
        override val albumSetsTab = "المجموعات (١٢)"
        override val albumPacksTab = "الحزم (٤)"
        override val albumTradeTab = "التبادل بالتحالف"
        override val albumCraftButton: (Int) -> String = { shards -> "صناعة البطاقة ($shards شظية)" }
        override val albumDuplicatesCount: (Int) -> String = { c -> "المكررات: ×$c" }
        override val albumDailyTradeCap: (Int, Int) -> String = { used, max -> "مقايضات اليوم: $used / $max" }
        override val albumGrandRewardTitle = "الجائزة الكبرى لإكمال الألبوم (٧٢/٧٢)"
        override val clanSearchHint = "ابحث عن تحالف بالاسم أو الوصف..."
        override val clanMembersTitle = "أعضاء التحالف"
        override val searchBySevenDigitIdHint = "ابحث عن صديق برقم ID (٧ أرقام)"
        override val searchPlayerButton = "بحث"
        override val playerNotFoundNotice = "لم يتم العثور على لاعب بهذا المعرّف."
        override val friendChallengesTitle = "تحديات الأصدقاء ومشاركة المراحل"
        override val challengeDuelLabel = "مبارزة النقاط"
        override val challengeCoopLabel = "مشاركة لتخطي المرحلة"
        override val challengeInviteButton = "إرسال تحدي"
        override val challengePlayButton = "ابدأ المرحلة"
        override val securitySelfTestTitle = "اختبار أمان Firebase"
        override val securitySelfTestRunButton = "تشغيل فحص الأمان الشامل"
        override val securitySelfTestBlockedNotice = "اختبار الأمان متاح فقط في بيئة الاختبار"
        override val devSeedSeason01Button = "تهيئة أصول ومكافآت الموسم 01 (Save the King)"
        override val devPublishBatchButton = "نشر دفعة ١٠ مراحل"
        override val devRollbackBatchButton = "تراجع عن الدفعة"
        override val devCloudAuditTitle = "سجل تدقيق الخادم (Cloud Audit)"
        override val devEconomyDeltaTitle = "تعديل رصيد RA / RS / الشظايا"
    }

    val English: GameStrings = object : GameStrings {
        override val gameTitle = "Relics of the Kingdom"
        override val gameSubtitle = "Ultimate Royal Edition"
        override val play = "Play"
        override val settings = "Settings"
        override val levelMapTitle = "Kingdom Map"
        override val nightmareModeTitle = "King's Rescue"
        override val nightmareModeSubtitle = "Rescue the King before danger strikes"
        override val nightmareDangerLabel = "Arena Danger"
        override val nightmareTimerLabel = "Time"
        override val skipNightmare = "Skip Stage"
        override val kingSavedTitle = "The King Is Saved!"
        override val kingDoomedTitle = "Rescue Failed!"
        override val levelPrefix: (Int) -> String = { n -> "Level $n" }
        override val chapterNames = listOf(
            "Ch. 1: Courtyard Bastions", "Ch. 2: Arcane Spires", "Ch. 3: Sunspire Throne",
            "Ch. 4: Crystal Dawn Vale", "Ch. 5: Storm Halls", "Ch. 6: Flame Sanctum",
            "Ch. 7: Glacial Abyss", "Ch. 8: Starlight Keep", "Ch. 9: Ruby Treasury",
            "Ch. 10: Celestial Citadel"
        )
        override val moves = "Moves"
        override val goals = "Goals"
        override val score = "Score"
        override val bestScoreLabel = "Best Score"
        override val targetScore = "Goal Score"
        override val pause = "Paused"
        override val resume = "Resume"
        override val restart = "Restart"
        override val replay = "Replay"
        override val mainMenu = "Main Menu"
        override val nextLevel = "Next Level"
        override val retry = "Retry"
        override val close = "Close"
        override val confirm = "Confirm"
        override val cancel = "Cancel"
        override val claim = "Claim"
        override val claimed = "Claimed"
        override val buy = "Buy"
        override val equip = "Equip"
        override val unequip = "Unequip"
        override val equipped = "Equipped"
        override val restore = "Upgrade"
        override val maxLevelLabel = "Max Lv"
        override val locked = "Locked"
        override val levelComplete = "Level Complete!"
        override val levelFailed = "Challenge Failed!"
        override val outOfMovesMessage = "You ran out of moves before completing all royal objectives."
        override val dangerOverwhelmedMessage = "The hazard reached the King before the rescue finished!"
        override val timerExpiredMessage = "Time expired before you could rescue the King!"
        override val rewardsEarned = "Rewards Earned"
        override val coinsLabel = "Coins"
        override val ownedLabel: (Int) -> String = { c -> "Owned: $c" }
        override val lockedLevelNote: (Int) -> String = { prev -> "Complete Level $prev to unlock this stage" }
        override val confirmExitTitle = "Leave Level?"
        override val confirmExitBody = "Current progress in this level will be lost."
        override val confirmRestartBody = "Restart this level from the beginning?"
        override val reshufflingNotice = "No moves available — reshuffling board!"
        override val targetingPrompt: (String) -> String = { name -> "Tap a tile to unleash: $name" }
        override val cancelTargeting = "Cancel"
        override val comboCallout: (Int) -> String = { count -> "Royal Combo x$count!" }
        override val comboTierCallout: (Int) -> String? = { wave ->
            when {
                wave == 2 -> "Good! Combo x2"
                wave == 3 -> "Great! Combo x3"
                wave == 4 -> "Amazing! Combo x4"
                wave == 5 -> "Royal! Combo x5!"
                wave >= 6 -> "Unbelievable! x$wave!"
                else -> null
            }
        }
        override val feverCallout = "ROYAL FEVER! x2 Score"
        override val comboMeterLabel = "Combo Fever"
        override val specialCreatedCallout: (String) -> String = { name -> "$name Forged!" }
        override val shopTitle = "Royal Shop"
        override val dailyTitle = "Daily Rewards"
        override val questsTitle = "Quests & Achievements"
        override val questsTab = "Quests"
        override val achievementsTab = "Achievements"
        override val relicHallTitle = "Royal Relic Hall"
        override val relicLoadoutHint = "Equip up to 2 Relics for permanent level buffs"
        override val dayPrefix: (Int) -> String = { d -> "Day $d" }
        override val dailyReadyBadge = "Reward Ready!"
        override val dailyAlreadyClaimed = "Today's gift claimed — come back tomorrow!"
        override val bundleName = "Royal Arsenal Chest"
        override val bundleDesc = "+1 of every Power-Up"
        override val megaBundleName = "Emperor Diamond Mega Pack"
        override val megaBundleDesc = "+3 of every Power-Up booster"
        override val milestoneVaultTitle = "Royal Milestone Vaults"
        override val milestoneVaultSubtitle = "Unlock high-value treasure chests all the way to Level 200"
        override val milestoneChestLabel: (Int) -> String = { lv -> "Level $lv Vault" }
        override val milestoneUnlockNote: (Int) -> String = { lv -> "Complete Level $lv to unlock" }
        override val magicSurgeBadge: (Int) -> String = { count -> "Magic Surge +$count" }
        override val treasureRushBadge = "Treasure Rush"
        override val bossStageBadge = "Chapter Boss"
        override val obstacleIce = "Ice"
        override val obstacleCrate = "Crates"
        override val obstacleLock = "Locks"
        override val obstacleStone = "Stones"
        override val obstacleSeal = "Seals"
        override val obstacleMonster = "Monsters"
        override val obstacleFire = "Fire"
        override val obstacleWater = "Water"
        override val obstacleChest = "Chests"
        override val shapeName: (BoardShapeKind) -> String = { shape ->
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
                BoardShapeKind.TWIN_CHAMBERS -> "Twin Chambers"
                BoardShapeKind.ROYAL_CROWN -> "Royal Crown Grid"
                BoardShapeKind.OCTAGON_BASTION -> "Octagon Bastion"
                BoardShapeKind.IRREGULAR -> "Royal Custom Grid"
            }
        }
        override val gravityName: (GravityDirection) -> String = { g ->
            when (g) {
                GravityDirection.DOWN -> "Downward Gravity"
                GravityDirection.UP -> "Upward Gravity"
                GravityDirection.LEFT -> "Leftward Gravity"
                GravityDirection.RIGHT -> "Rightward Gravity"
            }
        }
        override val settingsTitle = "Settings"
        override val masterVolume = "Master Volume"
        override val musicVolume = "Music Volume"
        override val sfxVolume = "SFX Volume"
        override val musicToggle = "Music"
        override val sfxToggle = "Sound Effects"
        override val vibrationToggle = "Vibration"
        override val languageLabel = "Language"
        override val arabicOption = "العربية"
        override val englishOption = "English"
        override val graphicsQualityLabel = "Graphics Quality"
        override val qualityLow = "Low"
        override val qualityMedium = "Medium"
        override val qualityHigh = "High"
        override val resetSettings = "Reset Settings"
        override val backButton = "Back"
        override val powerHammer = "Royal Hammer"
        override val powerBomb = "Crowned Bomb"
        override val powerLightning = "Lightning Rocket"
        override val powerSeal = "Rainbow Orb"
        override val powerPropeller = "Flying Orb"
        override val relicNames = mapOf(
            "relic_crown_regent" to "First Regent's Crown",
            "relic_frost_chalice" to "Chalice of Permafrost",
            "relic_golden_compass" to "Treasury Compass",
            "relic_storm_blade" to "Tempest Greatsword",
            "relic_emerald_scepter" to "Emerald Scepter",
            "relic_iron_bastion" to "Iron Bastion Shield",
            "relic_astral_orb" to "Astral Star Orb",
            "relic_sun_diadem" to "Sunspire Diadem",
            "relic_ruby_gauntlet" to "Ruby King Gauntlet",
            "relic_sapphire_aegis" to "Sapphire Aegis",
            "relic_galaxy_crown" to "Galaxy Crown",
            "relic_emperor_seal" to "Emperor's Grand Seal"
        )
        override val relicBuffText: (RelicBuffType, Int) -> String = { type, v ->
            when (type) {
                RelicBuffType.EXTRA_MOVES -> "+$v extra moves per level"
                RelicBuffType.SCORE_BOOST_PERCENT -> "+$v% bonus match score"
                RelicBuffType.COIN_BOOST_PERCENT -> "+$v% bonus victory coins"
                RelicBuffType.STARTING_SPECIAL -> "Start with $v special piece${if (v > 1) "s" else ""} on board"
            }
        }
        override val questTitles = mapOf(
            "q_match_80" to "Match 80 royal pieces",
            "q_special_10" to "Forge 10 special pieces",
            "q_obs_20" to "Break 20 board obstacles",
            "q_win_3" to "Complete 3 levels",
            "q_match_250" to "Match 250 royal pieces",
            "q_obs_60" to "Clear 60 obstacles in campaign",
            "q_win_15" to "Win 15 campaign levels",
            "q_special_40" to "Forge 40 special gems",
            "q_match_800" to "Match 800 royal gems"
        )
        override val achievementTitles = mapOf(
            "ach_stars_15" to "Star Collector (15 Stars)",
            "ach_stars_45" to "Star Guardian (45 Stars)",
            "ach_stars_150" to "Star Constellation (150 Stars)",
            "ach_stars_300" to "Galaxy Sovereign (300 Stars)",
            "ach_stars_500" to "Celestial Legend (500 Stars)",
            "ach_lvl_10" to "Courtyard Conqueror",
            "ach_lvl_20" to "Arcane Spire Master",
            "ach_lvl_30" to "Champion of the Throne",
            "ach_lvl_50" to "Citadel Boss 50 Victor",
            "ach_lvl_100" to "Centennial Kingdom Hero",
            "ach_lvl_150" to "Ruby Treasury Warden",
            "ach_lvl_200" to "Emperor of Level 200",
            "ach_nightmare_4" to "King's Savior (4 Rescues)",
            "ach_nightmare_12" to "Master of Every Rescue"
        )
        override val nightmareTitle: (NightmareScenario) -> String = { s ->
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
        }
        override val nightmareDesc: (NightmareScenario) -> String = { s ->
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
        }
        override val levelName: (Int) -> String = ::getEnglishLevelName
        override val guestModeBadge = "Guest Mode"
        override val signedInBadge = "Signed In"
        override val guestTrialBanner: (Int) -> String = { maxLv -> "Guest trial active up to Level $maxLv — Sign in for Cloud & Online" }
        override val accountTitle = "Your Royal Account"
        override val accountBody = "Guest trial complete or Online Kingdom selected! Sign in with your email to save progress and join players online."
        override val signInButton = "Sign In"
        override val createAccountButton = "Create Account"
        override val switchToCreateAccount = "No account? Create one"
        override val switchToSignIn = "Already have an account? Sign in"
        override val forgotPassword = "Forgot password?"
        override val emailLabel = "Email"
        override val passwordLabel = "Password (min. 6 characters)"
        override val passwordResetSent = "We sent a password reset link to your email."
        override val authErrInvalidEmail = "That email address is not valid."
        override val authErrWeakPassword = "Password too weak: use at least 6 characters."
        override val authErrWrongCredentials = "Wrong email or password (if previously created with Google, tap Forgot password to set a password)."
        override val authErrEmailInUse = "This email is already registered; switch to Sign In or tap Forgot password to set one."
        override val authErrOperationNotAllowed = "Email/Password sign-in is disabled in Firebase Console (Authentication → Sign-in method)."
        override val authErrTooManyRequests = "Too many attempts; please wait a moment and try again."
        override val authErrNetwork = "No internet connection."
        override val authErrNotConfigured = "Cloud sign-in is disabled in this build (missing google-services.json)."
        override val authErrGeneric = "Sign-in failed. Please try again."
        override val devUnverifiedTitle = "Developer Email Verification Required"
        override val devUnverifiedBody: (String) -> String = { email ->
            "Your account ($email) is an authorized developer email, but Firebase requires opening the verification link in your inbox before unlocking Cloud Admin."
        }
        override val resendVerificationButton = "Send Verification Link"
        override val refreshVerificationButton = "Refresh Verification"
        override val verificationSentNotice = "Verification link sent! Open it from your inbox/spam folder, then tap Refresh."
        override val verificationStillPendingNotice = "Email is still unverified — open the link in your inbox first, then tap Refresh."
        override val verificationSuccessNotice = "Developer email verified! Cloud Admin access is now unlocked."
        override val continueAsGuest = "Continue as Guest"
        override val signOut = "Sign Out"
        override val displayNameLabel = "Royal Name"
        override val saveIdentity = "Save Profile"
        override val avatarsTitle = "Royal Profile Avatars"
        override val avatarUnlocked = "Unlocked"
        override val avatarNames = mapOf(
            "avatar_prince" to "Royal King",
            "avatar_queen" to "Emerald Queen",
            "avatar_knight" to "Bastion Paladin",
            "avatar_sorceress" to "Court Archmage",
            "avatar_wizard" to "Wise Archwizard",
            "avatar_dragon" to "Dragon Warden",
            "avatar_guardian" to "Armored Sentinel",
            "avatar_adventurer" to "Brave Adventurer",
            "avatar_wolf" to "Frost Wolf",
            "avatar_shadow" to "Shadow Hero"
        )
        override val avatarUnlockHints = mapOf(
            "avatar_prince" to "Unlocked from start",
            "avatar_queen" to "Unlocks after 1 King's Rescue",
            "avatar_knight" to "Unlocks after Level 5",
            "avatar_sorceress" to "Unlocks after Level 12",
            "avatar_wizard" to "Unlocks after Level 18",
            "avatar_dragon" to "Unlocks after 3 King's Rescues",
            "avatar_guardian" to "Unlocks at 25 Stars",
            "avatar_adventurer" to "Unlocks at 45 Stars",
            "avatar_wolf" to "Unlocks after 5 King's Rescues",
            "avatar_shadow" to "Unlocks at Level 30"
        )
        override val accountSuspendedNotice = "This account is currently suspended by the Developer Console."
        override val onlineHubTitle = "Kingdom Online"
        override val leaderboardTab = "Leaderboard"
        override val clansTab = "Alliances"
        override val friendsTab = "Friends"
        override val eventsTab = "Events"
        override val youTag = "YOU"
        override val vipTag = "VIP"
        override val devTag = "DEV"
        override val createClanTitle = "Found a Royal Alliance"
        override val clanNameHint = "Alliance Name"
        override val clanDescHint = "Alliance Motto"
        override val createClanButton = "Create Alliance"
        override val joinClanButton = "Join"
        override val leaveClanButton = "Leave"
        override val openChatButton = "Chat"
        override val myClanHeader = "My Alliance"
        override val discoverClansHeader = "Discover Royal Alliances"
        override val membersLabel: (Int) -> String = { c -> "$c Members" }
        override val pendingRequestsHeader = "Incoming Friend Requests"
        override val myFriendsHeader = "My Friends"
        override val discoverPlayersHeader = "Suggested Players"
        override val addFriendButton = "Add Friend"
        override val friendPendingTag = "Pending"
        override val acceptButton = "Accept"
        override val declineButton = "Decline"
        override val chatHint = "Write a royal message..."
        override val sendButton = "Send"
        override val noMessagesYet = "No messages yet — start the conversation!"
        override val noEventsYet = "No live events right now — check back soon!"
        override val eventDailyLabel = "Daily Event"
        override val eventWeeklyLabel = "Weekly Event"
        override val eventSeasonalLabel = "Seasonal Event"
        override val eventProgressLabel: (Int, Int) -> String = { cur, tgt -> "Progress: $cur / $tgt" }
        override val devConsoleButton = "Developer Control Panel"
        override val devConsoleTitle = "Developer Control Panel"
        override val devTabConfig = "Game Control"
        override val devTabEvents = "Live Events"
        override val devTabAccounts = "Player Accounts"
        override val devGuestLimitLabel: (Int) -> String = { n -> "Guest Level Cap Before Sign-In: $n" }
        override val devCoinMultLabel: (Int) -> String = { m -> "Global Coin Multiplier: x$m" }
        override val devAnnouncementArHint = "Announcement (Arabic)"
        override val devAnnouncementEnHint = "Announcement (English)"
        override val devSeasonArHint = "Season Title (Arabic)"
        override val devSeasonEnHint = "Season Title (English)"
        override val devMaintenanceLabel = "Maintenance / Server Notice"
        override val devSaveConfigButton = "Save Cloud Settings"
        override val devSeedEventsButton = "Seed Daily, Weekly & Seasonal Events"
        override val devAddEventTitle = "Create Live Event"
        override val devEventTitleArHint = "Event Title (Arabic)"
        override val devEventTitleEnHint = "Event Title (English)"
        override val devEventDescArHint = "Description (Arabic)"
        override val devEventDescEnHint = "Description (English)"
        override val devPublishEventButton = "Publish Event Live"
        override val devGiftPlayerButton = "+500 Coins & Boost"
        override val devUnlockMaxButton = "Unlock Lv 200"
        override val devSavedSuccess = "Saved to Cloud!"
        override val loadingLabel = "Loading..."
        override val liveEventsButton = "Live Events"
        override val liveEventsTitle = "Kingdom Live Events"
        override val liveEventsSubtitle = "Events & stages sync automatically from GitHub whenever online"
        override val serverSyncLabel = "GitHub Live Server"
        override val serverSourceGithub = "Synced with GitHub Live"
        override val serverSourceLocal = "Local Live Bundle"
        override val serverSourceCache = "Cached for Offline Play"
        override val serverSyncing = "Checking live updates..."
        override val serverOffline = "Offline (using cached stages)"
        override val syncNowButton = "Sync Now"
        override val updateAvailableTitle = "Live Server & Updates"
        override val newContentArrivedBanner: (Int, Int) -> String = { rev, count -> "Live Server updated (Rev #$rev) • $count live stage(s) synced!" }
        override val currentVersionLabel = "Installed Version"
        override val latestVersionLabel = "Latest Server Version"
        override val downloadUpdateButton = "Get New Version"
        override val otaUpToDateNote = "Synced automatically with live GitHub stages & events"
        override val otaStagesLoadedLabel: (Int) -> String = { c -> "Live Stages: $c" }
        override val otaEventsLoadedLabel: (Int) -> String = { c -> "Live Events: $c" }
        override val devTabGithubOta = "GitHub Server"
        override val devOtaUrlLabel = "GitHub Raw JSON Feed URL"
        override val devSaveAndSyncOta = "Save Feed & Sync Server"
        override val devAddStageTitle = "Append New Stage to Live Manifest"
        override val devAddOtaEventTitle = "Append Live Event to Manifest"
        override val devDownloadJsonButton = "Save live-content.json"
        override val devCopyJsonButton = "Copy JSON for GitHub"
        override val devCopiedJsonNotice = "Copied live-content.json! Commit it to public/live-content.json on GitHub and players will get it automatically."
        override val devOtaGuideText = "Push live-content.json to public/live-content.json in your GitHub repository (or point to any raw JSON URL). Players automatically pull new stages, events & updates whenever online."
        override val reduceMotionLabel = "Reduce Frame Motion & Particles"
        override val reduceMotionHint = "Saves battery and reduces animated frame glow"
        override val playerProfileTitle = "Royal Player Profile"
        override val profileOverviewTab = "Stats"
        override val profileAvatarsTab = "Avatars (10)"
        override val profileFramesTab = "Frames (10)"
        override val profileAchievementsTab = "Badges"
        override val profileFriendsTab = "Friends"
        override val xpProgressLabel: (Int, Int, Int) -> String = { lv, cur, next -> "Level $lv • $cur / $next XP" }
        override val changeAvatarButton = "Change Avatar"
        override val changeFrameButton = "Change Frame"
        override val previewFrameButton = "Preview"
        override val clearFrameButton = "No Frame"
        override val profilePublicPrivacyLabel = "Show Profile in Public Ranks & Search"
        override val profilePublicPrivacyHint = "When disabled, hides your card from public leaderboards"
        override val shareProfileSummaryButton = "Share Summary"
        override val frameStatusLocked = "Locked"
        override val frameStatusCollecting = "Collecting"
        override val frameStatusReady = "Ready to Unlock!"
        override val frameStatusOwned = "Owned"
        override val shardsProgressLabel: (Int, Int) -> String = { cur, req -> "Shards: $cur / $req" }
        override val unlockFrameButton = "Unlock Frame"
        override val nonBuyableFrameBadge = "Earned Reward • Non-buyable"
        override val shardSourcesTitle = "Frame Shard & Card Sources"
        override val blockUserButton = "Block"
        override val unblockUserButton = "Unblock"
        override val blockedUsersLabel = "Blocked Players"
        override val inspectProfileTitle = "Player Profile"
        override val leaderboardGlobalTab = "Global"
        override val leaderboardWeeklyTab = "Weekly"
        override val leaderboardMonthlyTab = "Monthly"
        override val leaderboardSeasonalTab = "Season Rules"
        override val offlineNoticeHonest = "Offline / Guest mode: Friends, leaderboards, alliances & cloud sync require email sign-in and Firebase connectivity."
        override val localScopeBadge = "Local Device"
        override val cloudScopeBadge = "Cloud Server"
        override val devConsoleOpenStudioButton = "Developer Console & Level Studio (Local + Cloud)"
        override val editorPlaytestBanner = "Editor Playtest — campaign progress unaffected"
        override val editorReturnButton = "Return to Editor"
        override val serverSourceLocalFile = "Internal Update File"
        override val inGameUpdateTitle = "New Kingdom Content Update!"
        override val inGameUpdateSubtitle = "Downloads only newly added content — no full game reinstall"
        override val inGameUpdateInstallButton = "Download & Install Update"
        override val inGameUpdateLaterButton = "Later"
        override val inGameUpdateInstalling = "Downloading & applying additions..."
        override val inGameUpdateConfigChanged = "Updated season & reward config"
        override val inGameUpdateSizeLabel: (String) -> String = { sz -> "Patch size: $sz only" }
        override val inGameUpdateAddedLevels: (Int) -> String = { c -> "+$c new / updated levels" }
        override val inGameUpdateAddedEvents: (Int) -> String = { c -> "+$c new live events" }
        override val inGameUpdateAddedExtras: (Int) -> String = { c -> "+$c chapters & vaults" }
        override val inGameUpdateSuccessBanner: (Int, Int, Int) -> String = { rev, lvls, evts ->
            "Update Rev #$rev installed! (+$lvls levels, +$evts events)"
        }
        override val internalUpdateTitle = "Import Internal Update File (JSON / ZIP)"
        override val internalUpdateDesc = "Pick an update file from device storage (live-content.json, delta patch, or ZIP pack) to apply instantly inside the game."
        override val internalUpdatePickButton = "Pick Internal Update File"
        override val internalUpdateMergeTitle = "Merge additions only (Incremental Patch)"
        override val internalUpdateMergeHint = "Keeps existing OTA levels/events and applies only new or updated entries"
        override val internalUpdateApplyButton = "Apply Internal Update Now"
        override val internalUpdateExportButton = "Export Merged Update JSON"
        override val internalUpdateStagedSuccess: (String, Int) -> String = { name, count ->
            "Validated '$name' ($count added/updated items ready to install)."
        }
        override val internalUpdateAppliedNotice: (Int, Int) -> String = { rev, count ->
            "Internal update Rev #$rev applied ($count changes)!"
        }
        override val featuredEventRewardsTrackTitle = "Event Reward Track"
        override val featuredEventStagesTitle = "Featured Event Stages"
        override val featuredEventMissionsTitle = "Live Event Missions"
        override val featuredEventClaimTierButton = "Claim Reward"
        override val featuredEventPlayStageButton = "Play Stage"
        override val featuredEventTierGoalLabel: (Int, Int) -> String = { cur, tgt -> "Progress: $cur / $tgt" }
        override val inGameUpdateMajorEvent: (String) -> String = { name -> "New Major Event UI: $name" }
        override val copyAiPromptButton = "Copy AI Update Schema"
        override val copyAiPromptNotice = "AI schema & prompt copied! Paste it to any AI to generate an update JSON, then import it here."
        override val playerIdLabel = "Player ID"
        override val copyPlayerIdButton = "Copy ID"
        override val copiedPlayerIdNotice = "Player ID copied!"
        override val registrationNameLabel = "In-Game Player Name"
        override val nameLockedHint = "Name is locked after registration — requires a Name Change Card (earned at Level 10)"
        override val nameChangeCardLabel = "Name Change Card"
        override val nameChangeCardsCountLabel: (Int) -> String = { c -> "Name Change Cards: $c" }
        override val useNameChangeCardAction = "Use Card to Rename"
        override val level10NameCardRewardNotice = "Congrats! Clearing Level 10 unlocked a Name Change Card!"
        override val renameSuccessNotice = "Royal display name updated!"
        override val nameChangeNotEnoughRa = "Not enough RA to change your name"
        override val nameChangeInvalid = "Invalid name (at least 2 characters)"
        override fun renameWithRaAction(cost: Int) = "Change name for $cost RA"
        override val bannedTitle = "Account Temporarily Banned"
        override val bannedUntilLabel = "Ban Expires"
        override val banReasonLabel = "Reason"
        override val banRemainingLabel = "Time Remaining"
        override val banSignOutButton = "Sign Out"
        override val mailboxTitle = "Royal Public Mail"
        override val mailboxButton = "Public Mail"
        override val mailboxEmpty = "No royal announcements or mail yet"
        override val mailboxClaimReward = "Claim Gift"
        override val mailboxClaimed = "Claimed"
        override val mailboxCopyCode = "Copy Code"
        override val redeemCodeTitle = "Redeem Gift Code"
        override val redeemCodeHint = "Enter Gift Code (e.g. KING2026)"
        override val redeemCodeButton = "Redeem Now"
        override val redeemCodeSuccess: (String) -> String = { msg -> "Code redeemed: $msg" }
        override val redeemCodeInvalid = "Code is invalid, expired, max uses reached, or already claimed"
        override val supportReportTitle = "Support & Hacker Reports"
        override val supportReportButton = "Support & Reports"
        override val reportCategoryLabel = "Report Type"
        override val reportCatSupport = "Support"
        override val reportCatHacker = "Report Hacker / Cheater"
        override val reportCatBug = "Game Bug"
        override val reportTargetIdHint = "Suspected Player ID (optional)"
        override val reportSubjectHint = "Subject"
        override val reportMessageHint = "Describe the issue or evidence clearly..."
        override val submitReportButton = "Submit to Admin"
        override val reportSubmittedNotice = "Report sent to the Developer Inbox!"
        override val myReportsTitle = "My Previous Reports"
        override val devServerOnline = "Server Online"
        override val devWelcomeTitle = "Welcome, Developer"
        override val devWelcomeSubtitle = "Full live control over your kingdom"
        override val devPublishGithubButton = "Publish Directly to GitHub"
        override val devGithubPatLabel = "GitHub PAT (saved privately on device)"
        override val devGiftAllPlayersButton = "Broadcast Gift to All Players"
        override val devBanPlayerTitle = "Timed Account Ban"
        override val devUnbanPlayerButton = "Lift Ban"
        override val devReportsInboxTitle = "Support & Hacker Reports"
        override val devReplyHint = "Admin reply message..."
        override val devResolveReportButton = "Resolve & Reply"
        override val devPublishMailButton = "Publish to Public Mail"
        override val devCreateCodeButton = "Create Gift Code"
        override val devTabGiftCodes = "Gift Codes"
        override val devTabPublicMail = "Public Mail"
        override val devTabStagesGithub = "Stages & GitHub"
        override val devTabAnalyticsBackup = "Stats & Backup"
        override val raCurrencyLabel = "RA Coins"
        override val rsCurrencyLabel = "RS Gems"
        override val relicShardsLabel = "Relic Shards"
        override val transactionLedgerTitle = "Transaction Ledger"
        override val transactionLedgerEmpty = "No ledger transactions recorded yet."
        override val relicsPassTitle = "Relics Pass — Save the King"
        override val relicsPassSubtitle = "Season 01: SAVE THE KING • 50 Tiers"
        override val relicsPassFreeTrack = "Free Track"
        override val relicsPassPremiumTrack = "Royal Pass (RS)"
        override val relicsPassUnlockPremium: (Int) -> String = { price -> "Unlock Royal Pass ($price RS)" }
        override val relicsPassPremiumActive = "Royal Pass Active!"
        override val relicsPassGiftTitle = "Gift the Royal Pass to another player"
        override val relicsPassGiftHint = "Player code (7 digits)"
        override val relicsPassGiftSent = "Royal Pass gifted!"
        override val relicsPassGiftNotEnoughRs = "Not enough RS"
        override val relicsPassGiftTargetNotFound = "No player with this code"
        override val relicsPassGiftAlreadyOwned = "That player already owns the Royal Pass"
        override val relicsPassGiftSelf = "You can't gift the pass to yourself"
        override val relicsPassGiftAction: (Int) -> String = { price -> "Gift ($price RS)" }
        override val relicsAlbumTitle = "Relics Album — Save the King"
        override val relicsAlbumSubtitle = "12 Sets • 72 Collectible Cards"
        override val albumDownloadGateTitle = "Album resources not downloaded"
        override val albumDownloadGateDesc = "Album artwork is not bundled with the app. Open Settings and tap \"Download resources\" once, then the Album will work."
        override val albumDownloadRetry = "Open Settings"
        override val resourcesTitle = "Cloud resources"
        override val resourcesDesc = "Album card art and level backgrounds are not bundled and never download automatically. Download them here once (about 100 MB, Wi-Fi recommended)."
        override val resourcesDownload = "Download resources"
        override val resourcesDownloading = "Downloading…"
        override val resourcesDone = "All resources downloaded"
        override val resourcesFailed = "Download did not finish. Check your connection and try again."
        override val resourcesStatusFormat = "Album art: %1\$s • Backgrounds: %2\$s / %3\$s"
        override val albumSetsTab = "Sets (12)"
        override val albumPacksTab = "Packs (4)"
        override val albumTradeTab = "Alliance Trading"
        override val albumCraftButton: (Int) -> String = { shards -> "Craft Card ($shards Shards)" }
        override val albumDuplicatesCount: (Int) -> String = { c -> "Owned: ×$c" }
        override val albumDailyTradeCap: (Int, Int) -> String = { used, max -> "Daily Trades: $used / $max" }
        override val albumGrandRewardTitle = "Grand Album Completion Reward (72/72)"
        override val clanSearchHint = "Search alliances by name or motto..."
        override val clanMembersTitle = "Alliance Roster"
        override val searchBySevenDigitIdHint = "Search player by 7-digit ID"
        override val searchPlayerButton = "Find"
        override val playerNotFoundNotice = "No player found with that 7-digit ID."
        override val friendChallengesTitle = "Friend Challenges & Level Co-op"
        override val challengeDuelLabel = "Score Duel"
        override val challengeCoopLabel = "Co-op Level Assist"
        override val challengeInviteButton = "Send Challenge"
        override val challengePlayButton = "Play Challenge"
        override val securitySelfTestTitle = "Firebase Security Self-Test"
        override val securitySelfTestRunButton = "Run Full Security Probe"
        override val securitySelfTestBlockedNotice = "اختبار الأمان متاح فقط في بيئة الاختبار"
        override val devSeedSeason01Button = "Seed Season 01 (Save the King) Data"
        override val devPublishBatchButton = "Publish 10-Level Batch"
        override val devRollbackBatchButton = "Rollback Batch"
        override val devCloudAuditTitle = "Cloud Admin Audit Logs"
        override val devEconomyDeltaTitle = "Adjust RA / RS / Relic Shards"
    }

    fun stringsFor(language: GameLanguage): GameStrings =
        if (language == GameLanguage.AR) Arabic else English
}
