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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.engine.Match3Logic
import com.example.model.ActiveLevelState
import com.example.model.BoardPhase
import com.example.model.GridCoord
import com.example.model.PowerUpType
import com.example.ui.GameUiState
import com.example.ui.components.BackgroundMood
import com.example.ui.components.BoardVfxOverlay
import com.example.ui.components.KingMascotCanvas
import com.example.ui.components.KingMood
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
        levelState.phase == BoardPhase.VICTORY || levelState.comboCount >= 2 -> KingMood.CHEER
        levelState.movesLeft <= 4 && levelState.phase != BoardPhase.VICTORY -> KingMood.WORRIED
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
            mood = BackgroundMood.COURTYARD,
            graphicsQuality = uiState.settings.graphicsQuality
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top HUD Bar (King + Moves + Goals + Pause/Settings)
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = RoyalNavy.copy(alpha = 0.94f),
                border = BorderStroke(2.dp, colors.gold),
                shadowElevation = 10.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        KingMascotCanvas(
                            mood = kingMood,
                            modifier = Modifier.size(54.dp)
                        )

                        // Moves Counter Card
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (levelState.movesLeft <= 5) colors.crimsonDark else RoyalCobalt,
                            border = BorderStroke(1.5.dp, colors.goldBright)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = strings.moves,
                                    color = WarmIvory.copy(alpha = 0.85f),
                                    style = MaterialTheme.typography.labelSmall
                                )
                                Text(
                                    text = levelState.movesLeft.toString(),
                                    color = WarmIvory,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Level Goals Strip
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            level.goals.forEach { goal ->
                                val collected = levelState.collectedGoals[goal.pieceType] ?: 0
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
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        PieceArtwork(
                                            pieceType = goal.pieceType,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        if (remaining == 0) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = colors.emeraldTop,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        } else {
                                            Text(
                                                text = remaining.toString(),
                                                color = WarmIvory,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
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

                    Spacer(Modifier.height(8.dp))

                    // Level Title + Score + 3-Star Progress Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = strings.levelPrefix(level.number),
                            color = colors.goldBright,
                            style = MaterialTheme.typography.labelLarge
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "${strings.score}: ${levelState.score}",
                                color = WarmIvory,
                                style = MaterialTheme.typography.labelLarge
                            )
                            StarRatingRow(stars = currentStars, starSize = 16.dp)
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { scoreFraction },
                        color = colors.goldBright,
                        trackColor = RoyalMidnight,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(50))
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Active Power-Up Targeting Banner OR Combo Callout
            Box(
                modifier = Modifier
                    .height(34.dp)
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
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = strings.targetingPrompt(puName),
                                color = WarmIvory,
                                style = MaterialTheme.typography.labelLarge
                            )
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
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            // Dominant 8x8 Match-3 Board inside Gilded Frame (LTR grid coordinates internally)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Match3BoardGrid(
                        levelState = levelState,
                        graphicsQuality = uiState.settings.graphicsQuality,
                        onTileTapped = onTileTapped,
                        onSwipeSwap = onSwipeSwap
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Bottom 4 Power-Ups Bar
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = RoyalNavy.copy(alpha = 0.94f),
                border = BorderStroke(1.5.dp, colors.gold),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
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
private fun Match3BoardGrid(
    levelState: ActiveLevelState,
    graphicsQuality: com.example.model.GraphicsQuality,
    onTileTapped: (GridCoord) -> Unit,
    onSwipeSwap: (GridCoord, GridCoord) -> Unit
) {
    val colors = LocalRoyalColors.current
    val boardShape = RoundedCornerShape(20.dp)

    BoxWithConstraints(
        modifier = Modifier
            .widthIn(max = 460.dp)
            .aspectRatio(1f)
            .shadow(14.dp, boardShape)
            .clip(boardShape)
            .background(
                Brush.verticalGradient(listOf(colors.goldDeep, colors.gold, colors.goldDeep))
            )
            .padding(5.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(RoyalMidnight)
            .padding(4.dp)
    ) {
        val cellPx = constraints.maxWidth / Match3Logic.BOARD_SIZE.toFloat()
        var dragOrigin by remember { mutableStateOf<GridCoord?>(null) }
        var dragAccumX by remember { mutableStateOf(0f) }
        var dragAccumY by remember { mutableStateOf(0f) }
        var dragDispatched by remember { mutableStateOf(false) }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(levelState.phase, levelState.activePowerUp) {
                    if (levelState.phase != BoardPhase.IDLE || levelState.activePowerUp != null) return@pointerInput
                    detectDragGestures(
                        onDragStart = { offset ->
                            val c = (offset.x / (size.width / 8f)).toInt().coerceIn(0, 7)
                            val r = (offset.y / (size.height / 8f)).toInt().coerceIn(0, 7)
                            dragOrigin = GridCoord(r, c)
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
                            val threshold = (size.width / 8f) * 0.36f
                            if (abs(dragAccumX) > threshold || abs(dragAccumY) > threshold) {
                                val target = if (abs(dragAccumX) > abs(dragAccumY)) {
                                    GridCoord(origin.row, (origin.col + if (dragAccumX > 0) 1 else -1).coerceIn(0, 7))
                                } else {
                                    GridCoord((origin.row + if (dragAccumY > 0) 1 else -1).coerceIn(0, 7), origin.col)
                                }
                                if (target != origin) {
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
                for (r in 0 until Match3Logic.BOARD_SIZE) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        for (c in 0 until Match3Logic.BOARD_SIZE) {
                            val coord = GridCoord(r, c)
                            val piece = levelState.board[r][c]
                            val isSelected = levelState.selectedCell == coord
                            val slotColor = if ((r + c) % 2 == 0) colors.slotDark else colors.slotAlt
                            val targetingHighlight = levelState.activePowerUp != null && piece != null

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .padding(1.5.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(slotColor)
                                    .then(
                                        if (targetingHighlight) {
                                            Modifier.border(1.dp, colors.emeraldTop.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                                        } else Modifier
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
                                        isSelected = isSelected,
                                        graphicsQuality = graphicsQuality,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Particle, Lightning & Bomb VFX Layer
            BoardVfxOverlay(
                vfxEvents = levelState.vfxEvents,
                graphicsQuality = graphicsQuality,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
