package com.slatetv.launcher.ui.home.themes

import com.slatetv.launcher.ui.home.tvAction
import androidx.compose.foundation.layout.aspectRatio
import android.graphics.Bitmap
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asAndroidBitmap
import android.graphics.Canvas as AndroidCanvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.*
import androidx.compose.animation.core.*
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.zIndex
import com.slatetv.launcher.apps.HomeAppItem
import com.slatetv.launcher.apps.HomeAppCatalog
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text
import com.slatetv.launcher.apps.LaunchableApp

private val FallbackBackground = Color(0xFF191B20)
private val FallbackText = Color(0xFFE9E9EC)

@Composable
fun TvAppIcon(app: LaunchableApp?, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val espn = app?.packageName == HomeAppCatalog.ESPN_TV || app?.packageName == HomeAppCatalog.ESPN_PLAY
    val bitmap = remember(app) {
        app?.let {
            runCatching {
                val pm = context.packageManager
                val drawable = pm.getActivityBanner(android.content.ComponentName(it.packageName, it.activityName))
                    ?: pm.getApplicationIcon(it.packageName)
                val width = drawable.intrinsicWidth.takeIf { value -> value > 0 } ?: 256
                val height = drawable.intrinsicHeight.takeIf { value -> value > 0 } ?: 256
                val scale = minOf(1f, 640f / maxOf(width, height))
                Bitmap.createBitmap((width * scale).toInt().coerceAtLeast(1),
                    (height * scale).toInt().coerceAtLeast(1), Bitmap.Config.ARGB_8888)
                    .also { image ->
                        drawable.setBounds(0, 0, image.width, image.height)
                        drawable.draw(AndroidCanvas(image))
                        if (espn) image.normalizeEspnBanner()
                    }.asImageBitmap()
            }.getOrNull()
        }
    }
    if (espn && bitmap == null) {
        EspnMark(modifier)
    } else if (bitmap != null && bitmap.width.toFloat() / bitmap.height in 1.76f..1.79f) {
        Image(bitmap, app?.label, modifier, contentScale = androidx.compose.ui.layout.ContentScale.FillBounds)
    } else if (bitmap != null) {
        // Extend the artwork's side pixels into the gutters without stretching the logo.
        val edges = remember(bitmap) {
            val source = bitmap.asAndroidBitmap()
            fun edge(x: Int) = List(24) { i ->
                Color(source.getPixel(x, i * (source.height - 1) / 23))
            }
            edge(0) to edge(source.width - 1)
        }
        Box(modifier) {
            androidx.compose.foundation.Canvas(Modifier.matchParentSize()) {
                val half = androidx.compose.ui.geometry.Size(size.width / 2, size.height)
                drawRect(Brush.verticalGradient(edges.first), size = half)
                drawRect(Brush.verticalGradient(edges.second),
                    topLeft = androidx.compose.ui.geometry.Offset(half.width, 0f), size = half)
            }
            Image(bitmap = bitmap, contentDescription = app?.label, modifier = Modifier.matchParentSize())
        }
    } else {
        Box(
            modifier = modifier
                .clip(RoundedCornerShape(14.dp))
                .background(FallbackBackground),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = app?.label?.firstOrNull()?.uppercase() ?: "?",
                color = FallbackText,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
            )
        }
    }
}

@Composable
internal fun TvAppTile(item: HomeAppItem, data: ThemeHomeData, index: Int, modifier: Modifier) {
    val context = LocalContext.current
    val app = item.installedApp
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(12.dp)
    val reduced = data.options.reducedMotion
    val lift = animateFloatAsState(if (focused) 1f else 0f,
        animationSpec = if (reduced) snap() else spring(dampingRatio = .83f, stiffness = 520f),
        label = "tile elevation")
    var direction by remember { mutableFloatStateOf(0f) }
    val action = if (app == null && !item.offerInstall) Modifier else Modifier
        .onFocusChanged {
            focused = it.isFocused
            if (focused) {
                direction = (index - data.selectedIndex).coerceIn(-1, 1).toFloat()
                data.onSelect(index)
            }
        }
        .tvAction(1f) { item.activate(context, data) }
    Box(modifier.zIndex(if (focused) 1f else 0f).aspectRatio(16f / 9f), contentAlignment = Alignment.Center) {
        Box(Modifier.matchParentSize()
            .graphicsLayer {
                val t = lift.value
                scaleX = 1f + .12f * t
                scaleY = scaleX
                cameraDistance = 18f * density
                val tilt = if (reduced) 0f else 4f * t * (1f - t)
                rotationY = direction * tilt * 4f
                rotationX = -tilt * 2f
                shadowElevation = (4f + 19f * t).dp.toPx()
                this.shape = shape
                clip = false
            }
            .then(action).clip(shape).background(Color(0xFF202331))
            .drawWithCache {
                val sheen = Brush.linearGradient(listOf(Color(0x29FFFFFF), Color.Transparent),
                    Offset.Zero, Offset(size.width * .7f, size.height))
                onDrawWithContent {
                    drawContent()
                    if (lift.value > 0f) drawRect(sheen, alpha = lift.value.coerceIn(0f, 1f))
                }
            },
            contentAlignment = Alignment.Center) {
            if (app != null) TvAppIcon(app, Modifier.matchParentSize())
            else if (item.offerInstall) EspnMark(Modifier.matchParentSize())
            else Text("${item.label}\nUnavailable", color = Color(0xFFA6ABB7), fontSize = 14.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
        if (focused) Text(item.label, color = Color.White, fontSize = 17.sp, letterSpacing = (-.35).sp,
            fontWeight = FontWeight.SemiBold, modifier = Modifier.align(Alignment.BottomCenter).offset(y = 39.dp))
    }
}
