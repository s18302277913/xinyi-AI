package com.xinyi.ai.core.ai

/**
 * 图像生成 / 编辑提供商统一接口。
 */
interface ImageProvider {

    val providerId: ProviderId

    suspend fun listModels(): List<ImageModelInfo>

    /**
     * 文字生成图片。返回 1..N 张图片，可能是 URL 或 base64 dataURI。
     */
    suspend fun generate(request: ImageGenerationRequest): ImageGenerationResult

    /**
     * 上传一张原图后进行风格转换、画质重塑等。
     * 不支持的厂商可抛 `AiError.UnsupportedOperation`。
     */
    suspend fun edit(request: ImageEditRequest): ImageGenerationResult {
        throw AiError.UnsupportedOperation("${providerId.displayName} 暂不支持图生图")
    }
}

data class ImageModelInfo(
    val id: String,
    val displayName: String,
    val maxResolution: String,
    val supportedAspectRatios: List<String>,
)

data class ImageGenerationRequest(
    val modelId: String,
    val prompt: String,
    val negativePrompt: String? = null,
    val style: String? = null,
    val aspectRatio: String = "1:1",
    val count: Int = 1,
    val seed: Long? = null,
    val steps: Int? = null,
    val cfgScale: Double? = null,
)

data class ImageEditRequest(
    val modelId: String,
    val sourceImage: ByteArray,
    val prompt: String,
    val maskImage: ByteArray? = null,
    val strength: Double = 0.75,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is ImageEditRequest) return false
        return modelId == other.modelId &&
            sourceImage.contentEquals(other.sourceImage) &&
            prompt == other.prompt &&
            ((maskImage == null && other.maskImage == null) ||
                (maskImage != null && other.maskImage != null && maskImage.contentEquals(other.maskImage))) &&
            strength == other.strength
    }

    override fun hashCode(): Int {
        var result = modelId.hashCode()
        result = 31 * result + sourceImage.contentHashCode()
        result = 31 * result + prompt.hashCode()
        result = 31 * result + (maskImage?.contentHashCode() ?: 0)
        result = 31 * result + strength.hashCode()
        return result
    }
}

data class ImageGenerationResult(
    val images: List<GeneratedImage>,
    val seed: Long? = null,
)

data class GeneratedImage(
    val url: String? = null,
    val base64: String? = null,
    val width: Int,
    val height: Int,
)
