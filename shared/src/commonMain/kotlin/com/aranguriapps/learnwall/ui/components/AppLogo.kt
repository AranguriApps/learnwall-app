package com.aranguriapps.learnwall.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aranguriapps.learnwall.ui.theme.LearnWallTheme

private const val UNITS = 100f
private const val BRICK_HEIGHT = 14f
private const val BRICK_RADIUS = 3.5f
private const val CORNER_FRACTION = 0.28f

private val LogoGreenLight = Color(0xFF3DBA6E)
private val LogoGreenDark = Color(0xFF1F7A45)
private val LogoAmber = Color(0xFFF5A524)

private class Brick(
    val x0: Float,
    val x1: Float,
    val y: Float,
    val color: Color,
)

/** A wall of notes: white bricks of different strength, like the activity heatmap, and an amber one for today. */
private val bricks =
    listOf(
        Brick(16f, 48f, 24f, Color.White.copy(alpha = 0.96f)),
        Brick(52f, 84f, 24f, LogoAmber),
        Brick(16f, 30f, 43f, Color.White.copy(alpha = 0.55f)),
        Brick(34f, 66f, 43f, Color.White.copy(alpha = 0.96f)),
        Brick(70f, 84f, 43f, Color.White.copy(alpha = 0.75f)),
        Brick(16f, 48f, 62f, Color.White.copy(alpha = 0.75f)),
        Brick(52f, 84f, 62f, Color.White.copy(alpha = 0.96f)),
    )

/** The LearnWall mark, drawn in code so it stays sharp at any size. The app icons use the same geometry. */
@Composable
fun AppLogo(
    modifier: Modifier = Modifier,
    size: Dp = 96.dp,
) {
    Canvas(modifier.size(size)) {
        val unit = this.size.minDimension / UNITS
        drawRoundRect(
            brush =
                Brush.linearGradient(
                    listOf(LogoGreenLight, LogoGreenDark),
                    Offset.Zero,
                    Offset(this.size.width, this.size.height),
                ),
            cornerRadius = CornerRadius(this.size.minDimension * CORNER_FRACTION),
        )
        bricks.forEach { brick ->
            drawRoundRect(
                color = brick.color,
                topLeft = Offset(brick.x0 * unit, brick.y * unit),
                size = Size((brick.x1 - brick.x0) * unit, BRICK_HEIGHT * unit),
                cornerRadius = CornerRadius(BRICK_RADIUS * unit),
            )
        }
    }
}

@Preview
@Composable
private fun AppLogoPreview() {
    LearnWallTheme { AppLogo() }
}
