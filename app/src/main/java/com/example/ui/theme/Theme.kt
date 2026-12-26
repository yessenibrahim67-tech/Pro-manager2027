package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val ManagerDarkColorScheme = darkColorScheme(
    primary = PitchEmerald,
    onPrimary = VoidNavy,
    primaryContainer = PitchEmeraldDark,
    onPrimaryContainer = PitchEmerald,
    secondary = ChampionGold,
    onSecondary = VoidNavy,
    secondaryContainer = ChampionGoldDark,
    onSecondaryContainer = ChampionGold,
    tertiary = BroadcastCyan,
    onTertiary = VoidNavy,
    background = VoidNavy,
    onBackground = TextPrimary,
    surface = CardSurface,
    onSurface = TextPrimary,
    surfaceVariant = CardSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = CardStroke,
    outlineVariant = CardStrokeSubtle,
    error = AlertCrimson,
    onError = VoidNavy,
    errorContainer = AlertCrimsonDark,
    onErrorContainer = AlertCrimson,
)

val ManagerShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun ProManagerTheme(
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = ManagerDarkColorScheme,
            typography = ManagerTypography,
            shapes = ManagerShapes,
            content = content,
        )
    }
}
