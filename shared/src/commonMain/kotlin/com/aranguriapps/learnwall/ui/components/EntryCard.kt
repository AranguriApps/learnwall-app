package com.aranguriapps.learnwall.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aranguriapps.learnwall.core.RelativeTime
import com.aranguriapps.learnwall.core.RelativeTimeFormatter
import com.aranguriapps.learnwall.core.formatShort
import com.aranguriapps.learnwall.domain.model.Author
import com.aranguriapps.learnwall.domain.model.FeedItem
import com.aranguriapps.learnwall.domain.model.SubjectTag
import com.aranguriapps.learnwall.ui.theme.LearnWallTheme
import com.aranguriapps.learnwall.ui.theme.PillShape
import com.aranguriapps.learnwall.ui.theme.Spacing
import com.aranguriapps.learnwall.ui.theme.paletteColor
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import learnwall.shared.generated.resources.Res
import learnwall.shared.generated.resources.entry_private_badge
import learnwall.shared.generated.resources.entry_react
import learnwall.shared.generated.resources.entry_read_more
import learnwall.shared.generated.resources.entry_still_unclear
import learnwall.shared.generated.resources.ic_help
import learnwall.shared.generated.resources.ic_lightbulb
import learnwall.shared.generated.resources.ic_lightbulb_filled
import learnwall.shared.generated.resources.ic_visibility_off
import learnwall.shared.generated.resources.time_days
import learnwall.shared.generated.resources.time_hours
import learnwall.shared.generated.resources.time_minutes
import learnwall.shared.generated.resources.time_now
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Clock
import kotlin.time.Instant

private const val COLLAPSED_LINES = 6

@Composable
fun relativeTimeText(
    then: Instant,
    now: Instant = Clock.System.now(),
): String =
    when (val relative = RelativeTimeFormatter.format(then, now, TimeZone.currentSystemDefault())) {
        RelativeTime.Now -> stringResource(Res.string.time_now)
        is RelativeTime.Minutes -> stringResource(Res.string.time_minutes, relative.value)
        is RelativeTime.Hours -> stringResource(Res.string.time_hours, relative.value)
        is RelativeTime.Days -> stringResource(Res.string.time_days, relative.value)
        is RelativeTime.Date -> relative.date.formatShort()
    }

/** Pill with the subject's color dot and name. */
@Composable
fun SubjectPill(
    subject: SubjectTag,
    modifier: Modifier = Modifier,
) {
    val color = paletteColor(subject.color)
    Row(
        modifier =
            modifier
                .background(color.copy(alpha = 0.12f), PillShape)
                .padding(horizontal = Spacing.md, vertical = Spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(Modifier.size(8.dp).background(color, CircleShape))
        Text(subject.name, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}

/** Marks a note only its author can see. */
@Composable
private fun PrivatePill(modifier: Modifier = Modifier) {
    Row(
        modifier =
            modifier
                .background(MaterialTheme.colorScheme.surfaceContainer, PillShape)
                .padding(horizontal = Spacing.md, vertical = Spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        Icon(
            painterResource(Res.drawable.ic_visibility_off),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(14.dp),
        )
        Text(
            stringResource(Res.string.entry_private_badge),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** A learning entry as shown in the feed and on profile walls. */
@Composable
fun EntryCard(
    item: FeedItem,
    onAuthorClick: () -> Unit,
    onReactClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by rememberSaveable(item.entryId) { mutableStateOf(false) }
    var overflowing by remember(item.entryId) { mutableStateOf(false) }
    Surface(
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            // The reaction button already has a 48 dp touch target, so the bottom padding is smaller.
            modifier =
                Modifier
                    .padding(start = Spacing.lg, top = Spacing.lg, end = Spacing.lg, bottom = Spacing.xs)
                    .animateContentSize(),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().clickable(onClick = onAuthorClick),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                Avatar(name = item.author.displayName, colorIndex = item.author.avatarColor)
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            item.author.displayName,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        CountryFlag(item.author.countryCode)
                    }
                    Text(
                        "@${item.author.username} · ${relativeTimeText(item.createdAt)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SubjectPill(item.subject)
                if (item.isPrivate) PrivatePill()
            }
            Text(
                text = item.content,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = if (expanded) Int.MAX_VALUE else COLLAPSED_LINES,
                overflow = TextOverflow.Ellipsis,
                onTextLayout = { if (!expanded) overflowing = it.hasVisualOverflow },
            )
            if (overflowing && !expanded) {
                TextButton(onClick = { expanded = true }, modifier = Modifier.padding(0.dp)) {
                    Text(stringResource(Res.string.entry_read_more))
                }
            }
            item.openQuestion?.let { question ->
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceContainer, MaterialTheme.shapes.medium)
                            .padding(Spacing.md),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                ) {
                    Icon(
                        painterResource(Res.drawable.ic_help),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        stringResource(Res.string.entry_still_unclear, question),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                ConfidenceIndicator(value = item.confidence)
                Spacer(Modifier.weight(1f))
                ReactionButton(count = item.reactionCount, reacted = item.reactedByMe, onClick = onReactClick)
            }
        }
    }
}

@Composable
private fun ReactionButton(
    count: Int,
    reacted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scale = remember { Animatable(1f) }
    var pressed by remember { mutableIntStateOf(0) }
    LaunchedEffect(pressed) {
        if (pressed > 0) {
            scale.animateTo(1.3f, spring(stiffness = Spring.StiffnessHigh))
            scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
        }
    }
    val tint = if (reacted) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        IconToggleButton(
            checked = reacted,
            onCheckedChange = {
                if (!reacted) pressed++
                onClick()
            },
        ) {
            Icon(
                painterResource(if (reacted) Res.drawable.ic_lightbulb_filled else Res.drawable.ic_lightbulb),
                contentDescription = stringResource(Res.string.entry_react),
                tint = tint,
                modifier = Modifier.scale(scale.value),
            )
        }
        if (count > 0) Text(count.toString(), style = MaterialTheme.typography.labelLarge, color = tint)
    }
}

@Preview
@Composable
private fun EntryCardPreview() {
    LearnWallTheme {
        EntryCard(
            item =
                FeedItem(
                    entryId = "1",
                    createdAt = Instant.parse("2026-12-07T12:00:00Z"),
                    entryDate = LocalDate(2026, 12, 7),
                    content = "Virtual memory lets every process believe it owns a big contiguous address space.",
                    openQuestion = "How big should a page be?",
                    confidence = 4,
                    author = Author("u", "lucia_learns", "Lucía Fernández", "AR", 0),
                    subject = SubjectTag("s", "Operating Systems", 1),
                    reactionCount = 3,
                    reactedByMe = true,
                ),
            onAuthorClick = {},
            onReactClick = {},
        )
    }
}
