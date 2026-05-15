package com.xinyi.ai.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val XinyiDarkColors = darkColorScheme(
    primary = XinyiColors.Flame,
    onPrimary = XinyiColors.Ink,
    primaryContainer = XinyiColors.Charcoal,
    onPrimaryContainer = XinyiColors.Glow,
    secondary = XinyiColors.Glow,
    onSecondary = XinyiColors.DeepNight,
    secondaryContainer = XinyiColors.WarmGray,
    onSecondaryContainer = XinyiColors.Spark,
    tertiary = XinyiColors.Sunfire,
    onTertiary = XinyiColors.DeepNight,
    background = XinyiColors.DeepNight,
    onBackground = XinyiColors.Ink,
    surface = XinyiColors.Amber,
    onSurface = XinyiColors.Ink,
    surfaceVariant = XinyiColors.Charcoal,
    onSurfaceVariant = XinyiColors.InkMuted,
    outline = XinyiColors.WarmGray,
    outlineVariant = XinyiColors.Charcoal,
    error = XinyiColors.Error,
)

@Composable
fun XinyiTheme(content: @Composable () -> Unit) {
    // App 主题恒为深色 + 流火配色，保证品牌一致性。
    MaterialTheme(
        colorScheme = XinyiDarkColors,
        typography = XinyiTypography,
        shapes = XinyiShapes,
        content = content,
    )
}
