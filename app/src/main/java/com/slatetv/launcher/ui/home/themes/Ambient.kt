package com.slatetv.launcher.ui.home.themes

import android.app.ActivityManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.graphics.drawable.BitmapDrawable
import android.os.Build
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.unit.IntSize
import android.os.SystemClock
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.slatetv.launcher.apps.LaunchableApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.sin

// Rasterize the wide light gradients once per palette, not on every animation frame.
private fun backdrop(label: String): ImageBitmap {
    val (left, right) = when (label) {
        "YouTube" -> 0xABDC5B66 to 0x885976B6
        "YouTube TV" -> 0xAAC34652 to 0xAABDC9D3
        "Paramount+" -> 0x994D52A7 to 0xCF185FBB
        "Netflix" -> 0xCF951531 to 0x993F345C
        "Peacock" -> 0x998D477E to 0xAA168089
        "Prime Video" -> 0xAA174A95 to 0xBE17A3C6
        "Hulu" -> 0xAA106956 to 0xAB23AD83
        "ESPN" -> 0xAAAF3540 to 0x8856374B
        else -> 0xAA705698 to 0xAA337998
    }
    val image = Bitmap.createBitmap(256, 144, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(image)
    canvas.drawColor(0xFF10162B.toInt())
    val paint = Paint()
    fun glow(x: Float, y: Float, radius: Float, color: Long) {
        paint.shader = RadialGradient(x, y, radius, color.toInt(), color.toInt() and 0xffffff, Shader.TileMode.CLAMP)
        canvas.drawPaint(paint)
    }
    glow(110f, 8f, 130f, 0x895F56A0)
    glow(30f, 81f, 148f, left)
    glow(230f, 43f, 160f, right)
    glow(137f, 88f, 90f, if (label == "Peacock") 0x886D5222 else 0x568B7E99)
    glow(123f, 173f, 103f, 0xCF080D21)
    return image.asImageBitmap()
}

// Blend at texture resolution so rapid D-pad movement never piles up full-screen layers.
private class Sky(label: String) {
    private val current = backdrop(label).asAndroidBitmap().copy(Bitmap.Config.ARGB_8888, true)
    private val canvas = Canvas(current)
    private val paint = Paint()
    val image = current.asImageBitmap()
    private var label: String? = label

    suspend fun transition(target: String, reduced: Boolean, invalidate: () -> Unit) {
        if (label == target) return
        // Let the focus spring settle first. Rapid navigation skips intermediate palettes.
        if (!reduced) delay(185)
        label = null // A cancelled transition leaves a partially blended frame.
        val from = current.copy(Bitmap.Config.ARGB_8888, false)
        val to = backdrop(target).asAndroidBitmap()
        val start = SystemClock.uptimeMillis()
        do {
            val t = if (reduced) 1f else ((SystemClock.uptimeMillis() - start) / 820f).coerceAtMost(1f)
            canvas.drawBitmap(from, 0f, 0f, null)
            paint.alpha = (255 * t * t * (3 - 2 * t)).toInt()
            canvas.drawBitmap(to, 0f, 0f, paint)
            invalidate()
            if (t < 1f) delay(50)
        } while (t < 1f)
        label = target
    }
}

@Composable
internal fun Ambient(label: String, reduced: Boolean, dock: Boolean = false) {
    val context = LocalContext.current
    val lowRam = remember { context.getSystemService(ActivityManager::class.java)?.isLowRamDevice == true }
    val sky = remember { Sky(label) }
    val frame = remember { mutableIntStateOf(0) }
    val drift = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(label, reduced) {
        sky.transition(label, reduced) { frame.intValue++ }
    }
    LaunchedEffect(reduced, lowRam, dock) {
        drift.floatValue = 0f
        if (!reduced && !lowRam && !dock) {
            while (true) {
                delay(125)
                drift.floatValue = sin(SystemClock.uptimeMillis() / 9000.0).toFloat()
            }
        }
    }
    androidx.compose.foundation.Canvas(Modifier.fillMaxSize()
        .then(if (dock) Modifier.blur(18.dp) else Modifier)
        .graphicsLayer {
            if (!dock) {
                scaleX = 1.10f
                scaleY = 1.10f
                translationX = size.width * .043f * drift.floatValue
                translationY = size.height * -.032f * drift.floatValue
            }
        }) {
        frame.intValue // Observe texture updates only during drawing.
        drawImage(sky.image, dstSize = IntSize(size.width.toInt(), size.height.toInt()))
    }
}

@Composable
internal fun GlassDock(label: String, reduced: Boolean, modifier: Modifier) {
    val shape = RoundedCornerShape(26.dp)
    Box(modifier.shadow(12.dp, shape, clip = false, ambientColor = Color(0x55303A56),
        spotColor = Color(0x66050A1B)).clip(shape)
        .border(1.dp, Brush.verticalGradient(listOf(Color(0x61FFFFFF), Color(0x14FFFFFF), Color(0x33FFFFFF))), shape)) {
        // A second, softly blurred copy of the backdrop keeps app artwork sharp.
        if (Build.VERSION.SDK_INT >= 31 &&
            LocalContext.current.getSystemService(ActivityManager::class.java)?.isLowRamDevice != true) {
            Box(Modifier.matchParentSize().graphicsLayer { alpha = .36f }) { Ambient(label, reduced, dock = true) }
        }
        Box(Modifier.matchParentSize().background(Brush.verticalGradient(listOf(
            Color(0x33FFFFFF), Color(0x18FFFFFF), Color(0x0DFFFFFF)))))
    }
}

@Composable
internal fun CinematicShelf(app: LaunchableApp?, reduced: Boolean) {
    val context = LocalContext.current
    val artwork by produceState<ImageBitmap?>(null, app) {
        if (app == null) {
            value = null
            return@produceState
        }
        delay(160)
        value = withContext(Dispatchers.IO) {
            runCatching {
                val pm = context.packageManager
                val banner = pm.getApplicationBanner(app.packageName)
                    ?: pm.getActivityBanner(android.content.ComponentName(app.packageName, app.activityName))
                val image = (banner as? BitmapDrawable)?.bitmap ?: return@runCatching null
                if (image.width < 640 || image.width < image.height * 1.6f) return@runCatching null
                val width = image.width.coerceAtMost(1280)
                Bitmap.createScaledBitmap(image, width, image.height * width / image.width, true).asImageBitmap()
            }.getOrNull()
        }
    }
    Crossfade(artwork, animationSpec = tween(if (reduced) 0 else 600), label = "shelf") { image ->
        if (image != null) {
            Box(Modifier.fillMaxWidth().fillMaxHeight(.41f), contentAlignment = Alignment.TopCenter) {
                Image(image, null, contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxHeight().aspectRatio(image.width.toFloat() / image.height)
                        .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                        .then(Modifier.shelfFade()))
            }
        }
    }
}

private fun Modifier.shelfFade() = drawWithCache {
    val sides = Brush.horizontalGradient(0f to Color.Transparent, .23f to Color.White,
        .77f to Color.White, 1f to Color.Transparent)
    val bottom = Brush.verticalGradient(.48f to Color.White, 1f to Color.Transparent)
    onDrawWithContent {
        drawContent()
        drawRect(sides, blendMode = BlendMode.DstIn)
        drawRect(bottom, blendMode = BlendMode.DstIn)
    }
}
