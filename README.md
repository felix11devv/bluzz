# Bluzz

**A ColorOS-inspired Android launcher prototype for Samsung One UI.**

Bluzz is an alternative home-screen app focused on expressive app-opening motion, a clean translucent interface, and practical customization. It is designed to work without root; optional KernelSU integration is a separate future capability.

## Initial target

- **Device:** Samsung Galaxy A05s (SM-A057M)
- **Software reference:** Android 15 / One UI 7.0
- **First deliverable:** native Android launcher foundation
- **UI:** Kotlin + Jetpack Compose
- **Root:** optional; KernelSU is the first planned integration target

## Current status

**Prototype 0.1.0 — launcher foundation**

The bluzz-launcher module currently provides:
- Android HOME intent registration, so Android can offer Bluzz as a home app.
- Discovery of launchable apps through PackageManager.
- A searchable four-column app drawer.
- A dark, gradient-based visual foundation.
- An app-opening clip-reveal transition anchored to the selected icon.

This is an early source prototype. It has **not yet been built, installed, or tested on a physical Galaxy A05s**. It is not a finished daily-use launcher.

## Build

Requirements:
- JDK 17
- Android SDK with API 35
- Gradle 8.11.1 or compatible

From the repository root, run:

    gradle :bluzz-launcher:assembleDebug

The debug APK is generated at:

    bluzz-launcher/build/outputs/apk/debug/bluzz-launcher-debug.apk

## Planned modules

| Area | Responsibility | Status |
|---|---|---|
| bluzz-launcher | Home activity, app drawer, app launching | Foundation added |
| bluzz-motion | Reusable motion tokens and curves | Research/prototype |
| bluzz-settings | Preferences and customization | Planned |
| bluzz-widgets | Android widget hosting | Planned |
| bluzz-root-bridge | Explicit, optional KernelSU integration | Planned; no root commands implemented |
| bluzz-platform | Device capability and compatibility checks | Planned |

## Design principles

1. The launcher must remain useful without root.
2. Root access is never requested automatically.
3. Prefer Android public APIs over hidden APIs and framework patches.
4. Keep animation work lightweight and measure frame pacing on real hardware.
5. Respect reduced-motion and system animation settings.
6. Keep device-specific behavior isolated and reversible.

## Compatibility and safety

Bluzz is experimental. No compatibility with system-level modifications is claimed. The Galaxy A05s is the first documented test target, not a guarantee that every feature works on it.

The optional KernelSU integration is not part of the current launcher prototype. Do not install a custom kernel or modify boot/system partitions to test this app.

## Documentation

- [Architecture](docs/ARCHITECTURE.md)
- [Motion research](docs/RESEARCH.md)
- [Device compatibility](docs/COMPATIBILITY.md)
- [Contributing](CONTRIBUTING.md)

## License

See the repository's [LICENSE](LICENSE) file.
