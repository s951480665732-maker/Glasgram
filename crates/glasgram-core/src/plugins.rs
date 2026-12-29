//! Glasgram's own native plugin runtime & manifest registry (100% Glasgram, pure Rust).

use crate::{json_escape, text_tools, voice};

#[derive(Debug, Clone)]
pub struct PluginDescriptor {
    pub id: String,
    pub name: String,
    pub description: String,
    pub version: String,
    pub enabled: bool,
    pub command: String,
}

#[derive(Debug, Clone)]
pub struct PluginManager {
    plugins: Vec<PluginDescriptor>,
    ghost_active: bool,
}

impl PluginManager {
    pub fn with_defaults() -> Self {
        Self {
            ghost_active: false,
            plugins: vec![
                PluginDescriptor {
                    id: "round_fx".into(),
                    name: "Glasgram Round FX".into(),
                    description: "Фильтры, формы, неоновая обводка и скорость для кружков.".into(),
                    version: "2.0.0".into(),
                    enabled: true,
                    command: ".roundfx".into(),
                },
                PluginDescriptor {
                    id: "soundboard".into(),
                    name: "Glasgram Soundboard".into(),
                    description: "Панель звуков для ГС и пресеты изменения голоса (DSP).".into(),
                    version: "2.0.0".into(),
                    enabled: true,
                    command: ".sounds".into(),
                },
                PluginDescriptor {
                    id: "text_tools".into(),
                    name: "Glasgram Text Tools".into(),
                    description: "Форматирование текста командами .aero, .mock, .small, .vapor, .flip.".into(),
                    version: "2.0.0".into(),
                    enabled: true,
                    command: ".aero".into(),
                },
                PluginDescriptor {
                    id: "badge_sync".into(),
                    name: "Glasgram Badge Sync".into(),
                    description: "Синхронизация бейджей пользователей из GitHub JSON.".into(),
                    version: "2.0.0".into(),
                    enabled: true,
                    command: ".gbadges".into(),
                },
                PluginDescriptor {
                    id: "ghost_guard".into(),
                    name: "Glasgram Ghost Guard".into(),
                    description: "Режим призрака, анти-удаление и история редактирований.".into(),
                    version: "2.0.0".into(),
                    enabled: true,
                    command: ".ghost".into(),
                },
            ],
        }
    }

    pub fn plugins(&self) -> &[PluginDescriptor] {
        &self.plugins
    }

    pub fn toggle(&mut self, id: &str) -> Option<bool> {
        let p = self.plugins.iter_mut().find(|p| p.id == id)?;
        p.enabled = !p.enabled;
        Some(p.enabled)
    }

    pub fn is_enabled(&self, id: &str) -> bool {
        self.plugins.iter().any(|p| p.id == id && p.enabled)
    }

    pub fn run_outgoing(&mut self, message: &str) -> Option<String> {
        let trimmed = message.trim();
        if !trimmed.starts_with('.') {
            return None;
        }
        let mut parts = trimmed.splitn(2, ' ');
        let cmd = parts.next()?.to_ascii_lowercase();
        let body = parts.next().unwrap_or("");

        match cmd.as_str() {
            ".aero" if self.is_enabled("text_tools") && !body.is_empty() => Some(text_tools::to_aero(body)),
            ".mock" if self.is_enabled("text_tools") && !body.is_empty() => Some(text_tools::to_mock(body)),
            ".small" if self.is_enabled("text_tools") && !body.is_empty() => Some(text_tools::to_small_caps(body)),
            ".vapor" if self.is_enabled("text_tools") && !body.is_empty() => Some(text_tools::to_vapor(body)),
            ".flip" if self.is_enabled("text_tools") && !body.is_empty() => Some(text_tools::to_upside_down(body)),
            ".ghost" if self.is_enabled("ghost_guard") => {
                self.ghost_active = !self.ghost_active;
                Some(format!(
                    "Glasgram Ghost Mode: {}",
                    if self.ghost_active { "ВКЛ 👻" } else { "ВЫКЛ" }
                ))
            }
            ".sounds" if self.is_enabled("soundboard") => {
                let names: Vec<String> = voice::SOUNDS
                    .iter()
                    .map(|(_, title, emoji)| format!("{emoji} {title}"))
                    .collect();
                Some(format!("Glasgram Soundboard: {}", names.join(", ")))
            }
            ".roundfx" if self.is_enabled("round_fx") => {
                Some("Glasgram Round FX: Aero / Неон / Жидкое стекло / VHS / Ч/Б / Закат / Сепия".into())
            }
            ".gbadges" if self.is_enabled("badge_sync") => {
                Some("Glasgram Badges: badges/users.json (GitHub Registry)".into())
            }
            _ => None,
        }
    }

    pub fn to_json(&self) -> String {
        let items: Vec<String> = self
            .plugins
            .iter()
            .map(|p| {
                format!(
                    r#"{{"id":"{}","name":"{}","description":"{}","version":"{}","enabled":{},"command":"{}"}}"#,
                    json_escape(&p.id),
                    json_escape(&p.name),
                    json_escape(&p.description),
                    json_escape(&p.version),
                    p.enabled,
                    json_escape(&p.command),
                )
            })
            .collect();
        format!("[{}]", items.join(","))
    }
}
