package com.example.relics.data

import com.example.relics.model.AchievementDefinition
import com.example.relics.model.AchievementKind
import com.example.relics.model.MilestoneReward
import com.example.relics.model.PlayerProfile
import com.example.relics.model.QuestDefinition
import com.example.relics.model.QuestKind
import com.example.relics.model.RelicBuffType
import java.time.LocalDate

data class EquippedRelicBuffs(
    val extraMoves: Int = 0,
    val scoreBoostPercent: Int = 0,
    val coinBoostPercent: Int = 0,
    val startingSpecials: Int = 0
)

object MetaProgression {
    fun getQuestProgress(profile: PlayerProfile, quest: QuestDefinition): Int = when (quest.kind) {
        QuestKind.MATCH_PIECES -> profile.totalPiecesMatched
        QuestKind.FORGE_SPECIALS -> profile.totalSpecialsForged
        QuestKind.BREAK_OBSTACLES -> profile.totalObstaclesBroken
        QuestKind.WIN_LEVELS -> profile.totalLevelsWon
    }

    fun getAchievementProgress(profile: PlayerProfile, achievement: AchievementDefinition): Int =
        when (achievement.kind) {
            AchievementKind.TOTAL_STARS -> profile.totalStars
            AchievementKind.HIGHEST_LEVEL -> profile.highestUnlockedLevel
            AchievementKind.RELICS_OWNED -> profile.relicLevels.size
            AchievementKind.NIGHTMARES_CLEARED -> profile.clearedNightmares.size
        }

    fun isQuestClaimable(profile: PlayerProfile, quest: QuestDefinition): Boolean =
        quest.id !in profile.claimedQuestIds && getQuestProgress(profile, quest) >= quest.target

    fun isAchievementClaimable(profile: PlayerProfile, achievement: AchievementDefinition): Boolean =
        achievement.id !in profile.claimedAchievementIds &&
            getAchievementProgress(profile, achievement) >= achievement.target

    fun isMilestoneClaimable(profile: PlayerProfile, milestone: MilestoneReward): Boolean {
        val levelBeaten =
            (profile.levelStars[milestone.level] ?: 0) > 0 ||
                profile.highestUnlockedLevel > milestone.level ||
                (milestone.level == 200 && (profile.levelStars[200] ?: 0) > 0)
        return levelBeaten && milestone.level !in profile.claimedMilestoneLevels
    }

    fun countClaimableMilestones(profile: PlayerProfile): Int =
        MetaCatalog.milestoneRewards.count { isMilestoneClaimable(profile, it) }

    fun computeEquippedRelicBuffs(profile: PlayerProfile): EquippedRelicBuffs {
        var extraMoves = 0
        var scoreBoostPercent = 0
        var coinBoostPercent = 0
        var startingSpecials = 0

        profile.equippedRelicIds.take(2).forEach { relicId ->
            val def = MetaCatalog.relicById(relicId) ?: return@forEach
            val lv = profile.relicLevels[relicId] ?: return@forEach
            val value = MetaCatalog.relicValueAtLevel(def, lv)
            when (def.buffType) {
                RelicBuffType.EXTRA_MOVES -> extraMoves += value
                RelicBuffType.SCORE_BOOST_PERCENT -> scoreBoostPercent += value
                RelicBuffType.COIN_BOOST_PERCENT -> coinBoostPercent += value
                RelicBuffType.STARTING_SPECIAL -> startingSpecials += value
            }
        }
        return EquippedRelicBuffs(
            extraMoves = extraMoves,
            scoreBoostPercent = scoreBoostPercent,
            coinBoostPercent = coinBoostPercent,
            startingSpecials = startingSpecials
        )
    }

    fun getCurrentEpochDay(): Long = LocalDate.now().toEpochDay()

    fun isDailyRewardReady(profile: PlayerProfile, todayEpochDay: Long): Boolean =
        todayEpochDay > profile.lastDailyClaimEpochDay
}
