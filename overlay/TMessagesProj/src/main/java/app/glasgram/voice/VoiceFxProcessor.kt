/*
 * Glasgram — Custom Telegram Client based on exteraGram (https://github.com/exteraSquad/exteraGram)
 * Licensed under GNU GPL v3.0 or later, with ADDITIONAL_TERMS.md.
 */

package app.glasgram.voice

import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.tanh

/**
 * Voice FX presets applied to recorded PCM voice messages (ГС) before encoding to Opus.
 */
enum class VoiceFxPreset(
    val id: String,
    val title: String,
    val emoji: String,
    val pitchFactor: Float,
    val ringModHz: Float = 0f,
    val echoDelayMs: Int = 0,
    val drive: Float = 1.0f,
    val lowPassMix: Float = 0.0f,
) {
    NORMAL("normal", "Обычный", "🎤", 1.0f),
    CHIPMUNK("chipmunk", "Бурундук", "🐿️", 1.48f),
    DEEP_BASS("deep_bass", "Бас / Демон", "👹", 0.68f, drive = 1.8f),
    ROBOT("robot", "Робот", "🤖", 1.0f, ringModHz = 115f, drive = 1.3f),
    ECHO("echo", "Эхо / Зал", "🌌", 1.0f, echoDelayMs = 210),
    RADIO("radio", "Рация", "📻", 1.0f, drive = 2.4f, lowPassMix = 0.55f);

    companion object {
        @JvmStatic
        fun fromId(id: String?): VoiceFxPreset =
            entries.firstOrNull { it.id == id } ?: NORMAL
    }
}

/**
 * Lightweight real-time 16-bit mono PCM processor for voice FX and soundboard mixing.
 */
object VoiceFxProcessor {

    @JvmStatic
    fun processPcm16(input: ShortArray, sampleRate: Int, preset: VoiceFxPreset): ShortArray {
        if (preset == VoiceFxPreset.NORMAL || input.isEmpty()) return input

        // 1. Pitch shift via linear resampling (keeps buffer length compact)
        val resampled: ShortArray = if (preset.pitchFactor != 1.0f) {
            val outLen = (input.size / preset.pitchFactor).toInt().coerceAtLeast(1)
            ShortArray(outLen) { i ->
                val srcPos = i * preset.pitchFactor
                val idx = srcPos.toInt().coerceIn(0, input.lastIndex)
                val nextIdx = (idx + 1).coerceIn(0, input.lastIndex)
                val frac = srcPos - idx
                (input[idx] * (1f - frac) + input[nextIdx] * frac).toInt().toShort()
            }
        } else {
            input.copyOf()
        }

        // 2. Ring modulation, echo, drive, and radio coloration
        val echoSamples = if (preset.echoDelayMs > 0) (sampleRate * preset.echoDelayMs) / 1000 else 0
        val out = ShortArray(resampled.size)
        var prev = 0f

        for (i in resampled.indices) {
            var s = resampled[i] / 32768f

            if (preset.ringModHz > 0f) {
                val carrier = sin(2.0 * PI * preset.ringModHz * i / sampleRate).toFloat()
                s *= (0.45f + 0.55f * carrier)
            }

            if (echoSamples > 0 && i >= echoSamples) {
                s += (out[i - echoSamples] / 32768f) * 0.42f
            }

            if (preset.lowPassMix > 0f) {
                prev = prev * preset.lowPassMix + s * (1f - preset.lowPassMix)
                s = prev
            }

            if (preset.drive > 1.0f) {
                s = tanh((s * preset.drive).toDouble()).toFloat()
            }

            val clamped = (s * 32767f).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            out[i] = clamped.toShort()
        }
        return out
    }

    /**
     * Mixes a soundboard WAV clip into an active voice recording PCM buffer.
     */
    @JvmStatic
    fun mixInto(voicePcm: ShortArray, offsetSamples: Int, clipPcm: ShortArray, gain: Float) {
        val g = gain.coerceIn(0f, 1.5f)
        for (i in clipPcm.indices) {
            val targetIdx = offsetSamples + i
            if (targetIdx !in voicePcm.indices) break
            val mixed = voicePcm[targetIdx] + (clipPcm[i] * g).toInt()
            voicePcm[targetIdx] = mixed.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }
}
