//! Visual themes for Glasgram: Frutiger Aero, Liquid Glass 3, and Material Design 3.

#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum GlasgramStyle {
    FrutigerAero,
    LiquidGlass3,
    Material3,
}

impl GlasgramStyle {
    pub fn from_id(id: &str) -> Self {
        match id {
            "liquid_glass_3" | "lg3" => Self::LiquidGlass3,
            "material_3" | "md3" => Self::Material3,
            _ => Self::FrutigerAero,
        }
    }

    pub fn id(self) -> &'static str {
        match self {
            Self::FrutigerAero => "frutiger_aero",
            Self::LiquidGlass3 => "liquid_glass_3",
            Self::Material3 => "material_3",
        }
    }

    pub fn display_name(self) -> &'static str {
        match self {
            Self::FrutigerAero => "Frutiger Aero",
            Self::LiquidGlass3 => "Жидкое стекло 3",
            Self::Material3 => "Material Design 3",
        }
    }

    pub fn tokens(self) -> StyleTokens {
        match self {
            Self::FrutigerAero => StyleTokens {
                id: self.id(),
                name: self.display_name(),
                bg_top: "#D9FFEE",
                bg_bottom: "#5AD7F7",
                card_fill: "rgba(255,255,255,0.78)",
                card_stroke: "#FFFFFF",
                accent: "#0A66D6",
                text_primary: "#0E2A3F",
                text_secondary: "#2C5B7A",
                corner_radius_px: 18,
                avatar_radius_pct: 22,
                glossy: true,
                polka_dots: true,
                frosted: false,
            },
            Self::LiquidGlass3 => StyleTokens {
                id: self.id(),
                name: self.display_name(),
                bg_top: "#0F172A",
                bg_bottom: "#1E3A5F",
                card_fill: "rgba(255,255,255,0.16)",
                card_stroke: "rgba(255,255,255,0.52)",
                accent: "#7DD3FC",
                text_primary: "#F8FAFC",
                text_secondary: "#CBD5E1",
                corner_radius_px: 26,
                avatar_radius_pct: 34,
                glossy: true,
                polka_dots: false,
                frosted: true,
            },
            Self::Material3 => StyleTokens {
                id: self.id(),
                name: self.display_name(),
                bg_top: "#F3EDFF",
                bg_bottom: "#E8DEF8",
                card_fill: "#FFFFFF",
                card_stroke: "#CAC4D0",
                accent: "#6750A4",
                text_primary: "#1D1B20",
                text_secondary: "#49454F",
                corner_radius_px: 24,
                avatar_radius_pct: 50,
                glossy: false,
                polka_dots: false,
                frosted: false,
            },
        }
    }
}

#[derive(Debug, Clone, Copy)]
pub struct StyleTokens {
    pub id: &'static str,
    pub name: &'static str,
    pub bg_top: &'static str,
    pub bg_bottom: &'static str,
    pub card_fill: &'static str,
    pub card_stroke: &'static str,
    pub accent: &'static str,
    pub text_primary: &'static str,
    pub text_secondary: &'static str,
    pub corner_radius_px: u32,
    pub avatar_radius_pct: u32,
    pub glossy: bool,
    pub polka_dots: bool,
    pub frosted: bool,
}

pub fn all_styles() -> [GlasgramStyle; 3] {
    [
        GlasgramStyle::FrutigerAero,
        GlasgramStyle::LiquidGlass3,
        GlasgramStyle::Material3,
    ]
}
