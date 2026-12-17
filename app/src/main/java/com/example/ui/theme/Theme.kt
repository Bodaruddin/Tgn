package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val FluentgramLightColorScheme = lightColorScheme(
  primary = PrimaryPink,
  onPrimary = Color.White,
  primaryContainer = PinkSecondaryBackground,
  onPrimaryContainer = PrimaryText,
  secondary = SecondaryPink,
  onSecondary = Color.White,
  secondaryContainer = PinkLightBackground,
  onSecondaryContainer = PrimaryText,
  tertiary = PurpleAccent,
  onTertiary = Color.White,
  background = PinkMainBackground,
  onBackground = PrimaryText,
  surface = PinkLightBackground,
  onSurface = PrimaryText,
  surfaceVariant = PinkSecondaryBackground,
  onSurfaceVariant = SecondaryText,
  outline = GlassBorderPink,
  outlineVariant = GlassBorderWhite,
  error = DangerRed,
  onError = Color.White,
)

val FluentgramShapes = Shapes(
  small = RoundedCornerShape(14.dp),
  medium = RoundedCornerShape(20.dp),
  large = RoundedCornerShape(24.dp),
  extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun FluentgramTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = FluentgramLightColorScheme,
    typography = FluentgramTypography,
    shapes = FluentgramShapes,
    content = content,
  )
}
