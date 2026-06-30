package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = CivicGreenPrimaryDark,
    secondary = CivicGreenSecondaryDark,
    tertiary = CivicWarningAmber,
    background = CivicBackgroundDark,
    surface = CivicSurfaceDark,
    onPrimary = CivicBackgroundDark,
    onSecondary = CivicBackgroundDark,
    onTertiary = CivicBackgroundDark,
    onBackground = CivicOnBackgroundDark,
    onSurface = CivicOnSurfaceDark
  )

private val LightColorScheme =
  lightColorScheme(
    primary = CivicGreenPrimary,
    secondary = CivicGreenSecondary,
    tertiary = CivicWarningAmber,
    background = CivicBackgroundLight,
    surface = CivicSurfaceLight,
    onPrimary = CivicSurfaceLight,
    onSecondary = CivicSurfaceLight,
    onTertiary = CivicSurfaceLight,
    onBackground = CivicOnBackgroundLight,
    onSurface = CivicOnSurfaceLight
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Dynamic color is available on Android 12+
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
