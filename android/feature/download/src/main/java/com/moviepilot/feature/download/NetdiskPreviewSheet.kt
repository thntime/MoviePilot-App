package com.moviepilot.feature.download

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moviepilot.designsystem.LocalMoviePilotColors
import com.moviepilot.designsystem.NativeGlassSheet
import com.moviepilot.rustbridge.MoviePilotRepository
import com.moviepilot.rustbridge.NetdiskPreviewDto
import com.moviepilot.rustbridge.ResourceItemDto

/**
 * 网盘分享预览半屏弹窗。
 *
 * 进入即调用 `POST /api/v1/netdisk/share/preview`，展示文件清单与后端建议集数；
 * 无权限或接口失败时显示可读原因，不静默成空列表。
 *
 * @param repository 认证后的仓库实例
 * @param item 被预览的网盘资源条目
 * @param onDismiss 关闭回调
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NetdiskPreviewSheet(
    repository: MoviePilotRepository,
    item: ResourceItemDto,
    onDismiss: () -> Unit,
) {
    val colors = LocalMoviePilotColors.current
    var loading by remember(item.id) { mutableStateOf(true) }
    var error by remember(item.id) { mutableStateOf<String?>(null) }
    var preview by remember(item.id) { mutableStateOf<NetdiskPreviewDto?>(null) }
    LaunchedEffect(item.id) {
        loading = true
        error = null
        preview = null
        val shareUrl = item.shareUrl.ifBlank { item.enclosure }
        repository.previewNetdiskShare(shareUrl, item.netdiskPlatform)
            .onSuccess { preview = it }
            .onFailure { error = it.message ?: "预览失败" }
        loading = false
    }
    NativeGlassSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("预览分享", color = colors.textPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(item.title, color = colors.textSecondary, fontSize = 13.sp, maxLines = 2)
            when {
                loading -> Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    CircularProgressIndicator(color = colors.accent)
                }
                error != null -> Text(
                    text = error ?: "预览失败",
                    color = colors.danger,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(vertical = 16.dp),
                )
                else -> {
                    val data = preview
                    if (data == null) {
                        Text("暂无文件", color = colors.textMuted, fontSize = 13.sp)
                    } else {
                        if (data.suggestedEpisodeSelection.isNotBlank()) {
                            Text(
                                text = "建议集数：${data.suggestedEpisodeSelection}",
                                color = colors.brand,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        Text("共 ${data.files.size} 个条目", color = colors.textMuted, fontSize = 12.sp)
                        LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp)) {
                            items(data.files, key = { it.fileId.ifBlank { it.name } }) { file ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = file.name,
                                        color = colors.textPrimary,
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                    )
                                    Text(
                                        text = if (file.isDir) "目录" else formatBytes(file.size.toDouble()),
                                        color = colors.textSecondary,
                                        fontSize = 12.sp,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
