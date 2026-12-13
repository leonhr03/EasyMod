package easymod

import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.util.zip.CRC32
import java.util.zip.Deflater
import kotlin.math.abs

/** Malt einfache 16×16-Platzhalter-Texturen, damit nichts lila-schwarz kariert aussieht. */
internal object Placeholder {
    fun colorFor(id: String): Int {
        val h = abs(id.hashCode())
        val hue = (h % 360) / 360f
        return java.awt.Color.HSBtoRGB(hue, 0.65f, 0.9f) and 0xFFFFFF
    }

    private fun shade(c: Int, f: Float): Int {
        val r = ((c shr 16 and 255) * f).toInt().coerceIn(0, 255)
        val g = ((c shr 8 and 255) * f).toInt().coerceIn(0, 255)
        val b = ((c and 255) * f).toInt().coerceIn(0, 255)
        return (0xFF shl 24) or (r shl 16) or (g shl 8) or b
    }

    /** Edelstein-Form bzw. Werkzeug-Form */
    fun item(color: Int, kind: ItemKind): ByteArray {
        val px = IntArray(256)
        if (kind == ItemKind.PLAIN || kind == ItemKind.FOOD) {
            for (y in 0 until 16) for (x in 0 until 16) {
                val d = abs(x - 7.5f) + abs(y - 7.5f)
                if (d <= 6.5f) {
                    val light = 1.25f - (x + y) / 30f
                    px[y * 16 + x] = if (d > 5.6f) shade(color, 0.45f) else shade(color, light)
                }
            }
            px[4 * 16 + 6] = shade(0xFFFFFF, 1f); px[5 * 16 + 5] = shade(0xFFFFFF, 0.95f)
        } else {
            fun set(x: Int, y: Int, c: Int) { if (x in 0..15 && y in 0..15) px[y * 16 + x] = c }
            val wood = shade(0x8B5A2B, 1f); val woodDark = shade(0x5C3A1C, 1f)
            if (kind == ItemKind.SWORD) {
                for (i in 5..14) { set(i, 15 - i, shade(color, 1.15f)); set(i - 1, 15 - i, shade(color, 0.85f)); set(i, 16 - i, shade(color, 0.7f)) }
                set(14, 1, shade(0xFFFFFF, 1f))
                for (d in -2..2) set(4 + d, 11 + d, shade(0x444444, 1f))      // Parierstange
                for (i in 1..3) { set(i, 15 - i, wood); set(i, 16 - i, woodDark) } // Griff
            } else {
                for (i in 1..10) { set(i, 15 - i, wood); set(i + 1, 15 - i, woodDark) } // Stiel
                when (kind) {
                    ItemKind.PICKAXE -> for (i in 0..9) { val y = 1 + (i - 4.5f).let { it * it }.div(9f).toInt(); set(5 + i, y, shade(color, 1.1f)); set(5 + i, y + 1, shade(color, 0.75f)) }
                    ItemKind.AXE -> for (y in 1..6) for (x in 9..14) if (x - 9 + (6 - y) <= 6) set(x, y, shade(color, if (x == 14 || y == 1) 0.75f else 1.1f))
                    ItemKind.SHOVEL -> for (y in 1..5) for (x in 10..14) if (!(x == 14 && y == 1)) set(x, y, shade(color, if (x == 14 || y == 5) 0.75f else 1.1f))
                    else -> for (x in 8..13) { set(x, 2, shade(color, 1.1f)); set(x, 3, shade(color, 0.75f)) }
                }
            }
        }
        return png(px)
    }

    /** Gesprenkelte Blockfläche mit Rand */
    fun block(color: Int): ByteArray {
        val px = IntArray(256)
        var seed = color * 31 + 7
        for (y in 0 until 16) for (x in 0 until 16) {
            seed = seed * 1103515245 + 12345
            val noise = 0.85f + ((seed ushr 16) and 0xFF) / 255f * 0.3f
            val edge = x == 0 || y == 0 || x == 15 || y == 15
            px[y * 16 + x] = shade(color, if (edge) 0.6f else noise)
        }
        return png(px)
    }

    private fun png(px: IntArray): ByteArray {
        val raw = ByteArrayOutputStream()
        for (y in 0 until 16) {
            raw.write(0)
            for (x in 0 until 16) {
                val c = px[y * 16 + x]
                raw.write(c shr 16 and 255); raw.write(c shr 8 and 255); raw.write(c and 255); raw.write(c ushr 24 and 255)
            }
        }
        val deflater = Deflater(9).apply { setInput(raw.toByteArray()); finish() }
        val comp = ByteArrayOutputStream()
        val buf = ByteArray(4096)
        while (!deflater.finished()) comp.write(buf, 0, deflater.deflate(buf))
        val out = ByteArrayOutputStream()
        val data = DataOutputStream(out)
        data.write(byteArrayOf(-119, 80, 78, 71, 13, 10, 26, 10))
        fun chunk(type: String, body: ByteArray) {
            data.writeInt(body.size)
            val t = type.toByteArray()
            data.write(t); data.write(body)
            val crc = CRC32(); crc.update(t); crc.update(body)
            data.writeInt(crc.value.toInt())
        }
        val ihdr = ByteArrayOutputStream().also { DataOutputStream(it).apply { writeInt(16); writeInt(16); write(8); write(6); write(0); write(0); write(0) } }
        chunk("IHDR", ihdr.toByteArray())
        chunk("IDAT", comp.toByteArray())
        chunk("IEND", ByteArray(0))
        return out.toByteArray()
    }
}
