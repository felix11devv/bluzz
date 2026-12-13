# Bluzz

**An iOS- and ColorOS-inspired Android launcher for Samsung One UI.**

Bluzz is a native Android home app built with Kotlin, Jetpack Compose and Material 3. Its visual direction combines layered gradients, translucent surfaces, rounded icon tiles and compact motion.

## Target device

- Samsung Galaxy A05s (SM-A057M)
- Android 15 / One UI 7 as the first device target
- Minimum Android version: 8.0 (API 26)
- Root is not required. KernelSU support is a separate, optional future module.

## Current implementation — 0.2.0

- HOME launcher registration and normal app-launcher entry point.
- Installed-app discovery through Android's package manager.
- iOS/ColorOS-inspired home layout with gradient backdrop, glass-like surfaces and date card.
- Favorites grid and dock.
- Searchable app library.
- Vertical app drawer or horizontal pages, configurable in settings.
- Configurable home grid density (3–5 columns).
- Long-press an app in the library to pin it to the home screen.
- App launch uses an icon-anchored clip-reveal request, with a normal launch fallback.
- Preferences are stored locally.
- Debug APK build runs in GitHub Actions and uploads an artifact.

## Build

Requirements:
- JDK 17
- Android SDK Platform 35
- Gradle 8.9 (pinned in CI)

Run from the repository root:

    gradle --no-daemon :bluzz-launcher:assembleDebug

APK output:

    bluzz-launcher/build/outputs/apk/debug/bluzz-launcher-debug.apk

The GitHub Actions workflow also builds the debug APK on pushes and pull requests to `main`. Download the `bluzz-debug-apk` artifact from a successful workflow run. CI installs Android Platform 35 and Build Tools 35.0.0 explicitly.

## Design and platform notes

- Material 3 provides accessible controls and a consistent component foundation; the launcher visual layer supplies the iOS/ColorOS-inspired styling.
- Translucent surfaces and gradients are implemented; the visual glass effect is not a system-wide blur.
- Android controls the destination app's own splash screen and first frame. Bluzz can request an icon-origin reveal, but cannot force every third-party app to reproduce ColorOS's exact system animation.
- The app has not yet been verified on a physical Galaxy A05s. A successful CI build is not the same as device validation.

## Planned work

| Area | Next step |
|---|---|
| Home customization | Drag-and-drop placement, folders and layout persistence |
| Widgets | Native Android AppWidgetHost integration |
| Gestures | Configurable swipe and double-tap actions |
| Motion | Tune opening/closing transitions on the A05s |
| KernelSU | Separate opt-in bridge, only for capabilities that genuinely need root |

## Safety and compatibility

Bluzz stays useful without root. It does not request root on startup, change SELinux, write to system partitions, or require a custom kernel. Do not modify boot or system partitions to test the launcher.

## Documentation

- [Architecture](docs/ARCHITECTURE.md)
- [Motion research](docs/RESEARCH.md)
- [Device compatibility](docs/COMPATIBILITY.md)
- [Contributing](CONTRIBUTING.md)
