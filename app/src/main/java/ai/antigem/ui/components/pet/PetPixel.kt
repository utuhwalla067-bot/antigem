package ai.antigem.ui.components.pet

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope

/**
 * Tiny pixel-art toolkit for the STARK AI pets: sprites are rows of palette keys ('.' = empty) drawn as merged
 * horizontal runs, so a whole character costs only a handful of rects per frame and stays crisp at every size.
 */
internal class PixelSprite(rows: List<String>, palette: Map<Char, Color>) {
    val cols: Int = rows.maxOf { it.length }
    val height: Int = rows.size

    private class Run(val x: Int, val y: Int, val len: Int, val color: Color)

    private val runs: Array<Run>

    init {
        val list = ArrayList<Run>()
        for (y in rows.indices) {
            val row = rows[y]
            var x = 0
            while (x < row.length) {
                val ch = row[x]
                if (ch == '.' || ch == ' ') {
                    x++
                    continue
                }
                val col = palette[ch] ?: Color.Magenta
                var end = x + 1
                while (end < row.length && row[end] == ch) end++
                list.add(Run(x, y, end - x, col))
                x = end
            }
        }
        runs = list.toTypedArray()
    }

    /** Draws the sprite centered on ([cx], [cy]) in px; [cell] is the size of one sprite pixel in px. */
    fun draw(d: DrawScope, cx: Float, cy: Float, cell: Float, alpha: Float = 1f) {
        val ox = cx - cols * cell / 2f
        val oy = cy - height * cell / 2f
        val pad = cell * 0.08f
        for (r in runs) {
            val c = if (alpha >= 1f) r.color else r.color.copy(alpha = r.color.alpha * alpha)
            d.drawRect(c, Offset(ox + r.x * cell, oy + r.y * cell), Size(r.len * cell + pad, cell + pad))
        }
    }
}

/** One blocky pixel of size [cols]×[rows] × [u], centered on ([cx], [cy]) in px. */
internal fun DrawScope.pixelBlock(color: Color, cx: Float, cy: Float, u: Float, cols: Float, rows: Float, alpha: Float = 1f) {
    val c = if (alpha >= 1f) color else color.copy(alpha = color.alpha * alpha)
    val w = cols * u
    val h = rows * u
    drawRect(c, Offset(cx - w / 2f, cy - h / 2f), Size(w + u * 0.06f, h + u * 0.06f))
}

/** One blocky pixel placed on a grid relative to ([ox], [oy]) in px. */
internal fun DrawScope.pixelAt(color: Color, ox: Float, oy: Float, u: Float, col: Int, row: Int, cols: Int = 1, rows: Int = 1, alpha: Float = 1f) {
    val c = if (alpha >= 1f) color else color.copy(alpha = color.alpha * alpha)
    drawRect(c, Offset(ox + col * u, oy + row * u), Size(cols * u + u * 0.06f, rows * u + u * 0.06f))
}

private val HEART_ROWS = arrayOf("XX.XX", "XXXXX", "XXXXX", ".XXX.", "..X..")
private val Z_ROWS = arrayOf("XXXX", "..X.", ".X..", "XXXX")

/** A chunky 5×5 pixel heart, [cell] px per pixel, centered on ([cx], [cy]). */
internal fun DrawScope.pixelHeart(color: Color, cx: Float, cy: Float, cell: Float, alpha: Float = 1f) {
    val c = if (alpha >= 1f) color else color.copy(alpha = color.alpha * alpha)
    val ox = cx - 2.5f * cell
    val oy = cy - 2.5f * cell
    for (y in HEART_ROWS.indices) {
        val row = HEART_ROWS[y]
        var x = 0
        while (x < row.length) {
            if (row[x] != 'X') {
                x++
                continue
            }
            var end = x + 1
            while (end < row.length && row[end] == 'X') end++
            drawRect(c, Offset(ox + x * cell, oy + y * cell), Size((end - x) * cell + cell * 0.06f, cell + cell * 0.06f))
            x = end
        }
    }
}

/** A chunky 4×4 pixel "z" (sleeping), [cell] px per pixel, centered on ([cx], [cy]). */
internal fun DrawScope.pixelZ(color: Color, cx: Float, cy: Float, cell: Float, alpha: Float = 1f) {
    val c = if (alpha >= 1f) color else color.copy(alpha = color.alpha * alpha)
    val ox = cx - 2f * cell
    val oy = cy - 2f * cell
    for (y in Z_ROWS.indices) {
        val row = Z_ROWS[y]
        for (x in row.indices) {
            if (row[x] == 'X') drawRect(c, Offset(ox + x * cell, oy + y * cell), Size(cell + cell * 0.06f, cell + cell * 0.06f))
        }
    }
}

/** The little four-corner anger mark above an annoyed pet's head, centered on ([cx], [cy]) in px. */
internal fun DrawScope.angerMark(color: Color, cx: Float, cy: Float, cell: Float, alpha: Float = 1f) {
    val c = if (alpha >= 1f) color else color.copy(alpha = color.alpha * alpha)
    for (side in 0..1) {
        val sgn = if (side == 0) -1f else 1f
        drawLine(c, Offset(cx + sgn * 0.55f * cell, cy - 1.5f * cell), Offset(cx + sgn * 1.4f * cell, cy - 0.55f * cell), strokeWidth = 0.42f * cell)
        drawLine(c, Offset(cx + sgn * 0.55f * cell, cy + 1.5f * cell), Offset(cx + sgn * 1.4f * cell, cy + 0.55f * cell), strokeWidth = 0.42f * cell)
    }
}
