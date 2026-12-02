package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.LevelCatalog
import com.example.model.GravityDirection
import com.example.model.LevelDefinition
import com.example.ui.GameUiState
import com.example.ui.components.BackgroundMood
import com.example.ui.components.ObstacleGoalBadgeIcon
import com.example.ui.components.PieceArtwork
import com.example.ui.components.RoyalAnimatedBackground
import com.example.ui.components.RoyalButton
import com.example.ui.components.RoyalButtonStyle
import com.example.ui.components.RoyalCircleIconButton
import com.example.ui.components.RoyalDialogHeader
import com.example.ui.components.RoyalOverlayBackdrop
import com.example.ui.components.RoyalPanel
import com.example.ui.components.StarRatingRow
import com.example.ui.theme.LocalRoyalColors
import com.example.ui.theme.RoyalCobalt
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.WarmIvory

@Composable
fun LevelMapScreen(
    uiState: GameUiState,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    onSelectLevel: (LevelDefinition) -> Unit,
    onDismissPreview: () -> Unit,
    onStartLevel: (Int) -> Unit,
    onSkipNightmare: (Int) -> Unit
) {
    val strings = uiState.strings
    val colors = LocalRoyalColors.current
    val allLevels = LevelCatalog.levels
    val initialChapter = ((uiState.profile.highestUnlockedLevel - 1) / 10 + 1).coerceIn(1, 3)
    var selectedChapter by remember { mutableIntStateOf(initialChapter) }
    val chapterLevels = allLevels.filter { it.chapter == selectedChapter }

    val infinite = rememberInfiniteTransition(label = "frontierPulse")
    val pulse by infinite.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(950), RepeatMode.Reverse),
        label = "nodePulse"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        RoyalAnimatedBackground(
            mood = BackgroundMood.MAP,
            graphicsQuality = uiState.settings.graphicsQuality
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                RoyalCircleIconButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = strings.backButton,
                    onClick = onBack,
                    testTag = "map_back_button"
                )

                Surface(
                    shape = RoundedCornerShape(50),
                    color = RoyalCobalt.copy(alpha = 0.94f),
                    border = BorderStroke(1.5.dp, colors.gold)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(text = strings.levelMapTitle, color = colors.goldBright, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Icon(imageVector = Icons.Rounded.Star, contentDescription = null, tint = colors.goldBright, modifier = Modifier.size(18.dp))
                        Text(text = "${uiState.profile.totalStars}/${allLevels.size * 3}", color = WarmIvory, style = MaterialTheme.typography.labelLarge)
                    }
                }

                RoyalCircleIconButton(
                    icon = Icons.Rounded.Settings,
                    contentDescription = strings.settings,
                    onClick = onOpenSettings,
                    testTag = "map_settings_button"
                )
            }

            Spacer(Modifier.height(10.dp))

            // 3 Chapter Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (ch in 1..3) {
                    val active = selectedChapter == ch
                    Surface(
                        onClick = { selectedChapter = ch },
                        shape = RoundedCornerShape(14.dp),
                        color = if (active) colors.emeraldDark else RoyalNavy.copy(alpha = 0.92f),
                        border = BorderStroke(1.5.dp, if (active) colors.emeraldTop else colors.gold.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chapter_tab_$ch")
                    ) {
                        Text(
                            text = strings.chapterNames.getOrElse(ch - 1) { "Ch $ch" },
                            color = WarmIvory,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 9.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .widthIn(max = 520.dp),
                contentPadding = PaddingValues(vertical = 8.dp, horizontal = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(chapterLevels, key = { _, lvl -> lvl.number }) { index, level ->
                    val unlocked = level.number <= uiState.profile.highestUnlockedLevel
                    val isCurrent = level.number == uiState.profile.highestUnlockedLevel
                    val stars = uiState.profile.levelStars[level.number] ?: 0
                    val bestScore = uiState.profile.levelBestScores[level.number] ?: 0
                    val align = when (index % 3) {
                        0 -> Alignment.CenterHorizontally
                        1 -> Alignment.End
                        else -> Alignment.Start
                    }

                    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = align) {
                        LevelMapNodeCard(
                            level = level,
                            levelName = strings.levelName(level.number),
                            shapeLabel = strings.shapeName(level.shapeKind),
                            unlocked = unlocked,
                            isCurrent = isCurrent,
                            stars = stars,
                            bestScore = bestScore,
                            pulseScale = if (isCurrent) pulse else 1f,
                            scoreLabel = strings.score,
                            lockedNote = strings.lockedLevelNote(level.number - 1),
                            onClick = { if (unlocked) onSelectLevel(level) }
                        )
                    }
                }
            }
        }

        // Level Preview Modal
        val preview = uiState.levelPreviewTarget
        if (preview != null) {
            RoyalOverlayBackdrop(onDismiss = onDismissPreview) {
                RoyalPanel(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .widthIn(max = 430.dp)
                ) {
                    RoyalDialogHeader(title = "${strings.levelPrefix(preview.number)} • ${strings.levelName(preview.number)}")
                    Spacer(Modifier.height(10.dp))

                    val metaLine = buildString {
                        append(strings.shapeName(preview.shapeKind))
                        append(" (${preview.rows}x${preview.cols})")
                        if (preview.gravityDirection != GravityDirection.DOWN) {
                            append(" • ${strings.gravityName(preview.gravityDirection)}")
                        }
                    }
                    Text(
                        text = metaLine,
                        color = colors.goldBright,
                        style = MaterialTheme.typography.labelLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    preview.nightmareScenario?.let { scenario ->
                        Spacer(Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF42101B),
                            border = BorderStroke(1.dp, Color(0xFFFF7043)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = strings.nightmareDesc(scenario),
                                color = WarmIvory,
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        Text(text = "${strings.moves}: ${preview.moves}", color = WarmIvory, style = MaterialTheme.typography.titleSmall)
                        Text(text = "${strings.targetScore}: ${preview.starThresholds.first}", color = colors.goldBright, style = MaterialTheme.typography.titleSmall)
                    }

                    Spacer(Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        preview.goals.forEach { goal ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = RoyalNavy,
                                border = BorderStroke(1.dp, colors.gold.copy(alpha = 0.6f)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    if (goal.pieceType != null) {
                                        PieceArtwork(pieceType = goal.pieceType, modifier = Modifier.size(24.dp))
                                    } else if (goal.obstacleKind != null) {
                                        ObstacleGoalBadgeIcon(kind = goal.obstacleKind, modifier = Modifier.size(24.dp))
                                    }
                                    Spacer(Modifier.width(5.dp))
                                    Text(text = "${goal.targetCount}", color = WarmIvory, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        RoyalButton(
                            text = strings.close,
                            onClick = onDismissPreview,
                            style = RoyalButtonStyle.SECONDARY_SAPPHIRE,
                            modifier = Modifier.weight(0.8f),
                            testTag = "preview_close_button"
                        )
                        RoyalButton(
                            text = strings.play,
                            onClick = { onStartLevel(preview.number) },
                            style = RoyalButtonStyle.PRIMARY_EMERALD,
                            icon = Icons.Rounded.PlayArrow,
                            modifier = Modifier.weight(1.2f),
                            testTag = "preview_play_button"
                        )
                    }
                    if (preview.isNightmare && preview.number == uiState.profile.highestUnlockedLevel) {
                        Spacer(Modifier.height(8.dp))
                        RoyalButton(
                            text = strings.skipNightmare,
                            onClick = { onSkipNightmare(preview.number) },
                            style = RoyalButtonStyle.GOLD_REWARD,
                            icon = Icons.Rounded.SkipNext,
                            testTag = "preview_skip_nightmare_button"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LevelMapNodeCard(
    level: LevelDefinition,
    levelName: String,
    shapeLabel: String,
    unlocked: Boolean,
    isCurrent: Boolean,
    stars: Int,
    bestScore: Int,
    pulseScale: Float,
    scoreLabel: String,
    lockedNote: String,
    onClick: () -> Unit
) {
    val colors = LocalRoyalColors.current
    val borderColor = when {
        level.isNightmare && unlocked -> Color(0xFFFF6D00)
        isCurrent -> colors.emeraldTop
        unlocked -> colors.gold
        else -> Color(0xFF3E4D6B)
    }

    Surface(
        onClick = onClick,
        enabled = unlocked,
        shape = RoundedCornerShape(18.dp),
        color = when {
            level.isNightmare && unlocked -> Color(0xFF2D101B)
            unlocked -> RoyalCobalt
            else -> RoyalNavy.copy(alpha = 0.72f)
        },
        border = BorderStroke(if (isCurrent) 2.5.dp else 1.5.dp, borderColor),
        shadowElevation = if (unlocked) 8.dp else 2.dp,
        modifier = Modifier
            .fillMaxWidth(0.88f)
            .graphicsLayer(scaleX = pulseScale, scaleY = pulseScale)
            .alpha(if (unlocked) 1f else 0.72f)
            .testTag("level_node_${level.number}")
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = when {
                            level.isNightmare && unlocked -> Color(0xFFC62828)
                            isCurrent -> colors.emeraldDark
                            unlocked -> colors.goldDeep
                            else -> Color(0xFF28334A)
                        },
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (unlocked) {
                    Text(text = level.number.toString(), color = WarmIvory, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                } else {
                    Icon(imageVector = Icons.Rounded.Lock, contentDescription = null, tint = WarmIvory.copy(alpha = 0.75f), modifier = Modifier.size(22.dp))
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    if (level.isNightmare) {
                        Icon(Icons.Rounded.Whatshot, contentDescription = null, tint = Color(0xFFFF7043), modifier = Modifier.size(16.dp))
                    }
                    Text(
                        text = levelName,
                        color = if (unlocked) WarmIvory else colors.mutedText,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = "$shapeLabel • ${level.rows}x${level.cols}",
                    color = colors.goldBright.copy(alpha = 0.85f),
                    style = MaterialTheme.typography.labelSmall
                )
                Spacer(Modifier.height(3.dp))
                if (unlocked) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StarRatingRow(stars = stars, starSize = 16.dp)
                        if (bestScore > 0) {
                            Text(text = "$scoreLabel: $bestScore", color = colors.goldBright, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                } else {
                    Text(text = lockedNote, color = colors.mutedText, style = MaterialTheme.typography.bodySmall)
                }
            }

            if (unlocked && level.goals.isNotEmpty()) {
                val g = level.goals.first()
                if (g.pieceType != null) {
                    PieceArtwork(pieceType = g.pieceType, modifier = Modifier.size(28.dp))
                } else if (g.obstacleKind != null) {
                    ObstacleGoalBadgeIcon(kind = g.obstacleKind, modifier = Modifier.size(28.dp))
                }
            }
        }
    }
}
