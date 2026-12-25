/*
 * Glasgram — Custom Telegram Client based on exteraGram (https://github.com/exteraSquad/exteraGram)
 * Licensed under GNU GPL v3.0 or later, with ADDITIONAL_TERMS.md.
 */

package app.glasgram

import android.content.Context
import android.content.SharedPreferences
import app.glasgram.camera.RoundVideoFilter
import app.glasgram.camera.RoundVideoShape
import app.glasgram.theme.GlasgramStyle
import app.glasgram.voice.VoiceFxPreset
import org.telegram.messenger.ApplicationLoader

/**
 * Central SharedPreferences-backed configuration for all Glasgram features.
 * Deliberately decoupled from exteraGram's ExteraConfig so upstream merges remain effortless.
 */
object GlasgramConfig {

    private const val PREFS_NAME = "glasgram_config"
    const val VERSION_NAME = "1.0.0"
    const val VERSION_CODE = 100
    const val REPO_URL = "https://github.com/s951480665732-maker/Glasgram"
    const val EXTERAGRAM_REPO_URL = "https://github.com/exteraSquad/exteraGram"
    const val BADGES_JSON_URL =
        "https://raw.githubusercontent.com/s951480665732-maker/Glasgram/main/badges/users.json"

    private val prefs: SharedPreferences by lazy {
        ApplicationLoader.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    private fun getBool(key: String, def: Boolean): Boolean = prefs.getBoolean(key, def)
    private fun putBool(key: String, value: Boolean) {
        prefs.edit().putBoolean(key, value).apply()
    }

    private fun getInt(key: String, def: Int): Int = prefs.getInt(key, def)
    private fun putInt(key: String, value: Int) {
        prefs.edit().putInt(key, value).apply()
    }

    private fun getLong(key: String, def: Long): Long = prefs.getLong(key, def)
    private fun putLong(key: String, value: Long) {
        prefs.edit().putLong(key, value).apply()
    }

    private fun getFloat(key: String, def: Float): Float = prefs.getFloat(key, def)
    private fun putFloat(key: String, value: Float) {
        prefs.edit().putFloat(key, value).apply()
    }

    private fun getString(key: String, def: String): String = prefs.getString(key, def) ?: def
    private fun putString(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    // -------------------------------------------------------------------------
    // Visual Style & Icons
    // -------------------------------------------------------------------------
    var activeStyle: GlasgramStyle
        get() = GlasgramStyle.fromId(getString("style", GlasgramStyle.FRUTIGER_AERO.id))
        set(value) = putString("style", value.id)

    var selectedAeroIconId: String
        get() = getString("icon_aero", "aero_navy")
        set(value) = putString("icon_aero", value)

    var selectedLiquidGlassIconId: String
        get() = getString("icon_lg3", "lg3_ice")
        set(value) = putString("icon_lg3", value)

    var selectedMaterial3IconId: String
        get() = getString("icon_md3", "md3_lavender")
        set(value) = putString("icon_md3", value)

    var applyStyleToAvatars: Boolean
        get() = getBool("apply_style_to_avatars", true)
        set(value) = putBool("apply_style_to_avatars", value)

    var applyStyleToLauncherIcon: Boolean
        get() = getBool("apply_style_to_launcher", true)
        set(value) = putBool("apply_style_to_launcher", value)

    var applyStyleToProfilePhoto: Boolean
        get() = getBool("apply_style_to_profile_photo", false)
        set(value) = putBool("apply_style_to_profile_photo", value)

    var styleIntensity: Float
        get() = getFloat("style_intensity", 1.0f).coerceIn(0.2f, 1.0f)
        set(value) = putFloat("style_intensity", value.coerceIn(0.2f, 1.0f))

    fun getSelectedIconIdForCurrentStyle(): String = when (activeStyle) {
        GlasgramStyle.FRUTIGER_AERO -> selectedAeroIconId
        GlasgramStyle.LIQUID_GLASS_3 -> selectedLiquidGlassIconId
        GlasgramStyle.MATERIAL_3 -> selectedMaterial3IconId
    }

    fun setSelectedIconIdForStyle(style: GlasgramStyle, iconId: String) {
        when (style) {
            GlasgramStyle.FRUTIGER_AERO -> selectedAeroIconId = iconId
            GlasgramStyle.LIQUID_GLASS_3 -> selectedLiquidGlassIconId = iconId
            GlasgramStyle.MATERIAL_3 -> selectedMaterial3IconId = iconId
        }
    }

    // -------------------------------------------------------------------------
    // Glasgram User Badges (GitHub JSON Registry)
    // -------------------------------------------------------------------------
    var badgesEnabled: Boolean
        get() = getBool("badges_enabled", true)
        set(value) = putBool("badges_enabled", value)

    var showOwnBadgeLocally: Boolean
        get() = getBool("badges_show_self", true)
        set(value) = putBool("badges_show_self", value)

    var badgesJsonUrl: String
        get() = getString("badges_json_url", BADGES_JSON_URL)
        set(value) = putString("badges_json_url", value.ifBlank { BADGES_JSON_URL })

    var badgesCachedJson: String
        get() = getString("badges_cached_json", "")
        set(value) = putString("badges_cached_json", value)

    var badgesLastSyncMs: Long
        get() = getLong("badges_last_sync_ms", 0L)
        set(value) = putLong("badges_last_sync_ms", value)

    var localExtraBadgeIds: String
        get() = getString("badges_local_ids", "")
        set(value) = putString("badges_local_ids", value)

    // -------------------------------------------------------------------------
    // Video Messages (Кружки) Effects
    // -------------------------------------------------------------------------
    var roundVideoEffectsEnabled: Boolean
        get() = getBool("round_fx_enabled", true)
        set(value) = putBool("round_fx_enabled", value)

    var roundVideoFilter: RoundVideoFilter
        get() = RoundVideoFilter.fromId(getString("round_fx_filter", RoundVideoFilter.NONE.id))
        set(value) = putString("round_fx_filter", value.id)

    var roundVideoShape: RoundVideoShape
        get() = RoundVideoShape.fromId(getString("round_fx_shape", RoundVideoShape.CIRCLE.id))
        set(value) = putString("round_fx_shape", value.id)

    var roundVideoMirrorFront: Boolean
        get() = getBool("round_fx_mirror", false)
        set(value) = putBool("round_fx_mirror", value)

    var roundVideoGlowRing: Boolean
        get() = getBool("round_fx_glow_ring", true)
        set(value) = putBool("round_fx_glow_ring", value)

    var roundVideoRingColor: Int
        get() = getInt("round_fx_ring_color", 0xFF38BDF8.toInt())
        set(value) = putInt("round_fx_ring_color", value)

    var roundVideoBorderWidthDp: Float
        get() = getFloat("round_fx_border_dp", 3.5f).coerceIn(0f, 10f)
        set(value) = putFloat("round_fx_border_dp", value.coerceIn(0f, 10f))

    var roundVideoSpeed: Float
        get() = getFloat("round_fx_speed", 1.0f).coerceIn(0.5f, 2.0f)
        set(value) = putFloat("round_fx_speed", value.coerceIn(0.5f, 2.0f))

    var roundVideoVignette: Boolean
        get() = getBool("round_fx_vignette", false)
        set(value) = putBool("round_fx_vignette", value)

    var roundVideoBoomerangHint: Boolean
        get() = getBool("round_fx_boomerang", false)
        set(value) = putBool("round_fx_boomerang", value)

    // -------------------------------------------------------------------------
    // Voice Messages (ГС) Soundboard & FX
    // -------------------------------------------------------------------------
    var soundboardEnabled: Boolean
        get() = getBool("voice_soundboard_enabled", true)
        set(value) = putBool("voice_soundboard_enabled", value)

    var soundboardVolume: Float
        get() = getFloat("voice_soundboard_volume", 0.85f).coerceIn(0.1f, 1.5f)
        set(value) = putFloat("voice_soundboard_volume", value.coerceIn(0.1f, 1.5f))

    var voiceFxPreset: VoiceFxPreset
        get() = VoiceFxPreset.fromId(getString("voice_fx_preset", VoiceFxPreset.NORMAL.id))
        set(value) = putString("voice_fx_preset", value.id)

    var showSoundboardButtonInChat: Boolean
        get() = getBool("voice_soundboard_chat_btn", true)
        set(value) = putBool("voice_soundboard_chat_btn", value)

    var customSoundsJson: String
        get() = getString("voice_custom_sounds_json", "[]")
        set(value) = putString("voice_custom_sounds_json", value)

    // -------------------------------------------------------------------------
    // Privacy, Ghost Mode, Anti-Delete & Power Tools
    // -------------------------------------------------------------------------
    var ghostModeEnabled: Boolean
        get() = getBool("ghost_mode", false)
        set(value) = putBool("ghost_mode", value)

    var ghostHideReadReceipts: Boolean
        get() = getBool("ghost_hide_read", true)
        set(value) = putBool("ghost_hide_read", value)

    var ghostHideTyping: Boolean
        get() = getBool("ghost_hide_typing", true)
        set(value) = putBool("ghost_hide_typing", value)

    var ghostHideOnline: Boolean
        get() = getBool("ghost_hide_online", true)
        set(value) = putBool("ghost_hide_online", value)

    var ghostHideStoryViews: Boolean
        get() = getBool("ghost_hide_stories", true)
        set(value) = putBool("ghost_hide_stories", value)

    var ghostAllowSendReadOnReply: Boolean
        get() = getBool("ghost_read_on_reply", false)
        set(value) = putBool("ghost_read_on_reply", value)

    var antiDeleteEnabled: Boolean
        get() = getBool("anti_delete_enabled", true)
        set(value) = putBool("anti_delete_enabled", value)

    var antiEditEnabled: Boolean
        get() = getBool("anti_edit_enabled", true)
        set(value) = putBool("anti_edit_enabled", value)

    var saveExpiringMediaEnabled: Boolean
        get() = getBool("save_expiring_media", true)
        set(value) = putBool("save_expiring_media", value)

    var quickTranslateOnTap: Boolean
        get() = getBool("quick_translate_tap", false)
        set(value) = putBool("quick_translate_tap", value)

    var autoDisableAdsAndSponsored: Boolean
        get() = getBool("hide_sponsored", true)
        set(value) = putBool("hide_sponsored", value)
}
