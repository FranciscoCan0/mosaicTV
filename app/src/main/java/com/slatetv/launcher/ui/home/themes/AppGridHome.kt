package com.slatetv.launcher.ui.home.themes

import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.slatetv.launcher.ui.home.tvAction
import java.time.format.DateTimeFormatter

private const val Columns = 4

@Composable
fun AppGridHome(data: ThemeHomeData) {
    val apps = data.favoriteApps
    val first = apps.indexOfFirst { it.installedApp != null || it.offerInstall }
    val initialFocus = remember { FocusRequester() }
    LaunchedEffect(first) { initialFocus.requestFocus() }

    val selected = apps.getOrNull(data.selectedIndex)
    val label = selected?.label.orEmpty()
    val reduced = data.options.reducedMotion
    Box(Modifier.fillMaxSize()) {
        Ambient(label, reduced)
        if (data.options.cinematicShelf) CinematicShelf(selected?.installedApp, reduced)
        Row(Modifier.align(Alignment.TopEnd).padding(horizontal = 52.dp, vertical = 26.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Text(data.currentTime.format(DateTimeFormatter.ofPattern("h:mm a")), color = Color.White,
                fontSize = 20.sp, fontWeight = FontWeight.Light, letterSpacing = (-.45).sp)
            Spacer(Modifier.width(14.dp))
            Canvas(Modifier.size(40.dp)
                .then(if (first < 0) Modifier.focusRequester(initialFocus) else Modifier)
                .semantics { contentDescription = "Settings" }
                .tvAction(data.onOpenSettings).padding(9.dp)) {
                val unit = size.width / 24f
                drawCircle(Color.White, 7.6f * unit, style = Stroke(2.4f * unit))
                drawCircle(Color.White, 2.8f * unit, style = Stroke(1.8f * unit))
                repeat(8) {
                    rotate(it * 45f) {
                        drawLine(Color.White, Offset(center.x, unit * 1.8f), Offset(center.x, unit * 4f),
                            strokeWidth = 3.5f * unit, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                    }
                }
            }
        }
        Column(Modifier.align(Alignment.Center).fillMaxWidth(.86f)
            .padding(top = if (data.options.cinematicShelf) 138.dp else 46.dp)) {
            apps.chunked(Columns).forEachIndexed { row, items ->
                Box(Modifier.fillMaxWidth()) {
                    if (row == 0) GlassDock(label, reduced, Modifier.matchParentSize().padding(bottom = 6.dp))
                    Row(Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(27.dp)) {
                        repeat(Columns) { column ->
                            val index = row * Columns + column
                            val item = items.getOrNull(column)
                            if (item == null) Spacer(Modifier.weight(1f))
                            else TvAppTile(item, data, index, Modifier.weight(1f)
                                .then(if (index == first) Modifier.focusRequester(initialFocus) else Modifier))
                        }
                    }
                }
                if (row == 0) Spacer(Modifier.height(18.dp))
            }
        }
        if (data.isPreview) PreviewTag(Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp))
    }
}
