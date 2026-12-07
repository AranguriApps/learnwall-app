package com.aranguriapps.learnwall.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aranguriapps.learnwall.ui.theme.LearnWallTheme
import com.aranguriapps.learnwall.ui.theme.paletteColor

/** Up to two initials of [name] ("Lucía Pérez" → "LP"). */
fun initialsOf(name: String): String =
    name
        .trim()
        .split(' ')
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifEmpty { "?" }

/** Circle with the person's initials on their chosen palette color. */
@Composable
fun Avatar(
    name: String,
    colorIndex: Int,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    textStyle: TextStyle = MaterialTheme.typography.labelLarge,
) {
    Box(
        modifier = modifier.size(size).clip(CircleShape).background(paletteColor(colorIndex)),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = initialsOf(name), style = textStyle, color = Color.White)
    }
}

@Preview
@Composable
private fun AvatarPreview() {
    LearnWallTheme { Avatar(name = "Lucía Pérez", colorIndex = 2) }
}
