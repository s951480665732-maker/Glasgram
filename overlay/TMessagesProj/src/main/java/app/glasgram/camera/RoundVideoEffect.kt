/*
 * Glasgram — Custom Telegram Client based on exteraGram (https://github.com/exteraSquad/exteraGram)
 * Licensed under GNU GPL v3.0 or later, with ADDITIONAL_TERMS.md.
 */

package app.glasgram.camera

import android.graphics.ColorMatrix

/**
 * Filter presets for Telegram video messages (кружки).
 */
enum class RoundVideoFilter(
    val id: String,
    val title: String,
    val colorMatrixValues: FloatArray?,
    val tintOverlayColor: Int = 0,
) {
    NONE("none", "Без фильтра", null),
    AERO_GLASS(
        "aero_glass",
        "Frutiger Aero",
        floatArrayOf(
            0.96f, 0f, 0.08f, 0f, 6f,
            0.04f, 1.08f, 0.08f, 0f, 12f,
            0.08f, 0.14f, 1.18f, 0f, 18f,
            0f, 0f, 0f, 1f, 0f,
        ),
        0x2238BDF8,
    ),
    NEON_CYBER(
        "neon_cyber",
        "Неон / Кибер",
        floatArrayOf(
            1.25f, 0f, 0.25f, 0f, 10f,
            0f, 0.92f, 0.18f, 0f, 0f,
            0.22f, 0.10f, 1.38f, 0f, 22f,
            0f, 0f, 0f, 1f, 0f,
        ),
        0x26A855F7,
    ),
    LIQUID_FROST(
        "liquid_frost",
        "Жидкое стекло",
        floatArrayOf(
            1.02f, 0.04f, 0.06f, 0f, 14f,
            0.04f, 1.05f, 0.08f, 0f, 16f,
            0.06f, 0.08f, 1.14f, 0f, 22f,
            0f, 0f, 0f, 1f, 0f,
        ),
        0x26FFFFFF,
    ),
    VHS_RETRO(
        "vhs_retro",
        "VHS Ретро",
        floatArrayOf(
            1.15f, 0.08f, 0f, 0f, 12f,
            0.06f, 0.98f, 0.04f, 0f, 4f,
            0f, 0.12f, 0.88f, 0f, 10f,
            0f, 0f, 0f, 1f, 0f,
        ),
        0x20FF6B9D,
    ),
    NOIR_BW(
        "noir_bw",
        "Ч/Б Нуар",
        floatArrayOf(
            0.34f, 0.56f, 0.10f, 0f, 0f,
            0.34f, 0.56f, 0.10f, 0f, 0f,
            0.34f, 0.56f, 0.10f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f,
        ),
    ),
    WARM_SUNSET(
        "warm_sunset",
        "Тёплый закат",
        floatArrayOf(
            1.18f, 0.06f, 0f, 0f, 14f,
            0.04f, 1.02f, 0f, 0f, 6f,
            0f, 0f, 0.82f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f,
        ),
    ),
    SEPIA(
        "sepia",
        "Сепия",
        floatArrayOf(
            0.393f, 0.769f, 0.189f, 0f, 0f,
            0.349f, 0.686f, 0.168f, 0f, 0f,
            0.272f, 0.534f, 0.131f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f,
        ),
    );

    fun toColorMatrix(): ColorMatrix? = colorMatrixValues?.let { ColorMatrix(it) }

    companion object {
        @JvmStatic
        fun fromId(id: String?): RoundVideoFilter =
            entries.firstOrNull { it.id == id } ?: NONE
    }
}

/**
 * Mask shapes for rendering video messages (кружки) inside chats & camera preview.
 */
enum class RoundVideoShape(
    val id: String,
    val title: String,
) {
    CIRCLE("circle", "Круг"),
    SQUIRCLE("squircle", "Сквиркл (Aero)"),
    ROUNDED_SQUARE("rounded_square", "Скруглённый квадрат"),
    DIAMOND("diamond", "Ромб"),
    HEART("heart", "Сердце");

    companion object {
        @JvmStatic
        fun fromId(id: String?): RoundVideoShape =
            entries.firstOrNull { it.id == id } ?: CIRCLE
    }
}
