package com.mateus.glasswallsync.sync

import android.content.Context
import android.os.PowerManager
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.mateus.glasswallsync.GlassWallApp
import com.mateus.glasswallsync.data.SyncMode
import java.util.concurrent.TimeUnit

class WallpaperSyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? GlassWallApp ?: return Result.success()
        val settings = app.repository.settings.value
        if (!settings.engineEnabled || !settings.autoStartService || settings.syncMode == SyncMode.MANUAL) {
            return Result.success()
        }
        val pm = applicationContext.getSystemService(Context.POWER_SERVICE) as? PowerManager
        if (pm?.isInteractive == false) {
            return Result.success()
        }
        runCatching {
            app.coordinator.syncTick(forceApply = false)
        }
        return Result.success()
    }

    companion object {
        private const val WORK_NAME = "glasswall_periodic_sync"

        fun schedulePeriodic(context: Context) {
            val request = PeriodicWorkRequestBuilder<WallpaperSyncWorker>(
                15,
                TimeUnit.MINUTES
            ).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }
    }
}
