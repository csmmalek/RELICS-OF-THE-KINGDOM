package com.example.relics.engine

import com.example.relics.model.BoardPiece
import com.example.relics.model.GravityDirection
import com.example.relics.model.GridCoord
import com.example.relics.model.HintPair
import com.example.relics.model.LevelDefinition
import com.example.relics.model.ObstacleGoalKind
import com.example.relics.model.ObstacleType
import com.example.relics.model.PieceType
import com.example.relics.model.SpecialType
import com.example.relics.model.coordKey
import com.example.relics.model.parseCoordKey
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.abs

object Match3Engine {
    private val nextPieceIdCounter = AtomicLong(1L)

    fun newPiece(
        type: PieceType,
        special: SpecialType = SpecialType.NONE,
        isChest: Boolean = false
    ): BoardPiece = BoardPiece(
        id = nextPieceIdCounter.getAndIncrement(),
        type = type,
        special = special,
        isChest = isChest
    )

    fun isInsideMask(mask: List<List<Boolean>>, row: Int, col: Int): Boolean =
        row in mask.indices && col in (mask.getOrNull(row)?.indices ?: IntRange.EMPTY) && mask[row][col]

    fun isSolidBlocker(obs: ObstacleType): Boolean = when (obs) {
        ObstacleType.CRATE_1,
        ObstacleType.CRATE_2,
        ObstacleType.STONE_BARRIER,
        ObstacleType.MAGICAL_SEAL,
        ObstacleType.MONSTER_BLOCKER -> true
        else -> false
    }

    fun isPinnedObstacle(obs: ObstacleType): Boolean =
        isSolidBlocker(obs) || obs == ObstacleType.ROYAL_LOCK

    fun canSwapCell(
        obstacles: List<List<ObstacleType>>,
        mask: List<List<Boolean>>,
        coord: GridCoord
    ): Boolean {
        if (!isInsideMask(mask, coord.row, coord.col)) return false
        val obs = obstacles.getOrNull(coord.row)?.getOrNull(coord.col) ?: ObstacleType.NONE
        if (isSolidBlocker(obs)) return false
        return obs != ObstacleType.ROYAL_LOCK && obs != ObstacleType.MOVING_HAZARD
    }

    fun createInitialObstacles(level: LevelDefinition): List<List<ObstacleType>> =
        List(level.rows) { r ->
            List(level.cols) { c ->
                if (!isInsideMask(level.cellMask, r, c)) ObstacleType.NONE
                else level.initialObstacles[coordKey(r, c)] ?: ObstacleType.NONE
            }
        }

    fun areAdjacent(a: GridCoord, b: GridCoord): Boolean =
        abs(a.row - b.row) + abs(a.col - b.col) == 1

    data class MatchCluster(
        val cells: List<GridCoord>,
        val cellKeys: Set<String>,
        val pieceType: PieceType,
        val spawnedSpecial: SpecialType,
        val spawnCoord: GridCoord
    )

    data class MatchAnalysis(
        val clusters: List<MatchCluster>,
        val allMatchedKeys: Set<String>
    )

    private fun isMatchable(piece: BoardPiece?): Boolean =
        piece != null && !piece.isChest && piece.special != SpecialType.KINGS_SEAL

    fun analyzeMatches(
        board: List<List<BoardPiece?>>,
        mask: List<List<Boolean>>? = null,
        preferredSpawnKeys: Set<String> = emptySet()
    ): MatchAnalysis {
        val rows = board.size
        val cols = board.firstOrNull()?.size ?: 0
        if (rows == 0 || cols == 0) return MatchAnalysis(emptyList(), emptySet())

        val horizontalRuns = mutableListOf<List<GridCoord>>()
        val verticalRuns = mutableListOf<List<GridCoord>>()

        for (r in 0 until rows) {
            var c = 0
            while (c < cols) {
                if (mask != null && !isInsideMask(mask, r, c)) {
                    c++
                    continue
                }
                val startPiece = board[r][c]
                if (!isMatchable(startPiece) || startPiece == null) {
                    c++
                    continue
                }
                val run = mutableListOf(GridCoord(r, c))
                var nc = c + 1
                while (nc < cols) {
                    if (mask != null && !isInsideMask(mask, r, nc)) break
                    val p = board[r][nc]
                    if (isMatchable(p) && p != null && p.type == startPiece.type) {
                        run.add(GridCoord(r, nc))
                        nc++
                    } else break
                }
                if (run.size >= 3) horizontalRuns.add(run)
                c = nc
            }
        }

        for (c in 0 until cols) {
            var r = 0
            while (r < rows) {
                if (mask != null && !isInsideMask(mask, r, c)) {
                    r++
                    continue
                }
                val startPiece = board[r][c]
                if (!isMatchable(startPiece) || startPiece == null) {
                    r++
                    continue
                }
                val run = mutableListOf(GridCoord(r, c))
                var nr = r + 1
                while (nr < rows) {
                    if (mask != null && !isInsideMask(mask, nr, c)) break
                    val p = board[nr][c]
                    if (isMatchable(p) && p != null && p.type == startPiece.type) {
                        run.add(GridCoord(nr, c))
                        nr++
                    } else break
                }
                if (run.size >= 3) verticalRuns.add(run)
                r = nr
            }
        }

        // مربعات 2×2 من نفس النوع (لا تتبع أي صف/عمود ≥3) تولّد «كرة طائرة».
        val runKeys = hashSetOf<String>()
        horizontalRuns.forEach { run -> run.forEach { runKeys.add(coordKey(it.row, it.col)) } }
        verticalRuns.forEach { run -> run.forEach { runKeys.add(coordKey(it.row, it.col)) } }
        val squareClusters = mutableListOf<MatchCluster>()
        val overlapSquares = mutableListOf<List<GridCoord>>()
        val squareUsed = hashSetOf<String>()
        for (r in 0 until rows - 1) {
            for (c in 0 until cols - 1) {
                val quad = listOf(GridCoord(r, c), GridCoord(r, c + 1), GridCoord(r + 1, c), GridCoord(r + 1, c + 1))
                if (quad.any { (mask != null && !isInsideMask(mask, it.row, it.col)) }) continue
                val pcs = quad.map { board[it.row][it.col] }
                if (pcs.any { !isMatchable(it) || it!!.special != SpecialType.NONE }) continue
                val t = pcs[0]!!.type
                if (pcs.any { it!!.type != t }) continue
                val keys = quad.map { coordKey(it.row, it.col) }
                if (keys.any { it in squareUsed }) continue
                if (keys.any { it in runKeys }) {
                    // مربع 2×2 متداخل مع صف/عمود (شكل P من ٥ قطع…): يُضمّ للمجموعة ويصنع مروحة إن لم تصنع خاصة أقوى.
                    overlapSquares.add(quad)
                    squareUsed.addAll(keys)
                    continue
                }
                squareUsed.addAll(keys)
                val spawn = quad.firstOrNull { coordKey(it.row, it.col) in preferredSpawnKeys } ?: quad[2]
                squareClusters.add(MatchCluster(quad, keys.toSet(), t, SpecialType.PROPELLER, spawn))
            }
        }

        if (horizontalRuns.isEmpty() && verticalRuns.isEmpty()) {
            if (squareClusters.isEmpty()) return MatchAnalysis(emptyList(), emptySet())
            val keys = linkedSetOf<String>()
            squareClusters.forEach { keys.addAll(it.cellKeys) }
            return MatchAnalysis(squareClusters, keys)
        }

        data class TaggedRun(
            val cells: List<GridCoord>,
            val keys: Set<String>,
            val isHorizontal: Boolean,
            val type: PieceType
        )

        val allRuns = buildList {
            horizontalRuns.forEach { cells ->
                add(
                    TaggedRun(
                        cells = cells,
                        keys = cells.map { coordKey(it.row, it.col) }.toSet(),
                        isHorizontal = true,
                        type = board[cells[0].row][cells[0].col]!!.type
                    )
                )
            }
            verticalRuns.forEach { cells ->
                add(
                    TaggedRun(
                        cells = cells,
                        keys = cells.map { coordKey(it.row, it.col) }.toSet(),
                        isHorizontal = false,
                        type = board[cells[0].row][cells[0].col]!!.type
                    )
                )
            }
        }

        val visited = BooleanArray(allRuns.size)
        val clusters = mutableListOf<MatchCluster>()

        for (i in allRuns.indices) {
            if (visited[i]) continue
            val queue = ArrayDeque<Int>()
            val groupIndices = mutableListOf<Int>()
            queue.addLast(i)
            visited[i] = true

            while (queue.isNotEmpty()) {
                val cur = queue.removeFirst()
                groupIndices.add(cur)
                for (j in allRuns.indices) {
                    if (!visited[j] && allRuns[j].type == allRuns[cur].type) {
                        if (allRuns[j].keys.any { it in allRuns[cur].keys }) {
                            visited[j] = true
                            queue.addLast(j)
                        }
                    }
                }
            }

            val mergedKeySet = linkedSetOf<String>()
            val mergedCells = mutableListOf<GridCoord>()
            var hasHoriz = false
            var hasVert = false
            var maxRunLen = 0

            for (idx in groupIndices) {
                val run = allRuns[idx]
                if (run.isHorizontal) hasHoriz = true else hasVert = true
                if (run.cells.size > maxRunLen) maxRunLen = run.cells.size
                for (cell in run.cells) {
                    val key = coordKey(cell.row, cell.col)
                    if (mergedKeySet.add(key)) mergedCells.add(cell)
                }
            }

            val special = when {
                maxRunLen >= 5 -> SpecialType.KINGS_SEAL
                hasHoriz && hasVert -> SpecialType.SIEGE_BOMB
                maxRunLen == 4 -> if (hasHoriz) SpecialType.LIGHTNING_V else SpecialType.LIGHTNING_H
                else -> SpecialType.NONE
            }

            val spawnAt = mergedCells.firstOrNull { coordKey(it.row, it.col) in preferredSpawnKeys }
                ?: mergedCells[mergedCells.size / 2]

            clusters.add(
                MatchCluster(
                    cells = mergedCells,
                    cellKeys = mergedKeySet,
                    pieceType = allRuns[groupIndices[0]].type,
                    spawnedSpecial = special,
                    spawnCoord = spawnAt
                )
            )
        }

        for (quad in overlapSquares) {
            val qKeys = quad.map { coordKey(it.row, it.col) }.toSet()
            val qType = board[quad[0].row][quad[0].col]!!.type
            val idx = clusters.indexOfFirst { it.pieceType == qType && it.cellKeys.any { k -> k in qKeys } }
            if (idx < 0) continue
            val c = clusters[idx]
            val mergedKeys = linkedSetOf<String>().apply { addAll(c.cellKeys); addAll(qKeys) }
            val mergedCells = c.cells + quad.filter { coordKey(it.row, it.col) !in c.cellKeys }
            clusters[idx] = c.copy(
                cells = mergedCells,
                cellKeys = mergedKeys,
                spawnedSpecial = if (c.spawnedSpecial == SpecialType.NONE) SpecialType.PROPELLER else c.spawnedSpecial
            )
        }
        clusters.addAll(squareClusters)
        val allMatchedKeys = linkedSetOf<String>()
        clusters.forEach { allMatchedKeys.addAll(it.cellKeys) }
        return MatchAnalysis(clusters, allMatchedKeys)
    }

    fun areaRadius(center: GridCoord, radius: Int, mask: List<List<Boolean>>): List<GridCoord> =
        buildList {
            for (r in (center.row - radius)..(center.row + radius)) {
                for (c in (center.col - radius)..(center.col + radius)) {
                    if (isInsideMask(mask, r, c)) add(GridCoord(r, c))
                }
            }
        }

    fun area3x3(center: GridCoord, mask: List<List<Boolean>>): List<GridCoord> =
        areaRadius(center, 1, mask)

    /** نصف قطر انفجار TNT (قنبلة الحصار) كما في Royal Match: 5×5. */
    const val TNT_RADIUS = 2
    /** دمج TNT مع TNT: نصف قطر 4 (9×9). */
    const val TNT_DOUBLE_RADIUS = 4

    fun areaTnt(center: GridCoord, mask: List<List<Boolean>>): List<GridCoord> =
        areaRadius(center, TNT_RADIUS, mask)

    /** أكثر نوع قطع انتشاراً على اللوحة (التعادل بحسب ترتيب النوع) — يُستخدم مع الكرة الملونة. */
    fun mostCommonType(board: List<List<BoardPiece?>>, mask: List<List<Boolean>>): PieceType? {
        val counts = mutableMapOf<PieceType, Int>()
        for (r in board.indices) for (c in board[r].indices) {
            val p = board[r][c]
            if (isInsideMask(mask, r, c) && p != null && !p.isChest && p.special != SpecialType.KINGS_SEAL) {
                counts[p.type] = (counts[p.type] ?: 0) + 1
            }
        }
        return counts.entries
            .sortedWith(compareByDescending<Map.Entry<PieceType, Int>> { it.value }.thenBy { it.key.ordinal })
            .firstOrNull()?.key
    }

    data class SpecialComboResult(
        val clearedKeys: Set<String>,
        val triggeredBombs: List<GridCoord>,
        val triggeredRows: List<Int>,
        val triggeredCols: List<Int>,
        val triggeredSealCoord: GridCoord?,
        /** رحلات الكرة الطائرة: (نقطة الانطلاق، الهدف). */
        val propellerFlights: List<Pair<GridCoord, GridCoord>> = emptyList()
    )

    /**
     * يحدّد هدف الكرة الطائرة بشكل حتمي: أقرب عائق (الأقرب مسافةً ثم الصف ثم العمود)،
     * وإلا أقرب قطعة خاصة، وإلا أقرب قطعة عادية بعد الجوار المباشر. [exclude] أهداف سبق اختيارها.
     */
    fun pickPropellerTarget(
        from: GridCoord,
        board: List<List<BoardPiece?>>,
        mask: List<List<Boolean>>,
        obstacles: List<List<ObstacleType>>?,
        exclude: Set<String> = emptySet()
    ): GridCoord? {
        var best: GridCoord? = null
        var bestRank = Int.MAX_VALUE
        for (r in board.indices) {
            for (c in board[r].indices) {
                if (!isInsideMask(mask, r, c)) continue
                val key = coordKey(r, c)
                if (key in exclude || (r == from.row && c == from.col)) continue
                val p = board[r][c] ?: continue
                val dist = abs(r - from.row) + abs(c - from.col)
                val hasObstacle = obstacles?.getOrNull(r)?.getOrNull(c).let { it != null && it != ObstacleType.NONE }
                val tier = when {
                    hasObstacle -> 0
                    p.special != SpecialType.NONE -> 1
                    dist >= 2 -> 2
                    else -> 3
                }
                val rank = tier * 1_000_000 + dist * 10_000 + r * 100 + c
                if (rank < bestRank) {
                    bestRank = rank
                    best = GridCoord(r, c)
                }
            }
        }
        return best
    }

    fun resolveSpecialSwap(
        board: List<List<BoardPiece?>>,
        mask: List<List<Boolean>>,
        a: GridCoord,
        b: GridCoord,
        obstacles: List<List<ObstacleType>>? = null,
        sealCharges: Int = 1
    ): SpecialComboResult? {
        val rowsCount = board.size
        val colsCount = board.firstOrNull()?.size ?: 0
        val pieceA = board.getOrNull(a.row)?.getOrNull(a.col) ?: return null
        val pieceB = board.getOrNull(b.row)?.getOrNull(b.col) ?: return null
        if (pieceA.isChest || pieceB.isChest) return null

        val spA = pieceA.special
        val spB = pieceB.special
        if (spA == SpecialType.NONE && spB == SpecialType.NONE) return null

        if ((spA == SpecialType.PROPELLER || spB == SpecialType.PROPELLER) &&
            spA != SpecialType.KINGS_SEAL && spB != SpecialType.KINGS_SEAL
        ) {
            val propCoord = if (spA == SpecialType.PROPELLER) a else b
            val other = if (spA == SpecialType.PROPELLER) spB else spA
            val cleared = linkedSetOf(coordKey(a.row, a.col), coordKey(b.row, b.col))
            val bombs = mutableListOf<GridCoord>()
            val rows = mutableListOf<Int>()
            val cols = mutableListOf<Int>()
            val flights = mutableListOf<Pair<GridCoord, GridCoord>>()
            fun cross(c: GridCoord) {
                cleared.add(coordKey(c.row, c.col))
                listOf(GridCoord(c.row - 1, c.col), GridCoord(c.row + 1, c.col), GridCoord(c.row, c.col - 1), GridCoord(c.row, c.col + 1))
                    .filter { isInsideMask(mask, it.row, it.col) }.forEach { cleared.add(coordKey(it.row, it.col)) }
            }
            val flightCount = if (other == SpecialType.PROPELLER) 3 else 1
            val picked = hashSetOf(coordKey(a.row, a.col), coordKey(b.row, b.col))
            repeat(flightCount) {
                val t = pickPropellerTarget(propCoord, board, mask, obstacles, picked) ?: return@repeat
                picked.add(coordKey(t.row, t.col))
                flights.add(propCoord to t)
                cross(t)
                when (other) {
                    SpecialType.SIEGE_BOMB -> {
                        bombs.add(t)
                        areaTnt(t, mask).forEach { cleared.add(coordKey(it.row, it.col)) }
                    }
                    SpecialType.LIGHTNING_H -> {
                        rows.add(t.row)
                        for (c in 0 until colsCount) if (isInsideMask(mask, t.row, c)) cleared.add(coordKey(t.row, c))
                    }
                    SpecialType.LIGHTNING_V -> {
                        cols.add(t.col)
                        for (r in 0 until rowsCount) if (isInsideMask(mask, r, t.col)) cleared.add(coordKey(r, t.col))
                    }
                    else -> Unit
                }
            }
            if (other == SpecialType.NONE) cross(propCoord)
            return SpecialComboResult(cleared, bombs, rows, cols, null, flights)
        }

        if (spA == SpecialType.KINGS_SEAL && spB == SpecialType.KINGS_SEAL) {
            val all = linkedSetOf<String>()
            for (r in 0 until rowsCount) {
                for (c in 0 until colsCount) {
                    if (isInsideMask(mask, r, c)) all.add(coordKey(r, c))
                }
            }
            return SpecialComboResult(all, listOf(a, b), listOf(a.row, b.row), listOf(a.col, b.col), b)
        }

        if (spA == SpecialType.KINGS_SEAL || spB == SpecialType.KINGS_SEAL) {
            val sealCoord = if (spA == SpecialType.KINGS_SEAL) a else b
            val partner = if (spA == SpecialType.KINGS_SEAL) pieceB else pieceA
            val partnerCoord = if (spA == SpecialType.KINGS_SEAL) b else a

            val cleared = linkedSetOf(
                coordKey(sealCoord.row, sealCoord.col),
                coordKey(partnerCoord.row, partnerCoord.col)
            )
            val rows = mutableListOf<Int>()
            val cols = mutableListOf<Int>()
            val bombs = mutableListOf<GridCoord>()

            // كرة + قطعة عادية: تمسح كل قطع لون الشريك. كرة + قطعة خاصة (صاروخ/TNT/مروحة):
            // تُحوَّل قطع أكثر لون انتشاراً على اللوحة إلى تلك القطعة الخاصة وتنفجر (كما في Royal Match).
            val partnerIsSpecial = partner.special != SpecialType.NONE
            val targetType = if (partnerIsSpecial) (mostCommonType(board, mask) ?: partner.type) else partner.type
            val flights = mutableListOf<Pair<GridCoord, GridCoord>>()
            val propCells = mutableListOf<GridCoord>()
            for (r in 0 until rowsCount) {
                for (c in 0 until colsCount) {
                    if (!isInsideMask(mask, r, c)) continue
                    val p = board[r][c]
                    if (p != null && !p.isChest && p.special != SpecialType.KINGS_SEAL && p.type == targetType) {
                        val coord = GridCoord(r, c)
                        cleared.add(coordKey(r, c))
                        if (partnerIsSpecial) {
                            when (partner.special) {
                                SpecialType.LIGHTNING_H -> rows.add(r)
                                SpecialType.LIGHTNING_V -> cols.add(c)
                                SpecialType.SIEGE_BOMB -> bombs.add(coord)
                                SpecialType.PROPELLER -> propCells.add(coord)
                                else -> Unit
                            }
                        }
                    }
                }
            }
            if (propCells.isNotEmpty()) {
                val picked = hashSetOf<String>()
                cleared.forEach { picked.add(it) }
                for (src in propCells) {
                    listOf(GridCoord(src.row - 1, src.col), GridCoord(src.row + 1, src.col), GridCoord(src.row, src.col - 1), GridCoord(src.row, src.col + 1))
                        .filter { isInsideMask(mask, it.row, it.col) }.forEach { cleared.add(coordKey(it.row, it.col)) }
                    val t = pickPropellerTarget(src, board, mask, obstacles, picked) ?: continue
                    picked.add(coordKey(t.row, t.col))
                    flights.add(src to t)
                    cleared.add(coordKey(t.row, t.col))
                }
            }
            if (sealCharges >= 2) {
                // الشحنة الثانية: أكثر نوع آخر انتشاراً على اللوحة يُمسح أيضاً.
                val counts = mutableMapOf<PieceType, Int>()
                for (r in 0 until rowsCount) for (c in 0 until colsCount) {
                    val p = board[r][c]
                    if (isInsideMask(mask, r, c) && p != null && !p.isChest && p.type != targetType) {
                        counts[p.type] = (counts[p.type] ?: 0) + 1
                    }
                }
                val second = counts.entries.sortedWith(compareByDescending<Map.Entry<PieceType, Int>> { it.value }.thenBy { it.key.ordinal }).firstOrNull()?.key
                if (second != null) {
                    for (r in 0 until rowsCount) for (c in 0 until colsCount) {
                        val p = board[r][c]
                        if (isInsideMask(mask, r, c) && p != null && !p.isChest && p.type == second) cleared.add(coordKey(r, c))
                    }
                }
            }
            rows.forEach { r ->
                for (c in 0 until colsCount) if (isInsideMask(mask, r, c)) cleared.add(coordKey(r, c))
            }
            cols.forEach { c ->
                for (r in 0 until rowsCount) if (isInsideMask(mask, r, c)) cleared.add(coordKey(r, c))
            }
            bombs.forEach { center ->
                areaTnt(center, mask).forEach { cell -> cleared.add(coordKey(cell.row, cell.col)) }
            }
            return SpecialComboResult(cleared, bombs, rows, cols, sealCoord, flights)
        }

        if (spA != SpecialType.NONE && spB != SpecialType.NONE) {
            val cleared = linkedSetOf<String>()
            val bombs = mutableListOf<GridCoord>()
            val rows = mutableListOf<Int>()
            val cols = mutableListOf<Int>()

            val isBombLightning =
                (spA == SpecialType.SIEGE_BOMB && (spB == SpecialType.LIGHTNING_H || spB == SpecialType.LIGHTNING_V)) ||
                    (spB == SpecialType.SIEGE_BOMB && (spA == SpecialType.LIGHTNING_H || spA == SpecialType.LIGHTNING_V))

            when {
                spA == SpecialType.SIEGE_BOMB && spB == SpecialType.SIEGE_BOMB -> {
                    areaRadius(b, TNT_DOUBLE_RADIUS, mask).forEach { cleared.add(coordKey(it.row, it.col)) }
                    bombs.add(b)
                }
                isBombLightning -> {
                    for (dr in -1..1) {
                        val rr = (b.row + dr).coerceIn(0, rowsCount - 1)
                        rows.add(rr)
                        for (c in 0 until colsCount) if (isInsideMask(mask, rr, c)) cleared.add(coordKey(rr, c))
                    }
                    for (dc in -1..1) {
                        val cc = (b.col + dc).coerceIn(0, colsCount - 1)
                        cols.add(cc)
                        for (r in 0 until rowsCount) if (isInsideMask(mask, r, cc)) cleared.add(coordKey(r, cc))
                    }
                    bombs.add(b)
                }
                else -> {
                    rows.add(b.row)
                    cols.add(b.col)
                    for (c in 0 until colsCount) if (isInsideMask(mask, b.row, c)) cleared.add(coordKey(b.row, c))
                    for (r in 0 until rowsCount) if (isInsideMask(mask, r, b.col)) cleared.add(coordKey(r, b.col))
                }
            }
            return SpecialComboResult(cleared, bombs, rows, cols, null)
        }
        // Single special swapped with a normal tile (Royal Match style immediate detonation!)
        val singleCoord: GridCoord?
        val singleSpecial: SpecialType
        when {
            spA != SpecialType.NONE -> {
                singleCoord = a
                singleSpecial = spA
            }
            spB != SpecialType.NONE -> {
                singleCoord = b
                singleSpecial = spB
            }
            else -> {
                singleCoord = null
                singleSpecial = SpecialType.NONE
            }
        }
        if (singleCoord != null && singleSpecial != SpecialType.NONE) {
            val cleared = linkedSetOf(coordKey(singleCoord.row, singleCoord.col))
            val bombs = mutableListOf<GridCoord>()
            val rows = mutableListOf<Int>()
            val cols = mutableListOf<Int>()
            when (singleSpecial) {
                SpecialType.LIGHTNING_H -> {
                    rows.add(singleCoord.row)
                    for (c in 0 until colsCount) {
                        if (isInsideMask(mask, singleCoord.row, c)) cleared.add(coordKey(singleCoord.row, c))
                    }
                }
                SpecialType.LIGHTNING_V -> {
                    cols.add(singleCoord.col)
                    for (r in 0 until rowsCount) {
                        if (isInsideMask(mask, r, singleCoord.col)) cleared.add(coordKey(r, singleCoord.col))
                    }
                }
                SpecialType.SIEGE_BOMB -> {
                    bombs.add(singleCoord)
                    areaTnt(singleCoord, mask).forEach { cell -> cleared.add(coordKey(cell.row, cell.col)) }
                }
                SpecialType.KINGS_SEAL, SpecialType.PROPELLER, SpecialType.NONE -> Unit
            }
            if (cleared.size > 1 || bombs.isNotEmpty() || rows.isNotEmpty() || cols.isNotEmpty()) {
                return SpecialComboResult(cleared, bombs, rows, cols, null)
            }
        }
        return null
    }

    data class ExpandedClear(
        val allClearedKeys: Set<String>,
        val bombCenters: List<GridCoord>,
        val lightningRows: List<Int>,
        val lightningCols: List<Int>,
        val sealCoords: List<GridCoord>,
        val propellerFlights: List<Pair<GridCoord, GridCoord>> = emptyList()
    )

    fun expandSpecialChains(
        initialKeys: Set<String>,
        board: List<List<BoardPiece?>>,
        mask: List<List<Boolean>>,
        obstacles: List<List<ObstacleType>>? = null,
        sealCharges: Int = 1
    ): ExpandedClear {
        val rowsCount = board.size
        val colsCount = board.firstOrNull()?.size ?: 0
        val cleared = linkedSetOf<String>()
        val queue = ArrayDeque<GridCoord>()

        for (key in initialKeys) {
            val coord = parseCoordKey(key)
            if (isInsideMask(mask, coord.row, coord.col)) {
                cleared.add(key)
                queue.addLast(coord)
            }
        }

        val processedSpecials = hashSetOf<String>()
        val bombs = mutableListOf<GridCoord>()
        val rows = mutableListOf<Int>()
        val cols = mutableListOf<Int>()
        val seals = mutableListOf<GridCoord>()
        val flights = mutableListOf<Pair<GridCoord, GridCoord>>()

        while (queue.isNotEmpty()) {
            val coord = queue.removeFirst()
            val key = coordKey(coord.row, coord.col)
            val piece = board.getOrNull(coord.row)?.getOrNull(coord.col)
            if (piece == null || piece.isChest || piece.special == SpecialType.NONE || !processedSpecials.add(key)) continue

            val added = mutableListOf<GridCoord>()
            when (piece.special) {
                SpecialType.LIGHTNING_H -> {
                    rows.add(coord.row)
                    for (c in 0 until colsCount) if (isInsideMask(mask, coord.row, c)) added.add(GridCoord(coord.row, c))
                }
                SpecialType.LIGHTNING_V -> {
                    cols.add(coord.col)
                    for (r in 0 until rowsCount) if (isInsideMask(mask, r, coord.col)) added.add(GridCoord(r, coord.col))
                }
                SpecialType.SIEGE_BOMB -> {
                    bombs.add(coord)
                    added.addAll(areaTnt(coord, mask))
                }
                SpecialType.KINGS_SEAL -> {
                    seals.add(coord)
                    val counts = mutableMapOf<PieceType, Int>()
                    for (r in 0 until rowsCount) {
                        for (c in 0 until colsCount) {
                            val cand = board[r][c]
                            if (isInsideMask(mask, r, c) && cand != null && !cand.isChest) {
                                counts[cand.type] = (counts[cand.type] ?: 0) + 1
                            }
                        }
                    }
                    // الشحنة الثانية (سلسلة انتصارات): تُفعَّل الكرة الملونة مرتين فتمسح أكثر نوعين انتشاراً.
                    val targetTypes = counts.entries
                        .sortedWith(compareByDescending<Map.Entry<PieceType, Int>> { it.value }.thenBy { it.key.ordinal })
                        .take(sealCharges.coerceIn(1, 2))
                        .map { it.key }
                        .ifEmpty { listOf(PieceType.ALL.first()) }
                    for (r in 0 until rowsCount) {
                        for (c in 0 until colsCount) {
                            val candidate = board[r][c]
                            if (isInsideMask(mask, r, c) && candidate != null && !candidate.isChest && candidate.type in targetTypes) {
                                added.add(GridCoord(r, c))
                            }
                        }
                    }
                }
                SpecialType.PROPELLER -> {
                    val t = pickPropellerTarget(coord, board, mask, obstacles, cleared)
                        ?: pickPropellerTarget(coord, board, mask, obstacles)
                    added.addAll(
                        listOf(GridCoord(coord.row - 1, coord.col), GridCoord(coord.row + 1, coord.col), GridCoord(coord.row, coord.col - 1), GridCoord(coord.row, coord.col + 1))
                            .filter { isInsideMask(mask, it.row, it.col) }
                    )
                    if (t != null) {
                        flights.add(coord to t)
                        added.add(t)
                    }
                }
                SpecialType.NONE -> Unit
            }

            for (target in added) {
                val targetKey = coordKey(target.row, target.col)
                if (cleared.add(targetKey)) queue.addLast(target)
            }
        }

        return ExpandedClear(cleared, bombs, rows, cols, seals, flights)
    }

    data class BrokenEntry(val coord: GridCoord, val obstacle: ObstacleType)

    data class ObstacleDamageResult(
        val nextObstacles: List<List<ObstacleType>>,
        val brokenCounts: Map<ObstacleGoalKind, Int>,
        val brokenEntries: List<BrokenEntry>
    )

    fun applyObstacleDamage(
        obstacles: List<List<ObstacleType>>,
        mask: List<List<Boolean>>,
        matchedKeys: Set<String>,
        blastKeys: Set<String>,
        hasStrongBlast: Boolean
    ): ObstacleDamageResult {
        val rows = obstacles.size
        val cols = obstacles.firstOrNull()?.size ?: 0
        val next = obstacles.map { it.toMutableList() }
        val brokenCounts = mutableMapOf<ObstacleGoalKind, Int>()
        val brokenEntries = mutableListOf<BrokenEntry>()

        fun incCount(kind: ObstacleGoalKind) {
            brokenCounts[kind] = (brokenCounts[kind] ?: 0) + 1
        }

        val directHitKeys = matchedKeys + blastKeys
        val orthogonalToMatch = hashSetOf<String>()
        for (key in matchedKeys) {
            val coord = parseCoordKey(key)
            listOf(
                GridCoord(coord.row - 1, coord.col),
                GridCoord(coord.row + 1, coord.col),
                GridCoord(coord.row, coord.col - 1),
                GridCoord(coord.row, coord.col + 1)
            ).forEach { adj ->
                if (isInsideMask(mask, adj.row, adj.col)) orthogonalToMatch.add(coordKey(adj.row, adj.col))
            }
        }

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                if (!isInsideMask(mask, r, c)) continue
                val key = coordKey(r, c)
                val obs = next[r][c]
                if (obs == ObstacleType.NONE) continue

                val hitDirectly = key in directHitKeys
                val hitBlast = (key in blastKeys) && hasStrongBlast
                val hitAdjacent = key in orthogonalToMatch
                val coord = GridCoord(r, c)

                when (obs) {
                    ObstacleType.ICE -> if (hitDirectly) {
                        next[r][c] = ObstacleType.NONE; incCount(ObstacleGoalKind.ICE); brokenEntries.add(BrokenEntry(coord, obs))
                    }
                    ObstacleType.ROYAL_LOCK -> if (hitDirectly) {
                        next[r][c] = ObstacleType.NONE; incCount(ObstacleGoalKind.LOCK); brokenEntries.add(BrokenEntry(coord, obs))
                    }
                    ObstacleType.CRATE_2 -> if (hitBlast || hitAdjacent) {
                        next[r][c] = ObstacleType.CRATE_1; brokenEntries.add(BrokenEntry(coord, obs))
                    }
                    ObstacleType.CRATE_1 -> if (hitBlast || hitAdjacent) {
                        next[r][c] = ObstacleType.NONE; incCount(ObstacleGoalKind.CRATE); brokenEntries.add(BrokenEntry(coord, obs))
                    }
                    ObstacleType.MAGICAL_SEAL -> if (hitBlast || hitAdjacent) {
                        next[r][c] = ObstacleType.NONE; incCount(ObstacleGoalKind.SEAL); brokenEntries.add(BrokenEntry(coord, obs))
                    }
                    ObstacleType.MONSTER_BLOCKER -> if (hitBlast || hitAdjacent) {
                        next[r][c] = ObstacleType.NONE; incCount(ObstacleGoalKind.MONSTER); brokenEntries.add(BrokenEntry(coord, obs))
                    }
                    ObstacleType.STONE_BARRIER -> if (hitBlast) {
                        next[r][c] = ObstacleType.NONE; incCount(ObstacleGoalKind.STONE); brokenEntries.add(BrokenEntry(coord, obs))
                    }
                    ObstacleType.FIRE_CELL -> if (hitDirectly || hitAdjacent) {
                        next[r][c] = ObstacleType.NONE; incCount(ObstacleGoalKind.FIRE); brokenEntries.add(BrokenEntry(coord, obs))
                    }
                    ObstacleType.WATER_CELL -> if (hitDirectly || hitAdjacent) {
                        next[r][c] = ObstacleType.NONE; incCount(ObstacleGoalKind.WATER); brokenEntries.add(BrokenEntry(coord, obs))
                    }
                    ObstacleType.MOVING_HAZARD -> if (hitBlast || hitAdjacent || hitDirectly) {
                        next[r][c] = ObstacleType.NONE; brokenEntries.add(BrokenEntry(coord, obs))
                    }
                    ObstacleType.NONE -> Unit
                }
            }
        }
        return ObstacleDamageResult(next, brokenCounts, brokenEntries)
    }

    fun shiftMovingHazards(
        obstacles: List<List<ObstacleType>>,
        board: List<List<BoardPiece?>>,
        mask: List<List<Boolean>>
    ): List<List<ObstacleType>> {
        val rows = obstacles.size
        val cols = obstacles.firstOrNull()?.size ?: 0
        val next = obstacles.map { it.toMutableList() }
        val hazardCoords = buildList {
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    if (next[r][c] == ObstacleType.MOVING_HAZARD) add(GridCoord(r, c))
                }
            }
        }
        for (h in hazardCoords) {
            val candidates = listOf(
                GridCoord(h.row - 1, h.col),
                GridCoord(h.row + 1, h.col),
                GridCoord(h.row, h.col - 1),
                GridCoord(h.row, h.col + 1)
            ).filter { adj ->
                isInsideMask(mask, adj.row, adj.col) &&
                    next[adj.row][adj.col] == ObstacleType.NONE &&
                    board.getOrNull(adj.row)?.getOrNull(adj.col)?.isChest != true
            }
            if (candidates.isNotEmpty()) {
                val dest = candidates.random()
                next[h.row][h.col] = ObstacleType.NONE
                next[dest.row][dest.col] = ObstacleType.MOVING_HAZARD
            }
        }
        return next
    }

    fun spreadFireIfNeeded(
        obstacles: List<List<ObstacleType>>,
        board: List<List<BoardPiece?>>,
        mask: List<List<Boolean>>
    ): List<List<ObstacleType>> {
        val rows = obstacles.size
        val cols = obstacles.firstOrNull()?.size ?: 0
        val fires = buildList {
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    if (obstacles[r][c] == ObstacleType.FIRE_CELL) add(GridCoord(r, c))
                }
            }
        }
        if (fires.isEmpty()) return obstacles

        val candidateKeys = hashSetOf<String>()
        val candidates = mutableListOf<GridCoord>()
        for (f in fires) {
            listOf(
                GridCoord(f.row - 1, f.col),
                GridCoord(f.row + 1, f.col),
                GridCoord(f.row, f.col - 1),
                GridCoord(f.row, f.col + 1)
            ).forEach { adj ->
                val key = coordKey(adj.row, adj.col)
                if (!candidateKeys.contains(key) &&
                    isInsideMask(mask, adj.row, adj.col) &&
                    obstacles[adj.row][adj.col] == ObstacleType.NONE &&
                    board.getOrNull(adj.row)?.getOrNull(adj.col)?.isChest != true
                ) {
                    candidateKeys.add(key)
                    candidates.add(adj)
                }
            }
        }
        if (candidates.isEmpty()) return obstacles
        val pick = candidates.random()
        val next = obstacles.map { it.toMutableList() }
        next[pick.row][pick.col] = ObstacleType.FIRE_CELL
        return next
    }

    data class GravityResult(
        val board: List<List<BoardPiece?>>,
        val chestsCollected: Int,
        val portalWarps: List<GridCoord>,
        val spawnedOrMovedIds: Set<Long>
    )

    fun applyGravityAndRefill(
        board: List<List<BoardPiece?>>,
        obstacles: List<List<ObstacleType>>,
        level: LevelDefinition
    ): GravityResult {
        val rows = level.rows
        val cols = level.cols
        val mask = level.cellMask
        val next = board.map { it.toMutableList() }
        val warps = mutableListOf<GridCoord>()
        val warpKeys = hashSetOf<String>()
        val touchedIds = hashSetOf<Long>()
        var chestsCollected = 0

        val (dr, dc) = when (level.gravityDirection) {
            GravityDirection.DOWN -> 1 to 0
            GravityDirection.UP -> -1 to 0
            GravityDirection.LEFT -> 0 to -1
            GravityDirection.RIGHT -> 0 to 1
        }

        val portalExits = level.portals.values.map { coordKey(it.row, it.col) }.toSet()

        fun isOpenCell(r: Int, c: Int): Boolean =
            isInsideMask(mask, r, c) && !isPinnedObstacle(obstacles[r][c])

        fun collectChestsAtDrops(): Boolean {
            var collectedNow = false
            for (dropKey in level.chestDropCoords) {
                val drop = parseCoordKey(dropKey)
                if (isInsideMask(mask, drop.row, drop.col)) {
                    val piece = next[drop.row][drop.col]
                    if (piece != null && piece.isChest) {
                        next[drop.row][drop.col] = null
                        chestsCollected++
                        collectedNow = true
                    }
                }
            }
            return collectedNow
        }

        collectChestsAtDrops()

        val rowOrder = if (dr >= 0) (rows - 1 downTo 0).toList() else (0 until rows).toList()
        val colOrder = if (dc >= 0) (cols - 1 downTo 0).toList() else (0 until cols).toList()

        val maxPasses = rows * cols + 16
        for (pass in 0 until maxPasses) {
            var changed = false

            for (r in rowOrder) {
                for (c in colOrder) {
                    if (!isOpenCell(r, c)) continue
                    val piece = next[r][c] ?: continue
                    val nr = r + dr
                    val nc = c + dc
                    val portalDest = level.portals[coordKey(r, c)]

                    if (isOpenCell(nr, nc) && next[nr][nc] == null) {
                        next[nr][nc] = piece
                        next[r][c] = null
                        touchedIds.add(piece.id)
                        changed = true
                    } else if (portalDest != null && isOpenCell(portalDest.row, portalDest.col) && next[portalDest.row][portalDest.col] == null) {
                        next[portalDest.row][portalDest.col] = piece
                        next[r][c] = null
                        touchedIds.add(piece.id)
                        val wKey = coordKey(portalDest.row, portalDest.col)
                        if (warpKeys.add(wKey)) warps.add(portalDest)
                        changed = true
                    }
                }
            }

            if (collectChestsAtDrops()) changed = true

            if (!changed) {
                loop@ for (r in rowOrder) {
                    for (c in colOrder) {
                        if (!isOpenCell(r, c) || next[r][c] != null) continue
                        val upR = r - dr
                        val upC = c - dc
                        val upstreamBlocked = !isInsideMask(mask, upR, upC) || isPinnedObstacle(obstacles[upR][upC])
                        if (!upstreamBlocked) continue

                        for (off in listOf(-1, 1)) {
                            val sr = if (dr != 0) r - dr else r + off
                            val sc = if (dr != 0) c + off else c - dc
                            if (isOpenCell(sr, sc) && next[sr][sc] != null) {
                                val moved = next[sr][sc]!!
                                next[r][c] = moved
                                next[sr][sc] = null
                                touchedIds.add(moved.id)
                                changed = true
                                break@loop
                            }
                        }
                    }
                }
            }

            var spawned = false
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    if (!isOpenCell(r, c) || next[r][c] != null) continue
                    if (coordKey(r, c) in portalExits) continue
                    val upR = r - dr
                    val upC = c - dc
                    if (!isInsideMask(mask, upR, upC)) {
                        val fresh = newPiece(PieceType.ALL.random())
                        next[r][c] = fresh
                        touchedIds.add(fresh.id)
                        spawned = true
                        changed = true
                    }
                }
            }

            if (collectChestsAtDrops()) changed = true
            if (!changed && !spawned) break
        }

        // Safety fill
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                if (isOpenCell(r, c) && next[r][c] == null) {
                    val fresh = newPiece(PieceType.ALL.random())
                    next[r][c] = fresh
                    touchedIds.add(fresh.id)
                }
            }
        }
        collectChestsAtDrops()

        return GravityResult(next, chestsCollected, warps, touchedIds)
    }

    fun swapPieces(
        board: List<List<BoardPiece?>>,
        a: GridCoord,
        b: GridCoord
    ): List<List<BoardPiece?>> {
        val copy = board.map { it.toMutableList() }
        val temp = copy[a.row][a.col]
        copy[a.row][a.col] = copy[b.row][b.col]
        copy[b.row][b.col] = temp
        return copy
    }

    fun findFirstValidHint(
        board: List<List<BoardPiece?>>,
        obstacles: List<List<ObstacleType>>,
        mask: List<List<Boolean>>
    ): HintPair? {
        val rows = board.size
        val cols = board.firstOrNull()?.size ?: 0
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val cur = GridCoord(r, c)
                if (!canSwapCell(obstacles, mask, cur)) continue
                val p = board[r][c] ?: continue

                if (c + 1 < cols) {
                    val right = GridCoord(r, c + 1)
                    if (canSwapCell(obstacles, mask, right)) {
                        val pR = board[r][c + 1]
                        if (pR != null) {
                            if (!p.isChest && !pR.isChest && (p.special == SpecialType.KINGS_SEAL || pR.special == SpecialType.KINGS_SEAL || (p.special != SpecialType.NONE && pR.special != SpecialType.NONE))) {
                                return HintPair(cur, right)
                            }
                            val swapped = swapPieces(board, cur, right)
                            if (analyzeMatches(swapped, mask).allMatchedKeys.isNotEmpty()) return HintPair(cur, right)
                        }
                    }
                }
                if (r + 1 < rows) {
                    val down = GridCoord(r + 1, c)
                    if (canSwapCell(obstacles, mask, down)) {
                        val pD = board[r + 1][c]
                        if (pD != null) {
                            if (!p.isChest && !pD.isChest && (p.special == SpecialType.KINGS_SEAL || pD.special == SpecialType.KINGS_SEAL || (p.special != SpecialType.NONE && pD.special != SpecialType.NONE))) {
                                return HintPair(cur, down)
                            }
                            val swapped = swapPieces(board, cur, down)
                            if (analyzeMatches(swapped, mask).allMatchedKeys.isNotEmpty()) return HintPair(cur, down)
                        }
                    }
                }
            }
        }
        return null
    }

    fun hasValidMoves(
        board: List<List<BoardPiece?>>,
        obstacles: List<List<ObstacleType>>,
        mask: List<List<Boolean>>
    ): Boolean = findFirstValidHint(board, obstacles, mask) != null

    fun generateInitialBoard(
        level: LevelDefinition,
        obstacles: List<List<ObstacleType>> = createInitialObstacles(level)
    ): List<List<BoardPiece?>> {
        val rows = level.rows
        val cols = level.cols
        val initialChests = level.initialChestCoords.toSet()

        repeat(50) {
            val grid = MutableList(rows) { MutableList<BoardPiece?>(cols) { null } }
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    if (!isInsideMask(level.cellMask, r, c)) continue
                    if (isSolidBlocker(obstacles[r][c])) continue
                    if (coordKey(r, c) in initialChests) {
                        grid[r][c] = newPiece(PieceType.GOLDEN_CROWN, SpecialType.NONE, isChest = true)
                        continue
                    }
                    val forbidden = hashSetOf<PieceType>()
                    if (c >= 2 && isInsideMask(level.cellMask, r, c - 1) && isInsideMask(level.cellMask, r, c - 2)) {
                        val p1 = grid[r][c - 1]
                        val p2 = grid[r][c - 2]
                        if (p1 != null && p2 != null && !p1.isChest && !p2.isChest && p1.type == p2.type) forbidden.add(p1.type)
                    }
                    if (r >= 2 && isInsideMask(level.cellMask, r - 1, c) && isInsideMask(level.cellMask, r - 2, c)) {
                        val p1 = grid[r - 1][c]
                        val p2 = grid[r - 2][c]
                        if (p1 != null && p2 != null && !p1.isChest && !p2.isChest && p1.type == p2.type) forbidden.add(p1.type)
                    }
                    val allowed = PieceType.ALL.filter { it !in forbidden }
                    grid[r][c] = newPiece((allowed.ifEmpty { PieceType.ALL }).random())
                }
            }
            if (hasValidMoves(grid, obstacles, level.cellMask)) return grid
        }

        return List(rows) { r ->
            List(cols) { c ->
                when {
                    !isInsideMask(level.cellMask, r, c) || isSolidBlocker(obstacles[r][c]) -> null
                    coordKey(r, c) in initialChests -> newPiece(PieceType.GOLDEN_CROWN, SpecialType.NONE, isChest = true)
                    else -> newPiece(PieceType.ALL.random())
                }
            }
        }
    }

    fun reshuffleBoard(
        board: List<List<BoardPiece?>>,
        obstacles: List<List<ObstacleType>>,
        level: LevelDefinition
    ): List<List<BoardPiece?>> {
        val movableCoords = mutableListOf<GridCoord>()
        val movablePieces = mutableListOf<BoardPiece>()

        for (r in 0 until level.rows) {
            for (c in 0 until level.cols) {
                val obs = obstacles[r][c]
                val p = board[r][c]
                if (isInsideMask(level.cellMask, r, c) && !isPinnedObstacle(obs) && p != null && !p.isChest) {
                    movableCoords.add(GridCoord(r, c))
                    movablePieces.add(p)
                }
            }
        }
        if (movableCoords.size < 3) return board

        repeat(40) {
            val shuffled = movablePieces.shuffled()
            val candidate = board.map { it.toMutableList() }
            movableCoords.forEachIndexed { idx, coord ->
                candidate[coord.row][coord.col] = shuffled[idx]
            }
            if (analyzeMatches(candidate, level.cellMask).allMatchedKeys.isEmpty() &&
                hasValidMoves(candidate, obstacles, level.cellMask)
            ) {
                return candidate
            }
        }

        val fallback = board.map { it.toMutableList() }
        movableCoords.forEach { coord ->
            fallback[coord.row][coord.col] = newPiece(PieceType.ALL.random())
        }
        return fallback
    }
}
