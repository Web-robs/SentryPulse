package com.example.sentrypulse_front.ui.theme

import androidx.compose.ui.graphics.Color

// Security dark theme — red/black
val Background = Color(0xFF0A0A0A)
val Surface = Color(0xFF141414)
val SurfaceVariant = Color(0xFF1E1E1E)
val Primary = Color(0xFFE53935)
val PrimaryVariant = Color(0xFFB71C1C)
val OnPrimary = Color(0xFFFFFFFF)
val OnBackground = Color(0xFFF0F0F0)
val OnSurface = Color(0xFFF0F0F0)
val OnSurfaceVariant = Color(0xFF9E9E9E)
val Divider = Color(0xFF2A2A2A)

// Dashboard severity / scan state palette
val ScanCritical   = Color(0xFFEF4444)
val ScanHigh       = Color(0xFFFB923C)
val ScanMedium     = Color(0xFFFACC15)
val ScanClean      = Color(0xFF4ADE80)
val ScanScanning   = Color(0xFF60A5FA)

// Login screen palette (spec-exact)
val LoginPrimaryRed = Color(0xFFEF4444)
val LoginPrimaryRedDeep = Color(0xFFB91C1C)
val LoginAccentDarkRed = Color(0xFF7F1D1D)
val LoginInputBorderIdle = Color(0x14FFFFFF)   // rgba(255,255,255,0.08)
val LoginInputFill = Color(0x08FFFFFF)          // rgba(255,255,255,0.03)
val LoginTextSecondary = Color(0x8CFFFFFF)      // rgba(255,255,255,0.55)
val LoginTextTertiary = Color(0x59FFFFFF)       // rgba(255,255,255,0.35)
val LoginFocusRing = Color(0x1FEF4444)          // rgba(239,68,68,0.12)
val LoginPillBorder = Color(0x4DEF4444)         // rgba(239,68,68,0.30)
val LoginPillFill = Color(0x1AEF4444)           // rgba(239,68,68,0.10)
val LoginGlow = Color(0x59EF4444)               // rgba(239,68,68,0.35)

// Severity colors
val SeverityCritical = Color(0xFFE53935)
val SeverityHigh = Color(0xFFFF6D00)
val SeverityMedium = Color(0xFFFFD600)
val SeverityLow = Color(0xFF00E676)
val SeverityUnknown = Color(0xFF9E9E9E)

// Status colors
val StatusSuccess = Color(0xFF00E676)
val StatusFailure = Color(0xFFE53935)
val StatusPending = Color(0xFFFFD600)
val StatusRunning = Color(0xFFFF6D00)
