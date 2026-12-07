package com.aranguriapps.learnwall.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import com.aranguriapps.learnwall.ui.theme.LearnWallTheme
import kotlinx.coroutines.delay

private const val POP_FROM = 0.85f
private const val RISE_PX = 40f

/**
 * Fades, scales and lifts [content] into place the first time it is shown, after [delayMillis].
 * When [enabled] is false the content shows at once, which keeps list items from replaying it on scroll.
 */
@Composable
fun PopIn(
    modifier: Modifier = Modifier,
    delayMillis: Long = 0L,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val progress = remember { Animatable(if (enabled) 0f else 1f) }
    LaunchedEffect(Unit) {
        if (!enabled) return@LaunchedEffect
        delay(delayMillis)
        progress.animateTo(1f, spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow))
    }
    Box(
        modifier =
            modifier.graphicsLayer {
                val p = progress.value
                alpha = p.coerceIn(0f, 1f)
                scaleX = POP_FROM + (1 - POP_FROM) * p
                scaleY = POP_FROM + (1 - POP_FROM) * p
                translationY = (1 - p) * RISE_PX
            },
    ) { content() }
}

@Preview
@Composable
private fun PopInPreview() {
    LearnWallTheme { PopIn { Text("Hello") } }
}
