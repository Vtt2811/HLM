package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val HerbaLightColorScheme = lightColorScheme(
    primary = ForestEmerald,
    onPrimary = Color.White,
    primaryContainer = SoftLeafContainer,
    onPrimaryContainer = OnSoftLeaf,
    secondary = WarmTerracotta,
    onSecondary = Color.White,
    secondaryContainer = TerracottaContainer,
    onSecondaryContainer = OnTerracottaContainer,
    tertiary = GoldenHarvest,
    onTertiary = Color.White,
    tertiaryContainer = GoldenContainer,
    onTertiaryContainer = OnGoldenContainer,
    error = BerryAlert,
    onError = Color.White,
    errorContainer = BerryContainer,
    onErrorContainer = OnBerryContainer,
    background = SageLinenCanvas,
    onBackground = DeepOliveInk,
    surface = CreamCardSurface,
    onSurface = DeepOliveInk,
    surfaceVariant = SoftSageSurfaceVariant,
    onSurfaceVariant = MutedMossText,
    outline = BotanicalOutline,
    outlineVariant = Color(0xFFDCE5DC)
)

private val HerbaHighContrastLightColorScheme = HerbaLightColorScheme.copy(
    primary = Color(0xFF0E4027),
    background = Color(0xFFFDFEFD),
    surface = Color.White,
    onBackground = Color(0xFF0A110C),
    onSurface = Color(0xFF0A110C),
    onSurfaceVariant = Color(0xFF28382E),
    outline = Color(0xFF5D7063),
    outlineVariant = Color(0xFF8A9E90)
)

private val HerbaDarkColorScheme = darkColorScheme(
    primary = NightEmeraldPrimary,
    onPrimary = OnNightEmerald,
    primaryContainer = NightEmeraldContainer,
    onPrimaryContainer = SoftLeafContainer,
    secondary = NightTerracotta,
    onSecondary = Color(0xFF3E1805),
    secondaryContainer = NightTerracottaContainer,
    onSecondaryContainer = TerracottaContainer,
    tertiary = NightGold,
    onTertiary = Color(0xFF352400),
    tertiaryContainer = NightGoldContainer,
    onTertiaryContainer = GoldenContainer,
    error = NightBerry,
    onError = Color(0xFF420A0A),
    errorContainer = NightBerryContainer,
    onErrorContainer = BerryContainer,
    background = NightForestCanvas,
    onBackground = NightCreamInk,
    surface = NightCardSurface,
    onSurface = NightCreamInk,
    surfaceVariant = NightSurfaceVariant,
    onSurfaceVariant = NightMutedInk,
    outline = NightOutline,
    outlineVariant = Color(0xFF2E3E36)
)

private val HerbaHighContrastDarkColorScheme = HerbaDarkColorScheme.copy(
    primary = Color(0xFF9DF0BE),
    background = Color(0xFF070C09),
    surface = Color(0xFF121C16),
    onBackground = Color.White,
    onSurface = Color.White,
    onSurfaceVariant = Color(0xFFD5E3D9),
    outline = Color(0xFF7FA08B)
)

val HerbaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

data class HerbaExtraColors(
    val highContrast: Boolean = false,
    val paidBg: Color = SoftLeafContainer,
    val paidInk: Color = OnSoftLeaf,
    val pendingBg: Color = TerracottaContainer,
    val pendingInk: Color = OnTerracottaContainer,
    val warningBg: Color = GoldenContainer,
    val warningInk: Color = OnGoldenContainer,
    val alertBg: Color = BerryContainer,
    val alertInk: Color = OnBerryContainer
)

val LocalHerbaColors = staticCompositionLocalOf { HerbaExtraColors() }

enum class AppThemeMode { SYSTEM, LIGHT, DARK }

@Composable
fun HerbaDeskTheme(
    themeMode: AppThemeMode = AppThemeMode.LIGHT,
    largeText: Boolean = false,
    highContrast: Boolean = false,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }

    val colorScheme = when {
        isDark && highContrast -> HerbaHighContrastDarkColorScheme
        isDark -> HerbaDarkColorScheme
        highContrast -> HerbaHighContrastLightColorScheme
        else -> HerbaLightColorScheme
    }

    val extraColors = if (isDark) {
        HerbaExtraColors(
            highContrast = highContrast,
            paidBg = NightEmeraldContainer,
            paidInk = NightEmeraldPrimary,
            pendingBg = NightTerracottaContainer,
            pendingInk = NightTerracotta,
            warningBg = NightGoldContainer,
            warningInk = NightGold,
            alertBg = NightBerryContainer,
            alertInk = NightBerry
        )
    } else {
        HerbaExtraColors(
            highContrast = highContrast,
            paidBg = SoftLeafContainer,
            paidInk = OnSoftLeaf,
            pendingBg = TerracottaContainer,
            pendingInk = OnTerracottaContainer,
            warningBg = GoldenContainer,
            warningInk = OnGoldenContainer,
            alertBg = BerryContainer,
            alertInk = OnBerryContainer
        )
    }

    CompositionLocalProvider(LocalHerbaColors provides extraColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = createHerbaTypography(largeText = largeText),
            shapes = HerbaShapes,
            content = content
        )
    }
}
