package com.aranguriapps.learnwall.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aranguriapps.learnwall.core.formatShort
import com.aranguriapps.learnwall.ui.theme.LearnWallTheme
import com.aranguriapps.learnwall.ui.theme.Spacing
import com.aranguriapps.learnwall.ui.theme.heatmapLevels
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import learnwall.shared.generated.resources.Res
import learnwall.shared.generated.resources.profile_activity_less
import learnwall.shared.generated.resources.profile_activity_more
import learnwall.shared.generated.resources.profile_activity_tooltip
import org.jetbrains.compose.resources.stringResource

const val HEATMAP_WEEKS = 16
private const val DAYS = 7
private const val GAP_RATIO = 0.18f
private const val APPEAR_MS = 600

/** Keeps cells at a readable size on wide windows. */
private val HEATMAP_MAX_WIDTH = 560.dp

/**
 * GitHub style activity grid: one column per week (oldest on the left), one row per weekday,
 * and four greens for 0, 1, 2 and 3+ entries. Tapping a cell shows its date and count.
 */
@Composable
fun ActivityHeatmap(
    counts: Map<LocalDate, Int>,
    today: LocalDate,
    modifier: Modifier = Modifier,
    weeks: Int = HEATMAP_WEEKS,
) {
    val levels = MaterialTheme.colorScheme.heatmapLevels
    val todayBorder = MaterialTheme.colorScheme.secondary
    val currentMonday = today.minus(today.dayOfWeek.isoDayNumber - 1, DateTimeUnit.DAY)
    val firstDay = currentMonday.minus((weeks - 1) * DAYS, DateTimeUnit.DAY)
    var selected by remember { mutableStateOf<LocalDate?>(null) }
    val appear = remember { Animatable(0f) }
    LaunchedEffect(Unit) { appear.animateTo(1f, tween(APPEAR_MS)) }
    val total = counts.values.sum()
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Canvas(
            modifier =
                Modifier
                    .align(Alignment.CenterHorizontally)
                    .widthIn(max = HEATMAP_MAX_WIDTH)
                    .fillMaxWidth()
                    .aspectRatio(weeks.toFloat() / DAYS)
                    .semantics { contentDescription = "$total entries in the last $weeks weeks" }
                    .pointerInput(firstDay, weeks) {
                        detectTapGestures { offset ->
                            val cell = size.width / (weeks + (weeks - 1) * GAP_RATIO)
                            val step = cell * (1 + GAP_RATIO)
                            val column = (offset.x / step).toInt()
                            val row = (offset.y / step).toInt()
                            val date = firstDay.plus(column * DAYS + row, DateTimeUnit.DAY)
                            selected = date.takeIf { column in 0 until weeks && row in 0 until DAYS && it <= today }
                        }
                    },
        ) {
            val cell = size.width / (weeks + (weeks - 1) * GAP_RATIO)
            val step = cell * (1 + GAP_RATIO)
            val radius = CornerRadius(cell * 0.2f)
            for (column in 0 until weeks) {
                val alpha = (appear.value * weeks - column * 0.6f).coerceIn(0f, 1f)
                for (row in 0 until DAYS) {
                    val date = firstDay.plus(column * DAYS + row, DateTimeUnit.DAY)
                    if (date > today) continue
                    val count = counts[date] ?: 0
                    val topLeft = Offset(column * step, row * step)
                    drawRoundRect(
                        color = levels[count.coerceAtMost(levels.lastIndex)],
                        topLeft = topLeft,
                        size = Size(cell, cell),
                        cornerRadius = radius,
                        alpha = alpha,
                    )
                    if (date == today || date == selected) {
                        drawRoundRect(
                            color = todayBorder,
                            topLeft = topLeft,
                            size = Size(cell, cell),
                            cornerRadius = radius,
                            style = Stroke(width = 1.5.dp.toPx()),
                            alpha = alpha,
                        )
                    }
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text =
                    selected?.let {
                        stringResource(
                            Res.string.profile_activity_tooltip,
                            it.formatShort(),
                            counts[it] ?: 0,
                        )
                    }
                        ?: "",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            Text(
                stringResource(Res.string.profile_activity_less),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.width(Spacing.xs))
            levels.forEach { color ->
                Box(Modifier.size(10.dp)) {
                    Canvas(Modifier.size(10.dp)) { drawRoundRect(color, cornerRadius = CornerRadius(2.dp.toPx())) }
                }
                Spacer(Modifier.width(3.dp))
            }
            Spacer(Modifier.width(Spacing.xs))
            Text(
                stringResource(Res.string.profile_activity_more),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview
@Composable
private fun ActivityHeatmapPreview() {
    val today = LocalDate(2026, 12, 7)
    LearnWallTheme {
        ActivityHeatmap(
            counts = (0 until 100).associate { today.minus(it, DateTimeUnit.DAY) to (it * 7 % 4) },
            today = today,
        )
    }
}
