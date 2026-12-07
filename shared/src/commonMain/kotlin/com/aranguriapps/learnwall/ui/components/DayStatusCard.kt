package com.aranguriapps.learnwall.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aranguriapps.learnwall.domain.scoring.StreakStatus
import com.aranguriapps.learnwall.ui.theme.LearnWallTheme
import com.aranguriapps.learnwall.ui.theme.Spacing
import com.aranguriapps.learnwall.ui.theme.amberContainer
import learnwall.shared.generated.resources.Res
import learnwall.shared.generated.resources.ic_check_circle_filled
import learnwall.shared.generated.resources.ic_local_fire_department_filled
import learnwall.shared.generated.resources.today_add_another
import learnwall.shared.generated.resources.today_cta
import learnwall.shared.generated.resources.today_done_body
import learnwall.shared.generated.resources.today_done_title
import learnwall.shared.generated.resources.today_not_logged_first
import learnwall.shared.generated.resources.today_not_logged_new
import learnwall.shared.generated.resources.today_not_logged_streak
import learnwall.shared.generated.resources.today_not_logged_title
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** The most important element of Today: whether the person logged and what to do next. */
@Composable
fun DayStatusCard(
    status: StreakStatus,
    streak: Int,
    onLogClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val done = status == StreakStatus.LoggedToday
    Surface(
        shape = MaterialTheme.shapes.large,
        color = if (done) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.amberContainer,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(Spacing.xl), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                Box(
                    modifier =
                        Modifier
                            .size(44.dp)
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.7f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    val icon =
                        if (done) Res.drawable.ic_check_circle_filled else Res.drawable.ic_local_fire_department_filled
                    Icon(
                        painter = painterResource(icon),
                        contentDescription = null,
                        tint = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(26.dp),
                    )
                }
                Text(
                    text = stringResource(if (done) Res.string.today_done_title else Res.string.today_not_logged_title),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f),
                )
            }
            Text(
                text =
                    when (status) {
                        StreakStatus.LoggedToday -> stringResource(Res.string.today_done_body, streak)
                        StreakStatus.AtRisk -> stringResource(Res.string.today_not_logged_streak, streak)
                        StreakStatus.StartNew -> stringResource(Res.string.today_not_logged_new)
                        StreakStatus.FirstEntry -> stringResource(Res.string.today_not_logged_first)
                    },
                style = MaterialTheme.typography.bodyMedium,
            )
            LearnWallButton(
                text = stringResource(if (done) Res.string.today_add_another else Res.string.today_cta),
                onClick = onLogClick,
                outlined = done,
                modifier = Modifier.padding(top = Spacing.sm),
            )
        }
    }
}

@Preview
@Composable
private fun DayStatusCardPreview() {
    LearnWallTheme {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            DayStatusCard(status = StreakStatus.AtRisk, streak = 12, onLogClick = {})
            DayStatusCard(status = StreakStatus.LoggedToday, streak = 13, onLogClick = {})
        }
    }
}
