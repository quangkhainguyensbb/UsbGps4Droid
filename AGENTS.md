# Agent instructions

## Project overview

UsbGps4Droid is a Java Android app that reads NMEA data from a USB GPS receiver and exposes its location through Android's location-provider APIs. It can also display and record NMEA data and configure supported SiRF receivers.

## Project structure

- `app/src/main/java/org/broeuschmeul/android/gps/usb/provider/driver/`: USB GPS manager and background provider service.
- `app/src/main/java/org/broeuschmeul/android/gps/usb/provider/ui/`: GPS status and settings screens.
- `app/src/main/java/org/broeuschmeul/android/gps/nmea/` and `.../sirf/`: NMEA parsing and SiRF utilities.
- `app/src/main/res/`: Android layouts, preferences, strings, and other resources.
- `app/src/main/AndroidManifest.xml`: activities, service, boot receiver, USB-host feature, and permissions.

## Build and tests

- Build the debug app with `./gradlew :app:assembleDebug`.
- Run local unit tests with `./gradlew :app:testDebugUnitTest` when tests are present.
- The project uses Gradle 4.1, Android Gradle Plugin 3.0.1, compile/target SDK 27, minimum SDK 14, and Android Support Libraries. Preserve compatibility with this toolchain unless modernization is explicitly requested.

## Working guidelines

- Keep changes focused and preserve existing behavior, especially USB device selection, service lifecycle, location-provider behavior, and runtime permission handling.
- Check the manifest and settings/preferences when changing permissions, service startup, or user-configurable behavior.
- Keep user-facing text in Android string resources and follow the existing Java and Android resource conventions.
- Avoid adding dependencies or changing Gradle/plugin versions for unrelated work.
- For every code change, review the relevant documentation and keep it up to date; update it whenever behavior, setup, supported devices, configuration, or project structure changes.
