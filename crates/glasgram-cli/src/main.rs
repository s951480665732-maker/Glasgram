use std::env;
use std::fs;
use std::path::Path;

use glasgram_core::{icons, plugins, text_tools, voice, APP_NAME, VERSION};

fn main() {
    let args: Vec<String> = env::args().collect();
    let cmd = args.get(1).map(|s| s.as_str()).unwrap_or("info");

    match cmd {
        "info" => {
            println!("{APP_NAME} v{VERSION} (Pure Rust Core)");
            println!("Icons: {} (Telegram Classic + Frutiger Aero + Liquid Glass 3 + MD3)", icons::all_icons().len());
            println!("Soundboard SFX: {}", voice::SOUNDS.len());
            println!("Plugins: {}", plugins::PluginManager::with_defaults().plugins().len());
        }
        "icons" => {
            println!("{}", icons::icons_to_json());
        }
        "plugins" => {
            println!("{}", plugins::PluginManager::with_defaults().to_json());
        }
        "sfx" => {
            let out_dir = args.get(2).map(|s| s.as_str()).unwrap_or("sfx_out");
            fs::create_dir_all(out_dir).expect("failed to create output directory");
            for (id, title, _) in voice::SOUNDS {
                if let Some(wav) = voice::synthesize_sfx_wav(id) {
                    let path = Path::new(out_dir).join(format!("{id}.wav"));
                    fs::write(&path, &wav).expect("failed to write wav");
                    println!("[ok] {title} -> {} ({} bytes)", path.display(), wav.len());
                }
            }
        }
        "transform" => {
            let mode = args.get(2).map(|s| s.as_str()).unwrap_or("aero");
            let text = args.get(3..).map(|s| s.join(" ")).unwrap_or_default();
            let result = match mode {
                "aero" => text_tools::to_aero(&text),
                "mock" => text_tools::to_mock(&text),
                "small" => text_tools::to_small_caps(&text),
                "vapor" => text_tools::to_vapor(&text),
                "flip" => text_tools::to_upside_down(&text),
                _ => text,
            };
            println!("{result}");
        }
        _ => {
            eprintln!("Usage: glasgram-cli [info|icons|plugins|sfx [dir]|transform <aero|mock|small|vapor|flip> <text>]");
            std::process::exit(2);
        }
    }
}
