package com.xinyi.ai.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.xinyi.ai.core.designsystem.XinyiColors
import com.xinyi.ai.core.designsystem.components.XinyiCard
import com.xinyi.ai.core.designsystem.components.XinyiTopBar

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onOpenApiKeys: () -> Unit,
    onOpenAbout: () -> Unit,
) {
    Scaffold(
        containerColor = Color.Transparent,
        topBar = { XinyiTopBar(title = "设置", subtitle = "炘沂工坊", onNavigateBack = onBack) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                SettingsRow(
                    icon = Icons.Default.VpnKey,
                    title = "API 密钥管理",
                    subtitle = "为各厂商配置/更新 API Key，加密存储",
                    onClick = onOpenApiKeys,
                )
            }
            item {
                SettingsRow(
                    icon = Icons.Default.Info,
                    title = "关于炘沂",
                    subtitle = "以流火之势，通万物之桥",
                    onClick = onOpenAbout,
                )
            }
        }
    }
}

@Composable
private fun SettingsRow(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    XinyiCard(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        androidx.compose.foundation.layout.Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = XinyiColors.Glow)
            Spacer(Modifier.height(0.dp))
            androidx.compose.foundation.layout.Spacer(Modifier.padding(start = 12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = XinyiColors.Ink)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = XinyiColors.InkMuted)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = XinyiColors.InkDim)
        }
    }
}
