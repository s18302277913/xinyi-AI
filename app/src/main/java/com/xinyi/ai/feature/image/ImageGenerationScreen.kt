package com.xinyi.ai.feature.image

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.xinyi.ai.R
import com.xinyi.ai.core.ai.ProviderId
import com.xinyi.ai.core.designsystem.XinyiColors
import com.xinyi.ai.core.designsystem.components.XinyiCard
import com.xinyi.ai.core.designsystem.components.XinyiTopBar

@Composable
fun ImageGenerationScreen(
    onBack: () -> Unit,
    onOpenApiKeys: () -> Unit,
    vm: ImageGenerationViewModel = hiltViewModel(),
) {
    val state by vm.state.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = Color.Transparent,
        topBar = { XinyiTopBar(title = "文生图", subtitle = "流火绘心", onNavigateBack = onBack) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item { ProviderModelPickers(state, vm::selectProvider, vm::selectModel) }
            item { PromptCard(state, vm::updatePrompt, vm::updateNegative, vm::updateStyle) }
            item { ParamsCard(state, vm::updateRatio, vm::updateCount) }
            item {
                Button(
                    onClick = vm::generate,
                    enabled = !state.isGenerating && state.prompt.isNotBlank() && state.selectedModelId != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = XinyiColors.Flame,
                        contentColor = XinyiColors.DeepNight,
                        disabledContainerColor = XinyiColors.WarmGray.copy(alpha = 0.5f),
                    ),
                ) {
                    if (state.isGenerating) {
                        CircularProgressIndicator(
                            color = XinyiColors.DeepNight,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(Modifier.width(10.dp))
                        Text("流火凝形中…")
                    } else {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.image_generate))
                    }
                }
            }
            if (state.generatedImages.isNotEmpty()) {
                item { ResultGrid(state) }
            }
        }
    }

    if (state.errorMessage != null) {
        AlertDialog(
            onDismissRequest = vm::dismissError,
            containerColor = XinyiColors.Amber,
            title = {
                Text(
                    text = if (state.showApiKeyPrompt) stringResource(R.string.api_key_missing_title) else "出错了",
                    color = XinyiColors.Ink,
                )
            },
            text = { Text(state.errorMessage.orEmpty(), color = XinyiColors.InkMuted) },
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
        )
    }
}

@Composable
private fun ProviderModelPickers(
    state: ImageGenUiState,
    onProviderChange: (ProviderId) -> Unit,
    onModelChange: (String) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        DropdownPicker(
            label = state.selectedProvider.displayName,
            icon = Icons.Default.AutoAwesome,
            options = state.availableProviders.map { it.displayName to it.name },
            onSelected = { onProviderChange(ProviderId.valueOf(it)) },
            modifier = Modifier.weight(1f),
        )
        DropdownPicker(
            label = state.availableModels.firstOrNull { it.id == state.selectedModelId }?.displayName
                ?: state.selectedModelId.orEmpty(),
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
                DropdownMenuItem(text = { Text(display) }, onClick = { expanded = false; onSelected(value) })
            }
        }
    }
}

@Composable
private fun PromptCard(
    state: ImageGenUiState,
    onPromptChange: (String) -> Unit,
    onNegativeChange: (String) -> Unit,
    onStyleChange: (String) -> Unit,
) {
    XinyiCard(modifier = Modifier.fillMaxWidth()) {
        Column {
            Text("描述画面", style = MaterialTheme.typography.titleMedium, color = XinyiColors.Ink)
            Spacer(Modifier.height(8.dp))
            FieldOutlined(
                value = state.prompt,
                onValueChange = onPromptChange,
                placeholder = stringResource(R.string.image_prompt_hint),
                minLines = 3,
                maxLines = 6,
            )
            Spacer(Modifier.height(10.dp))
            Text("负向提示词（可选）", style = MaterialTheme.typography.labelMedium, color = XinyiColors.InkMuted)
            Spacer(Modifier.height(4.dp))
            FieldOutlined(
                value = state.negativePrompt,
                onValueChange = onNegativeChange,
                placeholder = "不希望出现的元素：低清、变形…",
                minLines = 1,
                maxLines = 3,
            )
            Spacer(Modifier.height(10.dp))
            Text("${stringResource(R.string.image_style)}（可选）", style = MaterialTheme.typography.labelMedium, color = XinyiColors.InkMuted)
            Spacer(Modifier.height(4.dp))
            Row(modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("写实", "国风", "二次元", "赛博朋克", "油画", "水墨", "极简扁平", "复古胶片", "梦核").forEach { s ->
                    FilterChip(
                        selected = state.style == s,
                        onClick = { onStyleChange(if (state.style == s) "" else s) },
                        label = { Text(s) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = XinyiColors.Flame.copy(alpha = 0.9f),
                            selectedLabelColor = XinyiColors.DeepNight,
                            containerColor = XinyiColors.Charcoal.copy(alpha = 0.6f),
                            labelColor = XinyiColors.InkMuted,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun FieldOutlined(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    minLines: Int = 1,
    maxLines: Int = 1,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text(placeholder, color = XinyiColors.InkDim) },
        shape = RoundedCornerShape(14.dp),
        minLines = minLines,
        maxLines = maxLines,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = XinyiColors.Ink,
            unfocusedTextColor = XinyiColors.Ink,
            focusedContainerColor = XinyiColors.Charcoal.copy(alpha = 0.55f),
            unfocusedContainerColor = XinyiColors.Charcoal.copy(alpha = 0.55f),
            focusedBorderColor = XinyiColors.Glow.copy(alpha = 0.4f),
            unfocusedBorderColor = XinyiColors.WarmGray.copy(alpha = 0.3f),
            cursorColor = XinyiColors.Glow,
        ),
    )
}

@Composable
private fun ParamsCard(state: ImageGenUiState, onRatio: (String) -> Unit, onCount: (Int) -> Unit) {
    XinyiCard(modifier = Modifier.fillMaxWidth()) {
        Column {
            Text(stringResource(R.string.image_size), style = MaterialTheme.typography.titleMedium, color = XinyiColors.Ink)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("1:1", "3:4", "4:3", "9:16", "16:9").forEach { r ->
                    FilterChip(
                        selected = state.aspectRatio == r,
                        onClick = { onRatio(r) },
                        label = { Text(r) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = XinyiColors.Flame.copy(alpha = 0.9f),
                            selectedLabelColor = XinyiColors.DeepNight,
                            containerColor = XinyiColors.Charcoal.copy(alpha = 0.6f),
                            labelColor = XinyiColors.InkMuted,
                        ),
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(stringResource(R.string.image_count), style = MaterialTheme.typography.titleMedium, color = XinyiColors.Ink)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                (1..4).forEach { n ->
                    FilterChip(
                        selected = state.count == n,
                        onClick = { onCount(n) },
                        label = { Text("$n 张") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = XinyiColors.Flame.copy(alpha = 0.9f),
                            selectedLabelColor = XinyiColors.DeepNight,
                            containerColor = XinyiColors.Charcoal.copy(alpha = 0.6f),
                            labelColor = XinyiColors.InkMuted,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun ResultGrid(state: ImageGenUiState) {
    Column {
        Text(
            text = "生成结果",
            style = MaterialTheme.typography.titleMedium,
            color = XinyiColors.Ink,
            modifier = Modifier.padding(bottom = 8.dp),
        )
        val rows = state.generatedImages.chunked(2)
        for (row in rows) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                for (img in row) {
                    val data = img.url ?: img.base64
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(img.width.toFloat() / img.height.toFloat().coerceAtLeast(1f)),
                        shape = RoundedCornerShape(14.dp),
                        color = XinyiColors.Charcoal,
                    ) {
                        AsyncImage(
                            model = ImageRequest.Builder(androidx.compose.ui.platform.LocalContext.current)
                                .data(data)
                                .decoderFactory(coil.decode.SvgDecoder.Factory())
                                .build(),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
                // Fill row if odd count
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}
