package com.example.pakko.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.pakko.R

val PlusJakartaSans = FontFamily(
    Font(R.font.plus_jakarta_sans_regular, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans_medium, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans_bold, FontWeight.Bold),
)

/** Monospace family for tracking numbers and timestamps. */
val JetBrainsMono = FontFamily(
    Font(R.font.jetbrains_mono_regular, FontWeight.Normal),
    Font(R.font.jetbrains_mono_medium, FontWeight.Medium),
)

private fun style(size: Int, line: Int, weight: FontWeight, tracking: Double = 0.0) = TextStyle(
    fontFamily = PlusJakartaSans,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = line.sp,
    letterSpacing = tracking.sp,
)

val Typography = Typography(
    displaySmall = style(36, 42, FontWeight.SemiBold, -0.8),
    headlineLarge = style(32, 38, FontWeight.SemiBold, -0.6),   // "Arriving today by 5:30 PM"
    headlineMedium = style(28, 34, FontWeight.SemiBold, -0.4),  // Screen titles
    headlineSmall = style(24, 30, FontWeight.SemiBold, -0.3),
    titleLarge = style(22, 28, FontWeight.SemiBold, -0.2),      // Section titles
    titleMedium = style(18, 24, FontWeight.SemiBold),           // Card titles
    titleSmall = style(15, 20, FontWeight.SemiBold),
    bodyLarge = style(16, 24, FontWeight.Normal),
    bodyMedium = style(14, 20, FontWeight.Normal),
    bodySmall = style(13, 18, FontWeight.Normal),
    labelLarge = style(16, 20, FontWeight.SemiBold),            // Buttons
    labelMedium = style(13, 16, FontWeight.SemiBold),           // Pills, chips
    labelSmall = style(12, 16, FontWeight.Medium),              // Nav labels
)

/** Monospace companion styles. */
object MonoText {
    val medium = TextStyle(fontFamily = JetBrainsMono, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp)
    val small = TextStyle(fontFamily = JetBrainsMono, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 18.sp)
}
