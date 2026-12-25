# Glasgram Badge Registry (`badges/users.json`)

Glasgram displays a small Glasgram icon badge next to the names of users and chats listed in [`users.json`](./users.json).

No external server is required: the Android app fetches:
```
https://raw.githubusercontent.com/s951480665732-maker/Glasgram/main/badges/users.json
```
and caches it locally (default refresh: every 6 hours, plus manual refresh inside **Settings → Glasgram → Badges**).

## How to add your Telegram account

1. Open [@userinfobot](https://t.me/userinfobot) in Telegram to copy your numeric **user ID**.
2. Fork this repository or edit `badges/users.json` directly via GitHub Pull Request.
3. Add an entry inside `"users"`:
   ```json
   {
     "id": 123456789,
     "role": "user",
     "badge_icon": "aero_teal"
   }
   ```
4. Supported `badge_icon` values:
   - **Frutiger Aero**: `aero_red`, `aero_navy`, `aero_green`, `aero_yellow`, `aero_pink`, `aero_purple`, `aero_orange`, `aero_teal`
   - **Liquid Glass 3**: `lg3_ice`, `lg3_obsidian`, `lg3_aurora`, `lg3_prism`
   - **Material Design 3**: `md3_lavender`, `md3_ocean`, `md3_sage`, `md3_coral`

> Inside Glasgram you can also enable **Show own badge locally** even before opening a Pull Request, and you can manually add friends' Telegram IDs in your local badge list.
