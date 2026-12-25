/*
 * Glasgram — Custom Telegram Client based on exteraGram (https://github.com/exteraSquad/exteraGram)
 * Licensed under GNU GPL v3.0 or later, with ADDITIONAL_TERMS.md.
 */

package app.glasgram.voice

import android.content.Context
import android.graphics.Typeface
import android.util.TypedValue
import android.view.Gravity
import android.widget.GridLayout
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView
import app.glasgram.GlasgramConfig
import app.glasgram.theme.GlasgramDrawableFactory
import org.telegram.messenger.AndroidUtilities.dp
import org.telegram.ui.Components.LayoutHelper

/**
 * Compact dockable soundboard & voice FX panel for Telegram voice messages (ГС).
 * Styled dynamically using the active Glasgram theme (Frutiger Aero / Liquid Glass 3 / MD3).
 */
class VoiceSoundboardPanel(context: Context) : LinearLayout(context) {

    init {
        orientation = LinearLayout.VERTICAL
        val style = GlasgramConfig.activeStyle
        setPadding(dp(12f), dp(10f), dp(12f), dp(12f))
        background = GlasgramDrawableFactory.createCard(style, selected = false)

        val header = TextView(context).apply {
            text = "Панель звуков и эффектов ГС"
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f)
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(style.textPrimaryColor)
        }
        addView(header, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0f, 0f, 0f, 8f))

        // Voice FX horizontal pill strip
        val fxScroll = HorizontalScrollView(context).apply {
            isHorizontalScrollBarEnabled = false
        }
        val fxRow = LinearLayout(context).apply { orientation = HORIZONTAL }
        val renderFxChips = mutableListOf<Pair<VoiceFxPreset, TextView>>()
        for (preset in VoiceFxPreset.entries) {
            val chip = TextView(context).apply {
                text = "${preset.emoji} ${preset.title}"
                setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12f)
                setPadding(dp(12f), dp(6f), dp(12f), dp(6f))
                gravity = Gravity.CENTER
            }
            chip.setOnClickListener {
                GlasgramConfig.voiceFxPreset = preset
                for ((p, v) in renderFxChips) {
                    val active = p == preset
                    v.background = GlasgramDrawableFactory.createCard(style, selected = active)
                    v.setTextColor(if (active) style.textPrimaryColor else style.textSecondaryColor)
                    v.typeface = if (active) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
                }
            }
            renderFxChips.add(preset to chip)
            val active = preset == GlasgramConfig.voiceFxPreset
            chip.background = GlasgramDrawableFactory.createCard(style, selected = active)
            chip.setTextColor(if (active) style.textPrimaryColor else style.textSecondaryColor)
            chip.typeface = if (active) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
            fxRow.addView(chip, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 0f, 0f, 6f, 0f))
        }
        fxScroll.addView(fxRow)
        addView(fxScroll, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0f, 0f, 0f, 10f))

        // Soundboard pad grid
        val grid = GridLayout(context).apply {
            columnCount = 4
            useDefaultMargins = false
        }
        val sounds = VoiceSoundboard.getAllSounds()
        for (sound in sounds) {
            val pad = TextView(context).apply {
                text = "${sound.emoji}\n${sound.title}"
                setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11f)
                gravity = Gravity.CENTER
                setPadding(dp(4f), dp(8f), dp(4f), dp(8f))
                background = GlasgramDrawableFactory.createPillButton(style)
                setTextColor(style.textPrimaryColor)
                setOnClickListener { VoiceSoundboard.play(sound) }
            }
            val lp = GridLayout.LayoutParams().apply {
                width = 0
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(dp(3f), dp(3f), dp(3f), dp(3f))
            }
            grid.addView(pad, lp)
        }
        addView(grid, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT))
    }
}
