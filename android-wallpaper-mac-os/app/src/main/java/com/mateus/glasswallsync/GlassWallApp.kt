package com.mateus.glasswallsync

import android.app.Application
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.ComponentCallbacks2
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import com.mateus.glasswallsync.data.WallpaperRepository
import com.mateus.glasswallsync.iconpack.IconPackAlarmReceiver
import com.mateus.glasswallsync.iconpack.IconPackApplier
import com.mateus.glasswallsync.iconpack.IconPackRepository
import com.mateus.glasswallsync.iconpack.IconPackRotationWorker
import com.mateus.glasswallsync.sync.MacSyncClient
import com.mateus.glasswallsync.sync.SyncCoordinator
import com.mateus.glasswallsync.wallpaper.WallpaperApplier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class GlassWallApp : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    lateinit var repository: WallpaperRepository
        private set
    lateinit var applier: WallpaperApplier
        private set
    lateinit var macClient: MacSyncClient
        private set
    lateinit var coordinator: SyncCoordinator
        private set
    lateinit var iconPackRepository: IconPackRepository
        private set
    lateinit var iconPackApplier: IconPackApplier
        private set

    override fun onCreate() {
        super.onCreate()
        purgeLegacyNotifications()
        repository = WallpaperRepository(this)
        applier = WallpaperApplier(this, repository)
        macClient = MacSyncClient(this, repository)
        coordinator = SyncCoordinator(this, repository, applier, macClient)
        iconPackRepository = IconPackRepository(this)
        iconPackApplier = IconPackApplier(this, iconPackRepository, macClient)
        registerUnlockRotationReceiver()
        val iconSettings = iconPackRepository.settings.value
        if (iconSettings.autoRotateEnabled) {
            IconPackRotationWorker.schedule(this, iconSettings.intervalHours)
        }
    }

    private fun registerUnlockRotationReceiver() {
        val filter = IntentFilter(Intent.ACTION_USER_PRESENT)
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                if (intent?.action != Intent.ACTION_USER_PRESENT) return
                val s = iconPackRepository.settings.value
                if (!s.autoRotateEnabled) return
                val now = System.currentTimeMillis()
                val due = iconPackRepository.isPendingDueRotation() ||
                    (s.nextRotationMs in 1L..now)
                if (!due) return

                appScope.launch {
                    iconPackApplier.rotateAndApplyNext(reason = "Horário Atingido")
                    val updated = iconPackRepository.settings.value
                    if (updated.autoRotateEnabled) {
                        IconPackAlarmReceiver.scheduleAt(this@GlassWallApp, updated.nextRotationMs)
                    }
                }
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            registerReceiver(receiver, filter)
        }
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN) {
            repository.trimMemory()
        }
    }

    private fun purgeLegacyNotifications() {
        runCatching {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            nm.cancelAll()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                nm.deleteNotificationChannel("glasswall_sync_channel")
                nm.deleteNotificationChannel("glasswall_icon_pack_12h")
            }
        }
    }
}
