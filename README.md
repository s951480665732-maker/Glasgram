# Glasgram

**Glasgram** — кастомный Telegram-клиент для Android на базе открытого исходного кода [exteraGram](https://github.com/exteraSquad/exteraGram) (`13.2.2`), с полной поддержкой **Python-плагинов** (`plugins-pysdk`), тремя уникальными визуальными стилями (**Frutiger Aero**, **Жидкое стекло 3**, **Material Design 3**), выбором иконок/аватарок под каждый стиль, эффектами на кружки, встроенной офлайн-панелью звуков для ГС и бейджами пользователей через GitHub JSON.

<p align="center">
  <img src="assets/branding/icon_showcase.png" alt="Glasgram Icon Styles Showcase" width="840">
</p>

## ✨ Что внутри

### 1. Три стиля интерфейса и 48 иконок / аватарок
- **Frutiger Aero** — глянцевое стекло, градиенты aqua/mint, фон в горошек, стеклянные кнопки и **16 глянцевых иконок** (Red, Blue, Green, Yellow, Pink, Purple, Orange, Teal, Cyan, Lime, Indigo, Magenta, Gold, Coral, Mint, Cobalt), вдохновлённых экраном выбора значка Nintendo 3DS / Wii U (`assets/branding/glasgram_reference.png`).
- **Жидкое стекло 3 (Liquid Glass 3)** — полупрозрачные линзы, спекулярные границы и **16 frosted-иконок** (Ice, Obsidian, Aurora, Prism, Sunset, Mint, Rose, Cobalt, Emerald, Amber, Violet, Cyber, Pearl, Lagoon, Crimson, Neon).
- **Material Design 3 (MD3)** — чистые тональные поверхности и **16 выразительных иконок** (Lavender, Ocean, Sage, Coral, Amber, Sky, Rose, Mint, Indigo, Terracotta, Teal, Plum, Lime, Berry, Gold, Cobalt).
- Выбор стиля применяется к **иконке приложения** (48 `activity-alias`), к **аватарке профиля Telegram** (кнопка «Поставить на аву профиля» или автоприменение при нажатии OK), и к **рамкам/бликам аватарок внутри чата**.

### 2. Эффекты на кружки (видеосообщения)
- 8 цветовых фильтров: `Frutiger Aero`, `Неон / Кибер`, `Жидкое стекло`, `VHS Ретро`, `Ч/Б Нуар`, `Тёплый закат`, `Сепия`.
- 5 форм: круг, сквиркл (Aero), скруглённый квадрат, ромб, сердце.
- Неоновая/глянцевая обводка с выбором цвета, зеркалирование фронтальной камеры, виньетка, скорость `0.5x–2.0x`.

### 3. Панель звуков и эффектов для ГС
- **8 встроенных офлайн WAV-звуков**, синтезируемых прямо при первом запуске (без внешних бинарников и проблем с авторскими правами): `Бум!`, `Горн`, `Динь!`, `Брух`, `Свист`, `Апгрейд`, `Фейл`, `Aero Chime`.
- Импорт любых своих аудиофайлов (`MP3` / `OGG` / `WAV`).
- PCM-эффекты голоса: `Бурундук`, `Бас / Демон`, `Робот`, `Эхо / Зал`, `Рация`.

### 4. Приватность и дополнительные фишки
- **Ghost Mode (Режим призрака)**: скрытие прочтений, «печатает...», онлайн-статуса и просмотров историй.
- **Anti-Delete & Anti-Edit**: локальный архив удалённых и отредактированных сообщений.
- **Сохранение исчезающих / TTL медиа**.
- **Text Tools**: `.aero`, `.mock`, `.small`, `.vapor`, `.flip`.

### 5. Бейджи пользователей Glasgram (без своего сервера)
- Рядом с именем пользователей из [`badges/users.json`](./badges/users.json) отображается иконка **Glasgram**.
- Подробности, как добавить свой Telegram ID — в [`badges/README.md`](./badges/README.md).

### 6. Система плагинов (exteraGram Python SDK)
- Полная совместимость с `.plugin` и `.elyx` плагинами exteraGram!
- В папке [`plugins/`](./plugins) уже лежат 5 готовых плагинов Glasgram.

---

## 🛠️ Сборка APK через GitHub Actions

1. Получи **свои** `APP_ID` и `APP_HASH` на <https://core.telegram.org/api/obtaining_api_id>.
   *(Чужие ключи exteraGram не используются и не хранятся в репозитории.)*
2. Открой в этом репозитории **Settings → Secrets and variables → Actions** и добавь секреты:
   - `TELEGRAM_APP_ID` *(обязательно)*
   - `TELEGRAM_APP_HASH` *(обязательно)*
   - `MAPS_V2_API` *(опционально)*
   - `SIGNING_KEYSTORE_BASE64`, `SIGNING_KEY_ALIAS`, `SIGNING_KEY_PASSWORD`, `SIGNING_KEY_STORE_PASSWORD` *(опционально — если не указаны, для сборки создаётся временный debug keystore)*
3. Перейди во вкладку **Actions → Build Glasgram APK → Run workflow** и выбери вариант (`fullArm64Debug`, `fullAfatRelease`, или `liteArm64Release`).
4. Готовый APK появится в **Artifacts** (или в **Releases**, если пушнуть тег `v1.0.0`).

---

## 📂 Структура репозитория

- `overlay/` — Kotlin-код Glasgram (`app.glasgram.*`) и строковые ресурсы (`en`, `ru`, `uk`).
- `assets/` — 16 сгенерированных иконок (`512x512`), бейдж, витрина и референс.
- `badges/` — GitHub-реестр пользователей Glasgram (`users.json`).
- `plugins/` — 5 готовых Python-плагинов под `exteraGram` SDK.
- `scripts/` — генератор иконок, инъектор оверлея для `exteraGram 13.2.2`, валидатор CI.
- `.github/workflows/` — `validate.yml` (автопроверка на каждый push) и `build-glasgram.yml` (сборка APK).

---

## 📄 Лицензия и Attribution

**Glasgram is based on [exteraGram](https://github.com/exteraSquad/exteraGram) and [Telegram for Android](https://github.com/DrKLO/Telegram).**
Glasgram is an independent modified version and is not affiliated with or endorsed by exteraGram authors.

Распространяется под лицензией [GNU GPL v3.0 or later](./LICENSE) с соблюдением дополнительных условий [ADDITIONAL_TERMS.md](./ADDITIONAL_TERMS.md).