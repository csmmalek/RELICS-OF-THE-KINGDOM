package com.example.data

import com.example.model.AchievementDefinition
import com.example.model.AchievementKind
import com.example.model.PlayerProfile
import com.example.model.QuestDefinition
import com.example.model.QuestKind
import com.example.model.RelicBuffType

data class EquippedRelicBuffs(
    val extraMoves: Int = 0,
    val scoreBoostPercent: Int = 0,
    val coinBoostPercent: Int = 0,
    val startingSpecials: Int = 0
)

object MetaProgression {

    fun questProgress(profile: PlayerProfile, quest: QuestDefinition): Int = when (quest.kind) {
        QuestKind.MATCH_PIECES -> profile.totalPiecesMatched
        QuestKind.FORGE_SPECIALS -> profile.totalSpecialsForged
        QuestKind.BREAK_OBSTACLES -> profile.totalObstaclesBroken
        QuestKind.WIN_LEVELS -> profile.totalLevelsWon
    }

    fun achievementProgress(profile: PlayerProfile, achievement: AchievementDefinition): Int =
        when (achievement.kind) {
            AchievementKind.TOTAL_STARS -> profile.totalStars
            AchievementKind.HIGHEST_LEVEL -> profile.highestUnlockedLevel
            AchievementKind.RELICS_OWNED -> profile.relicLevels.size
            AchievementKind.NIGHTMARES_CLEARED -> profile.clearedNightmares.size
        }

    fun isQuestClaimable(profile: PlayerProfile, quest: QuestDefinition): Boolean =
        quest.id !in profile.claimedQuestIds && questProgress(profile, quest) >= quest.target

    fun isAchievementClaimable(profile: PlayerProfile, achievement: AchievementDefinition): Boolean =
        achievement.id !in profile.claimedAchievementIds && achievementProgress(profile, achievement) >= achievement.target

    fun computeEquippedBuffs(profile: PlayerProfile): EquippedRelicBuffs {
        var extraMoves = 0
        var scoreBoost = 0
        var coinBoost = 0
        var startingSpecials = 0

        profile.equippedRelicIds.take(2).forEach { relicId ->
            val def = MetaCatalog.relicById(relicId) ?: return@forEach
            val lv = profile.relicLevels[relicId] ?: return@forEach
            val value = def.valueAtLevel(lv)
            when (def.buffType) {
                RelicBuffType.EXTRA_MOVES -> extraMoves += value
                RelicBuffType.SCORE_BOOST_PERCENT -> scoreBoost += value
                RelicBuffType.COIN_BOOST_PERCENT -> coinBoost += value
                RelicBuffType.STARTING_SPECIAL -> startingSpecials += value
            }
        }

        return EquippedRelicBuffs(
            extraMoves = extraMoves,
            scoreBoostPercent = scoreBoost,
            coinBoostPercent = coinBoost,
            startingSpecials = startingSpecials
        )
    }

    fun isDailyRewardReady(profile: PlayerProfile, todayEpochDay: Long): Boolean =
        todayEpochDay > profile.lastDailyClaimEpochDay
}
