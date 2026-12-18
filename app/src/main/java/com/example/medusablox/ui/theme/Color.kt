package com.example.medusablox.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// MedusaBlox "Christmas Edition" palette, taken from the website (main.css .dark + landing pages).

// Winter pine surfaces
val PineBackground = Color(0xFF06110E)
val PineDeep = Color(0xFF040C0A)
val PineCard = Color(0xFF0B1C16)
val PineCard2 = Color(0xFF071410)
val PineCard3 = Color(0xFF0C221B)

// Champagne gold
val Gold = Color(0xFFFDE68A)       // amber-200
val GoldSoft = Color(0xFFF5D08A)   // champagne
val GoldDeep = Color(0xFFEAB308)
val GoldPale = Color(0xFFFEF3C7)   // amber-100
val Amber300 = Color(0xFFFCD34D)
val Cream = Color(0xFFFFFBEB)      // amber-50

// Cranberry red (CTA)
val Cranberry = Color(0xFFB91C1C)
val Cranberry2 = Color(0xFFC81E3A)
val Cranberry3 = Color(0xFF9F1239)
val RoseSoft = Color(0xFFFECDD3)   // rose-200
val Rose300 = Color(0xFFFDA4AF)
val Rose400 = Color(0xFFFB7185)
val Rose500 = Color(0xFFF43F5E)

// Emerald
val Emerald = Color(0xFF6EE7B7)       // emerald-300
val EmeraldSoft = Color(0xFFA7F3D0)   // emerald-200
val Emerald400 = Color(0xFF34D399)
val Emerald500 = Color(0xFF10B981)
val Emerald800 = Color(0xFF065F46)

val Sky = Color(0xFFBAE6FD)
val SkyPale = Color(0xFFE0F2FE)

// Text
val Muted = Color(0xFFD1FAE5).copy(alpha = 0.65f)    // emerald-100/65
val Muted2 = Color(0xFFD1FAE5).copy(alpha = 0.45f)
val Muted3 = Color(0xFFD1FAE5).copy(alpha = 0.35f)

// Borders
val OutlineSoft = Gold.copy(alpha = 0.12f)
val OutlineMid = Gold.copy(alpha = 0.25f)
val OutlineStrong = Gold.copy(alpha = 0.45f)

val CtaBrush = Brush.horizontalGradient(listOf(Cranberry, Cranberry2, Cranberry3))
val GoldTextBrush = Brush.horizontalGradient(listOf(GoldPale, GoldSoft, GoldDeep))
val ProgressBrush = Brush.horizontalGradient(listOf(Emerald400, Amber300, Color(0xFFE11D48)))
val DoneProgressBrush = Brush.horizontalGradient(listOf(Emerald400, Gold, Emerald))
