/*
 * Glasgram — Custom Telegram Client based on exteraGram (https://github.com/exteraSquad/exteraGram)
 * Licensed under GNU GPL v3.0 or later, with ADDITIONAL_TERMS.md.
 */

package app.glasgram.voice

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import app.glasgram.GlasgramConfig
import org.json.JSONArray
import org.json.JSONObject
import org.telegram.messenger.ApplicationLoader
import org.telegram.messenger.FileLog
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Offline-ready soundboard for Telegram voice messages (ГС).
 * Generates 8 crisp built-in WAV SFX clips procedurally (zero copyright bloat)
 * and lets users import custom MP3/OGG/WAV files from device storage.
 */
object VoiceSoundboard {

    private const val SAMPLE_RATE = 44100

    data class SoundItem(
        val id: String,
        val title: String,
        val emoji: String,
        val filePath: String,
        val isCustom: Boolean = false,
    )

    private var activePlayer: MediaPlayer? = null

    private fun getSoundsDir(): File {
        val dir = File(ApplicationLoader.applicationContext.filesDir, "glasgram_soundboard")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun getBuiltInDefs(): List<Triple<String, String, String>> = listOf(
        Triple("vine_boom", "Бум!", "💥"),
        Triple("airhorn", "Горн", "📣"),
        Triple("ding", "Динь!", "🔔"),
        Triple("bruh", "Брух", "🗿"),
        Triple("swoosh", "Свист", "💨"),
        Triple("level_up", "Апгрейд", "✨"),
        Triple("sad_trombone", "Фейл", "🎺"),
        Triple("aero_chime", "Aero Chime", "💧"),
    )

    fun ensureBuiltInSounds() {
        val dir = getSoundsDir()
        for ((id, _, _) in getBuiltInDefs()) {
            val out = File(dir, "$id.wav")
            if (!out.exists() || out.length() < 100L) {
                val pcm = synthesize(id)
                writeWav(out, pcm, SAMPLE_RATE)
            }
        }
    }

    fun getAllSounds(): List<SoundItem> {
        ensureBuiltInSounds()
        val dir = getSoundsDir()
        val list = mutableListOf<SoundItem>()
        for ((id, title, emoji) in getBuiltInDefs()) {
            list.add(SoundItem(id, title, emoji, File(dir, "$id.wav").absolutePath, isCustom = false))
        }
        try {
            val arr = JSONArray(GlasgramConfig.customSoundsJson)
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val path = obj.optString("path")
                if (path.isNotBlank() && File(path).exists()) {
                    list.add(
                        SoundItem(
                            id = obj.optString("id", "custom_$i"),
                            title = obj.optString("title", "Звук ${i + 1}"),
                            emoji = obj.optString("emoji", "🎵"),
                            filePath = path,
                            isCustom = true,
                        ),
                    )
                }
            }
        } catch (t: Throwable) {
            FileLog.e("Failed to parse custom soundboard entries", t)
        }
        return list
    }

    fun addCustomSound(uri: Uri, displayName: String): SoundItem? {
        return try {
            val ctx = ApplicationLoader.applicationContext
            val id = "custom_${System.currentTimeMillis()}"
            val dest = File(getSoundsDir(), "$id.audio")
            ctx.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(dest).use { output -> input.copyTo(output) }
            } ?: return null

            val cleanTitle = displayName.substringBeforeLast('.').take(24).ifBlank { "Мой звук" }
            val arr = try { JSONArray(GlasgramConfig.customSoundsJson) } catch (_: Throwable) { JSONArray() }
            arr.put(JSONObject().apply {
                put("id", id)
                put("title", cleanTitle)
                put("emoji", "🎵")
                put("path", dest.absolutePath)
            })
            GlasgramConfig.customSoundsJson = arr.toString()
            SoundItem(id, cleanTitle, "🎵", dest.absolutePath, isCustom = true)
        } catch (t: Throwable) {
            FileLog.e("Failed to import custom sound", t)
            null
        }
    }

    fun removeCustomSound(id: String) {
        val arr = try { JSONArray(GlasgramConfig.customSoundsJson) } catch (_: Throwable) { return }
        val next = JSONArray()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            if (obj.optString("id") == id) {
                File(obj.optString("path")).delete()
            } else {
                next.put(obj)
            }
        }
        GlasgramConfig.customSoundsJson = next.toString()
    }

    fun play(sound: SoundItem) {
        stop()
        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
                setDataSource(sound.filePath)
                val vol = GlasgramConfig.soundboardVolume.coerceIn(0.1f, 1.0f)
                setVolume(vol, vol)
                setOnCompletionListener { it.release(); if (activePlayer === it) activePlayer = null }
                prepare()
                start()
            }
            activePlayer = player
        } catch (t: Throwable) {
            FileLog.e("Failed to play soundboard clip ${sound.id}", t)
        }
    }

    fun stop() {
        try {
            activePlayer?.release()
        } catch (_: Throwable) {
        }
        activePlayer = null
    }

    private fun synthesize(id: String): ShortArray {
        return when (id) {
            "vine_boom" -> genTone(0.75f) { t ->
                val freq = 140.0 * exp(-t * 4.5) + 38.0
                sin(2.0 * PI * freq * t) * exp(-t * 3.8)
            }
            "airhorn" -> genTone(0.60f) { t ->
                val env = (1.0 - exp(-t * 40.0)) * exp(-t * 1.4)
                (sin(2 * PI * 440 * t) + 0.6 * sin(2 * PI * 554 * t) + 0.5 * sin(2 * PI * 659 * t)) * 0.45 * env
            }
            "ding" -> genTone(0.65f) { t ->
                (sin(2 * PI * 1318.5 * t) + 0.4 * sin(2 * PI * 2637.0 * t)) * 0.7 * exp(-t * 5.2)
            }
            "bruh" -> genTone(0.55f) { t ->
                val freq = 155.0 - 65.0 * (t / 0.55)
                sin(2 * PI * freq * t) * 0.9 * exp(-t * 3.2)
            }
            "swoosh" -> genTone(0.35f) { t ->
                val freq = 220.0 + 1800.0 * (t / 0.35)
                val env = sin(PI * (t / 0.35))
                sin(2 * PI * freq * t) * 0.6 * env
            }
            "level_up" -> genTone(0.55f) { t ->
                val freq = when {
                    t < 0.14 -> 523.25
                    t < 0.28 -> 659.25
                    else -> 783.99
                }
                sin(2 * PI * freq * t) * 0.75 * exp(-(t % 0.14) * 5.0)
            }
            "sad_trombone" -> genTone(1.1f) { t ->
                val freq = when {
                    t < 0.25 -> 293.66
                    t < 0.50 -> 277.18
                    t < 0.75 -> 261.63
                    else -> 246.94 - (t - 0.75) * 28.0
                }
                (sin(2 * PI * freq * t) + 0.35 * sin(4 * PI * freq * t)) * 0.65 * exp(-t * 1.1)
            }
            "aero_chime" -> genTone(0.95f) { t ->
                val n1 = sin(2 * PI * 587.33 * t) * exp(-t * 3.2) // D5
                val n2 = if (t > 0.12) sin(2 * PI * 880.0 * (t - 0.12)) * exp(-(t - 0.12) * 3.5) else 0.0 // A5
                val n3 = if (t > 0.24) sin(2 * PI * 1174.66 * (t - 0.24)) * exp(-(t - 0.24) * 3.8) else 0.0 // D6
                (n1 + n2 + n3) * 0.45
            }
            else -> genTone(0.3f) { t -> sin(2 * PI * 440 * t) * exp(-t * 6.0) }
        }
    }

    private fun genTone(durationSec: Float, fn: (Double) -> Double): ShortArray {
        val count = (SAMPLE_RATE * durationSec).toInt()
        return ShortArray(count) { i ->
            val v = fn(i.toDouble() / SAMPLE_RATE).coerceIn(-1.0, 1.0)
            (v * 32000.0).toInt().toShort()
        }
    }

    private fun writeWav(file: File, pcm: ShortArray, sampleRate: Int) {
        val dataSize = pcm.size * 2
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray())
            putInt(36 + dataSize)
            put("WAVE".toByteArray())
            put("fmt ".toByteArray())
            putInt(16)
            putShort(1) // PCM
            putShort(1) // Mono
            putInt(sampleRate)
            putInt(sampleRate * 2)
            putShort(2)
            putShort(16)
            put("data".toByteArray())
            putInt(dataSize)
        }
        FileOutputStream(file).use { out ->
            out.write(header.array())
            val buf = ByteBuffer.allocate(dataSize).order(ByteOrder.LITTLE_ENDIAN)
            for (sample in pcm) buf.putShort(sample)
            out.write(buf.array())
        }
    }
}
