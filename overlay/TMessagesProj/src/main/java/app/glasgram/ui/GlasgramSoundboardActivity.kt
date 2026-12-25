/*
 * Glasgram — Custom Telegram Client based on exteraGram (https://github.com/exteraSquad/exteraGram)
 * Licensed under GNU GPL v3.0 or later, with ADDITIONAL_TERMS.md.
 */

package app.glasgram.ui

import android.content.Intent
import android.view.View
import app.glasgram.GlasgramConfig
import app.glasgram.voice.VoiceFxPreset
import app.glasgram.voice.VoiceSoundboard
import app.glasgram.voice.VoiceSoundboardPanel
import com.exteragram.messenger.preferences.BasePreferencesActivity
import org.telegram.messenger.R
import org.telegram.ui.Components.BulletinFactory
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import java.util.ArrayList

/**
 * Soundboard & voice FX screen featuring an embedded live SoundboardPanel pad grid.
 */
class GlasgramSoundboardActivity : BasePreferencesActivity() {

    companion object {
        private const val REQUEST_PICK_AUDIO = 4209
    }

    enum class Item {
        PANEL_PREVIEW,
        ENABLED,
        CHAT_BUTTON,
        VOICE_FX,
        ADD_CUSTOM,
        STOP_PLAYBACK;

        val id: Int = ordinal + 1
    }

    override fun getTitle(): String = "Панель звуков для ГС"

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        val ctx = context ?: return
        items.add(UItem.asHeader("Живая панель (нажмите для теста)"))
        items.add(UItem.asCustom(Item.PANEL_PREVIEW.id, VoiceSoundboardPanel(ctx)))
        items.add(UItem.asShadow("Все 8 встроенных эффектов работают офлайн. Можно добавить свои MP3/OGG/WAV."))

        items.add(UItem.asHeader("Настройки голосовых сообщений"))
        items.add(uCheck(Item.ENABLED, "Включить панель звуков", GlasgramConfig.soundboardEnabled))
        items.add(uCheck(Item.CHAT_BUTTON, "Кнопка панели в поле ввода чата", GlasgramConfig.showSoundboardButtonInChat))
        items.add(uButton(Item.VOICE_FX, "Эффект голоса", R.drawable.msg_voice_muted, value = "${GlasgramConfig.voiceFxPreset.emoji} ${GlasgramConfig.voiceFxPreset.title}"))
        items.add(uButton(Item.ADD_CUSTOM, "Добавить свой звук (MP3 / OGG / WAV)", R.drawable.msg_add))
        items.add(uButton(Item.STOP_PLAYBACK, "Остановить воспроизведение", R.drawable.msg_clear, showDivider = false))
        items.add(UItem.asShadow())
    }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        if (item.id <= 0 || item.id > Item.entries.size) return
        when (Item.entries[item.id - 1]) {
            Item.PANEL_PREVIEW -> return
            Item.ENABLED -> GlasgramConfig.soundboardEnabled = !GlasgramConfig.soundboardEnabled
            Item.CHAT_BUTTON -> GlasgramConfig.showSoundboardButtonInChat = !GlasgramConfig.showSoundboardButtonInChat
            Item.VOICE_FX -> {
                val all = VoiceFxPreset.entries
                val next = all[(all.indexOf(GlasgramConfig.voiceFxPreset) + 1) % all.size]
                GlasgramConfig.voiceFxPreset = next
                BulletinFactory.of(this).createSimpleBulletin(R.drawable.msg_voice_muted, "Голос: ${next.emoji} ${next.title}").show()
            }
            Item.ADD_CUSTOM -> {
                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "audio/*"
                }
                startActivityForResult(intent, REQUEST_PICK_AUDIO)
            }
            Item.STOP_PLAYBACK -> VoiceSoundboard.stop()
        }
        listView.adapter?.update(true)
    }

    override fun onActivityResultFragment(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode == REQUEST_PICK_AUDIO && data?.data != null) {
            val uri = data.data ?: return
            val name = uri.lastPathSegment?.substringAfterLast('/') ?: "custom_sound"
            val added = VoiceSoundboard.addCustomSound(uri, name)
            if (added != null) {
                BulletinFactory.of(this).createSuccessBulletin("Звук «${added.title}» добавлен").show()
                listView.adapter?.update(true)
            } else {
                BulletinFactory.of(this).createErrorBulletin("Не удалось импортировать аудиофайл").show()
            }
        }
    }
}
