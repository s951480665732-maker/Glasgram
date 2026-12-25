/*
 * Glasgram — Custom Telegram Client based on exteraGram (https://github.com/exteraSquad/exteraGram)
 * Licensed under GNU GPL v3.0 or later, with ADDITIONAL_TERMS.md.
 */

package app.glasgram.theme

/**
 * Visual design systems supported across Glasgram UI, avatar frames, and icon packs.
 */
enum class GlasgramStyle(
    val id: String,
    val displayName: String,
    val shortName: String,
    val description: String,
    val surfaceTopColor: Int,
    val surfaceBottomColor: Int,
    val cardFillColor: Int,
    val cardStrokeColor: Int,
    val accentColor: Int,
    val accentSecondaryColor: Int,
    val textPrimaryColor: Int,
    val textSecondaryColor: Int,
    val cornerRadiusDp: Float,
    val avatarRadiusFraction: Float, // 0.5 = full circle, 0.24 = glossy Aero rounded square
    val glossyHighlight: Boolean,
    val frostedBlur: Boolean,
    val polkaDotBackdrop: Boolean,
) {
    FRUTIGER_AERO(
        id = "frutiger_aero",
        displayName = "Frutiger Aero",
        shortName = "Aero",
        description = "Глянцевое стекло, мягкие градиенты aqua/mint, блики и ретро-иконки 2000-х",
        surfaceTopColor = 0xFFD9FFEE.toInt(),
        surfaceBottomColor = 0xFF5AD7F7.toInt(),
        cardFillColor = 0xCCFFFFFF.toInt(),
        cardStrokeColor = 0xFFFFFFFF.toInt(),
        accentColor = 0xFF0EA5E9.toInt(),
        accentSecondaryColor = 0xFF22C55E.toInt(),
        textPrimaryColor = 0xFF0E2A3F.toInt(),
        textSecondaryColor = 0xFF2C5B7A.toInt(),
        cornerRadiusDp = 18f,
        avatarRadiusFraction = 0.24f,
        glossyHighlight = true,
        frostedBlur = false,
        polkaDotBackdrop = true,
    ),
    LIQUID_GLASS_3(
        id = "liquid_glass_3",
        displayName = "Жидкое стекло 3",
        shortName = "Glass 3",
        description = "Полупрозрачные линзы, спекулярные грани, мягкое размытие и неоновое свечение",
        surfaceTopColor = 0xFF0F172A.toInt(),
        surfaceBottomColor = 0xFF1E3A5F.toInt(),
        cardFillColor = 0x44FFFFFF.toInt(),
        cardStrokeColor = 0x99FFFFFF.toInt(),
        accentColor = 0xFF7DD3FC.toInt(),
        accentSecondaryColor = 0xFFA78BFA.toInt(),
        textPrimaryColor = 0xFFF8FAFC.toInt(),
        textSecondaryColor = 0xFFCBD5E1.toInt(),
        cornerRadiusDp = 26f,
        avatarRadiusFraction = 0.34f,
        glossyHighlight = true,
        frostedBlur = true,
        polkaDotBackdrop = false,
    ),
    MATERIAL_3(
        id = "material_3",
        displayName = "Material Design 3",
        shortName = "MD3",
        description = "Выразительные тональные поверхности, чистые формы и динамический акцент",
        surfaceTopColor = 0xFFF3EDFF.toInt(),
        surfaceBottomColor = 0xFFE8DEF8.toInt(),
        cardFillColor = 0xFFFFFFFF.toInt(),
        cardStrokeColor = 0xFFCAC4D0.toInt(),
        accentColor = 0xFF6750A4.toInt(),
        accentSecondaryColor = 0xFF0061A4.toInt(),
        textPrimaryColor = 0xFF1D1B20.toInt(),
        textSecondaryColor = 0xFF49454F.toInt(),
        cornerRadiusDp = 24f,
        avatarRadiusFraction = 0.50f,
        glossyHighlight = false,
        frostedBlur = false,
        polkaDotBackdrop = false,
    );

    companion object {
        @JvmStatic
        fun fromId(id: String?): GlasgramStyle =
            entries.firstOrNull { it.id == id } ?: FRUTIGER_AERO
    }
}
