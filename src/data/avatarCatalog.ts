import { getTotalStars, PlayerProfile } from '../types/game';
import { KingdomAvatar } from '../types/online';

export const AVATAR_CATALOG: KingdomAvatar[] = [
  { id: 'avatar_prince', imageUrl: '/assets/images/relics_app_icon.jpg', unlockKind: 'DEFAULT', unlockTarget: 0 },
  { id: 'avatar_king', imageUrl: '/assets/images/img_king_royal.jpg', unlockKind: 'REACH_LEVEL', unlockTarget: 4 },
  { id: 'avatar_knight', imageUrl: '/assets/images/img_avatar_knight.jpg', unlockKind: 'REACH_LEVEL', unlockTarget: 6 },
  { id: 'avatar_queen', imageUrl: '/assets/images/img_avatar_queen.jpg', unlockKind: 'CLEAR_NIGHTMARES', unlockTarget: 1 },
  { id: 'avatar_sorceress', imageUrl: '/assets/images/img_avatar_sorceress.jpg', unlockKind: 'REACH_LEVEL', unlockTarget: 12 },
  { id: 'avatar_guardian', imageUrl: '/assets/sprites/gem_sapphire.png', unlockKind: 'TOTAL_STARS', unlockTarget: 25 },
  { id: 'avatar_dragon', imageUrl: '/assets/images/img_avatar_dragon.jpg', unlockKind: 'CLEAR_NIGHTMARES', unlockTarget: 4 },
  { id: 'avatar_emperor', imageUrl: '/assets/sprites/sp_crown.png', unlockKind: 'REACH_LEVEL', unlockTarget: 30 }
];

export function avatarById(id: string): KingdomAvatar {
  return AVATAR_CATALOG.find((a) => a.id === id) ?? AVATAR_CATALOG[0];
}

export function isAvatarUnlockedByProgression(profile: PlayerProfile, avatar: KingdomAvatar): boolean {
  switch (avatar.unlockKind) {
    case 'DEFAULT':
      return true;
    case 'REACH_LEVEL':
      return profile.highestUnlockedLevel >= avatar.unlockTarget;
    case 'CLEAR_NIGHTMARES':
      return profile.clearedNightmares.length >= avatar.unlockTarget;
    case 'TOTAL_STARS':
      return getTotalStars(profile) >= avatar.unlockTarget;
  }
}

export function computeUnlockedAvatars(profile: PlayerProfile): string[] {
  const unlocked = new Set(profile.unlockedAvatars);
  unlocked.add('avatar_prince');
  AVATAR_CATALOG.forEach((avatar) => {
    if (isAvatarUnlockedByProgression(profile, avatar)) {
      unlocked.add(avatar.id);
    }
  });
  return Array.from(unlocked);
}
