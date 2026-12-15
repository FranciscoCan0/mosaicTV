package com.slatetv.launcher.ui.home.themes

import com.slatetv.launcher.LocalProfile
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.SystemClock
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

internal val Ink = Color(0xFF080A09)
internal val Mint = Color(0xFF42FF91)
internal val Paper = Color(0xFFF5F5F5)
internal val Muted = Color(0xFF929A96)
internal val Rule = Color(0xFF303632)

@Composable
internal fun networkOnline(): Boolean {
    val context = LocalContext.current
    val online by produceState(false, context) {
        val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        while (true) {
            val caps = manager.getNetworkCapabilities(manager.activeNetwork)
            value = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true &&
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            delay(5000)
        }
    }
    return online
}

@Composable
internal fun BlockCursor(modifier: Modifier, steady: Boolean = false) {
    var visible by remember { mutableStateOf(true) }
    LaunchedEffect(steady) {
        while (!steady) {
            delay(520)
            visible = !visible
        }
    }
    Spacer(modifier.background(if (visible || steady) Mint else Color.Transparent))
}

@Composable
internal fun TerminalBoot(loaded: Boolean, onFinished: () -> Unit) {
    val online = networkOnline()
    val name = LocalProfile.current.displayName
    val script = listOf(
        "> Initializing system...",
        "> Loading applications... [${if (loaded) "OK" else "WAIT"}]",
        "> Checking network... [${if (online) "OK" else "OFFLINE"}]",
        "> Loading preferences... [OK]",
        if (name.isBlank()) "> Welcome back." else "> Welcome back, $name.",
    )
    var elapsed by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        val start = SystemClock.uptimeMillis()
        while (elapsed < 1750) {
            delay(24)
            elapsed = (SystemClock.uptimeMillis() - start).toInt()
        }
        onFinished()
    }
    Column(Modifier.fillMaxSize().background(Ink).padding(horizontal = 56.dp, vertical = 60.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        val line = (elapsed / 320).coerceAtMost(script.lastIndex)
        script.take(line + 1).forEachIndexed { index, text ->
            val count = ((elapsed - index * 320) * text.length / 278).coerceIn(0, text.length)
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Text(text.take(count), color = if (index == script.lastIndex) Mint else Paper,
                    fontSize = 19.sp, fontFamily = FontFamily.Monospace)
                if (index == line && elapsed % 500 < 320) Spacer(Modifier.size(11.dp, 21.dp).background(Mint))
            }
        }
    }
}
