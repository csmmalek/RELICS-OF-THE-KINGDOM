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
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.LevelCatalog
import com.example.model.LevelDefinition
import com.example.ui.GameUiState
import com.example.ui.components.BackgroundMood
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
    onStartLevel: (Int) -> Unit
) {
    val strings = uiState.strings
    val colors = LocalRoyalColors.current
    val levels = LevelCatalog.levels

    val infinite = rememberInfiniteTransition(label = "frontierPulse")
    val pulse by infinite.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.07f,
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
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Map Top Header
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
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = strings.levelMapTitle,
                            color = colors.goldBright,
                            style = MaterialTheme.typography.titleLarge
                        )
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = colors.goldBright,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${uiState.profile.totalStars}/${levels.size * 3}",
                            color = WarmIvory,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                RoyalCircleIconButton(
                    icon = Icons.Rounded.Settings,
                    contentDescription = strings.settings,
                    onClick = onOpenSettings,
                    testTag = "map_settings_button"
                )
            }

            Spacer(Modifier.height(12.dp))

            // Winding Scrollable Kingdom Map Nodes
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .widthIn(max = 520.dp),
                contentPadding = PaddingValues(vertical = 12.dp, horizontal = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                itemsIndexed(levels, key = { _, lvl -> lvl.number }) { index, level ->
                    val unlocked = level.number <= uiState.profile.highestUnlockedLevel
                    val isCurrent = level.number == uiState.profile.highestUnlockedLevel
                    val stars = uiState.profile.levelStars[level.number] ?: 0
                    val bestScore = uiState.profile.levelBestScores[level.number] ?: 0
                    val align = when (index % 3) {
                        0 -> Alignment.CenterHorizontally
                        1 -> Alignment.End
                        else -> Alignment.Start
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = align
                    ) {
                        LevelMapNodeCard(
                            level = level,
                            levelName = strings.levelNames.getOrElse(index) { strings.levelPrefix(level.number) },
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

        // Level Info Preview Modal
        val preview = uiState.levelPreviewTarget
        if (preview != null) {
            RoyalOverlayBackdrop(onDismiss = onDismissPreview) {
                RoyalPanel(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .widthIn(max = 420.dp)
                ) {
                    RoyalDialogHeader(title = strings.levelPrefix(preview.number))
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = strings.levelNames.getOrElse(preview.number - 1) { "" },
                        color = colors.goldBright,
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Text(
                            text = "${strings.moves}: ${preview.moves}",
                            color = WarmIvory,
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "${strings.targetScore}: ${preview.starThresholds.first}",
                            color = colors.goldBright,
                            style = MaterialTheme.typography.titleSmall
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = strings.goals,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        preview.goals.forEach { goal ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = RoyalNavy,
                                border = BorderStroke(1.dp, colors.gold.copy(alpha = 0.6f)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    PieceArtwork(
                                        pieceType = goal.pieceType,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "${goal.targetCount}",
                                        color = WarmIvory,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(18.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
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
                }
            }
        }
    }
}

@Composable
private fun LevelMapNodeCard(
    level: LevelDefinition,
    levelName: String,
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
        isCurrent -> colors.emeraldTop
        unlocked -> colors.gold
        else -> Color(0xFF3E4D6B)
    }

    Surface(
        onClick = onClick,
        enabled = unlocked,
        shape = RoundedCornerShape(20.dp),
        color = if (unlocked) RoyalCobalt else RoyalNavy.copy(alpha = 0.72f),
        border = BorderStroke(if (isCurrent) 2.5.dp else 1.5.dp, borderColor),
        shadowElevation = if (unlocked) 8.dp else 2.dp,
        modifier = Modifier
            .fillMaxWidth(0.82f)
            .graphicsLayer(scaleX = pulseScale, scaleY = pulseScale)
            .alpha(if (unlocked) 1f else 0.72f)
            .testTag("level_node_${level.number}")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(
                        color = when {
                            isCurrent -> colors.emeraldDark
                            unlocked -> colors.goldDeep
                            else -> Color(0xFF28334A)
                        },
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (unlocked) {
                    Text(
                        text = level.number.toString(),
                        color = WarmIvory,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = WarmIvory.copy(alpha = 0.75f),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = levelName,
                    color = if (unlocked) WarmIvory else colors.mutedText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                if (unlocked) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StarRatingRow(stars = stars, starSize = 18.dp)
                        if (bestScore > 0) {
                            Text(
                                text = "$scoreLabel: $bestScore",
                                color = colors.goldBright,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                } else {
                    Text(
                        text = lockedNote,
                        color = colors.mutedText,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            if (unlocked && level.goals.isNotEmpty()) {
                PieceArtwork(
                    pieceType = level.goals.first().pieceType,
                    modifier = Modifier.size(30.dp)
                )
            }
        }
    }
}
