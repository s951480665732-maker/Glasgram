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
        // Frutiger Aero (16 icons)
        IconEntry("aero_red", GlasgramStyle.FRUTIGER_AERO, "Красный", "glasgram_icon_aero_red", "org.telegram.messenger.GlasgramAeroRedAlias", 0xFFE53935.toInt()),
        IconEntry("aero_navy", GlasgramStyle.FRUTIGER_AERO, "Синий", "glasgram_icon_aero_navy", "org.telegram.messenger.GlasgramAeroNavyAlias", 0xFF0A66D6.toInt(), isDark = false),
        IconEntry("aero_green", GlasgramStyle.FRUTIGER_AERO, "Зелёный", "glasgram_icon_aero_green", "org.telegram.messenger.GlasgramAeroGreenAlias", 0xFF28A728.toInt()),
        IconEntry("aero_yellow", GlasgramStyle.FRUTIGER_AERO, "Жёлтый", "glasgram_icon_aero_yellow", "org.telegram.messenger.GlasgramAeroYellowAlias", 0xFFF4B400.toInt()),
        IconEntry("aero_pink", GlasgramStyle.FRUTIGER_AERO, "Розовый", "glasgram_icon_aero_pink", "org.telegram.messenger.GlasgramAeroPinkAlias", 0xFFEC407A.toInt()),
        IconEntry("aero_purple", GlasgramStyle.FRUTIGER_AERO, "Фиолетовый", "glasgram_icon_aero_purple", "org.telegram.messenger.GlasgramAeroPurpleAlias", 0xFF7E57C2.toInt()),
        IconEntry("aero_orange", GlasgramStyle.FRUTIGER_AERO, "Оранжевый", "glasgram_icon_aero_orange", "org.telegram.messenger.GlasgramAeroOrangeAlias", 0xFFFB8C00.toInt()),
        IconEntry("aero_teal", GlasgramStyle.FRUTIGER_AERO, "Бирюзовый", "glasgram_icon_aero_teal", "org.telegram.messenger.GlasgramAeroTealAlias", 0xFF009688.toInt()),
        IconEntry("aero_cyan", GlasgramStyle.FRUTIGER_AERO, "Голубой", "glasgram_icon_aero_cyan", "org.telegram.messenger.GlasgramAeroCyanAlias", 0xFF00B8F0.toInt()),
        IconEntry("aero_lime", GlasgramStyle.FRUTIGER_AERO, "Лайм", "glasgram_icon_aero_lime", "org.telegram.messenger.GlasgramAeroLimeAlias", 0xFF76C900.toInt()),
        IconEntry("aero_indigo", GlasgramStyle.FRUTIGER_AERO, "Индиго", "glasgram_icon_aero_indigo", "org.telegram.messenger.GlasgramAeroIndigoAlias", 0xFF3F51B5.toInt()),
        IconEntry("aero_magenta", GlasgramStyle.FRUTIGER_AERO, "Фуксия", "glasgram_icon_aero_magenta", "org.telegram.messenger.GlasgramAeroMagentaAlias", 0xFFD81B9C.toInt()),
        IconEntry("aero_gold", GlasgramStyle.FRUTIGER_AERO, "Золото", "glasgram_icon_aero_gold", "org.telegram.messenger.GlasgramAeroGoldAlias", 0xFFE6A100.toInt()),
        IconEntry("aero_coral", GlasgramStyle.FRUTIGER_AERO, "Коралл", "glasgram_icon_aero_coral", "org.telegram.messenger.GlasgramAeroCoralAlias", 0xFFFF5F4A.toInt()),
        IconEntry("aero_mint", GlasgramStyle.FRUTIGER_AERO, "Мята", "glasgram_icon_aero_mint", "org.telegram.messenger.GlasgramAeroMintAlias", 0xFF00C07F.toInt()),
        IconEntry("aero_cobalt", GlasgramStyle.FRUTIGER_AERO, "Кобальт", "glasgram_icon_aero_cobalt", "org.telegram.messenger.GlasgramAeroCobaltAlias", 0xFF0057D9.toInt()),

        // Liquid Glass 3 (16 icons)
        IconEntry("lg3_ice", GlasgramStyle.LIQUID_GLASS_3, "Лёд", "glasgram_icon_lg3_ice", "org.telegram.messenger.GlasgramLg3IceAlias", 0xFF5CA8F8.toInt()),
        IconEntry("lg3_obsidian", GlasgramStyle.LIQUID_GLASS_3, "Обсидиан", "glasgram_icon_lg3_obsidian", "org.telegram.messenger.GlasgramLg3ObsidianAlias", 0xFF1E293B.toInt(), isDark = true),
        IconEntry("lg3_aurora", GlasgramStyle.LIQUID_GLASS_3, "Аврора", "glasgram_icon_lg3_aurora", "org.telegram.messenger.GlasgramLg3AuroraAlias", 0xFF7C60FC.toInt()),
        IconEntry("lg3_prism", GlasgramStyle.LIQUID_GLASS_3, "Призма", "glasgram_icon_lg3_prism", "org.telegram.messenger.GlasgramLg3PrismAlias", 0xFFEC4899.toInt()),
        IconEntry("lg3_sunset", GlasgramStyle.LIQUID_GLASS_3, "Закат", "glasgram_icon_lg3_sunset", "org.telegram.messenger.GlasgramLg3SunsetAlias", 0xFFEC4899.toInt()),
        IconEntry("lg3_mint", GlasgramStyle.LIQUID_GLASS_3, "Мята", "glasgram_icon_lg3_mint", "org.telegram.messenger.GlasgramLg3MintAlias", 0xFF10B994.toInt()),
        IconEntry("lg3_rose", GlasgramStyle.LIQUID_GLASS_3, "Роза", "glasgram_icon_lg3_rose", "org.telegram.messenger.GlasgramLg3RoseAlias", 0xFFE11D68.toInt()),
        IconEntry("lg3_cobalt", GlasgramStyle.LIQUID_GLASS_3, "Кобальт", "glasgram_icon_lg3_cobalt", "org.telegram.messenger.GlasgramLg3CobaltAlias", 0xFF1848D8.toInt()),
        IconEntry("lg3_emerald", GlasgramStyle.LIQUID_GLASS_3, "Изумруд", "glasgram_icon_lg3_emerald", "org.telegram.messenger.GlasgramLg3EmeraldAlias", 0xFF059669.toInt()),
        IconEntry("lg3_amber", GlasgramStyle.LIQUID_GLASS_3, "Янтарь", "glasgram_icon_lg3_amber", "org.telegram.messenger.GlasgramLg3AmberAlias", 0xFFF57C00.toInt()),
        IconEntry("lg3_violet", GlasgramStyle.LIQUID_GLASS_3, "Виолет", "glasgram_icon_lg3_violet", "org.telegram.messenger.GlasgramLg3VioletAlias", 0xFF6D28D9.toInt()),
        IconEntry("lg3_cyber", GlasgramStyle.LIQUID_GLASS_3, "Кибер", "glasgram_icon_lg3_cyber", "org.telegram.messenger.GlasgramLg3CyberAlias", 0xFFFF00B8.toInt()),
        IconEntry("lg3_pearl", GlasgramStyle.LIQUID_GLASS_3, "Жемчуг", "glasgram_icon_lg3_pearl", "org.telegram.messenger.GlasgramLg3PearlAlias", 0xFF93B7E8.toInt()),
        IconEntry("lg3_lagoon", GlasgramStyle.LIQUID_GLASS_3, "Лагуна", "glasgram_icon_lg3_lagoon", "org.telegram.messenger.GlasgramLg3LagoonAlias", 0xFF0284C7.toInt()),
        IconEntry("lg3_crimson", GlasgramStyle.LIQUID_GLASS_3, "Кармин", "glasgram_icon_lg3_crimson", "org.telegram.messenger.GlasgramLg3CrimsonAlias", 0xFFB91C30.toInt()),
        IconEntry("lg3_neon", GlasgramStyle.LIQUID_GLASS_3, "Неон", "glasgram_icon_lg3_neon", "org.telegram.messenger.GlasgramLg3NeonAlias", 0xFF00C6A8.toInt()),

        // Material Design 3 (16 icons)
        IconEntry("md3_lavender", GlasgramStyle.MATERIAL_3, "Лаванда", "glasgram_icon_md3_lavender", "org.telegram.messenger.GlasgramMd3LavenderAlias", 0xFF6750A4.toInt()),
        IconEntry("md3_ocean", GlasgramStyle.MATERIAL_3, "Океан", "glasgram_icon_md3_ocean", "org.telegram.messenger.GlasgramMd3OceanAlias", 0xFF0061A4.toInt()),
        IconEntry("md3_sage", GlasgramStyle.MATERIAL_3, "Шалфей", "glasgram_icon_md3_sage", "org.telegram.messenger.GlasgramMd3SageAlias", 0xFF1C6B3E.toInt()),
        IconEntry("md3_coral", GlasgramStyle.MATERIAL_3, "Коралл", "glasgram_icon_md3_coral", "org.telegram.messenger.GlasgramMd3CoralAlias", 0xFFBA2E38.toInt()),
        IconEntry("md3_amber", GlasgramStyle.MATERIAL_3, "Янтарь", "glasgram_icon_md3_amber", "org.telegram.messenger.GlasgramMd3AmberAlias", 0xFFA66200.toInt()),
        IconEntry("md3_sky", GlasgramStyle.MATERIAL_3, "Небо", "glasgram_icon_md3_sky", "org.telegram.messenger.GlasgramMd3SkyAlias", 0xFF0277BD.toInt()),
        IconEntry("md3_rose", GlasgramStyle.MATERIAL_3, "Роза", "glasgram_icon_md3_rose", "org.telegram.messenger.GlasgramMd3RoseAlias", 0xFFB02460.toInt()),
        IconEntry("md3_mint", GlasgramStyle.MATERIAL_3, "Мята", "glasgram_icon_md3_mint", "org.telegram.messenger.GlasgramMd3MintAlias", 0xFF00745C.toInt()),
        IconEntry("md3_indigo", GlasgramStyle.MATERIAL_3, "Индиго", "glasgram_icon_md3_indigo", "org.telegram.messenger.GlasgramMd3IndigoAlias", 0xFF3848A8.toInt()),
        IconEntry("md3_terracotta", GlasgramStyle.MATERIAL_3, "Терракота", "glasgram_icon_md3_terracotta", "org.telegram.messenger.GlasgramMd3TerracottaAlias", 0xFFA43E22.toInt()),
        IconEntry("md3_teal", GlasgramStyle.MATERIAL_3, "Тиал", "glasgram_icon_md3_teal", "org.telegram.messenger.GlasgramMd3TealAlias", 0xFF006C70.toInt()),
        IconEntry("md3_plum", GlasgramStyle.MATERIAL_3, "Слива", "glasgram_icon_md3_plum", "org.telegram.messenger.GlasgramMd3PlumAlias", 0xFF862A94.toInt()),
        IconEntry("md3_lime", GlasgramStyle.MATERIAL_3, "Лайм", "glasgram_icon_md3_lime", "org.telegram.messenger.GlasgramMd3LimeAlias", 0xFF527E0C.toInt()),
        IconEntry("md3_berry", GlasgramStyle.MATERIAL_3, "Ягода", "glasgram_icon_md3_berry", "org.telegram.messenger.GlasgramMd3BerryAlias", 0xFF941862.toInt()),
        IconEntry("md3_gold", GlasgramStyle.MATERIAL_3, "Золото", "glasgram_icon_md3_gold", "org.telegram.messenger.GlasgramMd3GoldAlias", 0xFF926A00.toInt()),
        IconEntry("md3_cobalt", GlasgramStyle.MATERIAL_3, "Кобальт", "glasgram_icon_md3_cobalt", "org.telegram.messenger.GlasgramMd3CobaltAlias", 0xFF104CB8.toInt()),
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
