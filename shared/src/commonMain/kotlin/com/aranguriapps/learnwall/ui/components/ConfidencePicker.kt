package com.aranguriapps.learnwall.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aranguriapps.learnwall.domain.model.CONFIDENCE_MAX
import com.aranguriapps.learnwall.domain.model.CONFIDENCE_MIN
import com.aranguriapps.learnwall.ui.theme.LearnWallTheme
import com.aranguriapps.learnwall.ui.theme.Spacing
import learnwall.shared.generated.resources.Res
import learnwall.shared.generated.resources.entry_confidence_1
import learnwall.shared.generated.resources.entry_confidence_2
import learnwall.shared.generated.resources.entry_confidence_3
import learnwall.shared.generated.resources.entry_confidence_4
import learnwall.shared.generated.resources.entry_confidence_5
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private val confidenceLabels: List<StringResource> =
    listOf(
        Res.string.entry_confidence_1,
        Res.string.entry_confidence_2,
        Res.string.entry_confidence_3,
        Res.string.entry_confidence_4,
        Res.string.entry_confidence_5,
    )

@Composable
fun confidenceLabel(value: Int): String =
    stringResource(confidenceLabels[(value - CONFIDENCE_MIN).coerceIn(0, confidenceLabels.lastIndex)])

/** Five dots from "Lost" to "Nailed it"; dots up to the selected value are filled. */
@Composable
fun ConfidencePicker(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            (CONFIDENCE_MIN..CONFIDENCE_MAX).forEach { level ->
                val filled = level <= value
                Box(
                    modifier =
                        Modifier
                            .size(48.dp)
                            .selectable(selected = level == value, role = Role.RadioButton) { onValueChange(level) },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        Modifier
                            .size(28.dp)
                            .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                            .background(
                                if (filled) MaterialTheme.colorScheme.primary else Color.Transparent,
                                CircleShape,
                            ),
                    )
                }
            }
        }
        Text(
            confidenceLabel(value),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

/** Read-only version of [ConfidencePicker] for cards. */
@Composable
fun ConfidenceIndicator(
    value: Int,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        (CONFIDENCE_MIN..CONFIDENCE_MAX).forEach { level ->
            Box(
                Modifier
                    .size(8.dp)
                    .background(
                        if (level <= value) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                        CircleShape,
                    ),
            )
        }
    }
}

@Preview
@Composable
private fun ConfidencePickerPreview() {
    LearnWallTheme { ConfidencePicker(value = 3, onValueChange = {}) }
}
