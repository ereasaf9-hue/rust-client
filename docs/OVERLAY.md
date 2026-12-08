# The floating overlay

The overlay is Aether's signature feature: a small purple Aether button that floats above Minecraft
(or any other app), and a compact panel that opens when you tap it.

## Permission flow

1. Overlay is off by default. Turning it on in *Settings → Floating overlay* opens an explanation
   screen that states what the permission does, that the overlay draws *over* other apps without
   reading their contents, and that Android requires a persistent notification.
2. "Continue" launches `Settings.ACTION_MANAGE_OVERLAY_PERMISSION` for `com.aether.client`.
3. On return, `Settings.canDrawOverlays()` is checked. If it is still false the switch stays off and
   the screen explains how to grant it, plus a fallback: everything except the overlay keeps working.
4. Android 13+ additionally asks for `POST_NOTIFICATIONS`; declining it keeps the overlay working but
   the required notification is hidden by the system.

The service refuses to start without the permission — it never tries to draw anyway and never uses
accessibility or other workarounds.

## Windows

| Window | Type | Flags | Size |
|---|---|---|---|
| Button | `TYPE_APPLICATION_OVERLAY` | `NOT_FOCUSABLE` + `LAYOUT_IN_SCREEN` | `buttonSizeDp` (40–72 dp) |
| Panel scrim | `TYPE_APPLICATION_OVERLAY` | `NOT_FOCUSABLE` | full screen |
| Panel | `TYPE_APPLICATION_OVERLAY` | focusable (so the back key closes it) | 92% width, capped height |

All three live at `LAYOUT_IN_SCREEN` so the button can sit in the gesture-inset area. Because the
button window is not focusable and only covers its own bounds, Minecraft keeps receiving every touch
that does not land on the button. The panel exists only while it is open: its Compose tree, its
`Choreographer` subscription and its ticker are created in `openPanel()` and torn down in
`closePanel()`.

## Interaction model

* Tap the button → panel opens (scale + fade animation, 180 ms, respects "reduce motion").
* Tap the button again, tap the scrim, or press back → panel closes.
* Drag the button → it follows the finger with a 1:1 delta; a 6 dp slop distinguishes drag from tap.
  On release the position is clamped to the screen and stored as a 0..1 fraction of the usable area,
  so it survives rotation and resolution changes.
* Long-press the button → the button hides; it can be restored from the panel's *Settings* page or the
  app's overlay settings (which shows a "hidden" state and a restore button).
* Haptics are opt-in and use the lightest `HapticFeedbackConstants` available.

## Performance

* The button is a custom `View` drawing into a reused `Canvas`; it invalidates only when its pressed
  or dragging state changes, never on a timer.
* No polling anywhere: the panel's live values are driven by the same `StateFlow` the app uses, and
  the frame graph samples the overlay's own Choreographer only while the performance page is visible.
* When the panel is closed the service holds one window and a notification; CPU usage is effectively
  zero.
* `stopSelf()` is called when the user turns the overlay off; the notification is removed with it.

## Honesty about game integration

Android does not expose another app's rendering, input events or game state to a third-party overlay.
The panel therefore shows:

* **Real**: Aether's overlay controls (button size/opacity/position), HUD layout, profiles, language,
  CPS of taps on the CPS pad, Aether's own frame rate.
* **Unavailable**: Minecraft FPS, coordinates, health, armor, ping — marked with a short reason.

Nothing in the overlay pretends to read Minecraft's memory, and no input is injected into the game.

## Known limitations

* Some OEM skins (MIUI, ColorOS, One UI) kill background services aggressively; Aether asks for
  battery-optimisation exemption in *Diagnostics* when it detects the service being stopped.
* Split-screen and freeform windows are supported, but the button is clamped to the display bounds.
* The overlay cannot appear over the lock screen or over the system permission dialog itself.
