package com.xinyi.ai.feature.section

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.xinyi.ai.core.designsystem.XinyiColors
import com.xinyi.ai.core.designsystem.components.XinyiCard
import com.xinyi.ai.core.designsystem.components.XinyiTopBar

@Composable
private fun SectionScaffold(
    title: String,
    subtitle: String,
    items: List<FeatureCatalog.Item>,
    onBack: () -> Unit,
    onItemClick: (FeatureCatalog.Item) -> Unit,
) {
    Scaffold(
        containerColor = Color.Transparent,
        topBar = { XinyiTopBar(title = title, subtitle = subtitle, onNavigateBack = onBack) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(items) { item ->
                FeatureRow(item = item, onClick = { onItemClick(item) })
            }
        }
    }
}

@Composable
private fun FeatureRow(item: FeatureCatalog.Item, onClick: () -> Unit) {
    XinyiCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
    ) {
        Column {
            Text(text = item.title, style = MaterialTheme.typography.titleMedium, color = XinyiColors.Ink)
            Spacer(Modifier.height(4.dp))
            Text(text = item.description, style = MaterialTheme.typography.bodySmall, color = XinyiColors.InkMuted)
            Spacer(Modifier.height(10.dp))
            StatusChip(status = item.status)
        }
    }
}

@Composable
private fun StatusChip(status: FeatureCatalog.Status) {
    val (label, color) = when (status) {
        FeatureCatalog.Status.IMPLEMENTED -> "已上线 · 可体验" to XinyiColors.Success
        FeatureCatalog.Status.MOCKED -> "演示版 · 待接入" to XinyiColors.Warning
        FeatureCatalog.Status.PLANNED -> "规划中 · 即将接入" to XinyiColors.InkDim
    }
    Surface(
        color = color.copy(alpha = 0.16f),
        contentColor = color,
        shape = MaterialTheme.shapes.small,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

@Composable
fun TextSectionScreen(onBack: () -> Unit, onChatClick: () -> Unit) {
    SectionScaffold(
        title = "智能文本",
        subtitle = "六大子能力",
        items = FeatureCatalog.text,
        onBack = onBack,
        onItemClick = { item ->
            if (item.routeOrNull == "feature/chat") onChatClick()
        },
    )
}

@Composable
fun ImageSectionScreen(onBack: () -> Unit, onTextToImageClick: () -> Unit) {
    SectionScaffold(
        title = "图像生成",
        subtitle = "五大子能力",
        items = FeatureCatalog.image,
        onBack = onBack,
        onItemClick = { item ->
            if (item.routeOrNull == "feature/image/generate") onTextToImageClick()
        },
    )
}

@Composable
fun VideoSectionScreen(onBack: () -> Unit) {
    SectionScaffold(
        title = "视频创作",
        subtitle = "五大子能力",
        items = FeatureCatalog.video,
        onBack = onBack,
        onItemClick = { },
    )
}

@Composable
fun AudioSectionScreen(onBack: () -> Unit) {
    SectionScaffold(
        title = "语音音频",
        subtitle = "四大子能力",
        items = FeatureCatalog.audio,
        onBack = onBack,
        onItemClick = { },
    )
}

@Composable
fun FilesSectionScreen(onBack: () -> Unit) {
    SectionScaffold(
        title = "文件解析",
        subtitle = "三大子能力",
        items = FeatureCatalog.files,
        onBack = onBack,
        onItemClick = { },
    )
}

@Composable
fun ToolsSectionScreen(onBack: () -> Unit) {
    SectionScaffold(
        title = "实用工具",
        subtitle = "五大子能力",
        items = FeatureCatalog.tools,
        onBack = onBack,
        onItemClick = { },
    )
}
