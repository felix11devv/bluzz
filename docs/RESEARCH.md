# Bluzz research notes

## Product direction

Bluzz is an alternative launcher, not a SystemUI replacement. Its visual direction is inspired by the broad design language of ColorOS: smooth transitions, soft gradients, restrained translucency, and clear hierarchy. It should retain its own identity and avoid copying proprietary assets or claiming to reproduce private OEM implementation details.

## App-opening transition

The user-requested sequence is:
1. The user taps an app icon.
2. The icon acts as the origin of an expanding reveal.
3. The destination app becomes visible through the requested Android activity transition.

The first implementation uses ActivityOptions.makeClipRevealAnimation. Android also exposes scale-up and custom activity animations. These are public APIs, but actual results can vary with Android version, destination app, task state, and OEM window-management behavior.

References:
- Android ActivityOptions: https://developer.android.com/reference/android/app/ActivityOptions
- Android splash-screen behavior: https://developer.android.com/develop/ui/views/launch/splash-screen

Important distinction: an app's Android 12+ splash screen belongs to the destination app's window. A launcher cannot reliably hold back or dictate the destination app's internal first frame. The launcher can request a source-based transition; the system and destination app retain control over other parts of launch.

## Motion and performance

Initial motion tokens from the earlier prototype remain provisional. Do not treat them as measured ColorOS values.

Performance principles:
- Prefer transform and alpha animations over repeated layout work.
- Avoid large real-time blur surfaces until profiling shows they are affordable.
- Measure on the target device, not only in an emulator.
- Test 60 Hz frame pacing and jank under app-launch and drawer-scroll workloads.
- Respect Android animation scale and reduced-motion preferences.

## KernelSU integration research

KernelSU describes itself as a kernel-based root solution. Its documentation describes per-app root access and App Profiles. Root access requires a compatible setup and an unlocked bootloader; compatibility cannot be inferred from the Android version or kernel version alone.

References:
- KernelSU overview: https://github.com/tiann/KernelSU
- KernelSU FAQ: https://kernelsu.org/guide/faq.html
- KernelSU App Profiles: https://kernelsu.org/guide/app-profile.html

Bluzz's root integration remains optional and unimplemented. The launcher must not prompt for root during startup or require root to browse and launch apps. The current prototype does not execute su.

## Galaxy A05s compatibility

The documented target is SM-A057M on Android 15 / One UI 7.0. The current launcher prototype uses ordinary Android application APIs and does not require a custom kernel.

KernelSU support for this exact installed kernel has not been confirmed. No kernel modification, boot-image patch, or system partition change is part of this development phase.

## Research references

- Android activity transitions: https://developer.android.com/reference/android/app/ActivityOptions
- Android splash screens: https://developer.android.com/develop/ui/views/launch/splash-screen
- KernelSU compatibility FAQ: https://kernelsu.org/guide/faq.html
- KernelSU App Profile guide: https://kernelsu.org/guide/app-profile.html
