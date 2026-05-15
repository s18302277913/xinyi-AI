package com.xinyi.ai.data.ai.chat

import com.xinyi.ai.core.ai.ChatModelInfo
import com.xinyi.ai.core.ai.ChatProvider
import com.xinyi.ai.core.ai.ChatRequest
import com.xinyi.ai.core.ai.ChatStreamChunk
import com.xinyi.ai.core.ai.ProviderId
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 离线演示用 Chat Provider：无需任何 API Key 即可走通整条 UI / 流式输出链路。
 *
 * 内部基于用户输入做简单回声 + 风格化打字机回放，保证产品体验闭环可被测试，
 * 也方便上线后给新用户"零配置即体验"。
 */
@Singleton
class MockChatProvider @Inject constructor() : ChatProvider {

    override val providerId: ProviderId = ProviderId.MOCK

    override suspend fun listModels(): List<ChatModelInfo> = listOf(
        ChatModelInfo(
            id = "xinyi-mock-warm",
            displayName = "炘沂 · 流火（演示模型）",
            contextWindow = 8192,
            supportsVision = false,
            supportsTools = false,
        ),
    )

    override fun streamCompletion(request: ChatRequest): Flow<ChatStreamChunk> = flow {
        val last = request.messages.lastOrNull { it.role == com.xinyi.ai.core.ai.ChatMessage.Role.USER }?.content
            ?: "你好"
        val reply = buildString {
            append("【炘沂流火回应】\n\n")
            append("我已收到你的输入：「")
            append(last.take(80))
            if (last.length > 80) append("…")
            append("」\n\n")
            append("当前为本地演示模型，未调用真实云端 AI。要启用真实推理，请前往\n")
            append("「设置 → API 密钥管理」配置你的 OpenAI / 通义千问 / 文心一言 / DeepSeek 等 Key。\n\n")
            append("配置后可在对话顶部模型选择器切换至对应厂商。")
        }
        // 模拟打字机流式输出
        val tokens = reply.chunked(4)
        for (chunk in tokens) {
            emit(ChatStreamChunk(deltaText = chunk))
            delay(35)
        }
        emit(ChatStreamChunk(deltaText = "", finishReason = "stop"))
    }
}
