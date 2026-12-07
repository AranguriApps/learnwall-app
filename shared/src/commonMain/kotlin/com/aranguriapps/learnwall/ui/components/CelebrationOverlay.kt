package com.aranguriapps.learnwall.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aranguriapps.learnwall.ui.theme.LearnWallTheme
import com.aranguriapps.learnwall.ui.theme.Spacing
import learnwall.shared.generated.resources.Res
import learnwall.shared.generated.resources.celebration_points
import learnwall.shared.generated.resources.ic_local_fire_department_filled
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI

private const val COUNT_UP_MS = 900
private const val ICON_DELAY_MS = 120L

/** What a [CelebrationOverlay] shows. [points] counts up from zero when it is positive. */
data class CelebrationSpec(
    val icon: DrawableResource,
    val title: String,
    val message: String,
    val points: Int = 0,
    val accent: Color? = null,
)

/**
 * Full screen celebration: a dimmed scrim, a burst of confetti and a card that springs in with a glowing icon,
 * a title, a message and the points earned counting up. Tapping anywhere or [actionText] dismisses it.
 */
@Composable
fun CelebrationOverlay(
    spec: CelebrationSpec?,
    actionText: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = spec != null,
        enter = fadeIn(tween(250)),
        exit = fadeOut(tween(200)),
        modifier = modifier,
    ) {
        val shown = remember { spec } ?: return@AnimatedVisibility
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                        onDismiss()
                    },
            contentAlignment = Alignment.Center,
        ) {
            CelebrationCard(spec = shown, actionText = actionText, onDismiss = onDismiss)
            ConfettiBurst(
                modifier = Modifier.fillMaxSize(),
                key = shown,
                origin = Offset(0f, 0.9f),
                particleCount = 90,
                direction = (-PI / 3).toFloat(),
                spread = 0.8f,
            )
            ConfettiBurst(
                modifier = Modifier.fillMaxSize(),
                key = shown to 1,
                origin = Offset(1f, 0.9f),
                particleCount = 90,
                direction = (-2 * PI / 3).toFloat(),
                spread = 0.8f,
            )
        }
    }
}

@Composable
private fun CelebrationCard(
    spec: CelebrationSpec,
    actionText: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = spec.accent ?: MaterialTheme.colorScheme.secondary
    val cardScale = remember { Animatable(0.6f) }
    val iconScale = remember { Animatable(0f) }
    var target by remember { mutableIntStateOf(0) }
    val counted by animateIntAsState(target, tween(COUNT_UP_MS))
    LaunchedEffect(spec) {
        cardScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
    }
    LaunchedEffect(spec) {
        kotlinx.coroutines.delay(ICON_DELAY_MS)
        iconScale.animateTo(1f, spring(dampingRatio = 0.35f, stiffness = Spring.StiffnessMediumLow))
        target = spec.points
    }
    val glow = rememberInfiniteTransition()
    val glowScale by glow.animateFloat(
        initialValue = 1f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
    )
    val glowAlpha by glow.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.1f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
    )
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 6.dp,
        shadowElevation = 12.dp,
        modifier =
            modifier
                .padding(Spacing.xl)
                .widthIn(max = 360.dp)
                .graphicsLayer {
                    scaleX = cardScale.value
                    scaleY = cardScale.value
                    alpha = ((cardScale.value - 0.6f) / 0.4f).coerceIn(0f, 1f)
                }.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
    ) {
        Column(
            modifier = Modifier.padding(horizontal = Spacing.xl, vertical = Spacing.xxl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(112.dp)) {
                Box(
                    Modifier
                        .size(88.dp)
                        .scale(glowScale * iconScale.value)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = glowAlpha)),
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier =
                        Modifier
                            .size(80.dp)
                            .scale(iconScale.value)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.18f)),
                ) {
                    Icon(
                        painterResource(spec.icon),
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(44.dp),
                    )
                }
            }
            Text(
                spec.title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Text(
                spec.message,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            if (spec.points > 0) {
                Text(
                    stringResource(Res.string.celebration_points, counted),
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                )
            }
            LearnWallButton(
                text = actionText,
                onClick = onDismiss,
                containerColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = Spacing.sm),
            )
        }
    }
}

@Preview
@Composable
private fun CelebrationOverlayPreview() {
    LearnWallTheme {
        CelebrationOverlay(
            spec =
                CelebrationSpec(
                    icon = Res.drawable.ic_local_fire_department_filled,
                    title = "14-day streak!",
                    message = "You learned something today. See you tomorrow.",
                    points = 10,
                ),
            actionText = "Keep going",
            onDismiss = {},
        )
    }
}
