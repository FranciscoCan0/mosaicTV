package com.slatetv.launcher.ui.home

import android.view.KeyEvent
import com.slatetv.launcher.apps.HomeAppCatalog
import com.slatetv.launcher.apps.LaunchableApp
import org.junit.Test
import java.util.Properties
import com.slatetv.launcher.LauncherProfile

class ActivationTest {
    @Test fun oneActivationPerPressIncludingHeldKeys() {
        for (key in listOf(KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_NUMPAD_ENTER,
            KeyEvent.KEYCODE_SPACE, KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_BUTTON_A)) {
            var count = 0
            repeat(2) { press ->
                for (repeat in 0..3) {
                    check(handleActivation(key, KeyEvent.ACTION_DOWN, repeat) { count++ })
                }
                check(handleActivation(key, KeyEvent.ACTION_UP, 0) { count++ })
                check(count == press + 1)
            }
        }
    }

    @Test fun arrowsPassThroughWithoutActivation() {
        for (key in listOf(KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_DPAD_DOWN,
            KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_RIGHT)) {
            for (action in listOf(KeyEvent.ACTION_DOWN, KeyEvent.ACTION_UP)) {
                check(!handleActivation(key, action, 0) { error("Unexpected activation") })
            }
        }
    }

    @Test fun missingAndRetiredThemesUseDefault() {
        for (name in listOf(null, "Cyberpunk", "VintageAnalog", "unknown")) {
            check(HomeThemePreferences.resolveTheme(name) == HomeTheme.AppGrid)
        }
        for (theme in HomeTheme.entries) {
            check(HomeThemePreferences.resolveTheme(theme.name) == theme)
        }
    }

    @Test fun originalSevenThenEspn() {
        val labels = listOf("YouTube", "YouTube TV", "Paramount+", "Netflix", "Peacock", "Prime Video", "Hulu", "ESPN")
        val apps = (labels + "Other").reversed().map { LaunchableApp(if (it == "ESPN") HomeAppCatalog.ESPN_TV else it, "Main", it) }
        val items = HomeAppCatalog.createItems(apps + apps)
        check(items.map { it.label } == labels)
        check(items.map { it.installedApp?.label } == labels)
    }

    @Test fun missingFavoritesAreNeverReplaced() {
        val items = HomeAppCatalog.createItems(listOf(LaunchableApp("other", "Main", "Spotify")))
        check(items.map { it.offerInstall } == List(7) { false } + true)
        check(items.size == 8 && items.all { it.installedApp == null })
    }

    @Test fun espnUsesVerifiedPackageAndResolvedActivity() {
        val fake = LaunchableApp("other", "Main", "ESPN")
        val real = LaunchableApp(HomeAppCatalog.ESPN_TV, "StartupActivity", "ESPN for Fire TV")
        check(HomeAppCatalog.createItems(listOf(fake)).last().offerInstall)
        check(HomeAppCatalog.createItems(listOf(fake, real)).last().installedApp == real)
    }

    @Test fun greetingChangesAtLocalBoundaries() {
        val periods = listOf("night", "morning", "afternoon", "evening", "night")
        check(listOf(0, 5, 12, 17, 22).map {
            com.slatetv.launcher.ui.home.themes.greetingFor(it)
        } == periods.map { "Good $it." })
    }

    @Test fun noWeatherRequestsWithoutValidOptIn() {
        val values = Properties()
        check(LauncherProfile.parse(values) == LauncherProfile())
        values.setProperty("displayName", "Guest")
        values.setProperty("latitude", "0")
        check(LauncherProfile.parse(values).weather == null)
        for (invalid in listOf("NaN", "181", "", "invalid")) {
            values.setProperty("longitude", invalid)
            check(LauncherProfile.parse(values).weather == null)
        }
        values.setProperty("longitude", "0")
        val configured = LauncherProfile.parse(values)
        check(configured.weather != null && configured.displayName == "Guest")
    }
}
