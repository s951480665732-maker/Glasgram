//! GitHub JSON badge registry parser and user lookup (zero external server).

use std::collections::HashMap;

#[derive(Debug, Clone)]
pub struct BadgeInfo {
    pub id: u64,
    pub role: String,
    pub badge_icon: String,
}

#[derive(Debug, Clone)]
pub struct BadgeRegistry {
    pub default_badge_icon: String,
    users: HashMap<u64, BadgeInfo>,
}

impl Default for BadgeRegistry {
    fn default() -> Self {
        Self {
            default_badge_icon: "aero_blue".to_string(),
            users: HashMap::new(),
        }
    }
}

impl BadgeRegistry {
    /// Minimal parser tailored to `badges/users.json`.
    pub fn from_json(raw: &str) -> Self {
        let mut reg = Self::default();
        if let Some(def_icon) = extract_str(raw, "default_badge_icon") {
            reg.default_badge_icon = def_icon;
        }
        if let Some(users_start) = raw.find("\"users\"") {
            let slice = &raw[users_start..];
            if let (Some(lb), Some(rb)) = (slice.find('['), slice.find(']')) {
                let arr = &slice[lb + 1..rb];
                for obj in arr.split('}') {
                    if !obj.contains("\"id\"") {
                        continue;
                    }
                    if let Some(id) = extract_u64(obj, "id") {
                        if id == 0 {
                            continue;
                        }
                        let role = extract_str(obj, "role").unwrap_or_else(|| "user".to_string());
                        let badge_icon = extract_str(obj, "badge_icon")
                            .unwrap_or_else(|| reg.default_badge_icon.clone());
                        reg.users.insert(id, BadgeInfo { id, role, badge_icon });
                    }
                }
            }
        }
        reg
    }

    pub fn lookup_user(&self, id: u64) -> Option<&BadgeInfo> {
        self.users.get(&id)
    }

    pub fn len(&self) -> usize {
        self.users.len()
    }

    pub fn is_empty(&self) -> bool {
        self.users.is_empty()
    }
}

fn extract_str(haystack: &str, key: &str) -> Option<String> {
    let needle = format!("\"{}\"", key);
    let idx = haystack.find(&needle)?;
    let rest = haystack[idx + needle.len()..].trim_start();
    let rest = rest.strip_prefix(':')?.trim_start();
    let rest = rest.strip_prefix('"')?;
    let end = rest.find('"')?;
    Some(rest[..end].to_string())
}

fn extract_u64(haystack: &str, key: &str) -> Option<u64> {
    let needle = format!("\"{}\"", key);
    let idx = haystack.find(&needle)?;
    let rest = haystack[idx + needle.len()..].trim_start();
    let rest = rest.strip_prefix(':')?.trim_start();
    let digits: String = rest.chars().take_while(|c| c.is_ascii_digit()).collect();
    digits.parse().ok()
}
