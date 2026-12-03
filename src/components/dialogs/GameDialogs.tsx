import React from 'react';
import { Home, Play, RefreshCw, Settings, SkipForward } from 'lucide-react';
import { useGame } from '../../context/GameContext';
import { isNightmareLevel, LEVEL_CATALOG } from '../../data/levelCatalog';
import { GameLanguage, GraphicsQuality } from '../../types/game';
import { KingMascotCanvas } from '../KingdomVisuals';
import { PowerUpArtwork, RoyalCrownArtwork, VictoryVfxBurst } from '../PieceArtwork';
import {
  RoyalButton,
  RoyalDialogHeader,
  RoyalOverlayBackdrop,
  RoyalPanel,
  StarRatingRow
} from '../RoyalUi';

export const PauseMenuDialog: React.FC = () => {
  const {
    strings,
    closePause,
    requestRestartLevel,
    openSettings,
    requestExitLevel
  } = useGame();

  return (
    <RoyalOverlayBackdrop onDismiss={closePause}>
      <RoyalPanel className="w-full max-w-[400px] p-5 flex flex-col gap-4">
        <RoyalDialogHeader title={strings.pause} />
        <div className="flex flex-col gap-2.5">
          <RoyalButton
            text={strings.resume}
            onClick={closePause}
            style="PRIMARY_EMERALD"
            icon={<Play className="w-4 h-4 fill-current" />}
          />
          <RoyalButton
            text={strings.restart}
            onClick={() => {
              closePause();
              requestRestartLevel();
            }}
            style="SECONDARY_SAPPHIRE"
            icon={<RefreshCw className="w-4 h-4" />}
          />
          <RoyalButton
            text={strings.settings}
            onClick={() => {
              closePause();
              openSettings();
            }}
            style="GOLD_REWARD"
            icon={<Settings className="w-4 h-4" />}
          />
          <RoyalButton
            text={strings.mainMenu}
            onClick={() => {
              closePause();
              requestExitLevel();
            }}
            style="CRIMSON_DESTRUCTIVE"
            icon={<Home className="w-4 h-4" />}
          />
        </div>
      </RoyalPanel>
    </RoyalOverlayBackdrop>
  );
};

export const ConfirmActionDialog: React.FC<{
  title: string;
  body: string;
  onConfirm: () => void;
  onCancel: () => void;
}> = ({ title, body, onConfirm, onCancel }) => {
  const { strings } = useGame();

  return (
    <RoyalOverlayBackdrop onDismiss={onCancel}>
      <RoyalPanel className="w-full max-w-[400px] p-5 flex flex-col gap-4">
        <RoyalDialogHeader title={title} />
        <p className="text-sm sm:text-base text-[#FFF8EB] text-center leading-relaxed">{body}</p>
        <div className="flex gap-2.5">
          <RoyalButton
            text={strings.cancel}
            onClick={onCancel}
            style="SECONDARY_SAPPHIRE"
            className="flex-1"
          />
          <RoyalButton
            text={strings.confirm}
            onClick={onConfirm}
            style="CRIMSON_DESTRUCTIVE"
            className="flex-1"
          />
        </div>
      </RoyalPanel>
    </RoyalOverlayBackdrop>
  );
};

export const LevelVictoryDialog: React.FC = () => {
  const {
    profile,
    strings,
    activeLevel,
    startLevel,
    navigateToMainMenuDirect
  } = useGame();

  if (!activeLevel) return null;

  const hasNext = activeLevel.level.number < LEVEL_CATALOG.length;
  const isNightmare = isNightmareLevel(activeLevel.level);
  const header = isNightmare ? strings.kingSavedTitle : strings.levelComplete;
  const bestScore = Math.max(profile.levelBestScores[activeLevel.level.number] ?? 0, activeLevel.score);

  return (
    <RoyalOverlayBackdrop>
      <RoyalPanel className="w-full max-w-[420px] p-5 flex flex-col gap-3.5">
        <RoyalDialogHeader title={header} />

        <div className="relative flex flex-col items-center gap-2">
          <div className="relative flex items-center justify-center">
            <VictoryVfxBurst className="w-32 h-32 absolute opacity-85" />
            <KingMascotCanvas mood="CHEER" sizeClass="w-20 h-20 relative" />
          </div>
          <StarRatingRow stars={activeLevel.earnedStars} sizePx={36} />
          <div className="text-xl font-extrabold text-[#FFE598]">
            {strings.score}: {activeLevel.score}
          </div>
          <div className="text-xs font-bold text-[#FFF8EB]/80">
            {strings.bestScoreLabel}: {bestScore}
          </div>
        </div>

        <div className="rounded-2xl bg-[#10204A] border border-[#F2C14E]/65 p-3 flex flex-col items-center gap-2">
          <span className="text-xs font-bold text-[#C2D1F0]">{strings.rewardsEarned}</span>
          <div className="flex items-center justify-center gap-5">
            <div className="flex items-center gap-1.5">
              <RoyalCrownArtwork className="w-6 h-6" />
              <span className="text-sm font-extrabold text-[#FFE598]">
                +{activeLevel.coinsEarned} {strings.coinsLabel}
              </span>
            </div>
            {activeLevel.bonusPowerUpEarned && (
              <div className="flex items-center gap-1.5">
                <PowerUpArtwork powerUpType={activeLevel.bonusPowerUpEarned} className="w-6 h-6" />
                <span className="text-sm font-extrabold text-[#58E691]">
                  +{activeLevel.level.isBossStage ? 2 : 1}
                </span>
              </div>
            )}
          </div>
        </div>

        <div className="flex flex-col gap-2">
          {hasNext && (
            <RoyalButton
              text={strings.nextLevel}
              onClick={() => startLevel(activeLevel.level.number + 1)}
              style="PRIMARY_EMERALD"
              icon={<Play className="w-4 h-4 fill-current" />}
            />
          )}
          <div className="flex gap-2">
            <RoyalButton
              text={strings.replay}
              onClick={() => startLevel(activeLevel.level.number)}
              style="GOLD_REWARD"
              icon={<RefreshCw className="w-4 h-4" />}
              className="flex-1"
            />
            <RoyalButton
              text={strings.mainMenu}
              onClick={navigateToMainMenuDirect}
              style="SECONDARY_SAPPHIRE"
              icon={<Home className="w-4 h-4" />}
              className="flex-1"
            />
          </div>
        </div>
      </RoyalPanel>
    </RoyalOverlayBackdrop>
  );
};

export const LevelFailedDialog: React.FC = () => {
  const {
    profile,
    strings,
    activeLevel,
    startLevel,
    skipNightmareLevel,
    navigateToMainMenuDirect
  } = useGame();

  if (!activeLevel) return null;

  const isNightmare = isNightmareLevel(activeLevel.level);
  const header = isNightmare ? strings.kingDoomedTitle : strings.levelFailed;
  const reason = activeLevel.failureReason ?? strings.outOfMovesMessage;
  const canSkip =
    isNightmare && activeLevel.level.number === profile.highestUnlockedLevel;

  return (
    <RoyalOverlayBackdrop>
      <RoyalPanel className="w-full max-w-[400px] p-5 flex flex-col gap-3.5">
        <RoyalDialogHeader title={header} />

        <div className="flex flex-col items-center gap-2.5 text-center">
          <KingMascotCanvas mood="WORRIED" sizeClass="w-20 h-20" />
          <p className="text-sm sm:text-base text-[#FFF8EB] leading-relaxed">{reason}</p>
          <div className="text-lg font-extrabold text-[#FFE598]">
            {strings.score}: {activeLevel.score}
          </div>
        </div>

        <div className="flex flex-col gap-2">
          <RoyalButton
            text={strings.retry}
            onClick={() => startLevel(activeLevel.level.number)}
            style="PRIMARY_EMERALD"
            icon={<RefreshCw className="w-4 h-4" />}
          />
          {canSkip && (
            <RoyalButton
              text={strings.skipNightmare}
              onClick={() => skipNightmareLevel(activeLevel.level.number)}
              style="GOLD_REWARD"
              icon={<SkipForward className="w-4 h-4" />}
            />
          )}
          <RoyalButton
            text={strings.mainMenu}
            onClick={navigateToMainMenuDirect}
            style="CRIMSON_DESTRUCTIVE"
            icon={<Home className="w-4 h-4" />}
          />
        </div>
      </RoyalPanel>
    </RoyalOverlayBackdrop>
  );
};

export const SettingsDialog: React.FC = () => {
  const {
    strings,
    settings,
    isSignedIn,
    isDeveloper,
    currentUser,
    updateSettings,
    playSettingsToggleSfx,
    resetSettings,
    triggerGoogleSignIn,
    triggerSignOut,
    openDevConsole,
    closeSettings
  } = useGame();

  const qualities: Array<{ key: GraphicsQuality; label: string }> = [
    { key: 'LOW', label: strings.qualityLow },
    { key: 'MEDIUM', label: strings.qualityMedium },
    { key: 'HIGH', label: strings.qualityHigh }
  ];

  const languages: Array<{ key: GameLanguage; label: string }> = [
    { key: 'ar', label: strings.arabicOption },
    { key: 'en', label: strings.englishOption }
  ];

  return (
    <RoyalOverlayBackdrop onDismiss={closeSettings}>
      <RoyalPanel className="w-full max-w-[460px] p-5 flex flex-col gap-3">
        <RoyalDialogHeader title={strings.settingsTitle} />

        <div className="max-h-[65vh] overflow-y-auto pr-1 flex flex-col gap-2.5">
          {/* Cloud Account Strip */}
          <div className="rounded-2xl bg-[#10204A] border border-[#F2C14E]/60 p-3 flex flex-col gap-2">
            <div
              className={`text-sm font-extrabold ${
                isSignedIn ? 'text-[#58E691]' : 'text-[#FFE598]'
              }`}
            >
              {isSignedIn
                ? `${strings.linkedGoogleBadge}${
                    currentUser?.email ? `: ${currentUser.email}` : ''
                  }`
                : strings.guestModeBadge}
            </div>
            {isSignedIn ? (
              <RoyalButton
                text={strings.signOut}
                onClick={() => void triggerSignOut()}
                style="CRIMSON_DESTRUCTIVE"
                compact
              />
            ) : (
              <RoyalButton
                text={strings.signInWithGoogle}
                onClick={() => void triggerGoogleSignIn()}
                style="PRIMARY_EMERALD"
                compact
              />
            )}
            {isDeveloper && (
              <RoyalButton
                text={strings.devConsoleButton}
                onClick={openDevConsole}
                style="GOLD_REWARD"
                compact
              />
            )}
          </div>

          <VolumeSliderRow
            label={strings.masterVolume}
            value={settings.masterVolume}
            onChange={(v) => updateSettings((s) => ({ ...s, masterVolume: v }))}
          />
          <VolumeSliderRow
            label={strings.musicVolume}
            value={settings.musicVolume}
            onChange={(v) => updateSettings((s) => ({ ...s, musicVolume: v }))}
          />
          <VolumeSliderRow
            label={strings.sfxVolume}
            value={settings.sfxVolume}
            onChange={(v) => updateSettings((s) => ({ ...s, sfxVolume: v }))}
          />

          <ToggleRow
            label={strings.musicToggle}
            checked={settings.musicEnabled}
            onChange={(c) => {
              playSettingsToggleSfx();
              updateSettings((s) => ({ ...s, musicEnabled: c }));
            }}
          />
          <ToggleRow
            label={strings.sfxToggle}
            checked={settings.sfxEnabled}
            onChange={(c) => {
              playSettingsToggleSfx();
              updateSettings((s) => ({ ...s, sfxEnabled: c }));
            }}
          />
          <ToggleRow
            label={strings.vibrationToggle}
            checked={settings.vibrationEnabled}
            onChange={(c) => {
              playSettingsToggleSfx();
              updateSettings((s) => ({ ...s, vibrationEnabled: c }));
            }}
          />

          <div className="flex flex-col gap-1.5">
            <span className="text-xs font-extrabold text-[#FFE598]">{strings.languageLabel}</span>
            <div className="grid grid-cols-2 gap-2">
              {languages.map((lang) => {
                const selected = settings.language === lang.key;
                return (
                  <button
                    key={lang.key}
                    type="button"
                    onClick={() => {
                      playSettingsToggleSfx();
                      updateSettings((s) => ({ ...s, language: lang.key }));
                    }}
                    className={`rounded-xl border-[1.5px] py-2 text-xs font-extrabold cursor-pointer transition ${
                      selected
                        ? 'bg-[#1B8A49] border-[#58E691] text-[#FFF8EB]'
                        : 'bg-[#10204A] border-[#F2C14E]/50 text-[#FFF8EB]'
                    }`}
                  >
                    {lang.label}
                  </button>
                );
              })}
            </div>
          </div>

          <div className="flex flex-col gap-1.5">
            <span className="text-xs font-extrabold text-[#FFE598]">
              {strings.graphicsQualityLabel}
            </span>
            <div className="grid grid-cols-3 gap-2">
              {qualities.map((q) => {
                const selected = settings.graphicsQuality === q.key;
                return (
                  <button
                    key={q.key}
                    type="button"
                    onClick={() => {
                      playSettingsToggleSfx();
                      updateSettings((s) => ({ ...s, graphicsQuality: q.key }));
                    }}
                    className={`rounded-xl border-[1.5px] py-2 text-xs font-extrabold cursor-pointer transition ${
                      selected
                        ? 'bg-[#1B8A49] border-[#58E691] text-[#FFF8EB]'
                        : 'bg-[#10204A] border-[#F2C14E]/50 text-[#FFF8EB]'
                    }`}
                  >
                    {q.label}
                  </button>
                );
              })}
            </div>
          </div>
        </div>

        <div className="flex gap-2.5 pt-1">
          <RoyalButton
            text={strings.resetSettings}
            onClick={resetSettings}
            style="CRIMSON_DESTRUCTIVE"
            className="flex-1"
            compact
          />
          <RoyalButton
            text={strings.backButton}
            onClick={closeSettings}
            style="PRIMARY_EMERALD"
            className="flex-1"
            compact
          />
        </div>
      </RoyalPanel>
    </RoyalOverlayBackdrop>
  );
};

const VolumeSliderRow: React.FC<{
  label: string;
  value: number;
  onChange: (val: number) => void;
}> = ({ label, value, onChange }) => (
  <div className="flex flex-col gap-1">
    <div className="flex items-center justify-between text-xs font-bold">
      <span className="text-[#FFF8EB]">{label}</span>
      <span className="text-[#FFE598]">{Math.round(value * 100)}%</span>
    </div>
    <input
      type="range"
      min={0}
      max={1}
      step={0.05}
      value={value}
      onChange={(e) => onChange(parseFloat(e.target.value))}
      className="w-full accent-[#F2C14E] cursor-pointer"
    />
  </div>
);

const ToggleRow: React.FC<{
  label: string;
  checked: boolean;
  onChange: (checked: boolean) => void;
}> = ({ label, checked, onChange }) => (
  <div className="rounded-xl bg-[#10204A] border border-[#F2C14E]/45 px-3 py-2 flex items-center justify-between">
    <span className="text-sm font-bold text-[#FFF8EB]">{label}</span>
    <button
      type="button"
      role="switch"
      aria-checked={checked}
      onClick={() => onChange(!checked)}
      className={`w-12 h-6 rounded-full p-0.5 transition-colors cursor-pointer ${
        checked ? 'bg-[#2ECC71]' : 'bg-[#2D7FF9]/45'
      }`}
    >
      <div
        className={`w-5 h-5 rounded-full bg-[#FFF8EB] shadow transition-transform ${
          checked ? 'ltr:translate-x-6 rtl:-translate-x-6' : 'translate-x-0'
        }`}
      />
    </button>
  </div>
);
