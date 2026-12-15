package com.slatetv.launcher.ui.home.themes

import com.slatetv.launcher.apps.HomeAppItem
import com.slatetv.launcher.apps.LaunchableApp
import com.slatetv.launcher.weather.CurrentWeather
import com.slatetv.launcher.ui.home.ThemeOptions
import java.time.LocalDateTime

data class ThemeHomeData(
    val favoriteApps: List<HomeAppItem>,
    val currentTime: LocalDateTime,
    val weather: CurrentWeather?,
    val weatherMessage: String,
    val selectedIndex: Int,
    val options: ThemeOptions,
    val isPreview: Boolean,
    val onSelect: (Int) -> Unit,
    val onLaunch: (LaunchableApp) -> Unit,
    val onOpenSettings: () -> Unit,
    val onRequestWeather: () -> Unit,
)
