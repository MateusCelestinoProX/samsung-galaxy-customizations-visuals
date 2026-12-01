package com.mateus.glasswallsync.iconpack

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.mateus.glasswallsync.GlassWallApp
import java.util.concurrent.TimeUnit

class IconPackRotationWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? GlassWallApp ?: return Result.success()
        if (!app.iconPackRepository.settings.value.autoRotateEnabled) {
            return Result.success()
        }
        runCatching {
            app.iconPackApplier.rotateAndApplyNext(reason = "Rotação 12h")
        }
        return Result.success()
    }

    companion object {
        private const val WORK_NAME = "glasswall_icon_pack_rotation_12h"

        fun schedule(context: Context, intervalHours: Int = 12, replace: Boolean = false) {
            val safeHours = intervalHours.coerceIn(1, 72).toLong()
            val request = PeriodicWorkRequestBuilder<IconPackRotationWorker>(
                safeHours,
                TimeUnit.HOURS
            )
                .setInitialDelay(safeHours, TimeUnit.HOURS)
                .build()

            val policy = if (replace) {
                ExistingPeriodicWorkPolicy.UPDATE
            } else {
                ExistingPeriodicWorkPolicy.KEEP
            }
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(WORK_NAME, policy, request)
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }
    }
}
