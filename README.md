# mosaicTV

A simple home screen for Fire TV and Android TV. Pick a two-row app grid or a minimalist Terminal view, then use your remote to open your favorite streaming apps.

**Fire TV Downloader code: `8743245`** · [Use the short link](http://aftv.news/8743245)

**[Download mosaicTV.apk](https://github.com/guzmanJoseph/mosaicTV/releases/latest/download/mosaicTV.apk)** · [All releases](https://github.com/guzmanJoseph/mosaicTV/releases) · [Installation help](#installation-help)

## Screenshots

### Terminal

![mosaicTV Terminal theme](docs/screenshots/terminal.png)

### App Grid

![mosaicTV App Grid](docs/screenshots/app-grid.png)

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

### Make mosaicTV open at startup

**Android TV:** If pressing Home offers a choice, select mosaicTV. Some devices also let you choose a launcher under **Settings → Apps → Default apps → Home app**. Select your original launcher there to switch back.

**Fire TV:** First open mosaicTV once from **Your Apps**. On Fire OS versions that list accessibility services, open **Settings → Accessibility → Installed Services** and enable **mosaicTV home redirect**. If it is listed and enabled, restart the Fire TV to test startup.

Some Fire OS versions omit third-party services from the Accessibility menu. You can enable the service from a computer with ADB instead:

1. Enable **Developer Options → ADB Debugging** on Fire TV. Connect the Fire TV and computer to the same trusted network.
2. Install [Android SDK Platform Tools](https://developer.android.com/tools/releases/platform-tools) on the computer. Open Terminal or a command prompt and connect to the IP shown on Fire TV under **Settings → My Fire TV → About → Network**.

   ```sh
   adb connect <FIRE_TV_IP>:5555
   adb devices
   ```

3. Accept the debugging prompt on the TV. Confirm `adb devices` shows the Fire TV as `device`, then enable mosaicTV's service:

   ```sh
   adb -s <FIRE_TV_IP>:5555 shell settings put secure enabled_accessibility_services com.mosaictv.launcher/com.slatetv.launcher.HomeRedirectService
   adb -s <FIRE_TV_IP>:5555 shell settings put secure accessibility_enabled 1
   ```

   If other accessibility services are enabled, this command replaces that list. Re-enable those services in Fire TV settings afterward if needed.

4. Restart Fire TV and check whether mosaicTV opens. The service starts mosaicTV when Fire OS reconnects it after boot. Startup behavior can vary by Fire OS version.
5. Turn **ADB Debugging** off after setup. The accessibility setting remains saved. If you later uninstall mosaicTV, return to Amazon Home and disable its redirect first.

If startup does not work, open mosaicTV from **Your Apps**. Amazon Home remains available by disabling the redirect service or uninstalling mosaicTV.

## Installation help

| Problem | What to do |
| --- | --- |
| I downloaded a ZIP file | Open [Releases](https://github.com/guzmanJoseph/mosaicTV/releases), expand **Assets**, and select **mosaicTV.apk**. The ZIP contains source code. |
| The download link gives a 404 | Check [Releases](https://github.com/guzmanJoseph/mosaicTV/releases) for an APK. If it's missing, [report it here](https://github.com/guzmanJoseph/mosaicTV/issues). |
| The TV blocks installation | Check the device requirements above and the installation permission for the app that opened the APK. Menu names vary by model. |
| I can't see mosaicTV in Accessibility | Open it once from Your Apps, or use the ADB steps above. |
| A tile says Unavailable | Install the corresponding streaming app from your TV's app store, then reopen mosaicTV. |
| Amazon Home still appears after reboot | Confirm the ADB commands completed, the service is installed, and restart once more. Fire OS may restrict startup on some devices. |

[Report a problem or suggest a feature](https://github.com/guzmanJoseph/mosaicTV/issues). Include your device model and software version. Leave out account details and private screenshots.


