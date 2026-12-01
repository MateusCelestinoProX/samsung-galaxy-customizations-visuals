package com.mateus.glasswallsync.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.mateus.glasswallsync.data.SyncMode
import com.mateus.glasswallsync.data.WallpaperItem
import com.mateus.glasswallsync.data.WallpaperRepository
import com.mateus.glasswallsync.data.WallpaperTarget
import com.mateus.glasswallsync.ui.components.AppleGlassCard
import com.mateus.glasswallsync.ui.components.AppleGlassPillButton
import com.mateus.glasswallsync.ui.components.AppleGlassSurface
import com.mateus.glasswallsync.ui.components.WallpaperImageAsync
import com.mateus.glasswallsync.ui.theme.GlassColors

private enum class ResolutionFilter(val label: String) {
    ALL("Todos"),
    ULTRA_8K("8K+"),
    HIGH_5K("5K/6K"),
    STANDARD_4K("4K")
}

@Composable
fun GalleryScreen(
    wallpapers: List<WallpaperItem>,
    activeFilename: String,
    currentMode: SyncMode,
    isApplying: Boolean,
    repository: WallpaperRepository,
    onApplyFixed: (WallpaperItem) -> Unit,
    onOpenPreview: (WallpaperItem) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(ResolutionFilter.ALL) }

    val filtered = remember(wallpapers, query, filter) {
        wallpapers.filter { item ->
            val matchesQuery = query.isBlank() ||
                item.title.contains(query, ignoreCase = true) ||
                item.filename.contains(query, ignoreCase = true)
            val matchesFilter = when (filter) {
                ResolutionFilter.ALL -> true
                ResolutionFilter.ULTRA_8K -> item.badge in listOf("8K", "10K")
                ResolutionFilter.HIGH_5K -> item.badge in listOf("5K", "6K")
                ResolutionFilter.STANDARD_4K -> item.badge in listOf("4K", "UHD", "MAC", "4K+")
            }
            matchesQuery && matchesFilter
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 16.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Miniaturas",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = if (currentMode == SyncMode.MANUAL) {
                        "Fixo • ${filtered.size}"
                    } else {
                        "${filtered.size}/${wallpapers.size}"
                    },
                    style = MaterialTheme.typography.labelMedium
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = if (currentMode == SyncMode.MANUAL) {
                    "Modo manual ativo: o papel selecionado fica fixo até você trocar."
                } else {
                    "Toque em qualquer miniatura para fixar manualmente."
                },
                style = MaterialTheme.typography.labelSmall,
                color = GlassColors.TextTertiary
            )

            Spacer(modifier = Modifier.height(10.dp))

            AppleGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 10.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = GlassColors.TextTertiary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (query.isEmpty()) {
                            Text(
                                text = "Buscar...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = GlassColors.TextTertiary
                            )
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                            cursorBrush = SolidColor(Color.White),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (query.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Limpar",
                            tint = GlassColors.TextTertiary,
                            modifier = Modifier
                                .size(16.dp)
                                .clickable { query = "" }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ResolutionFilter.entries) { option ->
                    AppleGlassPillButton(
                        text = option.label,
                        selected = filter == option,
                        onClick = { filter = option }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filtered, key = { it.filename }) { item ->
                val isActive = item.filename == activeFilename
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !isApplying) { onApplyFixed(item) }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(0.72f)
                            .clip(RoundedCornerShape(8.dp))
                            .border(
                                width = if (isActive) 1.5.dp else 0.5.dp,
                                color = if (isActive) Color.White else GlassColors.Hairline,
                                shape = RoundedCornerShape(8.dp)
                            )
                    ) {
                        WallpaperImageAsync(
                            item = item,
                            repository = repository,
                            reqWidth = 240,
                            reqHeight = 340,
                            cachePrefix = "thumb",
                            modifier = Modifier.fillMaxSize()
                        )

                        // Preview expand button
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(5.dp)
                                .clip(CircleShape)
                                .background(Color(0x88000000))
                                .clickable { onOpenPreview(item) }
                                .padding(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.OpenInFull,
                                contentDescription = "Visualizar",
                                tint = Color.White,
                                modifier = Modifier.size(11.dp)
                            )
                        }

                        if (isActive) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp)
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (isActive) Color.White else GlassColors.TextSecondary,
                            fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
                            fontSize = 11.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun WallpaperPreviewDialog(
    item: WallpaperItem,
    isApplying: Boolean,
    repository: WallpaperRepository,
    onDismiss: () -> Unit,
    onApply: (WallpaperTarget) -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            WallpaperImageAsync(
                item = item,
                repository = repository,
                reqWidth = 1080,
                reqHeight = 1920,
                cachePrefix = "preview",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 48.dp, end = 16.dp)
                    .clip(CircleShape)
                    .background(Color(0xAA000000))
                    .border(0.6.dp, GlassColors.Hairline, CircleShape)
                    .clickable { onDismiss() }
                    .padding(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Fechar",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }

            AppleGlassCard(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 24.dp),
                cornerRadius = 12.dp,
                contentPadding = 14.dp
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${item.badge} • ${item.resolutionText} • ${item.formattedSize} • Fixa em Manual",
                    style = MaterialTheme.typography.labelSmall,
                    color = GlassColors.TextTertiary
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (isApplying) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 1.8.dp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Fixando papel de parede...", style = MaterialTheme.typography.bodyMedium)
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppleGlassPillButton(
                            text = "Inicial",
                            modifier = Modifier.weight(1f),
                            onClick = { onApply(WallpaperTarget.HOME) }
                        )
                        AppleGlassPillButton(
                            text = "Bloqueio",
                            modifier = Modifier.weight(1f),
                            onClick = { onApply(WallpaperTarget.LOCK) }
                        )
                        AppleGlassPillButton(
                            text = "Ambas",
                            selected = true,
                            modifier = Modifier.weight(1f),
                            onClick = { onApply(WallpaperTarget.BOTH) }
                        )
                    }
                }
            }
        }
    }
}
