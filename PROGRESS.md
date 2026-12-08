# Aether Client — Development Log

Living document, updated as phases complete. Repository: `ereasaf9-hue/aether-client`.

## Status

| Area | State |
|---|---|
| Rust core (config, HUD math, stats, i18n) | Done — 38 unit tests, clippy clean, rustfmt clean |
| JNI bridge (JSON envelopes, stateful handles) | Done — 4 contract tests (snake_case keys, envelopes) |
| Kotlin/Compose app (20 screens, design system) | Done — compiles, 37 JVM tests |
| Floating overlay (service, button, Compose panel) | Implemented — needs on-device verification |
| Localization (tr/en catalogs, tr/az detection) | Done — 519 keys, parity + placeholder checks in CI |
| Debug APK | Builds (58 MB, unminified) |
| Release APK (R8) | Builds and signs — 3.3 MB |
| GitHub Actions CI + signed releases | Written, awaiting first run |
| Release v1.0.0 | Pending |

## Build and test results

```
rust:    cargo test --workspace                  42 passed
         cargo clippy --workspace --all-targets  clean (-D warnings)
         cargo fmt --check                       clean
android: ./gradlew testDebugUnitTest             37 passed
         ./gradlew assembleDebug                  app-debug.apk
         ./gradlew assembleRelease                app-release.apk, 3.29 MB, signed
native:  libaether.so 501 KiB (budget 4 MiB)
i18n:    519 keys in tr and en, identical sets
```

## Architectural decisions

- **No game injection.** Android forbids injecting code into another signed app's process, and the
  brief forbids bypassing sandboxing/DRM. Aether is an honest companion: it detects Minecraft, launches
  it through its launcher intent, shows a floating overlay, stores HUD layouts and profiles, and
  measures its *own* frame pacing plus system resources. Modules needing game data are `UNAVAILABLE`
  with a reason instead of fake values.
- **Rust owns** configuration (versioned schema, migration, atomic save, backup recovery, profiles),
  HUD layout math (clamp, snap, guides, layers), statistics (ring buffers for frame times and CPS) and
  locale resolution + string catalog merging.
- **JNI discipline:** config/profile operations are one JSON call per user action; per-frame stats use
  a stateful `u64` handle and return primitives, so a 120 Hz loop never allocates or serializes.
- **Kotlin mirrors Rust** with `JsonNamingStrategy.SnakeCase`; a Rust-side test asserts every snapshot
  key is snake_case, because a camelCase key would silently fall back to a Kotlin default.
- **Compose** for all app UI; the floating button is a plain `View` (zero allocation per frame), the
  panel is a ComposeView created only while open.
- **Config persistence** is debounced 250 ms on `Dispatchers.IO`; overlay service and activity share one
  `ConfigRepository` StateFlow, so there is no polling or broadcast sync.
- **Cross-compilation** uses Rust's bundled LLD with the NDK sysroot instead of the NDK clang driver,
  because the NDK ships x86_64 host binaries only and this build machine is arm64.

## Bugs found by tests (fixed)

- `nativeVersion` returned a bare payload while Kotlin expected an envelope — every version read failed.
- Frame/CPS snapshots used camelCase keys while Kotlin decodes snake_case — jank ratio, p99 and
  average frame time silently read as 0.
- `min_fps` returned the *maximum* instantaneous frame rate.
- The CPS window used saturating subtraction, so taps at the start of a session were dropped.
- Deleting the active profile left the app pointing at a missing file.
- `saveProfile` decoding expected a string but received `{"name": ...}`.
- Exporting right after an edit exported the stale on-disk configuration.
- Turkish catalog was used alone, so any missing translation rendered as a raw key.

## Known limitations (by design)

- Minecraft's internal FPS, coordinates, health, armor, ping and player heading are not readable from
  a third-party Android process; those modules show an explicit reason instead of a fake value.
- Touch sensitivity, hotbar and crosshair settings are stored in Aether profiles but cannot be applied
  to the game process.
- The overlay requires `SYSTEM_ALERT_WINDOW`; without it the UI explains the limitation.
- Microsoft/Xbox sign-in is not implemented; no passwords are collected.
- No emulator was available in the build environment (no KVM, no arm64 emulator package), so runtime
  behaviour on a device is verified by the user's first install rather than by an automated UI test.

## Build

```sh
./scripts/build-rust.sh          # cross-compiles arm64-v8a
cd android && ./gradlew assembleDebug
```

## Release v1.0.0

- Published: https://github.com/ereasaf9-hue/aether-client/releases/tag/v1.0.0
- Asset: `Aether-Client-arm64-v8a.apk` (3,286,145 bytes, versionCode 4, versionName 1.0.0, minSdk 30,
  targetSdk 35, ABI arm64-v8a), SHA-256
  `c02ba9690b196e6db8a06cb0b70eb61a5083d9acb140b807fc60ab8f04b900c1`, plus `.sha256` file.
- Signed with the Aether release key (`CN=Aether Client, O=Aether, C=TR`, certificate SHA-256
  `b31bb745864baa85776f707dbf74959fae503b738dfc7ed60aad1fe2ebb9bd0a`); `apksigner verify` passes.
- Verified APK contents: `classes.dex`, `lib/arm64-v8a/libaether.so` (501 KiB), overlay permissions
  (`SYSTEM_ALERT_WINDOW`, `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE`), launcher activity
  `com.aether.client.MainActivity`.
- CI runs are queued behind the GitHub Actions backlog from the 7 Dec incident; the release workflow
  detects the missing signing secrets and skips publishing instead of producing an unsigned APK.
- CI diagnosis (2026-12-08 04:20 UTC): both workflows stay `queued` for 30+ minutes with job labels
  `ubuntu-latest` and no assigned runner, while GitHub's status page reports Actions operational. The
  account (created 2026-11-22) is not being granted hosted runners — this is an account-side
  restriction (new-account review / billing), not a workflow defect. Workflows remain valid and will
  run unchanged once GitHub provisions runners; `v1.0.0` was therefore published from the locally
  signed, verified APK.
