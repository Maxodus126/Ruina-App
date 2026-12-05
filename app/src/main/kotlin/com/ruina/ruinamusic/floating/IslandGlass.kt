// IslandGlass.kt
// Ruina Dynamic Island — the "Liquid glass" look, taken from Auvalys (GPL-3.0,
// https://github.com/zouvaa040/Auvalys): the cover cropped to fill, saturated,
// frosted, seen through a veil, with a bent lens edge and a soft inner glow.
// One finished bitmap is made for the pill in the background (half size for
// speed) and drawn clipped to the pill shape, so the same look works on every
// Android version without GPU-only features.

package com.ruina.ruinamusic.floating

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.Rect
import androidx.compose.ui.graphics.Color
import coil3.imageLoader
import coil3.request.ImageRequest
import coil3.request.allowHardware
import coil3.toBitmap
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

/** Colours taken from a cover (vibrant, light vibrant, dominant, muted, dark). */
internal class CoverPalette(val vibrant: androidx.compose.ui.graphics.Color?, val lightVibrant: androidx.compose.ui.graphics.Color?, val dominant: androidx.compose.ui.graphics.Color, val muted: androidx.compose.ui.graphics.Color, val dark: androidx.compose.ui.graphics.Color) {
    companion object {
        /** A small, fast palette from a bitmap: pixels are bucketed by hue and brightness and scored. */
        fun of(bitmap: Bitmap): CoverPalette {
            val small = if (bitmap.width > 48 || bitmap.height > 48) Bitmap.createScaledBitmap(bitmap, 48, 48, true) else bitmap
            val w = small.width
            val h = small.height
            val px = IntArray(w * h)
            small.getPixels(px, 0, w, 0, 0, w, h)
            if (small !== bitmap) small.recycle()
            val counts = IntArray(12 * 4)
            val sums = Array(12 * 4) { FloatArray(3) }
            val hsv = FloatArray(3)
            var darkest = px[0]
            var darkestL = 2f
            for (p in px) {
                if (AndroidColor.alpha(p) < 128) continue
                AndroidColor.colorToHSV(p, hsv)
                val l = luminance(p)
                if (l < darkestL) {
                    darkestL = l
                    darkest = p
                }
                val bucket = ((hsv[0] / 30f).toInt().coerceIn(0, 11)) * 4 + (hsv[2] * 3.99f).toInt()
                counts[bucket]++
                sums[bucket][0] += AndroidColor.red(p).toFloat()
                sums[bucket][1] += AndroidColor.green(p).toFloat()
                sums[bucket][2] += AndroidColor.blue(p).toFloat()
            }
            fun avg(b: Int): Int =
                AndroidColor.rgb(
                    (sums[b][0] / counts[b]).roundToInt(),
                    (sums[b][1] / counts[b]).roundToInt(),
                    (sums[b][2] / counts[b]).roundToInt(),
                )
            fun c(v: Int): Color = Color(v and 0xFFFFFF)
            val total = counts.sum().coerceAtLeast(1)
            val used = counts.indices.filter { counts[it] > total / 60 }
            val dominant = counts.indices.maxByOrNull { counts[it] }?.takeIf { counts[it] > 0 }?.let(::avg)?.let(::c) ?: Color(0xFF2E2E30)
            fun sat(c0: Int): Pair<Float, Float> {
                AndroidColor.colorToHSV(c0, hsv)
                return hsv[1] to hsv[2]
            }
            val colors = used.map { avg(it) to counts[it] }
            val vibrant = colors.filter { sat(it.first).first > 0.35f && sat(it.first).second in 0.3f..0.9f }
                .maxByOrNull { sat(it.first).first * it.second }?.first?.let(::c)
            val lightVibrant = colors.filter { sat(it.first).first > 0.3f && sat(it.first).second > 0.75f }
                .maxByOrNull { sat(it.first).first * it.second }?.first?.let(::c)
            val muted = colors.filter { sat(it.first).first < 0.4f && sat(it.first).second in 0.25f..0.8f }
                .maxByOrNull { it.second }?.first?.let(::c) ?: dominant
            return CoverPalette(vibrant, lightVibrant, dominant, muted, c(darkest))
        }

        fun luminance(c: Int): Float {
            fun ch(v: Int): Float {
                val s = v / 255f
                return if (s <= 0.03928f) s / 12.92f else Math.pow(((s + 0.055f) / 1.055f).toDouble(), 2.4).toFloat()
            }
            return (0.2126f * ch(AndroidColor.red(c)) + 0.7152f * ch(AndroidColor.green(c)) + 0.0722f * ch(AndroidColor.blue(c)))
        }
    }
}

/** A finished liquid-glass picture for one pill size: frosted cover + veil + lens rim. */
internal object LiquidGlass {
    private const val VEIL_DARK = 0xFF14121A.toInt()
    private const val VEIL_LIGHT = 0xFFFFFFFF.toInt()
    private const val SCENE = 0xFF59607A.toInt()

    /**
     * Loads the artwork at the pill's pixel size and builds the glass picture off the main
     * thread. Returns null when there is no artwork or it cannot be read.
     */
    suspend fun loadAndMake(context: Context, url: String?, width: Int, height: Int, radius: Int, blur01: Float, density: Float): Bitmap? {
        if (url.isNullOrBlank()) return null
        val cover = try {
            val req = ImageRequest.Builder(context).data(url).size(width, height).allowHardware(false).build()
            context.imageLoader.execute(req).image?.toBitmap()
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            null
        } ?: return null
        return withContext(Dispatchers.Default) { make(cover, width, height, radius, blur01, density) }
    }

    /** Loads the artwork and derives its palette off the main thread (null when unavailable). */
    suspend fun loadPalette(context: Context, url: String?): CoverPalette? {
        if (url.isNullOrBlank()) return null
        val cover = try {
            val req = ImageRequest.Builder(context).data(url).size(128).allowHardware(false).build()
            context.imageLoader.execute(req).image?.toBitmap()
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            null
        } ?: return null
        return withContext(Dispatchers.Default) {
            runCatching { CoverPalette.of(cover) }.getOrNull()
        }
    }

    /** Builds the finished pill bitmap from a full-size cover (call off the main thread). */
    fun make(cover: Bitmap, wFull: Int, hFull: Int, radiusFull: Int, blur01: Float, density: Float): Bitmap {
        var w = (wFull / 2).coerceAtLeast(8)
        var h = (hFull / 2).coerceAtLeast(8)
        var k = 0.5f
        val longSide = max(w, h)
        if (longSide > 720) {
            k *= 720f / longSide
            w = w * 720 / longSide
            h = h * 720 / longSide
        }
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(bmp)
        if (cover.isRecycled) {
            canvas.drawColor(SCENE)
        } else {
            val scale = max(w.toFloat() / cover.width, h.toFloat() / cover.height)
            val sw = (w / scale).roundToInt().coerceIn(1, cover.width)
            val sh = (h / scale).roundToInt().coerceIn(1, cover.height)
            val src = Rect((cover.width - sw) / 2, (cover.height - sh) / 2, (cover.width + sw) / 2, (cover.height + sh) / 2)
            val paint = Paint(Paint.FILTER_BITMAP_FLAG).apply {
                colorFilter = ColorMatrixColorFilter(ColorMatrix().apply { setSaturation(1.5f) })
            }
            canvas.drawBitmap(cover, src, Rect(0, 0, w, h), paint)
        }
        val px = IntArray(w * h)
        bmp.getPixels(px, 0, w, 0, 0, w, h)
        bmp.recycle()
        // blur strength = 18dp x min(1, height/72dp) x (0.3 + coverBlur/100); three box passes approach a Gaussian
        val heightDp = hFull / density
        val strength = 18f * density * k * min(1f, heightDp / 72f) * (0.3f + blur01)
        val r = (strength * 0.85f).roundToInt().coerceIn(1, 48)
        val tmp = IntArray(px.size)
        repeat(3) { boxBlur(px, tmp, w, h, r) }
        var luma = 0.0
        var count = 0
        var i = 0
        while (i < px.size) {
            val c = px[i]
            val rr = (c shr 16) and 0xFF
            val gg = (c shr 8) and 0xFF
            val bb = c and 0xFF
            luma += (0.299 * rr + 0.587 * gg + 0.114 * bb) / 255.0
            count++
            i += 5
        }
        val avgLuma = (luma / count).toFloat()
        val light = avgLuma > 0.55f
        val veil = if (light) VEIL_LIGHT else VEIL_DARK
        val a = if (light) 0.34f + 0.26f * smooth(0.55f, 0.20f, avgLuma) else 0.30f + 0.38f * smooth(0.55f, 0.85f, avgLuma)
        val vr = ((veil shr 16) and 0xFF) * a
        val vg = ((veil shr 8) and 0xFF) * a
        val vb = (veil and 0xFF) * a
        val keep = 1f - a
        for (idx in px.indices) {
            val c = px[idx]
            val r = (((c shr 16) and 0xFF) * keep + vr).toInt()
            val g = (((c shr 8) and 0xFF) * keep + vg).toInt()
            val b = ((c and 0xFF) * keep + vb).toInt()
            px[idx] = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
        }
        val depth = min(24f * density * k, h / 3f)
        val lensed = lens(px, w, h, depth, (radiusFull * k).coerceAtMost(min(w, h) / 2f), if (light) 0.20f else 0.15f)
        return Bitmap.createBitmap(lensed, w, h, Bitmap.Config.ARGB_8888)
    }

    private fun smooth(e0: Float, e1: Float, x: Float): Float {
        val t = ((x - e0) / (e1 - e0)).coerceIn(0f, 1f)
        return t * t * (3f - 2f * t)
    }

    /** One horizontal and one vertical box blur pass (three passes approach a Gaussian). */
    private fun boxBlur(px: IntArray, tmp: IntArray, w: Int, h: Int, r: Int) {
        val div = r * 2 + 1
        for (y in 0 until h) {
            var rr = 0
            var rg = 0
            var rb = 0
            val row = y * w
            for (i in -r..r) {
                val c = px[row + i.coerceIn(0, w - 1)]
                rr += (c shr 16) and 0xFF
                rg += (c shr 8) and 0xFF
                rb += c and 0xFF
            }
            for (x in 0 until w) {
                tmp[row + x] = (0xFF shl 24) or ((rr / div) shl 16) or ((rg / div) shl 8) or (rb / div)
                val out = px[row + (x - r).coerceIn(0, w - 1)]
                val inn = px[row + (x + r + 1).coerceIn(0, w - 1)]
                rr += ((inn shr 16) and 0xFF) - ((out shr 16) and 0xFF)
                rg += ((inn shr 8) and 0xFF) - ((out shr 8) and 0xFF)
                rb += (inn and 0xFF) - (out and 0xFF)
            }
        }
        for (x in 0 until w) {
            var rr = 0
            var rg = 0
            var rb = 0
            for (i in -r..r) {
                val c = tmp[i.coerceIn(0, h - 1) * w + x]
                rr += (c shr 16) and 0xFF
                rg += (c shr 8) and 0xFF
                rb += c and 0xFF
            }
            for (y in 0 until h) {
                px[y * w + x] = (0xFF shl 24) or ((rr / div) shl 16) or ((rg / div) shl 8) or (rb / div)
                val out = tmp[(y - r).coerceIn(0, h - 1) * w + x]
                val inn = tmp[(y + r + 1).coerceIn(0, h - 1) * w + x]
                rr += ((inn shr 16) and 0xFF) - ((out shr 16) and 0xFF)
                rg += ((inn shr 8) and 0xFF) - ((out shr 8) and 0xFF)
                rb += (inn and 0xFF) - (out and 0xFF)
            }
        }
    }

    /** Near the rounded rim the picture is pulled inward and lit by a soft inner glow. */
    private fun lens(px: IntArray, w: Int, h: Int, depth: Float, radius: Float, glow: Float): IntArray {
        if (depth < 1f) return px
        val out = IntArray(px.size)
        val cx = (w - 1) / 2f
        val cy = (h - 1) / 2f
        val hw = w / 2f
        val hh = h / 2f
        val rad = radius.coerceIn(0f, min(hw, hh))
        val glowDepth = depth * 0.7f
        for (y in 0 until h) {
            for (x in 0 until w) {
                val px0 = x - cx
                val py0 = y - cy
                val qx = abs(px0) - (hw - rad)
                val qy = abs(py0) - (hh - rad)
                var nx: Float
                var ny: Float
                val d: Float
                if (qx > 0f && qy > 0f) {
                    val len = sqrt(qx * qx + qy * qy).coerceAtLeast(0.0001f)
                    d = rad - len
                    nx = qx / len
                    ny = qy / len
                } else if (qx > qy) {
                    d = rad - qx
                    nx = 1f
                    ny = 0f
                } else {
                    d = rad - qy
                    nx = 0f
                    ny = 1f
                }
                if (px0 < 0f) nx = -nx
                if (py0 < 0f) ny = -ny
                val i = y * w + x
                if (d >= depth) {
                    out[i] = px[i]
                    continue
                }
                val t = 1f - (d / depth).coerceIn(0f, 1f)
                val pull = 1.6f * depth * t * t
                val sx = (x - nx * pull).roundToInt().coerceIn(0, w - 1)
                val sy = (y - ny * pull).roundToInt().coerceIn(0, h - 1)
                var c = px[sy * w + sx]
                if (d < glowDepth) {
                    val g = 1f - d.coerceAtLeast(0f) / glowDepth
                    val a = glow * g * g
                    val r = (((c shr 16) and 0xFF) + (255 - ((c shr 16) and 0xFF)) * a).toInt()
                    val gg = (((c shr 8) and 0xFF) + (255 - ((c shr 8) and 0xFF)) * a).toInt()
                    val b = ((c and 0xFF) + (255 - (c and 0xFF)) * a).toInt()
                    c = (0xFF shl 24) or (r shl 16) or (gg shl 8) or b
                }
                out[i] = c
            }
        }
        return out
    }
}
