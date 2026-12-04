# Technology modernization overview

This document tracks the modernization of UsbGps4Droid: completed steps and
the plan for the rest. Preserve GPS behavior throughout the migration and
update this document as decisions are made.

## Current stack and direction

| Area | Baseline | Current | Direction |
| --- | --- | --- | --- |
| Gradle wrapper | 4.1 | **9.9.3** (step 2) | Keep current. |
| Android Gradle Plugin | 3.0.1 | **9.5.3** (step 2) | Keep current. |
| JDK for building | Legacy (JDK 8) | **17+**; verified with JDK 25 (step 2) | Keep current. |
| Repositories | JCenter and Google | **Google and Maven Central**, declared in `settings.gradle` (step 2) | Done. |
| Dependencies | `compile` configuration | **`implementation`** (step 2) | Done. |
| Java source/target | Default (8) | **17** (step 2) | Done. |
| Android libraries | Support Library 27 | **AndroidX** (step 3) | Done; versions pinned for API 14. |
| compileSdk | 27 | **36** (step 2) | Done. |
| targetSdk | 27 | 27 | Raise (step 4). |
| Minimum SDK | 14 | 14 | **Decided: keep 14 (Android 4.0).** See [Minimum SDK decision](#minimum-sdk-decision). |

The current configuration is in [settings.gradle](../settings.gradle),
[build.gradle](../build.gradle), [app/build.gradle](../app/build.gradle), and
[gradle-wrapper.properties](../gradle/wrapper/gradle-wrapper.properties).

## Suggested migration sequence

1. **Establish a baseline.** Record build prerequisites and test existing
   behavior on a representative device and USB GPS receiver. Identify the
   oldest Android versions that must remain supported.
   *Status: done. See [baseline.md](baseline.md). The current app works with a
   real USB GPS device, and the minimum Android version stays at 4.0 (API 14).*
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
   necessary adaptations, and test them on
   representative Android versions. Because the minimum SDK stays at 14, guard
   newer APIs with `Build.VERSION.SDK_INT` checks (for example,
   `PendingIntent.FLAG_IMMUTABLE` needs API 23, `startForegroundService` needs
   API 26, and the notification permission applies from API 33). Remove the
   temporary `ExpiredTargetSdkVersion` lint override in
   [app/build.gradle](../app/build.gradle).
5. **Strengthen validation.** Add focused NMEA parser tests and consider an
   automated CI build. Migrating Java to Kotlin is optional and separate from
   the tooling upgrade.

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

## Android behavior changes to investigate

- **Foreground service and boot:** Review background-start restrictions and use
  the appropriate foreground-service startup path when required. For newer
  targets, declare the applicable foreground-service type and permissions.
  Location permissions and boot-time foreground-service restrictions may
  constrain automatic startup; verify the intended behavior on real devices.
- **PendingIntent and USB permissions:** Set the appropriate mutability flag
  for each `PendingIntent`. USB permission requests may require a mutable,
  appropriately scoped intent; review receiver registration and export flags
  against the target Android version.
- **Manifest:** Review component export declarations, particularly the boot
  receiver, and permissions for the new target.
- **Notifications:** Handle the Android 13+ notification permission and verify
  how the service behaves if it is denied.
- **NMEA recording:** The current default path is `/sdcard/nmea`. Review
  scoped-storage requirements and choose an appropriate replacement, such as
  app-specific storage or a user-selected folder. Preserve access to recordings
  where practical.
- **Mock location:** Verify the test-provider implementation and mock-location
  setup on newer Android versions. Review deprecated provider APIs and account
  for changes such as `setTestProviderStatus` having no effect on newer devices.
- **Root-only time synchronization:** Keep this optional and verify it
  separately; it depends on device-specific root access.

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
- Temporarily downgraded the lint check `ExpiredTargetSdkVersion` to a warning.
  It is fatal for release builds with targetSdk 27; remove the override in
  step 4.

Verification with `aapt2` and `dexdump`: the debug and release APKs have the
same package name, version (`v2.2.1`, 199), min/target SDK (14/27),
permissions, features, components, and `version_name` resource as the
baseline. R8 keeps all app classes, including the settings fragments. With
Java 17, the APKs still contain dex format `035` (supported by API 14) with
no `invoke-custom` or `invoke-polymorphic` instructions.

Known warnings:

- Lint reports six `UnspecifiedImmutableFlag` warnings for `PendingIntent`
  calls; these are addressed in step 4.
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

## Validation and documentation

Build with `./gradlew :app:assembleDebug` and run
`./gradlew :app:testDebugUnitTest` when applicable. Test USB device selection
and permissions, connection and disconnection, foreground service and boot
startup, mock location delivery, NMEA display and recording, and SiRF
configuration on actual hardware. Unit tests alone cannot validate those
device interactions.

Update the [README](../README.md), the
[app description](../fastlane/metadata/android/en-US/full_description.txt),
and [AGENTS.md](../AGENTS.md) when supported versions, setup, behavior, or
build instructions change.
