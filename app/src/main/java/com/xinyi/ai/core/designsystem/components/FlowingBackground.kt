package com.xinyi.ai.core.designsystem.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.BlendMode
import com.xinyi.ai.core.designsystem.XinyiColors
import kotlin.math.cos
import kotlin.math.sin

/**
 * 流光背景：以两团缓动的暖色径向光晕叠加在深栗夜空之上，
 * 呈现"流火融通"的氛围。
 *
 * 性能极轻，纯 Canvas 渐变绘制，不阻塞滚动。
 */
@Composable
fun FlowingBackground(
    modifier: Modifier = Modifier,
    intensity: Float = 1f,
    content: @Composable () -> Unit,
) {
    val transition = rememberInfiniteTransition(label = "flowing-bg")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "phase",
    )

    Box(modifier = modifier.background(XinyiColors.DeepNight)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val tau = (Math.PI * 2).toFloat()

            // 主火光团：在屏幕上以椭圆轨迹缓慢漂浮。
            val flameCenter = Offset(
                x = w * (0.5f + 0.35f * cos(phase * tau)),
                y = h * (0.35f + 0.15f * sin(phase * tau)),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        XinyiColors.Flame.copy(alpha = 0.45f * intensity),
                        XinyiColors.Flame.copy(alpha = 0.0f),
                    ),
                    center = flameCenter,
                    radius = w * 0.85f,
                ),
                radius = w * 0.85f,
                center = flameCenter,
                blendMode = BlendMode.Screen,
            )

            // 流金光团：相反相位环绕。
            val glowCenter = Offset(
                x = w * (0.5f - 0.4f * cos(phase * tau + 1f)),
                y = h * (0.7f + 0.18f * sin(phase * tau + 0.5f)),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        XinyiColors.Glow.copy(alpha = 0.30f * intensity),
                        XinyiColors.Glow.copy(alpha = 0.0f),
                    ),
                    center = glowCenter,
                    radius = w * 0.95f,
                ),
                radius = w * 0.95f,
                center = glowCenter,
                blendMode = BlendMode.Screen,
            )
        }
        content()
    }
}
