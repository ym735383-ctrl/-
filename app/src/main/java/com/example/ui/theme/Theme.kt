package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.localization.ArabicStrings
import com.example.localization.EnglishStrings
import com.example.localization.QadrStrings
import com.example.model.NumeralStyle
import com.example.model.ThemeMode

private val QadrLightColors = lightColorScheme(
    primary = QadrGreen500,
    onPrimary = Color.White,
    primaryContainer = QadrGreen100,
    onPrimaryContainer = QadrGreen900,
    secondary = QadrSaffron500,
    onSecondary = Color.White,
    secondaryContainer = QadrSaffron50,
    onSecondaryContainer = QadrSaffron700,
    tertiary = QadrTeal500,
    onTertiary = Color.White,
    tertiaryContainer = QadrTeal50,
    onTertiaryContainer = QadrTeal700,
    error = QadrDanger500,
    onError = Color.White,
    errorContainer = QadrDanger50,
    onErrorContainer = QadrDanger500,
    background = WarmCreamBg,
    onBackground = CharcoalText,
    surface = WarmSurface,
    onSurface = CharcoalText,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = StoneSubtext,
    surfaceContainerLowest = WarmSurface,
    surfaceContainerLow = LightSurfaceLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceHigh,
    surfaceContainerHighest = LightSurfaceHighest,
    outline = WarmOutline,
    outlineVariant = WarmOutlineVariant
)

private val QadrDarkColors = darkColorScheme(
    primary = QadrGreen400,
    onPrimary = QadrGreen900,
    primaryContainer = QadrGreen700,
    onPrimaryContainer = QadrGreen100,
    secondary = QadrSaffron400,
    onSecondary = Color(0xFF3E1303),
    secondaryContainer = Color(0xFF542210),
    onSecondaryContainer = QadrSaffron100,
    tertiary = QadrTeal400,
    onTertiary = Color(0xFF062C42),
    tertiaryContainer = Color(0xFF0E3F5C),
    onTertiaryContainer = QadrTeal50,
    error = QadrDangerDark,
    onError = Color(0xFF3E0B14),
    errorContainer = Color(0xFF521824),
    onErrorContainer = Color(0xFFFFDADF),
    background = DarkBg,
    onBackground = DarkText,
    surface = DarkSurface,
    onSurface = DarkText,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = DarkSubtext,
    outline = DarkOutline,
    outlineVariant = DarkSurfaceHighest
)

val QadrShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

data class AppDisplayPrefs(
    val language: String = "ar",
    val numeralStyle: NumeralStyle = NumeralStyle.WESTERN,
    val currency: String = "SAR",
    val useHijri: Boolean = true
) {
    val isArabic: Boolean get() = language == "ar"
}

val LocalStrings = compositionLocalOf<QadrStrings> { ArabicStrings }
val LocalDisplayPrefs = compositionLocalOf { AppDisplayPrefs() }

@Composable
fun QadrTheme(
    themeMode: ThemeMode = ThemeMode.LIGHT,
    displayPrefs: AppDisplayPrefs = AppDisplayPrefs(),
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val colorScheme = if (darkTheme) QadrDarkColors else QadrLightColors
    val strings = if (displayPrefs.isArabic) ArabicStrings else EnglishStrings
    val direction = if (displayPrefs.isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(
        LocalStrings provides strings,
        LocalDisplayPrefs provides displayPrefs,
        LocalLayoutDirection provides direction
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = qadrTypography(displayPrefs.isArabic),
            shapes = QadrShapes,
            content = content
        )
    }
}
