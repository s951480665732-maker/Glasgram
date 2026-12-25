/*
 * Glasgram — Custom Telegram Client based on exteraGram (https://github.com/exteraSquad/exteraGram)
 * Licensed under GNU GPL v3.0 or later, with ADDITIONAL_TERMS.md.
 */

package app.glasgram.icons

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import app.glasgram.GlasgramConfig
import app.glasgram.theme.GlasgramDrawableFactory
import app.glasgram.theme.GlasgramStyle
import org.telegram.messenger.AndroidUtilities.dp
import org.telegram.messenger.NotificationCenter
import org.telegram.ui.ActionBar.ActionBar
import org.telegram.ui.ActionBar.BaseFragment
import org.telegram.ui.Components.BulletinFactory
import org.telegram.ui.Components.LayoutHelper

/**
 * Interactive icon picker modeled after the Frutiger Aero / Nintendo 3DS icon selector:
 * - Style switcher tabs at top (Frutiger Aero / Жидкое стекло 3 / Material Design 3)
 * - Glossy rounded icon grid tailored to the active style
 * - Matching pill-shaped "OK" confirmation button
 */
class GlasgramIconPickerActivity : BaseFragment() {

    private var previewStyle: GlasgramStyle = GlasgramConfig.activeStyle
    private var selectedIconId: String = GlasgramConfig.getSelectedIconIdForCurrentStyle()

    private lateinit var rootContainer: FrameLayout
    private lateinit var titleView: TextView
    private lateinit var tabsRow: LinearLayout
    private lateinit var gridLayout: GridLayout
    private lateinit var okButton: TextView

    override fun createView(context: Context): View {
        actionBar.setBackButtonImage(org.telegram.messenger.R.drawable.ic_ab_back)
        actionBar.setTitle("Выберите значок")
        actionBar.setActionBarMenuOnItemClick(object : ActionBar.ActionBarMenuOnItemClick() {
            override fun onItemClick(id: Int) {
                if (id == -1) finishFragment()
            }
        })

        rootContainer = FrameLayout(context)

        val scroll = ScrollView(context).apply {
            isFillViewport = true
        }

        val column = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(20f), dp(24f), dp(20f), dp(32f))
        }

        titleView = TextView(context).apply {
            text = "Выберите значок."
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, 24f)
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            gravity = Gravity.CENTER
        }
        column.addView(titleView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 14))

        tabsRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        column.addView(tabsRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 20))

        gridLayout = GridLayout(context).apply {
            alignmentMode = GridLayout.ALIGN_BOUNDS
            useDefaultMargins = false
        }
        column.addView(gridLayout, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL, 0, 4, 0, 28))

        okButton = TextView(context).apply {
            text = "OK"
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, 17f)
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            gravity = Gravity.CENTER
            setOnClickListener {
                val entry = GlasgramIconCatalog.findById(selectedIconId)
                GlasgramConfig.activeStyle = previewStyle
                GlasgramConfig.setSelectedIconIdForStyle(previewStyle, entry.id)
                GlasgramIconCatalog.applyLauncherIcon(entry)
                NotificationCenter.getGlobalInstance()
                    .postNotificationName(NotificationCenter.needSetDayNightTheme)
                BulletinFactory.of(this@GlasgramIconPickerActivity)
                    .createSuccessBulletin("Стиль ${previewStyle.displayName} и значок «${entry.title}» применены")
                    .show()
                finishFragment()
            }
        }
        column.addView(okButton, LayoutHelper.createLinear(180, 48, Gravity.CENTER_HORIZONTAL))

        scroll.addView(column, LayoutHelper.createScroll(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL))
        rootContainer.addView(scroll, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT))

        render()
        fragmentView = rootContainer
        return fragmentView
    }

    private fun render() {
        val ctx = context ?: return
        rootContainer.background = GlasgramDrawableFactory.createBackdrop(previewStyle)
        titleView.setTextColor(previewStyle.textPrimaryColor)

        okButton.background = GlasgramDrawableFactory.createPillButton(previewStyle)
        okButton.setTextColor(
            if (previewStyle == GlasgramStyle.MATERIAL_3) Color.WHITE else previewStyle.textPrimaryColor,
        )

        // Style tabs
        tabsRow.removeAllViews()
        for (style in GlasgramStyle.entries) {
            val isActive = style == previewStyle
            val tab = TextView(ctx).apply {
                text = style.shortName
                setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13f)
                typeface = if (isActive) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
                gravity = Gravity.CENTER
                setPadding(dp(14f), dp(8f), dp(14f), dp(8f))
                background = GlasgramDrawableFactory.createCard(style, selected = isActive)
                setTextColor(if (isActive) style.textPrimaryColor else previewStyle.textSecondaryColor)
                setOnClickListener {
                    previewStyle = style
                    selectedIconId = when (style) {
                        GlasgramStyle.FRUTIGER_AERO -> GlasgramConfig.selectedAeroIconId
                        GlasgramStyle.LIQUID_GLASS_3 -> GlasgramConfig.selectedLiquidGlassIconId
                        GlasgramStyle.MATERIAL_3 -> GlasgramConfig.selectedMaterial3IconId
                    }
                    render()
                }
            }
            tabsRow.addView(tab, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 4f, 0f, 4f, 0f))
        }

        // Icon grid
        val icons = GlasgramIconCatalog.iconsForStyle(previewStyle)
        gridLayout.removeAllViews()
        gridLayout.columnCount = if (previewStyle == GlasgramStyle.FRUTIGER_AERO) 4 else 2

        val tileSizeDp = if (previewStyle == GlasgramStyle.FRUTIGER_AERO) 74 else 112
        for (entry in icons) {
            val isSelected = entry.id == selectedIconId
            val holder = LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(6f), dp(6f), dp(6f), dp(6f))
            }
            val frame = FrameLayout(ctx).apply {
                background = GlasgramDrawableFactory.createCard(previewStyle, selected = isSelected)
                val pad = dp(if (isSelected) 5f else 3f)
                setPadding(pad, pad, pad, pad)
            }
            val imageView = ImageView(ctx).apply {
                scaleType = ImageView.ScaleType.FIT_CENTER
                val resId = GlasgramIconCatalog.resolveDrawableResId(ctx, entry)
                if (resId != 0) {
                    setImageResource(resId)
                } else {
                    setBackgroundColor(entry.primaryColor)
                }
            }
            frame.addView(imageView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT))
            holder.addView(frame, LayoutHelper.createLinear(tileSizeDp, tileSizeDp))

            val label = TextView(ctx).apply {
                text = entry.title
                setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11f)
                setTextColor(previewStyle.textPrimaryColor)
                typeface = if (isSelected) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
                gravity = Gravity.CENTER
            }
            holder.addView(label, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 0, 4, 0, 0))

            holder.setOnClickListener {
                selectedIconId = entry.id
                render()
            }
            gridLayout.addView(holder)
        }
    }
}
