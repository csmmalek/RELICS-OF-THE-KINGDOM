package com.example.engine

import com.example.model.BoardPiece
import com.example.model.GridCoord
import com.example.model.PieceType
import com.example.model.SpecialType
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.abs

object Match3Logic {

    const val BOARD_SIZE = 8
    private val nextId = AtomicLong(1L)

    fun newPiece(type: PieceType, special: SpecialType = SpecialType.NONE): BoardPiece =
        BoardPiece(id = nextId.getAndIncrement(), type = type, special = special)

    fun generateInitialBoard(): List<List<BoardPiece?>> {
        val types = PieceType.entries
        var attempt = 0
        while (attempt < 40) {
            attempt++
            val grid = MutableList(BOARD_SIZE) { MutableList<BoardPiece?>(BOARD_SIZE) { null } }
            for (r in 0 until BOARD_SIZE) {
                for (c in 0 until BOARD_SIZE) {
                    val forbidden = mutableSetOf<PieceType>()
                    if (c >= 2 &&
                        grid[r][c - 1]?.type == grid[r][c - 2]?.type
                    ) {
                        grid[r][c - 1]?.type?.let { forbidden.add(it) }
                    }
                    if (r >= 2 &&
                        grid[r - 1][c]?.type == grid[r - 2][c]?.type
                    ) {
                        grid[r - 1][c]?.type?.let { forbidden.add(it) }
                    }
                    val allowed = types.filterNot { it in forbidden }
                    grid[r][c] = newPiece(allowed.random())
                }
            }
            if (hasValidMoves(grid)) {
                return grid
            }
        }
        return MutableList(BOARD_SIZE) { MutableList(BOARD_SIZE) { newPiece(types.random()) } }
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

    fun analyzeMatches(
        board: List<List<BoardPiece?>>,
        preferredSpawnCoords: Set<GridCoord> = emptySet()
    ): MatchAnalysis {
        val horizontalRuns = mutableListOf<List<GridCoord>>()
        val verticalRuns = mutableListOf<List<GridCoord>>()

        // Horizontal runs
        for (r in 0 until BOARD_SIZE) {
            var c = 0
            while (c < BOARD_SIZE) {
                val startPiece = board[r][c]
                if (startPiece == null || startPiece.special == SpecialType.KINGS_SEAL) {
                    c++
                    continue
                }
                val run = mutableListOf(GridCoord(r, c))
                var nc = c + 1
                while (nc < BOARD_SIZE) {
                    val p = board[r][nc]
                    if (p != null && p.type == startPiece.type && p.special != SpecialType.KINGS_SEAL) {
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

        // Vertical runs
        for (c in 0 until BOARD_SIZE) {
            var r = 0
            while (r < BOARD_SIZE) {
                val startPiece = board[r][c]
                if (startPiece == null || startPiece.special == SpecialType.KINGS_SEAL) {
                    r++
                    continue
                }
                val run = mutableListOf(GridCoord(r, c))
                var nr = r + 1
                while (nr < BOARD_SIZE) {
                    val p = board[nr][c]
                    if (p != null && p.type == startPiece.type && p.special != SpecialType.KINGS_SEAL) {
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
        a: GridCoord,
        b: GridCoord
    ): SpecialComboResult? {
        val pieceA = board[a.row][a.col] ?: return null
        val pieceB = board[b.row][b.col] ?: return null

        val spA = pieceA.special
        val spB = pieceB.special
        if (spA == SpecialType.NONE && spB == SpecialType.NONE) return null

        // King's Seal + King's Seal -> clear entire board
        if (spA == SpecialType.KINGS_SEAL && spB == SpecialType.KINGS_SEAL) {
            val all = (0 until BOARD_SIZE).flatMap { r ->
                (0 until BOARD_SIZE).map { c -> GridCoord(r, c) }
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

            for (r in 0 until BOARD_SIZE) {
                for (c in 0 until BOARD_SIZE) {
                    val p = board[r][c]
                    if (p != null && p.type == partner.type) {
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
            rows.forEach { r -> for (c in 0 until BOARD_SIZE) cleared.add(GridCoord(r, c)) }
            cols.forEach { c -> for (r in 0 until BOARD_SIZE) cleared.add(GridCoord(r, c)) }
            bombs.forEach { center -> cleared.addAll(area3x3(center)) }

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
                    // Mega 5x5 blast centered at b
                    cleared.addAll(areaRadius(b, 2))
                    bombs.add(b)
                }
                (spA == SpecialType.SIEGE_BOMB && (spB == SpecialType.LIGHTNING_H || spB == SpecialType.LIGHTNING_V)) ||
                    (spB == SpecialType.SIEGE_BOMB && (spA == SpecialType.LIGHTNING_H || spA == SpecialType.LIGHTNING_V)) -> {
                    // 3 rows + 3 columns around b
                    for (dr in -1..1) {
                        val rr = (b.row + dr).coerceIn(0, BOARD_SIZE - 1)
                        rows.add(rr)
                        for (c in 0 until BOARD_SIZE) cleared.add(GridCoord(rr, c))
                    }
                    for (dc in -1..1) {
                        val cc = (b.col + dc).coerceIn(0, BOARD_SIZE - 1)
                        cols.add(cc)
                        for (r in 0 until BOARD_SIZE) cleared.add(GridCoord(r, cc))
                    }
                    bombs.add(b)
                }
                else -> {
                    // Lightning + Lightning -> full cross at b
                    rows.add(b.row)
                    cols.add(b.col)
                    for (c in 0 until BOARD_SIZE) cleared.add(GridCoord(b.row, c))
                    for (r in 0 until BOARD_SIZE) cleared.add(GridCoord(r, b.col))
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
        board: List<List<BoardPiece?>>
    ): ExpandedClear {
        val cleared = initialCells.toMutableSet()
        val processedSpecials = mutableSetOf<GridCoord>()
        val queue = ArrayDeque<GridCoord>()
        queue.addAll(initialCells)

        val bombs = mutableListOf<GridCoord>()
        val rows = mutableListOf<Int>()
        val cols = mutableListOf<Int>()
        val seals = mutableListOf<GridCoord>()

        while (queue.isNotEmpty()) {
            val coord = queue.removeFirst()
            val piece = board[coord.row][coord.col] ?: continue
            if (piece.special == SpecialType.NONE || coord in processedSpecials) continue
            processedSpecials.add(coord)

            val added = mutableListOf<GridCoord>()
            when (piece.special) {
                SpecialType.LIGHTNING_H -> {
                    rows.add(coord.row)
                    for (c in 0 until BOARD_SIZE) added.add(GridCoord(coord.row, c))
                }
                SpecialType.LIGHTNING_V -> {
                    cols.add(coord.col)
                    for (r in 0 until BOARD_SIZE) added.add(GridCoord(r, coord.col))
                }
                SpecialType.SIEGE_BOMB -> {
                    bombs.add(coord)
                    added.addAll(area3x3(coord))
                }
                SpecialType.KINGS_SEAL -> {
                    seals.add(coord)
                    val targetType = PieceType.entries.random()
                    for (r in 0 until BOARD_SIZE) {
                        for (c in 0 until BOARD_SIZE) {
                            if (board[r][c]?.type == targetType) {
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

    fun area3x3(center: GridCoord): List<GridCoord> = areaRadius(center, 1)

    fun areaRadius(center: GridCoord, radius: Int): List<GridCoord> {
        val result = mutableListOf<GridCoord>()
        for (r in (center.row - radius)..(center.row + radius)) {
            for (c in (center.col - radius)..(center.col + radius)) {
                if (r in 0 until BOARD_SIZE && c in 0 until BOARD_SIZE) {
                    result.add(GridCoord(r, c))
                }
            }
        }
        return result
    }

    fun applyGravityAndRefill(board: List<List<BoardPiece?>>): List<List<BoardPiece?>> {
        val next = MutableList(BOARD_SIZE) { MutableList<BoardPiece?>(BOARD_SIZE) { null } }
        val types = PieceType.entries

        for (c in 0 until BOARD_SIZE) {
            var writeRow = BOARD_SIZE - 1
            for (r in BOARD_SIZE - 1 downTo 0) {
                val piece = board[r][c]
                if (piece != null) {
                    next[writeRow][c] = piece
                    writeRow--
                }
            }
            while (writeRow >= 0) {
                next[writeRow][c] = newPiece(types.random())
                writeRow--
            }
        }
        return next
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

    fun hasValidMoves(board: List<List<BoardPiece?>>): Boolean {
        for (r in 0 until BOARD_SIZE) {
            for (c in 0 until BOARD_SIZE) {
                val cur = GridCoord(r, c)
                val p = board[r][c] ?: continue
                if (c + 1 < BOARD_SIZE) {
                    val right = GridCoord(r, c + 1)
                    val pR = board[r][c + 1]
                    if (pR != null) {
                        if (p.special == SpecialType.KINGS_SEAL || pR.special == SpecialType.KINGS_SEAL ||
                            (p.special != SpecialType.NONE && pR.special != SpecialType.NONE)
                        ) {
                            return true
                        }
                        val swapped = swapPieces(board, cur, right)
                        if (analyzeMatches(swapped).allMatchedCells.isNotEmpty()) return true
                    }
                }
                if (r + 1 < BOARD_SIZE) {
                    val down = GridCoord(r + 1, c)
                    val pD = board[r + 1][c]
                    if (pD != null) {
                        if (p.special == SpecialType.KINGS_SEAL || pD.special == SpecialType.KINGS_SEAL ||
                            (p.special != SpecialType.NONE && pD.special != SpecialType.NONE)
                        ) {
                            return true
                        }
                        val swapped = swapPieces(board, cur, down)
                        if (analyzeMatches(swapped).allMatchedCells.isNotEmpty()) return true
                    }
                }
            }
        }
        return false
    }

    fun reshuffleBoard(board: List<List<BoardPiece?>>): List<List<BoardPiece?>> {
        val pool = board.flatten().filterNotNull().toMutableList()
        if (pool.size < BOARD_SIZE * BOARD_SIZE) {
            return generateInitialBoard()
        }
        repeat(30) {
            pool.shuffle()
            val candidate = MutableList(BOARD_SIZE) { r ->
                MutableList<BoardPiece?>(BOARD_SIZE) { c -> pool[r * BOARD_SIZE + c] }
            }
            if (analyzeMatches(candidate).allMatchedCells.isEmpty() && hasValidMoves(candidate)) {
                return candidate
            }
        }
        return generateInitialBoard()
    }
}
