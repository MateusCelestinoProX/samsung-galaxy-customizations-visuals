package com.mateus.glasswallsync

import android.app.Application
import android.app.NotificationManager
import android.content.ComponentCallbacks2
import android.content.Context
import android.os.Build
import com.mateus.glasswallsync.data.WallpaperRepository
import com.mateus.glasswallsync.iconpack.IconPackApplier
import com.mateus.glasswallsync.iconpack.IconPackRepository
import com.mateus.glasswallsync.sync.MacSyncClient
import com.mateus.glasswallsync.sync.SyncCoordinator
import com.mateus.glasswallsync.wallpaper.WallpaperApplier

class GlassWallApp : Application() {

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
