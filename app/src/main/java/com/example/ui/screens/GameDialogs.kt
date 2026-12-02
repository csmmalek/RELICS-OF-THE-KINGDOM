package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.LevelCatalog
import com.example.i18n.GameLanguage
import com.example.i18n.GameStrings
import com.example.model.ActiveLevelState
import com.example.model.GameSettings
import com.example.model.GraphicsQuality
import com.example.model.PieceType
import com.example.ui.components.KingMascotCanvas
import com.example.ui.components.KingMood
import com.example.ui.components.PieceArtwork
import com.example.ui.components.PowerUpArtwork
import com.example.ui.components.RoyalButton
import com.example.ui.components.RoyalButtonStyle
import com.example.ui.components.RoyalDialogHeader
import com.example.ui.components.RoyalOverlayBackdrop
import com.example.ui.components.RoyalPanel
import com.example.ui.components.StarRatingRow
import com.example.ui.theme.LocalRoyalColors
import com.example.ui.theme.RoyalCobalt
import com.example.ui.theme.RoyalMidnight
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.WarmIvory

@Composable
fun PauseMenuDialog(
    strings: GameStrings,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onOpenSettings: () -> Unit,
    onMainMenu: () -> Unit
) {
    RoyalOverlayBackdrop(onDismiss = onResume) {
        RoyalPanel(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .widthIn(max = 400.dp)
        ) {
            RoyalDialogHeader(title = strings.pause)
            Spacer(Modifier.height(16.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                RoyalButton(
                    text = strings.resume,
                    onClick = onResume,
                    style = RoyalButtonStyle.PRIMARY_EMERALD,
                    icon = Icons.Rounded.PlayArrow,
                    testTag = "pause_resume_button"
                )
                RoyalButton(
                    text = strings.restart,
                    onClick = onRestart,
                    style = RoyalButtonStyle.SECONDARY_SAPPHIRE,
                    icon = Icons.Rounded.Refresh,
                    testTag = "pause_restart_button"
                )
                RoyalButton(
                    text = strings.settings,
                    onClick = onOpenSettings,
                    style = RoyalButtonStyle.GOLD_REWARD,
                    icon = Icons.Rounded.Settings,
                    testTag = "pause_settings_button"
                )
                RoyalButton(
                    text = strings.mainMenu,
                    onClick = onMainMenu,
                    style = RoyalButtonStyle.CRIMSON_DESTRUCTIVE,
                    icon = Icons.Rounded.Home,
                    testTag = "pause_main_menu_button"
                )
            }
        }
    }
}

@Composable
fun ConfirmActionDialog(
    title: String,
    body: String,
    confirmText: String,
    cancelText: String,
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    RoyalOverlayBackdrop(onDismiss = onCancel) {
        RoyalPanel(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .widthIn(max = 400.dp)
        ) {
            RoyalDialogHeader(title = title)
            Spacer(Modifier.height(14.dp))
            Text(
                text = body,
                color = WarmIvory,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RoyalButton(
                    text = cancelText,
                    onClick = onCancel,
                    style = RoyalButtonStyle.SECONDARY_SAPPHIRE,
                    modifier = Modifier.weight(1f),
                    testTag = "confirm_cancel_button"
                )
                RoyalButton(
                    text = confirmText,
                    onClick = onConfirm,
                    style = RoyalButtonStyle.CRIMSON_DESTRUCTIVE,
                    modifier = Modifier.weight(1f),
                    testTag = "confirm_accept_button"
                )
            }
        }
    }
}

@Composable
fun LevelVictoryDialog(
    strings: GameStrings,
    levelState: ActiveLevelState,
    onNextLevel: () -> Unit,
    onMainMenu: () -> Unit
) {
    val colors = LocalRoyalColors.current
    val hasNext = levelState.level.number < LevelCatalog.levels.size

    RoyalOverlayBackdrop {
        RoyalPanel(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .widthIn(max = 420.dp)
        ) {
            RoyalDialogHeader(title = strings.levelComplete)
            Spacer(Modifier.height(14.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                KingMascotCanvas(mood = KingMood.CHEER, modifier = Modifier.size(84.dp))
                Spacer(Modifier.height(10.dp))
                StarRatingRow(stars = levelState.earnedStars, starSize = 40.dp)
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "${strings.score}: ${levelState.score}",
                    color = colors.goldBright,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(14.dp))

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = RoyalNavy,
                border = BorderStroke(1.dp, colors.gold.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(12.dp)
                ) {
                    Text(
                        text = strings.rewardsEarned,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PieceArtwork(
                                pieceType = PieceType.GOLDEN_CROWN,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "+${levelState.coinsEarned} ${strings.coinsLabel}",
                                color = colors.goldBright,
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                        levelState.bonusPowerUpEarned?.let { pu ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                PowerUpArtwork(powerUpType = pu, modifier = Modifier.size(24.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "+1",
                                    color = colors.emeraldTop,
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (hasNext) {
                    RoyalButton(
                        text = strings.nextLevel,
                        onClick = onNextLevel,
                        style = RoyalButtonStyle.PRIMARY_EMERALD,
                        icon = Icons.Rounded.PlayArrow,
                        testTag = "victory_next_button"
                    )
                }
                RoyalButton(
                    text = strings.mainMenu,
                    onClick = onMainMenu,
                    style = RoyalButtonStyle.SECONDARY_SAPPHIRE,
                    icon = Icons.Rounded.Home,
                    testTag = "victory_menu_button"
                )
            }
        }
    }
}

@Composable
fun LevelFailedDialog(
    strings: GameStrings,
    levelState: ActiveLevelState,
    onRetry: () -> Unit,
    onMainMenu: () -> Unit
) {
    val colors = LocalRoyalColors.current

    RoyalOverlayBackdrop {
        RoyalPanel(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .widthIn(max = 400.dp)
        ) {
            RoyalDialogHeader(title = strings.levelFailed)
            Spacer(Modifier.height(14.dp))
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                KingMascotCanvas(mood = KingMood.WORRIED, modifier = Modifier.size(84.dp))
                Spacer(Modifier.height(10.dp))
                Text(
                    text = strings.outOfMovesMessage,
                    color = WarmIvory,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "${strings.score}: ${levelState.score}",
                    color = colors.goldBright,
                    style = MaterialTheme.typography.titleLarge
                )
            }
            Spacer(Modifier.height(16.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                RoyalButton(
                    text = strings.retry,
                    onClick = onRetry,
                    style = RoyalButtonStyle.PRIMARY_EMERALD,
                    icon = Icons.Rounded.Refresh,
                    testTag = "defeat_retry_button"
                )
                RoyalButton(
                    text = strings.mainMenu,
                    onClick = onMainMenu,
                    style = RoyalButtonStyle.CRIMSON_DESTRUCTIVE,
                    icon = Icons.Rounded.Home,
                    testTag = "defeat_menu_button"
                )
            }
        }
    }
}

@Composable
fun SettingsDialog(
    strings: GameStrings,
    settings: GameSettings,
    onUpdateSettings: ((GameSettings) -> GameSettings) -> Unit,
    onToggleFeedback: () -> Unit,
    onResetSettings: () -> Unit,
    onClose: () -> Unit
) {
    val colors = LocalRoyalColors.current

    RoyalOverlayBackdrop(onDismiss = onClose) {
        RoyalPanel(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 24.dp)
                .widthIn(max = 460.dp)
        ) {
            RoyalDialogHeader(title = strings.settingsTitle)
            Spacer(Modifier.height(12.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                VolumeSliderRow(
                    label = strings.masterVolume,
                    value = settings.masterVolume,
                    onValueChange = { v -> onUpdateSettings { it.copy(masterVolume = v) } }
                )
                VolumeSliderRow(
                    label = strings.musicVolume,
                    value = settings.musicVolume,
                    onValueChange = { v -> onUpdateSettings { it.copy(musicVolume = v) } }
                )
                VolumeSliderRow(
                    label = strings.sfxVolume,
                    value = settings.sfxVolume,
                    onValueChange = { v -> onUpdateSettings { it.copy(sfxVolume = v) } }
                )

                ToggleSettingRow(
                    label = strings.musicToggle,
                    checked = settings.musicEnabled,
                    onCheckedChange = { c ->
                        onToggleFeedback()
                        onUpdateSettings { it.copy(musicEnabled = c) }
                    },
                    testTag = "settings_music_switch"
                )
                ToggleSettingRow(
                    label = strings.sfxToggle,
                    checked = settings.sfxEnabled,
                    onCheckedChange = { c ->
                        onToggleFeedback()
                        onUpdateSettings { it.copy(sfxEnabled = c) }
                    },
                    testTag = "settings_sfx_switch"
                )
                ToggleSettingRow(
                    label = strings.vibrationToggle,
                    checked = settings.vibrationEnabled,
                    onCheckedChange = { c ->
                        onToggleFeedback()
                        onUpdateSettings { it.copy(vibrationEnabled = c) }
                    },
                    testTag = "settings_vibration_switch"
                )

                // Language Selector (Arabic RTL / English LTR)
                Text(
                    text = strings.languageLabel,
                    color = colors.goldBright,
                    style = MaterialTheme.typography.titleSmall
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ChoiceChipPill(
                        label = strings.arabicOption,
                        selected = settings.language == GameLanguage.ARABIC,
                        onClick = {
                            onToggleFeedback()
                            onUpdateSettings { it.copy(language = GameLanguage.ARABIC) }
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "settings_lang_ar"
                    )
                    ChoiceChipPill(
                        label = strings.englishOption,
                        selected = settings.language == GameLanguage.ENGLISH,
                        onClick = {
                            onToggleFeedback()
                            onUpdateSettings { it.copy(language = GameLanguage.ENGLISH) }
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "settings_lang_en"
                    )
                }

                // Graphics Quality Selector
                Text(
                    text = strings.graphicsQualityLabel,
                    color = colors.goldBright,
                    style = MaterialTheme.typography.titleSmall
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ChoiceChipPill(
                        label = strings.qualityLow,
                        selected = settings.graphicsQuality == GraphicsQuality.LOW,
                        onClick = {
                            onToggleFeedback()
                            onUpdateSettings { it.copy(graphicsQuality = GraphicsQuality.LOW) }
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "settings_quality_low"
                    )
                    ChoiceChipPill(
                        label = strings.qualityMedium,
                        selected = settings.graphicsQuality == GraphicsQuality.MEDIUM,
                        onClick = {
                            onToggleFeedback()
                            onUpdateSettings { it.copy(graphicsQuality = GraphicsQuality.MEDIUM) }
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "settings_quality_medium"
                    )
                    ChoiceChipPill(
                        label = strings.qualityHigh,
                        selected = settings.graphicsQuality == GraphicsQuality.HIGH,
                        onClick = {
                            onToggleFeedback()
                            onUpdateSettings { it.copy(graphicsQuality = GraphicsQuality.HIGH) }
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "settings_quality_high"
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RoyalButton(
                    text = strings.resetSettings,
                    onClick = onResetSettings,
                    style = RoyalButtonStyle.CRIMSON_DESTRUCTIVE,
                    modifier = Modifier.weight(1f),
                    testTag = "settings_reset_button"
                )
                RoyalButton(
                    text = strings.backButton,
                    onClick = onClose,
                    style = RoyalButtonStyle.PRIMARY_EMERALD,
                    modifier = Modifier.weight(1f),
                    testTag = "settings_close_button"
                )
            }
        }
    }
}

@Composable
private fun VolumeSliderRow(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit
) {
    val colors = LocalRoyalColors.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, color = WarmIvory, style = MaterialTheme.typography.titleSmall)
            Text(
                text = "${(value * 100).toInt()}%",
                color = colors.goldBright,
                style = MaterialTheme.typography.labelLarge
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            colors = SliderDefaults.colors(
                thumbColor = colors.goldBright,
                activeTrackColor = colors.gold,
                inactiveTrackColor = RoyalMidnight
            )
        )
    }
}

@Composable
private fun ToggleSettingRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    val colors = LocalRoyalColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = RoyalNavy,
        border = BorderStroke(1.dp, colors.gold.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, color = WarmIvory, style = MaterialTheme.typography.titleSmall)
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = Modifier.testTag(testTag),
                colors = SwitchDefaults.colors(
                    checkedThumbColor = WarmIvory,
                    checkedTrackColor = colors.emerald,
                    uncheckedThumbColor = WarmIvory,
                    uncheckedTrackColor = RoyalCobalt
                )
            )
        }
    }
}

@Composable
private fun ChoiceChipPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    val colors = LocalRoyalColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) colors.emeraldDark else RoyalNavy,
        border = BorderStroke(1.5.dp, if (selected) colors.emeraldTop else colors.gold.copy(alpha = 0.5f)),
        modifier = modifier.testTag(testTag)
    ) {
        Text(
            text = label,
            color = WarmIvory,
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)
        )
    }
}
