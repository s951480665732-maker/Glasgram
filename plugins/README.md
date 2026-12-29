# Glasgram Native Plugins (Pure Rust)

Glasgram has its **own built-in plugin system** inside `crates/glasgram-core/src/plugins.rs`.
Each plugin is declared by a `.toml` manifest in this folder.

| Manifest | Command | Purpose |
| --- | --- | --- |
| [`round_fx.toml`](./round_fx.toml) | `.roundfx` | Filters, shapes, glow ring, mirror, vignette, and speed for round videos |
| [`soundboard.toml`](./soundboard.toml) | `.sounds` | 8 procedural WAV SFX pads + PCM voice FX DSP presets |
| [`text_tools.toml`](./text_tools.toml) | `.aero`, `.mock`, `.small`, `.vapor`, `.flip` | Text style formatters |
| [`badge_sync.toml`](./badge_sync.toml) | `.gbadges` | GitHub JSON badge registry (`badges/users.json`) |
| [`ghost_guard.toml`](./ghost_guard.toml) | `.ghost` | Ghost Mode, Anti-Delete, Anti-Edit |
