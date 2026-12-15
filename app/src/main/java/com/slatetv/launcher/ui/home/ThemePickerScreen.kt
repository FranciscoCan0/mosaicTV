package com.slatetv.launcher.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.material3.Text
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ThemePickerScreen(
    activeTheme: HomeTheme,
    onChoose: (HomeTheme) -> Unit,
    onPreview: (HomeTheme) -> Unit,
    onDone: () -> Unit,
) {
    val initial = remember { activeTheme }
    var highlighted by remember { mutableStateOf(initial) }
    val first = remember { FocusRequester() }
    LaunchedEffect(Unit) { first.requestFocus() }
    Column(Modifier.fillMaxSize().background(Color(0xFF101114)).padding(horizontal = 52.dp, vertical = 34.dp)) {
        Text("Home Screen Theme", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Text("Press OK to select and save a theme.", color = Color(0xFFBCC2CE), fontSize = 16.sp)
        Spacer(Modifier.height(24.dp))
        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(28.dp)) {
            HomeTheme.entries.forEach { theme ->
                val selected = activeTheme == theme
                Column(
                    Modifier.weight(1f).fillMaxHeight()
                        .then(if (theme == initial) Modifier.focusRequester(first) else Modifier)
                        .onFocusChanged { if (it.isFocused) highlighted = theme }
                        .tvAction { highlighted = theme; onChoose(theme) }
                        .background(Color(0xFF222631), RoundedCornerShape(12.dp)).padding(16.dp),
                ) {
                    Box(Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(9.dp))) {
                        ThemePreviewArt(theme)
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(Modifier.fillMaxWidth().height(38.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(theme.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 21.sp)
                        Spacer(Modifier.weight(1f))
                        if (selected) Text("✓  Selected", color = Color(0xFF062D21), fontSize = 17.sp,
                            fontWeight = FontWeight.Bold, modifier = Modifier
                                .background(Color(0xFF8FF4CD), RoundedCornerShape(22.dp))
                                .padding(horizontal = 12.dp, vertical = 5.dp))
                    }
                    Text(theme.description, color = Color(0xFFCFD4DE), fontSize = 14.sp)
                }
            }
        }
        Spacer(Modifier.height(24.dp))
        Row(Modifier.fillMaxWidth()) {
            ThemeActionButton("Preview ${highlighted.title}", { onPreview(highlighted) }, false)
            Spacer(Modifier.weight(1f))
            ThemeActionButton("Done", onDone, true)
        }
    }
}

@Composable
private fun ThemeActionButton(text: String, onClick: () -> Unit, primary: Boolean) {
    var focused by remember(text) { mutableStateOf(false) }
    Text(
        text,
        color = if (primary) Color.Black else Color.White,
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .onFocusChanged { focused = it.isFocused }
            .tvAction(onClick = onClick)
            .background(if (primary) Color(0xFFFF394B) else Color(0xFF24262B), RoundedCornerShape(24.dp))
            .border(if (focused) 2.dp else 1.dp,
                if (focused) Color.White else if (primary) Color(0xFFFF394B) else Color(0xFF777980), RoundedCornerShape(24.dp))
            .padding(horizontal = 23.dp, vertical = 11.dp),
    )
}

@Composable
private fun ThemePreviewArt(theme: HomeTheme) {
    Canvas(Modifier.fillMaxSize()) {
        when (theme) {
            HomeTheme.RetroTerminal -> {
                drawRect(Color(0xFF080A09))
                val mint = Color(0xFF42FF91)
                val white = Color(0xFFF5F5F5)
                val w = size.width
                val h = size.height
                drawLine(Color(0xFF303632), Offset(.45f*w, .08f*h), Offset(.45f*w, .92f*h), 1.dp.toPx())
                repeat(8) { i ->
                    val y = (.18f + i * .09f) * h
                    if (i == 2) drawRect(mint, Offset(.05f*w, y-.03f*h), Size(.35f*w, .075f*h))
                    drawRect(if (i == 2) Color.Black else white, Offset(.09f*w, y), Size(.22f*w, .016f*h))
                }
                drawRect(white, Offset(.53f*w, .35f*h), Size(.25f*w, .085f*h))
                drawRect(mint, Offset(.80f*w, .35f*h), Size(.028f*w, .085f*h))
                drawRect(Color(0xFF929A96), Offset(.53f*w, .52f*h), Size(.28f*w, .018f*h))
                drawCircle(mint, .016f*h, Offset(.91f*w, .12f*h))
            }
            HomeTheme.AppGrid -> {
                drawRect(Brush.linearGradient(listOf(Color(0xFF481932), Color(0xFF888D9B), Color(0xFF142431))))
                val colors = listOf(0xFFE03A40, 0xFF222633, 0xFF3365CD, 0xFF741526, 0xFF121316, 0xFF148ACB, 0xFF28AC73, 0xFFD8292B)
                colors.forEachIndexed { i, color ->
                    drawRoundRect(Color(color), Offset(size.width * (.06f + (i % 4) * .225f),
                        size.height * (.23f + (i / 4) * .31f)), Size(size.width * .20f, size.height * .24f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(5.dp.toPx()))
                }
            }
        }
    }
}
