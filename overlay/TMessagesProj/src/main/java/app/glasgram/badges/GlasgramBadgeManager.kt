/*
 * Glasgram — Custom Telegram Client based on exteraGram (https://github.com/exteraSquad/exteraGram)
 * Licensed under GNU GPL v3.0 or later, with ADDITIONAL_TERMS.md.
 */

package app.glasgram.badges

import app.glasgram.GlasgramConfig
import org.json.JSONObject
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.FileLog
import org.telegram.messenger.MessagesController
import org.telegram.messenger.NotificationCenter
import org.telegram.messenger.UserConfig
import org.telegram.messenger.Utilities
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.ConcurrentHashMap

/**
 * Fetches and caches the GitHub-hosted Glasgram user registry (`badges/users.json`)
 * so users who have Glasgram installed display the Glasgram icon badge next to their name.
 */
object GlasgramBadgeManager {

    private const val SYNC_INTERVAL_MS = 6L * 60L * 60L * 1000L // 6 hours

    data class BadgeInfo(
        val id: Long,
        val role: String,
        val roleLabel: String,
        val badgeIconId: String,
        val accentColor: Int,
        val glow: Boolean,
    )

    private val userBadges = ConcurrentHashMap<Long, BadgeInfo>()
    private val chatBadges = ConcurrentHashMap<Long, BadgeInfo>()
    private var defaultBadgeIcon = "aero_navy"

    @Volatile
    private var syncing = false

    fun loadFromCache() {
        val raw = GlasgramConfig.badgesCachedJson
        if (raw.isNotBlank()) {
            parseRegistry(raw)
        }
    }

    fun syncIfStale() {
        if (!GlasgramConfig.badgesEnabled) return
        val age = System.currentTimeMillis() - GlasgramConfig.badgesLastSyncMs
        if (age > SYNC_INTERVAL_MS || userBadges.isEmpty()) {
            syncNow(null)
        }
    }

    fun syncNow(onComplete: ((Boolean, Int) -> Unit)?) {
        if (syncing) return
        syncing = true
        Utilities.globalQueue.postRunnable {
            var ok = false
            var count = 0
            try {
                val url = URL(GlasgramConfig.badgesJsonUrl)
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    connectTimeout = 8000
                    readTimeout = 8000
                    requestMethod = "GET"
                    setRequestProperty("User-Agent", "Glasgram/${GlasgramConfig.VERSION_NAME}")
                }
                if (conn.responseCode in 200..299) {
                    val body = BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() }
                    count = parseRegistry(body)
                    GlasgramConfig.badgesCachedJson = body
                    GlasgramConfig.badgesLastSyncMs = System.currentTimeMillis()
                    ok = true
                }
                conn.disconnect()
            } catch (t: Throwable) {
                FileLog.e("Glasgram badge registry sync failed", t)
            } finally {
                syncing = false
                AndroidUtilities.runOnUIThread {
                    if (ok) notifyUiUpdated()
                    onComplete?.invoke(ok, count)
                }
            }
        }
    }

    private fun parseRegistry(raw: String): Int {
        val root = JSONObject(raw)
        defaultBadgeIcon = root.optString("default_badge_icon", "aero_navy")
        val rolesObj = root.optJSONObject("roles")

        userBadges.clear()
        val usersArr = root.optJSONArray("users")
        if (usersArr != null) {
            for (i in 0 until usersArr.length()) {
                val item = usersArr.optJSONObject(i) ?: continue
                val id = item.optLong("id", 0L)
                if (id <= 0L) continue
                userBadges[id] = buildInfo(id, item, rolesObj)
            }
        }

        chatBadges.clear()
        val chatsArr = root.optJSONArray("chats")
        if (chatsArr != null) {
            for (i in 0 until chatsArr.length()) {
                val item = chatsArr.optJSONObject(i) ?: continue
                val id = item.optLong("id", 0L)
                if (id <= 0L) continue
                chatBadges[id] = buildInfo(id, item, rolesObj)
            }
        }
        return userBadges.size + chatBadges.size
    }

    private fun buildInfo(id: Long, item: JSONObject, rolesObj: JSONObject?): BadgeInfo {
        val role = item.optString("role", "user")
        val roleMeta = rolesObj?.optJSONObject(role)
        val label = roleMeta?.optString("label", "Glasgram User") ?: "Glasgram User"
        val icon = item.optString("badge_icon", defaultBadgeIcon).ifBlank { defaultBadgeIcon }
        val accentHex = roleMeta?.optString("accent", "#38BDF8") ?: "#38BDF8"
        val accent = try {
            android.graphics.Color.parseColor(accentHex)
        } catch (_: Throwable) {
            0xFF38BDF8.toInt()
        }
        val glow = roleMeta?.optBoolean("glow", false) ?: false
        return BadgeInfo(id, role, label, icon, accent, glow)
    }

    @JvmStatic
    fun getBadgeForUser(userId: Long): BadgeInfo? {
        if (!GlasgramConfig.badgesEnabled || userId <= 0L) return null

        userBadges[userId]?.let { return it }

        if (isInLocalExtraList(userId)) {
            return BadgeInfo(userId, "user", "Glasgram (Local)", defaultBadgeIcon, 0xFF38BDF8.toInt(), false)
        }

        if (GlasgramConfig.showOwnBadgeLocally && isOwnAccount(userId)) {
            return BadgeInfo(
                id = userId,
                role = "self",
                roleLabel = "Glasgram User",
                badgeIconId = GlasgramConfig.getSelectedIconIdForCurrentStyle(),
                accentColor = GlasgramConfig.activeStyle.accentColor,
                glow = true,
            )
        }

        return null
    }

    @JvmStatic
    fun getBadgeForChat(chatId: Long): BadgeInfo? {
        if (!GlasgramConfig.badgesEnabled || chatId == 0L) return null
        val absId = kotlin.math.abs(chatId)
        return chatBadges[absId]
    }

    @JvmStatic
    fun hasBadgeForUser(userId: Long): Boolean = getBadgeForUser(userId) != null

    fun getRegisteredUserCount(): Int = userBadges.size

    fun getRegisteredChatCount(): Int = chatBadges.size

    private fun isOwnAccount(userId: Long): Boolean {
        for (a in 0 until UserConfig.MAX_ACCOUNT_COUNT) {
            val cfg = UserConfig.getInstance(a)
            if (cfg.isClientActivated && cfg.clientUserId == userId) return true
        }
        return false
    }

    private fun isInLocalExtraList(userId: Long): Boolean {
        val raw = GlasgramConfig.localExtraBadgeIds
        if (raw.isBlank()) return false
        val target = userId.toString()
        return raw.split(',', ';', ' ', '\n').any { it.trim() == target }
    }

    private fun notifyUiUpdated() {
        for (a in 0 until UserConfig.MAX_ACCOUNT_COUNT) {
            if (UserConfig.getInstance(a).isClientActivated) {
                NotificationCenter.getInstance(a).postNotificationName(
                    NotificationCenter.updateInterfaces,
                    MessagesController.UPDATE_MASK_EMOJI_STATUS or MessagesController.UPDATE_MASK_NAME,
                )
            }
        }
    }
}
