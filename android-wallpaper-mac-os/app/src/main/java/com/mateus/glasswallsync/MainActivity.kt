package com.mateus.glasswallsync

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesomeMosaic
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.mateus.glasswallsync.data.SyncMode
import com.mateus.glasswallsync.data.WallpaperItem
import com.mateus.glasswallsync.iconpack.IconPackRotationWorker
import com.mateus.glasswallsync.ui.components.AppleGlassBackdrop
import com.mateus.glasswallsync.ui.components.AppleGlassDock
import com.mateus.glasswallsync.ui.components.AppleGlassSurface
import com.mateus.glasswallsync.ui.components.BinauralShaderBridge
import com.mateus.glasswallsync.ui.components.DockTab
import com.mateus.glasswallsync.ui.screens.GalleryScreen
import com.mateus.glasswallsync.ui.screens.IconPacksScreen
import com.mateus.glasswallsync.ui.screens.SettingsScreen
import com.mateus.glasswallsync.ui.screens.SyncHomeScreen
import com.mateus.glasswallsync.ui.screens.WallpaperPreviewDialog
import com.mateus.glasswallsync.ui.theme.GlassWallTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    private val shadersSuspendedFlow = MutableStateFlow(false)

    // Regra Binaural Pro: suspende WebGL shaders com 0% GPU/CPU imediatamente quando a tela desliga
    private val screenStateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_SCREEN_OFF -> {
                    shadersSuspendedFlow.value = true
                    BinauralShaderBridge.setSuspended(true)
                }
                Intent.ACTION_SCREEN_ON -> {
                    shadersSuspendedFlow.value = false
                    BinauralShaderBridge.setSuspended(false)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        requestBatteryExemptionIfNeeded()

        val screenFilter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(screenStateReceiver, screenFilter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            registerReceiver(screenStateReceiver, screenFilter)
        }

        val app = application as GlassWallApp
        app.coordinator.ensureBackgroundSyncRunning()

        setContent {
            val shadersSuspended by shadersSuspendedFlow.collectAsState()
            GlassWallTheme {
                GlassWallRoot(app = app, shadersSuspended = shadersSuspended)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        shadersSuspendedFlow.value = true
        BinauralShaderBridge.setSuspended(true)
    }

    override fun onResume() {
        super.onResume()
        shadersSuspendedFlow.value = false
        BinauralShaderBridge.setSuspended(false)
    }

    override fun onDestroy() {
        runCatching { unregisterReceiver(screenStateReceiver) }
        super.onDestroy()
    }

    private fun requestBatteryExemptionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val pm = getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return
            if (!pm.isIgnoringBatteryOptimizations(packageName)) {
                val prefs = getSharedPreferences("glasswall_prefs", Context.MODE_PRIVATE)
                if (!prefs.getBoolean("batteryPromptShown", false)) {
                    prefs.edit().putBoolean("batteryPromptShown", true).apply()
                    runCatching {
                        startActivity(
                            Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                                data = Uri.parse("package:$packageName")
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GlassWallRoot(app: GlassWallApp, shadersSuspended: Boolean) {
    val scope = rememberCoroutineScope()
    val wallpapers by app.repository.wallpapers.collectAsState()
    val settings by app.repository.settings.collectAsState()
    val macStatus by app.repository.macStatus.collectAsState()
    val syncLogs by app.repository.syncLog.collectAsState()
    val isApplying by app.coordinator.isApplying.collectAsState()
    val iconPacks by app.iconPackRepository.packs.collectAsState()
    val iconSettings by app.iconPackRepository.settings.collectAsState()
    val iconLogs by app.iconPackRepository.logs.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    var previewItem by remember { mutableStateOf<WallpaperItem?>(null) }
    var toastMessage by remember { mutableStateOf<String?>(null) }

    val activeItem = remember(wallpapers, settings.currentWallpaperFilename) {
        wallpapers.firstOrNull { it.filename == settings.currentWallpaperFilename }
            ?: wallpapers.firstOrNull()
    }

    val totalBytes = remember(wallpapers) {
        wallpapers.sumOf { it.sizeBytes }
    }

    LaunchedEffect(Unit) {
        if (settings.syncMode == SyncMode.MAC_LIVE_SYNC) {
            app.coordinator.macClient.startDiscovery()
            app.coordinator.syncTick(forceApply = false)
        }
    }

    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            delay(2600)
            toastMessage = null
        }
    }

    val tabs = remember {
        listOf(
            DockTab(0, "Sincronia", Icons.Rounded.Sync),
            DockTab(1, "Miniaturas", Icons.Rounded.AutoAwesomeMosaic),
            DockTab(2, "Ícones", Icons.Rounded.Apps),
            DockTab(3, "Ajustes", Icons.Rounded.Tune)
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Motores WebGL nativos do Binaural Pro (37 Shaders + OGL + Adaptive DPR + PowerSave)
        AppleGlassBackdrop(
            shaderId = settings.shaderId,
            speedSec = settings.shaderSpeedSec,
            blurPx = settings.shaderBlurPx,
            dimPercent = settings.shaderDimPercent,
            suspended = shadersSuspended || previewItem != null
        )

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0)
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .statusBarsPadding()
            ) {
                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "tabContent"
                ) { tab ->
                    when (tab) {
                        0 -> SyncHomeScreen(
                            activeItem = activeItem,
                            totalWallpapers = wallpapers.size,
                            settings = settings,
                            macStatus = macStatus,
                            syncLogs = syncLogs,
                            isApplying = isApplying,
                            repository = app.repository,
                            onSyncNow = {
                                scope.launch {
                                    app.coordinator.syncTick(forceApply = true)
                                    toastMessage = when (settings.syncMode) {
                                        SyncMode.MAC_LIVE_SYNC ->
                                            if (app.repository.macStatus.value.connected) "Sincronizado com o Mac!"
                                            else "Aplicado no modo autônomo"
                                        else -> "Aplicado (${settings.syncMode.label})"
                                    }
                                }
                            },
                            onNextRandom = {
                                scope.launch {
                                    app.coordinator.skipNext()
                                    toastMessage = "Próximo papel de parede aplicado"
                                }
                            },
                            onSelectMode = { mode ->
                                app.repository.updateSettings { it.copy(syncMode = mode) }
                                app.coordinator.ensureBackgroundSyncRunning()
                                scope.launch { app.coordinator.syncTick(forceApply = false) }
                            },
                            onSelectTarget = { target ->
                                app.repository.updateSettings { it.copy(target = target) }
                                toastMessage = "Alvo: ${target.label}"
                            },
                            onOpenPreview = { item -> previewItem = item }
                        )

                        1 -> GalleryScreen(
                            wallpapers = wallpapers,
                            activeFilename = activeItem?.filename.orEmpty(),
                            currentMode = settings.syncMode,
                            isApplying = isApplying,
                            repository = app.repository,
                            onApplyFixed = { item ->
                                scope.launch {
                                    val res = app.coordinator.applySpecific(item, settings.target, lockManual = true)
                                    toastMessage = if (res.isSuccess) {
                                        "Fixado: ${item.title}"
                                    } else {
                                        "Erro: ${res.exceptionOrNull()?.message}"
                                    }
                                }
                            },
                            onOpenPreview = { item -> previewItem = item }
                        )

                        2 -> IconPacksScreen(
                            packs = iconPacks,
                            settings = iconSettings,
                            logs = iconLogs,
                            repository = app.iconPackRepository,
                            onToggleAutoRotate = { enabled ->
                                app.iconPackRepository.updateSettings { it.copy(autoRotateEnabled = enabled) }
                                if (enabled) {
                                    IconPackRotationWorker.schedule(app, iconSettings.intervalHours, replace = true)
                                } else {
                                    IconPackRotationWorker.cancel(app)
                                }
                            },
                            onSelectIntervalHours = { hours ->
                                app.iconPackRepository.updateSettings { it.copy(intervalHours = hours) }
                                if (iconSettings.autoRotateEnabled) {
                                    IconPackRotationWorker.schedule(app, hours, replace = true)
                                }
                                toastMessage = "Troca de ícones definida para cada ${hours}h"
                            },
                            onSelectRotationMode = { mode ->
                                app.iconPackRepository.updateSettings { it.copy(rotationMode = mode) }
                            },
                            onToggleMacAdb = { enabled ->
                                app.iconPackRepository.updateSettings { it.copy(useMacAdbBridge = enabled) }
                            },
                            onRotateNow = {
                                scope.launch {
                                    val res = app.iconPackApplier.rotateAndApplyNext("Troca Manual")
                                    toastMessage = res.fold(
                                        onSuccess = { "Icon Pack: ${it.name}" },
                                        onFailure = { "Erro: ${it.message}" }
                                    )
                                }
                            },
                            onApplyPack = { entry ->
                                scope.launch {
                                    val res = app.iconPackApplier.applyEntry(entry, "Aplicado")
                                    toastMessage = res.getOrElse { "Erro: ${it.message}" }
                                }
                            },
                            onToggleQueue = { id ->
                                app.iconPackRepository.togglePackInQueue(id)
                            },
                            onAddCustomPack = { name, src ->
                                app.iconPackRepository.addCustomPack(name, src)
                                toastMessage = "$name adicionado à fila 12h"
                            },
                            onRemoveCustomPack = { id ->
                                app.iconPackRepository.removeCustomPack(id)
                            },
                            onRefreshCatalog = {
                                app.iconPackRepository.refreshCatalog()
                                toastMessage = "Catálogo de ícones atualizado"
                            }
                        )

                        else -> SettingsScreen(
                            settings = settings,
                            macStatus = macStatus,
                            totalWallpapers = wallpapers.size,
                            totalBytes = totalBytes,
                            onUpdateMacHost = { host ->
                                app.repository.updateSettings { it.copy(macHost = host) }
                            },
                            onToggleAutoDiscovery = { enabled ->
                                app.repository.updateSettings { it.copy(autoDiscovery = enabled) }
                            },
                            onToggleAutoService = { enabled ->
                                app.repository.updateSettings { it.copy(autoStartService = enabled) }
                                app.coordinator.ensureBackgroundSyncRunning()
                            },
                            onToggleDeterministicFallback = { enabled ->
                                app.repository.updateSettings { it.copy(deterministicFallback = enabled) }
                            },
                            onToggleSmoothTransition = { enabled ->
                                app.repository.updateSettings { it.copy(smoothTransition = enabled) }
                            },
                            onSelectInterval = { sec ->
                                app.repository.updateSettings { it.copy(intervalSeconds = sec) }
                            },
                            onSelectCropMode = { crop ->
                                app.repository.updateSettings { it.copy(cropMode = crop) }
                                toastMessage = "Enquadramento: ${crop.label}"
                            },
                            onTestMacConnection = {
                                scope.launch {
                                    val status = app.coordinator.macClient.fetchStatus()
                                    toastMessage = if (status.connected) {
                                        "Conectado a ${status.macHostname}"
                                    } else {
                                        "Mac não respondeu na rede local"
                                    }
                                }
                            },
                            onSelectShader = { id ->
                                app.repository.updateSettings { it.copy(shaderId = id) }
                                toastMessage = "Shader: $id"
                            },
                            onNextShader = {
                                BinauralShaderBridge.nextShader()
                                toastMessage = "Próximo shader WebGL"
                            },
                            onShaderSpeedChange = { sec ->
                                app.repository.updateSettings { it.copy(shaderSpeedSec = sec) }
                            },
                            onShaderBlurChange = { px ->
                                app.repository.updateSettings { it.copy(shaderBlurPx = px) }
                            },
                            onShaderDimChange = { pct ->
                                app.repository.updateSettings { it.copy(shaderDimPercent = pct) }
                            }
                        )
                    }
                }

                // Minimal Bottom Bar (translucent over full-screen shader, extending seamlessly into navigation bar)
                AppleGlassDock(
                    tabs = tabs,
                    selectedIndex = selectedTab,
                    onSelect = { selectedTab = it },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )

                // Minimal Feedback Pill
                AnimatedVisibility(
                    visible = toastMessage != null,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 10.dp)
                ) {
                    AppleGlassSurface(cornerRadius = 8.dp) {
                        Text(
                            text = toastMessage.orEmpty(),
                            style = MaterialTheme.typography.labelSmall.copy(color = Color.White),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }

        // Fullscreen Wallpaper Preview Modal (pausa WebGL em background enquanto modal está aberto, regra Binaural Pro!)
        previewItem?.let { item ->
            WallpaperPreviewDialog(
                item = item,
                isApplying = isApplying,
                repository = app.repository,
                onDismiss = { previewItem = null },
                onApply = { target ->
                    scope.launch {
                        val res = app.coordinator.applySpecific(item, target, lockManual = true)
                        previewItem = null
                        toastMessage = if (res.isSuccess) {
                            "${item.title} fixado (${target.label})"
                        } else {
                            "Erro ao aplicar: ${res.exceptionOrNull()?.message}"
                        }
                    }
                }
            )
        }
    }
}
