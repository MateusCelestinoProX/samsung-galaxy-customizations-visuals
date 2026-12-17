package com.mateus.glasswallsync.iconpack

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import kotlin.random.Random

class IconPackRepository(private val context: Context) {

    private val prefs = context.getSharedPreferences("glasswall_iconpacks", Context.MODE_PRIVATE)

    private val _packs = MutableStateFlow<List<IconPackEntry>>(emptyList())
    val packs: StateFlow<List<IconPackEntry>> = _packs.asStateFlow()

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<IconPackSettings> = _settings.asStateFlow()

    private val _logs = MutableStateFlow<List<String>>(emptyList())
    val logs: StateFlow<List<String>> = _logs.asStateFlow()

    init {
        refreshCatalog()
    }

    fun refreshCatalog() {
        val pm = context.packageManager
        val discovered = linkedMapOf<String, IconPackEntry>()
        val disabledIds = loadStringSet("disabledIds")
        val customEntries = loadCustomEntries()

        // 1. Discover installed third-party / Icon Pack Studio exported icon pack APKs
        val themeActions = listOf(
            "org.adw.launcher.THEMES",
            "com.novalauncher.THEME",
            "ginlemon.smartlauncher.THEMES",
            "com.gau.go.launcherex.theme",
            "com.anddoes.launcher.THEME"
        )
        for (action in themeActions) {
            val intent = Intent(action)
            val resolved = runCatching {
                pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
            }.getOrDefault(emptyList())
            for (info in resolved) {
                val pkg = info.activityInfo?.packageName ?: continue
                if (pkg == context.packageName) continue
                val id = "apk:$pkg"
                if (discovered.containsKey(id)) continue
                val label = runCatching { info.loadLabel(pm).toString() }.getOrDefault(pkg)
                val source = if (pkg.contains("iconpackstudio", ignoreCase = true) ||
                    label.contains("IPS", ignoreCase = true)
                ) {
                    IconPackSource.ICON_PACK_STUDIO
                } else {
                    IconPackSource.INSTALLED_APK
                }
                discovered[id] = IconPackEntry(
                    id = id,
                    name = label,
                    packageName = pkg,
                    source = source,
                    enabledInQueue = id !in disabledIds
                )
            }
        }

        // 2. Discover standalone icon pack APKs directly (exclude host containers like Theme Park / Samsung Themes)
        val knownPackages = listOf(
            Triple("com.vantablack.glass.iconpack", "VantaIcons", IconPackSource.THEME_PARK)
        )
        for ((pkg, fallbackName, source) in knownPackages) {
            val appInfo = runCatching { pm.getApplicationInfo(pkg, 0) }.getOrNull()
            if (appInfo != null) {
                val id = "pkg:$pkg"
                if (discovered.values.none { it.packageName == pkg }) {
                    val label = runCatching { pm.getApplicationLabel(appInfo).toString() }.getOrDefault(fallbackName)
                    discovered[id] = IconPackEntry(
                        id = id,
                        name = label,
                        packageName = pkg,
                        source = source,
                        enabledInQueue = id !in disabledIds
                    )
                }
            }
        }

        // 3. Seed default Theme Park / Samsung Themes presets if user hasn't cleared them
        if (customEntries.isEmpty() && !prefs.getBoolean("presetsSeeded", false)) {
            val defaults = listOf(
                IconPackEntry(
                    id = "tp:VantaIcons",
                    name = "VantaIcons",
                    packageName = "com.samsung.android.themedesigner",
                    source = IconPackSource.THEME_PARK,
                    enabledInQueue = true,
                    isCustomEntry = true
                ),
                IconPackEntry(
                    id = "tp:JellyGlossAll",
                    name = "JellyGlossAll",
                    packageName = "com.samsung.android.themedesigner",
                    source = IconPackSource.THEME_PARK,
                    enabledInQueue = true,
                    isCustomEntry = true
                ),
                IconPackEntry(
                    id = "tp:JellyGloss",
                    name = "JellyGloss",
                    packageName = "com.samsung.android.themedesigner",
                    source = IconPackSource.THEME_PARK,
                    enabledInQueue = true,
                    isCustomEntry = true
                ),
                IconPackEntry(
                    id = "tp:ObsidianStone",
                    name = "ObsidianStone",
                    packageName = "com.samsung.android.themedesigner",
                    source = IconPackSource.THEME_PARK,
                    enabledInQueue = true,
                    isCustomEntry = true
                ),
                IconPackEntry(
                    id = "tp:IPSExported",
                    name = "IPSExported",
                    packageName = "com.samsung.android.themedesigner",
                    source = IconPackSource.THEME_PARK,
                    enabledInQueue = true,
                    isCustomEntry = true
                )
            )
            saveCustomEntries(defaults)
            prefs.edit().putBoolean("presetsSeeded", true).putBoolean("presetsSeededV3", true).apply()
            defaults.forEach { discovered[it.id] = it }
        } else {
            val migrated = if (!prefs.getBoolean("presetsSeededV4", false)) {
                val extra = listOf(
                    "tp:JellyGlossAll" to "JellyGlossAll",
                    "tp:JellyGloss" to "JellyGloss",
                    "tp:ObsidianStone" to "ObsidianStone",
                    "tp:IPSExported" to "IPSExported"
                ).mapNotNull { (id, name) ->
                    if (customEntries.none { it.id == id || it.name.equals(name, ignoreCase = true) }) {
                        IconPackEntry(
                            id = id,
                            name = name,
                            packageName = "com.samsung.android.themedesigner",
                            source = IconPackSource.THEME_PARK,
                            enabledInQueue = true,
                            isCustomEntry = true
                        )
                    } else null
                }
                val noisyIds = setOf(
                    "st:SamsungDefault",
                    "scan:ICON_PACK_STUDIO:_hot",
                    "scan:ICON_PACK_STUDIO:_new",
                    "scan:ICON_PACK_STUDIO:_7_days",
                    "scan:ICON_PACK_STUDIO:_30_days",
                    "scan:ICON_PACK_STUDIO:_all_time",
                    "scan:ICON_PACK_STUDIO:icon_pack",
                    "scan:SAMSUNG_THEMES:animated",
                    "scan:SAMSUNG_THEMES:video"
                )
                val cleaned = customEntries.filterNot {
                    it.id in noisyIds || Regex("^user\\d+$", RegexOption.IGNORE_CASE).matches(it.name)
                }
                val merged = cleaned + extra
                saveCustomEntries(merged)
                prefs.edit().putBoolean("presetsSeededV2", true).putBoolean("presetsSeededV3", true).putBoolean("presetsSeededV4", true).apply()
                merged
            } else {
                customEntries
            }
            migrated.forEach { entry ->
                discovered[entry.id] = entry.copy(enabledInQueue = entry.id !in disabledIds)
            }
        }

        _packs.value = discovered.values.toList()
        if (_settings.value.activePackId.isEmpty() && _packs.value.isNotEmpty()) {
            updateSettings { it.copy(activePackId = _packs.value.first().id) }
        }
    }

    fun loadAppIcon(packageName: String): Drawable? =
        runCatching { context.packageManager.getApplicationIcon(packageName) }.getOrNull()

    fun addDiscoveredPacks(source: IconPackSource, names: List<String>) {
        val pkg = when (source) {
            IconPackSource.THEME_PARK -> "com.samsung.android.themedesigner"
            IconPackSource.SAMSUNG_THEMES -> "com.samsung.android.themestore"
            IconPackSource.ICON_PACK_STUDIO -> "ginlemon.iconpackstudio"
            IconPackSource.INSTALLED_APK -> "com.vantablack.glass.iconpack"
        }
        val current = loadCustomEntries().toMutableList()
        var addedCount = 0
        for (rawName in names) {
            val clean = rawName.trim()
            if (clean.length < 2) continue
            val id = "scan:${source.name}:${clean.lowercase().replace(Regex("[^a-z0-9]+"), "_")}"
            val exists = current.any {
                it.id == id || (it.source == source && it.name.equals(clean, ignoreCase = true))
            }
            if (!exists) {
                current.add(
                    IconPackEntry(
                        id = id,
                        name = clean,
                        packageName = pkg,
                        source = source,
                        enabledInQueue = true,
                        isCustomEntry = true
                    )
                )
                addedCount++
            }
        }
        if (addedCount > 0) {
            saveCustomEntries(current)
            refreshCatalog()
            addLog("Sincronizado ${source.label}: +$addedCount pacote(s)")
        } else {
            addLog("Sincronizado ${source.label}: catálogo já atualizado")
        }
    }

    fun addCustomPack(name: String, source: IconPackSource) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        val pkg = when (source) {
            IconPackSource.THEME_PARK -> "com.samsung.android.themedesigner"
            IconPackSource.SAMSUNG_THEMES -> "com.samsung.android.themestore"
            IconPackSource.ICON_PACK_STUDIO -> "ginlemon.iconpackstudio"
            IconPackSource.INSTALLED_APK -> "com.vantablack.glass.iconpack"
        }
        val id = "custom:${source.name}:${clean.lowercase().replace(" ", "_")}"
        val current = loadCustomEntries().toMutableList()
        if (current.none { it.id == id }) {
            current.add(
                IconPackEntry(
                    id = id,
                    name = clean,
                    packageName = pkg,
                    source = source,
                    enabledInQueue = true,
                    isCustomEntry = true
                )
            )
            saveCustomEntries(current)
            refreshCatalog()
            addLog("Adicionado à fila 12h: $clean (${source.label})")
        }
    }

    fun removeCustomPack(id: String) {
        val updated = loadCustomEntries().filterNot { it.id == id }
        saveCustomEntries(updated)
        refreshCatalog()
    }

    fun togglePackInQueue(id: String) {
        val disabled = loadStringSet("disabledIds").toMutableSet()
        if (id in disabled) disabled.remove(id) else disabled.add(id)
        prefs.edit().putStringSet("disabledIds", disabled).apply()
        refreshCatalog()
    }

    fun pickNextPack(): IconPackEntry? {
        val queue = _packs.value.filter { it.enabledInQueue }.ifEmpty { _packs.value }
        if (queue.isEmpty()) return null
        val s = _settings.value
        if (queue.size == 1) return queue.first()
        return when (s.rotationMode) {
            IconPackRotationMode.SEQUENTIAL -> {
                val idx = queue.indexOfFirst { it.id == s.activePackId }
                queue[(idx + 1) % queue.size]
            }
            IconPackRotationMode.RANDOM -> {
                val pool = queue.filterNot { it.id == s.activePackId }.ifEmpty { queue }
                pool[Random.nextInt(pool.size)]
            }
        }
    }

    fun markRotated(entry: IconPackEntry) {
        val now = System.currentTimeMillis()
        val intervalMs = _settings.value.intervalHours.coerceAtLeast(1) * 3_600_000L
        setPendingDueRotation(false)
        updateSettings {
            it.copy(
                activePackId = entry.id,
                lastRotationMs = now,
                nextRotationMs = now + intervalMs
            )
        }
    }

    fun isPendingDueRotation(): Boolean =
        prefs.getBoolean("pendingDueRotation", false)

    fun setPendingDueRotation(pending: Boolean) {
        prefs.edit().putBoolean("pendingDueRotation", pending).apply()
    }

    fun updateSettings(transform: (IconPackSettings) -> IconPackSettings) {
        val updated = transform(_settings.value)
        _settings.value = updated
        saveSettings(updated)
    }

    fun addLog(msg: String) {
        val time = android.text.format.DateFormat.format("HH:mm:ss", System.currentTimeMillis())
        _logs.value = (listOf("[$time] $msg") + _logs.value).take(20)
    }

    private fun loadStringSet(key: String): Set<String> =
        prefs.getStringSet(key, emptySet()) ?: emptySet()

    private fun loadCustomEntries(): List<IconPackEntry> {
        val raw = prefs.getString("customEntriesJson", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                IconPackEntry(
                    id = obj.getString("id"),
                    name = obj.getString("name"),
                    packageName = obj.getString("packageName"),
                    source = IconPackSource.valueOf(obj.getString("source")),
                    enabledInQueue = true,
                    isCustomEntry = true
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun saveCustomEntries(list: List<IconPackEntry>) {
        val arr = JSONArray()
        list.forEach { item ->
            arr.put(
                JSONObject()
                    .put("id", item.id)
                    .put("name", item.name)
                    .put("packageName", item.packageName)
                    .put("source", item.source.name)
            )
        }
        prefs.edit().putString("customEntriesJson", arr.toString()).apply()
    }

    private fun loadSettings(): IconPackSettings {
        val modeName = prefs.getString("rotationMode", IconPackRotationMode.SEQUENTIAL.name)
            ?: IconPackRotationMode.SEQUENTIAL.name
        return IconPackSettings(
            autoRotateEnabled = prefs.getBoolean("autoRotateEnabled", true),
            intervalHours = prefs.getInt("intervalHours", 12),
            rotationMode = runCatching { IconPackRotationMode.valueOf(modeName) }
                .getOrDefault(IconPackRotationMode.SEQUENTIAL),
            activePackId = prefs.getString("activePackId", "") ?: "",
            lastRotationMs = prefs.getLong("lastRotationMs", 0L),
            nextRotationMs = prefs.getLong("nextRotationMs", 0L),
            useMacAdbBridge = prefs.getBoolean("useMacAdbBridge", true),
            useOnDeviceAccessibility = prefs.getBoolean("useOnDeviceAccessibility", true)
        )
    }

    private fun saveSettings(s: IconPackSettings) {
        prefs.edit()
            .putBoolean("autoRotateEnabled", s.autoRotateEnabled)
            .putInt("intervalHours", s.intervalHours)
            .putString("rotationMode", s.rotationMode.name)
            .putString("activePackId", s.activePackId)
            .putLong("lastRotationMs", s.lastRotationMs)
            .putLong("nextRotationMs", s.nextRotationMs)
            .putBoolean("useMacAdbBridge", s.useMacAdbBridge)
            .putBoolean("useOnDeviceAccessibility", s.useOnDeviceAccessibility)
            .apply()
    }
}
