package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

@Composable
fun ChanDauSoTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = LiquidGlassColorScheme,
    typography = AppTypography,
    content = content,
  )
}
