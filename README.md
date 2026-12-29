# Glasgram

**Glasgram** — собственный кроссплатформенный Telegram-клиент, написанный с нуля на **чистом Rust** (ноль сторонних зависимостей, только `std`), с интерфейсами для **Linux**, **ChromeOS (PWA + Crostini)**, **ПК (Windows / macOS)** и **iPhone (iOS / SwiftUI)**, а также C ABI (`staticlib` / `cdylib`) для нативной интеграции.

<p align="center">
  <img src="assets/branding/icon_showcase.png" alt="Glasgram Icons — Telegram Classic & Custom Styles" width="840">
</p>

## ✨ Что есть в Glasgram v2.0

- **Только Telegram Classic + наши иконки Glasgram (17 шт., 512×512)**
  - **Telegram Classic** — классический синий самолётик.
  - **Frutiger Aero (8)** — `Red`, **яркий глянцевый `Blue`** (не серый!), `Green`, `Yellow`, `Pink`, `Purple`, `Orange`, `Teal`.
  - **Liquid Glass 3 (4)** — `Ice`, `Obsidian`, `Aurora`, `Prism`.
  - **Material Design 3 (4)** — `Lavender`, `Ocean`, `Sage`, `Coral`.
- **Три стиля интерфейса:** **Frutiger Aero**, **Жидкое стекло 3**, **Material Design 3**.
- **ПК (Linux / Windows / macOS) + ChromeOS + iPhone (iOS):**
  - `ui/index.html` — адаптивный стеклянный интерфейс с переключателем **🖥️ ПК / 📱 iPhone**, плюс `ui/manifest.webmanifest` и `ui/sw.js` для установки **PWA на ChromeOS и iPhone**.
  - `platforms/chromeos/` — инструкция для **ChromeOS** (PWA в один клик + Crostini Linux).
  - `platforms/ios/` — нативный каркас **SwiftUI** (`Package.swift`, `GlasgramApp.swift`, `GlasgramBridge.h` под `libglasgram_core.a`).
  - `platforms/linux/` — `.desktop`-ярлык и `install.sh` для установки на Linux в `~/.local`.
- **Эффекты на кружки (видеосообщения):** 8 фильтров, 5 форм (круг, сквиркл, квадрат, ромб, сердце), цветная неоновая/глянцевая обводка, зеркало, виньетка.
- **Панель звуков для ГС (офлайн):** процедурный Rust WAV-синтезатор на 8 звуков (`Бум!`, `Горн`, `Динь!`, `Брух`, `Свист`, `Апгрейд`, `Фейл`, `Aero Chime`) + PCM DSP эффекты голоса (`Бурундук`, `Бас`, `Робот`, `Эхо`, `Рация`).
- **Приватность:** Ghost Mode (скрытие прочтения, «печатает...», онлайна, историй) + Anti-Delete / Anti-Edit архив.
- **Бейджи пользователей Glasgram:** GitHub-реестр [`badges/users.json`](./badges/users.json) (без своего сервера).
- **Собственная система плагинов Glasgram:** нативный менеджер в Rust (`crates/glasgram-core/src/plugins.rs`) + манифесты [`plugins/*.toml`](./plugins).

---

## 🚀 Быстрый запуск на Linux / Windows / macOS

```bash
# 1. Тесты Rust-ядра
cargo test --workspace

# 2. Сборка release-версии (glasgram-core + glasgram-server + glasgram-cli)
cargo build --workspace --release

# 3. Запуск сервера с интерфейсом ПК и iPhone
./target/release/glasgram-server
# Открой http://127.0.0.1:8787
```

### Установка на Linux

```bash
bash platforms/linux/install.sh
```

### Генерация WAV-звуков саундборда через CLI

```bash
./target/release/glasgram-cli info
./target/release/glasgram-cli sfx ./sfx_out
./target/release/glasgram-cli transform aero "Привет Glasgram"
```

---

## 📂 Структура проекта

- `crates/glasgram-core/` — ядро на чистом Rust (`rlib`, `staticlib` для iOS, `cdylib` для Android/PC) + C FFI.
- `crates/glasgram-server/` — встроенный HTTP-сервер на чистом `std::net` для интерфейса ПК и iPhone.
- `crates/glasgram-cli/` — консольная утилита для иконок, WAV-звуков, плагинов и текстовых эффектов.
- `ui/index.html` — стеклянный адаптивный интерфейс (ПК 3-колонки + iPhone с Dynamic Island и нижним таб-баром).
- `platforms/linux/` — `.desktop` и `install.sh` для Linux.
- `platforms/ios/` — SwiftUI-интерфейс и C-bridge для iPhone.
- `assets/icons/` — Telegram Classic + 16 иконок Glasgram.
- `badges/` — JSON-реестр бейджей пользователей Glasgram.
- `plugins/` — 5 встроенных плагин-манифестов Glasgram.
- `scripts/check_no_upstream.py` — автоматическая проверка чистоты кода и брендинга Glasgram.

---

## 📄 Лицензия

Распространяется под лицензией [GNU GPL v3.0 or later](./LICENSE).