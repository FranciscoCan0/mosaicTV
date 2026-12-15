package com.slatetv.launcher.ui.home

import android.content.Context
import android.content.Intent
import android.media.tv.TvInputManager
import android.view.InputDevice
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.slatetv.launcher.HomeRedirectService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal fun openFireHome(context: Context): Boolean {
    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        .setPackage(HomeRedirectService.AMAZON_LAUNCHER).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    HomeRedirectService.nativeHomeActive = true
    return runCatching { context.startActivity(intent) }.onFailure {
        HomeRedirectService.nativeHomeActive = false
        Toast.makeText(context, "Fire TV Home is unavailable", Toast.LENGTH_SHORT).show()
    }.isSuccess
}

private fun inputLabels(context: Context): List<String> {
    val manager = context.getSystemService(TvInputManager::class.java) ?: return emptyList()
    return manager.tvInputList.filter { it.isPassthroughInput }.map { input ->
        val label = input.loadCustomLabel(context) ?: input.loadLabel(context) ?: input.id
        val state = when (manager.getInputState(input.id)) {
            TvInputManager.INPUT_STATE_CONNECTED -> "Connected"
            TvInputManager.INPUT_STATE_CONNECTED_STANDBY -> "Standby"
            else -> "Disconnected"
        }
        "$label   ·   $state"
    }
}

@Composable
internal fun InputsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val focus = remember { FocusRequester() }
    val sources by produceState<List<String>?>(null, context) {
        value = withContext(Dispatchers.IO) { runCatching { inputLabels(context) }.getOrDefault(emptyList()) }
    }
    val controls = remember {
        InputDevice.getDeviceIds().asList().mapNotNull { InputDevice.getDevice(it) }
            .filter { !it.isVirtual && (it.supportsSource(InputDevice.SOURCE_DPAD) ||
                it.supportsSource(InputDevice.SOURCE_GAMEPAD) || it.keyboardType == InputDevice.KEYBOARD_TYPE_ALPHABETIC) }
            .map { it.name }.distinct()
    }
    LaunchedEffect(Unit) { focus.requestFocus() }
    Column(Modifier.fillMaxSize().background(Color(0xFF101114)).padding(58.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Inputs", fontSize = 30.sp, color = Color.White)
        Text("Back to Settings", fontSize = 17.sp, color = Color.White,
            modifier = Modifier.focusRequester(focus).tvAction(onBack).padding(12.dp))
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("TV inputs", fontSize = 21.sp, color = Color.White)
            val rows = sources ?: listOf("Checking inputs…")
            rows.forEach { Text(it, fontSize = 17.sp, color = Color.LightGray) }
            if (rows.isEmpty()) Text("No TV ports are visible to this device.", color = Color.LightGray)
            Text("For HDMI sources on your television, press Input or Source on the TV remote.",
                color = Color.LightGray, fontSize = 16.sp)
            if (controls.isNotEmpty()) {
                Text("Connected controls", fontSize = 21.sp, color = Color.White)
                controls.forEach { Text(it, fontSize = 16.sp, color = Color.LightGray) }
            }
        }
    }
}
