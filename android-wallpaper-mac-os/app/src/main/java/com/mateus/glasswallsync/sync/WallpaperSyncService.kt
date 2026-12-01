package com.mateus.glasswallsync.sync

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.mateus.glasswallsync.GlassWallApp
import com.mateus.glasswallsync.MainActivity
import com.mateus.glasswallsync.R
import com.mateus.glasswallsync.data.SyncMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class WallpaperSyncService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var loopJob: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }

        val notification = buildNotification("Sincronização Mac & Liquid Glass ativa")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }

        val app = application as GlassWallApp
        if (app.repository.settings.value.syncMode == SyncMode.MAC_LIVE_SYNC) {
            app.coordinator.macClient.startDiscovery()
        } else {
            app.coordinator.macClient.stopDiscovery()
        }

        if (loopJob?.isActive != true) {
            loopJob = scope.launch {
                while (isActive) {
                    val settings = app.repository.settings.value
                    if (settings.syncMode == SyncMode.MANUAL || !settings.autoStartService) {
                        app.coordinator.macClient.stopDiscovery()
                        stopSelf()
                        break
                    }

                    if (settings.syncMode == SyncMode.MAC_LIVE_SYNC &&
                        settings.autoDiscovery &&
                        !app.repository.macStatus.value.connected
                    ) {
                        app.coordinator.macClient.startDiscovery()
                    } else if (settings.syncMode != SyncMode.MAC_LIVE_SYNC) {
                        app.coordinator.macClient.stopDiscovery()
                    }

                    runCatching {
                        app.coordinator.syncTick(forceApply = false)
                    }

                    val updated = app.repository.settings.value
                    val activeItem = app.repository.findByFilename(updated.currentWallpaperFilename)
                    val macConnected = app.repository.macStatus.value.connected
                    val statusText = when {
                        updated.syncMode == SyncMode.MAC_LIVE_SYNC && macConnected ->
                            "Ao vivo com Mac • ${activeItem?.title ?: "Pronto"}"
                        updated.syncMode == SyncMode.MAC_LIVE_SYNC ->
                            "Modo Autônomo • ${activeItem?.title ?: "Aguardando Mac"}"
                        updated.syncMode == SyncMode.SEQUENTIAL ->
                            "Sequencial • ${activeItem?.title ?: "79 Wallpapers"}"
                        updated.syncMode == SyncMode.ULTRA_HD_ONLY ->
                            "Curadoria UHD • ${activeItem?.title ?: "5K/8K"}"
                        else ->
                            "Aleatório • ${activeItem?.title ?: "79 Wallpapers"}"
                    }
                    updateNotification(statusText)

                    // Sleep efficiently until next needed check/rotation to maximize battery economy
                    val delayMs = when (updated.syncMode) {
                        SyncMode.MAC_LIVE_SYNC -> if (macConnected) 12_000L else 25_000L
                        SyncMode.SEQUENTIAL, SyncMode.AUTO_SHUFFLE, SyncMode.ULTRA_HD_ONLY -> {
                            val elapsed = System.currentTimeMillis() - updated.lastSyncTimestampMs
                            val intervalMs = updated.intervalSeconds.coerceAtLeast(30) * 1000L
                            (intervalMs - elapsed).coerceIn(10_000L, intervalMs)
                        }
                        SyncMode.MANUAL -> 60_000L
                    }
                    delay(delayMs)
                }
            }
        }

        return START_STICKY
    }

    override fun onDestroy() {
        val app = application as? GlassWallApp
        app?.coordinator?.macClient?.stopDiscovery()
        loopJob?.cancel()
        scope.cancel()
        super.onDestroy()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.sync_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.sync_channel_desc)
                setShowBadge(false)
            }
            nm.createNotificationChannel(channel)
        }
    }

    private fun updateNotification(text: String) {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIFICATION_ID, buildNotification(text))
    }

    private fun buildNotification(text: String): Notification {
        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("GlassWall Sync")
            .setContentText(text)
            .setOngoing(true)
            .setSilent(true)
            .setContentIntent(openIntent)
            .build()
    }

    companion object {
        const val CHANNEL_ID = "glasswall_sync_channel"
        const val NOTIFICATION_ID = 1042
        const val ACTION_STOP = "com.mateus.glasswallsync.STOP_SYNC"
    }
}
