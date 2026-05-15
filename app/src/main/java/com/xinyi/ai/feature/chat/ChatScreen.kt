package com.xinyi.ai.feature.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ClearAll
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.xinyi.ai.R
import com.xinyi.ai.core.ai.ChatMessage
import com.xinyi.ai.core.ai.ProviderId
import com.xinyi.ai.core.designsystem.XinyiColors
import com.xinyi.ai.core.designsystem.components.XinyiTopBar

@Composable
fun ChatScreen(
    onBack: () -> Unit,
    onOpenApiKeys: () -> Unit,
    vm: ChatViewModel = hiltViewModel(),
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()

    LaunchedEffect(state.messages.size, state.messages.lastOrNull()?.text?.length) {
        if (state.messages.isNotEmpty()) {
            listState.animateScrollToItem(state.messages.lastIndex)
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            XinyiTopBar(
                title = "AI 聊天对话",
                subtitle = "流火相迎",
                onNavigateBack = onBack,
                actions = {
                    IconButton(onClick = vm::clear) {
                        Icon(Icons.Default.ClearAll, contentDescription = "清空对话", tint = XinyiColors.Ink)
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding(),
        ) {
            ProviderModelRow(
                state = state,
                onProviderChange = vm::selectProvider,
                onModelChange = vm::selectModel,
            )

            if (state.messages.isEmpty()) {
                EmptyHint()
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    state = listState,
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(state.messages) { message ->
                        MessageBubble(message = message)
                    }
                }
            }

            Composer(
                draft = state.draft,
                isStreaming = state.isStreaming,
                onDraftChange = vm::updateDraft,
                onSend = vm::send,
                onStop = vm::stopStreaming,
            )
        }
    }

    if (state.errorMessage != null) {
        AlertDialog(
            onDismissRequest = vm::dismissError,
            title = {
                Text(
                    text = if (state.showApiKeyPrompt) stringResource(R.string.api_key_missing_title) else "出错了",
                    color = XinyiColors.Ink,
                )
            },
            text = {
                Text(text = state.errorMessage.orEmpty(), color = XinyiColors.InkMuted)
            },
            confirmButton = {
                if (state.showApiKeyPrompt) {
                    TextButton(onClick = {
                        vm.dismissError()
                        onOpenApiKeys()
                    }) { Text(stringResource(R.string.action_goto_settings), color = XinyiColors.Glow) }
                } else {
                    TextButton(onClick = vm::dismissError) { Text("好", color = XinyiColors.Glow) }
                }
            },
            dismissButton = {
                if (state.showApiKeyPrompt) {
                    TextButton(onClick = vm::dismissError) { Text("稍后", color = XinyiColors.InkDim) }
                }
            },
            containerColor = XinyiColors.Amber,
        )
    }
}

@Composable
private fun ProviderModelRow(
    state: ChatUiState,
    onProviderChange: (ProviderId) -> Unit,
    onModelChange: (String) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        DropdownPicker(
            label = state.selectedProvider.displayName,
            icon = Icons.Default.AutoAwesome,
            options = state.availableProviders.map { it.displayName to it.name },
            onSelected = { name -> onProviderChange(ProviderId.valueOf(name)) },
            modifier = Modifier.weight(1f),
        )
        DropdownPicker(
            label = state.availableModels.firstOrNull { it.id == state.selectedModelId }?.displayName
                ?: state.selectedModelId
                ?: "模型",
            icon = Icons.Default.Bolt,
            options = state.availableModels.map { it.displayName to it.id },
            onSelected = onModelChange,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun DropdownPicker(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    options: List<Pair<String, String>>,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        AssistChip(
            onClick = { expanded = true },
            label = { Text(label, maxLines = 1) },
            leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp)) },
            trailingIcon = { Icon(Icons.Default.UnfoldMore, contentDescription = null, modifier = Modifier.size(18.dp)) },
            colors = AssistChipDefaults.assistChipColors(
                containerColor = XinyiColors.Charcoal.copy(alpha = 0.6f),
                labelColor = XinyiColors.Ink,
                leadingIconContentColor = XinyiColors.Glow,
                trailingIconContentColor = XinyiColors.InkMuted,
            ),
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { (display, value) ->
                DropdownMenuItem(
                    text = { Text(display) },
                    onClick = {
                        expanded = false
                        onSelected(value)
                    },
                )
            }
        }
    }
}

@Composable
private fun EmptyHint() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            Icons.Default.AutoAwesome,
            contentDescription = null,
            tint = XinyiColors.Glow.copy(alpha = 0.7f),
            modifier = Modifier.size(56.dp),
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.chat_empty_hint),
            style = MaterialTheme.typography.titleMedium,
            color = XinyiColors.Ink,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "未配置 Key 也可用「演示提供商」体验完整对话流。\n配置真实 Key 后即可切换到 OpenAI / 通义 / Claude 等。",
            style = MaterialTheme.typography.bodySmall,
            color = XinyiColors.InkMuted,
        )
    }
}

@Composable
private fun MessageBubble(message: UiMessage) {
    val isUser = message.role == ChatMessage.Role.USER
    val bubbleBrush: Brush = if (isUser) XinyiColors.FlamePrimaryGradient
    else Brush.linearGradient(listOf(XinyiColors.Charcoal, XinyiColors.Amber))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
    ) {
        if (!isUser) AvatarDot(isUser = false)
        Spacer(Modifier.width(6.dp))
        Box(
            modifier = Modifier
                .widthIn(max = 320.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(bubbleBrush)
                .padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
            Text(
                text = message.text.ifEmpty { "…" },
                color = if (isUser) XinyiColors.DeepNight else XinyiColors.Ink,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        if (isUser) {
            Spacer(Modifier.width(6.dp))
            AvatarDot(isUser = true)
        }
    }
}

@Composable
private fun AvatarDot(isUser: Boolean) {
    Surface(
        shape = androidx.compose.foundation.shape.CircleShape,
        color = if (isUser) XinyiColors.Flame else XinyiColors.Charcoal,
        modifier = Modifier.size(28.dp),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Icon(
                imageVector = if (isUser) Icons.Default.Person else Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = if (isUser) XinyiColors.DeepNight else XinyiColors.Glow,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun Composer(
    draft: String,
    isStreaming: Boolean,
    onDraftChange: (String) -> Unit,
    onSend: () -> Unit,
    onStop: () -> Unit,
) {
    Surface(
        color = XinyiColors.Amber.copy(alpha = 0.7f),
        tonalElevation = 0.dp,
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = onDraftChange,
                modifier = Modifier.weight(1f),
                placeholder = { Text(stringResource(R.string.chat_input_hint), color = XinyiColors.InkDim) },
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = XinyiColors.Ink,
                    unfocusedTextColor = XinyiColors.Ink,
                    focusedContainerColor = XinyiColors.Charcoal.copy(alpha = 0.5f),
                    unfocusedContainerColor = XinyiColors.Charcoal.copy(alpha = 0.5f),
                    focusedBorderColor = XinyiColors.Glow.copy(alpha = 0.4f),
                    unfocusedBorderColor = XinyiColors.WarmGray.copy(alpha = 0.3f),
                    cursorColor = XinyiColors.Glow,
                ),
                maxLines = 5,
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = androidx.compose.foundation.text.KeyboardActions(onSend = { onSend() }),
            )
            Spacer(Modifier.width(8.dp))
            val sendable by remember(draft, isStreaming) {
                derivedStateOf { draft.isNotBlank() && !isStreaming }
            }
            Surface(
                shape = androidx.compose.foundation.shape.CircleShape,
                color = if (isStreaming) XinyiColors.Error else if (sendable) XinyiColors.Flame else XinyiColors.WarmGray,
                modifier = Modifier.size(44.dp),
            ) {
                IconButton(
                    onClick = { if (isStreaming) onStop() else onSend() },
                    enabled = isStreaming || sendable,
                ) {
                    Icon(
                        imageVector = if (isStreaming) Icons.Default.Stop else Icons.AutoMirrored.Filled.Send,
                        contentDescription = stringResource(R.string.chat_send),
                        tint = XinyiColors.DeepNight,
                    )
                }
            }
        }
    }
}


