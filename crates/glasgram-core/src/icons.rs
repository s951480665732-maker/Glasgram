//! Icon catalog containing ONLY Telegram Classic + Glasgram's own icons.

use crate::json_escape;

#[derive(Debug, Clone, Copy)]
pub struct IconEntry {
    pub id: &'static str,
    pub group: &'static str,
    pub title: &'static str,
    pub asset_path: &'static str,
    pub primary_color: &'static str,
    pub is_dark: bool,
}

const ICONS: [IconEntry; 17] = [
    // Official-style Telegram Classic icon
    IconEntry { id: "tg_classic", group: "telegram", title: "Telegram", asset_path: "assets/icons/telegram/tg_classic.png", primary_color: "#29A9EB", is_dark: false },

    // Glasgram Frutiger Aero (8 glossy icons, vivid Blue — no gray!)
    IconEntry { id: "aero_red", group: "frutiger_aero", title: "Красный", asset_path: "assets/icons/frutiger_aero/aero_red.png", primary_color: "#E53935", is_dark: false },
    IconEntry { id: "aero_blue", group: "frutiger_aero", title: "Синий", asset_path: "assets/icons/frutiger_aero/aero_blue.png", primary_color: "#0A66D6", is_dark: false },
    IconEntry { id: "aero_green", group: "frutiger_aero", title: "Зелёный", asset_path: "assets/icons/frutiger_aero/aero_green.png", primary_color: "#28A728", is_dark: false },
    IconEntry { id: "aero_yellow", group: "frutiger_aero", title: "Жёлтый", asset_path: "assets/icons/frutiger_aero/aero_yellow.png", primary_color: "#F4B400", is_dark: false },
    IconEntry { id: "aero_pink", group: "frutiger_aero", title: "Розовый", asset_path: "assets/icons/frutiger_aero/aero_pink.png", primary_color: "#EC407A", is_dark: false },
    IconEntry { id: "aero_purple", group: "frutiger_aero", title: "Фиолетовый", asset_path: "assets/icons/frutiger_aero/aero_purple.png", primary_color: "#7E57C2", is_dark: false },
    IconEntry { id: "aero_orange", group: "frutiger_aero", title: "Оранжевый", asset_path: "assets/icons/frutiger_aero/aero_orange.png", primary_color: "#FB8C00", is_dark: false },
    IconEntry { id: "aero_teal", group: "frutiger_aero", title: "Бирюзовый", asset_path: "assets/icons/frutiger_aero/aero_teal.png", primary_color: "#009688", is_dark: false },

    // Glasgram Liquid Glass 3 (4 frosted icons)
    IconEntry { id: "lg3_ice", group: "liquid_glass_3", title: "Лёд", asset_path: "assets/icons/liquid_glass_3/lg3_ice.png", primary_color: "#5CA8F8", is_dark: false },
    IconEntry { id: "lg3_obsidian", group: "liquid_glass_3", title: "Обсидиан", asset_path: "assets/icons/liquid_glass_3/lg3_obsidian.png", primary_color: "#1E293B", is_dark: true },
    IconEntry { id: "lg3_aurora", group: "liquid_glass_3", title: "Аврора", asset_path: "assets/icons/liquid_glass_3/lg3_aurora.png", primary_color: "#7C60FC", is_dark: false },
    IconEntry { id: "lg3_prism", group: "liquid_glass_3", title: "Призма", asset_path: "assets/icons/liquid_glass_3/lg3_prism.png", primary_color: "#EC4899", is_dark: false },

    // Glasgram Material Design 3 (4 tonal icons)
    IconEntry { id: "md3_lavender", group: "material_3", title: "Лаванда", asset_path: "assets/icons/material_3/md3_lavender.png", primary_color: "#6750A4", is_dark: false },
    IconEntry { id: "md3_ocean", group: "material_3", title: "Океан", asset_path: "assets/icons/material_3/md3_ocean.png", primary_color: "#0061A4", is_dark: false },
    IconEntry { id: "md3_sage", group: "material_3", title: "Шалфей", asset_path: "assets/icons/material_3/md3_sage.png", primary_color: "#1C6B3E", is_dark: false },
    IconEntry { id: "md3_coral", group: "material_3", title: "Коралл", asset_path: "assets/icons/material_3/md3_coral.png", primary_color: "#BA2E38", is_dark: false },
];

pub fn all_icons() -> &'static [IconEntry] {
    &ICONS
}

pub fn find_icon(id: &str) -> Option<&'static IconEntry> {
    ICONS.iter().find(|i| i.id == id)
}

pub fn icons_to_json() -> String {
    let mut parts = Vec::with_capacity(ICONS.len());
    for i in &ICONS {
        parts.push(format!(
            r#"{{"id":"{}","group":"{}","title":"{}","asset_path":"{}","primary_color":"{}","is_dark":{}}}"#,
            json_escape(i.id),
            json_escape(i.group),
            json_escape(i.title),
            json_escape(i.asset_path),
            json_escape(i.primary_color),
            i.is_dark
        ));
    }
    format!("[{}]", parts.join(","))
}
