package com.aranguriapps.learnwall.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aranguriapps.learnwall.domain.model.Author
import com.aranguriapps.learnwall.ui.theme.LearnWallTheme
import com.aranguriapps.learnwall.ui.theme.PillShape
import com.aranguriapps.learnwall.ui.theme.Spacing
import learnwall.shared.generated.resources.Res
import learnwall.shared.generated.resources.follow
import learnwall.shared.generated.resources.following
import org.jetbrains.compose.resources.stringResource

/** Filled "Follow" or outlined "Following" pill. */
@Composable
fun FollowButton(
    following: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val buttonModifier = modifier.heightIn(min = 36.dp)
    if (following) {
        OutlinedButton(onClick = onClick, enabled = enabled, shape = PillShape, modifier = buttonModifier) {
            Text(stringResource(Res.string.following))
        }
    } else {
        Button(onClick = onClick, enabled = enabled, shape = PillShape, modifier = buttonModifier) {
            Text(stringResource(Res.string.follow))
        }
    }
}

/** Avatar, name, flag and @username, with an optional trailing slot. */
@Composable
fun PersonRow(
    person: Author,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailing: @Composable () -> Unit = {},
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(vertical = Spacing.sm, horizontal = Spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        Avatar(name = person.displayName, colorIndex = person.avatarColor, size = 44.dp)
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    person.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                CountryFlag(person.countryCode)
            }
            Text(
                subtitle ?: "@${person.username}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        trailing()
    }
}

@Preview
@Composable
private fun PersonRowPreview() {
    LearnWallTheme {
        PersonRow(
            person = Author("1", "mateo_dev", "Mateo Gómez", "AR", 1),
            onClick = {},
            trailing = { FollowButton(following = false, onClick = {}) },
        )
    }
}
