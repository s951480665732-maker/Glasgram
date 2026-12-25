/*
 * Glasgram — Custom Telegram Client based on exteraGram (https://github.com/exteraSquad/exteraGram)
 * Licensed under GNU GPL v3.0 or later, with ADDITIONAL_TERMS.md.
 */

package app.glasgram.ui

import android.view.View
import app.glasgram.GlasgramConfig
import app.glasgram.camera.RoundVideoFilter
import app.glasgram.camera.RoundVideoShape
import com.exteragram.messenger.preferences.BasePreferencesActivity
import org.telegram.messenger.R
import org.telegram.ui.Components.BulletinFactory
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import java.util.ArrayList

/**
 * Interactive settings screen for video message (кружки) effects.
 */
class GlasgramRoundEffectsActivity : BasePreferencesActivity() {

    enum class Item {
        ENABLED,
        FILTER,
        SHAPE,
        GLOW_RING,
        RING_COLOR,
        MIRROR_FRONT,
        VIGNETTE,
        SPEED,
        BOOMERANG;

        val id: Int = ordinal + 1
    }

    private val ringColors = listOf(
        "Aero Cyan" to 0xFF38BDF8.toInt(),
        "Неон Фиолет" to 0xFFA855F7.toInt(),
        "Лайм" to 0xFF22C55E.toInt(),
        "Розовый" to 0xFFEC4899.toInt(),
        "Золото" to 0xFFFACC15.toInt(),
        "Белый глянец" to 0xFFFFFFFF.toInt(),
    )

    private val speeds = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f)

    override fun getTitle(): String = "Эффекты на кружки"

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        val currentRingLabel = ringColors.firstOrNull { it.second == GlasgramConfig.roundVideoRingColor }?.first ?: "Свой"

        items.add(UItem.asHeader("Видеосообщения (кружки)"))
        items.add(uCheck(Item.ENABLED, "Включить эффекты на кружки", GlasgramConfig.roundVideoEffectsEnabled))
        items.add(uButton(Item.FILTER, "Цветовой фильтр", R.drawable.msg_theme, value = GlasgramConfig.roundVideoFilter.title))
        items.add(uButton(Item.SHAPE, "Форма кружка", R.drawable.msg_photos, value = GlasgramConfig.roundVideoShape.title))
        items.add(UItem.asShadow("Нажмите на фильтр или форму, чтобы переключить следующий вариант."))

        items.add(UItem.asHeader("Рамка и камера"))
        items.add(uCheck(Item.GLOW_RING, "Неоновая / глянцевая обводка", GlasgramConfig.roundVideoGlowRing))
        items.add(uButton(Item.RING_COLOR, "Цвет обводки", R.drawable.msg_palette, value = currentRingLabel))
        items.add(uCheck(Item.MIRROR_FRONT, "Зеркалить фронтальную камеру", GlasgramConfig.roundVideoMirrorFront))
        items.add(uCheck(Item.VIGNETTE, "Мягкая виньетка по краям", GlasgramConfig.roundVideoVignette))
        items.add(UItem.asShadow())

        items.add(UItem.asHeader("Скорость и режимы"))
        items.add(uButton(Item.SPEED, "Скорость воспроизведения", R.drawable.msg_speed, value = "${GlasgramConfig.roundVideoSpeed}x"))
        items.add(uCheck(Item.BOOMERANG, "Режим бумеранга (пресет)", GlasgramConfig.roundVideoBoomerangHint, showDivider = false))
        items.add(UItem.asShadow())
    }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        if (item.id <= 0 || item.id > Item.entries.size) return
        when (Item.entries[item.id - 1]) {
            Item.ENABLED -> GlasgramConfig.roundVideoEffectsEnabled = !GlasgramConfig.roundVideoEffectsEnabled
            Item.FILTER -> {
                val all = RoundVideoFilter.entries
                val next = all[(all.indexOf(GlasgramConfig.roundVideoFilter) + 1) % all.size]
                GlasgramConfig.roundVideoFilter = next
                BulletinFactory.of(this).createSimpleBulletin(R.drawable.msg_theme, "Фильтр: ${next.title}").show()
            }
            Item.SHAPE -> {
                val all = RoundVideoShape.entries
                val next = all[(all.indexOf(GlasgramConfig.roundVideoShape) + 1) % all.size]
                GlasgramConfig.roundVideoShape = next
                BulletinFactory.of(this).createSimpleBulletin(R.drawable.msg_photos, "Форма: ${next.title}").show()
            }
            Item.GLOW_RING -> GlasgramConfig.roundVideoGlowRing = !GlasgramConfig.roundVideoGlowRing
            Item.RING_COLOR -> {
                val idx = ringColors.indexOfFirst { it.second == GlasgramConfig.roundVideoRingColor }
                val next = ringColors[(idx + 1) % ringColors.size]
                GlasgramConfig.roundVideoRingColor = next.second
                BulletinFactory.of(this).createSimpleBulletin(R.drawable.msg_palette, "Цвет рамки: ${next.first}").show()
            }
            Item.MIRROR_FRONT -> GlasgramConfig.roundVideoMirrorFront = !GlasgramConfig.roundVideoMirrorFront
            Item.VIGNETTE -> GlasgramConfig.roundVideoVignette = !GlasgramConfig.roundVideoVignette
            Item.SPEED -> {
                val idx = speeds.indexOfFirst { it == GlasgramConfig.roundVideoSpeed }
                val next = speeds[(idx + 1) % speeds.size]
                GlasgramConfig.roundVideoSpeed = next
            }
            Item.BOOMERANG -> GlasgramConfig.roundVideoBoomerangHint = !GlasgramConfig.roundVideoBoomerangHint
        }
        listView.adapter?.update(true)
    }
}
