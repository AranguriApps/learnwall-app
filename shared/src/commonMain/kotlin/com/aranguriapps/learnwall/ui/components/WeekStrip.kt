package com.aranguriapps.learnwall.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aranguriapps.learnwall.ui.screens.today.WeekDay
import com.aranguriapps.learnwall.ui.screens.today.WeekDayState
import com.aranguriapps.learnwall.ui.theme.LearnWallTheme
import com.aranguriapps.learnwall.ui.theme.Spacing
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import learnwall.shared.generated.resources.Res
import learnwall.shared.generated.resources.ic_check
import org.jetbrains.compose.resources.painterResource

private val DAY_LETTERS = listOf("M", "T", "W", "T", "F", "S", "S")

/** Seven circles for the last seven days: filled when active, outlined for today, gray when missed. */
@Composable
fun WeekStrip(
    days: List<WeekDay>,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        days.forEach { day ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.xs),
            ) {
                Text(
                    text = DAY_LETTERS[day.date.dayOfWeek.ordinal],
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                DayCircle(state = day.state)
            }
        }
    }
}

@Composable
private fun DayCircle(
    state: WeekDayState,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val fill =
        when (state) {
            WeekDayState.Active, WeekDayState.TodayActive -> colors.primary
            WeekDayState.Missed -> colors.surfaceContainerHigh
            WeekDayState.Today, WeekDayState.Upcoming -> Color.Transparent
        }
    val border =
        when (state) {
            WeekDayState.Today, WeekDayState.TodayActive -> colors.secondary
            WeekDayState.Upcoming -> colors.outline
            else -> Color.Transparent
        }
    Box(
        modifier =
            modifier
                .size(36.dp)
                .border(2.dp, border, CircleShape)
                .background(fill, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (state == WeekDayState.Active || state == WeekDayState.TodayActive) {
            Icon(
                painterResource(Res.drawable.ic_check),
                contentDescription = null,
                tint = colors.onPrimary,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Preview
@Composable
private fun WeekStripPreview() {
    val monday = LocalDate(2026, 12, 7)
    val states =
        listOf(
            WeekDayState.Active,
            WeekDayState.Missed,
            WeekDayState.Active,
            WeekDayState.Today,
            WeekDayState.Upcoming,
            WeekDayState.Upcoming,
            WeekDayState.Upcoming,
        )
    LearnWallTheme {
        WeekStrip(days = states.mapIndexed { index, state -> WeekDay(monday.plus(index, DateTimeUnit.DAY), state) })
    }
}
