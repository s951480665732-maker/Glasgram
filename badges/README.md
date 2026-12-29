# Glasgram Badge Registry (`badges/users.json`)

Glasgram displays a small Glasgram icon badge next to the names of users and chats listed in [`users.json`](./users.json).

No external backend is needed — the Rust core (`glasgram-core`) reads:
```
https://raw.githubusercontent.com/s951480665732-maker/Glasgram/main/badges/users.json
```

## Supported `badge_icon` values

- **Telegram Classic**: `tg_classic`
- **Frutiger Aero (8 glossy icons)**: `aero_red`, `aero_blue`, `aero_green`, `aero_yellow`, `aero_pink`, `aero_purple`, `aero_orange`, `aero_teal`
- **Liquid Glass 3 (4 frosted icons)**: `lg3_ice`, `lg3_obsidian`, `lg3_aurora`, `lg3_prism`
- **Material Design 3 (4 tonal icons)**: `md3_lavender`, `md3_ocean`, `md3_sage`, `md3_coral`

## How to add your Telegram ID

Open [@userinfobot](https://t.me/userinfobot), copy your numeric ID, and submit a Pull Request adding an entry to `"users"` in `badges/users.json`:

```json
{
  "id": 123456789,
  "role": "user",
  "badge_icon": "aero_blue"
}
```
