package com.vknxworks.lumenctrl.ui.ctrl

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.vknxworks.lumenctrl.ui.lock.GuardWindow

/** Every question of the app. [guard] protects a destructive one from other apps' overlays while it shows (see [GuardWindow]). */
@Composable
fun CtrlAlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    dismissButton: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
    guard: Boolean = false,
    shape: Shape = CardShape,
    // The text scrolls when large letters leave too little room. Not for a text with its own scrolling. On a low
    // screen (a phone on its side) and with large text every text scrolls, together with the title.
    scrolls: Boolean = false,
) {
    val low = text != null && with(LocalDensity.current) { fontScale >= 1.3f || LocalWindowInfo.current.containerSize.height.toDp() < 480.dp }
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            GuardWindow(guard)
            // Under each other when they don't fit beside each other. Material's own row lets a button of two lines touch the next.
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End), itemVerticalAlignment = Alignment.CenterVertically) {
                dismissButton?.invoke()
                confirmButton()
            }
        },
        title = title.takeUnless { low },
        text = if (text == null || !scrolls && !low) text else ({
            Column {
                Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
                    if (low && title != null) {
                        CompositionLocalProvider(LocalContentColor provides Ctrl.colors.text) {
                            ProvideTextStyle(MaterialTheme.typography.headlineSmall) { title() }
                        }
                        Spacer(Modifier.height(12.dp))
                    }
                    // A text that scrolls by itself needs a limit inside the scrolling one.
                    Column(Modifier.heightIn(max = 4000.dp)) { text() }
                }
            }
        }),
        modifier = if (low) Modifier.padding(horizontal = 16.dp) else Modifier,
        // Wider on a low screen: more of the text is in sight, and a button's words stay together.
        properties = DialogProperties(usePlatformDefaultWidth = !low),
        shape = shape,
        containerColor = Ctrl.colors.surface,
        titleContentColor = Ctrl.colors.text,
        textContentColor = Ctrl.colors.muted,
        tonalElevation = 0.dp,
    )
}
