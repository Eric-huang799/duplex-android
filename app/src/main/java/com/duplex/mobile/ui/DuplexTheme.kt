package com.duplex.mobile.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Duplex C+B 主题：白天是 Sand Studio 的暖卡片配冷灰中性，夜间是 Quiet Graphite。
 * 与 PC 版保持同一套色板；橙色只留给关键动作。
 */
private val LightColors = lightColorScheme(
    primary = Color(0xFFA06F58),
    onPrimary = Color(0xFFFFF9F2),
    primaryContainer = Color(0xFFEADFD2),
    onPrimaryContainer = Color(0xFF3D2F26),
    secondary = Color(0xFF7A7164),
    onSecondary = Color(0xFFFFFBF5),
    secondaryContainer = Color(0xFFF0E8DD),
    onSecondaryContainer = Color(0xFF3A332B),
    tertiary = Color(0xFFC4753A),
    onTertiary = Color(0xFFFFF9F2),
    background = Color(0xFFF1ECE4),
    onBackground = Color(0xFF2E2A24),
    surface = Color(0xFFFBF8F1),
    onSurface = Color(0xFF1D1A16),
    surfaceVariant = Color(0xFFF0E8DD),
    onSurfaceVariant = Color(0xFF5F584D),
    outline = Color(0xFFD7CBBB),
    outlineVariant = Color(0xFFE2D9CB),
    error = Color(0xFFB0524B),
    onError = Color(0xFFFFFBF5)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8FA6BB),
    onPrimary = Color(0xFF101418),
    primaryContainer = Color(0xFF2F3A45),
    onPrimaryContainer = Color(0xFFDCE5EE),
    secondary = Color(0xFFA6AFBA),
    onSecondary = Color(0xFF141619),
    secondaryContainer = Color(0xFF2A2F36),
    onSecondaryContainer = Color(0xFFE3E7ED),
    tertiary = Color(0xFFE29A5C),
    onTertiary = Color(0xFF1A1A1A),
    background = Color(0xFF141619),
    onBackground = Color(0xFFE3E7ED),
    surface = Color(0xFF22262C),
    onSurface = Color(0xFFF1F4F8),
    surfaceVariant = Color(0xFF2A2F36),
    onSurfaceVariant = Color(0xFFA6AFBA),
    outline = Color(0xFF465060),
    outlineVariant = Color(0xFF343A43),
    error = Color(0xFFC97A72),
    onError = Color(0xFF1A1010)
)

private val DuplexShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(22.dp)
)

@Composable
fun DuplexTheme(dark: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        shapes = DuplexShapes,
        content = content
    )
}
