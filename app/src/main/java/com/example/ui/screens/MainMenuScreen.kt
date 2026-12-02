package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.LevelCatalog
import com.example.model.PieceType
import com.example.ui.GameUiState
import com.example.ui.components.BackgroundMood
import com.example.ui.components.KingMascotCanvas
import com.example.ui.components.KingMood
import com.example.ui.components.PieceArtwork
import com.example.ui.components.RoyalAnimatedBackground
import com.example.ui.components.RoyalButton
import com.example.ui.components.RoyalButtonStyle
import com.example.ui.components.RoyalCircleIconButton
import com.example.ui.components.RoyalPanel
import com.example.ui.theme.LocalRoyalColors
import com.example.ui.theme.RoyalCobalt
import com.example.ui.theme.WarmIvory

@Composable
fun MainMenuScreen(
    uiState: GameUiState,
    onPlayMap: () -> Unit,
    onQuickPlayCurrent: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleSound: () -> Unit
) {
    val strings = uiState.strings
    val colors = LocalRoyalColors.current
    val soundOn = uiState.settings.musicEnabled || uiState.settings.sfxEnabled

    Box(modifier = Modifier.fillMaxSize()) {
        RoyalAnimatedBackground(
            mood = BackgroundMood.COURTYARD,
            graphicsQuality = uiState.settings.graphicsQuality
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar: Star & Coin counters + Quick Sound + Settings
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatusPill(
                        icon = Icons.Rounded.Star,
                        value = "${uiState.profile.totalStars}/${LevelCatalog.levels.size * 3}",
                        tint = colors.goldBright
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = RoyalCobalt.copy(alpha = 0.92f),
                        border = BorderStroke(1.5.dp, colors.gold)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            PieceArtwork(
                                pieceType = PieceType.GOLDEN_CROWN,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = uiState.profile.coins.toString(),
                                color = WarmIvory,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    RoyalCircleIconButton(
                        icon = if (soundOn) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                        contentDescription = strings.sfxToggle,
                        onClick = onToggleSound,
                        testTag = "menu_sound_toggle"
                    )
                    RoyalCircleIconButton(
                        icon = Icons.Rounded.Settings,
                        contentDescription = strings.settings,
                        onClick = onOpenSettings,
                        testTag = "menu_settings_icon"
                    )
                }
            }

            Spacer(Modifier.weight(0.6f))

            // Royal Mascot + Floating Relics Showcase
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.widthIn(max = 360.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PieceArtwork(
                        pieceType = PieceType.ROYAL_SHIELD,
                        modifier = Modifier.size(46.dp)
                    )
                    KingMascotCanvas(
                        mood = KingMood.HAPPY,
                        modifier = Modifier.size(168.dp)
                    )
                    PieceArtwork(
                        pieceType = PieceType.MAGIC_POTION,
                        modifier = Modifier.size(46.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Game Crest Title Panel
            RoyalPanel(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = strings.gameTitle,
                        color = colors.goldBright,
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = strings.gameSubtitle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.titleSmall,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = colors.gold.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, colors.gold.copy(alpha = 0.65f))
                    ) {
                        Text(
                            text = strings.levelPrefix(uiState.profile.highestUnlockedLevel),
                            color = colors.goldBright,
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.weight(0.8f))

            // Primary Action Stack
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 400.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                RoyalButton(
                    text = "${strings.play} • ${strings.levelPrefix(uiState.profile.highestUnlockedLevel)}",
                    onClick = onQuickPlayCurrent,
                    style = RoyalButtonStyle.PRIMARY_EMERALD,
                    icon = Icons.Rounded.PlayArrow,
                    testTag = "menu_play_button"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    RoyalButton(
                        text = strings.levelMapTitle,
                        onClick = onPlayMap,
                        style = RoyalButtonStyle.SECONDARY_SAPPHIRE,
                        icon = Icons.Rounded.Map,
                        modifier = Modifier.weight(1f),
                        testTag = "menu_map_button"
                    )
                    RoyalButton(
                        text = strings.settings,
                        onClick = onOpenSettings,
                        style = RoyalButtonStyle.GOLD_REWARD,
                        icon = Icons.Rounded.Settings,
                        modifier = Modifier.weight(0.85f),
                        testTag = "menu_settings_button"
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun StatusPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    tint: androidx.compose.ui.graphics.Color
) {
    val colors = LocalRoyalColors.current
    Surface(
        shape = RoundedCornerShape(50),
        color = RoyalCobalt.copy(alpha = 0.92f),
        border = BorderStroke(1.5.dp, colors.gold)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = value,
                color = WarmIvory,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
