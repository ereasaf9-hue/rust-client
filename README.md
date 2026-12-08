# Aether Client

A premium companion app for Minecraft Bedrock on Android 11+, written in Rust (core) and Kotlin/Compose
(UI). Aether manages HUD layouts, profiles, statistics, controller-style settings and a floating in-game
panel — and is deliberately honest about what a third-party Android app can and cannot do.

## Install

Download `Aether-Client-arm64-v8a.apk` from the [latest release](../../releases/latest), verify the
checksum, and install it. Android will ask you to allow installation from the browser or file manager
you used; Aether itself never asks for Microsoft credentials and contains no game files.

```sh
sha256sum -c Aether-Client-arm64-v8a.apk.sha256
adb install Aether-Client-arm64-v8a.apk
```

Requirements: Android 11 (API 30) or newer, arm64-v8a, ~5 MB free space. Minecraft Bedrock 1.26.60+
is the compatibility target (the version is detected, never modified).

## What it does

| Area | Behaviour |
|---|---|
| Floating overlay | Draggable, resizable purple Aether button over any app (including Minecraft) that opens a Compose panel with Home, HUD, CPS, FPS, Gyroscope, Hotbar, Modules and Settings. Position, size and opacity persist. |
| HUD editor | Drag, snap to grid, alignment guides, layering, per-element scale/opacity/text size, preview on a reference canvas, save/load. |
| Performance | Aether's own frame pacing (Choreographer), system CPU/thermal/battery readings, CPS test, Balanced / Performance / Battery Saver / Custom modes. |
| Profiles | Unlimited named profiles, instant activation, JSON import/export through the system file picker. |
| Modules | 40 modules with real settings; each is labelled ACTIVE, PREVIEW or UNAVAILABLE with the reason. |
| Language | Turkish and English, auto-detected (`tr`, `az` → Turkish) with an instant manual override. |

### What it cannot do (by design)

Android isolates apps from each other. Aether cannot read Minecraft's internal FPS, coordinates, health,
armor, ping or player rotation, and it does not inject code, modify the game package or bypass Play
Integrity. Modules that would need that data say so instead of showing invented numbers. The overlay
works *over* the game as a normal `TYPE_APPLICATION_OVERLAY` window; it does not hook the renderer.

## Architecture

```
rust/aether-core      config schema + migration + atomic save/backup, HUD math, statistics, i18n
rust/aether-jni       JSON envelopes, stateful handles for per-frame statistics
android/app           Compose UI (20 screens), overlay service, ViewModel, repositories
scripts/              cross-compilation and checks
```

* The Rust core owns all persistent state. Kotlin never parses config files itself.
* JNI calls are coarse: one JSON call per user action; per-frame statistics use a `u64` handle and
  return primitives, so a 120 Hz loop allocates nothing.
* Compose for app UI; the floating button is a plain `View` with a Canvas that redraws only on state
  change, and the panel's Compose tree exists only while the panel is open.
* Configuration is debounced 250 ms on `Dispatchers.IO`; the service and activity share one
  `StateFlow`, so there is no polling and no broadcast sync.

## Build

```sh
./scripts/build-rust.sh            # arm64-v8a -> android/app/src/main/jniLibs
cd android && ./gradlew assembleDebug
```

The Rust build uses Rust's bundled LLD against the NDK sysroot (`scripts/android-linker.sh`), so it
works on x86_64 CI runners and arm64 machines alike. Signing reads `android/keystore.properties`
(git-ignored) or `AETHER_KEYSTORE_FILE`, `AETHER_KEYSTORE_PASSWORD`, `AETHER_KEY_ALIAS`,
`AETHER_KEY_PASSWORD` environment variables.

## Test

```sh
cd rust && cargo test --workspace && cargo clippy --workspace --all-targets -- -D warnings
cd android && ./gradlew testDebugUnitTest
python3 tools/check_i18n.py
```

The JVM tests load the *real* Rust library through JNI (built for the host by the `cargoBuildHost`
task), so serialization drift between Kotlin and Rust fails the build.

## Releases

Pushing a tag `v*` triggers `.github/workflows/release.yml`: tests, clippy, signed release build,
signature verification (the debug key is rejected), SHA-256 checksum and a GitHub Release with
`Aether-Client-arm64-v8a.apk`.

## Privacy

Aether stores settings locally, sends nothing to a server and has no analytics. The only network call
is the update check, which asks the public GitHub API for the latest release of this repository when
you tap "Check for updates". See [docs/PRIVACY.md](docs/PRIVACY.md).

## Credits

Manrope typeface by Mikhail Sharanda, SIL Open Font License 1.1 (`android/app/src/main/res/font`).
Minecraft is a trademark of Mojang/Microsoft; Aether is an unofficial companion app and is not
affiliated with Mojang or Microsoft.
