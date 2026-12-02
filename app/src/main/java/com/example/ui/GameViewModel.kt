package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEffect
import com.example.audio.SoundEngine
import com.example.data.AvatarCatalog
import com.example.data.GameDataStore
import com.example.data.LevelCatalog
import com.example.data.MetaCatalog
import com.example.data.MetaProgression
import com.example.engine.Match3Logic
import com.example.haptics.HapticController
import com.example.i18n.GameLanguage
import com.example.i18n.GameStrings
import com.example.i18n.stringsFor
import com.example.model.AccountStatus
import com.example.model.ActiveLevelState
import com.example.model.BoardPhase
import com.example.model.BoardPiece
import com.example.model.CloudUserProfile
import com.example.model.EventGoalKind
import com.example.model.GameConfig
import com.example.model.GameSettings
import com.example.model.GridCoord
import com.example.model.LevelDefinition
import com.example.model.LevelGoal
import com.example.model.LiveEvent
import com.example.model.NightmareScenario
import com.example.model.ObstacleGoalKind
import com.example.model.ObstacleType
import com.example.model.PieceType
import com.example.model.PlayerProfile
import com.example.model.PowerUpType
import com.example.model.ScreenRoute
import com.example.model.ShopOffer
import com.example.model.SpecialType
import com.example.model.VfxEvent
import com.example.model.VfxKind
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.concurrent.atomic.AtomicLong

data class GameUiState(
    val route: ScreenRoute = ScreenRoute.MAIN_MENU,
    val profile: PlayerProfile = PlayerProfile(),
    val settings: GameSettings = GameSettings(),
    val activeLevel: ActiveLevelState? = null,
    val showSettingsDialog: Boolean = false,
    val showPauseDialog: Boolean = false,
    val showExitConfirmDialog: Boolean = false,
    val showRestartConfirmDialog: Boolean = false,
    val showShopDialog: Boolean = false,
    val showDailyDialog: Boolean = false,
    val showQuestsDialog: Boolean = false,
    val showRelicHallDialog: Boolean = false,
    val showAuthPromptDialog: Boolean = false,
    val showAvatarPickerDialog: Boolean = false,
    val showDevConsoleDialog: Boolean = false,
    val authErrorMessage: String? = null,
    val isSignedIn: Boolean = false,
    val guestMaxLevel: Int = 2,
    val globalCoinMultiplier: Int = 1,
    val announcementText: String = "",
    val accountStatus: AccountStatus = AccountStatus.ACTIVE,
    val levelPreviewTarget: LevelDefinition? = null
) {
    val strings: GameStrings
        get() = stringsFor(settings.language)

    val isDailyRewardReady: Boolean
        get() = MetaProgression.isDailyRewardReady(profile, LocalDate.now().toEpochDay())

    val claimableTasksCount: Int
        get() = MetaCatalog.quests.count { MetaProgression.isQuestClaimable(profile, it) } +
            MetaCatalog.achievements.count { MetaProgression.isAchievementClaimable(profile, it) }
}

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val dataStore = GameDataStore(application.applicationContext)
    private val soundEngine = SoundEngine(application.applicationContext)
    private val haptics = HapticController(application.applicationContext)
    private val vfxIdGen = AtomicLong(1L)

    private val route = MutableStateFlow(ScreenRoute.MAIN_MENU)
    private val activeLevel = MutableStateFlow<ActiveLevelState?>(null)
    private val showSettings = MutableStateFlow(false)
    private val showPause = MutableStateFlow(false)
    private val showExitConfirm = MutableStateFlow(false)
    private val showRestartConfirm = MutableStateFlow(false)
    private val showShop = MutableStateFlow(false)
    private val showDaily = MutableStateFlow(false)
    private val showQuests = MutableStateFlow(false)
    private val showRelicHall = MutableStateFlow(false)
    private val showAuthPrompt = MutableStateFlow(false)
    private val showAvatarPicker = MutableStateFlow(false)
    private val showDevConsole = MutableStateFlow(false)
    private val authError = MutableStateFlow<String?>(null)
    private val isSignedInFlow = MutableStateFlow(false)
    private val remoteConfigFlow = MutableStateFlow(GameConfig())
    private val accountStatusFlow = MutableStateFlow(AccountStatus.ACTIVE)
    private val levelPreview = MutableStateFlow<LevelDefinition?>(null)

    private var hintTimerJob: Job? = null
    private var nightmareTimerJob: Job? = null
    private var movesTakenInLevel = 0

    private data class CoreOverlayFlags(
        val showSettings: Boolean,
        val showPause: Boolean,
        val showExitConfirm: Boolean,
        val showRestartConfirm: Boolean,
        val levelPreview: LevelDefinition?
    )

    private data class MetaOverlayFlags(
        val showShop: Boolean,
        val showDaily: Boolean,
        val showQuests: Boolean,
        val showRelicHall: Boolean
    )

    private data class OnlineOverlayFlags(
        val showAuthPrompt: Boolean,
        val showAvatarPicker: Boolean,
        val showDevConsole: Boolean,
        val authError: String?,
        val isSignedIn: Boolean,
        val remoteConfig: GameConfig,
        val accountStatus: AccountStatus
    )

    private val coreOverlaysFlow = combine(
        showSettings,
        showPause,
        showExitConfirm,
        showRestartConfirm,
        levelPreview
    ) { s, p, e, r, preview ->
        CoreOverlayFlags(s, p, e, r, preview)
    }

    private val metaOverlaysFlow = combine(
        showShop,
        showDaily,
        showQuests,
        showRelicHall
    ) { shop, daily, quests, hall ->
        MetaOverlayFlags(shop, daily, quests, hall)
    }

    private val onlineOverlaysFlow = combine(
        combine(showAuthPrompt, showAvatarPicker, showDevConsole, authError) { a, av, dev, err ->
            listOf(a, av, dev, err)
        },
        combine(isSignedInFlow, remoteConfigFlow, accountStatusFlow) { signed, cfg, st ->
            Triple(signed, cfg, st)
        }
    ) { flags, (signed, cfg, st) ->
        OnlineOverlayFlags(
            showAuthPrompt = flags[0] as Boolean,
            showAvatarPicker = flags[1] as Boolean,
            showDevConsole = flags[2] as Boolean,
            authError = flags[3] as String?,
            isSignedIn = signed,
            remoteConfig = cfg,
            accountStatus = st
        )
    }

    val uiState: StateFlow<GameUiState> = combine(
        combine(route, dataStore.profileFlow, dataStore.settingsFlow) { r, p, s -> Triple(r, p, s) },
        activeLevel,
        coreOverlaysFlow,
        metaOverlaysFlow,
        onlineOverlaysFlow
    ) { (currentRoute, profile, settings), levelState, core, meta, online ->
        soundEngine.updateAudioConfig(
            master = settings.masterVolume,
            music = settings.musicVolume,
            sfx = settings.sfxVolume,
            musicOn = settings.musicEnabled,
            sfxOn = settings.sfxEnabled
        )
        haptics.enabled = settings.vibrationEnabled

        val announcement = if (settings.language == GameLanguage.ARABIC) {
            online.remoteConfig.announcementAr
        } else {
            online.remoteConfig.announcementEn
        }

        GameUiState(
            route = currentRoute,
            profile = profile,
            settings = settings,
            activeLevel = levelState,
            showSettingsDialog = core.showSettings,
            showPauseDialog = core.showPause,
            showExitConfirmDialog = core.showExitConfirm,
            showRestartConfirmDialog = core.showRestartConfirm,
            showShopDialog = meta.showShop,
            showDailyDialog = meta.showDaily,
            showQuestsDialog = meta.showQuests,
            showRelicHallDialog = meta.showRelicHall,
            showAuthPromptDialog = online.showAuthPrompt,
            showAvatarPickerDialog = online.showAvatarPicker,
            showDevConsoleDialog = online.showDevConsole,
            authErrorMessage = online.authError,
            isSignedIn = online.isSignedIn,
            guestMaxLevel = online.remoteConfig.guestMaxLevel.toInt().coerceIn(1, LevelCatalog.levels.size),
            globalCoinMultiplier = online.remoteConfig.globalCoinMultiplier.toInt().coerceIn(1, 5),
            announcementText = announcement,
            accountStatus = online.accountStatus,
            levelPreviewTarget = core.levelPreview
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = GameUiState()
    )

    fun onLifecycleResume() = soundEngine.onResume()
    fun onLifecyclePause() = soundEngine.onPause()

    override fun onCleared() {
        hintTimerJob?.cancel()
        nightmareTimerJob?.cancel()
        soundEngine.release()
        super.onCleared()
    }

    fun playUiClick() {
        soundEngine.play(SoundEffect.UI_CLICK)
        haptics.tap()
    }

    fun openLevelMap() {
        soundEngine.play(SoundEffect.LEVEL_SELECT)
        haptics.tap()
        route.value = ScreenRoute.LEVEL_MAP
    }

    fun openNightmareHub() {
        soundEngine.play(SoundEffect.LEVEL_SELECT)
        haptics.tap()
        if (!isSignedInFlow.value && uiState.value.guestMaxLevel < 4) {
            showAuthPrompt.value = true
            return
        }
        route.value = ScreenRoute.NIGHTMARE_HUB
    }

    fun openOnlineHub() {
        soundEngine.play(SoundEffect.LEVEL_SELECT)
        haptics.tap()
        if (!isSignedInFlow.value) {
            showAuthPrompt.value = true
            return
        }
        route.value = ScreenRoute.ONLINE_HUB
    }

    fun updateAuthStatus(signedIn: Boolean) {
        isSignedInFlow.value = signedIn
        if (signedIn) {
            showAuthPrompt.value = false
            authError.value = null
        } else {
            accountStatusFlow.value = AccountStatus.ACTIVE
            showDevConsole.value = false
            if (route.value == ScreenRoute.ONLINE_HUB) {
                route.value = ScreenRoute.MAIN_MENU
            }
        }
    }

    fun applyRemoteGameConfig(config: GameConfig) {
        remoteConfigFlow.value = config
    }

    fun openAuthPrompt() { soundEngine.play(SoundEffect.PANEL_OPEN); authError.value = null; showAuthPrompt.value = true }
    fun dismissAuthPrompt() { soundEngine.play(SoundEffect.PANEL_CLOSE); authError.value = null; showAuthPrompt.value = false }
    fun setAuthError(msg: String?) { authError.value = msg }
    fun openAvatarPicker() { soundEngine.play(SoundEffect.PANEL_OPEN); haptics.tap(); showAvatarPicker.value = true }
    fun closeAvatarPicker() { soundEngine.play(SoundEffect.PANEL_CLOSE); showAvatarPicker.value = false }
    fun openDevConsole() { soundEngine.play(SoundEffect.PANEL_OPEN); haptics.tap(); showSettings.value = false; showDevConsole.value = true }
    fun closeDevConsole() { soundEngine.play(SoundEffect.PANEL_CLOSE); showDevConsole.value = false }

    fun selectAvatarAndName(avatarId: String, displayName: String) {
        soundEngine.play(SoundEffect.RELIC_UNLOCK)
        haptics.victory()
        val cur = uiState.value.profile
        val cleanName = displayName.trim().take(40)
        val unlocked = AvatarCatalog.computeUnlockedAvatars(cur)
        val safeAvatar = if (avatarId in unlocked) avatarId else cur.equippedAvatarId
        viewModelScope.launch {
            dataStore.saveProfile(
                cur.copy(
                    displayName = cleanName.ifBlank { cur.displayName },
                    equippedAvatarId = safeAvatar,
                    unlockedAvatars = unlocked
                )
            )
            showAvatarPicker.value = false
        }
    }

    fun claimLiveEvent(event: LiveEvent) {
        val profile = uiState.value.profile
        if (event.id.isBlank() || event.id in profile.claimedEventIds) return
        val progress = when (EventGoalKind.safeParse(event.goalKind)) {
            EventGoalKind.WIN_LEVELS -> profile.totalLevelsWon
            EventGoalKind.COLLECT_STARS -> profile.totalStars
            EventGoalKind.CLEAR_NIGHTMARES -> profile.clearedNightmares.size
            EventGoalKind.MATCH_PIECES -> profile.totalPiecesMatched
        }
        if (progress < event.targetCount.toInt()) return
        soundEngine.play(SoundEffect.REWARD_COLLECT)
        haptics.victory()
        viewModelScope.launch {
            val nextPowerUps = profile.powerUps.toMutableMap()
            PowerUpType.entries.find { it.name == event.rewardPowerUp }?.let { pu ->
                nextPowerUps[pu] = (nextPowerUps[pu] ?: 0) + 1
            }
            dataStore.saveProfile(
                profile.copy(
                    coins = profile.coins + event.rewardCoins.toInt().coerceAtLeast(0),
                    powerUps = nextPowerUps,
                    claimedEventIds = profile.claimedEventIds + event.id
                )
            )
        }
    }

    fun mergeFromCloudSnapshot(cloud: CloudUserProfile, forceRemoteEconomy: Boolean = false) {
        accountStatusFlow.value = AccountStatus.safeParse(cloud.accountStatus)
        val cur = uiState.value.profile
        viewModelScope.launch {
            val mergedStars = cur.levelStars.toMutableMap()
            cloud.levelStars.forEach { (k, v) ->
                val lvl = k.toIntOrNull() ?: return@forEach
                mergedStars[lvl] = maxOf(mergedStars[lvl] ?: 0, v.toInt())
            }
            val mergedScores = cur.levelBestScores.toMutableMap()
            cloud.levelBestScores.forEach { (k, v) ->
                val lvl = k.toIntOrNull() ?: return@forEach
                mergedScores[lvl] = maxOf(mergedScores[lvl] ?: 0, v.toInt())
            }
            val mergedRelics = cur.relicLevels.toMutableMap()
            cloud.relicLevels.forEach { (k, v) ->
                mergedRelics[k] = maxOf(mergedRelics[k] ?: 0, v.toInt().coerceIn(1, 3))
            }
            val mergedNightmares = cur.clearedNightmares + cloud.clearedNightmares.mapNotNull {
                runCatching { NightmareScenario.valueOf(it) }.getOrNull()
            }
            val cloudPowerUps = PowerUpType.entries.associateWith { pu ->
                val cv = (cloud.powerUps[pu.name] ?: 0L).toInt()
                val lv = cur.powerUps[pu] ?: 0
                if (forceRemoteEconomy) cv else maxOf(cv, lv)
            }
            val highest = if (forceRemoteEconomy) {
                cloud.highestUnlockedLevel.toInt().coerceIn(1, LevelCatalog.levels.size)
            } else {
                maxOf(cur.highestUnlockedLevel, cloud.highestUnlockedLevel.toInt().coerceIn(1, LevelCatalog.levels.size))
            }
            val coins = if (forceRemoteEconomy) cloud.coins.toInt() else maxOf(cur.coins, cloud.coins.toInt())
            val mergedBase = cur.copy(
                highestUnlockedLevel = highest,
                levelStars = mergedStars,
                levelBestScores = mergedScores,
                skippedLevels = cur.skippedLevels + cloud.skippedLevels.map { it.toInt() },
                clearedNightmares = mergedNightmares,
                coins = coins.coerceAtLeast(0),
                powerUps = cloudPowerUps,
                totalPiecesMatched = maxOf(cur.totalPiecesMatched, cloud.totalPiecesMatched.toInt()),
                totalSpecialsForged = maxOf(cur.totalSpecialsForged, cloud.totalSpecialsForged.toInt()),
                totalObstaclesBroken = maxOf(cur.totalObstaclesBroken, cloud.totalObstaclesBroken.toInt()),
                totalLevelsWon = maxOf(cur.totalLevelsWon, cloud.totalLevelsWon.toInt()),
                claimedQuestIds = cur.claimedQuestIds + cloud.claimedQuestIds,
                claimedAchievementIds = cur.claimedAchievementIds + cloud.claimedAchievementIds,
                claimedEventIds = cur.claimedEventIds + cloud.claimedEventIds,
                relicLevels = mergedRelics,
                displayName = cloud.displayName.ifBlank { cur.displayName },
                equippedAvatarId = cloud.equippedAvatarId.ifBlank { cur.equippedAvatarId },
                unlockedAvatars = cur.unlockedAvatars + cloud.unlockedAvatars + "avatar_prince"
            )
            dataStore.saveProfile(
                mergedBase.copy(unlockedAvatars = AvatarCatalog.computeUnlockedAvatars(mergedBase))
            )
        }
    }

    fun navigateToMainMenuDirect() {
        soundEngine.play(SoundEffect.PANEL_CLOSE)
        haptics.tap()
        stopLevelCoroutines()
        showPause.value = false
        showExitConfirm.value = false
        showRestartConfirm.value = false
        activeLevel.value = null
        route.value = ScreenRoute.MAIN_MENU
    }

    fun openLevelPreview(level: LevelDefinition) {
        soundEngine.play(SoundEffect.PANEL_OPEN)
        haptics.tap()
        levelPreview.value = level
    }

    fun dismissLevelPreview() {
        soundEngine.play(SoundEffect.PANEL_CLOSE)
        levelPreview.value = null
    }

    // Meta Dialog Controls
    fun openShop() { soundEngine.play(SoundEffect.PANEL_OPEN); haptics.tap(); showShop.value = true }
    fun closeShop() { soundEngine.play(SoundEffect.PANEL_CLOSE); showShop.value = false }
    fun openDaily() { soundEngine.play(SoundEffect.PANEL_OPEN); haptics.tap(); showDaily.value = true }
    fun closeDaily() { soundEngine.play(SoundEffect.PANEL_CLOSE); showDaily.value = false }
    fun openQuests() { soundEngine.play(SoundEffect.PANEL_OPEN); haptics.tap(); showQuests.value = true }
    fun closeQuests() { soundEngine.play(SoundEffect.PANEL_CLOSE); showQuests.value = false }
    fun openRelicHall() { soundEngine.play(SoundEffect.PANEL_OPEN); haptics.tap(); showRelicHall.value = true }
    fun closeRelicHall() { soundEngine.play(SoundEffect.PANEL_CLOSE); showRelicHall.value = false }

    fun startLevel(levelNumber: Int) {
        if (!isSignedInFlow.value && levelNumber > uiState.value.guestMaxLevel) {
            soundEngine.play(SoundEffect.PANEL_OPEN)
            haptics.invalid()
            levelPreview.value = null
            showAuthPrompt.value = true
            return
        }
        val level = LevelCatalog.levelByNumber(levelNumber)
        val profile = uiState.value.profile
        val buffs = MetaProgression.computeEquippedBuffs(profile)

        soundEngine.play(SoundEffect.LEVEL_SELECT)
        haptics.tap()
        stopLevelCoroutines()
        levelPreview.value = null
        showPause.value = false
        showExitConfirm.value = false
        showRestartConfirm.value = false
        movesTakenInLevel = 0

        val obstacles = Match3Logic.createInitialObstacles(level)
        val initialBoard = Match3Logic.generateInitialBoard(level, obstacles).map { it.toMutableList() }

        // Apply Starting Special Relic Buff onto random open cells
        if (buffs.startingSpecials > 0) {
            val openCoords = mutableListOf<GridCoord>()
            for (r in 0 until level.rows) {
                for (c in 0 until level.cols) {
                    val p = initialBoard[r][c]
                    if (Match3Logic.isInsideMask(level.cellMask, r, c) &&
                        obstacles[r][c] == ObstacleType.NONE &&
                        p != null && !p.isChest && p.special == SpecialType.NONE
                    ) {
                        openCoords.add(GridCoord(r, c))
                    }
                }
            }
            openCoords.shuffled().take(buffs.startingSpecials).forEachIndexed { idx, coord ->
                val cur = initialBoard[coord.row][coord.col] ?: return@forEachIndexed
                val sp = if (idx % 2 == 0) SpecialType.LIGHTNING_H else SpecialType.SIEGE_BOMB
                initialBoard[coord.row][coord.col] = cur.copy(special = sp)
            }
        }

        val pieceGoals = level.goals.mapNotNull { it.pieceType }.associateWith { 0 }
        val obsGoals = level.goals.mapNotNull { it.obstacleKind }.associateWith { 0 }

        activeLevel.value = ActiveLevelState(
            level = level,
            board = initialBoard,
            obstacles = obstacles,
            movesLeft = level.moves + buffs.extraMoves,
            timeLeftSeconds = level.timeLimitSeconds,
            dangerMeter = if (level.isNightmare) 0.12f else 0f,
            score = 0,
            collectedPieceGoals = pieceGoals,
            collectedObstacleGoals = obsGoals,
            phase = BoardPhase.IDLE,
            scoreMultiplierPercent = buffs.scoreBoostPercent,
            coinBonusPercent = buffs.coinBoostPercent
        )
        route.value = ScreenRoute.GAMEPLAY
        restartHintTimer()
        if (level.timeLimitSeconds != null) {
            startNightmareTimer()
        }
    }

    fun skipNightmareLevel(levelNumber: Int) {
        soundEngine.play(SoundEffect.PANEL_CLOSE)
        haptics.tap()
        stopLevelCoroutines()
        viewModelScope.launch {
            val current = uiState.value.profile
            val nextUnlocked = maxOf(
                current.highestUnlockedLevel,
                (levelNumber + 1).coerceAtMost(LevelCatalog.levels.size)
            )
            val updatedRelics = unlockRelicsForProgress(current.relicLevels, nextUnlocked)
            dataStore.saveProfile(
                current.copy(
                    highestUnlockedLevel = nextUnlocked,
                    skippedLevels = current.skippedLevels + levelNumber,
                    relicLevels = updatedRelics
                )
            )
            activeLevel.value = null
            route.value = ScreenRoute.LEVEL_MAP
        }
    }

    fun openSettings() { soundEngine.play(SoundEffect.PANEL_OPEN); haptics.tap(); showSettings.value = true }
    fun closeSettings() { soundEngine.play(SoundEffect.PANEL_CLOSE); showSettings.value = false }
    fun openPause() {
        val cur = activeLevel.value ?: return
        if (cur.phase == BoardPhase.VICTORY || cur.phase == BoardPhase.DEFEAT) return
        soundEngine.play(SoundEffect.PANEL_OPEN); haptics.tap(); showPause.value = true
    }
    fun closePause() { soundEngine.play(SoundEffect.PANEL_CLOSE); showPause.value = false }

    fun requestExitLevel() {
        val cur = activeLevel.value
        val usedMoves = cur != null && movesTakenInLevel > 0 && cur.phase == BoardPhase.IDLE
        if (usedMoves) {
            soundEngine.play(SoundEffect.PANEL_OPEN)
            showExitConfirm.value = true
        } else {
            navigateToMainMenuDirect()
        }
    }

    fun dismissExitConfirm() { soundEngine.play(SoundEffect.PANEL_CLOSE); showExitConfirm.value = false }

    fun requestRestartLevel() {
        val cur = activeLevel.value ?: return
        if (movesTakenInLevel > 0 && cur.phase == BoardPhase.IDLE) {
            soundEngine.play(SoundEffect.PANEL_OPEN)
            showRestartConfirm.value = true
        } else {
            startLevel(cur.level.number)
        }
    }

    fun dismissRestartConfirm() { soundEngine.play(SoundEffect.PANEL_CLOSE); showRestartConfirm.value = false }
    fun confirmRestartLevel() { activeLevel.value?.let { startLevel(it.level.number) } }

    fun toggleQuickSound() {
        val s = uiState.value.settings
        val anyOn = s.musicEnabled || s.sfxEnabled
        val next = s.copy(musicEnabled = !anyOn, sfxEnabled = !anyOn)
        viewModelScope.launch {
            dataStore.saveSettings(next)
            soundEngine.play(SoundEffect.SETTINGS_TOGGLE)
        }
    }

    fun updateSettings(transform: (GameSettings) -> GameSettings) {
        val next = transform(uiState.value.settings)
        viewModelScope.launch { dataStore.saveSettings(next) }
    }

    fun playSettingsToggleSfx() { soundEngine.play(SoundEffect.SETTINGS_TOGGLE); haptics.tap() }

    fun resetSettings() {
        soundEngine.play(SoundEffect.SETTINGS_TOGGLE)
        haptics.tap()
        viewModelScope.launch { dataStore.resetSettingsToDefaults() }
    }

    fun selectPowerUp(type: PowerUpType) {
        val state = activeLevel.value ?: return
        if (state.phase != BoardPhase.IDLE) return
        val count = uiState.value.profile.powerUps[type] ?: 0
        if (count <= 0) {
            soundEngine.play(SoundEffect.INVALID_SWAP)
            haptics.invalid()
            return
        }
        soundEngine.play(SoundEffect.UI_PRESS)
        haptics.tap()
        val nextPowerUp = if (state.activePowerUp == type) null else type
        activeLevel.value = state.copy(activePowerUp = nextPowerUp, selectedCell = null, hintPair = null)
        restartHintTimer()
    }

    fun onTileTapped(coord: GridCoord) {
        val state = activeLevel.value ?: return
        if (state.phase != BoardPhase.IDLE) return
        if (!Match3Logic.isInsideMask(state.level.cellMask, coord.row, coord.col)) return

        val powerUp = state.activePowerUp
        if (powerUp != null) {
            executePowerUpAt(powerUp, coord)
            return
        }

        if (!Match3Logic.canSwapCell(state.obstacles, state.level.cellMask, coord)) {
            soundEngine.play(SoundEffect.INVALID_SWAP)
            haptics.invalid()
            return
        }

        val currentSel = state.selectedCell
        if (currentSel == null) {
            soundEngine.play(SoundEffect.PIECE_SELECT)
            haptics.tap()
            activeLevel.value = state.copy(selectedCell = coord, hintPair = null)
            restartHintTimer()
        } else if (currentSel == coord) {
            soundEngine.play(SoundEffect.UI_CLICK)
            activeLevel.value = state.copy(selectedCell = null, hintPair = null)
            restartHintTimer()
        } else if (Match3Logic.areAdjacent(currentSel, coord)) {
            attemptSwap(currentSel, coord)
        } else {
            soundEngine.play(SoundEffect.PIECE_SELECT)
            haptics.tap()
            activeLevel.value = state.copy(selectedCell = coord, hintPair = null)
            restartHintTimer()
        }
    }

    fun onSwipeSwap(from: GridCoord, to: GridCoord) {
        val state = activeLevel.value ?: return
        if (state.phase != BoardPhase.IDLE || state.activePowerUp != null) return
        if (!Match3Logic.areAdjacent(from, to)) return
        if (!Match3Logic.canSwapCell(state.obstacles, state.level.cellMask, from) ||
            !Match3Logic.canSwapCell(state.obstacles, state.level.cellMask, to)
        ) {
            soundEngine.play(SoundEffect.INVALID_SWAP)
            haptics.invalid()
            return
        }
        attemptSwap(from, to)
    }

    private fun executePowerUpAt(powerUp: PowerUpType, target: GridCoord) {
        val state = activeLevel.value ?: return
        val profile = uiState.value.profile
        val remaining = profile.powerUps[powerUp] ?: 0
        if (remaining <= 0) return

        val level = state.level
        val piece = state.board[target.row][target.col]
        val obs = state.obstacles[target.row][target.col]
        if (piece == null && obs == ObstacleType.NONE) return

        hintTimerJob?.cancel()
        viewModelScope.launch {
            val updatedPowerUps = profile.powerUps.toMutableMap()
            updatedPowerUps[powerUp] = (remaining - 1).coerceAtLeast(0)
            dataStore.saveProfile(profile.copy(powerUps = updatedPowerUps))

            activeLevel.value = state.copy(
                phase = BoardPhase.RESOLVING,
                activePowerUp = null,
                selectedCell = null,
                hintPair = null
            )

            val initialCells = mutableSetOf<GridCoord>()
            val newVfx = mutableListOf<VfxEvent>()
            val pieceTypeForVfx = piece?.type ?: PieceType.GOLDEN_CROWN

            when (powerUp) {
                PowerUpType.ROYAL_HAMMER -> {
                    soundEngine.play(SoundEffect.POWERUP_HAMMER)
                    haptics.specialBlast()
                    initialCells.add(target)
                    newVfx.add(newVfx(VfxKind.SHATTER, target.row, target.col, pieceTypeForVfx))
                }
                PowerUpType.SIEGE_BOMB -> {
                    soundEngine.play(SoundEffect.POWERUP_BOMB)
                    haptics.specialBlast()
                    initialCells.addAll(Match3Logic.area3x3(target, level.cellMask))
                    newVfx.add(newVfx(VfxKind.BOMB_BLAST, target.row, target.col, pieceTypeForVfx))
                }
                PowerUpType.LIGHTNING_SWORD -> {
                    soundEngine.play(SoundEffect.POWERUP_LIGHTNING)
                    haptics.specialBlast()
                    for (c in 0 until level.cols) {
                        if (Match3Logic.isInsideMask(level.cellMask, target.row, c)) initialCells.add(GridCoord(target.row, c))
                    }
                    for (r in 0 until level.rows) {
                        if (Match3Logic.isInsideMask(level.cellMask, r, target.col)) initialCells.add(GridCoord(r, target.col))
                    }
                    newVfx.add(newVfx(VfxKind.LIGHTNING_ROW, target.row, target.col, pieceTypeForVfx))
                    newVfx.add(newVfx(VfxKind.LIGHTNING_COL, target.row, target.col, pieceTypeForVfx))
                }
                PowerUpType.KINGS_SEAL -> {
                    soundEngine.play(SoundEffect.POWERUP_SEAL)
                    haptics.specialBlast()
                    val targetType = piece?.type ?: PieceType.entries.random()
                    for (r in 0 until level.rows) {
                        for (c in 0 until level.cols) {
                            val p = state.board[r][c]
                            if (Match3Logic.isInsideMask(level.cellMask, r, c) && p != null && !p.isChest && p.type == targetType) {
                                initialCells.add(GridCoord(r, c))
                            }
                        }
                    }
                    initialCells.add(target)
                    newVfx.add(newVfx(VfxKind.SEAL_SURGE, target.row, target.col, targetType))
                }
            }

            resolveBoardWithClears(
                initialBoard = state.board,
                initialObstacles = state.obstacles,
                initialClearCells = initialCells,
                spawnedSpecials = emptyMap(),
                initialVfx = newVfx,
                spendMove = false,
                forceStrongBlast = true
            )
        }
    }

    private fun attemptSwap(a: GridCoord, b: GridCoord) {
        val state = activeLevel.value ?: return
        hintTimerJob?.cancel()
        viewModelScope.launch {
            activeLevel.value = state.copy(phase = BoardPhase.RESOLVING, selectedCell = null, hintPair = null)

            val swappedBoard = Match3Logic.swapPieces(state.board, a, b)
            activeLevel.value = activeLevel.value?.copy(board = swappedBoard)
            soundEngine.play(SoundEffect.VALID_SWAP)
            delay(160L)

            val specialCombo = Match3Logic.resolveSpecialSwap(swappedBoard, state.level.cellMask, a, b)
            if (specialCombo != null) {
                haptics.specialBlast()
                val comboVfx = mutableListOf<VfxEvent>()
                specialCombo.triggeredBombs.forEach { comboVfx.add(newVfx(VfxKind.BOMB_BLAST, it.row, it.col)) }
                specialCombo.triggeredRows.forEach { r -> comboVfx.add(newVfx(VfxKind.LIGHTNING_ROW, r, b.col)) }
                specialCombo.triggeredCols.forEach { c -> comboVfx.add(newVfx(VfxKind.LIGHTNING_COL, b.row, c)) }
                specialCombo.triggeredSealCoord?.let { comboVfx.add(newVfx(VfxKind.SEAL_SURGE, it.row, it.col)) }

                when {
                    specialCombo.triggeredSealCoord != null -> soundEngine.play(SoundEffect.POWERUP_SEAL)
                    specialCombo.triggeredBombs.isNotEmpty() -> soundEngine.play(SoundEffect.POWERUP_BOMB)
                    else -> soundEngine.play(SoundEffect.POWERUP_LIGHTNING)
                }

                resolveBoardWithClears(
                    initialBoard = swappedBoard,
                    initialObstacles = state.obstacles,
                    initialClearCells = specialCombo.clearedCells,
                    spawnedSpecials = emptyMap(),
                    initialVfx = comboVfx,
                    spendMove = true,
                    forceStrongBlast = true
                )
                return@launch
            }

            val analysis = Match3Logic.analyzeMatches(swappedBoard, state.level.cellMask, setOf(a, b))
            if (analysis.allMatchedCells.isEmpty()) {
                soundEngine.play(SoundEffect.INVALID_SWAP)
                haptics.invalid()
                delay(80L)
                activeLevel.value = activeLevel.value?.copy(board = state.board, phase = BoardPhase.IDLE)
                restartHintTimer()
                return@launch
            }

            val spawned = mutableMapOf<GridCoord, BoardPiece>()
            analysis.clusters.forEach { cluster ->
                if (cluster.spawnedSpecial != SpecialType.NONE) {
                    spawned[cluster.spawnCoord] = Match3Logic.newPiece(cluster.pieceType, cluster.spawnedSpecial)
                }
            }

            resolveBoardWithClears(
                initialBoard = swappedBoard,
                initialObstacles = state.obstacles,
                initialClearCells = analysis.allMatchedCells,
                spawnedSpecials = spawned,
                initialVfx = emptyList(),
                spendMove = true,
                forceStrongBlast = false
            )
        }
    }

    private suspend fun resolveBoardWithClears(
        initialBoard: List<List<BoardPiece?>>,
        initialObstacles: List<List<ObstacleType>>,
        initialClearCells: Set<GridCoord>,
        spawnedSpecials: Map<GridCoord, BoardPiece>,
        initialVfx: List<VfxEvent>,
        spendMove: Boolean,
        forceStrongBlast: Boolean
    ) {
        var currentState = activeLevel.value ?: return
        val level = currentState.level
        val strings = uiState.value.strings
        var workingBoard = initialBoard
        var workingObstacles = initialObstacles
        if (spendMove) movesTakenInLevel++

        val movesLeft = if (spendMove) (currentState.movesLeft - 1).coerceAtLeast(0) else currentState.movesLeft
        var score = currentState.score
        val collectedPieces = currentState.collectedPieceGoals.toMutableMap()
        val collectedObstacles = currentState.collectedObstacleGoals.toMutableMap()
        var comboFever = currentState.comboFever
        var feverActive = currentState.feverActive
        var dangerMeter = currentState.dangerMeter

        var turnPiecesMatched = 0
        var turnSpecialsForged = 0
        var turnObstaclesBroken = 0
        var firstWaveStrongBlast = forceStrongBlast

        var pendingClears = initialClearCells
        var pendingSpawns = spawnedSpecials
        var pendingVfx = initialVfx
        var cascadeWave = 0

        while (pendingClears.isNotEmpty()) {
            cascadeWave++
            val expanded = Match3Logic.expandSpecialChains(pendingClears, workingBoard, level.cellMask)
            val allCleared = expanded.allCleared
            val hasSpecialBlast = firstWaveStrongBlast ||
                expanded.bombCenters.isNotEmpty() ||
                expanded.lightningRows.isNotEmpty() ||
                expanded.lightningCols.isNotEmpty() ||
                expanded.sealCoords.isNotEmpty()
            firstWaveStrongBlast = false

            when {
                expanded.sealCoords.isNotEmpty() -> soundEngine.play(SoundEffect.POWERUP_SEAL)
                expanded.bombCenters.isNotEmpty() -> soundEngine.play(SoundEffect.POWERUP_BOMB)
                expanded.lightningRows.isNotEmpty() || expanded.lightningCols.isNotEmpty() ->
                    soundEngine.play(SoundEffect.POWERUP_LIGHTNING)
                cascadeWave > 1 -> soundEngine.play(SoundEffect.CASCADE_COMBO, pitchBoost = 1.0f + (cascadeWave - 1) * 0.08f)
                allCleared.size >= 5 -> soundEngine.play(SoundEffect.MATCH_5)
                allCleared.size == 4 -> soundEngine.play(SoundEffect.MATCH_4)
                else -> soundEngine.play(SoundEffect.MATCH_3)
            }
            if (hasSpecialBlast) haptics.specialBlast() else haptics.match()

            val dmgResult = Match3Logic.applyObstacleDamage(
                obstacles = workingObstacles,
                mask = level.cellMask,
                matchedCells = pendingClears,
                blastCells = allCleared,
                hasStrongBlast = hasSpecialBlast
            )
            workingObstacles = dmgResult.nextObstacles
            dmgResult.brokenCounts.forEach { (kind, count) ->
                collectedObstacles[kind] = (collectedObstacles[kind] ?: 0) + count
                turnObstaclesBroken += count
            }
            if (dmgResult.brokenCoords.isNotEmpty()) {
                val obsTypes = dmgResult.brokenCoords.values
                if (ObstacleType.ICE in obsTypes) soundEngine.play(SoundEffect.ICE_BREAK)
                else soundEngine.play(SoundEffect.CRATE_BREAK)
                if (level.isNightmare) {
                    dangerMeter = (dangerMeter - 0.06f * dmgResult.brokenCoords.size).coerceAtLeast(0.05f)
                }
            }

            val vfxBurst = mutableListOf<VfxEvent>().apply { addAll(pendingVfx) }
            expanded.bombCenters.forEach { vfxBurst.add(newVfx(VfxKind.BOMB_BLAST, it.row, it.col)) }
            expanded.lightningRows.forEach { r -> vfxBurst.add(newVfx(VfxKind.LIGHTNING_ROW, r, level.cols / 2)) }
            expanded.lightningCols.forEach { c -> vfxBurst.add(newVfx(VfxKind.LIGHTNING_COL, level.rows / 2, c)) }
            expanded.sealCoords.forEach { vfxBurst.add(newVfx(VfxKind.SEAL_SURGE, it.row, it.col)) }
            dmgResult.brokenCoords.forEach { (coord, obs) ->
                val kind = when (obs) {
                    ObstacleType.ICE -> VfxKind.ICE_SHATTER
                    ObstacleType.FIRE_CELL -> VfxKind.FIRE_EXTINGUISH
                    else -> VfxKind.CRATE_BREAK
                }
                if (vfxBurst.size < 26) vfxBurst.add(newVfx(kind, coord.row, coord.col))
            }

            val clearedGrid = workingBoard.map { it.toMutableList() }
            var waveScore = 0
            allCleared.forEach { coord ->
                val piece = workingBoard[coord.row][coord.col]
                if (piece != null && !piece.isChest) {
                    waveScore += 30 * cascadeWave
                    turnPiecesMatched++
                    if (collectedPieces.containsKey(piece.type)) {
                        collectedPieces[piece.type] = (collectedPieces[piece.type] ?: 0) + 1
                    }
                    if (vfxBurst.size < 24) {
                        vfxBurst.add(newVfx(VfxKind.SHATTER, coord.row, coord.col, piece.type))
                    }
                    clearedGrid[coord.row][coord.col] = null
                }
            }

            var specialCallout: String? = null
            pendingSpawns.forEach { (coord, specialPiece) ->
                if (!Match3Logic.isSolidBlocker(workingObstacles[coord.row][coord.col]) &&
                    clearedGrid[coord.row][coord.col]?.isChest != true
                ) {
                    clearedGrid[coord.row][coord.col] = specialPiece
                    waveScore += 70
                    turnSpecialsForged++
                    specialCallout = when (specialPiece.special) {
                        SpecialType.LIGHTNING_H, SpecialType.LIGHTNING_V -> strings.specialCreatedCallout(strings.powerLightning)
                        SpecialType.SIEGE_BOMB -> strings.specialCreatedCallout(strings.powerBomb)
                        SpecialType.KINGS_SEAL -> strings.specialCreatedCallout(strings.powerSeal)
                        SpecialType.NONE -> null
                    }
                }
            }

            comboFever = (comboFever + 0.14f * cascadeWave).coerceIn(0f, 1f)
            if (comboFever >= 1f && !feverActive) {
                feverActive = true
                soundEngine.play(SoundEffect.REWARD_COLLECT)
            }
            val relicBoost = 1.0 + (currentState.scoreMultiplierPercent / 100.0)
            val feverMult = if (feverActive) 2.0 else 1.0
            score += (waveScore * relicBoost * feverMult).toInt() + dmgResult.brokenCoords.size * 55

            val callout = when {
                feverActive && cascadeWave == 1 -> strings.feverCallout
                specialCallout != null -> specialCallout
                cascadeWave >= 2 -> strings.comboCallout(cascadeWave)
                else -> null
            }

            activeLevel.value = currentState.copy(
                board = clearedGrid,
                obstacles = workingObstacles,
                movesLeft = movesLeft,
                score = score,
                collectedPieceGoals = collectedPieces.toMap(),
                collectedObstacleGoals = collectedObstacles.toMap(),
                comboCount = cascadeWave,
                comboFever = comboFever,
                feverActive = feverActive,
                dangerMeter = dangerMeter,
                bannerCallout = callout,
                vfxEvents = vfxBurst
            )
            delay(200L)

            val gravityResult = Match3Logic.applyGravityAndRefill(clearedGrid, workingObstacles, level)
            if (gravityResult.chestsCollected > 0) {
                collectedObstacles[ObstacleGoalKind.CHEST] =
                    (collectedObstacles[ObstacleGoalKind.CHEST] ?: 0) + gravityResult.chestsCollected
                soundEngine.play(SoundEffect.REWARD_COLLECT)
                score += gravityResult.chestsCollected * 250
                if (level.isNightmare) dangerMeter = (dangerMeter - 0.14f).coerceAtLeast(0.05f)
            }
            val warpVfx = gravityResult.portalWarps.map { newVfx(VfxKind.PORTAL_WARP, it.row, it.col) }
            soundEngine.play(SoundEffect.PIECE_LAND)
            workingBoard = gravityResult.board
            activeLevel.value = activeLevel.value?.copy(
                board = workingBoard,
                collectedObstacleGoals = collectedObstacles.toMap(),
                score = score,
                vfxEvents = warpVfx
            )
            delay(200L)

            val nextAnalysis = Match3Logic.analyzeMatches(workingBoard, level.cellMask)
            if (nextAnalysis.allMatchedCells.isNotEmpty()) {
                val nextSpawns = mutableMapOf<GridCoord, BoardPiece>()
                nextAnalysis.clusters.forEach { cluster ->
                    if (cluster.spawnedSpecial != SpecialType.NONE) {
                        nextSpawns[cluster.spawnCoord] = Match3Logic.newPiece(cluster.pieceType, cluster.spawnedSpecial)
                    }
                }
                pendingClears = nextAnalysis.allMatchedCells
                pendingSpawns = nextSpawns
                pendingVfx = emptyList()
                currentState = activeLevel.value ?: currentState
            } else {
                pendingClears = emptySet()
            }
        }

        // Post-turn environmental hazards & moving traps
        if (spendMove) {
            workingObstacles = Match3Logic.shiftMovingHazards(workingObstacles, workingBoard, level.cellMask)
            if (level.isNightmare) {
                if (turnObstaclesBroken == 0) {
                    dangerMeter = (dangerMeter + 0.08f).coerceAtMost(1f)
                }
                if ((level.nightmareScenario == NightmareScenario.BURNING_CASTLE ||
                        level.nightmareScenario == NightmareScenario.DRAGON_ATTACK) &&
                    movesTakenInLevel % 2 == 0
                ) {
                    workingObstacles = Match3Logic.spreadFireIfNeeded(workingObstacles, workingBoard, level.cellMask)
                }
            }
            if (!feverActive) {
                comboFever = (comboFever - 0.08f).coerceAtLeast(0f)
            } else {
                feverActive = false
                comboFever = 0f
            }
        }

        // Auto-reshuffle if board has no valid moves
        if (!Match3Logic.hasValidMoves(workingBoard, workingObstacles, level.cellMask)) {
            activeLevel.value = activeLevel.value?.copy(bannerCallout = strings.reshufflingNotice)
            delay(420L)
            workingBoard = Match3Logic.reshuffleBoard(workingBoard, workingObstacles, level)
            soundEngine.play(SoundEffect.PANEL_OPEN)
        }

        // Persist incremental quest progress counters
        if (turnPiecesMatched > 0 || turnSpecialsForged > 0 || turnObstaclesBroken > 0) {
            val prof = uiState.value.profile
            viewModelScope.launch {
                dataStore.saveProfile(
                    prof.copy(
                        totalPiecesMatched = prof.totalPiecesMatched + turnPiecesMatched,
                        totalSpecialsForged = prof.totalSpecialsForged + turnSpecialsForged,
                        totalObstaclesBroken = prof.totalObstaclesBroken + turnObstaclesBroken
                    )
                )
            }
        }

        // Evaluate Victory or Defeat
        val allGoalsMet = level.goals.all { goal -> isGoalMet(goal, score, collectedPieces, collectedObstacles) }

        if (allGoalsMet) {
            stopLevelCoroutines()
            val moveBonus = movesLeft * 120
            val finalScore = score + moveBonus
            val stars = when {
                finalScore >= level.starThresholds.third -> 3
                finalScore >= level.starThresholds.second -> 2
                else -> 1
            }
            val baseCoins = level.coinReward + (stars * 20)
            val coinMult = uiState.value.globalCoinMultiplier.coerceIn(1, 5)
            val coinsEarned = ((baseCoins * (1.0 + currentState.coinBonusPercent / 100.0)) * coinMult).toInt()
            val bonusPowerUp = if (stars >= 2) PowerUpType.entries[level.number % PowerUpType.entries.size] else null

            soundEngine.play(SoundEffect.VICTORY)
            haptics.victory()

            activeLevel.value = activeLevel.value?.copy(
                board = workingBoard,
                obstacles = workingObstacles,
                score = finalScore,
                movesLeft = movesLeft,
                collectedPieceGoals = collectedPieces.toMap(),
                collectedObstacleGoals = collectedObstacles.toMap(),
                comboFever = comboFever,
                feverActive = feverActive,
                dangerMeter = dangerMeter,
                phase = BoardPhase.VICTORY,
                earnedStars = stars,
                coinsEarned = coinsEarned,
                bonusPowerUpEarned = bonusPowerUp,
                bannerCallout = null,
                vfxEvents = listOf(newVfx(VfxKind.COMBO_STARS, level.rows / 2, level.cols / 2))
            )
            persistVictory(level, finalScore, stars, coinsEarned, bonusPowerUp)
        } else if (dangerMeter >= 1f) {
            triggerDefeat(workingBoard, workingObstacles, movesLeft, collectedPieces, collectedObstacles, dangerMeter, strings.dangerOverwhelmedMessage)
        } else if (movesLeft <= 0) {
            triggerDefeat(workingBoard, workingObstacles, 0, collectedPieces, collectedObstacles, dangerMeter, strings.outOfMovesMessage)
        } else {
            activeLevel.value = activeLevel.value?.copy(
                board = workingBoard,
                obstacles = workingObstacles,
                phase = BoardPhase.IDLE,
                movesLeft = movesLeft,
                collectedPieceGoals = collectedPieces.toMap(),
                collectedObstacleGoals = collectedObstacles.toMap(),
                comboCount = 0,
                comboFever = comboFever,
                feverActive = feverActive,
                dangerMeter = dangerMeter,
                bannerCallout = null,
                vfxEvents = emptyList()
            )
            restartHintTimer()
        }
    }

    private fun triggerDefeat(
        board: List<List<BoardPiece?>>,
        obstacles: List<List<ObstacleType>>,
        movesLeft: Int,
        pieces: Map<PieceType, Int>,
        obs: Map<ObstacleGoalKind, Int>,
        danger: Float,
        reason: String
    ) {
        stopLevelCoroutines()
        soundEngine.play(SoundEffect.DEFEAT)
        haptics.invalid()
        activeLevel.value = activeLevel.value?.copy(
            board = board,
            obstacles = obstacles,
            movesLeft = movesLeft,
            collectedPieceGoals = pieces,
            collectedObstacleGoals = obs,
            dangerMeter = danger,
            phase = BoardPhase.DEFEAT,
            failureReason = reason,
            bannerCallout = null
        )
    }

    private fun isGoalMet(
        goal: LevelGoal,
        score: Int,
        pieces: Map<PieceType, Int>,
        obstacles: Map<ObstacleGoalKind, Int>
    ): Boolean = when {
        goal.pieceType != null -> (pieces[goal.pieceType] ?: 0) >= goal.targetCount
        goal.obstacleKind == ObstacleGoalKind.SCORE -> score >= goal.targetCount
        goal.obstacleKind != null -> (obstacles[goal.obstacleKind] ?: 0) >= goal.targetCount
        else -> true
    }

    private fun persistVictory(
        level: LevelDefinition,
        finalScore: Int,
        stars: Int,
        coinsEarned: Int,
        bonusPowerUp: PowerUpType?
    ) {
        viewModelScope.launch {
            val current = uiState.value.profile
            val nextStars = current.levelStars.toMutableMap().apply {
                this[level.number] = maxOf(this[level.number] ?: 0, stars)
            }
            val nextScores = current.levelBestScores.toMutableMap().apply {
                this[level.number] = maxOf(this[level.number] ?: 0, finalScore)
            }
            val nextUnlocked = maxOf(
                current.highestUnlockedLevel,
                (level.number + 1).coerceAtMost(LevelCatalog.levels.size)
            )
            val nextPowerUps = current.powerUps.toMutableMap()
            if (bonusPowerUp != null) {
                nextPowerUps[bonusPowerUp] = (nextPowerUps[bonusPowerUp] ?: 0) + 1
            }
            val nextNightmares = level.nightmareScenario?.let { current.clearedNightmares + it } ?: current.clearedNightmares
            val nextRelics = unlockRelicsForProgress(current.relicLevels, nextUnlocked)

            val updated = current.copy(
                highestUnlockedLevel = nextUnlocked,
                levelStars = nextStars,
                levelBestScores = nextScores,
                clearedNightmares = nextNightmares,
                coins = current.coins + coinsEarned,
                powerUps = nextPowerUps,
                totalLevelsWon = current.totalLevelsWon + 1,
                relicLevels = nextRelics
            )
            dataStore.saveProfile(
                updated.copy(unlockedAvatars = AvatarCatalog.computeUnlockedAvatars(updated))
            )
        }
    }

    private fun unlockRelicsForProgress(existing: Map<String, Int>, unlockedLevel: Int): Map<String, Int> {
        val next = existing.toMutableMap()
        MetaCatalog.relics.forEach { relic ->
            if (unlockedLevel >= relic.unlockAtLevel && !next.containsKey(relic.id)) {
                next[relic.id] = 1
            }
        }
        return next
    }

    // Shop, Daily Rewards, Quests, Achievements & Relic Hall actions
    fun buyShopOffer(offer: ShopOffer) {
        val profile = uiState.value.profile
        if (profile.coins < offer.coinCost) {
            soundEngine.play(SoundEffect.INVALID_SWAP)
            haptics.invalid()
            return
        }
        soundEngine.play(SoundEffect.REWARD_COLLECT)
        haptics.match()
        viewModelScope.launch {
            val nextPowerUps = profile.powerUps.toMutableMap()
            if (offer.isBundle) {
                PowerUpType.entries.forEach { pu -> nextPowerUps[pu] = (nextPowerUps[pu] ?: 0) + 1 }
            } else if (offer.powerUp != null) {
                nextPowerUps[offer.powerUp] = (nextPowerUps[offer.powerUp] ?: 0) + offer.quantity
            }
            dataStore.saveProfile(profile.copy(coins = profile.coins - offer.coinCost, powerUps = nextPowerUps))
        }
    }

    fun claimDailyReward() {
        val profile = uiState.value.profile
        val today = LocalDate.now().toEpochDay()
        if (!MetaProgression.isDailyRewardReady(profile, today)) return

        val dayIndex = (profile.dailyStreakDay - 1).coerceIn(0, MetaCatalog.dailyRewards.lastIndex)
        val tier = MetaCatalog.dailyRewards[dayIndex]
        soundEngine.play(SoundEffect.REWARD_COLLECT)
        haptics.victory()

        viewModelScope.launch {
            val nextPowerUps = profile.powerUps.toMutableMap()
            tier.powerUp?.let { pu -> nextPowerUps[pu] = (nextPowerUps[pu] ?: 0) + 1 }
            val nextStreak = if (profile.dailyStreakDay >= 7) 1 else profile.dailyStreakDay + 1
            dataStore.saveProfile(
                profile.copy(
                    coins = profile.coins + tier.coins,
                    powerUps = nextPowerUps,
                    dailyStreakDay = nextStreak,
                    lastDailyClaimEpochDay = today
                )
            )
        }
    }

    fun claimQuest(questId: String) {
        val profile = uiState.value.profile
        val quest = MetaCatalog.quests.find { it.id == questId } ?: return
        if (!MetaProgression.isQuestClaimable(profile, quest)) return
        soundEngine.play(SoundEffect.REWARD_COLLECT)
        haptics.victory()
        viewModelScope.launch {
            val nextPowerUps = profile.powerUps.toMutableMap()
            quest.powerUpReward?.let { pu -> nextPowerUps[pu] = (nextPowerUps[pu] ?: 0) + 1 }
            dataStore.saveProfile(
                profile.copy(
                    coins = profile.coins + quest.coinReward,
                    powerUps = nextPowerUps,
                    claimedQuestIds = profile.claimedQuestIds + quest.id
                )
            )
        }
    }

    fun claimAchievement(achievementId: String) {
        val profile = uiState.value.profile
        val ach = MetaCatalog.achievements.find { it.id == achievementId } ?: return
        if (!MetaProgression.isAchievementClaimable(profile, ach)) return
        soundEngine.play(SoundEffect.REWARD_COLLECT)
        haptics.victory()
        viewModelScope.launch {
            dataStore.saveProfile(
                profile.copy(
                    coins = profile.coins + ach.coinReward,
                    claimedAchievementIds = profile.claimedAchievementIds + ach.id
                )
            )
        }
    }

    fun upgradeOrRestoreRelic(relicId: String) {
        val profile = uiState.value.profile
        val def = MetaCatalog.relicById(relicId) ?: return
        val curLv = profile.relicLevels[relicId] ?: 0
        if (curLv >= 3 || profile.highestUnlockedLevel < def.unlockAtLevel) {
            soundEngine.play(SoundEffect.INVALID_SWAP)
            return
        }
        val cost = if (curLv == 0) def.restoreCostBase else def.upgradeCost(curLv)
        if (profile.coins < cost) {
            soundEngine.play(SoundEffect.INVALID_SWAP)
            haptics.invalid()
            return
        }
        soundEngine.play(SoundEffect.RELIC_UNLOCK)
        haptics.victory()
        viewModelScope.launch {
            val nextRelics = profile.relicLevels.toMutableMap().apply { this[relicId] = (curLv + 1).coerceAtMost(3) }
            val nextEquipped = if (relicId !in profile.equippedRelicIds && profile.equippedRelicIds.size < 2) {
                profile.equippedRelicIds + relicId
            } else profile.equippedRelicIds
            dataStore.saveProfile(
                profile.copy(
                    coins = profile.coins - cost,
                    relicLevels = nextRelics,
                    equippedRelicIds = nextEquipped
                )
            )
        }
    }

    fun toggleEquipRelic(relicId: String) {
        val profile = uiState.value.profile
        if (!profile.relicLevels.containsKey(relicId)) return
        soundEngine.play(SoundEffect.UI_PRESS)
        haptics.tap()
        viewModelScope.launch {
            val nextEquipped = if (relicId in profile.equippedRelicIds) {
                profile.equippedRelicIds - relicId
            } else {
                (profile.equippedRelicIds + relicId).takeLast(2)
            }
            dataStore.saveProfile(profile.copy(equippedRelicIds = nextEquipped))
        }
    }

    // Coroutine Timers
    private fun restartHintTimer() {
        hintTimerJob?.cancel()
        hintTimerJob = viewModelScope.launch {
            delay(4_500L)
            val state = activeLevel.value ?: return@launch
            if (state.phase == BoardPhase.IDLE && state.selectedCell == null && state.activePowerUp == null) {
                val hint = Match3Logic.findFirstValidHint(state.board, state.obstacles, state.level.cellMask)
                if (hint != null) {
                    activeLevel.value = activeLevel.value?.copy(hintPair = hint)
                }
            }
        }
    }

    private fun startNightmareTimer() {
        nightmareTimerJob?.cancel()
        nightmareTimerJob = viewModelScope.launch {
            while (true) {
                delay(1_000L)
                val state = activeLevel.value ?: break
                if (route.value != ScreenRoute.GAMEPLAY) break
                if (state.phase == BoardPhase.VICTORY || state.phase == BoardPhase.DEFEAT) break
                if (showPause.value || showSettings.value || showExitConfirm.value || showRestartConfirm.value) continue

                val timeLeft = state.timeLeftSeconds ?: continue
                if (state.phase == BoardPhase.IDLE || state.phase == BoardPhase.RESOLVING) {
                    val nextTime = (timeLeft - 1).coerceAtLeast(0)
                    val nextDanger = (state.dangerMeter + 0.0085f).coerceAtMost(1f)
                    if (nextTime <= 0) {
                        triggerDefeat(
                            state.board, state.obstacles, state.movesLeft,
                            state.collectedPieceGoals, state.collectedObstacleGoals,
                            nextDanger, uiState.value.strings.timerExpiredMessage
                        )
                        break
                    } else if (nextDanger >= 1f) {
                        triggerDefeat(
                            state.board, state.obstacles, state.movesLeft,
                            state.collectedPieceGoals, state.collectedObstacleGoals,
                            1f, uiState.value.strings.dangerOverwhelmedMessage
                        )
                        break
                    } else {
                        activeLevel.value = state.copy(timeLeftSeconds = nextTime, dangerMeter = nextDanger)
                    }
                }
            }
        }
    }

    private fun stopLevelCoroutines() {
        hintTimerJob?.cancel()
        nightmareTimerJob?.cancel()
    }

    private fun newVfx(
        kind: VfxKind,
        row: Int,
        col: Int,
        pieceType: PieceType = PieceType.GOLDEN_CROWN
    ) = VfxEvent(
        id = vfxIdGen.getAndIncrement(),
        kind = kind,
        row = row,
        col = col,
        pieceType = pieceType
    )
}
