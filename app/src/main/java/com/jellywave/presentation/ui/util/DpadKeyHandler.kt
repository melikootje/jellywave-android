package com.jellywave.presentation.ui.util

import androidx.compose.foundation.focusable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type

/**
 * Adds D-pad (and click wheel) navigation handling for DAP devices.
 *
 * Callers supply handlers for each direction and the center/OK button.
 * This mirrors how Finamp is used on the Innioasis Y1 via Rockbox firmware:
 * the click wheel maps to DPAD_UP/DOWN/LEFT/RIGHT and DPAD_CENTER.
 *
 * Usage:
 * ```
 * Button(
 *   modifier = Modifier.dpadNavigable(onCenter = { viewModel.play() })
 * )
 * ```
 */
fun Modifier.dpadNavigable(
    onUp: (() -> Unit)? = null,
    onDown: (() -> Unit)? = null,
    onLeft: (() -> Unit)? = null,
    onRight: (() -> Unit)? = null,
    onCenter: (() -> Unit)? = null
): Modifier = this.onKeyEvent { event ->
    if (event.type == KeyEventType.KeyDown) {
        when (event.key) {
            Key.DirectionUp -> { onUp?.invoke(); onUp != null }
            Key.DirectionDown -> { onDown?.invoke(); onDown != null }
            Key.DirectionLeft -> { onLeft?.invoke(); onLeft != null }
            Key.DirectionRight -> { onRight?.invoke(); onRight != null }
            Key.DirectionCenter, Key.Enter -> { onCenter?.invoke(); onCenter != null }
            else -> false
        }
    } else false
}
