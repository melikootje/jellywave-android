package com.jellywave.util

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

/**
 * Helpers for detecting Digital Audio Player (DAP) / small screen mode.
 * DAP mode enables D-pad-friendly UI: larger tap targets, focus rings, reduced animations.
 */
object WindowSizeHelper {

    /** Returns true if the device screen is very small (likely a DAP like Innioasis Y1). */
    @Composable
    fun isDapFormFactor(): Boolean {
        val config = LocalConfiguration.current
        return config.screenWidthDp < 360 || config.screenHeightDp < 480
    }

    /** Returns true if small screen OR manual DAP mode override is set in prefs. */
    @Composable
    fun rememberDapMode(manualOverride: Boolean = false): Boolean {
        val isSmallScreen = isDapFormFactor()
        return remember(isSmallScreen, manualOverride) { isSmallScreen || manualOverride }
    }
}
