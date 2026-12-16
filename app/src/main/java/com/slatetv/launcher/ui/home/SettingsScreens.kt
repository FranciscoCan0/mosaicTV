package com.slatetv.launcher.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.Text
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.slatetv.launcher.apps.HomeAppItem
import com.slatetv.launcher.apps.LaunchableApp

@Composable
fun SettingsHome(onAppearance: () -> Unit, onHomeApps: () -> Unit, onInputs: () -> Unit, onLeave: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val appearanceFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { appearanceFocus.requestFocus() }
    Column(Modifier.fillMaxSize().background(Color(0xFF101114)).padding(horizontal = 72.dp, vertical = 48.dp)) {
        Text("Settings", color = Color.White, fontSize = 31.sp, fontWeight = FontWeight.Bold)

        Spacer(Modifier.height(26.dp))
        SettingsNavigationCard("Appearance", "Home screen theme and motion", onAppearance,
            modifier = Modifier.focusRequester(appearanceFocus))
        Spacer(Modifier.height(14.dp))
        SettingsNavigationCard("Home Apps", "Choose the apps in the eight home slots", onHomeApps)
        Spacer(Modifier.height(14.dp))
        SettingsNavigationCard("Inputs", "View TV inputs and connected controls", onInputs)
        if (android.os.Build.MANUFACTURER.equals("Amazon", ignoreCase = true)) {
            Spacer(Modifier.height(14.dp))
            SettingsNavigationCard("Fire TV Home", "Open Amazon Home until you return to mosaicTV", {
                if (openFireHome(context)) onLeave()
            })
        }
    }
}

@Composable
fun AppearanceSettings(
    theme: HomeTheme,
    options: ThemeOptions,
    onThemePicker: () -> Unit,
    onOptions: (ThemeOptions) -> Unit,
) {
    val themeFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { themeFocus.requestFocus() }
    Column(Modifier.fillMaxSize().background(Color(0xFF101114)).padding(horizontal = 72.dp, vertical = 38.dp).verticalScroll(rememberScrollState()).padding(6.dp)) {
        Text("Settings  /  Appearance", color = Color(0xFFBFC1C7), fontSize = 15.sp)
        Spacer(Modifier.height(15.dp))
        Text("Appearance", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(22.dp))
        SettingsNavigationCard("Home Screen Theme", "${theme.title}  ·  Choose from ${HomeTheme.entries.size} layouts", onThemePicker,
            modifier = Modifier.focusRequester(themeFocus))
        Spacer(Modifier.height(20.dp))
        Text("ACCESSIBILITY AND EFFECTS", color = Color(0xFFFF5260), fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold, letterSpacing = 1.3.sp)
        Spacer(Modifier.height(7.dp))
        ToggleSettingRow("Cinematic top shelf", "Show available widescreen artwork above App Grid.", options.cinematicShelf) {
            onOptions(options.copy(cinematicShelf = it))
        }
        ToggleSettingRow("Terminal startup", "Type a short greeting when Terminal starts.", options.terminalBoot) {
            onOptions(options.copy(terminalBoot = it))
        }
        ToggleSettingRow("Reduced motion", "Limit moving backgrounds and focus animations.", options.reducedMotion) {
            onOptions(options.copy(reducedMotion = it))
        }
    }
}

@Composable
fun HomeAppsSettings(
    slots: List<HomeAppItem>,
    installedApps: List<LaunchableApp>,
    onSlotChanged: (Int, String?) -> Unit,
) {
    var editing by remember { mutableStateOf<Int?>(null) }
    val firstFocus = remember(editing) { FocusRequester() }
    LaunchedEffect(editing, slots.isEmpty()) { if (slots.isNotEmpty()) firstFocus.requestFocus() }
    BackHandler(enabled = editing != null) { editing = null }
    Column(Modifier.fillMaxSize().background(Color(0xFF101114)).padding(horizontal = 72.dp, vertical = 38.dp).verticalScroll(rememberScrollState()).padding(6.dp)) {
        val slot = editing
        Text(if (slot == null) "Settings  /  Home Apps" else "Settings  /  Home Apps  /  Slot ${slot + 1}", color = Color(0xFFBFC1C7), fontSize = 15.sp)
        Spacer(Modifier.height(15.dp))
        Text(if (slot == null) "Home Apps" else "Choose an app", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(22.dp))
        if (slot == null) {
            slots.forEachIndexed { index, item ->
                SettingsNavigationCard("Slot ${index + 1}", item.label, { editing = index },
                    modifier = if (index == 0) Modifier.focusRequester(firstFocus) else Modifier)
                Spacer(Modifier.height(10.dp))
            }
        } else {
            SettingsNavigationCard("Default", "Restore the original app for this slot", {
                onSlotChanged(slot, null)
                editing = null
            }, modifier = Modifier.focusRequester(firstFocus))
            installedApps.forEach { app ->
                Spacer(Modifier.height(10.dp))
                SettingsNavigationCard(app.label, app.packageName, {
                    onSlotChanged(slot, app.packageName)
                    editing = null
                })
            }
        }
    }
}

@Composable
private fun SettingsNavigationCard(title: String, description: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    var focused by remember { mutableStateOf(false) }
    Row(
        modifier.fillMaxWidth().onFocusChanged { focused = it.isFocused }.tvAction(onClick = onClick)
            .background(Color(0xFF191A1F), RoundedCornerShape(15.dp))
            .border(if (focused) 2.dp else 1.dp, if (focused) Color(0xFFFF4656) else Color(0xFF42444A), RoundedCornerShape(15.dp))
            .padding(horizontal = 24.dp, vertical = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Text(description, color = Color(0xFFB8BBC2), fontSize = 14.sp)
        }
        Spacer(Modifier.width(20.dp))
        Text("›", color = Color(0xFFFF5968), fontSize = 28.sp)
    }
}

@Composable
private fun ToggleSettingRow(title: String, description: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    var focused by remember(title) { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp)
            .onFocusChanged { focused = it.isFocused }.tvAction { onChecked(!checked) }
            .background(if (focused) Color(0xFF1F2026) else Color.Transparent, RoundedCornerShape(10.dp))
            .border(if (focused) 1.dp else 1.dp, if (focused) Color(0x88FF4656) else Color.Transparent, RoundedCornerShape(10.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = Color(0xFFF1F1F3), fontSize = 16.sp, fontWeight = FontWeight.Medium)
            Text(description, color = Color(0xFFA8ABB2), fontSize = 12.sp)
        }
        Spacer(Modifier.width(20.dp))
        Box(
            Modifier.width(48.dp).height(27.dp)
                .background(if (checked) Color(0xFFFF4656) else Color(0xFF484A50), RoundedCornerShape(20.dp))
                .padding(horizontal = 4.dp),
            contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart,
        ) {
            Box(Modifier.width(19.dp).height(19.dp).background(Color.White, RoundedCornerShape(50)))
        }
    }
}

