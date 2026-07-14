package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val PremiumDarkColorScheme = darkColorScheme(
  primary = PremiumAccent,
  secondary = Color(0xFF1E293B),
  tertiary = PremiumPrimary,
  background = Color(0xFF0F172A), // Dark slate/navy background
  surface = Color(0xFF1E293B), // Dark surface card
  onPrimary = Color.White,
  onSecondary = Color.White,
  onTertiary = Color.White,
  onBackground = Color(0xFFF1F5F9),
  onSurface = Color(0xFFFFFFFF),
  error = Color(0xFFEF4444),
  onError = Color.White
)

private val PremiumLightColorScheme = lightColorScheme(
  primary = PremiumPrimary,
  secondary = PremiumAccent,
  tertiary = PremiumAccent,
  background = PremiumBg,
  surface = PremiumCard,
  onPrimary = Color.White,
  onSecondary = Color.White,
  onTertiary = Color.White,
  onBackground = PremiumTextPrimary,
  onSurface = PremiumTextPrimary,
  error = Color(0xFFDC2626),
  onError = Color.White
)

@Composable
fun SatGelsinTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit
) {
  val colorScheme = if (darkTheme) PremiumDarkColorScheme else PremiumLightColorScheme

  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as Activity).window
      window.statusBarColor = colorScheme.background.toArgb()
      window.navigationBarColor = colorScheme.surface.toArgb()
      val insetsController = WindowCompat.getInsetsController(window, view)
      insetsController.isAppearanceLightStatusBars = !darkTheme
      insetsController.isAppearanceLightNavigationBars = !darkTheme
    }
  }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    content = content
  )
}
