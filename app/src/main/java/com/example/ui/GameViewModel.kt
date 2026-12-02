package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEffect
import com.example.audio.SoundEngine
import com.example.data.GameDataStore
import com.example.data.LevelCatalog
import com.example.engine.Match3Logic
import com.example.haptics.HapticController
import com.example.i18n.GameLanguage
import com.example.i18n.GameStrings
import com.example.i18n.stringsFor
import com.example.model.ActiveLevelState
import com.example.model.BoardPhase
import com.example.model.BoardPiece
import com.example.model.GameSettings
import com.example.model.GraphicsQuality
import com.example.model.GridCoord
import com.example.model.LevelDefinition
import com.example.model.PieceType
import com.example.model.PlayerProfile
import com.example.model.PowerUpType
import com.example.model.ScreenRoute
import com.example.model.SpecialType
import com.example.model.VfxEvent
import com.example.model.VfxKind
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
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
    val levelPreviewTarget: LevelDefinition? = null
) {
    val strings: GameStrings
        get() = stringsFor(settings.language)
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
    private val levelPreview = MutableStateFlow<LevelDefinition?>(null)

    private data class OverlayFlags(
        val showSettings: Boolean,
        val showPause: Boolean,
        val showExitConfirm: Boolean,
        val showRestartConfirm: Boolean,
        val levelPreview: LevelDefinition?
    )

    private val overlaysFlow = combine(
        showSettings,
        showPause,
        showExitConfirm,
        showRestartConfirm,
        levelPreview
    ) { settingsOpen, pauseOpen, exitOpen, restartOpen, preview ->
        OverlayFlags(settingsOpen, pauseOpen, exitOpen, restartOpen, preview)
    }

    val uiState: StateFlow<GameUiState> = combine(
        route,
        dataStore.profileFlow,
        dataStore.settingsFlow,
        activeLevel,
        overlaysFlow
    ) { currentRoute, profile, settings, levelState, overlays ->
        soundEngine.updateAudioConfig(
            master = settings.masterVolume,
            music = settings.musicVolume,
            sfx = settings.sfxVolume,
            musicOn = settings.musicEnabled,
            sfxOn = settings.sfxEnabled
        )
        haptics.enabled = settings.vibrationEnabled

        GameUiState(
            route = currentRoute,
            profile = profile,
            settings = settings,
            activeLevel = levelState,
            showSettingsDialog = overlays.showSettings,
            showPauseDialog = overlays.showPause,
            showExitConfirmDialog = overlays.showExitConfirm,
            showRestartConfirmDialog = overlays.showRestartConfirm,
            levelPreviewTarget = overlays.levelPreview
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = GameUiState()
    )

    fun onLifecycleResume() = soundEngine.onResume()
    fun onLifecyclePause() = soundEngine.onPause()

    override fun onCleared() {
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

    fun navigateToMainMenuDirect() {
        soundEngine.play(SoundEffect.PANEL_CLOSE)
        haptics.tap()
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

    fun startLevel(levelNumber: Int) {
        val level = LevelCatalog.levelByNumber(levelNumber)
        soundEngine.play(SoundEffect.LEVEL_SELECT)
        haptics.tap()
        levelPreview.value = null
        showPause.value = false
        showExitConfirm.value = false
        showRestartConfirm.value = false
        activeLevel.value = ActiveLevelState(
            level = level,
            board = Match3Logic.generateInitialBoard(),
            movesLeft = level.moves,
            score = 0,
            collectedGoals = level.goals.associate { it.pieceType to 0 },
            phase = BoardPhase.IDLE
        )
        route.value = ScreenRoute.GAMEPLAY
    }

    fun openSettings() {
        soundEngine.play(SoundEffect.PANEL_OPEN)
        haptics.tap()
        showSettings.value = true
    }

    fun closeSettings() {
        soundEngine.play(SoundEffect.PANEL_CLOSE)
        showSettings.value = false
    }

    fun openPause() {
        val cur = activeLevel.value ?: return
        if (cur.phase == BoardPhase.VICTORY || cur.phase == BoardPhase.DEFEAT) return
        soundEngine.play(SoundEffect.PANEL_OPEN)
        haptics.tap()
        showPause.value = true
    }

    fun closePause() {
        soundEngine.play(SoundEffect.PANEL_CLOSE)
        showPause.value = false
    }

    fun requestExitLevel() {
        val cur = activeLevel.value
        val usedMoves = cur != null && cur.movesLeft < cur.level.moves && cur.phase == BoardPhase.IDLE
        if (usedMoves) {
            soundEngine.play(SoundEffect.PANEL_OPEN)
            showExitConfirm.value = true
        } else {
            navigateToMainMenuDirect()
        }
    }

    fun dismissExitConfirm() {
        soundEngine.play(SoundEffect.PANEL_CLOSE)
        showExitConfirm.value = false
    }

    fun requestRestartLevel() {
        val cur = activeLevel.value ?: return
        if (cur.movesLeft < cur.level.moves && cur.phase == BoardPhase.IDLE) {
            soundEngine.play(SoundEffect.PANEL_OPEN)
            showRestartConfirm.value = true
        } else {
            startLevel(cur.level.number)
        }
    }

    fun dismissRestartConfirm() {
        soundEngine.play(SoundEffect.PANEL_CLOSE)
        showRestartConfirm.value = false
    }

    fun confirmRestartLevel() {
        val cur = activeLevel.value ?: return
        startLevel(cur.level.number)
    }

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
        viewModelScope.launch {
            dataStore.saveSettings(next)
        }
    }

    fun playSettingsToggleSfx() {
        soundEngine.play(SoundEffect.SETTINGS_TOGGLE)
        haptics.tap()
    }

    fun resetSettings() {
        soundEngine.play(SoundEffect.SETTINGS_TOGGLE)
        haptics.tap()
        viewModelScope.launch {
            dataStore.resetSettingsToDefaults()
        }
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
        activeLevel.value = state.copy(activePowerUp = nextPowerUp, selectedCell = null)
    }

    fun onTileTapped(coord: GridCoord) {
        val state = activeLevel.value ?: return
        if (state.phase != BoardPhase.IDLE) return

        // If power-up targeting is active, unleash it here!
        val powerUp = state.activePowerUp
        if (powerUp != null) {
            executePowerUpAt(powerUp, coord)
            return
        }

        val currentSel = state.selectedCell
        if (currentSel == null) {
            soundEngine.play(SoundEffect.PIECE_SELECT)
            haptics.tap()
            activeLevel.value = state.copy(selectedCell = coord)
        } else if (currentSel == coord) {
            soundEngine.play(SoundEffect.UI_CLICK)
            activeLevel.value = state.copy(selectedCell = null)
        } else if (Match3Logic.areAdjacent(currentSel, coord)) {
            attemptSwap(currentSel, coord)
        } else {
            soundEngine.play(SoundEffect.PIECE_SELECT)
            haptics.tap()
            activeLevel.value = state.copy(selectedCell = coord)
        }
    }

    fun onSwipeSwap(from: GridCoord, to: GridCoord) {
        val state = activeLevel.value ?: return
        if (state.phase != BoardPhase.IDLE) return
        if (state.activePowerUp != null) return
        if (Match3Logic.areAdjacent(from, to)) {
            attemptSwap(from, to)
        }
    }

    private fun executePowerUpAt(powerUp: PowerUpType, target: GridCoord) {
        val state = activeLevel.value ?: return
        val profile = uiState.value.profile
        val remaining = profile.powerUps[powerUp] ?: 0
        if (remaining <= 0) return

        val piece = state.board[target.row][target.col] ?: return

        viewModelScope.launch {
            val updatedPowerUps = profile.powerUps.toMutableMap()
            updatedPowerUps[powerUp] = (remaining - 1).coerceAtLeast(0)
            dataStore.saveProfile(profile.copy(powerUps = updatedPowerUps))

            activeLevel.value = state.copy(
                phase = BoardPhase.RESOLVING,
                activePowerUp = null,
                selectedCell = null
            )

            val initialCells = mutableSetOf<GridCoord>()
            val newVfx = mutableListOf<VfxEvent>()
            when (powerUp) {
                PowerUpType.ROYAL_HAMMER -> {
                    soundEngine.play(SoundEffect.POWERUP_HAMMER)
                    haptics.specialBlast()
                    initialCells.add(target)
                    newVfx.add(newVfx(VfxKind.SHATTER, target.row, target.col, piece.type))
                }
                PowerUpType.SIEGE_BOMB -> {
                    soundEngine.play(SoundEffect.POWERUP_BOMB)
                    haptics.specialBlast()
                    initialCells.addAll(Match3Logic.area3x3(target))
                    newVfx.add(newVfx(VfxKind.BOMB_BLAST, target.row, target.col, piece.type))
                }
                PowerUpType.LIGHTNING_SWORD -> {
                    soundEngine.play(SoundEffect.POWERUP_LIGHTNING)
                    haptics.specialBlast()
                    for (c in 0 until Match3Logic.BOARD_SIZE) initialCells.add(GridCoord(target.row, c))
                    for (r in 0 until Match3Logic.BOARD_SIZE) initialCells.add(GridCoord(r, target.col))
                    newVfx.add(newVfx(VfxKind.LIGHTNING_ROW, target.row, target.col, piece.type))
                    newVfx.add(newVfx(VfxKind.LIGHTNING_COL, target.row, target.col, piece.type))
                }
                PowerUpType.KINGS_SEAL -> {
                    soundEngine.play(SoundEffect.POWERUP_SEAL)
                    haptics.specialBlast()
                    for (r in 0 until Match3Logic.BOARD_SIZE) {
                        for (c in 0 until Match3Logic.BOARD_SIZE) {
                            if (state.board[r][c]?.type == piece.type) {
                                initialCells.add(GridCoord(r, c))
                            }
                        }
                    }
                    newVfx.add(newVfx(VfxKind.SEAL_SURGE, target.row, target.col, piece.type))
                }
            }

            resolveBoardWithClears(
                initialBoard = state.board,
                initialClearCells = initialCells,
                spawnedSpecials = emptyMap(),
                initialVfx = newVfx,
                spendMove = false
            )
        }
    }

    private fun attemptSwap(a: GridCoord, b: GridCoord) {
        val state = activeLevel.value ?: return
        viewModelScope.launch {
            activeLevel.value = state.copy(phase = BoardPhase.RESOLVING, selectedCell = null)

            val swappedBoard = Match3Logic.swapPieces(state.board, a, b)
            activeLevel.value = activeLevel.value?.copy(board = swappedBoard)
            soundEngine.play(SoundEffect.VALID_SWAP)
            delay(170L)

            val specialCombo = Match3Logic.resolveSpecialSwap(swappedBoard, a, b)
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
                    initialClearCells = specialCombo.clearedCells,
                    spawnedSpecials = emptyMap(),
                    initialVfx = comboVfx,
                    spendMove = true
                )
                return@launch
            }

            val analysis = Match3Logic.analyzeMatches(swappedBoard, setOf(a, b))
            if (analysis.allMatchedCells.isEmpty()) {
                // Invalid swap -> smoothly revert!
                soundEngine.play(SoundEffect.INVALID_SWAP)
                haptics.invalid()
                delay(80L)
                activeLevel.value = activeLevel.value?.copy(
                    board = state.board,
                    phase = BoardPhase.IDLE
                )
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
                initialClearCells = analysis.allMatchedCells,
                spawnedSpecials = spawned,
                initialVfx = emptyList(),
                spendMove = true
            )
        }
    }

    private suspend fun resolveBoardWithClears(
        initialBoard: List<List<BoardPiece?>>,
        initialClearCells: Set<GridCoord>,
        spawnedSpecials: Map<GridCoord, BoardPiece>,
        initialVfx: List<VfxEvent>,
        spendMove: Boolean
    ) {
        var currentState = activeLevel.value ?: return
        val strings = uiState.value.strings
        var workingBoard = initialBoard
        var movesLeft = if (spendMove) (currentState.movesLeft - 1).coerceAtLeast(0) else currentState.movesLeft
        var score = currentState.score
        val collected = currentState.collectedGoals.toMutableMap()

        var pendingClears = initialClearCells
        var pendingSpawns = spawnedSpecials
        var pendingVfx = initialVfx
        var cascadeWave = 0

        while (pendingClears.isNotEmpty()) {
            cascadeWave++
            val expanded = Match3Logic.expandSpecialChains(pendingClears, workingBoard)
            val allCleared = expanded.allCleared

            // Play appropriate match/special sound
            when {
                expanded.sealCoords.isNotEmpty() -> soundEngine.play(SoundEffect.POWERUP_SEAL)
                expanded.bombCenters.isNotEmpty() -> soundEngine.play(SoundEffect.POWERUP_BOMB)
                expanded.lightningRows.isNotEmpty() || expanded.lightningCols.isNotEmpty() ->
                    soundEngine.play(SoundEffect.POWERUP_LIGHTNING)
                cascadeWave > 1 -> soundEngine.play(
                    SoundEffect.CASCADE_COMBO,
                    pitchBoost = (1.0f + (cascadeWave - 1) * 0.08f)
                )
                allCleared.size >= 5 -> soundEngine.play(SoundEffect.MATCH_5)
                allCleared.size == 4 -> soundEngine.play(SoundEffect.MATCH_4)
                else -> soundEngine.play(SoundEffect.MATCH_3)
            }
            if (expanded.bombCenters.isNotEmpty() || expanded.sealCoords.isNotEmpty() ||
                expanded.lightningRows.isNotEmpty() || expanded.lightningCols.isNotEmpty()
            ) {
                haptics.specialBlast()
            } else {
                haptics.match()
            }

            val vfxBurst = mutableListOf<VfxEvent>()
            vfxBurst.addAll(pendingVfx)
            expanded.bombCenters.forEach { vfxBurst.add(newVfx(VfxKind.BOMB_BLAST, it.row, it.col)) }
            expanded.lightningRows.forEach { r -> vfxBurst.add(newVfx(VfxKind.LIGHTNING_ROW, r, 3)) }
            expanded.lightningCols.forEach { c -> vfxBurst.add(newVfx(VfxKind.LIGHTNING_COL, 3, c)) }
            expanded.sealCoords.forEach { vfxBurst.add(newVfx(VfxKind.SEAL_SURGE, it.row, it.col)) }

            val clearedGrid = workingBoard.map { it.toMutableList() }
            var waveScore = 0
            allCleared.forEach { coord ->
                val piece = workingBoard[coord.row][coord.col]
                if (piece != null) {
                    waveScore += 30 * cascadeWave
                    if (collected.containsKey(piece.type)) {
                        collected[piece.type] = (collected[piece.type] ?: 0) + 1
                    }
                    if (vfxBurst.size < 22) {
                        vfxBurst.add(newVfx(VfxKind.SHATTER, coord.row, coord.col, piece.type))
                    }
                }
                clearedGrid[coord.row][coord.col] = null
            }

            // Place any newly forged special pieces
            var specialCallout: String? = null
            pendingSpawns.forEach { (coord, specialPiece) ->
                clearedGrid[coord.row][coord.col] = specialPiece
                waveScore += 60
                specialCallout = when (specialPiece.special) {
                    SpecialType.LIGHTNING_H, SpecialType.LIGHTNING_V -> strings.specialCreatedCallout(strings.powerLightning)
                    SpecialType.SIEGE_BOMB -> strings.specialCreatedCallout(strings.powerBomb)
                    SpecialType.KINGS_SEAL -> strings.specialCreatedCallout(strings.powerSeal)
                    SpecialType.NONE -> null
                }
            }

            score += waveScore
            val callout = when {
                specialCallout != null -> specialCallout
                cascadeWave >= 2 -> strings.comboCallout(cascadeWave)
                else -> null
            }

            activeLevel.value = currentState.copy(
                board = clearedGrid,
                movesLeft = movesLeft,
                score = score,
                collectedGoals = collected.toMap(),
                comboCount = cascadeWave,
                bannerCallout = callout,
                vfxEvents = vfxBurst
            )
            delay(210L)

            // Apply gravity & refill
            val refilled = Match3Logic.applyGravityAndRefill(clearedGrid)
            soundEngine.play(SoundEffect.PIECE_LAND)
            workingBoard = refilled
            activeLevel.value = activeLevel.value?.copy(board = workingBoard)
            delay(210L)

            // Check cascades
            val nextAnalysis = Match3Logic.analyzeMatches(workingBoard)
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

        // Check dead board -> auto reshuffle!
        if (!Match3Logic.hasValidMoves(workingBoard)) {
            activeLevel.value = activeLevel.value?.copy(bannerCallout = strings.reshufflingNotice)
            delay(450L)
            workingBoard = Match3Logic.reshuffleBoard(workingBoard)
            soundEngine.play(SoundEffect.PANEL_OPEN)
            activeLevel.value = activeLevel.value?.copy(board = workingBoard)
        }

        // Check victory / defeat
        val level = currentState.level
        val allGoalsMet = level.goals.all { goal ->
            (collected[goal.pieceType] ?: 0) >= goal.targetCount
        }

        if (allGoalsMet) {
            val moveBonus = movesLeft * 120
            val finalScore = score + moveBonus
            val stars = when {
                finalScore >= level.starThresholds.third -> 3
                finalScore >= level.starThresholds.second -> 2
                else -> 1
            }
            val coinsEarned = level.coinReward + (stars * 20)
            val bonusPowerUp = if (stars >= 2) {
                PowerUpType.entries[(level.number) % PowerUpType.entries.size]
            } else null

            soundEngine.play(SoundEffect.VICTORY)
            haptics.victory()

            activeLevel.value = activeLevel.value?.copy(
                score = finalScore,
                movesLeft = movesLeft,
                collectedGoals = collected.toMap(),
                phase = BoardPhase.VICTORY,
                earnedStars = stars,
                coinsEarned = coinsEarned,
                bonusPowerUpEarned = bonusPowerUp,
                bannerCallout = null,
                vfxEvents = listOf(newVfx(VfxKind.COMBO_STARS, 3, 3))
            )
            persistVictory(level.number, finalScore, stars, coinsEarned, bonusPowerUp)
        } else if (movesLeft <= 0) {
            soundEngine.play(SoundEffect.DEFEAT)
            haptics.invalid()
            activeLevel.value = activeLevel.value?.copy(
                movesLeft = 0,
                collectedGoals = collected.toMap(),
                phase = BoardPhase.DEFEAT,
                bannerCallout = null
            )
        } else {
            activeLevel.value = activeLevel.value?.copy(
                phase = BoardPhase.IDLE,
                movesLeft = movesLeft,
                collectedGoals = collected.toMap(),
                comboCount = 0,
                bannerCallout = null,
                vfxEvents = emptyList()
            )
        }
    }

    private fun persistVictory(
        levelNumber: Int,
        finalScore: Int,
        stars: Int,
        coinsEarned: Int,
        bonusPowerUp: PowerUpType?
    ) {
        viewModelScope.launch {
            val current = uiState.value.profile
            val nextStars = current.levelStars.toMutableMap()
            nextStars[levelNumber] = maxOf(nextStars[levelNumber] ?: 0, stars)

            val nextScores = current.levelBestScores.toMutableMap()
            nextScores[levelNumber] = maxOf(nextScores[levelNumber] ?: 0, finalScore)

            val nextUnlocked = maxOf(
                current.highestUnlockedLevel,
                (levelNumber + 1).coerceAtMost(LevelCatalog.levels.size)
            )

            val nextPowerUps = current.powerUps.toMutableMap()
            if (bonusPowerUp != null) {
                nextPowerUps[bonusPowerUp] = (nextPowerUps[bonusPowerUp] ?: 0) + 1
            }

            dataStore.saveProfile(
                current.copy(
                    highestUnlockedLevel = nextUnlocked,
                    levelStars = nextStars,
                    levelBestScores = nextScores,
                    coins = current.coins + coinsEarned,
                    powerUps = nextPowerUps
                )
            )
        }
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
