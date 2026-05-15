package com.xinyi.ai.core.ai

import kotlinx.coroutines.flow.Flow

/**
 * 对话型 AI 提供商的统一接口。
 *
 * 各厂商（OpenAI / 通义 / 文心 / DeepSeek / Claude ...）实现该接口后，
 * `ChatViewModel` 调用上层 `ChatService` 即可在不感知厂商差异的情况下切换。
 */
interface ChatProvider {

    val providerId: ProviderId

    /**
     * 列出该厂商支持的对话模型 ID。可在设置中让用户选择。
     */
    suspend fun listModels(): List<ChatModelInfo>

    /**
     * 以流式（SSE / chunked）方式发起对话。
     *
     * 实现要点：
     *   - 应优先返回流式分片，最后一片 `finishReason != null`
     *   - 网络层异常请封装为 `AiError`，避免直接抛出 IOException 导致 UI 处理散乱
     */
    fun streamCompletion(request: ChatRequest): Flow<ChatStreamChunk>
}

data class ChatModelInfo(
    val id: String,
    val displayName: String,
    val contextWindow: Int,
    val supportsVision: Boolean = false,
    val supportsTools: Boolean = false,
)

data class ChatRequest(
    val modelId: String,
    val messages: List<ChatMessage>,
    val temperature: Double = 0.7,
    val topP: Double = 1.0,
    val maxTokens: Int? = null,
    val systemPrompt: String? = null,
)

data class ChatMessage(
    val role: Role,
    val content: String,
    val imageUrls: List<String> = emptyList(),
) {
    enum class Role { SYSTEM, USER, ASSISTANT }
}

data class ChatStreamChunk(
    val deltaText: String,
    val finishReason: String? = null,
    val tokenUsage: TokenUsage? = null,
)

data class TokenUsage(
    val promptTokens: Int,
    val completionTokens: Int,
    val totalTokens: Int,
)
