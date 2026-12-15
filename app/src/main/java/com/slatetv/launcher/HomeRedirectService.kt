package com.slatetv.launcher

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent

/** Fire OS ignores the default HOME activity, so reopen this launcher over Amazon Home. */
class HomeRedirectService : AccessibilityService() {
    private val handler = Handler(Looper.getMainLooper())
    private val redirect = Runnable { openHome() }
    private var settingsSeenAt = -SETTINGS_GRACE_MS

    override fun onServiceConnected() {
        if (SystemClock.elapsedRealtime() < BOOT_WINDOW_MS) openHome()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val packageName = event.packageName?.toString() ?: return
        val className = event.className?.toString() ?: return
        val now = SystemClock.uptimeMillis()
        if (SETTINGS_APPS.any { packageName.startsWith(it) }) settingsSeenAt = now
        handler.removeCallbacks(redirect)
        if (!AMAZON_LAUNCHER.equals(packageName) || !className.contains(AMAZON_HOME)) return
        if (now - settingsSeenAt < SETTINGS_GRACE_MS) return
        handler.post(redirect)
    }

    override fun onInterrupt() = Unit

    private fun openHome() {
        if (nativeHomeActive) return
        startActivity(
            Intent(this, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_ANIMATION),
        )
    }

    companion object {
        // Process-local opt-out. Returning to mosaicTV restores the usual Home behavior.
        var nativeHomeActive = false
        const val AMAZON_LAUNCHER = "com.amazon.tv.launcher"
        private const val AMAZON_HOME = "HomeActivity"
        private val SETTINGS_APPS = listOf("com.amazon.tv.settings", "com.amazon.tv.quicksettings")
        private const val SETTINGS_GRACE_MS = 2_000L
        private const val BOOT_WINDOW_MS = 3 * 60_000L
    }
}
