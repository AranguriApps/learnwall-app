package com.aranguriapps.learnwall.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aranguriapps.learnwall.core.formatShort
import com.aranguriapps.learnwall.domain.model.Subject
import com.aranguriapps.learnwall.domain.model.SubjectIcons
import com.aranguriapps.learnwall.domain.model.SubjectKind
import com.aranguriapps.learnwall.domain.readiness.Readiness
import com.aranguriapps.learnwall.ui.theme.LearnWallTheme
import com.aranguriapps.learnwall.ui.theme.Spacing
import com.aranguriapps.learnwall.ui.theme.paletteColor
import kotlinx.datetime.LocalDate
import learnwall.shared.generated.resources.Res
import learnwall.shared.generated.resources.ic_menu_book
import learnwall.shared.generated.resources.ic_school
import learnwall.shared.generated.resources.today_entries_count
import learnwall.shared.generated.resources.today_exam_in_days
import learnwall.shared.generated.resources.today_exam_today
import learnwall.shared.generated.resources.today_last_activity
import learnwall.shared.generated.resources.today_no_activity
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

fun subjectIcon(icon: String): DrawableResource =
    if (icon ==
        SubjectIcons.COURSE
    ) {
        Res.drawable.ic_school
    } else {
        Res.drawable.ic_menu_book
    }

/** Subject icon on a soft circle of its color. */
@Composable
fun SubjectBadge(
    subject: Subject,
    modifier: Modifier = Modifier,
) {
    val color = paletteColor(subject.color)
    Box(
        modifier = modifier.size(40.dp).background(color.copy(alpha = 0.16f), MaterialTheme.shapes.medium),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painterResource(subjectIcon(subject.icon)),
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(22.dp),
        )
    }
}

/** Row card with a subject's color, icon, number of entries and last activity. */
@Composable
fun SubjectCard(
    subject: Subject,
    entryCount: Int,
    lastEntry: LocalDate?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(Spacing.lg),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            SubjectBadge(subject)
            Column(modifier = Modifier.weight(1f)) {
                Text(subject.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    text =
                        lastEntry?.let { stringResource(Res.string.today_last_activity, it.formatShort()) }
                            ?: stringResource(Res.string.today_no_activity),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                stringResource(Res.string.today_entries_count, entryCount),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Compact card for the horizontal "Upcoming exams" row. */
@Composable
fun ExamCountdownCard(
    subject: Subject,
    daysLeft: Int,
    entryCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    readiness: Readiness? = null,
) {
    val color = paletteColor(subject.color)
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier.width(200.dp),
    ) {
        Column(modifier = Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            Box(Modifier.size(width = 32.dp, height = 4.dp).background(color, MaterialTheme.shapes.extraSmall))
            Text(subject.name, style = MaterialTheme.typography.titleMedium, maxLines = 1)
            Text(
                text =
                    if (daysLeft == 0) {
                        stringResource(Res.string.today_exam_today)
                    } else {
                        stringResource(Res.string.today_exam_in_days, daysLeft)
                    },
                style = MaterialTheme.typography.labelLarge,
                color = if (daysLeft <= 7) MaterialTheme.colorScheme.error else Color.Unspecified,
            )
            Text(
                stringResource(Res.string.today_entries_count, entryCount),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            readiness?.let {
                Row(
                    modifier = Modifier.padding(top = Spacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                ) {
                    ReadinessRing(it, size = 40.dp, strokeWidth = 4.dp, textStyle = MaterialTheme.typography.labelSmall)
                    Text(
                        readinessLabel(it.level),
                        style = MaterialTheme.typography.labelLarge,
                        color = readinessColor(it.level),
                    )
                }
            }
        }
    }
}

private val previewSubject =
    Subject("1", "Operating Systems", SubjectKind.Course, 1, SubjectIcons.COURSE, LocalDate(2026, 12, 20), false)

@Preview
@Composable
private fun SubjectCardsPreview() {
    LearnWallTheme {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            SubjectCard(previewSubject, entryCount = 9, lastEntry = LocalDate(2026, 12, 6), onClick = {})
            ExamCountdownCard(previewSubject, daysLeft = 12, entryCount = 9, onClick = {})
            Icon(painterResource(Res.drawable.ic_menu_book), contentDescription = null)
        }
    }
}
