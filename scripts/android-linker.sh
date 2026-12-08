#!/bin/sh
# Links aarch64-linux-android artifacts with Rust's bundled LLD.
# The NDK only ships x86_64 host binaries; this build machine is aarch64, so the
# host-side clang driver cannot run. LLD links the same output given the NDK
# sysroot stub libraries, which are architecture-correct ELF files.
# rustc invokes us as "-flavor gnu <ld args>"; lld requires -flavor to come first,
# so pass the arguments through untouched and only append search paths.
set -eu
NDK="${ANDROID_NDK_HOME:-$HOME/android-sdk/ndk/27.0.12077973}"
API="${AETHER_ANDROID_API:-30}"
LLVM="$NDK/toolchains/llvm/prebuilt/linux-x86_64"
SYSROOT="$LLVM/sysroot"
HOST="$(rustc -vV | sed -n 's/^host: //p')"
LLD="$(rustc --print sysroot)/lib/rustlib/$HOST/bin/rust-lld"
exec "$LLD" "$@" \
    -L"$SYSROOT/usr/lib/aarch64-linux-android/$API" \
    -L"$SYSROOT/usr/lib/aarch64-linux-android" \
    -L"$LLVM/lib/clang/18/lib/linux/aarch64"
