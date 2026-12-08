# Aether Client — Privacy Policy

Last updated: 2026-12-08

Aether Client is a local-first Android companion app. This document describes exactly what it stores,
what leaves the device, and what it never does.

## Data stored on your device

| Data | Location | Purpose | Leaves device? |
|---|---|---|---|
| Settings, HUD layout, module settings, overlay position | App-private storage (`config.json`, `profiles/*.json`) | Restore your setup | No |
| Backups of the previous configuration | App-private storage (`config.backup.json`) | Recover from a corrupt write | No |
| Nothing else | — | — | — |

There are no accounts, no sign-in, no advertising identifiers, no analytics SDK and no crash-reporting
SDK. The app does not request contacts, location, storage, camera, microphone or usage-access
permissions.

## Network access

Aether requests the `INTERNET` permission for one feature: the update check in *Settings → Update
center*. When you tap it, the app sends a single HTTPS GET request to
`https://api.github.com/repos/ereasaf9-hue/aether-client/releases/latest` and reads the version, notes
and download link. GitHub receives your IP address as part of any HTTPS request. No device identifier
or settings are sent. If you never open the update center, the app makes no network requests.

Downloading an update opens the link in your browser; the browser's own privacy policy applies.

## Permissions and why they are needed

| Permission | Why |
|---|---|
| `SYSTEM_ALERT_WINDOW` | Draw the floating Aether button and panel. Requested only when you enable the overlay, with an explanation screen. |
| `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE` | Keep the overlay alive while you play; Android requires a visible notification. |
| `POST_NOTIFICATIONS` | Show that required notification on Android 13+. |
| `VIBRATE` | Optional haptic feedback. |
| `INTERNET`, `ACCESS_NETWORK_STATE` | Update check only. |

## Package visibility

The manifest declares a single `<queries>` entry for `com.mojang.minecraftpe`, used to detect whether
Minecraft is installed and to launch it through its public launcher intent. Aether does not enumerate
your installed apps and cannot read Minecraft's data directory.

## Children

Aether does not knowingly collect any personal data from anyone, including children.

## Changes

Material changes will be published in this repository before a release that implements them.

## Contact

Open an issue at `https://github.com/ereasaf9-hue/aether-client/issues`.
