/*
 * Glasgram — Custom Telegram Client based on exteraGram (https://github.com/exteraSquad/exteraGram)
 * Licensed under GNU GPL v3.0 or later, with ADDITIONAL_TERMS.md.
 */

package app.glasgram

import app.glasgram.badges.GlasgramBadgeManager
import app.glasgram.privacy.AntiDeleteStore
import app.glasgram.voice.VoiceSoundboard
import org.telegram.messenger.FileLog
import org.telegram.messenger.Utilities

/**
 * Bootstrap entry point invoked from ApplicationLoader.postInitApplication().
 */
object GlasgramInit {

    @Volatile
    private var initialized = false

    @JvmStatic
    fun init() {
        if (initialized) return
        synchronized(this) {
            if (initialized) return
            initialized = true
        }
        try {
            GlasgramBadgeManager.loadFromCache()
            AntiDeleteStore.load()
            Utilities.globalQueue.postRunnable {
                try {
                    VoiceSoundboard.ensureBuiltInSounds()
                    GlasgramBadgeManager.syncIfStale()
                } catch (t: Throwable) {
                    FileLog.e("Glasgram background init failed", t)
                }
            }
        } catch (t: Throwable) {
            FileLog.e("Glasgram init failed", t)
        }
    }
}
