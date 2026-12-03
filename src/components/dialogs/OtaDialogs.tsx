import React from 'react';
import {
  Cloud,
  Download,
  RefreshCw,
  Sparkles,
  WifiOff
} from 'lucide-react';
import { useGame } from '../../context/GameContext';
import { getTotalStars, PowerUpType } from '../../types/game';
import { safeParseEventCategory, safeParseEventGoalKind } from '../../types/online';
import { APP_VERSION } from '../../types/ota';
import { PowerUpArtwork, RoyalCrownArtwork } from '../PieceArtwork';
import {
  RoyalButton,
  RoyalDialogHeader,
  RoyalOverlayBackdrop,
  RoyalPanel
} from '../RoyalUi';

export const OtaUpdateDialog: React.FC = () => {
  const {
    settings,
    strings,
    otaState,
    otaPayload,
    syncGitHubOtaNow,
    closeOtaUpdateDialog
  } = useGame();

  const isArabic = settings.language === 'ar';
  const appUpdate = otaState.appUpdate;
  const updateTitle = isArabic
    ? appUpdate?.titleAr || strings.updateAvailableTitle
    : appUpdate?.titleEn || strings.updateAvailableTitle;
  const updateNotes = isArabic
    ? appUpdate?.notesAr || strings.otaUpToDateNote
    : appUpdate?.notesEn || strings.otaUpToDateNote;

  const sourceText =
    otaState.phase === 'syncing'
      ? strings.serverSyncing
      : otaState.phase === 'offline'
      ? strings.serverOffline
      : otaState.sourceLabel === 'github'
      ? strings.serverSourceGithub
      : otaState.sourceLabel === 'bundled'
      ? strings.serverSourceLocal
      : strings.serverSourceCache;

  return (
    <RoyalOverlayBackdrop onDismiss={closeOtaUpdateDialog}>
      <RoyalPanel className="w-full max-w-[460px] p-5 flex flex-col gap-3">
        <RoyalDialogHeader title={updateTitle} />

        <div className="rounded-2xl bg-[#10204A]/92 border border-[#F2C14E]/65 p-3.5 flex items-center gap-3">
          <div className="w-11 h-11 rounded-xl bg-[#18316D] border border-[#F2C14E]/60 flex items-center justify-center shrink-0">
            {otaState.phase === 'offline' ? (
              <WifiOff className="w-6 h-6 text-[#FF8A80]" />
            ) : (
              <Cloud className="w-6 h-6 text-[#58E691]" />
            )}
          </div>
          <div className="flex-1 min-w-0">
            <div className="text-xs sm:text-sm font-extrabold text-[#FFE598] truncate">
              {sourceText}
            </div>
            <div className="text-[11px] font-bold text-[#C2D1F0] mt-0.5">
              Rev #{otaState.revision || 1} • {strings.otaStagesLoadedLabel(otaState.remoteLevelsCount)} •{' '}
              {strings.otaEventsLoadedLabel(otaState.remoteEventsCount)}
            </div>
          </div>
        </div>

        <div className="grid grid-cols-2 gap-2">
          <div className="rounded-xl bg-[#10204A] border border-[#F2C14E]/45 p-2.5 text-center">
            <div className="text-[11px] font-bold text-[#95ACDD]">
              {strings.currentVersionLabel}
            </div>
            <div className="text-sm font-extrabold text-[#FFF8EB] mt-0.5">v{APP_VERSION}</div>
          </div>
          <div
            className={`rounded-xl border p-2.5 text-center ${
              otaState.hasNewerAppVersion
                ? 'bg-[#134E2E]/90 border-[#58E691]'
                : 'bg-[#10204A] border-[#F2C14E]/45'
            }`}
          >
            <div className="text-[11px] font-bold text-[#95ACDD]">
              {strings.latestVersionLabel}
            </div>
            <div className="text-sm font-extrabold text-[#FFE598] mt-0.5">
              v{appUpdate?.latestVersion || APP_VERSION}
            </div>
          </div>
        </div>

        <div className="rounded-xl bg-[#10204A]/85 border border-[#F2C14E]/40 p-3 text-xs sm:text-sm text-[#FFF8EB]/95 leading-relaxed">
          {updateNotes}
        </div>

        {otaPayload?.chapters && otaPayload.chapters.length > 0 && (
          <div className="flex flex-wrap gap-1.5">
            {otaPayload.chapters.map((ch) => (
              <span
                key={ch.chapter}
                className="rounded-full bg-[#18316D] border border-[#FFE598]/60 px-2.5 py-0.5 text-[11px] font-bold text-[#FFE598]"
              >
                {isArabic ? ch.nameAr : ch.nameEn}
              </span>
            ))}
          </div>
        )}

        {otaState.hasNewerAppVersion && appUpdate?.downloadUrl && (
          <a
            href={appUpdate.downloadUrl}
            target="_blank"
            rel="noopener noreferrer"
            className="w-full rounded-2xl bg-gradient-to-b from-[#23A659] to-[#1B8A49] border-2 border-[#58E691] py-2.5 px-4 flex items-center justify-center gap-2 text-sm font-extrabold text-[#FFF8EB] shadow-lg hover:brightness-110 active:scale-[0.98] transition"
          >
            <Download className="w-4 h-4" />
            <span>{strings.downloadUpdateButton}</span>
          </a>
        )}

        <div className="flex gap-2">
          <RoyalButton
            text={otaState.phase === 'syncing' ? strings.serverSyncing : strings.syncNowButton}
            onClick={() => void syncGitHubOtaNow()}
            enabled={otaState.phase !== 'syncing'}
            style="GOLD_REWARD"
            icon={
              <RefreshCw
                className={`w-4 h-4 ${otaState.phase === 'syncing' ? 'animate-spin' : ''}`}
              />
            }
            className="flex-1"
            compact
          />
          <RoyalButton
            text={strings.close}
            onClick={closeOtaUpdateDialog}
            style="SECONDARY_SAPPHIRE"
            className="flex-[0.8]"
            compact
          />
        </div>
      </RoyalPanel>
    </RoyalOverlayBackdrop>
  );
};

export const LiveEventsDialog: React.FC = () => {
  const {
    profile,
    settings,
    strings,
    mergedEvents,
    seasonTitleText,
    otaState,
    claimLiveEvent,
    syncGitHubOtaNow,
    closeLiveEventsDialog
  } = useGame();

  const isArabic = settings.language === 'ar';

  return (
    <RoyalOverlayBackdrop onDismiss={closeLiveEventsDialog}>
      <RoyalPanel className="w-full max-w-[500px] p-5 flex flex-col gap-3">
        <RoyalDialogHeader title={strings.liveEventsTitle} />

        <div className="rounded-2xl bg-[#10204A]/92 border border-[#F2C14E]/60 px-3 py-2 flex items-center gap-2.5">
          <Sparkles className="w-5 h-5 text-[#FFE598] shrink-0" />
          <div className="flex-1 min-w-0">
            {seasonTitleText && (
              <div className="text-xs sm:text-sm font-extrabold text-[#FFE598] truncate">
                {seasonTitleText}
              </div>
            )}
            <div className="text-[11px] font-semibold text-[#C2D1F0]">
              {strings.liveEventsSubtitle}
            </div>
          </div>
          <button
            type="button"
            onClick={() => void syncGitHubOtaNow()}
            disabled={otaState.phase === 'syncing'}
            aria-label={strings.syncNowButton}
            className="p-2 rounded-xl bg-[#18316D] border border-[#F2C14E]/60 text-[#FFE598] cursor-pointer hover:brightness-110 active:scale-95 transition shrink-0"
          >
            <RefreshCw
              className={`w-4 h-4 ${otaState.phase === 'syncing' ? 'animate-spin' : ''}`}
            />
          </button>
        </div>

        <div className="max-h-[54vh] overflow-y-auto pr-1 flex flex-col gap-2.5">
          {mergedEvents.length === 0 ? (
            <div className="rounded-2xl bg-[#10204A]/90 border border-[#F2C14E]/50 p-6 text-center text-sm text-[#FFF8EB]">
              {strings.noEventsYet}
            </div>
          ) : (
            mergedEvents.map((event) => {
              const title = isArabic
                ? event.titleAr || event.titleEn
                : event.titleEn || event.titleAr;
              const desc = isArabic
                ? event.descriptionAr || event.descriptionEn
                : event.descriptionEn || event.descriptionAr;
              const cat = safeParseEventCategory(event.category);
              const categoryLabel =
                cat === 'DAILY'
                  ? strings.eventDailyLabel
                  : cat === 'WEEKLY'
                  ? strings.eventWeeklyLabel
                  : strings.eventSeasonalLabel;

              const goalKind = safeParseEventGoalKind(event.goalKind);
              const progress =
                goalKind === 'WIN_LEVELS'
                  ? profile.totalLevelsWon
                  : goalKind === 'COLLECT_STARS'
                  ? getTotalStars(profile)
                  : goalKind === 'CLEAR_NIGHTMARES'
                  ? profile.clearedNightmares.length
                  : profile.totalPiecesMatched;

              const target = Math.max(1, event.targetCount);
              const claimed = profile.claimedEventIds.includes(event.id);
              const canClaim = !claimed && progress >= target;
              const pct = Math.round(Math.min(1, progress / target) * 100);

              return (
                <div
                  key={event.id}
                  className={`rounded-2xl bg-[#10204A]/95 border-[1.5px] p-3.5 flex flex-col gap-2 shadow-lg ${
                    canClaim ? 'border-[#58E691]' : 'border-[#F2C14E]/65'
                  }`}
                >
                  <div className="flex items-center justify-between gap-2">
                    <span className="px-2.5 py-0.5 rounded-full bg-[#17499E] border border-[#FFE598]/70 text-[11px] font-bold text-[#FFF8EB]">
                      {categoryLabel}
                    </span>
                    <span className="text-[11px] font-bold text-[#FFE598]">
                      {event.scheduleLabel}
                    </span>
                  </div>

                  <div>
                    <h3 className="text-sm sm:text-base font-extrabold text-[#FFF8EB]">{title}</h3>
                    {desc && <p className="text-xs text-[#C2D1F0] mt-0.5">{desc}</p>}
                  </div>

                  <div className="w-full h-2 rounded-full bg-[#18316D] overflow-hidden">
                    <div
                      className={`h-full rounded-full transition-all duration-300 ${
                        canClaim ? 'bg-[#58E691]' : 'bg-[#FFE598]'
                      }`}
                      style={{ width: `${pct}%` }}
                    />
                  </div>

                  <div className="flex items-center justify-between text-xs font-bold">
                    <span className="text-[#FFE598]">
                      {strings.eventProgressLabel(Math.min(progress, target), target)}
                    </span>
                    <div className="flex items-center gap-2">
                      <div className="flex items-center gap-1 text-[#FFE598]">
                        <RoyalCrownArtwork className="w-4 h-4" />
                        <span>+{event.rewardCoins}</span>
                      </div>
                      {event.rewardPowerUp && event.rewardPowerUp !== 'NONE' && (
                        <PowerUpArtwork
                          powerUpType={event.rewardPowerUp as PowerUpType}
                          className="w-5 h-5"
                        />
                      )}
                    </div>
                  </div>

                  <RoyalButton
                    text={claimed ? strings.claimed : strings.claim}
                    onClick={() => claimLiveEvent(event)}
                    style={canClaim ? 'PRIMARY_EMERALD' : 'SECONDARY_SAPPHIRE'}
                    enabled={canClaim}
                    compact
                  />
                </div>
              );
            })
          )}
        </div>

        <RoyalButton
          text={strings.close}
          onClick={closeLiveEventsDialog}
          style="SECONDARY_SAPPHIRE"
          compact
        />
      </RoyalPanel>
    </RoyalOverlayBackdrop>
  );
};
