package com.aranguriapps.learnwall.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aranguriapps.learnwall.ui.theme.LearnWallTheme
import com.aranguriapps.learnwall.ui.theme.Spacing

private const val FLIP_DURATION_MS = 400
private const val HALF_TURN = 180f
private const val QUARTER_TURN = 90f

/** Card that turns around (rotationY 0 → 180) to show its back when [flipped] becomes true. */
@Composable
fun Flashcard(
    flipped: Boolean,
    front: @Composable () -> Unit,
    back: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    val rotation by animateFloatAsState(if (flipped) HALF_TURN else 0f, tween(FLIP_DURATION_MS), label = "flip")
    Surface(
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        color = MaterialTheme.colorScheme.surface,
        modifier =
            modifier.fillMaxWidth().graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            },
    ) {
        Box(
            modifier =
                Modifier.padding(Spacing.xl).graphicsLayer {
                    if (rotation > QUARTER_TURN) rotationY = HALF_TURN
                },
        ) {
            if (rotation > QUARTER_TURN) back() else front()
        }
    }
}

@Preview
@Composable
private fun FlashcardPreview() {
    LearnWallTheme { Flashcard(flipped = false, front = { Text("Question") }, back = { Text("Answer") }) }
}
