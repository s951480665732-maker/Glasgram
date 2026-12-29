//! Pure-Rust Glasgram core library.
//!
//! Zero external crate dependencies: builds cleanly for PC (Linux, macOS, Windows),
//! iPhone (iOS `staticlib`), and Android (`cdylib`).

pub mod badges;
pub mod config;
pub mod ffi;
pub mod icons;
pub mod plugins;
pub mod privacy;
pub mod round_fx;
pub mod text_tools;
pub mod theme;
pub mod voice;

pub const VERSION: &str = env!("CARGO_PKG_VERSION");
pub const APP_NAME: &str = "Glasgram";
pub const REPO_URL: &str = "https://github.com/s951480665732-maker/Glasgram";
pub const BADGES_URL: &str =
    "https://raw.githubusercontent.com/s951480665732-maker/Glasgram/main/badges/users.json";

/// Escapes a string for safe JSON output without external dependencies.
pub fn json_escape(input: &str) -> String {
    let mut out = String::with_capacity(input.len() + 2);
    for ch in input.chars() {
        match ch {
            '"' => out.push_str("\\\""),
            '\\' => out.push_str("\\\\"),
            '\n' => out.push_str("\\n"),
            '\r' => out.push_str("\\r"),
            '\t' => out.push_str("\\t"),
            c if (c as u32) < 0x20 => out.push_str(&format!("\\u{:04x}", c as u32)),
            c => out.push(c),
        }
    }
    out
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn icons_include_telegram_and_all_glasgram_styles() {
        let all = icons::all_icons();
        assert_eq!(all.len(), 17); // 1 Telegram Classic + 8 Aero + 4 LG3 + 4 MD3
        assert!(all.iter().any(|i| i.id == "tg_classic"));
        let blue = icons::find_icon("aero_blue").expect("aero_blue must exist");
        assert_eq!(blue.primary_color, "#0A66D6");
        assert!(!blue.is_dark);
    }

    #[test]
    fn text_tools_transform_properly() {
        assert_eq!(text_tools::to_small_caps("Glasgram"), "ɢʟᴀꜱɢʀᴀᴍ");
        assert_eq!(text_tools::to_aero("Привет"), "°•. 🫧 Привет 🫧 .•°");
        assert_eq!(text_tools::to_vapor("hi"), "ｈｉ");
        assert_eq!(text_tools::to_mock("abcd"), "aBcD");
        assert_eq!(text_tools::to_upside_down("ab"), "qɐ");
    }

    #[test]
    fn voice_soundboard_synthesizes_valid_wav() {
        let wav = voice::synthesize_sfx_wav("aero_chime").expect("aero_chime WAV");
        assert!(wav.len() > 44);
        assert_eq!(&wav[0..4], b"RIFF");
        assert_eq!(&wav[8..12], b"WAVE");
    }

    #[test]
    fn voice_fx_dsp_processes_pcm() {
        let pcm: Vec<i16> = (0..1000).map(|i| ((i as f32 * 0.1).sin() * 12000.0) as i16).collect();
        let robot = voice::apply_voice_fx(&pcm, 44100, voice::VoiceFxPreset::Robot);
        assert_eq!(robot.len(), pcm.len());
        let chip = voice::apply_voice_fx(&pcm, 44100, voice::VoiceFxPreset::Chipmunk);
        assert!(chip.len() < pcm.len());
    }

    #[test]
    fn ghost_mode_filters_requests() {
        let mut cfg = config::GlasgramConfig::default();
        cfg.ghost_mode = true;
        assert!(privacy::should_block_request(&cfg, "messages.readHistory"));
        assert!(privacy::should_block_request(&cfg, "messages.setTyping"));
        assert!(!privacy::should_block_request(&cfg, "messages.sendMessage"));
    }

    #[test]
    fn badge_registry_parses_users_json() {
        let sample = r#"{"schema_version":2,"default_badge_icon":"aero_blue","users":[{"id":42,"role":"creator","badge_icon":"aero_blue"}]}"#;
        let reg = badges::BadgeRegistry::from_json(sample);
        let b = reg.lookup_user(42).expect("user 42 badge");
        assert_eq!(b.badge_icon, "aero_blue");
        assert_eq!(b.role, "creator");
    }

    #[test]
    fn plugin_runner_handles_commands() {
        let mut pm = plugins::PluginManager::with_defaults();
        assert_eq!(pm.plugins().len(), 5);
        assert_eq!(
            pm.run_outgoing(".aero test"),
            Some("°•. 🫧 test 🫧 .•°".to_string())
        );
        assert!(pm.run_outgoing(".ghost").unwrap().contains("Ghost Mode"));
    }
}
