package shotdiff

import java.awt.image.BufferedImage
import javax.imageio.ImageIO
import java.io.File

/**
 * Pixel compare (2024-05).
 *
 * A pixel differs when any of R/G/B is off by
 * more than [tolerance]. Alpha is not compared
 * (the screenshots are opaque; a transparent
 * baseline is a bug in the test, not the diff).
 */
data class DiffReport(
val changed: Int,
    val total: Int,
    val minX: Int, val minY: Int,
    val maxX: Int, val maxY: Int,
) {
val ratio: Double get() =
    if (total == 0) 0.0 else changed.toDouble() / total
}

object Compare {

    fun run(base: File, new: File,
            tolerance: Int = 2,
            border: Int = 1): DiffReport {
        val a = ImageIO.read(base)
        val b = ImageIO.read(new)
        require(a.width == b.width &&
                a.height == b.height) {
            "size mismatch: ${a.width}x${a.height}" +
                " vs ${b.width}x${b.height}"
        }
        var changed = 0
        var minX = a.width; var minY = a.height
        var maxX = -1; var maxY = -1
        val w = a.width; val h = a.height
        for (y in border until h - border) {
            for (x in border until w - border) {
                if (differs(a, b, x, y, tolerance)) {
                    changed++
                    if (x < minX) minX = x
                    if (y < minY) minY = y
                    if (x > maxX) maxX = x
                    if (y > maxY) maxY = y
                }
            }
        }
        return DiffReport(
            changed, (w - 2 * border) * (h - 2 * border),
            minX, minY, maxX, maxY)
    }

    private fun differs(a: BufferedImage,
                        b: BufferedImage,
                        x: Int, y: Int,
                        tol: Int): Boolean {
        val ra = (a.getRGB(x, y) shr 16) and 0xFF
        val rb = (b.getRGB(x, y) shr 16) and 0xFF
        val ga = (a.getRGB(x, y) shr 8) and 0xFF
        val gb = (b.getRGB(x, y) shr 8) and 0xFF
        val ba = a.getRGB(x, y) and 0xFF
        val bb = b.getRGB(x, y) and 0xFF
        return Math.abs(ra - rb) > tol ||
               Math.abs(ga - gb) > tol ||
               Math.abs(ba - bb) > tol
    }
}
