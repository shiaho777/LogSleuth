package io.github.shiaho777.logsleuth.app.ui.theme

import android.content.Context
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ui.feice.mochi.effect.content.MochiThemeRevealHost
import ui.feice.mochi.effect.content.MochiThemeRevealState
import ui.feice.mochi.effect.content.rememberMochiThemeRevealState
import ui.feice.mochi.effect.overscroll.ProvideMochiOverscroll
import ui.feice.mochi.material3.MochiMaterialTheme
import ui.feice.mochi.shape.MochiRoundedRectangle
import ui.feice.mochi.theme.LocalContentColor
import ui.feice.mochi.theme.MochiMaterials

private val SleuthMaterials = MochiMaterials(bar = null, scrollEdge = null)

private val LightColors = lightColorScheme(
    primary = Color(0xFF006A60),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF9FF3DA),
    onPrimaryContainer = Color(0xFF002F28),
    inversePrimary = Color(0xFF80D7BF),
    secondary = Color(0xFF40655D),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFC0EDE0),
    onSecondaryContainer = Color(0xFF062F28),
    tertiary = Color(0xFF934B2D),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFDBCB),
    onTertiaryContainer = Color(0xFF351000),
    background = Color(0xFFF5FBF7),
    onBackground = Color(0xFF17201C),
    surface = Color(0xFFF5FBF7),
    onSurface = Color(0xFF17201C),
    surfaceVariant = Color(0xFFDAE5DE),
    onSurfaceVariant = Color(0xFF3F4943),
    surfaceTint = Color(0xFF006A60),
    inverseSurface = Color(0xFF2C3530),
    inverseOnSurface = Color(0xFFEBF3ED),
    error = Color(0xFFBA1A1A),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    outline = Color(0xFF6F7972),
    outlineVariant = Color(0xFFBECAC2),
    surfaceBright = Color(0xFFF5FBF7),
    surfaceDim = Color(0xFFD4DDD6),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFEFF6F0),
    surfaceContainer = Color(0xFFE9F0EA),
    surfaceContainerHigh = Color(0xFFE3EBE4),
    surfaceContainerHighest = Color(0xFFDDE5DE),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF80D7BF),
    onPrimary = Color(0xFF00382F),
    primaryContainer = Color(0xFF005145),
    onPrimaryContainer = Color(0xFF9FF3DA),
    inversePrimary = Color(0xFF006A60),
    secondary = Color(0xFFA4D1C5),
    onSecondary = Color(0xFF11372F),
    secondaryContainer = Color(0xFF294E46),
    onSecondaryContainer = Color(0xFFC0EDE0),
    tertiary = Color(0xFFFFB599),
    onTertiary = Color(0xFF552006),
    tertiaryContainer = Color(0xFF74351A),
    onTertiaryContainer = Color(0xFFFFDBCB),
    background = Color(0xFF0F1512),
    onBackground = Color(0xFFDDE5DE),
    surface = Color(0xFF0F1512),
    onSurface = Color(0xFFDDE5DE),
    surfaceVariant = Color(0xFF3F4943),
    onSurfaceVariant = Color(0xFFBECAC2),
    surfaceTint = Color(0xFF80D7BF),
    inverseSurface = Color(0xFFDDE5DE),
    inverseOnSurface = Color(0xFF2C3530),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    outline = Color(0xFF89958D),
    outlineVariant = Color(0xFF3F4943),
    surfaceBright = Color(0xFF353C37),
    surfaceDim = Color(0xFF0F1512),
    surfaceContainerLowest = Color(0xFF0A100D),
    surfaceContainerLow = Color(0xFF17201B),
    surfaceContainer = Color(0xFF1B241F),
    surfaceContainerHigh = Color(0xFF263029),
    surfaceContainerHighest = Color(0xFF313B34),
)

private val SleuthTypography = Typography().let { type ->
    type.copy(
        displayLarge = type.displayLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = (-1.2).sp),
        displayMedium = type.displayMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = (-0.8).sp),
        displaySmall = type.displaySmall.copy(fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp),
        headlineLarge = type.headlineLarge.copy(fontSize = 32.sp, lineHeight = 38.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp),
        headlineMedium = type.headlineMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = (-0.3).sp),
        headlineSmall = type.headlineSmall.copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-0.2).sp),
        titleLarge = type.titleLarge.copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-0.2).sp),
        titleMedium = type.titleMedium.copy(fontSize = 17.sp, lineHeight = 23.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp),
        bodyLarge = type.bodyLarge.copy(fontSize = 16.sp, lineHeight = 22.sp),
        labelLarge = type.labelLarge.copy(fontWeight = FontWeight.SemiBold),
    )
}

private val SleuthShapes = Shapes(
    extraSmall = MochiRoundedRectangle(6.dp),
    small = MochiRoundedRectangle(10.dp),
    medium = MochiRoundedRectangle(14.dp),
    large = MochiRoundedRectangle(20.dp),
    extraLarge = MochiRoundedRectangle(28.dp),
)

/** Multiplier applied to log row text sizes (compact 0.85 / default 1 / comfortable 1.15). */
val LocalLogTextScale = compositionLocalOf { 1f }

/**
 * Per-theme level palettes. Level colors double as small text (tags, meta
 * counts), so each palette clears WCAG AA (≥4.5:1) against its theme's
 * surface — the bright shared set only worked on dark backgrounds.
 */
data class LevelPalette(
    val V: Color,
    val D: Color,
    val I: Color,
    val W: Color,
    val E: Color,
    val F: Color,
    val A: Color,
)

/** Darkened variants for light surfaces. */
val LightLevelPalette = LevelPalette(
    V = Color(0xFF646963),
    D = Color(0xFF535D56),
    I = Color(0xFF365F53),
    W = Color(0xFF78541D),
    E = Color(0xFF9F343B),
    F = Color(0xFF892B32),
    A = Color(0xFF892B32),
)

/** Bright variants for dark surfaces. */
val DarkLevelPalette = LevelPalette(
    V = Color(0xFF9DA59D),
    D = Color(0xFFB3BDB3),
    I = Color(0xFF9BBEAD),
    W = Color(0xFFD8B97F),
    E = Color(0xFFEAA5A5),
    F = Color(0xFFF0B4B3),
    A = Color(0xFFF0B4B3),
)

/** Level palette for the active theme; provided by [LogSleuthTheme]. */
val LocalLevelColors = compositionLocalOf { DarkLevelPalette }
internal val LocalThemeReveal = staticCompositionLocalOf<MochiThemeRevealState?> { null }

internal fun sleuthColors(context: Context, dark: Boolean, dynamicColor: Boolean): ColorScheme =
    if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        if (dark) DarkColors else LightColors
    }

@Composable
fun LogSleuthTheme(
    themeSetting: String = "system",
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val dark = when (themeSetting) {
        "light" -> false
        "dark" -> true
        else -> isSystemInDarkTheme()
    }
    val context = LocalContext.current
    val colors = sleuthColors(context, dark, dynamicColor)
    MaterialExpressiveTheme(
        colorScheme = colors.copy(background = if (dark) colors.background else colors.surfaceContainer),
        motionScheme = SleuthMotion,
        typography = SleuthTypography,
        shapes = SleuthShapes,
    ) {
        val reveal = rememberMochiThemeRevealState()
        MochiMaterialTheme(dark = dark, materials = SleuthMaterials, useMochiControls = true) {
            CompositionLocalProvider(
                LocalContentColor provides colors.onSurface,
                LocalThemeReveal provides reveal,
                LocalLevelColors provides if (dark) DarkLevelPalette else LightLevelPalette,
            ) {
                ProvideMochiOverscroll {
                    MochiThemeRevealHost(reveal, content = content)
                }
            }
        }
    }
}
