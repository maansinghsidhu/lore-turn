package com.northfield.loreturn.ui.theme

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LoreLightColorScheme = lightColorScheme(
    primary = CrimsonLightPrimary,
    onPrimary = Color.White,
    primaryContainer = CrimsonLightContainer,
    onPrimaryContainer = CrimsonLightOnContainer,
    secondary = BrassLightSecondary,
    onSecondary = Color.White,
    secondaryContainer = BrassLightContainer,
    onSecondaryContainer = BrassLightOnContainer,
    tertiary = EmeraldLightTertiary,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldLightContainer,
    onTertiaryContainer = EmeraldLightOnContainer,
    background = ParchmentLightBg,
    onBackground = InkLightPrimaryText,
    surface = ParchmentLightBg,
    onSurface = InkLightPrimaryText,
    surfaceVariant = ParchmentLightSurfaceVariant,
    onSurfaceVariant = InkLightSecondaryText,
    surfaceContainerLow = ParchmentLightSurfaceVariant,
    surfaceContainer = ParchmentLightSurfaceVariant,
    surfaceContainerHigh = ParchmentLightSurfaceHigh,
    outline = OutlineLight,
    error = ErrorLight,
    onError = Color.White,
)

private val LoreDarkColorScheme = darkColorScheme(
    primary = RubyDarkPrimary,
    onPrimary = RubyDarkOnPrimary,
    primaryContainer = RubyDarkContainer,
    onPrimaryContainer = RubyDarkOnContainer,
    secondary = BrassDarkSecondary,
    onSecondary = BrassDarkOnSecondary,
    secondaryContainer = BrassDarkContainer,
    onSecondaryContainer = BrassDarkOnContainer,
    tertiary = EmeraldDarkTertiary,
    onTertiary = EmeraldDarkOnTertiary,
    tertiaryContainer = EmeraldDarkContainer,
    onTertiaryContainer = EmeraldDarkOnContainer,
    background = ObsidianDarkBg,
    onBackground = IvoryDarkPrimaryText,
    surface = ObsidianDarkBg,
    onSurface = IvoryDarkPrimaryText,
    surfaceVariant = ObsidianDarkSurfaceVariant,
    onSurfaceVariant = IvoryDarkSecondaryText,
    surfaceContainerLow = ObsidianDarkSurfaceVariant,
    surfaceContainer = ObsidianDarkSurfaceVariant,
    surfaceContainerHigh = ObsidianDarkSurfaceHigh,
    outline = OutlineDark,
    error = ErrorDark,
    onError = Color(0xFF3E0A06),
)

@Composable
fun LoreTurnTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> LoreDarkColorScheme
        else -> LoreLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = LoreTurnTypography,
        content = content,
    )
}
