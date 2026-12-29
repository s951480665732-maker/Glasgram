# Glasgram для ChromeOS

На **ChromeOS** Glasgram работает двумя способами:

### 1. Как PWA (установка в один клик, без Linux)
1. Запусти `glasgram-server` (локально или через Crostini / хостинг) и открой URL в Chrome.
2. Нажми значок **Установить Glasgram** в адресной строке Chrome (работает `ui/manifest.webmanifest` + офлайн `ui/sw.js`).
3. Glasgram появится в лаунчере ChromeOS как отдельное окно с иконкой **Frutiger Aero Blue**.

### 2. Через встроенный Linux (Crostini)
1. Включи **Настройки ChromeOS → Разработчикам → Среда разработки Linux**.
2. В терминале Linux выполни:
   ```bash
   git clone https://github.com/s951480665732-maker/Glasgram.git
   cd Glasgram
   bash platforms/linux/install.sh
   glasgram-server
   ```
3. Открой `http://127.0.0.1:8787` в Chrome и (при желании) нажми **Установить Glasgram**.
