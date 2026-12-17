package com.mateus.glasswallsync.sync

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.PowerManager
import android.os.SystemClock
import com.mateus.glasswallsync.GlassWallApp
import com.mateus.glasswallsync.data.SyncMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Silent, zero-notification background scheduler using non-wakeup ELAPSED_REALTIME alarms.
 * Never wakes the CPU from Doze/screen-off and consumes 0% RAM/CPU between transitions.
 */
class WallpaperAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val app = context.applicationContext as? GlassWallApp ?: return
        val settings = app.repository.settings.value
        if (!settings.engineEnabled || !settings.autoStartService || settings.syncMode == SyncMode.MANUAL) {
            cancel(context)
            return
        }

        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val isScreenOn = pm?.isInteractive ?: true

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                if (isScreenOn) {
                    runCatching {
                        app.coordinator.syncTick(forceApply = false)
                    }
                }
                scheduleNext(context, settings.intervalSeconds)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        private const val REQUEST_CODE = 4091
        private const val ACTION_TICK = "com.mateus.glasswallsync.ACTION_WALLPAPER_TICK"

        private fun buildPendingIntent(context: Context): PendingIntent {
            val intent = Intent(context, WallpaperAlarmReceiver::class.java).apply {
                action = ACTION_TICK
            }
            return PendingIntent.getBroadcast(
                context,
                REQUEST_CODE,
                intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
        }

        fun scheduleNext(context: Context, intervalSeconds: Int) {
            val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val delayMs = intervalSeconds.coerceAtLeast(30) * 1000L
            val triggerAt = SystemClock.elapsedRealtime() + delayMs
            val pi = buildPendingIntent(context)
            // Use exact non-wakeup alarm when permitted so 60s intervals are not Doze-batched to ~9m
            val canExact = android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.S ||
                am.canScheduleExactAlarms()
            if (canExact) {
                runCatching {
                    am.setExactAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME, triggerAt, pi)
                    return
                }
            }
            am.setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME, triggerAt, pi)
        }

        fun cancel(context: Context) {
            val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            am.cancel(buildPendingIntent(context))
        }
    }
}
