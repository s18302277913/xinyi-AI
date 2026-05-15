package com.xinyi.ai.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.xinyi.ai.core.designsystem.components.FlowingBackground
import com.xinyi.ai.feature.chat.ChatScreen
import com.xinyi.ai.feature.home.HomeScreen
import com.xinyi.ai.feature.image.ImageGenerationScreen
import com.xinyi.ai.feature.section.AudioSectionScreen
import com.xinyi.ai.feature.section.FilesSectionScreen
import com.xinyi.ai.feature.section.ImageSectionScreen
import com.xinyi.ai.feature.section.TextSectionScreen
import com.xinyi.ai.feature.section.ToolsSectionScreen
import com.xinyi.ai.feature.section.VideoSectionScreen
import com.xinyi.ai.feature.settings.AboutScreen
import com.xinyi.ai.feature.settings.ApiKeysScreen
import com.xinyi.ai.feature.settings.SettingsScreen

@Composable
fun XinyiApp(navController: NavHostController = rememberNavController()) {
    FlowingBackground(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
        ) { padding ->
            NavHost(
                navController = navController,
                startDestination = Destinations.HOME,
                modifier = Modifier
                    .fillMaxSize(),
            ) {
                composable(Destinations.HOME) {
                    HomeScreen(
                        onSectionClick = { route -> navController.navigate(route) },
                        onSettingsClick = { navController.navigate(Destinations.SETTINGS) },
                    )
                }

                composable(Destinations.SECTION_TEXT) {
                    TextSectionScreen(
                        onBack = { navController.popBackStack() },
                        onChatClick = { navController.navigate(Destinations.CHAT) },
                    )
                }
                composable(Destinations.SECTION_IMAGE) {
                    ImageSectionScreen(
                        onBack = { navController.popBackStack() },
                        onTextToImageClick = { navController.navigate(Destinations.IMAGE_GENERATION) },
                    )
                }
                composable(Destinations.SECTION_VIDEO) { VideoSectionScreen(onBack = { navController.popBackStack() }) }
                composable(Destinations.SECTION_AUDIO) { AudioSectionScreen(onBack = { navController.popBackStack() }) }
                composable(Destinations.SECTION_FILES) { FilesSectionScreen(onBack = { navController.popBackStack() }) }
                composable(Destinations.SECTION_TOOLS) { ToolsSectionScreen(onBack = { navController.popBackStack() }) }

                composable(Destinations.CHAT) {
                    ChatScreen(
                        onBack = { navController.popBackStack() },
                        onOpenApiKeys = { navController.navigate(Destinations.SETTINGS_API_KEYS) },
                    )
                }
                composable(Destinations.IMAGE_GENERATION) {
                    ImageGenerationScreen(
                        onBack = { navController.popBackStack() },
                        onOpenApiKeys = { navController.navigate(Destinations.SETTINGS_API_KEYS) },
                    )
                }

                composable(Destinations.SETTINGS) {
                    SettingsScreen(
                        onBack = { navController.popBackStack() },
                        onOpenApiKeys = { navController.navigate(Destinations.SETTINGS_API_KEYS) },
                        onOpenAbout = { navController.navigate(Destinations.SETTINGS_ABOUT) },
                    )
                }
                composable(Destinations.SETTINGS_API_KEYS) {
                    ApiKeysScreen(onBack = { navController.popBackStack() })
                }
                composable(Destinations.SETTINGS_ABOUT) {
                    AboutScreen(onBack = { navController.popBackStack() })
                }
            }
        }
    }
}
