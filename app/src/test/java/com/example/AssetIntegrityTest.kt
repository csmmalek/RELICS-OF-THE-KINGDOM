package com.example

import com.example.relics.data.LevelCatalog
import com.example.relics.firebase.AuthHelper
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
            val img = ImageIO.read(file)
            val w = img?.width ?: -1
            val h = img?.height ?: -1
            assertTrue("Unreadable image ${file.name}", w > 0 && h > 0)
            assertTrue("Image ${file.name} exceeds safe 2048px dimension (${w}x${h})", w <= 2048 && h <= 2048)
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
    fun authHelperSafelyHandlesUninitializedFirebase() {
        assertFalse(AuthHelper.isFirebaseConfigured())
        assertNull(AuthHelper.safeCurrentUser())
    }
}
