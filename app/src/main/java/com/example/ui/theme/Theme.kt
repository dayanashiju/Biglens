package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class EasyReadExtendedColors(
    val isHighContrast: Boolean,
    val cardBorderColor: Color,
    val cardBorderWidth: Dp,
    val successBackground: Color,
    val successForeground: Color,
    val successBorder: Color,
    val warningBackground: Color,
    val warningForeground: Color,
    val warningBorder: Color,
    val medicineBackground: Color,
    val medicineForeground: Color,
    val medicineBorder: Color
)

private val StandardExtendedColors = EasyReadExtendedColors(
    isHighContrast = false,
    cardBorderColor = CrispBorder,
    cardBorderWidth = 1.dp,
    successBackground = SuccessGreenBg,
    successForeground = SuccessGreenFg,
    successBorder = SuccessGreenBorder,
    warningBackground = WarningAmberBg,
    warningForeground = WarningAmberFg,
    warningBorder = WarningAmberBorder,
    medicineBackground = AlertRedBg,
    medicineForeground = AlertRedFg,
    medicineBorder = AlertRedBorder
)

private val HighContrastExtendedColors = EasyReadExtendedColors(
    isHighContrast = true,
    cardBorderColor = HighContrastBlack,
    cardBorderWidth = 2.dp,
    successBackground = HighContrastWhite,
    successForeground = HighContrastBlack,
    successBorder = HighContrastBlack,
    warningBackground = WarningAmberBg,
    warningForeground = HighContrastBlack,
    warningBorder = HighContrastBlack,
    medicineBackground = AlertRedBg,
    medicineForeground = HighContrastBlack,
    medicineBorder = HighContrastBlack
)

val LocalEasyReadColors = staticCompositionLocalOf { StandardExtendedColors }

private val StandardLightColorScheme = lightColorScheme(
    primary = DeepBluePrimary,
    onPrimary = PureWhiteSurface,
    primaryContainer = DeepBlueContainer,
    onPrimaryContainer = DeepBlueOnContainer,
    secondary = SlateSecondary,
    onSecondary = PureWhiteSurface,
    secondaryContainer = SlateSecondaryContainer,
    onSecondaryContainer = SlateOnSecondaryContainer,
    background = CalmBackground,
    onBackground = NearBlackText,
    surface = PureWhiteSurface,
    onSurface = NearBlackText,
    surfaceVariant = SoftSurfaceVariant,
    onSurfaceVariant = HighLegibilityMutedText,
    outline = StrongOutline,
    outlineVariant = CrispBorder,
    error = AlertRedPrimary,
    onError = PureWhiteSurface,
    errorContainer = AlertRedBg,
    onErrorContainer = AlertRedFg
)

private val HighContrastLightColorScheme = lightColorScheme(
    primary = HighContrastPrimary,
    onPrimary = HighContrastWhite,
    primaryContainer = HighContrastBlueTint,
    onPrimaryContainer = HighContrastBlack,
    secondary = HighContrastBlack,
    onSecondary = HighContrastWhite,
    secondaryContainer = HighContrastWhite,
    onSecondaryContainer = HighContrastBlack,
    background = HighContrastWhite,
    onBackground = HighContrastBlack,
    surface = HighContrastWhite,
    onSurface = HighContrastBlack,
    surfaceVariant = HighContrastWhite,
    onSurfaceVariant = HighContrastBlack,
    outline = HighContrastBlack,
    outlineVariant = HighContrastBlack,
    error = AlertRedPrimary,
    onError = HighContrastWhite,
    errorContainer = AlertRedBg,
    onErrorContainer = HighContrastBlack
)

private val EasyReadShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun EasyReadTheme(
    highContrast: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (highContrast) {
        HighContrastLightColorScheme
    } else {
        StandardLightColorScheme
    }
    val extendedColors = if (highContrast) {
        HighContrastExtendedColors
    } else {
        StandardExtendedColors
    }

    CompositionLocalProvider(LocalEasyReadColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = EasyReadShapes,
            content = content
        )
    }
}
