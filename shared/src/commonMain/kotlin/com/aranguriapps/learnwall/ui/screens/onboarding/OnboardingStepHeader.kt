package com.aranguriapps.learnwall.ui.screens.onboarding

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aranguriapps.learnwall.ui.theme.LearnWallTheme
import com.aranguriapps.learnwall.ui.theme.PillShape
import com.aranguriapps.learnwall.ui.theme.Spacing
import learnwall.shared.generated.resources.Res
import learnwall.shared.generated.resources.onboarding_step
import org.jetbrains.compose.resources.stringResource

/** Number of onboarding steps after signing up: profile, then subjects. */
const val ONBOARDING_STEPS = 2

private const val PROGRESS_MS = 700

/** "Step 1 of 2" with a progress bar that fills from the previous step when the screen opens. */
@Composable
fun OnboardingStepHeader(
    step: Int,
    modifier: Modifier = Modifier,
    total: Int = ONBOARDING_STEPS,
) {
    val progress = remember { Animatable((step - 1).toFloat() / total) }
    LaunchedEffect(step) { progress.animateTo(step.toFloat() / total, tween(PROGRESS_MS)) }
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Text(
            stringResource(Res.string.onboarding_step, step, total),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        Box(
            Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(PillShape)
                .background(MaterialTheme.colorScheme.surfaceContainer),
        ) {
            Box(
                Modifier
                    .fillMaxWidth(progress.value)
                    .fillMaxHeight()
                    .clip(PillShape)
                    .background(MaterialTheme.colorScheme.primary),
            )
        }
    }
}

@Preview
@Composable
private fun OnboardingStepHeaderPreview() {
    LearnWallTheme { OnboardingStepHeader(step = 1) }
}
