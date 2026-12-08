# Aether Client — Development Log

Living document, updated as phases complete. Repository: `ereasaf9-hue/aether-client`.

## Status

| Area | State |
|---|---|
| Rust core (config, HUD math, stats, i18n) | Done, 35 unit tests green, clippy clean |
| JNI bridge (stateful handles, JSON envelopes) | Done |
| Kotlin/Compose app (20 screens, design system) | In progress |
| Floating overlay (service, button, Compose panel) | Implemented, needs device test |
| Localization (tr/en JSON catalogs, tr/az detection) | Catalogs generated |
| GitHub Actions CI + signed releases | Pending |
| Release APK | Pending |

## Architectural decisions

- **No game injection.** Android forbids injecting code into another signed app's process, and the
  spec forbids bypassing sandboxing/DRM. Aether is therefore an honest companion app: it detects
  Minecraft, launches it through its launcher intent, shows a floating overlay, stores HUD layouts
  and profiles, and measures its *own* frame pacing plus system resources. Modules that would need
  game data (coordinates, armor, health, ping) are marked `UNAVAILABLE` with a reason string rather
  than faking values.
- **Rust owns** configuration (versioned schema, migration, atomic save, backup recovery, profiles),
  HUD layout math (clamp, snap, guides, layers), statistics (ring buffers for frame times and CPS),
  and locale resolution + string catalogs.
- **JNI discipline:** config/profile operations are one JSON call per user action; per-frame stats use
  a stateful `u64` handle and return primitives, so a 120 Hz loop never allocates or serializes.
- **Compose** for all app UI; the floating button is a plain `View` (zero allocation per frame), the
  panel is a ComposeView created only while open.
- **Config persistence** is debounced 250 ms on `Dispatchers.IO`; overlay service and activity share
  one `ConfigRepository` StateFlow, so there is no polling or broadcast sync.

## Known limitations (by design)

- Minecraft's internal FPS, coordinates, health, armor, ping and player heading are not readable
  from a third-party Android process; those modules show an explicit reason instead of a fake value.
- Touch sensitivity, hotbar and crosshair settings are stored in Aether profiles but cannot be
  applied to the game process.
- The overlay requires `SYSTEM_ALERT_WINDOW`; without it the UI explains the limitation.
- Microsoft/Xbox sign-in is not implemented; no passwords are collected.

## Build

```sh
./scripts/build-rust.sh          # cross-compiles arm64-v8a
cd android && ./gradlew assembleDebug
```
