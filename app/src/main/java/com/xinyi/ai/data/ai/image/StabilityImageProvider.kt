package com.xinyi.ai.data.ai.image

import com.xinyi.ai.core.ai.AiError
import com.xinyi.ai.core.ai.GeneratedImage
import com.xinyi.ai.core.ai.ImageGenerationRequest
import com.xinyi.ai.core.ai.ImageGenerationResult
import com.xinyi.ai.core.ai.ImageModelInfo
import com.xinyi.ai.core.ai.ImageProvider
import com.xinyi.ai.core.ai.ProviderId
import com.xinyi.ai.core.storage.SecureKeyStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Stability AI (Stable Diffusion v3 / SDXL) 文生图接入骨架。
 *
 * 实现说明：本骨架展示如何在不修改上层 UI / ViewModel 的前提下新增厂商。
 * 真实使用时建议根据 https://platform.stability.ai/docs 替换为最新 endpoint，
 * 并按需要扩展 ImageEdit (img2img / inpaint) 能力。
 */
@Singleton
class StabilityImageProvider @Inject constructor(
    private val keyStore: SecureKeyStore,
    private val httpClient: OkHttpClient,
    private val json: Json,
) : ImageProvider {

    override val providerId: ProviderId = ProviderId.STABLE_DIFFUSION

    override suspend fun listModels(): List<ImageModelInfo> = listOf(
        ImageModelInfo(
            id = "sd3-large",
            displayName = "Stable Diffusion 3 Large",
            maxResolution = "1024x1024",
            supportedAspectRatios = listOf("1:1", "3:4", "4:3", "9:16", "16:9", "21:9"),
        ),
        ImageModelInfo(
            id = "sdxl-1024-v1-0",
            displayName = "SDXL 1.0",
            maxResolution = "1024x1024",
            supportedAspectRatios = listOf("1:1", "3:4", "4:3", "9:16", "16:9"),
        ),
    )

    override suspend fun generate(request: ImageGenerationRequest): ImageGenerationResult = withContext(Dispatchers.IO) {
        val apiKey = keyStore.getKey(ProviderId.STABLE_DIFFUSION)
            ?: throw AiError.MissingApiKey(ProviderId.STABLE_DIFFUSION)

        val payload = StabilityRequest(
            prompt = request.prompt,
            negativePrompt = request.negativePrompt,
            aspectRatio = request.aspectRatio,
            seed = request.seed,
            model = request.modelId,
        )
        val body = json.encodeToString(StabilityRequest.serializer(), payload)
            .toRequestBody("application/json".toMediaType())

        val http = Request.Builder()
            .url("https://api.stability.ai/v2beta/stable-image/generate/sd3")
            .addHeader("Authorization", "Bearer $apiKey")
            .addHeader("Accept", "application/json")
            .post(body)
            .build()

        val resp = runCatching { httpClient.newCall(http).execute() }
            .getOrElse { throw AiError.Network(it) }

        resp.use { r ->
            val bodyStr = r.body?.string().orEmpty()
            if (!r.isSuccessful) {
                throw when (r.code) {
                    401 -> AiError.InvalidApiKey(ProviderId.STABLE_DIFFUSION)
                    429 -> AiError.RateLimited(ProviderId.STABLE_DIFFUSION)
                    else -> AiError.Upstream(ProviderId.STABLE_DIFFUSION, r.code, bodyStr)
                }
            }
            val parsed = json.decodeFromString(StabilityResponse.serializer(), bodyStr)
            val (w, h) = sizeForRatio(request.aspectRatio)
            ImageGenerationResult(
                images = listOf(
                    GeneratedImage(
                        base64 = "data:image/png;base64,${parsed.image}",
                        width = w,
                        height = h,
                    ),
                ),
                seed = parsed.seed,
            )
        }
    }

    private fun sizeForRatio(ratio: String): Pair<Int, Int> = when (ratio) {
        "1:1" -> 1024 to 1024
        "3:4" -> 768 to 1024
        "4:3" -> 1024 to 768
        "9:16" -> 576 to 1024
        "16:9" -> 1024 to 576
        "21:9" -> 1344 to 576
        else -> 1024 to 1024
    }
}

@Serializable
private data class StabilityRequest(
    val prompt: String,
    @SerialName("negative_prompt") val negativePrompt: String? = null,
    @SerialName("aspect_ratio") val aspectRatio: String = "1:1",
    val seed: Long? = null,
    val model: String,
    @SerialName("output_format") val outputFormat: String = "png",
)

@Serializable
private data class StabilityResponse(
    val image: String,
    val seed: Long? = null,
    @SerialName("finish_reason") val finishReason: String? = null,
)
