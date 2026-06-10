package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Centralized semi-rectangular shape styling (tight elegant rounded borders)
val SemiRectShape = RoundedCornerShape(10.dp)

// High-performance bottom-right subtle 3D shadowing using GPU layout context draws
fun Modifier.premium3DShadow(
    cornerRadius: Dp = 10.dp,
    shadowOffset: Dp = 4.dp,
    shadowColor: Color = Color(0xFF06030B) // Subtle deep dark backing shadow
): Modifier = this.then(
    Modifier.drawBehind {
        val rPx = cornerRadius.toPx()
        val oPx = shadowOffset.toPx()
        drawRoundRect(
            color = shadowColor,
            topLeft = Offset(oPx, oPx),
            size = size,
            cornerRadius = CornerRadius(rPx, rPx)
        )
    }
)

private val PolishColorScheme = darkColorScheme(
    primary = PolishPrimary,
    onPrimary = Color(0xFF140D24), // Premium dark purple label contrast
    primaryContainer = PolishPrimaryContainer,
    onPrimaryContainer = PolishOnPrimaryContainer,
    secondary = PolishSecondary,
    tertiary = OrangeAccent,
    background = PolishBackground,
    surface = PolishSurface,
    onBackground = PolishOnBackground,
    onSurface = PolishOnSurface,
    surfaceVariant = PolishSurfaceVariant,
    onSurfaceVariant = PolishTextSecondary,
    error = CoralError
)

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true, // Default to true for the premium dark theme
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  // Always use the exquisite Dark Purple Obsidian color palette
  val colorScheme = PolishColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}

