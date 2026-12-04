package com.mateus.glasswallsync.sync

import android.content.Context
import com.mateus.glasswallsync.GlassWallApp
import com.mateus.glasswallsync.data.SyncMode
import com.mateus.glasswallsync.data.WallpaperItem
import com.mateus.glasswallsync.data.WallpaperRepository
import com.mateus.glasswallsync.data.WallpaperTarget
import com.mateus.glasswallsync.iconpack.IconPackRotationWorker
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

    fun setEngineEnabled(enabled: Boolean) {
        repository.updateSettings { it.copy(engineEnabled = enabled) }
        if (enabled) {
            repository.addLog("Engine ativada • Economia máxima")
            ensureBackgroundSyncRunning()
        } else {
            macClient.stopDiscovery()
            WallpaperAlarmReceiver.cancel(context)
            WallpaperSyncWorker.cancel(context)
            IconPackRotationWorker.cancel(context)
            repository.trimMemory()
            repository.addLog("Engine desativada • 0% recursos")
        }
    }

    suspend fun syncTick(forceApply: Boolean = false) {
        val settings = repository.settings.value
        if (!settings.engineEnabled && !forceApply) return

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

            SyncMode.SEQUENTIAL -> {
                val elapsedSec = (System.currentTimeMillis() - settings.lastSyncTimestampMs) / 1000L
                if (forceApply || settings.lastSyncTimestampMs == 0L || elapsedSec >= settings.intervalSeconds) {
                    val currentIdx = items.indexOfFirst { it.filename == settings.currentWallpaperFilename }
                        .takeIf { it >= 0 } ?: settings.sequentialIndex
                    val nextIdx = (currentIdx + 1) % items.size
                    val next = items[nextIdx]
                    repository.updateSettings { it.copy(sequentialIndex = nextIdx) }
                    applyInternal(next, settings.target, "Sequencial (${nextIdx + 1}/${items.size})")
                }
            }

            SyncMode.AUTO_SHUFFLE -> {
                val elapsedSec = (System.currentTimeMillis() - settings.lastSyncTimestampMs) / 1000L
                if (forceApply || settings.lastSyncTimestampMs == 0L || elapsedSec >= settings.intervalSeconds) {
                    val next = DeterministicSyncEngine.pickRandomNext(
                        items,
                        settings.currentWallpaperFilename
                    )
                    if (next != null) {
                        applyInternal(next, settings.target, "Aleatório Dinâmico")
                    }
                }
            }

            SyncMode.ULTRA_HD_ONLY -> {
                val elapsedSec = (System.currentTimeMillis() - settings.lastSyncTimestampMs) / 1000L
                if (forceApply || settings.lastSyncTimestampMs == 0L || elapsedSec >= settings.intervalSeconds) {
                    val pool = items.filter { it.isUltraHd }.ifEmpty { items }
                    val next = DeterministicSyncEngine.pickRandomNext(
                        pool,
                        settings.currentWallpaperFilename
                    )
                    if (next != null) {
                        applyInternal(next, settings.target, "Curadoria ${next.badge}")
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
        target: WallpaperTarget = repository.settings.value.target,
        lockManual: Boolean = true
    ): Result<Unit> {
        val idx = repository.wallpapers.value.indexOfFirst { it.filename == item.filename }
        repository.updateSettings { current ->
            current.copy(
                sequentialIndex = if (idx >= 0) idx else current.sequentialIndex,
                syncMode = if (lockManual) SyncMode.MANUAL else current.syncMode
            )
        }
        if (lockManual) {
            ensureBackgroundSyncRunning()
        }
        return applyInternal(item, target, if (lockManual) "Fixo (Manual)" else "Aplicado")
    }

    suspend fun skipNext() {
        val items = repository.wallpapers.value
        if (items.isEmpty()) return
        val settings = repository.settings.value
        when (settings.syncMode) {
            SyncMode.MAC_LIVE_SYNC -> {
                if (repository.macStatus.value.connected) {
                    val advanced = macClient.requestMacNext()
                    if (advanced) {
                        kotlinx.coroutines.delay(400)
                        syncTick(forceApply = true)
                        return
                    }
                }
                val next = DeterministicSyncEngine.pickRandomNext(items, settings.currentWallpaperFilename)
                if (next != null) applyInternal(next, settings.target, "Próximo Aleatório")
            }

            SyncMode.SEQUENTIAL -> {
                val currentIdx = items.indexOfFirst { it.filename == settings.currentWallpaperFilename }
                    .takeIf { it >= 0 } ?: settings.sequentialIndex
                val nextIdx = (currentIdx + 1) % items.size
                repository.updateSettings { it.copy(sequentialIndex = nextIdx) }
                applyInternal(items[nextIdx], settings.target, "Sequencial (${nextIdx + 1}/${items.size})")
            }

            SyncMode.ULTRA_HD_ONLY -> {
                val pool = items.filter { it.isUltraHd }.ifEmpty { items }
                val next = DeterministicSyncEngine.pickRandomNext(pool, settings.currentWallpaperFilename)
                if (next != null) applyInternal(next, settings.target, "Curadoria ${next.badge}")
            }

            SyncMode.AUTO_SHUFFLE, SyncMode.MANUAL -> {
                val next = DeterministicSyncEngine.pickRandomNext(items, settings.currentWallpaperFilename)
                if (next != null) applyInternal(next, settings.target, "Próximo Aleatório")
            }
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
        if (!settings.engineEnabled) {
            macClient.stopDiscovery()
            WallpaperAlarmReceiver.cancel(context)
            WallpaperSyncWorker.cancel(context)
            IconPackRotationWorker.cancel(context)
            return
        }

        val iconApp = context.applicationContext as? GlassWallApp
        if (iconApp?.iconPackRepository?.settings?.value?.autoRotateEnabled == true) {
            val hours = iconApp.iconPackRepository.settings.value.intervalHours
            IconPackRotationWorker.schedule(context, hours)
        } else {
            IconPackRotationWorker.cancel(context)
        }

        if (settings.syncMode == SyncMode.MANUAL || !settings.autoStartService) {
            WallpaperAlarmReceiver.cancel(context)
            WallpaperSyncWorker.cancel(context)
            return
        }

        WallpaperAlarmReceiver.scheduleNext(context, settings.intervalSeconds)
        WallpaperSyncWorker.schedulePeriodic(context)
    }
}
