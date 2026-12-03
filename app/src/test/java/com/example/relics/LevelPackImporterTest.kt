package com.example.relics

import com.example.relics.model.EditableLevelSpec
import com.example.relics.model.LevelGoal
import com.example.relics.model.LevelPackEntryMeta
import com.example.relics.model.LevelPackManifest
import com.example.relics.model.LocalLevelOverlaySnapshot
import com.example.relics.model.PieceType
import com.example.relics.storage.LevelPackManager
import com.example.relics.storage.LocalLevelOverlayStore
import com.example.relics.storage.ZipStageResult
import kotlinx.serialization.encodeToString
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class LevelPackImporterTest {

    private fun buildZipBytes(entries: List<Pair<String, ByteArray>>): ByteArray {
        val baos = ByteArrayOutputStream()
        ZipOutputStream(baos).use { zos ->
            entries.forEach { (name, data) ->
                zos.putNextEntry(ZipEntry(name))
                zos.write(data)
                zos.closeEntry()
            }
        }
        return baos.toByteArray()
    }

    @Test
    fun zipSlipTraversalIsRejected() {
        assertTrue(LevelPackManager.isUnsafePath("../evil.json"))
        assertTrue(LevelPackManager.isUnsafePath("levels/../../evil.json"))
        assertTrue(LevelPackManager.isUnsafePath("/etc/passwd"))

        val zipBytes = buildZipBytes(listOf("../evil.json" to "{}".toByteArray()))
        val result = LevelPackManager.parseAndStageZip(
            zipInputStream = ByteArrayInputStream(zipBytes),
            zipSizeBytes = zipBytes.size.toLong(),
            currentGameVersion = "1.0.0",
            existingLevelNumbers = emptySet()
        )
        assertTrue(result is ZipStageResult.Failure)
        assertTrue((result as ZipStageResult.Failure).reasonEn.contains("Zip Slip"))
    }

    @Test
    fun forbiddenExecutableExtensionIsRejected() {
        val zipBytes = buildZipBytes(listOf("classes.dex" to byteArrayOf(1, 2, 3)))
        val result = LevelPackManager.parseAndStageZip(
            zipInputStream = ByteArrayInputStream(zipBytes),
            zipSizeBytes = zipBytes.size.toLong(),
            currentGameVersion = "1.0.0",
            existingLevelNumbers = emptySet()
        )
        assertTrue(result is ZipStageResult.Failure)
        assertTrue((result as ZipStageResult.Failure).reasonEn.contains("forbidden executable"))
    }

    @Test
    fun validPackStagesVerifiesSha256PublishesAndRollsBack() {
        val levelSpec = EditableLevelSpec(
            number = 250,
            chapter = 10,
            nameAr = "حزمة الإمبراطور",
            nameEn = "Emperor Pack",
            rows = 7,
            cols = 7,
            moves = 20,
            starThresholds = listOf(1500, 2500, 4000),
            goals = listOf(LevelGoal(pieceType = PieceType.ROYAL_SHIELD, targetCount = 15))
        )
        val levelJsonBytes = LevelPackManager.json.encodeToString(levelSpec).toByteArray(Charsets.UTF_8)
        val levelSha = LevelPackManager.sha256Hex(levelJsonBytes)

        val manifest = LevelPackManifest(
            packId = "pack_emperor_250",
            name = "Emperor Pack",
            nameAr = "حزمة الإمبراطور",
            version = "1.0.0",
            minGameVersion = "1.0.0",
            levelCount = 1,
            levels = listOf(LevelPackEntryMeta(file = "levels/250.json", levelNumber = 250, sha256 = levelSha)),
            checksums = mapOf("levels/250.json" to levelSha)
        )
        val manifestBytes = LevelPackManager.json.encodeToString(manifest).toByteArray(Charsets.UTF_8)

        val validZip = buildZipBytes(
            listOf(
                "manifest.json" to manifestBytes,
                "levels/250.json" to levelJsonBytes
            )
        )

        val stagedRes = LevelPackManager.parseAndStageZip(
            zipInputStream = ByteArrayInputStream(validZip),
            zipSizeBytes = validZip.size.toLong(),
            currentGameVersion = "1.0.0",
            existingLevelNumbers = setOf(1, 2, 250)
        )
        assertTrue(stagedRes is ZipStageResult.Success)
        val staged = (stagedRes as ZipStageResult.Success).stagedPack
        assertEquals(listOf(250), staged.conflictingLevelNumbers)
        assertEquals(1, staged.compiledLevels.size)

        // Atomic publish with overwrite = true
        val initialSnapshot = LocalLevelOverlaySnapshot()
        val published = LocalLevelOverlayStore.applyAtomicPublish(
            current = initialSnapshot,
            staged = staged,
            selectedLevelNumbers = null,
            overwriteConflicts = true
        )
        assertEquals(1, published.customLevels.size)
        assertEquals(1, published.packHistory.size)
        assertNotNull(published.previousCustomLevels)

        // 1-Tap rollback restores empty initial snapshot
        val rolledBack = LocalLevelOverlayStore.rollbackPreviousSnapshot(published)
        assertNotNull(rolledBack)
        assertEquals(0, rolledBack!!.customLevels.size)
        assertEquals(0, rolledBack.packHistory.size)
        assertNull(rolledBack.previousCustomLevels)

        // Tampered checksum is rejected
        val badManifest = manifest.copy(checksums = mapOf("levels/250.json" to "0000deadbeef"))
        val tamperedZip = buildZipBytes(
            listOf(
                "manifest.json" to LevelPackManager.json.encodeToString(badManifest).toByteArray(),
                "levels/250.json" to levelJsonBytes
            )
        )
        val tamperedRes = LevelPackManager.parseAndStageZip(
            zipInputStream = ByteArrayInputStream(tamperedZip),
            zipSizeBytes = tamperedZip.size.toLong(),
            currentGameVersion = "1.0.0",
            existingLevelNumbers = emptySet()
        )
        assertTrue(tamperedRes is ZipStageResult.Failure)
    }
}
