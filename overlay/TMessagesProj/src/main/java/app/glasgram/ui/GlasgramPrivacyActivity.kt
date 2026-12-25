/*
 * Glasgram — Custom Telegram Client based on exteraGram (https://github.com/exteraSquad/exteraGram)
 * Licensed under GNU GPL v3.0 or later, with ADDITIONAL_TERMS.md.
 */

package app.glasgram.ui

import android.view.View
import app.glasgram.GlasgramConfig
import app.glasgram.privacy.AntiDeleteStore
import com.exteragram.messenger.preferences.BasePreferencesActivity
import org.telegram.messenger.R
import org.telegram.ui.Components.BulletinFactory
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import java.util.ArrayList

/**
 * Privacy hub: Ghost Mode, Anti-Delete, Anti-Edit, expiring media saver, and local history log.
 */
class GlasgramPrivacyActivity : BasePreferencesActivity() {

    enum class Item {
        GHOST_MASTER,
        GHOST_READ,
        GHOST_TYPING,
        GHOST_ONLINE,
        GHOST_STORIES,
        GHOST_REPLY_READ,
        ANTI_DELETE,
        ANTI_EDIT,
        SAVE_EXPIRING,
        CLEAR_HISTORY;

        val id: Int = ordinal + 1
    }

    override fun getTitle(): String = "Приватность и Анти-удаление"

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        val records = AntiDeleteStore.getRecords()

        items.add(UItem.asHeader("Режим призрака (Ghost Mode)"))
        items.add(uCheck(Item.GHOST_MASTER, "Включить режим призрака", GlasgramConfig.ghostModeEnabled, subtext = "Скрывает активность в чатах и историях"))
        items.add(uCheck(Item.GHOST_READ, "Не отправлять отметки о прочтении", GlasgramConfig.ghostHideReadReceipts))
        items.add(uCheck(Item.GHOST_TYPING, "Не отправлять «печатает...»", GlasgramConfig.ghostHideTyping))
        items.add(uCheck(Item.GHOST_ONLINE, "Не обновлять статус «в сети»", GlasgramConfig.ghostHideOnline))
        items.add(uCheck(Item.GHOST_STORIES, "Скрывать просмотры историй", GlasgramConfig.ghostHideStoryViews))
        items.add(uCheck(Item.GHOST_REPLY_READ, "Отмечать прочитанным при ответе", GlasgramConfig.ghostAllowSendReadOnReply))
        items.add(UItem.asShadow())

        items.add(UItem.asHeader("Архив удалений и правок (${records.size})"))
        items.add(uCheck(Item.ANTI_DELETE, "Анти-удаление сообщений", GlasgramConfig.antiDeleteEnabled))
        items.add(uCheck(Item.ANTI_EDIT, "История редактирований (Анти-эдит)", GlasgramConfig.antiEditEnabled))
        items.add(uCheck(Item.SAVE_EXPIRING, "Сохранять исчезающие / TTL медиа", GlasgramConfig.saveExpiringMediaEnabled))
        items.add(uButton(Item.CLEAR_HISTORY, "Очистить локальный архив (${records.size})", R.drawable.msg_delete, red = true, showDivider = false))
        items.add(UItem.asShadow("Последние записи:\n" + if (records.isEmpty()) "Пока пусто." else records.take(6).joinToString("\n") {
            val tag = if (it.type == "deleted") "🗑" else "✏️"
            "$tag [${it.formattedTime()}] ${it.senderName}: ${it.oldText.take(60)}"
        }))
    }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        if (item.id <= 0 || item.id > Item.entries.size) return
        when (Item.entries[item.id - 1]) {
            Item.GHOST_MASTER -> GlasgramConfig.ghostModeEnabled = !GlasgramConfig.ghostModeEnabled
            Item.GHOST_READ -> GlasgramConfig.ghostHideReadReceipts = !GlasgramConfig.ghostHideReadReceipts
            Item.GHOST_TYPING -> GlasgramConfig.ghostHideTyping = !GlasgramConfig.ghostHideTyping
            Item.GHOST_ONLINE -> GlasgramConfig.ghostHideOnline = !GlasgramConfig.ghostHideOnline
            Item.GHOST_STORIES -> GlasgramConfig.ghostHideStoryViews = !GlasgramConfig.ghostHideStoryViews
            Item.GHOST_REPLY_READ -> GlasgramConfig.ghostAllowSendReadOnReply = !GlasgramConfig.ghostAllowSendReadOnReply
            Item.ANTI_DELETE -> GlasgramConfig.antiDeleteEnabled = !GlasgramConfig.antiDeleteEnabled
            Item.ANTI_EDIT -> GlasgramConfig.antiEditEnabled = !GlasgramConfig.antiEditEnabled
            Item.SAVE_EXPIRING -> GlasgramConfig.saveExpiringMediaEnabled = !GlasgramConfig.saveExpiringMediaEnabled
            Item.CLEAR_HISTORY -> {
                AntiDeleteStore.clear()
                BulletinFactory.of(this).createSuccessBulletin("Локальный архив очищен").show()
            }
        }
        listView.adapter?.update(true)
    }
}
