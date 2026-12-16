package com.slatetv.launcher.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material3.Text
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.slatetv.launcher.apps.HomeAppItem
import com.slatetv.launcher.apps.LaunchableApp
import com.slatetv.launcher.ui.home.themes.AppGridHome
import com.slatetv.launcher.ui.home.themes.RetroTerminalHome
import com.slatetv.launcher.ui.home.themes.ThemeHomeData
import com.slatetv.launcher.weather.CurrentWeather
import kotlinx.coroutines.delay
import java.time.LocalDateTime

private enum class Screen { Home, Settings, Inputs, Appearance, HomeApps, ThemePicker, ThemePreview }

@Composable
fun SlateHomeScreen(
    favoriteApps: List<HomeAppItem>,
    installedApps: List<LaunchableApp>,
    onSlotChanged: (Int, String?) -> Unit,
    currentTime: LocalDateTime,
    weather: CurrentWeather?,
    weatherMessage: String,
    activeTheme: HomeTheme,
    onThemeChanged: (HomeTheme) -> Unit,
    options: ThemeOptions,
    onOptionsChanged: (ThemeOptions) -> Unit,
    onLaunchApp: (LaunchableApp) -> Unit,
    onRequestWeather: () -> Unit,
) {
    var screen by rememberSaveable { mutableStateOf(Screen.Home) }
    var draftTheme by remember { mutableStateOf(activeTheme) }
    var selections by remember { mutableStateOf(HomeTheme.values().associateWith { 0 }) }
    var idleSaver by rememberSaveable { mutableStateOf(false) }
    var lastInteraction by remember { mutableIntStateOf(0) }
    val isPreview = screen == Screen.ThemePreview

    BackHandler(enabled = screen != Screen.Home) {
        screen = when (screen) {
            Screen.ThemePreview -> Screen.ThemePicker
            Screen.ThemePicker -> Screen.Appearance
            Screen.Appearance, Screen.Inputs, Screen.HomeApps -> Screen.Settings
            Screen.Settings -> Screen.Home
            Screen.Home -> Screen.Home
        }
    }
    LaunchedEffect(screen, lastInteraction) {
        if (screen == Screen.Home && !isPreview) {
            delay(5 * 60 * 1000L)
            idleSaver = true
        }
    }

    Box(
        Modifier.fillMaxSize()
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                if (idleSaver) {
                    idleSaver = false
                    lastInteraction++
                    true
                } else {
                    lastInteraction++
                    false
                }
            },
    ) {
        when (screen) {
            Screen.Home -> HomeThemeLayout(
                theme = activeTheme,
                favoriteApps = favoriteApps,
                currentTime = currentTime,
                weather = weather,
                weatherMessage = weatherMessage,
                options = options,
                selectedIndex = selections[activeTheme] ?: 0,
                isPreview = false,
                onSelect = { selections = selections + (activeTheme to it) },
                onLaunchApp = onLaunchApp,
                onOpenSettings = {
                    draftTheme = activeTheme
                    screen = Screen.Settings
                },
                onRequestWeather = onRequestWeather,
            )
            Screen.Settings -> SettingsHome(
                onAppearance = { screen = Screen.Appearance },
                onHomeApps = { screen = Screen.HomeApps },
                onInputs = { screen = Screen.Inputs },
                onLeave = { screen = Screen.Home },
            )
            Screen.Inputs -> InputsScreen { screen = Screen.Settings }
            Screen.HomeApps -> HomeAppsSettings(favoriteApps, installedApps, onSlotChanged)
            Screen.Appearance -> AppearanceSettings(
                theme = activeTheme,
                options = options,
                onThemePicker = {
                    draftTheme = activeTheme
                    screen = Screen.ThemePicker
                },
                onOptions = onOptionsChanged,
            )
            Screen.ThemePicker -> ThemePickerScreen(
                activeTheme = activeTheme,
                onChoose = onThemeChanged,
                onPreview = {
                    draftTheme = it
                    screen = Screen.ThemePreview
                },
                onDone = { screen = Screen.Home },
            )
            Screen.ThemePreview -> {
                HomeThemeLayout(
                    theme = draftTheme,
                    favoriteApps = favoriteApps,
                    currentTime = currentTime,
                    weather = weather,
                    weatherMessage = weatherMessage,
                    options = options,
                    selectedIndex = selections[draftTheme] ?: 0,
                    isPreview = true,
                    onSelect = { selections = selections + (draftTheme to it) },
                    onLaunchApp = {},
                    onOpenSettings = {},
                    onRequestWeather = onRequestWeather,
                )
            }
        }
        if (idleSaver && screen == Screen.Home) IdleScreensaver(currentTime, activeTheme)
    }
}

@Composable
private fun HomeThemeLayout(
    theme: HomeTheme,
    favoriteApps: List<HomeAppItem>,
    currentTime: LocalDateTime,
    weather: CurrentWeather?,
    weatherMessage: String,
    options: ThemeOptions,
    selectedIndex: Int,
    isPreview: Boolean,
    onSelect: (Int) -> Unit,
    onLaunchApp: (LaunchableApp) -> Unit,
    onOpenSettings: () -> Unit,
    onRequestWeather: () -> Unit,
) {
    val data = ThemeHomeData(
        favoriteApps = favoriteApps,
        currentTime = currentTime,
        weather = weather,
        weatherMessage = weatherMessage,
        selectedIndex = selectedIndex,
        options = options,
        isPreview = isPreview,
        onSelect = onSelect,
        onLaunch = onLaunchApp,
        onOpenSettings = onOpenSettings,
        onRequestWeather = onRequestWeather,
    )
    AnimatedContent(
        targetState = theme,
        transitionSpec = {
            fadeIn(tween(if (options.reducedMotion) 0 else 210)) togetherWith
                fadeOut(tween(if (options.reducedMotion) 0 else 150))
        },
        label = "home-theme-transition",
    ) { target ->
        when (target) {
            HomeTheme.RetroTerminal -> RetroTerminalHome(data)
            HomeTheme.AppGrid -> AppGridHome(data)
        }
    }
}

@Composable
private fun IdleScreensaver(time: LocalDateTime, theme: HomeTheme) {
    val tint = when (theme) {
        HomeTheme.RetroTerminal -> Color(0xFF42FF91)
        HomeTheme.AppGrid -> Color(0xFF55A9CB)
    }
    Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
        Box(Modifier.fillMaxSize().background(Brush.radialGradient(listOf(tint.copy(alpha = .15f), Color.Transparent))))
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text(time.format(java.time.format.DateTimeFormatter.ofPattern("h:mm", java.util.Locale.getDefault())),
                color = Color.White, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Light, fontSize = 74.sp)
            Spacer(Modifier.height(8.dp))
            Text(time.format(java.time.format.DateTimeFormatter.ofPattern("EEEE, MMMM d", java.util.Locale.getDefault())).uppercase(),
                color = Color(0xFFB7BBC2), fontFamily = FontFamily.Monospace, fontSize = 13.sp, letterSpacing = 1.5.sp)
        }
    }
}
