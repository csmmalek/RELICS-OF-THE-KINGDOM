package com.example.relics

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.relics.data.LevelCatalog
import com.example.relics.model.EditableLevelSpec
import com.example.relics.model.LevelGoal
import com.example.relics.model.LiveEvent
import com.example.relics.model.OtaPatchMode
import com.example.relics.model.PieceType
import com.example.relics.model.RemoteLevelSpec
import com.example.relics.model.RemoteLiveContentPayload
import com.example.relics.storage.GithubOtaService
import com.example.relics.storage.InternalUpdateParseResult
import com.example.relics.storage.LevelPackManager
import com.example.relics.storage.LocalPreferencesRepository
import kotlinx.serialization.encodeToString
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class IncrementalOtaAndInternalUpdateTest {

    private lateinit var service: GithubOtaService

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = LocalPreferencesRepository(context)
        service = GithubOtaService(context, prefs)
        LevelCatalog.setDynamicOtaOverlay(emptyList(), emptyList(), emptyList())
    }

    @Test
    fun incrementalMergePreservesBaseAndAddsOnlyDelta() {
        val base = RemoteLiveContentPayload(
            contentRevision = 3,
            levels = listOf(RemoteLevelSpec(number = 201, chapter = 11, nameAr = "المرحلة 201", nameEn = "Level 201")),
            events = listOf(
                LiveEvent(id = "evt_1", titleAr = "حدث 1", titleEn = "Event 1", targetCount = 3)
            )
        )
        val delta = RemoteLiveContentPayload(
            contentRevision = 4,
            patchMode = OtaPatchMode.INCREMENTAL,
            levels = listOf(RemoteLevelSpec(number = 202, chapter = 11, nameAr = "المرحلة 202", nameEn = "Level 202")),
            events = listOf(
                LiveEvent(id = "evt_2", titleAr = "حدث 2", titleEn = "Event 2", targetCount = 5)
            )
        )

        val diff = service.computeDiff(base, delta, payloadBytes = 512L)
        assertEquals(listOf(202), diff.addedLevelNumbers)
        assertEquals(listOf("evt_2"), diff.addedEventIds)
        assertTrue(diff.isIncrementalPatch)
        assertEquals(2, diff.totalChangedItems)

        val merged = service.mergePayloads(base, delta, forceIncrementalMerge = true)
        assertEquals(4, merged.contentRevision)
        assertEquals(listOf(201, 202), merged.levels.map { it.number })
        assertEquals(listOf("evt_1", "evt_2"), merged.events.map { it.id })
    }

    @Test
    fun internalUpdateParserSupportsSingleEditableLevelAndLiveManifest() {
        val singleSpec = EditableLevelSpec(
            number = 205,
            chapter = 11,
            nameAr = "مرحلة داخلية",
            nameEn = "Internal Stage",
            rows = 8,
            cols = 8,
            moves = 22,
            starThresholds = listOf(1200, 2200, 3500),
            goals = listOf(LevelGoal(pieceType = PieceType.ROYAL_SHIELD, targetCount = 12))
        )
        val singleJson = LevelPackManager.json.encodeToString(singleSpec)
        val singleRes = service.parseInternalUpdateFile(singleJson, currentPayload = null, fileName = "level_205.json", fileSizeBytes = singleJson.length.toLong())
        assertTrue(singleRes is InternalUpdateParseResult.Success)
        val stagedSingle = (singleRes as InternalUpdateParseResult.Success).staged
        assertEquals(listOf(205), stagedSingle.diff.addedLevelNumbers)
        assertEquals(1, stagedSingle.incomingPayload.editableLevels.size)

        // Applying editableLevels into LevelCatalog makes stage 205 playable immediately
        LevelCatalog.setDynamicOtaOverlay(
            stagedSingle.incomingPayload.levels,
            stagedSingle.incomingPayload.chapters,
            stagedSingle.incomingPayload.editableLevels
        )
        val loaded = LevelCatalog.levelCatalog.firstOrNull { it.number == 205 }
        assertNotNull(loaded)
        assertEquals(8, loaded!!.rows)

        // Empty or invalid JSON fails safely
        val invalidRes = service.parseInternalUpdateFile("{not valid json", null, "broken.json", 15L)
        assertTrue(invalidRes is InternalUpdateParseResult.Failure)
    }

    @Test
    fun standaloneFeaturedCampaignAndAiSchemaParseAndMergeCleanly() {
        val rawStandalone = """
            {
              "id": "ramadan_festival",
              "active": true,
              "badgeAr": "موسم خاص",
              "badgeEn": "Special Season",
              "titleAr": "ليالي المملكة الذهبية",
              "titleEn": "Golden Kingdom Nights",
              "subtitleAr": "اجمع النجوم وافتح الصناديق",
              "subtitleEn": "Gather stars and unlock vaults",
              "accentColorHex": "NOT_A_HEX",
              "secondaryColorHex": "#4CC9F0",
              "featuredLevelNumbers": [201],
              "tiers": [
                {
                  "id": "t1",
                  "titleAr": "اربح 3 مراحل",
                  "titleEn": "Win 3 Stages",
                  "goalKind": "WIN_LEVELS",
                  "targetCount": 3,
                  "rewardCoins": 800,
                  "rewardPowerUp": "SIEGE_BOMB",
                  "rewardPowerUpCount": 2
                }
              ]
            }
        """.trimIndent()

        val parsed = service.parseInternalUpdateFile(rawStandalone, currentPayload = null, fileName = "major_event.json", fileSizeBytes = 500L)
        assertTrue(parsed is InternalUpdateParseResult.Success)
        val staged = (parsed as InternalUpdateParseResult.Success).staged
        assertTrue(staged.diff.hasFeaturedCampaignChange)
        val fc = staged.incomingPayload.featuredCampaign
        assertNotNull(fc)
        // Invalid hex falls back safely to royal gold
        assertEquals("#F2C14E", fc!!.accentColorHex)
        assertEquals(1, fc.tiers.size)

        val baseWithLevels = RemoteLiveContentPayload(
            contentRevision = 2,
            levels = listOf(RemoteLevelSpec(number = 201, chapter = 11, nameAr = "٢٠١", nameEn = "201"))
        )
        val merged = service.mergePayloads(baseWithLevels, staged.incomingPayload, forceIncrementalMerge = true)
        assertEquals(listOf(201), merged.levels.map { it.number })
        assertEquals("ramadan_festival", merged.featuredCampaign?.id)

        val promptAr = GithubOtaService.buildAiUpdatePromptTemplate(com.example.relics.model.GameLanguage.AR, nextRevision = 5)
        assertTrue(promptAr.contains("featuredCampaign"))
        assertTrue(promptAr.contains("heroImageUrl"))
        assertTrue(promptAr.contains("\"contentRevision\": 5"))
    }

    @Test
    fun multiFeaturedCampaignsMergeIncrementallyAndSanitizeBannerUrls() {
        val rawFirst = """
            [
              {
                "id": "winter_citadel",
                "active": true,
                "badgeAr": "شتاء الملك",
                "badgeEn": "Royal Winter",
                "titleAr": "قلعة الجليد",
                "titleEn": "Ice Citadel",
                "heroImageUrl": "https://cdn.example.com/banners/ice_citadel.png",
                "accentColorHex": "#4CC9F0"
              },
              {
                "id": "insecure_banner_event",
                "active": true,
                "badgeAr": "تجربة",
                "badgeEn": "Test",
                "titleAr": "حدث رابط غير آمن",
                "titleEn": "Insecure URL Event",
                "heroImageUrl": "http://insecure.example.com/banner.jpg"
              }
            ]
        """.trimIndent()

        val firstRes = service.parseInternalUpdateFile(rawFirst, currentPayload = null, fileName = "events_pack.json", fileSizeBytes = 700L)
        assertTrue(firstRes is InternalUpdateParseResult.Success)
        val firstPayload = (firstRes as InternalUpdateParseResult.Success).staged.incomingPayload
        assertEquals(2, firstPayload.featuredCampaigns.size)
        assertEquals("https://cdn.example.com/banners/ice_citadel.png", firstPayload.featuredCampaigns[0].heroImageUrl)
        assertEquals(null, firstPayload.featuredCampaigns[1].heroImageUrl)

        val secondPatchJson = """
            {
              "contentRevision": 9,
              "patchMode": "INCREMENTAL",
              "featuredCampaigns": [
                {
                  "id": "desert_oasis",
                  "active": true,
                  "badgeAr": "واحة الكنوز",
                  "badgeEn": "Treasure Oasis",
                  "titleAr": "واحة الصحراء",
                  "titleEn": "Desert Oasis",
                  "heroImageUrl": "https://cdn.example.com/banners/oasis.webp",
                  "accentColorHex": "#F2C14E"
                }
              ]
            }
        """.trimIndent()

        val secondRes = service.parseInternalUpdateFile(secondPatchJson, currentPayload = firstPayload, fileName = "oasis_patch.json", fileSizeBytes = 500L)
        assertTrue(secondRes is InternalUpdateParseResult.Success)
        val secondStaged = (secondRes as InternalUpdateParseResult.Success).staged
        assertEquals(listOf("desert_oasis"), secondStaged.diff.addedCampaignIds)

        val merged = service.mergePayloads(firstPayload, secondStaged.incomingPayload, forceIncrementalMerge = true)
        assertEquals(listOf("winter_citadel", "insecure_banner_event", "desert_oasis"), merged.featuredCampaigns.map { it.id })
        assertEquals(9, merged.contentRevision)
    }
}
