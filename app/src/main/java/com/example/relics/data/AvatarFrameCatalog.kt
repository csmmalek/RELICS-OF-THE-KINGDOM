package com.example.relics.data

import com.example.relics.model.AvatarFrameDefinition
import com.example.relics.model.AvatarFrameId
import com.example.relics.model.FrameAcquisitionRule
import com.example.relics.model.FrameShardSource
import com.example.relics.model.FrameShardSourceKind
import com.example.relics.model.FrameUnlockStatus
import com.example.relics.model.LeaderboardSeasonInfo
import com.example.relics.model.PlayerProfile
import com.example.relics.model.XpProgressInfo
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.temporal.TemporalAdjusters
import java.time.temporal.WeekFields

object AvatarFrameCatalog {

    val FRAMES: List<AvatarFrameDefinition> = listOf(
        AvatarFrameDefinition(
            id = AvatarFrameId.GOLD_CROWN,
            requiredShards = 10,
            acquisitionRule = FrameAcquisitionRule.ACHIEVEMENT,
            nonBuyable = true,
            titleAr = "التاج الذهبي الملكي",
            titleEn = "Royal Gold Crown",
            unlockRuleAr = "مكافأة إنجاز: اجمع ١٠ شظايا من إنجازات المراحل والنجوم (غير قابل للشراء)",
            unlockRuleEn = "Achievement Reward: Collect 10 shards from stage & star achievements (Non-buyable)",
            badgeTagAr = "إنجاز ملكي",
            badgeTagEn = "Achievement"
        ),
        AvatarFrameDefinition(
            id = AvatarFrameId.ARCANE_VIOLET,
            requiredShards = 12,
            acquisitionRule = FrameAcquisitionRule.SEASONAL_EVENT,
            nonBuyable = true,
            titleAr = "السحر البنفسجي",
            titleEn = "Arcane Violet",
            unlockRuleAr = "مكافأة موسمية: اجمع ١٢ شظية من الفعاليات الموسمية وكوابيس السحر (غير قابل للشراء)",
            unlockRuleEn = "Seasonal Reward: Collect 12 shards from seasonal events & magic nightmares (Non-buyable)",
            badgeTagAr = "موسم سحري",
            badgeTagEn = "Seasonal"
        ),
        AvatarFrameDefinition(
            id = AvatarFrameId.ICE_CRYSTAL,
            requiredShards = 12,
            acquisitionRule = FrameAcquisitionRule.WEEKLY_RANK,
            nonBuyable = true,
            titleAr = "الكريستال الجليدي",
            titleEn = "Ice Crystal",
            unlockRuleAr = "مكافأة تصنيف: اجمع ١٢ شظية من التصنيف الأسبوعي/الشهري ومراحل الجليد (غير قابل للشراء)",
            unlockRuleEn = "Rank Reward: Collect 12 shards from weekly/monthly ranks & frost stages (Non-buyable)",
            badgeTagAr = "تصنيف أسبوعي",
            badgeTagEn = "Ranked"
        ),
        AvatarFrameDefinition(
            id = AvatarFrameId.NATURE_BLOSSOM,
            requiredShards = 10,
            acquisitionRule = FrameAcquisitionRule.QUESTS,
            nonBuyable = true,
            titleAr = "أزهار الطبيعة",
            titleEn = "Nature Blossom",
            unlockRuleAr = "مكافأة مهام: اجمع ١٠ شظايا من إتمام المهام الملكية والسهول (غير قابل للشراء)",
            unlockRuleEn = "Quest Reward: Collect 10 shards from royal quests & meadow victories (Non-buyable)",
            badgeTagAr = "مهام المملكة",
            badgeTagEn = "Quests"
        ),
        AvatarFrameDefinition(
            id = AvatarFrameId.FLAME_DRAGON,
            requiredShards = 15,
            acquisitionRule = FrameAcquisitionRule.SHARD_COLLECTION,
            nonBuyable = true,
            titleAr = "تنين اللهب",
            titleEn = "Flame Dragon",
            unlockRuleAr = "إطار أسطوري نادر: اجمع ١٥ شظية تنين من إنقاذ الملك والتصنيف الشهري (غير قابل للشراء)",
            unlockRuleEn = "Rare Relic Frame: Collect 15 dragon shards from King's Rescue & monthly top rank (Non-buyable)",
            badgeTagAr = "تجميع نادر",
            badgeTagEn = "Rare Shards"
        ),
        AvatarFrameDefinition(
            id = AvatarFrameId.LUNAR_CRESCENT,
            requiredShards = 12,
            acquisitionRule = FrameAcquisitionRule.SEASONAL_EVENT,
            nonBuyable = true,
            titleAr = "هلال النجوم السحري",
            titleEn = "Starlight Crescent",
            unlockRuleAr = "إطار ليلي ملكي: اجمع ١٢ شظية من المهام والنجوم (غير قابل للشراء)",
            unlockRuleEn = "Moonlit Frame: Collect 12 shards from quests & star milestones (Non-buyable)",
            badgeTagAr = "ضوء القمر",
            badgeTagEn = "Moonlight"
        ),
        AvatarFrameDefinition(
            id = AvatarFrameId.WINGED_SAPPHIRE,
            requiredShards = 14,
            acquisitionRule = FrameAcquisitionRule.ACHIEVEMENT,
            nonBuyable = true,
            titleAr = "أجنحة الياقوت السماوي",
            titleEn = "Winged Sapphire Halo",
            unlockRuleAr = "إطار النصر السماوي: اجمع ١٤ شظية من المراحل وإنقاذ الملك (غير قابل للشراء)",
            unlockRuleEn = "Celestial Wings: Collect 14 shards from campaign stages & King's Rescue (Non-buyable)",
            badgeTagAr = "أجنحة ملكية",
            badgeTagEn = "Celestial"
        ),
        AvatarFrameDefinition(
            id = AvatarFrameId.CYBER_PRISM,
            requiredShards = 12,
            acquisitionRule = FrameAcquisitionRule.QUESTS,
            nonBuyable = true,
            titleAr = "منشور النيون البلوري",
            titleEn = "Neon Prism Ring",
            unlockRuleAr = "إطار المنشور المتوهج: اجمع ١٢ شظية من الفعاليات والمهام (غير قابل للشراء)",
            unlockRuleEn = "Prism Frame: Collect 12 shards from events & royal quests (Non-buyable)",
            badgeTagAr = "طيف متوهج",
            badgeTagEn = "Neon Prism"
        ),
        AvatarFrameDefinition(
            id = AvatarFrameId.COSMIC_VORTEX,
            requiredShards = 16,
            acquisitionRule = FrameAcquisitionRule.WEEKLY_RANK,
            nonBuyable = true,
            titleAr = "دوامة المجرة البلورية",
            titleEn = "Cosmic Crystal Vortex",
            unlockRuleAr = "إطار المجرة الأسطوري: اجمع ١٦ شظية من التصنيف والنجوم (غير قابل للشراء)",
            unlockRuleEn = "Cosmic Frame: Collect 16 shards from weekly ranks & star mastery (Non-buyable)",
            badgeTagAr = "دوامة كونية",
            badgeTagEn = "Cosmic"
        ),
        AvatarFrameDefinition(
            id = AvatarFrameId.GOLDEN_AMETHYST,
            requiredShards = 18,
            acquisitionRule = FrameAcquisitionRule.SHARD_COLLECTION,
            nonBuyable = true,
            titleAr = "الأميثيست الذهبي الملكي",
            titleEn = "Golden Amethyst Crown",
            unlockRuleAr = "أندر إطار ملكي: اجمع ١٨ شظية من مراحل إنقاذ الملك والأحداث والتصنيف (غير قابل للشراء)",
            unlockRuleEn = "Grand Sovereign Frame: Collect 18 shards from King's Rescue, events & rank mastery (Non-buyable)",
            badgeTagAr = "تاج الأميثيست",
            badgeTagEn = "Grand Relic"
        )
    )

    fun frameById(id: String?): AvatarFrameDefinition? {
        val parsed = AvatarFrameId.safeParse(id) ?: return null
        return FRAMES.firstOrNull { it.id == parsed }
    }

    fun getShardSources(seasonInfo: LeaderboardSeasonInfo = currentSeasonInfo()): List<FrameShardSource> = listOf(
        // GOLD_CROWN (10 required -> 3 + 3 + 4)
        FrameShardSource(
            claimId = "shard_gold_lvl_5",
            frameId = AvatarFrameId.GOLD_CROWN,
            shards = 3,
            kind = FrameShardSourceKind.LEVEL_MILESTONE,
            targetValue = 5,
            titleAr = "افتح المرحلة ٥ في خريطة المملكة",
            titleEn = "Reach Level 5 on Kingdom Map"
        ),
        FrameShardSource(
            claimId = "shard_gold_stars_15",
            frameId = AvatarFrameId.GOLD_CROWN,
            shards = 3,
            kind = FrameShardSourceKind.STARS_MILESTONE,
            targetValue = 15,
            titleAr = "اجمع ١٥ نجمة عبر المراحل",
            titleEn = "Collect 15 Stars across stages"
        ),
        FrameShardSource(
            claimId = "shard_gold_stars_45",
            frameId = AvatarFrameId.GOLD_CROWN,
            shards = 4,
            kind = FrameShardSourceKind.STARS_MILESTONE,
            targetValue = 45,
            titleAr = "اجمع ٤٥ نجمة للحصول على الختم الذهبي",
            titleEn = "Collect 45 Stars for the Gold Seal"
        ),

        // NATURE_BLOSSOM (10 required -> 3 + 3 + 4)
        FrameShardSource(
            claimId = "shard_nature_quests_2",
            frameId = AvatarFrameId.NATURE_BLOSSOM,
            shards = 3,
            kind = FrameShardSourceKind.QUESTS_CLAIMED,
            targetValue = 2,
            titleAr = "أكمل واستلم مهمتين ملكيتين",
            titleEn = "Complete & claim 2 Royal Quests"
        ),
        FrameShardSource(
            claimId = "shard_nature_quests_5",
            frameId = AvatarFrameId.NATURE_BLOSSOM,
            shards = 3,
            kind = FrameShardSourceKind.QUESTS_CLAIMED,
            targetValue = 5,
            titleAr = "أكمل واستلم ٥ مهام ملكية",
            titleEn = "Complete & claim 5 Royal Quests"
        ),
        FrameShardSource(
            claimId = "shard_nature_lvl_20",
            frameId = AvatarFrameId.NATURE_BLOSSOM,
            shards = 4,
            kind = FrameShardSourceKind.LEVEL_MILESTONE,
            targetValue = 20,
            titleAr = "بلوغ المرحلة ٢٠ في الغابات المسحورة",
            titleEn = "Reach Level 20 in Enchanted Forests"
        ),

        // ICE_CRYSTAL (12 required -> weekly rank + stars)
        FrameShardSource(
            claimId = "shard_ice_weekly_${seasonInfo.weekKey}_top20",
            frameId = AvatarFrameId.ICE_CRYSTAL,
            shards = 6,
            kind = FrameShardSourceKind.WEEKLY_RANK_TIER,
            targetValue = 20,
            titleAr = "التصنيف الأسبوعي (${seasonInfo.weekKey}): ضمن أفضل ٢٠ لاعباً",
            titleEn = "Weekly Rank (${seasonInfo.weekKey}): Top 20 Players"
        ),
        FrameShardSource(
            claimId = "shard_ice_stars_30",
            frameId = AvatarFrameId.ICE_CRYSTAL,
            shards = 3,
            kind = FrameShardSourceKind.STARS_MILESTONE,
            targetValue = 30,
            titleAr = "اجمع ٣٠ نجمة ملكية",
            titleEn = "Collect 30 Royal Stars"
        ),
        FrameShardSource(
            claimId = "shard_ice_lvl_35",
            frameId = AvatarFrameId.ICE_CRYSTAL,
            shards = 3,
            kind = FrameShardSourceKind.LEVEL_MILESTONE,
            targetValue = 35,
            titleAr = "بلوغ المرحلة ٣٥ في مملكة الجليد",
            titleEn = "Reach Level 35 in Frost Kingdom"
        ),

        // ARCANE_VIOLET (12 required -> seasonal events + rescues)
        FrameShardSource(
            claimId = "shard_arcane_event_1",
            frameId = AvatarFrameId.ARCANE_VIOLET,
            shards = 4,
            kind = FrameShardSourceKind.SEASON_EVENTS_CLAIMED,
            targetValue = 1,
            titleAr = "استلم جائزة حدث موسمي أو حي",
            titleEn = "Claim 1 Live or Seasonal Event"
        ),
        FrameShardSource(
            claimId = "shard_arcane_nightmare_2",
            frameId = AvatarFrameId.ARCANE_VIOLET,
            shards = 4,
            kind = FrameShardSourceKind.NIGHTMARE_CLEAR,
            targetValue = 2,
            titleAr = "أنجز ٢ من مراحل إنقاذ الملك",
            titleEn = "Clear 2 King's Rescue stages"
        ),
        FrameShardSource(
            claimId = "shard_arcane_stars_75",
            frameId = AvatarFrameId.ARCANE_VIOLET,
            shards = 4,
            kind = FrameShardSourceKind.STARS_MILESTONE,
            targetValue = 75,
            titleAr = "اجمع ٧٥ نجمة سحرية",
            titleEn = "Collect 75 Arcane Stars"
        ),

        // FLAME_DRAGON (15 required -> rescues + monthly rank + high mastery)
        FrameShardSource(
            claimId = "shard_flame_nightmare_4",
            frameId = AvatarFrameId.FLAME_DRAGON,
            shards = 5,
            kind = FrameShardSourceKind.NIGHTMARE_CLEAR,
            targetValue = 4,
            titleAr = "أنجز ٤ من مراحل إنقاذ الملك",
            titleEn = "Clear 4 King's Rescue stages"
        ),
        FrameShardSource(
            claimId = "shard_flame_monthly_${seasonInfo.monthKey}_top10",
            frameId = AvatarFrameId.FLAME_DRAGON,
            shards = 5,
            kind = FrameShardSourceKind.MONTHLY_RANK_TIER,
            targetValue = 10,
            titleAr = "التصنيف الشهري (${seasonInfo.monthKey}): ضمن أفضل ١٠ لاعبين",
            titleEn = "Monthly Rank (${seasonInfo.monthKey}): Top 10 Players"
        ),
        FrameShardSource(
            claimId = "shard_flame_lvl_60",
            frameId = AvatarFrameId.FLAME_DRAGON,
            shards = 5,
            kind = FrameShardSourceKind.LEVEL_MILESTONE,
            targetValue = 60,
            titleAr = "بلوغ المرحلة ٦٠ في المملكة البركانية",
            titleEn = "Reach Level 60 in Volcanic Kingdom"
        ),

        // LUNAR_CRESCENT (12 required -> 4 + 4 + 4)
        FrameShardSource(
            claimId = "shard_lunar_lvl_12",
            frameId = AvatarFrameId.LUNAR_CRESCENT,
            shards = 4,
            kind = FrameShardSourceKind.LEVEL_MILESTONE,
            targetValue = 12,
            titleAr = "افتح المرحلة ١٢ تحت ضوء القمر",
            titleEn = "Reach Level 12 under Moonlight"
        ),
        FrameShardSource(
            claimId = "shard_lunar_quests_4",
            frameId = AvatarFrameId.LUNAR_CRESCENT,
            shards = 4,
            kind = FrameShardSourceKind.QUESTS_CLAIMED,
            targetValue = 4,
            titleAr = "أكمل واستلم ٤ مهام ملكية",
            titleEn = "Complete & claim 4 Royal Quests"
        ),
        FrameShardSource(
            claimId = "shard_lunar_stars_60",
            frameId = AvatarFrameId.LUNAR_CRESCENT,
            shards = 4,
            kind = FrameShardSourceKind.STARS_MILESTONE,
            targetValue = 60,
            titleAr = "اجمع ٦٠ نجمة قمرية",
            titleEn = "Collect 60 Moonlit Stars"
        ),

        // WINGED_SAPPHIRE (14 required -> 4 + 5 + 5)
        FrameShardSource(
            claimId = "shard_winged_rescue_1",
            frameId = AvatarFrameId.WINGED_SAPPHIRE,
            shards = 4,
            kind = FrameShardSourceKind.NIGHTMARE_CLEAR,
            targetValue = 1,
            titleAr = "أنقذ الملك في مرحلة إنقاذ واحدة",
            titleEn = "Save the King in 1 Rescue stage"
        ),
        FrameShardSource(
            claimId = "shard_winged_lvl_25",
            frameId = AvatarFrameId.WINGED_SAPPHIRE,
            shards = 5,
            kind = FrameShardSourceKind.LEVEL_MILESTONE,
            targetValue = 25,
            titleAr = "بلوغ المرحلة ٢٥ في القلعة السماوية",
            titleEn = "Reach Level 25 in Celestial Keep"
        ),
        FrameShardSource(
            claimId = "shard_winged_stars_90",
            frameId = AvatarFrameId.WINGED_SAPPHIRE,
            shards = 5,
            kind = FrameShardSourceKind.STARS_MILESTONE,
            targetValue = 90,
            titleAr = "اجمع ٩٠ نجمة سماوية",
            titleEn = "Collect 90 Celestial Stars"
        ),

        // CYBER_PRISM (12 required -> 4 + 4 + 4)
        FrameShardSource(
            claimId = "shard_cyber_quests_6",
            frameId = AvatarFrameId.CYBER_PRISM,
            shards = 4,
            kind = FrameShardSourceKind.QUESTS_CLAIMED,
            targetValue = 6,
            titleAr = "أكمل واستلم ٦ مهام ملكية",
            titleEn = "Complete & claim 6 Royal Quests"
        ),
        FrameShardSource(
            claimId = "shard_cyber_events_2",
            frameId = AvatarFrameId.CYBER_PRISM,
            shards = 4,
            kind = FrameShardSourceKind.SEASON_EVENTS_CLAIMED,
            targetValue = 2,
            titleAr = "استلم جائزتين من الفعاليات الحية",
            titleEn = "Claim 2 Live Event rewards"
        ),
        FrameShardSource(
            claimId = "shard_cyber_lvl_45",
            frameId = AvatarFrameId.CYBER_PRISM,
            shards = 4,
            kind = FrameShardSourceKind.LEVEL_MILESTONE,
            targetValue = 45,
            titleAr = "بلوغ المرحلة ٤٥ في الأبراج المتوهجة",
            titleEn = "Reach Level 45 in Prism Towers"
        ),

        // COSMIC_VORTEX (16 required -> 6 + 5 + 5)
        FrameShardSource(
            claimId = "shard_cosmic_weekly_${seasonInfo.weekKey}_top10",
            frameId = AvatarFrameId.COSMIC_VORTEX,
            shards = 6,
            kind = FrameShardSourceKind.WEEKLY_RANK_TIER,
            targetValue = 10,
            titleAr = "التصنيف الأسبوعي (${seasonInfo.weekKey}): ضمن أفضل ١٠ لاعبين",
            titleEn = "Weekly Rank (${seasonInfo.weekKey}): Top 10 Players"
        ),
        FrameShardSource(
            claimId = "shard_cosmic_stars_120",
            frameId = AvatarFrameId.COSMIC_VORTEX,
            shards = 5,
            kind = FrameShardSourceKind.STARS_MILESTONE,
            targetValue = 120,
            titleAr = "اجمع ١٢٠ نجمة كونية",
            titleEn = "Collect 120 Cosmic Stars"
        ),
        FrameShardSource(
            claimId = "shard_cosmic_lvl_80",
            frameId = AvatarFrameId.COSMIC_VORTEX,
            shards = 5,
            kind = FrameShardSourceKind.LEVEL_MILESTONE,
            targetValue = 80,
            titleAr = "بلوغ المرحلة ٨٠ في السديم الملكي",
            titleEn = "Reach Level 80 in Royal Nebula"
        ),

        // GOLDEN_AMETHYST (18 required -> 6 + 6 + 6)
        FrameShardSource(
            claimId = "shard_amethyst_rescue_6",
            frameId = AvatarFrameId.GOLDEN_AMETHYST,
            shards = 6,
            kind = FrameShardSourceKind.NIGHTMARE_CLEAR,
            targetValue = 6,
            titleAr = "أنجز ٦ من مراحل إنقاذ الملك",
            titleEn = "Clear 6 King's Rescue stages"
        ),
        FrameShardSource(
            claimId = "shard_amethyst_monthly_${seasonInfo.monthKey}_top5",
            frameId = AvatarFrameId.GOLDEN_AMETHYST,
            shards = 6,
            kind = FrameShardSourceKind.MONTHLY_RANK_TIER,
            targetValue = 5,
            titleAr = "التصنيف الشهري (${seasonInfo.monthKey}): ضمن أفضل ٥ لاعبين",
            titleEn = "Monthly Rank (${seasonInfo.monthKey}): Top 5 Players"
        ),
        FrameShardSource(
            claimId = "shard_amethyst_lvl_100",
            frameId = AvatarFrameId.GOLDEN_AMETHYST,
            shards = 6,
            kind = FrameShardSourceKind.LEVEL_MILESTONE,
            targetValue = 100,
            titleAr = "بلوغ المرحلة ١٠٠ (عرش المملكة)",
            titleEn = "Reach Level 100 (Royal Throne)"
        )
    )

    fun currentSeasonInfo(nowUtc: ZonedDateTime = ZonedDateTime.now(ZoneOffset.UTC)): LeaderboardSeasonInfo {
        val date = nowUtc.toLocalDate()
        val weekFields = WeekFields.ISO
        val weekNum = date.get(weekFields.weekOfWeekBasedYear())
        val weekYear = date.get(weekFields.weekBasedYear())
        val weekKey = "%d-W%02d".format(weekYear, weekNum)
        val monthKey = "%d-%02d".format(date.year, date.monthValue)

        val nextMonday = date.with(TemporalAdjusters.next(DayOfWeek.MONDAY))
            .atStartOfDay(ZoneOffset.UTC)
        val weekHours = Duration.between(nowUtc, nextMonday).toHours().coerceAtLeast(1L)

        val nextMonthFirst = LocalDate.of(date.year, date.month, 1).plusMonths(1)
            .atStartOfDay(ZoneOffset.UTC)
        val monthDays = Duration.between(nowUtc, nextMonthFirst).toDays().coerceAtLeast(1L)

        return LeaderboardSeasonInfo(
            weekKey = weekKey,
            monthKey = monthKey,
            weekHoursRemaining = weekHours,
            monthDaysRemaining = monthDays,
            weeklyRuleAr = "يُحسب التصنيف الأسبوعي بالنجوم وأفضل النتائج ويُعاد ضبط المكافآت كل يوم اثنين ($weekHours ساعة متبقية). أعلى ٢٠ لاعباً يحصلون على شظايا كريستال جليدي غير مكررة.",
            weeklyRuleEn = "Weekly rank scores total stars & best scores and resets every Monday (${weekHours}h remaining). Top 20 players earn unique Ice Crystal frame shards.",
            monthlyRuleAr = "التصنيف الشهري يتوج أبطال الشهر الأول من كل شهر ($monthDays يوم متبقٍ). أعلى ١٠ لاعبين يحصلون على شظايا تنين اللهب النادرة.",
            monthlyRuleEn = "Monthly rank crowns champions on the 1st of each month (${monthDays}d remaining). Top 10 players earn rare Flame Dragon frame shards."
        )
    }

    fun frameStatus(frame: AvatarFrameDefinition, profile: PlayerProfile): FrameUnlockStatus {
        if (frame.id.name in profile.unlockedFrames) return FrameUnlockStatus.OWNED
        val shards = profile.frameShards[frame.id.name] ?: 0
        return when {
            shards >= frame.requiredShards -> FrameUnlockStatus.READY_TO_UNLOCK
            shards > 0 -> FrameUnlockStatus.COLLECTING
            else -> FrameUnlockStatus.LOCKED
        }
    }

    fun sourceProgressValue(
        source: FrameShardSource,
        profile: PlayerProfile,
        weeklyRank: Int?,
        monthlyRank: Int?
    ): Int = when (source.kind) {
        FrameShardSourceKind.STARS_MILESTONE -> profile.totalStars
        FrameShardSourceKind.LEVEL_MILESTONE -> profile.highestUnlockedLevel
        FrameShardSourceKind.NIGHTMARE_CLEAR -> profile.clearedNightmares.size
        FrameShardSourceKind.QUESTS_CLAIMED -> profile.claimedQuestIds.size
        FrameShardSourceKind.SEASON_EVENTS_CLAIMED -> profile.claimedEventIds.size
        FrameShardSourceKind.WEEKLY_RANK_TIER -> if (weeklyRank != null && weeklyRank <= source.targetValue) source.targetValue else 0
        FrameShardSourceKind.MONTHLY_RANK_TIER -> if (monthlyRank != null && monthlyRank <= source.targetValue) source.targetValue else 0
    }

    fun isSourceEligible(
        source: FrameShardSource,
        profile: PlayerProfile,
        weeklyRank: Int?,
        monthlyRank: Int?
    ): Boolean {
        if (source.claimId in profile.claimedFrameRewardIds) return false
        return when (source.kind) {
            FrameShardSourceKind.WEEKLY_RANK_TIER -> weeklyRank != null && weeklyRank in 1..source.targetValue
            FrameShardSourceKind.MONTHLY_RANK_TIER -> monthlyRank != null && monthlyRank in 1..source.targetValue
            else -> sourceProgressValue(source, profile, weeklyRank, monthlyRank) >= source.targetValue
        }
    }

    fun claimShardSource(
        profile: PlayerProfile,
        source: FrameShardSource,
        weeklyRank: Int?,
        monthlyRank: Int?
    ): Pair<PlayerProfile, Boolean> {
        if (!isSourceEligible(source, profile, weeklyRank, monthlyRank)) {
            return profile to false
        }
        val frameDef = FRAMES.firstOrNull { it.id == source.frameId } ?: return profile to false
        val currentShards = profile.frameShards[source.frameId.name] ?: 0
        val newShards = (currentShards + source.shards).coerceAtMost(frameDef.requiredShards * 2)
        val nextShardsMap = profile.frameShards.toMutableMap().apply {
            put(source.frameId.name, newShards)
        }
        val nextClaimed = (profile.claimedFrameRewardIds + source.claimId).distinct()
        val nextUnlocked = if (newShards >= frameDef.requiredShards && frameDef.id.name !in profile.unlockedFrames) {
            (profile.unlockedFrames + frameDef.id.name).distinct()
        } else {
            profile.unlockedFrames
        }
        val bonusXp = source.shards * 25
        return profile.copy(
            frameShards = nextShardsMap,
            claimedFrameRewardIds = nextClaimed,
            unlockedFrames = nextUnlocked,
            xp = profile.xp + bonusXp
        ) to true
    }

    fun unlockReadyFrame(profile: PlayerProfile, frameId: AvatarFrameId): Pair<PlayerProfile, Boolean> {
        val def = FRAMES.firstOrNull { it.id == frameId } ?: return profile to false
        if (frameId.name in profile.unlockedFrames) return profile to false
        val currentShards = profile.frameShards[frameId.name] ?: 0
        if (currentShards < def.requiredShards) return profile to false
        return profile.copy(
            unlockedFrames = (profile.unlockedFrames + frameId.name).distinct(),
            xp = profile.xp + 120
        ) to true
    }

    fun computeXpProgress(profile: PlayerProfile): XpProgressInfo {
        val computedBaseXp = profile.totalLevelsWon * 45 +
            profile.totalStars * 15 +
            profile.clearedNightmares.size * 80 +
            profile.claimedQuestIds.size * 35 +
            profile.claimedAchievementIds.size * 50 +
            (profile.totalPiecesMatched / 25)
        val totalXp = maxOf(profile.xp, computedBaseXp)

        var level = 1
        var remaining = totalXp
        while (true) {
            val need = 150 + (level - 1) * 65
            if (remaining < need || level >= 200) {
                val frac = (remaining.toFloat() / need.coerceAtLeast(1)).coerceIn(0f, 1f)
                val (tAr, tEn) = rankTitleForLevel(level)
                return XpProgressInfo(
                    level = level,
                    currentXpInLevel = remaining,
                    xpRequiredForNext = need,
                    totalXp = totalXp,
                    progressFraction = frac,
                    titleAr = tAr,
                    titleEn = tEn
                )
            }
            remaining -= need
            level++
        }
    }

    private fun rankTitleForLevel(level: Int): Pair<String, String> = when {
        level >= 40 -> "إمبراطور المملكة" to "Kingdom Emperor"
        level >= 25 -> "أمير الآثار" to "Prince of Relics"
        level >= 15 -> "قائد الحصون" to "Citadel Commander"
        level >= 8 -> "فارس القلعة" to "Royal Knight"
        level >= 3 -> "حارس البلاط" to "Court Guardian"
        else -> "مغامر المملكة" to "Kingdom Adventurer"
    }
}
