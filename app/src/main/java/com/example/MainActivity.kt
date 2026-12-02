package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.i18n.GameLanguage
import com.example.model.BoardPhase
import com.example.model.ScreenRoute
import com.example.ui.GameUiState
import com.example.ui.GameViewModel
import com.example.ui.screens.ConfirmActionDialog
import com.example.ui.screens.GameplayScreen
import com.example.ui.screens.LevelFailedDialog
import com.example.ui.screens.LevelMapScreen
import com.example.ui.screens.LevelVictoryDialog
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.PauseMenuDialog
import com.example.ui.screens.SettingsDialog
import com.example.ui.theme.RelicsTheme

class MainActivity : ComponentActivity() {

    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val isArabic = uiState.settings.language == GameLanguage.ARABIC
            RelicsTheme(isArabic = isArabic) {
                RelicsGameApp(uiState = uiState, viewModel = viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.onLifecycleResume()
    }

    override fun onPause() {
        viewModel.onLifecyclePause()
        super.onPause()
    }
}

@Composable
private fun RelicsGameApp(
    uiState: GameUiState,
    viewModel: GameViewModel
) {
    val strings = uiState.strings

    BackHandler(enabled = uiState.route != ScreenRoute.MAIN_MENU ||
        uiState.showSettingsDialog ||
        uiState.showPauseDialog ||
        uiState.showExitConfirmDialog ||
        uiState.showRestartConfirmDialog ||
        uiState.levelPreviewTarget != null
    ) {
        when {
            uiState.showExitConfirmDialog -> viewModel.dismissExitConfirm()
            uiState.showRestartConfirmDialog -> viewModel.dismissRestartConfirm()
            uiState.showSettingsDialog -> viewModel.closeSettings()
            uiState.showPauseDialog -> viewModel.closePause()
            uiState.levelPreviewTarget != null -> viewModel.dismissLevelPreview()
            uiState.route == ScreenRoute.GAMEPLAY -> viewModel.openPause()
            uiState.route == ScreenRoute.LEVEL_MAP -> viewModel.navigateToMainMenuDirect()
        }
    }

    Crossfade(targetState = uiState.route, label = "screenRoute") { currentRoute ->
        when (currentRoute) {
            ScreenRoute.MAIN_MENU -> MainMenuScreen(
                uiState = uiState,
                onPlayMap = viewModel::openLevelMap,
                onQuickPlayCurrent = { viewModel.startLevel(uiState.profile.highestUnlockedLevel) },
                onOpenSettings = viewModel::openSettings,
                onToggleSound = viewModel::toggleQuickSound
            )
            ScreenRoute.LEVEL_MAP -> LevelMapScreen(
                uiState = uiState,
                onBack = viewModel::navigateToMainMenuDirect,
                onOpenSettings = viewModel::openSettings,
                onSelectLevel = viewModel::openLevelPreview,
                onDismissPreview = viewModel::dismissLevelPreview,
                onStartLevel = viewModel::startLevel
            )
            ScreenRoute.GAMEPLAY -> {
                val activeLevel = uiState.activeLevel
                if (activeLevel != null) {
                    GameplayScreen(
                        uiState = uiState,
                        levelState = activeLevel,
                        onTileTapped = viewModel::onTileTapped,
                        onSwipeSwap = viewModel::onSwipeSwap,
                        onSelectPowerUp = viewModel::selectPowerUp,
                        onPause = viewModel::openPause,
                        onOpenSettings = viewModel::openSettings
                    )
                }
            }
        }
    }

    // Active Gameplay Result Modals
    val active = uiState.activeLevel
    if (uiState.route == ScreenRoute.GAMEPLAY && active != null) {
        when (active.phase) {
            BoardPhase.VICTORY -> LevelVictoryDialog(
                strings = strings,
                levelState = active,
                onNextLevel = { viewModel.startLevel(active.level.number + 1) },
                onMainMenu = viewModel::navigateToMainMenuDirect
            )
            BoardPhase.DEFEAT -> LevelFailedDialog(
                strings = strings,
                levelState = active,
                onRetry = { viewModel.startLevel(active.level.number) },
                onMainMenu = viewModel::navigateToMainMenuDirect
            )
            else -> Unit
        }
    }

    // Pause Menu Modal
    if (uiState.showPauseDialog) {
        PauseMenuDialog(
            strings = strings,
            onResume = viewModel::closePause,
            onRestart = viewModel::requestRestartLevel,
            onOpenSettings = viewModel::openSettings,
            onMainMenu = viewModel::requestExitLevel
        )
    }

    // Exit Confirmation Modal
    if (uiState.showExitConfirmDialog) {
        ConfirmActionDialog(
            title = strings.confirmExitTitle,
            body = strings.confirmExitBody,
            confirmText = strings.confirm,
            cancelText = strings.cancel,
            onConfirm = viewModel::navigateToMainMenuDirect,
            onCancel = viewModel::dismissExitConfirm
        )
    }

    // Restart Confirmation Modal
    if (uiState.showRestartConfirmDialog) {
        ConfirmActionDialog(
            title = strings.restart,
            body = strings.confirmRestartBody,
            confirmText = strings.confirm,
            cancelText = strings.cancel,
            onConfirm = viewModel::confirmRestartLevel,
            onCancel = viewModel::dismissRestartConfirm
        )
    }

    // Settings Modal
    if (uiState.showSettingsDialog) {
        SettingsDialog(
            strings = strings,
            settings = uiState.settings,
            onUpdateSettings = viewModel::updateSettings,
            onToggleFeedback = viewModel::playSettingsToggleSfx,
            onResetSettings = viewModel::resetSettings,
            onClose = viewModel::closeSettings
        )
    }
}
