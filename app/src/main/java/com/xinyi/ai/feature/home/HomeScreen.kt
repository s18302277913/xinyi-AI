package com.xinyi.ai.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.xinyi.ai.R
import com.xinyi.ai.core.designsystem.XinyiColors
import com.xinyi.ai.core.designsystem.components.XinyiCard
import com.xinyi.ai.core.designsystem.components.XinyiTopBar
import com.xinyi.ai.navigation.Destinations

@Composable
fun HomeScreen(
    onSectionClick: (route: String) -> Unit,
    onSettingsClick: () -> Unit,
) {
    val sections = listOf(
        SectionTile(R.string.section_text, R.string.section_text_desc, Icons.Default.TextFields, Destinations.SECTION_TEXT),
        SectionTile(R.string.section_image, R.string.section_image_desc, Icons.Default.Image, Destinations.SECTION_IMAGE),
        SectionTile(R.string.section_video, R.string.section_video_desc, Icons.Default.Movie, Destinations.SECTION_VIDEO),
        SectionTile(R.string.section_audio, R.string.section_audio_desc, Icons.Default.AudioFile, Destinations.SECTION_AUDIO),
        SectionTile(R.string.section_files, R.string.section_files_desc, Icons.Default.Description, Destinations.SECTION_FILES),
        SectionTile(R.string.section_tools, R.string.section_tools_desc, Icons.Default.Psychology, Destinations.SECTION_TOOLS),
    )

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            XinyiTopBar(
                title = stringResource(id = R.string.app_name),
                subtitle = stringResource(id = R.string.app_tagline),
                actions = {
                    IconButton(onClick = onSettingsClick) {
                        Icon(Icons.Default.Settings, contentDescription = "设置", tint = XinyiColors.Ink)
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            BrandHeader()
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(sections) { tile ->
                    SectionCard(tile = tile, onClick = { onSectionClick(tile.route) })
                }
            }
        }
    }
}

@Composable
private fun BrandHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Default.AutoAwesome,
            contentDescription = null,
            tint = XinyiColors.Glow,
            modifier = Modifier.size(28.dp),
        )
        Spacer(Modifier.width(10.dp))
        Column {
            Text(
                text = "一处入口，万象俱足",
                style = MaterialTheme.typography.titleMedium,
                color = XinyiColors.Ink,
            )
            Text(
                text = "全网主流 AI 能力，一站式自由切换",
                style = MaterialTheme.typography.bodySmall,
                color = XinyiColors.InkMuted,
            )
        }
    }
}

private data class SectionTile(
    val titleRes: Int,
    val descRes: Int,
    val icon: ImageVector,
    val route: String,
)

@Composable
private fun SectionCard(tile: SectionTile, onClick: () -> Unit) {
    XinyiCard(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1.05f),
        onClick = onClick,
        gradient = XinyiColors.FlameSoftGradient,
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = tile.icon,
                    contentDescription = null,
                    tint = XinyiColors.DeepNight,
                    modifier = Modifier.size(32.dp),
                )
            }
            Spacer(Modifier.height(8.dp))
            Column {
                Text(
                    text = stringResource(id = tile.titleRes),
                    style = MaterialTheme.typography.titleLarge,
                    color = XinyiColors.DeepNight,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(id = tile.descRes),
                    style = MaterialTheme.typography.bodySmall,
                    color = XinyiColors.Amber,
                )
            }
        }
    }
}
