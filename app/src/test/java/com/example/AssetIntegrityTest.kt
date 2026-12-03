package com.example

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
}
