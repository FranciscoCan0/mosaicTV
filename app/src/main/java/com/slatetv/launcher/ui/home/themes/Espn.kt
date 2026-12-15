package com.slatetv.launcher.ui.home.themes

import android.app.AlertDialog
import android.graphics.Bitmap
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.slatetv.launcher.apps.HomeAppCatalog
import com.slatetv.launcher.apps.HomeAppItem

internal fun HomeAppItem.activate(context: Context, data: ThemeHomeData) {
    if (data.isPreview) return
    installedApp?.let { data.onLaunch(it); return }
    if (!offerInstall) return
    AlertDialog.Builder(context)
        .setTitle("Install ESPN?")
        .setMessage("Open the ESPN listing in Google Play?")
        .setNegativeButton("Cancel", null)
        .setPositiveButton("Open Google Play") { _, _ ->
            val id = HomeAppCatalog.ESPN_PLAY
            val market = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$id"))
                .setPackage("com.android.vending")
            val web = Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$id"))
            if (runCatching { context.startActivity(market) }.isFailure &&
                runCatching { context.startActivity(web) }.isFailure) {
                Toast.makeText(context, "Google Play is unavailable on this device", Toast.LENGTH_SHORT).show()
            }
        }.show()
}

// Some TV releases ship a reversed white-on-red mark. Preserve the artwork's
// contours and antialiasing while matching the red-on-white version.
internal fun Bitmap.normalizeEspnBanner() {
    val sample = getPixel(width / 10, height / 2)
    val red = android.graphics.Color.red(sample)
    val green = android.graphics.Color.green(sample)
    if (red < 150 || red - green < 100) return
    val pixels = IntArray(width * height)
    getPixels(pixels, 0, width, 0, 0, width, height)
    for (i in pixels.indices) {
        val coverage = (android.graphics.Color.green(pixels[i]) - green).coerceAtLeast(0)
        val level = coverage * 255 / (255 - green)
        pixels[i] = android.graphics.Color.rgb(255 - 26 * level / 255, 255 - 218 * level / 255, 255 - 214 * level / 255)
    }
    setPixels(pixels, 0, width, 0, 0, width, height)
}

// Resolution-independent fallback for devices without the installed TV banner.
@Composable
internal fun EspnMark(modifier: Modifier) {
    Canvas(modifier.background(Color.White).semantics { contentDescription = "ESPN" }) {
        val unit = size.width * .70f / 130f
        withTransform({
            translate((size.width - 130 * unit) / 2, (size.height - 32 * unit) / 2)
            scale(unit, unit, androidx.compose.ui.geometry.Offset.Zero)
        }) {
            val mark = Path().apply {
                moveTo(4f,0f); lineTo(94f,0f); quadraticTo(99f,0f,98f,8f)
                lineTo(3f,8f); close()
                moveTo(101f,0f); lineTo(125f,0f); quadraticTo(131f,0f,130f,8f)
                lineTo(100f,8f); close()
                moveTo(3f,10f); lineTo(32f,10f); lineTo(31f,18f); lineTo(13f,18f)
                lineTo(12f,24f); lineTo(30f,24f); lineTo(29f,32f); lineTo(0f,32f); close()
                moveTo(34f,10f); lineTo(63f,10f); lineTo(62f,18f); lineTo(61f,27f)
                quadraticTo(60f,32f,55f,32f); lineTo(31f,32f); lineTo(32f,24f)
                lineTo(50f,24f); lineTo(51f,19f); lineTo(39f,19f); quadraticTo(32f,19f,34f,10f); close()
                moveTo(66f,10f); lineTo(77f,10f); lineTo(76f,15f); lineTo(86f,15f)
                lineTo(87f,10f); lineTo(98f,10f); lineTo(97f,17f); quadraticTo(96f,22f,91f,22f)
                lineTo(75f,22f); lineTo(74f,32f); lineTo(63f,32f); close()
                moveTo(100f,10f); lineTo(111f,10f); lineTo(108f,32f); lineTo(97f,32f); close()
                moveTo(119f,10f); lineTo(130f,10f); lineTo(127f,32f); lineTo(116f,32f); close()
            }
            drawPath(mark, Color(0xFFE52529))
        }
    }
}
