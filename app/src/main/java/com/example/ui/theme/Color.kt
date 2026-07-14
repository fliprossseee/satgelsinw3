package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// --- SAT GELSIN PREMIUM BRAND COLOR PALETTE ---

// Main Brand Color: Koyu Lacivert (Deep Slate Navy)
// Evokes high trust, safety, and modern premium luxury.
val BrandPrimaryNavy = Color(0xFF0F172A) // Slate-900 (Koyu Lacivert)
val BrandPrimaryNavyLight = Color(0xFF1E293B) // Slate-800
val BrandPrimaryNavyContainer = Color(0xFF334155) // Slate-700

// Accent Color: Koyu Turuncu (Deep Orange)
// Represents action, energy, second-hand marketplace speed, and unique offers.
val BrandAccentOrange = Color(0xFFE65100) // Deep Orange 900 (Koyu Turuncu)
val BrandAccentOrangeLight = Color(0xFFF57C00) // Orange 800 (Accent)
val BrandAccentOrangeContainer = Color(0xFFFFE0B2) // Warm soft light orange

// Semantic Status Colors
val BrandSuccess = Color(0xFF10B981) // Emerald Success Green
val BrandWarning = Color(0xFFF59E0B) // Amber Warning Orange
val BrandError = Color(0xFFEF4444) // Red Error Kırmızı
val BrandInfo = Color(0xFF3B82F6) // Blue Info Mavi

// Base Neutrals (Light Theme)
val LightBackground = Color(0xFFFAFAFA) // Clean, soft warm white
val LightSurface = Color(0xFFFFFFFF) // Pure white for elevation
val LightTextPrimary = Color(0xFF0F172A) // Dark slate for titles
val LightTextSecondary = Color(0xFF64748B) // Slate grey for subtitles
val LightBorder = Color(0xFFE2E8F0) // Soft border line

// --- NEW USER PREMIUM DESIGN SYSTEM COLORS ---
val PremiumBg = Color(0xFFF7F8FA)
val PremiumCard = Color(0xFFFFFFFF)
val PremiumPrimary = Color(0xFF5B5F62) // Exact gray from "Sat" text
val PremiumAccent = Color(0xFFF7941D) // Exact orange from "Gelsin" text
val PremiumTextPrimary = Color(0xFF1A1A1A)
val PremiumTextSecondary = Color(0xFF6B7280)
val PremiumDivider = Color(0xFFECECEC)

// Base Neutrals (Dark Theme / Antrasit)
val DarkBackground = Color(0xFF121212) // Premium Antrasit (Matte black)
val DarkSurface = Color(0xFF1E1E1E) // Slate-based anthracite for cards
val DarkTextPrimary = Color(0xFFF8FAFC) // High-contrast clean off-white
val DarkTextSecondary = Color(0xFF94A3B8) // Muted slate text
val DarkBorder = Color(0xFF2D3748) // Border line for dark mode

// Transaction Type Visual Tags
val TransactionSellColor = Color(0xFFE65100) // Sell -> Koyu Turuncu
val TransactionRentColor = Color(0xFF0284C7) // Rent -> Azure Sky Blue
val TransactionTradeColor = Color(0xFF16A34A) // Trade -> Emerald Green

// --- BACKWARD COMPATIBILITY ALIASES ---
val DarkNavy = BrandPrimaryNavy
val SoftNavy = BrandPrimaryNavyLight
val LightNavy = BrandPrimaryNavyContainer
val DeepOrange = BrandAccentOrange
val BrightOrange = BrandAccentOrangeLight
val SuccessGreen = BrandSuccess
val WarningOrange = BrandWarning
val ErrorRed = BrandError
val BackgroundDark = DarkBackground
val SurfaceDark = DarkSurface
val TextPrimaryDark = DarkTextPrimary
val TextSecondaryDark = DarkTextSecondary
val AccentGold = Color(0xFFFFD700)

