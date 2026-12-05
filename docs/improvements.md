# Project improvements

The current single-module layout is appropriate for the size of the app. The
following improvements are listed in suggested priority order.

## 1. Add focused tests

Focused NMEA parsing and SiRF utility tests are in `app/src/test`. Extend them
with regression tests before changing existing parsing or USB behavior.

## 2. Expand continuous integration

The [Android build workflow](../.github/workflows/build.yml) runs unit tests and
builds the debug APK. Add Android lint and consider checking the release build.

## 3. Reduce large classes gradually

SiRF configuration sequencing is now separated from `USBGpsManager` into
[`SirfConfiguration`](../app/src/main/java/org/broeuschmeul/android/gps/usb/provider/driver/SirfConfiguration.java)
and covered by regression tests. Continue extracting cohesive responsibilities
in small steps while preserving device selection, service lifecycle, and
existing behavior.

## 4. Complete device validation

Run the device checks in the
[technology modernization plan](technology-modernization.md#validation-and-documentation)
on both old and current Android versions, using a USB GPS receiver. In
particular, verify permissions, service startup, disconnection, mock location,
recording, and SiRF configuration. Preserve support for Android 4.0 (API 14).
