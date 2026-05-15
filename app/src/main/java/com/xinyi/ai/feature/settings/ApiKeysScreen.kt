package com.xinyi.ai.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.xinyi.ai.core.ai.ProviderId
import com.xinyi.ai.core.designsystem.XinyiColors
import com.xinyi.ai.core.designsystem.components.XinyiCard
import com.xinyi.ai.core.designsystem.components.XinyiTopBar

@Composable
fun ApiKeysScreen(onBack: () -> Unit, vm: ApiKeysViewModel = hiltViewModel()) {
    val configured by vm.configuredKeys.collectAsStateWithLifecycle()
    var editing by remember { mutableStateOf<ProviderId?>(null) }
    val uriHandler = LocalUriHandler.current

    Scaffold(
        containerColor = Color.Transparent,
        topBar = { XinyiTopBar(title = "API 密钥管理", subtitle = "加密存储", onNavigateBack = onBack) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                XinyiCard(modifier = Modifier.fillMaxWidth(), bordered = false) {
                    Column {
                        Text(
                            text = "炘沂仅在本机使用 AES-256-GCM 加密存储你的 API Key，",
                            style = MaterialTheme.typography.bodySmall,
                            color = XinyiColors.InkMuted,
                        )
                        Text(
                            text = "不会上传到任何服务器。所有 AI 请求直接从本机发往对应厂商。",
                            style = MaterialTheme.typography.bodySmall,
                            color = XinyiColors.InkMuted,
                        )
                    }
                }
            }
            items(ProviderId.entries) { p ->
                ProviderRow(
                    provider = p,
                    hasKey = configured.containsKey(p),
                    onEdit = { editing = p },
                    onClear = { vm.clear(p) },
                    onOpenSite = { uriHandler.openUri(p.websiteUrl) },
                )
            }
        }
    }

    val current = editing
    if (current != null) {
        EditKeyDialog(
            provider = current,
            initialValue = configured[current].orEmpty(),
            onDismiss = { editing = null },
            onSave = { value ->
                vm.save(current, value)
                editing = null
            },
        )
    }
}

@Composable
private fun ProviderRow(
    provider: ProviderId,
    hasKey: Boolean,
    onEdit: () -> Unit,
    onClear: () -> Unit,
    onOpenSite: () -> Unit,
) {
    XinyiCard(modifier = Modifier.fillMaxWidth(), onClick = onEdit) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(provider.displayName, style = MaterialTheme.typography.titleMedium, color = XinyiColors.Ink)
                    if (hasKey) {
                        Spacer(Modifier.padding(start = 6.dp))
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = "已配置",
                            tint = XinyiColors.Success,
                            modifier = Modifier.padding(start = 4.dp),
                        )
                    }
                }
                Text(
                    text = if (hasKey) "已配置（点击修改）" else "未配置（点击添加 Key）",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (hasKey) XinyiColors.InkMuted else XinyiColors.InkDim,
                )
                Text(
                    text = "示例：${provider.keyHint}",
                    style = MaterialTheme.typography.labelSmall,
                    color = XinyiColors.InkDim,
                )
            }
            IconButton(onClick = onOpenSite) {
                Icon(Icons.Default.OpenInNew, contentDescription = "打开官网", tint = XinyiColors.Glow)
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "编辑", tint = XinyiColors.Glow)
            }
            if (hasKey) {
                IconButton(onClick = onClear) {
                    Icon(Icons.Default.Delete, contentDescription = "清除", tint = XinyiColors.Error)
                }
            }
        }
    }
}

@Composable
private fun EditKeyDialog(
    provider: ProviderId,
    initialValue: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
) {
    var text by remember(provider) { mutableStateOf(initialValue) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = XinyiColors.Amber,
        title = { Text("配置 ${provider.displayName}", color = XinyiColors.Ink) },
        text = {
            Column {
                Text(
                    text = "请粘贴你的 API Key。该值仅保存在本机加密存储中。",
                    style = MaterialTheme.typography.bodySmall,
                    color = XinyiColors.InkMuted,
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(provider.keyHint, color = XinyiColors.InkDim) },
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = XinyiColors.Ink,
                        unfocusedTextColor = XinyiColors.Ink,
                        focusedContainerColor = XinyiColors.Charcoal,
                        unfocusedContainerColor = XinyiColors.Charcoal,
                        focusedBorderColor = XinyiColors.Glow.copy(alpha = 0.5f),
                        unfocusedBorderColor = XinyiColors.WarmGray,
                        cursorColor = XinyiColors.Glow,
                    ),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(text) }, enabled = text.isNotBlank()) {
                Text("保存", color = if (text.isNotBlank()) XinyiColors.Glow else XinyiColors.InkDim)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消", color = XinyiColors.InkDim) }
        },
    )
}
