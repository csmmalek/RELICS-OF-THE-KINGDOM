package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.cloud.AuthFailure
import com.example.cloud.AuthHelper
import com.example.cloud.FirebaseGameRepository
import com.example.cloud.OnlineViewModel
import com.example.i18n.GameLanguage
import com.example.model.AccountStatus
import com.example.model.BoardPhase
import com.example.model.CloudUiState
import com.example.model.CloudUserProfile
import com.example.model.PlayerProfile
import com.example.model.PowerUpType
import com.example.model.ScreenRoute
import com.example.ui.GameUiState
import com.example.ui.GameViewModel
import com.example.ui.screens.AuthPromptDialog
import com.example.ui.screens.UpdatePrompt
import com.example.ui.screens.AvatarPickerDialog
import com.example.ui.screens.ConfirmActionDialog
import com.example.ui.screens.DailyRewardsDialog
import com.example.ui.screens.DeveloperConsoleDialog
import com.example.ui.screens.GameplayScreen
import com.example.ui.screens.LevelFailedDialog
import com.example.ui.screens.LevelMapScreen
import com.example.ui.screens.LevelVictoryDialog
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.NightmareHubScreen
import com.example.ui.screens.OnlineHubScreen
import com.example.ui.screens.PauseMenuDialog
import com.example.ui.screens.QuestsAndAchievementsDialog
import com.example.ui.screens.RelicHallDialog
import com.example.ui.screens.SettingsDialog
import com.example.ui.screens.ShopDialog
import com.example.ui.theme.RelicsTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.delay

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
                UpdatePrompt(uiState.strings)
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
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val isFirebaseReady = remember(context) { AuthHelper.isFirebaseConfigured(context) }
    val currentUser by AuthHelper.authStateFlow(context).collectAsStateWithLifecycle(
        initialValue = if (isFirebaseReady) Firebase.auth.currentUser else null
    )
    var isSigningIn by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.updateAuthStatus(AuthHelper.hasSession(context))
    }

    LaunchedEffect(currentUser?.uid) {
        viewModel.updateAuthStatus(currentUser != null)
    }

    val isDeveloper = AuthHelper.isDeveloperUser(currentUser)

    fun authMessage(failure: AuthFailure): String = when (failure) {
        AuthFailure.NOT_CONFIGURED -> strings.authErrNotConfigured
        AuthFailure.INVALID_EMAIL -> strings.authErrInvalidEmail
        AuthFailure.WEAK_PASSWORD -> strings.authErrWeakPassword
        AuthFailure.WRONG_CREDENTIALS -> strings.authErrWrongCredentials
        AuthFailure.EMAIL_IN_USE -> strings.authErrEmailInUse
        AuthFailure.NETWORK -> strings.authErrNetwork
        AuthFailure.GENERIC -> strings.authErrGeneric
    }

    val submitEmailAuth: (String, String, Boolean) -> Unit = { email, password, createAccount ->
        if (!isSigningIn) {
            isSigningIn = true
            viewModel.setAuthError(null)
            AuthHelper.signInWithEmail(
                context = context,
                email = email,
                password = password,
                createAccount = createAccount,
                scope = scope,
                onSuccess = {
                    isSigningIn = false
                    viewModel.updateAuthStatus(true)
                },
                onFailure = { failure ->
                    isSigningIn = false
                    viewModel.setAuthError(authMessage(failure))
                }
            )
        }
    }

    val requestPasswordReset: (String) -> Unit = { email ->
        if (!isSigningIn) {
            isSigningIn = true
            viewModel.setAuthError(null)
            AuthHelper.sendPasswordReset(
                context = context,
                email = email,
                scope = scope,
                onSuccess = {
                    isSigningIn = false
                    viewModel.setAuthError(strings.passwordResetSent)
                },
                onFailure = { failure ->
                    isSigningIn = false
                    viewModel.setAuthError(authMessage(failure))
                }
            )
        }
    }

    val user = currentUser
    if (user != null) {
        key(user.uid) {
            val onlineViewModel: OnlineViewModel = viewModel(
                key = user.uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY])
                        OnlineViewModel(
                            repository = FirebaseGameRepository(app),
                            currentUserId = user.uid,
                            isDeveloper = isDeveloper,
                            defaultDisplayName = user.displayName ?: "Hero"
                        )
                    }
                }
            )

            val remoteConfig by onlineViewModel.gameConfig.collectAsStateWithLifecycle()
            LaunchedEffect(remoteConfig) {
                viewModel.applyRemoteGameConfig(remoteConfig)
            }

            val cloudProfileState by onlineViewModel.myCloudProfile.collectAsStateWithLifecycle()
            var initialSyncSettled by remember(user.uid) { mutableStateOf(false) }
            var lastCloudStamp by remember(user.uid) { mutableStateOf<String?>(null) }
            var lastPushedSignature by remember(user.uid) { mutableStateOf<String?>(null) }
            var lastCloudSignature by remember(user.uid) { mutableStateOf<String?>(null) }

            LaunchedEffect(cloudProfileState) {
                val successState = cloudProfileState as? CloudUiState.Success ?: return@LaunchedEffect
                val cloud = successState.data
                if (!initialSyncSettled) {
                    if (cloud == null) {
                        val sig = profileSyncSignature(uiState.profile)
                        lastPushedSignature = sig
                        onlineViewModel.syncLocalProfile(uiState.profile)
                        initialSyncSettled = true
                    } else {
                        lastCloudStamp = cloudStamp(cloud)
                        lastCloudSignature = cloudSyncSignature(cloud)
                        viewModel.mergeFromCloudSnapshot(cloud, forceRemoteEconomy = false)
                        initialSyncSettled = true
                    }
                } else if (cloud != null) {
                    val stamp = cloudStamp(cloud)
                    if (stamp != lastCloudStamp) {
                        lastCloudStamp = stamp
                        lastCloudSignature = cloudSyncSignature(cloud)
                        viewModel.mergeFromCloudSnapshot(cloud, forceRemoteEconomy = true)
                    }
                }
            }

            LaunchedEffect(uiState.profile, initialSyncSettled) {
                if (!initialSyncSettled) return@LaunchedEffect
                val sig = profileSyncSignature(uiState.profile)
                if (sig != lastPushedSignature && sig != lastCloudSignature) {
                    delay(300L)
                    lastPushedSignature = sig
                    onlineViewModel.syncLocalProfile(uiState.profile)
                }
            }

            RelicsAppScaffold(
                uiState = uiState,
                viewModel = viewModel,
                onlineViewModel = onlineViewModel,
                isDeveloper = isDeveloper,
                userEmail = user.email,
                isSigningIn = isSigningIn,
                onEmailAuth = submitEmailAuth,
                onPasswordReset = requestPasswordReset,
                onSignOut = {
                    AuthHelper.signOut(context = context) {
                        viewModel.updateAuthStatus(false)
                    }
                }
            )
        }
    } else {
        RelicsAppScaffold(
            uiState = uiState,
            viewModel = viewModel,
            onlineViewModel = null,
            isDeveloper = false,
            userEmail = null,
            isSigningIn = isSigningIn,
            onEmailAuth = submitEmailAuth,
            onPasswordReset = requestPasswordReset,
            onSignOut = {}
        )
    }
}

@Composable
private fun RelicsAppScaffold(
    uiState: GameUiState,
    viewModel: GameViewModel,
    onlineViewModel: OnlineViewModel?,
    isDeveloper: Boolean,
    userEmail: String?,
    isSigningIn: Boolean,
    onEmailAuth: (String, String, Boolean) -> Unit,
    onPasswordReset: (String) -> Unit,
    onSignOut: () -> Unit
) {
    val strings = uiState.strings

    BackHandler(
        enabled = uiState.route != ScreenRoute.MAIN_MENU ||
            uiState.showSettingsDialog ||
            uiState.showPauseDialog ||
            uiState.showExitConfirmDialog ||
            uiState.showRestartConfirmDialog ||
            uiState.showShopDialog ||
            uiState.showDailyDialog ||
            uiState.showQuestsDialog ||
            uiState.showRelicHallDialog ||
            uiState.showAuthPromptDialog ||
            uiState.showAvatarPickerDialog ||
            uiState.showDevConsoleDialog ||
            uiState.levelPreviewTarget != null
    ) {
        when {
            uiState.showAuthPromptDialog -> if (!isSigningIn) viewModel.dismissAuthPrompt()
            uiState.showAvatarPickerDialog -> viewModel.closeAvatarPicker()
            uiState.showDevConsoleDialog -> viewModel.closeDevConsole()
            uiState.showExitConfirmDialog -> viewModel.dismissExitConfirm()
            uiState.showRestartConfirmDialog -> viewModel.dismissRestartConfirm()
            uiState.showSettingsDialog -> viewModel.closeSettings()
            uiState.showPauseDialog -> viewModel.closePause()
            uiState.showShopDialog -> viewModel.closeShop()
            uiState.showDailyDialog -> viewModel.closeDaily()
            uiState.showQuestsDialog -> viewModel.closeQuests()
            uiState.showRelicHallDialog -> viewModel.closeRelicHall()
            uiState.levelPreviewTarget != null -> viewModel.dismissLevelPreview()
            uiState.route == ScreenRoute.GAMEPLAY -> viewModel.openPause()
            uiState.route == ScreenRoute.LEVEL_MAP ||
                uiState.route == ScreenRoute.NIGHTMARE_HUB ||
                uiState.route == ScreenRoute.ONLINE_HUB -> viewModel.navigateToMainMenuDirect()
        }
    }

    Crossfade(targetState = uiState.route, label = "screenRoute") { currentRoute ->
        when (currentRoute) {
            ScreenRoute.MAIN_MENU -> MainMenuScreen(
                uiState = uiState,
                isDeveloper = isDeveloper,
                onPlayMap = viewModel::openLevelMap,
                onQuickPlayCurrent = { viewModel.startLevel(uiState.profile.highestUnlockedLevel) },
                onOpenNightmareHub = viewModel::openNightmareHub,
                onOpenOnlineHub = viewModel::openOnlineHub,
                onOpenAvatarPicker = viewModel::openAvatarPicker,
                onOpenAuthPrompt = viewModel::openAuthPrompt,
                onOpenShop = viewModel::openShop,
                onOpenDaily = viewModel::openDaily,
                onOpenQuests = viewModel::openQuests,
                onOpenRelicHall = viewModel::openRelicHall,
                onOpenSettings = viewModel::openSettings,
                onToggleSound = viewModel::toggleQuickSound
            )
            ScreenRoute.LEVEL_MAP -> LevelMapScreen(
                uiState = uiState,
                onBack = viewModel::navigateToMainMenuDirect,
                onOpenSettings = viewModel::openSettings,
                onSelectLevel = viewModel::openLevelPreview,
                onDismissPreview = viewModel::dismissLevelPreview,
                onStartLevel = viewModel::startLevel,
                onSkipNightmare = viewModel::skipNightmareLevel
            )
            ScreenRoute.NIGHTMARE_HUB -> NightmareHubScreen(
                uiState = uiState,
                onBack = viewModel::navigateToMainMenuDirect,
                onPlayNightmare = viewModel::startLevel,
                onSkipNightmare = viewModel::skipNightmareLevel
            )
            ScreenRoute.ONLINE_HUB -> {
                if (onlineViewModel != null) {
                    OnlineHubScreen(
                        uiState = uiState,
                        onlineViewModel = onlineViewModel,
                        onBack = viewModel::navigateToMainMenuDirect,
                        onOpenAvatars = viewModel::openAvatarPicker,
                        onClaimEvent = viewModel::claimLiveEvent
                    )
                }
            }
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

    val active = uiState.activeLevel
    if (uiState.route == ScreenRoute.GAMEPLAY && active != null) {
        when (active.phase) {
            BoardPhase.VICTORY -> LevelVictoryDialog(
                strings = strings,
                levelState = active,
                bestScore = uiState.profile.levelBestScores[active.level.number] ?: 0,
                onNextLevel = { viewModel.startLevel(active.level.number + 1) },
                onReplay = { viewModel.startLevel(active.level.number) },
                onMainMenu = viewModel::navigateToMainMenuDirect
            )
            BoardPhase.DEFEAT -> LevelFailedDialog(
                strings = strings,
                levelState = active,
                onRetry = { viewModel.startLevel(active.level.number) },
                onSkipNightmare = if (active.level.isNightmare && active.level.number <= uiState.profile.highestUnlockedLevel) {
                    { viewModel.skipNightmareLevel(active.level.number) }
                } else null,
                onMainMenu = viewModel::navigateToMainMenuDirect
            )
            else -> Unit
        }
    }

    if (uiState.showPauseDialog) {
        PauseMenuDialog(
            strings = strings,
            onResume = viewModel::closePause,
            onRestart = viewModel::requestRestartLevel,
            onOpenSettings = viewModel::openSettings,
            onMainMenu = viewModel::requestExitLevel
        )
    }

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

    if (uiState.showShopDialog) {
        ShopDialog(
            strings = strings,
            profile = uiState.profile,
            onBuyOffer = viewModel::buyShopOffer,
            onClose = viewModel::closeShop
        )
    }

    if (uiState.showDailyDialog) {
        DailyRewardsDialog(
            strings = strings,
            profile = uiState.profile,
            isReady = uiState.isDailyRewardReady,
            onClaim = viewModel::claimDailyReward,
            onClose = viewModel::closeDaily
        )
    }

    if (uiState.showQuestsDialog) {
        QuestsAndAchievementsDialog(
            strings = strings,
            profile = uiState.profile,
            onClaimQuest = viewModel::claimQuest,
            onClaimAchievement = viewModel::claimAchievement,
            onClose = viewModel::closeQuests
        )
    }

    if (uiState.showRelicHallDialog) {
        RelicHallDialog(
            strings = strings,
            profile = uiState.profile,
            onUpgradeRelic = viewModel::upgradeOrRestoreRelic,
            onToggleEquip = viewModel::toggleEquipRelic,
            onClose = viewModel::closeRelicHall
        )
    }

    if (uiState.showSettingsDialog) {
        SettingsDialog(
            strings = strings,
            settings = uiState.settings,
            isSignedIn = uiState.isSignedIn,
            isDeveloper = isDeveloper,
            userEmail = userEmail,
            onUpdateSettings = viewModel::updateSettings,
            onToggleFeedback = viewModel::playSettingsToggleSfx,
            onResetSettings = viewModel::resetSettings,
            onSignIn = {
                viewModel.closeSettings()
                viewModel.openAuthPrompt()
            },
            onSignOut = {
                viewModel.closeSettings()
                onSignOut()
            },
            onOpenDevConsole = viewModel::openDevConsole,
            onClose = viewModel::closeSettings
        )
    }

    if (uiState.showAvatarPickerDialog) {
        AvatarPickerDialog(
            strings = strings,
            profile = uiState.profile,
            onSaveIdentity = { avatarId, name ->
                viewModel.selectAvatarAndName(avatarId, name)
                val safeName = name.trim().ifBlank { uiState.profile.displayName.ifBlank { "Hero" } }
                onlineViewModel?.updateIdentity(safeName, avatarId)
            },
            onClose = viewModel::closeAvatarPicker
        )
    }

    if (uiState.showAuthPromptDialog && !uiState.isSignedIn) {
        AuthPromptDialog(
            strings = strings,
            guestMaxLevel = uiState.guestMaxLevel,
            isSigningIn = isSigningIn,
            errorMessage = uiState.authErrorMessage,
            onSubmit = onEmailAuth,
            onForgotPassword = onPasswordReset,
            onContinueGuest = viewModel::dismissAuthPrompt
        )
    }

    if (uiState.showDevConsoleDialog && isDeveloper && onlineViewModel != null) {
        DeveloperConsoleDialog(
            strings = strings,
            onlineViewModel = onlineViewModel,
            onClose = viewModel::closeDevConsole
        )
    }
}

private fun profileSyncSignature(p: PlayerProfile): String {
    val pu = PowerUpType.entries.joinToString(",") { "${it.name}:${p.powerUps[it] ?: 0}" }
    return "${p.displayName}|${p.equippedAvatarId}|${p.highestUnlockedLevel}|${p.coins}|${p.totalStars}|${p.bestTotalScore}|${p.clearedNightmares.size}|${p.totalLevelsWon}|${p.claimedEventIds.size}|$pu"
}

private fun cloudSyncSignature(c: CloudUserProfile): String {
    val pu = PowerUpType.entries.joinToString(",") { "${it.name}:${c.powerUps[it.name] ?: 0L}" }
    return "${c.displayName}|${c.equippedAvatarId}|${c.highestUnlockedLevel}|${c.coins}|${c.totalStars}|${c.bestScore}|${c.nightmaresCleared}|${c.totalLevelsWon}|${c.claimedEventIds.size}|$pu"
}

private fun cloudStamp(c: CloudUserProfile): String {
    val ts = c.updatedAt?.let { "${it.seconds}.${it.nanoseconds}" } ?: "none"
    return "${cloudSyncSignature(c)}|${AccountStatus.safeParse(c.accountStatus).name}|$ts"
}
