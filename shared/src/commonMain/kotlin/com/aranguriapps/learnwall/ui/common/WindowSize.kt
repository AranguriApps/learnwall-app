package com.aranguriapps.learnwall.ui.common

import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.window.core.layout.WindowSizeClass

/** True for phone sized windows (< 600 dp wide): bottom bar and bottom sheets instead of rail and dialogs. */
@Composable
fun isCompactWidth(): Boolean =
    !currentWindowAdaptiveInfo().windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND)
