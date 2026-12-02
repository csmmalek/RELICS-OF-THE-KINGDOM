package com.example.engine

import com.example.model.BoardPiece
import com.example.model.GravityDirection
import com.example.model.GridCoord
import com.example.model.HintPair
import com.example.model.LevelDefinition
import com.example.model.ObstacleGoalKind
import com.example.model.ObstacleType
import com.example.model.PieceType
import com.example.model.SpecialType
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.abs

object Match3Logic {

    private val nextId = AtomicLong(1L)

    fun newPiece(
        type: PieceType,
        special: SpecialType = SpecialType.NONE,
        isChest: Boolean = false
    ): BoardPiece = BoardPiece(
        id = nextId.getAndIncrement(),
        type = type,
        special = special,
        isChest = isChest
    )

    fun isInsideMask(mask: List<List<Boolean>>, row: Int, col: Int): Boolean =
        row in mask.indices && col in mask[row].indices && mask[row][col]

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

    fun canSwapCell(obstacles: List<List<ObstacleType>>, mask: List<List<Boolean>>, coord: GridCoord): Boolean {
        if (!isInsideMask(mask, coord.row, coord.col)) return false
        val obs = obstacles.getOrNull(coord.row)?.getOrNull(coord.col) ?: ObstacleType.NONE
        if (isSolidBlocker(obs)) return false
        return obs != ObstacleType.ROYAL_LOCK && obs != ObstacleType.MOVING_HAZARD
    }

    fun createInitialObstacles(level: LevelDefinition): List<List<ObstacleType>> {
        val grid = MutableList(level.rows) { r ->
            MutableList(level.cols) { c ->
                if (!isInsideMask(level.cellMask, r, c)) ObstacleType.NONE
                else level.initialObstacles[GridCoord(r, c)] ?: ObstacleType.NONE
            }
        }
        return grid
    }

    fun generateInitialBoard(
        level: LevelDefinition,
        obstacles: List<List<ObstacleType>> = createInitialObstacles(level)
    ): List<List<BoardPiece?>> {
        val types = PieceType.entries
        val rows = level.rows
        val cols = level.cols

        var attempt = 0
        while (attempt < 50) {
            attempt++
            val grid = MutableList(rows) { MutableList<BoardPiece?>(cols) { null } }
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    if (!isInsideMask(level.cellMask, r, c)) continue
                    val obs = obstacles[r][c]
                    if (isSolidBlocker(obs)) continue

                    val coord = GridCoord(r, c)
                    if (coord in level.initialChestCoords) {
                        grid[r][c] = newPiece(PieceType.GOLDEN_CROWN, SpecialType.NONE, isChest = true)
                        continue
                    }

                    val forbidden = mutableSetOf<PieceType>()
                    if (c >= 2 &&
                        isInsideMask(level.cellMask, r, c - 1) &&
                        isInsideMask(level.cellMask, r, c - 2)
                    ) {
                        val p1 = grid[r][c - 1]
                        val p2 = grid[r][c - 2]
                        if (p1 != null && p2 != null && !p1.isChest && !p2.isChest && p1.type == p2.type) {
                            forbidden.add(p1.type)
                        }
                    }
                    if (r >= 2 &&
                        isInsideMask(level.cellMask, r - 1, c) &&
                        isInsideMask(level.cellMask, r - 2, c)
                    ) {
                        val p1 = grid[r - 1][c]
                        val p2 = grid[r - 2][c]
                        if (p1 != null && p2 != null && !p1.isChest && !p2.isChest && p1.type == p2.type) {
                            forbidden.add(p1.type)
                        }
                    }
                    val allowed = types.filterNot { it in forbidden }
                    grid[r][c] = newPiece((if (allowed.isNotEmpty()) allowed else types).random())
                }
            }
            if (hasValidMoves(grid, obstacles, level.cellMask)) {
                return grid
            }
        }

        return MutableList(rows) { r ->
            MutableList(cols) { c ->
                if (!isInsideMask(level.cellMask, r, c) || isSolidBlocker(obstacles[r][c])) null
                else if (GridCoord(r, c) in level.initialChestCoords) newPiece(PieceType.GOLDEN_CROWN, isChest = true)
                else newPiece(types.random())
            }
        }
    }

    fun areAdjacent(a: GridCoord, b: GridCoord): Boolean =
        (abs(a.row - b.row) + abs(a.col - b.col)) == 1

    data class MatchCluster(
        val cells: Set<GridCoord>,
        val pieceType: PieceType,
        val spawnedSpecial: SpecialType,
        val spawnCoord: GridCoord
    )

    data class MatchAnalysis(
        val clusters: List<MatchCluster>,
        val allMatchedCells: Set<GridCoord>
    )

    private fun isMatchable(piece: BoardPiece?): Boolean =
        piece != null && !piece.isChest && piece.special != SpecialType.KINGS_SEAL

    fun analyzeMatches(
        board: List<List<BoardPiece?>>,
        mask: List<List<Boolean>>? = null,
        preferredSpawnCoords: Set<GridCoord> = emptySet()
    ): MatchAnalysis {
        val rows = board.size
        val cols = board.firstOrNull()?.size ?: 0
        if (rows == 0 || cols == 0) return MatchAnalysis(emptyList(), emptySet())

        val horizontalRuns = mutableListOf<List<GridCoord>>()
        val verticalRuns = mutableListOf<List<GridCoord>>()

        // Horizontal runs (broken by voids / null cells)
        for (r in 0 until rows) {
            var c = 0
            while (c < cols) {
                if (mask != null && !isInsideMask(mask, r, c)) {
                    c++
                    continue
                }
                val startPiece = board[r][c]
                if (!isMatchable(startPiece)) {
                    c++
                    continue
                }
                val run = mutableListOf(GridCoord(r, c))
                var nc = c + 1
                while (nc < cols) {
                    if (mask != null && !isInsideMask(mask, r, nc)) break
                    val p = board[r][nc]
                    if (isMatchable(p) && p!!.type == startPiece!!.type) {
                        run.add(GridCoord(r, nc))
                        nc++
                    } else break
                }
                if (run.size >= 3) {
                    horizontalRuns.add(run)
                }
                c = nc
            }
        }

        // Vertical runs (broken by voids / null cells)
        for (c in 0 until cols) {
            var r = 0
            while (r < rows) {
                if (mask != null && !isInsideMask(mask, r, c)) {
                    r++
                    continue
                }
                val startPiece = board[r][c]
                if (!isMatchable(startPiece)) {
                    r++
                    continue
                }
                val run = mutableListOf(GridCoord(r, c))
                var nr = r + 1
                while (nr < rows) {
                    if (mask != null && !isInsideMask(mask, nr, c)) break
                    val p = board[nr][c]
                    if (isMatchable(p) && p!!.type == startPiece!!.type) {
                        run.add(GridCoord(nr, c))
                        nr++
                    } else break
                }
                if (run.size >= 3) {
                    verticalRuns.add(run)
                }
                r = nr
            }
        }

        if (horizontalRuns.isEmpty() && verticalRuns.isEmpty()) {
            return MatchAnalysis(emptyList(), emptySet())
        }

        data class TaggedRun(val cells: Set<GridCoord>, val isHorizontal: Boolean, val type: PieceType)
        val allRuns = horizontalRuns.map { TaggedRun(it.toSet(), true, board[it.first().row][it.first().col]!!.type) } +
            verticalRuns.map { TaggedRun(it.toSet(), false, board[it.first().row][it.first().col]!!.type) }

        val visited = BooleanArray(allRuns.size)
        val clusters = mutableListOf<MatchCluster>()

        for (i in allRuns.indices) {
            if (visited[i]) continue
            val queue = ArrayDeque<Int>()
            val groupIndices = mutableListOf<Int>()
            queue.add(i)
            visited[i] = true

            while (queue.isNotEmpty()) {
                val cur = queue.removeFirst()
                groupIndices.add(cur)
                for (j in allRuns.indices) {
                    if (!visited[j] && allRuns[j].type == allRuns[cur].type &&
                        allRuns[j].cells.any { it in allRuns[cur].cells }
                    ) {
                        visited[j] = true
                        queue.add(j)
                    }
                }
            }

            val mergedCells = groupIndices.flatMap { allRuns[it].cells }.toSet()
            val hasHoriz = groupIndices.any { allRuns[it].isHorizontal }
            val hasVert = groupIndices.any { !allRuns[it].isHorizontal }
            val maxRunLen = groupIndices.maxOf { allRuns[it].cells.size }

            val special = when {
                maxRunLen >= 5 -> SpecialType.KINGS_SEAL
                hasHoriz && hasVert -> SpecialType.SIEGE_BOMB
                maxRunLen == 4 -> if (hasHoriz) SpecialType.LIGHTNING_V else SpecialType.LIGHTNING_H
                else -> SpecialType.NONE
            }

            val spawnAt = mergedCells.firstOrNull { it in preferredSpawnCoords }
                ?: mergedCells.elementAt(mergedCells.size / 2)

            clusters.add(
                MatchCluster(
                    cells = mergedCells,
                    pieceType = allRuns[groupIndices.first()].type,
                    spawnedSpecial = special,
                    spawnCoord = spawnAt
                )
            )
        }

        val allMatched = clusters.flatMap { it.cells }.toSet()
        return MatchAnalysis(clusters, allMatched)
    }

    data class SpecialComboResult(
        val clearedCells: Set<GridCoord>,
        val triggeredBombs: List<GridCoord>,
        val triggeredRows: List<Int>,
        val triggeredCols: List<Int>,
        val triggeredSealCoord: GridCoord?
    )

    fun resolveSpecialSwap(
        board: List<List<BoardPiece?>>,
        mask: List<List<Boolean>>,
        a: GridCoord,
        b: GridCoord
    ): SpecialComboResult? {
        val rowsCount = board.size
        val colsCount = board.firstOrNull()?.size ?: 0
        val pieceA = board.getOrNull(a.row)?.getOrNull(a.col) ?: return null
        val pieceB = board.getOrNull(b.row)?.getOrNull(b.col) ?: return null
        if (pieceA.isChest || pieceB.isChest) return null

        val spA = pieceA.special
        val spB = pieceB.special
        if (spA == SpecialType.NONE && spB == SpecialType.NONE) return null

        // King's Seal + King's Seal -> clear entire masked board
        if (spA == SpecialType.KINGS_SEAL && spB == SpecialType.KINGS_SEAL) {
            val all = (0 until rowsCount).flatMap { r ->
                (0 until colsCount).mapNotNull { c ->
                    if (isInsideMask(mask, r, c)) GridCoord(r, c) else null
                }
            }.toSet()
            return SpecialComboResult(
                clearedCells = all,
                triggeredBombs = listOf(a, b),
                triggeredRows = listOf(a.row, b.row),
                triggeredCols = listOf(a.col, b.col),
                triggeredSealCoord = b
            )
        }

        // King's Seal + any piece -> clear all of partner's color (plus partner special blast!)
        if (spA == SpecialType.KINGS_SEAL || spB == SpecialType.KINGS_SEAL) {
            val sealCoord = if (spA == SpecialType.KINGS_SEAL) a else b
            val partner = if (spA == SpecialType.KINGS_SEAL) pieceB else pieceA
            val partnerCoord = if (spA == SpecialType.KINGS_SEAL) b else a

            val cleared = mutableSetOf(sealCoord, partnerCoord)
            val rows = mutableListOf<Int>()
            val cols = mutableListOf<Int>()
            val bombs = mutableListOf<GridCoord>()

            for (r in 0 until rowsCount) {
                for (c in 0 until colsCount) {
                    if (!isInsideMask(mask, r, c)) continue
                    val p = board[r][c]
                    if (p != null && !p.isChest && p.type == partner.type) {
                        val coord = GridCoord(r, c)
                        cleared.add(coord)
                        when (partner.special) {
                            SpecialType.LIGHTNING_H -> rows.add(r)
                            SpecialType.LIGHTNING_V -> cols.add(c)
                            SpecialType.SIEGE_BOMB -> bombs.add(coord)
                            else -> Unit
                        }
                    }
                }
            }
            rows.forEach { r ->
                for (c in 0 until colsCount) if (isInsideMask(mask, r, c)) cleared.add(GridCoord(r, c))
            }
            cols.forEach { c ->
                for (r in 0 until rowsCount) if (isInsideMask(mask, r, c)) cleared.add(GridCoord(r, c))
            }
            bombs.forEach { center -> cleared.addAll(area3x3(center, mask)) }

            return SpecialComboResult(
                clearedCells = cleared,
                triggeredBombs = bombs,
                triggeredRows = rows,
                triggeredCols = cols,
                triggeredSealCoord = sealCoord
            )
        }

        // Both are non-seal specials -> combined special blast!
        if (spA != SpecialType.NONE && spB != SpecialType.NONE) {
            val cleared = mutableSetOf<GridCoord>()
            val bombs = mutableListOf<GridCoord>()
            val rows = mutableListOf<Int>()
            val cols = mutableListOf<Int>()

            when {
                spA == SpecialType.SIEGE_BOMB && spB == SpecialType.SIEGE_BOMB -> {
                    cleared.addAll(areaRadius(b, 2, mask))
                    bombs.add(b)
                }
                (spA == SpecialType.SIEGE_BOMB && (spB == SpecialType.LIGHTNING_H || spB == SpecialType.LIGHTNING_V)) ||
                    (spB == SpecialType.SIEGE_BOMB && (spA == SpecialType.LIGHTNING_H || spA == SpecialType.LIGHTNING_V)) -> {
                    for (dr in -1..1) {
                        val rr = (b.row + dr).coerceIn(0, rowsCount - 1)
                        rows.add(rr)
                        for (c in 0 until colsCount) if (isInsideMask(mask, rr, c)) cleared.add(GridCoord(rr, c))
                    }
                    for (dc in -1..1) {
                        val cc = (b.col + dc).coerceIn(0, colsCount - 1)
                        cols.add(cc)
                        for (r in 0 until rowsCount) if (isInsideMask(mask, r, cc)) cleared.add(GridCoord(r, cc))
                    }
                    bombs.add(b)
                }
                else -> {
                    rows.add(b.row)
                    cols.add(b.col)
                    for (c in 0 until colsCount) if (isInsideMask(mask, b.row, c)) cleared.add(GridCoord(b.row, c))
                    for (r in 0 until rowsCount) if (isInsideMask(mask, r, b.col)) cleared.add(GridCoord(r, b.col))
                }
            }
            return SpecialComboResult(cleared, bombs, rows, cols, null)
        }

        return null
    }

    data class ExpandedClear(
        val allCleared: Set<GridCoord>,
        val bombCenters: List<GridCoord>,
        val lightningRows: List<Int>,
        val lightningCols: List<Int>,
        val sealCoords: List<GridCoord>
    )

    fun expandSpecialChains(
        initialCells: Set<GridCoord>,
        board: List<List<BoardPiece?>>,
        mask: List<List<Boolean>>
    ): ExpandedClear {
        val rowsCount = board.size
        val colsCount = board.firstOrNull()?.size ?: 0
        val cleared = initialCells.filter { isInsideMask(mask, it.row, it.col) }.toMutableSet()
        val processedSpecials = mutableSetOf<GridCoord>()
        val queue = ArrayDeque<GridCoord>()
        queue.addAll(cleared)

        val bombs = mutableListOf<GridCoord>()
        val rows = mutableListOf<Int>()
        val cols = mutableListOf<Int>()
        val seals = mutableListOf<GridCoord>()

        while (queue.isNotEmpty()) {
            val coord = queue.removeFirst()
            val piece = board.getOrNull(coord.row)?.getOrNull(coord.col) ?: continue
            if (piece.isChest || piece.special == SpecialType.NONE || coord in processedSpecials) continue
            processedSpecials.add(coord)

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
                    added.addAll(area3x3(coord, mask))
                }
                SpecialType.KINGS_SEAL -> {
                    seals.add(coord)
                    val targetType = PieceType.entries.random()
                    for (r in 0 until rowsCount) {
                        for (c in 0 until colsCount) {
                            val candidate = board[r][c]
                            if (isInsideMask(mask, r, c) && candidate != null && !candidate.isChest && candidate.type == targetType) {
                                added.add(GridCoord(r, c))
                            }
                        }
                    }
                }
                SpecialType.NONE -> Unit
            }

            added.forEach { target ->
                if (cleared.add(target)) {
                    queue.add(target)
                }
            }
        }

        return ExpandedClear(cleared, bombs, rows, cols, seals)
    }

    fun area3x3(center: GridCoord, mask: List<List<Boolean>>): List<GridCoord> =
        areaRadius(center, 1, mask)

    fun areaRadius(center: GridCoord, radius: Int, mask: List<List<Boolean>>): List<GridCoord> {
        val result = mutableListOf<GridCoord>()
        for (r in (center.row - radius)..(center.row + radius)) {
            for (c in (center.col - radius)..(center.col + radius)) {
                if (isInsideMask(mask, r, c)) {
                    result.add(GridCoord(r, c))
                }
            }
        }
        return result
    }

    data class ObstacleDamageResult(
        val nextObstacles: List<List<ObstacleType>>,
        val brokenCounts: Map<ObstacleGoalKind, Int>,
        val brokenCoords: Map<GridCoord, ObstacleType>
    )

    fun applyObstacleDamage(
        obstacles: List<List<ObstacleType>>,
        mask: List<List<Boolean>>,
        matchedCells: Set<GridCoord>,
        blastCells: Set<GridCoord>,
        hasStrongBlast: Boolean
    ): ObstacleDamageResult {
        val rows = obstacles.size
        val cols = obstacles.firstOrNull()?.size ?: 0
        val next = obstacles.map { it.toMutableList() }
        val counts = mutableMapOf<ObstacleGoalKind, Int>()
        val broken = mutableMapOf<GridCoord, ObstacleType>()

        val directHitCoords = matchedCells + blastCells
        val orthogonalToMatch = mutableSetOf<GridCoord>()
        matchedCells.forEach { coord ->
            listOf(
                GridCoord(coord.row - 1, coord.col),
                GridCoord(coord.row + 1, coord.col),
                GridCoord(coord.row, coord.col - 1),
                GridCoord(coord.row, coord.col + 1)
            ).forEach { adj ->
                if (isInsideMask(mask, adj.row, adj.col)) orthogonalToMatch.add(adj)
            }
        }

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                if (!isInsideMask(mask, r, c)) continue
                val coord = GridCoord(r, c)
                val obs = next[r][c]
                if (obs == ObstacleType.NONE) continue

                val hitDirectly = coord in directHitCoords
                val hitBlast = coord in blastCells && hasStrongBlast
                val hitAdjacent = coord in orthogonalToMatch

                when (obs) {
                    ObstacleType.ICE -> if (hitDirectly) {
                        next[r][c] = ObstacleType.NONE
                        counts[ObstacleGoalKind.ICE] = (counts[ObstacleGoalKind.ICE] ?: 0) + 1
                        broken[coord] = obs
                    }
                    ObstacleType.ROYAL_LOCK -> if (hitDirectly) {
                        next[r][c] = ObstacleType.NONE
                        counts[ObstacleGoalKind.LOCK] = (counts[ObstacleGoalKind.LOCK] ?: 0) + 1
                        broken[coord] = obs
                    }
                    ObstacleType.CRATE_2 -> if (hitBlast || hitAdjacent) {
                        next[r][c] = ObstacleType.CRATE_1
                        broken[coord] = obs
                    }
                    ObstacleType.CRATE_1 -> if (hitBlast || hitAdjacent) {
                        next[r][c] = ObstacleType.NONE
                        counts[ObstacleGoalKind.CRATE] = (counts[ObstacleGoalKind.CRATE] ?: 0) + 1
                        broken[coord] = obs
                    }
                    ObstacleType.MAGICAL_SEAL -> if (hitBlast || hitAdjacent) {
                        next[r][c] = ObstacleType.NONE
                        counts[ObstacleGoalKind.SEAL] = (counts[ObstacleGoalKind.SEAL] ?: 0) + 1
                        broken[coord] = obs
                    }
                    ObstacleType.MONSTER_BLOCKER -> if (hitBlast || hitAdjacent) {
                        next[r][c] = ObstacleType.NONE
                        counts[ObstacleGoalKind.MONSTER] = (counts[ObstacleGoalKind.MONSTER] ?: 0) + 1
                        broken[coord] = obs
                    }
                    ObstacleType.STONE_BARRIER -> if (hitBlast) {
                        next[r][c] = ObstacleType.NONE
                        counts[ObstacleGoalKind.STONE] = (counts[ObstacleGoalKind.STONE] ?: 0) + 1
                        broken[coord] = obs
                    }
                    ObstacleType.FIRE_CELL -> if (hitDirectly || hitAdjacent) {
                        next[r][c] = ObstacleType.NONE
                        counts[ObstacleGoalKind.FIRE] = (counts[ObstacleGoalKind.FIRE] ?: 0) + 1
                        broken[coord] = obs
                    }
                    ObstacleType.WATER_CELL -> if (hitDirectly || hitAdjacent) {
                        next[r][c] = ObstacleType.NONE
                        counts[ObstacleGoalKind.WATER] = (counts[ObstacleGoalKind.WATER] ?: 0) + 1
                        broken[coord] = obs
                    }
                    ObstacleType.MOVING_HAZARD -> if (hitBlast || hitAdjacent || hitDirectly) {
                        next[r][c] = ObstacleType.NONE
                        broken[coord] = obs
                    }
                    ObstacleType.NONE -> Unit
                }
            }
        }

        return ObstacleDamageResult(next, counts, broken)
    }

    fun shiftMovingHazards(
        obstacles: List<List<ObstacleType>>,
        board: List<List<BoardPiece?>>,
        mask: List<List<Boolean>>
    ): List<List<ObstacleType>> {
        val rows = obstacles.size
        val cols = obstacles.firstOrNull()?.size ?: 0
        val next = obstacles.map { it.toMutableList() }
        val hazardCoords = mutableListOf<GridCoord>()
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                if (next[r][c] == ObstacleType.MOVING_HAZARD) {
                    hazardCoords.add(GridCoord(r, c))
                }
            }
        }
        hazardCoords.forEach { h ->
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
            val dest = candidates.randomOrNull()
            if (dest != null) {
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
        val fires = mutableListOf<GridCoord>()
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                if (obstacles[r][c] == ObstacleType.FIRE_CELL) fires.add(GridCoord(r, c))
            }
        }
        if (fires.isEmpty()) return obstacles
        val candidates = fires.flatMap { f ->
            listOf(
                GridCoord(f.row - 1, f.col),
                GridCoord(f.row + 1, f.col),
                GridCoord(f.row, f.col - 1),
                GridCoord(f.row, f.col + 1)
            )
        }.filter { adj ->
            isInsideMask(mask, adj.row, adj.col) &&
                obstacles[adj.row][adj.col] == ObstacleType.NONE &&
                board.getOrNull(adj.row)?.getOrNull(adj.col)?.isChest != true
        }.distinct()
        val pick = candidates.randomOrNull() ?: return obstacles
        val next = obstacles.map { it.toMutableList() }
        next[pick.row][pick.col] = ObstacleType.FIRE_CELL
        return next
    }

    data class GravityResult(
        val board: List<List<BoardPiece?>>,
        val chestsCollected: Int,
        val portalWarps: List<GridCoord>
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
        val types = PieceType.entries
        val warps = mutableListOf<GridCoord>()
        var chestsCollected = 0

        val (dr, dc) = when (level.gravityDirection) {
            GravityDirection.DOWN -> 1 to 0
            GravityDirection.UP -> -1 to 0
            GravityDirection.LEFT -> 0 to -1
            GravityDirection.RIGHT -> 0 to 1
        }

        val portalExits = level.portals.values.toSet()

        fun isOpenCell(r: Int, c: Int): Boolean =
            isInsideMask(mask, r, c) && !isPinnedObstacle(obstacles[r][c])

        fun collectChestsAtDrops(): Boolean {
            var collectedNow = false
            level.chestDropCoords.forEach { drop ->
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

        // Collect any chests already sitting on drop cells before falling
        collectChestsAtDrops()

        val maxPasses = rows * cols + 16
        var pass = 0
        while (pass < maxPasses) {
            pass++
            var changed = false

            // 1. Direct gravity step & Portal transfers
            val rowOrder = if (dr >= 0) (rows - 1 downTo 0) else (0 until rows)
            val colOrder = if (dc >= 0) (cols - 1 downTo 0) else (0 until cols)

            for (r in rowOrder) {
                for (c in colOrder) {
                    if (!isOpenCell(r, c)) continue
                    val piece = next[r][c] ?: continue
                    val nr = r + dr
                    val nc = c + dc
                    val coord = GridCoord(r, c)
                    val portalDest = level.portals[coord]

                    if (isOpenCell(nr, nc) && next[nr][nc] == null) {
                        next[nr][nc] = piece
                        next[r][c] = null
                        changed = true
                    } else if (portalDest != null &&
                        isOpenCell(portalDest.row, portalDest.col) &&
                        next[portalDest.row][portalDest.col] == null
                    ) {
                        next[portalDest.row][portalDest.col] = piece
                        next[r][c] = null
                        warps.add(portalDest)
                        changed = true
                    }
                }
            }

            if (collectChestsAtDrops()) {
                changed = true
            }

            // 2. Diagonal slide around blockers/holes when no straight upstream piece can enter
            if (!changed) {
                for (r in rowOrder) {
                    for (c in colOrder) {
                        if (!isOpenCell(r, c) || next[r][c] != null) continue
                        val upR = r - dr
                        val upC = c - dc
                        val upstreamBlocked = !isInsideMask(mask, upR, upC) || isPinnedObstacle(obstacles[upR][upC])
                        if (!upstreamBlocked) continue

                        val diagOffsets = if (dr != 0) listOf(-1, 1) else listOf(-1, 1)
                        for (off in diagOffsets) {
                            val sr = if (dr != 0) r - dr else r + off
                            val sc = if (dr != 0) c + off else c - dc
                            if (isOpenCell(sr, sc) && next[sr][sc] != null) {
                                next[r][c] = next[sr][sc]
                                next[sr][sc] = null
                                changed = true
                                break
                            }
                        }
                        if (changed) break
                    }
                    if (changed) break
                }
            }

            // 3. Spawner refill at outer upstream edge cells (excluding portal exits so portals stay clear)
            var spawned = false
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    if (!isOpenCell(r, c) || next[r][c] != null) continue
                    val coord = GridCoord(r, c)
                    if (coord in portalExits) continue
                    val upR = r - dr
                    val upC = c - dc
                    if (!isInsideMask(mask, upR, upC)) {
                        next[r][c] = newPiece(types.random())
                        spawned = true
                        changed = true
                    }
                }
            }

            if (collectChestsAtDrops()) {
                changed = true
            }

            if (!changed && !spawned) break
        }

        // 4. Safety fill: guarantee no open non-pinned cell below a sealed chamber remains empty
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                if (isOpenCell(r, c) && next[r][c] == null) {
                    next[r][c] = newPiece(types.random())
                }
            }
        }
        collectChestsAtDrops()

        return GravityResult(
            board = next,
            chestsCollected = chestsCollected,
            portalWarps = warps.distinct()
        )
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

                // Right neighbor
                if (c + 1 < cols) {
                    val right = GridCoord(r, c + 1)
                    if (canSwapCell(obstacles, mask, right)) {
                        val pR = board[r][c + 1]
                        if (pR != null) {
                            if (!p.isChest && !pR.isChest &&
                                (p.special == SpecialType.KINGS_SEAL || pR.special == SpecialType.KINGS_SEAL ||
                                    (p.special != SpecialType.NONE && pR.special != SpecialType.NONE))
                            ) {
                                return HintPair(cur, right)
                            }
                            val swapped = swapPieces(board, cur, right)
                            if (analyzeMatches(swapped, mask).allMatchedCells.isNotEmpty()) {
                                return HintPair(cur, right)
                            }
                        }
                    }
                }

                // Down neighbor
                if (r + 1 < rows) {
                    val down = GridCoord(r + 1, c)
                    if (canSwapCell(obstacles, mask, down)) {
                        val pD = board[r + 1][c]
                        if (pD != null) {
                            if (!p.isChest && !pD.isChest &&
                                (p.special == SpecialType.KINGS_SEAL || pD.special == SpecialType.KINGS_SEAL ||
                                    (p.special != SpecialType.NONE && pD.special != SpecialType.NONE))
                            ) {
                                return HintPair(cur, down)
                            }
                            val swapped = swapPieces(board, cur, down)
                            if (analyzeMatches(swapped, mask).allMatchedCells.isNotEmpty()) {
                                return HintPair(cur, down)
                            }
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

    fun reshuffleBoard(
        board: List<List<BoardPiece?>>,
        obstacles: List<List<ObstacleType>>,
        level: LevelDefinition
    ): List<List<BoardPiece?>> {
        val rows = level.rows
        val cols = level.cols
        val mask = level.cellMask
        val movableCoords = mutableListOf<GridCoord>()
        val movablePieces = mutableListOf<BoardPiece>()

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val coord = GridCoord(r, c)
                val obs = obstacles[r][c]
                val p = board[r][c]
                if (isInsideMask(mask, r, c) && !isPinnedObstacle(obs) && p != null && !p.isChest) {
                    movableCoords.add(coord)
                    movablePieces.add(p)
                }
            }
        }

        if (movableCoords.size < 3) return board

        repeat(40) {
            movablePieces.shuffle()
            val candidate = board.map { it.toMutableList() }
            movableCoords.forEachIndexed { idx, coord ->
                candidate[coord.row][coord.col] = movablePieces[idx]
            }
            if (analyzeMatches(candidate, mask).allMatchedCells.isEmpty() &&
                hasValidMoves(candidate, obstacles, mask)
            ) {
                return candidate
            }
        }

        // Fresh random piece assignment for movable slots preserving chests & obstacles
        val types = PieceType.entries
        val fallback = board.map { it.toMutableList() }
        movableCoords.forEach { coord ->
            fallback[coord.row][coord.col] = newPiece(types.random())
        }
        return fallback
    }
}
