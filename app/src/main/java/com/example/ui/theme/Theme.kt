package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DarkColorScheme =
  darkColorScheme(
    primary = EmeraldPrimaryDark,
    onPrimary = OnEmeraldPrimaryDark,
    primaryContainer = EmeraldContainerDark,
    onPrimaryContainer = OnEmeraldContainerDark,
    secondary = HoneySecondaryDark,
    onSecondary = OnHoneySecondaryDark,
    secondaryContainer = HoneyContainerDark,
    onSecondaryContainer = OnHoneyContainerDark,
    tertiary = BerryTertiaryDark,
    onTertiary = OnBerryTertiaryDark,
    tertiaryContainer = BerryContainerDark,
    onTertiaryContainer = OnBerryContainerDark,
    background = DarkBackground,
    onBackground = OnDarkBackground,
    surface = DarkSurface,
    onSurface = OnDarkSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = OnDarkSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkSurfaceVariant,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = OnEmeraldPrimary,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = OnEmeraldContainer,
    secondary = HoneySecondary,
    onSecondary = OnHoneySecondary,
    secondaryContainer = HoneyContainer,
    onSecondaryContainer = OnHoneyContainer,
    tertiary = BerryTertiary,
    onTertiary = OnBerryTertiary,
    tertiaryContainer = BerryContainer,
    onTertiaryContainer = OnBerryContainer,
    background = IvoryBackground,
    onBackground = OnIvoryBackground,
    surface = WarmSurface,
    onSurface = OnWarmSurface,
    surfaceVariant = SageSurfaceVariant,
    onSurfaceVariant = OnSageSurfaceVariant,
    outline = OutlineSubtle,
    outlineVariant = OutlineSoft,
  )

val SupAgentShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
  )

@Composable
fun SupAgentTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = SupAgentTypography,
    shapes = SupAgentShapes,
    content = content,
  )
}
