package com.example.data

import com.example.R
import com.example.model.AvatarUnlockKind
import com.example.model.KingdomAvatar
import com.example.model.PlayerProfile

object AvatarCatalog {

    val avatars: List<KingdomAvatar> = listOf(
        KingdomAvatar("avatar_prince", R.drawable.relics_app_icon, AvatarUnlockKind.DEFAULT, 0),
        KingdomAvatar("avatar_king", R.drawable.img_king_royal, AvatarUnlockKind.REACH_LEVEL, 4),
        KingdomAvatar("avatar_knight", R.drawable.img_avatar_knight, AvatarUnlockKind.REACH_LEVEL, 6),
        KingdomAvatar("avatar_queen", R.drawable.img_avatar_queen, AvatarUnlockKind.CLEAR_NIGHTMARES, 1),
        KingdomAvatar("avatar_sorceress", R.drawable.img_avatar_sorceress, AvatarUnlockKind.REACH_LEVEL, 12),
        KingdomAvatar("avatar_guardian", R.drawable.piece_shield, AvatarUnlockKind.TOTAL_STARS, 25),
        KingdomAvatar("avatar_dragon", R.drawable.img_avatar_dragon, AvatarUnlockKind.CLEAR_NIGHTMARES, 4),
        KingdomAvatar("avatar_emperor", R.drawable.piece_crown, AvatarUnlockKind.REACH_LEVEL, 30)
    )

    fun avatarById(id: String): KingdomAvatar =
        avatars.find { it.id == id } ?: avatars.first()

    fun isUnlockedByProgression(profile: PlayerProfile, avatar: KingdomAvatar): Boolean = when (avatar.unlockKind) {
        AvatarUnlockKind.DEFAULT -> true
        AvatarUnlockKind.REACH_LEVEL -> profile.highestUnlockedLevel >= avatar.unlockTarget
        AvatarUnlockKind.CLEAR_NIGHTMARES -> profile.clearedNightmares.size >= avatar.unlockTarget
        AvatarUnlockKind.TOTAL_STARS -> profile.totalStars >= avatar.unlockTarget
    }

    fun computeUnlockedAvatars(profile: PlayerProfile): Set<String> {
        val unlocked = profile.unlockedAvatars.toMutableSet()
        unlocked.add("avatar_prince")
        avatars.forEach { avatar ->
            if (isUnlockedByProgression(profile, avatar)) {
                unlocked.add(avatar.id)
            }
        }
        return unlocked
    }
}
