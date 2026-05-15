package com.xinyi.ai.feature.image

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xinyi.ai.core.ai.AiError
import com.xinyi.ai.core.ai.GeneratedImage
import com.xinyi.ai.core.ai.ImageGenerationRequest
import com.xinyi.ai.core.ai.ImageModelInfo
import com.xinyi.ai.core.ai.ProviderId
import com.xinyi.ai.core.ai.ProviderRegistry
import com.xinyi.ai.core.storage.SecureKeyStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ImageGenerationViewModel @Inject constructor(
    private val registry: ProviderRegistry,
    private val keyStore: SecureKeyStore,
) : ViewModel() {

    private val _state = MutableStateFlow(ImageGenUiState())
    val state: StateFlow<ImageGenUiState> = _state.asStateFlow()

    private var job: Job? = null

    init {
        val initialProvider = if (keyStore.hasKey(ProviderId.STABLE_DIFFUSION)) ProviderId.STABLE_DIFFUSION else ProviderId.MOCK
        _state.value = _state.value.copy(
            selectedProvider = initialProvider,
            availableProviders = registry.imageProviderIds(),
        )
        loadModels(initialProvider)
    }

    fun selectProvider(p: ProviderId) {
        if (p == _state.value.selectedProvider) return
        _state.value = _state.value.copy(selectedProvider = p, availableModels = emptyList(), selectedModelId = null)
        loadModels(p)
    }

    fun selectModel(id: String) { _state.value = _state.value.copy(selectedModelId = id) }
    fun updatePrompt(t: String) { _state.value = _state.value.copy(prompt = t) }
    fun updateNegative(t: String) { _state.value = _state.value.copy(negativePrompt = t) }
    fun updateRatio(r: String) { _state.value = _state.value.copy(aspectRatio = r) }
    fun updateCount(c: Int) { _state.value = _state.value.copy(count = c.coerceIn(1, 4)) }
    fun updateStyle(s: String) { _state.value = _state.value.copy(style = s) }

    fun generate() {
        val cur = _state.value
        if (cur.prompt.isBlank() || cur.isGenerating) return
        val provider = registry.imageProvider(cur.selectedProvider) ?: return
        val modelId = cur.selectedModelId ?: return
        _state.value = cur.copy(isGenerating = true, errorMessage = null, generatedImages = emptyList())
        job = viewModelScope.launch {
            runCatching {
                provider.generate(
                    ImageGenerationRequest(
                        modelId = modelId,
                        prompt = if (cur.style.isBlank()) cur.prompt else "${cur.prompt}, style: ${cur.style}",
                        negativePrompt = cur.negativePrompt.ifBlank { null },
                        aspectRatio = cur.aspectRatio,
                        count = cur.count,
                    ),
                )
            }.onSuccess { result ->
                _state.value = _state.value.copy(
                    isGenerating = false,
                    generatedImages = result.images,
                )
            }.onFailure { e ->
                val msg = (e as? AiError)?.message ?: "出错了：${e.message ?: e.javaClass.simpleName}"
                _state.value = _state.value.copy(
                    isGenerating = false,
                    errorMessage = msg,
                    showApiKeyPrompt = e is AiError.MissingApiKey || e is AiError.InvalidApiKey,
                )
            }
        }
    }

    fun cancel() {
        job?.cancel()
        _state.value = _state.value.copy(isGenerating = false)
    }

    fun dismissError() {
        _state.value = _state.value.copy(errorMessage = null, showApiKeyPrompt = false)
    }

    private fun loadModels(p: ProviderId) {
        viewModelScope.launch {
            runCatching { registry.imageProvider(p)?.listModels().orEmpty() }
                .onSuccess { models ->
                    _state.value = _state.value.copy(
                        availableModels = models,
                        selectedModelId = models.firstOrNull()?.id,
                    )
                }
        }
    }
}

data class ImageGenUiState(
    val selectedProvider: ProviderId = ProviderId.MOCK,
    val availableProviders: List<ProviderId> = emptyList(),
    val selectedModelId: String? = null,
    val availableModels: List<ImageModelInfo> = emptyList(),

    val prompt: String = "",
    val negativePrompt: String = "",
    val style: String = "",
    val aspectRatio: String = "1:1",
    val count: Int = 1,

    val isGenerating: Boolean = false,
    val generatedImages: List<GeneratedImage> = emptyList(),
    val errorMessage: String? = null,
    val showApiKeyPrompt: Boolean = false,
)
