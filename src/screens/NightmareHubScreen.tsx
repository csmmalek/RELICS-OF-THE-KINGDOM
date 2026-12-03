import React from 'react';
import {
  ArrowLeft,
  ArrowRight,
  CheckCircle2,
  Flame,
  Play,
  SkipForward
} from 'lucide-react';
import { useGame } from '../context/GameContext';
import { NIGHTMARE_LEVELS } from '../data/levelCatalog';
import { NIGHTMARE_SCENARIO_NUMBER } from '../types/game';
import { KingMascotCanvas, RoyalAnimatedBackground } from '../components/KingdomVisuals';
import { RoyalButton, RoyalCircleIconButton } from '../components/RoyalUi';

export const NightmareHubScreen: React.FC = () => {
  const {
    profile,
    settings,
    strings,
    navigateToMainMenuDirect,
    startLevel,
    skipNightmareLevel
  } = useGame();

  const BackIcon = settings.language === 'ar' ? ArrowRight : ArrowLeft;

  return (
    <div className="relative min-h-screen flex flex-col items-center px-4 py-3 overflow-x-hidden">
      <RoyalAnimatedBackground mood="NIGHTMARE" graphicsQuality={settings.graphicsQuality} />

      <div className="w-full max-w-[540px] flex-1 flex flex-col gap-3">
        <div className="w-full flex items-center justify-between gap-2">
          <RoyalCircleIconButton ariaLabel={strings.backButton} onClick={navigateToMainMenuDirect}>
            <BackIcon className="w-5 h-5" />
          </RoyalCircleIconButton>

          <div className="rounded-full bg-[#42101B]/95 border-[1.5px] border-[#FF7043] px-4 py-1.5 flex items-center gap-2 shadow-lg">
            <Flame className="w-4 h-4 text-[#FF7043]" />
            <span className="text-sm sm:text-base font-extrabold text-[#FFF8EB]">
              {strings.nightmareModeTitle} ({profile.clearedNightmares.length}/{NIGHTMARE_LEVELS.length})
            </span>
          </div>

          <KingMascotCanvas mood="WORRIED" sizeClass="w-11 h-11" />
        </div>

        <p className="text-xs sm:text-sm font-bold text-[#FFE598] text-center">
          {strings.nightmareModeSubtitle}
        </p>

        <div className="flex flex-col gap-3 pb-6">
          {NIGHTMARE_LEVELS.map((lvl) => {
            const scenario = lvl.nightmareScenario;
            if (!scenario) return null;
            const scenarioNum = NIGHTMARE_SCENARIO_NUMBER[scenario];
            const cleared = profile.clearedNightmares.includes(scenario);
            const canSkip = !cleared && lvl.number === profile.highestUnlockedLevel;

            return (
              <div
                key={lvl.number}
                className={`rounded-2xl bg-[#10204A]/94 border-[1.5px] p-4 shadow-xl flex flex-col gap-2.5 ${
                  cleared ? 'border-[#58E691]' : 'border-[#FF7043]'
                }`}
              >
                <div className="flex items-start gap-2.5">
                  {cleared ? (
                    <CheckCircle2 className="w-6 h-6 text-[#58E691] shrink-0 mt-0.5" />
                  ) : (
                    <Flame className="w-6 h-6 text-[#FF7043] shrink-0 mt-0.5" />
                  )}
                  <div className="flex-1 min-w-0">
                    <h3 className="text-base font-extrabold text-[#FFE598]">
                      {scenarioNum}. {strings.nightmareTitle(scenario)}
                    </h3>
                    <p className="text-xs font-semibold text-[#C2D1F0]">
                      {strings.shapeName(lvl.shapeKind)} • {lvl.timeLimitSeconds}s • +{lvl.coinReward}{' '}
                      {strings.coinsLabel}
                    </p>
                  </div>
                </div>

                <p className="text-xs sm:text-sm text-[#FFF8EB]/90 leading-relaxed">
                  {strings.nightmareDesc(scenario)}
                </p>

                <div className="flex gap-2">
                  <RoyalButton
                    text={cleared ? strings.replay : strings.play}
                    onClick={() => startLevel(lvl.number)}
                    style="CRIMSON_DESTRUCTIVE"
                    icon={<Play className="w-4 h-4 fill-current" />}
                    className="flex-1"
                  />
                  {canSkip && (
                    <RoyalButton
                      text={strings.skipNightmare}
                      onClick={() => skipNightmareLevel(lvl.number)}
                      style="GOLD_REWARD"
                      icon={<SkipForward className="w-4 h-4" />}
                      className="flex-[0.9]"
                    />
                  )}
                </div>
              </div>
            );
          })}
        </div>
      </div>
    </div>
  );
};
