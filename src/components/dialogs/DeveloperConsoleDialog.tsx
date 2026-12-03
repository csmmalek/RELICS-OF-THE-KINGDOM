import React, { useEffect, useState } from 'react';
import { Plus, Save, Sparkles, Trash2 } from 'lucide-react';
import { useGame } from '../../context/GameContext';
import { LEVEL_CATALOG } from '../../data/levelCatalog';
import {
  AccountStatus,
  CloudUserProfile,
  EventCategory,
  EventGoalKind,
  GameConfig,
  LiveEvent,
  safeParseAccountStatus
} from '../../types/online';
import { CenteredCloudLoader, CloudErrorBanner } from '../../screens/OnlineHubSocialTabs';
import {
  RoyalButton,
  RoyalDialogHeader,
  RoyalOverlayBackdrop,
  RoyalPanel
} from '../RoyalUi';

export const DeveloperConsoleDialog: React.FC = () => {
  const {
    strings,
    remoteConfig,
    adminEventsState,
    adminUsersState,
    onlineStatusBanner,
    clearOnlineStatusBanner,
    adminSaveConfigAction,
    adminSeedEventsAction,
    adminUpsertEventAction,
    adminDeleteEventAction,
    adminUpdatePlayerAction,
    closeDevConsole
  } = useGame();

  const [selectedTab, setSelectedTab] = useState<0 | 1 | 2>(0);

  return (
    <RoyalOverlayBackdrop onDismiss={closeDevConsole}>
      <RoyalPanel className="w-full max-w-[540px] p-5 flex flex-col gap-3">
        <RoyalDialogHeader title={strings.devConsoleTitle} />

        {onlineStatusBanner && (
          <button
            type="button"
            onClick={clearOnlineStatusBanner}
            className="w-full rounded-xl bg-[#1B8A49] border border-[#FFE598] px-3 py-2 text-xs font-bold text-[#FFF8EB] text-center cursor-pointer"
          >
            {onlineStatusBanner}
          </button>
        )}

        <div className="grid grid-cols-3 gap-1.5">
          <DevTabChip
            label={strings.devTabConfig}
            selected={selectedTab === 0}
            onClick={() => setSelectedTab(0)}
          />
          <DevTabChip
            label={strings.devTabEvents}
            selected={selectedTab === 1}
            onClick={() => setSelectedTab(1)}
          />
          <DevTabChip
            label={strings.devTabAccounts}
            selected={selectedTab === 2}
            onClick={() => setSelectedTab(2)}
          />
        </div>

        <div className="max-h-[56vh] overflow-y-auto pr-1 flex flex-col gap-2.5">
          {selectedTab === 0 ? (
            <DevGameConfigTab
              remoteConfig={remoteConfig}
              onSave={(cfg) => void adminSaveConfigAction(cfg, strings.devSavedSuccess)}
            />
          ) : selectedTab === 1 ? (
            <DevEventsTab
              eventsState={adminEventsState}
              onSeedDefaults={() => void adminSeedEventsAction(strings.devSavedSuccess)}
              onUpsertEvent={(evt) => void adminUpsertEventAction(evt, strings.devSavedSuccess)}
              onDeleteEvent={(id) => void adminDeleteEventAction(id)}
            />
          ) : (
            <DevAccountsTab
              usersState={adminUsersState}
              onUpdateUser={(user, coins, level, status, gift) =>
                void adminUpdatePlayerAction(
                  user,
                  coins,
                  level,
                  status,
                  gift,
                  strings.devSavedSuccess
                )
              }
            />
          )}
        </div>

        <RoyalButton
          text={strings.close}
          onClick={closeDevConsole}
          style="CRIMSON_DESTRUCTIVE"
          compact
        />
      </RoyalPanel>
    </RoyalOverlayBackdrop>
  );
};

const DevGameConfigTab: React.FC<{
  remoteConfig: GameConfig;
  onSave: (cfg: GameConfig) => void;
}> = ({ remoteConfig, onSave }) => {
  const { strings } = useGame();
  const [guestMax, setGuestMax] = useState(remoteConfig.guestMaxLevel);
  const [coinMult, setCoinMult] = useState(remoteConfig.globalCoinMultiplier);
  const [annAr, setAnnAr] = useState(remoteConfig.announcementAr);
  const [annEn, setAnnEn] = useState(remoteConfig.announcementEn);
  const [seasonAr, setSeasonAr] = useState(remoteConfig.seasonTitleAr);
  const [seasonEn, setSeasonEn] = useState(remoteConfig.seasonTitleEn);
  const [maintenance, setMaintenance] = useState(remoteConfig.maintenanceMode);

  useEffect(() => {
    setGuestMax(remoteConfig.guestMaxLevel);
    setCoinMult(remoteConfig.globalCoinMultiplier);
    setAnnAr(remoteConfig.announcementAr);
    setAnnEn(remoteConfig.announcementEn);
    setSeasonAr(remoteConfig.seasonTitleAr);
    setSeasonEn(remoteConfig.seasonTitleEn);
    setMaintenance(remoteConfig.maintenanceMode);
  }, [remoteConfig]);

  return (
    <div className="flex flex-col gap-2.5">
      <StepperRow
        label={strings.devGuestLimitLabel(guestMax)}
        onMinus={() => setGuestMax((v) => Math.max(1, v - 1))}
        onPlus={() => setGuestMax((v) => Math.min(LEVEL_CATALOG.length, v + 1))}
      />
      <StepperRow
        label={strings.devCoinMultLabel(coinMult)}
        onMinus={() => setCoinMult((v) => Math.max(1, v - 1))}
        onPlus={() => setCoinMult((v) => Math.min(5, v + 1))}
      />

      <DevInput
        label={strings.devSeasonArHint}
        value={seasonAr}
        maxLength={80}
        onChange={setSeasonAr}
      />
      <DevInput
        label={strings.devSeasonEnHint}
        value={seasonEn}
        maxLength={80}
        onChange={setSeasonEn}
      />
      <DevInput
        label={strings.devAnnouncementArHint}
        value={annAr}
        maxLength={180}
        onChange={setAnnAr}
      />
      <DevInput
        label={strings.devAnnouncementEnHint}
        value={annEn}
        maxLength={180}
        onChange={setAnnEn}
      />

      <div className="rounded-xl bg-[#10204A] border border-[#F2C14E]/45 px-3 py-2 flex items-center justify-between gap-2">
        <span className="text-xs sm:text-sm font-bold text-[#FFF8EB]">
          {strings.devMaintenanceLabel}
        </span>
        <button
          type="button"
          role="switch"
          aria-checked={maintenance}
          onClick={() => setMaintenance((m) => !m)}
          className={`w-12 h-6 rounded-full p-0.5 transition-colors cursor-pointer shrink-0 ${
            maintenance ? 'bg-[#E5484D]' : 'bg-[#18316D]'
          }`}
        >
          <div
            className={`w-5 h-5 rounded-full bg-[#FFF8EB] shadow transition-transform ${
              maintenance ? 'ltr:translate-x-6 rtl:-translate-x-6' : 'translate-x-0'
            }`}
          />
        </button>
      </div>

      <RoyalButton
        text={strings.devSaveConfigButton}
        onClick={() =>
          onSave({
            ...remoteConfig,
            guestMaxLevel: guestMax,
            globalCoinMultiplier: coinMult,
            announcementAr: annAr,
            announcementEn: annEn,
            seasonTitleAr: seasonAr,
            seasonTitleEn: seasonEn,
            maintenanceMode: maintenance
          })
        }
        style="PRIMARY_EMERALD"
        icon={<Save className="w-4 h-4" />}
        compact
      />
    </div>
  );
};

const DevEventsTab: React.FC<{
  eventsState: ReturnType<typeof useGame>['adminEventsState'];
  onSeedDefaults: () => void;
  onUpsertEvent: (evt: LiveEvent) => void;
  onDeleteEvent: (id: string) => void;
}> = ({ eventsState, onSeedDefaults, onUpsertEvent, onDeleteEvent }) => {
  const { strings } = useGame();
  const [category, setCategory] = useState<EventCategory>('DAILY');
  const [goalKind, setGoalKind] = useState<EventGoalKind>('WIN_LEVELS');
  const [titleAr, setTitleAr] = useState('');
  const [titleEn, setTitleEn] = useState('');
  const [descAr, setDescAr] = useState('');
  const [descEn, setDescEn] = useState('');
  const [targetCount, setTargetCount] = useState(5);
  const [rewardCoins, setRewardCoins] = useState(300);

  const categories: Array<{ id: EventCategory; label: string }> = [
    { id: 'DAILY', label: strings.eventDailyLabel },
    { id: 'WEEKLY', label: strings.eventWeeklyLabel },
    { id: 'SEASONAL', label: strings.eventSeasonalLabel }
  ];

  const goalKinds: Array<{ id: EventGoalKind; label: string }> = [
    { id: 'WIN_LEVELS', label: 'Levels' },
    { id: 'COLLECT_STARS', label: 'Stars' },
    { id: 'CLEAR_NIGHTMARES', label: 'Nightmare' },
    { id: 'MATCH_PIECES', label: 'Matches' }
  ];

  const canPublish = titleAr.trim().length >= 2 || titleEn.trim().length >= 2;

  return (
    <div className="flex flex-col gap-2.5">
      <RoyalButton
        text={strings.devSeedEventsButton}
        onClick={onSeedDefaults}
        style="GOLD_REWARD"
        icon={<Sparkles className="w-4 h-4" />}
        compact
      />

      <div className="rounded-2xl bg-[#10204A] border border-[#F2C14E]/60 p-3 flex flex-col gap-2">
        <div className="text-xs sm:text-sm font-extrabold text-[#FFE598]">
          {strings.devAddEventTitle}
        </div>
        <div className="grid grid-cols-3 gap-1.5">
          {categories.map((cat) => (
            <DevTabChip
              key={cat.id}
              label={cat.label}
              selected={category === cat.id}
              onClick={() => setCategory(cat.id)}
            />
          ))}
        </div>
        <div className="grid grid-cols-4 gap-1">
          {goalKinds.map((gk) => (
            <DevTabChip
              key={gk.id}
              label={gk.label}
              selected={goalKind === gk.id}
              onClick={() => setGoalKind(gk.id)}
            />
          ))}
        </div>
        <DevInput
          label={strings.devEventTitleArHint}
          value={titleAr}
          maxLength={80}
          onChange={setTitleAr}
        />
        <DevInput
          label={strings.devEventTitleEnHint}
          value={titleEn}
          maxLength={80}
          onChange={setTitleEn}
        />
        <DevInput
          label={strings.devEventDescArHint}
          value={descAr}
          maxLength={200}
          onChange={setDescAr}
        />
        <DevInput
          label={strings.devEventDescEnHint}
          value={descEn}
          maxLength={200}
          onChange={setDescEn}
        />
        <StepperRow
          label={`Target: ${targetCount}`}
          onMinus={() => setTargetCount((v) => Math.max(1, v - 1))}
          onPlus={() => setTargetCount((v) => v + 5)}
        />
        <StepperRow
          label={`Coins: +${rewardCoins}`}
          onMinus={() => setRewardCoins((v) => Math.max(0, v - 50))}
          onPlus={() => setRewardCoins((v) => v + 100)}
        />
        <RoyalButton
          text={strings.devPublishEventButton}
          enabled={canPublish}
          onClick={() => {
            const safeAr = titleAr.trim() || titleEn.trim();
            const safeEn = titleEn.trim() || titleAr.trim();
            if (safeAr.length >= 2 && safeEn.length >= 2) {
              onUpsertEvent({
                id: '',
                titleAr: safeAr,
                titleEn: safeEn,
                descriptionAr: descAr.trim(),
                descriptionEn: descEn.trim(),
                category,
                goalKind,
                targetCount,
                rewardCoins,
                rewardPowerUp: 'ROYAL_HAMMER',
                activeFlag: true,
                scheduleLabel: category
              });
              setTitleAr('');
              setTitleEn('');
              setDescAr('');
              setDescEn('');
            }
          }}
          style="PRIMARY_EMERALD"
          icon={<Plus className="w-4 h-4" />}
          compact
        />
      </div>

      {eventsState.status === 'success' &&
        eventsState.data.map((evt) => (
          <div
            key={evt.id}
            className="rounded-xl bg-[#18316D] border border-[#F2C14E]/50 p-2.5 flex items-center gap-2"
          >
            <div className="flex-1 min-w-0">
              <div className="text-xs font-extrabold text-[#FFF8EB] truncate">
                {evt.titleAr} / {evt.titleEn}
              </div>
              <div className="text-[11px] font-bold text-[#FFE598] truncate">
                {evt.category} • {evt.goalKind} ({evt.targetCount}) • +{evt.rewardCoins}
              </div>
            </div>
            <button
              type="button"
              role="switch"
              aria-checked={evt.activeFlag}
              onClick={() => onUpsertEvent({ ...evt, activeFlag: !evt.activeFlag })}
              className={`w-10 h-5 rounded-full p-0.5 transition-colors cursor-pointer shrink-0 ${
                evt.activeFlag ? 'bg-[#2ECC71]' : 'bg-[#10204A]'
              }`}
            >
              <div
                className={`w-4 h-4 rounded-full bg-[#FFF8EB] shadow transition-transform ${
                  evt.activeFlag ? 'ltr:translate-x-5 rtl:-translate-x-5' : 'translate-x-0'
                }`}
              />
            </button>
            <button
              type="button"
              onClick={() => onDeleteEvent(evt.id)}
              aria-label="Delete event"
              className="p-1.5 text-[#FF7A7E] hover:brightness-125 cursor-pointer"
            >
              <Trash2 className="w-4 h-4" />
            </button>
          </div>
        ))}
    </div>
  );
};

const DevAccountsTab: React.FC<{
  usersState: ReturnType<typeof useGame>['adminUsersState'];
  onUpdateUser: (
    user: CloudUserProfile,
    coins: number,
    level: number,
    status: AccountStatus,
    gift: number
  ) => void;
}> = ({ usersState, onUpdateUser }) => {
  const { strings } = useGame();
  const [search, setSearch] = useState('');
  const statuses: AccountStatus[] = ['ACTIVE', 'VIP', 'SUSPENDED'];

  return (
    <div className="flex flex-col gap-2.5">
      <DevInput label="Search UID / Name" value={search} maxLength={60} onChange={setSearch} />

      {usersState.status === 'loading' ? (
        <CenteredCloudLoader label={strings.loadingLabel} />
      ) : usersState.status === 'error' ? (
        <CloudErrorBanner message={usersState.message} />
      ) : (
        usersState.data
          .filter(
            (u) =>
              !search.trim() ||
              u.displayName.toLowerCase().includes(search.toLowerCase()) ||
              u.userId.toLowerCase().includes(search.toLowerCase())
          )
          .map((user) => {
            const curStatus = safeParseAccountStatus(user.accountStatus);
            return (
              <div
                key={user.userId}
                className="rounded-xl bg-[#10204A] border border-[#F2C14E]/60 p-2.5 flex flex-col gap-2"
              >
                <div className="flex items-center justify-between gap-2 text-xs font-extrabold">
                  <span className="text-[#FFF8EB] truncate">
                    {user.displayName || user.userId.slice(0, 10)}
                  </span>
                  <span className="text-[#FFE598] shrink-0">
                    Lv {user.highestUnlockedLevel} • ★{user.totalStars} • {user.coins}c
                  </span>
                </div>
                <div className="flex gap-1.5">
                  <RoyalButton
                    text={strings.devGiftPlayerButton}
                    onClick={() =>
                      onUpdateUser(
                        user,
                        user.coins + 500,
                        user.highestUnlockedLevel,
                        curStatus,
                        1
                      )
                    }
                    style="GOLD_REWARD"
                    className="flex-1"
                    compact
                  />
                  <RoyalButton
                    text={strings.devUnlockMaxButton}
                    onClick={() =>
                      onUpdateUser(user, user.coins, LEVEL_CATALOG.length, curStatus, 0)
                    }
                    style="SECONDARY_SAPPHIRE"
                    className="flex-1"
                    compact
                  />
                </div>
                <div className="grid grid-cols-3 gap-1.5">
                  {statuses.map((st) => (
                    <DevTabChip
                      key={st}
                      label={st}
                      selected={curStatus === st}
                      onClick={() =>
                        onUpdateUser(user, user.coins, user.highestUnlockedLevel, st, 0)
                      }
                    />
                  ))}
                </div>
              </div>
            );
          })
      )}
    </div>
  );
};

const DevInput: React.FC<{
  label: string;
  value: string;
  maxLength: number;
  onChange: (val: string) => void;
}> = ({ label, value, maxLength, onChange }) => (
  <div className="flex flex-col gap-1">
    <label className="text-[11px] font-bold text-[#FFE598]">{label}</label>
    <input
      type="text"
      value={value}
      maxLength={maxLength}
      onChange={(e) => onChange(e.target.value)}
      className="w-full rounded-xl bg-[#10204A] border border-[#F2C14E]/60 px-2.5 py-1.5 text-xs text-[#FFF8EB] focus:outline-none focus:border-[#FFE598]"
    />
  </div>
);

const StepperRow: React.FC<{
  label: string;
  onMinus: () => void;
  onPlus: () => void;
}> = ({ label, onMinus, onPlus }) => (
  <div className="rounded-xl bg-[#10204A] border border-[#F2C14E]/45 px-3 py-2 flex items-center justify-between gap-2">
    <span className="text-xs sm:text-sm font-bold text-[#FFF8EB]">{label}</span>
    <div className="flex items-center gap-2 shrink-0">
      <button
        type="button"
        onClick={onMinus}
        className="w-9 h-9 rounded-xl bg-[#18316D] border border-[#F2C14E]/50 text-[#FFF8EB] font-extrabold cursor-pointer hover:brightness-110 active:scale-95"
      >
        -
      </button>
      <button
        type="button"
        onClick={onPlus}
        className="w-9 h-9 rounded-xl bg-[#1B8A49] border border-[#FFE598]/70 text-[#FFF8EB] font-extrabold cursor-pointer hover:brightness-110 active:scale-95"
      >
        +
      </button>
    </div>
  </div>
);

const DevTabChip: React.FC<{
  label: string;
  selected: boolean;
  onClick: () => void;
}> = ({ label, selected, onClick }) => (
  <button
    type="button"
    onClick={onClick}
    className={`rounded-xl border px-2 py-1.5 text-[11px] font-bold truncate cursor-pointer transition ${
      selected
        ? 'bg-[#1B8A49] border-[#FFE598] text-[#FFF8EB]'
        : 'bg-[#18316D] border-[#F2C14E]/45 text-[#FFF8EB] hover:brightness-110'
    }`}
  >
    {label}
  </button>
);
