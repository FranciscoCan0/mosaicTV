package com.slatetv.launcher

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.slatetv.launcher.apps.InstalledAppsRepository
import com.slatetv.launcher.apps.HomeAppCatalog
import com.slatetv.launcher.ui.home.themes.TerminalBoot
import android.view.KeyEvent
import com.slatetv.launcher.apps.LaunchableApp
import com.slatetv.launcher.ui.home.SlateHomeScreen
import com.slatetv.launcher.ui.home.HomeTheme
import com.slatetv.launcher.ui.home.HomeThemePreferences
import com.slatetv.launcher.ui.home.ThemeOptions
import com.slatetv.launcher.weather.CurrentWeather
import com.slatetv.launcher.weather.WeatherRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import java.time.LocalDateTime

class MainActivity : ComponentActivity() {
    private val appsRepository by lazy {
        InstalledAppsRepository(packageManager, packageName)
    }
    private var refreshAppsKey by mutableIntStateOf(0)

    private companion object {
        var launcherStarted = false
    }
    private var booting by mutableStateOf(false)
    private var skippedKey: Int? = null

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (booting || (skippedKey == event.keyCode && (event.action == KeyEvent.ACTION_UP || event.repeatCount > 0))) {
            skippedKey = if (event.action == KeyEvent.ACTION_UP) null else event.keyCode
            booting = false
            return true
        }
        return super.dispatchKeyEvent(event)
    }

    override fun onStop() {
        booting = false
        super.onStop()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val initialTheme = HomeThemePreferences.loadTheme(this)
        val initialOptions = HomeThemePreferences.loadOptions(this)
        booting = !launcherStarted && savedInstanceState == null &&
            initialTheme == HomeTheme.RetroTerminal && initialOptions.terminalBoot && !initialOptions.reducedMotion
        launcherStarted = true
        val profile = LauncherProfile.load(assets)
        setContent {
            var installedApps by remember { mutableStateOf<List<LaunchableApp>?>(null) }
            var currentTime by remember { mutableStateOf(LocalDateTime.now()) }
            var activeTheme by remember { mutableStateOf(initialTheme) }
            var themeOptions by remember { mutableStateOf(initialOptions) }
            var slotPackages by remember { mutableStateOf(HomeThemePreferences.loadSlots(this@MainActivity)) }
            var weather by remember { mutableStateOf<CurrentWeather?>(null) }
            var weatherMessage by remember { mutableStateOf("CHECKING WEATHER") }
            var refreshWeather by remember { mutableIntStateOf(0) }
            fun selectTheme(theme: HomeTheme) {
                activeTheme = theme
                HomeThemePreferences.saveTheme(this@MainActivity, theme)
            }
            fun updateThemeOptions(options: ThemeOptions) {
                themeOptions = options
                HomeThemePreferences.saveOptions(this@MainActivity, options)
            }
            LaunchedEffect(activeTheme, refreshWeather, refreshAppsKey) {
                val place = profile.weather ?: return@LaunchedEffect
                if (activeTheme != HomeTheme.RetroTerminal) return@LaunchedEffect
                while (isActive) {
                    weatherMessage = "CHECKING WEATHER"
                    weather = try {
                        WeatherRepository.load(place)
                    } catch (e: kotlinx.coroutines.CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        null
                    }
                    weatherMessage = if (weather == null) "WEATHER UNAVAILABLE" else ""
                    delay(if (weather == null) 60_000L else 15 * 60_000L)
                }
            }

            LaunchedEffect(refreshAppsKey) {
                installedApps = appsRepository.loadLaunchableApps()
            }
            LaunchedEffect(Unit) {
                while (true) {
                    currentTime = LocalDateTime.now()
                    delay(1_000)
                }
            }
            androidx.compose.runtime.CompositionLocalProvider(LocalProfile provides profile) {
                if (booting) {
                    TerminalBoot(installedApps != null) { booting = false }
                    return@CompositionLocalProvider
                }
                SlateHomeScreen(
                    favoriteApps = remember(installedApps, slotPackages) {
                        installedApps?.let { HomeAppCatalog.createItems(it, slotPackages) }.orEmpty()
                    },
                    installedApps = installedApps.orEmpty(),
                    onSlotChanged = { index, packageName ->
                        slotPackages = slotPackages.toMutableList().also { it[index] = packageName }
                        HomeThemePreferences.saveSlot(this@MainActivity, index, packageName)
                    },
                    currentTime = currentTime,
                    weather = weather,
                    weatherMessage = weatherMessage,
                    activeTheme = activeTheme,
                    onThemeChanged = ::selectTheme,
                    options = themeOptions,
                    onOptionsChanged = ::updateThemeOptions,
                    onLaunchApp = ::launchApp,
                    onRequestWeather = { refreshWeather++ },
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        HomeRedirectService.nativeHomeActive = false
        refreshAppsKey++
    }

    private fun launchApp(app: LaunchableApp) {
        val launchIntent = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
            .setClassName(app.packageName, app.activityName)

        try {
            startActivity(launchIntent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, "${app.label} is unavailable", Toast.LENGTH_SHORT).show()
        }
    }
}
