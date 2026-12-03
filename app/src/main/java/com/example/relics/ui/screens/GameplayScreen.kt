package com.example.relics.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Pause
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.relics.engine.Match3Engine
import com.example.relics.model.BoardPhase
import com.example.relics.model.GridCoord
import com.example.relics.model.ObstacleGoalKind
import com.example.relics.model.PowerUpType
import com.example.relics.model.coordKey
import com.example.relics.ui.components.BoardVfxOverlay
import com.example.relics.ui.components.GoalBadgeIcon
import com.example.relics.ui.components.NightmareDangerBanner
import com.example.relics.ui.components.ObstacleOverlayArtwork
import com.example.relics.ui.components.PieceArtwork
import com.example.relics.ui.components.PowerUpSocketButton
import com.example.relics.ui.components.RoyalAnimatedBackground
import com.example.relics.ui.components.RoyalCircleIconButton
import com.example.relics.ui.components.StarRatingRow
import com.example.relics.ui.theme.RoyalColors
import com.example.relics.viewmodel.GameViewModel
import kotlin.math.abs

@Composable
fun GameplayScreen(vm: GameViewModel) {
    val active by vm.activeLevel.collectAsStateWithLifecycle()
    val profile by vm.profile.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val strings by vm.strings.collectAsStateWithLifecycle()
    val isEditorPlaytest by vm.isEditorPlaytest.collectAsStateWithLifecycle()

    val state = active ?: return

    BackHandler {
        if (state.phase != BoardPhase.VICTORY && state.phase != BoardPhase.DEFEAT) {
            vm.openPause()
        }
    }

    val level = state.level
    val shakeOffset = if (settings.reduceMotion) 0f else state.trauma * state.trauma * 10f
    val (s1, s2, s3) = level.starThresholds
    val liveStars = when {
        state.score >= s3 -> 3
        state.score >= s2 -> 2
        state.score >= s1 -> 1
        else -> 0
    }
    val scoreProgress = (state.score.toFloat() / s3.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val portalOutKeys = remember(level.number) {
        level.portals.values.map { coordKey(it.row, it.col) }.toSet()
    }
    val chestDropKeys = remember(level.number) { level.chestDropCoords.toSet() }

    RoyalAnimatedBackground(
        graphicsQuality = settings.graphicsQuality,
        reduceMotion = settings.reduceMotion
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isEditorPlaytest) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = RoyalColors.Amethyst.copy(alpha = 0.28f),
                        border = BorderStroke(1.dp, RoyalColors.Amethyst)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.editorPlaytestBanner,
                                style = MaterialTheme.typography.labelMedium,
                                color = RoyalColors.Cream,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { vm.exitPlaytestToEditor() }
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                    .padding(horizontal = 10.dp)
                                    .testTag("gameplay_return_editor_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = strings.editorReturnButton,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = RoyalColors.GoldBright
                                )
                            }
                        }
                    }
                }
                // Top HUD
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RoyalCircleIconButton(
                        icon = Icons.Filled.Pause,
                        contentDescription = strings.pause,
                        onClick = { vm.openPause() },
                        testTag = "gameplay_pause_button"
                    )

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${strings.levelPrefix(level.number)} • ${strings.levelName(level.number)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = RoyalColors.Cream,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StarRatingRow(stars = liveStars, starSize = 15.dp)
                            Text(
                                text = "${strings.score}: ${state.score}",
                                style = MaterialTheme.typography.labelLarge,
                                color = RoyalColors.GoldBright
                            )
                        }
                        Spacer(Modifier.height(3.dp))
                        LinearProgressIndicator(
                            progress = { scoreProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = RoyalColors.Gold,
                            trackColor = RoyalColors.NavyElevated
                        )
                    }

                    // Moves Pill
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (state.movesLeft <= 5) RoyalColors.CrimsonDeep else RoyalColors.NavyCard,
                        border = BorderStroke(
                            1.5.dp,
                            if (state.movesLeft <= 5) RoyalColors.Crimson else RoyalColors.Gold
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = state.movesLeft.toString(),
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = if (state.movesLeft <= 5) RoyalColors.Crimson else RoyalColors.GoldBright
                            )
                            Text(
                                text = strings.moves,
                                style = MaterialTheme.typography.labelSmall,
                                color = RoyalColors.CreamMuted
                            )
                        }
                    }
                }

                // Combo Fever + Nightmare Banner
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = if (state.feverActive) RoyalColors.GoldBright else RoyalColors.Cyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (state.feverActive) strings.feverCallout else strings.comboMeterLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (state.feverActive) RoyalColors.GoldBright else RoyalColors.Cyan
                    )
                    LinearProgressIndicator(
                        progress = { state.comboFever.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = if (state.feverActive) RoyalColors.GoldBright else RoyalColors.Amethyst,
                        trackColor = RoyalColors.NavyElevated
                    )
                }

                level.nightmareScenario?.let { scenario ->
                    NightmareDangerBanner(
                        scenario = scenario,
                        dangerMeter = state.dangerMeter,
                        timeLeftSeconds = state.timeLeftSeconds,
                        strings = strings
                    )
                }

                // Goals Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(RoyalColors.NavyCard.copy(alpha = 0.85f))
                        .border(1.dp, RoyalColors.Gold.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    level.goals.forEach { goal ->
                        val progress = when {
                            goal.pieceType != null -> state.collectedPieceGoals[goal.pieceType] ?: 0
                            goal.obstacleKind == ObstacleGoalKind.SCORE -> state.score
                            goal.obstacleKind != null -> state.collectedObstacleGoals[goal.obstacleKind] ?: 0
                            else -> 0
                        }
                        val done = progress >= goal.targetCount
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            GoalBadgeIcon(goal = goal)
                            Text(
                                text = if (done) "✓" else "$progress/${goal.targetCount}",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = if (done) RoyalColors.Emerald else RoyalColors.Cream
                            )
                        }
                    }
                }

                // Active targeting or Callout Banner
                AnimatedVisibility(
                    visible = state.activePowerUp != null || !state.bannerCallout.isNullOrBlank(),
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    val activePu = state.activePowerUp
                    val isTargeting = activePu != null
                    val label = if (activePu != null) {
                        val puName = when (activePu) {
                            PowerUpType.ROYAL_HAMMER -> strings.powerHammer
                            PowerUpType.SIEGE_BOMB -> strings.powerBomb
                            PowerUpType.LIGHTNING_SWORD -> strings.powerLightning
                            PowerUpType.KINGS_SEAL -> strings.powerSeal
                        }
                        strings.targetingPrompt(puName)
                    } else {
                        state.bannerCallout.orEmpty()
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = if (isTargeting) RoyalColors.Amber.copy(alpha = 0.25f) else RoyalColors.Amethyst.copy(alpha = 0.3f),
                        border = BorderStroke(1.dp, if (isTargeting) RoyalColors.Amber else RoyalColors.Gold)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = RoyalColors.Cream,
                                modifier = Modifier.weight(1f)
                            )
                            if (activePu != null) {
                                Text(
                                    text = strings.cancelTargeting,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = RoyalColors.GoldBright,
                                    modifier = Modifier
                                        .clickable { vm.togglePowerUpSelection(activePu) }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                        .testTag("cancel_targeting_button")
                                )
                            }
                        }
                    }
                }

                // Match-3 Board Area (strictly LTR coordinates regardless of Arabic RTL)
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .graphicsLayer {
                            if (shakeOffset > 0.2f) {
                                translationX = if ((state.vfxEvents.size % 2) == 0) shakeOffset else -shakeOffset
                                translationY = shakeOffset * 0.5f
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    val boardAvailW = maxWidth - 8.dp
                    val boardAvailH = maxHeight - 8.dp
                    val rawCellW = boardAvailW / level.cols
                    val rawCellH = boardAvailH / level.rows
                    val cellSize = min(rawCellW, rawCellH).coerceAtMost(58.dp)
                    val totalW = cellSize * level.cols
                    val totalH = cellSize * level.rows
                    val cellPx = with(LocalDensity.current) { cellSize.toPx() }

                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Box(
                            modifier = Modifier
                                .size(totalW, totalH)
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(RoyalColors.NavyOverlay.copy(alpha = 0.72f), RoyalColors.NavySurface.copy(alpha = 0.8f))
                                    )
                                )
                                .border(1.5.dp, RoyalColors.Gold.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                        ) {
                            Column(modifier = Modifier.fillMaxSize()) {
                                for (r in 0 until level.rows) {
                                    Row(modifier = Modifier.fillMaxWidth()) {
                                        for (c in 0 until level.cols) {
                                            val inside = Match3Engine.isInsideMask(level.cellMask, r, c)
                                            val coord = GridCoord(r, c)
                                            val key = coordKey(r, c)
                                            val piece = state.board.getOrNull(r)?.getOrNull(c)
                                            val obstacle = state.obstacles.getOrNull(r)?.getOrNull(c)
                                                ?: com.example.relics.model.ObstacleType.NONE
                                            val isSelected = state.selectedCell == coord
                                            val isHinted = state.hintPair?.let { it.a == coord || it.b == coord } == true
                                            val isExploding = key in state.explodingCells
                                            val isPortalIn = level.portals.containsKey(key)
                                            val isPortalOut = key in portalOutKeys
                                            val isChestDrop = key in chestDropKeys

                                            if (!inside) {
                                                Spacer(modifier = Modifier.size(cellSize))
                                            } else {
                                                val tileBg = if ((r + c) % 2 == 0) {
                                                    RoyalColors.NavyElevated.copy(alpha = 0.78f)
                                                } else {
                                                    RoyalColors.NavyCard.copy(alpha = 0.9f)
                                                }
                                                val tileBorder = when {
                                                    isSelected -> RoyalColors.GoldBright
                                                    isHinted -> RoyalColors.Emerald
                                                    isPortalIn || isPortalOut -> RoyalColors.Cyan
                                                    isChestDrop -> RoyalColors.Gold
                                                    else -> RoyalColors.NavyDeep.copy(alpha = 0.7f)
                                                }

                                                var swipeHandled by remember(r, c) { mutableStateOf(false) }

                                                Box(
                                                    modifier = Modifier
                                                        .size(cellSize)
                                                        .padding(1.5.dp)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(tileBg)
                                                        .border(
                                                            width = if (isSelected || isHinted) 2.dp else 1.dp,
                                                            color = tileBorder,
                                                            shape = RoundedCornerShape(8.dp)
                                                        )
                                                        .clickable(enabled = state.phase == BoardPhase.IDLE) {
                                                            vm.onTileTapped(coord)
                                                        }
                                                        .pointerInput(r, c, state.phase, state.activePowerUp) {
                                                            if (state.phase != BoardPhase.IDLE || state.activePowerUp != null) return@pointerInput
                                                            var accX = 0f
                                                            var accY = 0f
                                                            detectDragGestures(
                                                                onDragStart = {
                                                                    accX = 0f
                                                                    accY = 0f
                                                                    swipeHandled = false
                                                                },
                                                                onDrag = { change, dragAmount ->
                                                                    if (swipeHandled) return@detectDragGestures
                                                                    change.consume()
                                                                    accX += dragAmount.x
                                                                    accY += dragAmount.y
                                                                    val threshold = cellPx * 0.34f
                                                                    if (abs(accX) >= threshold || abs(accY) >= threshold) {
                                                                        swipeHandled = true
                                                                        val target = if (abs(accX) > abs(accY)) {
                                                                            GridCoord(r, c + if (accX > 0) 1 else -1)
                                                                        } else {
                                                                            GridCoord(r + if (accY > 0) 1 else -1, c)
                                                                        }
                                                                        if (Match3Engine.isInsideMask(level.cellMask, target.row, target.col)) {
                                                                            vm.onSwipeSwap(coord, target)
                                                                        }
                                                                    }
                                                                }
                                                            )
                                                        }
                                                        .testTag("board_cell_${r}_${c}"),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    if (piece != null) {
                                                        PieceArtwork(
                                                            piece = piece,
                                                            isSelected = isSelected,
                                                            isHinted = isHinted,
                                                            isExploding = isExploding,
                                                            modifier = Modifier.fillMaxSize(0.9f)
                                                        )
                                                    }
                                                    ObstacleOverlayArtwork(
                                                        obstacle = obstacle,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                    if (isPortalIn || isPortalOut) {
                                                        Icon(
                                                            imageVector = if (isPortalIn) Icons.Filled.ArrowDownward else Icons.Filled.ArrowUpward,
                                                            contentDescription = null,
                                                            tint = RoyalColors.Cyan.copy(alpha = 0.85f),
                                                            modifier = Modifier
                                                                .align(Alignment.BottomEnd)
                                                                .size(11.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            if (settings.graphicsQuality != com.example.relics.model.GraphicsQuality.LOW && state.vfxEvents.isNotEmpty()) {
                                BoardVfxOverlay(
                                    vfxEvents = state.vfxEvents,
                                    rows = level.rows,
                                    cols = level.cols,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }

                // Bottom Power-Ups Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PowerUpType.ALL.forEach { pu ->
                        val label = when (pu) {
                            PowerUpType.ROYAL_HAMMER -> strings.powerHammer
                            PowerUpType.SIEGE_BOMB -> strings.powerBomb
                            PowerUpType.LIGHTNING_SWORD -> strings.powerLightning
                            PowerUpType.KINGS_SEAL -> strings.powerSeal
                        }
                        PowerUpSocketButton(
                            powerUp = pu,
                            label = label,
                            count = profile.powerUps[pu] ?: 0,
                            selected = state.activePowerUp == pu,
                            onClick = { vm.togglePowerUpSelection(pu) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}
