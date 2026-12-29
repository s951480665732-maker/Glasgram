//! Zero-dependency pure-Rust HTTP server serving Glasgram's PC & iPhone interface
//! and live REST endpoints powered by `glasgram-core`.

use std::env;
use std::fs;
use std::io::{Read, Write};
use std::net::{TcpListener, TcpStream};
use std::path::PathBuf;
use std::sync::{Arc, Mutex};
use std::thread;

use glasgram_core::config::GlasgramConfig;
use glasgram_core::icons;
use glasgram_core::plugins::PluginManager;
use glasgram_core::theme::GlasgramStyle;
use glasgram_core::voice;

struct AppState {
    config: GlasgramConfig,
    plugins: PluginManager,
    root: PathBuf,
}

fn main() {
    let port: u16 = env::var("GLASGRAM_PORT")
        .ok()
        .and_then(|s| s.parse().ok())
        .unwrap_or(8787);
    let addr = format!("127.0.0.1:{port}");
    let root = env::current_dir().unwrap_or_else(|_| PathBuf::from("."));

    let state = Arc::new(Mutex::new(AppState {
        config: GlasgramConfig::default(),
        plugins: PluginManager::with_defaults(),
        root,
    }));

    let listener = TcpListener::bind(&addr).expect("failed to bind TCP listener");
    println!("Glasgram v{} PC & iPhone server listening on http://{addr}", glasgram_core::VERSION);

    for stream in listener.incoming().flatten() {
        let st = Arc::clone(&state);
        thread::spawn(move || handle_client(stream, st));
    }
}

fn handle_client(mut stream: TcpStream, state: Arc<Mutex<AppState>>) {
    let mut buf = [0u8; 8192];
    let n = match stream.read(&mut buf) {
        Ok(0) | Err(_) => return,
        Ok(n) => n,
    };
    let req = String::from_utf8_lossy(&buf[..n]);
    let first_line = req.lines().next().unwrap_or("");
    let mut parts = first_line.split_whitespace();
    let method = parts.next().unwrap_or("GET");
    let full_path = parts.next().unwrap_or("/");
    let path = full_path.split('?').next().unwrap_or("/");
    let query = full_path.split('?').nth(1).unwrap_or("");

    match (method, path) {
        ("GET", "/") | ("GET", "/index.html") => {
            let root = state.lock().unwrap().root.clone();
            let ui_file = root.join("ui").join("index.html");
            match fs::read(&ui_file) {
                Ok(bytes) => write_response(&mut stream, "200 OK", "text/html; charset=utf-8", &bytes),
                Err(_) => write_response(&mut stream, "404 Not Found", "text/plain", b"ui/index.html not found"),
            }
        }
        ("GET", "/manifest.webmanifest") => {
            let root = state.lock().unwrap().root.clone();
            match fs::read(root.join("ui").join("manifest.webmanifest")) {
                Ok(bytes) => write_response(&mut stream, "200 OK", "application/manifest+json; charset=utf-8", &bytes),
                Err(_) => write_response(&mut stream, "404 Not Found", "text/plain", b"manifest missing"),
            }
        }
        ("GET", "/sw.js") => {
            let root = state.lock().unwrap().root.clone();
            match fs::read(root.join("ui").join("sw.js")) {
                Ok(bytes) => write_response(&mut stream, "200 OK", "application/javascript; charset=utf-8", &bytes),
                Err(_) => write_response(&mut stream, "404 Not Found", "text/plain", b"sw.js missing"),
            }
        }
        ("GET", "/api/state") => {
            let json = state.lock().unwrap().config.to_json();
            write_response(&mut stream, "200 OK", "application/json; charset=utf-8", json.as_bytes());
        }
        ("GET", "/api/icons") => {
            let json = icons::icons_to_json();
            write_response(&mut stream, "200 OK", "application/json; charset=utf-8", json.as_bytes());
        }
        ("GET", "/api/plugins") => {
            let json = state.lock().unwrap().plugins.to_json();
            write_response(&mut stream, "200 OK", "application/json; charset=utf-8", json.as_bytes());
        }
        ("POST", "/api/style") => {
            let style_id = query_param(query, "id").unwrap_or("frutiger_aero");
            let mut st = state.lock().unwrap();
            st.config.style = GlasgramStyle::from_id(style_id);
            let json = st.config.to_json();
            write_response(&mut stream, "200 OK", "application/json; charset=utf-8", json.as_bytes());
        }
        ("POST", "/api/icon") => {
            let icon_id = query_param(query, "id").unwrap_or("aero_blue");
            let mut st = state.lock().unwrap();
            if icons::find_icon(icon_id).is_some() {
                st.config.selected_icon_id = icon_id.to_string();
            }
            let json = st.config.to_json();
            write_response(&mut stream, "200 OK", "application/json; charset=utf-8", json.as_bytes());
        }
        ("GET", p) if p.starts_with("/api/sfx/") => {
            let id = p.trim_start_matches("/api/sfx/").trim_end_matches(".wav");
            match voice::synthesize_sfx_wav(id) {
                Some(wav) => write_response(&mut stream, "200 OK", "audio/wav", &wav),
                None => write_response(&mut stream, "404 Not Found", "text/plain", b"unknown sfx"),
            }
        }
        ("GET", p) if p.starts_with("/assets/") => {
            if p.contains("..") {
                write_response(&mut stream, "400 Bad Request", "text/plain", b"invalid path");
                return;
            }
            let root = state.lock().unwrap().root.clone();
            let file_path = root.join(p.trim_start_matches('/'));
            match fs::read(&file_path) {
                Ok(bytes) => {
                    let mime = if p.ends_with(".png") { "image/png" } else { "application/octet-stream" };
                    write_response(&mut stream, "200 OK", mime, &bytes);
                }
                Err(_) => write_response(&mut stream, "404 Not Found", "text/plain", b"asset not found"),
            }
        }
        ("GET", "/badges/users.json") => {
            let root = state.lock().unwrap().root.clone();
            match fs::read(root.join("badges").join("users.json")) {
                Ok(bytes) => write_response(&mut stream, "200 OK", "application/json; charset=utf-8", &bytes),
                Err(_) => write_response(&mut stream, "404 Not Found", "text/plain", b"users.json missing"),
            }
        }
        _ => write_response(&mut stream, "404 Not Found", "text/plain", b"Not Found"),
    }
}

fn query_param<'a>(query: &'a str, key: &str) -> Option<&'a str> {
    for pair in query.split('&') {
        let mut it = pair.splitn(2, '=');
        if it.next() == Some(key) {
            return it.next();
        }
    }
    None
}

fn write_response(stream: &mut TcpStream, status: &str, content_type: &str, body: &[u8]) {
    let header = format!(
        "HTTP/1.1 {status}\r\nContent-Type: {content_type}\r\nContent-Length: {}\r\nCache-Control: no-cache\r\nConnection: close\r\n\r\n",
        body.len()
    );
    let _ = stream.write_all(header.as_bytes());
    let _ = stream.write_all(body);
    let _ = stream.flush();
}
