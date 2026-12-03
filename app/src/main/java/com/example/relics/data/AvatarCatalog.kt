package com.example.relics.data

import com.example.R
import com.example.relics.model.AvatarUnlockKind
import com.example.relics.model.KingdomAvatar
import com.example.relics.model.PlayerProfile

object AvatarCatalog {
    // 10 distinct standalone square character portraits
    val AVATARS: List<KingdomAvatar> = listOf(
        KingdomAvatar("avatar_prince", R.drawable.img_king_royal, AvatarUnlockKind.DEFAULT, 0),
        KingdomAvatar("avatar_queen", R.drawable.img_avatar_queen, AvatarUnlockKind.CLEAR_NIGHTMARES, 1),
        KingdomAvatar("avatar_knight", R.drawable.img_avatar_knight, AvatarUnlockKind.REACH_LEVEL, 5),
        KingdomAvatar("avatar_sorceress", R.drawable.img_avatar_sorceress, AvatarUnlockKind.REACH_LEVEL, 12),
        KingdomAvatar("avatar_wizard", R.drawable.img_avatar_wizard, AvatarUnlockKind.REACH_LEVEL, 18),
        KingdomAvatar("avatar_dragon", R.drawable.img_avatar_dragon, AvatarUnlockKind.CLEAR_NIGHTMARES, 3),
        KingdomAvatar("avatar_guardian", R.drawable.img_avatar_guardian, AvatarUnlockKind.TOTAL_STARS, 25),
        KingdomAvatar("avatar_adventurer", R.drawable.img_avatar_adventurer, AvatarUnlockKind.TOTAL_STARS, 45),
        KingdomAvatar("avatar_wolf", R.drawable.img_avatar_wolf, AvatarUnlockKind.CLEAR_NIGHTMARES, 5),
        KingdomAvatar("avatar_shadow", R.drawable.img_avatar_shadow, AvatarUnlockKind.REACH_LEVEL, 30)
    )

    private val legacyAliases = mapOf(
        "avatar_king" to "avatar_prince",
        "avatar_emperor" to "avatar_guardian"
    )

    fun normalizeAvatarId(id: String?): String {
        val raw = id?.trim().orEmpty()
        val mapped = legacyAliases[raw] ?: raw
        return if (AVATARS.any { it.id == mapped }) mapped else "avatar_prince"
    }

    fun avatarById(id: String?): KingdomAvatar {
        val normalized = normalizeAvatarId(id)
        return AVATARS.firstOrNull { it.id == normalized } ?: AVATARS.first()
    }

    fun isAvatarUnlocked(avatar: KingdomAvatar, profile: PlayerProfile): Boolean {
        if (avatar.id in profile.unlockedAvatars) return true
        return when (avatar.unlockKind) {
            AvatarUnlockKind.DEFAULT -> true
            AvatarUnlockKind.REACH_LEVEL -> profile.highestUnlockedLevel >= avatar.unlockTarget
            AvatarUnlockKind.CLEAR_NIGHTMARES -> profile.clearedNightmares.size >= avatar.unlockTarget
            AvatarUnlockKind.TOTAL_STARS -> profile.totalStars >= avatar.unlockTarget
        }
    }

    fun computeUnlockedAvatars(profile: PlayerProfile): List<String> =
        AVATARS.filter { isAvatarUnlocked(it, profile) }.map { it.id }
}
