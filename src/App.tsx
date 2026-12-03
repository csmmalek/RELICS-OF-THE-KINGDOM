import React, { useEffect } from 'react';
import { ErrorBoundary } from './components/ErrorBoundary';
import { AuthPromptDialog, AvatarPickerDialog } from './components/dialogs/AuthAndAvatarDialogs';
import { DeveloperConsoleDialog } from './components/dialogs/DeveloperConsoleDialog';
import {
  ConfirmActionDialog,
  LevelFailedDialog,
  LevelVictoryDialog,
  PauseMenuDialog,
  SettingsDialog
} from './components/dialogs/GameDialogs';
import {
  DailyRewardsDialog,
  MilestoneVaultDialog,
  QuestsAndAchievementsDialog,
  RelicHallDialog,
  ShopDialog
} from './components/dialogs/MetaHubDialogs';
import { GameProvider, useGame } from './context/GameContext';
import { GameplayScreen } from './screens/GameplayScreen';
import { LevelMapScreen } from './screens/LevelMapScreen';
import { MainMenuScreen } from './screens/MainMenuScreen';
import { NightmareHubScreen } from './screens/NightmareHubScreen';
import { OnlineHubScreen } from './screens/OnlineHubScreen';

const KingdomShell: React.FC = () => {
  const {
    route,
    strings,
    activeLevel,
    levelPreviewTarget,
    showSettingsDialog,
    showPauseDialog,
    showExitConfirmDialog,
    showRestartConfirmDialog,
    showShopDialog,
    showDailyDialog,
    showQuestsDialog,
    showRelicHallDialog,
    showMilestoneVaultDialog,
    showAuthPromptDialog,
    showAvatarPickerDialog,
    showDevConsoleDialog,
    closeDevConsole,
    closeSettings,
    closeAvatarPicker,
    dismissAuthPrompt,
    closeShop,
    closeDaily,
    closeQuests,
    closeRelicHall,
    closeMilestoneVault,
    dismissExitConfirm,
    dismissRestartConfirm,
    confirmRestartLevel,
    navigateToMainMenuDirect,
    closePause,
    openPause,
    dismissLevelPreview
  } = useGame();

  // Escape key back navigation
  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      if (e.key !== 'Escape') return;
      if (showDevConsoleDialog) closeDevConsole();
      else if (showSettingsDialog) closeSettings();
      else if (showAvatarPickerDialog) closeAvatarPicker();
      else if (showAuthPromptDialog) dismissAuthPrompt();
      else if (showShopDialog) closeShop();
      else if (showDailyDialog) closeDaily();
      else if (showQuestsDialog) closeQuests();
      else if (showRelicHallDialog) closeRelicHall();
      else if (showMilestoneVaultDialog) closeMilestoneVault();
      else if (showExitConfirmDialog) dismissExitConfirm();
      else if (showRestartConfirmDialog) dismissRestartConfirm();
      else if (showPauseDialog) closePause();
      else if (levelPreviewTarget) dismissLevelPreview();
      else if (
        route === 'GAMEPLAY' &&
        activeLevel &&
        activeLevel.phase !== 'VICTORY' &&
        activeLevel.phase !== 'DEFEAT'
      ) {
        openPause();
      } else if (route !== 'MAIN_MENU' && route !== 'GAMEPLAY') {
        navigateToMainMenuDirect();
      }
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, [
    route,
    activeLevel,
    levelPreviewTarget,
    showDevConsoleDialog,
    showSettingsDialog,
    showAvatarPickerDialog,
    showAuthPromptDialog,
    showShopDialog,
    showDailyDialog,
    showQuestsDialog,
    showRelicHallDialog,
    showMilestoneVaultDialog,
    showExitConfirmDialog,
    showRestartConfirmDialog,
    showPauseDialog,
    closeDevConsole,
    closeSettings,
    closeAvatarPicker,
    dismissAuthPrompt,
    closeShop,
    closeDaily,
    closeQuests,
    closeRelicHall,
    closeMilestoneVault,
    dismissExitConfirm,
    dismissRestartConfirm,
    closePause,
    dismissLevelPreview,
    openPause,
    navigateToMainMenuDirect
  ]);

  return (
    <>
      {route === 'MAIN_MENU' && <MainMenuScreen />}
      {route === 'LEVEL_MAP' && <LevelMapScreen />}
      {route === 'NIGHTMARE_HUB' && <NightmareHubScreen />}
      {route === 'ONLINE_HUB' && <OnlineHubScreen />}
      {route === 'GAMEPLAY' && <GameplayScreen />}

      {route === 'GAMEPLAY' && activeLevel?.phase === 'VICTORY' && <LevelVictoryDialog />}
      {route === 'GAMEPLAY' && activeLevel?.phase === 'DEFEAT' && <LevelFailedDialog />}
      {showPauseDialog && <PauseMenuDialog />}
      {showExitConfirmDialog && (
        <ConfirmActionDialog
          title={strings.confirmExitTitle}
          body={strings.confirmExitBody}
          onConfirm={navigateToMainMenuDirect}
          onCancel={dismissExitConfirm}
        />
      )}
      {showRestartConfirmDialog && (
        <ConfirmActionDialog
          title={strings.restart}
          body={strings.confirmRestartBody}
          onConfirm={confirmRestartLevel}
          onCancel={dismissRestartConfirm}
        />
      )}
      {showSettingsDialog && <SettingsDialog />}
      {showShopDialog && <ShopDialog />}
      {showDailyDialog && <DailyRewardsDialog />}
      {showQuestsDialog && <QuestsAndAchievementsDialog />}
      {showRelicHallDialog && <RelicHallDialog />}
      {showMilestoneVaultDialog && <MilestoneVaultDialog />}
      {showAuthPromptDialog && <AuthPromptDialog />}
      {showAvatarPickerDialog && <AvatarPickerDialog />}
      {showDevConsoleDialog && <DeveloperConsoleDialog />}
    </>
  );
};

export function App() {
  return (
    <ErrorBoundary>
      <GameProvider>
        <KingdomShell />
      </GameProvider>
    </ErrorBoundary>
  );
}

export default App;
