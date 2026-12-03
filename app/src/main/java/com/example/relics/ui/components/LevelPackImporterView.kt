package com.example.relics.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.relics.model.GameLanguage
import com.example.relics.ui.theme.RoyalColors
import com.example.relics.viewmodel.GameViewModel

private const val AI_PACK_PROMPT_GUIDE = """Generate a valid ZIP level pack for 'Relics of the Kingdom' (Match-3 Android game) following this exact JSON schema:
1. Root 'manifest.json':
{
  "packId": "pack_custom_v1",
  "name": "Royal Realm Pack",
  "nameAr": "حزمة المملكة الملكية",
  "version": "1.0.0",
  "minGameVersion": "1.0.0",
  "levelCount": 10,
  "levels": [
    { "file": "levels/level_201.json", "levelNumber": 201 }
  ],
  "assets": [],
  "previews": [],
  "checksums": {},
  "author": "AI Studio"
}
2. Each 'levels/level_N.json':
- rows/cols: 6..9
- shapeKind: RECTANGLE, VERTICAL, HORIZONTAL, DIAMOND, CROSS, L_SHAPE, T_SHAPE, PORTAL_ISLANDS, CITADEL_HOLED, IRREGULAR, TWIN_CHAMBERS, ROYAL_CROWN, OCTAGON_BASTION
- gravityDirection: DOWN, UP, LEFT, RIGHT
- initialObstacles keys "row,col": ICE, CRATE_1, CRATE_2, ROYAL_LOCK, STONE_BARRIER, MAGICAL_SEAL, FIRE_CELL, WATER_CELL, MONSTER_BLOCKER, MOVING_HAZARD
- goals: [{ "obstacleKind": "ICE", "targetCount": 4 }, { "pieceType": "ROYAL_SHIELD", "targetCount": 20 }]
- moves: 5..60, starThresholds: [1500, 2800, 4200] (strictly ascending), coinReward: 120..500"""

@Composable
fun LevelPackImporterView(
    vm: GameViewModel,
    onNavigateToEditor: () -> Unit
) {
    val context = LocalContext.current
    val settings by vm.settings.collectAsStateWithLifecycle()
    val stagedPack by vm.stagedLevelPack.collectAsStateWithLifecycle()
    val overlaySnapshot by vm.levelOverlaySnapshot.collectAsStateWithLifecycle()
    val packMessage by vm.packImportMessage.collectAsStateWithLifecycle()
    val isAr = settings.language == GameLanguage.AR

    var overwriteConflicts by remember { mutableStateOf(false) }
    var showSchemaGuide by remember { mutableStateOf(false) }
    var copiedNotice by remember { mutableStateOf(false) }

    val zipPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val sizeBytes = runCatching {
                context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { c ->
                    val idx = c.getColumnIndex(OpenableColumns.SIZE)
                    if (idx >= 0 && c.moveToFirst()) c.getLong(idx) else null
                }
            }.getOrNull()
            context.contentResolver.openInputStream(uri)?.use { stream ->
                vm.stageZipPack(stream, sizeBytes)
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Upload & Security Header Card
        RoyalPanel(borderColor = RoyalColors.Gold.copy(alpha = 0.65f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.FolderZip, contentDescription = null, tint = RoyalColors.GoldBright, modifier = Modifier.size(28.dp))
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isAr) "مستورد حزم المراحل الذكي (ZIP)" else "AI ZIP Level Pack Importer",
                        style = MaterialTheme.typography.titleMedium,
                        color = RoyalColors.Cream
                    )
                    Text(
                        text = if (isAr) "اختر ملف ZIP (10–100 مرحلة) للتحقق الأمني والمعاينة قبل النشر" else "Select a ZIP archive (10–100 stages) via SAF for security & mechanic staging",
                        style = MaterialTheme.typography.bodyMedium,
                        color = RoyalColors.CreamMuted
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Filled.Security, contentDescription = null, tint = RoyalColors.Emerald, modifier = Modifier.size(16.dp))
                Text(
                    text = if (isAr) "فحص تلقائي: حد 10MB، منع Zip Slip / Zip Bomb، ومنع الملفات التنفيذية" else "Guards: 10MB max, Zip-Slip & Zip-Bomb block, no .dex/.jar/.so executables",
                    style = MaterialTheme.typography.labelSmall,
                    color = RoyalColors.Emerald
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RoyalButton(
                    text = if (isAr) "اختيار ملف ZIP" else "Select ZIP Pack",
                    onClick = { zipPickerLauncher.launch(arrayOf("application/zip", "application/octet-stream", "*/*")) },
                    modifier = Modifier.weight(1f),
                    tone = RoyalButtonTone.GOLD,
                    icon = Icons.Filled.Archive,
                    testTag = "zip_pick_button"
                )
                if (overlaySnapshot.previousCustomLevels != null) {
                    RoyalButton(
                        text = if (isAr) "تراجع فوري" else "Rollback",
                        onClick = { vm.rollbackPublishedLevels() },
                        tone = RoyalButtonTone.CRIMSON,
                        icon = Icons.Filled.Restore,
                        testTag = "zip_rollback_button"
                    )
                }
            }
        }

        AnimatedVisibility(visible = !packMessage.isNullOrBlank()) {
            val isErr = stagedPack == null && packMessage?.contains("published", ignoreCase = true) != true && packMessage?.contains("تم نشر") != true && packMessage?.contains("تراجع") != true && packMessage?.contains("Rolled back") != true
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = (if (isErr) RoyalColors.CrimsonDeep else RoyalColors.EmeraldDeep).copy(alpha = 0.75f),
                border = BorderStroke(1.2.dp, if (isErr) RoyalColors.Crimson else RoyalColors.Emerald),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = packMessage.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = RoyalColors.Cream,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        // Staged Pack Staging Review Panel
        stagedPack?.let { pack ->
            RoyalPanel(borderColor = RoyalColors.Cyan) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isAr && pack.manifest.nameAr.isNotBlank()) pack.manifest.nameAr else pack.manifest.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = RoyalColors.Cyan
                        )
                        Text(
                            text = "ID: ${pack.manifest.packId} • v${pack.manifest.version} • ${pack.compiledLevels.size} ${if (isAr) "مراحل" else "stages"} • ${(pack.zipSizeBytes / 1024).coerceAtLeast(1)} KB",
                            style = MaterialTheme.typography.labelSmall,
                            color = RoyalColors.CreamMuted
                        )
                    }
                    RoyalCircleIconButton(
                        icon = Icons.Filled.Close,
                        contentDescription = if (isAr) "إلغاء التجهيز" else "Clear staged pack",
                        onClick = { vm.clearStagedPack() },
                        iconTint = RoyalColors.Crimson,
                        testTag = "zip_clear_staged_button"
                    )
                }

                if (pack.conflictingLevelNumbers.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = RoyalColors.NavyCard,
                        border = BorderStroke(1.dp, RoyalColors.Amber)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isAr) "تعارض في ${pack.conflictingLevelNumbers.size} مرحلة موجودة: ${pack.conflictingLevelNumbers.take(5).joinToString()}" else "${pack.conflictingLevelNumbers.size} conflicting levels: ${pack.conflictingLevelNumbers.take(5).joinToString()}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = RoyalColors.Amber
                                )
                                Text(
                                    text = if (isAr) "فعّل للكتابة فوقها أو اتركه لتخطيها" else "Toggle to overwrite existing stages, or keep off to skip",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RoyalColors.CreamMuted
                                )
                            }
                            Switch(
                                checked = overwriteConflicts,
                                onCheckedChange = { overwriteConflicts = it },
                                modifier = Modifier.testTag("zip_overwrite_switch"),
                                colors = SwitchDefaults.colors(checkedThumbColor = RoyalColors.NavyDeep, checkedTrackColor = RoyalColors.Amber)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                RoyalButton(
                    text = if (isAr) "نشر الحزمة بالكامل على الخريطة" else "Publish Pack Atomically to Map",
                    onClick = { vm.publishStagedPack(overwriteConflicts = overwriteConflicts) },
                    modifier = Modifier.fillMaxWidth(),
                    tone = RoyalButtonTone.EMERALD,
                    icon = Icons.Filled.Publish,
                    testTag = "zip_publish_atomic_button"
                )

                Spacer(Modifier.height(10.dp))
                Text(
                    text = if (isAr) "معاينة المراحل المجهزة (${pack.compiledLevels.size})" else "Staged Stages Preview (${pack.compiledLevels.size})",
                    style = MaterialTheme.typography.titleSmall,
                    color = RoyalColors.GoldBright
                )
                pack.compiledLevels.take(25).forEach { lvlSpec ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = RoyalColors.NavyCard,
                        border = BorderStroke(1.dp, RoyalColors.Gold.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = RoyalColors.Emerald, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "#${lvlSpec.number} • ${if (isAr && lvlSpec.nameAr.isNotBlank()) lvlSpec.nameAr else lvlSpec.nameEn.ifBlank { "Stage ${lvlSpec.number}" }}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = RoyalColors.Cream
                                )
                                Text(
                                    text = "${lvlSpec.rows}×${lvlSpec.cols} • ${lvlSpec.moves} moves • ${lvlSpec.initialObstacles.size} obstacles",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RoyalColors.CreamMuted
                                )
                            }
                            RoyalButton(
                                text = if (isAr) "تعديل" else "Edit",
                                onClick = {
                                    vm.updateEditorDraft(lvlSpec)
                                    onNavigateToEditor()
                                },
                                tone = RoyalButtonTone.NAVY,
                                icon = Icons.Filled.Edit,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                testTag = "zip_edit_stage_${lvlSpec.number}"
                            )
                            Spacer(Modifier.width(4.dp))
                            RoyalButton(
                                text = if (isAr) "تجربة" else "Test",
                                onClick = { vm.playtestEditorLevel(lvlSpec) },
                                tone = RoyalButtonTone.GOLD,
                                icon = Icons.Filled.PlayArrow,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                testTag = "zip_test_stage_${lvlSpec.number}"
                            )
                        }
                    }
                }
            }
        }

        // Pack Publish History
        if (overlaySnapshot.packHistory.isNotEmpty()) {
            RoyalPanel(borderColor = RoyalColors.Amethyst.copy(alpha = 0.55f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.History, contentDescription = null, tint = RoyalColors.Amethyst)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isAr) "سجل الحزم المنشورة" else "Published Pack History",
                        style = MaterialTheme.typography.titleSmall,
                        color = RoyalColors.Cream
                    )
                }
                Spacer(Modifier.height(6.dp))
                overlaySnapshot.packHistory.take(5).forEach { rec ->
                    Text(
                        text = "• ${if (isAr && rec.nameAr.isNotBlank()) rec.nameAr else rec.name} (v${rec.version}) — ${rec.levelNumbers.size} stages",
                        style = MaterialTheme.typography.bodySmall,
                        color = RoyalColors.CreamMuted
                    )
                }
            }
        }

        // AI ZIP Schema & Prompt Helper
        RoyalPanel(borderColor = RoyalColors.Cyan.copy(alpha = 0.45f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isAr) "دليل وموجه توليد حزم الذكاء الاصطناعي" else "AI Level Pack JSON Schema & Prompt",
                    style = MaterialTheme.typography.titleSmall,
                    color = RoyalColors.Cyan,
                    modifier = Modifier.weight(1f)
                )
                RoyalButton(
                    text = if (showSchemaGuide) (if (isAr) "إخفاء" else "Hide") else (if (isAr) "عرض" else "Show"),
                    onClick = { showSchemaGuide = !showSchemaGuide },
                    tone = RoyalButtonTone.NAVY,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    testTag = "zip_toggle_schema_button"
                )
            }
            if (showSchemaGuide) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = AI_PACK_PROMPT_GUIDE,
                    style = MaterialTheme.typography.bodySmall,
                    color = RoyalColors.CreamMuted
                )
                Spacer(Modifier.height(8.dp))
                RoyalButton(
                    text = if (copiedNotice) (if (isAr) "تم النسخ!" else "Copied!") else (if (isAr) "نسخ الموجه والهيكل" else "Copy AI Prompt & Schema"),
                    onClick = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        cm?.setPrimaryClip(ClipData.newPlainText("Relics ZIP Schema", AI_PACK_PROMPT_GUIDE))
                        copiedNotice = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                    tone = RoyalButtonTone.CYAN,
                    icon = Icons.Filled.ContentCopy,
                    testTag = "zip_copy_schema_button"
                )
            }
        }
    }
}
