<img align="right" alt="App icon" src="app-icon.png" height="115px">

# UsbGps4Droid - A USB GPS provider for Android 

UsbGps4Droid is a USB GPS provider application for the Android operating system,
providing GPS support for devices down to android 4.0

[Download latest release](../../releases)

## About
The application provides location updates to Android which allows devices without 
an internal GPS to still use applications which require GPS (Google Maps navigation).

I use this USB Gps with my Android Tablet Headunit, because the internal GPS does 
not work reliably. I have a [main controller](https://github.com/freshollie/AndroidHeadunitController/) 
which automatically starts this application's background service when my car starts

The application is designed to work with any SiRF USB GPS device, however it has been 
tested as working with [GlobalSat BU-353-S4](http://usglobalsat.com/p-688-bu-353-s4.aspx) and
[a device based on the UBLOX LEA-M8P chip](../../issues/7).

## Features
- Android 6.0+ Permission handling
- Ability to pick which USB device is the GPS
- Automatic start on reboot
- User interface with readings from the USB GPS and a log showing NMEA data coming from the GPS
- Sky view showing the satellites in view per constellation, which are used in the fix, and their signal strengths
- Abilty to sync android device time with GPS time (Requires root)
- Support for any SiRF USB GPS device

## Usage

### USB Permissions Popup
**Unless your ROM is modified then Android will ask permission to use your USB GPS device 
everytime you reconnect it**

If your device is rooted, then you can follow [this tutorial](https://stackoverflow.com/a/30563253/1741602) 
in order to surpress the USB permission popup system wide and grant permission everytime automatically.

If your device is not rooted, then there is nothing I can do. This is unfortunately a limitation of 
the android operating system. If this is for an embedded system I highly recommend rooting the device
and following the tutoial.

### Connecting a USB GPS to your device
- A USB GPS device can connect to an Android device's charging port, with a USB OTG adapter, if your device supports 
[USB OTG](https://en.wikipedia.org/wiki/USB_On-The-Go)

- If your device has normal USB ports (Raspberry PI, computer...) then an OTG adapter is not required.

### Disclaimer
This app has only been tested on 2 of my devices, running Android 5.1 and 6.0. Any issues with 
this app on your device, please create a  [github issue](../../issues) and I will resolve the 
problem as soon as possible.

### Service behaviour 
The application's background service can be set to start when the device turns on. 
Currently the service does not automatically start when the GPS device is plugged 
into the Android device due to more unwanted usb popups.

For now the background service can be manually started with an intent. The service
runs as a foreground service, so on Android 8.0+ it must be started with
`startForegroundService`, and on Android 12+ only from an app that is allowed to start
foreground services (for example, one that is visible to the user).

```java
Intent intent = new Intent();
intent.setComponent(
	new ComponentName(
		"org.broeuschmeul.android.gps.usb.provider",
		"org.broeuschmeul.android.gps.usb.provider.driver.USBGpsProviderService"
	)
);
intent.setAction("org.broeuschmeul.android.gps.usb.provider.action.START_GPS_PROVIDER");
ContextCompat.startForegroundService(context, intent); // startService() before Android 8.0
```

Or via a shell command as root.

```bash
am start-foreground-service -a org.broeuschmeul.android.gps.usb.provider.action.START_GPS_PROVIDER -n org.broeuschmeul.android.gps.usb.provider/.driver.USBGpsProviderService
```

On Android 7.1 and older, use `am startservice` instead.

### Permissions
The app asks for the location permission (it provides the USB GPS location to Android) and, on
Android 13+, for the notification permission (to show the service notification). The service
keeps working if the notification permission is denied, but its notification is hidden.
The GPS provider also needs this app to be selected as the mock location app in the developer
options.

### NMEA recording
On Android 10 and later the NMEA tracks are saved in the `Downloads/nmea` folder, which you can
open with any file manager; no storage permission is needed and the directory setting is not used.
On Android 9 and older the tracks are saved in the configured directory (default `/sdcard/nmea`)
and the storage permission is requested.

The background service will automatically close itself when the USB device is disconnected for too long.

## Building

Requirements: Git, JDK 17 or newer and the Android SDK with platform `android-36`
and build-tools 36.0.0. Build from a Git checkout and point Gradle to the SDK
with `sdk.dir` in `local.properties` or the `ANDROID_HOME` environment variable.

```bash
./gradlew :app:assembleDebug     # app/build/outputs/apk/debug/
./gradlew :app:assembleRelease   # app/build/outputs/apk/release/ (unsigned)
./gradlew :app:testDebugUnitTest # local unit tests
./gradlew :app:lintDebug        # Android lint
```

The APK filename and About screen show the current commit's short revision.
`-dirty` indicates uncommitted changes, including untracked files. The Android
package version remains unchanged.

GitHub Actions runs unit tests on JDK 17 and 25, and runs Android lint and builds
the debug and release APKs on JDK 17, on pushes and pull requests. To start a
build manually, select **Actions > Android build > Run workflow** on GitHub.
Download the debug APK from the completed run's **Artifacts** section.

## Contributing

Any contributions welcome. Please fork this repository and create a pull request notifying your changes and why.

## Screenshots

### Landscape tablet
<p align="center">
    <img src="fastlane/metadata/android/en-US/images/sevenInchScreenshots/2.png" align="center" alt="Main interface marshmallow" width="800"/>
</p>

#### Android 3.1 interface
<p align="center">
    <img src="fastlane/metadata/android/en-US/images/sevenInchScreenshots/3.png" align="center" alt="Main interface honeycomb" width="800"/>
</p>

### Portrait
<p align="center">
    <img src="fastlane/metadata/android/en-US/images/sevenInchScreenshots/1.png" align="center" alt="Main interface portait" width="400"/>
</p>

### Device selection
<p align="center">
    <img src="fastlane/metadata/android/en-US/images/sevenInchScreenshots/4.png" align="center" alt="Device choice settings" width="800"/>
</p>

## Credits
Originally written by Herbert von Broeuschmeul, and I have taken over maintaining this 
Project (Which was originally written in 2011). You can find his orginal project at 
the top of this fork.

The Herbert's unmaintained version does not work on the newer android operating systems, 
and has several bugs with the main usb algorithm.

## License

`GPL v3`
