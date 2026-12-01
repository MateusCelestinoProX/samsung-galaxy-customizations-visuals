package com.mateus.glasswallsync.sync

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.mateus.glasswallsync.GlassWallApp

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED || action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            val app = context.applicationContext as? GlassWallApp ?: return
            app.coordinator.ensureBackgroundSyncRunning()
        }
    }
}
