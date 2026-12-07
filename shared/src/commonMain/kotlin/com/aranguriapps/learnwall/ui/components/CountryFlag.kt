package com.aranguriapps.learnwall.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aranguriapps.learnwall.core.currentPlatform
import com.aranguriapps.learnwall.ui.theme.LearnWallTheme
import com.aranguriapps.learnwall.ui.theme.PillShape

private const val REGIONAL_INDICATOR_A = 0x1F1E6

/** Flag emoji for an ISO code, built from regional indicator symbols ("AR" → 🇦🇷). */
fun flagEmoji(countryCode: String): String =
    buildString {
        countryCode.uppercase().forEach { letter ->
            val codePoint = REGIONAL_INDICATOR_A + (letter - 'A')
            // Regional indicators live outside the BMP, so each one is a surrogate pair.
            val offset = codePoint - 0x10000
            append(Char(0xD800 + (offset shr 10)))
            append(Char(0xDC00 + (offset and 0x3FF)))
        }
    }

/** Flag emoji where the platform can draw it, otherwise a small chip with the ISO code. */
@Composable
fun CountryFlag(
    countryCode: String,
    modifier: Modifier = Modifier,
) {
    if (currentPlatform.supportsFlagEmoji) {
        Text(text = flagEmoji(countryCode), modifier = modifier, style = MaterialTheme.typography.titleMedium)
    } else {
        Text(
            text = countryCode.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier =
                modifier
                    .background(MaterialTheme.colorScheme.surfaceContainer, PillShape)
                    .padding(horizontal = 6.dp, vertical = 2.dp),
        )
    }
}

@Preview
@Composable
private fun CountryFlagPreview() {
    LearnWallTheme { CountryFlag(countryCode = "AR") }
}
