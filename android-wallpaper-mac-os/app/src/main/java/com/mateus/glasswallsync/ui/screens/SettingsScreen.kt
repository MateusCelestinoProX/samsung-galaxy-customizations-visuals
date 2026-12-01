package com.mateus.glasswallsync.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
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
    60 to "1m",
    300 to "5m",
    900 to "15m",
    1800 to "30m",
    3600 to "1h"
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
    val totalMb = remember(totalBytes) { String.format("%.0f MB", totalBytes / (1024.0 * 1024.0)) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(text = "Ajustes", style = MaterialTheme.typography.headlineMedium)
        }

        // Mac Host
        item {
            AppleGlassCard(cornerRadius = 12.dp, contentPadding = 14.dp) {
                Text(text = "Host macOS", style = MaterialTheme.typography.labelMedium)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppleGlassSurface(modifier = Modifier.weight(1f), cornerRadius = 8.dp) {
                        BasicTextField(
                            value = hostInput,
                            onValueChange = {
                                hostInput = it
                                onUpdateMacHost(it)
                            },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                            cursorBrush = SolidColor(Color.White),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                    AppleGlassPillButton(
                        text = if (macStatus.connected) "Online" else "Testar",
                        selected = macStatus.connected,
                        onClick = onTestMacConnection
                    )
                }
            }
        }

        // Interval
        item {
            AppleGlassCard(cornerRadius = 12.dp, contentPadding = 14.dp) {
                Text(text = "Intervalo", style = MaterialTheme.typography.labelMedium)
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    intervalOptions.forEach { (sec, label) ->
                        AppleGlassPillButton(
                            text = label,
                            selected = settings.intervalSeconds == sec,
                            onClick = { onSelectInterval(sec) }
                        )
                    }
                }
            }
        }

        // Framing
        item {
            AppleGlassCard(cornerRadius = 12.dp, contentPadding = 14.dp) {
                Text(text = "Enquadramento", style = MaterialTheme.typography.labelMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CropMode.entries.forEach { crop ->
                        AppleGlassPillButton(
                            text = crop.label,
                            selected = settings.cropMode == crop,
                            modifier = Modifier.weight(1f),
                            onClick = { onSelectCropMode(crop) }
                        )
                    }
                }
            }
        }

        // Toggles
        item {
            AppleGlassCard(cornerRadius = 12.dp, contentPadding = 0.dp) {
                MinimalSwitchRow(
                    label = "Descoberta mDNS",
                    checked = settings.autoDiscovery,
                    onCheckedChange = onToggleAutoDiscovery
                )
                HorizontalDivider(thickness = 0.5.dp, color = GlassColors.Hairline)
                MinimalSwitchRow(
                    label = "Serviço em 2º plano",
                    checked = settings.autoStartService,
                    onCheckedChange = onToggleAutoService
                )
                HorizontalDivider(thickness = 0.5.dp, color = GlassColors.Hairline)
                MinimalSwitchRow(
                    label = "Fallback offline",
                    checked = settings.deterministicFallback,
                    onCheckedChange = onToggleDeterministicFallback
                )
            }
        }

        item {
            Text(
                text = "$totalWallpapers papéis de parede embutidos ($totalMb)",
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }
}

@Composable
private fun MinimalSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(color = Color.White)
        )
        AppleGlassSwitch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
