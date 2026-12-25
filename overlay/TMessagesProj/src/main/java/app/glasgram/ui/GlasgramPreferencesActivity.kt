/*
 * Glasgram — Custom Telegram Client based on exteraGram (https://github.com/exteraSquad/exteraGram)
 * Licensed under GNU GPL v3.0 or later, with ADDITIONAL_TERMS.md.
 */

package app.glasgram.ui

import android.view.View
import app.glasgram.GlasgramConfig
import app.glasgram.badges.GlasgramBadgeManager
import app.glasgram.icons.GlasgramIconCatalog
import app.glasgram.icons.GlasgramIconPickerActivity
import app.glasgram.theme.GlasgramStyle
import com.exteragram.messenger.plugins.PluginsController
import com.exteragram.messenger.plugins.ui.PluginsActivity
import com.exteragram.messenger.preferences.BasePreferencesActivity
import com.exteragram.messenger.utils.addIf
import org.telegram.messenger.NotificationCenter
import org.telegram.messenger.R
import org.telegram.ui.Components.BulletinFactory
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import java.util.ArrayList

/**
 * Main Glasgram hub accessible right from exteraGram's MainPreferencesActivity.
 */
class GlasgramPreferencesActivity : BasePreferencesActivity() {

    enum class Item {
        STYLE_SELECTOR,
        ICON_PICKER,
        APPLY_AVATAR_STYLE,
        APPLY_LAUNCHER_ICON,
        APPLY_PROFILE_AVATAR,
        ROUND_EFFECTS,
        VOICE_SOUNDBOARD,
        PRIVACY_GHOST,
        BADGES_ENABLED,
        BADGES_SELF,
        BADGES_SYNC,
        PLUGINS_HUB,
        HIDE_SPONSORED,
        ABOUT;

        val id: Int = ordinal + 1
    }

    override fun getTitle(): String = "Glasgram"

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        val currentStyle = GlasgramConfig.activeStyle
        val currentIcon = GlasgramIconCatalog.findById(GlasgramConfig.getSelectedIconIdForCurrentStyle())

        items.add(UItem.asHeader("Стиль и иконки"))
        items.add(uButton(Item.STYLE_SELECTOR, "Тема интерфейса", R.drawable.msg_theme, value = currentStyle.displayName))
        items.add(uButton(Item.ICON_PICKER, "Выберите значок / аватар", R.drawable.msg_photos, value = currentIcon.title))
        items.add(uCheck(Item.APPLY_AVATAR_STYLE, "Стиль рамок на аватарках", GlasgramConfig.applyStyleToAvatars, subtext = "Frutiger Aero, Жидкое стекло 3 или MD3"))
        items.add(uCheck(Item.APPLY_LAUNCHER_ICON, "Менять иконку приложения", GlasgramConfig.applyStyleToLauncherIcon))
        items.add(uCheck(Item.APPLY_PROFILE_AVATAR, "Ставить значок на аву профиля", GlasgramConfig.applyStyleToProfilePhoto, subtext = "При нажатии OK в выборе значка обновлять фото профиля"))
        items.add(UItem.asShadow("В стиле Frutiger Aero доступны 8 глянцевых иконок, а в других стилях — свои наборы."))

        items.add(UItem.asHeader("Кружки и голосовые (ГС)"))
        items.add(uButton(Item.ROUND_EFFECTS, "Эффекты на кружки", R.drawable.msg_video, value = GlasgramConfig.roundVideoFilter.title))
        items.add(uButton(Item.VOICE_SOUNDBOARD, "Панель звуков и эффектов ГС", R.drawable.msg_voice_muted, value = GlasgramConfig.voiceFxPreset.title))
        items.add(UItem.asShadow("Фильтры, неоновые рамки, формы кружков, встроенная панель звуков и изменение голоса."))

        items.add(UItem.asHeader("Приватность и функции"))
        items.add(uButton(Item.PRIVACY_GHOST, "Приватность / Призрак / Анти-удаление", R.drawable.msg_secret, value = if (GlasgramConfig.ghostModeEnabled) "Призрак ВКЛ" else "Обычный"))
        items.add(uCheck(Item.HIDE_SPONSORED, "Скрывать спонсорские посты", GlasgramConfig.autoDisableAdsAndSponsored))
        items.addIf(PluginsController.isPluginEngineSupported(), uButton(Item.PLUGINS_HUB, "Плагины (Python / exteraGram)", R.drawable.msg_plugins))
        items.add(UItem.asShadow())

        items.add(UItem.asHeader("Бейджи пользователей Glasgram"))
        items.add(uCheck(Item.BADGES_ENABLED, "Показывать значок Glasgram рядом с именем", GlasgramConfig.badgesEnabled))
        items.add(uCheck(Item.BADGES_SELF, "Показывать значок на моём аккаунте", GlasgramConfig.showOwnBadgeLocally))
        items.add(uButton(Item.BADGES_SYNC, "Обновить список пользователей (GitHub)", R.drawable.msg_retry, value = "${GlasgramBadgeManager.getRegisteredUserCount()} чел."))
        items.add(UItem.asShadow("Список загружается из badges/users.json на GitHub без отдельного сервера."))

        items.add(UItem.asHeader("О моде"))
        items.add(uButton(Item.ABOUT, "О Glasgram и лицензия", R.drawable.msg_info, value = "v${GlasgramConfig.VERSION_NAME}", showDivider = false))
        items.add(UItem.asShadow())
    }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        if (item.id <= 0 || item.id > Item.entries.size) return
        when (Item.entries[item.id - 1]) {
            Item.STYLE_SELECTOR -> {
                val styles = GlasgramStyle.entries
                val nextIndex = (styles.indexOf(GlasgramConfig.activeStyle) + 1) % styles.size
                val next = styles[nextIndex]
                GlasgramConfig.activeStyle = next
                NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.needSetDayNightTheme)
                BulletinFactory.of(this).createSimpleBulletin(R.drawable.msg_theme, "Стиль: ${next.displayName}").show()
                listView.adapter?.update(true)
            }
            Item.ICON_PICKER -> presentFragment(GlasgramIconPickerActivity())
            Item.APPLY_AVATAR_STYLE -> {
                GlasgramConfig.applyStyleToAvatars = !GlasgramConfig.applyStyleToAvatars
                listView.adapter?.update(true)
            }
            Item.APPLY_LAUNCHER_ICON -> {
                GlasgramConfig.applyStyleToLauncherIcon = !GlasgramConfig.applyStyleToLauncherIcon
                listView.adapter?.update(true)
            }
            Item.APPLY_PROFILE_AVATAR -> {
                GlasgramConfig.applyStyleToProfilePhoto = !GlasgramConfig.applyStyleToProfilePhoto
                listView.adapter?.update(true)
            }
            Item.ROUND_EFFECTS -> presentFragment(GlasgramRoundEffectsActivity())
            Item.VOICE_SOUNDBOARD -> presentFragment(GlasgramSoundboardActivity())
            Item.PRIVACY_GHOST -> presentFragment(GlasgramPrivacyActivity())
            Item.BADGES_ENABLED -> {
                GlasgramConfig.badgesEnabled = !GlasgramConfig.badgesEnabled
                listView.adapter?.update(true)
            }
            Item.BADGES_SELF -> {
                GlasgramConfig.showOwnBadgeLocally = !GlasgramConfig.showOwnBadgeLocally
                listView.adapter?.update(true)
            }
            Item.BADGES_SYNC -> {
                GlasgramBadgeManager.syncNow { ok, count ->
                    if (ok) {
                        BulletinFactory.of(this).createSuccessBulletin("Бейджи обновлены: $count записей").show()
                    } else {
                        BulletinFactory.of(this).createErrorBulletin("Не удалось обновить badges/users.json").show()
                    }
                    listView.adapter?.update(true)
                }
            }
            Item.PLUGINS_HUB -> presentFragment(PluginsActivity())
            Item.HIDE_SPONSORED -> {
                GlasgramConfig.autoDisableAdsAndSponsored = !GlasgramConfig.autoDisableAdsAndSponsored
                listView.adapter?.update(true)
            }
            Item.ABOUT -> presentFragment(GlasgramAboutActivity())
        }
    }
}
