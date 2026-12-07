package com.aranguriapps.learnwall.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aranguriapps.learnwall.core.formatThousands
import com.aranguriapps.learnwall.domain.model.Author
import com.aranguriapps.learnwall.domain.model.LeaderboardEntry
import com.aranguriapps.learnwall.ui.theme.LearnWallTheme
import com.aranguriapps.learnwall.ui.theme.Spacing
import learnwall.shared.generated.resources.Res
import learnwall.shared.generated.resources.ic_local_fire_department_filled
import learnwall.shared.generated.resources.ranking_points
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private val Gold = Color(0xFFF5B82E)
private val Silver = Color(0xFFB8C0CC)
private val Bronze = Color(0xFFD08B5B)
private const val GROW_MS = 500

private fun medalColor(rank: Int): Color =
    when (rank) {
        1 -> Gold
        2 -> Silver
        else -> Bronze
    }

/** Top three learners with bars that grow from zero: 2nd, 1st, 3rd. */
@Composable
fun Podium(
    top: List<LeaderboardEntry>,
    currentUserId: String?,
    onPersonClick: (Author) -> Unit,
    modifier: Modifier = Modifier,
) {
    val order = listOfNotNull(top.getOrNull(1), top.getOrNull(0), top.getOrNull(2))
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        verticalAlignment = Alignment.Bottom,
    ) {
        order.forEach { entry ->
            val barHeight =
                when (entry.rank) {
                    1 -> 120.dp
                    2 -> 92.dp
                    else -> 72.dp
                }
            val grow = remember(entry.author.id) { Animatable(0f) }
            LaunchedEffect(entry.author.id) { grow.animateTo(1f, tween(GROW_MS, easing = FastOutSlowInEasing)) }
            Column(
                modifier = Modifier.weight(1f).clickable { onPersonClick(entry.author) },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.xs),
            ) {
                Box(contentAlignment = Alignment.BottomEnd) {
                    Avatar(
                        name = entry.author.displayName,
                        colorIndex = entry.author.avatarColor,
                        size = if (entry.rank == 1) 64.dp else 52.dp,
                        modifier = Modifier.border(3.dp, medalColor(entry.rank), CircleShape),
                    )
                    Box(
                        Modifier.size(22.dp).background(medalColor(entry.rank), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            entry.rank.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                    }
                }
                Text(
                    entry.author.displayName.substringBefore(' '),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (entry.author.id == currentUserId) FontWeight.Bold else FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    stringResource(Res.string.ranking_points, entry.points.formatThousands()),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(barHeight * grow.value)
                            .background(
                                medalColor(entry.rank).copy(alpha = 0.25f),
                                RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
                            ),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    CountryFlag(entry.author.countryCode, modifier = Modifier.padding(top = Spacing.sm))
                }
            }
        }
    }
}

/** One leaderboard position below the podium. */
@Composable
fun LeaderboardRow(
    entry: LeaderboardEntry,
    isMe: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .background(
                    if (isMe) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                    MaterialTheme.shapes.medium,
                ).clickable(onClick = onClick)
                .padding(horizontal = Spacing.md, vertical = Spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        Text(
            "#${entry.rank}",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.End,
            modifier = Modifier.width(36.dp),
        )
        Avatar(name = entry.author.displayName, colorIndex = entry.author.avatarColor)
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    entry.author.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                CountryFlag(entry.author.countryCode)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                Icon(
                    painterResource(Res.drawable.ic_local_fire_department_filled),
                    contentDescription = null,
                    tint =
                        if (entry.currentStreak >
                            0
                        ) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.outline
                        },
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    entry.currentStreak.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Text(
            stringResource(Res.string.ranking_points, entry.points.formatThousands()),
            style = MaterialTheme.typography.titleSmall,
        )
    }
}

@Preview
@Composable
private fun PodiumPreview() {
    val people =
        listOf(
            LeaderboardEntry(1, Author("1", "ana", "Ana Souza", "BR", 2), 539, 22),
            LeaderboardEntry(2, Author("2", "mateo", "Mateo Gómez", "AR", 1), 537, 32),
            LeaderboardEntry(3, Author("3", "kasia", "Kasia Nowak", "PL", 6), 505, 1),
        )
    LearnWallTheme {
        Column {
            Podium(top = people, currentUserId = null, onPersonClick = {})
            LeaderboardRow(people.first(), isMe = true, onClick = {})
        }
    }
}
