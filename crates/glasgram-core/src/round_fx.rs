//! Round video (кружки) filters, mask shapes, and styling presets.

#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum RoundVideoFilter {
    None,
    AeroGlass,
    NeonCyber,
    LiquidFrost,
    VhsRetro,
    NoirBw,
    WarmSunset,
    Sepia,
}

impl RoundVideoFilter {
    pub fn from_id(id: &str) -> Self {
        match id {
            "aero_glass" => Self::AeroGlass,
            "neon_cyber" => Self::NeonCyber,
            "liquid_frost" => Self::LiquidFrost,
            "vhs_retro" => Self::VhsRetro,
            "noir_bw" => Self::NoirBw,
            "warm_sunset" => Self::WarmSunset,
            "sepia" => Self::Sepia,
            _ => Self::None,
        }
    }

    pub fn id(self) -> &'static str {
        match self {
            Self::None => "none",
            Self::AeroGlass => "aero_glass",
            Self::NeonCyber => "neon_cyber",
            Self::LiquidFrost => "liquid_frost",
            Self::VhsRetro => "vhs_retro",
            Self::NoirBw => "noir_bw",
            Self::WarmSunset => "warm_sunset",
            Self::Sepia => "sepia",
        }
    }

    pub fn title(self) -> &'static str {
        match self {
            Self::None => "Без фильтра",
            Self::AeroGlass => "Frutiger Aero",
            Self::NeonCyber => "Неон / Кибер",
            Self::LiquidFrost => "Жидкое стекло",
            Self::VhsRetro => "VHS Ретро",
            Self::NoirBw => "Ч/Б Нуар",
            Self::WarmSunset => "Тёплый закат",
            Self::Sepia => "Сепия",
        }
    }

    pub fn css_filter(self) -> &'static str {
        match self {
            Self::None => "none",
            Self::AeroGlass => "saturate(1.22) brightness(1.06) hue-rotate(-6deg)",
            Self::NeonCyber => "contrast(1.24) saturate(1.65) hue-rotate(18deg)",
            Self::LiquidFrost => "brightness(1.10) contrast(0.94) saturate(1.08)",
            Self::VhsRetro => "sepia(0.24) contrast(1.16) saturate(1.28) hue-rotate(-14deg)",
            Self::NoirBw => "grayscale(1) contrast(1.28)",
            Self::WarmSunset => "sepia(0.32) saturate(1.45) brightness(1.04)",
            Self::Sepia => "sepia(0.92)",
        }
    }
}

#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum RoundVideoShape {
    Circle,
    Squircle,
    RoundedSquare,
    Diamond,
    Heart,
}

impl RoundVideoShape {
    pub fn from_id(id: &str) -> Self {
        match id {
            "squircle" => Self::Squircle,
            "rounded_square" => Self::RoundedSquare,
            "diamond" => Self::Diamond,
            "heart" => Self::Heart,
            _ => Self::Circle,
        }
    }

    pub fn id(self) -> &'static str {
        match self {
            Self::Circle => "circle",
            Self::Squircle => "squircle",
            Self::RoundedSquare => "rounded_square",
            Self::Diamond => "diamond",
            Self::Heart => "heart",
        }
    }

    pub fn title(self) -> &'static str {
        match self {
            Self::Circle => "Круг",
            Self::Squircle => "Сквиркл (Aero)",
            Self::RoundedSquare => "Квадрат",
            Self::Diamond => "Ромб",
            Self::Heart => "Сердце",
        }
    }
}
