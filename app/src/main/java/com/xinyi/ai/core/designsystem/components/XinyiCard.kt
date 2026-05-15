package com.xinyi.ai.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.xinyi.ai.core.designsystem.XinyiColors

/**
 * 玻璃拟态卡片：暗琥珀面板 + 暖色细描边 + 可选流火渐变填充。
 */
@Composable
fun XinyiCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    cornerRadius: Dp = 20.dp,
    gradient: Brush? = null,
    bordered: Boolean = true,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    var box = modifier.clip(shape)
    if (gradient != null) {
        box = box.background(gradient, shape)
    } else {
        box = box.background(MaterialTheme.colorScheme.surface.copy(alpha = 0.72f), shape)
    }
    if (bordered) {
        box = box.border(BorderStroke(1.dp, XinyiColors.Glow.copy(alpha = 0.25f)), shape)
    }
    if (onClick != null) {
        box = box.clickable(onClick = onClick)
    }
    Box(modifier = box.padding(contentPadding)) {
        content()
    }
}
