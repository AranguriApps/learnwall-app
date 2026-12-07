package com.aranguriapps.learnwall.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import learnwall.shared.generated.resources.Res
import learnwall.shared.generated.resources.plus_jakarta_sans_bold
import learnwall.shared.generated.resources.plus_jakarta_sans_medium
import learnwall.shared.generated.resources.plus_jakarta_sans_regular
import learnwall.shared.generated.resources.plus_jakarta_sans_semibold
import org.jetbrains.compose.resources.Font

@Composable
private fun plusJakartaSans(): FontFamily =
    FontFamily(
        Font(Res.font.plus_jakarta_sans_regular, FontWeight.Normal),
        Font(Res.font.plus_jakarta_sans_medium, FontWeight.Medium),
        Font(Res.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
        Font(Res.font.plus_jakarta_sans_bold, FontWeight.Bold),
    )

@Composable
internal fun learnWallTypography(): Typography {
    val family = plusJakartaSans()

    fun style(
        size: Int,
        line: Int,
        weight: FontWeight,
    ) = TextStyle(fontFamily = family, fontSize = size.sp, lineHeight = line.sp, fontWeight = weight)
    return Typography(
        displayLarge = style(size = 57, line = 64, weight = FontWeight.Bold),
        displayMedium = style(size = 45, line = 52, weight = FontWeight.Bold),
        displaySmall = style(size = 36, line = 44, weight = FontWeight.Bold),
        headlineLarge = style(size = 32, line = 40, weight = FontWeight.SemiBold),
        headlineMedium = style(size = 28, line = 36, weight = FontWeight.SemiBold),
        headlineSmall = style(size = 24, line = 32, weight = FontWeight.SemiBold),
        titleLarge = style(size = 22, line = 28, weight = FontWeight.SemiBold),
        titleMedium = style(size = 16, line = 24, weight = FontWeight.SemiBold),
        titleSmall = style(size = 14, line = 20, weight = FontWeight.SemiBold),
        bodyLarge = style(size = 16, line = 24, weight = FontWeight.Normal),
        bodyMedium = style(size = 14, line = 20, weight = FontWeight.Normal),
        bodySmall = style(size = 12, line = 16, weight = FontWeight.Normal),
        labelLarge = style(size = 14, line = 20, weight = FontWeight.Medium),
        labelMedium = style(size = 12, line = 16, weight = FontWeight.Medium),
        labelSmall = style(size = 11, line = 16, weight = FontWeight.Medium),
    )
}
