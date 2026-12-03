package com.example.data

import com.example.model.GridCoord
import kotlin.math.abs

object BoardMasks {

    fun fullRect(rows: Int, cols: Int): List<List<Boolean>> =
        List(rows) { List(cols) { true } }

    fun diamond(size: Int): List<List<Boolean>> {
        val center = size / 2
        val maxDist = center + 1
        return List(size) { r ->
            List(size) { c ->
                abs(r - center) + abs(c - center) <= maxDist
            }
        }
    }

    /** ثماني الأضلاع: مربع تُقصّ زواياه الأربع بمثلث ضلعه [cut]. عوائق المراحل 4 و14 و28 كلها في الوسط فتبقى داخل اللوحة. */
    fun octagon(size: Int, cut: Int = 2): List<List<Boolean>> =
        List(size) { r ->
            List(size) { c ->
                val rr = minOf(r, size - 1 - r)
                val cc = minOf(c, size - 1 - c)
                rr + cc >= cut
            }
        }

    fun lShape(rows: Int, cols: Int, cutRows: Int, cutCols: Int): List<List<Boolean>> =
        List(rows) { r ->
            List(cols) { c ->
                !(r < cutRows && c >= cols - cutCols)
            }
        }

    fun tShape(rows: Int, cols: Int, topBarRows: Int = 3, stemWidth: Int = 4): List<List<Boolean>> {
        val startCol = (cols - stemWidth) / 2
        val endCol = startCol + stemWidth - 1
        return List(rows) { r ->
            List(cols) { c ->
                r < topBarRows || c in startCol..endCol
            }
        }
    }

    fun portalIslands(rows: Int, cols: Int): List<List<Boolean>> {
        val gapCol = cols / 2
        return List(rows) { r ->
            List(cols) { c ->
                c != gapCol && !(r == 0 && (c == 0 || c == cols - 1))
            }
        }
    }

    fun holedCitadel(rows: Int, cols: Int, holes: Set<GridCoord>): List<List<Boolean>> =
        List(rows) { r ->
            List(cols) { c ->
                GridCoord(r, c) !in holes
            }
        }

    fun hourglass(rows: Int, cols: Int): List<List<Boolean>> {
        val mid = rows / 2
        return List(rows) { r ->
            val indent = if (abs(r - mid) <= 1) 1 else 0
            List(cols) { c ->
                c in indent until (cols - indent)
            }
        }
    }
}
