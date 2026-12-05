# Clearfix Lite (Android)

A minimal Android app-management utility. It lists launchable installed apps and opens each app's Android App Info screen, where the user can use the system-provided **Clear cache** control when the device exposes it.

## Important platform limitation

A regular, non-root Android application cannot silently clear another application's cache. Android intentionally protects app-private storage. This project does not claim to clean caches automatically or report reclaimed bytes. The user must complete the action in Android Settings. Settings layouts and available controls vary by manufacturer and Android version.

## Build

Requirements: JDK 17+, Android SDK Platform 35, Android Gradle Plugin 8.7.3, Gradle 8.9+.

```bash
gradle assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`.

For a release build, configure a private signing key in Gradle and run `gradle assembleRelease`. Do not commit signing credentials.

## App details

- Application ID: `com.clearfix.lite`
- Version: `1.0.0` (versionCode 1)
- Minimum Android: 6.0 (API 23)
- Target Android: API 35
- No ads, analytics, internet permission, root requirement, or Accessibility Service.
- The app uses Android's launcher-app query instead of requesting broad `QUERY_ALL_PACKAGES` visibility.
