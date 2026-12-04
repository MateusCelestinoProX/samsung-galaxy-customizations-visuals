package com.mateus.glasswallsync.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import kotlin.math.max
import kotlin.math.roundToInt

class WallpaperRepository(private val context: Context) {

    private val prefs = context.getSharedPreferences("glasswall_prefs", Context.MODE_PRIVATE)
    private val extraDir = File(context.filesDir, "mac_extra_wallpapers").apply { mkdirs() }
    private val diskThumbDir = File(context.cacheDir, "thumbs_v1").apply { mkdirs() }
    // Bounds parallel image decoding to 2 workers -> prevents OOM/CPU spikes on 8K-10K scrolling
    private val decodeSemaphore = Semaphore(permits = 2)

    private val _wallpapers = MutableStateFlow<List<WallpaperItem>>(emptyList())
    val wallpapers: StateFlow<List<WallpaperItem>> = _wallpapers.asStateFlow()

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private val _macStatus = MutableStateFlow(MacStatus())
    val macStatus: StateFlow<MacStatus> = _macStatus.asStateFlow()

    private val _syncLog = MutableStateFlow<List<String>>(emptyList())
    val syncLog: StateFlow<List<String>> = _syncLog.asStateFlow()

    // Memory-bounded LruCache (~24 MB max for crisp Compose thumbnails & maximum RAM economy)
    private val thumbCache: LruCache<String, Bitmap> = object : LruCache<String, Bitmap>(
        (Runtime.getRuntime().maxMemory() / 1024L / 12L).toInt().coerceIn(8 * 1024, 24 * 1024)
    ) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount / 1024
    }

    fun trimMemory() {
        thumbCache.evictAll()
    }

    init {
        loadCatalogSync()
    }

    private fun loadCatalogSync() {
        val list = mutableListOf<WallpaperItem>()
        try {
            val jsonText = context.assets.open("wallpaper_manifest.json")
                .bufferedReader()
                .use { it.readText() }
            val root = JSONObject(jsonText)
            val arr = root.getJSONArray("items")
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    WallpaperItem(
                        index = obj.getInt("index"),
                        filename = obj.getString("filename"),
                        title = obj.getString("title"),
                        width = obj.getInt("width"),
                        height = obj.getInt("height"),
                        sizeBytes = obj.getLong("sizeBytes"),
                        badge = obj.getString("badge"),
                        sha256 = obj.getString("sha256"),
                        isExtraFromMac = false
                    )
                )
            }
        } catch (e: Exception) {
            addLog("Erro ao ler manifesto: ${e.message}")
        }

        // Also include any dynamically synced wallpapers from Mac stored in filesDir
        extraDir.listFiles()?.sortedBy { it.name }?.forEach { file ->
            if (file.isFile && list.none { it.filename == file.name }) {
                val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(file.absolutePath, opts)
                val w = opts.outWidth.coerceAtLeast(1080)
                val h = opts.outHeight.coerceAtLeast(1920)
                list.add(
                    WallpaperItem(
                        index = list.size,
                        filename = file.name,
                        title = file.nameWithoutExtension.replace("-", " ").replace("_", " "),
                        width = w,
                        height = h,
                        sizeBytes = file.length(),
                        badge = if (max(w, h) >= 3800) "4K+" else "MAC",
                        sha256 = "mac-${file.length()}",
                        isExtraFromMac = true
                    )
                )
            }
        }

        _wallpapers.value = list
        if (_settings.value.currentWallpaperFilename.isEmpty() && list.isNotEmpty()) {
            updateSettings { it.copy(currentWallpaperFilename = list.first().filename) }
        }
    }

    fun reloadCatalog() {
        loadCatalogSync()
    }

    fun extraWallpaperFile(filename: String): File = File(extraDir, filename)

    fun findByFilename(filename: String): WallpaperItem? =
        _wallpapers.value.firstOrNull { it.filename == filename }

    fun openWallpaperStream(item: WallpaperItem): InputStream {
        val extra = extraWallpaperFile(item.filename)
        return if (item.isExtraFromMac && extra.exists()) {
            extra.inputStream()
        } else {
            context.assets.open(item.assetPath)
        }
    }

    suspend fun loadScaledBitmap(
        item: WallpaperItem,
        reqWidth: Int,
        reqHeight: Int,
        cacheKeyPrefix: String = "thumb"
    ): Bitmap? = withContext(Dispatchers.IO) {
        val key = "$cacheKeyPrefix:${item.filename}:${reqWidth}x${reqHeight}"
        thumbCache.get(key)?.let { if (!it.isRecycled) return@withContext it }

        // Ultra-fast disk thumbnail hit (<2ms) to keep grid smooth & save battery/RAM
        val diskThumbFile = if (cacheKeyPrefix == "thumb") {
            File(diskThumbDir, "${item.sha256}_${reqWidth}x${reqHeight}.webp")
        } else null

        if (diskThumbFile != null && diskThumbFile.exists()) {
            val cachedBmp = runCatching { BitmapFactory.decodeFile(diskThumbFile.absolutePath) }.getOrNull()
            if (cachedBmp != null && !cachedBmp.isRecycled) {
                thumbCache.put(key, cachedBmp)
                return@withContext cachedBmp
            }
        }

        decodeSemaphore.withPermit {
            thumbCache.get(key)?.let { if (!it.isRecycled) return@withPermit it }
            try {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                openWallpaperStream(item).use { BitmapFactory.decodeStream(it, null, bounds) }

                if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@withPermit null

                val sampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, reqWidth, reqHeight)
                val decodeOpts = BitmapFactory.Options().apply {
                    inSampleSize = sampleSize
                    inPreferredConfig = if (cacheKeyPrefix == "thumb") {
                        Bitmap.Config.RGB_565
                    } else {
                        Bitmap.Config.ARGB_8888
                    }
                }

                val decoded = openWallpaperStream(item).use {
                    BitmapFactory.decodeStream(it, null, decodeOpts)
                } ?: return@withPermit null

                val finalBmp = if (decoded.width > reqWidth * 1.4f || decoded.height > reqHeight * 1.4f) {
                    val scale = minOf(
                        reqWidth.toFloat() / decoded.width.toFloat(),
                        reqHeight.toFloat() / decoded.height.toFloat()
                    ).coerceAtMost(1f)
                    if (scale < 0.95f) {
                        val targetW = (decoded.width * scale).roundToInt().coerceAtLeast(1)
                        val targetH = (decoded.height * scale).roundToInt().coerceAtLeast(1)
                        Bitmap.createScaledBitmap(decoded, targetW, targetH, true).also {
                            if (it != decoded) decoded.recycle()
                        }
                    } else decoded
                } else decoded

                if (diskThumbFile != null) {
                    runCatching {
                        FileOutputStream(diskThumbFile).use { out ->
                            val fmt = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                                Bitmap.CompressFormat.WEBP_LOSSY
                            } else {
                                @Suppress("DEPRECATION")
                                Bitmap.CompressFormat.WEBP
                            }
                            finalBmp.compress(fmt, 82, out)
                        }
                    }
                }

                if (cacheKeyPrefix == "thumb" || cacheKeyPrefix == "bg" || cacheKeyPrefix == "hero") {
                    thumbCache.put(key, finalBmp)
                }
                finalBmp
            } catch (_: OutOfMemoryError) {
                System.gc()
                null
            } catch (_: Exception) {
                null
            }
        }
    }

    fun calculateInSampleSize(srcW: Int, srcH: Int, reqW: Int, reqH: Int): Int {
        var inSampleSize = 1
        if (srcH > reqH || srcW > reqW) {
            val halfH = srcH / 2
            val halfW = srcW / 2
            while ((halfH / inSampleSize) >= reqH && (halfW / inSampleSize) >= reqW) {
                inSampleSize *= 2
            }
        }
        return inSampleSize.coerceAtLeast(1)
    }

    fun updateSettings(transform: (AppSettings) -> AppSettings) {
        val updated = transform(_settings.value)
        _settings.value = updated
        saveSettings(updated)
    }

    fun updateMacStatus(status: MacStatus) {
        _macStatus.value = status
    }

    fun addLog(entry: String) {
        val time = android.text.format.DateFormat.format("HH:mm:ss", System.currentTimeMillis())
        val line = "[$time] $entry"
        _syncLog.value = (listOf(line) + _syncLog.value).take(30)
    }

    private fun loadSettings(): AppSettings {
        val modeName = prefs.getString("syncMode", SyncMode.MAC_LIVE_SYNC.name) ?: SyncMode.MAC_LIVE_SYNC.name
        val targetName = prefs.getString("target", WallpaperTarget.BOTH.name) ?: WallpaperTarget.BOTH.name
        val cropName = prefs.getString("cropMode", CropMode.CENTER_CROP.name) ?: CropMode.CENTER_CROP.name
        return AppSettings(
            engineEnabled = prefs.getBoolean("engineEnabled", true),
            syncMode = runCatching { SyncMode.valueOf(modeName) }.getOrDefault(SyncMode.MAC_LIVE_SYNC),
            target = runCatching { WallpaperTarget.valueOf(targetName) }.getOrDefault(WallpaperTarget.BOTH),
            cropMode = runCatching { CropMode.valueOf(cropName) }.getOrDefault(CropMode.CENTER_CROP),
            intervalSeconds = prefs.getInt("intervalSeconds", 60),
            macHost = prefs.getString("macHost", "192.168.15.23:8765") ?: "192.168.15.23:8765",
            autoDiscovery = prefs.getBoolean("autoDiscovery", true),
            autoStartService = prefs.getBoolean("autoStartService", true),
            deterministicFallback = prefs.getBoolean("deterministicFallback", true),
            currentWallpaperFilename = prefs.getString("currentWallpaperFilename", "") ?: "",
            sequentialIndex = prefs.getInt("sequentialIndex", 0),
            lastSyncTimestampMs = prefs.getLong("lastSyncTimestampMs", 0L),
            shaderId = prefs.getString("shaderId", "galaxybits") ?: "galaxybits",
            shaderSpeedSec = prefs.getInt("shaderSpeedSec", 10).coerceIn(3, 60),
            shaderBlurPx = prefs.getInt("shaderBlurPx", 0).coerceIn(0, 25),
            shaderDimPercent = prefs.getInt("shaderDimPercent", 15).coerceIn(0, 90),
            smoothTransition = prefs.getBoolean("smoothTransition", true)
        )
    }

    private fun saveSettings(s: AppSettings) {
        prefs.edit()
            .putBoolean("engineEnabled", s.engineEnabled)
            .putString("syncMode", s.syncMode.name)
            .putString("target", s.target.name)
            .putString("cropMode", s.cropMode.name)
            .putInt("intervalSeconds", s.intervalSeconds)
            .putString("macHost", s.macHost)
            .putBoolean("autoDiscovery", s.autoDiscovery)
            .putBoolean("autoStartService", s.autoStartService)
            .putBoolean("deterministicFallback", s.deterministicFallback)
            .putString("currentWallpaperFilename", s.currentWallpaperFilename)
            .putInt("sequentialIndex", s.sequentialIndex)
            .putLong("lastSyncTimestampMs", s.lastSyncTimestampMs)
            .putString("shaderId", s.shaderId)
            .putInt("shaderSpeedSec", s.shaderSpeedSec)
            .putInt("shaderBlurPx", s.shaderBlurPx)
            .putInt("shaderDimPercent", s.shaderDimPercent)
            .putBoolean("smoothTransition", s.smoothTransition)
            .apply()
    }
}
