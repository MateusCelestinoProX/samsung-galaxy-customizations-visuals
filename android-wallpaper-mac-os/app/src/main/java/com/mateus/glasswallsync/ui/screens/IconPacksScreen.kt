package com.mateus.glasswallsync.ui.screens

import android.content.Intent
import android.provider.Settings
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

private val iconIntervalOptions = listOf(6 to "6h", 12 to "12h", 24 to "24h")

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
    onRefreshCatalog: () -> Unit,
    onScanSource: (IconPackSource) -> Unit,
    onOpenSourceApp: (IconPackSource) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var accessibilityEnabled by remember {
        mutableStateOf(IconPackAccessibilityService.isEnabled(context))
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                accessibilityEnabled = IconPackAccessibilityService.isEnabled(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var newPackName by remember { mutableStateOf("") }
    var newPackSource by remember { mutableStateOf(IconPackSource.THEME_PARK) }
    var selectedFilter by remember { mutableStateOf<IconPackSource?>(null) }
    val activePack = remember(packs, settings.activePackId) {
        packs.firstOrNull { it.id == settings.activePackId } ?: packs.firstOrNull()
    }
    val filteredPacks = remember(packs, selectedFilter) {
        if (selectedFilter == null) packs else packs.filter { it.source == selectedFilter }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Ícones", style = MaterialTheme.typography.headlineMedium)
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Recarregar",
                    tint = GlassColors.TextSecondary,
                    modifier = Modifier
                        .size(20.dp)
                        .clickable { onRefreshCatalog() }
                )
            }
        }

        // Minimal 12h Rotation Control
        item {
            AppleGlassCard(cornerRadius = 12.dp, contentPadding = 14.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Troca a cada ${settings.intervalHours}h",
                            style = MaterialTheme.typography.titleMedium
                        )
                        val nextInfo = if (settings.nextRotationMs > 0L) {
                            "${activePack?.name ?: "—"} • Próx: ${DateFormat.format("dd/MM HH:mm", settings.nextRotationMs)}"
                        } else {
                            activePack?.name ?: "Fila vazia"
                        }
                        Text(text = nextInfo, style = MaterialTheme.typography.labelMedium)
                    }
                    AppleGlassSwitch(
                        checked = settings.autoRotateEnabled,
                        onCheckedChange = onToggleAutoRotate
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconPackRotationMode.entries.forEach { mode ->
                        AppleGlassPillButton(
                            text = mode.label,
                            selected = settings.rotationMode == mode,
                            modifier = Modifier.weight(1f),
                            onClick = { onSelectRotationMode(mode) }
                        )
                    }
                    iconIntervalOptions.forEach { (hours, label) ->
                        AppleGlassPillButton(
                            text = label,
                            selected = settings.intervalHours == hours,
                            modifier = Modifier.weight(0.65f),
                            onClick = { onSelectIntervalHours(hours) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                AppleGlassPillButton(
                    text = "Trocar Agora",
                    icon = Icons.Rounded.PlayArrow,
                    selected = true,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onRotateNow
                )
            }
        }

        // Compact Accessibility & Mac ADB row
        item {
            AppleGlassCard(cornerRadius = 12.dp, contentPadding = 14.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Ponte Mac ADB",
                        style = MaterialTheme.typography.bodyMedium.copy(color = Color.White)
                    )
                    AppleGlassSwitch(
                        checked = settings.useMacAdbBridge,
                        onCheckedChange = onToggleMacAdb
                    )
                }

                if (!accessibilityEnabled) {
                    Spacer(modifier = Modifier.height(10.dp))
                    AppleGlassPillButton(
                        text = "Ativar Acessibilidade (Auto-Aplicar sem PC)",
                        selected = false,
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
            }
        }

        // Source Sync & Quick Launch (Samsung Themes, Icon Pack Studio, Theme Park)
        item {
            AppleGlassCard(cornerRadius = 12.dp, contentPadding = 14.dp) {
                Text(
                    text = "Sincronizar Catálogos (${packs.size} opções)",
                    style = MaterialTheme.typography.titleSmall.copy(color = Color.White)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        IconPackSource.SAMSUNG_THEMES to "Sync Samsung",
                        IconPackSource.ICON_PACK_STUDIO to "Sync IPS",
                        IconPackSource.THEME_PARK to "Sync TP"
                    ).forEach { (src, label) ->
                        AppleGlassPillButton(
                            text = label,
                            selected = false,
                            modifier = Modifier.weight(1f),
                            onClick = { onScanSource(src) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        IconPackSource.SAMSUNG_THEMES to "Abrir Themes",
                        IconPackSource.ICON_PACK_STUDIO to "Abrir IPS",
                        IconPackSource.THEME_PARK to "Abrir TP"
                    ).forEach { (src, label) ->
                        AppleGlassPillButton(
                            text = label,
                            selected = false,
                            modifier = Modifier.weight(1f),
                            onClick = { onOpenSourceApp(src) }
                        )
                    }
                }
            }
        }

        // Source Filter Pills
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AppleGlassPillButton(
                    text = "Todos",
                    selected = selectedFilter == null,
                    modifier = Modifier.weight(0.9f),
                    onClick = { selectedFilter = null }
                )
                listOf(
                    IconPackSource.THEME_PARK to "TP",
                    IconPackSource.SAMSUNG_THEMES to "Samsung",
                    IconPackSource.ICON_PACK_STUDIO to "IPS",
                    IconPackSource.INSTALLED_APK to "APKs"
                ).forEach { (src, label) ->
                    AppleGlassPillButton(
                        text = label,
                        selected = selectedFilter == src,
                        modifier = Modifier.weight(1f),
                        onClick = { selectedFilter = src }
                    )
                }
            }
        }

        // Minimal Add Saved Pack Row
        item {
            AppleGlassCard(cornerRadius = 12.dp, contentPadding = 12.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppleGlassSurface(
                        modifier = Modifier.weight(1f),
                        cornerRadius = 8.dp
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                            if (newPackName.isEmpty()) {
                                Text(
                                    text = "Nome no Theme Park / Samsung...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = GlassColors.TextTertiary
                                )
                            }
                            BasicTextField(
                                value = newPackName,
                                onValueChange = { newPackName = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                                cursorBrush = SolidColor(Color.White),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    AppleGlassPillButton(
                        text = "Add",
                        icon = Icons.Rounded.Add,
                        selected = newPackName.isNotBlank(),
                        onClick = {
                            if (newPackName.isNotBlank()) {
                                onAddCustomPack(newPackName, newPackSource)
                                newPackName = ""
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        IconPackSource.THEME_PARK to "Theme Park",
                        IconPackSource.SAMSUNG_THEMES to "Samsung",
                        IconPackSource.ICON_PACK_STUDIO to "IPS"
                    ).forEach { (src, shortLabel) ->
                        AppleGlassPillButton(
                            text = shortLabel,
                            selected = newPackSource == src,
                            modifier = Modifier.weight(1f),
                            onClick = { newPackSource = src }
                        )
                    }
                }
            }
        }

        // Compact Pack Rows
        items(filteredPacks, key = { it.id }) { entry ->
            val isActive = entry.id == settings.activePackId
            AppleGlassCard(cornerRadius = 10.dp, contentPadding = 12.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(if (entry.enabledInQueue) Color.White else Color.Transparent)
                            .border(
                                1.dp,
                                if (entry.enabledInQueue) Color.White else GlassColors.Hairline,
                                CircleShape
                            )
                            .clickable { onToggleQueue(entry.id) }
                    )

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = entry.name,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Color.White,
                                fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium,
                                fontSize = 14.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = entry.source.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = GlassColors.TextTertiary
                        )
                    }

                    if (entry.isCustomEntry) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Remover",
                            tint = GlassColors.TextTertiary,
                            modifier = Modifier
                                .size(18.dp)
                                .clickable { onRemoveCustomPack(entry.id) }
                        )
                    }

                    AppleGlassPillButton(
                        text = if (isActive) "Ativo" else "Aplicar",
                        selected = isActive,
                        onClick = { onApplyPack(entry) }
                    )
                }
            }
        }
    }
}
