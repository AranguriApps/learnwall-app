package com.aranguriapps.learnwall.ui.screens.welcome

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aranguriapps.learnwall.ui.components.AppLogo
import com.aranguriapps.learnwall.ui.components.LearnWallButton
import com.aranguriapps.learnwall.ui.theme.LearnWallTheme
import com.aranguriapps.learnwall.ui.theme.Spacing
import learnwall.shared.generated.resources.Res
import learnwall.shared.generated.resources.ic_leaderboard
import learnwall.shared.generated.resources.ic_menu_book
import learnwall.shared.generated.resources.ic_psychiatry
import learnwall.shared.generated.resources.welcome_body_1
import learnwall.shared.generated.resources.welcome_body_2
import learnwall.shared.generated.resources.welcome_body_3
import learnwall.shared.generated.resources.welcome_get_started
import learnwall.shared.generated.resources.welcome_have_account
import learnwall.shared.generated.resources.welcome_title_1
import learnwall.shared.generated.resources.welcome_title_2
import learnwall.shared.generated.resources.welcome_title_3
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private data class WelcomePage(
    val icon: DrawableResource,
    val title: StringResource,
    val body: StringResource,
)

private val pages =
    listOf(
        WelcomePage(Res.drawable.ic_psychiatry, Res.string.welcome_title_1, Res.string.welcome_body_1),
        WelcomePage(Res.drawable.ic_menu_book, Res.string.welcome_title_2, Res.string.welcome_body_2),
        WelcomePage(Res.drawable.ic_leaderboard, Res.string.welcome_title_3, Res.string.welcome_body_3),
    )

@Composable
fun WelcomeScreen(
    onStartClick: () -> Unit,
    onSignInClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pagerState = rememberPagerState { pages.size }
    Box(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).safeDrawingPadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 480.dp).fillMaxSize().padding(Spacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { index ->
                WelcomePageContent(page = pages[index])
            }
            PagerDots(count = pages.size, selected = pagerState.currentPage)
            Spacer(Modifier.height(Spacing.xl))
            LearnWallButton(text = stringResource(Res.string.welcome_get_started), onClick = onStartClick)
            Spacer(Modifier.height(Spacing.md))
            LearnWallButton(
                text = stringResource(Res.string.welcome_have_account),
                onClick = onSignInClick,
                outlined = true,
            )
        }
    }
}

@Composable
private fun WelcomePageContent(
    page: WelcomePage,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AppLogo(size = 140.dp, icon = page.icon)
        Spacer(Modifier.height(Spacing.sm))
        Text(
            text = stringResource(page.title),
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(page.body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun PagerDots(
    count: Int,
    selected: Int,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        repeat(count) { index ->
            val color by animateColorAsState(
                if (index == selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
            )
            Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        }
    }
}

@Preview
@Composable
private fun WelcomeScreenPreview() {
    LearnWallTheme {
        WelcomeScreen(onStartClick = {}, onSignInClick = {}, modifier = Modifier.fillMaxWidth())
    }
}
