package com.xinyi.ai.di

import com.xinyi.ai.core.ai.ProviderId
import dagger.MapKey

/** Multibinding 用 MapKey：把 ChatProvider 实现按 ProviderId 索引。 */
@MapKey
annotation class ProviderIdKey(val value: ProviderId)

/** Multibinding 用 MapKey：把 ImageProvider 实现按 ProviderId 索引。 */
@MapKey
annotation class ImageProviderIdKey(val value: ProviderId)
