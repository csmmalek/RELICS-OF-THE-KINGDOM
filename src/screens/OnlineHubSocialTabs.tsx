import React, { useState } from 'react';
import {
  Check,
  Loader2,
  MessageCircle,
  Plus,
  Send,
  Star,
  Trash2,
  UserPlus,
  Users,
  X
} from 'lucide-react';
import { useGame } from '../context/GameContext';
import { avatarById } from '../data/avatarCatalog';
import { ChatMessage, CloudUiState, PublicPlayerCard } from '../types/online';
import { RoyalButton, RoyalPanel } from '../components/RoyalUi';

export const CenteredCloudLoader: React.FC<{ label: string }> = ({ label }) => (
  <div className="w-full py-8 flex items-center justify-center gap-2.5 text-sm font-bold text-[#FFF8EB]">
    <Loader2 className="w-5 h-5 text-[#FFE598] animate-spin" />
    <span>{label}</span>
  </div>
);

export const CloudErrorBanner: React.FC<{ message: string }> = ({ message }) => (
  <div className="w-full rounded-xl bg-[#971F24]/90 border border-[#FF7A7E] p-3 text-xs text-[#FFF8EB]">
    {message}
  </div>
);

export const ClansHubTab: React.FC<{ myCard: PublicPlayerCard }> = ({ myCard }) => {
  const {
    strings,
    currentUser,
    myClansState,
    openClansState,
    selectedClanId,
    clanMessagesState,
    createClanAction,
    joinClanAction,
    leaveClanAction,
    selectClanChat,
    sendClanMessageAction
  } = useGame();

  const [clanNameInput, setClanNameInput] = useState('');
  const [clanDescInput, setClanDescInput] = useState('');

  if (!currentUser) return null;

  const myClans = myClansState.status === 'success' ? myClansState.data : [];
  const activeClan = myClans.find((c) => c.id === selectedClanId) ?? myClans[0] ?? null;

  if (selectedClanId && activeClan) {
    return (
      <ChatConversationPane
        title={activeClan.name}
        subtitle={strings.membersLabel(activeClan.memberCount)}
        currentUid={currentUser.uid}
        messagesState={clanMessagesState}
        onSend={(text) =>
          sendClanMessageAction(activeClan.id, myCard, activeClan.memberUids, text)
        }
        onCloseChat={() => selectClanChat(null)}
      />
    );
  }

  return (
    <div className="flex flex-col gap-3 pb-6">
      {myClans.length > 0 ? (
        <>
          <h3 className="text-sm font-extrabold text-[#FFE598]">{strings.myClanHeader}</h3>
          {myClans.map((clan) => (
            <ClanCard
              key={clan.id}
              name={clan.name}
              description={clan.description}
              emblemId={clan.emblemId}
              memberCount={clan.memberCount}
              totalStars={clan.totalStars}
              isMember={true}
              onJoin={() => {}}
              onLeave={() => void leaveClanAction(clan, myCard)}
              onOpenChat={() => selectClanChat(clan.id)}
            />
          ))}
        </>
      ) : (
        <RoyalPanel className="p-4 flex flex-col gap-2.5">
          <h3 className="text-sm font-extrabold text-[#FFE598]">{strings.createClanTitle}</h3>
          <input
            type="text"
            value={clanNameInput}
            maxLength={32}
            onChange={(e) => setClanNameInput(e.target.value)}
            placeholder={strings.clanNameHint}
            className="w-full rounded-xl bg-[#0A1432]/85 border border-[#F2C14E]/60 px-3 py-2 text-sm text-[#FFF8EB] placeholder:text-[#7D93C4] focus:outline-none focus:border-[#FFE598]"
          />
          <input
            type="text"
            value={clanDescInput}
            maxLength={160}
            onChange={(e) => setClanDescInput(e.target.value)}
            placeholder={strings.clanDescHint}
            className="w-full rounded-xl bg-[#0A1432]/85 border border-[#F2C14E]/60 px-3 py-2 text-sm text-[#FFF8EB] placeholder:text-[#7D93C4] focus:outline-none focus:border-[#FFE598]"
          />
          <RoyalButton
            text={strings.createClanButton}
            enabled={clanNameInput.trim().length >= 2}
            style="PRIMARY_EMERALD"
            icon={<Plus className="w-4 h-4" />}
            onClick={async () => {
              const ok = await createClanAction(
                myCard,
                clanNameInput,
                clanDescInput,
                myCard.equippedAvatarId
              );
              if (ok) {
                setClanNameInput('');
                setClanDescInput('');
              }
            }}
          />
        </RoyalPanel>
      )}

      <h3 className="text-sm font-extrabold text-[#FFE598] mt-1">
        {strings.discoverClansHeader}
      </h3>

      {openClansState.status === 'loading' ? (
        <CenteredCloudLoader label={strings.loadingLabel} />
      ) : openClansState.status === 'error' ? (
        <CloudErrorBanner message={openClansState.message} />
      ) : (
        openClansState.data
          .filter((c) => !myClans.some((mc) => mc.id === c.id))
          .map((clan) => (
            <ClanCard
              key={clan.id}
              name={clan.name}
              description={clan.description}
              emblemId={clan.emblemId}
              memberCount={clan.memberCount}
              totalStars={clan.totalStars}
              isMember={clan.memberUids.includes(currentUser.uid)}
              onJoin={() => void joinClanAction(clan, myCard)}
              onLeave={() => void leaveClanAction(clan, myCard)}
              onOpenChat={() => selectClanChat(clan.id)}
            />
          ))
      )}
    </div>
  );
};

const ClanCard: React.FC<{
  name: string;
  description: string;
  emblemId: string;
  memberCount: number;
  totalStars: number;
  isMember: boolean;
  onJoin: () => void;
  onLeave: () => void;
  onOpenChat: () => void;
}> = ({
  name,
  description,
  emblemId,
  memberCount,
  totalStars,
  isMember,
  onJoin,
  onLeave,
  onOpenChat
}) => {
  const { strings } = useGame();
  const emblem = avatarById(emblemId);

  return (
    <div
      className={`rounded-2xl bg-[#10204A]/94 border-[1.5px] p-3.5 flex flex-col gap-3 shadow-lg ${
        isMember ? 'border-[#58E691]' : 'border-[#F2C14E]/60'
      }`}
    >
      <div className="flex items-center gap-3">
        <img
          src={emblem.imageUrl}
          alt={name}
          className="w-11 h-11 rounded-full object-cover border-[1.5px] border-[#F2C14E] shrink-0"
        />
        <div className="flex-1 min-w-0">
          <div className="text-sm font-extrabold text-[#FFF8EB] truncate">{name}</div>
          {description && (
            <div className="text-xs text-[#C2D1F0] line-clamp-2">{description}</div>
          )}
          <div className="flex items-center gap-3 mt-1 text-xs font-bold">
            <span className="text-[#FFE598]">{strings.membersLabel(memberCount)}</span>
            <span className="flex items-center gap-1 text-[#FFF8EB]">
              <Star className="w-3.5 h-3.5 text-[#FFE598] fill-[#FFE598]" />
              {totalStars}
            </span>
          </div>
        </div>
      </div>

      <div className="flex gap-2">
        {isMember ? (
          <>
            <RoyalButton
              text={strings.openChatButton}
              onClick={onOpenChat}
              style="PRIMARY_EMERALD"
              icon={<MessageCircle className="w-4 h-4" />}
              className="flex-[1.2]"
              compact
            />
            <RoyalButton
              text={strings.leaveClanButton}
              onClick={onLeave}
              style="CRIMSON_DESTRUCTIVE"
              className="flex-1"
              compact
            />
          </>
        ) : (
          <RoyalButton
            text={strings.joinClanButton}
            onClick={onJoin}
            style="SECONDARY_SAPPHIRE"
            icon={<Users className="w-4 h-4" />}
            className="w-full"
            compact
          />
        )}
      </div>
    </div>
  );
};

export const FriendsHubTab: React.FC<{ myCard: PublicPlayerCard }> = ({ myCard }) => {
  const {
    strings,
    currentUser,
    friendshipsState,
    leaderboardState,
    selectedFriendChatId,
    friendMessagesState,
    sendFriendRequestAction,
    acceptFriendRequestAction,
    removeFriendshipAction,
    selectFriendChat,
    sendFriendMessageAction
  } = useGame();

  if (!currentUser) return null;

  const friendships = friendshipsState.status === 'success' ? friendshipsState.data : [];
  const activeFriendship = friendships.find(
    (f) => f.id === selectedFriendChatId && f.status === 'ACCEPTED'
  );

  if (selectedFriendChatId && activeFriendship) {
    const peerName =
      activeFriendship.requesterUid === currentUser.uid
        ? activeFriendship.recipientName
        : activeFriendship.requesterName;
    return (
      <ChatConversationPane
        title={peerName}
        subtitle={strings.friendsTab}
        currentUid={currentUser.uid}
        messagesState={friendMessagesState}
        onSend={(text) =>
          sendFriendMessageAction(
            activeFriendship.id,
            myCard,
            activeFriendship.memberUids,
            text
          )
        }
        onCloseChat={() => selectFriendChat(null)}
      />
    );
  }

  const incomingPending = friendships.filter(
    (f) => f.status === 'PENDING' && f.recipientUid === currentUser.uid
  );
  const acceptedFriends = friendships.filter((f) => f.status === 'ACCEPTED');
  const relatedUids = new Set<string>([
    currentUser.uid,
    ...friendships.flatMap((f) => f.memberUids)
  ]);

  return (
    <div className="flex flex-col gap-3 pb-6">
      {incomingPending.length > 0 && (
        <>
          <h3 className="text-sm font-extrabold text-[#FFE598]">
            {strings.pendingRequestsHeader}
          </h3>
          {incomingPending.map((req) => {
            const avatar = avatarById(req.requesterAvatarId);
            return (
              <div
                key={req.id}
                className="rounded-2xl bg-[#18316D] border-[1.5px] border-[#FFE598] p-2.5 flex items-center gap-2.5"
              >
                <img
                  src={avatar.imageUrl}
                  alt={req.requesterName}
                  className="w-10 h-10 rounded-full object-cover shrink-0"
                />
                <span className="flex-1 text-sm font-bold text-[#FFF8EB] truncate">
                  {req.requesterName}
                </span>
                <button
                  type="button"
                  aria-label={strings.acceptButton}
                  onClick={() => void acceptFriendRequestAction(req.id)}
                  className="w-9 h-9 rounded-full bg-[#1B8A49] text-[#FFF8EB] flex items-center justify-center cursor-pointer hover:brightness-110"
                >
                  <Check className="w-4 h-4" />
                </button>
                <button
                  type="button"
                  aria-label={strings.declineButton}
                  onClick={() => void removeFriendshipAction(req.id)}
                  className="w-9 h-9 rounded-full bg-[#971F24] text-[#FFF8EB] flex items-center justify-center cursor-pointer hover:brightness-110"
                >
                  <X className="w-4 h-4" />
                </button>
              </div>
            );
          })}
        </>
      )}

      <h3 className="text-sm font-extrabold text-[#FFE598]">{strings.myFriendsHeader}</h3>

      {friendshipsState.status === 'loading' ? (
        <CenteredCloudLoader label={strings.loadingLabel} />
      ) : friendshipsState.status === 'error' ? (
        <CloudErrorBanner message={friendshipsState.message} />
      ) : (
        acceptedFriends.map((fr) => {
          const isRequester = fr.requesterUid === currentUser.uid;
          const peerName = isRequester ? fr.recipientName : fr.requesterName;
          const peerAvatar = avatarById(
            isRequester ? fr.recipientAvatarId : fr.requesterAvatarId
          );

          return (
            <div
              key={fr.id}
              className="rounded-2xl bg-[#10204A]/95 border border-[#58E691]/70 p-2.5 flex items-center gap-2.5"
            >
              <img
                src={peerAvatar.imageUrl}
                alt={peerName}
                className="w-10 h-10 rounded-full object-cover shrink-0"
              />
              <span className="flex-1 text-sm font-extrabold text-[#FFF8EB] truncate">
                {peerName}
              </span>
              <RoyalButton
                text={strings.openChatButton}
                onClick={() => selectFriendChat(fr.id)}
                style="PRIMARY_EMERALD"
                icon={<MessageCircle className="w-4 h-4" />}
                compact
              />
              <button
                type="button"
                aria-label={strings.declineButton}
                onClick={() => void removeFriendshipAction(fr.id)}
                className="w-9 h-9 rounded-full bg-[#971F24]/90 text-[#FF7A7E] flex items-center justify-center cursor-pointer hover:brightness-110"
              >
                <Trash2 className="w-4 h-4" />
              </button>
            </div>
          );
        })
      )}

      <h3 className="text-sm font-extrabold text-[#FFE598] mt-1">
        {strings.discoverPlayersHeader}
      </h3>

      {leaderboardState.status === 'success' &&
        leaderboardState.data
          .filter((p) => !relatedUids.has(p.userId))
          .map((player) => {
            const avatar = avatarById(player.equippedAvatarId);
            return (
              <div
                key={player.userId}
                className="rounded-2xl bg-[#10204A]/90 border border-[#F2C14E]/45 p-2.5 flex items-center gap-2.5"
              >
                <img
                  src={avatar.imageUrl}
                  alt={player.displayName}
                  className="w-10 h-10 rounded-full object-cover shrink-0"
                />
                <div className="flex-1 min-w-0">
                  <div className="text-sm font-bold text-[#FFF8EB] truncate">
                    {player.displayName}
                  </div>
                  <div className="text-[11px] font-bold text-[#FFE598]">
                    {strings.levelPrefix(player.highestUnlockedLevel)} • ★{player.totalStars}
                  </div>
                </div>
                <RoyalButton
                  text={strings.addFriendButton}
                  onClick={() => void sendFriendRequestAction(myCard, player)}
                  style="SECONDARY_SAPPHIRE"
                  icon={<UserPlus className="w-4 h-4" />}
                  compact
                />
              </div>
            );
          })}
    </div>
  );
};

const ChatConversationPane: React.FC<{
  title: string;
  subtitle: string;
  currentUid: string;
  messagesState: CloudUiState<ChatMessage[]>;
  onSend: (text: string) => Promise<boolean>;
  onCloseChat: () => void;
}> = ({ title, subtitle, currentUid, messagesState, onSend, onCloseChat }) => {
  const { strings } = useGame();
  const [draft, setDraft] = useState('');

  const handleSend = async (e?: React.FormEvent) => {
    e?.preventDefault();
    if (!draft.trim()) return;
    const ok = await onSend(draft);
    if (ok) setDraft('');
  };

  return (
    <div className="flex-1 flex flex-col gap-2 min-h-[420px]">
      <div className="rounded-2xl bg-[#18316D] border-[1.5px] border-[#F2C14E] px-3 py-2 flex items-center gap-2.5">
        <Users className="w-5 h-5 text-[#FFE598] shrink-0" />
        <div className="flex-1 min-w-0">
          <div className="text-sm font-extrabold text-[#FFF8EB] truncate">{title}</div>
          <div className="text-[11px] text-[#FFE598]">{subtitle}</div>
        </div>
        <RoyalButton
          text={strings.backButton}
          onClick={onCloseChat}
          style="CRIMSON_DESTRUCTIVE"
          compact
        />
      </div>

      <div className="flex-1 rounded-2xl bg-[#0A1432]/85 border border-[#F2C14E]/45 p-3 overflow-y-auto max-h-[55vh] flex flex-col gap-2">
        {messagesState.status === 'loading' ? (
          <CenteredCloudLoader label={strings.loadingLabel} />
        ) : messagesState.status === 'error' ? (
          <CloudErrorBanner message={messagesState.message} />
        ) : messagesState.data.length === 0 ? (
          <div className="flex-1 flex items-center justify-center text-xs text-[#C2D1F0] py-8">
            {strings.noMessagesYet}
          </div>
        ) : (
          messagesState.data.map((msg) => {
            const isMine = msg.senderUid === currentUid;
            const avatar = avatarById(msg.senderAvatarId);
            return (
              <div
                key={msg.id}
                className={`flex ${isMine ? 'justify-end' : 'justify-start'}`}
              >
                <div
                  className={`max-w-[82%] rounded-2xl p-2.5 border flex items-start gap-2 ${
                    isMine
                      ? 'bg-[#1B8A49] border-[#58E691]'
                      : 'bg-[#18316D] border-[#F2C14E]/45'
                  }`}
                >
                  <img
                    src={avatar.imageUrl}
                    alt={msg.senderName}
                    className="w-7 h-7 rounded-full object-cover shrink-0"
                  />
                  <div className="min-w-0">
                    <div className="text-[11px] font-extrabold text-[#FFE598]">
                      {msg.senderName}
                    </div>
                    <div className="text-xs sm:text-sm text-[#FFF8EB] break-words">
                      {msg.text}
                    </div>
                  </div>
                </div>
              </div>
            );
          })
        )}
      </div>

      <form onSubmit={(e) => void handleSend(e)} className="flex items-center gap-2">
        <input
          type="text"
          value={draft}
          maxLength={400}
          onChange={(e) => setDraft(e.target.value)}
          placeholder={strings.chatHint}
          className="flex-1 rounded-xl bg-[#0A1432]/90 border border-[#F2C14E]/60 px-3 py-2.5 text-sm text-[#FFF8EB] placeholder:text-[#7D93C4] focus:outline-none focus:border-[#FFE598]"
        />
        <RoyalButton
          type="submit"
          text={strings.sendButton}
          onClick={() => void handleSend()}
          style="GOLD_REWARD"
          icon={<Send className="w-4 h-4" />}
          enabled={draft.trim().length > 0}
          compact
        />
      </form>
    </div>
  );
};
