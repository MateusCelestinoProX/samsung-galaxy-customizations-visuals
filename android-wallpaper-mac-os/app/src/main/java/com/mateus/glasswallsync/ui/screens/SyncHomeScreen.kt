package com.mateus.glasswallsync.ui.screens

import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mateus.glasswallsync.data.AppSettings
import com.mateus.glasswallsync.data.MacStatus
import com.mateus.glasswallsync.data.SyncMode
import com.mateus.glasswallsync.data.WallpaperItem
import com.mateus.glasswallsync.data.WallpaperRepository
import com.mateus.glasswallsync.data.WallpaperTarget
import com.mateus.glasswallsync.ui.components.AppleGlassCard
import com.mateus.glasswallsync.ui.components.AppleGlassPillButton
import com.mateus.glasswallsync.ui.components.WallpaperImageAsync
import com.mateus.glasswallsync.ui.theme.GlassColors

@Composable
fun SyncHomeScreen(
    activeItem: WallpaperItem?,
    totalWallpapers: Int,
    settings: AppSettings,
    macStatus: MacStatus,
    syncLogs: List<String>,
    isApplying: Boolean,
    repository: WallpaperRepository,
    onSyncNow: () -> Unit,
    onNextRandom: () -> Unit,
    onSelectMode: (SyncMode) -> Unit,
    onSelectTarget: (WallpaperTarget) -> Unit,
    onOpenPreview: (WallpaperItem) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Minimal 1-line Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "GlassWall",
                    style = MaterialTheme.typography.headlineMedium
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(if (macStatus.connected) GlassColors.AppleMint else GlassColors.TextTertiary)
                    )
                    Text(
                        text = if (macStatus.connected) "Mac" else "$totalWallpapers mídias",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }

        // Clean Active Wallpaper Frame (zero overlays on image)
        item {
            AppleGlassCard(cornerRadius = 12.dp, contentPadding = 12.dp) {
                if (activeItem != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 10f)
                            .clip(RoundedCornerShape(8.dp))
                            .border(0.5.dp, GlassColors.Hairline, RoundedCornerShape(8.dp))
                            .clickable { onOpenPreview(activeItem) }
                    ) {
                        WallpaperImageAsync(
                            item = activeItem,
                            repository = repository,
                            reqWidth = 960,
                            reqHeight = 600,
                            cachePrefix = "hero",
                            smoothTransition = settings.smoothTransition,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = activeItem.title,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        val timeSuffix = if (settings.lastSyncTimestampMs > 0L) {
                            " • ${DateFormat.format("HH:mm", settings.lastSyncTimestampMs)}"
                        } else ""
                        Text(
                            text = "${activeItem.badge} • ${activeItem.resolutionText}$timeSuffix",
                            style = MaterialTheme.typography.labelSmall,
                            color = GlassColors.TextTertiary
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppleGlassPillButton(
                            text = if (isApplying) "Aplicando..." else "Aplicar",
                            icon = Icons.Rounded.Sync,
                            selected = true,
                            modifier = Modifier.weight(1f),
                            onClick = { if (!isApplying) onSyncNow() }
                        )
                        AppleGlassPillButton(
                            text = "Próximo",
                            icon = Icons.Rounded.Shuffle,
                            selected = false,
                            modifier = Modifier.weight(1f),
                            onClick = { if (!isApplying) onNextRandom() }
                        )
                    }
                }
            }
        }

        // Minimal Mode List
        item {
            AppleGlassCard(cornerRadius = 12.dp, contentPadding = 0.dp) {
                SyncMode.entries.forEachIndexed { idx, mode ->
                    val selected = settings.syncMode == mode
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectMode(mode) }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = if (selected) Color.White else GlassColors.TextSecondary,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                fontSize = 14.sp
                            )
                        )
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(if (selected) Color.White else Color.Transparent)
                                .border(
                                    width = 1.dp,
                                    color = if (selected) Color.White else GlassColors.Hairline,
                                    shape = CircleShape
                                )
                        )
                    }
                    if (idx < SyncMode.entries.lastIndex) {
                        HorizontalDivider(thickness = 0.5.dp, color = GlassColors.Hairline)
                    }
                }
            }
        }

        // Target Selector Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WallpaperTarget.entries.forEach { target ->
                    AppleGlassPillButton(
                        text = target.label,
                        selected = settings.target == target,
                        modifier = Modifier.weight(1f),
                        onClick = { onSelectTarget(target) }
                    )
                }
            }
        }
    }
}
