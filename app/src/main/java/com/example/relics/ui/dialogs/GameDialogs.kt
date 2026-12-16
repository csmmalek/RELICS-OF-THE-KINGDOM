package com.example.relics.ui.dialogs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.relics.model.GameLanguage
import com.example.relics.model.GraphicsQuality
import com.example.relics.model.OtaSourceLabel
import com.example.relics.model.OtaSyncPhase
import com.example.relics.model.PowerUpType
import com.example.relics.ui.components.PowerUpArtwork
import com.example.relics.ui.components.RoyalButton
import com.example.relics.data.CloudBackgrounds
import com.example.relics.data.AlbumDownloadPhase
import com.example.relics.ui.components.RoyalButtonTone
import com.example.relics.ui.components.RoyalCrimsonRibbonHeader
import com.example.relics.ui.components.RoyalDialogHeader
import com.example.relics.ui.components.RoyalPanel
import com.example.relics.ui.components.StarRatingRow
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.relics.ui.theme.RoyalColors
import com.example.relics.viewmodel.GameViewModel
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LevelVictoryDialog(vm: GameViewModel) {
    val active by vm.activeLevel.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val strings by vm.strings.collectAsStateWithLifecycle()
    val isEditorPlaytest by vm.isEditorPlaytest.collectAsStateWithLifecycle()
    val state = active ?: return

    val title = if (state.level.nightmareScenario != null) strings.kingSavedTitle else strings.levelComplete
    val celebrationPhase: Float
    if (settings.reduceMotion) {
        celebrationPhase = 0.25f
    } else {
        val transition = rememberInfiniteTransition(label = "victoryRays")
        val anim by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(5200, easing = LinearEasing), RepeatMode.Restart),
            label = "raySpin"
        )
        celebrationPhase = anim
    }

    Dialog(onDismissRequest = {}) {
        RoyalPanel(borderColor = RoyalColors.GoldBright) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Image(
                    painter = painterResource(R.drawable.ext_ic_medal),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(54.dp)
                        .align(Alignment.TopCenter)
                )
                androidx.compose.material3.IconButton(
                    onClick = {
                        if (isEditorPlaytest) vm.exitPlaytestToEditor() else vm.navigateToMainMenuDirect()
                    },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(48.dp)
                        .testTag("victory_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Home,
                        contentDescription = if (isEditorPlaytest) strings.editorReturnButton else strings.mainMenu,
                        tint = RoyalColors.GoldBright
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            RoyalCrimsonRibbonHeader(title = title)
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${strings.levelPrefix(state.level.number)} • ${strings.levelName(state.level.number)}",
                style = MaterialTheme.typography.labelLarge,
                color = RoyalColors.CreamMuted,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            if (isEditorPlaytest) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = RoyalColors.Amethyst.copy(alpha = 0.25f),
                    border = BorderStroke(1.dp, RoyalColors.Amethyst)
                ) {
                    Text(
                        text = strings.editorPlaytestBanner,
                        style = MaterialTheme.typography.labelMedium,
                        color = RoyalColors.Cream,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(72.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(72.dp)) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(RoyalColors.GoldBright.copy(alpha = 0.45f), Color.Transparent)
                            ),
                            radius = size.minDimension * 0.5f,
                            center = center
                        )
                        rotate(degrees = celebrationPhase * 360f, pivot = center) {
                            for (i in 0 until 8) {
                                val ang = (i * 45.0) * PI / 180.0
                                val r1 = size.minDimension * 0.26f
                                val r2 = size.minDimension * 0.48f
                                drawLine(
                                    color = RoyalColors.GoldBright.copy(alpha = 0.58f),
                                    start = Offset(center.x + cos(ang).toFloat() * r1, center.y + sin(ang).toFloat() * r1),
                                    end = Offset(center.x + cos(ang).toFloat() * r2, center.y + sin(ang).toFloat() * r2),
                                    strokeWidth = 2.5.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                    }
                    Image(
                        painter = painterResource(R.drawable.ext_ic_trophy),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(48.dp)
                    )
                }
                Spacer(Modifier.height(4.dp))
                StarRatingRow(stars = state.earnedStars, starSize = 42.dp)
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "${strings.score}: ${state.score}",
                    style = MaterialTheme.typography.titleLarge,
                    color = RoyalColors.Cream
                )
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = RoyalColors.NavyElevated,
                    border = BorderStroke(1.dp, RoyalColors.Gold.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = if (isEditorPlaytest) strings.editorPlaytestBanner else "${strings.rewardsEarned}: +${state.coinsEarned} ${strings.coinsLabel}",
                            style = MaterialTheme.typography.titleMedium,
                            color = RoyalColors.GoldBright
                        )
                        if (!isEditorPlaytest) {
                            state.bonusPowerUpEarned?.let { pu ->
                                PowerUpArtwork(
                                    powerUp = pu,
                                    contentDescription = pu.name,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            if (isEditorPlaytest) {
                RoyalButton(
                    text = strings.editorReturnButton,
                    onClick = { vm.exitPlaytestToEditor() },
                    modifier = Modifier.fillMaxWidth(),
                    tone = RoyalButtonTone.AMETHYST,
                    icon = Icons.AutoMirrored.Filled.ExitToApp,
                    testTag = "victory_return_editor_button"
                )
                Spacer(Modifier.height(8.dp))
                RoyalButton(
                    text = strings.replay,
                    onClick = { vm.replayCurrentLevel() },
                    modifier = Modifier.fillMaxWidth(),
                    tone = RoyalButtonTone.GOLD,
                    icon = Icons.Filled.Refresh,
                    testTag = "victory_replay_button"
                )
            } else {
                RoyalButton(
                    text = strings.nextLevel,
                    onClick = { vm.startNextLevel() },
                    modifier = Modifier.fillMaxWidth(),
                    tone = RoyalButtonTone.EMERALD,
                    icon = Icons.Filled.PlayArrow,
                    testTag = "victory_next_level_button"
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RoyalButton(
                        text = strings.mainMenu,
                        onClick = { vm.navigateToMainMenuDirect() },
                        modifier = Modifier.weight(1f),
                        tone = RoyalButtonTone.CYAN,
                        icon = Icons.Filled.Home,
                        testTag = "victory_menu_button"
                    )
                    RoyalButton(
                        text = strings.replay,
                        onClick = { vm.replayCurrentLevel() },
                        modifier = Modifier.weight(1f),
                        tone = RoyalButtonTone.NAVY,
                        icon = Icons.Filled.Refresh,
                        testTag = "victory_replay_button"
                    )
                }
            }
        }
    }
}

@Composable
fun LevelFailedDialog(vm: GameViewModel) {
    val active by vm.activeLevel.collectAsStateWithLifecycle()
    val strings by vm.strings.collectAsStateWithLifecycle()
    val isEditorPlaytest by vm.isEditorPlaytest.collectAsStateWithLifecycle()
    val state = active ?: return

    val title = if (state.level.nightmareScenario != null) strings.kingDoomedTitle else strings.levelFailed

    Dialog(onDismissRequest = {}) {
        RoyalPanel(borderColor = RoyalColors.Crimson) {
            RoyalDialogHeader(
                title = title,
                subtitle = strings.levelPrefix(state.level.number),
                onClose = {
                    if (isEditorPlaytest) vm.exitPlaytestToEditor() else vm.navigateToMainMenuDirect()
                },
                closeContentDescription = if (isEditorPlaytest) strings.editorReturnButton else strings.mainMenu,
                icon = Icons.Filled.Warning,
                accentColor = RoyalColors.Crimson,
                closeTestTag = "defeat_close_button"
            )
            if (isEditorPlaytest) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = RoyalColors.Amethyst.copy(alpha = 0.25f),
                    border = BorderStroke(1.dp, RoyalColors.Amethyst)
                ) {
                    Text(
                        text = strings.editorPlaytestBanner,
                        style = MaterialTheme.typography.labelMedium,
                        color = RoyalColors.Cream,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = state.failureReason ?: strings.outOfMovesMessage,
                style = MaterialTheme.typography.bodyLarge,
                color = RoyalColors.CreamMuted
            )
            Spacer(Modifier.height(16.dp))
            RoyalButton(
                text = strings.retry,
                onClick = { vm.replayCurrentLevel() },
                modifier = Modifier.fillMaxWidth(),
                tone = RoyalButtonTone.CRIMSON,
                icon = Icons.Filled.Refresh,
                testTag = "defeat_retry_button"
            )
            if (isEditorPlaytest) {
                Spacer(Modifier.height(8.dp))
                RoyalButton(
                    text = strings.editorReturnButton,
                    onClick = { vm.exitPlaytestToEditor() },
                    modifier = Modifier.fillMaxWidth(),
                    tone = RoyalButtonTone.AMETHYST,
                    icon = Icons.AutoMirrored.Filled.ExitToApp,
                    testTag = "defeat_return_editor_button"
                )
            } else {
                if (state.level.nightmareScenario != null) {
                    Spacer(Modifier.height(8.dp))
                    RoyalButton(
                        text = strings.skipNightmare,
                        onClick = { vm.skipCurrentNightmare() },
                        modifier = Modifier.fillMaxWidth(),
                        tone = RoyalButtonTone.AMETHYST,
                        icon = Icons.Filled.FastForward,
                        testTag = "defeat_skip_nightmare_button"
                    )
                }
                Spacer(Modifier.height(8.dp))
                RoyalButton(
                    text = strings.mainMenu,
                    onClick = { vm.navigateToMainMenuDirect() },
                    modifier = Modifier.fillMaxWidth(),
                    tone = RoyalButtonTone.NAVY,
                    icon = Icons.Filled.Home,
                    testTag = "defeat_menu_button"
                )
            }
        }
    }
}

@Composable
fun PauseMenuDialog(vm: GameViewModel) {
    val strings by vm.strings.collectAsStateWithLifecycle()
    Dialog(onDismissRequest = { vm.closePause() }) {
        RoyalPanel {
            RoyalDialogHeader(
                title = strings.pause,
                onClose = { vm.closePause() },
                closeContentDescription = strings.resume,
                closeTestTag = "pause_close_button"
            )
            Spacer(Modifier.height(14.dp))
            RoyalButton(
                text = strings.resume,
                onClick = { vm.closePause() },
                modifier = Modifier.fillMaxWidth(),
                tone = RoyalButtonTone.EMERALD,
                icon = Icons.Filled.PlayArrow,
                testTag = "pause_resume_button"
            )
            Spacer(Modifier.height(8.dp))
            RoyalButton(
                text = strings.restart,
                onClick = { vm.requestRestartConfirm() },
                modifier = Modifier.fillMaxWidth(),
                tone = RoyalButtonTone.CYAN,
                icon = Icons.Filled.Refresh,
                testTag = "pause_restart_button"
            )
            Spacer(Modifier.height(8.dp))
            RoyalButton(
                text = strings.settings,
                onClick = { vm.openSettings() },
                modifier = Modifier.fillMaxWidth(),
                tone = RoyalButtonTone.CYAN,
                kitIconRes = R.drawable.ext_ic_gear,
                testTag = "pause_settings_button"
            )
            Spacer(Modifier.height(8.dp))
            RoyalButton(
                text = strings.mainMenu,
                onClick = { vm.requestExitConfirm() },
                modifier = Modifier.fillMaxWidth(),
                tone = RoyalButtonTone.CRIMSON,
                icon = Icons.AutoMirrored.Filled.ExitToApp,
                testTag = "pause_exit_button"
            )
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
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        RoyalPanel(borderColor = RoyalColors.Amber) {
            RoyalDialogHeader(
                title = title,
                onClose = onDismiss,
                closeContentDescription = cancelText,
                icon = Icons.Filled.Warning,
                accentColor = RoyalColors.Amber,
                closeTestTag = "confirm_close_button"
            )
            Spacer(Modifier.height(10.dp))
            Text(body, style = MaterialTheme.typography.bodyLarge, color = RoyalColors.CreamMuted)
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RoyalButton(
                    text = cancelText,
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                    tone = RoyalButtonTone.NAVY,
                    testTag = "confirm_cancel_button"
                )
                RoyalButton(
                    text = confirmText,
                    onClick = onConfirm,
                    modifier = Modifier.weight(1f),
                    tone = RoyalButtonTone.CRIMSON,
                    testTag = "confirm_ok_button"
                )
            }
        }
    }
}

@Composable
fun SettingsDialog(vm: GameViewModel) {
    val context = LocalContext.current
    val settings by vm.settings.collectAsStateWithLifecycle()
    val strings by vm.strings.collectAsStateWithLifecycle()
    val user by vm.currentUser.collectAsStateWithLifecycle()
    val isDeveloper by vm.isDeveloper.collectAsStateWithLifecycle()
    val isDeveloperEmail by vm.isDeveloperEmail.collectAsStateWithLifecycle()
    val isEmailVerified by vm.isEmailVerified.collectAsStateWithLifecycle()
    val isSigningIn by vm.isSigningIn.collectAsStateWithLifecycle()
    val authError by vm.authErrorMessage.collectAsStateWithLifecycle()
    val authInfo by vm.authInfoMessage.collectAsStateWithLifecycle()
    val otaState by vm.otaState.collectAsStateWithLifecycle()
    val resourceBusy by vm.resourceBusy.collectAsStateWithLifecycle()
    val resourceFailed by vm.resourceFailed.collectAsStateWithLifecycle()
    val backgroundsCached by vm.backgroundsCached.collectAsStateWithLifecycle()
    val albumDownload by vm.albumDownloadState.collectAsStateWithLifecycle()
    androidx.compose.runtime.LaunchedEffect(Unit) { vm.refreshResourceStatus() }

    Dialog(onDismissRequest = { vm.closeSettings() }) {
        RoyalPanel {
            RoyalDialogHeader(
                title = strings.settingsTitle,
                onClose = { vm.closeSettings() },
                closeContentDescription = strings.close,
                icon = Icons.Filled.Settings,
                kitIconRes = R.drawable.ext_ic_gear,
                closeTestTag = "settings_close_button"
            )
            Spacer(Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                VolumeSliderRow(
                    label = strings.masterVolume,
                    value = settings.masterVolume,
                    onValueChange = { v -> vm.updateSettings { it.copy(masterVolume = v) } }
                )
                VolumeSliderRow(
                    label = strings.musicVolume,
                    value = settings.musicVolume,
                    onValueChange = { v -> vm.updateSettings { it.copy(musicVolume = v) } }
                )
                VolumeSliderRow(
                    label = strings.sfxVolume,
                    value = settings.sfxVolume,
                    onValueChange = { v -> vm.updateSettings { it.copy(sfxVolume = v) } }
                )

                ToggleRow(
                    label = strings.musicToggle,
                    checked = settings.musicEnabled,
                    onCheckedChange = { c -> vm.updateSettings { it.copy(musicEnabled = c) } },
                    testTag = "settings_music_switch"
                )
                ToggleRow(
                    label = strings.sfxToggle,
                    checked = settings.sfxEnabled,
                    onCheckedChange = { c -> vm.updateSettings { it.copy(sfxEnabled = c) } },
                    testTag = "settings_sfx_switch"
                )
                ToggleRow(
                    label = strings.vibrationToggle,
                    checked = settings.vibrationEnabled,
                    onCheckedChange = { c -> vm.updateSettings { it.copy(vibrationEnabled = c) } },
                    testTag = "settings_vibration_switch"
                )
                Column(modifier = Modifier.fillMaxWidth()) {
                    ToggleRow(
                        label = strings.reduceMotionLabel,
                        checked = settings.reduceMotion,
                        onCheckedChange = { vm.toggleReduceMotion() },
                        testTag = "settings_reduce_motion_switch"
                    )
                    Text(
                        text = strings.reduceMotionHint,
                        style = MaterialTheme.typography.labelSmall,
                        color = RoyalColors.CreamMuted
                    )
                }

                // الموارد السحابية: التنزيل يدوي فقط من هذا الزر
                val albumReady = albumDownload.phase == AlbumDownloadPhase.READY
                val allReady = albumReady && backgroundsCached >= CloudBackgrounds.COUNT
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(strings.resourcesTitle, style = MaterialTheme.typography.titleMedium, color = RoyalColors.Cream)
                    Text(
                        text = strings.resourcesDesc,
                        style = MaterialTheme.typography.labelSmall,
                        color = RoyalColors.CreamMuted
                    )
                    Text(
                        text = strings.resourcesStatusFormat.format(
                            if (albumReady) "${albumDownload.totalFiles} / ${albumDownload.totalFiles}"
                            else "${albumDownload.completedFiles} / ${albumDownload.totalFiles.coerceAtLeast(115)}",
                            backgroundsCached.toString(),
                            CloudBackgrounds.COUNT.toString()
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = RoyalColors.Cyan
                    )
                    if (resourceBusy) {
                        androidx.compose.material3.LinearProgressIndicator(
                            progress = { albumDownload.progressFraction },
                            modifier = Modifier.fillMaxWidth().height(8.dp),
                            color = RoyalColors.Emerald,
                            trackColor = RoyalColors.NavyDeep
                        )
                    }
                    if (resourceFailed && !resourceBusy) {
                        Text(
                            text = strings.resourcesFailed,
                            style = MaterialTheme.typography.bodySmall,
                            color = RoyalColors.Crimson
                        )
                    }
                    RoyalButton(
                        text = when {
                            resourceBusy -> strings.resourcesDownloading
                            allReady -> strings.resourcesDone
                            else -> strings.resourcesDownload
                        },
                        onClick = { vm.startResourceDownload() },
                        enabled = !resourceBusy && !allReady,
                        tone = RoyalButtonTone.GOLD,
                        icon = Icons.Filled.CloudSync,
                        testTag = "settings_download_resources_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Text(strings.languageLabel, style = MaterialTheme.typography.titleMedium, color = RoyalColors.Cream)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = settings.language == GameLanguage.AR,
                        onClick = { vm.toggleLanguage(GameLanguage.AR) },
                        label = { Text(strings.arabicOption) },
                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp).testTag("settings_lang_ar"),
                        colors = royalChipColors()
                    )
                    FilterChip(
                        selected = settings.language == GameLanguage.EN,
                        onClick = { vm.toggleLanguage(GameLanguage.EN) },
                        label = { Text(strings.englishOption) },
                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp).testTag("settings_lang_en"),
                        colors = royalChipColors()
                    )
                }

                Text(strings.graphicsQualityLabel, style = MaterialTheme.typography.titleMedium, color = RoyalColors.Cream)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        GraphicsQuality.LOW to strings.qualityLow,
                        GraphicsQuality.MEDIUM to strings.qualityMedium,
                        GraphicsQuality.HIGH to strings.qualityHigh
                    ).forEach { (q, lbl) ->
                        FilterChip(
                            selected = settings.graphicsQuality == q,
                            onClick = { vm.setGraphicsQuality(q) },
                            label = { Text(lbl) },
                            modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp).testTag("settings_quality_${q.name.lowercase()}"),
                            colors = royalChipColors()
                        )
                    }
                }

                // GitHub OTA status & Sync
                val sourceLabel = when (otaState.sourceLabel) {
                    OtaSourceLabel.GITHUB -> strings.serverSourceGithub
                    OtaSourceLabel.BUNDLED -> strings.serverSourceLocal
                    OtaSourceLabel.CACHE -> strings.serverSourceCache
                    OtaSourceLabel.LOCAL_FILE -> strings.serverSourceLocalFile
                    OtaSourceLabel.NONE -> strings.serverOffline
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = RoyalColors.NavyCard,
                    border = BorderStroke(1.dp, RoyalColors.Cyan.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "${strings.serverSyncLabel}: $sourceLabel (Rev #${otaState.revision})",
                            style = MaterialTheme.typography.labelLarge,
                            color = RoyalColors.Cyan
                        )
                        RoyalButton(
                            text = if (otaState.phase == OtaSyncPhase.SYNCING) strings.serverSyncing else strings.syncNowButton,
                            onClick = { vm.syncOtaNow(isAuto = false) },
                            enabled = otaState.phase != OtaSyncPhase.SYNCING,
                            tone = RoyalButtonTone.CYAN,
                            icon = Icons.Filled.CloudSync,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            testTag = "settings_ota_sync_button"
                        )
                        otaState.pendingUpdate?.let { pending ->
                            RoyalButton(
                                text = "${strings.inGameUpdateInstallButton} (Rev #${pending.diff.newRevision})",
                                onClick = {
                                    vm.closeSettings()
                                    vm.openPendingUpdateDialog()
                                },
                                tone = RoyalButtonTone.EMERALD,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                testTag = "settings_ota_install_pending_button"
                            )
                        }
                    }
                }

                if (user == null) {
                    RoyalButton(
                        text = strings.signInButton,
                        onClick = {
                            vm.closeSettings()
                            vm.openAuthPrompt()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        tone = RoyalButtonTone.EMERALD,
                        icon = Icons.Filled.VerifiedUser,
                        testTag = "settings_signin_button"
                    )
                } else {
                    if (isDeveloperEmail && !isEmailVerified) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = RoyalColors.NavyCard,
                            border = BorderStroke(1.2.dp, RoyalColors.Amber.copy(alpha = 0.7f))
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = strings.devUnverifiedTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = RoyalColors.Amber
                                )
                                Text(
                                    text = strings.devUnverifiedBody(user?.email.orEmpty()),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = RoyalColors.CreamMuted
                                )
                                if (!authInfo.isNullOrBlank()) {
                                    Text(
                                        text = authInfo.orEmpty(),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = RoyalColors.Emerald
                                    )
                                } else if (!authError.isNullOrBlank()) {
                                    Text(
                                        text = authError.orEmpty(),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = RoyalColors.Crimson
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    RoyalButton(
                                        text = strings.resendVerificationButton,
                                        onClick = { vm.resendEmailVerification() },
                                        enabled = !isSigningIn,
                                        modifier = Modifier.weight(1f),
                                        tone = RoyalButtonTone.GOLD,
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                        testTag = "settings_resend_verification_button"
                                    )
                                    RoyalButton(
                                        text = strings.refreshVerificationButton,
                                        onClick = { vm.refreshUserVerification(silent = false) },
                                        enabled = !isSigningIn,
                                        modifier = Modifier.weight(1f),
                                        tone = RoyalButtonTone.EMERALD,
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                        testTag = "settings_refresh_verification_button"
                                    )
                                }
                            }
                        }
                    }

                    RoyalButton(
                        text = "${strings.signOut} (${user?.email.orEmpty()})",
                        onClick = {
                            vm.signOut(context)
                            vm.closeSettings()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        tone = RoyalButtonTone.CRIMSON,
                        icon = Icons.AutoMirrored.Filled.Logout,
                        testTag = "settings_signout_button"
                    )
                }

                if (isDeveloper) {
                    RoyalButton(
                        text = strings.devConsoleOpenStudioButton,
                        onClick = {
                            vm.closeSettings()
                            vm.navigateToDevConsole()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        tone = RoyalButtonTone.AMETHYST,
                        icon = Icons.Filled.AdminPanelSettings,
                        testTag = "settings_dev_console_button"
                    )
                }

                RoyalButton(
                    text = strings.resetSettings,
                    onClick = { vm.resetSettingsToDefault() },
                    modifier = Modifier.fillMaxWidth(),
                    tone = RoyalButtonTone.NAVY,
                    icon = Icons.Filled.Refresh,
                    testTag = "settings_reset_button"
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
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = RoyalColors.Cream)
            Text("${(value * 100).toInt()}%", style = MaterialTheme.typography.labelLarge, color = RoyalColors.Gold)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            colors = SliderDefaults.colors(
                thumbColor = RoyalColors.Gold,
                activeTrackColor = RoyalColors.Gold,
                inactiveTrackColor = RoyalColors.NavyElevated
            )
        )
    }
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = RoyalColors.Cream)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = RoyalColors.NavyDeep,
                checkedTrackColor = RoyalColors.Gold,
                uncheckedThumbColor = RoyalColors.CreamMuted,
                uncheckedTrackColor = RoyalColors.NavyElevated
            )
        )
    }
}

@Composable
private fun royalChipColors() = FilterChipDefaults.filterChipColors(
    selectedContainerColor = RoyalColors.Gold,
    selectedLabelColor = RoyalColors.NavyDeep,
    containerColor = RoyalColors.NavyCard,
    labelColor = RoyalColors.CreamMuted
)
