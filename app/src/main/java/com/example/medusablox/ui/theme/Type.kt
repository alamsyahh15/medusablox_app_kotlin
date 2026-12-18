package com.example.medusablox.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

private val Base = TextStyle(fontFamily = FontFamily.Default, color = Cream)

val Typography = Typography(
    displaySmall = Base.copy(fontSize = 27.sp, lineHeight = 32.sp, fontWeight = FontWeight.Black, letterSpacing = (-0.02).em),
    headlineSmall = Base.copy(fontSize = 21.sp, lineHeight = 27.sp, fontWeight = FontWeight.Black),
    titleLarge = Base.copy(fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.Black),
    titleMedium = Base.copy(fontSize = 15.sp, lineHeight = 21.sp, fontWeight = FontWeight.ExtraBold),
    titleSmall = Base.copy(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Bold),
    bodyLarge = Base.copy(fontSize = 15.sp, lineHeight = 22.sp),
    bodyMedium = Base.copy(fontSize = 13.sp, lineHeight = 20.sp, color = Muted),
    bodySmall = Base.copy(fontSize = 11.sp, lineHeight = 15.sp, color = Muted2),
    labelLarge = Base.copy(fontSize = 14.sp, fontWeight = FontWeight.ExtraBold),
    labelMedium = Base.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
    labelSmall = Base.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.2.em),
)
