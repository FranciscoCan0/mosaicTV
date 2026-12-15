package com.slatetv.launcher.weather

import com.slatetv.launcher.WeatherPlace
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class CurrentWeather(
    val temperatureF: Int,
    val summary: String,
    val locationLabel: String? = null,
)

object WeatherRepository {
    // City center works on Fire TV without a GPS provider or permission prompt.
    suspend fun load(place: WeatherPlace): CurrentWeather = withContext(Dispatchers.IO) {
        val url = URL(
            "https://api.open-meteo.com/v1/forecast" +
                "?latitude=${place.latitude}&longitude=${place.longitude}" +
                "&current=temperature_2m,weather_code,is_day&temperature_unit=fahrenheit&timezone=auto",
        )
        val connection = (url.openConnection() as HttpURLConnection).apply {
            connectTimeout = 8_000
            readTimeout = 8_000
            requestMethod = "GET"
        }
        try {
            val response = connection.inputStream.bufferedReader().use { it.readText() }
            val current = JSONObject(response).getJSONObject("current")
            CurrentWeather(
                temperatureF = current.getDouble("temperature_2m").toInt(),
                summary = describeCode(current.getInt("weather_code")),
                locationLabel = place.label,
            )
        } finally {
            connection.disconnect()
        }
    }

    private fun describeCode(code: Int): String = when (code) {
        0 -> "CLEAR"
        1, 2 -> "PARTLY CLOUDY"
        3 -> "CLOUDY"
        45, 48 -> "FOG"
        51, 53, 55, 56, 57 -> "DRIZZLE"
        61, 63, 65, 66, 67 -> "RAIN"
        71, 73, 75, 77 -> "SNOW"
        80, 81, 82 -> "SHOWERS"
        85, 86 -> "SNOW SHOWERS"
        95, 96, 99 -> "THUNDERSTORMS"
        else -> "CONDITIONS UNKNOWN"
    }
}
