/*
 * Glasgram — Custom Telegram Client based on exteraGram (https://github.com/exteraSquad/exteraGram)
 * Licensed under GNU GPL v3.0 or later, with ADDITIONAL_TERMS.md.
 */

package app.glasgram.privacy

import app.glasgram.GlasgramConfig
import org.telegram.tgnet.TLObject
import org.telegram.tgnet.TLRPC
import org.telegram.tgnet.tl.TL_account

/**
 * Central Ghost Mode gatekeeper for outgoing Telegram TLRPC requests.
 */
object GhostModeManager {

    @JvmStatic
    fun shouldBlockRequest(request: TLObject?): Boolean {
        if (!GlasgramConfig.ghostModeEnabled || request == null) return false
        return when (request) {
            is TLRPC.TL_messages_readHistory,
            is TLRPC.TL_messages_readEncryptedHistory,
            is TLRPC.TL_messages_readMessageContents,
            is TLRPC.TL_channels_readHistory,
            is TLRPC.TL_channels_readMessageContents,
            -> GlasgramConfig.ghostHideReadReceipts

            is TLRPC.TL_messages_setTyping,
            is TLRPC.TL_messages_setEncryptedTyping,
            -> GlasgramConfig.ghostHideTyping

            is TL_account.updateStatus -> GlasgramConfig.ghostHideOnline

            else -> {
                val name = request.javaClass.simpleName
                if (name.contains("readStories", ignoreCase = true)) {
                    GlasgramConfig.ghostHideStoryViews
                } else {
                    false
                }
            }
        }
    }

    @JvmStatic
    fun toggle(): Boolean {
        val next = !GlasgramConfig.ghostModeEnabled
        GlasgramConfig.ghostModeEnabled = next
        return next
    }
}
