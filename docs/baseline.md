# Modernization baseline

This is step 1 of the [technology modernization plan](technology-modernization.md).
It records the project's state before any toolchain or code changes, so later steps
can be compared against it. Build results, configuration, and test/CI status in
this baseline are historical, not the current project state.

- **Baseline commit:** `d3fb775` (version `v2.2.1`, `versionCode` 199)
- **Recorded:** 2026-12-04

## Build configuration

| Item | Value | Source |
| --- | --- | --- |
| Gradle wrapper | 4.1 (`gradle-4.1-all`) | [gradle-wrapper.properties](../gradle/wrapper/gradle-wrapper.properties) |
| Android Gradle Plugin | 3.0.1 | [build.gradle](../build.gradle) |
| Repositories | `jcenter()`, `google()` | [build.gradle](../build.gradle) |
| compileSdk / targetSdk | 27 / 27 | [app/build.gradle](../app/build.gradle) |
| minSdk | 14 | [app/build.gradle](../app/build.gradle) |
| buildToolsVersion | 27.0.1 | [app/build.gradle](../app/build.gradle) |
| Release build | ProGuard minification and resource shrinking enabled | [app/build.gradle](../app/build.gradle) |

Dependencies, all declared with the removed `compile` configuration:

- `com.android.support:appcompat-v7:27.0.2`
- `com.android.support:design:27.0.2`
- `com.android.support:preference-v14:27.0.2`
- `com.android.support:support-vector-drawable:27.0.2`
- `com.android.support:cardview-v7:27.0.2`
- `com.android.support.constraint:constraint-layout:1.0.2`

## Build result

At the baseline, the project **did not build** on the development machine.

| Check | Result |
| --- | --- |
| Environment | macOS 27.2.1 on Apple silicon (arm64); only JDK 25 (Temurin) installed; no Android SDK; no `local.properties` |
| `./gradlew :app:assembleDebug` | Fails: `gradlew` is not executable in git (file mode `100644`), so it must be run as `sh ./gradlew` |
| `sh ./gradlew :app:assembleDebug` | Fails before configuration: `Could not determine java version from '25.0.5'` (Gradle 4.1 does not support modern JDKs) |

Dependency availability, checked with HTTP requests:

| Artifact source | Status |
| --- | --- |
| AGP 3.0.1, Support Library 27.0.2, and ConstraintLayout 1.0.2 on Google Maven | Available |
| AGP 3.0.1 on JCenter (`jcenter.bintray.com`) | Not found (404) |
| Maven Central | Available |

Building the legacy configuration as-is would require at least a JDK 8, an Android SDK
with platform 27 and build-tools 27.0.1, and likely Rosetta 2, because those build tools
predate Apple silicon. We chose not to install this legacy toolchain; the
toolchain upgrade (step 2) is expected to restore a working build instead.

## Tests and CI

- There are no unit or instrumented tests (only `app/src/main` exists).
- There is no CI configuration.

## Functional baseline

Main components, from [AndroidManifest.xml](../app/src/main/AndroidManifest.xml):

- `GpsInfoActivity`: launcher screen showing GPS readings and the NMEA log.
- `SettingsActivity`: settings, including USB device choice, provider, recording, and SiRF options.
- `USBGpsProviderService`: background service that reads the USB GPS and feeds the mock location provider.
- `USBGpsProviderService$BootReceiver`: optional start on boot.

Manifest permissions: `RECEIVE_BOOT_COMPLETED`, `ACCESS_FINE_LOCATION`,
`WRITE_EXTERNAL_STORAGE`, `READ_EXTERNAL_STORAGE`, `ACCESS_SUPERUSER`, and
`ACCESS_MOCK_LOCATION`. The app also requires the `android.hardware.usb.host` feature.

The default USB device in [device_filter.xml](../app/src/main/res/xml/device_filter.xml)
is vendor ID 1659 (`0x067B`) and product ID 8963 (`0x2303`), which is a Prolific
PL2303 USB serial adapter, as used by the GlobalSat BU-353-S4. The default NMEA
recording directory is `/sdcard/nmea` in [constants.xml](../app/src/main/res/values/constants.xml).

## Device verification

**Result (2026-12-04): works.** The maintainer tested the baseline app with a real
USB GPS device and confirmed it works. The device model, Android version, GPS
receiver, and per-area results were not recorded.

**Decision:** keep the minimum Android version at 4.0 (API 14). See the
[minimum SDK decision](technology-modernization.md#minimum-sdk-decision).

Use this checklist as the regression test after each modernization step, and
record the device model, Android version, and GPS receiver used:

| Area | Expected behavior |
| --- | --- |
| USB device selection | GPS can be selected in settings; USB permission prompt appears |
| Service start/stop | Service starts with a foreground notification and stops cleanly |
| Mock location | Other apps (for example, maps) receive locations from the USB GPS |
| Disconnection | Service stops after the device is disconnected for too long |
| Start on boot | Service starts after reboot when enabled |
| GPS info screen | Readings and NMEA log update live |
| Sky view | Satellites, used-in-fix markers and signal bars update live; cleared when the service stops |
| NMEA recording | `.nmea` files are written to Downloads/nmea on Android 10+ or the configured directory on Android 9 and older |
| SiRF configuration | Settings are sent to a SiRF device |
| Time sync (root) | Device time is set from GPS time |
