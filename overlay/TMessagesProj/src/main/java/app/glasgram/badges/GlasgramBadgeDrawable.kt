/*
 * Glasgram — Custom Telegram Client based on exteraGram (https://github.com/exteraSquad/exteraGram)
 * Licensed under GNU GPL v3.0 or later, with ADDITIONAL_TERMS.md.
 */

package app.glasgram.badges

import android.content.Context
import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.drawable.Drawable
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ImageSpan
import androidx.core.content.ContextCompat
import app.glasgram.icons.GlasgramIconCatalog
import org.telegram.messenger.AndroidUtilities.dp

/**
 * Renders the Glasgram user badge icon inline next to a user's or chat's name.
 * Uses the actual generated Glasgram icon drawable when bundled, falling back to a crisp vector badge.
 */
class GlasgramBadgeDrawable(
    context: Context,
    private val info: GlasgramBadgeManager.BadgeInfo,
    private val sizePx: Int = dp(16f),
) : Drawable() {

    private val wrapped: Drawable? = run {
        val entry = GlasgramIconCatalog.findById(info.badgeIconId)
        val resId = GlasgramIconCatalog.resolveDrawableResId(context, entry)
        if (resId != 0) ContextCompat.getDrawable(context, resId)?.mutate() else null
    }
    private val fallbackPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rect = RectF()

    init {
        setBounds(0, 0, sizePx, sizePx)
    }

    override fun draw(canvas: Canvas) {
        if (wrapped != null) {
            wrapped.bounds = bounds
            wrapped.draw(canvas)
            return
        }
        rect.set(bounds)
        val r = rect.width() * 0.24f
        fallbackPaint.shader = LinearGradient(
            0f, rect.top, 0f, rect.bottom,
            info.accentColor, 0xFF0E2A3F.toInt(), Shader.TileMode.CLAMP,
        )
        canvas.drawRoundRect(rect, r, r, fallbackPaint)
        fallbackPaint.shader = null
        fallbackPaint.color = 0xFFFFFFFF.toInt()
        canvas.drawCircle(rect.centerX(), rect.centerY() - rect.height() * 0.14f, rect.width() * 0.16f, fallbackPaint)
        canvas.drawArc(
            rect.left + rect.width() * 0.2f,
            rect.centerY() + rect.height() * 0.02f,
            rect.right - rect.width() * 0.2f,
            rect.bottom - rect.height() * 0.08f,
            180f, 180f, true, fallbackPaint,
        )
    }

    override fun getIntrinsicWidth(): Int = sizePx
    override fun getIntrinsicHeight(): Int = sizePx
    override fun setAlpha(alpha: Int) {
        wrapped?.alpha = alpha
        fallbackPaint.alpha = alpha
    }

    override fun setColorFilter(colorFilter: ColorFilter?) {
        wrapped?.colorFilter = colorFilter
        fallbackPaint.colorFilter = colorFilter
    }

    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT

    companion object {
        /**
         * Helper for DialogCell / ProfileActivity / UserName spans:
         * appends the Glasgram icon badge next to [name] when [userId] is a Glasgram user.
         */
        @JvmStatic
        fun decorateUserName(context: Context, userId: Long, name: CharSequence?): CharSequence {
            val safeName = name ?: return ""
            val badge = GlasgramBadgeManager.getBadgeForUser(userId) ?: return safeName
            val ssb = SpannableStringBuilder(safeName).append("  ")
            val drawable = GlasgramBadgeDrawable(context, badge, dp(15f))
            ssb.setSpan(ImageSpan(drawable, ImageSpan.ALIGN_CENTER), ssb.length - 1, ssb.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            return ssb
        }
    }
}
