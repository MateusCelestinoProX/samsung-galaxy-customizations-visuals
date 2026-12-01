package com.mateus.glasswallsync.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Storage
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mateus.glasswallsync.data.AppSettings
import com.mateus.glasswallsync.data.CropMode
import com.mateus.glasswallsync.data.MacStatus
import com.mateus.glasswallsync.ui.components.AppleGlassCard
import com.mateus.glasswallsync.ui.components.AppleGlassPillButton
import com.mateus.glasswallsync.ui.components.AppleGlassSurface
import com.mateus.glasswallsync.ui.components.AppleGlassSwitch
import com.mateus.glasswallsync.ui.theme.GlassColors

private val intervalOptions = listOf(
    30 to "30s",
    60 to "1 min",
    300 to "5 min",
    900 to "15 min",
    1800 to "30 min",
    3600 to "1 hora"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    macStatus: MacStatus,
    totalWallpapers: Int,
    totalBytes: Long,
    onUpdateMacHost: (String) -> Unit,
    onToggleAutoDiscovery: (Boolean) -> Unit,
    onToggleAutoService: (Boolean) -> Unit,
    onToggleDeterministicFallback: (Boolean) -> Unit,
    onSelectInterval: (Int) -> Unit,
    onSelectCropMode: (CropMode) -> Unit,
    onTestMacConnection: () -> Unit
) {
    var hostInput by remember(settings.macHost) { mutableStateOf(settings.macHost) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 116.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Ajustes & Ponte Mac",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "Controle da sincronização nativa e qualidade de exibição",
                    style = MaterialTheme.typography.labelMedium,
                    color = GlassColors.TextTertiary
                )
            }
        }

        // macOS Bridge Config
        item {
            AppleGlassCard(cornerRadius = 26.dp, tintAlpha = 0.14f) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LaptopMac,
                        contentDescription = null,
                        tint = GlassColors.AppleCyan,
                        modifier = Modifier.size(19.dp)
                    )
                    Text(
                        text = "Conexão com Apple macOS",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "IP / Porta da Ponte Mac (LAN ou Tailscale)",
                    style = MaterialTheme.typography.labelMedium,
                    color = GlassColors.TextTertiary
                )
                Spacer(modifier = Modifier.height(6.dp))

                AppleGlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 16.dp,
                    tintAlpha = 0.15f
                ) {
                    BasicTextField(
                        value = hostInput,
                        onValueChange = {
                            hostInput = it
                            onUpdateMacHost(it)
                        },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Medium
                        ),
                        cursorBrush = SolidColor(GlassColors.AppleCyan),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = "Descoberta Automática Bonjour",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Medium
                            )
                        )
                        Text(
                            text = "Localiza o Mac automaticamente no Wi-Fi via mDNS",
                            style = MaterialTheme.typography.labelMedium,
                            color = GlassColors.TextTertiary
                        )
                    }
                    AppleGlassSwitch(
                        checked = settings.autoDiscovery,
                        onCheckedChange = onToggleAutoDiscovery
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                AppleGlassPillButton(
                    text = if (macStatus.connected) {
                        "Conectado • ${macStatus.macHostname}"
                    } else {
                        "Testar Conexão com Mac"
                    },
                    icon = Icons.Rounded.NetworkCheck,
                    selected = macStatus.connected,
                    accentColor = GlassColors.AppleMint,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onTestMacConnection
                )
            }
        }

        // Dynamic Interval Card
        item {
            AppleGlassCard(cornerRadius = 26.dp, tintAlpha = 0.13f) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = GlassColors.AppleBlue,
                        modifier = Modifier.size(19.dp)
                    )
                    Text(
                        text = "Intervalo de Rotação Dinâmica",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Usado no modo Aleatório Dinâmico e no Fallback Sincronizado quando fora do Wi-Fi",
                    style = MaterialTheme.typography.labelMedium,
                    color = GlassColors.TextTertiary
                )
                Spacer(modifier = Modifier.height(12.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    intervalOptions.forEach { (sec, label) ->
                        AppleGlassPillButton(
                            text = label,
                            selected = settings.intervalSeconds == sec,
                            accentColor = GlassColors.AppleBlue,
                            onClick = { onSelectInterval(sec) }
                        )
                    }
                }
            }
        }

        // Crop / Aspect Framing
        item {
            AppleGlassCard(cornerRadius = 26.dp, tintAlpha = 0.13f) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AspectRatio,
                        contentDescription = null,
                        tint = GlassColors.AppleIndigo,
                        modifier = Modifier.size(19.dp)
                    )
                    Text(
                        text = "Enquadramento de Alta Definição",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CropMode.entries.forEach { crop ->
                        val selected = settings.cropMode == crop
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (selected) GlassColors.AppleIndigo.copy(alpha = 0.28f)
                                    else Color.White.copy(alpha = 0.08f)
                                )
                                .border(
                                    0.85.dp,
                                    if (selected) GlassColors.AppleIndigo.copy(alpha = 0.85f)
                                    else Color.White.copy(alpha = 0.22f),
                                    RoundedCornerShape(16.dp)
                                )
                                .clickable { onSelectCropMode(crop) }
                                .padding(13.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = crop.label,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                                Text(
                                    text = crop.description,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = GlassColors.TextTertiary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Background & Deterministic Switches
        item {
            AppleGlassCard(cornerRadius = 26.dp, tintAlpha = 0.13f) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = "Serviço Contínuo em 2º Plano",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Medium
                            )
                        )
                        Text(
                            text = "Mantém a sincronização instantânea ativa mesmo com o app fechado",
                            style = MaterialTheme.typography.labelMedium,
                            color = GlassColors.TextTertiary
                        )
                    }
                    AppleGlassSwitch(
                        checked = settings.autoStartService,
                        onCheckedChange = onToggleAutoService
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = "Fallback Determinístico Offline",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Medium
                            )
                        )
                        Text(
                            text = "Quando longe do Mac, mantém a rotação sincronizada por janela de tempo",
                            style = MaterialTheme.typography.labelMedium,
                            color = GlassColors.TextTertiary
                        )
                    }
                    AppleGlassSwitch(
                        checked = settings.deterministicFallback,
                        onCheckedChange = onToggleDeterministicFallback
                    )
                }
            }
        }

        // Injected Bundle Summary
        item {
            val totalMb = String.format("%.0f MB", totalBytes / (1024.0 * 1024.0))
            AppleGlassCard(cornerRadius = 24.dp, tintAlpha = 0.11f) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Storage,
                        contentDescription = null,
                        tint = GlassColors.AppleMint,
                        modifier = Modifier.size(19.dp)
                    )
                    Text(
                        text = "Acervo Injetado no APK",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "$totalWallpapers imagens originais de ~/Documents/wallpaper ($totalMb) embutidas nativamente dentro do pacote Android, com suporte automático para baixar novas imagens adicionadas ao Mac.",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                    color = GlassColors.TextSecondary
                )
            }
        }
    }
}
