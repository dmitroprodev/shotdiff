package shotdiff

import java.awt.image.BufferedImage
import javax.imageio.ImageIO
import java.io.File

/**
 * HTML report (2024-05): two images + heatmap +
 * the count. One file, base64-inlined images,
 * no assets, no JS.
 */
object Report {

    fun write(base: File, new: File,
              diff: Compare.DiffReport,
              out: File) {
        val heat = heatmap(base, new, diff)
        val b64 = { f: File ->
            java.util.Base64.getEncoder().encodeToString(
                f.readBytes())
        }
        val box = if (diff.maxX >= diff.minX)
            "x=${diff.minX} y=${diff.minY}" +
                " w=${diff.maxX - diff.minX + 1}" +
                " h=${diff.maxY - diff.minY + 1}"
        else "none"
        out.writeText(
            """
            <!doctype html>
            <title>shotdiff</title>
            <meta charset="utf-8">
            <style>
              body { font: 14px/1.5 sans-serif; }
              .row { display: flex; gap: 16px; }
              img { border: 1px solid #ccc; }
            </style>
            <h1>shotdiff</h1>
            <p>changed: ${diff.changed} / ${diff.total}
               (${(diff.ratio * 100).toString()}%)</p>
            <p>box: $box</p>
            <div class="row">
              <div><b>base</b><br>
                <img src="data:image/png;base64,${b64(base)}"></div>
              <div><b>new</b><br>
                <img src="data:image/png;base64,${b64(new)}"></div>
              <div><b>diff</b><br>
                <img src="data:image/png;base64,${b64(heat)}"></div>
            </div>
            """.trimIndent())
    }

    private fun heatmap(base: File, new: File,
                        d: Compare.DiffReport): File {
        val a = ImageIO.read(base)
        val b = ImageIO.read(new)
        val out = BufferedImage(a.width, a.height,
            BufferedImage.TYPE_INT_RGB)
        for (y in 0 until a.height) {
            for (x in 0 until a.width) {
                val ra = (a.getRGB(x, y) shr 16) and 0xFF
                val rb = (b.getRGB(x, y) shr 16) and 0xFF
                val c = if (Math.abs(ra - rb) > 2)
                    0xFFFF0000.toInt() else 0xFFFFFFFF.toInt()
                out.setRGB(x, y, c)
            }
        }
        val f = File.createTempFile("shotdiff-heat", ".png")
        ImageIO.write(out, "png", f)
        return f
    }
}
