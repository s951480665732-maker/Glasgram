/*
 * Glasgram — Custom Telegram Client based on exteraGram (https://github.com/exteraSquad/exteraGram)
 * Licensed under GNU GPL v3.0 or later, with ADDITIONAL_TERMS.md.
 */

package app.glasgram.tools

/**
 * Fun inline text transformers available inside Glasgram & mirrored by glasgram_text_tools.plugin.
 */
object GlasgramTextTools {

    private val SMALL_CAPS = mapOf(
        'a' to 'ᴀ', 'b' to 'ʙ', 'c' to 'ᴄ', 'd' to 'ᴅ', 'e' to 'ᴇ', 'f' to 'ꜰ', 'g' to 'ɢ',
        'h' to 'ʜ', 'i' to 'ɪ', 'j' to 'ᴊ', 'k' to 'ᴋ', 'l' to 'ʟ', 'm' to 'ᴍ', 'n' to 'ɴ',
        'o' to 'ᴏ', 'p' to 'ᴘ', 'q' to 'ǫ', 'r' to 'ʀ', 's' to 'ꜱ', 't' to 'ᴛ', 'u' to 'ᴜ',
        'v' to 'ᴠ', 'w' to 'ᴡ', 'x' to 'x', 'y' to 'ʏ', 'z' to 'ᴢ',
    )

    private val UPSIDE_DOWN = mapOf(
        'a' to 'ɐ', 'b' to 'q', 'c' to 'ɔ', 'd' to 'p', 'e' to 'ǝ', 'f' to 'ɟ', 'g' to 'ƃ',
        'h' to 'ɥ', 'i' to 'ᴉ', 'j' to 'ɾ', 'k' to 'ʞ', 'l' to 'l', 'm' to 'ɯ', 'n' to 'u',
        'o' to 'o', 'p' to 'd', 'q' to 'b', 'r' to 'ɹ', 's' to 's', 't' to 'ʇ', 'u' to 'n',
        'v' to 'ʌ', 'w' to 'ʍ', 'x' to 'x', 'y' to 'ʎ', 'z' to 'z',
    )

    fun toSmallCaps(input: String): String =
        input.map { SMALL_CAPS[it.lowercaseChar()] ?: it }.joinToString("")

    fun toMocking(input: String): String {
        var upper = false
        return buildString {
            for (ch in input) {
                if (ch.isLetter()) {
                    append(if (upper) ch.uppercaseChar() else ch.lowercaseChar())
                    upper = !upper
                } else {
                    append(ch)
                }
            }
        }
    }

    fun toVaporwave(input: String): String = buildString {
        for (ch in input) {
            when (ch) {
                ' ' -> append("  ")
                in '!'..'~' -> append((ch.code + 0xFEE0).toChar())
                else -> append(ch)
            }
        }
    }

    fun toUpsideDown(input: String): String =
        input.reversed().map { UPSIDE_DOWN[it.lowercaseChar()] ?: it }.joinToString("")

    fun toAeroDecor(input: String): String = "°•. 🫧 $input 🫧 .•°"
}
