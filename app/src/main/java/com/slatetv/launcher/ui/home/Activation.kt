package com.slatetv.launcher.ui.home

import android.view.KeyEvent

// Consume both halves so a newly opened screen cannot handle the release.
internal fun handleActivation(code: Int, action: Int, repeats: Int, activate: () -> Unit): Boolean {
    when (code) {
        KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_NUMPAD_ENTER, KeyEvent.KEYCODE_SPACE,
        KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_BUTTON_A -> {
            if (action == KeyEvent.ACTION_DOWN && repeats == 0) activate()
            return true
        }
        else -> return false
    }
}
