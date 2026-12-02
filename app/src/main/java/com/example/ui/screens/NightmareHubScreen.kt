package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.LevelCatalog
import com.example.ui.GameUiState
import com.example.ui.components.BackgroundMood
import com.example.ui.components.KingMascotCanvas
import com.example.ui.components.KingMood
import com.example.ui.components.RoyalAnimatedBackground
import com.example.ui.components.RoyalButton
import com.example.ui.components.RoyalButtonStyle
import com.example.ui.components.RoyalCircleIconButton
import com.example.ui.theme.LocalRoyalColors
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.WarmIvory

@Composable
fun NightmareHubScreen(
    uiState: GameUiState,
    onBack: () -> Unit,
    onPlayNightmare: (Int) -> Unit,
    onSkipNightmare: (Int) -> Unit
) {
    val strings = uiState.strings
    val colors = LocalRoyalColors.current
    val nightmares = LevelCatalog.nightmareLevels

    Box(modifier = Modifier.fillMaxSize()) {
        RoyalAnimatedBackground(
            mood = BackgroundMood.NIGHTMARE,
            graphicsQuality = uiState.settings.graphicsQuality
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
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
                    testTag = "nightmare_back_button"
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF42101B).copy(alpha = 0.94f),
                    border = BorderStroke(1.5.dp, Color(0xFFFF7043))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Whatshot, contentDescription = null, tint = Color(0xFFFF7043), modifier = Modifier.size(20.dp))
                        Text(
                            text = "${strings.nightmareModeTitle} (${uiState.profile.clearedNightmares.size}/${nightmares.size})",
                            color = WarmIvory,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                KingMascotCanvas(mood = KingMood.WORRIED, modifier = Modifier.size(46.dp))
            }

            Spacer(Modifier.height(6.dp))
            Text(
                text = strings.nightmareModeSubtitle,
                color = colors.goldBright,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .widthIn(max = 540.dp),
                contentPadding = PaddingValues(vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(nightmares, key = { it.number }) { lvl ->
                    val scenario = lvl.nightmareScenario ?: return@items
                    val cleared = scenario in uiState.profile.clearedNightmares
                    val canSkip = !cleared && lvl.number == uiState.profile.highestUnlockedLevel

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = RoyalNavy.copy(alpha = 0.94f),
                        border = BorderStroke(1.5.dp, if (cleared) colors.emeraldTop else Color(0xFFFF7043)),
                        shadowElevation = 8.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("nightmare_card_${scenario.number}")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(
                                        imageVector = if (cleared) Icons.Rounded.CheckCircle else Icons.Rounded.Whatshot,
                                        contentDescription = null,
                                        tint = if (cleared) colors.emeraldTop else Color(0xFFFF7043),
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = "${scenario.number}. ${strings.nightmareTitle(scenario)}",
                                            color = colors.goldBright,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${strings.shapeName(lvl.shapeKind)} • ${lvl.timeLimitSeconds}s • +${lvl.coinReward} ${strings.coinsLabel}",
                                            color = WarmIvory.copy(alpha = 0.78f),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = strings.nightmareDesc(scenario),
                                color = WarmIvory,
                                style = MaterialTheme.typography.bodySmall
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                RoyalButton(
                                    text = if (cleared) strings.replay else strings.play,
                                    onClick = { onPlayNightmare(lvl.number) },
                                    style = RoyalButtonStyle.CRIMSON_DESTRUCTIVE,
                                    icon = Icons.Rounded.PlayArrow,
                                    modifier = Modifier.weight(1f),
                                    testTag = "nightmare_play_${scenario.number}"
                                )
                                if (canSkip) {
                                    RoyalButton(
                                        text = strings.skipNightmare,
                                        onClick = { onSkipNightmare(lvl.number) },
                                        style = RoyalButtonStyle.GOLD_REWARD,
                                        icon = Icons.Rounded.SkipNext,
                                        modifier = Modifier.weight(0.9f),
                                        testTag = "nightmare_skip_${scenario.number}"
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
