# Bluzz architecture

Bluzz is an alternative Android launcher with an optional privileged-integration layer. The launcher must remain functional when no root manager is installed.

## Modules

### bluzz-launcher

The Android application and default-home entry point.

Responsibilities:
- Register an Android HOME activity.
- Discover launchable activities using public package-manager APIs.
- Render the home/app-drawer experience.
- Launch selected apps with a source-anchored reveal transition.
- Provide a stable, non-root baseline.

Current implementation: Kotlin, Jetpack Compose, AndroidX Activity.

### bluzz-motion

Shared motion tokens, easing curves, duration policies, and animation helpers. Keep the motion model independent from launcher UI code where practical.

### bluzz-settings

User preferences such as drawer layout, icon grid, animation intensity, and blur/translucency level.

### bluzz-widgets

Android AppWidgetHost integration. Widget binding and configuration should use platform-supported flows.

### bluzz-root-bridge (planned)

An isolated optional adapter for KernelSU availability and explicitly user-approved privileged actions.

Security rules:
- Never invoke su during app startup.
- Never request root just to detect whether the manager exists.
- Request privileged access only after a user-initiated action that explains why it is needed.
- Keep privileged commands narrowly scoped and validate every argument.
- Do not change SELinux mode, mount system partitions writable, or modify boot-critical files.
- The app drawer, settings, and core launcher must continue working if root is unavailable or denied.

### bluzz-platform (planned)

Capability checks and compatibility reporting. Device model, Android release, API level, and vendor build must be recorded separately from optional root status.

## App-opening motion

The initial prototype uses Android's public ActivityOptions.makeClipRevealAnimation API with the tapped icon view as the transition origin.

This is a starting point, not a reproduction of ColorOS internals. The system and destination app control parts of the launch lifecycle. Bluzz can request a transition from its source view, but cannot guarantee control over every app window, OEM animation, or frame rendered by the destination.

## Current implementation

- HOME and launcher intent filters are registered.
- Launchable activities are queried through PackageManager.
- A simple searchable four-column app grid is rendered with Compose.
- Tapping an icon requests a clip-reveal launch transition.
- No root command, system modification, widget host, persistent home-screen layout, or settings screen is implemented yet.

## Development phases

1. **Foundation:** buildable Android project, HOME registration, app discovery and launch.
2. **Motion:** reusable motion engine, transition states, reduced-motion behavior, and performance tests.
3. **Home experience:** dock, folders, gestures, persistent placement, and configurable grid.
4. **Widgets and settings:** Android widget hosting and customization.
5. **Optional root bridge:** KernelSU detection and narrowly scoped opt-in features, only after threat modeling and device compatibility review.
