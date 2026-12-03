package com.example.ui.theme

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
import com.example.domain.model.AppLanguage

@Immutable
data class NamaaSemanticColors(
    val gain: Color,
    val gainContainer: Color,
    val onGainContainer: Color,
    val savings: Color,
    val savingsContainer: Color,
    val onSavingsContainer: Color,
    val gold: Color,
    val goldContainer: Color,
    val onGoldContainer: Color,
    val loss: Color,
    val lossContainer: Color
)

private val LightSemanticColors = NamaaSemanticColors(
    gain = EmeraldPrimaryLight,
    gainContainer = EmeraldContainerLight,
    onGainContainer = OnEmeraldContainerLight,
    savings = SavingsBlueLight,
    savingsContainer = SavingsContainerLight,
    onSavingsContainer = OnSavingsContainerLight,
    gold = GoldAmberLight,
    goldContainer = GoldContainerLight,
    onGoldContainer = OnGoldContainerLight,
    loss = LossRedLight,
    lossContainer = LossContainerLight
)

private val DarkSemanticColors = NamaaSemanticColors(
    gain = EmeraldPrimaryDark,
    gainContainer = EmeraldContainerDark,
    onGainContainer = OnEmeraldContainerDark,
    savings = SavingsBlueDark,
    savingsContainer = SavingsContainerDark,
    onSavingsContainer = OnSavingsContainerDark,
    gold = GoldAmberDark,
    goldContainer = GoldContainerDark,
    onGoldContainer = OnGoldContainerDark,
    loss = LossRedDark,
    lossContainer = LossContainerDark
)

val LocalNamaaColors = staticCompositionLocalOf { LightSemanticColors }

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimaryLight,
    onPrimary = OnEmeraldLight,
    primaryContainer = EmeraldContainerLight,
    onPrimaryContainer = OnEmeraldContainerLight,
    secondary = SavingsBlueLight,
    onSecondary = OnSavingsBlueLight,
    secondaryContainer = SavingsContainerLight,
    onSecondaryContainer = OnSavingsContainerLight,
    tertiary = GoldAmberLight,
    onTertiary = OnGoldAmberLight,
    tertiaryContainer = GoldContainerLight,
    onTertiaryContainer = OnGoldContainerLight,
    background = BackgroundLight,
    onBackground = OnSurfaceLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    outline = OutlineLight,
    error = LossRedLight,
    errorContainer = LossContainerLight
)

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldPrimaryDark,
    onPrimary = OnEmeraldDark,
    primaryContainer = EmeraldContainerDark,
    onPrimaryContainer = OnEmeraldContainerDark,
    secondary = SavingsBlueDark,
    onSecondary = OnSavingsBlueDark,
    secondaryContainer = SavingsContainerDark,
    onSecondaryContainer = OnSavingsContainerDark,
    tertiary = GoldAmberDark,
    onTertiary = OnGoldAmberDark,
    tertiaryContainer = GoldContainerDark,
    onTertiaryContainer = OnGoldContainerDark,
    background = BackgroundDark,
    onBackground = OnSurfaceDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    outline = OutlineDark,
    error = LossRedDark,
    errorContainer = LossContainerDark
)

private val NamaaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun NamaaTheme(
    language: AppLanguage = AppLanguage.AR,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors

    CompositionLocalProvider(LocalNamaaColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = namaaTypography(language),
            shapes = NamaaShapes,
            content = content
        )
    }
}
