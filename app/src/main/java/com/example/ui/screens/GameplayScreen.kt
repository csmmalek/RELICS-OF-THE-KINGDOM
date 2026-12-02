package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardDoubleArrowDown
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.example.engine.Match3Logic
import com.example.model.ActiveLevelState
import com.example.model.BoardPhase
import com.example.model.GravityDirection
import com.example.model.GraphicsQuality
import com.example.model.GridCoord
import com.example.model.ObstacleGoalKind
import com.example.model.PowerUpType
import com.example.ui.GameUiState
import com.example.ui.components.BackgroundMood
import com.example.ui.components.BoardVfxOverlay
import com.example.ui.components.KingMascotCanvas
import com.example.ui.components.KingMood
import com.example.ui.components.NightmareDangerBanner
import com.example.ui.components.ObstacleGoalBadgeIcon
import com.example.ui.components.ObstacleOverlayArtwork
import com.example.ui.components.PieceArtwork
import com.example.ui.components.PowerUpSocketButton
import com.example.ui.components.RoyalAnimatedBackground
import com.example.ui.components.RoyalCircleIconButton
import com.example.ui.components.StarRatingRow
import com.example.ui.theme.LocalRoyalColors
import com.example.ui.theme.RoyalCobalt
import com.example.ui.theme.RoyalMidnight
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.WarmIvory
import kotlin.math.abs

@Composable
fun GameplayScreen(
    uiState: GameUiState,
    levelState: ActiveLevelState,
    onTileTapped: (GridCoord) -> Unit,
    onSwipeSwap: (GridCoord, GridCoord) -> Unit,
    onSelectPowerUp: (PowerUpType) -> Unit,
    onPause: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val strings = uiState.strings
    val colors = LocalRoyalColors.current
    val level = levelState.level

    val kingMood = when {
        levelState.phase == BoardPhase.VICTORY || levelState.comboCount >= 2 || levelState.feverActive -> KingMood.CHEER
        (level.isNightmare && levelState.dangerMeter >= 0.65f) ||
            (levelState.movesLeft <= 4 && levelState.phase != BoardPhase.VICTORY) -> KingMood.WORRIED
        else -> KingMood.HAPPY
    }

    val currentStars = when {
        levelState.score >= level.starThresholds.third -> 3
        levelState.score >= level.starThresholds.second -> 2
        levelState.score >= level.starThresholds.first -> 1
        else -> 0
    }
    val scoreFraction = (levelState.score.toFloat() / level.starThresholds.third.toFloat()).coerceIn(0f, 1f)

    Box(modifier = Modifier.fillMaxSize()) {
        RoyalAnimatedBackground(
            mood = if (level.isNightmare) BackgroundMood.NIGHTMARE else BackgroundMood.COURTYARD,
            graphicsQuality = uiState.settings.graphicsQuality
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top HUD Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = RoyalNavy.copy(alpha = 0.94f),
                border = BorderStroke(2.dp, colors.gold),
                shadowElevation = 10.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        KingMascotCanvas(mood = kingMood, modifier = Modifier.size(50.dp))

                        // Moves Card
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (levelState.movesLeft <= 5) colors.crimsonDark else RoyalCobalt,
                            border = BorderStroke(1.5.dp, colors.goldBright)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = strings.moves,
                                    color = WarmIvory.copy(alpha = 0.85f),
                                    style = MaterialTheme.typography.labelSmall
                                )
                                Text(
                                    text = levelState.movesLeft.toString(),
                                    color = WarmIvory,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Goals Strip (Pieces + Obstacles + Chests + Score)
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            level.goals.forEach { goal ->
                                val collected = when {
                                    goal.pieceType != null -> levelState.collectedPieceGoals[goal.pieceType] ?: 0
                                    goal.obstacleKind == ObstacleGoalKind.SCORE -> levelState.score
                                    goal.obstacleKind != null -> levelState.collectedObstacleGoals[goal.obstacleKind] ?: 0
                                    else -> 0
                                }
                                val remaining = (goal.targetCount - collected).coerceAtLeast(0)
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = RoyalCobalt,
                                    border = BorderStroke(
                                        1.dp,
                                        if (remaining == 0) colors.emeraldTop else colors.gold.copy(alpha = 0.55f)
                                    )
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                                    ) {
                                        if (goal.pieceType != null) {
                                            PieceArtwork(
                                                pieceType = goal.pieceType,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        } else if (goal.obstacleKind != null) {
                                            ObstacleGoalBadgeIcon(
                                                kind = goal.obstacleKind,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                        if (remaining == 0) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = colors.emeraldTop,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        } else {
                                            Text(
                                                text = remaining.toString(),
                                                color = WarmIvory,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            RoyalCircleIconButton(
                                icon = Icons.Rounded.Pause,
                                contentDescription = strings.pause,
                                onClick = onPause,
                                size = 40.dp,
                                testTag = "game_pause_button"
                            )
                            RoyalCircleIconButton(
                                icon = Icons.Rounded.Settings,
                                contentDescription = strings.settings,
                                onClick = onOpenSettings,
                                size = 40.dp,
                                testTag = "game_settings_button"
                            )
                        }
                    }

                    Spacer(Modifier.height(6.dp))

                    // Level Title + Shape/Gravity + Score & Stars + Combo Fever bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val gravityTag = if (level.gravityDirection != GravityDirection.DOWN) {
                            " • ${strings.gravityName(level.gravityDirection)}"
                        } else ""
                        Text(
                            text = "${strings.levelPrefix(level.number)}$gravityTag",
                            color = colors.goldBright,
                            style = MaterialTheme.typography.labelMedium
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "${strings.score}: ${levelState.score}",
                                color = WarmIvory,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                            StarRatingRow(stars = currentStars, starSize = 15.dp)
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LinearProgressIndicator(
                            progress = { scoreFraction },
                            color = colors.goldBright,
                            trackColor = RoyalMidnight,
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(RoundedCornerShape(50))
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.weight(0.65f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = strings.comboMeterLabel,
                                tint = if (levelState.feverActive) colors.emeraldTop else colors.goldBright,
                                modifier = Modifier.size(14.dp)
                            )
                            LinearProgressIndicator(
                                progress = { levelState.comboFever.coerceIn(0f, 1f) },
                                color = if (levelState.feverActive) colors.emeraldTop else Color(0xFFFF8F00),
                                trackColor = RoyalMidnight,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                        }
                    }
                }
            }

            // King's Nightmare Danger & Timer Banner
            val scenario = level.nightmareScenario
            if (scenario != null) {
                Spacer(Modifier.height(6.dp))
                NightmareDangerBanner(
                    scenario = scenario,
                    scenarioTitle = strings.nightmareTitle(scenario),
                    dangerLabel = strings.nightmareDangerLabel,
                    dangerFraction = levelState.dangerMeter,
                    timeLeftSeconds = levelState.timeLeftSeconds ?: 0,
                    modifier = Modifier.widthIn(max = 560.dp)
                )
            }

            Spacer(Modifier.height(6.dp))

            // Active Power-Up Targeting Banner OR Combo Callout
            Box(
                modifier = Modifier
                    .height(30.dp)
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                contentAlignment = Alignment.Center
            ) {
                val activePu = levelState.activePowerUp
                if (activePu != null) {
                    val puName = when (activePu) {
                        PowerUpType.ROYAL_HAMMER -> strings.powerHammer
                        PowerUpType.SIEGE_BOMB -> strings.powerBomb
                        PowerUpType.LIGHTNING_SWORD -> strings.powerLightning
                        PowerUpType.KINGS_SEAL -> strings.powerSeal
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = colors.emeraldDark,
                        border = BorderStroke(1.5.dp, colors.emeraldTop)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 3.dp)
                        ) {
                            Text(text = strings.targetingPrompt(puName), color = WarmIvory, style = MaterialTheme.typography.labelLarge)
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = strings.cancelTargeting,
                                tint = WarmIvory,
                                modifier = Modifier
                                    .size(18.dp)
                                    .clickable { onSelectPowerUp(activePu) }
                            )
                        }
                    }
                } else {
                    androidx.compose.animation.AnimatedVisibility(
                        visible = levelState.bannerCallout != null,
                        enter = fadeIn() + scaleIn(),
                        exit = fadeOut() + scaleOut()
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = colors.goldDeep,
                            border = BorderStroke(1.5.dp, colors.goldBright)
                        ) {
                            Text(
                                text = levelState.bannerCallout.orEmpty(),
                                color = WarmIvory,
                                style = MaterialTheme.typography.labelLarge,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            // Variable-Shape Match-3 Board (strict LTR grid coordinates internally)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Match3VariableBoardGrid(
                        levelState = levelState,
                        graphicsQuality = uiState.settings.graphicsQuality,
                        onTileTapped = onTileTapped,
                        onSwipeSwap = onSwipeSwap
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Bottom 4 Power-Ups Dock
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = RoyalNavy.copy(alpha = 0.94f),
                border = BorderStroke(1.5.dp, colors.gold),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PowerUpSocketButton(
                        powerUpType = PowerUpType.ROYAL_HAMMER,
                        count = uiState.profile.powerUps[PowerUpType.ROYAL_HAMMER] ?: 0,
                        isActive = levelState.activePowerUp == PowerUpType.ROYAL_HAMMER,
                        label = strings.powerHammer,
                        onClick = { onSelectPowerUp(PowerUpType.ROYAL_HAMMER) },
                        testTag = "powerup_hammer"
                    )
                    PowerUpSocketButton(
                        powerUpType = PowerUpType.SIEGE_BOMB,
                        count = uiState.profile.powerUps[PowerUpType.SIEGE_BOMB] ?: 0,
                        isActive = levelState.activePowerUp == PowerUpType.SIEGE_BOMB,
                        label = strings.powerBomb,
                        onClick = { onSelectPowerUp(PowerUpType.SIEGE_BOMB) },
                        testTag = "powerup_bomb"
                    )
                    PowerUpSocketButton(
                        powerUpType = PowerUpType.LIGHTNING_SWORD,
                        count = uiState.profile.powerUps[PowerUpType.LIGHTNING_SWORD] ?: 0,
                        isActive = levelState.activePowerUp == PowerUpType.LIGHTNING_SWORD,
                        label = strings.powerLightning,
                        onClick = { onSelectPowerUp(PowerUpType.LIGHTNING_SWORD) },
                        testTag = "powerup_lightning"
                    )
                    PowerUpSocketButton(
                        powerUpType = PowerUpType.KINGS_SEAL,
                        count = uiState.profile.powerUps[PowerUpType.KINGS_SEAL] ?: 0,
                        isActive = levelState.activePowerUp == PowerUpType.KINGS_SEAL,
                        label = strings.powerSeal,
                        onClick = { onSelectPowerUp(PowerUpType.KINGS_SEAL) },
                        testTag = "powerup_seal"
                    )
                }
            }
        }
    }
}

@Composable
private fun Match3VariableBoardGrid(
    levelState: ActiveLevelState,
    graphicsQuality: GraphicsQuality,
    onTileTapped: (GridCoord) -> Unit,
    onSwipeSwap: (GridCoord, GridCoord) -> Unit
) {
    val colors = LocalRoyalColors.current
    val level = levelState.level
    val rows = level.rows
    val cols = level.cols
    val mask = level.cellMask
    val portalEntries = level.portals.keys
    val portalExits = level.portals.values.toSet()

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 520.dp),
        contentAlignment = Alignment.Center
    ) {
        val innerPad = 14.dp
        val tileSizeDp = min((maxWidth - innerPad * 2) / cols, (maxHeight - innerPad * 2) / rows)
        val gridWidthDp = tileSizeDp * cols
        val gridHeightDp = tileSizeDp * rows
        val tileSizePx = with(LocalDensity.current) { tileSizeDp.toPx() }

        var dragOrigin by remember(level.number) { mutableStateOf<GridCoord?>(null) }
        var dragAccumX by remember { mutableStateOf(0f) }
        var dragAccumY by remember { mutableStateOf(0f) }
        var dragDispatched by remember { mutableStateOf(false) }

        val frameShape = RoundedCornerShape(18.dp)
        Box(
            modifier = Modifier
                .shadow(14.dp, frameShape)
                .clip(frameShape)
                .background(Brush.verticalGradient(listOf(colors.goldDeep, colors.gold, colors.goldDeep)))
                .padding(4.dp)
                .clip(RoundedCornerShape(15.dp))
                .background(RoyalMidnight.copy(alpha = 0.88f))
                .padding(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(gridWidthDp)
                    .height(gridHeightDp)
                    .pointerInput(levelState.phase, levelState.activePowerUp, rows, cols, tileSizePx) {
                        if (levelState.phase != BoardPhase.IDLE || levelState.activePowerUp != null) return@pointerInput
                        detectDragGestures(
                            onDragStart = { offset ->
                                val c = (offset.x / tileSizePx).toInt().coerceIn(0, cols - 1)
                                val r = (offset.y / tileSizePx).toInt().coerceIn(0, rows - 1)
                                dragOrigin = if (Match3Logic.isInsideMask(mask, r, c)) GridCoord(r, c) else null
                                dragAccumX = 0f
                                dragAccumY = 0f
                                dragDispatched = false
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                if (dragDispatched) return@detectDragGestures
                                val origin = dragOrigin ?: return@detectDragGestures
                                dragAccumX += dragAmount.x
                                dragAccumY += dragAmount.y
                                val threshold = tileSizePx * 0.34f
                                if (abs(dragAccumX) > threshold || abs(dragAccumY) > threshold) {
                                    val target = if (abs(dragAccumX) > abs(dragAccumY)) {
                                        GridCoord(origin.row, (origin.col + if (dragAccumX > 0) 1 else -1).coerceIn(0, cols - 1))
                                    } else {
                                        GridCoord((origin.row + if (dragAccumY > 0) 1 else -1).coerceIn(0, rows - 1), origin.col)
                                    }
                                    if (target != origin && Match3Logic.isInsideMask(mask, target.row, target.col)) {
                                        dragDispatched = true
                                        onSwipeSwap(origin, target)
                                    }
                                }
                            },
                            onDragEnd = { dragOrigin = null; dragDispatched = false },
                            onDragCancel = { dragOrigin = null; dragDispatched = false }
                        )
                    }
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    for (r in 0 until rows) {
                        Row(modifier = Modifier.fillMaxWidth().height(tileSizeDp)) {
                            for (c in 0 until cols) {
                                val coord = GridCoord(r, c)
                                val activeCell = Match3Logic.isInsideMask(mask, r, c)
                                if (!activeCell) {
                                    Box(modifier = Modifier.size(tileSizeDp))
                                    continue
                                }

                                val piece = levelState.board[r][c]
                                val obstacle = levelState.obstacles[r][c]
                                val isSelected = levelState.selectedCell == coord
                                val isHinted = levelState.hintPair?.let { it.a == coord || it.b == coord } == true
                                val isPortalIn = coord in portalEntries
                                val isPortalOut = coord in portalExits
                                val isChestDrop = coord in level.chestDropCoords
                                val slotColor = if ((r + c) % 2 == 0) colors.slotDark else colors.slotAlt
                                val targetingHighlight = levelState.activePowerUp != null

                                val borderCol = when {
                                    targetingHighlight -> colors.emeraldTop.copy(alpha = 0.55f)
                                    isPortalIn -> Color(0xFF26E8FF)
                                    isPortalOut -> Color(0xFFCF7BFF)
                                    isChestDrop -> colors.goldBright
                                    else -> colors.gold.copy(alpha = 0.14f)
                                }

                                Box(
                                    modifier = Modifier
                                        .size(tileSizeDp)
                                        .padding(1.5.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(slotColor)
                                        .border(
                                            width = if (isPortalIn || isPortalOut || isChestDrop || targetingHighlight) 1.5.dp else 0.7.dp,
                                            color = borderCol,
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .clickable(enabled = levelState.phase == BoardPhase.IDLE) {
                                            onTileTapped(coord)
                                        }
                                        .testTag("board_cell_${r}_${c}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (piece != null) {
                                        PieceArtwork(
                                            pieceType = piece.type,
                                            specialType = piece.special,
                                            isChest = piece.isChest,
                                            isSelected = isSelected,
                                            isHinted = isHinted,
                                            graphicsQuality = graphicsQuality,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(2.dp)
                                        )
                                    }

                                    ObstacleOverlayArtwork(
                                        obstacleType = obstacle,
                                        modifier = Modifier.fillMaxSize()
                                    )

                                    if (isChestDrop) {
                                        Icon(
                                            imageVector = Icons.Rounded.KeyboardDoubleArrowDown,
                                            contentDescription = null,
                                            tint = colors.goldBright.copy(alpha = 0.85f),
                                            modifier = Modifier
                                                .align(Alignment.BottomCenter)
                                                .size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                BoardVfxOverlay(
                    vfxEvents = levelState.vfxEvents,
                    rows = rows,
                    cols = cols,
                    graphicsQuality = graphicsQuality,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
