//! Glasgram text formatting commands (.aero, .mock, .small, .vapor, .flip).

pub fn to_small_caps(input: &str) -> String {
    input
        .chars()
        .map(|c| match c.to_ascii_lowercase() {
            'a' => 'ᴀ', 'b' => 'ʙ', 'c' => 'ᴄ', 'd' => 'ᴅ', 'e' => 'ᴇ', 'f' => 'ꜰ',
            'g' => 'ɢ', 'h' => 'ʜ', 'i' => 'ɪ', 'j' => 'ᴊ', 'k' => 'ᴋ', 'l' => 'ʟ',
            'm' => 'ᴍ', 'n' => 'ɴ', 'o' => 'ᴏ', 'p' => 'ᴘ', 'q' => 'ǫ', 'r' => 'ʀ',
            's' => 'ꜱ', 't' => 'ᴛ', 'u' => 'ᴜ', 'v' => 'ᴠ', 'w' => 'ᴡ', 'x' => 'x',
            'y' => 'ʏ', 'z' => 'ᴢ',
            _ => c,
        })
        .collect()
}

pub fn to_mock(input: &str) -> String {
    let mut upper = false;
    input
        .chars()
        .map(|c| {
            if c.is_alphabetic() {
                let res = if upper {
                    c.to_uppercase().to_string()
                } else {
                    c.to_lowercase().to_string()
                };
                upper = !upper;
                res
            } else {
                c.to_string()
            }
        })
        .collect()
}

pub fn to_vapor(input: &str) -> String {
    let mut out = String::new();
    for c in input.chars() {
        if c == ' ' {
            out.push_str("  ");
        } else if ('!'..='~').contains(&c) {
            if let Some(full) = char::from_u32(c as u32 + 0xFEE0) {
                out.push(full);
            }
        } else {
            out.push(c);
        }
    }
    out
}

pub fn to_upside_down(input: &str) -> String {
    input
        .chars()
        .rev()
        .map(|c| match c.to_ascii_lowercase() {
            'a' => 'ɐ', 'b' => 'q', 'c' => 'ɔ', 'd' => 'p', 'e' => 'ǝ', 'f' => 'ɟ',
            'g' => 'ƃ', 'h' => 'ɥ', 'i' => 'ᴉ', 'j' => 'ɾ', 'k' => 'ʞ', 'l' => 'l',
            'm' => 'ɯ', 'n' => 'u', 'o' => 'o', 'p' => 'd', 'q' => 'b', 'r' => 'ɹ',
            's' => 's', 't' => 'ʇ', 'u' => 'n', 'v' => 'ʌ', 'w' => 'ʍ', 'x' => 'x',
            'y' => 'ʎ', 'z' => 'z',
            _ => c,
        })
        .collect()
}

pub fn to_aero(input: &str) -> String {
    format!("°•. 🫧 {} 🫧 .•°", input)
}
