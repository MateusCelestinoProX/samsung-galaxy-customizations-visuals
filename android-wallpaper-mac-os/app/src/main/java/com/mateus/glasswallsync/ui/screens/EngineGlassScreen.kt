package com.mateus.glasswallsync.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mateus.glasswallsync.data.AppSettings
import com.mateus.glasswallsync.data.WallpaperItem
import com.mateus.glasswallsync.ui.components.AppleGlassCard
import com.mateus.glasswallsync.ui.components.AppleGlassPillButton
import com.mateus.glasswallsync.ui.components.AppleGlassSurface
import com.mateus.glasswallsync.ui.theme.GlassColors

@Composable
fun EngineGlassScreen(
    settings: AppSettings,
    activeItem: WallpaperItem?,
    isApplying: Boolean,
    isLiveEngineActive: Boolean,
    onToggleEngine: (Boolean) -> Unit,
    onActivateLiveCinema: () -> Unit,
    onNextWallpaper: () -> Unit
) {
    val enabled = settings.engineEnabled
    val easing = remember { CubicBezierEasing(0.22f, 1.0f, 0.36f, 1.0f) }

    val orbScale by animateFloatAsState(
        targetValue = if (enabled) 1f else 0.93f,
        animationSpec = tween(durationMillis = 550, easing = easing),
        label = "orbScale"
    )
    val haloColor by animateColorAsState(
        targetValue = if (enabled) Color(0x4422C55E) else Color(0x18FFFFFF),
        animationSpec = tween(durationMillis = 600, easing = easing),
        label = "haloColor"
    )
    val borderColor by animateColorAsState(
        targetValue = if (enabled) Color(0x99FFFFFF) else Color(0x2EFFFFFF),
        animationSpec = tween(durationMillis = 500, easing = easing),
        label = "orbBorder"
    )
    val iconTint by animateColorAsState(
        targetValue = if (enabled) Color.White else GlassColors.TextTertiary,
        animationSpec = tween(durationMillis = 450, easing = easing),
        label = "iconTint"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Minimal Glass Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Engine Glass",
                    style = MaterialTheme.typography.headlineMedium
                )
                AppleGlassSurface(cornerRadius = 20.dp) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (enabled) GlassColors.AppleMint else GlassColors.TextTertiary)
                        )
                        Text(
                            text = if (enabled) "Ativa" else "Desativada",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (enabled) Color.White else GlassColors.TextTertiary,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }
            }
        }

        // Central Liquid Glass Master Power Control
        item {
            AppleGlassCard(
                cornerRadius = 24.dp,
                contentPadding = 24.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (enabled) "MOTOR EM EXECUÇÃO" else "MOTOR EM REPOUSO TOTAL",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 1.2.sp,
                            color = if (enabled) GlassColors.AppleMint else GlassColors.TextTertiary,
                            fontWeight = FontWeight.SemiBold
                        )
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    // Tactile Liquid Glass Orb Button
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(196.dp)
                            .graphicsLayer {
                                scaleX = orbScale
                                scaleY = orbScale
                            }
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(haloColor, Color.Transparent)
                                )
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                onToggleEngine(!enabled)
                            }
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(152.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        colors = if (enabled) {
                                            listOf(Color(0x52FFFFFF), Color(0x1C141418), Color(0x400A0A0E))
                                        } else {
                                            listOf(Color(0x22FFFFFF), Color(0x5508080A), Color(0x66040406))
                                        }
                                    )
                                )
                                .border(1.1.dp, borderColor, CircleShape)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PowerSettingsNew,
                                    contentDescription = if (enabled) "Desativar Engine" else "Ativar Engine",
                                    tint = iconTint,
                                    modifier = Modifier.size(44.dp)
                                )
                                Text(
                                    text = if (enabled) "DESATIVAR" else "ATIVAR",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = if (enabled) Color.White else GlassColors.TextTertiary,
                                        fontWeight = FontWeight.SemiBold,
                                        letterSpacing = 1.sp
                                    )
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = if (enabled) {
                            "Consumo mínimo ativo: sem serviço contínuo, sem notificações e 0% GPU com tela desligada."
                        } else {
                            "Toda a engine está desligada. Alarmes, sincronia Mac, shaders e workers estão parados (0% recursos)."
                        },
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = GlassColors.TextSecondary,
                            fontSize = 12.sp
                        ),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppleGlassPillButton(
                            text = if (isLiveEngineActive) "Cinema 60fps Ativo" else "Ativar Cinema 60fps",
                            icon = Icons.Rounded.AutoAwesome,
                            selected = isLiveEngineActive,
                            modifier = Modifier.weight(1f),
                            onClick = onActivateLiveCinema
                        )
                        AppleGlassPillButton(
                            text = if (isApplying) "Aplicando..." else "Trocar",
                            icon = Icons.Rounded.Shuffle,
                            selected = false,
                            modifier = Modifier.weight(0.7f),
                            onClick = { if (enabled && !isApplying) onNextWallpaper() }
                        )
                    }
                }
            }
        }

        // Glass Telemetry Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlassMetricTile(
                        title = "Notificações",
                        value = "Desativadas",
                        subtitle = "Silêncio absoluto",
                        modifier = Modifier.weight(1f)
                    )
                    GlassMetricTile(
                        title = "Segundo Plano",
                        value = if (enabled) "Zero Polling" else "0% Parado",
                        subtitle = if (enabled) "Alarme passivo sem wakeup" else "Engine offline",
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlassMetricTile(
                        title = "Transição",
                        value = when {
                            isLiveEngineActive -> "Cinema 2.2s"
                            settings.smoothTransition -> "Gradual 1.6s"
                            else -> "Direta"
                        },
                        subtitle = if (isLiveEngineActive) "Cross-dissolve hardware" else "Modo atômico OneUI",
                        modifier = Modifier.weight(1f)
                    )
                    GlassMetricTile(
                        title = "Wallpaper Atual",
                        value = activeItem?.badge ?: "5K",
                        subtitle = activeItem?.title ?: "Pronto",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun GlassMetricTile(
    title: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    AppleGlassCard(
        cornerRadius = 14.dp,
        contentPadding = 12.dp,
        modifier = modifier
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = GlassColors.TextTertiary,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = GlassColors.TextTertiary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
