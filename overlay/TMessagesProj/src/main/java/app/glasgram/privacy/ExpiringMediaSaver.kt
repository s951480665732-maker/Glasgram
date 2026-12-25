/*
 * Glasgram — Custom Telegram Client based on exteraGram (https://github.com/exteraSquad/exteraGram)
 * Licensed under GNU GPL v3.0 or later, with ADDITIONAL_TERMS.md.
 */

package app.glasgram.privacy

import app.glasgram.GlasgramConfig
import org.telegram.messenger.ApplicationLoader
import org.telegram.messenger.FileLog
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

/**
 * Copies view-once / TTL media files into a local Glasgram archive directory when enabled.
 */
object ExpiringMediaSaver {

    fun getArchiveDir(): File {
        val dir = File(ApplicationLoader.applicationContext.getExternalFilesDir(null)
            ?: ApplicationLoader.applicationContext.filesDir, "GlasgramSavedExpiring")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    @JvmStatic
    fun archiveIfEnabled(sourceFile: File?, messageId: Int): File? {
        if (!GlasgramConfig.saveExpiringMediaEnabled || sourceFile == null || !sourceFile.exists()) return null
        return try {
            val ext = sourceFile.extension.ifBlank { "bin" }
            val dest = File(getArchiveDir(), "ttl_${messageId}_${System.currentTimeMillis()}.$ext")
            FileInputStream(sourceFile).use { input ->
                FileOutputStream(dest).use { output -> input.copyTo(output) }
            }
            dest
        } catch (t: Throwable) {
            FileLog.e("Glasgram failed to archive expiring media", t)
            null
        }
    }
}
