# Glasgram Desktop (Linux, Windows, macOS)

Glasgram runs natively on **Linux**, **Windows**, and **macOS** directly from the pure-Rust workspace (zero external crate dependencies!):

```bash
# Build all crates (core static/dynamic lib + server + CLI)
cargo build --release

# Start the PC & iPhone glass interface
./target/release/glasgram-server
# Open http://127.0.0.1:8787 in any browser or WebView
```

On **Linux**, you can also install Glasgram into `~/.local/bin` with the vivid Frutiger Aero Blue icon and app-menu launcher:

```bash
bash platforms/linux/install.sh
```
