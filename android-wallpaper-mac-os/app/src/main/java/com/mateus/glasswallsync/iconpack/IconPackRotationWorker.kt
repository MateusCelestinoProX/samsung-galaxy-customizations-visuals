package com.mateus.glasswallsync.iconpack

import android.app.KeyguardManager
import android.content.Context
import android.os.PowerManager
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
        val settings = app.iconPackRepository.settings.value
        if (!settings.autoRotateEnabled) {
            return Result.success()
        }

        val now = System.currentTimeMillis()
        if (settings.nextRotationMs > now + 60_000L) {
            IconPackAlarmReceiver.scheduleAt(applicationContext, settings.nextRotationMs)
            return Result.success()
        }

        val pm = applicationContext.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val km = applicationContext.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        val isUnlocked = (pm?.isInteractive == true) && (km?.isKeyguardLocked != true)
        if (!isUnlocked) {
            app.iconPackRepository.setPendingDueRotation(true)
            return Result.success()
        }

        runCatching {
            app.iconPackApplier.rotateAndApplyNext(reason = "Rotação ${settings.intervalHours}h")
            val updated = app.iconPackRepository.settings.value
            if (updated.autoRotateEnabled) {
                IconPackAlarmReceiver.scheduleAt(applicationContext, updated.nextRotationMs)
            }
        }
        return Result.success()
    }

    companion object {
        private const val WORK_NAME = "glasswall_icon_pack_rotation_12h"

        fun schedule(context: Context, intervalHours: Int = 12, replace: Boolean = false) {
            val safeHours = intervalHours.coerceIn(1, 72).toLong()
            val app = context.applicationContext as? GlassWallApp
            val nextMs = app?.iconPackRepository?.settings?.value?.nextRotationMs ?: 0L
            IconPackAlarmReceiver.scheduleForInterval(context, intervalHours, nextMs)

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
            IconPackAlarmReceiver.cancel(context)
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }
    }
}
