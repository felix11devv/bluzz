# Reproducible debug build

The CI workflow uses JDK 17, Android SDK Platform 35, Build Tools 35.0.0, Android Gradle Plugin 8.7.3 and Gradle 8.9.

The Android SDK setup action is pinned to v4. Its `packages` input intentionally lists the current SDK packages rather than the retired `tools` package.

Build command:

```bash
gradle --no-daemon --stacktrace :bluzz-launcher:assembleDebug
```

The generated APK is uploaded by GitHub Actions as the `bluzz-debug-apk` artifact.

CI validation: the pull-request workflow checks this toolchain before APK artifact publication.
