package com.mateus.glasswallsync.iconpack

import android.content.Context
import android.content.Intent
import android.net.Uri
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

                // Channel 1: On-Device Accessibility Automator (fastest & works offline without Mac)
                if (settings.useOnDeviceAccessibility && IconPackAccessibilityService.isEnabled(context)) {
                    val launched = launchThemeContainer(entry, armAutomation = true)
                    if (launched) {
                        iconRepo.markRotated(entry)
                        iconRepo.addLog("$reason: ${entry.name} automatizado via Acessibilidade")
                        return@runCatching "Aplicando ${entry.name} automaticamente..."
                    }
                }

                // Channel 2: Mac ADB Bridge (silent ADB / Theme Park automation when on Wi-Fi)
                if (settings.useMacAdbBridge) {
                    if (settings.useOnDeviceAccessibility && IconPackAccessibilityService.isEnabled(context)) {
                        IconPackAutomationState.armApply(entry)
                    }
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
                    IconPackAutomationState.clear()
                }

                // Channel 3: Fallback (Accessibility disabled & Mac offline)
                iconRepo.markRotated(entry)
                iconRepo.addLog("$reason: ${entry.name} selecionado (ative Acessibilidade para auto-aplicar)")
                "Selecionado: ${entry.name} (ative Acessibilidade)"
            }
        }

    fun scanSourceCatalog(source: IconPackSource): Result<String> = runCatching {
        if (!IconPackAccessibilityService.isEnabled(context)) {
            error("Ative o serviço de Acessibilidade para escanear ${source.label}")
        }
        val intent = buildIntentForSource(source)
            ?: error("${source.label} não encontrado no dispositivo")
        IconPackAutomationState.armScan(source)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        IconPackAccessibilityService.launchFromPrivilegedContext(context, intent)
        "Escaneando ${source.label}..."
    }

    fun openSourceApp(source: IconPackSource): Boolean {
        val intent = buildIntentForSource(source) ?: return false
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        IconPackAccessibilityService.launchFromPrivilegedContext(context, intent)
        return true
    }

    fun openPackHostApp(entry: IconPackEntry): Boolean {
        return launchThemeContainer(entry, armAutomation = IconPackAccessibilityService.isEnabled(context))
    }

    private fun launchThemeContainer(entry: IconPackEntry, armAutomation: Boolean): Boolean {
        val launchIntent = when (entry.source) {
            IconPackSource.THEME_PARK -> buildIntentForSource(IconPackSource.THEME_PARK)
            IconPackSource.SAMSUNG_THEMES -> buildIntentForSource(IconPackSource.SAMSUNG_THEMES)
            IconPackSource.ICON_PACK_STUDIO -> {
                if (entry.packageName == "ginlemon.iconpackstudio.exported" ||
                    entry.name.equals("IPSExported", ignoreCase = true)
                ) {
                    buildIntentForSource(IconPackSource.THEME_PARK)
                        ?: buildIntentForSource(IconPackSource.ICON_PACK_STUDIO)
                } else {
                    buildIntentForSource(IconPackSource.ICON_PACK_STUDIO)
                        ?: buildIntentForSource(IconPackSource.THEME_PARK)
                }
            }
            IconPackSource.INSTALLED_APK ->
                buildIntentForSource(IconPackSource.THEME_PARK)
                    ?: context.packageManager.getLaunchIntentForPackage(entry.packageName)
        } ?: return false

        if (armAutomation) {
            IconPackAutomationState.armApply(entry)
        }
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        IconPackAccessibilityService.launchFromPrivilegedContext(context, launchIntent)
        return true
    }

    private fun buildIntentForSource(source: IconPackSource): Intent? {
        return when (source) {
            IconPackSource.THEME_PARK ->
                context.packageManager.getLaunchIntentForPackage("com.samsung.android.themedesigner")

            IconPackSource.SAMSUNG_THEMES -> {
                val myStuff = Intent().apply {
                    setClassName(
                        "com.samsung.android.themestore",
                        "com.samsung.android.themestore.ui.myStuff.main.ActivityMyDeviceMain"
                    )
                }
                val canResolve = runCatching {
                    context.packageManager.resolveActivity(myStuff, 0) != null
                }.getOrDefault(false)
                if (canResolve) myStuff
                else Intent(Intent.ACTION_VIEW, Uri.parse("themestore://MainPage"))
            }

            IconPackSource.ICON_PACK_STUDIO ->
                context.packageManager.getLaunchIntentForPackage("ginlemon.iconpackstudio")

            IconPackSource.INSTALLED_APK ->
                context.packageManager.getLaunchIntentForPackage("com.samsung.android.themedesigner")
        }
    }
}
