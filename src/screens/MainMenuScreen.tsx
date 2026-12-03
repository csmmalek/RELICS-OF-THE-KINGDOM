import React from 'react';
import {
  AlertTriangle,
  Award,
  Crown,
  Flame,
  Gift,
  Globe,
  Map,
  Megaphone,
  Play,
  Settings,
  ShoppingBag,
  Sparkles,
  Star,
  Volume2,
  VolumeX
} from 'lucide-react';
import { useGame } from '../context/GameContext';
import { avatarById } from '../data/avatarCatalog';
import { LEVEL_CATALOG } from '../data/levelCatalog';
import { getTotalStars } from '../types/game';
import { KingMascotCanvas, RoyalAnimatedBackground } from '../components/KingdomVisuals';
import { PieceArtwork, RoyalCrownArtwork } from '../components/PieceArtwork';
import {
  RoyalButton,
  RoyalCircleIconButton,
  RoyalPanel
} from '../components/RoyalUi';

export const MainMenuScreen: React.FC = () => {
  const {
    profile,
    settings,
    strings,
    isSignedIn,
    isDeveloper,
    accountStatus,
    announcementText,
    guestMaxLevel,
    isDailyReady,
    claimableTasksCount,
    claimableMilestonesCount,
    openLevelMap,
    startLevel,
    openNightmareHub,
    openOnlineHub,
    openAvatarPicker,
    openAuthPrompt,
    openShop,
    openDaily,
    openQuests,
    openRelicHall,
    openMilestoneVault,
    openSettings,
    toggleQuickSound
  } = useGame();

  const soundOn = settings.musicEnabled || settings.sfxEnabled;
  const avatar = avatarById(profile.equippedAvatarId);
  const totalStars = getTotalStars(profile);
  const maxStars = LEVEL_CATALOG.length * 3;

  const statusBadge = isDeveloper
    ? strings.devTag
    : accountStatus === 'VIP'
    ? strings.vipTag
    : isSignedIn
    ? strings.linkedGoogleBadge
    : strings.guestModeBadge;

  return (
    <div className="relative min-h-screen flex flex-col items-center px-4 py-3 sm:py-5 overflow-x-hidden">
      <RoyalAnimatedBackground mood="COURTYARD" graphicsQuality={settings.graphicsQuality} />

      <div className="w-full max-w-[540px] flex-1 flex flex-col items-center justify-between gap-3">
        {/* Top Currency & Controls Bar */}
        <div className="w-full flex items-center justify-between gap-2">
          <div className="flex items-center gap-2">
            <div className="rounded-full bg-[#18316D]/92 border-[1.5px] border-[#F2C14E] px-3 py-1.5 flex items-center gap-1.5 shadow-md">
              <Star className="w-4 h-4 text-[#FFE598] fill-[#FFE598]" />
              <span className="text-xs sm:text-sm font-extrabold text-[#FFF8EB]">
                {totalStars}/{maxStars}
              </span>
            </div>
            <div className="rounded-full bg-[#18316D]/92 border-[1.5px] border-[#F2C14E] px-3 py-1.5 flex items-center gap-1.5 shadow-md">
              <RoyalCrownArtwork className="w-4 h-4" />
              <span className="text-xs sm:text-sm font-extrabold text-[#FFF8EB]">
                {profile.coins}
              </span>
            </div>
          </div>

          <div className="flex items-center gap-2">
            <RoyalCircleIconButton
              ariaLabel={strings.sfxToggle}
              onClick={toggleQuickSound}
            >
              {soundOn ? <Volume2 className="w-5 h-5" /> : <VolumeX className="w-5 h-5" />}
            </RoyalCircleIconButton>
            <RoyalCircleIconButton
              ariaLabel={strings.settings}
              onClick={openSettings}
            >
              <Settings className="w-5 h-5" />
            </RoyalCircleIconButton>
          </div>
        </div>

        {/* Identity Strip */}
        <div
          onClick={openAvatarPicker}
          role="button"
          tabIndex={0}
          onKeyDown={(e) => {
            if (e.key === 'Enter' || e.key === ' ') openAvatarPicker();
          }}
          className="w-full rounded-2xl bg-[#10204A]/92 border-[1.5px] border-[#F2C14E]/80 px-3 py-2 flex items-center gap-3 shadow-lg cursor-pointer hover:brightness-110 transition"
        >
          <img
            src={avatar.imageUrl}
            alt={profile.displayName}
            className="w-11 h-11 rounded-full object-cover border-2 border-[#FFE598] shrink-0"
          />
          <div className="flex-1 min-w-0">
            <div className="text-sm font-extrabold text-[#FFF8EB] truncate">
              {profile.displayName || strings.gameTitle}
            </div>
            <div
              className={`text-xs font-bold truncate ${
                isSignedIn ? 'text-[#58E691]' : 'text-[#FFE598]'
              }`}
            >
              {statusBadge}
            </div>
          </div>
          {!isSignedIn && (
            <button
              type="button"
              onClick={(e) => {
                e.stopPropagation();
                openAuthPrompt();
              }}
              className="shrink-0 rounded-xl bg-[#1B8A49] border border-[#FFE598] px-3 py-1.5 text-xs font-extrabold text-[#FFF8EB] shadow cursor-pointer hover:brightness-110 active:scale-95 transition"
            >
              {strings.linkGoogleTitle}
            </button>
          )}
        </div>

        {/* Announcement / Guest / Suspension Notice */}
        {accountStatus === 'SUSPENDED' ? (
          <div className="w-full rounded-xl bg-[#971F24]/95 border border-[#F2C14E] px-3 py-2 flex items-center gap-2 text-xs font-bold text-[#FFF8EB]">
            <AlertTriangle className="w-4 h-4 text-[#FFE598] shrink-0" />
            <span>{strings.accountSuspendedNotice}</span>
          </div>
        ) : announcementText ? (
          <button
            type="button"
            onClick={openOnlineHub}
            className="w-full rounded-xl bg-[#18316D]/95 border border-[#F2C14E]/80 px-3 py-2 flex items-center gap-2 text-xs font-bold text-[#FFF8EB] text-start cursor-pointer hover:brightness-110"
          >
            <Megaphone className="w-4 h-4 text-[#FFE598] shrink-0" />
            <span className="line-clamp-2">{announcementText}</span>
          </button>
        ) : !isSignedIn ? (
          <button
            type="button"
            onClick={openAuthPrompt}
            className="w-full rounded-xl bg-[#18316D]/90 border border-[#F2C14E]/75 px-3 py-2 flex items-center gap-2 text-xs font-bold text-[#FFF8EB] text-start cursor-pointer hover:brightness-110"
          >
            <Megaphone className="w-4 h-4 text-[#FFE598] shrink-0" />
            <span>{strings.guestTrialBanner(guestMaxLevel)}</span>
          </button>
        ) : null}

        {/* King Showcase & Title Crest */}
        <div className="w-full flex flex-col items-center gap-3 my-1">
          <div className="flex items-center justify-center gap-4">
            <div className="w-11 h-11">
              <PieceArtwork pieceType="ROYAL_SHIELD" graphicsQuality={settings.graphicsQuality} />
            </div>
            <KingMascotCanvas mood="HAPPY" sizeClass="w-28 h-28 sm:w-32 sm:h-32" />
            <div className="w-11 h-11">
              <PieceArtwork pieceType="MAGIC_POTION" graphicsQuality={settings.graphicsQuality} />
            </div>
          </div>

          <RoyalPanel className="w-full px-5 py-4 text-center">
            <h1 className="font-royal-display text-2xl sm:text-3xl font-extrabold text-[#FFE598] drop-shadow">
              {strings.gameTitle}
            </h1>
            <p className="text-xs sm:text-sm text-[#C2D1F0] font-semibold mt-0.5">
              {strings.gameSubtitle}
            </p>
          </RoyalPanel>
        </div>

        {/* 4 Meta Feature Chips */}
        <div className="w-full grid grid-cols-4 gap-2">
          <MetaChip
            icon={<ShoppingBag className="w-5 h-5 text-[#FFE598]" />}
            label={strings.shopTitle}
            badge={false}
            onClick={openShop}
          />
          <MetaChip
            icon={<Gift className="w-5 h-5 text-[#FFE598]" />}
            label={strings.dailyTitle}
            badge={isDailyReady}
            onClick={openDaily}
          />
          <MetaChip
            icon={<Award className="w-5 h-5 text-[#FFE598]" />}
            label={strings.questsTab}
            badge={claimableTasksCount > 0}
            onClick={openQuests}
          />
          <MetaChip
            icon={<Sparkles className="w-5 h-5 text-[#FFE598]" />}
            label={strings.relicHallTitle}
            badge={false}
            onClick={openRelicHall}
          />
        </div>

        {/* Milestone Vault Banner */}
        <button
          type="button"
          onClick={openMilestoneVault}
          className="relative w-full rounded-2xl bg-gradient-to-r from-[#18316D]/95 via-[#24438E]/95 to-[#18316D]/95 border-[1.5px] border-[#F2C14E] px-3.5 py-2 flex items-center gap-3 shadow-md cursor-pointer hover:brightness-110 active:scale-[0.99] transition"
        >
          <RoyalCrownArtwork className="w-7 h-7 shrink-0" />
          <div className="flex-1 min-w-0 text-start">
            <div className="text-xs sm:text-sm font-extrabold text-[#FFE598] truncate">
              {strings.milestoneVaultTitle}
            </div>
            <div className="text-[11px] font-semibold text-[#C2D1F0] truncate">
              {strings.milestoneVaultSubtitle}
            </div>
          </div>
          {claimableMilestonesCount > 0 ? (
            <span className="shrink-0 rounded-full bg-[#1B8A49] border border-[#58E691] px-2.5 py-0.5 text-xs font-extrabold text-[#FFF8EB] animate-pulse">
              +{claimableMilestonesCount}
            </span>
          ) : (
            <Crown className="w-4 h-4 text-[#FFE598] shrink-0" />
          )}
        </button>

        {/* Primary Action Stack */}
        <div className="w-full flex flex-col gap-2.5 pb-1">
          <RoyalButton
            text={`${strings.play} • ${strings.levelPrefix(profile.highestUnlockedLevel)} / ${LEVEL_CATALOG.length}`}
            onClick={() => startLevel(profile.highestUnlockedLevel)}
            style="PRIMARY_EMERALD"
            icon={<Play className="w-5 h-5 fill-current" />}
          />
          <div className="grid grid-cols-2 gap-2.5">
            <RoyalButton
              text={strings.levelMapTitle}
              onClick={openLevelMap}
              style="SECONDARY_SAPPHIRE"
              icon={<Map className="w-4 h-4" />}
            />
            <RoyalButton
              text={strings.nightmareModeTitle}
              onClick={openNightmareHub}
              style="CRIMSON_DESTRUCTIVE"
              icon={<Flame className="w-4 h-4" />}
            />
          </div>
          <RoyalButton
            text={strings.onlineHubTitle}
            onClick={openOnlineHub}
            style="GOLD_REWARD"
            icon={<Globe className="w-5 h-5" />}
          />
        </div>
      </div>
    </div>
  );
};

const MetaChip: React.FC<{
  icon: React.ReactNode;
  label: string;
  badge: boolean;
  onClick: () => void;
}> = ({ icon, label, badge, onClick }) => (
  <button
    type="button"
    onClick={onClick}
    className="relative rounded-2xl bg-[#18316D]/95 border-[1.5px] border-[#F2C14E]/85 px-1.5 py-2.5 flex flex-col items-center justify-center gap-1 shadow-md cursor-pointer hover:brightness-110 active:scale-95 transition"
  >
    {icon}
    <span className="text-[11px] font-bold text-[#FFF8EB] truncate max-w-full px-1">
      {label}
    </span>
    {badge && (
      <span className="absolute top-1.5 right-1.5 w-2.5 h-2.5 rounded-full bg-[#58E691] ring-2 ring-[#10204A]" />
    )}
  </button>
);
