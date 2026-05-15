package com.xinyi.ai.di

import com.xinyi.ai.core.ai.ChatProvider
import com.xinyi.ai.core.ai.ImageProvider
import com.xinyi.ai.core.ai.ProviderId
import com.xinyi.ai.data.ai.chat.MockChatProvider
import com.xinyi.ai.data.ai.chat.OpenAiChatProvider
import com.xinyi.ai.data.ai.image.MockImageProvider
import com.xinyi.ai.data.ai.image.StabilityImageProvider
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoMap
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

/**
 * 全应用单例模块：网络栈 / 序列化 / 多 binding 注册的 AI 提供商。
 *
 * 新增厂商时：
 *  1. 写好 `XxxChatProvider : ChatProvider` 实现；
 *  2. 在下方 `@Binds @IntoMap` 增加一行——即可被 `ProviderRegistry` 自动发现并参与路由。
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class AiProviderBindings {

    // ---- Chat ----
    @Binds @IntoMap @ProviderIdKey(ProviderId.MOCK) @Singleton
    abstract fun bindMockChat(impl: MockChatProvider): ChatProvider

    @Binds @IntoMap @ProviderIdKey(ProviderId.OPENAI) @Singleton
    abstract fun bindOpenAiChat(impl: OpenAiChatProvider): ChatProvider

    // ---- Image ----
    @Binds @IntoMap @ImageProviderIdKey(ProviderId.MOCK) @Singleton
    abstract fun bindMockImage(impl: MockImageProvider): ImageProvider

    @Binds @IntoMap @ImageProviderIdKey(ProviderId.STABLE_DIFFUSION) @Singleton
    abstract fun bindStabilityImage(impl: StabilityImageProvider): ImageProvider
}

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides @Singleton
    fun provideHttpClient(): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.NONE }
        return OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(120, TimeUnit.SECONDS)  // 流式 / 长任务
            .writeTimeout(60, TimeUnit.SECONDS)
            .callTimeout(0, TimeUnit.MILLISECONDS) // 流式无总超时
            .retryOnConnectionFailure(true)
            .build()
    }

    @Provides @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        encodeDefaults = false
        isLenient = true
    }
}
