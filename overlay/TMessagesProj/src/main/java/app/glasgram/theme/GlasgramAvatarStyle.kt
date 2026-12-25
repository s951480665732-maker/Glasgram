/*
 * Glasgram — Custom Telegram Client based on exteraGram (https://github.com/exteraSquad/exteraGram)
 * Licensed under GNU GPL v3.0 or later, with ADDITIONAL_TERMS.md.
 */

package app.glasgram.theme

import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import app.glasgram.GlasgramConfig
import org.telegram.messenger.AndroidUtilities.dp

/**
 * Applies the selected Glasgram visual style (Frutiger Aero glossy bevel,
 * Liquid Glass 3 frosted rim, or Material Design 3 clean tonal ring) to avatars.
 */
object GlasgramAvatarStyle {

    private val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
    }
    private val glossPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rect = RectF()
    private val glossRect = RectF()

    @JvmStatic
    fun getAvatarRadius(sizePx: Int): Int {
        if (!GlasgramConfig.applyStyleToAvatars) {
            return sizePx / 2
        }
        return (sizePx * GlasgramConfig.activeStyle.avatarRadiusFraction).toInt()
    }

    @JvmStatic
    fun drawAvatarOverlay(canvas: Canvas, left: Float, top: Float, right: Float, bottom: Float) {
        if (!GlasgramConfig.applyStyleToAvatars) return
        val style = GlasgramConfig.activeStyle
        val intensity = GlasgramConfig.styleIntensity
        val width = right - left
        if (width < dp(20f)) return

        rect.set(left, top, right, bottom)
        val radius = width * style.avatarRadiusFraction

        when (style) {
            GlasgramStyle.FRUTIGER_AERO -> {
                // Top glass dome sheen
                glossRect.set(left + width * 0.08f, top + width * 0.04f, right - width * 0.08f, top + width * 0.44f)
                val alphaTop = (120 * intensity).toInt()
                glossPaint.shader = LinearGradient(
                    0f, glossRect.top, 0f, glossRect.bottom,
                    (alphaTop shl 24) or 0x00FFFFFF,
                    0x00FFFFFF,
                    Shader.TileMode.CLAMP,
                )
                canvas.drawRoundRect(glossRect, radius * 0.85f, radius * 0.85f, glossPaint)
                glossPaint.shader = null

                // Crisp metallic Aero bezel
                framePaint.strokeWidth = dp(1.8f).toFloat()
                framePaint.shader = LinearGradient(
                    0f, top, 0f, bottom,
                    ((230 * intensity).toInt() shl 24) or 0x00FFFFFF,
                    ((160 * intensity).toInt() shl 24) or 0x008A9AA8,
                    Shader.TileMode.CLAMP,
                )
                rect.inset(framePaint.strokeWidth * 0.5f, framePaint.strokeWidth * 0.5f)
                canvas.drawRoundRect(rect, radius, radius, framePaint)
                framePaint.shader = null
            }

            GlasgramStyle.LIQUID_GLASS_3 -> {
                // Specular frosted rim with soft cyan-to-violet refraction
                framePaint.strokeWidth = dp(2f).toFloat()
                framePaint.shader = LinearGradient(
                    left, top, right, bottom,
                    ((215 * intensity).toInt() shl 24) or 0x00FFFFFF,
                    ((185 * intensity).toInt() shl 24) or 0x007DD3FC,
                    Shader.TileMode.CLAMP,
                )
                rect.inset(framePaint.strokeWidth * 0.5f, framePaint.strokeWidth * 0.5f)
                canvas.drawRoundRect(rect, radius, radius, framePaint)
                framePaint.shader = null
            }

            GlasgramStyle.MATERIAL_3 -> {
                // Subtle MD3 tonal outline ring
                framePaint.strokeWidth = dp(1.5f).toFloat()
                framePaint.color = (((95 * intensity).toInt()) shl 24) or (style.accentColor and 0x00FFFFFF)
                rect.inset(framePaint.strokeWidth * 0.5f, framePaint.strokeWidth * 0.5f)
                canvas.drawRoundRect(rect, radius, radius, framePaint)
            }
        }
    }
}
