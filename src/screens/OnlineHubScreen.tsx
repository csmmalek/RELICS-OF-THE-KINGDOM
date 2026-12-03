import React, { useState } from 'react';
import {
  ArrowLeft,
  ArrowRight,
  Award,
  Globe,
  Smile,
  Sparkles,
  Star,
  Trophy,
  Users
} from 'lucide-react';
import { useGame } from '../context/GameContext';
import { avatarById } from '../data/avatarCatalog';
import { getBestTotalScore, getTotalStars, PowerUpType } from '../types/game';
import {
  LiveEvent,
  PublicPlayerCard,
  safeParseAccountStatus,
  safeParseEventCategory,
  safeParseEventGoalKind
} from '../types/online';
import { RoyalAnimatedBackground } from '../components/KingdomVisuals';
import { PieceArtwork, PowerUpArtwork } from '../components/PieceArtwork';
import { RoyalButton, RoyalCircleIconButton } from '../components/RoyalUi';
import {
  CenteredCloudLoader,
  ClansHubTab,
  CloudErrorBanner,
  FriendsHubTab
} from './OnlineHubSocialTabs';

export const OnlineHubScreen: React.FC = () => {
  const {
    profile,
    settings,
    strings,
    currentUser,
    accountStatus,
    remoteConfig,
    leaderboardState,
    activeEventsState,
    onlineStatusBanner,
    clearOnlineStatusBanner,
    navigateToMainMenuDirect,
    openAvatarPicker,
    claimLiveEvent
  } = useGame();

  const [selectedTab, setSelectedTab] = useState<number>(0);

  if (!currentUser) return null;

  const BackIcon = settings.language === 'ar' ? ArrowRight : ArrowLeft;
  const seasonTitle =
    settings.language === 'ar' ? remoteConfig.seasonTitleAr : remoteConfig.seasonTitleEn;

  const myCard: PublicPlayerCard = {
    id: currentUser.uid,
    userId: currentUser.uid,
    displayName: profile.displayName || strings.gameTitle,
    equippedAvatarId: profile.equippedAvatarId,
    totalStars: getTotalStars(profile),
    bestScore: getBestTotalScore(profile),
    highestUnlockedLevel: profile.highestUnlockedLevel,
    nightmaresCleared: profile.clearedNightmares.length,
    accountStatus,
    publicVisible: true
  };

  return (
    <div className="relative min-h-screen flex flex-col items-center px-3.5 py-3 overflow-x-hidden">
      <RoyalAnimatedBackground mood="MAP" graphicsQuality={settings.graphicsQuality} />

      <div className="w-full max-w-[620px] flex-1 flex flex-col gap-3">
        {/* Header */}
        <div className="w-full flex items-center justify-between gap-2">
          <RoyalCircleIconButton ariaLabel={strings.backButton} onClick={navigateToMainMenuDirect}>
            <BackIcon className="w-5 h-5" />
          </RoyalCircleIconButton>

          <div className="flex-1 text-center min-w-0">
            <h1 className="text-lg sm:text-xl font-extrabold text-[#FFE598] truncate flex items-center justify-center gap-1.5">
              <Globe className="w-5 h-5 shrink-0" />
              <span>{strings.onlineHubTitle}</span>
            </h1>
            {seasonTitle && (
              <p className="text-xs font-bold text-[#FFF8EB]/85 truncate">{seasonTitle}</p>
            )}
          </div>

          <RoyalCircleIconButton ariaLabel={strings.avatarsTitle} onClick={openAvatarPicker}>
            <Smile className="w-5 h-5" />
          </RoyalCircleIconButton>
        </div>

        {/* Status Banner */}
        {onlineStatusBanner && (
          <button
            type="button"
            onClick={clearOnlineStatusBanner}
            className="w-full rounded-xl bg-[#971F24] border border-[#F2C14E] p-2.5 text-xs font-bold text-[#FFF8EB] text-center cursor-pointer"
          >
            {onlineStatusBanner}
          </button>
        )}

        {/* 4 Tabs */}
        <div className="grid grid-cols-4 gap-1.5">
          <HubTabButton
            icon={<Trophy className="w-4 h-4" />}
            label={strings.leaderboardTab}
            selected={selectedTab === 0}
            onClick={() => setSelectedTab(0)}
          />
          <HubTabButton
            icon={<Users className="w-4 h-4" />}
            label={strings.clansTab}
            selected={selectedTab === 1}
            onClick={() => setSelectedTab(1)}
          />
          <HubTabButton
            icon={<Award className="w-4 h-4" />}
            label={strings.friendsTab}
            selected={selectedTab === 2}
            onClick={() => setSelectedTab(2)}
          />
          <HubTabButton
            icon={<Sparkles className="w-4 h-4" />}
            label={strings.eventsTab}
            selected={selectedTab === 3}
            onClick={() => setSelectedTab(3)}
          />
        </div>

        {/* Active Tab Content */}
        <div className="flex-1 flex flex-col">
          {selectedTab === 0 && (
            <LeaderboardTab
              currentUid={currentUser.uid}
              leaderboardState={leaderboardState}
              strings={strings}
            />
          )}

          {selectedTab === 1 && <ClansHubTab myCard={myCard} />}

          {selectedTab === 2 && <FriendsHubTab myCard={myCard} />}

          {selectedTab === 3 && (
            <LiveEventsTab
              isArabic={settings.language === 'ar'}
              eventsState={activeEventsState}
              onClaimEvent={claimLiveEvent}
            />
          )}
        </div>
      </div>
    </div>
  );
};

const HubTabButton: React.FC<{
  icon: React.ReactNode;
  label: string;
  selected: boolean;
  onClick: () => void;
}> = ({ icon, label, selected, onClick }) => (
  <button
    type="button"
    onClick={onClick}
    className={`rounded-2xl border-[1.5px] px-1.5 py-2 flex flex-col items-center justify-center gap-1 cursor-pointer transition ${
      selected
        ? 'bg-[#1B8A49] border-[#FFE598] text-[#FFE598] shadow-md'
        : 'bg-[#18316D]/92 border-[#F2C14E]/55 text-[#FFF8EB] hover:brightness-110'
    }`}
  >
    {icon}
    <span className="text-[11px] font-bold text-[#FFF8EB] truncate max-w-full">{label}</span>
  </button>
);

const LeaderboardTab: React.FC<{
  currentUid: string;
  leaderboardState: ReturnType<typeof useGame>['leaderboardState'];
  strings: ReturnType<typeof useGame>['strings'];
}> = ({ currentUid, leaderboardState, strings }) => {
  if (leaderboardState.status === 'loading') {
    return <CenteredCloudLoader label={strings.loadingLabel} />;
  }
  if (leaderboardState.status === 'error') {
    return <CloudErrorBanner message={leaderboardState.message} />;
  }

  return (
    <div className="flex flex-col gap-2 pb-6">
      {leaderboardState.data.map((player, idx) => {
        const isMe = player.userId === currentUid;
        const avatar = avatarById(player.equippedAvatarId);
        const status = safeParseAccountStatus(player.accountStatus);

        return (
          <div
            key={player.userId}
            className={`rounded-2xl p-3 flex items-center gap-3 shadow ${
              isMe ? 'bg-[#18316D]' : 'bg-[#10204A]/94'
            } border ${
              idx === 0
                ? 'border-[#FFE598]'
                : isMe
                ? 'border-2 border-[#58E691]'
                : 'border-[#F2C14E]/45'
            }`}
          >
            <div
              className={`w-8 h-8 rounded-full flex items-center justify-center text-xs font-extrabold shrink-0 ${
                idx < 3 ? 'bg-[#F2C14E] text-[#10204A]' : 'bg-[#18316D] text-[#FFF8EB]'
              }`}
            >
              #{idx + 1}
            </div>

            <img
              src={avatar.imageUrl}
              alt={player.displayName}
              className="w-11 h-11 rounded-full object-cover border-[1.5px] border-[#F2C14E] shrink-0"
            />

            <div className="flex-1 min-w-0">
              <div className="flex items-center gap-1.5 flex-wrap">
                <span className="text-sm font-extrabold text-[#FFF8EB] truncate">
                  {player.displayName || 'Hero'}
                </span>
                {isMe && (
                  <span className="px-2 py-0.5 rounded-full bg-[#1B8A49] border border-[#FFE598]/70 text-[10px] font-bold text-[#FFF8EB]">
                    {strings.youTag}
                  </span>
                )}
                {status === 'VIP' && (
                  <span className="px-2 py-0.5 rounded-full bg-[#C48216] border border-[#FFE598]/70 text-[10px] font-bold text-[#FFF8EB]">
                    {strings.vipTag}
                  </span>
                )}
              </div>
              <div className="text-[11px] text-[#C2D1F0] truncate">
                {strings.levelPrefix(player.highestUnlockedLevel)}
                {player.clanName ? ` • ${player.clanName}` : ''}
              </div>
            </div>

            <div className="text-end shrink-0">
              <div className="flex items-center justify-end gap-1 text-sm font-extrabold text-[#FFE598]">
                <Star className="w-4 h-4 fill-[#FFE598]" />
                <span>{player.totalStars}</span>
              </div>
              <div className="text-[11px] text-[#C2D1F0]">{player.bestScore} pts</div>
            </div>
          </div>
        );
      })}
    </div>
  );
};

const LiveEventsTab: React.FC<{
  isArabic: boolean;
  eventsState: ReturnType<typeof useGame>['activeEventsState'];
  onClaimEvent: (event: LiveEvent) => void;
}> = ({ isArabic, eventsState, onClaimEvent }) => {
  const { profile, strings } = useGame();

  if (eventsState.status === 'loading') {
    return <CenteredCloudLoader label={strings.loadingLabel} />;
  }
  if (eventsState.status === 'error') {
    return <CloudErrorBanner message={eventsState.message} />;
  }
  if (eventsState.data.length === 0) {
    return (
      <div className="rounded-2xl bg-[#10204A]/92 border-[1.5px] border-[#F2C14E]/50 p-6 text-center text-sm text-[#FFF8EB]">
        {strings.noEventsYet}
      </div>
    );
  }

  return (
    <div className="flex flex-col gap-3 pb-6">
      {eventsState.data.map((event) => {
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
            className={`rounded-2xl bg-[#10204A]/95 border-[1.5px] p-4 flex flex-col gap-2.5 shadow-lg ${
              canClaim ? 'border-[#58E691]' : 'border-[#F2C14E]/70'
            }`}
          >
            <div className="flex items-center justify-between gap-2">
              <span className="px-2.5 py-0.5 rounded-full bg-[#17499E] border border-[#FFE598]/70 text-[11px] font-bold text-[#FFF8EB]">
                {categoryLabel}
              </span>
              <span className="text-[11px] font-bold text-[#FFE598]">{event.scheduleLabel}</span>
            </div>

            <div>
              <h3 className="text-base font-extrabold text-[#FFF8EB]">{title}</h3>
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
                  <div className="w-4 h-4">
                    <PieceArtwork pieceType="GOLDEN_CROWN" />
                  </div>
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
              onClick={() => onClaimEvent(event)}
              style={canClaim ? 'PRIMARY_EMERALD' : 'SECONDARY_SAPPHIRE'}
              enabled={canClaim}
              compact
            />
          </div>
        );
      })}
    </div>
  );
};
