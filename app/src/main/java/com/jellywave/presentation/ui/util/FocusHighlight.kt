package com.jellywave.presentation.ui.util

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme

/**
 * Adds a visible focus ring when this composable has keyboard/D-pad focus.
 * Required for DAP / Rockbox navigation where there is no touch input.
 */
@Composable
fun Modifier.focusHighlight(
    interactionSource: InteractionSource,
    focusColor: Color = MaterialTheme.colorScheme.primary,
    focusWidth: Dp = 2.dp,
    cornerRadius: Dp = 8.dp
): Modifier {
    val isFocused by interactionSource.collectIsFocusedAsState()
    return if (isFocused) {
        this.border(
            border = BorderStroke(focusWidth, focusColor),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(cornerRadius)
        )
    } else {
        this
    }
}
