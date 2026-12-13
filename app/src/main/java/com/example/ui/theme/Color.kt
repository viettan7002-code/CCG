package com.example.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color

object LiquidGlassColors {
  val DeepIndigoBase = Color(0xFF070B1E)
  val DeepRoyalNavy = Color(0xFF0E1638)
  val MeshCyan = Color(0xFF00D4FF)
  val MeshViolet = Color(0xFF8B5CF6)
  val MeshTeal = Color(0xFF06D6A0)
  val MeshMagenta = Color(0xFFD946EF)

  val GlassFill = Color.White.copy(alpha = 0.12f)
  val GlassFillElevated = Color.White.copy(alpha = 0.17f)
  val GlassFillSubtle = Color.White.copy(alpha = 0.08f)
  val GlassBorderTop = Color.White.copy(alpha = 0.40f)
  val GlassBorderBottom = Color.White.copy(alpha = 0.05f)
  val GlassInnerHighlight = Color.White.copy(alpha = 0.18f)

  val TextPrimary = Color(0xFFF8FAFC)
  val TextSecondary = Color(0xFFCBD5E1)
  val TextMuted = Color(0xFF94A3B8)

  val AccentCyan = Color(0xFF38BDF8)
  val AccentViolet = Color(0xFFA78BFA)
  val StatusSuccess = Color(0xFF34D399)
  val StatusWarning = Color(0xFFFBBF24)
  val StatusDanger = Color(0xFFFB7185)
}

val LiquidGlassColorScheme =
  darkColorScheme(
    primary = LiquidGlassColors.AccentCyan,
    onPrimary = LiquidGlassColors.DeepIndigoBase,
    primaryContainer = LiquidGlassColors.AccentCyan.copy(alpha = 0.22f),
    onPrimaryContainer = LiquidGlassColors.TextPrimary,
    secondary = LiquidGlassColors.AccentViolet,
    onSecondary = LiquidGlassColors.DeepIndigoBase,
    secondaryContainer = LiquidGlassColors.AccentViolet.copy(alpha = 0.22f),
    onSecondaryContainer = LiquidGlassColors.TextPrimary,
    tertiary = LiquidGlassColors.MeshTeal,
    onTertiary = LiquidGlassColors.DeepIndigoBase,
    background = LiquidGlassColors.DeepIndigoBase,
    onBackground = LiquidGlassColors.TextPrimary,
    surface = LiquidGlassColors.DeepRoyalNavy,
    onSurface = LiquidGlassColors.TextPrimary,
    surfaceVariant = LiquidGlassColors.GlassFill,
    onSurfaceVariant = LiquidGlassColors.TextSecondary,
    outline = LiquidGlassColors.GlassBorderTop,
    outlineVariant = LiquidGlassColors.GlassBorderBottom,
    error = LiquidGlassColors.StatusDanger,
    onError = LiquidGlassColors.DeepIndigoBase,
  )
