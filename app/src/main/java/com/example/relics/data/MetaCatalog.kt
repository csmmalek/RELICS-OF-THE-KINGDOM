package com.example.relics.data

import com.example.relics.model.AchievementDefinition
import com.example.relics.model.AchievementKind
import com.example.relics.model.DailyRewardTier
import com.example.relics.model.KingdomRelicDefinition
import com.example.relics.model.MilestoneReward
import com.example.relics.model.PieceType
import com.example.relics.model.PowerUpType
import com.example.relics.model.QuestDefinition
import com.example.relics.model.QuestKind
import com.example.relics.model.RelicBuffType
import com.example.relics.model.ShopOffer
import kotlin.math.max

object MetaCatalog {
    val RELIC_CATALOG: List<KingdomRelicDefinition> = listOf(
        KingdomRelicDefinition("relic_crown_regent", PieceType.GOLDEN_CROWN, 1, RelicBuffType.SCORE_BOOST_PERCENT, 10, 120),
        KingdomRelicDefinition("relic_frost_chalice", PieceType.ENERGY_FLAME, 4, RelicBuffType.EXTRA_MOVES, 1, 160),
        KingdomRelicDefinition("relic_golden_compass", PieceType.ROYAL_SHIELD, 8, RelicBuffType.COIN_BOOST_PERCENT, 20, 170),
        KingdomRelicDefinition("relic_storm_blade", PieceType.ROYAL_BANNER, 12, RelicBuffType.STARTING_SPECIAL, 1, 210),
        KingdomRelicDefinition("relic_emerald_scepter", PieceType.ROYAL_BANNER, 16, RelicBuffType.SCORE_BOOST_PERCENT, 20, 230),
        KingdomRelicDefinition("relic_iron_bastion", PieceType.ROYAL_SHIELD, 20, RelicBuffType.EXTRA_MOVES, 2, 260),
        KingdomRelicDefinition("relic_astral_orb", PieceType.ENERGY_FLAME, 24, RelicBuffType.COIN_BOOST_PERCENT, 35, 290),
        KingdomRelicDefinition("relic_sun_diadem", PieceType.ENERGY_FLAME, 28, RelicBuffType.STARTING_SPECIAL, 2, 340),
        KingdomRelicDefinition("relic_ruby_gauntlet", PieceType.ENERGY_FLAME, 45, RelicBuffType.SCORE_BOOST_PERCENT, 35, 420),
        KingdomRelicDefinition("relic_sapphire_aegis", PieceType.ROYAL_SHIELD, 80, RelicBuffType.EXTRA_MOVES, 3, 520),
        KingdomRelicDefinition("relic_galaxy_crown", PieceType.GOLDEN_CROWN, 125, RelicBuffType.COIN_BOOST_PERCENT, 55, 640),
        KingdomRelicDefinition("relic_emperor_seal", PieceType.ENERGY_FLAME, 175, RelicBuffType.STARTING_SPECIAL, 3, 820)
    )

    fun relicValueAtLevel(relic: KingdomRelicDefinition, level: Int): Int {
        val safe = level.coerceIn(1, 3)
        return when (relic.buffType) {
            RelicBuffType.EXTRA_MOVES -> relic.baseValue + (safe - 1)
            RelicBuffType.SCORE_BOOST_PERCENT -> relic.baseValue + (safe - 1) * 10
            RelicBuffType.COIN_BOOST_PERCENT -> relic.baseValue + (safe - 1) * 15
            RelicBuffType.STARTING_SPECIAL -> max(safe, relic.baseValue + (safe - 1))
        }
    }

    fun relicUpgradeCost(relic: KingdomRelicDefinition, currentLevel: Int): Int =
        relic.restoreCostBase * currentLevel

    fun relicById(id: String): KingdomRelicDefinition? =
        RELIC_CATALOG.firstOrNull { it.id == id }

    val BASE_MILESTONE_REWARDS: List<MilestoneReward> = listOf(
        MilestoneReward(5, 250, mapOf(PowerUpType.ROYAL_HAMMER to 1), "كنز بوابة الحرس", "Guard Gate Vault"),
        MilestoneReward(10, 400, mapOf(PowerUpType.SIEGE_BOMB to 1, PowerUpType.ROYAL_HAMMER to 1), "خزنة ساحة القلعة", "Courtyard Treasury"),
        MilestoneReward(15, 500, mapOf(PowerUpType.LIGHTNING_SWORD to 1, PowerUpType.SIEGE_BOMB to 1), "صندوق برج الساحر", "Wizard Spire Chest"),
        MilestoneReward(20, 650, mapOf(PowerUpType.KINGS_SEAL to 1, PowerUpType.ROYAL_HAMMER to 1), "كنز القمة السحرية", "Arcane Summit Cache"),
        MilestoneReward(30, 900, mapOf(PowerUpType.KINGS_SEAL to 1, PowerUpType.LIGHTNING_SWORD to 1, PowerUpType.SIEGE_BOMB to 1), "ذخيرة عرش الآثار", "Relic Throne Hoard"),
        MilestoneReward(40, 1100, mapOf(PowerUpType.SIEGE_BOMB to 2, PowerUpType.LIGHTNING_SWORD to 1), "خزنة الفجر البلوري", "Crystal Dawn Vault"),
        MilestoneReward(50, 1500, mapOf(PowerUpType.ROYAL_HAMMER to 2, PowerUpType.SIEGE_BOMB to 2, PowerUpType.KINGS_SEAL to 1), "صندوق قلعة الزعيم ٥٠", "Citadel Boss 50 Trove"),
        MilestoneReward(60, 1400, mapOf(PowerUpType.LIGHTNING_SWORD to 2, PowerUpType.ROYAL_HAMMER to 2), "كنز قاعات العاصفة", "Storm Hall Treasury"),
        MilestoneReward(75, 1850, mapOf(PowerUpType.KINGS_SEAL to 2, PowerUpType.SIEGE_BOMB to 2, PowerUpType.LIGHTNING_SWORD to 1), "تاج معبد اللهب ٧٥", "Flame Sanctum 75 Vault"),
        MilestoneReward(90, 1700, mapOf(PowerUpType.ROYAL_HAMMER to 2, PowerUpType.LIGHTNING_SWORD to 2), "ذخيرة الهاوية المتجمدة", "Glacial Abyss Stash"),
        MilestoneReward(100, 2500, mapOf(PowerUpType.ROYAL_HAMMER to 3, PowerUpType.SIEGE_BOMB to 2, PowerUpType.LIGHTNING_SWORD to 2, PowerUpType.KINGS_SEAL to 2), "خزنة المئوية الملكية", "Centennial Royal Vault"),
        MilestoneReward(120, 2100, mapOf(PowerUpType.SIEGE_BOMB to 3, PowerUpType.KINGS_SEAL to 1), "صندوق أبراج المجرة", "Starlight Keep Chest"),
        MilestoneReward(140, 2300, mapOf(PowerUpType.LIGHTNING_SWORD to 3, PowerUpType.KINGS_SEAL to 2), "كنز خزانة الياقوت", "Ruby Treasury Vault"),
        MilestoneReward(160, 2600, mapOf(PowerUpType.ROYAL_HAMMER to 3, PowerUpType.SIEGE_BOMB to 3, PowerUpType.LIGHTNING_SWORD to 2), "خزنة حراس العرش", "Throneguard Armory"),
        MilestoneReward(180, 2900, mapOf(PowerUpType.KINGS_SEAL to 3, PowerUpType.LIGHTNING_SWORD to 3), "كنز القلعة السماوية", "Celestial Citadel Stash"),
        MilestoneReward(200, 3500, mapOf(PowerUpType.ROYAL_HAMMER to 4, PowerUpType.SIEGE_BOMB to 4, PowerUpType.LIGHTNING_SWORD to 4, PowerUpType.KINGS_SEAL to 3), "التاج الإمبراطوري ٢٠٠", "Emperor 200 Grand Vault")
    )

    @Volatile
    var milestoneRewards: List<MilestoneReward> = BASE_MILESTONE_REWARDS
        private set

    fun setDynamicMilestoneOverlay(extra: List<MilestoneReward>) {
        val map = LinkedHashMap<Int, MilestoneReward>()
        BASE_MILESTONE_REWARDS.forEach { map[it.level] = it }
        extra.forEach { map[it.level] = it }
        milestoneRewards = map.values.sortedBy { it.level }
    }

    val QUEST_CATALOG: List<QuestDefinition> = listOf(
        QuestDefinition("q_match_80", QuestKind.MATCH_PIECES, 80, 90, PowerUpType.ROYAL_HAMMER),
        QuestDefinition("q_special_10", QuestKind.FORGE_SPECIALS, 10, 120, PowerUpType.LIGHTNING_SWORD),
        QuestDefinition("q_obs_20", QuestKind.BREAK_OBSTACLES, 20, 140, PowerUpType.SIEGE_BOMB),
        QuestDefinition("q_win_3", QuestKind.WIN_LEVELS, 3, 150, PowerUpType.KINGS_SEAL),
        QuestDefinition("q_match_250", QuestKind.MATCH_PIECES, 250, 220, PowerUpType.SIEGE_BOMB),
        QuestDefinition("q_obs_60", QuestKind.BREAK_OBSTACLES, 60, 280, PowerUpType.KINGS_SEAL),
        QuestDefinition("q_win_15", QuestKind.WIN_LEVELS, 15, 420, PowerUpType.LIGHTNING_SWORD),
        QuestDefinition("q_special_40", QuestKind.FORGE_SPECIALS, 40, 500, PowerUpType.KINGS_SEAL),
        QuestDefinition("q_match_800", QuestKind.MATCH_PIECES, 800, 650, PowerUpType.SIEGE_BOMB)
    )

    val ACHIEVEMENT_CATALOG: List<AchievementDefinition> = listOf(
        AchievementDefinition("ach_stars_15", AchievementKind.TOTAL_STARS, 15, 150),
        AchievementDefinition("ach_stars_45", AchievementKind.TOTAL_STARS, 45, 350),
        AchievementDefinition("ach_stars_150", AchievementKind.TOTAL_STARS, 150, 700),
        AchievementDefinition("ach_stars_300", AchievementKind.TOTAL_STARS, 300, 1200),
        AchievementDefinition("ach_stars_500", AchievementKind.TOTAL_STARS, 500, 2200),
        AchievementDefinition("ach_lvl_10", AchievementKind.HIGHEST_LEVEL, 11, 200),
        AchievementDefinition("ach_lvl_20", AchievementKind.HIGHEST_LEVEL, 21, 320),
        AchievementDefinition("ach_lvl_30", AchievementKind.HIGHEST_LEVEL, 30, 500),
        AchievementDefinition("ach_lvl_50", AchievementKind.HIGHEST_LEVEL, 51, 750),
        AchievementDefinition("ach_lvl_100", AchievementKind.HIGHEST_LEVEL, 101, 1400),
        AchievementDefinition("ach_lvl_150", AchievementKind.HIGHEST_LEVEL, 151, 1900),
        AchievementDefinition("ach_lvl_200", AchievementKind.HIGHEST_LEVEL, 200, 2500),
        AchievementDefinition("ach_nightmare_4", AchievementKind.NIGHTMARES_CLEARED, 4, 340),
        AchievementDefinition("ach_nightmare_12", AchievementKind.NIGHTMARES_CLEARED, 8, 950)
    )

    val DAILY_REWARD_CATALOG: List<DailyRewardTier> = listOf(
        DailyRewardTier(1, 80, null),
        DailyRewardTier(2, 120, PowerUpType.ROYAL_HAMMER),
        DailyRewardTier(3, 170, null),
        DailyRewardTier(4, 220, PowerUpType.SIEGE_BOMB),
        DailyRewardTier(5, 280, PowerUpType.LIGHTNING_SWORD),
        DailyRewardTier(6, 380, null),
        DailyRewardTier(7, 600, PowerUpType.KINGS_SEAL)
    )

    val SHOP_OFFERS: List<ShopOffer> = listOf(
        ShopOffer("shop_hammer", PowerUpType.ROYAL_HAMMER, false, 1, 120, com.example.relics.model.CurrencyType.RA),
        ShopOffer("shop_bomb", PowerUpType.SIEGE_BOMB, false, 1, 160, com.example.relics.model.CurrencyType.RA),
        ShopOffer("shop_lightning", PowerUpType.LIGHTNING_SWORD, false, 1, 180, com.example.relics.model.CurrencyType.RA),
        ShopOffer("shop_seal", PowerUpType.KINGS_SEAL, false, 1, 240, com.example.relics.model.CurrencyType.RA),
        ShopOffer("shop_bundle", null, true, 1, 540, com.example.relics.model.CurrencyType.RA),
        ShopOffer("shop_mega_bundle", null, true, 3, 1450, com.example.relics.model.CurrencyType.RA),
        ShopOffer("pack_bronze_ra", null, false, 1, 250, com.example.relics.model.CurrencyType.RA, packType = com.example.relics.model.PackType.BRONZE),
        ShopOffer("pack_silver_ra", null, false, 1, 600, com.example.relics.model.CurrencyType.RA, packType = com.example.relics.model.PackType.SILVER),
        ShopOffer("rs_ra_pouch", null, false, 1, 45, com.example.relics.model.CurrencyType.RS, grantsRa = 900),
        ShopOffer("rs_bundle_royal_chest", null, true, 3, 90, com.example.relics.model.CurrencyType.RS),
        ShopOffer("pack_royal_rs", null, false, 1, 65, com.example.relics.model.CurrencyType.RS, packType = com.example.relics.model.PackType.ROYAL),
        ShopOffer("pack_legends_rs", null, false, 1, 110, com.example.relics.model.CurrencyType.RS, packType = com.example.relics.model.PackType.LEGENDS),
        ShopOffer("rs_pass_premium", null, false, 1, 480, com.example.relics.model.CurrencyType.RS, grantsPassPremium = true)
    )
}
