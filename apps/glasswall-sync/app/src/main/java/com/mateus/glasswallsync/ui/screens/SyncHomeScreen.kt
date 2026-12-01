package com.mateus.glasswallsync.ui.screens

import android.text.format.DateFormat
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
import com.mateus.glasswallsync.ui.components.AppleGlassSurface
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
    val pulseTransition = rememberInfiniteTransition(label = "macPulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 116.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header + Mac Live Status Pill
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "GlassWall Sync",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            text = "$totalWallpapers mídias UHD injetadas • macOS ↔ Android",
                            style = MaterialTheme.typography.labelMedium,
                            color = GlassColors.TextTertiary
                        )
                    }

                    AppleGlassSurface(
                        cornerRadius = 50.dp,
                        tintAlpha = 0.18f
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (macStatus.connected) {
                                            GlassColors.AppleMint.copy(alpha = pulseAlpha)
                                        } else {
                                            GlassColors.AppleAmber.copy(alpha = pulseAlpha)
                                        }
                                    )
                            )
                            Text(
                                text = if (macStatus.connected) "Mac Ao Vivo" else "Autônomo",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }
        }

        // Active Wallpaper Showcase Glass Card
        item {
            AppleGlassCard(
                cornerRadius = 30.dp,
                tintAlpha = 0.16f,
                contentPadding = 16.dp
            ) {
                if (activeItem != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 10f)
                            .clip(RoundedCornerShape(22.dp))
                            .border(
                                0.9.dp,
                                Color.White.copy(alpha = 0.42f),
                                RoundedCornerShape(22.dp)
                            )
                            .clickable { onOpenPreview(activeItem) }
                    ) {
                        WallpaperImageAsync(
                            item = activeItem,
                            repository = repository,
                            reqWidth = 960,
                            reqHeight = 600,
                            cachePrefix = "hero",
                            modifier = Modifier.fillMaxSize()
                        )

                        // Bottom gradient overlay
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color(0x22000000),
                                            Color(0xB8060A14)
                                        )
                                    )
                                )
                        )

                        // Top badges
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AppleGlassSurface(cornerRadius = 50.dp, tintAlpha = 0.28f) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = if (macStatus.connected) Icons.Rounded.LaptopMac else Icons.Rounded.PhoneAndroid,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = activeItem.badge,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                            AppleGlassSurface(cornerRadius = 50.dp, tintAlpha = 0.24f) {
                                Text(
                                    text = "${activeItem.resolutionText} • ${activeItem.formattedSize}",
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        // Title & sync timestamp at bottom
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(14.dp)
                        ) {
                            Text(
                                text = activeItem.title,
                                style = MaterialTheme.typography.titleLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val syncText = if (settings.lastSyncTimestampMs > 0L) {
                                val formatted = DateFormat.format("HH:mm:ss", settings.lastSyncTimestampMs)
                                "Ativo na tela • Última troca às $formatted"
                            } else {
                                "Pronto para aplicar no dispositivo"
                            }
                            Text(
                                text = syncText,
                                style = MaterialTheme.typography.labelMedium,
                                color = GlassColors.TextSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AppleGlassPillButton(
                            text = if (isApplying) "Aplicando..." else "Sincronizar Agora",
                            icon = if (isApplying) null else Icons.Rounded.Sync,
                            selected = true,
                            accentColor = GlassColors.AppleBlue,
                            modifier = Modifier.weight(1f),
                            onClick = { if (!isApplying) onSyncNow() }
                        )
                        AppleGlassPillButton(
                            text = "Próximo",
                            icon = Icons.Rounded.Shuffle,
                            selected = false,
                            modifier = Modifier.weight(0.78f),
                            onClick = { if (!isApplying) onNextRandom() }
                        )
                    }

                    if (isApplying) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = GlassColors.AppleCyan
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Injetando papel de parede em alta definição...",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }
        }

        // Mac Bridge Status Card
        item {
            AppleGlassCard(cornerRadius = 24.dp, tintAlpha = 0.13f) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AppleGlassSurface(cornerRadius = 16.dp, tintAlpha = 0.22f) {
                        Box(
                            modifier = Modifier.padding(10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Computer,
                                contentDescription = null,
                                tint = if (macStatus.connected) GlassColors.AppleMint else GlassColors.AppleCyan,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (macStatus.connected) {
                                "Espelhando ${macStatus.macHostname}"
                            } else {
                                "Ponte Apple macOS"
                            },
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = if (macStatus.connected && macStatus.currentMacFile.isNotBlank()) {
                                "Tela do Mac: ${macStatus.currentMacFile}"
                            } else {
                                macStatus.statusMessage
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Atualizar",
                        tint = GlassColors.TextSecondary,
                        modifier = Modifier
                            .size(22.dp)
                            .clickable { onSyncNow() }
                    )
                }
            }
        }

        // Operation Mode Selector
        item {
            AppleGlassCard(cornerRadius = 26.dp, tintAlpha = 0.13f) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = GlassColors.AppleCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Modo de Sincronização",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SyncMode.entries.forEach { mode ->
                        val selected = settings.syncMode == mode
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    if (selected) GlassColors.AppleBlue.copy(alpha = 0.28f)
                                    else Color.White.copy(alpha = 0.08f)
                                )
                                .border(
                                    width = 0.85.dp,
                                    color = if (selected) GlassColors.AppleBlue.copy(alpha = 0.85f)
                                    else Color.White.copy(alpha = 0.22f),
                                    shape = RoundedCornerShape(18.dp)
                                )
                                .clickable { onSelectMode(mode) }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp)
                                )
                                Text(
                                    text = mode.subtitle,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = GlassColors.TextTertiary
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (selected) GlassColors.AppleBlue else Color.Transparent
                                    )
                                    .border(
                                        1.5.dp,
                                        if (selected) Color.White else Color.White.copy(alpha = 0.45f),
                                        CircleShape
                                    )
                            )
                        }
                    }
                }
            }
        }

        // Target Screen Selector
        item {
            AppleGlassCard(cornerRadius = 26.dp, tintAlpha = 0.13f) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = GlassColors.AppleIndigo,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Aplicar na Tela",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WallpaperTarget.entries.forEach { target ->
                        AppleGlassPillButton(
                            text = target.label,
                            selected = settings.target == target,
                            accentColor = GlassColors.AppleIndigo,
                            modifier = Modifier.weight(1f),
                            onClick = { onSelectTarget(target) }
                        )
                    }
                }
            }
        }

        // Recent Sync Activity
        if (syncLogs.isNotEmpty()) {
            item {
                AppleGlassCard(cornerRadius = 24.dp, tintAlpha = 0.11f) {
                    Text(
                        text = "Atividade Recente",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    syncLogs.take(5).forEach { logLine ->
                        Text(
                            text = logLine,
                            style = MaterialTheme.typography.labelMedium,
                            color = GlassColors.TextTertiary,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}
