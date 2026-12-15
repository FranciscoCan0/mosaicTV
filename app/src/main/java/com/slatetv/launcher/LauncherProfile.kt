package com.slatetv.launcher

import android.content.res.AssetManager
import androidx.compose.runtime.staticCompositionLocalOf
import java.io.IOException
import java.util.Properties

internal val LocalProfile = staticCompositionLocalOf { LauncherProfile() }

data class WeatherPlace(val latitude: Double, val longitude: Double, val label: String)

internal data class LauncherProfile(val displayName: String = "", val weather: WeatherPlace? = null) {
    companion object {
        fun load(assets: AssetManager): LauncherProfile = try {
            val properties = Properties()
            assets.open("slate-local.properties").bufferedReader().use { properties.load(it) }
            parse(properties)
        } catch (_: IOException) {
            LauncherProfile()
        } catch (_: IllegalArgumentException) {
            LauncherProfile()
        }

        fun parse(values: Properties): LauncherProfile {
            val name = values.getProperty("displayName", "").trim().take(16)
            val lat = values.getProperty("latitude")?.trim()?.toDoubleOrNull()
            val lon = values.getProperty("longitude")?.trim()?.toDoubleOrNull()
            val label = values.getProperty("weatherLabel", "").trim().take(28)
            val place = if (lat != null && lat in -90.0..90.0 && lon != null && lon in -180.0..180.0) {
                WeatherPlace(lat, lon, label.ifBlank { "LOCAL" })
            } else null
            return LauncherProfile(name, place)
        }
    }
}
