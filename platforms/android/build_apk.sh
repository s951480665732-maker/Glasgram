#!/usr/bin/env bash
# Build standalone pure-Glasgram Android APK (zero upstream forks, zero Maven/Gradle downloads).
# Uses Android SDK build-tools (aapt2, d8, zipalign, apksigner), javac, and optionally NDK + Rust.
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
AND_DIR="${ROOT}/platforms/android"
OUT_DIR="${1:-${ROOT}/dist/glasgram-android-apk}"
BUILD_DIR="$(mktemp -d)"
trap 'rm -rf "${BUILD_DIR}"' EXIT

ANDROID_SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-/opt/android-sdk}}"
PLATFORM_DIR="$(find "${ANDROID_SDK}/platforms" -mindepth 1 -maxdepth 1 -type d -name "android-*" | sort -V | tail -n 1)"
BT_DIR="$(find "${ANDROID_SDK}/build-tools" -mindepth 1 -maxdepth 1 -type d | sort -V | tail -n 1)"
ANDROID_JAR="${PLATFORM_DIR}/android.jar"

echo "Using ANDROID_JAR=${ANDROID_JAR}"
echo "Using BUILD_TOOLS=${BT_DIR}"

mkdir -p "${OUT_DIR}" "${BUILD_DIR}/res/drawable-nodpi" "${BUILD_DIR}/res/values" \
         "${BUILD_DIR}/classes" "${BUILD_DIR}/gen" "${BUILD_DIR}/dex" \
         "${BUILD_DIR}/assets" "${BUILD_DIR}/lib/arm64-v8a"

# 1. Stage resources (17 icons + strings)
cp "${AND_DIR}/res/values/strings.xml" "${BUILD_DIR}/res/values/"
for png in \
  "${ROOT}/assets/icons/telegram/tg_classic.png" \
  "${ROOT}/assets/icons/frutiger_aero/"*.png \
  "${ROOT}/assets/icons/liquid_glass_3/"*.png \
  "${ROOT}/assets/icons/material_3/"*.png; do
  stem="$(basename "${png}" .png)"
  cp "${png}" "${BUILD_DIR}/res/drawable-nodpi/glasgram_icon_${stem}.png"
done

# 2. Compile & link resources with aapt2
"${BT_DIR}/aapt2" compile --dir "${BUILD_DIR}/res" -o "${BUILD_DIR}/res_compiled.zip"
"${BT_DIR}/aapt2" link \
  -I "${ANDROID_JAR}" \
  --manifest "${AND_DIR}/AndroidManifest.xml" \
  --java "${BUILD_DIR}/gen" \
  -o "${BUILD_DIR}/unsigned.apk" \
  "${BUILD_DIR}/res_compiled.zip" \
  --auto-add-overlay

# 3. Compile Java sources
javac -source 11 -target 11 \
  -cp "${ANDROID_JAR}" \
  -d "${BUILD_DIR}/classes" \
  $(find "${AND_DIR}/src" "${BUILD_DIR}/gen" -name "*.java")

# 4. Dex bytecode with d8
"${BT_DIR}/d8" --min-api 24 --lib "${ANDROID_JAR}" --output "${BUILD_DIR}/dex" \
  $(find "${BUILD_DIR}/classes" -name "*.class")

# 5. Stage web UI & assets inside APK assets/
cp -R "${ROOT}/ui" "${ROOT}/assets" "${ROOT}/badges" "${ROOT}/plugins" "${BUILD_DIR}/assets/"

# 6. Optionally bundle Rust core + JNI shim (arm64-v8a) when prebuilt or NDK is available
PREBUILT_CORE="${GLASGRAM_ANDROID_CORE_SO:-}"
NDK_DIR="${ANDROID_NDK_LATEST_HOME:-${ANDROID_NDK_HOME:-}}"
if [ -z "${NDK_DIR}" ] && [ -d "${ANDROID_SDK}/ndk" ]; then
  NDK_DIR="$(find "${ANDROID_SDK}/ndk" -mindepth 1 -maxdepth 1 -type d | sort -V | tail -n 1 || true)"
fi

if [ -n "${PREBUILT_CORE}" ] && [ -f "${PREBUILT_CORE}" ]; then
  cp "${PREBUILT_CORE}" "${BUILD_DIR}/lib/arm64-v8a/libglasgram_core.so"
elif [ -n "${NDK_DIR}" ] && [ -d "${NDK_DIR}" ] && rustup target list --installed | grep -qx "aarch64-linux-android"; then
  CLANG="$(find "${NDK_DIR}/toolchains/llvm/prebuilt/linux-x86_64/bin" -name "aarch64-linux-android*-clang" | sort -V | tail -n 1)"
  CARGO_TARGET_AARCH64_LINUX_ANDROID_LINKER="${CLANG}" \
    cargo build --manifest-path "${ROOT}/Cargo.toml" -p glasgram-core --target aarch64-linux-android --release
  cp "${ROOT}/target/aarch64-linux-android/release/libglasgram_core.so" "${BUILD_DIR}/lib/arm64-v8a/"
fi

if [ -f "${BUILD_DIR}/lib/arm64-v8a/libglasgram_core.so" ] && [ -n "${NDK_DIR}" ] && [ -d "${NDK_DIR}" ]; then
  CLANG="$(find "${NDK_DIR}/toolchains/llvm/prebuilt/linux-x86_64/bin" -name "aarch64-linux-android*-clang" | sort -V | tail -n 1)"
  "${CLANG}" -shared -fPIC -O2 \
    -Wl,-soname,libglasgram_jni.so \
    "${AND_DIR}/jni/glasgram_jni.c" \
    -L"${BUILD_DIR}/lib/arm64-v8a" -lglasgram_core \
    -o "${BUILD_DIR}/lib/arm64-v8a/libglasgram_jni.so"
  echo "[ok] Bundled Rust libglasgram_core.so + libglasgram_jni.so (arm64-v8a)"
else
  echo "[note] NDK/Rust arm64-v8a not present — building pure Java/UI APK without native .so"
fi

# 7. Package classes.dex, assets/, and lib/ into unsigned APK
python3 - <<PY
import zipfile
from pathlib import Path

apk_path = Path("${BUILD_DIR}/unsigned.apk")
dex_dir = Path("${BUILD_DIR}/dex")
assets_dir = Path("${BUILD_DIR}/assets")
lib_dir = Path("${BUILD_DIR}/lib")

with zipfile.ZipFile(apk_path, "a", compression=zipfile.ZIP_DEFLATED) as zf:
    for f in sorted(dex_dir.glob("*.dex")):
        zf.write(f, f.name)
    for f in sorted(assets_dir.rglob("*")):
        if f.is_file():
            zf.write(f, f"assets/{f.relative_to(assets_dir).as_posix()}")
    for f in sorted(lib_dir.rglob("*.so")):
        if f.is_file():
            # Store uncompressed so Android can load directly with page alignment
            zf.write(f, f"lib/{f.relative_to(lib_dir).as_posix()}", compress_type=zipfile.ZIP_STORED)
PY

# 8. Align and sign APK
"${BT_DIR}/zipalign" -f -p 4 "${BUILD_DIR}/unsigned.apk" "${BUILD_DIR}/aligned.apk"

KEYSTORE="${GLASGRAM_KEYSTORE:-${BUILD_DIR}/debug.keystore}"
KS_PASS="${GLASGRAM_KEYSTORE_PASS:-glasgram_dev}"
KEY_ALIAS="${GLASGRAM_KEY_ALIAS:-glasgram}"
KEY_PASS="${GLASGRAM_KEY_PASS:-glasgram_dev}"

if [ ! -f "${KEYSTORE}" ]; then
  keytool -genkeypair -noprompt \
    -keystore "${KEYSTORE}" \
    -alias "${KEY_ALIAS}" \
    -keyalg RSA -keysize 2048 -validity 10000 \
    -storepass "${KS_PASS}" -keypass "${KEY_PASS}" \
    -dname "CN=Glasgram, O=Glasgram, C=UA"
fi

FINAL_APK="${OUT_DIR}/Glasgram-standalone-arm64.apk"
"${BT_DIR}/apksigner" sign \
  --ks "${KEYSTORE}" \
  --ks-key-alias "${KEY_ALIAS}" \
  --ks-pass "pass:${KS_PASS}" \
  --key-pass "pass:${KEY_PASS}" \
  --out "${FINAL_APK}" \
  "${BUILD_DIR}/aligned.apk"

"${BT_DIR}/apksigner" verify "${FINAL_APK}"
ls -lh "${FINAL_APK}"
echo "[ok] Built standalone APK: ${FINAL_APK}"
