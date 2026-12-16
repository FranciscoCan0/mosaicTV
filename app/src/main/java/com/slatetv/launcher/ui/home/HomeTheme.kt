package com.slatetv.launcher.ui.home

import android.content.Context
import com.slatetv.launcher.apps.HomeAppCatalog

enum class HomeTheme(val title: String, val description: String) {
    RetroTerminal("Terminal", "Monospace type and a mint-green selection."),
    AppGrid("App Grid", "A cinematic home for the apps installed on this TV."),
}

data class ThemeOptions(
    val terminalBoot: Boolean = true,
    val cinematicShelf: Boolean = false,
    val reducedMotion: Boolean = false,
)

object HomeThemePreferences {
    private const val FILE = "home_theme_preferences"
    private const val THEME = "selected_theme"
    private const val BOOT = "terminal_boot"
    private const val SHELF = "cinematic_shelf"
    private const val REDUCED_MOTION = "reduced_motion"
    private const val SLOT = "home_slot_"

    internal fun resolveTheme(name: String?): HomeTheme =
        HomeTheme.entries.firstOrNull { it.name == name } ?: HomeTheme.AppGrid

    fun loadTheme(context: Context): HomeTheme =
        resolveTheme(runCatching { preferences(context).getString(THEME, null) }.getOrNull())

    fun saveTheme(context: Context, theme: HomeTheme) {
        preferences(context).edit().putString(THEME, theme.name).apply()
    }

    fun loadOptions(context: Context) = ThemeOptions(
        terminalBoot = preferences(context).getBoolean(BOOT, true),
        cinematicShelf = preferences(context).getBoolean(SHELF, false),
        reducedMotion = preferences(context).getBoolean(REDUCED_MOTION, false),
    )

    fun saveOptions(context: Context, options: ThemeOptions) {
        preferences(context).edit()
            .putBoolean(BOOT, options.terminalBoot)
            .putBoolean(SHELF, options.cinematicShelf)
            .putBoolean(REDUCED_MOTION, options.reducedMotion)
            .apply()
    }

    fun loadSlots(context: Context): List<String?> =
        List(HomeAppCatalog.SLOT_COUNT) { preferences(context).getString("$SLOT$it", null) }

    fun saveSlot(context: Context, index: Int, packageName: String?) {
        preferences(context).edit().putString("$SLOT$index", packageName).apply()
    }

    private fun preferences(context: Context) =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
}
