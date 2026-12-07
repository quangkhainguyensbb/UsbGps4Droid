# Agent instructions

## Project overview

UsbGps4Droid is a Java Android app that reads NMEA data from a USB GPS receiver and exposes its location through Android's location-provider APIs. It can also display and record NMEA data and configure supported SiRF receivers.

## Project structure

- `app/src/main/java/org/broeuschmeul/android/gps/usb/provider/driver/`: USB GPS manager and background provider service.
- `app/src/main/java/org/broeuschmeul/android/gps/usb/provider/ui/`: GPS status, sky view (custom Canvas views), and settings screens.
- `app/src/main/java/org/broeuschmeul/android/gps/nmea/` and `.../sirf/`: NMEA parsing and SiRF utilities.
- `app/src/main/res/`: Android layouts, preferences, strings, and other resources.
- `app/src/main/AndroidManifest.xml`: activities, service, boot receiver, USB-host feature, and permissions.

## Build and tests

- Build the debug app with `./gradlew :app:assembleDebug` and the release app with `./gradlew :app:assembleRelease`.
- Run local unit tests with `./gradlew :app:testDebugUnitTest` when tests are present.
- Building requires Git, a Git checkout, JDK 17 or newer and an Android SDK with platform `android-36` and build-tools 36.0.0, configured via `sdk.dir` in the git-ignored `local.properties` or `ANDROID_HOME`.
- The project uses Gradle 9.9.3, Android Gradle Plugin 9.5.3, compileSdk 36, targetSdk 36, minimum SDK 14, Java 17 source/target, and AndroidX. AndroidX versions are pinned to the last releases supporting API 14; do not upgrade them past that. Follow `docs/technology-modernization.md` for further toolchain changes.
- Java 17 language features are desugared for API 14, but newer Java library APIs (for example `java.time` or streams) are unavailable on old Android versions; avoid them or guard them with `Build.VERSION.SDK_INT` checks.
- Resource IDs (`R.id.*`) are not compile-time constants; use `if`/`else` instead of `switch` on them.
- The GPS provider is a foreground service of type `connectedDevice`. Start it with `USBGpsProviderService.startGpsProvider()` (never `startService()` for the start action); the service calls `startForeground()` before anything else. Use the shared notification channel (`USBGpsProviderService.ensureNotificationChannel()`), and create PendingIntents with the `PendingIntents` helper (immutable by default, explicit intents). Register receivers with an exported flag on Android 13+.
- NMEA tracks are saved with MediaStore in `Downloads/nmea` on Android 10+, and with the configured directory and storage permission on Android 9 and older.

## Working guidelines

- Keep changes focused and preserve existing behavior, especially USB device selection, service lifecycle, location-provider behavior, and runtime permission handling.
- Check the manifest and settings/preferences when changing permissions, service startup, or user-configurable behavior.
- Keep user-facing text in Android string resources and follow the existing Java and Android resource conventions.
- Avoid adding dependencies or changing Gradle/plugin versions for unrelated work.
- Keep the minimum SDK at 14 (Android 4.0). Use only library versions that support API 14, and guard newer Android APIs with `Build.VERSION.SDK_INT` checks.
- Track the toolchain modernization in `docs/technology-modernization.md` and `docs/baseline.md`.
- For every code change, review the relevant documentation and keep it up to date; update it whenever behavior, setup, supported devices, configuration, or project structure changes.
