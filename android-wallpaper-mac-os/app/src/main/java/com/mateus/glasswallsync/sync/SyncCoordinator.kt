package com.mateus.glasswallsync.sync

import android.content.Context
import android.content.Intent
import android.os.Build
import com.mateus.glasswallsync.data.SyncMode
import com.mateus.glasswallsync.data.WallpaperItem
import com.mateus.glasswallsync.data.WallpaperRepository
import com.mateus.glasswallsync.data.WallpaperTarget
import com.mateus.glasswallsync.wallpaper.WallpaperApplier
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SyncCoordinator(
    private val context: Context,
    val repository: WallpaperRepository,
    val applier: WallpaperApplier,
    val macClient: MacSyncClient
) {
    private val _isApplying = MutableStateFlow(false)
    val isApplying: StateFlow<Boolean> = _isApplying.asStateFlow()

    suspend fun syncTick(forceApply: Boolean = false) {
        val settings = repository.settings.value
        val items = repository.wallpapers.value
        if (items.isEmpty()) return

        when (settings.syncMode) {
            SyncMode.MAC_LIVE_SYNC -> {
                val status = macClient.fetchStatus()
                if (status.connected && status.currentMacFile.isNotBlank()) {
                    var targetItem = repository.findByFilename(status.currentMacFile)
                    if (targetItem == null && status.endpointUsed.isNotBlank()) {
                        val downloaded = macClient.downloadExtraWallpaper(
                            status.endpointUsed,
                            status.currentMacFile
                        )
                        if (downloaded) {
                            targetItem = repository.findByFilename(status.currentMacFile)
                        }
                    }
                    if (targetItem != null &&
                        (forceApply || targetItem.filename != settings.currentWallpaperFilename)
                    ) {
                        applyInternal(targetItem, settings.target, "Sync Mac")
                    }
                } else if (settings.deterministicFallback) {
                    val elapsedSec = (System.currentTimeMillis() - settings.lastSyncTimestampMs) / 1000L
                    if (forceApply || elapsedSec >= settings.intervalSeconds) {
                        val fallbackItem = DeterministicSyncEngine.pickSyncedFallback(
                            items,
                            settings.intervalSeconds
                        )
                        if (fallbackItem != null &&
                            (forceApply || fallbackItem.filename != settings.currentWallpaperFilename)
                        ) {
                            applyInternal(fallbackItem, settings.target, "Sync Autônomo")
                        }
                    }
                }
            }

            SyncMode.AUTO_SHUFFLE -> {
                val elapsedSec = (System.currentTimeMillis() - settings.lastSyncTimestampMs) / 1000L
                if (forceApply || elapsedSec >= settings.intervalSeconds) {
                    val next = DeterministicSyncEngine.pickRandomNext(
                        items,
                        settings.currentWallpaperFilename
                    )
                    if (next != null) {
                        applyInternal(next, settings.target, "Aleatório Dinâmico")
                    }
                }
            }

            SyncMode.MANUAL -> {
                if (forceApply) {
                    val current = repository.findByFilename(settings.currentWallpaperFilename)
                        ?: items.firstOrNull()
                    if (current != null) {
                        applyInternal(current, settings.target, "Manual")
                    }
                }
            }
        }
    }

    suspend fun applySpecific(
        item: WallpaperItem,
        target: WallpaperTarget = repository.settings.value.target
    ): Result<Unit> {
        return applyInternal(item, target, "Aplicado")
    }

    suspend fun skipNext() {
        val items = repository.wallpapers.value
        val settings = repository.settings.value
        if (settings.syncMode == SyncMode.MAC_LIVE_SYNC && repository.macStatus.value.connected) {
            val advanced = macClient.requestMacNext()
            if (advanced) {
                kotlinx.coroutines.delay(400)
                syncTick(forceApply = true)
                return
            }
        }
        val next = DeterministicSyncEngine.pickRandomNext(items, settings.currentWallpaperFilename)
        if (next != null) {
            applyInternal(next, settings.target, "Próximo Aleatório")
        }
    }

    private suspend fun applyInternal(
        item: WallpaperItem,
        target: WallpaperTarget,
        reason: String
    ): Result<Unit> {
        _isApplying.value = true
        return try {
            applier.applyWallpaper(
                item = item,
                target = target,
                cropMode = repository.settings.value.cropMode,
                reason = reason
            )
        } finally {
            _isApplying.value = false
        }
    }

    fun ensureBackgroundSyncRunning() {
        val settings = repository.settings.value
        if (settings.syncMode == SyncMode.MANUAL || !settings.autoStartService) {
            stopForegroundService()
            WallpaperSyncWorker.cancel(context)
            return
        }
        startForegroundService()
        WallpaperSyncWorker.schedulePeriodic(context)
    }

    fun startForegroundService() {
        val intent = Intent(context, WallpaperSyncService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(intent)
        } else {
            context.startService(intent)
        }
    }

    fun stopForegroundService() {
        context.stopService(Intent(context, WallpaperSyncService::class.java))
    }
}
