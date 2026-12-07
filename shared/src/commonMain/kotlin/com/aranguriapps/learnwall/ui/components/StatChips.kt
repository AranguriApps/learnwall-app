package com.aranguriapps.learnwall.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aranguriapps.learnwall.core.formatThousands
import com.aranguriapps.learnwall.ui.theme.LearnWallTheme
import com.aranguriapps.learnwall.ui.theme.PillShape
import com.aranguriapps.learnwall.ui.theme.Spacing
import com.aranguriapps.learnwall.ui.theme.amberContainer
import com.aranguriapps.learnwall.ui.theme.onAmberContainer
import learnwall.shared.generated.resources.Res
import learnwall.shared.generated.resources.ic_local_fire_department_filled
import learnwall.shared.generated.resources.today_points
import learnwall.shared.generated.resources.today_streak_description
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private const val POINTS_COUNT_MS = 700

/** Amber chip with the person's points ("1,240 pts"). */
@Composable
fun PointsChip(
    points: Int,
    modifier: Modifier = Modifier,
) {
    val shown by animateIntAsState(points, tween(POINTS_COUNT_MS))
    Surface(shape = PillShape, color = MaterialTheme.colorScheme.amberContainer, modifier = modifier) {
        Text(
            text = stringResource(Res.string.today_points, shown.formatThousands()),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onAmberContainer,
            modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.sm),
        )
    }
}

/**
 * Flame with the current streak. The flame is gray while the streak is at risk and pulses when [pulseKey] changes.
 */
@Composable
fun StreakChip(
    streak: Int,
    active: Boolean,
    modifier: Modifier = Modifier,
    pulseKey: Any? = null,
) {
    val scale = remember { Animatable(1f) }
    LaunchedEffect(pulseKey) {
        if (pulseKey != null) {
            scale.animateTo(1.25f, spring(stiffness = Spring.StiffnessMedium))
            scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
        }
    }
    val description = stringResource(Res.string.today_streak_description, streak)
    Surface(
        shape = PillShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier.semantics { contentDescription = description },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.xs + 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_local_fire_department_filled),
                contentDescription = null,
                tint = if (active) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(20.dp).scale(scale.value),
            )
            Text(text = streak.toString(), style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Preview
@Composable
private fun StatChipsPreview() {
    LearnWallTheme {
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            PointsChip(points = 1240)
            StreakChip(streak = 12, active = true)
            StreakChip(streak = 12, active = false)
        }
    }
}
