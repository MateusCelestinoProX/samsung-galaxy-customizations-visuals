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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhoneAndroid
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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
    ULTRA_8K("8K / 10K"),
    HIGH_5K("5K / 6K"),
    STANDARD_4K("4K / UHD")
}

@Composable
fun GalleryScreen(
    wallpapers: List<WallpaperItem>,
    activeFilename: String,
    repository: WallpaperRepository,
    onSelectItem: (WallpaperItem) -> Unit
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
        Column(modifier = Modifier.padding(horizontal = 18.dp)) {
            Text(
                text = "Galeria Injetada",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = "${filtered.size} de ${wallpapers.size} papéis de parede em alta resolução",
                style = MaterialTheme.typography.labelMedium,
                color = GlassColors.TextTertiary
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Frosted Search Bar
            AppleGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 50.dp,
                tintAlpha = 0.16f
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = GlassColors.TextSecondary,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (query.isEmpty()) {
                            Text(
                                text = "Buscar wallpaper (ex: macOS, mountain, 8K)...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = GlassColors.TextTertiary
                            )
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                            cursorBrush = SolidColor(GlassColors.AppleCyan),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (query.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Limpar",
                            tint = GlassColors.TextSecondary,
                            modifier = Modifier
                                .size(18.dp)
                                .clickable { query = "" }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ResolutionFilter.entries) { option ->
                    AppleGlassPillButton(
                        text = option.label,
                        selected = filter == option,
                        accentColor = GlassColors.AppleCyan,
                        onClick = { filter = option }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, bottom = 116.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filtered, key = { it.filename }) { item ->
                val isActive = item.filename == activeFilename
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.72f)
                        .clip(RoundedCornerShape(24.dp))
                        .border(
                            width = if (isActive) 1.8.dp else 0.9.dp,
                            color = if (isActive) GlassColors.AppleMint else Color.White.copy(alpha = 0.34f),
                            shape = RoundedCornerShape(24.dp)
                        )
                        .clickable { onSelectItem(item) }
                ) {
                    WallpaperImageAsync(
                        item = item,
                        repository = repository,
                        reqWidth = 420,
                        reqHeight = 580,
                        cachePrefix = "thumb",
                        modifier = Modifier.fillMaxSize()
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color.Transparent,
                                        Color(0x26000000),
                                        Color(0xC4050912)
                                    )
                                )
                            )
                    )

                    // Top badge
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(9.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isActive) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Ativo",
                                tint = GlassColors.AppleMint,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        AppleGlassSurface(cornerRadius = 50.dp, tintAlpha = 0.28f) {
                            Text(
                                text = item.badge,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // Bottom title
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(11.dp)
                    ) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${item.resolutionText} • ${item.formattedSize}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = GlassColors.TextTertiary,
                                fontSize = 10.sp
                            )
                        )
                    }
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
                .background(Color(0xFF04070E))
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

            // Subtle dark vignette for crisp glass legibility
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0x55000000),
                                Color.Transparent,
                                Color(0xAA04070E)
                            )
                        )
                    )
            )

            // Top close pill
            AppleGlassSurface(
                cornerRadius = 50.dp,
                tintAlpha = 0.24f,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 48.dp, end = 18.dp)
                    .clickable { onDismiss() }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Fechar",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Fechar",
                        style = MaterialTheme.typography.labelMedium.copy(color = Color.White)
                    )
                }
            }

            // Bottom Liquid Glass Action Sheet
            AppleGlassCard(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 28.dp),
                cornerRadius = 30.dp,
                tintAlpha = 0.22f
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${item.filename} • ${item.resolutionText} • ${item.formattedSize}",
                            style = MaterialTheme.typography.labelMedium,
                            color = GlassColors.TextTertiary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    AppleGlassSurface(cornerRadius = 50.dp, tintAlpha = 0.25f) {
                        Text(
                            text = item.badge,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (isApplying) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = GlassColors.AppleCyan
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Aplicando papel de parede em alta resolução...",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppleGlassPillButton(
                            text = "Inicial",
                            icon = Icons.Rounded.Home,
                            modifier = Modifier.weight(1f),
                            onClick = { onApply(WallpaperTarget.HOME) }
                        )
                        AppleGlassPillButton(
                            text = "Bloqueio",
                            icon = Icons.Rounded.Lock,
                            modifier = Modifier.weight(1f),
                            onClick = { onApply(WallpaperTarget.LOCK) }
                        )
                        AppleGlassPillButton(
                            text = "Ambas",
                            icon = Icons.Rounded.PhoneAndroid,
                            selected = true,
                            accentColor = GlassColors.AppleBlue,
                            modifier = Modifier.weight(1f),
                            onClick = { onApply(WallpaperTarget.BOTH) }
                        )
                    }
                }
            }
        }
    }
}
