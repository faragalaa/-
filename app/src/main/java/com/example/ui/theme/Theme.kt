package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val FaragDarkColorScheme = darkColorScheme(
    primary = EmeraldPrimary,
    onPrimary = OnEmeraldDark,
    primaryContainer = EmeraldContainerDark,
    onPrimaryContainer = EmeraldPrimary,
    secondary = LiveCoral,
    onSecondary = Color.White,
    secondaryContainer = LiveCoralContainerDark,
    onSecondaryContainer = LiveCoral,
    tertiary = GoldAccent,
    onTertiary = Color(0xFF281800),
    tertiaryContainer = GoldContainerDark,
    onTertiaryContainer = GoldAccent,
    background = MidnightBg,
    onBackground = TextPrimaryDark,
    surface = ObsidianSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = ObsidianSurfaceHigh,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerLowest = MidnightBg,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceHigh,
    surfaceContainerHigh = ObsidianSurfaceHighest,
    surfaceContainerHighest = Color(0xFF2C3D50),
    outline = Color(0xFF33475C),
    outlineVariant = GlassBorderDark,
    error = DangerRed,
    onError = Color.White,
)

private val FaragLightColorScheme = lightColorScheme(
    primary = EmeraldLightPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldContainerLight,
    onPrimaryContainer = Color(0xFF003B2A),
    secondary = LiveCoralLight,
    onSecondary = Color.White,
    secondaryContainer = LiveCoralContainerLight,
    onSecondaryContainer = Color(0xFF5D0019),
    tertiary = GoldLight,
    onTertiary = Color.White,
    tertiaryContainer = GoldContainerLight,
    onTertiaryContainer = Color(0xFF472900),
    background = AlabasterBg,
    onBackground = TextPrimaryLight,
    surface = WhiteSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = MistSurfaceHigh,
    onSurfaceVariant = TextSecondaryLight,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF8FAFC),
    surfaceContainer = MistSurfaceHigh,
    surfaceContainerHigh = MistSurfaceHighest,
    surfaceContainerHighest = Color(0xFFCBD7E3),
    outline = Color(0xFFBAC8D6),
    outlineVariant = GlassBorderLight,
    error = Color(0xFFD32F2F),
    onError = Color.White,
)

val FaragShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

data class FaragExtendedColors(
    val isDark: Boolean,
    val glassCard: Color,
    val glassBorder: Color,
    val myBubble: Color,
    val otherBubble: Color,
    val sideA: Color,
    val sideB: Color,
    val onlineGreen: Color,
    val readTickBlue: Color,
    val mutedText: Color,
)

val LocalFaragColors = staticCompositionLocalOf {
    FaragExtendedColors(
        isDark = true,
        glassCard = Color(0xCC15202C),
        glassBorder = GlassBorderDark,
        myBubble = BubbleMeEmerald,
        otherBubble = BubbleOtherDark,
        sideA = ElectricCyan,
        sideB = LiveCoral,
        onlineGreen = SuccessMint,
        readTickBlue = ElectricCyan,
        mutedText = TextMutedDark,
    )
}

@Composable
fun FaragChatTheme(
    darkTheme: Boolean = true,
    isRtl: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) FaragDarkColorScheme else FaragLightColorScheme
    val extendedColors = if (darkTheme) {
        FaragExtendedColors(
            isDark = true,
            glassCard = Color(0xD915202C),
            glassBorder = GlassBorderDark,
            myBubble = BubbleMeEmerald,
            otherBubble = BubbleOtherDark,
            sideA = ElectricCyan,
            sideB = LiveCoral,
            onlineGreen = SuccessMint,
            readTickBlue = ElectricCyan,
            mutedText = TextMutedDark,
        )
    } else {
        FaragExtendedColors(
            isDark = false,
            glassCard = Color(0xE8FFFFFF),
            glassBorder = GlassBorderLight,
            myBubble = BubbleMeEmeraldLight,
            otherBubble = BubbleOtherLight,
            sideA = Color(0xFF0077CC),
            sideB = LiveCoralLight,
            onlineGreen = Color(0xFF00A878),
            readTickBlue = Color(0xFF0088CC),
            mutedText = TextMutedLight,
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
        LocalFaragColors provides extendedColors,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = FaragShapes,
            content = content,
        )
    }
}
