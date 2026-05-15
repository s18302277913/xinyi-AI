package com.xinyi.ai.core.ai

import javax.inject.Inject
import javax.inject.Singleton

/**
 * AI 提供商注册表。负责根据 (capability, providerId) 路由到具体实现，
 * 同时报告每个 (capability) 下当前已配置（持有 Key）和可演示（Mock）的厂商。
 *
 * 注册方式：在 `AppModule` 中通过 `@Provides` 把各 `*Provider` 实现注入此处。
 */
@Singleton
class ProviderRegistry @Inject constructor(
    private val chatProviders: Map<ProviderId, @JvmSuppressWildcards ChatProvider>,
    private val imageProviders: Map<ProviderId, @JvmSuppressWildcards ImageProvider>,
) {
    fun chatProvider(id: ProviderId): ChatProvider? = chatProviders[id]
    fun imageProvider(id: ProviderId): ImageProvider? = imageProviders[id]

    fun chatProviderIds(): List<ProviderId> = chatProviders.keys.sortedBy { it.displayName }
    fun imageProviderIds(): List<ProviderId> = imageProviders.keys.sortedBy { it.displayName }

    fun providersFor(capability: AiCapability): List<ProviderId> = when (capability) {
        AiCapability.CHAT -> chatProviderIds()
        AiCapability.IMAGE_GENERATION,
        AiCapability.IMAGE_EDIT,
        AiCapability.IMAGE_UPSCALE -> imageProviderIds()
        else -> emptyList() // 后续接入新能力时填充
    }
}
