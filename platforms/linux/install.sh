#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
PREFIX="${HOME}/.local"
DATA_DIR="${PREFIX}/share/glasgram"
mkdir -p "${PREFIX}/bin" "${DATA_DIR}" "${PREFIX}/share/applications" "${PREFIX}/share/icons/hicolor/512x512/apps"

echo "[1/4] Building Glasgram release binaries (Linux)..."
cargo build --release --manifest-path "${ROOT}/Cargo.toml"

echo "[2/4] Installing binaries and Glasgram Aero Blue icon..."
cp "${ROOT}/target/release/glasgram-server" "${PREFIX}/bin/"
cp "${ROOT}/target/release/glasgram-cli" "${PREFIX}/bin/"
cp "${ROOT}/assets/icons/frutiger_aero/aero_blue.png" "${PREFIX}/share/icons/hicolor/512x512/apps/glasgram.png"

echo "[3/4] Installing UI, assets, badges, and plugins to ${DATA_DIR}..."
rm -rf "${DATA_DIR}/ui" "${DATA_DIR}/assets" "${DATA_DIR}/badges" "${DATA_DIR}/plugins"
cp -R "${ROOT}/ui" "${ROOT}/assets" "${ROOT}/badges" "${ROOT}/plugins" "${DATA_DIR}/"

echo "[4/4] Installing desktop entry..."
sed "s|^Exec=.*|Exec=${PREFIX}/bin/glasgram-server --open|" \
  "${ROOT}/platforms/linux/glasgram.desktop" > "${PREFIX}/share/applications/glasgram.desktop"

echo "Done! Run 'glasgram-server --open' or launch Glasgram from your app menu."
