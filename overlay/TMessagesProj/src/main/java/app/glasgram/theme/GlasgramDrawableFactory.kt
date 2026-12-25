/*
 * Glasgram — Custom Telegram Client based on exteraGram (https://github.com/exteraSquad/exteraGram)
 * Licensed under GNU GPL v3.0 or later, with ADDITIONAL_TERMS.md.
 */

package app.glasgram.theme

import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.drawable.Drawable
import org.telegram.messenger.AndroidUtilities.dp

/**
 * Procedural drawables matching each Glasgram style without shipping heavy background bitmaps.
 */
object GlasgramDrawableFactory {

    /**
     * Full-screen backdrop drawable:
     * - Frutiger Aero: mint-to-cyan gradient + polka-dot pattern + soft top gloss wave
     * - Liquid Glass 3: deep translucent ocean gradient + floating aurora orbs
     * - Material 3: clean tonal lavender surface
     */
    fun createBackdrop(style: GlasgramStyle): Drawable = object : Drawable() {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG)

        override fun draw(canvas: Canvas) {
            val w = bounds.width().toFloat()
            val h = bounds.height().toFloat()
            if (w <= 0f || h <= 0f) return

            paint.shader = LinearGradient(
                0f, 0f, 0f, h,
                style.surfaceTopColor,
                style.surfaceBottomColor,
                Shader.TileMode.CLAMP,
            )
            canvas.drawRect(bounds, paint)
            paint.shader = null

            when {
                style.polkaDotBackdrop -> {
                    val step = dp(18f).toFloat()
                    val radius = dp(3.4f).toFloat()
                    val startY = h * 0.28f
                    var row = 0
                    var y = startY
                    while (y < h + step) {
                        val progress = ((y - startY) / (h - startY)).coerceIn(0f, 1f)
                        dotPaint.color = ((progress * 115f).toInt() shl 24) or 0x00FFFFFF
                        val offset = if (row % 2 == 1) step * 0.5f else 0f
                        var x = offset
                        while (x < w + step) {
                            canvas.drawCircle(x, y, radius, dotPaint)
                            x += step
                        }
                        y += step
                        row++
                    }
                }
                style.frostedBlur -> {
                    val orb = Paint(Paint.ANTI_ALIAS_FLAG)
                    orb.color = 0x337DD3FC
                    canvas.drawCircle(w * 0.2f, h * 0.22f, w * 0.42f, orb)
                    orb.color = 0x30A78BFA
                    canvas.drawCircle(w * 0.85f, h * 0.72f, w * 0.46f, orb)
                }
            }
        }

        override fun setAlpha(alpha: Int) {
            paint.alpha = alpha
        }

        override fun setColorFilter(colorFilter: ColorFilter?) {
            paint.colorFilter = colorFilter
        }

        @Deprecated("Deprecated in Java")
        override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
    }

    /**
     * Glossy pill button (like the Aero "OK" button in the user's reference),
     * translucent frosted pill for Liquid Glass 3, or clean tonal pill for MD3.
     */
    fun createPillButton(style: GlasgramStyle, accentOverride: Int? = null): Drawable = object : Drawable() {
        private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE
        }
        private val glossPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val rect = RectF()
        private val glossRect = RectF()

        override fun draw(canvas: Canvas) {
            rect.set(bounds)
            val pad = dp(1.5f).toFloat()
            rect.inset(pad, pad)
            val radius = rect.height() * 0.5f

            val baseColor = accentOverride ?: when (style) {
                GlasgramStyle.FRUTIGER_AERO -> 0xFF97E1F6.toInt()
                GlasgramStyle.LIQUID_GLASS_3 -> 0x55FFFFFF
                GlasgramStyle.MATERIAL_3 -> style.accentColor
            }

            if (style.glossyHighlight) {
                fillPaint.shader = LinearGradient(
                    0f, rect.top, 0f, rect.bottom,
                    lightenColor(baseColor, 0.28f),
                    darkenColor(baseColor, 0.14f),
                    Shader.TileMode.CLAMP,
                )
            } else {
                fillPaint.shader = null
                fillPaint.color = baseColor
            }
            canvas.drawRoundRect(rect, radius, radius, fillPaint)

            if (style.glossyHighlight) {
                glossRect.set(rect.left + dp(6f), rect.top + dp(2f), rect.right - dp(6f), rect.centerY())
                glossPaint.shader = LinearGradient(
                    0f, glossRect.top, 0f, glossRect.bottom,
                    0xB5FFFFFF.toInt(), 0x18FFFFFF, Shader.TileMode.CLAMP,
                )
                canvas.drawRoundRect(glossRect, glossRect.height() * 0.5f, glossRect.height() * 0.5f, glossPaint)
            }

            if (style != GlasgramStyle.MATERIAL_3) {
                strokePaint.strokeWidth = dp(1.5f).toFloat()
                strokePaint.color = 0xCCFFFFFF.toInt()
                canvas.drawRoundRect(rect, radius, radius, strokePaint)
            }
        }

        override fun setAlpha(alpha: Int) {
            fillPaint.alpha = alpha
        }

        override fun setColorFilter(colorFilter: ColorFilter?) {
            fillPaint.colorFilter = colorFilter
        }

        @Deprecated("Deprecated in Java")
        override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
    }

    /**
     * Card container drawable styled for the active Glasgram theme.
     */
    fun createCard(style: GlasgramStyle, selected: Boolean = false): Drawable = object : Drawable() {
        private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE
        }
        private val rect = RectF()

        override fun draw(canvas: Canvas) {
            val strokeW = dp(if (selected) 3f else 1.5f).toFloat()
            rect.set(bounds)
            rect.inset(strokeW * 0.5f, strokeW * 0.5f)
            val r = dp(style.cornerRadiusDp).toFloat()

            fillPaint.color = style.cardFillColor
            canvas.drawRoundRect(rect, r, r, fillPaint)

            strokePaint.strokeWidth = strokeW
            strokePaint.color = when {
                selected -> if (style == GlasgramStyle.FRUTIGER_AERO) 0xFF2B3742.toInt() else style.accentColor
                else -> style.cardStrokeColor
            }
            canvas.drawRoundRect(rect, r, r, strokePaint)
        }

        override fun setAlpha(alpha: Int) {
            fillPaint.alpha = alpha
        }

        override fun setColorFilter(colorFilter: ColorFilter?) {
            fillPaint.colorFilter = colorFilter
        }

        @Deprecated("Deprecated in Java")
        override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
    }

    private fun lightenColor(color: Int, factor: Float): Int {
        val a = (color ushr 24) and 0xFF
        val r = (color ushr 16) and 0xFF
        val g = (color ushr 8) and 0xFF
        val b = color and 0xFF
        return (a shl 24) or
            ((r + ((255 - r) * factor).toInt()).coerceIn(0, 255) shl 16) or
            ((g + ((255 - g) * factor).toInt()).coerceIn(0, 255) shl 8) or
            (b + ((255 - b) * factor).toInt()).coerceIn(0, 255)
    }

    private fun darkenColor(color: Int, factor: Float): Int {
        val a = (color ushr 24) and 0xFF
        val r = ((color ushr 16) and 0xFF) * (1f - factor)
        val g = ((color ushr 8) and 0xFF) * (1f - factor)
        val b = (color and 0xFF) * (1f - factor)
        return (a shl 24) or
            (r.toInt().coerceIn(0, 255) shl 16) or
            (g.toInt().coerceIn(0, 255) shl 8) or
            b.toInt().coerceIn(0, 255)
    }
}
