# mosaicTV

mosaicTV is a Kotlin and Jetpack Compose home screen for Android TV and Fire TV. App Grid shows two rows of favorites. Terminal adds a keyboard-friendly list, a clock, network status and optional weather. Both layouts use the TV remote, keyboard or mouse.

The launcher looks up installed TV activities. Streaming apps, subscriptions and account credentials are separate. If ESPN is missing, the launcher can open its Google Play listing. Availability depends on the device and region.

## Install on your TV

Requires Android TV 8.0 or later, or an Android-based Fire TV with API 26 or later and support for installing APKs. This app cannot run on Apple TV, Roku or non-Android Fire TV devices.

1. Open [Releases](https://github.com/guzmanJoseph/mosaicTV/releases). Under **Assets**, choose **mosaicTV.apk**. If the asset is absent, the installer has not been published yet. The source ZIP is for developers.
2. On Fire TV, you can use Downloader from the device's app store. Once a release is available, enter this address in Downloader.

   ```text
   https://github.com/guzmanJoseph/mosaicTV/releases/latest/download/mosaicTV.apk
   ```

3. If prompted, allow installation from the downloader you chose. On many Fire TV devices this is under **Settings → My Fire TV → Developer Options → Install unknown apps**. Menu names vary. If the device blocks installation, check device support.
4. Open the downloaded APK and select **Install → Open**. Turn off the installation permission for the downloader afterward.

To update, install the newer signed APK over the existing app. Keep the same signing identity. The public package is `com.mosaictv.launcher`. Older Slate TV builds use a separate package and retain their own settings.

### Make mosaicTV your home screen

- **Android TV:** If your TV offers a Home app choice, press Home and choose mosaicTV, or look in Settings under Apps → Default apps → Home app. Choose the original launcher there to switch back.
- **Fire TV:** Open mosaicTV from Your Apps. Where supported, enable **mosaicTV home redirect** in Accessibility settings to return to mosaicTV when Amazon Home opens. Disable any older home redirect first. Some Fire OS versions block this option. Installation alone does not replace Amazon Home. You can always launch mosaicTV manually.

## Build from source

On GitHub, choose **Code → Download ZIP** and extract it, or clone the repository. Run the commands below from the project root. This source tree does not include a prebuilt APK.

## Requirements

- Android Studio with a JDK 25 toolchain or an equivalent command-line setup
- Android SDK Platform 37, Android SDK Build Tools and Platform Tools including ADB
- An Android TV emulator or TV device running API 26 or newer.
- Network access for the first build to download Gradle and dependencies

Set the SDK location in Android Studio or set `ANDROID_HOME`. Keep machine-specific paths in the ignored `local.properties` file. Use the included Gradle wrapper. On Windows, substitute `gradlew.bat` for `./gradlew`.

## Build and check

```sh
chmod +x gradlew
./gradlew assembleDebug
./gradlew testDebugUnitTest lintDebug
./gradlew assembleRelease
```

The debug APK is at `app/build/outputs/apk/debug/app-debug.apk`. Release output is under `app/build/outputs/apk/release/`. The project has no release signing credentials. Sign a release privately before distributing it.

## Install a development build with ADB

Enable developer options and debugging on a TV you control. Connect or pair ADB using the instructions for that device. For a Fire TV configured for network ADB on a trusted network, replace the placeholder and accept the prompt on the TV.

```sh
TV_HOST='<device-address>'
adb connect "$TV_HOST:5555"
adb devices
```

Use the serial shown by `adb devices` for the emulator or TV.

```sh
SERIAL='<device-serial>'
adb -s "$SERIAL" install -r app/build/outputs/apk/debug/app-debug.apk
adb -s "$SERIAL" shell am start -n com.mosaictv.launcher/com.slatetv.launcher.MainActivity
```

A debug build signed with a different key cannot update a public release. Use a separate test device or emulator. Disable network debugging after use. Opening the activity does not require changing your default launcher.

Use **Settings → Appearance** to choose a theme or change motion and startup behavior. The D-pad moves focus and OK, Enter or Space activates it. Back returns to the previous screen.

## Privacy and local configuration

A fresh checkout runs without an account, API key, name or location. Weather stays off until a valid latitude and longitude are configured. To personalize a local debug build, create this file only if it does not already exist.

```sh
mkdir -p app/src/debug/assets
cp -n slate-local.properties.example app/src/debug/assets/slate-local.properties
```

Edit the local copy and rebuild. All fields are optional. Use a nickname for `displayName`, a city name for `weatherLabel` and approximate city-center coordinates in decimal degrees for `latitude` and `longitude`. Do not enter a street address or credentials. The sample contains only empty values.

**A personalized debug APK embeds this file in readable form.** Keep that APK private. Build distributable artifacts from a reviewed, clean checkout without the local file. The debug overlay is excluded from standard release builds. Share a reviewed Git archive instead of compressing your working folder.

When Terminal weather is enabled, the app sends the configured coordinates to Open-Meteo over HTTPS and displays the returned temperature and conditions. The greeting name stays local. The launcher checks network connectivity and uses Android's package manager to find TV apps and artwork.

On Fire TV an optional accessibility service observes window changes to redirect Amazon Home to mosaicTV. It does not request window content. Review `HomeRedirectService.kt` and `home_redirect_service.xml` before enabling it in system accessibility settings. Disable it there to stop automatic redirection. The Fire TV Home command temporarily returns to Amazon Home. Input visibility depends on the hardware.

## Third-party materials

- Weather data by [Open-Meteo](https://open-meteo.com/), available under [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/). mosaicTV truncates temperatures to integers and maps codes to short descriptions. Review the [API terms](https://open-meteo.com/en/terms) before distribution or commercial use.
- The Gradle wrapper includes its upstream license. Retain its notices. Review Kotlin, AndroidX, Compose and transitive dependency notices for any distribution of binaries.
- The app uses system fonts and reads installed apps' icons and banners at runtime. App names, logos and artwork belong to their respective owners. The source contains a drawn ESPN fallback mark and banner color processing. Confirm permission or replace these before publication. Check the launcher icon and banner provenance too. No affiliation with the listed services is implied.

## Project license

A project license has not been selected. Third-party licenses apply separately.
