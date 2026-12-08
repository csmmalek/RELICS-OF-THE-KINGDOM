package com.example.relics.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.zIndex
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.relics.engine.Match3Engine
import com.example.relics.model.BoardPhase
import com.example.relics.model.BoardPiece
import com.example.relics.model.GravityDirection
import com.example.relics.model.GridCoord
import com.example.relics.model.ObstacleGoalKind
import com.example.relics.model.ObstacleType
import com.example.relics.model.PowerUpType
import com.example.relics.model.SpecialType
import com.example.relics.model.coordKey
import com.example.relics.ui.components.BoardVfxOverlay
import com.example.relics.ui.components.GoalBadgeIcon
import com.example.relics.ui.components.KingMascotBadge
import com.example.relics.ui.components.NightmareDangerBanner
import com.example.relics.ui.components.ObstacleOverlayArtwork
import com.example.relics.ui.components.PieceArtwork
import com.example.relics.ui.components.PortalBeaconArtwork
import com.example.relics.ui.components.PowerUpSocketButton
import com.example.relics.ui.components.RescueArenaCanvas
import com.example.relics.ui.components.RoyalAnimatedBackground
import com.example.relics.ui.components.RoyalCircleIconButton
import com.example.relics.ui.components.StarRatingRow
import com.example.relics.ui.theme.RoyalColors
import com.example.relics.viewmodel.GameViewModel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.example.relics.model.LevelGoal
import com.example.relics.model.VfxKind
import kotlinx.coroutines.delay

private data class AnimatedPiecePlacement(
    val piece: BoardPiece,
    val row: Int,
    val col: Int
)

private data class FlyingGoalToken(
    val id: Long,
    val goal: LevelGoal,
    val startRoot: Offset,
    val ctrlRoot: Offset,
    val endRoot: Offset,
    val completedAfter: Boolean,
    val startMs: Long
)

private fun goalLookupKey(goal: LevelGoal): String = when {
    goal.pieceType != null -> "P_${goal.pieceType.name}"
    goal.obstacleKind != null -> "O_${goal.obstacleKind.name}"
    else -> "G_${goal.hashCode()}"
}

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

    val piecePlacements = remember(state.board, level.rows, level.cols, level.cellMask) {
        buildList {
            for (r in 0 until level.rows) {
                for (c in 0 until level.cols) {
                    val piece = state.board.getOrNull(r)?.getOrNull(c)
                    if (piece != null && Match3Engine.isInsideMask(level.cellMask, r, c)) {
                        add(AnimatedPiecePlacement(piece, r, c))
                    }
                }
            }
        }
    }

    val feverGlowAlpha: Float
    if (state.feverActive && !settings.reduceMotion) {
        val feverTrans = rememberInfiniteTransition(label = "feverGlow")
        val anim by feverTrans.animateFloat(
            initialValue = 0.45f,
            targetValue = 0.95f,
            animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse),
            label = "alpha"
        )
        feverGlowAlpha = anim
    } else {
        feverGlowAlpha = if (state.feverActive) 0.8f else 0.45f
    }

    val bgContext = androidx.compose.ui.platform.LocalContext.current
    LaunchedEffect(level.number) {
        // تنزيل مسبق للخلفية التالية قبل الوصول لها بـ 3 مراحل
        com.example.relics.data.CloudBackgrounds.prefetch(
            bgContext, com.example.relics.data.CloudBackgrounds.indexForLevel(level.number + 3)
        )
    }
    val goalPositions = remember(level.number) { mutableStateMapOf<String, Offset>() }
    val flyingGoals = remember(level.number) { mutableStateListOf<FlyingGoalToken>() }
    val pulsedGoalKeys = remember(level.number) { mutableStateMapOf<String, Long>() }
    var boardOriginInRoot by remember(level.number) { mutableStateOf(Offset.Zero) }
    var boardCellSizePx by remember(level.number) { mutableStateOf(64f) }
    var rootOriginInWindow by remember { mutableStateOf(Offset.Zero) }
    var prevPieceGoals by remember(level.number) { mutableStateOf(state.collectedPieceGoals) }
    var prevObsGoals by remember(level.number) { mutableStateOf(state.collectedObstacleGoals) }

    LaunchedEffect(state.collectedPieceGoals, state.collectedObstacleGoals) {
        if (!settings.reduceMotion) {
            val now = System.currentTimeMillis()
            val launches = mutableListOf<FlyingGoalToken>()
            level.goals.forEach { goal ->
                val prev = when {
                    goal.pieceType != null -> prevPieceGoals[goal.pieceType] ?: 0
                    goal.obstacleKind != null -> prevObsGoals[goal.obstacleKind] ?: 0
                    else -> 0
                }
                val curr = when {
                    goal.pieceType != null -> state.collectedPieceGoals[goal.pieceType] ?: 0
                    goal.obstacleKind != null -> state.collectedObstacleGoals[goal.obstacleKind] ?: 0
                    else -> 0
                }
                val delta = (curr - prev).coerceIn(0, 3)
                if (delta > 0 && goal.obstacleKind != ObstacleGoalKind.SCORE) {
                    val gKey = goalLookupKey(goal)
                    val targetCenter = goalPositions[gKey] ?: Offset.Zero
                    if (targetCenter != Offset.Zero && boardOriginInRoot != Offset.Zero) {
                        val matchingOrigins = state.vfxEvents.filter { ev ->
                            when {
                                goal.pieceType != null -> ev.kind == VfxKind.SHATTER && ev.pieceType == goal.pieceType
                                goal.obstacleKind == ObstacleGoalKind.ICE -> ev.kind == VfxKind.ICE_SHATTER
                                goal.obstacleKind == ObstacleGoalKind.CRATE -> ev.kind == VfxKind.CRATE_BREAK
                                goal.obstacleKind == ObstacleGoalKind.FIRE -> ev.kind == VfxKind.FIRE_EXTINGUISH
                                else -> false
                            }
                        }
                        val fallbackRow = level.rows / 2f
                        val fallbackCol = level.cols / 2f
                        for (i in 0 until delta) {
                            val ev = matchingOrigins.getOrNull(i)
                            val rPos = ev?.row?.toFloat() ?: fallbackRow
                            val cPos = ev?.col?.toFloat() ?: fallbackCol
                            val startPt = Offset(
                                x = boardOriginInRoot.x + (cPos + 0.5f) * boardCellSizePx,
                                y = boardOriginInRoot.y + (rPos + 0.5f) * boardCellSizePx
                            )
                            val arcSide = if ((i % 2) == 0) -72f else 72f
                            val ctrlPt = Offset(
                                x = (startPt.x + targetCenter.x) * 0.5f + arcSide,
                                y = kotlin.math.min(startPt.y, targetCenter.y) - 90f
                            )
                            launches.add(
                                FlyingGoalToken(
                                    id = now * 10L + launches.size,
                                    goal = goal,
                                    startRoot = startPt,
                                    ctrlRoot = ctrlPt,
                                    endRoot = targetCenter,
                                    completedAfter = curr >= goal.targetCount,
                                    startMs = now + i * 55L
                                )
                            )
                        }
                    }
                }
            }
            if (launches.isNotEmpty()) {
                vm.playGoalFlySfx()
                flyingGoals.addAll(launches)
            }
        }
        prevPieceGoals = state.collectedPieceGoals
        prevObsGoals = state.collectedObstacleGoals
    }

    RoyalAnimatedBackground(
        graphicsQuality = settings.graphicsQuality,
        reduceMotion = settings.reduceMotion,
        sceneRes = com.example.relics.ui.components.levelSceneRes(level.number),
        cloudBgIndex = com.example.relics.data.CloudBackgrounds.indexForLevel(level.number)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onGloballyPositioned { coords ->
                    rootOriginInWindow = coords.positionInRoot()
                }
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
                // Top Royal HUD Bar (Mdweller Purple & Gold Header + Knight Crest + Parchment Moves Plaque + Pause)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .border(1.8.dp, RoyalColors.Gold.copy(alpha = 0.78f), RoundedCornerShape(20.dp))
                ) {
                    Image(
                        painter = painterResource(R.drawable.ext_bar_purple_bot),
                        contentDescription = null,
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.matchParentSize()
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        KingMascotBadge(dangerMeter = state.dangerMeter)

                        // Sculpted Parchment / Crimson Moves Plaque
                        Box(
                            modifier = Modifier.size(width = 62.dp, height = 60.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (state.movesLeft <= 5) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = RoyalColors.CrimsonDeep,
                                    border = BorderStroke(1.8.dp, RoyalColors.Crimson),
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxSize().padding(vertical = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = strings.moves,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = RoyalColors.GoldBright,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = state.movesLeft.toString(),
                                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                            color = Color(0xFFFF96A0)
                                        )
                                    }
                                }
                            } else {
                                Image(
                                    painter = painterResource(R.drawable.ext_card_parchment),
                                    contentDescription = null,
                                    contentScale = ContentScale.FillBounds,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(top = 4.dp, bottom = 5.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = strings.moves,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = RoyalColors.GoldBright,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = state.movesLeft.toString(),
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                        color = RoyalColors.NavyDeep
                                    )
                                }
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.ext_ic_medal),
                                    contentDescription = null,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${strings.levelPrefix(level.number)} • ${strings.levelName(level.number)}",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = RoyalColors.Cream,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                StarRatingRow(stars = liveStars, starSize = 15.dp)
                                Text(
                                    text = "${state.score}",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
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
                                color = RoyalColors.GoldBright,
                                trackColor = RoyalColors.NavyDeep
                            )
                        }

                        RoyalCircleIconButton(
                            icon = Icons.Filled.Pause,
                            contentDescription = strings.pause,
                            onClick = { vm.openPause() },
                            kitIconRes = R.drawable.ext_ic_pause,
                            testTag = "gameplay_pause_button"
                        )
                    }
                }

                // Combo Fever + Nightmare Banner
                Row(
                    modifier = Modifier.fillMaxWidth().height(20.dp),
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
                        maxLines = 1,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (state.feverActive) RoyalColors.GoldBright else RoyalColors.Cyan
                    )
                    LinearProgressIndicator(
                        progress = { state.comboFever.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .weight(1f)
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = if (state.feverActive) RoyalColors.GoldBright else RoyalColors.Amethyst,
                        trackColor = RoyalColors.NavyElevated
                    )
                }

                level.nightmareScenario?.let { scenario ->
                    RescueArenaCanvas(
                        scenario = scenario,
                        dangerMeter = state.dangerMeter,
                        rescueProgressFraction = state.rescueProgressFraction,
                        timeLeftSeconds = state.timeLeftSeconds,
                        reduceMotion = settings.reduceMotion,
                        strings = strings
                    )
                }

                // Goals Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(RoyalColors.NavyCard.copy(alpha = 0.92f), RoyalColors.NavyDeep.copy(alpha = 0.9f))
                            )
                        )
                        .border(1.2.dp, RoyalColors.Gold.copy(alpha = 0.38f), RoundedCornerShape(14.dp))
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
                        val gKey = goalLookupKey(goal)
                        val pulseStamp = pulsedGoalKeys[gKey] ?: 0L
                        val goalPulseScale = remember { Animatable(1f) }
                        LaunchedEffect(pulseStamp) {
                            if (pulseStamp > 0L) {
                                goalPulseScale.snapTo(1.28f)
                                goalPulseScale.animateTo(1f, spring(stiffness = 520f, dampingRatio = 0.45f))
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.graphicsLayer {
                                scaleX = goalPulseScale.value
                                scaleY = goalPulseScale.value
                            }
                        ) {
                            Box(
                                modifier = Modifier.onGloballyPositioned { coords ->
                                    goalPositions[gKey] = coords.positionInRoot() +
                                        Offset(coords.size.width * 0.5f, coords.size.height * 0.5f)
                                }
                            ) {
                                GoalBadgeIcon(goal = goal)
                            }
                            Text(
                                text = if (done) "✓" else "$progress/${goal.targetCount}",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = if (done) RoyalColors.Emerald else RoyalColors.Cream
                            )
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

                    boardCellSizePx = cellPx
                    val boardBorderColor = if (state.feverActive) {
                        RoyalColors.GoldBright.copy(alpha = feverGlowAlpha)
                    } else {
                        RoyalColors.Gold.copy(alpha = 0.55f)
                    }

                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Box(
                            modifier = Modifier
                                .size(totalW, totalH)
                                .onGloballyPositioned { coords ->
                                    boardOriginInRoot = coords.positionInRoot()
                                }
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xFF0E214F), Color(0xFF07122E))
                                    )
                                )
                                .border(
                                    width = if (state.feverActive) 3.dp else 2.5.dp,
                                    brush = Brush.verticalGradient(
                                        listOf(RoyalColors.GoldBright, boardBorderColor, RoyalColors.GoldDark)
                                    ),
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .padding(2.dp)
                        ) {
                            // LAYER 1: Interactive Grid Cells, Bevels, Selection/Hint Highlights & Portals
                            Column(modifier = Modifier.fillMaxSize()) {
                                for (r in 0 until level.rows) {
                                    Row(modifier = Modifier.fillMaxWidth()) {
                                        for (c in 0 until level.cols) {
                                            val inside = Match3Engine.isInsideMask(level.cellMask, r, c)
                                            val coord = GridCoord(r, c)
                                            val keyStr = coordKey(r, c)
                                            val isSelected = state.selectedCell == coord
                                            val isHinted = state.hintPair?.let { it.a == coord || it.b == coord } == true
                                            val isPortalIn = level.portals.containsKey(keyStr)
                                            val isPortalOut = keyStr in portalOutKeys
                                            val isChestDrop = keyStr in chestDropKeys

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
                                                    else -> RoyalColors.NavyDeep.copy(alpha = 0.75f)
                                                }

                                                var swipeHandled by remember(r, c) { mutableStateOf(false) }

                                                Box(
                                                    modifier = Modifier
                                                        .size(cellSize)
                                                        .padding(1.5.dp)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(
                                                            Brush.verticalGradient(
                                                                listOf(
                                                                    tileBg,
                                                                    RoyalColors.NavyDeep.copy(alpha = 0.88f)
                                                                )
                                                            )
                                                        )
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
                                                    if (isPortalIn || isPortalOut) {
                                                        PortalBeaconArtwork(
                                                            isEntry = isPortalIn,
                                                            reduceMotion = settings.reduceMotion,
                                                            modifier = Modifier.fillMaxSize(0.75f)
                                                        )
                                                        Icon(
                                                            imageVector = if (isPortalIn) Icons.Filled.ArrowDownward else Icons.Filled.ArrowUpward,
                                                            contentDescription = null,
                                                            tint = RoyalColors.Cyan.copy(alpha = 0.9f),
                                                            modifier = Modifier
                                                                .align(Alignment.BottomEnd)
                                                                .size(11.dp)
                                                        )
                                                    } else if (isChestDrop) {
                                                        Icon(
                                                            imageVector = Icons.Filled.ArrowDownward,
                                                            contentDescription = null,
                                                            tint = RoyalColors.GoldBright.copy(alpha = 0.72f),
                                                            modifier = Modifier
                                                                .align(Alignment.BottomCenter)
                                                                .size(12.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // LAYER 2: Keyed Animated Pieces (Swap glide, Bounce-back, Gravity drop, Refill fall & Squash)
                            Box(modifier = Modifier.fillMaxSize()) {
                                piecePlacements.forEach { placement ->
                                    key(level.number, placement.piece.id) {
                                        val coord = GridCoord(placement.row, placement.col)
                                        val keyStr = coordKey(placement.row, placement.col)
                                        val isSelected = state.selectedCell == coord
                                        val isHinted = state.hintPair?.let { it.a == coord || it.b == coord } == true
                                        val isExploding = keyStr in state.explodingCells
                                        val isSpawnedRefill = (placement.piece.id in state.newPieceIds) &&
                                            (state.phase == BoardPhase.FALLING || state.phase == BoardPhase.CASCADING) &&
                                            placement.piece.special == SpecialType.NONE
                                        val isForgedSpecial = (placement.piece.id in state.newPieceIds) &&
                                            placement.piece.special != SpecialType.NONE

                                        AnimatedBoardPiece(
                                            piece = placement.piece,
                                            targetRow = placement.row,
                                            targetCol = placement.col,
                                            boardRows = level.rows,
                                            boardCols = level.cols,
                                            gravityDirection = level.gravityDirection,
                                            isSpawnedRefill = isSpawnedRefill,
                                            isForgedSpecial = isForgedSpecial,
                                            isSelected = isSelected,
                                            isHinted = isHinted,
                                            isExploding = isExploding,
                                            reduceMotion = settings.reduceMotion,
                                            feverActive = state.feverActive,
                                            cellSize = cellSize,
                                            cellPx = cellPx
                                        )
                                    }
                                }
                            }

                            // LAYER 3: Obstacle Overlays (Ice, Locks, Crates, Fire, Seals, Monsters)
                            Box(modifier = Modifier.fillMaxSize()) {
                                for (r in 0 until level.rows) {
                                    for (c in 0 until level.cols) {
                                        val obstacle = state.obstacles.getOrNull(r)?.getOrNull(c) ?: ObstacleType.NONE
                                        if (obstacle != ObstacleType.NONE && Match3Engine.isInsideMask(level.cellMask, r, c)) {
                                            Box(
                                                modifier = Modifier
                                                    .offset {
                                                        IntOffset(
                                                            (c * cellPx).roundToInt(),
                                                            (r * cellPx).roundToInt()
                                                        )
                                                    }
                                                    .size(cellSize)
                                                    .padding(2.dp)
                                            ) {
                                                ObstacleOverlayArtwork(
                                                    obstacle = obstacle,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // LAYER 4: Pooled Particle VFX + Shockwaves + Floating Score Callouts
                            if (state.vfxEvents.isNotEmpty()) {
                                BoardVfxOverlay(
                                    vfxEvents = state.vfxEvents,
                                    rows = level.rows,
                                    cols = level.cols,
                                    graphicsQuality = settings.graphicsQuality,
                                    reduceMotion = settings.reduceMotion,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            // LAYER 5: External Gold-and-Purple Royal Frame Overlay (non-interactive, preserves exact board bounds)
                            Image(
                                painter = painterResource(R.drawable.ext_frame_board_gold),
                                contentDescription = null,
                                contentScale = ContentScale.FillBounds,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                    // Center-board celebratory Combo / Fever Ribbon (spring pop with ext_combo_ribbon)
                    val showComboRibbon = !settings.reduceMotion && (state.comboCount >= 2 || state.feverActive) &&
                        state.activePowerUp == null &&
                        (state.phase == BoardPhase.EXPLODING || state.phase == BoardPhase.FALLING || state.phase == BoardPhase.CASCADING)
                    androidx.compose.animation.AnimatedVisibility(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .zIndex(12f),
                        visible = showComboRibbon,
                        enter = fadeIn(tween(120)) + scaleIn(
                            initialScale = 0.55f,
                            animationSpec = spring(stiffness = 460f, dampingRatio = 0.58f)
                        ),
                        exit = fadeOut(tween(220)) + scaleOut(targetScale = 1.15f)
                    ) {
                        val ribbonText = state.bannerCallout
                            ?: if (state.feverActive) strings.feverCallout else strings.comboCallout(state.comboCount)
                        Box(
                            modifier = Modifier
                                .widthIn(min = 190.dp, max = 280.dp)
                                .height(64.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ext_combo_ribbon),
                                contentDescription = null,
                                contentScale = ContentScale.FillBounds,
                                modifier = Modifier.fillMaxSize()
                            )
                            Text(
                                text = ribbonText,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp
                                ),
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp)
                            )
                        }
                    }

                    // Targeting / non-combo prompt banner cleanly docked above board without layout jump
                    val showTopBanner = state.activePowerUp != null ||
                        (!state.bannerCallout.isNullOrBlank() && state.comboCount < 2 && !state.feverActive)
                    androidx.compose.animation.AnimatedVisibility(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                            .zIndex(10f),
                        visible = showTopBanner,
                        enter = fadeIn() + androidx.compose.animation.slideInVertically { -it / 2 },
                        exit = fadeOut() + androidx.compose.animation.slideOutVertically { -it / 2 }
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
                            color = if (isTargeting) Color(0xEE4A3208) else Color(0xEE182952),
                            border = BorderStroke(1.2.dp, if (isTargeting) RoyalColors.Amber else RoyalColors.GoldBright)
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
                }

                // Bottom Circular Power-Ups Dock (External Mdweller Purple & Gold Bar + Gold-Bezel Sockets)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .border(1.5.dp, RoyalColors.Gold.copy(alpha = 0.65f), RoundedCornerShape(22.dp))
                ) {
                    Image(
                        painter = painterResource(R.drawable.ext_bar_purple_top),
                        contentDescription = null,
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.matchParentSize()
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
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
                                reduceMotion = settings.reduceMotion,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

            // Flying curved Bezier Goal tokens soaring from cleared cells up to the Goals Strip
            val tokenHalfPx = with(LocalDensity.current) { 14.dp.toPx() }
            flyingGoals.toList().forEach { token ->
                key(token.id) {
                    val anim = remember { Animatable(0f) }
                    LaunchedEffect(token.id) {
                        val waitMs = (token.startMs - System.currentTimeMillis()).coerceAtLeast(0L)
                        if (waitMs > 0L) delay(waitMs)
                        anim.animateTo(1f, tween(durationMillis = 480, easing = FastOutSlowInEasing))
                        pulsedGoalKeys[goalLookupKey(token.goal)] = System.currentTimeMillis()
                        vm.playGoalCollectSfx(token.completedAfter)
                        flyingGoals.removeAll { it.id == token.id }
                    }
                    val t = anim.value.coerceIn(0f, 1f)
                    val inv = 1f - t
                    val curX = inv * inv * token.startRoot.x + 2f * inv * t * token.ctrlRoot.x + t * t * token.endRoot.x - rootOriginInWindow.x - tokenHalfPx
                    val curY = inv * inv * token.startRoot.y + 2f * inv * t * token.ctrlRoot.y + t * t * token.endRoot.y - rootOriginInWindow.y - tokenHalfPx
                    val tokenScale = 1.15f - t * 0.25f
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(curX.roundToInt(), curY.roundToInt()) }
                            .graphicsLayer {
                                scaleX = tokenScale
                                scaleY = tokenScale
                            }
                            .size(28.dp)
                            .zIndex(25f)
                    ) {
                        GoalBadgeIcon(goal = token.goal, modifier = Modifier.fillMaxSize())
                    }
                }
            }
        }
    }
}

@Composable
private fun AnimatedBoardPiece(
    piece: BoardPiece,
    targetRow: Int,
    targetCol: Int,
    boardRows: Int,
    boardCols: Int,
    gravityDirection: GravityDirection,
    isSpawnedRefill: Boolean,
    isForgedSpecial: Boolean,
    isSelected: Boolean,
    isHinted: Boolean,
    isExploding: Boolean,
    reduceMotion: Boolean,
    feverActive: Boolean,
    cellSize: Dp,
    cellPx: Float
) {
    val startRow = remember(piece.id) {
        if (!reduceMotion && isSpawnedRefill) {
            when (gravityDirection) {
                GravityDirection.DOWN -> -1.15f
                GravityDirection.UP -> boardRows + 0.15f
                else -> targetRow.toFloat()
            }
        } else {
            targetRow.toFloat()
        }
    }
    val startCol = remember(piece.id) {
        if (!reduceMotion && isSpawnedRefill) {
            when (gravityDirection) {
                GravityDirection.LEFT -> boardCols + 0.15f
                GravityDirection.RIGHT -> -1.15f
                else -> targetCol.toFloat()
            }
        } else {
            targetCol.toFloat()
        }
    }

    val animRow = remember(piece.id) { Animatable(startRow) }
    val animCol = remember(piece.id) { Animatable(startCol) }
    val squashX = remember(piece.id) { Animatable(if (!reduceMotion && isForgedSpecial) 0.45f else 1f) }
    val squashY = remember(piece.id) { Animatable(if (!reduceMotion && isForgedSpecial) 0.45f else 1f) }

    LaunchedEffect(piece.id, targetRow, targetCol, reduceMotion) {
        if (reduceMotion) {
            animRow.snapTo(targetRow.toFloat())
            animCol.snapTo(targetCol.toFloat())
            squashX.snapTo(1f)
            squashY.snapTo(1f)
            return@LaunchedEffect
        }

        val dr = abs(targetRow - animRow.value)
        val dc = abs(targetCol - animCol.value)
        val dist = max(dr, dc)
        if (dist > 0.01f) {
            val durMs = if (dist <= 1.15f) 140 else (148 + (dist * 16f).toInt()).coerceAtMost(210)
            coroutineScope {
                launch {
                    animRow.animateTo(
                        targetValue = targetRow.toFloat(),
                        animationSpec = tween(durationMillis = durMs, easing = FastOutSlowInEasing)
                    )
                }
                launch {
                    animCol.animateTo(
                        targetValue = targetCol.toFloat(),
                        animationSpec = tween(durationMillis = durMs, easing = FastOutSlowInEasing)
                    )
                }
            }
            if (dist >= 0.45f) {
                coroutineScope {
                    launch {
                        squashY.snapTo(0.88f)
                        squashY.animateTo(1f, spring(stiffness = 620f, dampingRatio = 0.55f))
                    }
                    launch {
                        squashX.snapTo(1.10f)
                        squashX.animateTo(1f, spring(stiffness = 620f, dampingRatio = 0.55f))
                    }
                }
            }
        } else if (isForgedSpecial) {
            coroutineScope {
                launch { squashX.animateTo(1f, spring(stiffness = 520f, dampingRatio = 0.5f)) }
                launch { squashY.animateTo(1f, spring(stiffness = 520f, dampingRatio = 0.5f)) }
            }
        }
    }

    Box(
        modifier = Modifier
            .offset {
                IntOffset(
                    (animCol.value * cellPx).roundToInt(),
                    (animRow.value * cellPx).roundToInt()
                )
            }
            .size(cellSize)
            .padding(2.dp)
            .graphicsLayer {
                scaleX = squashX.value
                scaleY = squashY.value
            },
        contentAlignment = Alignment.Center
    ) {
        PieceArtwork(
            piece = piece,
            isSelected = isSelected,
            isHinted = isHinted,
            isExploding = isExploding,
            reduceMotion = reduceMotion,
            feverActive = feverActive,
            modifier = Modifier.fillMaxSize(0.92f)
        )
    }
}
