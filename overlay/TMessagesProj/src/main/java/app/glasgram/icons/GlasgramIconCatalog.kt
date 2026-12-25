/*
 * Glasgram — Custom Telegram Client based on exteraGram (https://github.com/exteraSquad/exteraGram)
 * Licensed under GNU GPL v3.0 or later, with ADDITIONAL_TERMS.md.
 */

package app.glasgram.icons

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import app.glasgram.GlasgramConfig
import app.glasgram.theme.GlasgramStyle
import org.telegram.messenger.ApplicationLoader
import org.telegram.messenger.FileLog
import org.telegram.messenger.Utilities

/**
 * Catalog mapping each Glasgram visual style to its dedicated icon set.
 * - Frutiger Aero: 8 glossy glass silhouette icons matching the reference picker
 * - Liquid Glass 3: 4 frosted translucent icons
 * - Material Design 3: 4 tonal Material You icons
 */
object GlasgramIconCatalog {

    data class IconEntry(
        val id: String,
        val style: GlasgramStyle,
        val title: String,
        val drawableName: String,
        val aliasClassName: String,
        val primaryColor: Int,
        val isDark: Boolean = false,
    )

    val ALL_ICONS: List<IconEntry> = listOf(
        // Frutiger Aero (8 icons)
        IconEntry("aero_red", GlasgramStyle.FRUTIGER_AERO, "Красный", "glasgram_icon_aero_red", "org.telegram.messenger.GlasgramAeroRedAlias", 0xFFE53935.toInt()),
        IconEntry("aero_navy", GlasgramStyle.FRUTIGER_AERO, "Тёмно-синий", "glasgram_icon_aero_navy", "org.telegram.messenger.GlasgramAeroNavyAlias", 0xFF14425E.toInt(), isDark = true),
        IconEntry("aero_green", GlasgramStyle.FRUTIGER_AERO, "Зелёный", "glasgram_icon_aero_green", "org.telegram.messenger.GlasgramAeroGreenAlias", 0xFF28A728.toInt()),
        IconEntry("aero_yellow", GlasgramStyle.FRUTIGER_AERO, "Жёлтый", "glasgram_icon_aero_yellow", "org.telegram.messenger.GlasgramAeroYellowAlias", 0xFFF4B400.toInt()),
        IconEntry("aero_pink", GlasgramStyle.FRUTIGER_AERO, "Розовый", "glasgram_icon_aero_pink", "org.telegram.messenger.GlasgramAeroPinkAlias", 0xFFEC407A.toInt()),
        IconEntry("aero_purple", GlasgramStyle.FRUTIGER_AERO, "Фиолетовый", "glasgram_icon_aero_purple", "org.telegram.messenger.GlasgramAeroPurpleAlias", 0xFF7E57C2.toInt()),
        IconEntry("aero_orange", GlasgramStyle.FRUTIGER_AERO, "Оранжевый", "glasgram_icon_aero_orange", "org.telegram.messenger.GlasgramAeroOrangeAlias", 0xFFFB8C00.toInt()),
        IconEntry("aero_teal", GlasgramStyle.FRUTIGER_AERO, "Бирюзовый", "glasgram_icon_aero_teal", "org.telegram.messenger.GlasgramAeroTealAlias", 0xFF009688.toInt()),

        // Liquid Glass 3 (4 icons)
        IconEntry("lg3_ice", GlasgramStyle.LIQUID_GLASS_3, "Лёд", "glasgram_icon_lg3_ice", "org.telegram.messenger.GlasgramLg3IceAlias", 0xFF5CA8F8.toInt()),
        IconEntry("lg3_obsidian", GlasgramStyle.LIQUID_GLASS_3, "Обсидиан", "glasgram_icon_lg3_obsidian", "org.telegram.messenger.GlasgramLg3ObsidianAlias", 0xFF1E293B.toInt(), isDark = true),
        IconEntry("lg3_aurora", GlasgramStyle.LIQUID_GLASS_3, "Аврора", "glasgram_icon_lg3_aurora", "org.telegram.messenger.GlasgramLg3AuroraAlias", 0xFF7C60FC.toInt()),
        IconEntry("lg3_prism", GlasgramStyle.LIQUID_GLASS_3, "Призма", "glasgram_icon_lg3_prism", "org.telegram.messenger.GlasgramLg3PrismAlias", 0xFFEC4899.toInt()),

        // Material Design 3 (4 icons)
        IconEntry("md3_lavender", GlasgramStyle.MATERIAL_3, "Лаванда", "glasgram_icon_md3_lavender", "org.telegram.messenger.GlasgramMd3LavenderAlias", 0xFF6750A4.toInt()),
        IconEntry("md3_ocean", GlasgramStyle.MATERIAL_3, "Океан", "glasgram_icon_md3_ocean", "org.telegram.messenger.GlasgramMd3OceanAlias", 0xFF0061A4.toInt()),
        IconEntry("md3_sage", GlasgramStyle.MATERIAL_3, "Шалфей", "glasgram_icon_md3_sage", "org.telegram.messenger.GlasgramMd3SageAlias", 0xFF1C6B3E.toInt()),
        IconEntry("md3_coral", GlasgramStyle.MATERIAL_3, "Коралл", "glasgram_icon_md3_coral", "org.telegram.messenger.GlasgramMd3CoralAlias", 0xFFBA2E38.toInt()),
    )

    fun iconsForStyle(style: GlasgramStyle): List<IconEntry> =
        ALL_ICONS.filter { it.style == style }

    fun findById(id: String?): IconEntry =
        ALL_ICONS.firstOrNull { it.id == id } ?: ALL_ICONS.first { it.id == "aero_navy" }

    fun resolveDrawableResId(context: Context, icon: IconEntry): Int =
        context.resources.getIdentifier(icon.drawableName, "drawable", context.packageName)

    /**
     * Switches the Android launcher activity-alias to match the chosen icon.
     * Safe no-op if aliases are not yet registered in a minimal dev manifest.
     */
    fun applyLauncherIcon(icon: IconEntry) {
        if (!GlasgramConfig.applyStyleToLauncherIcon) return
        Utilities.globalQueue.postRunnable {
            try {
                val context = ApplicationLoader.applicationContext
                val pm = context.packageManager
                val pkg = context.packageName
                val target = ComponentName(pkg, icon.aliasClassName)
                pm.setComponentEnabledSetting(
                    target,
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                    PackageManager.DONT_KILL_APP,
                )
                for (entry in ALL_ICONS) {
                    if (entry.id == icon.id) continue
                    val comp = ComponentName(pkg, entry.aliasClassName)
                    pm.setComponentEnabledSetting(
                        comp,
                        PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                        PackageManager.DONT_KILL_APP,
                    )
                }
            } catch (t: Throwable) {
                FileLog.e("Glasgram failed to switch launcher icon alias", t)
            }
        }
    }
}
