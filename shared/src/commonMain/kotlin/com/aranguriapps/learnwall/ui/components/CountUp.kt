package com.aranguriapps.learnwall.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import kotlin.math.roundToInt

private const val COUNT_UP_MS = 900

/** Counts from zero up to [target] the first time it is shown, then follows [target] smoothly. */
@Composable
fun rememberCountUp(target: Int): Int {
    val value = remember { Animatable(0f) }
    LaunchedEffect(target) { value.animateTo(target.toFloat(), tween(COUNT_UP_MS, easing = FastOutSlowInEasing)) }
    return value.value.roundToInt()
}
