package com.xinyi.ai.data.ai.image

import com.xinyi.ai.core.ai.GeneratedImage
import com.xinyi.ai.core.ai.ImageGenerationRequest
import com.xinyi.ai.core.ai.ImageGenerationResult
import com.xinyi.ai.core.ai.ImageModelInfo
import com.xinyi.ai.core.ai.ImageProvider
import com.xinyi.ai.core.ai.ProviderId
import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 离线演示用 Image Provider：返回一组占位 SVG dataURI 作为生成结果，
 * 让无 Key 用户也能看到端到端流程（输入 → 进度 → 结果展示 → 保存/分享）。
 */
@Singleton
class MockImageProvider @Inject constructor() : ImageProvider {

    override val providerId: ProviderId = ProviderId.MOCK

    override suspend fun listModels(): List<ImageModelInfo> = listOf(
        ImageModelInfo(
            id = "xinyi-mock-image",
            displayName = "炘沂 · 流火（演示生图）",
            maxResolution = "1024x1024",
            supportedAspectRatios = listOf("1:1", "3:4", "4:3", "9:16", "16:9"),
        ),
    )

    override suspend fun generate(request: ImageGenerationRequest): ImageGenerationResult {
        delay(900) // 模拟推理耗时
        val (w, h) = parseRatio(request.aspectRatio)
        val images = (0 until request.count.coerceIn(1, 4)).map { idx ->
            GeneratedImage(
                base64 = placeholderSvgBase64(
                    width = w,
                    height = h,
                    title = "炘沂演示图 #${idx + 1}",
                    prompt = request.prompt,
                ),
                width = w,
                height = h,
            )
        }
        return ImageGenerationResult(images = images, seed = request.seed ?: System.currentTimeMillis())
    }

    private fun parseRatio(ratio: String): Pair<Int, Int> = when (ratio) {
        "1:1" -> 1024 to 1024
        "3:4" -> 768 to 1024
        "4:3" -> 1024 to 768
        "9:16" -> 576 to 1024
        "16:9" -> 1024 to 576
        else -> 1024 to 1024
    }

    private fun placeholderSvgBase64(width: Int, height: Int, title: String, prompt: String): String {
        val svg = """
            <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 $width $height" width="$width" height="$height">
              <defs>
                <linearGradient id="g" x1="0" y1="0" x2="1" y2="1">
                  <stop offset="0%" stop-color="#FF6A3D"/>
                  <stop offset="100%" stop-color="#FFB259"/>
                </linearGradient>
              </defs>
              <rect width="100%" height="100%" fill="url(#g)"/>
              <text x="50%" y="44%" font-size="${minOf(width, height) / 14}" fill="#1A0E08" text-anchor="middle" font-family="sans-serif" font-weight="bold">$title</text>
              <text x="50%" y="58%" font-size="${minOf(width, height) / 28}" fill="#2A1810" text-anchor="middle" font-family="sans-serif">${prompt.take(40).replace("<", "&lt;").replace(">", "&gt;")}</text>
            </svg>
        """.trimIndent()
        val b64 = android.util.Base64.encodeToString(svg.toByteArray(), android.util.Base64.NO_WRAP)
        return "data:image/svg+xml;base64,$b64"
    }
}
