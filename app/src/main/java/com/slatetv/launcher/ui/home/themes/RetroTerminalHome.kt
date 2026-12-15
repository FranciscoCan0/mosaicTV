package com.slatetv.launcher.ui.home.themes

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.slatetv.launcher.ui.home.activateOnce
import java.time.format.DateTimeFormatter
import java.util.Locale
import com.slatetv.launcher.LocalProfile
import kotlin.math.abs

private val clock = DateTimeFormatter.ofPattern("h:mm", Locale.US)
private val date = DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy", Locale.US)
private val period = DateTimeFormatter.ofPattern("a", Locale.US)

internal fun greetingFor(hour: Int, name: String = ""): String {
    val greeting = when (hour) {
        in 5..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        in 17..21 -> "Good evening"
        else -> "Good night"
    }
    return if (name.isBlank()) "$greeting." else "$greeting, $name."
}

@Composable
private fun Mono(text: String, size: Int, color: Color = Paper, bold: Boolean = false, modifier: Modifier = Modifier) {
    Text(text, modifier, color = color, fontFamily = FontFamily.Monospace, fontSize = size.sp,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal, maxLines = 1)
}

@Composable
fun RetroTerminalHome(data: ThemeHomeData) {
    BoxWithConstraints(Modifier.fillMaxSize().background(Ink)) {
        // Use a 16:9 design surface and keep all content inside a 5% safe area.
        val density = minOf(constraints.maxWidth / 960f, constraints.maxHeight / 540f).coerceAtLeast(.01f)
        val settingsFocus = remember { FocusRequester() }
        CompositionLocalProvider(LocalDensity provides Density(density)) {
            Row(Modifier.align(Alignment.Center).size(960.dp, 540.dp)
                .padding(horizontal = 50.dp, vertical = 30.dp)) {
                Applications(data, settingsFocus, Modifier.weight(.45f).fillMaxHeight().padding(end = 34.dp))
                Spacer(Modifier.width(1.dp).fillMaxHeight().background(Rule))
                SystemInfo(data, settingsFocus, Modifier.weight(.55f).fillMaxHeight().padding(start = 46.dp))
            }
            if (data.isPreview) PreviewTag(Modifier.align(Alignment.BottomCenter))
        }
    }
}

@Composable
private fun Applications(data: ThemeHomeData, settingsFocus: FocusRequester, modifier: Modifier) {
    val context = LocalContext.current
    val rows = remember(data.favoriteApps) {
        data.favoriteApps.map { if (it.installedApp != null || it.offerInstall) FocusRequester() else null }
    }
    val first = rows.firstOrNull { it != null }
    var focused by remember { mutableIntStateOf(-1) }
    LaunchedEffect(first) { first?.requestFocus() }
    val position by animateFloatAsState(data.selectedIndex.toFloat(),
        tween(if (data.options.reducedMotion) 0 else 120), label = "terminal selection")
    Column(modifier) {
        Row(Modifier.height(32.dp), verticalAlignment = Alignment.CenterVertically) {
            Mono("TERMINAL", 16, Mint, true)
        }
        Spacer(Modifier.weight(1f))
        Box(Modifier.fillMaxWidth().height(384.dp)) {
            if (focused >= 0) Box(Modifier.offset(y = (position * 48).dp)
                .fillMaxWidth().height(44.dp).background(Mint))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                data.favoriteApps.forEachIndexed { index, item ->
                    val enabled = item.installedApp != null || item.offerInstall
                    val active = focused == index
                    val dark = focused >= 0 && abs(position - index) < .48f
                    val action = if (!enabled) Modifier else Modifier
                        .focusRequester(requireNotNull(rows[index]))
                        .focusProperties {
                            up = rows.take(index).lastOrNull { it != null } ?: FocusRequester.Cancel
                            down = rows.drop(index + 1).firstOrNull { it != null } ?: FocusRequester.Cancel
                            right = settingsFocus
                        }
                        .onFocusChanged {
                            if (it.isFocused) {
                                focused = index
                                data.onSelect(index)
                            } else if (focused == index) focused = -1
                        }
                        .activateOnce { item.activate(context, data) }
                    Row(Modifier.fillMaxWidth().height(44.dp).then(action).padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Mono(if (active) ">" else " ", 21, if (dark) Color.Black else Mint, true)
                        Spacer(Modifier.width(12.dp))
                        Mono((index + 1).toString().padStart(2, '0'), 17, if (dark) Color.Black else Muted, active)
                        Spacer(Modifier.width(22.dp))
                        Mono(item.label, 21, when {
                            dark -> Color.Black
                            enabled -> Paper
                            else -> Muted
                        }, active)
                    }
                }
            }
        }
        Spacer(Modifier.weight(1f))
        Mono("↑ ↓  Navigate     OK  Select", 13, Muted, modifier = Modifier.height(26.dp))
    }
}

@Composable
private fun SystemInfo(data: ThemeHomeData, settingsFocus: FocusRequester, modifier: Modifier) {
    val online = networkOnline()
    var settings by remember { mutableStateOf(false) }
    var weatherFocus by remember { mutableStateOf(false) }
    Column(modifier) {
        Row(Modifier.align(Alignment.End).height(32.dp), verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.size(8.dp).background(if (online) Mint else Muted, CircleShape))
            Spacer(Modifier.width(9.dp))
            Mono(if (online) "ONLINE" else "OFFLINE", 14, if (online) Mint else Muted)
        }
        Spacer(Modifier.weight(1f))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Mono(data.currentTime.format(clock), 84)
            Spacer(Modifier.width(10.dp))
            Mono(data.currentTime.format(period), 23)
            Spacer(Modifier.width(12.dp))
            BlockCursor(Modifier.size(14.dp, 34.dp), data.options.reducedMotion)
        }
        Mono(data.currentTime.format(date), 18, Muted)
        Spacer(Modifier.height(24.dp))
        Mono(greetingFor(data.currentTime.hour, LocalProfile.current.displayName), 22)
        Spacer(Modifier.height(34.dp))
        val weather = data.weather
        LocalProfile.current.weather?.let { place ->
            val color = if (weatherFocus) Color.Black else Paper
            Row(Modifier.onFocusChanged { weatherFocus = it.isFocused }.activateOnce(data.onRequestWeather)
                .background(if (weatherFocus) Mint else Color.Transparent).padding(8.dp),
                verticalAlignment = Alignment.CenterVertically) {
                WeatherGlyph(weather?.summary, data.currentTime.hour, if (weatherFocus) Color.Black else Mint)
                Spacer(Modifier.width(14.dp))
                Column {
                    Mono(weather?.let { "${it.temperatureF}°F  ${it.summary}" } ?: data.weatherMessage, 16, color)
                    Mono(weather?.locationLabel ?: place.label, 14, if (weatherFocus) Color.Black else Muted)
                }
            }
            Mono("Weather by Open-Meteo", 11, Muted)
        }
        Spacer(Modifier.weight(1f))
        Mono("Settings", 16, if (settings) Color.Black else Paper, settings,
            Modifier.align(Alignment.End).focusRequester(settingsFocus).onFocusChanged { settings = it.isFocused }
                .activateOnce(data.onOpenSettings).background(if (settings) Mint else Color.Transparent)
                .padding(horizontal = 12.dp, vertical = 7.dp))
    }
}

@Composable
private fun WeatherGlyph(summary: String?, hour: Int, color: Color) {
    Canvas(Modifier.size(32.dp)) {
        val u = size.width / 32
        val stroke = Stroke(1.7f*u)
        if (summary == "CLEAR" && hour !in 6..18) {
            drawCircle(color, 12*u)
            drawCircle(if (color == Mint) Ink else Mint, 11*u, Offset(21*u, 11*u))
        } else if (summary == "CLEAR" || summary == null) {
            drawCircle(color, 7*u, style = stroke)
            repeat(8) {
                val a = it * Math.PI / 4
                val v = Offset(kotlin.math.cos(a).toFloat(), kotlin.math.sin(a).toFloat())
                drawLine(color, center + v * (10*u), center + v * (14*u), stroke.width)
            }
        } else {
            val cloud = androidx.compose.ui.graphics.Path().apply {
                moveTo(8*u,22*u)
                cubicTo(0f,22*u,0f,11*u,8*u,11*u)
                cubicTo(10*u,1*u,24*u,2*u,24*u,12*u)
                cubicTo(32*u,12*u,32*u,22*u,24*u,22*u)
                close()
            }
            drawPath(cloud, color, style = stroke)
            if (summary in listOf("RAIN", "DRIZZLE", "SHOWERS", "THUNDERSTORMS", "SNOW", "SNOW SHOWERS")) {
                for (x in 10..22 step 6) drawLine(color, Offset(x*u,25*u), Offset((x-2)*u,29*u), stroke.width)
            }
        }
    }
}

@Composable
internal fun PreviewTag(modifier: Modifier = Modifier) {
    Text("PREVIEW  ·  BACK TO THEMES", color = Color.White.copy(alpha = 0.8f),
        fontFamily = FontFamily.Monospace, fontSize = 11.sp, letterSpacing = 1.2.sp,
        modifier = modifier.background(Color(0xBB121317), RoundedCornerShape(20.dp)).padding(horizontal = 16.dp, vertical = 8.dp))
}
