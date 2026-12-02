package com.example.data

import com.example.model.AchievementDefinition
import com.example.model.AchievementKind
import com.example.model.DailyRewardTier
import com.example.model.KingdomRelicDefinition
import com.example.model.PieceType
import com.example.model.PowerUpType
import com.example.model.QuestDefinition
import com.example.model.QuestKind
import com.example.model.RelicBuffType
import com.example.model.ShopOffer

object MetaCatalog {

    val relics: List<KingdomRelicDefinition> = listOf(
        KingdomRelicDefinition("relic_crown_regent", PieceType.GOLDEN_CROWN, 1, RelicBuffType.SCORE_BOOST_PERCENT, 10, 120),
        KingdomRelicDefinition("relic_frost_chalice", PieceType.MAGIC_POTION, 4, RelicBuffType.EXTRA_MOVES, 1, 160),
        KingdomRelicDefinition("relic_golden_compass", PieceType.ROYAL_SHIELD, 8, RelicBuffType.COIN_BOOST_PERCENT, 20, 170),
        KingdomRelicDefinition("relic_storm_blade", PieceType.BATTLE_AXE, 12, RelicBuffType.STARTING_SPECIAL, 1, 210),
        KingdomRelicDefinition("relic_emerald_scepter", PieceType.ROYAL_BANNER, 16, RelicBuffType.SCORE_BOOST_PERCENT, 20, 230),
        KingdomRelicDefinition("relic_iron_bastion", PieceType.ROYAL_SHIELD, 20, RelicBuffType.EXTRA_MOVES, 2, 260),
        KingdomRelicDefinition("relic_astral_orb", PieceType.MAGIC_POTION, 24, RelicBuffType.COIN_BOOST_PERCENT, 35, 290),
        KingdomRelicDefinition("relic_sun_diadem", PieceType.ENERGY_FLAME, 28, RelicBuffType.STARTING_SPECIAL, 2, 340)
    )

    val quests: List<QuestDefinition> = listOf(
        QuestDefinition("q_match_80", QuestKind.MATCH_PIECES, 80, 90, PowerUpType.ROYAL_HAMMER),
        QuestDefinition("q_special_10", QuestKind.FORGE_SPECIALS, 10, 120, PowerUpType.LIGHTNING_SWORD),
        QuestDefinition("q_obs_20", QuestKind.BREAK_OBSTACLES, 20, 140, PowerUpType.SIEGE_BOMB),
        QuestDefinition("q_win_3", QuestKind.WIN_LEVELS, 3, 150, PowerUpType.KINGS_SEAL),
        QuestDefinition("q_match_250", QuestKind.MATCH_PIECES, 250, 220, PowerUpType.SIEGE_BOMB),
        QuestDefinition("q_obs_60", QuestKind.BREAK_OBSTACLES, 60, 280, PowerUpType.KINGS_SEAL)
    )

    val achievements: List<AchievementDefinition> = listOf(
        AchievementDefinition("ach_stars_15", AchievementKind.TOTAL_STARS, 15, 150),
        AchievementDefinition("ach_stars_45", AchievementKind.TOTAL_STARS, 45, 350),
        AchievementDefinition("ach_lvl_10", AchievementKind.HIGHEST_LEVEL, 11, 200),
        AchievementDefinition("ach_lvl_20", AchievementKind.HIGHEST_LEVEL, 21, 320),
        AchievementDefinition("ach_lvl_30", AchievementKind.HIGHEST_LEVEL, 30, 500),
        AchievementDefinition("ach_nightmare_4", AchievementKind.NIGHTMARES_CLEARED, 4, 340)
    )

    val dailyRewards: List<DailyRewardTier> = listOf(
        DailyRewardTier(1, 60, null),
        DailyRewardTier(2, 80, PowerUpType.ROYAL_HAMMER),
        DailyRewardTier(3, 110, null),
        DailyRewardTier(4, 130, PowerUpType.SIEGE_BOMB),
        DailyRewardTier(5, 160, PowerUpType.LIGHTNING_SWORD),
        DailyRewardTier(6, 200, null),
        DailyRewardTier(7, 320, PowerUpType.KINGS_SEAL)
    )

    val shopOffers: List<ShopOffer> = listOf(
        ShopOffer("offer_hammer", PowerUpType.ROYAL_HAMMER, false, 1, 70),
        ShopOffer("offer_bomb", PowerUpType.SIEGE_BOMB, false, 1, 100),
        ShopOffer("offer_lightning", PowerUpType.LIGHTNING_SWORD, false, 1, 110),
        ShopOffer("offer_seal", PowerUpType.KINGS_SEAL, false, 1, 150),
        ShopOffer("offer_bundle", null, true, 1, 340)
    )

    fun relicById(id: String): KingdomRelicDefinition? = relics.find { it.id == id }
}
