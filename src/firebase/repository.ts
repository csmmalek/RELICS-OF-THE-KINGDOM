import {
  collection,
  deleteDoc,
  doc,
  getDoc,
  limit,
  onSnapshot,
  query,
  serverTimestamp,
  setDoc,
  Unsubscribe,
  updateDoc,
  where
} from 'firebase/firestore';
import { computeUnlockedAvatars } from '../data/avatarCatalog';
import { LEVEL_CATALOG } from '../data/levelCatalog';
import {
  ALL_POWERUP_TYPES,
  getBestTotalScore,
  getTotalStars,
  PlayerProfile
} from '../types/game';
import {
  AccountStatus,
  ChatMessage,
  Clan,
  CloudUserProfile,
  DEFAULT_GAME_CONFIG,
  Friendship,
  GameConfig,
  LiveEvent,
  PublicPlayerCard,
  safeParseEventCategory,
  safeParseEventGoalKind
} from '../types/online';
import { handleFirestoreError, OperationType } from './errorHandler';
import { auth, db } from './firebaseClient';

function requireUserId(): string {
  const uid = auth.currentUser?.uid;
  if (!uid) {
    throw new Error('User must be signed in with Google before accessing Firestore.');
  }
  return uid;
}

function randomShortId(len: number): string {
  if (typeof crypto !== 'undefined' && typeof crypto.randomUUID === 'function') {
    return crypto.randomUUID().replace(/-/g, '').slice(0, len);
  }
  return Math.random().toString(36).slice(2, 2 + len).padEnd(len, '0');
}

function clampInt(value: number, min: number, max: number): number {
  const rounded = Math.trunc(Number.isFinite(value) ? value : min);
  return Math.max(min, Math.min(max, rounded));
}

function timestampToMs(ts: unknown): number {
  if (!ts || typeof ts !== 'object') return 0;
  const obj = ts as { toMillis?: () => number; seconds?: number };
  if (typeof obj.toMillis === 'function') return obj.toMillis();
  if (typeof obj.seconds === 'number') return obj.seconds * 1000;
  return 0;
}

export function pairKey(uidA: string, uidB: string): string {
  return uidA <= uidB ? `${uidA}_${uidB}` : `${uidB}_${uidA}`;
}

export function subscribeMyUserProfile(
  uid: string,
  onData: (profile: CloudUserProfile | null) => void,
  onStreamError?: (msg: string) => void
): Unsubscribe {
  const path = `users/${uid}`;
  return onSnapshot(
    doc(db, 'users', uid),
    (snap) => {
      if (!snap.exists()) {
        onData(null);
      } else {
        onData({ ...(snap.data() as Omit<CloudUserProfile, 'id'>), id: snap.id });
      }
    },
    (error) => {
      if (auth.currentUser?.uid === uid) {
        onStreamError?.(error.message);
        handleFirestoreError(error, OperationType.GET, path);
      }
    }
  );
}

export function subscribeGameConfig(
  uid: string,
  onData: (config: GameConfig) => void
): Unsubscribe {
  const path = 'config/gameSettings';
  return onSnapshot(
    doc(db, 'config', 'gameSettings'),
    (snap) => {
      if (!snap.exists()) {
        onData(DEFAULT_GAME_CONFIG);
      } else {
        onData({
          ...DEFAULT_GAME_CONFIG,
          ...(snap.data() as Partial<GameConfig>),
          id: snap.id
        });
      }
    },
    (error) => {
      if (auth.currentUser?.uid === uid) {
        handleFirestoreError(error, OperationType.GET, path);
      }
    }
  );
}

export function subscribePublicLeaderboard(
  uid: string,
  onData: (players: PublicPlayerCard[]) => void,
  onStreamError?: (msg: string) => void
): Unsubscribe {
  const path = 'players';
  const q = query(
    collection(db, 'players'),
    where('publicVisible', '==', true),
    limit(100)
  );
  return onSnapshot(
    q,
    (snap) => {
      const list = snap.docs.map((d) => ({
        ...(d.data() as Omit<PublicPlayerCard, 'id'>),
        id: d.id
      }));
      list.sort(
        (a, b) =>
          (b.totalStars ?? 0) - (a.totalStars ?? 0) ||
          (b.bestScore ?? 0) - (a.bestScore ?? 0) ||
          (b.highestUnlockedLevel ?? 0) - (a.highestUnlockedLevel ?? 0)
      );
      onData(list);
    },
    (error) => {
      if (auth.currentUser?.uid === uid) {
        onStreamError?.(error.message);
        handleFirestoreError(error, OperationType.LIST, path);
      }
    }
  );
}

export function subscribeActiveEvents(
  uid: string,
  onData: (events: LiveEvent[]) => void,
  onStreamError?: (msg: string) => void
): Unsubscribe {
  const path = 'events';
  const q = query(collection(db, 'events'), where('activeFlag', '==', true));
  return onSnapshot(
    q,
    (snap) => {
      const list = snap.docs.map((d) => ({
        ...(d.data() as Omit<LiveEvent, 'id'>),
        id: d.id
      }));
      list.sort((a, b) => (a.category || '').localeCompare(b.category || ''));
      onData(list);
    },
    (error) => {
      if (auth.currentUser?.uid === uid) {
        onStreamError?.(error.message);
        handleFirestoreError(error, OperationType.LIST, path);
      }
    }
  );
}

export function subscribeAllEventsAdmin(
  uid: string,
  onData: (events: LiveEvent[]) => void,
  onStreamError?: (msg: string) => void
): Unsubscribe {
  const path = 'events';
  return onSnapshot(
    collection(db, 'events'),
    (snap) => {
      const list = snap.docs.map((d) => ({
        ...(d.data() as Omit<LiveEvent, 'id'>),
        id: d.id
      }));
      list.sort((a, b) => timestampToMs(b.updatedAt) - timestampToMs(a.updatedAt));
      onData(list);
    },
    (error) => {
      if (auth.currentUser?.uid === uid) {
        onStreamError?.(error.message);
        handleFirestoreError(error, OperationType.LIST, path);
      }
    }
  );
}

export function subscribeAllUsersAdmin(
  uid: string,
  onData: (users: CloudUserProfile[]) => void,
  onStreamError?: (msg: string) => void
): Unsubscribe {
  const path = 'users';
  const q = query(collection(db, 'users'), limit(100));
  return onSnapshot(
    q,
    (snap) => {
      const list = snap.docs.map((d) => ({
        ...(d.data() as Omit<CloudUserProfile, 'id'>),
        id: d.id
      }));
      list.sort((a, b) => (b.totalStars ?? 0) - (a.totalStars ?? 0));
      onData(list);
    },
    (error) => {
      if (auth.currentUser?.uid === uid) {
        onStreamError?.(error.message);
        handleFirestoreError(error, OperationType.LIST, path);
      }
    }
  );
}

export function subscribeMyFriendships(
  uid: string,
  onData: (friendships: Friendship[]) => void,
  onStreamError?: (msg: string) => void
): Unsubscribe {
  const path = 'friendships';
  const q = query(
    collection(db, 'friendships'),
    where('memberUids', 'array-contains', uid)
  );
  return onSnapshot(
    q,
    (snap) => {
      const list = snap.docs.map((d) => ({
        ...(d.data() as Omit<Friendship, 'id'>),
        id: d.id
      }));
      onData(list);
    },
    (error) => {
      if (auth.currentUser?.uid === uid) {
        onStreamError?.(error.message);
        handleFirestoreError(error, OperationType.LIST, path);
      }
    }
  );
}

export function subscribeFriendMessages(
  chatId: string,
  uid: string,
  onData: (messages: ChatMessage[]) => void,
  onStreamError?: (msg: string) => void
): Unsubscribe {
  const path = `friendChats/${chatId}/messages`;
  const q = query(
    collection(db, 'friendChats', chatId, 'messages'),
    where('memberUids', 'array-contains', uid)
  );
  return onSnapshot(
    q,
    (snap) => {
      const list = snap.docs.map((d) => ({
        ...(d.data() as Omit<ChatMessage, 'id'>),
        id: d.id
      }));
      list.sort((a, b) => timestampToMs(a.createdAt) - timestampToMs(b.createdAt));
      onData(list);
    },
    (error) => {
      if (auth.currentUser?.uid === uid) {
        onStreamError?.(error.message);
        handleFirestoreError(error, OperationType.LIST, path);
      }
    }
  );
}

export function subscribeOpenClans(
  uid: string,
  onData: (clans: Clan[]) => void,
  onStreamError?: (msg: string) => void
): Unsubscribe {
  const path = 'clans';
  const q = query(
    collection(db, 'clans'),
    where('openToJoin', '==', true),
    limit(50)
  );
  return onSnapshot(
    q,
    (snap) => {
      const list = snap.docs.map((d) => ({
        ...(d.data() as Omit<Clan, 'id'>),
        id: d.id
      }));
      list.sort((a, b) => (b.totalStars ?? 0) - (a.totalStars ?? 0));
      onData(list);
    },
    (error) => {
      if (auth.currentUser?.uid === uid) {
        onStreamError?.(error.message);
        handleFirestoreError(error, OperationType.LIST, path);
      }
    }
  );
}

export function subscribeMyClans(
  uid: string,
  onData: (clans: Clan[]) => void,
  onStreamError?: (msg: string) => void
): Unsubscribe {
  const path = 'clans';
  const q = query(collection(db, 'clans'), where('memberUids', 'array-contains', uid));
  return onSnapshot(
    q,
    (snap) => {
      const list = snap.docs.map((d) => ({
        ...(d.data() as Omit<Clan, 'id'>),
        id: d.id
      }));
      onData(list);
    },
    (error) => {
      if (auth.currentUser?.uid === uid) {
        onStreamError?.(error.message);
        handleFirestoreError(error, OperationType.LIST, path);
      }
    }
  );
}

export function subscribeClanMessages(
  clanId: string,
  uid: string,
  onData: (messages: ChatMessage[]) => void,
  onStreamError?: (msg: string) => void
): Unsubscribe {
  const path = `clans/${clanId}/messages`;
  const q = query(
    collection(db, 'clans', clanId, 'messages'),
    where('memberUids', 'array-contains', uid)
  );
  return onSnapshot(
    q,
    (snap) => {
      const list = snap.docs.map((d) => ({
        ...(d.data() as Omit<ChatMessage, 'id'>),
        id: d.id
      }));
      list.sort((a, b) => timestampToMs(a.createdAt) - timestampToMs(b.createdAt));
      onData(list);
    },
    (error) => {
      if (auth.currentUser?.uid === uid) {
        onStreamError?.(error.message);
        handleFirestoreError(error, OperationType.LIST, path);
      }
    }
  );
}

export async function syncProfileToCloud(
  profile: PlayerProfile,
  fallbackDisplayName: string,
  clanId?: string | null,
  clanName?: string | null
): Promise<CloudUserProfile | null> {
  let path = 'users';
  try {
    const uid = requireUserId();
    const userRef = doc(db, 'users', uid);
    const playerRef = doc(db, 'players', uid);
    path = userRef.path;

    const safeName =
      (profile.displayName.trim() || fallbackDisplayName.trim() || 'Royal Hero').slice(0, 40);
    const safeAvatar = (profile.equippedAvatarId.trim() || 'avatar_prince').slice(0, 50);
    const safeLevel = clampInt(profile.highestUnlockedLevel, 1, LEVEL_CATALOG.length);
    const totalStars = clampInt(getTotalStars(profile), 0, LEVEL_CATALOG.length * 3);
    const bestScore = clampInt(getBestTotalScore(profile), 0, 100_000_000);
    const unlockedAvatars = computeUnlockedAvatars(profile).slice(0, 20);

    const safePowerUps: Record<string, number> = {};
    ALL_POWERUP_TYPES.forEach((pu) => {
      safePowerUps[pu] = clampInt(profile.powerUps[pu] ?? 0, 0, 99999);
    });

    const safeStarsMap: Record<string, number> = {};
    Object.entries(profile.levelStars).forEach(([k, v]) => {
      safeStarsMap[String(k)] = clampInt(v, 0, 3);
    });

    const safeScoresMap: Record<string, number> = {};
    Object.entries(profile.levelBestScores).forEach(([k, v]) => {
      safeScoresMap[String(k)] = clampInt(v, 0, 100_000_000);
    });

    const safeRelicsMap: Record<string, number> = {};
    Object.entries(profile.relicLevels).forEach(([k, v]) => {
      safeRelicsMap[k] = clampInt(v, 1, 3);
    });

    const existingUserSnap = await getDoc(userRef);
    const existingPlayerSnap = await getDoc(playerRef);

    const existingClanId = existingUserSnap.exists()
      ? (existingUserSnap.data().clanId as string | undefined)
      : undefined;
    const existingClanName = existingUserSnap.exists()
      ? (existingUserSnap.data().clanName as string | undefined)
      : undefined;

    const effectiveClanId =
      (clanId && clanId.trim() ? clanId.trim().slice(0, 128) : undefined) ??
      (existingClanId && existingClanId.trim() ? existingClanId : undefined);
    const effectiveClanName =
      (clanName && clanName.trim() ? clanName.trim().slice(0, 40) : undefined) ??
      (existingClanName && existingClanName.trim() ? existingClanName : undefined);

    if (!existingUserSnap.exists()) {
      const createUserMap: Record<string, unknown> = {
        userId: uid,
        displayName: safeName,
        equippedAvatarId: safeAvatar,
        highestUnlockedLevel: safeLevel,
        coins: clampInt(profile.coins, 0, 10_000_000),
        totalStars,
        bestScore,
        nightmaresCleared: clampInt(profile.clearedNightmares.length, 0, 50),
        totalPiecesMatched: clampInt(profile.totalPiecesMatched, 0, 1_000_000_000),
        totalSpecialsForged: clampInt(profile.totalSpecialsForged, 0, 1_000_000_000),
        totalObstaclesBroken: clampInt(profile.totalObstaclesBroken, 0, 1_000_000_000),
        totalLevelsWon: clampInt(profile.totalLevelsWon, 0, 1_000_000),
        dailyStreakDay: clampInt(profile.dailyStreakDay, 1, 7),
        lastDailyClaimEpochDay: Math.trunc(profile.lastDailyClaimEpochDay || 0),
        accountStatus: 'ACTIVE',
        powerUps: safePowerUps,
        levelStars: safeStarsMap,
        levelBestScores: safeScoresMap,
        relicLevels: safeRelicsMap,
        equippedRelicIds: profile.equippedRelicIds.slice(0, 5),
        unlockedAvatars,
        claimedQuestIds: profile.claimedQuestIds.slice(0, 50),
        claimedAchievementIds: profile.claimedAchievementIds.slice(0, 80),
        claimedEventIds: profile.claimedEventIds.slice(0, 100),
        skippedLevels: profile.skippedLevels.map((n) => Math.trunc(n)).slice(0, 500),
        clearedNightmares: profile.clearedNightmares.slice(0, 100),
        claimedMilestoneLevels: profile.claimedMilestoneLevels.map((n) => Math.trunc(n)).slice(0, 100),
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp()
      };
      if (effectiveClanId) createUserMap.clanId = effectiveClanId;
      if (effectiveClanName) createUserMap.clanName = effectiveClanName;
      await setDoc(userRef, createUserMap);
    } else {
      const status = (existingUserSnap.data().accountStatus as string) || 'ACTIVE';
      if (status !== 'SUSPENDED') {
        const updateUserMap: Record<string, unknown> = {
          displayName: safeName,
          equippedAvatarId: safeAvatar,
          highestUnlockedLevel: safeLevel,
          coins: clampInt(profile.coins, 0, 10_000_000),
          totalStars,
          bestScore,
          nightmaresCleared: clampInt(profile.clearedNightmares.length, 0, 50),
          totalPiecesMatched: clampInt(profile.totalPiecesMatched, 0, 1_000_000_000),
          totalSpecialsForged: clampInt(profile.totalSpecialsForged, 0, 1_000_000_000),
          totalObstaclesBroken: clampInt(profile.totalObstaclesBroken, 0, 1_000_000_000),
          totalLevelsWon: clampInt(profile.totalLevelsWon, 0, 1_000_000),
          dailyStreakDay: clampInt(profile.dailyStreakDay, 1, 7),
          lastDailyClaimEpochDay: Math.trunc(profile.lastDailyClaimEpochDay || 0),
          powerUps: safePowerUps,
          levelStars: safeStarsMap,
          levelBestScores: safeScoresMap,
          relicLevels: safeRelicsMap,
          equippedRelicIds: profile.equippedRelicIds.slice(0, 5),
          unlockedAvatars,
          claimedQuestIds: profile.claimedQuestIds.slice(0, 50),
          claimedAchievementIds: profile.claimedAchievementIds.slice(0, 80),
          claimedEventIds: profile.claimedEventIds.slice(0, 100),
          skippedLevels: profile.skippedLevels.map((n) => Math.trunc(n)).slice(0, 500),
          clearedNightmares: profile.clearedNightmares.slice(0, 100),
          claimedMilestoneLevels: profile.claimedMilestoneLevels.map((n) => Math.trunc(n)).slice(0, 100),
          updatedAt: serverTimestamp()
        };
        if (effectiveClanId) updateUserMap.clanId = effectiveClanId;
        if (effectiveClanName) updateUserMap.clanName = effectiveClanName;
        await updateDoc(userRef, updateUserMap);
      }
    }

    path = playerRef.path;
    if (!existingPlayerSnap.exists()) {
      const createPlayerMap: Record<string, unknown> = {
        userId: uid,
        displayName: safeName,
        equippedAvatarId: safeAvatar,
        totalStars,
        bestScore,
        highestUnlockedLevel: safeLevel,
        nightmaresCleared: clampInt(profile.clearedNightmares.length, 0, 50),
        accountStatus: 'ACTIVE',
        publicVisible: true,
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp()
      };
      if (effectiveClanId) createPlayerMap.clanId = effectiveClanId;
      if (effectiveClanName) createPlayerMap.clanName = effectiveClanName;
      await setDoc(playerRef, createPlayerMap);
    } else {
      const pStatus = (existingPlayerSnap.data().accountStatus as string) || 'ACTIVE';
      if (pStatus !== 'SUSPENDED') {
        const updatePlayerMap: Record<string, unknown> = {
          displayName: safeName,
          equippedAvatarId: safeAvatar,
          totalStars,
          bestScore,
          highestUnlockedLevel: safeLevel,
          nightmaresCleared: clampInt(profile.clearedNightmares.length, 0, 50),
          updatedAt: serverTimestamp()
        };
        if (effectiveClanId) updatePlayerMap.clanId = effectiveClanId;
        if (effectiveClanName) updatePlayerMap.clanName = effectiveClanName;
        await updateDoc(playerRef, updatePlayerMap);
      }
    }

    path = userRef.path;
    const latest = await getDoc(userRef);
    if (!latest.exists()) return null;
    return { ...(latest.data() as Omit<CloudUserProfile, 'id'>), id: latest.id };
  } catch (error) {
    handleFirestoreError(error, OperationType.WRITE, path);
  }
}

export async function updateIdentity(displayName: string, avatarId: string): Promise<void> {
  let path = 'users';
  try {
    const uid = requireUserId();
    const safeName = displayName.trim().slice(0, 40);
    if (!safeName) throw new Error('Display name cannot be empty');
    const safeAvatar = avatarId.trim().slice(0, 50);
    if (!safeAvatar) throw new Error('Avatar ID cannot be empty');

    const userRef = doc(db, 'users', uid);
    path = userRef.path;
    if ((await getDoc(userRef)).exists()) {
      await updateDoc(userRef, {
        displayName: safeName,
        equippedAvatarId: safeAvatar,
        updatedAt: serverTimestamp()
      });
    }

    const playerRef = doc(db, 'players', uid);
    path = playerRef.path;
    if ((await getDoc(playerRef)).exists()) {
      await updateDoc(playerRef, {
        displayName: safeName,
        equippedAvatarId: safeAvatar,
        updatedAt: serverTimestamp()
      });
    }
  } catch (error) {
    handleFirestoreError(error, OperationType.UPDATE, path);
  }
}

export async function sendFriendRequest(
  myCard: PublicPlayerCard,
  targetCard: PublicPlayerCard
): Promise<void> {
  let path = 'friendships';
  try {
    const uid = requireUserId();
    if (uid === targetCard.userId) throw new Error('Cannot add yourself as friend');
    const pairId = pairKey(uid, targetCard.userId);
    const docRef = doc(db, 'friendships', pairId);
    path = docRef.path;
    const existing = await getDoc(docRef);
    if (existing.exists()) return;

    await setDoc(docRef, {
      requesterUid: uid,
      recipientUid: targetCard.userId,
      memberUids: [uid, targetCard.userId],
      requesterName: (myCard.displayName.trim() || 'Hero').slice(0, 40),
      recipientName: (targetCard.displayName.trim() || 'Friend').slice(0, 40),
      requesterAvatarId: (myCard.equippedAvatarId.trim() || 'avatar_prince').slice(0, 50),
      recipientAvatarId: (targetCard.equippedAvatarId.trim() || 'avatar_prince').slice(0, 50),
      status: 'PENDING',
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp()
    });
  } catch (error) {
    handleFirestoreError(error, OperationType.CREATE, path);
  }
}

export async function acceptFriendRequest(friendshipId: string): Promise<void> {
  const path = `friendships/${friendshipId}`;
  try {
    requireUserId();
    if (!friendshipId.trim()) throw new Error('Invalid friendship ID');
    await updateDoc(doc(db, 'friendships', friendshipId), {
      status: 'ACCEPTED',
      updatedAt: serverTimestamp()
    });
  } catch (error) {
    handleFirestoreError(error, OperationType.UPDATE, path);
  }
}

export async function removeFriendship(friendshipId: string): Promise<void> {
  const path = `friendships/${friendshipId}`;
  try {
    requireUserId();
    await deleteDoc(doc(db, 'friendships', friendshipId));
  } catch (error) {
    handleFirestoreError(error, OperationType.DELETE, path);
  }
}

export async function sendFriendMessage(
  chatId: string,
  myCard: PublicPlayerCard,
  memberUids: string[],
  text: string
): Promise<void> {
  let path = `friendChats/${chatId}/messages`;
  try {
    const uid = requireUserId();
    const trimmed = text.trim().slice(0, 400);
    if (!trimmed) throw new Error('Message cannot be empty');
    if (memberUids.length !== 2 || !memberUids.includes(uid)) {
      throw new Error('Invalid chat members');
    }
    const msgId = `msg_${randomShortId(16)}`;
    const docRef = doc(db, 'friendChats', chatId, 'messages', msgId);
    path = docRef.path;
    await setDoc(docRef, {
      senderUid: uid,
      senderName: (myCard.displayName.trim() || 'Hero').slice(0, 40),
      senderAvatarId: (myCard.equippedAvatarId.trim() || 'avatar_prince').slice(0, 50),
      text: trimmed,
      memberUids,
      createdAt: serverTimestamp()
    });
  } catch (error) {
    handleFirestoreError(error, OperationType.CREATE, path);
  }
}

export async function createClan(
  myCard: PublicPlayerCard,
  name: string,
  description: string,
  emblemId: string,
  openToJoin = true
): Promise<string> {
  let path = 'clans';
  try {
    const uid = requireUserId();
    const cleanName = name.trim().slice(0, 32);
    if (cleanName.length < 2) throw new Error('Group name must be at least 2 characters');
    const cleanDesc = description.trim().slice(0, 160);
    const clanId = `clan_${randomShortId(14)}`;
    const docRef = doc(db, 'clans', clanId);
    path = docRef.path;

    await setDoc(docRef, {
      name: cleanName,
      description: cleanDesc,
      emblemId: (emblemId.trim() || 'avatar_knight').slice(0, 50),
      ownerUid: uid,
      memberUids: [uid],
      memberCount: 1,
      totalStars: clampInt(myCard.totalStars, 0, 100_000),
      openToJoin,
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp()
    });

    path = `users/${uid}`;
    await updateDoc(doc(db, 'users', uid), {
      clanId,
      clanName: cleanName,
      updatedAt: serverTimestamp()
    });
    path = `players/${uid}`;
    await updateDoc(doc(db, 'players', uid), {
      clanId,
      clanName: cleanName,
      updatedAt: serverTimestamp()
    });

    return clanId;
  } catch (error) {
    handleFirestoreError(error, OperationType.CREATE, path);
  }
}

export async function joinClan(clan: Clan, myCard: PublicPlayerCard): Promise<void> {
  let path = `clans/${clan.id}`;
  try {
    const uid = requireUserId();
    if (!clan.id.trim()) throw new Error('Invalid clan ID');
    if (clan.memberUids.includes(uid)) return;
    if (clan.memberUids.length >= 30) throw new Error('Group is full');
    const nextMembers = Array.from(new Set([...clan.memberUids, uid]));
    const nextStars = clampInt((clan.totalStars ?? 0) + (myCard.totalStars ?? 0), 0, 100_000);

    await updateDoc(doc(db, 'clans', clan.id), {
      memberUids: nextMembers,
      memberCount: nextMembers.length,
      totalStars: nextStars,
      updatedAt: serverTimestamp()
    });

    path = `users/${uid}`;
    await updateDoc(doc(db, 'users', uid), {
      clanId: clan.id,
      clanName: clan.name.slice(0, 40),
      updatedAt: serverTimestamp()
    });
    path = `players/${uid}`;
    await updateDoc(doc(db, 'players', uid), {
      clanId: clan.id,
      clanName: clan.name.slice(0, 40),
      updatedAt: serverTimestamp()
    });
  } catch (error) {
    handleFirestoreError(error, OperationType.UPDATE, path);
  }
}

export async function leaveClan(clan: Clan, myCard: PublicPlayerCard): Promise<void> {
  let path = `clans/${clan.id}`;
  try {
    const uid = requireUserId();
    if (!clan.id.trim()) throw new Error('Invalid clan ID');
    const clanRef = doc(db, 'clans', clan.id);

    if (clan.ownerUid === uid) {
      await deleteDoc(clanRef);
    } else {
      const nextMembers = clan.memberUids.filter((id) => id !== uid);
      const nextStars = Math.max(0, (clan.totalStars ?? 0) - (myCard.totalStars ?? 0));
      await updateDoc(clanRef, {
        memberUids: nextMembers,
        memberCount: nextMembers.length,
        totalStars: nextStars,
        updatedAt: serverTimestamp()
      });
    }

    path = `users/${uid}`;
    await updateDoc(doc(db, 'users', uid), {
      clanId: '',
      clanName: '',
      updatedAt: serverTimestamp()
    });
    path = `players/${uid}`;
    await updateDoc(doc(db, 'players', uid), {
      clanId: '',
      clanName: '',
      updatedAt: serverTimestamp()
    });
  } catch (error) {
    handleFirestoreError(error, OperationType.UPDATE, path);
  }
}

export async function sendClanMessage(
  clanId: string,
  myCard: PublicPlayerCard,
  memberUids: string[],
  text: string
): Promise<void> {
  let path = `clans/${clanId}/messages`;
  try {
    const uid = requireUserId();
    const trimmed = text.trim().slice(0, 400);
    if (!trimmed) throw new Error('Message cannot be empty');
    const safeMembers = Array.from(
      new Set(memberUids.includes(uid) ? memberUids : [...memberUids, uid])
    ).slice(0, 30);
    const msgId = `msg_${randomShortId(16)}`;
    const docRef = doc(db, 'clans', clanId, 'messages', msgId);
    path = docRef.path;
    await setDoc(docRef, {
      senderUid: uid,
      senderName: (myCard.displayName.trim() || 'Hero').slice(0, 40),
      senderAvatarId: (myCard.equippedAvatarId.trim() || 'avatar_prince').slice(0, 50),
      text: trimmed,
      memberUids: safeMembers,
      createdAt: serverTimestamp()
    });
  } catch (error) {
    handleFirestoreError(error, OperationType.CREATE, path);
  }
}

// --- Developer Control Panel Admin Operations ---

export async function adminSaveConfig(config: GameConfig): Promise<void> {
  const path = 'config/gameSettings';
  try {
    requireUserId();
    const docRef = doc(db, 'config', 'gameSettings');
    const payload: Record<string, unknown> = {
      guestMaxLevel: clampInt(config.guestMaxLevel, 1, Math.max(200, LEVEL_CATALOG.length)),
      globalCoinMultiplier: clampInt(config.globalCoinMultiplier, 1, 5),
      announcementAr: config.announcementAr.slice(0, 180),
      announcementEn: config.announcementEn.slice(0, 180),
      seasonTitleAr: (config.seasonTitleAr.trim() || 'الموسم الأول').slice(0, 80),
      seasonTitleEn: (config.seasonTitleEn.trim() || 'Season 1').slice(0, 80),
      maintenanceMode: Boolean(config.maintenanceMode),
      updatedAt: serverTimestamp()
    };
    if (typeof config.otaFeedUrl === 'string') {
      payload.otaFeedUrl = config.otaFeedUrl.trim().slice(0, 300);
    }
    const existing = await getDoc(docRef);
    if (existing.exists()) {
      await updateDoc(docRef, payload);
    } else {
      await setDoc(docRef, payload);
    }
  } catch (error) {
    handleFirestoreError(error, OperationType.WRITE, path);
  }
}

export async function adminUpsertEvent(event: LiveEvent): Promise<void> {
  let path = 'events';
  try {
    requireUserId();
    const titleAr = event.titleAr.trim().slice(0, 80);
    const titleEn = event.titleEn.trim().slice(0, 80);
    if (titleAr.length < 2 || titleEn.length < 2) {
      throw new Error('Event title must be at least 2 characters');
    }
    const eventId = event.id.trim() || `evt_${randomShortId(12)}`;
    const docRef = doc(db, 'events', eventId);
    path = docRef.path;
    const existing = await getDoc(docRef);

    const common = {
      titleAr,
      titleEn,
      descriptionAr: event.descriptionAr.slice(0, 200),
      descriptionEn: event.descriptionEn.slice(0, 200),
      category: safeParseEventCategory(event.category),
      goalKind: safeParseEventGoalKind(event.goalKind),
      targetCount: clampInt(event.targetCount, 1, 100_000),
      rewardCoins: clampInt(event.rewardCoins, 0, 100_000),
      rewardPowerUp: event.rewardPowerUp.trim() || 'NONE',
      activeFlag: Boolean(event.activeFlag),
      scheduleLabel: (event.scheduleLabel.trim() || '24h').slice(0, 60),
      updatedAt: serverTimestamp()
    };

    if (!existing.exists()) {
      await setDoc(docRef, {
        ...common,
        createdAt: serverTimestamp()
      });
    } else {
      await updateDoc(docRef, common);
    }
  } catch (error) {
    handleFirestoreError(error, OperationType.WRITE, path);
  }
}

export async function adminDeleteEvent(eventId: string): Promise<void> {
  const path = `events/${eventId}`;
  try {
    requireUserId();
    if (!eventId.trim()) throw new Error('Invalid event ID');
    await deleteDoc(doc(db, 'events', eventId));
  } catch (error) {
    handleFirestoreError(error, OperationType.DELETE, path);
  }
}

export async function adminSeedDefaultEvents(): Promise<void> {
  const defaults: LiveEvent[] = [
    {
      id: 'evt_daily_crown_sprint',
      titleAr: 'سباق التاج اليومي',
      titleEn: 'Daily Crown Sprint',
      descriptionAr: 'طابق ١٢٠ قطعة اليوم للحصول على مكافأة ملكية',
      descriptionEn: 'Match 120 pieces today for a royal bounty',
      category: 'DAILY',
      goalKind: 'MATCH_PIECES',
      targetCount: 120,
      rewardCoins: 180,
      rewardPowerUp: 'ROYAL_HAMMER',
      activeFlag: true,
      scheduleLabel: 'Daily • 24h'
    },
    {
      id: 'evt_weekly_star_crusade',
      titleAr: 'حملة النجوم الأسبوعية',
      titleEn: 'Weekly Star Crusade',
      descriptionAr: 'اجمع ١٨ نجمة في خريطة المملكة هذا الأسبوع',
      descriptionEn: 'Earn 18 stars across the Kingdom Map this week',
      category: 'WEEKLY',
      goalKind: 'COLLECT_STARS',
      targetCount: 18,
      rewardCoins: 420,
      rewardPowerUp: 'SIEGE_BOMB',
      activeFlag: true,
      scheduleLabel: 'Weekly • 7d'
    },
    {
      id: 'evt_seasonal_king_valor',
      titleAr: 'موسم بسالة الملك',
      titleEn: "Season of King's Valor",
      descriptionAr: 'تجاوز كابوسين من كوابيس الملك لفتح جائزة الموسم',
      descriptionEn: "Survive 2 King's Nightmares for the seasonal chest",
      category: 'SEASONAL',
      goalKind: 'CLEAR_NIGHTMARES',
      targetCount: 2,
      rewardCoins: 850,
      rewardPowerUp: 'KINGS_SEAL',
      activeFlag: true,
      scheduleLabel: 'Season 1'
    }
  ];

  for (const evt of defaults) {
    await adminUpsertEvent(evt);
  }
}

export async function adminUpdatePlayerAccount(
  targetUser: CloudUserProfile,
  newCoins: number,
  newHighestLevel: number,
  newStatus: AccountStatus,
  powerUpGift = 0
): Promise<void> {
  let path = `users/${targetUser.userId}`;
  try {
    requireUserId();
    const safeUid = targetUser.userId;
    if (!safeUid) throw new Error('Invalid target userId');
    const updatedPowerUps: Record<string, number> = {};
    ALL_POWERUP_TYPES.forEach((pu) => {
      updatedPowerUps[pu] = Math.max(0, Math.trunc((targetUser.powerUps[pu] ?? 0) + powerUpGift));
    });
    const safeCoins = clampInt(newCoins, 0, 10_000_000);
    const safeLevel = clampInt(newHighestLevel, 1, LEVEL_CATALOG.length);

    await updateDoc(doc(db, 'users', safeUid), {
      coins: safeCoins,
      highestUnlockedLevel: safeLevel,
      accountStatus: newStatus,
      powerUps: updatedPowerUps,
      updatedAt: serverTimestamp()
    });

    path = `players/${safeUid}`;
    const playerDoc = doc(db, 'players', safeUid);
    if ((await getDoc(playerDoc)).exists()) {
      await updateDoc(playerDoc, {
        highestUnlockedLevel: safeLevel,
        accountStatus: newStatus,
        updatedAt: serverTimestamp()
      });
    }
  } catch (error) {
    handleFirestoreError(error, OperationType.UPDATE, path);
  }
}
