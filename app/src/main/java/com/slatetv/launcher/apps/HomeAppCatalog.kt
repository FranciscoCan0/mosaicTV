package com.slatetv.launcher.apps

data class HomeAppItem(
    val label: String,
    val installedApp: LaunchableApp?,
    val offerInstall: Boolean = false,
)

/** The user's requested home lineup, matched to real launchable apps when present. */
object HomeAppCatalog {
    const val ESPN_TV = "com.espn.gtv"
    const val ESPN_PLAY = "com.espn.score_center"
    private val preferredLabels = listOf(
        "YouTube",
        "YouTube TV",
        "Paramount+",
        "Netflix",
        "Peacock",
        "Prime Video",
        "Hulu",
        "ESPN",
    )

    const val SLOT_COUNT = 8

    /** [slotPackages] holds the user's chosen package per slot; only apps actually installed are used. */
    fun createItems(installedApps: List<LaunchableApp>, slotPackages: List<String?> = emptyList()): List<HomeAppItem> =
        preferredLabels.mapIndexed { index, label ->
            val chosen = slotPackages.getOrNull(index)?.let { pkg -> installedApps.firstOrNull { it.packageName == pkg } }
            if (chosen != null) HomeAppItem(chosen.label, chosen)
            else if (label == "ESPN") {
                val espn = installedApps.firstOrNull { it.packageName == ESPN_TV }
                    ?: installedApps.firstOrNull { it.packageName == ESPN_PLAY }
                HomeAppItem(label, espn, offerInstall = espn == null)
            } else HomeAppItem(label, installedApps.firstOrNull { matches(label, it.label) })
        }

    private fun matches(preferred: String, installed: String): Boolean {
        val normalized = installed.lowercase().filter(Char::isLetterOrDigit)
        return when (preferred) {
            "YouTube" -> normalized == "youtube" || normalized == "youtubeandroidtv"
            "YouTube TV" -> normalized.contains("youtubetv")
            "Paramount+" -> normalized.contains("paramount")
            "Hulu" -> normalized.contains("hulu")
            "Peacock" -> normalized.contains("peacock")
            "Prime Video" -> normalized.contains("primevideo") || normalized.contains("amazonvideo")
            "Netflix" -> normalized.contains("netflix")
            else -> false
        }
    }
}
