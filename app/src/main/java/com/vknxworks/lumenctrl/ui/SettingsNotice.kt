package com.vknxworks.lumenctrl.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.vknxworks.lumenctrl.R
import com.vknxworks.lumenctrl.tr
import com.vknxworks.lumenctrl.ui.ctrl.CtrlButton
import com.vknxworks.lumenctrl.ui.ctrl.CtrlButtonStyle
import com.vknxworks.lumenctrl.ui.ctrl.CtrlType
import com.vknxworks.lumenctrl.ui.ctrl.CardShape
import com.vknxworks.lumenctrl.ui.ctrl.Ctrl
import kotlinx.coroutines.launch

/**
 * Says that the settings can't be read. Only where the app is unlocked, never over the lock page: starting over turns
 * "Hide in screenshots" and the like off. [tryAgain] and [startOver]: true when that worked.
 */
@Composable
fun SettingsNotice(onDismiss: () -> Unit, tryAgain: suspend () -> Boolean, startOver: suspend () -> Boolean) {
    val c = Ctrl.colors
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var sure by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }

    fun run(action: suspend () -> Boolean) {
        if (busy) return
        busy = true
        failed = false
        scope.launch {
            failed = !action()
            busy = false
            if (!failed) onDismiss()
        }
    }

    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() }, containerColor = c.surface, shape = CardShape,
        title = { Text(tr(if (sure) R.string.settings_unreadable_sure else R.string.settings_unreadable), style = CtrlType.title, color = c.text) },
        text = {
            val body = tr(if (sure) R.string.settings_unreadable_sure_body else R.string.settings_unreadable_body)
            val still = tr(if (sure) R.string.settings_unreadable_failed else R.string.settings_unreadable_still)
            Text(if (failed) "$body\n\n$still" else body, Modifier.verticalScroll(rememberScrollState()), color = c.muted)
        },
        confirmButton = {
            if (sure) CtrlButton(tr(R.string.settings_unreadable_start_over), onClick = { run(startOver) }, style = CtrlButtonStyle.Accent)
            else CtrlButton(tr(R.string.settings_unreadable_try_again), onClick = { run(tryAgain) }, style = CtrlButtonStyle.Accent)
        },
        dismissButton = {
            Row {
                if (sure) CtrlButton(tr(R.string.settings_unreadable_back), onClick = { sure = false; failed = false }, style = CtrlButtonStyle.Ghost)
                else CtrlButton(tr(R.string.settings_unreadable_start_over), onClick = { sure = true; failed = false }, style = CtrlButtonStyle.Ghost)
            }
        },
    )
}
