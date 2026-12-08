package com.example.relics.storage

import com.example.relics.data.BoardMasks
import com.example.relics.data.LevelCatalog
import com.example.relics.model.BoardShapeKind
import com.example.relics.model.EditableLevelSpec
import com.example.relics.model.GridCoord
import com.example.relics.model.LevelDefinition
import com.example.relics.model.LevelGoal
import com.example.relics.model.LevelPackManifest
import com.example.relics.model.LevelValidationResult
import com.example.relics.model.ObstacleGoalKind
import com.example.relics.model.ObstacleType
import com.example.relics.model.PieceType
import com.example.relics.model.PublishedLevelPackRecord
import com.example.relics.model.StagedLevelPack
import com.example.relics.model.compareSemver
import com.example.relics.model.coordKey
import com.example.relics.model.parseCoordKey
import kotlinx.serialization.json.Json
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.security.MessageDigest
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import kotlin.math.max
import kotlin.math.min

object LevelValidator {

    fun resolveCellMask(spec: EditableLevelSpec): List<List<Boolean>> {
        val rows = spec.rows.coerceIn(6, 9)
        val cols = spec.cols.coerceIn(6, 9)
        val raw = spec.cellMask
        if (raw != null && raw.size == rows && raw.all { it.size == cols }) {
            return raw
        }
        return LevelCatalog.maskForShape(spec.shapeKind, rows, cols)
    }

    fun toLevelDefinition(spec: EditableLevelSpec): LevelDefinition {
        val rows = spec.rows.coerceIn(6, 9)
        val cols = spec.cols.coerceIn(6, 9)
        val mask = resolveCellMask(spec)
        val s1 = spec.starThresholds.getOrNull(0)?.coerceAtLeast(100) ?: 1500
        val s2 = spec.starThresholds.getOrNull(1)?.coerceAtLeast(s1 + 100) ?: (s1 + 900)
        val s3 = spec.starThresholds.getOrNull(2)?.coerceAtLeast(s2 + 100) ?: (s2 + 1200)
        return LevelDefinition(
            number = max(1, spec.number),
            chapter = max(1, spec.chapter),
            rows = rows,
            cols = cols,
            shapeKind = spec.shapeKind,
            cellMask = mask,
            gravityDirection = spec.gravityDirection,
            portals = spec.portals,
            chestDropCoords = spec.chestDropCoords,
            initialChestCoords = spec.initialChestCoords,
            initialObstacles = spec.initialObstacles,
            moves = spec.moves.coerceIn(5, 60),
            timeLimitSeconds = spec.timeLimitSeconds,
            nightmareScenario = spec.nightmareScenario,
            starThresholds = Triple(s1, s2, s3),
            goals = spec.goals
                .map { g ->
                    g.pieceType?.let { pt ->
                        val activeType = when (pt) {
                            PieceType.BATTLE_AXE -> PieceType.ROYAL_BANNER
                            PieceType.MAGIC_POTION -> PieceType.ENERGY_FLAME
                            else -> pt
                        }
                        g.copy(pieceType = activeType)
                    } ?: g
                }
                .ifEmpty { listOf(LevelGoal(obstacleKind = ObstacleGoalKind.SCORE, targetCount = s1)) },
            coinReward = spec.coinReward.coerceIn(10, 50_000),
            startingSpecials = spec.startingSpecials.coerceIn(0, 8),
            isTreasureRush = spec.isTreasureRush,
            isBossStage = spec.isBossStage
        )
    }

    fun fromLevelDefinition(
        level: LevelDefinition,
        nameAr: String = "",
        nameEn: String = ""
    ): EditableLevelSpec = EditableLevelSpec(
        number = level.number,
        chapter = level.chapter,
        nameAr = nameAr,
        nameEn = nameEn,
        rows = level.rows,
        cols = level.cols,
        shapeKind = level.shapeKind,
        cellMask = level.cellMask,
        gravityDirection = level.gravityDirection,
        portals = level.portals,
        chestDropCoords = level.chestDropCoords,
        initialChestCoords = level.initialChestCoords,
        initialObstacles = level.initialObstacles,
        moves = level.moves,
        timeLimitSeconds = level.timeLimitSeconds,
        nightmareScenario = level.nightmareScenario,
        starThresholds = listOf(level.starThresholds.first, level.starThresholds.second, level.starThresholds.third),
        goals = level.goals,
        coinReward = level.coinReward,
        startingSpecials = level.startingSpecials,
        isTreasureRush = level.isTreasureRush,
        isBossStage = level.isBossStage
    )

    fun validate(spec: EditableLevelSpec): LevelValidationResult {
        val errorsAr = mutableListOf<String>()
        val errorsEn = mutableListOf<String>()
        val warningsAr = mutableListOf<String>()
        val warningsEn = mutableListOf<String>()

        fun addError(ar: String, en: String) {
            errorsAr.add(ar)
            errorsEn.add(en)
        }

        fun addWarn(ar: String, en: String) {
            warningsAr.add(ar)
            warningsEn.add(en)
        }

        if (spec.number < 1 || spec.number > 9999) {
            addError("رقم المرحلة يجب أن يكون بين 1 و 9999", "Level number must be between 1 and 9999")
        }
        if (spec.chapter < 1 || spec.chapter > 100) {
            addError("رقم الفصل يجب أن يكون بين 1 و 100", "Chapter number must be between 1 and 100")
        }
        if (spec.rows !in 6..9 || spec.cols !in 6..9) {
            addError("أبعاد اللوحة المدعومة من 6×6 إلى 9×9", "Supported board dimensions are 6x6 to 9x9")
        }

        val mask = spec.cellMask
        if (mask != null && (mask.size != spec.rows || mask.any { it.size != spec.cols })) {
            addError("مقاس قناع الخلايا (cellMask) لا يطابق الصفوف والأعمدة", "cellMask dimensions do not match rows and cols")
        }

        val resolvedMask = resolveCellMask(spec)
        val activeCount = resolvedMask.sumOf { row -> row.count { it } }
        if (activeCount < 18) {
            addError("اللوحة يجب أن تحتوي على 18 خلية صالحة على الأقل للعب", "Board must contain at least 18 active cells")
        }

        // Check at least one horizontal or vertical run of 3 active cells exists
        var hasMatchRun = false
        for (r in resolvedMask.indices) {
            for (c in resolvedMask[r].indices) {
                if (!resolvedMask[r][c]) continue
                if (c + 2 < resolvedMask[r].size && resolvedMask[r][c + 1] && resolvedMask[r][c + 2]) {
                    hasMatchRun = true
                }
                if (r + 2 < resolvedMask.size && resolvedMask[r + 1][c] && resolvedMask[r + 2][c]) {
                    hasMatchRun = true
                }
            }
        }
        if (!hasMatchRun) {
            addError("لا يوجد صف أو عمود من 3 خلايا متصلة للمطابقة", "No 3-in-a-row active cells exist for Match-3 swaps")
        }

        if (spec.moves !in 5..60) {
            addError("عدد الحركات يجب أن يكون بين 5 و 60", "Moves must be between 5 and 60")
        }
        if (spec.timeLimitSeconds != null && spec.timeLimitSeconds !in 25..600) {
            addError("الوقت المحدد يجب أن يكون بين 25 و 600 ثانية", "Time limit must be between 25 and 600 seconds")
        }
        if (spec.nightmareScenario != null && spec.timeLimitSeconds == null) {
            addWarn("مرحلة الكابوس بدون مؤقت زمني ستستخدم مقياس الخطر فقط", "Nightmare stage without timer will rely only on danger meter")
        }

        // Star thresholds check
        if (spec.starThresholds.size != 3 ||
            spec.starThresholds[0] <= 0 ||
            spec.starThresholds[1] <= spec.starThresholds[0] ||
            spec.starThresholds[2] <= spec.starThresholds[1]
        ) {
            addError("حدود النجوم الثلاثة يجب أن تكون 3 قيم تصاعدية موجبة", "starThresholds must contain 3 strictly increasing positive scores")
        }

        // Validate obstacles inside active mask & count per goal kind
        val obstacleCounts = mutableMapOf<ObstacleGoalKind, Int>()
        spec.initialObstacles.forEach { (key, obs) ->
            val pt = parseCoordKeyStrict(key)
            if (pt == null || !inActiveMask(resolvedMask, pt)) {
                addError("عائق في خلية غير صالحة أو خارج اللوحة: $key", "Obstacle placed outside active board mask at: $key")
            } else if (obs != ObstacleType.NONE) {
                val gk = obstacleGoalKindFor(obs)
                if (gk != null) {
                    obstacleCounts[gk] = (obstacleCounts[gk] ?: 0) + 1
                }
            }
        }

        // Validate portals
        spec.portals.forEach { (inKey, outCoord) ->
            val inPt = parseCoordKeyStrict(inKey)
            if (inPt == null || !inActiveMask(resolvedMask, inPt)) {
                addError("بوابة دخول خارج الخلايا النشطة: $inKey", "Portal entry is outside active mask: $inKey")
            } else if (!inActiveMask(resolvedMask, outCoord)) {
                addError("مخرج البوابة (${outCoord.row},${outCoord.col}) خارج الخلايا النشطة", "Portal exit (${outCoord.row},${outCoord.col}) is outside active mask")
            } else if (inPt == outCoord) {
                addError("مدخل ومخرج البوابة متطابقان عند $inKey", "Portal entry and exit cannot be identical at $inKey")
            }
        }

        // Validate chests
        spec.initialChestCoords.forEach { k ->
            val pt = parseCoordKeyStrict(k)
            if (pt == null || !inActiveMask(resolvedMask, pt)) {
                addError("صندوق كنز أولي خارج اللوحة: $k", "Initial chest is outside active board: $k")
            }
        }
        spec.chestDropCoords.forEach { k ->
            val pt = parseCoordKeyStrict(k)
            if (pt == null || !inActiveMask(resolvedMask, pt)) {
                addError("نقطة تسليم الكنز خارج اللوحة: $k", "Chest drop cell is outside active board: $k")
            }
        }

        // Validate goals against actual engine state
        if (spec.goals.isEmpty()) {
            addError("يجب تحديد هدف واحد على الأقل للمرحلة", "At least one level goal is required")
        } else {
            spec.goals.forEach { g ->
                if (g.targetCount <= 0) {
                    addError("قيمة الهدف يجب أن تكون أكبر من صفر", "Goal targetCount must be greater than 0")
                }
                if (g.pieceType == null && g.obstacleKind == null) {
                    addError("الهدف يجب أن يحدد نوع قطعة أو نوع عائق/نتيجة", "Goal must specify either pieceType or obstacleKind")
                }
                val obsKind = g.obstacleKind
                if (obsKind != null && obsKind != ObstacleGoalKind.SCORE && obsKind != ObstacleGoalKind.CHEST) {
                    val placed = obstacleCounts[obsKind] ?: 0
                    if (g.targetCount > placed) {
                        addError(
                            "الهدف يطلب ${g.targetCount} من ${obsKind.name} لكن اللوحة تحتوي على $placed فقط",
                            "Goal requires ${g.targetCount} ${obsKind.name}, but only $placed are placed on the board"
                        )
                    }
                }
                if (obsKind == ObstacleGoalKind.CHEST) {
                    if (spec.initialChestCoords.isEmpty() || spec.chestDropCoords.isEmpty()) {
                        addError("هدف الكنز يتطلب وجود صناديق أولية ونقاط تسليم", "CHEST goal requires both initialChestCoords and chestDropCoords")
                    } else if (g.targetCount > spec.initialChestCoords.size) {
                        addError(
                            "هدف الكنز يطلب ${g.targetCount} لكن عدد الصناديق المبدئية ${spec.initialChestCoords.size}",
                            "CHEST goal requires ${g.targetCount}, but only ${spec.initialChestCoords.size} chests exist"
                        )
                    }
                }
            }
        }

        if (spec.coinReward < 10 || spec.coinReward > 50000) {
            addWarn("مكافأة العملات خارج النطاق المتوازن المعتاد (10–50000)", "Coin reward is outside standard balanced range (10–50000)")
        }

        return LevelValidationResult(
            isValid = errorsAr.isEmpty(),
            errorsAr = errorsAr,
            errorsEn = errorsEn,
            warningsAr = warningsAr,
            warningsEn = warningsEn
        )
    }

    private fun parseCoordKeyStrict(key: String): GridCoord? {
        val parts = key.split(',')
        if (parts.size != 2) return null
        val r = parts[0].trim().toIntOrNull() ?: return null
        val c = parts[1].trim().toIntOrNull() ?: return null
        return GridCoord(r, c)
    }

    private fun inActiveMask(mask: List<List<Boolean>>, pt: GridCoord): Boolean =
        pt.row in mask.indices && pt.col in mask[pt.row].indices && mask[pt.row][pt.col]

    private fun obstacleGoalKindFor(obs: ObstacleType): ObstacleGoalKind? = when (obs) {
        ObstacleType.ICE -> ObstacleGoalKind.ICE
        ObstacleType.CRATE_1, ObstacleType.CRATE_2 -> ObstacleGoalKind.CRATE
        ObstacleType.ROYAL_LOCK -> ObstacleGoalKind.LOCK
        ObstacleType.STONE_BARRIER -> ObstacleGoalKind.STONE
        ObstacleType.MAGICAL_SEAL -> ObstacleGoalKind.SEAL
        ObstacleType.MONSTER_BLOCKER -> ObstacleGoalKind.MONSTER
        ObstacleType.FIRE_CELL -> ObstacleGoalKind.FIRE
        ObstacleType.WATER_CELL -> ObstacleGoalKind.WATER
        ObstacleType.NONE, ObstacleType.MOVING_HAZARD -> null
    }
}

sealed interface ZipStageResult {
    data class Success(val stagedPack: StagedLevelPack) : ZipStageResult
    data class Failure(
        val reasonAr: String,
        val reasonEn: String,
        val details: List<String> = emptyList()
    ) : ZipStageResult
}

object LevelPackManager {
    const val MAX_ZIP_BYTES: Long = 10L * 1024L * 1024L // 10 MB
    const val MAX_UNCOMPRESSED_BYTES: Long = 25L * 1024L * 1024L // 25 MB
    const val MAX_ENTRY_BYTES: Long = 4L * 1024L * 1024L // 4 MB single file
    const val MAX_ENTRIES: Int = 250

    private val FORBIDDEN_EXTENSIONS = setOf(
        "dex", "jar", "so", "apk", "aab", "exe", "dll", "bat", "sh", "cmd", "ps1", "js", "vbs", "py", "pl"
    )
    private val ALLOWED_ASSET_EXTENSIONS = setOf("png", "jpg", "jpeg", "webp", "wav", "ogg", "mp3", "json", "txt")

    val json = Json {
        ignoreUnknownKeys = false
        encodeDefaults = true
        prettyPrint = true
    }

    private val lenientLevelJson = Json {
        ignoreUnknownKeys = false
        encodeDefaults = true
    }

    fun parseAndStageZip(
        zipInputStream: InputStream,
        zipSizeBytes: Long?,
        currentGameVersion: String,
        existingLevelNumbers: Set<Int>
    ): ZipStageResult {
        if (zipSizeBytes != null && zipSizeBytes > MAX_ZIP_BYTES) {
            return ZipStageResult.Failure(
                reasonAr = "حجم ملف ZIP يتجاوز الحد الآمن (10 ميجابايت)",
                reasonEn = "ZIP file exceeds maximum allowed size (10 MB)"
            )
        }

        val fileMap = linkedMapOf<String, ByteArray>()
        var totalUncompressed = 0L
        var entryCount = 0

        try {
            ZipInputStream(zipInputStream).use { zis ->
                while (true) {
                    val entry: ZipEntry = zis.nextEntry ?: break
                    entryCount++
                    if (entryCount > MAX_ENTRIES) {
                        return ZipStageResult.Failure(
                            reasonAr = "عدد الملفات داخل الحزمة يتجاوز الحد المسموح ($MAX_ENTRIES)",
                            reasonEn = "ZIP entry count exceeds limit ($MAX_ENTRIES)"
                        )
                    }

                    val rawName = entry.name
                    if (isUnsafePath(rawName)) {
                        return ZipStageResult.Failure(
                            reasonAr = "تم رفض الحزمة: مسار خطير أو Zip Slip ($rawName)",
                            reasonEn = "Rejected unsafe path / Zip Slip attempt: $rawName"
                        )
                    }
                    val normPath = normalizeZipPath(rawName)
                    if (entry.isDirectory || normPath.isEmpty()) {
                        zis.closeEntry()
                        continue
                    }

                    if (fileMap.containsKey(normPath)) {
                        return ZipStageResult.Failure(
                            reasonAr = "تم رفض الحزمة: ملف مكرر ($normPath)",
                            reasonEn = "Rejected duplicate file entry in ZIP: $normPath"
                        )
                    }

                    val ext = normPath.substringAfterLast('.', "").lowercase()
                    if (ext in FORBIDDEN_EXTENSIONS) {
                        return ZipStageResult.Failure(
                            reasonAr = "تم رفض الحزمة: نوع ملف تنفيذي غير مسموح ($normPath)",
                            reasonEn = "Rejected forbidden executable or script file: $normPath"
                        )
                    }
                    if (ext !in ALLOWED_ASSET_EXTENSIONS) {
                        return ZipStageResult.Failure(
                            reasonAr = "تم رفض الحزمة: امتداد ملف غير مدعوم ($normPath)",
                            reasonEn = "Rejected unsupported file extension: $normPath"
                        )
                    }

                    val baos = ByteArrayOutputStream()
                    val buf = ByteArray(8192)
                    var entryBytes = 0L
                    while (true) {
                        val read = zis.read(buf)
                        if (read <= 0) break
                        entryBytes += read
                        totalUncompressed += read
                        if (entryBytes > MAX_ENTRY_BYTES || totalUncompressed > MAX_UNCOMPRESSED_BYTES) {
                            return ZipStageResult.Failure(
                                reasonAr = "تم رفض الحزمة: تجاوز حد فك الضغط (حماية من Zip Bomb)",
                                reasonEn = "Rejected ZIP bomb: uncompressed size exceeds safety limit"
                            )
                        }
                        baos.write(buf, 0, read)
                    }
                    fileMap[normPath] = baos.toByteArray()
                    zis.closeEntry()
                }
            }
        } catch (e: Exception) {
            return ZipStageResult.Failure(
                reasonAr = "فشل قراءة أرشيف ZIP: ملف تالف أو غير صالح",
                reasonEn = "Failed to read ZIP archive: corrupt or invalid ZIP (${e.message})"
            )
        }

        val manifestBytes = fileMap["manifest.json"] ?: return ZipStageResult.Failure(
            reasonAr = "ملف manifest.json مفقود في جذر الحزمة",
            reasonEn = "Missing manifest.json at root of ZIP pack"
        )

        val manifest = try {
            lenientLevelJson.decodeFromString<LevelPackManifest>(manifestBytes.toString(Charsets.UTF_8))
        } catch (e: Exception) {
            return ZipStageResult.Failure(
                reasonAr = "تنسيق manifest.json غير صالح: ${e.message}",
                reasonEn = "Invalid manifest.json schema: ${e.message}"
            )
        }

        if (manifest.packId.isBlank() || manifest.name.isBlank()) {
            return ZipStageResult.Failure(
                reasonAr = "يجب أن يحتوي manifest.json على packId و name",
                reasonEn = "manifest.json must specify packId and name"
            )
        }

        if (compareSemver(currentGameVersion, manifest.minGameVersion) < 0) {
            return ZipStageResult.Failure(
                reasonAr = "الحزمة تتطلب إصدار لعبة ${manifest.minGameVersion} أو أحدث",
                reasonEn = "Pack requires game version ${manifest.minGameVersion} or newer"
            )
        }

        if (manifest.levels.isEmpty()) {
            return ZipStageResult.Failure(
                reasonAr = "لا توجد مراحل مُعرّفة داخل manifest.json",
                reasonEn = "No levels listed in manifest.json"
            )
        }

        if (manifest.levelCount > 0 && manifest.levelCount != manifest.levels.size) {
            return ZipStageResult.Failure(
                reasonAr = "عدد المراحل في manifest (${manifest.levelCount}) لا يطابق القائمة (${manifest.levels.size})",
                reasonEn = "manifest levelCount (${manifest.levelCount}) does not match levels list (${manifest.levels.size})"
            )
        }

        // Verify optional checksums map
        for ((relPath, expectedSha) in manifest.checksums) {
            val bytes = fileMap[normalizeZipPath(relPath)] ?: return ZipStageResult.Failure(
                reasonAr = "ملف مذكور في checksums غير موجود: $relPath",
                reasonEn = "File listed in checksums is missing: $relPath"
            )
            val actualSha = sha256Hex(bytes)
            if (!actualSha.equals(expectedSha.trim(), ignoreCase = true)) {
                return ZipStageResult.Failure(
                    reasonAr = "فشل تطابق البصمة (SHA-256) للملف: $relPath",
                    reasonEn = "Checksum mismatch for file: $relPath"
                )
            }
        }

        // Verify referenced assets & previews exist
        val verifiedAssets = mutableListOf<String>()
        manifest.assets.forEach { assetPath ->
            val norm = normalizeZipPath(assetPath)
            if (!fileMap.containsKey(norm)) {
                return ZipStageResult.Failure(
                    reasonAr = "ملف أصل مفقود: $assetPath",
                    reasonEn = "Missing declared asset file: $assetPath"
                )
            }
            verifiedAssets.add(norm)
        }
        val verifiedPreviews = mutableListOf<String>()
        manifest.previews.forEach { prevPath ->
            val norm = normalizeZipPath(prevPath)
            if (!fileMap.containsKey(norm)) {
                return ZipStageResult.Failure(
                    reasonAr = "صورة معاينة مفقودة: $prevPath",
                    reasonEn = "Missing declared preview file: $prevPath"
                )
            }
            verifiedPreviews.add(norm)
        }

        // Parse & validate each level file
        val compiledLevels = mutableListOf<EditableLevelSpec>()
        val seenNumbers = mutableSetOf<Int>()
        val validationFailures = mutableListOf<String>()

        manifest.levels.forEach { entryMeta ->
            val levelPath = normalizeZipPath(entryMeta.file)
            val bytes = fileMap[levelPath]
            if (bytes == null) {
                return ZipStageResult.Failure(
                    reasonAr = "ملف المرحلة مفقود داخل الحزمة: ${entryMeta.file}",
                    reasonEn = "Declared level file is missing from ZIP: ${entryMeta.file}"
                )
            }
            if (!entryMeta.sha256.isNullOrBlank()) {
                val actual = sha256Hex(bytes)
                if (!actual.equals(entryMeta.sha256.trim(), ignoreCase = true)) {
                    return ZipStageResult.Failure(
                        reasonAr = "تلف في بصمة ملف المرحلة: ${entryMeta.file}",
                        reasonEn = "SHA-256 mismatch in level file: ${entryMeta.file}"
                    )
                }
            }

            val parsedSpec = try {
                lenientLevelJson.decodeFromString<EditableLevelSpec>(bytes.toString(Charsets.UTF_8))
            } catch (e: Exception) {
                return ZipStageResult.Failure(
                    reasonAr = "خطأ في صيغة JSON للمرحلة ${entryMeta.file}: ${e.message}",
                    reasonEn = "Invalid JSON schema in ${entryMeta.file}: ${e.message}"
                )
            }

            if (parsedSpec.number != entryMeta.levelNumber) {
                return ZipStageResult.Failure(
                    reasonAr = "تضارب رقم المرحلة بين manifest (${entryMeta.levelNumber}) وملف ${entryMeta.file} (${parsedSpec.number})",
                    reasonEn = "Level number mismatch between manifest (${entryMeta.levelNumber}) and ${entryMeta.file} (${parsedSpec.number})"
                )
            }

            if (!seenNumbers.add(parsedSpec.number)) {
                return ZipStageResult.Failure(
                    reasonAr = "تكرار رقم المرحلة #${parsedSpec.number} داخل الحزمة",
                    reasonEn = "Duplicate level number #${parsedSpec.number} inside ZIP pack"
                )
            }

            val normalizedSpec = parsedSpec.copy(
                cellMask = LevelValidator.resolveCellMask(parsedSpec),
                sourcePackId = manifest.packId,
                updatedAtMs = System.currentTimeMillis()
            )
            val validation = LevelValidator.validate(normalizedSpec)
            if (!validation.isValid) {
                validationFailures.add("#${normalizedSpec.number}: ${validation.errorsEn.joinToString("; ")}")
            } else {
                compiledLevels.add(normalizedSpec)
            }
        }

        if (validationFailures.isNotEmpty()) {
            return ZipStageResult.Failure(
                reasonAr = "فشلت بعض المراحل في التحقق من القواعد والميكانيك (${validationFailures.size})",
                reasonEn = "${validationFailures.size} level(s) failed mechanic/schema validation",
                details = validationFailures
            )
        }

        val conflicts = compiledLevels.map { it.number }.filter { it in existingLevelNumbers }
        return ZipStageResult.Success(
            StagedLevelPack(
                manifest = manifest,
                compiledLevels = compiledLevels.sortedBy { it.number },
                conflictingLevelNumbers = conflicts,
                verifiedAssets = verifiedAssets,
                verifiedPreviews = verifiedPreviews,
                zipSizeBytes = zipSizeBytes ?: totalUncompressed,
                stagedAtMs = System.currentTimeMillis()
            )
        )
    }

    fun isUnsafePath(rawName: String): Boolean {
        if (rawName.contains('\u0000')) return true
        val replaced = rawName.replace('\\', '/')
        if (replaced.startsWith("/") || replaced.startsWith("\\")) return true
        if (replaced.contains(":")) return true // Windows drive or URI scheme
        val segments = replaced.split('/')
        return segments.any { it == ".." || it == "." }
    }

    fun normalizeZipPath(rawName: String): String =
        rawName.replace('\\', '/').trim().trimStart('/')

    fun sha256Hex(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        return digest.joinToString("") { "%02x".format(it) }
    }
}
