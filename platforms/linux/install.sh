#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
PREFIX="${HOME}/.local"
mkdir -p "${PREFIX}/bin" "${PREFIX}/share/applications" "${PREFIX}/share/icons/hicolor/512x512/apps"

echo "[1/3] Building Glasgram release binaries (Linux)..."
cargo build --release --manifest-path "${ROOT}/Cargo.toml"

echo "[2/3] Installing binaries and Glasgram Aero Blue icon..."
cp "${ROOT}/target/release/glasgram-server" "${PREFIX}/bin/"
cp "${ROOT}/target/release/glasgram-cli" "${PREFIX}/bin/"
cp "${ROOT}/assets/icons/frutiger_aero/aero_blue.png" "${PREFIX}/share/icons/hicolor/512x512/apps/glasgram.png"

echo "[3/3] Installing desktop entry..."
cp "${ROOT}/platforms/linux/glasgram.desktop" "${PREFIX}/share/applications/glasgram.desktop"

echo "Done! Run 'glasgram-server' and open http://127.0.0.1:8787 (or launch Glasgram from your app menu)."
