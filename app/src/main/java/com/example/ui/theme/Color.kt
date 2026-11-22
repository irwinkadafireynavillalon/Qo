package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Metallic Gold Spectrum
val GoldLight = Color(0xFFFFF2B2)
val GoldGlow = Color(0xFFFFDF73)
val GoldPure = Color(0xFFFFD700)
val GoldMetallic = Color(0xFFD4AF37)
val GoldDeep = Color(0xFFB8860B)
val GoldDark = Color(0xFF8B6508)
val GoldCardGlow = Color(0x33D4AF37)

// Metallic Silver & Platinum Spectrum
val PlatinumLight = Color(0xFFF8F9FA)
val SilverPlatinum = Color(0xFFE5E4E2)
val SilverMedium = Color(0xFFC0C0C0)
val SilverDark = Color(0xFF8A939E)
val SilverSlate = Color(0xFF4B5563)
val SilverBorder = Color(0x55C0C0C0)

// Alert & Status Colors (Metallic tinted)
val CyberGreen = Color(0xFF10B981)
val CyberRed = Color(0xFFEF4444)
val CyberWarning = Color(0xFFF59E0B)
val CyberCyan = Color(0xFF06B6D4)

// Dark Theme Titanium Surfaces
val DarkTitaniumBg = Color(0xFF0A0D14)
val DarkTitaniumSurface = Color(0xFF121722)
val DarkTitaniumCard = Color(0xFF18202F)
val DarkTitaniumBorder = Color(0xFF273245)

// Light Theme Silver-Marble Surfaces
val LightPlatinumBg = Color(0xFFF3F5F8)
val LightPlatinumSurface = Color(0xFFFFFFFF)
val LightPlatinumCard = Color(0xFFE9EDF3)
val LightPlatinumBorder = Color(0xFFCBD5E1)

// Metallic Gradient Brushes
val GoldMetallicBrush = Brush.horizontalGradient(
    colors = listOf(GoldGlow, GoldMetallic, GoldDeep, GoldGlow)
)

val SilverMetallicBrush = Brush.horizontalGradient(
    colors = listOf(PlatinumLight, SilverMedium, SilverPlatinum, PlatinumLight)
)

val GoldSilverDuoBrush = Brush.linearGradient(
    colors = listOf(GoldMetallic, SilverPlatinum, GoldDeep)
)
