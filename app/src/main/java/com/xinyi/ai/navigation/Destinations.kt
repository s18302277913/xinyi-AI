package com.xinyi.ai.navigation

/**
 * 单源真理的路由名常量。各页面之间通过这里的 `route` 串联。
 */
object Destinations {
    const val HOME = "home"

    // 六大板块
    const val SECTION_TEXT = "section/text"
    const val SECTION_IMAGE = "section/image"
    const val SECTION_VIDEO = "section/video"
    const val SECTION_AUDIO = "section/audio"
    const val SECTION_FILES = "section/files"
    const val SECTION_TOOLS = "section/tools"

    // 样板功能（已实现完整流程）
    const val CHAT = "feature/chat"
    const val IMAGE_GENERATION = "feature/image/generate"

    // 设置
    const val SETTINGS = "settings"
    const val SETTINGS_API_KEYS = "settings/api-keys"
    const val SETTINGS_ABOUT = "settings/about"
}
