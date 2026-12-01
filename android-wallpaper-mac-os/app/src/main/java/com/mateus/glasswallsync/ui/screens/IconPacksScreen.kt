package com.mateus.glasswallsync.ui.screens

import android.content.Intent
import android.provider.Settings
import android.text.format.DateFormat
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.mateus.glasswallsync.iconpack.IconPackAccessibilityService
import com.mateus.glasswallsync.iconpack.IconPackEntry
import com.mateus.glasswallsync.iconpack.IconPackRepository
import com.mateus.glasswallsync.iconpack.IconPackRotationMode
import com.mateus.glasswallsync.iconpack.IconPackSettings
import com.mateus.glasswallsync.iconpack.IconPackSource
import com.mateus.glasswallsync.ui.components.AppleGlassCard
import com.mateus.glasswallsync.ui.components.AppleGlassPillButton
import com.mateus.glasswallsync.ui.components.AppleGlassSurface
import com.mateus.glasswallsync.ui.components.AppleGlassSwitch
import com.mateus.glasswallsync.ui.theme.GlassColors

private val iconIntervalOptions = listOf(
    6 to "6h",
    12 to "12h",
    24 to "24h"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IconPacksScreen(
    packs: List<IconPackEntry>,
    settings: IconPackSettings,
    logs: List<String>,
    repository: IconPackRepository,
    onToggleAutoRotate: (Boolean) -> Unit,
    onSelectIntervalHours: (Int) -> Unit,
    onSelectRotationMode: (IconPackRotationMode) -> Unit,
    onToggleMacAdb: (Boolean) -> Unit,
    onRotateNow: () -> Unit,
    onApplyPack: (IconPackEntry) -> Unit,
    onToggleQueue: (String) -> Unit,
    onAddCustomPack: (String, IconPackSource) -> Unit,
    onRemoveCustomPack: (String) -> Unit,
    onRefreshCatalog: () -> Unit
) {
    val context = LocalContext.current
    val accessibilityEnabled = remember(packs, settings) {
        IconPackAccessibilityService.isEnabled(context)
    }

    var newPackName by remember { mutableStateOf("") }
    var newPackSource by remember { mutableStateOf(IconPackSource.THEME_PARK) }

    val activePack = remember(packs, settings.activePackId) {
        packs.firstOrNull { it.id == settings.activePackId } ?: packs.firstOrNull()
    }
    val enabledCount = remember(packs) { packs.count { it.enabledInQueue } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 116.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Icon Packs 12h",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = "Samsung Themes • Theme Park • Icon Pack Studio",
                        style = MaterialTheme.typography.labelMedium,
                        color = GlassColors.TextTertiary
                    )
                }
                AppleGlassSurface(
                    cornerRadius = 50.dp,
                    tintAlpha = 0.2f,
                    modifier = Modifier.clickable { onRefreshCatalog() }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Recarregar pacotes",
                        tint = Color.White,
                        modifier = Modifier.padding(10.dp).size(19.dp)
                    )
                }
            }
        }

        // Schedule Overview Glass Card
        item {
            AppleGlassCard(cornerRadius = 28.dp, tintAlpha = 0.16f) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = "Troca Automática a cada ${settings.intervalHours}h",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "$enabledCount pacotes ativos na fila de rotação",
                            style = MaterialTheme.typography.labelMedium,
                            color = GlassColors.TextTertiary
                        )
                    }
                    AppleGlassSwitch(
                        checked = settings.autoRotateEnabled,
                        onCheckedChange = onToggleAutoRotate
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Current Pack & Next Schedule Pill
                AppleGlassSurface(cornerRadius = 20.dp, tintAlpha = 0.14f) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Pacote Atual: ${activePack?.name ?: "Nenhum selecionado"}",
                            style = MaterialTheme.typography.titleMedium
                        )
                        val nextLabel = if (settings.nextRotationMs > 0L) {
                            "Próxima troca: ${DateFormat.format("dd/MM HH:mm", settings.nextRotationMs)}"
                        } else {
                            "Próxima troca: agendada a cada ${settings.intervalHours}h"
                        }
                        Text(
                            text = nextLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = GlassColors.AppleCyan
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Rotation Mode + Interval Pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconPackRotationMode.entries.forEach { mode ->
                        AppleGlassPillButton(
                            text = mode.label,
                            icon = Icons.Rounded.AutoMode,
                            selected = settings.rotationMode == mode,
                            accentColor = GlassColors.AppleIndigo,
                            modifier = Modifier.weight(1f),
                            onClick = { onSelectRotationMode(mode) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    iconIntervalOptions.forEach { (hours, label) ->
                        AppleGlassPillButton(
                            text = label,
                            icon = Icons.Rounded.Schedule,
                            selected = settings.intervalHours == hours,
                            accentColor = GlassColors.AppleBlue,
                            modifier = Modifier.weight(1f),
                            onClick = { onSelectIntervalHours(hours) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                AppleGlassPillButton(
                    text = "Rotacionar e Aplicar Próximo Agora",
                    icon = Icons.Rounded.PlayArrow,
                    selected = true,
                    accentColor = GlassColors.AppleMint,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onRotateNow
                )
            }
        }

        // Automation Channels Card (Accessibility + Mac ADB)
        item {
            AppleGlassCard(cornerRadius = 26.dp, tintAlpha = 0.13f) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AccessibilityNew,
                        contentDescription = null,
                        tint = if (accessibilityEnabled) GlassColors.AppleMint else GlassColors.AppleAmber,
                        modifier = Modifier.size(19.dp)
                    )
                    Text(
                        text = "Aplicação Automática no Sistema",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (accessibilityEnabled) {
                        "Acessibilidade GlassWall ativa: troca pacotes no Theme Park e Samsung Themes automaticamente sem precisar do Mac."
                    } else {
                        "Ative a Acessibilidade para que a troca de 12h clique em Aplicar automaticamente no Theme Park / Samsung Themes mesmo longe do Mac."
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = GlassColors.TextSecondary
                )

                if (!accessibilityEnabled) {
                    Spacer(modifier = Modifier.height(10.dp))
                    AppleGlassPillButton(
                        text = "Ativar Acessibilidade GlassWall",
                        icon = Icons.Rounded.AccessibilityNew,
                        selected = true,
                        accentColor = GlassColors.AppleAmber,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            context.startActivity(
                                Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                            )
                        }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                        Text(
                            text = "Usar Ponte Mac ADB (Wi-Fi)",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Medium
                            )
                        )
                        Text(
                            text = "Prioriza automação ADB pelo Mac quando na rede local",
                            style = MaterialTheme.typography.labelMedium,
                            color = GlassColors.TextTertiary
                        )
                    }
                    AppleGlassSwitch(
                        checked = settings.useMacAdbBridge,
                        onCheckedChange = onToggleMacAdb
                    )
                }
            }
        }

        // Add Custom Theme Park / Samsung Themes Saved Name
        item {
            AppleGlassCard(cornerRadius = 26.dp, tintAlpha = 0.13f) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Apps,
                        contentDescription = null,
                        tint = GlassColors.AppleCyan,
                        modifier = Modifier.size(19.dp)
                    )
                    Text(
                        text = "Cadastrar Pacote Salvo",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Adicione o nome exato de pacotes salvos no Theme Park, Samsung Themes ou Icon Pack Studio para entrar na fila de 12h.",
                    style = MaterialTheme.typography.labelMedium,
                    color = GlassColors.TextTertiary
                )

                Spacer(modifier = Modifier.height(10.dp))

                AppleGlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 16.dp,
                    tintAlpha = 0.15f
                ) {
                    Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                        if (newPackName.isEmpty()) {
                            Text(
                                text = "Ex: VantaIcons, LiquidGlass, NeonRed...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = GlassColors.TextTertiary
                            )
                        }
                        BasicTextField(
                            value = newPackName,
                            onValueChange = { newPackName = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                            cursorBrush = SolidColor(GlassColors.AppleCyan),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        IconPackSource.THEME_PARK,
                        IconPackSource.SAMSUNG_THEMES,
                        IconPackSource.ICON_PACK_STUDIO
                    ).forEach { src ->
                        AppleGlassPillButton(
                            text = src.label,
                            selected = newPackSource == src,
                            accentColor = GlassColors.AppleCyan,
                            onClick = { newPackSource = src }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                AppleGlassPillButton(
                    text = "Adicionar à Fila 12h",
                    icon = Icons.Rounded.Add,
                    selected = newPackName.isNotBlank(),
                    accentColor = GlassColors.AppleBlue,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        if (newPackName.isNotBlank()) {
                            onAddCustomPack(newPackName, newPackSource)
                            newPackName = ""
                        }
                    }
                )
            }
        }

        // Discovered & Queued Packs
        items(packs, key = { it.id }) { entry ->
            val isActive = entry.id == settings.activePackId
            val iconBitmap = remember(entry.packageName) {
                repository.loadAppIcon(entry.packageName)?.toBitmap(96, 96)?.asImageBitmap()
            }

            AppleGlassCard(
                cornerRadius = 22.dp,
                tintAlpha = if (isActive) 0.20f else 0.12f,
                contentPadding = 14.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (iconBitmap != null) {
                        Image(
                            bitmap = iconBitmap,
                            contentDescription = entry.name,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Apps,
                                contentDescription = null,
                                tint = Color.White
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = entry.name,
                                style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (isActive) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Ativo",
                                    tint = GlassColors.AppleMint,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Text(
                            text = "${entry.source.label} • ${entry.packageName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = GlassColors.TextTertiary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (entry.isCustomEntry) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Remover",
                            tint = GlassColors.TextTertiary,
                            modifier = Modifier
                                .size(20.dp)
                                .clickable { onRemoveCustomPack(entry.id) }
                        )
                    }

                    // Toggle inclusion in 12h rotation
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(
                                if (entry.enabledInQueue) GlassColors.AppleMint.copy(alpha = 0.85f)
                                else Color.White.copy(alpha = 0.12f)
                            )
                            .border(1.dp, Color.White.copy(alpha = 0.45f), CircleShape)
                            .clickable { onToggleQueue(entry.id) }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppleGlassPillButton(
                        text = "Aplicar Agora",
                        icon = Icons.Rounded.PlayArrow,
                        selected = false,
                        modifier = Modifier.weight(1f),
                        onClick = { onApplyPack(entry) }
                    )
                    AppleGlassPillButton(
                        text = if (entry.enabledInQueue) "Na Fila 12h" else "Fora da Fila",
                        selected = entry.enabledInQueue,
                        accentColor = GlassColors.AppleBlue,
                        modifier = Modifier.weight(0.95f),
                        onClick = { onToggleQueue(entry.id) }
                    )
                }
            }
        }

        if (logs.isNotEmpty()) {
            item {
                AppleGlassCard(cornerRadius = 24.dp, tintAlpha = 0.11f) {
                    Text(
                        text = "Histórico de Icon Packs",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    logs.take(5).forEach { line ->
                        Text(
                            text = line,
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
