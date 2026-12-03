import React, { useState } from 'react';
import { CheckCircle2, Lock, Sparkles } from 'lucide-react';
import { useGame } from '../../context/GameContext';
import {
  ACHIEVEMENT_CATALOG,
  DAILY_REWARD_CATALOG,
  MILESTONE_REWARDS,
  QUEST_CATALOG,
  RELIC_CATALOG,
  relicUpgradeCost,
  relicValueAtLevel,
  SHOP_OFFERS
} from '../../data/metaCatalog';
import {
  getAchievementProgress,
  getQuestProgress,
  isAchievementClaimable,
  isMilestoneClaimable,
  isQuestClaimable
} from '../../data/metaProgression';
import { ALL_POWERUP_TYPES, PowerUpType } from '../../types/game';
import {
  PieceArtwork,
  PowerUpArtwork,
  RoyalCrownArtwork,
  VictoryVfxBurst
} from '../PieceArtwork';
import {
  RoyalButton,
  RoyalDialogHeader,
  RoyalOverlayBackdrop,
  RoyalPanel
} from '../RoyalUi';

function powerUpTitle(pu: PowerUpType, strings: ReturnType<typeof useGame>['strings']): string {
  switch (pu) {
    case 'ROYAL_HAMMER':
      return strings.powerHammer;
    case 'SIEGE_BOMB':
      return strings.powerBomb;
    case 'LIGHTNING_SWORD':
      return strings.powerLightning;
    case 'KINGS_SEAL':
      return strings.powerSeal;
  }
}

export const ShopDialog: React.FC = () => {
  const { strings, profile, buyShopOffer, closeShop } = useGame();

  return (
    <RoyalOverlayBackdrop onDismiss={closeShop}>
      <RoyalPanel className="w-full max-w-[460px] p-5 flex flex-col gap-3">
        <RoyalDialogHeader title={`${strings.shopTitle} • ${profile.coins} ${strings.coinsLabel}`} />

        <div className="max-h-[58vh] overflow-y-auto pr-1 flex flex-col gap-2">
          {SHOP_OFFERS.map((offer) => {
            const isMega = offer.id === 'offer_mega_bundle';
            const title = offer.isBundle
              ? isMega
                ? strings.megaBundleName
                : strings.bundleName
              : offer.powerUp
              ? powerUpTitle(offer.powerUp, strings)
              : strings.bundleName;
            const subtitle = offer.isBundle
              ? isMega
                ? strings.megaBundleDesc
                : strings.bundleDesc
              : strings.ownedLabel(offer.powerUp ? profile.powerUps[offer.powerUp] ?? 0 : 0);
            const canAfford = profile.coins >= offer.coinCost;

            return (
              <div
                key={offer.id}
                className={`rounded-2xl bg-[#10204A] p-3 flex items-center gap-3 ${
                  isMega
                    ? 'border-2 border-[#FFE598] shadow-[0_0_14px_rgba(242,193,78,0.28)]'
                    : 'border border-[#F2C14E]/65'
                }`}
              >
                <div className="relative w-10 h-10 shrink-0 flex items-center justify-center">
                  {offer.powerUp ? (
                    <PowerUpArtwork powerUpType={offer.powerUp} className="w-10 h-10" />
                  ) : (
                    <RoyalCrownArtwork className="w-10 h-10" />
                  )}
                  {offer.quantity > 1 && (
                    <span className="absolute -bottom-1 -right-1 rounded-full bg-[#1B8A49] border border-[#FFE598] px-1 text-[10px] font-extrabold text-[#FFF8EB]">
                      x{offer.quantity}
                    </span>
                  )}
                </div>
                <div className="flex-1 min-w-0">
                  <div className="text-sm font-extrabold text-[#FFF8EB] truncate">{title}</div>
                  <div className="text-xs font-semibold text-[#FFE598]">{subtitle}</div>
                </div>
                <RoyalButton
                  text={`${offer.coinCost}`}
                  onClick={() => buyShopOffer(offer)}
                  enabled={canAfford}
                  style="GOLD_REWARD"
                  className="w-24 shrink-0"
                  compact
                />
              </div>
            );
          })}
        </div>

        <RoyalButton text={strings.close} onClick={closeShop} style="SECONDARY_SAPPHIRE" compact />
      </RoyalPanel>
    </RoyalOverlayBackdrop>
  );
};

export const DailyRewardsDialog: React.FC = () => {
  const { strings, profile, isDailyReady, claimDailyReward, closeDaily } = useGame();

  return (
    <RoyalOverlayBackdrop onDismiss={closeDaily}>
      <RoyalPanel className="w-full max-w-[460px] p-5 flex flex-col gap-3">
        <RoyalDialogHeader title={strings.dailyTitle} />
        <p
          className={`text-xs font-extrabold text-center ${
            isDailyReady ? 'text-[#58E691]' : 'text-[#FFE598]'
          }`}
        >
          {isDailyReady ? strings.dailyReadyBadge : strings.dailyAlreadyClaimed}
        </p>

        <div className="max-h-[52vh] overflow-y-auto pr-1 flex flex-col gap-2">
          {DAILY_REWARD_CATALOG.map((tier) => {
            const isCurrent = tier.day === profile.dailyStreakDay;
            const past = tier.day < profile.dailyStreakDay;
            return (
              <div
                key={tier.day}
                className={`rounded-xl px-3 py-2 flex items-center justify-between border ${
                  isCurrent
                    ? 'bg-[#18316D] border-2 border-[#58E691]'
                    : 'bg-[#10204A] border-[#F2C14E]/50'
                }`}
              >
                <span className="text-sm font-extrabold text-[#FFF8EB]">
                  {strings.dayPrefix(tier.day)}
                </span>
                <div className="flex items-center gap-2">
                  <span className="text-xs font-extrabold text-[#FFE598]">
                    +{tier.coins} {strings.coinsLabel}
                  </span>
                  {tier.powerUp && <PowerUpArtwork powerUpType={tier.powerUp} className="w-6 h-6" />}
                  {past && <CheckCircle2 className="w-4 h-4 text-[#58E691]" />}
                </div>
              </div>
            );
          })}
        </div>

        <div className="flex gap-2.5 pt-1">
          <RoyalButton
            text={strings.close}
            onClick={closeDaily}
            style="SECONDARY_SAPPHIRE"
            className="flex-1"
            compact
          />
          <RoyalButton
            text={isDailyReady ? strings.claim : strings.claimed}
            onClick={claimDailyReward}
            enabled={isDailyReady}
            style="PRIMARY_EMERALD"
            className="flex-[1.2]"
            compact
          />
        </div>
      </RoyalPanel>
    </RoyalOverlayBackdrop>
  );
};

export const QuestsAndAchievementsDialog: React.FC = () => {
  const { strings, profile, claimQuest, claimAchievement, closeQuests } = useGame();
  const [selectedTab, setSelectedTab] = useState<0 | 1>(0);

  return (
    <RoyalOverlayBackdrop onDismiss={closeQuests}>
      <RoyalPanel className="w-full max-w-[470px] p-5 flex flex-col gap-3">
        <RoyalDialogHeader title={strings.questsTitle} />

        <div className="grid grid-cols-2 gap-2">
          <button
            type="button"
            onClick={() => setSelectedTab(0)}
            className={`rounded-xl border-[1.5px] py-2 text-xs font-extrabold cursor-pointer transition ${
              selectedTab === 0
                ? 'bg-[#1B8A49] border-[#58E691] text-[#FFF8EB]'
                : 'bg-[#10204A] border-[#F2C14E]/50 text-[#FFF8EB]'
            }`}
          >
            {strings.questsTab}
          </button>
          <button
            type="button"
            onClick={() => setSelectedTab(1)}
            className={`rounded-xl border-[1.5px] py-2 text-xs font-extrabold cursor-pointer transition ${
              selectedTab === 1
                ? 'bg-[#1B8A49] border-[#58E691] text-[#FFF8EB]'
                : 'bg-[#10204A] border-[#F2C14E]/50 text-[#FFF8EB]'
            }`}
          >
            {strings.achievementsTab}
          </button>
        </div>

        <div className="max-h-[55vh] overflow-y-auto pr-1 flex flex-col gap-2">
          {selectedTab === 0
            ? QUEST_CATALOG.map((quest) => {
                const progress = Math.min(quest.target, getQuestProgress(profile, quest));
                const claimed = profile.claimedQuestIds.includes(quest.id);
                const ready = isQuestClaimable(profile, quest);
                return (
                  <TaskProgressCard
                    key={quest.id}
                    title={strings.questTitles[quest.id] ?? quest.id}
                    progress={progress}
                    target={quest.target}
                    rewardText={`+${quest.coinReward} ${strings.coinsLabel}`}
                    claimed={claimed}
                    ready={ready}
                    claimLabel={strings.claim}
                    claimedLabel={strings.claimed}
                    onClaim={() => claimQuest(quest.id)}
                  />
                );
              })
            : ACHIEVEMENT_CATALOG.map((ach) => {
                const progress = Math.min(ach.target, getAchievementProgress(profile, ach));
                const claimed = profile.claimedAchievementIds.includes(ach.id);
                const ready = isAchievementClaimable(profile, ach);
                return (
                  <TaskProgressCard
                    key={ach.id}
                    title={strings.achievementTitles[ach.id] ?? ach.id}
                    progress={progress}
                    target={ach.target}
                    rewardText={`+${ach.coinReward} ${strings.coinsLabel}`}
                    claimed={claimed}
                    ready={ready}
                    claimLabel={strings.claim}
                    claimedLabel={strings.claimed}
                    onClaim={() => claimAchievement(ach.id)}
                  />
                );
              })}
        </div>

        <RoyalButton text={strings.close} onClick={closeQuests} style="SECONDARY_SAPPHIRE" compact />
      </RoyalPanel>
    </RoyalOverlayBackdrop>
  );
};

const TaskProgressCard: React.FC<{
  title: string;
  progress: number;
  target: number;
  rewardText: string;
  claimed: boolean;
  ready: boolean;
  claimLabel: string;
  claimedLabel: string;
  onClaim: () => void;
}> = ({
  title,
  progress,
  target,
  rewardText,
  claimed,
  ready,
  claimLabel,
  claimedLabel,
  onClaim
}) => {
  const pct = Math.round(Math.min(1, progress / Math.max(1, target)) * 100);
  return (
    <div
      className={`rounded-xl bg-[#10204A] border p-2.5 flex items-center gap-2.5 ${
        ready ? 'border-[#58E691]' : 'border-[#F2C14E]/50'
      }`}
    >
      <div className="flex-1 min-w-0">
        <div className="text-xs sm:text-sm font-extrabold text-[#FFF8EB] truncate">{title}</div>
        <div className="text-[11px] font-bold text-[#FFE598] mt-0.5">
          {progress} / {target} • {rewardText}
        </div>
        <div className="w-full h-1.5 rounded-full bg-[#0A1432] overflow-hidden mt-1.5">
          <div
            className={`h-full rounded-full ${
              claimed || ready ? 'bg-[#58E691]' : 'bg-[#FFE598]'
            }`}
            style={{ width: `${pct}%` }}
          />
        </div>
      </div>
      <RoyalButton
        text={claimed ? claimedLabel : claimLabel}
        onClick={onClaim}
        enabled={ready}
        style={claimed ? 'SECONDARY_SAPPHIRE' : 'PRIMARY_EMERALD'}
        className="w-24 shrink-0"
        compact
      />
    </div>
  );
};

export const RelicHallDialog: React.FC = () => {
  const {
    strings,
    profile,
    upgradeOrRestoreRelic,
    toggleEquipRelic,
    closeRelicHall
  } = useGame();

  return (
    <RoyalOverlayBackdrop onDismiss={closeRelicHall}>
      <RoyalPanel className="w-full max-w-[480px] p-5 flex flex-col gap-3">
        <RoyalDialogHeader
          title={`${strings.relicHallTitle} (${profile.equippedRelicIds.length}/2)`}
        />
        <p className="text-xs font-bold text-[#FFE598] text-center">{strings.relicLoadoutHint}</p>

        <div className="max-h-[56vh] overflow-y-auto pr-1 flex flex-col gap-2.5">
          {RELIC_CATALOG.map((relic) => {
            const unlocked = profile.highestUnlockedLevel >= relic.unlockAtLevel;
            const curLv = profile.relicLevels[relic.id] ?? 0;
            const isEquipped = profile.equippedRelicIds.includes(relic.id);
            const isOwned = curLv > 0;
            const canUpgrade = curLv < 3;
            const cost = curLv === 0 ? relic.restoreCostBase : relicUpgradeCost(relic, curLv);
            const value = relicValueAtLevel(relic, Math.max(1, curLv));

            return (
              <div
                key={relic.id}
                className={`rounded-2xl p-3 flex flex-col gap-2 border ${
                  isEquipped
                    ? 'bg-[#18316D] border-2 border-[#58E691]'
                    : 'bg-[#10204A] border-[#F2C14E]/55'
                }`}
              >
                <div className="flex items-center gap-2.5">
                  <div className="w-9 h-9 shrink-0">
                    <PieceArtwork pieceType={relic.iconPiece} />
                  </div>
                  <div className="flex-1 min-w-0">
                    <div className="text-sm font-extrabold text-[#FFF8EB] truncate">
                      {strings.relicNames[relic.id] ?? relic.id} {isOwned ? `Lv.${curLv}` : ''}
                    </div>
                    <div
                      className={`text-xs font-semibold ${
                        unlocked ? 'text-[#FFE598]' : 'text-[#7D93C4]'
                      }`}
                    >
                      {unlocked
                        ? strings.relicBuffText(relic.buffType, value)
                        : strings.lockedLevelNote(relic.unlockAtLevel - 1)}
                    </div>
                  </div>
                  {!unlocked ? (
                    <Lock className="w-5 h-5 text-[#7D93C4] shrink-0" />
                  ) : isEquipped ? (
                    <Sparkles className="w-5 h-5 text-[#58E691] shrink-0" />
                  ) : null}
                </div>

                {unlocked && (
                  <div className="flex gap-2">
                    {isOwned && (
                      <RoyalButton
                        text={isEquipped ? strings.unequip : strings.equip}
                        onClick={() => toggleEquipRelic(relic.id)}
                        style={isEquipped ? 'SECONDARY_SAPPHIRE' : 'PRIMARY_EMERALD'}
                        className="flex-1"
                        compact
                      />
                    )}
                    <RoyalButton
                      text={canUpgrade ? `${strings.restore} (${cost})` : strings.maxLevelLabel}
                      onClick={() => upgradeOrRestoreRelic(relic.id)}
                      enabled={canUpgrade && profile.coins >= cost}
                      style="GOLD_REWARD"
                      className="flex-1"
                      compact
                    />
                  </div>
                )}
              </div>
            );
          })}
        </div>

        <RoyalButton
          text={strings.close}
          onClick={closeRelicHall}
          style="SECONDARY_SAPPHIRE"
          compact
        />
      </RoyalPanel>
    </RoyalOverlayBackdrop>
  );
};

export const MilestoneVaultDialog: React.FC = () => {
  const { settings, strings, profile, claimMilestoneReward, closeMilestoneVault } = useGame();
  const isArabic = settings.language === 'ar';

  return (
    <RoyalOverlayBackdrop onDismiss={closeMilestoneVault}>
      <RoyalPanel className="w-full max-w-[490px] p-5 flex flex-col gap-3">
        <RoyalDialogHeader title={strings.milestoneVaultTitle} />

        <div className="flex items-center gap-3 rounded-2xl bg-[#10204A]/90 border border-[#F2C14E]/60 px-3 py-2">
          <VictoryVfxBurst className="w-14 h-14 shrink-0" />
          <div className="flex-1 min-w-0">
            <div className="text-xs sm:text-sm font-extrabold text-[#FFE598]">
              {strings.milestoneVaultSubtitle}
            </div>
            <div className="text-[11px] font-bold text-[#C2D1F0] mt-0.5">
              {profile.claimedMilestoneLevels.length} / {MILESTONE_REWARDS.length} {strings.claimed}
            </div>
          </div>
        </div>

        <div className="max-h-[54vh] overflow-y-auto pr-1 flex flex-col gap-2">
          {MILESTONE_REWARDS.map((milestone) => {
            const claimed = profile.claimedMilestoneLevels.includes(milestone.level);
            const ready = isMilestoneClaimable(profile, milestone);
            const beaten = claimed || ready;
            const pct = Math.min(
              100,
              Math.round((Math.min(profile.highestUnlockedLevel, milestone.level) / milestone.level) * 100)
            );
            const vaultTitle = isArabic ? milestone.titleAr : milestone.titleEn;

            return (
              <div
                key={milestone.level}
                className={`rounded-2xl p-3 flex items-center gap-3 border ${
                  ready
                    ? 'bg-[#18316D] border-2 border-[#58E691] shadow-md'
                    : claimed
                    ? 'bg-[#10204A]/70 border-[#F2C14E]/35 opacity-85'
                    : 'bg-[#10204A] border-[#F2C14E]/50'
                }`}
              >
                <div className="w-10 h-10 shrink-0 flex items-center justify-center rounded-xl bg-[#0A1432] border border-[#F2C14E]/60">
                  <RoyalCrownArtwork className="w-7 h-7" />
                </div>

                <div className="flex-1 min-w-0">
                  <div className="flex items-center gap-1.5">
                    <span className="text-xs sm:text-sm font-extrabold text-[#FFF8EB] truncate">
                      {vaultTitle}
                    </span>
                    <span className="shrink-0 rounded-full bg-[#24438E] px-2 py-0.5 text-[10px] font-extrabold text-[#FFE598]">
                      {strings.levelPrefix(milestone.level)}
                    </span>
                  </div>

                  <div className="flex flex-wrap items-center gap-2 mt-1">
                    <span className="text-xs font-extrabold text-[#FFE598]">
                      +{milestone.coins} {strings.coinsLabel}
                    </span>
                    {ALL_POWERUP_TYPES.map((pu) => {
                      const amt = milestone.powerUps[pu] ?? 0;
                      if (amt <= 0) return null;
                      return (
                        <span
                          key={pu}
                          className="inline-flex items-center gap-0.5 rounded-lg bg-[#18316D] border border-[#F2C14E]/45 px-1.5 py-0.5 text-[10px] font-extrabold text-[#58E691]"
                        >
                          <PowerUpArtwork powerUpType={pu} className="w-4 h-4" />
                          +{amt}
                        </span>
                      );
                    })}
                  </div>

                  {!beaten && (
                    <>
                      <div className="text-[10px] font-bold text-[#95ACDD] mt-1">
                        {strings.milestoneUnlockNote(milestone.level)}
                      </div>
                      <div className="w-full h-1.5 rounded-full bg-[#0A1432] overflow-hidden mt-1">
                        <div
                          className="h-full rounded-full bg-[#F2C14E]"
                          style={{ width: `${pct}%` }}
                        />
                      </div>
                    </>
                  )}
                </div>

                <RoyalButton
                  text={claimed ? strings.claimed : ready ? strings.claim : strings.locked}
                  onClick={() => claimMilestoneReward(milestone.level)}
                  enabled={ready}
                  style={claimed ? 'SECONDARY_SAPPHIRE' : ready ? 'GOLD_REWARD' : 'SECONDARY_SAPPHIRE'}
                  className="w-24 shrink-0"
                  compact
                />
              </div>
            );
          })}
        </div>

        <RoyalButton
          text={strings.close}
          onClick={closeMilestoneVault}
          style="SECONDARY_SAPPHIRE"
          compact
        />
      </RoyalPanel>
    </RoyalOverlayBackdrop>
  );
};

