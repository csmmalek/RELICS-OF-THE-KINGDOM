package com.example.relics

import com.example.relics.data.AvatarCatalog
import com.example.relics.data.AvatarFrameCatalog
import com.example.relics.model.AvatarFrameId
import com.example.relics.model.FrameShardSourceKind
import com.example.relics.model.FrameUnlockStatus
import com.example.relics.model.NightmareScenario
import com.example.relics.model.PlayerProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AvatarFrameProgressionTest {

    @Test
    fun framesCatalogHasTenNonBuyableFrames() {
        assertEquals(10, AvatarFrameCatalog.FRAMES.size)
        assertEquals(10, AvatarFrameCatalog.FRAMES.map { it.id }.toSet().size)
        assertTrue(AvatarFrameCatalog.FRAMES.all { it.nonBuyable })
        AvatarFrameId.ALL.forEach { fid ->
            val sources = AvatarFrameCatalog.getShardSources().filter { it.frameId == fid }
            assertTrue("Missing shard sources for $fid", sources.isNotEmpty())
        }
    }

    @Test
    fun avatarCatalogHasTenDistinctPortraitsWithProgressiveUnlocks() {
        assertEquals(10, AvatarCatalog.AVATARS.size)
        assertEquals(10, AvatarCatalog.AVATARS.map { it.id }.toSet().size)

        val starter = PlayerProfile()
        assertTrue(AvatarCatalog.isAvatarUnlocked(AvatarCatalog.avatarById("avatar_prince"), starter))
        assertFalse(AvatarCatalog.isAvatarUnlocked(AvatarCatalog.avatarById("avatar_knight"), starter))

        val midPlayer = starter.copy(
            highestUnlockedLevel = 15,
            levelStars = mapOf(1 to 3, 2 to 3, 3 to 3, 4 to 3, 5 to 3, 6 to 3, 7 to 3, 8 to 3, 9 to 2),
            clearedNightmares = listOf(NightmareScenario.BURNING_CASTLE)
        )
        assertTrue(AvatarCatalog.isAvatarUnlocked(AvatarCatalog.avatarById("avatar_queen"), midPlayer))
        assertTrue(AvatarCatalog.isAvatarUnlocked(AvatarCatalog.avatarById("avatar_knight"), midPlayer))
        assertTrue(AvatarCatalog.isAvatarUnlocked(AvatarCatalog.avatarById("avatar_sorceress"), midPlayer))
        assertTrue(AvatarCatalog.isAvatarUnlocked(AvatarCatalog.avatarById("avatar_guardian"), midPlayer))
    }

    @Test
    fun claimingShardsIsIdempotentAndUnlocksFrameAtThreshold() {
        var profile = PlayerProfile(
            highestUnlockedLevel = 20,
            levelStars = (1..15).associateWith { 3 }, // 45 stars total
            xp = 0
        )
        val goldSources = AvatarFrameCatalog.getShardSources()
            .filter { it.frameId == AvatarFrameId.GOLD_CROWN }
        assertEquals(3, goldSources.size)

        // Claim first 2 sources (3 + 3 = 6 shards < 10 required)
        val (p1, ok1) = AvatarFrameCatalog.claimShardSource(profile, goldSources[0], null, null)
        assertTrue(ok1)
        profile = p1
        assertEquals(3, profile.frameShards[AvatarFrameId.GOLD_CROWN.name])
        assertEquals(FrameUnlockStatus.COLLECTING, AvatarFrameCatalog.frameStatus(AvatarFrameCatalog.frameById("GOLD_CROWN")!!, profile))

        // Idempotent duplicate claim must fail cleanly
        val (pDup, okDup) = AvatarFrameCatalog.claimShardSource(profile, goldSources[0], null, null)
        assertFalse(okDup)
        assertEquals(3, pDup.frameShards[AvatarFrameId.GOLD_CROWN.name])

        val (p2, ok2) = AvatarFrameCatalog.claimShardSource(profile, goldSources[1], null, null)
        assertTrue(ok2)
        profile = p2
        assertEquals(6, profile.frameShards[AvatarFrameId.GOLD_CROWN.name])

        // Claim final source (+4 = 10 shards) -> unlocks frame automatically
        val (p3, ok3) = AvatarFrameCatalog.claimShardSource(profile, goldSources[2], null, null)
        assertTrue(ok3)
        profile = p3
        assertEquals(10, profile.frameShards[AvatarFrameId.GOLD_CROWN.name])
        assertTrue(AvatarFrameId.GOLD_CROWN.name in profile.unlockedFrames)
        assertEquals(FrameUnlockStatus.OWNED, AvatarFrameCatalog.frameStatus(AvatarFrameCatalog.frameById("GOLD_CROWN")!!, profile))
    }

    @Test
    fun weeklyAndMonthlyRankTierSourcesRespectRankBounds() {
        val sources = AvatarFrameCatalog.getShardSources()
        val weekly = sources.first { it.kind == FrameShardSourceKind.WEEKLY_RANK_TIER }
        val monthly = sources.first { it.kind == FrameShardSourceKind.MONTHLY_RANK_TIER }

        val profile = PlayerProfile()
        assertFalse(AvatarFrameCatalog.isSourceEligible(weekly, profile, weeklyRank = 25, monthlyRank = null))
        assertTrue(AvatarFrameCatalog.isSourceEligible(weekly, profile, weeklyRank = 12, monthlyRank = null))

        assertFalse(AvatarFrameCatalog.isSourceEligible(monthly, profile, weeklyRank = null, monthlyRank = 15))
        assertTrue(AvatarFrameCatalog.isSourceEligible(monthly, profile, weeklyRank = null, monthlyRank = 3))
    }

    @Test
    fun unlockReadyFrameWorksAndXpLevelingAdvances() {
        val readyProfile = PlayerProfile(
            frameShards = mapOf(AvatarFrameId.NATURE_BLOSSOM.name to 10),
            totalLevelsWon = 10,
            levelStars = (1..10).associateWith { 3 }
        )
        assertEquals(
            FrameUnlockStatus.READY_TO_UNLOCK,
            AvatarFrameCatalog.frameStatus(AvatarFrameCatalog.frameById("NATURE_BLOSSOM")!!, readyProfile)
        )
        val (unlocked, ok) = AvatarFrameCatalog.unlockReadyFrame(readyProfile, AvatarFrameId.NATURE_BLOSSOM)
        assertTrue(ok)
        assertTrue(AvatarFrameId.NATURE_BLOSSOM.name in unlocked.unlockedFrames)

        val xpInfo = AvatarFrameCatalog.computeXpProgress(unlocked)
        assertTrue(xpInfo.level >= 3)
        assertTrue(xpInfo.totalXp > 0)
        assertTrue(xpInfo.progressFraction in 0f..1f)
    }
}
