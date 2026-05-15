package com.xinyi.ai.core.ai

/**
 * 一个 AI 提供商可能拥有的能力枚举。
 *
 * 同一家厂商可以同时支持多种能力（例如 OpenAI 同时有 CHAT 和 IMAGE_GENERATION）。
 * 在统一注册表中，一个 `ProviderId` 仅指代"厂商 + 能力"的组合，便于路由调用。
 */
enum class AiCapability {
    CHAT,                  // 对话 / 文本生成
    IMAGE_GENERATION,      // 文生图
    IMAGE_EDIT,            // 图生图 / 编辑
    IMAGE_UPSCALE,         // 高清放大
    IMAGE_RECOGNITION,     // 图像识别（OCR、物体识别）
    VIDEO_GENERATION,      // 文生视频
    VIDEO_EDIT,            // 视频处理
    TEXT_TO_SPEECH,        // 文本转语音
    SPEECH_TO_TEXT,        // 语音转文字
    VOICE_CONVERSION,      // 变声
    EMBEDDING,             // 向量嵌入
    DOCUMENT_PARSE,        // 文档解析（PDF / Word / Excel / 图片）
    TRANSLATION,           // 翻译
}
