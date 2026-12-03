import React, { useState } from 'react';
import {
  ArrowLeft,
  ArrowRight,
  Crown,
  Flame,
  Gem,
  Lock,
  Play,
  Settings,
  SkipForward,
  Sparkles,
  Star
} from 'lucide-react';
import { useGame } from '../context/GameContext';
import {
  chapterForLevel,
  isNightmareLevel,
  LEVEL_CATALOG,
  TOTAL_CHAPTERS
} from '../data/levelCatalog';
import { getTotalStars } from '../types/game';
import { RoyalAnimatedBackground } from '../components/KingdomVisuals';
import { ObstacleGoalBadgeIcon, PieceArtwork, RoyalCrownArtwork } from '../components/PieceArtwork';
import {
  RoyalButton,
  RoyalCircleIconButton,
  RoyalDialogHeader,
  RoyalOverlayBackdrop,
  RoyalPanel,
  StarRatingRow
} from '../components/RoyalUi';

export const LevelMapScreen: React.FC = () => {
  const {
    profile,
    settings,
    strings,
    levelPreviewTarget,
    claimableMilestonesCount,
    navigateToMainMenuDirect,
    openSettings,
    openMilestoneVault,
    openLevelPreview,
    dismissLevelPreview,
    startLevel,
    skipNightmareLevel
  } = useGame();

  const initialChapter = chapterForLevel(profile.highestUnlockedLevel);
  const [selectedChapter, setSelectedChapter] = useState<number>(initialChapter);

  const chapterLevels = LEVEL_CATALOG.filter((lvl) => lvl.chapter === selectedChapter);
  const totalStars = getTotalStars(profile);
  const maxStars = LEVEL_CATALOG.length * 3;
  const BackIcon = settings.language === 'ar' ? ArrowRight : ArrowLeft;
  const allChapters = Array.from({ length: TOTAL_CHAPTERS }, (_, i) => i + 1);

  return (
    <div className="relative min-h-screen flex flex-col items-center px-3.5 py-3 overflow-x-hidden">
      <RoyalAnimatedBackground mood="MAP" graphicsQuality={settings.graphicsQuality} />

      <div className="w-full max-w-[560px] flex-1 flex flex-col gap-3">
        {/* Top Header */}
        <div className="w-full flex items-center justify-between gap-2">
          <RoyalCircleIconButton ariaLabel={strings.backButton} onClick={navigateToMainMenuDirect}>
            <BackIcon className="w-5 h-5" />
          </RoyalCircleIconButton>

          <div className="rounded-full bg-[#18316D]/95 border-[1.5px] border-[#F2C14E] px-4 py-1.5 flex items-center gap-2 shadow-md">
            <span className="text-sm sm:text-base font-extrabold text-[#FFE598]">
              {strings.levelMapTitle}
            </span>
            <Star className="w-4 h-4 text-[#FFE598] fill-[#FFE598]" />
            <span className="text-xs sm:text-sm font-bold text-[#FFF8EB]">
              {totalStars}/{maxStars}
            </span>
          </div>

          <RoyalCircleIconButton ariaLabel={strings.settings} onClick={openSettings}>
            <Settings className="w-5 h-5" />
          </RoyalCircleIconButton>
        </div>

        {/* 10 Chapter Tabs (Scrollable Strip) + Milestone Vault Quick Pill */}
        <div className="flex items-center gap-2">
          <div className="flex-1 flex gap-1.5 overflow-x-auto pb-1">
            {allChapters.map((ch) => {
              const active = selectedChapter === ch;
              const isCurrentChapter = ch === initialChapter;
              return (
                <button
                  key={ch}
                  type="button"
                  onClick={() => setSelectedChapter(ch)}
                  className={`shrink-0 rounded-2xl border-[1.5px] px-3 py-2 text-xs font-extrabold whitespace-nowrap transition cursor-pointer ${
                    active
                      ? 'bg-[#1B8A49] border-[#58E691] text-[#FFF8EB] shadow-md'
                      : isCurrentChapter
                      ? 'bg-[#18316D] border-[#FFE598] text-[#FFE598] hover:brightness-110'
                      : 'bg-[#10204A]/92 border-[#F2C14E]/45 text-[#C2D1F0] hover:brightness-110'
                  }`}
                >
                  {strings.chapterNames[ch - 1] ?? `Ch ${ch}`}
                </button>
              );
            })}
          </div>
          <button
            type="button"
            onClick={openMilestoneVault}
            aria-label={strings.milestoneVaultTitle}
            className="relative shrink-0 rounded-2xl bg-[#18316D]/95 border-[1.5px] border-[#F2C14E] p-2 shadow-md cursor-pointer hover:brightness-110 active:scale-95 transition"
          >
            <RoyalCrownArtwork className="w-5 h-5" />
            {claimableMilestonesCount > 0 && (
              <span className="absolute -top-1.5 -right-1.5 rounded-full bg-[#1B8A49] border border-[#58E691] px-1.5 text-[10px] font-extrabold text-[#FFF8EB]">
                {claimableMilestonesCount}
              </span>
            )}
          </button>
        </div>

        {/* Staggered Winding Level Nodes */}
        <div className="flex-1 flex flex-col gap-3 py-2 pb-6">
          {chapterLevels.map((lvl, idx) => {
            const unlocked = lvl.number <= profile.highestUnlockedLevel;
            const isCurrent = lvl.number === profile.highestUnlockedLevel;
            const isNightmare = isNightmareLevel(lvl);
            const isBoss = Boolean(lvl.isBossStage);
            const isTreasure = Boolean(lvl.isTreasureRush);
            const startingSpecials = lvl.startingSpecials ?? 0;
            const stars = profile.levelStars[lvl.number] ?? 0;
            const bestScore = profile.levelBestScores[lvl.number] ?? 0;

            const alignClass =
              idx % 3 === 0 ? 'self-center' : idx % 3 === 1 ? 'self-end' : 'self-start';

            const firstGoal = lvl.goals[0];

            return (
              <button
                key={lvl.number}
                type="button"
                disabled={!unlocked}
                onClick={() => unlocked && openLevelPreview(lvl)}
                className={`${alignClass} w-[88%] rounded-2xl p-3 flex items-center gap-3 text-start transition shadow-lg ${
                  isCurrent ? 'animate-royal-pulse' : ''
                } ${
                  unlocked
                    ? 'cursor-pointer hover:brightness-110 active:scale-[0.98]'
                    : 'cursor-not-allowed opacity-70'
                } ${
                  isNightmare && unlocked
                    ? 'bg-[#2D101B]/95 border-2 border-[#FF6D00]'
                    : isBoss && unlocked
                    ? 'bg-[#2A1748]/95 border-2 border-[#F2C14E]'
                    : isCurrent
                    ? 'bg-[#18316D] border-2 border-[#58E691]'
                    : unlocked
                    ? 'bg-[#18316D]/95 border-[1.5px] border-[#F2C14E]'
                    : 'bg-[#10204A]/75 border border-[#3E4D6B]'
                }`}
              >
                <div
                  className={`w-12 h-12 rounded-full flex items-center justify-center shrink-0 text-base font-extrabold text-[#FFF8EB] shadow-inner ${
                    isNightmare && unlocked
                      ? 'bg-[#C62828]'
                      : isBoss && unlocked
                      ? 'bg-[#9C27B0]'
                      : isCurrent
                      ? 'bg-[#1B8A49]'
                      : unlocked
                      ? 'bg-[#C48216]'
                      : 'bg-[#28334A]'
                  }`}
                >
                  {unlocked ? lvl.number : <Lock className="w-5 h-5 opacity-80" />}
                </div>

                <div className="flex-1 min-w-0">
                  <div className="flex items-center gap-1.5">
                    {isNightmare && <Flame className="w-4 h-4 text-[#FF7043] shrink-0" />}
                    {isBoss && !isNightmare && <Crown className="w-4 h-4 text-[#FFE598] shrink-0" />}
                    {isTreasure && !isBoss && !isNightmare && (
                      <Gem className="w-4 h-4 text-[#58E691] shrink-0" />
                    )}
                    <span
                      className={`text-sm font-extrabold truncate ${
                        unlocked ? 'text-[#FFF8EB]' : 'text-[#7D93C4]'
                      }`}
                    >
                      {strings.levelName(lvl.number)}
                    </span>
                  </div>
                  <div className="text-[11px] font-semibold text-[#FFE598]/85 flex flex-wrap items-center gap-1.5">
                    <span>
                      {strings.shapeName(lvl.shapeKind)} • {lvl.rows}x{lvl.cols}
                    </span>
                    {startingSpecials > 0 && (
                      <span className="inline-flex items-center gap-0.5 rounded-full bg-[#3A1D6B] border border-[#D57BFF]/70 px-1.5 py-0.2 text-[10px] font-bold text-[#F3D9FF]">
                        <Sparkles className="w-2.5 h-2.5" />
                        {strings.magicSurgeBadge(startingSpecials)}
                      </span>
                    )}
                    {isTreasure && !isBoss && (
                      <span className="rounded-full bg-[#134E2E] border border-[#58E691]/70 px-1.5 text-[10px] font-bold text-[#A5F3C7]">
                        {strings.treasureRushBadge}
                      </span>
                    )}
                    {isBoss && (
                      <span className="rounded-full bg-[#5C1D24] border border-[#FFE598]/80 px-1.5 text-[10px] font-bold text-[#FFE598]">
                        {strings.bossStageBadge}
                      </span>
                    )}
                  </div>
                  <div className="mt-1">
                    {unlocked ? (
                      <div className="flex items-center gap-2">
                        <StarRatingRow stars={stars} sizePx={15} />
                        {bestScore > 0 && (
                          <span className="text-[11px] font-bold text-[#FFE598]">
                            {strings.score}: {bestScore}
                          </span>
                        )}
                      </div>
                    ) : (
                      <span className="text-[11px] text-[#7D93C4]">
                        {strings.lockedLevelNote(lvl.number - 1)}
                      </span>
                    )}
                  </div>
                </div>

                {unlocked && firstGoal && (
                  <div className="w-8 h-8 shrink-0">
                    {firstGoal.pieceType ? (
                      <PieceArtwork pieceType={firstGoal.pieceType} />
                    ) : firstGoal.obstacleKind ? (
                      <ObstacleGoalBadgeIcon kind={firstGoal.obstacleKind} className="w-8 h-8" />
                    ) : null}
                  </div>
                )}
              </button>
            );
          })}
        </div>
      </div>

      {/* Level Preview Modal */}
      {levelPreviewTarget && (
        <RoyalOverlayBackdrop onDismiss={dismissLevelPreview}>
          <RoyalPanel className="w-full max-w-[430px] p-5 flex flex-col gap-3">
            <RoyalDialogHeader
              title={`${strings.levelPrefix(levelPreviewTarget.number)} • ${strings.levelName(
                levelPreviewTarget.number
              )}`}
            />

            <p className="text-xs font-bold text-[#FFE598] text-center">
              {strings.shapeName(levelPreviewTarget.shapeKind)} ({levelPreviewTarget.rows}x
              {levelPreviewTarget.cols})
              {levelPreviewTarget.gravityDirection !== 'DOWN'
                ? ` • ${strings.gravityName(levelPreviewTarget.gravityDirection)}`
                : ''}
            </p>

            {levelPreviewTarget.nightmareScenario && (
              <div className="rounded-xl bg-[#42101B] border border-[#FF7043] p-2.5 text-xs text-[#FFF8EB] text-center">
                {strings.nightmareDesc(levelPreviewTarget.nightmareScenario)}
              </div>
            )}

            {((levelPreviewTarget.startingSpecials ?? 0) > 0 ||
              levelPreviewTarget.isBossStage ||
              levelPreviewTarget.isTreasureRush) && (
              <div className="flex flex-wrap items-center justify-center gap-1.5">
                {levelPreviewTarget.isBossStage && (
                  <span className="rounded-full bg-[#5C1D24] border border-[#FFE598] px-2.5 py-0.5 text-[11px] font-extrabold text-[#FFE598]">
                    {strings.bossStageBadge}
                  </span>
                )}
                {levelPreviewTarget.isTreasureRush && (
                  <span className="rounded-full bg-[#134E2E] border border-[#58E691] px-2.5 py-0.5 text-[11px] font-extrabold text-[#A5F3C7]">
                    {strings.treasureRushBadge}
                  </span>
                )}
                {(levelPreviewTarget.startingSpecials ?? 0) > 0 && (
                  <span className="rounded-full bg-[#3A1D6B] border border-[#D57BFF] px-2.5 py-0.5 text-[11px] font-extrabold text-[#F3D9FF]">
                    {strings.magicSurgeBadge(levelPreviewTarget.startingSpecials ?? 0)}
                  </span>
                )}
              </div>
            )}

            <div className="flex items-center justify-around text-sm font-bold">
              <span className="text-[#FFF8EB]">
                {strings.moves}: {levelPreviewTarget.moves}
              </span>
              <span className="text-[#FFE598]">
                {strings.targetScore}: {levelPreviewTarget.starThresholds[0]}
              </span>
              <span className="text-[#58E691]">
                +{levelPreviewTarget.coinReward} {strings.coinsLabel}
              </span>
            </div>

            <div className="grid grid-cols-3 gap-2">
              {levelPreviewTarget.goals.map((goal, idx) => (
                <div
                  key={idx}
                  className="rounded-xl bg-[#10204A] border border-[#F2C14E]/60 px-2 py-2 flex items-center justify-center gap-1.5"
                >
                  <div className="w-6 h-6 shrink-0">
                    {goal.pieceType ? (
                      <PieceArtwork pieceType={goal.pieceType} />
                    ) : goal.obstacleKind ? (
                      <ObstacleGoalBadgeIcon kind={goal.obstacleKind} className="w-6 h-6" />
                    ) : null}
                  </div>
                  <span className="text-sm font-extrabold text-[#FFF8EB]">
                    {goal.targetCount}
                  </span>
                </div>
              ))}
            </div>

            <div className="flex gap-2 mt-1">
              <RoyalButton
                text={strings.close}
                onClick={dismissLevelPreview}
                style="SECONDARY_SAPPHIRE"
                className="flex-1"
              />
              <RoyalButton
                text={strings.play}
                onClick={() => startLevel(levelPreviewTarget.number)}
                style="PRIMARY_EMERALD"
                icon={<Play className="w-4 h-4 fill-current" />}
                className="flex-[1.3]"
              />
            </div>

            {isNightmareLevel(levelPreviewTarget) &&
              levelPreviewTarget.number === profile.highestUnlockedLevel && (
                <RoyalButton
                  text={strings.skipNightmare}
                  onClick={() => skipNightmareLevel(levelPreviewTarget.number)}
                  style="GOLD_REWARD"
                  icon={<SkipForward className="w-4 h-4" />}
                />
              )}
          </RoyalPanel>
        </RoyalOverlayBackdrop>
      )}
    </div>
  );
};
