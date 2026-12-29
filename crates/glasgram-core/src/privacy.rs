//! Ghost Mode request filtering and Anti-Delete / Anti-Edit local archive.

use crate::config::GlasgramConfig;

pub fn should_block_request(cfg: &GlasgramConfig, method: &str) -> bool {
    if !cfg.ghost_mode {
        return false;
    }
    match method {
        "messages.readHistory"
        | "messages.readEncryptedHistory"
        | "messages.readMessageContents"
        | "channels.readHistory"
        | "channels.readMessageContents" => cfg.ghost_hide_read,
        "messages.setTyping" | "messages.setEncryptedTyping" => cfg.ghost_hide_typing,
        "account.updateStatus" => cfg.ghost_hide_online,
        m if m.contains("readStories") => cfg.ghost_hide_stories,
        _ => false,
    }
}

#[derive(Debug, Clone)]
pub struct ArchiveRecord {
    pub kind: String,
    pub sender: String,
    pub old_text: String,
    pub new_text: String,
}

#[derive(Debug, Default)]
pub struct AntiDeleteStore {
    records: Vec<ArchiveRecord>,
}

impl AntiDeleteStore {
    pub fn push_deleted(&mut self, sender: &str, text: &str) {
        self.records.insert(
            0,
            ArchiveRecord {
                kind: "deleted".to_string(),
                sender: sender.to_string(),
                old_text: text.to_string(),
                new_text: String::new(),
            },
        );
        self.records.truncate(400);
    }

    pub fn push_edited(&mut self, sender: &str, old_text: &str, new_text: &str) {
        if old_text == new_text {
            return;
        }
        self.records.insert(
            0,
            ArchiveRecord {
                kind: "edited".to_string(),
                sender: sender.to_string(),
                old_text: old_text.to_string(),
                new_text: new_text.to_string(),
            },
        );
        self.records.truncate(400);
    }

    pub fn records(&self) -> &[ArchiveRecord] {
        &self.records
    }

    pub fn clear(&mut self) {
        self.records.clear();
    }
}
