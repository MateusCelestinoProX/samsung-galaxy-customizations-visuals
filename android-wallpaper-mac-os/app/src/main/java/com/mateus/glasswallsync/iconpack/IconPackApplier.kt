package com.mateus.glasswallsync.iconpack

import android.content.Context
import android.content.Intent
import com.mateus.glasswallsync.sync.MacSyncClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class IconPackApplier(
    private val context: Context,
    private val iconRepo: IconPackRepository,
    private val macClient: MacSyncClient
) {
    suspend fun rotateAndApplyNext(reason: String = "Ciclo 12h"): Result<IconPackEntry> =
        withContext(Dispatchers.IO) {
            runCatching {
                iconRepo.refreshCatalog()
                val next = iconRepo.pickNextPack()
                    ?: error("Nenhum pacote de ícones disponível na fila")
                applyEntry(next, reason).getOrThrow()
                next
            }
        }

    suspend fun applyEntry(entry: IconPackEntry, reason: String = "Manual"): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val settings = iconRepo.settings.value

                // Channel 1: Mac ADB Bridge (silent ADB / Theme Park automation when on Wi-Fi)
                if (settings.useMacAdbBridge) {
                    val appliedViaMac = macClient.applyIconPackOnMac(
                        packName = entry.name,
                        packageName = entry.packageName,
                        source = entry.source.name
                    )
                    if (appliedViaMac) {
                        iconRepo.markRotated(entry)
                        iconRepo.addLog("$reason: ${entry.name} aplicado via Mac ADB")
                        return@runCatching "Aplicado via Ponte Mac ADB"
                    }
                }

                // Channel 2: On-Device Accessibility Automator (Theme Park / Samsung Themes)
                if (settings.useOnDeviceAccessibility && IconPackAccessibilityService.isEnabled(context)) {
                    val launched = launchThemeContainer(entry, armAutomation = true)
                    if (launched) {
                        iconRepo.markRotated(entry)
                        iconRepo.addLog("$reason: ${entry.name} automatizado via Acessibilidade")
                        return@runCatching "Aplicando via Acessibilidade no dispositivo"
                    }
                }

                // Channel 3: Direct silent state update (zero notifications)
                iconRepo.markRotated(entry)
                iconRepo.addLog("$reason: ${entry.name} selecionado (${entry.source.label})")
                "Selecionado: ${entry.name}"
            }
        }

    fun openPackHostApp(entry: IconPackEntry): Boolean {
        return launchThemeContainer(entry, armAutomation = IconPackAccessibilityService.isEnabled(context))
    }

    private fun launchThemeContainer(entry: IconPackEntry, armAutomation: Boolean): Boolean {
        val targetPkg = when (entry.source) {
            IconPackSource.THEME_PARK -> "com.samsung.android.themedesigner"
            IconPackSource.SAMSUNG_THEMES -> "com.samsung.android.themestore"
            IconPackSource.ICON_PACK_STUDIO ->
                if (isInstalled("com.samsung.android.themedesigner")) {
                    "com.samsung.android.themedesigner"
                } else {
                    "ginlemon.iconpackstudio"
                }
            IconPackSource.INSTALLED_APK ->
                if (isInstalled("com.samsung.android.themedesigner")) {
                    "com.samsung.android.themedesigner"
                } else {
                    entry.packageName
                }
        }

        val launchIntent = context.packageManager.getLaunchIntentForPackage(targetPkg)
            ?: context.packageManager.getLaunchIntentForPackage(entry.packageName)
            ?: return false

        if (armAutomation) {
            IconPackAutomationState.arm(entry)
        }
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        context.startActivity(launchIntent)
        return true
    }

    private fun isInstalled(pkg: String): Boolean =
        runCatching { context.packageManager.getPackageInfo(pkg, 0) }.isSuccess
}
