package com.aranguriapps.learnwall.ui.screens.main

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.aranguriapps.learnwall.ui.common.isCompactWidth
import com.aranguriapps.learnwall.ui.screens.feed.FeedScreen
import com.aranguriapps.learnwall.ui.screens.profile.ProfileScreen
import com.aranguriapps.learnwall.ui.screens.ranking.RankingScreen
import com.aranguriapps.learnwall.ui.screens.today.TodayScreen
import learnwall.shared.generated.resources.Res
import learnwall.shared.generated.resources.ic_dynamic_feed
import learnwall.shared.generated.resources.ic_dynamic_feed_filled
import learnwall.shared.generated.resources.ic_home
import learnwall.shared.generated.resources.ic_home_filled
import learnwall.shared.generated.resources.ic_leaderboard
import learnwall.shared.generated.resources.ic_leaderboard_filled
import learnwall.shared.generated.resources.ic_person
import learnwall.shared.generated.resources.ic_person_filled
import learnwall.shared.generated.resources.nav_feed
import learnwall.shared.generated.resources.nav_profile
import learnwall.shared.generated.resources.nav_ranking
import learnwall.shared.generated.resources.nav_today
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

enum class MainTab(
    val label: StringResource,
    val icon: DrawableResource,
    val selectedIcon: DrawableResource,
) {
    Today(Res.string.nav_today, Res.drawable.ic_home, Res.drawable.ic_home_filled),
    Feed(Res.string.nav_feed, Res.drawable.ic_dynamic_feed, Res.drawable.ic_dynamic_feed_filled),
    Ranking(Res.string.nav_ranking, Res.drawable.ic_leaderboard, Res.drawable.ic_leaderboard_filled),
    Profile(Res.string.nav_profile, Res.drawable.ic_person, Res.drawable.ic_person_filled),
}

/** Main shell: bottom navigation bar on compact windows and a navigation rail on wider ones. */
@Composable
fun MainScaffold(
    onStartRecall: () -> Unit,
    onPersonClick: (String) -> Unit,
    onSearchClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onSubjectClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    todayRefreshKey: Any? = null,
) {
    var tab by rememberSaveable { mutableStateOfTab() }
    val compact = isCompactWidth()
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (compact) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
                    MainTab.entries.forEach { item ->
                        NavigationBarItem(
                            selected = item == tab,
                            onClick = { tab = item },
                            icon = { TabIcon(item, item == tab) },
                            label = { Text(stringResource(item.label)) },
                            colors =
                                NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                ),
                        )
                    }
                }
            }
        },
    ) { padding ->
        Row(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (!compact) {
                NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                    MainTab.entries.forEach { item ->
                        NavigationRailItem(
                            selected = item == tab,
                            onClick = { tab = item },
                            icon = { TabIcon(item, item == tab) },
                            label = { Text(stringResource(item.label)) },
                            colors =
                                NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                ),
                        )
                    }
                }
            }
            Box(modifier = Modifier.weight(1f).fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                when (tab) {
                    MainTab.Today -> {
                        TodayScreen(
                            onStartRecall = onStartRecall,
                            onSubjectClick = onSubjectClick,
                            refreshKey = todayRefreshKey,
                        )
                    }

                    MainTab.Feed -> {
                        FeedScreen(onPersonClick = onPersonClick, onSearchClick = onSearchClick)
                    }

                    MainTab.Ranking -> {
                        RankingScreen(onPersonClick = onPersonClick)
                    }

                    MainTab.Profile -> {
                        ProfileScreen(
                            username = null,
                            onPersonClick = onPersonClick,
                            onSettingsClick = onSettingsClick,
                            onSubjectClick = onSubjectClick,
                        )
                    }
                }
            }
        }
    }
}

private fun mutableStateOfTab() = androidx.compose.runtime.mutableStateOf(MainTab.Today)

@Composable
private fun TabIcon(
    tab: MainTab,
    selected: Boolean,
    modifier: Modifier = Modifier,
) {
    Icon(painterResource(if (selected) tab.selectedIcon else tab.icon), contentDescription = null, modifier = modifier)
}
