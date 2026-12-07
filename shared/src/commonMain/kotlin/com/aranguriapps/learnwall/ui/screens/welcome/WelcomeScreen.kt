package com.aranguriapps.learnwall.ui.screens.welcome

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aranguriapps.learnwall.ui.components.AppLogo
import com.aranguriapps.learnwall.ui.components.Avatar
import com.aranguriapps.learnwall.ui.components.LearnWallButton
import com.aranguriapps.learnwall.ui.theme.LearnWallTheme
import com.aranguriapps.learnwall.ui.theme.PillShape
import com.aranguriapps.learnwall.ui.theme.Spacing
import com.aranguriapps.learnwall.ui.theme.amberContainer
import com.aranguriapps.learnwall.ui.theme.onAmberContainer
import com.aranguriapps.learnwall.ui.theme.paletteColor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import learnwall.shared.generated.resources.Res
import learnwall.shared.generated.resources.app_name
import learnwall.shared.generated.resources.celebration_points
import learnwall.shared.generated.resources.ic_auto_awesome
import learnwall.shared.generated.resources.ic_check
import learnwall.shared.generated.resources.ic_chevron_right
import learnwall.shared.generated.resources.ic_local_fire_department_filled
import learnwall.shared.generated.resources.welcome_body_1
import learnwall.shared.generated.resources.welcome_body_2
import learnwall.shared.generated.resources.welcome_body_3
import learnwall.shared.generated.resources.welcome_get_started
import learnwall.shared.generated.resources.welcome_have_account
import learnwall.shared.generated.resources.welcome_mock_follow
import learnwall.shared.generated.resources.welcome_mock_guide
import learnwall.shared.generated.resources.welcome_mock_quiz
import learnwall.shared.generated.resources.welcome_mock_today
import learnwall.shared.generated.resources.welcome_skip
import learnwall.shared.generated.resources.welcome_swipe
import learnwall.shared.generated.resources.welcome_title_1
import learnwall.shared.generated.resources.welcome_title_2
import learnwall.shared.generated.resources.welcome_title_3
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.absoluteValue

private const val WEEK_DAYS = 7
private const val PARALLAX = 0.45f
private const val ACTIONS_HEIGHT = 136

private enum class WelcomeIllustration { Habit, Guide, Together }

private data class WelcomePage(
    val illustration: WelcomeIllustration,
    val title: StringResource,
    val body: StringResource,
)

private val pages =
    listOf(
        WelcomePage(WelcomeIllustration.Habit, Res.string.welcome_title_1, Res.string.welcome_body_1),
        WelcomePage(WelcomeIllustration.Guide, Res.string.welcome_title_2, Res.string.welcome_body_2),
        WelcomePage(WelcomeIllustration.Together, Res.string.welcome_title_3, Res.string.welcome_body_3),
    )

/**
 * Three swipeable pages with animated illustrations. The sign up and sign in buttons only appear on the last page;
 * before that the bottom shows a swipe hint and the top a Skip link.
 */
@Composable
fun WelcomeScreen(
    onStartClick: () -> Unit,
    onSignInClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pagerState = rememberPagerState { pages.size }
    val scope = rememberCoroutineScope()
    val isLast = pagerState.currentPage == pages.lastIndex
    Box(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center,
    ) {
        AmbientBackground(page = pagerState.currentPage)
        Column(
            modifier = Modifier.safeDrawingPadding().widthIn(max = 480.dp).fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            WelcomeTopBar(
                showSkip = !isLast,
                onSkip = { scope.launch { pagerState.animateScrollToPage(pages.lastIndex) } },
            )
            HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { index ->
                WelcomePageContent(page = pages[index], index = index, pagerState = pagerState)
            }
            PageIndicator(count = pages.size, selected = pagerState.currentPage)
            Spacer(Modifier.height(Spacing.xl))
            AnimatedContent(
                targetState = isLast,
                transitionSpec = {
                    (
                        slideInVertically(
                            spring(stiffness = Spring.StiffnessMediumLow),
                        ) { it / 2 } + fadeIn()
                    ) togetherWith
                        (slideOutVertically { it / 2 } + fadeOut())
                },
                modifier = Modifier.fillMaxWidth().height(ACTIONS_HEIGHT.dp).padding(horizontal = Spacing.xl),
                contentAlignment = Alignment.TopCenter,
            ) { last ->
                if (last) {
                    Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                        LearnWallButton(text = stringResource(Res.string.welcome_get_started), onClick = onStartClick)
                        LearnWallButton(
                            text = stringResource(Res.string.welcome_have_account),
                            onClick = onSignInClick,
                            outlined = true,
                        )
                    }
                } else {
                    SwipeHint()
                }
            }
        }
    }
}

@Composable
private fun WelcomeTopBar(
    showSkip: Boolean,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth().height(56.dp).padding(horizontal = Spacing.lg),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppLogo(size = 32.dp)
        Text(
            stringResource(Res.string.app_name),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = Spacing.sm).weight(1f),
        )
        AnimatedVisibility(visible = showSkip, enter = fadeIn(), exit = fadeOut()) {
            TextButton(onClick = onSkip) { Text(stringResource(Res.string.welcome_skip)) }
        }
    }
}

/** Soft blobs that drift slowly and take the accent color of the current page. */
@Composable
private fun AmbientBackground(
    page: Int,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val accent by animateColorAsState(
        when (page) {
            0 -> colors.secondary
            1 -> colors.tertiary
            else -> colors.primary
        },
        tween(600),
    )
    val primary = colors.primary
    val drift = rememberInfiniteTransition()
    val t by drift.animateFloat(0f, 1f, infiniteRepeatable(tween(9000), RepeatMode.Reverse))
    Canvas(modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawCircle(
            Brush.radialGradient(
                listOf(accent.copy(alpha = 0.22f), Color.Transparent),
                center = Offset(w * (0.15f + 0.1f * t), h * 0.18f),
                radius = w * 0.75f,
            ),
            radius = w * 0.75f,
            center = Offset(w * (0.15f + 0.1f * t), h * 0.18f),
        )
        drawCircle(
            Brush.radialGradient(
                listOf(primary.copy(alpha = 0.14f), Color.Transparent),
                center = Offset(w * (0.9f - 0.1f * t), h * (0.62f + 0.05f * t)),
                radius = w * 0.7f,
            ),
            radius = w * 0.7f,
            center = Offset(w * (0.9f - 0.1f * t), h * (0.62f + 0.05f * t)),
        )
    }
}

@Composable
private fun WelcomePageContent(
    page: WelcomePage,
    index: Int,
    pagerState: PagerState,
    modifier: Modifier = Modifier,
) {
    val offset = (pagerState.currentPage - index) + pagerState.currentPageOffsetFraction
    val active = pagerState.currentPage == index
    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = Spacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier =
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .graphicsLayer {
                        translationX = offset * size.width * PARALLAX
                        alpha = 1f - offset.absoluteValue.coerceIn(0f, 1f) * 0.6f
                    },
            contentAlignment = Alignment.Center,
        ) {
            when (page.illustration) {
                WelcomeIllustration.Habit -> HabitIllustration(active)
                WelcomeIllustration.Guide -> GuideIllustration(active)
                WelcomeIllustration.Together -> TogetherIllustration(active)
            }
        }
        Column(
            modifier =
                Modifier.graphicsLayer {
                    translationY = offset.absoluteValue * 40f
                    alpha = 1f - offset.absoluteValue.coerceIn(0f, 1f)
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Text(
                text = stringResource(page.title),
                style = MaterialTheme.typography.displaySmall.copy(fontSize = 30.sp, lineHeight = 38.sp),
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(page.body),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        Spacer(Modifier.height(Spacing.xl))
    }
}

@Composable
private fun IllustrationCard(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 10.dp,
        modifier = modifier.border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(28.dp)),
    ) {
        Box(Modifier.padding(Spacing.xl), content = content)
    }
}

@Composable
private fun TextBar(
    width: Dp,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.outline,
) {
    Box(
        modifier
            .width(width)
            .height(8.dp)
            .clip(PillShape)
            .background(color),
    )
}

/** A mini Today card: the week fills day by day while the streak flame counts up. */
@Composable
private fun HabitIllustration(
    active: Boolean,
    modifier: Modifier = Modifier,
) {
    val filled = remember { Animatable(0f) }
    LaunchedEffect(active) {
        if (!active) return@LaunchedEffect
        while (true) {
            filled.snapTo(0f)
            delay(300)
            filled.animateTo(WEEK_DAYS.toFloat(), tween(2400))
            delay(1600)
        }
    }
    val days = filled.value.toInt()
    val bob = rememberInfiniteTransition()
    val lift by bob.animateFloat(0f, -10f, infiniteRepeatable(tween(1400), RepeatMode.Reverse))
    Box(modifier = modifier.widthIn(max = 320.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
        IllustrationCard(Modifier.fillMaxWidth().padding(Spacing.lg)) {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.lg)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(Res.string.welcome_mock_today),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f),
                    )
                    Surface(shape = PillShape, color = MaterialTheme.colorScheme.amberContainer) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.xs),
                        ) {
                            Icon(
                                painterResource(Res.drawable.ic_local_fire_department_filled),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp).scale(1f + 0.15f * (filled.value % 1f)),
                            )
                            Text(
                                "$days",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onAmberContainer,
                                modifier = Modifier.padding(start = Spacing.xs),
                            )
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    repeat(WEEK_DAYS) { day ->
                        val done = day < days
                        val dayScale by animateFloatScale(done)
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier =
                                Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceContainer),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier =
                                    Modifier
                                        .size(30.dp)
                                        .scale(dayScale)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary),
                            ) {
                                Icon(
                                    painterResource(Res.drawable.ic_check),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    TextBar(220.dp)
                    TextBar(180.dp)
                    TextBar(120.dp)
                }
            }
        }
        Surface(
            shape = PillShape,
            color = MaterialTheme.colorScheme.secondary,
            shadowElevation = 6.dp,
            modifier = Modifier.align(Alignment.TopEnd).offset(x = (-4).dp, y = (-6).dp + lift.dp),
        ) {
            Text(
                stringResource(Res.string.celebration_points, 10),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.xs),
            )
        }
    }
}

@Composable
private fun animateFloatScale(visible: Boolean) =
    androidx.compose.animation.core.animateFloatAsState(
        if (visible) 1f else 0f,
        spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium),
    )

/** Three notes fan out and a sparkle turns them into a study guide. */
@Composable
private fun GuideIllustration(
    active: Boolean,
    modifier: Modifier = Modifier,
) {
    val fan = remember { Animatable(0f) }
    LaunchedEffect(active) {
        if (!active) return@LaunchedEffect
        fan.snapTo(0f)
        fan.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessLow))
    }
    val sparkle = rememberInfiniteTransition()
    val spin by sparkle.animateFloat(-12f, 12f, infiniteRepeatable(tween(1300), RepeatMode.Reverse))
    val glow by sparkle.animateFloat(1f, 1.18f, infiniteRepeatable(tween(900), RepeatMode.Reverse))
    Box(modifier = modifier.widthIn(max = 320.dp).fillMaxWidth().height(300.dp), contentAlignment = Alignment.Center) {
        listOf(-1, 1, 0).forEach { side ->
            val color =
                paletteColor(
                    if (side == 0) {
                        2
                    } else if (side < 0) {
                        1
                    } else {
                        3
                    },
                )
            IllustrationCard(
                Modifier
                    .width(210.dp)
                    .graphicsLayer {
                        rotationZ = side * 9f * fan.value
                        translationX = side * 52.dp.toPx() * fan.value
                        translationY = side.absoluteValue * 10.dp.toPx() * fan.value
                    },
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    Box(
                        Modifier
                            .width(56.dp)
                            .height(10.dp)
                            .clip(PillShape)
                            .background(color),
                    )
                    TextBar(150.dp)
                    TextBar(130.dp)
                    TextBar(90.dp)
                    if (side == 0) {
                        Spacer(Modifier.height(Spacing.xs))
                        Surface(shape = PillShape, color = MaterialTheme.colorScheme.tertiaryContainer) {
                            Text(
                                stringResource(Res.string.welcome_mock_quiz),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.xs),
                            )
                        }
                    }
                }
            }
        }
        Surface(
            shape = PillShape,
            color = MaterialTheme.colorScheme.tertiary,
            shadowElevation = 8.dp,
            modifier =
                Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = 8.dp)
                    .scale(glow * fan.value.coerceIn(0f, 1f)),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = Spacing.lg, vertical = Spacing.sm),
            ) {
                Icon(
                    painterResource(Res.drawable.ic_auto_awesome),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(20.dp).rotate(spin),
                )
                Text(
                    stringResource(Res.string.welcome_mock_guide),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.padding(start = Spacing.sm),
                )
            }
        }
    }
}

private data class PodiumMock(
    val name: String,
    val color: Int,
    val height: Dp,
    val place: Int,
)

/** A podium that grows from the floor, with the winner bouncing on top. */
@Composable
private fun TogetherIllustration(
    active: Boolean,
    modifier: Modifier = Modifier,
) {
    val grow = remember { Animatable(0f) }
    LaunchedEffect(active) {
        if (!active) return@LaunchedEffect
        grow.snapTo(0f)
        grow.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessLow))
    }
    val bounce = rememberInfiniteTransition()
    val hop by bounce.animateFloat(0f, -8f, infiniteRepeatable(tween(700), RepeatMode.Reverse))
    val podium =
        listOf(
            PodiumMock("Ana Souza", 2, 96.dp, 2),
            PodiumMock("Jonathan Aranguri", 0, 140.dp, 1),
            PodiumMock("Kasia Nowak", 6, 70.dp, 3),
        )
    Column(
        modifier = modifier.widthIn(max = 320.dp).fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            shape = PillShape,
            color = MaterialTheme.colorScheme.primary,
            shadowElevation = 6.dp,
            modifier = Modifier.scale(grow.value.coerceIn(0f, 1f)).padding(bottom = Spacing.lg),
        ) {
            Text(
                stringResource(Res.string.welcome_mock_follow),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.padding(horizontal = Spacing.lg, vertical = Spacing.sm),
            )
        }
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            podium.forEach { mock ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Avatar(
                        name = mock.name,
                        colorIndex = mock.color,
                        size = if (mock.place == 1) 64.dp else 52.dp,
                        modifier =
                            Modifier
                                .offset(y = if (mock.place == 1) hop.dp else 0.dp)
                                .border(3.dp, MaterialTheme.colorScheme.surface, CircleShape),
                    )
                    Spacer(Modifier.height(Spacing.sm))
                    Box(
                        contentAlignment = Alignment.TopCenter,
                        modifier =
                            Modifier
                                .width(84.dp)
                                .height(mock.height * grow.value.coerceAtLeast(0f))
                                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                                .background(
                                    if (mock.place == 1) {
                                        MaterialTheme.colorScheme.amberContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainer
                                    },
                                ),
                    ) {
                        Text(
                            "${mock.place}",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color =
                                if (mock.place == 1) {
                                    MaterialTheme.colorScheme.secondary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            modifier = Modifier.padding(top = Spacing.md),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SwipeHint(modifier: Modifier = Modifier) {
    val nudge = rememberInfiniteTransition()
    val dx by nudge.animateFloat(0f, 8f, infiniteRepeatable(tween(700), RepeatMode.Reverse))
    Row(
        modifier = modifier.fillMaxWidth().padding(top = Spacing.lg),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            stringResource(Res.string.welcome_swipe),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Icon(
            painterResource(Res.drawable.ic_chevron_right),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.offset(x = dx.dp),
        )
    }
}

@Composable
private fun PageIndicator(
    count: Int,
    selected: Int,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        repeat(count) { index ->
            val isSelected = index == selected
            val width by animateDpAsState(if (isSelected) 28.dp else 8.dp, spring(stiffness = Spring.StiffnessMedium))
            val color by animateColorAsState(
                if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
            )
            Box(
                Modifier
                    .width(width)
                    .height(8.dp)
                    .clip(PillShape)
                    .background(color),
            )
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
