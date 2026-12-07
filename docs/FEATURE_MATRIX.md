# DuyKhai Cover Launcher — Feature Matrix

This project is an independent implementation. It does not patch, redistribute, or remove licensing from CoverLauncher Pro, and it does not reuse its proprietary code, assets, or activation logic.

## Target devices
- Samsung Galaxy Z Flip 5
- Samsung Galaxy Z Flip 6
- One UI 7 / 8 / 9 are validation targets; support is reported per device/firmware after physical testing.

## Functional scope

| Area | Planned capability | Dependencies / limits |
|---|---|---|
| Cover launcher | App grid, app drawer, favorites, pin/reorder/hide apps, search | Cover-display routing is Samsung-controlled; validate on hardware |
| Cover service | Detect display changes, start/stop cover UI, lifecycle handling | Public Android display APIs; vendor-specific behavior may vary |
| Widgets | Clock, calendar, battery, weather placeholder, media, user shortcuts | Each widget needs its own implementation; weather needs a data provider |
| Quick controls | Brightness, volume, Wi-Fi/Bluetooth settings entry points, flashlight where supported | Some toggles are restricted to system apps or privileged permissions |
| Notifications | Notification list, open associated app, dismiss where permitted | Requires user-enabled Notification Listener access |
| Media | Playback metadata and transport controls | Requires notification/media-session access |
| Touch / input | Cover interaction, gestures, optional touchpad/remote input | External input and ADB streaming are separate features; no hidden input capture |
| Display tools | Read display size/density/refresh modes; offer safe guided configuration | Applying global size/density may require ADB/Shizuku/root and can make UI unusable |
| FPS / refresh | Read supported display modes and current mode where Android exposes them | App cannot force unsupported refresh modes or bypass vendor policy |
| Screen mirroring | User-consented MediaProjection capture and display | Requires explicit system consent; protected content remains unavailable |
| Multi-window | Launch intents and supported freeform behavior | Freeform support is firmware/window-manager dependent |
| Assistant bubble | Optional movable shortcut bubble | Accessibility/overlay permissions must be explicit and user-controlled |
| Setup | Permission dashboard for Accessibility, notifications, MediaProjection, Shizuku/ADB | No silent permission grants; explain each permission before opening settings |

## Delivery milestones

1. **Foundation:** stable cover launcher, app discovery, favorites, settings and display diagnostics.
2. **Cover lifecycle:** cover-display detection, navigation, app launch routing and device/firmware diagnostics.
3. **Widgets and notifications:** clock/calendar/media/notification surfaces.
4. **System tools:** display mode diagnostics and optional ADB/Shizuku bridge for documented operations.
5. **Advanced features:** consent-based screen mirroring, touch/remote input, quick controls and assistant bubble.
6. **Validation:** test matrix for Flip 5 and Flip 6 on each available One UI version; publish only verified APKs.

## Acceptance rule
A feature is not marked complete merely because its screen exists. It must have working behavior, clear permission handling, error reporting, and device/firmware validation. Features blocked by Samsung or Android policy must be labelled unsupported or limited rather than advertised as working.
