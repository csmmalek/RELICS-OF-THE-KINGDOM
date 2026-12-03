package com.example.relics.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.relics.data.LevelCatalog
import com.example.relics.model.BoardShapeKind
import com.example.relics.model.EditableLevelSpec
import com.example.relics.model.GameLanguage
import com.example.relics.model.GravityDirection
import com.example.relics.model.GridCoord
import com.example.relics.model.LevelGoal
import com.example.relics.model.NightmareScenario
import com.example.relics.model.ObstacleGoalKind
import com.example.relics.model.ObstacleType
import com.example.relics.model.PieceType
import com.example.relics.model.coordKey
import com.example.relics.storage.LevelValidator
import com.example.relics.ui.screens.royalTextFieldColors
import com.example.relics.ui.theme.RoyalColors
import com.example.relics.viewmodel.GameViewModel

private sealed interface EditorBrushTool {
    data object ToggleHole : EditorBrushTool
    data object EraseCellItems : EditorBrushTool
    data class PaintObstacle(val obstacle: ObstacleType) : EditorBrushTool
    data object PaintPortalPair : EditorBrushTool
    data object PaintChestInitial : EditorBrushTool
    data object PaintChestDrop : EditorBrushTool
}

@Composable
fun LevelEditorView(vm: GameViewModel) {
    val spec by vm.editorDraftSpec.collectAsStateWithLifecycle()
    val canUndo by vm.canUndoEditor.collectAsStateWithLifecycle()
    val canRedo by vm.canRedoEditor.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val strings by vm.strings.collectAsStateWithLifecycle()
    val isAr = settings.language == GameLanguage.AR

    var activeBrush by remember { mutableStateOf<EditorBrushTool>(EditorBrushTool.PaintObstacle(ObstacleType.ICE)) }
    var pendingPortalStart by remember { mutableStateOf<GridCoord?>(null) }
    var statusNotice by remember { mutableStateOf<String?>(null) }

    val resolvedMask = remember(spec) { LevelValidator.resolveCellMask(spec) }
    val validation = remember(spec) { LevelValidator.validate(spec) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Editor Header & Undo/Redo Bar
        RoyalPanel(borderColor = RoyalColors.Amethyst.copy(alpha = 0.7f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isAr) "محرر المراحل المرئي • #${spec.number}" else "Visual Level Editor • #${spec.number}",
                        style = MaterialTheme.typography.titleMedium,
                        color = RoyalColors.GoldBright
                    )
                    Text(
                        text = "${spec.rows}×${spec.cols} • ${strings.shapeName(spec.shapeKind)} • ${strings.gravityName(spec.gravityDirection)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = RoyalColors.CreamMuted
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RoyalCircleIconButton(
                        icon = Icons.AutoMirrored.Filled.Undo,
                        contentDescription = if (isAr) "تراجع" else "Undo",
                        onClick = { if (canUndo) vm.undoEditorDraft() },
                        iconTint = if (canUndo) RoyalColors.GoldBright else RoyalColors.Slate,
                        testTag = "editor_undo_button"
                    )
                    RoyalCircleIconButton(
                        icon = Icons.AutoMirrored.Filled.Redo,
                        contentDescription = if (isAr) "إعادة" else "Redo",
                        onClick = { if (canRedo) vm.redoEditorDraft() },
                        iconTint = if (canRedo) RoyalColors.GoldBright else RoyalColors.Slate,
                        testTag = "editor_redo_button"
                    )
                }
            }

            if (statusNotice != null) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = RoyalColors.EmeraldDeep.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, RoyalColors.Emerald)
                ) {
                    Text(
                        text = statusNotice.orEmpty(),
                        style = MaterialTheme.typography.labelMedium,
                        color = RoyalColors.Cream,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }

        // Validation Status Box
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (validation.isValid) RoyalColors.EmeraldDeep.copy(alpha = 0.45f) else RoyalColors.CrimsonDeep.copy(alpha = 0.55f),
            border = BorderStroke(1.2.dp, if (validation.isValid) RoyalColors.Emerald else RoyalColors.Crimson),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (validation.isValid) Icons.Filled.CheckCircle else Icons.Filled.ErrorOutline,
                        contentDescription = null,
                        tint = if (validation.isValid) RoyalColors.Emerald else RoyalColors.Crimson,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (validation.isValid) {
                            if (isAr) "المرحلة صالحة وجاهزة للاختبار والنشر" else "Level is valid & ready to playtest or publish"
                        } else {
                            if (isAr) "أخطاء التحقق تمنع النشر:" else "Validation errors blocking publish:"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = RoyalColors.Cream
                    )
                }
                val errs = if (isAr) validation.errorsAr else validation.errorsEn
                errs.forEach { msg ->
                    Text(text = "• $msg", style = MaterialTheme.typography.bodySmall, color = RoyalColors.Cream)
                }
                val warns = if (isAr) validation.warningsAr else validation.warningsEn
                warns.forEach { msg ->
                    Text(text = "⚠ $msg", style = MaterialTheme.typography.bodySmall, color = RoyalColors.Amber)
                }
            }
        }

        // Tool Palette & Interactive Touch Grid
        RoyalPanel(borderColor = RoyalColors.Cyan.copy(alpha = 0.55f)) {
            Text(
                text = if (isAr) "لوحة الرسم والأدوات (اضغط الخلية للتطبيق)" else "Paint Palette (Tap grid cells to apply)",
                style = MaterialTheme.typography.titleSmall,
                color = RoyalColors.Cyan
            )
            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                BrushToolChip(
                    label = if (isAr) "ثقب/إلغاء خلية" else "Hole Toggle",
                    selected = activeBrush is EditorBrushTool.ToggleHole,
                    accent = RoyalColors.Slate,
                    onClick = { activeBrush = EditorBrushTool.ToggleHole; pendingPortalStart = null },
                    testTag = "tool_hole"
                )
                BrushToolChip(
                    label = if (isAr) "مسح الخلية" else "Erase",
                    selected = activeBrush is EditorBrushTool.EraseCellItems,
                    accent = RoyalColors.Crimson,
                    onClick = { activeBrush = EditorBrushTool.EraseCellItems; pendingPortalStart = null },
                    testTag = "tool_erase"
                )
                BrushToolChip(
                    label = if (isAr) "بوابة نقل" else "Portal Pair",
                    selected = activeBrush is EditorBrushTool.PaintPortalPair,
                    accent = RoyalColors.Cyan,
                    onClick = { activeBrush = EditorBrushTool.PaintPortalPair; pendingPortalStart = null },
                    testTag = "tool_portal"
                )
                BrushToolChip(
                    label = if (isAr) "صندوق كنز" else "Chest",
                    selected = activeBrush is EditorBrushTool.PaintChestInitial,
                    accent = RoyalColors.GoldBright,
                    onClick = { activeBrush = EditorBrushTool.PaintChestInitial; pendingPortalStart = null },
                    testTag = "tool_chest"
                )
                BrushToolChip(
                    label = if (isAr) "مخرج الكنز" else "Chest Drop",
                    selected = activeBrush is EditorBrushTool.PaintChestDrop,
                    accent = RoyalColors.Emerald,
                    onClick = { activeBrush = EditorBrushTool.PaintChestDrop; pendingPortalStart = null },
                    testTag = "tool_chest_drop"
                )
                ObstacleType.entries.filter { it != ObstacleType.NONE }.forEach { obs ->
                    BrushToolChip(
                        label = obstacleShortLabel(obs, isAr),
                        selected = (activeBrush as? EditorBrushTool.PaintObstacle)?.obstacle == obs,
                        accent = obstacleColor(obs),
                        onClick = { activeBrush = EditorBrushTool.PaintObstacle(obs); pendingPortalStart = null },
                        testTag = "tool_obs_${obs.name.lowercase()}"
                    )
                }
            }

            if (activeBrush is EditorBrushTool.PaintPortalPair) {
                Spacer(Modifier.height(6.dp))
                val pendingStart = pendingPortalStart
                Text(
                    text = if (pendingStart == null) {
                        if (isAr) "اضغط خلية المدخل أولاً" else "Tap Portal ENTRY cell first"
                    } else {
                        if (isAr) "المدخل (${pendingStart.row},${pendingStart.col}) — اضغط خلية المخرج" else "Entry (${pendingStart.row},${pendingStart.col}) — tap EXIT cell"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = RoyalColors.Cyan
                )
            }

            Spacer(Modifier.height(10.dp))

            // Interactive Board Grid
            BoxWithConstraints(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                val cellSize = min((maxWidth - 12.dp) / spec.cols.coerceAtLeast(1), 46.dp)
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(RoyalColors.NavyDeep.copy(alpha = 0.85f))
                            .border(1.dp, RoyalColors.Gold.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                            .padding(6.dp)
                    ) {
                        for (r in 0 until spec.rows) {
                            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                for (c in 0 until spec.cols) {
                                    val active = resolvedMask.getOrNull(r)?.getOrNull(c) ?: true
                                    val key = coordKey(r, c)
                                    val obs = spec.initialObstacles[key]
                                    val isPortalIn = spec.portals.containsKey(key)
                                    val isPortalOut = spec.portals.values.any { it.row == r && it.col == c }
                                    val isChest = key in spec.initialChestCoords
                                    val isDrop = key in spec.chestDropCoords
                                    val isPendingPortal = pendingPortalStart?.row == r && pendingPortalStart?.col == c

                                    val bg = when {
                                        !active -> RoyalColors.NavyDeep.copy(alpha = 0.25f)
                                        isPendingPortal -> RoyalColors.Cyan.copy(alpha = 0.45f)
                                        obs != null -> obstacleColor(obs).copy(alpha = 0.55f)
                                        else -> RoyalColors.NavyCard
                                    }
                                    val borderCol = when {
                                        isPendingPortal -> RoyalColors.Cyan
                                        !active -> RoyalColors.Slate.copy(alpha = 0.25f)
                                        isPortalIn || isPortalOut -> RoyalColors.Cyan
                                        isChest -> RoyalColors.GoldBright
                                        isDrop -> RoyalColors.Emerald
                                        else -> RoyalColors.Gold.copy(alpha = 0.3f)
                                    }
                                    val tagText = when {
                                        !active -> "×"
                                        isPortalIn -> "P▶"
                                        isPortalOut -> "▶P"
                                        isChest -> "CH"
                                        isDrop -> "DR"
                                        obs != null -> obstacleCode(obs)
                                        else -> ""
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(cellSize)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(bg)
                                            .border(1.2.dp, borderCol, RoundedCornerShape(6.dp))
                                            .clickable {
                                                val coord = GridCoord(r, c)
                                                val updated = applyEditorCellTap(
                                                    spec = spec,
                                                    resolvedMask = resolvedMask,
                                                    coord = coord,
                                                    brush = activeBrush,
                                                    pendingPortal = pendingPortalStart,
                                                    onSetPendingPortal = { pendingPortalStart = it }
                                                )
                                                vm.updateEditorDraft(updated)
                                            }
                                            .testTag("editor_cell_${r}_${c}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (tagText.isNotEmpty()) {
                                            Text(
                                                text = tagText,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (active) RoyalColors.Cream else RoyalColors.Slate
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Metadata & Mechanics Configuration
        RoyalPanel(borderColor = RoyalColors.Gold.copy(alpha = 0.55f)) {
            Text(
                text = if (isAr) "إعدادات المرحلة والأهداف" else "Stage Parameters & Goals",
                style = MaterialTheme.typography.titleMedium,
                color = RoyalColors.GoldBright
            )
            Spacer(Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = spec.number.toString(),
                    onValueChange = { raw ->
                        raw.toIntOrNull()?.let { n ->
                            vm.updateEditorDraft(spec.copy(number = n.coerceIn(1, 9999)))
                        }
                    },
                    label = { Text(if (isAr) "رقم المرحلة" else "Level #") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("editor_level_num"),
                    colors = royalTextFieldColors()
                )
                OutlinedTextField(
                    value = spec.chapter.toString(),
                    onValueChange = { raw ->
                        raw.toIntOrNull()?.let { ch ->
                            vm.updateEditorDraft(spec.copy(chapter = ch.coerceIn(1, 100)))
                        }
                    },
                    label = { Text(if (isAr) "الفصل" else "Chapter") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("editor_chapter"),
                    colors = royalTextFieldColors()
                )
                OutlinedTextField(
                    value = spec.coinReward.toString(),
                    onValueChange = { raw ->
                        raw.toIntOrNull()?.let { cr ->
                            vm.updateEditorDraft(spec.copy(coinReward = cr.coerceIn(10, 50000)))
                        }
                    },
                    label = { Text(strings.coinsLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("editor_coins"),
                    colors = royalTextFieldColors()
                )
            }

            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = spec.nameAr,
                    onValueChange = { vm.updateEditorDraft(spec.copy(nameAr = it), recordHistory = false) },
                    label = { Text(if (isAr) "الاسم بالعربية" else "Arabic Name") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = royalTextFieldColors()
                )
                OutlinedTextField(
                    value = spec.nameEn,
                    onValueChange = { vm.updateEditorDraft(spec.copy(nameEn = it), recordHistory = false) },
                    label = { Text(if (isAr) "الاسم بالإنجليزية" else "English Name") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = royalTextFieldColors()
                )
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = "${if (isAr) "الحركات" else "Moves"}: ${spec.moves}",
                style = MaterialTheme.typography.labelLarge,
                color = RoyalColors.Cream
            )
            Slider(
                value = spec.moves.toFloat(),
                onValueChange = { vm.updateEditorDraft(spec.copy(moves = it.toInt().coerceIn(5, 60)), recordHistory = false) },
                valueRange = 5f..60f,
                colors = SliderDefaults.colors(thumbColor = RoyalColors.Gold, activeTrackColor = RoyalColors.Gold)
            )

            // Rows & Cols Selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("${if (isAr) "الصفوف" else "Rows"}: ${spec.rows}", style = MaterialTheme.typography.labelLarge, color = RoyalColors.Cream)
                (6..9).forEach { r ->
                    FilterChip(
                        selected = spec.rows == r,
                        onClick = {
                            val newMask = LevelCatalog.maskForShape(spec.shapeKind, r, spec.cols)
                            vm.updateEditorDraft(resizeAndPruneSpec(spec.copy(rows = r), newMask))
                        },
                        label = { Text("$r") },
                        modifier = Modifier.defaultMinSize(minHeight = 40.dp),
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = RoyalColors.Gold, selectedLabelColor = RoyalColors.NavyDeep)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("${if (isAr) "الأعمدة" else "Cols"}: ${spec.cols}", style = MaterialTheme.typography.labelLarge, color = RoyalColors.Cream)
                (6..9).forEach { c ->
                    FilterChip(
                        selected = spec.cols == c,
                        onClick = {
                            val newMask = LevelCatalog.maskForShape(spec.shapeKind, spec.rows, c)
                            vm.updateEditorDraft(resizeAndPruneSpec(spec.copy(cols = c), newMask))
                        },
                        label = { Text("$c") },
                        modifier = Modifier.defaultMinSize(minHeight = 40.dp),
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = RoyalColors.Gold, selectedLabelColor = RoyalColors.NavyDeep)
                    )
                }
            }

            Spacer(Modifier.height(6.dp))
            Text(if (isAr) "شكل اللوحة" else "Board Shape", style = MaterialTheme.typography.labelLarge, color = RoyalColors.Cream)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                BoardShapeKind.entries.forEach { shape ->
                    FilterChip(
                        selected = spec.shapeKind == shape,
                        onClick = {
                            val newMask = LevelCatalog.maskForShape(shape, spec.rows, spec.cols)
                            vm.updateEditorDraft(resizeAndPruneSpec(spec.copy(shapeKind = shape), newMask))
                        },
                        label = { Text(strings.shapeName(shape)) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = RoyalColors.Cyan, selectedLabelColor = RoyalColors.NavyDeep)
                    )
                }
            }

            Spacer(Modifier.height(6.dp))
            Text(if (isAr) "الجاذبية" else "Gravity", style = MaterialTheme.typography.labelLarge, color = RoyalColors.Cream)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                GravityDirection.entries.forEach { g ->
                    FilterChip(
                        selected = spec.gravityDirection == g,
                        onClick = { vm.updateEditorDraft(spec.copy(gravityDirection = g)) },
                        label = { Text(strings.gravityName(g)) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = RoyalColors.Emerald, selectedLabelColor = RoyalColors.NavyDeep)
                    )
                }
            }

            // Nightmare & Flags
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = spec.nightmareScenario == null,
                    onClick = { vm.updateEditorDraft(spec.copy(nightmareScenario = null, timeLimitSeconds = null)) },
                    label = { Text(if (isAr) "مرحلة عادية" else "Standard") }
                )
                NightmareScenario.entries.forEach { sc ->
                    FilterChip(
                        selected = spec.nightmareScenario == sc,
                        onClick = {
                            vm.updateEditorDraft(
                                spec.copy(
                                    nightmareScenario = sc,
                                    timeLimitSeconds = spec.timeLimitSeconds ?: 90
                                )
                            )
                        },
                        label = { Text(sc.name) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = RoyalColors.Crimson, selectedLabelColor = RoyalColors.Cream)
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(strings.bossStageBadge, style = MaterialTheme.typography.bodyMedium, color = RoyalColors.Cream)
                Switch(
                    checked = spec.isBossStage,
                    onCheckedChange = { vm.updateEditorDraft(spec.copy(isBossStage = it)) },
                    colors = SwitchDefaults.colors(checkedThumbColor = RoyalColors.NavyDeep, checkedTrackColor = RoyalColors.Amethyst)
                )
            }

            // Goals Section
            Spacer(Modifier.height(8.dp))
            Text(strings.goals, style = MaterialTheme.typography.titleSmall, color = RoyalColors.GoldBright)
            spec.goals.forEachIndexed { idx, goal ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = RoyalColors.NavyCard,
                    border = BorderStroke(1.dp, RoyalColors.Gold.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GoalBadgeIcon(goal = goal)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${goal.pieceType?.name ?: goal.obstacleKind?.name ?: "GOAL"} ×${goal.targetCount}",
                            style = MaterialTheme.typography.labelLarge,
                            color = RoyalColors.Cream,
                            modifier = Modifier.weight(1f)
                        )
                        RoyalButton(
                            text = "-1",
                            onClick = {
                                val nextList = spec.goals.toMutableList()
                                val nextCount = (goal.targetCount - 1).coerceAtLeast(1)
                                nextList[idx] = goal.copy(targetCount = nextCount)
                                vm.updateEditorDraft(spec.copy(goals = nextList))
                            },
                            tone = RoyalButtonTone.NAVY,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            testTag = "goal_dec_$idx"
                        )
                        Spacer(Modifier.width(4.dp))
                        RoyalButton(
                            text = "+5",
                            onClick = {
                                val nextList = spec.goals.toMutableList()
                                nextList[idx] = goal.copy(targetCount = goal.targetCount + 5)
                                vm.updateEditorDraft(spec.copy(goals = nextList))
                            },
                            tone = RoyalButtonTone.NAVY,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            testTag = "goal_inc_$idx"
                        )
                        if (spec.goals.size > 1) {
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = if (isAr) "حذف الهدف" else "Remove goal",
                                tint = RoyalColors.Crimson,
                                modifier = Modifier
                                    .size(26.dp)
                                    .clickable {
                                        vm.updateEditorDraft(spec.copy(goals = spec.goals.filterIndexed { i, _ -> i != idx }))
                                    }
                            )
                        }
                    }
                }
            }

            // Quick Add Goal Buttons
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PieceType.ALL.forEach { pt ->
                    Surface(
                        onClick = {
                            if (spec.goals.size < 4) {
                                vm.updateEditorDraft(spec.copy(goals = spec.goals + LevelGoal(pieceType = pt, targetCount = 15)))
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = RoyalColors.NavyElevated,
                        border = BorderStroke(1.dp, RoyalColors.Gold.copy(alpha = 0.4f))
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Add, contentDescription = null, tint = RoyalColors.Gold, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(pt.name.substringAfter('_'), style = MaterialTheme.typography.labelSmall, color = RoyalColors.Cream)
                        }
                    }
                }
                ObstacleGoalKind.entries.forEach { gk ->
                    Surface(
                        onClick = {
                            if (spec.goals.size < 4) {
                                val count = if (gk == ObstacleGoalKind.SCORE) 2500 else 2
                                vm.updateEditorDraft(spec.copy(goals = spec.goals + LevelGoal(obstacleKind = gk, targetCount = count)))
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = RoyalColors.NavyElevated,
                        border = BorderStroke(1.dp, RoyalColors.Cyan.copy(alpha = 0.4f))
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Add, contentDescription = null, tint = RoyalColors.Cyan, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(strings.obstacleGoalLabel(gk), style = MaterialTheme.typography.labelSmall, color = RoyalColors.Cream)
                        }
                    }
                }
            }
        }

        // Bottom Editor Action Bar (Save Draft / Publish / Playtest)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RoyalButton(
                text = if (isAr) "حفظ مسودة" else "Save Draft",
                onClick = {
                    vm.saveEditorDraft()
                    statusNotice = if (isAr) "تم حفظ المسودة محلياً" else "Draft saved locally"
                },
                modifier = Modifier.weight(1f),
                tone = RoyalButtonTone.NAVY,
                icon = Icons.Filled.Save,
                testTag = "editor_save_draft_button"
            )
            RoyalButton(
                text = if (isAr) "نشر للخريطة" else "Publish",
                onClick = {
                    val res = vm.publishEditorLevel()
                    statusNotice = if (res.isValid) {
                        if (isAr) "تم نشر المرحلة #${spec.number} بنجاح!" else "Published level #${spec.number}!"
                    } else null
                },
                enabled = validation.isValid,
                modifier = Modifier.weight(1f),
                tone = RoyalButtonTone.EMERALD,
                icon = Icons.Filled.Publish,
                testTag = "editor_publish_button"
            )
        }
        RoyalButton(
            text = if (isAr) "اختبار المرحلة باللعب الحقيقي" else "Playtest Live in Engine",
            onClick = { vm.playtestEditorLevel(spec) },
            enabled = validation.isValid,
            modifier = Modifier.fillMaxWidth(),
            tone = RoyalButtonTone.GOLD,
            icon = Icons.Filled.PlayArrow,
            testTag = "editor_playtest_button"
        )
    }
}

@Composable
private fun BrushToolChip(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .defaultMinSize(minHeight = 42.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) accent else RoyalColors.NavyCard,
        border = BorderStroke(1.2.dp, accent.copy(alpha = if (selected) 1f else 0.55f))
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = if (selected) RoyalColors.NavyDeep else RoyalColors.Cream,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun applyEditorCellTap(
    spec: EditableLevelSpec,
    resolvedMask: List<List<Boolean>>,
    coord: GridCoord,
    brush: EditorBrushTool,
    pendingPortal: GridCoord?,
    onSetPendingPortal: (GridCoord?) -> Unit
): EditableLevelSpec {
    val key = coordKey(coord.row, coord.col)
    return when (brush) {
        EditorBrushTool.ToggleHole -> {
            val nextMask = resolvedMask.mapIndexed { r, rowList ->
                rowList.mapIndexed { c, active ->
                    if (r == coord.row && c == coord.col) !active else active
                }
            }
            resizeAndPruneSpec(spec, nextMask)
        }
        EditorBrushTool.EraseCellItems -> {
            val nextObs = spec.initialObstacles.toMutableMap().apply { remove(key) }
            val nextPortals = spec.portals.filterKeys { it != key }
                .filterValues { it != coord }
            val nextChests = spec.initialChestCoords.filter { it != key }
            val nextDrops = spec.chestDropCoords.filter { it != key }
            spec.copy(
                initialObstacles = nextObs,
                portals = nextPortals,
                initialChestCoords = nextChests,
                chestDropCoords = nextDrops
            )
        }
        is EditorBrushTool.PaintObstacle -> {
            if (!resolvedMask[coord.row][coord.col]) return spec
            val nextObs = spec.initialObstacles.toMutableMap()
            if (nextObs[key] == brush.obstacle) {
                nextObs.remove(key)
            } else {
                nextObs[key] = brush.obstacle
            }
            spec.copy(initialObstacles = nextObs)
        }
        EditorBrushTool.PaintPortalPair -> {
            if (!resolvedMask[coord.row][coord.col]) return spec
            if (pendingPortal == null) {
                onSetPendingPortal(coord)
                spec
            } else if (pendingPortal == coord) {
                onSetPendingPortal(null)
                spec
            } else {
                val entryKey = coordKey(pendingPortal.row, pendingPortal.col)
                val nextPortals = spec.portals.toMutableMap().apply { put(entryKey, coord) }
                onSetPendingPortal(null)
                spec.copy(portals = nextPortals)
            }
        }
        EditorBrushTool.PaintChestInitial -> {
            if (!resolvedMask[coord.row][coord.col]) return spec
            val next = if (key in spec.initialChestCoords) {
                spec.initialChestCoords - key
            } else {
                spec.initialChestCoords + key
            }
            spec.copy(initialChestCoords = next)
        }
        EditorBrushTool.PaintChestDrop -> {
            if (!resolvedMask[coord.row][coord.col]) return spec
            val next = if (key in spec.chestDropCoords) {
                spec.chestDropCoords - key
            } else {
                spec.chestDropCoords + key
            }
            spec.copy(chestDropCoords = next)
        }
    }
}

private fun resizeAndPruneSpec(spec: EditableLevelSpec, newMask: List<List<Boolean>>): EditableLevelSpec {
    fun validKey(k: String): Boolean {
        val parts = k.split(',')
        val r = parts.getOrNull(0)?.toIntOrNull() ?: return false
        val c = parts.getOrNull(1)?.toIntOrNull() ?: return false
        return r in newMask.indices && c in newMask[r].indices && newMask[r][c]
    }
    return spec.copy(
        cellMask = newMask,
        initialObstacles = spec.initialObstacles.filterKeys { validKey(it) },
        initialChestCoords = spec.initialChestCoords.filter { validKey(it) },
        chestDropCoords = spec.chestDropCoords.filter { validKey(it) },
        portals = spec.portals.filter { (k, v) ->
            validKey(k) && v.row in newMask.indices && v.col in newMask[v.row].indices && newMask[v.row][v.col]
        }
    )
}

private fun obstacleColor(obs: ObstacleType): Color = when (obs) {
    ObstacleType.ICE -> RoyalColors.Cyan
    ObstacleType.CRATE_1, ObstacleType.CRATE_2 -> Color(0xFFD08A45)
    ObstacleType.ROYAL_LOCK -> RoyalColors.Gold
    ObstacleType.STONE_BARRIER -> RoyalColors.Slate
    ObstacleType.MAGICAL_SEAL -> RoyalColors.Amethyst
    ObstacleType.FIRE_CELL -> RoyalColors.Crimson
    ObstacleType.WATER_CELL -> Color(0xFF42A5FF)
    ObstacleType.MONSTER_BLOCKER, ObstacleType.MOVING_HAZARD -> RoyalColors.CrimsonDeep
    ObstacleType.NONE -> RoyalColors.NavyCard
}

private fun obstacleCode(obs: ObstacleType): String = when (obs) {
    ObstacleType.ICE -> "ICE"
    ObstacleType.CRATE_1 -> "CR1"
    ObstacleType.CRATE_2 -> "CR2"
    ObstacleType.ROYAL_LOCK -> "LCK"
    ObstacleType.STONE_BARRIER -> "STN"
    ObstacleType.MAGICAL_SEAL -> "SL"
    ObstacleType.FIRE_CELL -> "FIR"
    ObstacleType.WATER_CELL -> "WTR"
    ObstacleType.MONSTER_BLOCKER -> "MNS"
    ObstacleType.MOVING_HAZARD -> "HZD"
    ObstacleType.NONE -> ""
}

private fun obstacleShortLabel(obs: ObstacleType, isAr: Boolean): String = when (obs) {
    ObstacleType.ICE -> if (isAr) "جليد" else "Ice"
    ObstacleType.CRATE_1 -> if (isAr) "صندوق ١" else "Crate 1"
    ObstacleType.CRATE_2 -> if (isAr) "صندوق ٢" else "Crate 2"
    ObstacleType.ROYAL_LOCK -> if (isAr) "قفل" else "Lock"
    ObstacleType.STONE_BARRIER -> if (isAr) "حجر" else "Stone"
    ObstacleType.MAGICAL_SEAL -> if (isAr) "ختم" else "Seal"
    ObstacleType.FIRE_CELL -> if (isAr) "نار" else "Fire"
    ObstacleType.WATER_CELL -> if (isAr) "ماء" else "Water"
    ObstacleType.MONSTER_BLOCKER -> if (isAr) "وحش" else "Monster"
    ObstacleType.MOVING_HAZARD -> if (isAr) "خطر متحرك" else "Hazard"
    ObstacleType.NONE -> ""
}
