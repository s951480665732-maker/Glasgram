/*
 * Glasgram — Custom Telegram Client based on exteraGram (https://github.com/exteraSquad/exteraGram)
 * Licensed under GNU GPL v3.0 or later, with ADDITIONAL_TERMS.md.
 */

package app.glasgram.camera

import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.ColorMatrixColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import app.glasgram.GlasgramConfig
import org.telegram.messenger.AndroidUtilities.dp

/**
 * Applies shapes, color filters, glossy/neon rings, vignette, and mirror transforms
 * to Telegram round video messages (кружки) during preview and playback.
 */
object RoundVideoEffectProcessor {

    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val overlayPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rect = RectF()

    @JvmStatic
    fun buildShapePath(shape: RoundVideoShape, bounds: RectF): Path {
        val path = Path()
        val cx = bounds.centerX()
        val cy = bounds.centerY()
        val w = bounds.width()
        val h = bounds.height()
        when (shape) {
            RoundVideoShape.CIRCLE -> {
                path.addOval(bounds, Path.Direction.CW)
            }
            RoundVideoShape.SQUIRCLE -> {
                val r = w * 0.28f
                path.addRoundRect(bounds, r, r, Path.Direction.CW)
            }
            RoundVideoShape.ROUNDED_SQUARE -> {
                val r = w * 0.16f
                path.addRoundRect(bounds, r, r, Path.Direction.CW)
            }
            RoundVideoShape.DIAMOND -> {
                path.moveTo(cx, bounds.top)
                path.lineTo(bounds.right, cy)
                path.lineTo(cx, bounds.bottom)
                path.lineTo(bounds.left, cy)
                path.close()
            }
            RoundVideoShape.HEART -> {
                val topY = bounds.top + h * 0.28f
                path.moveTo(cx, bounds.bottom - h * 0.06f)
                path.cubicTo(
                    bounds.left - w * 0.06f, bounds.top + h * 0.56f,
                    bounds.left + w * 0.02f, bounds.top + h * 0.06f,
                    cx, topY,
                )
                path.cubicTo(
                    bounds.right - w * 0.02f, bounds.top + h * 0.06f,
                    bounds.right + w * 0.06f, bounds.top + h * 0.56f,
                    cx, bounds.bottom - h * 0.06f,
                )
                path.close()
            }
        }
        return path
    }

    @JvmStatic
    fun getActiveColorFilter(): ColorFilter? {
        if (!GlasgramConfig.roundVideoEffectsEnabled) return null
        return GlasgramConfig.roundVideoFilter.toColorMatrix()?.let { ColorMatrixColorFilter(it) }
    }

    @JvmStatic
    fun drawRoundEffectsOverlay(canvas: Canvas, bounds: RectF) {
        if (!GlasgramConfig.roundVideoEffectsEnabled) return
        val filter = GlasgramConfig.roundVideoFilter
        val shape = GlasgramConfig.roundVideoShape
        val path = buildShapePath(shape, bounds)

        // Subtle color wash for stylized filters
        if (filter.tintOverlayColor != 0) {
            overlayPaint.shader = null
            overlayPaint.color = filter.tintOverlayColor
            canvas.drawPath(path, overlayPaint)
        }

        // Optional vignette
        if (GlasgramConfig.roundVideoVignette) {
            overlayPaint.shader = RadialGradient(
                bounds.centerX(),
                bounds.centerY(),
                bounds.width() * 0.58f,
                0x00000000,
                0x99000000.toInt(),
                Shader.TileMode.CLAMP,
            )
            canvas.drawPath(path, overlayPaint)
            overlayPaint.shader = null
        }

        // Glowing / Aero border ring
        val strokeDp = GlasgramConfig.roundVideoBorderWidthDp
        if (GlasgramConfig.roundVideoGlowRing && strokeDp > 0f) {
            val strokePx = dp(strokeDp).toFloat()
            rect.set(bounds)
            rect.inset(strokePx * 0.5f, strokePx * 0.5f)
            val ringPath = buildShapePath(shape, rect)
            val baseColor = GlasgramConfig.roundVideoRingColor
            borderPaint.strokeWidth = strokePx
            borderPaint.shader = LinearGradient(
                rect.left, rect.top, rect.right, rect.bottom,
                0xFFFFFFFF.toInt(),
                baseColor,
                Shader.TileMode.CLAMP,
            )
            canvas.drawPath(ringPath, borderPaint)
            borderPaint.shader = null
        }
    }

    @JvmStatic
    fun getPlaybackSpeed(): Float =
        if (GlasgramConfig.roundVideoEffectsEnabled) GlasgramConfig.roundVideoSpeed else 1.0f

    @JvmStatic
    fun shouldMirrorFront(): Boolean =
        GlasgramConfig.roundVideoEffectsEnabled && GlasgramConfig.roundVideoMirrorFront
}
