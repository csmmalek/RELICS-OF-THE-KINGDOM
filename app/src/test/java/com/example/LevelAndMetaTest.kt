package com.example

import com.example.data.LevelCatalog
import com.example.data.MetaCatalog
import com.example.data.MetaProgression
import com.example.i18n.GameLanguage
import com.example.i18n.stringsFor
import com.example.model.NightmareScenario
import com.example.model.PlayerProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LevelAndMetaTest {

    @Test
    fun thirtyLevelsHaveNonRepeatingConsecutiveShapesAndAllEightNightmares() {
        val levels = LevelCatalog.levels
        assertEquals(30, levels.size)

        for (i in 1 until levels.size) {
            assertNotEquals(
                "Consecutive levels ${levels[i - 1].number} and ${levels[i].number} share shape",
                levels[i - 1].shapeKind,
                levels[i].shapeKind
            )
        }

        val presentNightmares = levels.mapNotNull { it.nightmareScenario }.toSet()
        assertEquals(NightmareScenario.entries.toSet(), presentNightmares)

        levels.forEach { lvl ->
            assertEquals(lvl.rows, lvl.cellMask.size)
            assertTrue(lvl.cellMask.all { it.size == lvl.cols })
            assertTrue(lvl.goals.isNotEmpty())
            assertTrue(lvl.moves > 0)
            if (lvl.isNightmare) {
                assertTrue((lvl.timeLimitSeconds ?: 0) > 0)
            }
        }
    }

    @Test
    fun arabicAndEnglishStringsCoverAllLevelsRelicsQuestsAndNightmares() {
        listOf(GameLanguage.ARABIC, GameLanguage.ENGLISH).forEach { lang ->
            val s = stringsFor(lang)
            for (n in 1..30) {
                assertTrue(s.levelName(n).isNotBlank())
            }
            MetaCatalog.relics.forEach { r ->
                assertTrue("Missing relic name for ${r.id}", !s.relicNames[r.id].isNullOrBlank())
            }
            MetaCatalog.quests.forEach { q ->
                assertTrue("Missing quest title for ${q.id}", !s.questTitles[q.id].isNullOrBlank())
            }
            MetaCatalog.achievements.forEach { a ->
                assertTrue("Missing achievement title for ${a.id}", !s.achievementTitles[a.id].isNullOrBlank())
            }
            NightmareScenario.entries.forEach { sc ->
                assertTrue(s.nightmareTitle(sc).isNotBlank())
                assertTrue(s.nightmareDesc(sc).isNotBlank())
            }
        }
    }

    @Test
    fun relicBuffsAndMetaProgressionComputeAccurately() {
        val profile = PlayerProfile(
            highestUnlockedLevel = 12,
            levelStars = mapOf(1 to 3, 2 to 3, 3 to 3, 4 to 3, 5 to 3),
            clearedNightmares = setOf(NightmareScenario.BURNING_CASTLE, NightmareScenario.RISING_WATER),
            relicLevels = mapOf("relic_crown_regent" to 3, "relic_frost_chalice" to 2),
            equippedRelicIds = listOf("relic_crown_regent", "relic_frost_chalice"),
            totalPiecesMatched = 90,
            lastDailyClaimEpochDay = 100L
        )
        val buffs = MetaProgression.computeEquippedBuffs(profile)
        assertEquals(2, buffs.extraMoves) // frost chalice Lv2 -> 1 + 1 = 2
        assertEquals(30, buffs.scoreBoostPercent) // crown regent Lv3 -> 10 + 20 = 30
        assertTrue(MetaProgression.isQuestClaimable(profile, MetaCatalog.quests.first()))
        assertTrue(MetaProgression.isDailyRewardReady(profile, 101L))
    }
}
