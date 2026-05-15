package com.xinyi.ai.core.designsystem

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset

/**
 * "炘沂 · 流火" 主色板。
 *
 * 配色思路：以暖橙红为火焰主调，金黄为流光高光，深栗为夜空底色，
 * 暗琥珀为承托面板，整体呈现"流火融通"的视觉气质。
 */
object XinyiColors {
    // 主调
    val Flame = Color(0xFFFF6A3D)        // 流火主红
    val Ember = Color(0xFFFF8A4C)        // 余烬橙
    val Glow = Color(0xFFFFB259)         // 流金高光
    val Sunfire = Color(0xFFFFCE73)      // 暖阳
    val Spark = Color(0xFFFFE4A8)        // 微光

    // 衬色
    val DeepNight = Color(0xFF1A0E08)    // 夜空底色
    val Amber = Color(0xFF2A1810)        // 暗琥珀
    val Charcoal = Color(0xFF3A2218)     // 焦灰
    val WarmGray = Color(0xFF5C3F32)     // 暖灰

    // 文字
    val Ink = Color(0xFFFFF4E6)
    val InkMuted = Color(0xFFE0C9B0)
    val InkDim = Color(0xFFA88C75)

    // 状态
    val Success = Color(0xFF7BC47F)
    val Warning = Color(0xFFFFB259)
    val Error = Color(0xFFE85A4F)

    // 渐变
    val FlamePrimaryGradient = Brush.linearGradient(
        colors = listOf(Flame, Glow),
        start = Offset(0f, 0f),
        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
    )

    val FlameSoftGradient = Brush.linearGradient(
        colors = listOf(Ember.copy(alpha = 0.85f), Glow.copy(alpha = 0.75f)),
    )

    val NightGradient = Brush.linearGradient(
        colors = listOf(DeepNight, Amber, Charcoal),
    )
}
