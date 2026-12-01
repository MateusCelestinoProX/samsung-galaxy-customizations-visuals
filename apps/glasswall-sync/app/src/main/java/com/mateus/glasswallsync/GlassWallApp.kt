package com.mateus.glasswallsync

import android.app.Application
import com.mateus.glasswallsync.data.WallpaperRepository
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

    override fun onCreate() {
        super.onCreate()
        repository = WallpaperRepository(this)
        applier = WallpaperApplier(this, repository)
        macClient = MacSyncClient(this, repository)
        coordinator = SyncCoordinator(this, repository, applier, macClient)
    }
}
