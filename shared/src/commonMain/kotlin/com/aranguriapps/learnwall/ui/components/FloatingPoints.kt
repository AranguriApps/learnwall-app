package com.aranguriapps.learnwall.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

private const val FLOAT_DURATION_MS = 600

/** "+10" that rises 24 dp and fades out, then calls [onFinish]. */
@Composable
fun FloatingPoints(
    points: Int,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val progress = remember { Animatable(0f) }
    val currentOnFinish by rememberUpdatedState(onFinish)
    val rise = with(LocalDensity.current) { 24.dp.toPx() }
    LaunchedEffect(points) {
        launch { progress.animateTo(1f, tween(FLOAT_DURATION_MS)) }.join()
        currentOnFinish()
    }
    Text(
        text = "+$points",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.secondary,
        modifier =
            modifier.graphicsLayer {
                translationY = -rise * progress.value
                alpha = 1f - progress.value
            },
    )
}
