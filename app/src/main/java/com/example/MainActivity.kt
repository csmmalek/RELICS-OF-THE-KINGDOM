package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.relics.model.AccountStatus
import com.example.relics.model.BoardPhase
import com.example.relics.model.GameLanguage
import com.example.relics.model.ScreenRoute
import com.example.relics.storage.CloudMediaPackManager
import com.example.relics.ui.dialogs.AuthPromptDialog
import com.example.relics.ui.dialogs.AvatarPickerDialog
import com.example.relics.ui.dialogs.BannedLockoutGate
import com.example.relics.ui.dialogs.ConfirmActionDialog
import com.example.relics.ui.dialogs.DeveloperConsoleDialog
import com.example.relics.ui.dialogs.InGameUpdateDialog
import com.example.relics.ui.dialogs.LevelFailedDialog
import com.example.relics.ui.dialogs.LevelVictoryDialog
import com.example.relics.ui.dialogs.LiveEventsOtaDialog
import com.example.relics.ui.dialogs.MilestoneVaultDialog
import com.example.relics.ui.dialogs.PauseMenuDialog
import com.example.relics.ui.dialogs.PublicMailboxDialog
import com.example.relics.ui.dialogs.QuestsAndAchievementsDialog
import com.example.relics.ui.dialogs.RedeemGiftCodeDialog
import com.example.relics.ui.dialogs.RelicHallDialog
import com.example.relics.ui.dialogs.SettingsDialog
import com.example.relics.ui.dialogs.ShopDialog
import com.example.relics.ui.dialogs.SupportReportDialog
import com.example.relics.ui.dialogs.DailyRewardsDialog
import com.example.relics.ui.screens.DeveloperConsoleScreen
import com.example.relics.ui.screens.FeaturedEventScreen
import com.example.relics.ui.screens.FirebaseSecuritySelfTestScreen
import com.example.relics.ui.screens.GameplayScreen
import com.example.relics.ui.screens.LevelMapScreen
import com.example.relics.ui.screens.MainMenuScreen
import com.example.relics.ui.screens.NightmareHubScreen
import com.example.relics.ui.screens.OnlineHubScreen
import com.example.relics.ui.screens.PackOpenResultDialog
import com.example.relics.ui.screens.PlayerProfileScreen
import com.example.relics.ui.screens.RelicsAlbumScreen
import com.example.relics.ui.screens.RelicsPassScreen
import com.example.relics.ui.theme.RelicsTheme
import com.example.relics.ui.theme.RoyalColors
import com.example.relics.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
    private val gameViewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        CloudMediaPackManager.refresh(applicationContext)
        setContent {
            RelicsAppShell(vm = gameViewModel)
        }
    }

    override fun onPause() {
        super.onPause()
        gameViewModel.onAppPause()
    }

    override fun onResume() {
        super.onResume()
        gameViewModel.onAppResume()
    }
}

@Composable
private fun RelicsAppShell(vm: GameViewModel) {
    val route by vm.route.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val strings by vm.strings.collectAsStateWithLifecycle()
    val activeLevel by vm.activeLevel.collectAsStateWithLifecycle()

    val showSettings by vm.showSettingsDialog.collectAsStateWithLifecycle()
    val showPause by vm.showPauseDialog.collectAsStateWithLifecycle()
    val showExitConfirm by vm.showExitConfirmDialog.collectAsStateWithLifecycle()
    val showRestartConfirm by vm.showRestartConfirmDialog.collectAsStateWithLifecycle()
    val showShop by vm.showShopDialog.collectAsStateWithLifecycle()
    val showDaily by vm.showDailyDialog.collectAsStateWithLifecycle()
    val showQuests by vm.showQuestsDialog.collectAsStateWithLifecycle()
    val showRelicHall by vm.showRelicHallDialog.collectAsStateWithLifecycle()
    val showMilestoneVault by vm.showMilestoneVaultDialog.collectAsStateWithLifecycle()
    val showLiveEvents by vm.showLiveEventsDialog.collectAsStateWithLifecycle()
    val showInGameUpdate by vm.showInGameUpdateDialog.collectAsStateWithLifecycle()
    val showAuthPrompt by vm.showAuthPromptDialog.collectAsStateWithLifecycle()
    val showAvatarPicker by vm.showAvatarPickerDialog.collectAsStateWithLifecycle()
    val showDevConsole by vm.showDevConsoleDialog.collectAsStateWithLifecycle()
    val showMailbox by vm.showMailboxDialog.collectAsStateWithLifecycle()
    val showRedeemCode by vm.showRedeemCodeDialog.collectAsStateWithLifecycle()
    val showSupportReport by vm.showSupportReportDialog.collectAsStateWithLifecycle()
    val isDeveloper by vm.isDeveloper.collectAsStateWithLifecycle()
    val accountStatus by vm.accountStatus.collectAsStateWithLifecycle()
    val activeBanUntilMs by vm.activeBanUntilMs.collectAsStateWithLifecycle()
    val profile by vm.profile.collectAsStateWithLifecycle()
    val lastPackResult by vm.lastPackOpenResult.collectAsStateWithLifecycle()

    val nowMs = System.currentTimeMillis()
    val isAccountBanned = !isDeveloper && (
        accountStatus == AccountStatus.SUSPENDED ||
            activeBanUntilMs > nowMs ||
            profile.bannedUntilEpochMs > nowMs
        )

    val layoutDir = if (settings.language == GameLanguage.AR) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
        RelicsTheme(language = settings.language) {
            Scaffold(
                containerColor = RoyalColors.NavyDeep,
                contentWindowInsets = WindowInsets(0, 0, 0, 0)
            ) { _ ->
                Box(modifier = Modifier.fillMaxSize()) {
                    when (route) {
                        ScreenRoute.MAIN_MENU -> MainMenuScreen(vm = vm)
                        ScreenRoute.LEVEL_MAP -> LevelMapScreen(vm = vm)
                        ScreenRoute.NIGHTMARE_HUB -> NightmareHubScreen(vm = vm)
                        ScreenRoute.FEATURED_EVENT -> FeaturedEventScreen(vm = vm)
                        ScreenRoute.ONLINE_HUB -> OnlineHubScreen(vm = vm)
                        ScreenRoute.GAMEPLAY -> GameplayScreen(vm = vm)
                        ScreenRoute.PLAYER_PROFILE -> PlayerProfileScreen(vm = vm)
                        ScreenRoute.DEV_CONSOLE -> if (isDeveloper) DeveloperConsoleScreen(vm = vm) else MainMenuScreen(vm = vm)
                        ScreenRoute.RELICS_PASS -> RelicsPassScreen(vm = vm)
                        ScreenRoute.RELICS_ALBUM -> RelicsAlbumScreen(vm = vm)
                        ScreenRoute.SECURITY_SELF_TEST -> {
                            if (BuildConfig.DEBUG && isDeveloper) FirebaseSecuritySelfTestScreen(vm = vm)
                            else MainMenuScreen(vm = vm)
                        }
                    }

                    if (route == ScreenRoute.GAMEPLAY && activeLevel?.phase == BoardPhase.VICTORY) {
                        LevelVictoryDialog(vm = vm)
                    }
                    if (route == ScreenRoute.GAMEPLAY && activeLevel?.phase == BoardPhase.DEFEAT) {
                        LevelFailedDialog(vm = vm)
                    }
                    if (showPause && route == ScreenRoute.GAMEPLAY) {
                        BackHandler { vm.closePause() }
                        PauseMenuDialog(vm = vm)
                    }
                    if (showExitConfirm) {
                        BackHandler { vm.dismissExitConfirm() }
                        ConfirmActionDialog(
                            title = strings.confirmExitTitle,
                            body = strings.confirmExitBody,
                            confirmText = strings.confirm,
                            cancelText = strings.cancel,
                            onConfirm = { vm.navigateToMainMenuDirect() },
                            onDismiss = { vm.dismissExitConfirm() }
                        )
                    }
                    if (showRestartConfirm) {
                        BackHandler { vm.dismissRestartConfirm() }
                        ConfirmActionDialog(
                            title = strings.restart,
                            body = strings.confirmRestartBody,
                            confirmText = strings.confirm,
                            cancelText = strings.cancel,
                            onConfirm = { vm.confirmRestartLevel() },
                            onDismiss = { vm.dismissRestartConfirm() }
                        )
                    }
                    if (showSettings) {
                        BackHandler { vm.closeSettings() }
                        SettingsDialog(vm = vm)
                    }
                    if (showShop) {
                        BackHandler { vm.closeShop() }
                        ShopDialog(vm = vm)
                    }
                    if (showDaily) {
                        BackHandler { vm.closeDaily() }
                        DailyRewardsDialog(vm = vm)
                    }
                    if (showQuests) {
                        BackHandler { vm.closeQuests() }
                        QuestsAndAchievementsDialog(vm = vm)
                    }
                    if (showRelicHall) {
                        BackHandler { vm.closeRelicHall() }
                        RelicHallDialog(vm = vm)
                    }
                    if (showMilestoneVault) {
                        BackHandler { vm.closeMilestoneVault() }
                        MilestoneVaultDialog(vm = vm)
                    }
                    if (showLiveEvents) {
                        BackHandler { vm.closeLiveEvents() }
                        LiveEventsOtaDialog(vm = vm)
                    }
                    if (showInGameUpdate) {
                        InGameUpdateDialog(vm = vm)
                    }
                    if (showAuthPrompt) {
                        BackHandler { vm.dismissAuthPrompt() }
                        AuthPromptDialog(vm = vm)
                    }
                    if (showAvatarPicker) {
                        BackHandler { vm.closeAvatarPicker() }
                        AvatarPickerDialog(vm = vm)
                    }
                    if (showDevConsole && isDeveloper) {
                        BackHandler { vm.closeDevConsole() }
                        DeveloperConsoleDialog(vm = vm)
                    }
                    if (showMailbox) {
                        BackHandler { vm.closeMailbox() }
                        PublicMailboxDialog(vm = vm)
                    }
                    if (showRedeemCode) {
                        BackHandler { vm.closeRedeemCodeDialog() }
                        RedeemGiftCodeDialog(vm = vm)
                    }
                    if (showSupportReport) {
                        BackHandler { vm.closeSupportReportDialog() }
                        SupportReportDialog(vm = vm)
                    }
                    lastPackResult?.let { packRes ->
                        BackHandler { vm.clearPackOpenResult() }
                        PackOpenResultDialog(
                            result = packRes,
                            isAr = settings.language == GameLanguage.AR,
                            getBitmap = { path -> vm.getCachedAlbumBitmap(path) },
                            onDismiss = { vm.clearPackOpenResult() }
                        )
                    }
                    if (isAccountBanned) {
                        BannedLockoutGate(vm = vm)
                    }
                }
            }
        }
    }
}
