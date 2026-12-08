#!/usr/bin/env bash
# Cross-compiles the Aether Rust core for Android arm64-v8a.
#
# Environment:
#   ANDROID_NDK_HOME  optional; auto-detected from ANDROID_SDK_ROOT / ANDROID_HOME
#   AETHER_ABI        default arm64-v8a
#
# Linking goes through scripts/android-linker.sh, which drives Rust's bundled LLD
# against the NDK sysroot. The linker path is exported here rather than checked
# into Cargo config so hosted runners and local clones use their own checkout path.
# This works on any host
# architecture (the NDK itself only ships x86_64 host binaries, which cannot run
# on an arm64 build machine).
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
ABI="${AETHER_ABI:-arm64-v8a}"
OUT="$ROOT/android/app/src/main/jniLibs"

if [[ "$ABI" != "arm64-v8a" ]]; then
  echo "error: only arm64-v8a is supported (AETHER_ABI=$ABI)" >&2
  exit 1
fi

if [[ -z "${ANDROID_NDK_HOME:-}" ]]; then
  SDK="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-$HOME/android-sdk}}"
  if [[ -d "$SDK/ndk/27.0.12077973" ]]; then
    export ANDROID_NDK_HOME="$SDK/ndk/27.0.12077973"
  else
    export ANDROID_NDK_HOME="$(ls -d "$SDK"/ndk/* 2>/dev/null | sort -V | tail -1)"
  fi
fi

if [[ ! -d "${ANDROID_NDK_HOME:-/nonexistent}" ]]; then
  echo "error: Android NDK not found. Set ANDROID_NDK_HOME." >&2
  exit 1
fi

if ! rustup target list --installed | grep -qx aarch64-linux-android; then
  rustup target add aarch64-linux-android
fi

export CARGO_TARGET_AARCH64_LINUX_ANDROID_LINKER="$ROOT/scripts/android-linker.sh"

mkdir -p "$OUT/arm64-v8a"
echo "== building aether ($ABI) =="
cd "$ROOT/rust"
cargo build --release --target aarch64-linux-android --package aether-jni
cp -f target/aarch64-linux-android/release/libaether.so "$OUT/arm64-v8a/libaether.so"

SO="$OUT/arm64-v8a/libaether.so"
if [[ ! -f "$SO" ]]; then
  echo "error: expected $SO was not produced" >&2
  exit 1
fi

SIZE=$(stat -c%s "$SO")
echo "== libaether.so: $((SIZE / 1024)) KiB =="
if (( SIZE > 4 * 1024 * 1024 )); then
  echo "error: native library exceeds the 4 MiB performance budget" >&2
  exit 1
fi
