package com.example.relics.storage

import android.content.Context
import android.content.SharedPreferences
import com.example.relics.model.DevAuditEntry
import com.example.relics.model.EditableLevelSpec
import com.example.relics.model.LocalLevelOverlaySnapshot
import com.example.relics.model.PublishedLevelPackRecord
import com.example.relics.model.StagedLevelPack
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class LocalLevelOverlayStore(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        isLenient = true
    }

    fun loadSnapshot(): LocalLevelOverlaySnapshot {
        val raw = prefs.getString(KEY_OVERLAY_SNAPSHOT, null) ?: return LocalLevelOverlaySnapshot()
        return runCatching { json.decodeFromString<LocalLevelOverlaySnapshot>(raw) }
            .getOrElse { LocalLevelOverlaySnapshot() }
    }

    fun saveSnapshot(snapshot: LocalLevelOverlaySnapshot) {
        runCatching {
            prefs.edit().putString(KEY_OVERLAY_SNAPSHOT, json.encodeToString(snapshot)).apply()
        }
    }

    fun loadDraftSpec(): EditableLevelSpec? {
        val raw = prefs.getString(KEY_EDITOR_DRAFT, null) ?: return null
        return runCatching { json.decodeFromString<EditableLevelSpec>(raw) }.getOrNull()
    }

    fun saveDraftSpec(spec: EditableLevelSpec) {
        runCatching {
            prefs.edit().putString(KEY_EDITOR_DRAFT, json.encodeToString(spec)).apply()
        }
    }

    fun clearDraftSpec() {
        prefs.edit().remove(KEY_EDITOR_DRAFT).apply()
    }

    fun loadAuditLog(): List<DevAuditEntry> {
        val raw = prefs.getString(KEY_AUDIT_LOG, null) ?: return emptyList()
        return runCatching { json.decodeFromString<List<DevAuditEntry>>(raw) }.getOrElse { emptyList() }
    }

    fun appendAuditEntry(entry: DevAuditEntry): List<DevAuditEntry> {
        val next = (listOf(entry) + loadAuditLog()).take(80)
        runCatching {
            prefs.edit().putString(KEY_AUDIT_LOG, json.encodeToString(next)).apply()
        }
        return next
    }

    companion object {
        private const val PREFS_NAME = "relics_level_studio_v1"
        private const val KEY_OVERLAY_SNAPSHOT = "overlay_snapshot_v1"
        private const val KEY_EDITOR_DRAFT = "editor_draft_v1"
        private const val KEY_AUDIT_LOG = "dev_audit_log_v1"

        fun applyAtomicPublish(
            current: LocalLevelOverlaySnapshot,
            staged: StagedLevelPack,
            selectedLevelNumbers: Set<Int>?,
            overwriteConflicts: Boolean
        ): LocalLevelOverlaySnapshot {
            val map = current.customLevels.associateBy { it.number }.toMutableMap()
            val chosen = staged.compiledLevels.filter { lv ->
                selectedLevelNumbers == null || lv.number in selectedLevelNumbers
            }
            val publishedNums = mutableListOf<Int>()
            chosen.forEach { lv ->
                val isConflict = lv.number in staged.conflictingLevelNumbers || map.containsKey(lv.number)
                if (!isConflict || overwriteConflicts) {
                    map[lv.number] = lv
                    publishedNums.add(lv.number)
                }
            }
            if (publishedNums.isEmpty()) return current

            val record = PublishedLevelPackRecord(
                packId = staged.manifest.packId,
                name = staged.manifest.name,
                nameAr = staged.manifest.nameAr.ifBlank { staged.manifest.name },
                version = staged.manifest.version,
                publishedAtMs = System.currentTimeMillis(),
                levelNumbers = publishedNums.sorted()
            )
            return LocalLevelOverlaySnapshot(
                customLevels = map.values.sortedBy { it.number },
                packHistory = (listOf(record) + current.packHistory).take(20),
                previousCustomLevels = current.customLevels,
                previousPackHistory = current.packHistory
            )
        }

        fun upsertSingleCustomLevel(
            current: LocalLevelOverlaySnapshot,
            spec: EditableLevelSpec
        ): LocalLevelOverlaySnapshot {
            val map = current.customLevels.associateBy { it.number }.toMutableMap()
            map[spec.number] = spec.copy(updatedAtMs = System.currentTimeMillis())
            return current.copy(
                customLevels = map.values.sortedBy { it.number },
                previousCustomLevels = current.customLevels,
                previousPackHistory = current.packHistory
            )
        }

        fun deleteSingleCustomLevel(
            current: LocalLevelOverlaySnapshot,
            levelNumber: Int
        ): LocalLevelOverlaySnapshot {
            val next = current.customLevels.filter { it.number != levelNumber }
            return current.copy(
                customLevels = next,
                previousCustomLevels = current.customLevels,
                previousPackHistory = current.packHistory
            )
        }

        fun rollbackPreviousSnapshot(current: LocalLevelOverlaySnapshot): LocalLevelOverlaySnapshot? {
            val prevLevels = current.previousCustomLevels ?: return null
            val prevHistory = current.previousPackHistory ?: current.packHistory
            return LocalLevelOverlaySnapshot(
                customLevels = prevLevels,
                packHistory = prevHistory,
                previousCustomLevels = null,
                previousPackHistory = null
            )
        }
    }
}
