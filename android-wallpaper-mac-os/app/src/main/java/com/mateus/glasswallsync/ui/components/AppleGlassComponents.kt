package com.mateus.glasswallsync.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mateus.glasswallsync.data.WallpaperItem
import com.mateus.glasswallsync.data.WallpaperRepository
import com.mateus.glasswallsync.ui.theme.GlassColors

@Composable
fun AppleGlassBackdrop(
    activeItem: WallpaperItem?,
    repository: WallpaperRepository,
    modifier: Modifier = Modifier
) {
    var backdropBitmap by remember { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(activeItem?.filename) {
        if (activeItem != null) {
            backdropBitmap = repository.loadScaledBitmap(
                item = activeItem,
                reqWidth = 540,
                reqHeight = 960,
                cacheKeyPrefix = "bg"
            )
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Fallback luminous aurora base
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF1A2F5A),
                            Color(0xFF0C1528),
                            Color(0xFF050811)
                        ),
                        center = Offset(300f, 350f),
                        radius = 1600f
                    )
                )
        )

        // Live hardware-blurred active wallpaper for real Apple Liquid Glass refraction
        Crossfade(
            targetState = backdropBitmap,
            animationSpec = tween(durationMillis = 700),
            label = "backdropCrossfade"
        ) { bmp ->
            if (bmp != null && !bmp.isRecycled) {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = 1.15f
                            scaleY = 1.15f
                        }
                        .blur(56.dp)
                )
            }
        }

        // Translucent atmospheric glass depth scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x52080D1A),
                            Color(0x3B0A1222),
                            Color(0x7A050811)
                        )
                    )
                )
        )
    }
}

@Composable
fun AppleGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 28.dp,
    tintAlpha: Float = 0.14f,
    onClick: (() -> Unit)? = null,
    contentPadding: Dp = 18.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (onClick != null && isPressed) 0.975f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "glassCardScale"
    )

    val shape = RoundedCornerShape(cornerRadius)
    val surfaceBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = (tintAlpha + 0.12f).coerceAtMost(0.36f)),
            Color.White.copy(alpha = tintAlpha * 0.72f),
            Color.White.copy(alpha = (tintAlpha + 0.04f).coerceAtMost(0.24f))
        ),
        start = Offset.Zero,
        end = Offset(900f, 900f)
    )
    val rimBrush = Brush.linearGradient(
        colors = listOf(
            GlassColors.RimHighlight,
            GlassColors.RimMid,
            GlassColors.RimBottom
        ),
        start = Offset.Zero,
        end = Offset(800f, 800f)
    )

    val clickableMod = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )
    } else Modifier

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = 16.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.35f),
                spotColor = Color.Black.copy(alpha = 0.45f)
            )
            .clip(shape)
            .background(GlassColors.GlassDarkFrost)
            .background(surfaceBrush)
            .border(width = 0.9.dp, brush = rimBrush, shape = shape)
            .then(clickableMod)
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun AppleGlassSurface(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    tintAlpha: Float = 0.14f,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val surfaceBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = tintAlpha + 0.10f),
            Color.White.copy(alpha = tintAlpha * 0.65f)
        )
    )
    val rimBrush = Brush.linearGradient(
        colors = listOf(
            GlassColors.RimHighlight,
            GlassColors.RimMid,
            GlassColors.RimBottom
        )
    )
    Box(
        modifier = modifier
            .clip(shape)
            .background(GlassColors.GlassDarkFrost)
            .background(surfaceBrush)
            .border(0.85.dp, rimBrush, shape),
        content = content
    )
}

@Composable
fun AppleGlassPillButton(
    text: String,
    icon: ImageVector? = null,
    selected: Boolean = false,
    accentColor: Color = GlassColors.AppleBlue,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMedium),
        label = "pillScale"
    )
    val bgColor by animateColorAsState(
        targetValue = if (selected) accentColor.copy(alpha = 0.38f) else Color.White.copy(alpha = 0.14f),
        animationSpec = tween(220),
        label = "pillBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) accentColor.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.34f),
        animationSpec = tween(220),
        label = "pillBorder"
    )

    Row(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .background(Color(0x380D1526))
            .background(bgColor)
            .border(0.9.dp, borderColor, CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(7.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun AppleGlassSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val trackColor by animateColorAsState(
        targetValue = if (checked) GlassColors.AppleMint.copy(alpha = 0.75f)
        else Color.White.copy(alpha = 0.18f),
        animationSpec = tween(220),
        label = "switchTrack"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 2.dp,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMedium),
        label = "switchThumb"
    )

    Box(
        modifier = modifier
            .width(52.dp)
            .height(31.dp)
            .clip(CircleShape)
            .background(trackColor)
            .border(0.8.dp, Color.White.copy(alpha = 0.42f), CircleShape)
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(26.dp)
                .shadow(4.dp, CircleShape)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}

@Composable
fun WallpaperImageAsync(
    item: WallpaperItem,
    repository: WallpaperRepository,
    reqWidth: Int = 480,
    reqHeight: Int = 720,
    cachePrefix: String = "thumb",
    contentScale: ContentScale = ContentScale.Crop,
    modifier: Modifier = Modifier
) {
    var bitmap by remember(item.filename, reqWidth, reqHeight, cachePrefix) {
        mutableStateOf<Bitmap?>(null)
    }

    LaunchedEffect(item.filename, reqWidth, reqHeight, cachePrefix) {
        bitmap = repository.loadScaledBitmap(item, reqWidth, reqHeight, cachePrefix)
    }

    Crossfade(
        targetState = bitmap,
        animationSpec = tween(300),
        modifier = modifier,
        label = "wallpaperThumbFade"
    ) { bmp ->
        if (bmp != null && !bmp.isRecycled) {
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = item.title,
                contentScale = contentScale,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color.White.copy(alpha = 0.10f),
                                Color.White.copy(alpha = 0.04f)
                            )
                        )
                    )
            )
        }
    }
}

data class DockTab(
    val id: Int,
    val label: String,
    val icon: ImageVector
)

@Composable
fun AppleGlassDock(
    tabs: List<DockTab>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    AppleGlassSurface(
        modifier = modifier
            .shadow(22.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.5f)),
        cornerRadius = 36.dp,
        tintAlpha = 0.18f
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 8.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEachIndexed { index, tab ->
                val isSelected = index == selectedIndex
                val pillBg by animateColorAsState(
                    targetValue = if (isSelected) Color.White.copy(alpha = 0.24f) else Color.Transparent,
                    animationSpec = tween(220),
                    label = "dockTabBg"
                )
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(pillBg)
                        .then(
                            if (isSelected) {
                                Modifier.border(0.7.dp, Color.White.copy(alpha = 0.45f), CircleShape)
                            } else Modifier
                        )
                        .clickable { onSelect(index) }
                        .padding(horizontal = 13.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                        tint = if (isSelected) Color.White else GlassColors.TextTertiary,
                        modifier = Modifier.size(18.dp)
                    )
                    if (isSelected) {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            ),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
