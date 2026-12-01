package com.mateus.glasswallsync.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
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
    shaderId: String,
    speedSec: Int,
    blurPx: Int,
    dimPercent: Int,
    suspended: Boolean,
    modifier: Modifier = Modifier
) {
    BinauralShaderBackdrop(
        shaderId = shaderId,
        speedSec = speedSec,
        blurPx = blurPx,
        dimPercent = dimPercent,
        suspended = suspended,
        modifier = modifier
    )
}

@Composable
fun AppleGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 12.dp,
    tintAlpha: Float = 0f,
    onClick: (() -> Unit)? = null,
    contentPadding: Dp = 14.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val clickMod = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    Column(
        modifier = modifier
            .clip(shape)
            .background(GlassColors.Surface)
            .border(0.6.dp, GlassColors.Hairline, shape)
            .then(clickMod)
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun AppleGlassSurface(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 10.dp,
    tintAlpha: Float = 0f,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .clip(shape)
            .background(GlassColors.SurfaceAlt)
            .border(0.6.dp, GlassColors.Hairline, shape),
        content = content
    )
}

@Composable
fun AppleGlassPillButton(
    text: String,
    icon: ImageVector? = null,
    selected: Boolean = false,
    accentColor: Color = GlassColors.White,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bg by animateColorAsState(
        targetValue = if (selected) Color.White else GlassColors.SurfaceAlt,
        animationSpec = tween(150),
        label = "minBtnBg"
    )
    val fg = if (selected) Color.Black else Color.White
    val shape = RoundedCornerShape(10.dp)

    Row(
        modifier = modifier
            .clip(shape)
            .background(bg)
            .border(
                width = 0.6.dp,
                color = if (selected) Color.White else GlassColors.Hairline,
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(
                color = fg,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                fontSize = 12.sp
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
        targetValue = if (checked) Color.White else Color(0xFF1E1E22),
        animationSpec = tween(150),
        label = "minSwitchTrack"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 20.dp else 2.dp,
        animationSpec = tween(150),
        label = "minSwitchThumb"
    )
    val thumbColor = if (checked) Color.Black else Color(0xFF8E8E93)

    Box(
        modifier = modifier
            .width(44.dp)
            .height(24.dp)
            .clip(CircleShape)
            .background(trackColor)
            .border(0.6.dp, if (checked) Color.White else GlassColors.Hairline, CircleShape)
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(19.dp)
                .clip(CircleShape)
                .background(thumbColor)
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
    // Keeps previous decoded bitmap visible while decoding next -> silky zero-flicker crossfade
    var rendered by remember(reqWidth, reqHeight, cachePrefix) {
        mutableStateOf<Pair<String, Bitmap>?>(null)
    }

    LaunchedEffect(item.filename, reqWidth, reqHeight, cachePrefix) {
        val loaded = repository.loadScaledBitmap(item, reqWidth, reqHeight, cachePrefix)
        if (loaded != null) {
            rendered = item.filename to loaded
        }
    }

    Crossfade(
        targetState = rendered,
        animationSpec = tween(durationMillis = 750),
        modifier = modifier,
        label = "wallpaperSmoothCrossfade"
    ) { state ->
        val bmp = state?.second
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
                    .background(GlassColors.SurfaceAlt)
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
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0x3D040406))
    ) {
        HorizontalDivider(thickness = 0.5.dp, color = GlassColors.Hairline)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEachIndexed { index, tab ->
                val isSelected = index == selectedIndex
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onSelect(index) }
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                        tint = if (isSelected) Color.White else GlassColors.TextTertiary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (isSelected) Color.White else GlassColors.TextTertiary,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            fontSize = 11.sp
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }
}
