package com.example

import com.example.relics.data.LevelCatalog
import com.example.relics.firebase.AuthHelper
import com.example.relics.i18n.GameStrings
import com.example.relics.i18n.StringsProvider
import com.example.relics.model.BoardShapeKind
import com.example.relics.model.GameLanguage
import com.example.relics.model.GravityDirection
import com.example.relics.model.NightmareScenario
import com.example.relics.model.ObstacleGoalKind
import com.example.relics.model.RelicBuffType
import com.example.relics.model.RemoteLiveContentPayload
import com.example.relics.storage.LevelPackManager
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.awt.Font
import java.io.File
import javax.imageio.ImageIO

class AssetIntegrityTest {

    @Test
    fun rasterDrawablesResideInNodpiAndFitTextureLimits() {
        val resDir = listOf(
            File("src/main/res"),
            File("app/src/main/res")
        ).firstOrNull { it.exists() } ?: error("Could not locate res directory")

        // Density-qualified mdpi res/drawable/ must NOT contain raster bitmaps (prevents 4x OOM/texture crash on xxxhdpi phones).
        val baseDrawables = File(resDir, "drawable").listFiles().orEmpty()
        val unexpectedRasters = baseDrawables.filter {
            it.extension.lowercase() in setOf("jpg", "jpeg", "png", "webp")
        }
        assertTrue(
            "Move raster images out of res/drawable into res/drawable-nodpi: ${unexpectedRasters.map { it.name }}",
            unexpectedRasters.isEmpty()
        )

        val nodpiDir = File(resDir, "drawable-nodpi")
        val nodpiRasters = nodpiDir.listFiles().orEmpty().filter {
            it.extension.lowercase() in setOf("jpg", "jpeg", "png", "webp")
        }
        assertTrue("Expected raster drawables inside drawable-nodpi", nodpiRasters.isNotEmpty())

        nodpiRasters.forEach { file ->
            val (w, h) = readImageSize(file)
            assertTrue("Unreadable image ${file.name}", w > 0 && h > 0)
            assertTrue("Image ${file.name} exceeds safe 2048px dimension (${w}x${h})", w <= 2048 && h <= 2048)
        }
    }

    /** ImageIO لا يقرأ WebP، فنقرأ أبعاده من رأس الملف مباشرة. */
    private fun readImageSize(file: File): Pair<Int, Int> {
        if (file.extension.lowercase() != "webp") {
            val img = ImageIO.read(file)
            return (img?.width ?: -1) to (img?.height ?: -1)
        }
        val b = file.inputStream().use { it.readNBytes(32) }
        if (b.size < 30 || String(b, 0, 4) != "RIFF" || String(b, 8, 4) != "WEBP") return -1 to -1
        fun u(i: Int) = b[i].toInt() and 0xFF
        return when (String(b, 12, 4)) {
            "VP8 " -> ((u(26) or (u(27) shl 8)) and 0x3FFF) to ((u(28) or (u(29) shl 8)) and 0x3FFF)
            "VP8L" -> (1 + (((u(22) and 0x3F) shl 8) or u(21))) to
                (1 + (((u(24) and 0x0F) shl 10) or (u(23) shl 2) or ((u(22) and 0xC0) shr 6)))
            "VP8X" -> (1 + (u(24) or (u(25) shl 8) or (u(26) shl 16))) to
                (1 + (u(27) or (u(28) shl 8) or (u(29) shl 16)))
            else -> -1 to -1
        }
    }

    @Test
    fun bundledFontsAreValidTrueTypeFiles() {
        val resDir = listOf(
            File("src/main/res"),
            File("app/src/main/res")
        ).firstOrNull { it.exists() } ?: error("Could not locate res directory")

        val fontsDir = File(resDir, "font")
        val fontFiles = fontsDir.listFiles().orEmpty().filter { it.extension.lowercase() == "ttf" }
        assertTrue("Expected bundled .ttf fonts", fontFiles.isNotEmpty())
        fontFiles.forEach { file ->
            val awtFont = Font.createFont(Font.TRUETYPE_FONT, file)
            assertTrue("Font ${file.name} has no glyphs", awtFont.numGlyphs > 0)
        }
    }

    @Test
    fun bundledLiveContentAssetIsValidJson() {
        val jsonFile = listOf(
            File("src/main/assets/live-content.json"),
            File("app/src/main/assets/live-content.json")
        ).firstOrNull { it.exists() } ?: error("Could not locate live-content.json")

        val parsed = LevelPackManager.json
            .decodeFromString<RemoteLiveContentPayload>(jsonFile.readText())
        assertTrue(parsed.schemaVersion >= 1)
        assertTrue(parsed.levels.isNotEmpty())
    }

    @Test
    fun campaignLevelsHaveValidDimensionsAndGoals() {
        val levels = LevelCatalog.levelCatalog
        assertTrue("Expected at least 200 campaign levels", levels.size >= 200)
        levels.forEach { lv ->
            assertTrue("Invalid rows/cols at level ${lv.number}", lv.rows in 6..9 && lv.cols in 6..9)
            assertTrue("CellMask mismatch at level ${lv.number}", lv.cellMask.size == lv.rows && lv.cellMask.all { it.size == lv.cols })
            assertTrue("Missing goals at level ${lv.number}", lv.goals.isNotEmpty())
        }
    }

    @Test
    fun authHelperSafelyHandlesUninitializedFirebase() = kotlinx.coroutines.runBlocking {
        org.junit.Assert.assertFalse(AuthHelper.isFirebaseConfigured())
        org.junit.Assert.assertNull(AuthHelper.safeCurrentUser())
        val res = AuthHelper.signInWithEmail("test@example.com", "123456", false)
        org.junit.Assert.assertEquals(
            com.example.relics.firebase.AuthFailure.NOT_CONFIGURED,
            (res as? AuthHelper.SignInResult.Failure)?.reason
        )
    }

    @Test
    fun stringsProviderInitializesBothLocalesWithCompleteTranslations() {
        listOf(GameLanguage.AR, GameLanguage.EN).forEach { lang ->
            val strings = StringsProvider.stringsFor(lang)
            assertTrue("Expected 10 chapter names for $lang", strings.chapterNames.size == 10)
            assertTrue(strings.relicNames.isNotEmpty() && strings.relicNames.values.all { it.isNotBlank() })
            assertTrue(strings.questTitles.isNotEmpty() && strings.questTitles.values.all { it.isNotBlank() })
            assertTrue(strings.achievementTitles.isNotEmpty() && strings.achievementTitles.values.all { it.isNotBlank() })
            assertTrue(strings.avatarNames.size == 10 && strings.avatarNames.values.all { it.isNotBlank() })
            assertTrue(strings.avatarUnlockHints.size == 10 && strings.avatarUnlockHints.values.all { it.isNotBlank() })

            // Verify every String getter on GameStrings is non-blank
            GameStrings::class.java.methods
                .filter { it.parameterCount == 0 && it.returnType == String::class.java && it.name.startsWith("get") }
                .forEach { method ->
                    val value = method.invoke(strings) as? String
                    assertTrue("Blank string property ${method.name} in $lang", !value.isNullOrBlank())
                }

            for (lv in 1..200) {
                assertTrue("Blank levelName($lv) in $lang", strings.levelName(lv).isNotBlank())
                assertTrue("Blank levelPrefix($lv) in $lang", strings.levelPrefix(lv).isNotBlank())
            }
            BoardShapeKind.entries.forEach { assertTrue(strings.shapeName(it).isNotBlank()) }
            GravityDirection.entries.forEach { assertTrue(strings.gravityName(it).isNotBlank()) }
            NightmareScenario.entries.forEach {
                assertTrue(strings.nightmareTitle(it).isNotBlank())
                assertTrue(strings.nightmareDesc(it).isNotBlank())
            }
            ObstacleGoalKind.entries.forEach { assertTrue(strings.obstacleGoalLabel(it).isNotBlank()) }
            RelicBuffType.entries.forEach { assertTrue(strings.relicBuffText(it, 2).isNotBlank()) }
        }
    }

    @Test
    fun assetKitVectorDrawablesExistAndMapAllEnums() {
        val resDir = listOf(
            File("src/main/res"),
            File("app/src/main/res")
        ).firstOrNull { it.exists() } ?: error("Could not locate res directory")

        val expectedKitXmls = listOf(
            "kit_piece_emerald_relic.xml",
            "kit_piece_ruby_relic.xml",
            "kit_piece_sapphire_relic.xml",
            "kit_piece_amethyst_relic.xml",
            "kit_piece_sun_medallion.xml",
            "kit_piece_frost_crystal.xml",
            "kit_piece_arcane_orb.xml",
            "kit_special_royal_bomb.xml",
            "kit_special_lightning_relic.xml",
            "kit_special_rainbow_orb.xml",
            "kit_special_frost_blast.xml",
            "kit_special_arcane_cross.xml",
            "kit_special_fire_storm.xml",
            "kit_btn_gold.xml",
            "kit_btn_green.xml",
            "kit_btn_blue.xml",
            "kit_btn_purple.xml",
            "kit_btn_red.xml",
            "kit_ic_crown.xml",
            "kit_ic_chest.xml",
            "kit_ic_gift.xml",
            "kit_ic_lock.xml",
            "kit_ic_settings.xml",
            "kit_ic_sound.xml",
            "kit_ic_star.xml",
            "kit_ic_trophy.xml",
            "kit_frame_royal_gold.xml",
            "kit_frame_arcane_purple.xml",
            "kit_frame_frozen_crystal.xml",
            "kit_frame_nature_blossom.xml",
            "kit_frame_inferno_dragon.xml"
        )
        val drawableDir = File(resDir, "drawable")
        expectedKitXmls.forEach { fileName ->
            val file = File(drawableDir, fileName)
            assertTrue("Missing asset kit VectorDrawable $fileName", file.exists() && file.length() > 100L)
        }

        // Verify enum mappings resolve to distinct non-zero drawable IDs
        val pieceIds = com.example.relics.model.PieceType.ALL.map {
            com.example.relics.ui.components.pieceDrawableRes(it)
        }.toSet()
        assertTrue(pieceIds.size == com.example.relics.model.PieceType.ALL.size)

        val powerUpIds = com.example.relics.model.PowerUpType.ALL.map {
            com.example.relics.ui.components.powerUpDrawableRes(it)
        }.toSet()
        assertTrue(powerUpIds.size == com.example.relics.model.PowerUpType.ALL.size)

        val frameIds = com.example.relics.model.AvatarFrameId.entries.map {
            com.example.relics.ui.components.avatarFrameDrawableRes(it)
        }.toSet()
        assertTrue(frameIds.size == com.example.relics.model.AvatarFrameId.entries.size)
    }

    @Test
    fun sculptedSpritesAndRealWavAudioAreValid() {
        val resDir = listOf(
            File("src/main/res"),
            File("app/src/main/res")
        ).firstOrNull { it.exists() } ?: error("Could not locate res directory")

        val nodpiDir = File(resDir, "drawable-nodpi")
        val expected3dSprites = listOf(
            "img_launcher_king.png",
            "piece3d_ruby_hex.png",
            "piece3d_sapphire_drop.png",
            "piece3d_emerald_diamond.png",
            "piece3d_gold_coin.png",
            "piece3d_amethyst_star.png",
            "piece3d_cyan_oval.png",
            "sp3d_sapphire_hammer.png",
            "sp3d_crown_bomb.png",
            "sp3d_rocket_h.png",
            "sp3d_rocket_v.png",
            "sp3d_rainbow_orb.png",
            "sp3d_royal_crown.png",
            "obj_portal_arch.png",
            "obj_chest_gold.png",
            "obj_chest_purple.png",
            "obj_obs_crate_wood.png",
            "obj_obs_crate_steel.png",
            "obj_obs_stone_block.png",
            "obj_obs_ice_cube.png",
            "obj_obs_lock_chain.png"
        )
        expected3dSprites.forEach { fileName ->
            val file = File(nodpiDir, fileName)
            assertTrue("Missing 3D sprite $fileName", file.exists() && file.length() > 500L)
        }

        val rawDir = File(resDir, "raw")
        val expectedWavs = listOf(
            "music_royal_kingdom.wav",
            "sfx_bomb.wav",
            "sfx_cascade_combo.wav",
            "sfx_crate_break.wav",
            "sfx_defeat.wav",
            "sfx_hammer.wav",
            "sfx_ice_break.wav",
            "sfx_invalid_swap.wav",
            "sfx_level_select.wav",
            "sfx_lightning.wav",
            "sfx_match_3.wav",
            "sfx_match_4.wav",
            "sfx_match_5.wav",
            "sfx_panel_close.wav",
            "sfx_panel_open.wav",
            "sfx_piece_land.wav",
            "sfx_piece_select.wav",
            "sfx_reward.wav",
            "sfx_seal.wav",
            "sfx_settings_toggle.wav",
            "sfx_ui_click.wav",
            "sfx_ui_press.wav",
            "sfx_valid_swap.wav",
            "sfx_victory.wav"
        )
        expectedWavs.forEach { wavName ->
            val file = File(rawDir, wavName)
            assertTrue("Missing audio file $wavName", file.exists() && file.length() > 500L)
            val header = ByteArray(12)
            file.inputStream().use { input ->
                val read = input.read(header)
                assertTrue("Short header in $wavName", read == 12)
            }
            val riff = String(header, 0, 4, Charsets.US_ASCII)
            val wave = String(header, 8, 4, Charsets.US_ASCII)
            assertTrue("Invalid WAV header in $wavName ($riff/$wave)", riff == "RIFF" && wave == "WAVE")
        }
    }
}


