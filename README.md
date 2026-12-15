# mosaicTV

A simple home screen for Fire TV and Android TV. Pick a two-row app grid or a minimalist Terminal view, then use your remote to open your favorite streaming apps.

**Fire TV Downloader code: `8743245`** · [Use the short link](http://aftv.news/8743245)

**[Download mosaicTV.apk](https://github.com/guzmanJoseph/mosaicTV/releases/latest/download/mosaicTV.apk)** · [All releases](https://github.com/guzmanJoseph/mosaicTV/releases) · [Installation help](#installation-help)

**Works on** Android TV 8.0 or newer and Android-based Fire TV devices that support APK installation (API 26+). Apple TV, Roku and non-Android Fire TVs are unsupported.

## Install on Fire TV or Fire TV Stick

You can install mosaicTV with just your Fire TV remote.

1. Install **Downloader by AFTVnews** from the Amazon Appstore.
2. Open Downloader, select its address box, enter **8743245**, and choose **Go**. This opens the mosaicTV APK download.

   Short link: [aftv.news/8743245](http://aftv.news/8743245)

   Direct link: [Download mosaicTV.apk](https://github.com/guzmanJoseph/mosaicTV/releases/latest/download/mosaicTV.apk)

3. If Fire TV says installation is blocked or the **Install** button is unavailable, allow Downloader to install apps. On many devices go to **Settings → My Fire TV → Developer Options → Install unknown apps → Downloader** and turn Downloader on. If Developer Options is hidden, open **Settings → My Fire TV → About**, highlight your device name, and press **Select** seven times. Menu names can vary by Fire OS version.
4. Return to Downloader, open **Downloads**, select `mosaicTV.apk`, then choose **Install → Open**.
5. After installation, you can turn off **Install unknown apps → Downloader**. Turning off Developer Options after installation doesn't prevent the installed app from launching.

### Opening mosaicTV and Fire TV startup

Find mosaicTV under **Your Apps** and open it like any other app. Installing it does not replace Amazon Home or guarantee that mosaicTV opens automatically at startup.

If your Fire TV supports it, you can enable mosaicTV's optional home redirect under **Settings → Accessibility → Installed Services**. Fire OS support varies. Slate TV is a separate older app. If its accessibility home redirect is enabled too, turn it off to avoid conflicts. To return to Amazon Home, disable mosaicTV's redirect in Accessibility settings.

## Install on Android TV or Google TV

1. Open this page in a browser on your TV and select **[Download mosaicTV.apk](https://github.com/guzmanJoseph/mosaicTV/releases/latest/download/mosaicTV.apk)**. You can also use Downloader with the address above, or transfer the APK from your phone or computer.
2. Open the APK. If prompted, allow the browser or file manager you used to install apps.
3. Select **Install → Open**, then turn off that installation permission.

## First steps

- **Choose your layout.** Open **Settings → Appearance → Home Screen Theme**. Highlight **App Grid** or **Terminal** and press **OK** to save.
- **Open an app.** Use the arrow buttons to move, **OK** to select, and **Back** to return. Streaming apps and subscriptions are separate.
- **Update mosaicTV.** Download the latest APK from this page and install it over your existing release. Keep the app installed to retain your preferences.

### Make mosaicTV your home screen

**Fire TV:** You can always open mosaicTV from **Your Apps**. If your device supports it, enable **mosaicTV home redirect** under **Accessibility**. This optional service detects when Amazon Home opens and brings mosaicTV forward. It does not read screen content. Disable any previous home redirect first. Turn the service off to restore normal Home behavior. Some Fire OS versions restrict this feature.

**Android TV:** If pressing Home offers a choice, select **mosaicTV**. Some devices also let you choose a launcher under **Settings → Apps → Default apps → Home app**. Select your original launcher there to switch back.

## Installation help

| Problem | What to do |
| --- | --- |
| I downloaded a ZIP file | Open [Releases](https://github.com/guzmanJoseph/mosaicTV/releases), expand **Assets**, and select **mosaicTV.apk**. The ZIP contains source code. |
| The download link gives a 404 | Check [Releases](https://github.com/guzmanJoseph/mosaicTV/releases) for an APK. If it's missing, [report it here](https://github.com/guzmanJoseph/mosaicTV/issues). |
| The TV blocks installation | Check the device requirements above and the installation permission for the app that opened the APK. Menu names vary by model. |
| A tile says Unavailable | Install the corresponding streaming app from your TV's app store, then reopen mosaicTV. |
| Home still opens the original launcher | Follow the optional home screen setup above. Some TVs only support opening mosaicTV as an app. |

[Report a problem or suggest a feature](https://github.com/guzmanJoseph/mosaicTV/issues). Include your device model and software version. Leave out account details and private screenshots.

## Privacy

The public APK needs no mosaicTV account. It checks connectivity and looks up installed TV apps and their artwork. Weather is disabled in the public build. Developers can opt in with a local configuration, which sends the chosen coordinates to Open-Meteo.

<details>
<summary><strong>For developers — build, test and configure mosaicTV</strong></summary>

### Build from source

On GitHub, choose **Code → Download ZIP** and extract it, or clone the repository. Run the commands below from the project root. This source tree does not include a prebuilt APK.

### Requirements

- Android Studio with a JDK 25 toolchain or an equivalent command-line setup
- Android SDK Platform 37, Android SDK Build Tools and Platform Tools including ADB
- An Android TV emulator or TV device running API 26 or newer.
- Network access for the first build to download Gradle and dependencies

Set the SDK location in Android Studio or set `ANDROID_HOME`. Keep machine-specific paths in the ignored `local.properties` file. Use the included Gradle wrapper. On Windows, substitute `gradlew.bat` for `./gradlew`.

### Build and check

```sh
chmod +x gradlew
./gradlew assembleDebug
./gradlew testDebugUnitTest lintDebug
./gradlew assembleRelease
```

The debug APK is at `app/build/outputs/apk/debug/app-debug.apk`. Release output is under `app/build/outputs/apk/release/`. The project has no release signing credentials. Sign a release privately before distributing it.

### Install a development build with ADB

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

The public package is `com.mosaictv.launcher`. Older Slate TV builds use a separate package and retain their own settings.

### Privacy and local configuration

A fresh checkout runs without an account, API key, name or location. Weather stays off until a valid latitude and longitude are configured. To personalize a local debug build, create this file only if it does not already exist.

```sh
mkdir -p app/src/debug/assets
cp -n slate-local.properties.example app/src/debug/assets/slate-local.properties
```

Edit the local copy and rebuild. All fields are optional. Use a nickname for `displayName`, a city name for `weatherLabel` and approximate city-center coordinates in decimal degrees for `latitude` and `longitude`. Do not enter a street address or credentials. The sample contains only empty values.

**A personalized debug APK embeds this file in readable form.** Keep that APK private. Build distributable artifacts from a reviewed, clean checkout without the local file. The debug overlay is excluded from standard release builds. Share a reviewed Git archive instead of compressing your working folder.

When Terminal weather is enabled, the app sends the configured coordinates to Open-Meteo over HTTPS and displays the returned temperature and conditions. The greeting name stays local. The launcher checks network connectivity and uses Android's package manager to find TV apps and artwork.

On Fire TV an optional accessibility service observes window changes to redirect Amazon Home to mosaicTV. It does not request window content. Review `HomeRedirectService.kt` and `home_redirect_service.xml` before enabling it in system accessibility settings. Disable it there to stop automatic redirection. The Fire TV Home command temporarily returns to Amazon Home. Input visibility depends on the hardware.

</details>

## Third-party materials

- Weather data by [Open-Meteo](https://open-meteo.com/), available under [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/). mosaicTV truncates temperatures to integers and maps codes to short descriptions. Review the [API terms](https://open-meteo.com/en/terms) before distribution or commercial use.
- The Gradle wrapper includes its upstream license. Retain its notices. Review Kotlin, AndroidX, Compose and transitive dependency notices for any distribution of binaries.
- The app uses system fonts and reads installed apps' icons and banners at runtime. App names, logos and artwork belong to their respective owners. The source contains a drawn ESPN fallback mark and banner color processing. Confirm permission or replace these before publication. Check the launcher icon and banner provenance too. No affiliation with the listed services is implied.

## Project license

A project license has not been selected. Third-party licenses apply separately.
