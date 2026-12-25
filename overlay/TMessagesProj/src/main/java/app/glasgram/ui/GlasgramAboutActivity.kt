/*
 * Glasgram — Custom Telegram Client based on exteraGram (https://github.com/exteraSquad/exteraGram)
 * Licensed under GNU GPL v3.0 or later, with ADDITIONAL_TERMS.md.
 */

package app.glasgram.ui

import android.view.View
import app.glasgram.GlasgramConfig
import com.exteragram.messenger.preferences.BasePreferencesActivity
import org.telegram.messenger.R
import org.telegram.messenger.browser.Browser
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import java.util.ArrayList

/**
 * About & license screen fulfilling exteraGram ADDITIONAL_TERMS.md section 1 (Attribution).
 */
class GlasgramAboutActivity : BasePreferencesActivity() {

    enum class Item {
        VERSION,
        GLASGRAM_REPO,
        EXTERA_CREDIT,
        LICENSE;

        val id: Int = ordinal + 1
    }

    override fun getTitle(): String = "О Glasgram"

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        items.add(UItem.asHeader("Glasgram"))
        items.add(uButton(Item.VERSION, "Версия мода", R.drawable.msg_info, value = GlasgramConfig.VERSION_NAME))
        items.add(uButton(Item.GLASGRAM_REPO, "Исходный код Glasgram", R.drawable.msg_link, value = "GitHub"))
        items.add(UItem.asShadow("Стили Frutiger Aero, Жидкое стекло 3 и Material Design 3, эффекты на кружки, панель звуков для ГС, бейджи пользователей и система Python-плагинов."))

        items.add(UItem.asHeader("Основа и лицензия"))
        items.add(uButton(Item.EXTERA_CREDIT, "Based on exteraGram", R.drawable.msg_fave, value = "exteraSquad/exteraGram"))
        items.add(uButton(Item.LICENSE, "Лицензия", R.drawable.msg_policy, value = "GNU GPL v3.0+", showDivider = false))
        items.add(
            UItem.asShadow(
                "Glasgram is based on exteraGram (https://github.com/exteraSquad/exteraGram) " +
                    "and Telegram for Android. Glasgram is an independent modified version and is not " +
                    "endorsed by exteraGram authors. Licensed under GPL v3.0+ with ADDITIONAL_TERMS.md.",
            ),
        )
    }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        if (item.id <= 0 || item.id > Item.entries.size) return
        when (Item.entries[item.id - 1]) {
            Item.VERSION -> return
            Item.GLASGRAM_REPO -> Browser.openUrl(parentActivity, GlasgramConfig.REPO_URL)
            Item.EXTERA_CREDIT -> Browser.openUrl(parentActivity, GlasgramConfig.EXTERAGRAM_REPO_URL)
            Item.LICENSE -> Browser.openUrl(parentActivity, "https://www.gnu.org/licenses/gpl-3.0.html")
        }
    }
}
