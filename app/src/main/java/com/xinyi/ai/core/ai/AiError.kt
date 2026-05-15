package com.xinyi.ai.core.ai

/**
 * 统一封装 AI 调用过程中的可恢复错误，便于 UI 层根据类型给出友好提示。
 */
sealed class AiError(message: String, cause: Throwable? = null) : RuntimeException(message, cause) {
    class MissingApiKey(val provider: ProviderId) :
        AiError("尚未配置 ${provider.displayName} 的 API Key")

    class InvalidApiKey(val provider: ProviderId) :
        AiError("${provider.displayName} 的 API Key 无效或已过期")

    class RateLimited(val provider: ProviderId, val retryAfterSec: Int? = null) :
        AiError("${provider.displayName} 接口已限流，请稍后再试")

    class QuotaExceeded(val provider: ProviderId) :
        AiError("${provider.displayName} 当前账户额度不足")

    class Network(cause: Throwable) :
        AiError("网络连接失败：${cause.message}", cause)

    class Upstream(val provider: ProviderId, val httpStatus: Int, val body: String) :
        AiError("${provider.displayName} 返回错误 ($httpStatus)：${body.take(200)}")

    class UnsupportedOperation(msg: String) : AiError(msg)

    class Unknown(cause: Throwable) :
        AiError("未知错误：${cause.message}", cause)
}
