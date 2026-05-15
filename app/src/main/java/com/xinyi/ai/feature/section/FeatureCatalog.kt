package com.xinyi.ai.feature.section

/**
 * 全维度功能清单。各 section 屏幕从这里读取并展示。
 *
 * 状态约定：
 *  - [Status.IMPLEMENTED]：已完整跑通，可点击进入；
 *  - [Status.MOCKED]：UI 完整，调用走 Mock 演示；接入真实 API 后即转为 IMPLEMENTED；
 *  - [Status.PLANNED]：仅有占位入口，待接入。
 */
object FeatureCatalog {

    enum class Status { IMPLEMENTED, MOCKED, PLANNED }

    data class Item(
        val title: String,
        val description: String,
        val status: Status,
        val routeOrNull: String? = null,
    )

    val text: List<Item> = listOf(
        Item("AI 聊天对话", "接入主流大模型，自由问答与逻辑推理", Status.IMPLEMENTED, "feature/chat"),
        Item("文案全品类创作", "公文 / 演讲 / 剧本 / 小说 / 诗词 / 朋友圈 / 简历 / 策划", Status.PLANNED),
        Item("文本润色与改写", "智能润色、精简、扩写、风格切换、错别字校对", Status.PLANNED),
        Item("多语种翻译", "实时互译、行业翻译、口语化翻译", Status.PLANNED),
        Item("思路梳理与总结", "摘要 / 观点归纳 / 大纲生成 / 会议纪要", Status.PLANNED),
        Item("趣味文本", "段子 / 谐音梗 / 情话 / 解压 / 人设话术", Status.PLANNED),
    )

    val image: List<Item> = listOf(
        Item("文生图", "文字描述一键生图（插画 / 海报 / 写真 / 风景）", Status.IMPLEMENTED, "feature/image/generate"),
        Item("图生图", "上传原图二次重塑、风格换装、场景替换", Status.PLANNED),
        Item("高清修图", "无损放大、模糊修复、老照片翻新、去水印", Status.PLANNED),
        Item("证件照与头像", "证件照制作 / 头像生成 / 二次元化 / 古风换装", Status.PLANNED),
        Item("图像识别", "OCR 文字提取 / 物品识别 / 场景解析 / 图文问答", Status.PLANNED),
    )

    val video: List<Item> = listOf(
        Item("文生视频", "文字一键生成短视频 / 剧情短片 / 口播视频", Status.PLANNED),
        Item("图生视频", "静态图制作动态视频 / 轮播特效视频", Status.PLANNED),
        Item("视频画质修复", "修复 / 帧率提升 / 画面补帧", Status.PLANNED),
        Item("视频剪辑拼接", "短视频剪辑、自动剪辑、模板视频", Status.PLANNED),
        Item("AI 配音配字幕", "自动匹配字幕、AI 人声配音、BGM 智能搭配", Status.PLANNED),
    )

    val audio: List<Item> = listOf(
        Item("文本转语音", "多音色 / 多语种 / 多情绪真人级 AI 配音", Status.PLANNED),
        Item("语音转文字", "实时录音转写 / 音频文件转写 / 方言识别", Status.PLANNED),
        Item("音频处理", "降噪 / 人声分离 / 剪辑 / 格式转换", Status.PLANNED),
        Item("趣味语音", "变声 / 方言互转 / 仿声朗读 / 情感语音", Status.PLANNED),
    )

    val files: List<Item> = listOf(
        Item("文档智能解读", "PDF/Word/Excel/图片 一键解读 + 答疑", Status.PLANNED),
        Item("办公文件编辑", "表格整理 / 文档排版 / PDF 转换 / 拆分合并", Status.PLANNED),
        Item("批量处理", "批量图文生成 / 转译 / 格式统一转换", Status.PLANNED),
    )

    val tools: List<Item> = listOf(
        Item("学习备考", "题库解析 / 知识点 / 错题总结 / 答题思路", Status.PLANNED),
        Item("职场办公", "数据分析 / 报表整理 / 工作汇报 / 项目规划", Status.PLANNED),
        Item("生活实用", "出行规划 / 菜谱定制 / 穿搭建议 / 心理疏导", Status.PLANNED),
        Item("创意娱乐", "AI 解梦 / 趣味占卜 / 剧情推演 / 角色对话", Status.PLANNED),
        Item("自定义 AI 接入", "支持自定义对接任意第三方 AI API", Status.PLANNED),
    )
}
