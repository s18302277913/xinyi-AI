package com.xinyi.ai.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.xinyi.ai.core.designsystem.XinyiColors
import com.xinyi.ai.core.designsystem.components.XinyiCard
import com.xinyi.ai.core.designsystem.components.XinyiTopBar

@Composable
fun AboutScreen(onBack: () -> Unit) {
    Scaffold(
        containerColor = Color.Transparent,
        topBar = { XinyiTopBar(title = "关于炘沂", subtitle = null, onNavigateBack = onBack) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            XinyiCard(modifier = Modifier.fillMaxWidth(), gradient = XinyiColors.FlamePrimaryGradient) {
                Column {
                    Text(
                        text = "炘沂 · Xinyi",
                        style = MaterialTheme.typography.displayMedium,
                        color = XinyiColors.DeepNight,
                    )
                    Text(
                        text = "以流火之势，通万物之桥",
                        style = MaterialTheme.typography.titleMedium,
                        color = XinyiColors.Amber,
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            XinyiCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionTitle("产品定位")
                    Body("全能聚合式 AI 集成工具，一站汇聚文本 / 图像 / 视频 / 音频 / 文件 / 工具六大能力。")
                    SectionTitle("架构")
                    Body("Kotlin + Jetpack Compose + Hilt + Coroutines / Flow + OkHttp。各厂商通过统一 Provider 接口接入，可按需启用。")
                    SectionTitle("数据安全")
                    Body("API Key 使用 Android Keystore 托管的 AES-256-GCM 加密本地存储；备份和云同步默认排除。")
                    SectionTitle("开放扩展")
                    Body("仅需新增一个 Provider 实现并在 di/AppModule 中注册，即可接入新厂商。详见仓库 README。")
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, color = XinyiColors.Ink)
}

@Composable
private fun Body(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = XinyiColors.InkMuted)
}
