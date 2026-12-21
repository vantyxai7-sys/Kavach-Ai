package com.example.core.design

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class KavachSemanticColors(
    val warning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val danger: Color,
    val dangerContainer: Color,
    val onDangerContainer: Color,
    val reassurance: Color,
    val reassuranceContainer: Color,
    val onReassuranceContainer: Color,
    val unknown: Color,
    val unknownContainer: Color,
    val onUnknownContainer: Color,
    val trustTeal: Color,
    val trustTealContainer: Color,
    val border: Color,
    val heroBackground: Color,
    val heroAccent: Color
)

private val LightSemanticColors = KavachSemanticColors(
    warning = KavachWarning,
    warningContainer = KavachWarningContainer,
    onWarningContainer = KavachWarning,
    danger = KavachDanger,
    dangerContainer = KavachDangerContainer,
    onDangerContainer = KavachDanger,
    reassurance = KavachReassurance,
    reassuranceContainer = KavachReassuranceContainer,
    onReassuranceContainer = KavachReassurance,
    unknown = KavachUnknown,
    unknownContainer = KavachUnknownContainer,
    onUnknownContainer = KavachUnknown,
    trustTeal = KavachTrustTeal,
    trustTealContainer = KavachTrustTealContainer,
    border = KavachBorder,
    heroBackground = KavachNavy,
    heroAccent = KavachPrimaryBlue
)

private val DarkSemanticColors = KavachSemanticColors(
    warning = KavachDarkWarningText,
    warningContainer = KavachDarkWarningContainer,
    onWarningContainer = KavachDarkWarningText,
    danger = KavachDarkDangerText,
    dangerContainer = KavachDarkDangerContainer,
    onDangerContainer = KavachDarkDangerText,
    reassurance = KavachDarkReassuranceText,
    reassuranceContainer = KavachDarkReassuranceContainer,
    onReassuranceContainer = KavachDarkReassuranceText,
    unknown = KavachDarkUnknownText,
    unknownContainer = KavachDarkUnknownContainer,
    onUnknownContainer = KavachDarkUnknownText,
    trustTeal = Color(0xFF5EEAD4),
    trustTealContainer = KavachDarkTealContainer,
    border = KavachDarkBorder,
    heroBackground = KavachMidnight,
    heroAccent = KavachElectricBlue
)

val LocalKavachColors = staticCompositionLocalOf { LightSemanticColors }

private val LightColorScheme = lightColorScheme(
    primary = KavachPrimaryBlue,
    onPrimary = KavachWhite,
    primaryContainer = KavachSoftBlueContainer,
    onPrimaryContainer = KavachMidnight,
    secondary = KavachTrustTeal,
    onSecondary = KavachWhite,
    secondaryContainer = KavachTrustTealContainer,
    onSecondaryContainer = KavachMidnight,
    tertiary = KavachElectricBlue,
    onTertiary = KavachWhite,
    background = KavachCloud,
    onBackground = KavachMainText,
    surface = KavachWhite,
    onSurface = KavachMainText,
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = KavachMutedText,
    outline = KavachBorder,
    outlineVariant = Color(0xFFE2E8F0),
    error = KavachDanger,
    onError = KavachWhite,
    errorContainer = KavachDangerContainer,
    onErrorContainer = KavachDanger
)

private val DarkColorScheme = darkColorScheme(
    primary = KavachElectricBlue,
    onPrimary = KavachMidnight,
    primaryContainer = KavachDarkBlueContainer,
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = Color(0xFF2DD4BF),
    onSecondary = KavachMidnight,
    secondaryContainer = KavachDarkTealContainer,
    onSecondaryContainer = Color(0xFFCCFBF1),
    tertiary = Color(0xFF60A5FA),
    onTertiary = KavachMidnight,
    background = KavachMidnight,
    onBackground = Color(0xFFF8FAFC),
    surface = KavachNavy,
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = KavachNavyElevated,
    onSurfaceVariant = KavachDarkMutedText,
    outline = KavachDarkBorder,
    outlineVariant = Color(0xFF1E293B),
    error = KavachDarkDangerText,
    onError = KavachMidnight,
    errorContainer = KavachDarkDangerContainer,
    onErrorContainer = KavachDarkDangerText
)

val KavachShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KavachTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    useDevanagariFont: Boolean = false,
    simpleMode: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors

    CompositionLocalProvider(LocalKavachColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = kavachTypography(
                useDevanagari = useDevanagariFont,
                simpleMode = simpleMode
            ),
            shapes = KavachShapes,
            content = content
        )
    }
}
