package com.xinyi.ai.data.ai.chat

import com.xinyi.ai.core.ai.AiError
import com.xinyi.ai.core.ai.ChatMessage
import com.xinyi.ai.core.ai.ChatModelInfo
import com.xinyi.ai.core.ai.ChatProvider
import com.xinyi.ai.core.ai.ChatRequest
import com.xinyi.ai.core.ai.ChatStreamChunk
import com.xinyi.ai.core.ai.ProviderId
import com.xinyi.ai.core.storage.SecureKeyStore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.sse.EventSource
import okhttp3.sse.EventSourceListener
import okhttp3.sse.EventSources
import javax.inject.Inject
import javax.inject.Singleton

/**
 * OpenAI Chat Completions (兼容路径 /v1/chat/completions, stream=true)。
 *
 * 关键点：
 *  - 使用 OkHttp SSE 直读流式 chunk，免引入额外 SSE 库。
 *  - 错误码做 401/429/5xx 分流，转为 `AiError.*` 上抛。
 *  - Base URL 可改为兼容 OpenAI 接口的国内厂商（如 DeepSeek、Moonshot、智谱），
 *    只需替换 `BASE_URL` 并使用对应模型 ID，即可复用本实现。
 *  - **当前为骨架实现**：未做工具调用 / Vision / 函数调用，留待后续按需要扩展。
 */
@Singleton
class OpenAiChatProvider @Inject constructor(
    private val keyStore: SecureKeyStore,
    private val httpClient: OkHttpClient,
    private val json: Json,
) : ChatProvider {

    override val providerId: ProviderId = ProviderId.OPENAI

    override suspend fun listModels(): List<ChatModelInfo> = listOf(
        ChatModelInfo("gpt-4o-mini", "GPT-4o mini", 128_000, supportsVision = true, supportsTools = true),
        ChatModelInfo("gpt-4o", "GPT-4o", 128_000, supportsVision = true, supportsTools = true),
        ChatModelInfo("gpt-4.1", "GPT-4.1", 1_000_000, supportsVision = true, supportsTools = true),
        ChatModelInfo("gpt-3.5-turbo", "GPT-3.5 Turbo", 16_385),
    )

    override fun streamCompletion(request: ChatRequest): Flow<ChatStreamChunk> = callbackFlow {
        val apiKey = keyStore.getKey(ProviderId.OPENAI)
            ?: throw AiError.MissingApiKey(ProviderId.OPENAI)

        val payload = OpenAiChatRequest(
            model = request.modelId,
            messages = buildList {
                request.systemPrompt?.let { add(OpenAiMessage("system", it)) }
                request.messages.forEach { m ->
                    add(
                        OpenAiMessage(
                            role = when (m.role) {
                                ChatMessage.Role.SYSTEM -> "system"
                                ChatMessage.Role.USER -> "user"
                                ChatMessage.Role.ASSISTANT -> "assistant"
                            },
                            content = m.content,
                        ),
                    )
                }
            },
            temperature = request.temperature,
            topP = request.topP,
            maxTokens = request.maxTokens,
            stream = true,
        )
        val body = json.encodeToString(OpenAiChatRequest.serializer(), payload)
            .toRequestBody("application/json".toMediaType())

        val httpRequest = Request.Builder()
            .url("$BASE_URL/v1/chat/completions")
            .addHeader("Authorization", "Bearer $apiKey")
            .post(body)
            .build()

        val listener = object : EventSourceListener() {
            override fun onEvent(eventSource: EventSource, id: String?, type: String?, data: String) {
                if (data == "[DONE]") {
                    trySend(ChatStreamChunk(deltaText = "", finishReason = "stop"))
                    close()
                    return
                }
                runCatching {
                    val chunk = json.decodeFromString(OpenAiStreamChunk.serializer(), data)
                    val delta = chunk.choices.firstOrNull()?.delta?.content.orEmpty()
                    val finish = chunk.choices.firstOrNull()?.finishReason
                    if (delta.isNotEmpty() || finish != null) {
                        trySend(ChatStreamChunk(deltaText = delta, finishReason = finish))
                    }
                }
            }

            override fun onFailure(eventSource: EventSource, t: Throwable?, response: okhttp3.Response?) {
                val err: Throwable = if (response == null) {
                    AiError.Network(t ?: RuntimeException("unknown network error"))
                } else when (response.code) {
                    401 -> AiError.InvalidApiKey(ProviderId.OPENAI)
                    429 -> AiError.RateLimited(ProviderId.OPENAI)
                    else -> AiError.Upstream(ProviderId.OPENAI, response.code, response.message)
                }
                close(err)
            }
        }

        val factory = EventSources.createFactory(httpClient)
        val eventSource = factory.newEventSource(httpRequest, listener)
        awaitClose { eventSource.cancel() }
    }

    companion object {
        const val BASE_URL = "https://api.openai.com"
    }
}

@Serializable
private data class OpenAiChatRequest(
    val model: String,
    val messages: List<OpenAiMessage>,
    val temperature: Double,
    @SerialName("top_p") val topP: Double,
    @SerialName("max_tokens") val maxTokens: Int? = null,
    val stream: Boolean,
)

@Serializable
private data class OpenAiMessage(
    val role: String,
    val content: String,
)

@Serializable
private data class OpenAiStreamChunk(
    val id: String? = null,
    val choices: List<OpenAiChoice> = emptyList(),
)

@Serializable
private data class OpenAiChoice(
    val delta: OpenAiDelta = OpenAiDelta(),
    @SerialName("finish_reason") val finishReason: String? = null,
    val index: Int = 0,
)

@Serializable
private data class OpenAiDelta(
    val role: String? = null,
    val content: String? = null,
)
