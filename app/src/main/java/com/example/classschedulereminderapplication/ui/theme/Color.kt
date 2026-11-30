package com.example.classschedulereminderapplication.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ---- Light colors (from Figma) ----
val Indigo = Color(0xFF4F6BED)
val IndigoContainer = Color(0xFFE8ECFF)
val Teal = Color(0xFF14B8A6)
val TealContainer = Color(0xFFE5F6F3)
val ScreenBackground = Color(0xFFF7F8FC)
val CardSurface = Color(0xFFFFFFFF)
val TextPrimary = Color(0xFF1C1E2B)
val TextSecondary = Color(0xFF686B7A)
val BorderLight = Color(0xFFD9DCE7)
val ErrorRed = Color(0xFFE5484D)
val CardBorderLight = Color(0xFFE8EAF1)
val ErrorContainerLight = Color(0xFFFDEBEC)
val SurfaceVariantLight = Color(0xFFF0F2F8)

// ---- Dark colors (from the "Home - Dark" design) ----
val DarkBackground = Color(0xFF121420)
val DarkSurface = Color(0xFF1E2132)
val DarkSurfaceVariant = Color(0xFF262A3D)
val DarkBorder = Color(0xFF303448)
val DarkTextPrimary = Color(0xFFF2F3F8)
val DarkTextSecondary = Color(0xFFA5A9BD)
val DarkPrimary = Color(0xFF7C93FF)
val DarkOnPrimary = Color(0xFF14172B)
val DarkPrimaryContainer = Color(0xFF2B3157)
val DarkError = Color(0xFFFF6B70)
val DarkErrorContainer = Color(0xFF3B2227)

/** Thin border on cards and bars. It changes with the light / dark theme. */
val CardBorder: Color
    @Composable get() = MaterialTheme.colorScheme.outlineVariant