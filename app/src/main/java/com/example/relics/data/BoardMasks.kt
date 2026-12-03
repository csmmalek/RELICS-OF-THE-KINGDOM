package com.example.relics.data

import com.example.relics.model.GridCoord
import com.example.relics.model.coordKey
import kotlin.math.abs

object BoardMasks {
    fun fullRect(rows: Int, cols: Int): List<List<Boolean>> =
        List(rows) { List(cols) { true } }

    fun diamond(size: Int): List<List<Boolean>> {
        val center = size / 2
        val maxDist = center + 1
        return List(size) { r ->
            List(size) { c -> abs(r - center) + abs(c - center) <= maxDist }
        }
    }

    fun cross(size: Int, armThickness: Int = 3): List<List<Boolean>> {
        val center = size / 2
        val halfArm = armThickness / 2
        return List(size) { r ->
            List(size) { c -> abs(r - center) <= halfArm || abs(c - center) <= halfArm }
        }
    }

    fun lShape(rows: Int, cols: Int, cutRows: Int, cutCols: Int): List<List<Boolean>> =
        List(rows) { r ->
            List(cols) { c -> !(r < cutRows && c >= cols - cutCols) }
        }

    fun tShape(rows: Int, cols: Int, topBarRows: Int = 3, stemWidth: Int = 4): List<List<Boolean>> {
        val startCol = (cols - stemWidth) / 2
        val endCol = startCol + stemWidth - 1
        return List(rows) { r ->
            List(cols) { c -> r < topBarRows || (c in startCol..endCol) }
        }
    }

    fun portalIslands(rows: Int, cols: Int): List<List<Boolean>> {
        val gapCol = cols / 2
        return List(rows) { r ->
            List(cols) { c -> c != gapCol && !(r == 0 && (c == 0 || c == cols - 1)) }
        }
    }

    fun holedCitadel(rows: Int, cols: Int, holes: List<GridCoord>): List<List<Boolean>> {
        val holeSet = holes.map { coordKey(it.row, it.col) }.toSet()
        return List(rows) { r ->
            List(cols) { c -> !holeSet.contains(coordKey(r, c)) }
        }
    }

    fun hourglass(rows: Int, cols: Int): List<List<Boolean>> {
        val mid = rows / 2
        return List(rows) { r ->
            val indent = if (abs(r - mid) <= 1) 1 else 0
            List(cols) { c -> c in indent until (cols - indent) }
        }
    }

    fun twinChambers(rows: Int, cols: Int): List<List<Boolean>> {
        val midCol = cols / 2
        val midRow = rows / 2
        return List(rows) { r ->
            List(cols) { c ->
                !(c == midCol && abs(r - midRow) > 1)
            }
        }
    }

    fun royalCrown(rows: Int, cols: Int): List<List<Boolean>> {
        val midCol = cols / 2
        return List(rows) { r ->
            List(cols) { c ->
                when {
                    r == 0 && (c == 1 || c == cols - 2) -> false
                    r == 1 && c == midCol && cols >= 7 -> false
                    r == rows - 1 && (c == 0 || c == cols - 1) -> false
                    else -> true
                }
            }
        }
    }

    fun octagonBastion(rows: Int, cols: Int): List<List<Boolean>> =
        List(rows) { r ->
            List(cols) { c ->
                val cornerTop = r == 0 && (c == 0 || c == cols - 1)
                val cornerBottom = r == rows - 1 && (c == 0 || c == cols - 1)
                !cornerTop && !cornerBottom
            }
        }
}
