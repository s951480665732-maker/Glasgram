//! Central runtime configuration for Glasgram.

use crate::json_escape;
use crate::round_fx::{RoundVideoFilter, RoundVideoShape};
use crate::theme::GlasgramStyle;
use crate::voice::VoiceFxPreset;

#[derive(Debug, Clone)]
pub struct GlasgramConfig {
    pub style: GlasgramStyle,
    pub selected_icon_id: String,
    pub apply_style_to_avatars: bool,
    pub badges_enabled: bool,
    pub show_own_badge: bool,
    pub round_fx_enabled: bool,
    pub round_fx_filter: RoundVideoFilter,
    pub round_fx_shape: RoundVideoShape,
    pub round_fx_glow_ring: bool,
    pub round_fx_ring_color: String,
    pub round_fx_mirror: bool,
    pub round_fx_vignette: bool,
    pub round_fx_speed: f32,
    pub soundboard_enabled: bool,
    pub voice_fx_preset: VoiceFxPreset,
    pub ghost_mode: bool,
    pub ghost_hide_read: bool,
    pub ghost_hide_typing: bool,
    pub ghost_hide_online: bool,
    pub ghost_hide_stories: bool,
    pub anti_delete: bool,
    pub anti_edit: bool,
    pub save_expiring_media: bool,
}

impl Default for GlasgramConfig {
    fn default() -> Self {
        Self {
            style: GlasgramStyle::FrutigerAero,
            selected_icon_id: "aero_blue".to_string(),
            apply_style_to_avatars: true,
            badges_enabled: true,
            show_own_badge: true,
            round_fx_enabled: true,
            round_fx_filter: RoundVideoFilter::AeroGlass,
            round_fx_shape: RoundVideoShape::Circle,
            round_fx_glow_ring: true,
            round_fx_ring_color: "#38BDF8".to_string(),
            round_fx_mirror: false,
            round_fx_vignette: false,
            round_fx_speed: 1.0,
            soundboard_enabled: true,
            voice_fx_preset: VoiceFxPreset::Normal,
            ghost_mode: false,
            ghost_hide_read: true,
            ghost_hide_typing: true,
            ghost_hide_online: true,
            ghost_hide_stories: true,
            anti_delete: true,
            anti_edit: true,
            save_expiring_media: true,
        }
    }
}

impl GlasgramConfig {
    pub fn to_json(&self) -> String {
        format!(
            concat!(
                "{{",
                r#""app":"Glasgram","version":"{}","#,
                r#""style":"{}","selected_icon_id":"{}","apply_style_to_avatars":{},"#,
                r#""badges_enabled":{},"show_own_badge":{},"#,
                r#""round_fx_enabled":{},"round_fx_filter":"{}","round_fx_shape":"{}","#,
                r#""round_fx_glow_ring":{},"round_fx_ring_color":"{}","round_fx_mirror":{},"#,
                r#""round_fx_vignette":{},"round_fx_speed":{:.2},"#,
                r#""soundboard_enabled":{},"voice_fx_preset":"{}","#,
                r#""ghost_mode":{},"ghost_hide_read":{},"ghost_hide_typing":{},"#,
                r#""ghost_hide_online":{},"ghost_hide_stories":{},"#,
                r#""anti_delete":{},"anti_edit":{},"save_expiring_media":{}"#,
                "}}"
            ),
            crate::VERSION,
            self.style.id(),
            json_escape(&self.selected_icon_id),
            self.apply_style_to_avatars,
            self.badges_enabled,
            self.show_own_badge,
            self.round_fx_enabled,
            self.round_fx_filter.id(),
            self.round_fx_shape.id(),
            self.round_fx_glow_ring,
            json_escape(&self.round_fx_ring_color),
            self.round_fx_mirror,
            self.round_fx_vignette,
            self.round_fx_speed,
            self.soundboard_enabled,
            self.voice_fx_preset.id(),
            self.ghost_mode,
            self.ghost_hide_read,
            self.ghost_hide_typing,
            self.ghost_hide_online,
            self.ghost_hide_stories,
            self.anti_delete,
            self.anti_edit,
            self.save_expiring_media,
        )
    }
}
