package com.slatetv.launcher.ui.home

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex

internal fun Modifier.tvAction(onClick: () -> Unit) = tvAction(1.035f, onClick)

internal fun Modifier.tvAction(focusScale: Float, onClick: () -> Unit) = composed {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(12.dp)
    val ring = if (focused) Modifier.zIndex(1f).scale(focusScale)
        .border(2.5.dp, Color.White, shape)
        .border(4.dp, Color.Black, shape)
    else Modifier

    this.then(ring).onFocusChanged { focused = it.isFocused }.activateOnce(onClick)
}

internal fun Modifier.activateOnce(onClick: () -> Unit): Modifier =
    this
        .onPreviewKeyEvent {
            val key = it.nativeKeyEvent
            handleActivation(key.keyCode, key.action, key.repeatCount, onClick)
        }
        .clickable(onClick = onClick)
