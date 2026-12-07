package com.aranguriapps.learnwall.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aranguriapps.learnwall.domain.readiness.Readiness
import com.aranguriapps.learnwall.domain.readiness.ReadinessLevel
import com.aranguriapps.learnwall.domain.readiness.ReadinessTip
import com.aranguriapps.learnwall.ui.theme.LearnWallTheme
import com.aranguriapps.learnwall.ui.theme.Spacing
import learnwall.shared.generated.resources.Res
import learnwall.shared.generated.resources.readiness_confidence
import learnwall.shared.generated.resources.readiness_coverage
import learnwall.shared.generated.resources.readiness_exam_ready
import learnwall.shared.generated.resources.readiness_needs_work
import learnwall.shared.generated.resources.readiness_on_track
import learnwall.shared.generated.resources.readiness_percent
import learnwall.shared.generated.resources.readiness_recall
import org.jetbrains.compose.resources.stringResource

private const val RING_MS = 800
private const val FULL_CIRCLE = 360f
private const val START_ANGLE = -90f

@Composable
fun readinessLabel(level: ReadinessLevel): String =
    stringResource(
        when (level) {
            ReadinessLevel.NeedsWork -> Res.string.readiness_needs_work
            ReadinessLevel.OnTrack -> Res.string.readiness_on_track
            ReadinessLevel.ExamReady -> Res.string.readiness_exam_ready
        },
    )

@Composable
fun readinessColor(level: ReadinessLevel): Color =
    when (level) {
        ReadinessLevel.NeedsWork -> MaterialTheme.colorScheme.error
        ReadinessLevel.OnTrack -> MaterialTheme.colorScheme.secondary
        ReadinessLevel.ExamReady -> MaterialTheme.colorScheme.primary
    }

/** Arc that animates from 0 to the readiness score, with the percentage in the middle. */
@Composable
fun ReadinessRing(
    readiness: Readiness,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    strokeWidth: Dp = 6.dp,
    textStyle: TextStyle = MaterialTheme.typography.labelLarge,
) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(readiness.score) {
        progress.animateTo(readiness.score / 100f, tween(RING_MS, easing = FastOutSlowInEasing))
    }
    val color = readinessColor(readiness.level)
    val track = MaterialTheme.colorScheme.surfaceContainerHigh
    val label = readinessLabel(readiness.level)
    Box(
        modifier = modifier.size(size).semantics { contentDescription = "${readiness.score}% · $label" },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
            val inset = strokeWidth.toPx() / 2
            val arcSize =
                androidx.compose.ui.geometry
                    .Size(this.size.width - 2 * inset, this.size.height - 2 * inset)
            val topLeft =
                androidx.compose.ui.geometry
                    .Offset(inset, inset)
            drawArc(track, 0f, FULL_CIRCLE, useCenter = false, topLeft = topLeft, size = arcSize, style = stroke)
            drawArc(
                color,
                START_ANGLE,
                FULL_CIRCLE * progress.value,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = stroke,
            )
        }
        Text(stringResource(Res.string.readiness_percent, (progress.value * 100).toInt()), style = textStyle)
    }
}

/** The three readiness components as labelled bars. */
@Composable
fun ReadinessBreakdown(
    readiness: Readiness,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        ReadinessBar(stringResource(Res.string.readiness_coverage), readiness.coverage)
        ReadinessBar(stringResource(Res.string.readiness_confidence), readiness.confidence)
        ReadinessBar(stringResource(Res.string.readiness_recall), readiness.recall)
    }
}

@Composable
private fun ReadinessBar(
    label: String,
    value: Double,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, modifier = Modifier.width(84.dp))
        LinearProgressIndicator(
            progress = { value.toFloat() },
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            strokeCap = StrokeCap.Round,
            drawStopIndicator = {},
            modifier = Modifier.weight(1f).height(8.dp),
        )
        Text(
            stringResource(Res.string.readiness_percent, (value * 100).toInt()),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(40.dp),
        )
    }
}

@Preview
@Composable
private fun ReadinessRingPreview() {
    val readiness = Readiness(55, 0.6, 0.5, 0.55, ReadinessLevel.OnTrack, ReadinessTip.GenerateGuide)
    LearnWallTheme {
        Column {
            ReadinessRing(readiness, size = 120.dp, strokeWidth = 10.dp)
            ReadinessBreakdown(readiness)
        }
    }
}
