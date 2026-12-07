# Project improvements

The current single-module layout is appropriate for the size of the app. The
following work remains open, in suggested priority order.

## Completed

- Focused NMEA, SiRF, and connection-notification tests are in `app/src/test`.
  Updating the test-only Robolectric dependency fixed the JDK 25 test failure.
- The [Android build workflow](../.github/workflows/build.yml) now runs tests
  on JDK 17 and 25, plus lint and debug and release builds on JDK 17.
- SiRF configuration and connection-notification construction were extracted
  from `USBGpsManager` and have focused regression tests.
- The hardcoded service label and decorative-logo accessibility warnings were
  fixed. See the [lint warning review](technology-modernization.md#lint-warning-review)
  for remaining warnings.

## 1. Complete device validation

Run the device checks in the
[technology modernization plan](technology-modernization.md#validation-and-documentation)
on both old and current Android versions, using a USB GPS receiver. In
particular, verify permissions, service startup, disconnection, mock location,
recording, and SiRF configuration. Preserve support for Android 4.0 (API 14).

## 2. Continue incremental maintenance

Review the remaining lint warnings, expand regression tests when behavior
changes, and extract further cohesive responsibilities from large classes in
small steps. Preserve device selection, service lifecycle, and existing behavior.
