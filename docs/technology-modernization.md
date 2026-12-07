# Technology modernization overview

This document tracks the modernization of UsbGps4Droid: completed steps and
the plan for the rest. Preserve GPS behavior throughout the migration and
update this document as decisions are made.

The tooling upgrade, AndroidX migration, and target SDK changes are complete
in code. The CI workflow now includes lint and release builds, and the JDK 25
test failure is fixed. Real-device regression checks and remaining lint
warnings are still open; see the [improvements list](improvements.md) and
the device checklists below.

## Current stack and direction

| Area | Baseline | Current | Direction |
| --- | --- | --- | --- |
| Gradle wrapper | 4.1 | **9.9.3** (step 2) | Keep current. |
| Android Gradle Plugin | 3.0.1 | **9.5.3** (step 2) | Keep current. |
| JDK for building | Legacy (JDK 8) | **17+**; CI tests JDK 17 and 25 | Keep current. |
| Repositories | JCenter and Google | **Google and Maven Central**, declared in `settings.gradle` (step 2) | Done. |
| Dependencies | `compile` configuration | **`implementation`** (step 2) | Done. |
| Java source/target | Default (8) | **17** (step 2) | Done. |
| Android libraries | Support Library 27 | **AndroidX** (step 3) | Done; versions pinned for API 14. |
| compileSdk | 27 | **36** (step 2) | Done. |
| targetSdk | 27 | **36** (step 4) | Done; Google Play requires 36 from 2026-08-31. |
| Minimum SDK | 14 | 14 | **Decided: keep 14 (Android 4.0).** See [Minimum SDK decision](#minimum-sdk-decision). |

The current configuration is in [settings.gradle](../settings.gradle),
[build.gradle](../build.gradle), [app/build.gradle](../app/build.gradle), and
[gradle-wrapper.properties](../gradle/wrapper/gradle-wrapper.properties).

## Suggested migration sequence

1. **Establish a baseline.** Record build prerequisites and test existing
   behavior on a representative device and USB GPS receiver. Identify the
   oldest Android versions that must remain supported.
   *Status: done. See [baseline.md](baseline.md). The baseline app was reported
   working with a real USB GPS device, and the minimum Android version stays at
   4.0 (API 14).*
2. **Upgrade build tooling.** Upgrade Gradle, AGP, and the JDK in compatible
   steps; the Android Studio AGP Upgrade Assistant may help. Replace JCenter
   and `compile`, configure the application namespace in Gradle, and review
   build-tool settings. Build after each significant step.
   *Status: done in code; device test pending. See
   [Step 2 results](#step-2-results).*
3. **Migrate to AndroidX.** Replace Support Library dependencies and imports,
   including preference APIs, while preserving settings and their stored values.
   Use only AndroidX versions that still support API 14 (see below).
   *Status: done in code; the maintainer reports the AndroidX build works on a
   device. See
   [Step 3 results](#step-3-results).*
4. **Raise the target SDK level.** compileSdk was already raised in step 2.
   Review Android's behavior changes for each target level, implement the
   necessary adaptations, and test them on representative Android versions.
   Because the minimum SDK stays at 14, guard newer APIs with
   `Build.VERSION.SDK_INT` checks.
   *Status: done in code; device test pending. See
   [Step 4 results](#step-4-results).*
5. **Strengthen validation.** Focused tests, lint, and debug and release builds
   are configured in CI. Complete the device checks below and continue adding
   regression tests as behavior changes. Migrating Java to Kotlin is optional
   and separate from the tooling upgrade.

Choose exact versions when the work starts, using the Android and Gradle
compatibility requirements and any applicable app-store requirements.

## Minimum SDK decision

The minimum SDK stays at 14 (Android 4.0), so existing users on old devices
keep receiving updates. Consequences:

- The newest AndroidX releases require a higher minimum SDK, so library
  versions must be pinned to the last releases that support API 14. Checked
  on 2026-12-04 from the published AAR manifests:

  | Library | Last checked version with minSdk 14 | First checked version with a higher minSdk |
  | --- | --- | --- |
  | `androidx.appcompat:appcompat` | 1.6.1 | 1.7.0 (minSdk 21) |
  | `androidx.core:core` | 1.12.0 | 1.13.0 (minSdk 19) |
  | `androidx.preference:preference` | 1.2.1 | Not checked |
  | `androidx.cardview:cardview` | 1.0.0 | Not checked |
  | `androidx.constraintlayout:constraintlayout` | 2.1.4 | Not checked |
  | `androidx.vectordrawable:vectordrawable` | 1.1.0 | Not checked |
  | `com.google.android.material:material` | 1.11.0 | Not checked |

  Verify transitive dependencies too; the build fails if any resolved library
  declares a higher minimum SDK.
- Code that uses newer Android APIs needs `Build.VERSION.SDK_INT` checks.
- Java 17 language features (for example `var`, switch expressions, and
  records) are converted by D8 and work on API 14. Newer Java library APIs
  (for example `java.time` or `java.util.stream`) are not available on old
  Android versions; avoid them, or guard them with `Build.VERSION.SDK_INT`
  checks.
- Regression testing should include an old Android version as well as a
  current one.

## Remaining Android behavior validation

The code changes for foreground services, USB permissions, notifications,
manifest exports, and scoped storage are described in [Step 4 results](#step-4-results).
Their runtime behavior still needs the device checks listed there and in the
[baseline checklist](baseline.md#device-verification). In particular, verify
mock-location behavior on newer Android versions, including deprecated provider
APIs, and separately test optional root-only time synchronization.

## Step 2 results

Completed on 2026-12-04. Both `./gradlew :app:assembleDebug` and
`./gradlew :app:assembleRelease` succeed with JDK 25 and the Android SDK
(platform `android-36`, build-tools 36.0.0).

Changes:

- Regenerated the Gradle wrapper for 9.9.3 (`bin` distribution with a SHA-256
  checksum) and marked `gradlew` as executable in git.
- Moved repositories and plugin versions to the `plugins` DSL in
  `settings.gradle` and `build.gradle`; JCenter is removed.
- Moved the application ID from the manifest `package` attribute to
  `namespace` in `app/build.gradle`, and removed `buildToolsVersion`.
- Replaced `compile` with `implementation`, and the removed
  `applicationVariants` API with `defaultConfig.resValue` for the
  `version_name` string. Replaced `archivesBaseName` with `base.archivesName`;
  APK names are unchanged (`UsbGps4Droid-v2.2.1-*.apk`).
- Enabled `buildConfig` and `resValues`, which newer AGP versions disable by
  default; the app uses `BuildConfig.DEBUG` and the generated `version_name`.
- Raised compileSdk from 27 to 36 while keeping targetSdk 27. compileSdk only
  changes which Android APIs the code is compiled against; runtime behavior
  changes follow targetSdk and are handled in step 4.
- Raised the Java source/target level from 8 to 17. AGP allows Java 9 or
  newer only with compileSdk 30 or higher, and JDK 25 deprecates Java 8 as a
  target.
- Replaced `switch` on `R.id.action_settings` in `GpsInfoActivity` with
  `if`, because resource IDs are no longer compile-time constants.
- Release builds now use R8 instead of ProGuard, with
  `proguard-android-optimize.txt`, because AGP 9 no longer supports
  `proguard-android.txt`. The project's `-dontobfuscate` rule still applies.
- Temporarily downgraded the lint check `ExpiredTargetSdkVersion` to a warning,
  because it is fatal for release builds with targetSdk 27 (removed in step 4).

Verification with `aapt2` and `dexdump`: the debug and release APKs have the
same package name, version (`v2.2.1`, 199), min/target SDK (14/27),
permissions, features, components, and `version_name` resource as the
baseline. R8 keeps all app classes, including the settings fragments. With
Java 17, the APKs still contain dex format `035` (supported by API 14) with
no `invoke-custom` or `invoke-polymorphic` instructions.

Known warnings:

- Lint reported six `UnspecifiedImmutableFlag` warnings for `PendingIntent`
  calls; these were addressed in step 4.
- Gradle reports a `Configuration.setVisible` deprecation from AGP itself, not
  from the project's build scripts.

Device check: the maintainer reports that the updated debug build works on a
Google Pixel. The model, Android version, GPS receiver, and individual
checklist results were not specified.

Still to do: run the full [regression checklist](baseline.md#device-verification)
and test the release build, because R8 replaced ProGuard.

## Step 3 results

Completed in code on 2026-12-04. Both `./gradlew :app:assembleDebug` and
`./gradlew :app:assembleRelease` succeed.

Dependency mapping (all versions support minSdk 14):

| Support Library 27.0.2 | AndroidX |
| --- | --- |
| `appcompat-v7` | `androidx.appcompat:appcompat:1.6.1` |
| `design` | `com.google.android.material:material:1.11.0` |
| `preference-v14` | `androidx.preference:preference:1.2.1` |
| `support-vector-drawable` | `androidx.vectordrawable:vectordrawable:1.1.0` |
| `cardview-v7` | `androidx.cardview:cardview:1.0.0` |
| `constraint-layout:1.0.2` | `androidx.constraintlayout:constraintlayout:2.1.4` |

Changes:

- Replaced Support Library imports in Java and class names in layouts
  (`ConstraintLayout`, `Guideline`, `CardView`, `SwitchCompat`, and
  `CoordinatorLayout`) with their AndroidX equivalents.
- Replaced the framework `android.preference.PreferenceManager` with
  `androidx.preference.PreferenceManager`. Both read the same default
  preferences file (`<package>_preferences`), so stored settings are kept.
- Changed the preference theme from `PreferenceThemeOverlay.v14.Material` to
  `PreferenceThemeOverlay`. In AndroidX Preference 1.2, the old name is an
  empty alias of the new one, so the result is identical.
- Replaced the deprecated `AppCompatDelegate.MODE_NIGHT_AUTO` with
  `MODE_NIGHT_AUTO_TIME`, which has the same value and behavior.
- Kept Material Components for `CoordinatorLayout` and the
  `appbar_scrolling_view_behavior` string used by the settings layout.

Verification: no `com.android.support` artifacts remain in the resolved
dependencies, and all resolved libraries support API 14 (the manifest merge
fails otherwise). Both APKs keep min/target SDK 14/27 and app permissions,
and contain a single dex file in format `035` without newer instructions.
AndroidX adds standard manifest entries: `androidx.startup.InitializationProvider`,
`androidx.profileinstaller.ProfileInstallReceiver`, and the internal
`DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`. The debug APK grew from about
3.0 MB to 6.3 MB; the release APK is about 1.4 MB after R8 shrinking.

The maintainer reports that the AndroidX build works on a device; individual
checklist results were not specified. Still to verify, in addition to the
[regression checklist](baseline.md#device-verification):

- Settings screens: AndroidX Preference styles differ from Support Library
  27, so check layout and spacing, especially icon indentation.
- GPS info screen: ConstraintLayout 2.x can lay out some constraints
  differently from 1.0.2; check portrait, landscape, and the two-panel layout.
- Existing settings: upgrade over the previous build and confirm settings,
  including the selected USB device, are kept.
- Day/night theme switching.

## Step 4 results

Completed in code on 2026-12-04. `targetSdk` is now 36 (Android 16), which
Google Play requires for updates from 2026-08-31; `minSdk` stays 14. Both
`./gradlew :app:assembleDebug` and `./gradlew :app:assembleRelease` succeed, and
the temporary `ExpiredTargetSdkVersion` lint override is removed.

Decisions:

- **Foreground service type `connectedDevice`.** A `location` service cannot be
  started from the background (for example at boot) without the background
  location permission, which would break start on boot. `connectedDevice` fits a
  USB device and is not restricted at boot. Android 14+ requires one of a few
  permissions before it can start; `CHANGE_NETWORK_STATE` (a normal permission)
  is declared for that, so the service does not depend on the USB permission
  having been granted first.
- **NMEA recording** uses MediaStore (`Downloads/nmea`) on Android 10+, because
  `/sdcard/nmea` is not writable under scoped storage. Android 9 and older keep
  the configured directory and the storage permission. The directory setting is
  disabled on Android 10+.

Changes:

- **Manifest:** added `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_CONNECTED_DEVICE`,
  `CHANGE_NETWORK_STATE`, `POST_NOTIFICATIONS` and `ACCESS_COARSE_LOCATION`
  (Android 12+ ignores a request for only the precise location). Storage
  permissions are limited to Android 9 and older (`maxSdkVersion="28"`). The
  service declares its type, the launcher activity and boot receiver are
  explicitly exported, and `dataExtractionRules` mirrors the existing backup
  rules (Android 12+).
- **Foreground service start:** the start action is sent with
  `USBGpsProviderService.startGpsProvider()` (`startForegroundService` on
  Android 8+), from the activity, the boot receiver (now using `goAsync`, with
  failures logged instead of crashing), and the service's own restart. The
  service calls `startForeground()` first, so it never misses the system's
  deadline even when it stops itself right after (for example, without mock
  location permission). External callers must use `startForegroundService` (see
  the README).
- **Notifications:** one channel is created for all notifications. The
  "service stopped" and "connection problem" notifications previously had no
  channel and could not show on Android 8+. Their stop and restart actions
  used implicit intents that no component handles; they are explicit now, and
  restart uses a foreground-service PendingIntent.
- **PendingIntents:** all have an explicit mutability flag through the new
  `PendingIntents` helper. The USB permission request uses a mutable,
  package-scoped intent, as Android 12 and 14 require.
- **USB receiver:** registered as not exported on Android 13+.
- **Permissions:** the location request includes the approximate location, and
  Android 13+ also asks for the notification permission in the same request. The
  result is checked by permission instead of by position, and the missing
  `super.onRequestPermissionsResult` call is added.
- **Back navigation:** Android 16 enables predictive back by default, which
  stops calling `onBackPressed()`. The override (which also used the wrong
  fragment manager) is replaced by the fragment back stack and the activity's
  back dispatcher; the up arrow now follows the back stack.
- **Edge-to-edge (Android 15+):** AppCompat's action bar layout already applies
  the system bar insets, so only the status and navigation bar icons are
  adjusted to contrast with the window background.

Not changed: the service stays exported without a permission, because the
README documents starting it from other apps and root shells (lint reports this
as a warning). The mock-location provider code (`addTestProvider` and related
calls in `NmeaParser`) compiles against API 36 but has not been run on Android
14 or newer.

Verification: both APKs have targetSdk 36, minSdk 14, the
`connectedDevice` service type and explicit export flags. Full lint
(`./gradlew :app:lintDebug`) passes. The eight missing horizontal constraints
in the info layouts are fixed, `ACCESS_MOCK_LOCATION` is explicitly exempted
from the system-permission lint check because Android requires it for mock
providers, and `NmeaParser` now uses the corresponding `ProviderProperties`
constants. The constants are inlined so they remain safe with minSdk 14.
Lint still reports non-fatal warnings; see the [warning review](#lint-warning-review).
The runtime behavior below still needs device verification.

To verify on a device, in addition to the
[regression checklist](baseline.md#device-verification):

- Android 14 or newer: start the provider and check there is no crash and the
  notification appears (`SecurityException` or
  `ForegroundServiceStartNotAllowedException` show up in logcat otherwise).
- Start on boot with the setting enabled, on Android 12 or newer.
- First start: location and notification permission dialogs, including choosing
  only the approximate location or denying notifications.
- USB permission request when a GPS is plugged in, and unplugging it.
- The "service stopped" notification (for example with mock location disabled)
  appears, and tapping it opens the right screen or restarts the service.
- NMEA recording: the `.nmea` file appears in Downloads/nmea (the extension is
  not changed) and contains data after the recording is stopped.
- Back button and the up arrow in the nested settings screens, and the status
  bar icons in light and dark mode on Android 15 or newer.
- On an old device (Android 4.x to 9), at least start the provider and record
  a track.

## Lint warning review

The latest `:app:lintDebug` run reports 0 errors and 52 warnings. The
hardcoded service label and decorative-logo warnings were fixed. Remaining
warnings include:

- The exported service is intentional for external callers. Restricting it
  would change the documented integration.
- Connection notifications use service content intents for stop/restart.
  Their behavior, including Android 12+ restrictions, needs device validation
  before changing the notification interaction.
- SDK and library update suggestions require a separate compatibility review;
  AndroidX versions must continue supporting API 14. An older lifecycle
  dependency also supplies obsolete lint checks which are skipped.
- Resource, image-density, RTL-margin, and typography warnings remain for
  incremental cleanup and visual verification.

## Validation and documentation

Build with `./gradlew :app:assembleDebug :app:assembleRelease` and run
`./gradlew :app:testDebugUnitTest :app:lintDebug`. Updating the test-only
Robolectric dependency resolved the JDK 25 `Unsupported class file major
version 69` failure. Tests, lint, and both APK builds passed locally on JDK 17
and 25; the updated CI workflow is configured to test both JDK versions.
Test USB device selection and permissions,
connection and disconnection, foreground service and boot startup, mock
location delivery, NMEA display and recording, and SiRF configuration on
actual hardware. No Android device was connected for the latest check, and unit
tests alone cannot validate those interactions.

Update the [README](../README.md), the
[app description](../fastlane/metadata/android/en-US/full_description.txt),
and [AGENTS.md](../AGENTS.md) when supported versions, setup, behavior, or
build instructions change.
