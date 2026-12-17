package com.mateus.glasswallsync.iconpack

import android.app.AlarmManager
import android.app.KeyguardManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PowerManager
import com.mateus.glasswallsync.GlassWallApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Exact-time alarm scheduler for dynamic icon pack rotation.
 * Fires immediately when the scheduled rotation time is reached, or defers to
 * immediate unlock execution if the screen is locked at that moment.
 */
class IconPackAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val app = context.applicationContext as? GlassWallApp ?: return
        val settings = app.iconPackRepository.settings.value
        if (!settings.autoRotateEnabled) {
            cancel(context)
            return
        }

        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val km = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        val isUnlocked = (pm?.isInteractive == true) && (km?.isKeyguardLocked != true)

        if (!isUnlocked) {
            app.iconPackRepository.setPendingDueRotation(true)
            app.iconPackRepository.addLog("Horário atingido com tela bloqueada — aplicará ao desbloquear")
            return
        }

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                app.iconPackApplier.rotateAndApplyNext(reason = "Horário Agendado")
                val updated = app.iconPackRepository.settings.value
                if (updated.autoRotateEnabled) {
                    scheduleAt(context, updated.nextRotationMs)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        private const val REQUEST_CODE = 4092
        private const val ACTION_TICK = "com.mateus.glasswallsync.ACTION_ICON_PACK_TICK"

        private fun buildPendingIntent(context: Context): PendingIntent {
            val intent = Intent(context, IconPackAlarmReceiver::class.java).apply {
                action = ACTION_TICK
            }
            return PendingIntent.getBroadcast(
                context,
                REQUEST_CODE,
                intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
        }

        fun scheduleForInterval(context: Context, intervalHours: Int, nextRotationMs: Long = 0L) {
            val now = System.currentTimeMillis()
            val intervalMs = intervalHours.coerceIn(1, 72) * 3_600_000L
            val targetMs = if (nextRotationMs > now) nextRotationMs else now + intervalMs
            scheduleAt(context, targetMs)
        }

        fun scheduleAt(context: Context, triggerAtMillis: Long) {
            val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val safeTrigger = maxOf(triggerAtMillis, System.currentTimeMillis() + 5_000L)
            val pi = buildPendingIntent(context)
            val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || am.canScheduleExactAlarms()
            if (canExact) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, safeTrigger, pi)
            } else {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, safeTrigger, pi)
            }
        }

        fun cancel(context: Context) {
            val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            am.cancel(buildPendingIntent(context))
        }
    }
}
