package com.example.sondra.presentation.theme

import androidx.compose.ui.graphics.Color

// Industrial monochrome — light-first
val BackgroundLight = Color(0xFFF7F7F7)
val SurfaceLight    = Color(0xFFFFFFFF)
val PrimaryBlack    = Color(0xFF000000)
val OnPrimaryWhite  = Color(0xFFFFFFFF)
val MutedText       = Color(0xFF888888)
val DimText         = Color(0x66000000)  // black/40
val BorderColor     = Color(0x1A000000)  // black/10

// Dark variant
val BackgroundDark  = Color(0xFF191919)
val SurfaceDark     = Color(0xFF242424)

// Semantic
val ErrorRed        = Color(0xFFDC2626)

// ── Legacy aliases (keep old names compilable) ──────────────────────────────
val Accent             = PrimaryBlack
val AccentDim          = Color(0xFF444444)
val AccentGlow         = Color(0x22000000)
val Border             = BorderColor
val Background         = BackgroundLight
val Surface            = SurfaceLight
val SurfaceVariant     = Color(0xFFF0F0F0)
val OnBackground       = PrimaryBlack
val OnSurface          = PrimaryBlack
val OnSurfaceVariant   = MutedText
val OnSurfaceDim       = DimText
val Error              = ErrorRed
val BackgroundLegacy   = BackgroundLight
val SurfaceLegacy      = SurfaceLight
val SurfaceVariantLight = Color(0xFFF0F0F0)
val OnBackgroundLight  = PrimaryBlack
val OnSurfaceLight     = PrimaryBlack
val OnSurfaceVariantLight = MutedText
