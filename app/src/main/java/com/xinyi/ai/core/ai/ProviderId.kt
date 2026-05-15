package com.xinyi.ai.core.ai

/**
 * 厂商 ID。注意：这是"厂商"层面，能力由 `AiCapability` 单独表示。
 *
 * 在 `ProviderRegistry` 中通过 (ProviderId × AiCapability) 二维定位具体实现。
 * 新增厂商只需：
 *   1. 在这里加一个 enum 项
 *   2. 实现对应能力的 `ChatProvider` / `ImageProvider` 等接口
 *   3. 在 `ProviderRegistry` 中注册
 *   4. 在 `ApiKeysScreen` 添加该厂商的 Key 配置入口
 */
enum class ProviderId(
    val displayName: String,
    val websiteUrl: String,
    val keyHint: String,
) {
    // 文本 / 多模态大模型
    OPENAI("OpenAI", "https://platform.openai.com/", "sk-..."),
    ANTHROPIC("Anthropic Claude", "https://console.anthropic.com/", "sk-ant-..."),
    GOOGLE_GEMINI("Google Gemini", "https://ai.google.dev/", "AIza..."),
    DEEPSEEK("DeepSeek", "https://platform.deepseek.com/", "sk-..."),
    MOONSHOT("Moonshot Kimi", "https://platform.moonshot.cn/", "sk-..."),
    QWEN("阿里通义千问", "https://dashscope.console.aliyun.com/", "sk-..."),
    ERNIE("百度文心一言", "https://console.bce.baidu.com/qianfan/", "API Key|Secret"),
    DOUBAO("字节豆包", "https://www.volcengine.com/product/doubao/", "ak-..."),
    ZHIPU("智谱 ChatGLM", "https://open.bigmodel.cn/", "..."),
    XAI_GROK("xAI Grok", "https://x.ai/api", "xai-..."),

    // 图像生成
    STABLE_DIFFUSION("Stable Diffusion (Stability AI)", "https://platform.stability.ai/", "sk-..."),
    DALLE("OpenAI DALL·E", "https://platform.openai.com/", "sk-... (同 OpenAI Key)"),
    MIDJOURNEY("Midjourney (via Proxy)", "https://docs.midjourney.com/", "..."),
    QWEN_WANX("通义万相", "https://dashscope.console.aliyun.com/", "sk-..."),

    // 视频生成
    KLING("快手可灵", "https://klingai.kuaishou.com/", "..."),
    RUNWAY("Runway", "https://runwayml.com/", "..."),
    PIKA("Pika", "https://pika.art/", "..."),
    SORA("OpenAI Sora", "https://platform.openai.com/", "sk-..."),

    // 语音
    ELEVENLABS("ElevenLabs", "https://elevenlabs.io/", "..."),
    AZURE_SPEECH("Azure Speech", "https://azure.microsoft.com/products/cognitive-services/speech-services", "..."),
    XF_SPEECH("讯飞语音", "https://www.xfyun.cn/", "APPID|API Key"),

    // 演示用：内置离线 Mock，用于无 Key 时仍可走通 UI 流程
    MOCK("演示提供商（离线 Mock）", "https://github.com/", "（无需 Key）"),
}
