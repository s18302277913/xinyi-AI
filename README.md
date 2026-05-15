# 炘沂 · Xinyi

> 以流火之势，通万物之桥
>
> A fully-featured aggregation AI tool for Android · 一站式聚合主流 AI 能力

<p align="center">
  <em>Kotlin · Jetpack Compose · Material 3 · Hilt · Coroutines / Flow · OkHttp</em>
</p>

## 项目定位

炘沂是一款**全能聚合式 AI 集成工具 APP**。在统一的产品体验下，把全网主流大模型 / 图像 / 视频 / 语音 / 文件等 AI 能力聚合在一起，让用户在一个 APP 内即可自由切换厂商、模型与能力。

本仓库是项目的**纯原生安卓客户端**实现。

## 当前阶段（v0.1.0）

本阶段交付：

- 完整的工程骨架：Kotlin 2.0.21 + AGP 8.6 + Compose Bom 2024.10 + Material 3 + Hilt 2.52
- 「炘沂 · 流火」品牌主题系统：暖橙红 + 流金渐变 + 流光动效背景 + 玻璃拟态卡片
- 六大板块入口 + 全部子能力清单（IMPLEMENTED / MOCKED / PLANNED 三档状态展示）
- AI Provider 抽象层（ChatProvider / ImageProvider），新增厂商只需新增一份实现
- API Key 管理页：AES-256-GCM 加密本地存储（基于 EncryptedSharedPreferences）
- **样板功能 1**：AI 聊天对话 — 流式输出、模型选择、错误统一处理
- **样板功能 2**：文生图 — 提示词 / 风格 / 比例 / 数量参数化生成
- 内置 Mock 提供商，无 Key 时也可走通完整 UI 流程
- 已写好骨架但等待 Key 启用的真实提供商：
  - `OpenAiChatProvider`（兼容 DeepSeek / Moonshot / 智谱 等 OpenAI 兼容路径，改 BASE_URL 即可复用）
  - `StabilityImageProvider`（Stable Diffusion v3）
- GitHub Actions 自动构建 debug APK（推到任意分支即触发）

## 功能版图（全维度规划）

| 板块 | 子能力 |
|---|---|
| 智能文本 | 聊天对话 / 全品类创作 / 润色改写 / 多语种翻译 / 思路梳理 / 趣味文本 |
| 图像生成 | 文生图 / 图生图 / 高清修图 / 证件照 & 头像 / 图像识别 |
| 视频创作 | 文生视频 / 图生视频 / 画质修复 / 剪辑拼接 / AI 配音字幕 |
| 语音音频 | TTS / 语音转写 / 音频处理 / 趣味变声 |
| 文件解析 | 文档智能解读 / 办公文件编辑 / 批量处理 |
| 实用工具 | 学习备考 / 职场办公 / 生活实用 / 创意娱乐 / 自定义 AI 接入 |

详细子能力请见 `feature/section/FeatureCatalog.kt`。

## 技术架构

```
com.xinyi.ai
├── core/
│   ├── designsystem/     # 主题、配色、字体、组件库
│   ├── ai/               # Provider 接口 + ProviderRegistry + 错误模型
│   ├── storage/          # SecureKeyStore（AES-256-GCM）
├── data/
│   └── ai/               # 各厂商 Provider 具体实现
├── di/                   # Hilt 模块 + Multibindings
├── feature/
│   ├── home/
│   ├── section/          # 六大板块入口页 + 功能清单
│   ├── chat/             # AI 聊天（完整实现）
│   ├── image/            # 文生图（完整实现）
│   └── settings/         # 设置 / API Key 管理
└── navigation/           # XinyiApp + Destinations
```

### Provider 抽象

各厂商通过实现 `core.ai.ChatProvider` / `core.ai.ImageProvider` 接入，统一通过 `ProviderRegistry` 路由：

```kotlin
interface ChatProvider {
    val providerId: ProviderId
    suspend fun listModels(): List<ChatModelInfo>
    fun streamCompletion(request: ChatRequest): Flow<ChatStreamChunk>
}
```

新增一家厂商的步骤：

1. 在 `core.ai.ProviderId` 加一个枚举项
2. 写一个 `XxxChatProvider : ChatProvider` 实现
3. 在 `di.AiProviderBindings` 用 `@Binds @IntoMap @ProviderIdKey(ProviderId.XXX)` 注册
4. 在 `feature.settings.ApiKeysScreen` 配置后即可使用

## 开发与构建

### 环境要求

- JDK 17
- Android SDK Platform 34 / Build-Tools 34.0.0
- Gradle Wrapper（仓库自带）

### 本地构建

```bash
./gradlew :app:assembleDebug
# 产物：app/build/outputs/apk/debug/app-debug.apk
```

### 安装到设备

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### CI 构建

仓库已配置 `.github/workflows/android.yml`，任何推到 `main` 或 `devin/**` 的提交都会自动构建 debug APK，并作为 workflow artifact 上传（30 天保留期）。

## 接入真实 AI API

打开 APP → 「设置」→「API 密钥管理」即可为已注册的厂商配置 Key。当前已实装的厂商：

- **OpenAI**（同时可作为 DeepSeek / Moonshot / 智谱 等兼容接口的模板，改 `OpenAiChatProvider.BASE_URL`）
- **Stability AI（Stable Diffusion v3）**
- **Mock**（演示用，无需 Key）

其余厂商已在 `ProviderId` 中预留枚举（Anthropic Claude / Google Gemini / 通义千问 / 文心一言 / 字节豆包 / xAI Grok / 通义万相 / Midjourney / 可灵 / Runway / Pika / Sora / ElevenLabs / Azure Speech / 讯飞 ...），按 README "Provider 抽象" 章节的 4 步即可逐家接入。

## 安全说明

- API Key 通过 `androidx.security.crypto.EncryptedSharedPreferences` 加密（AES-256-GCM）保存在应用私有目录
- 主密钥托管在 Android Keystore（启用 StrongBox 优先），不会以明文形式落盘
- `data_extraction_rules.xml` 与 `backup_rules.xml` 已显式排除 Key 存储文件，避免被设备迁移 / 云备份带走

**注意**：本架构属于**纯客户端**，Key 始终保存在用户手机本地。若未来要做"商用对外发行 + 共享额度"，建议升级为**轻量代理后端**，由服务端持有 Key、客户端只携带用户身份令牌——这能避免 APK 被反编译导致 Key 泄露。

## Roadmap

下一阶段重点：

1. 接入 4-6 家国内主流厂商（通义 / 文心 / DeepSeek / 智谱 / 豆包 / Moonshot）
2. 文生视频（可灵 / Runway / Pika）模块完整实现
3. 语音模块：TTS + STT 端到端打通
4. 文件解析模块：PDF / Word / Excel 上传 + 解读
5. 工具模块：学习 / 办公 / 生活 / 创意 子能力实装
6. 用户对话 / 生成历史本地数据库（Room）+ 云端同步可选
7. 主题色个性化与暗 / 浅模式
8. release 签名打包 + Google Play 上架配套

## 许可证

本仓库代码归项目所有者所有。第三方依赖遵循其各自的开源协议。
