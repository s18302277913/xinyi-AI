package com.xinyi.ai.feature.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xinyi.ai.core.ai.AiError
import com.xinyi.ai.core.ai.ChatMessage
import com.xinyi.ai.core.ai.ChatRequest
import com.xinyi.ai.core.ai.ChatStreamChunk
import com.xinyi.ai.core.ai.ProviderId
import com.xinyi.ai.core.ai.ProviderRegistry
import com.xinyi.ai.core.storage.SecureKeyStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val registry: ProviderRegistry,
    private val keyStore: SecureKeyStore,
) : ViewModel() {

    private val _state = MutableStateFlow(ChatUiState())
    val state: StateFlow<ChatUiState> = _state.asStateFlow()

    private var streamJob: Job? = null

    init {
        // 默认厂商：若用户已配置 OpenAI Key 则用 OpenAI；否则用 Mock 演示。
        val initialProvider =
            if (keyStore.hasKey(ProviderId.OPENAI)) ProviderId.OPENAI else ProviderId.MOCK
        val availableProviders = registry.chatProviderIds()
        _state.value = _state.value.copy(
            selectedProvider = initialProvider,
            availableProviders = availableProviders,
        )
        loadModels(initialProvider)
    }

    fun selectProvider(provider: ProviderId) {
        if (provider == _state.value.selectedProvider) return
        _state.value = _state.value.copy(selectedProvider = provider, availableModels = emptyList(), selectedModelId = null)
        loadModels(provider)
    }

    fun selectModel(modelId: String) {
        _state.value = _state.value.copy(selectedModelId = modelId)
    }

    fun updateDraft(text: String) {
        _state.value = _state.value.copy(draft = text)
    }

    fun clear() {
        streamJob?.cancel()
        _state.value = _state.value.copy(messages = emptyList(), errorMessage = null, isStreaming = false)
    }

    fun send() {
        val current = _state.value
        val text = current.draft.trim()
        if (text.isEmpty() || current.isStreaming) return
        val provider = registry.chatProvider(current.selectedProvider) ?: return
        val modelId = current.selectedModelId ?: return

        val userMsg = UiMessage(role = ChatMessage.Role.USER, text = text)
        val assistantMsg = UiMessage(role = ChatMessage.Role.ASSISTANT, text = "")
        val newMessages = current.messages + userMsg + assistantMsg
        _state.value = current.copy(
            messages = newMessages,
            draft = "",
            isStreaming = true,
            errorMessage = null,
        )

        val request = ChatRequest(
            modelId = modelId,
            messages = newMessages.dropLast(1).map { ChatMessage(role = it.role, content = it.text) },
            systemPrompt = "你是炘沂——一款流火融通、温暖而有锋芒的 AI 助手。回答精炼、富有人情味。",
        )

        streamJob = viewModelScope.launch {
            provider.streamCompletion(request)
                .catch { e -> handleError(e) }
                .onEach { chunk -> appendChunk(chunk) }
                .collect { /* nothing */ }
            _state.value = _state.value.copy(isStreaming = false)
        }
    }

    fun stopStreaming() {
        streamJob?.cancel()
        _state.value = _state.value.copy(isStreaming = false)
    }

    private fun appendChunk(chunk: ChatStreamChunk) {
        val current = _state.value
        val last = current.messages.lastOrNull() ?: return
        if (last.role != ChatMessage.Role.ASSISTANT) return
        val updated = last.copy(text = last.text + chunk.deltaText)
        _state.value = current.copy(messages = current.messages.dropLast(1) + updated)
    }

    private fun handleError(e: Throwable) {
        val msg = (e as? AiError)?.message ?: ("出错了：" + (e.message ?: e.javaClass.simpleName))
        val showApiKeyPrompt = e is AiError.MissingApiKey || e is AiError.InvalidApiKey
        _state.value = _state.value.copy(
            isStreaming = false,
            errorMessage = msg,
            showApiKeyPrompt = showApiKeyPrompt,
        )
    }

    fun dismissError() {
        _state.value = _state.value.copy(errorMessage = null, showApiKeyPrompt = false)
    }

    private fun loadModels(provider: ProviderId) {
        viewModelScope.launch {
            runCatching { registry.chatProvider(provider)?.listModels().orEmpty() }
                .onSuccess { models ->
                    _state.value = _state.value.copy(
                        availableModels = models,
                        selectedModelId = models.firstOrNull()?.id,
                    )
                }
                .onFailure { e -> handleError(e) }
        }
    }
}

data class UiMessage(
    val role: ChatMessage.Role,
    val text: String,
)

data class ChatUiState(
    val messages: List<UiMessage> = emptyList(),
    val draft: String = "",
    val isStreaming: Boolean = false,
    val errorMessage: String? = null,
    val showApiKeyPrompt: Boolean = false,
    val selectedProvider: ProviderId = ProviderId.MOCK,
    val availableProviders: List<ProviderId> = emptyList(),
    val selectedModelId: String? = null,
    val availableModels: List<com.xinyi.ai.core.ai.ChatModelInfo> = emptyList(),
)
