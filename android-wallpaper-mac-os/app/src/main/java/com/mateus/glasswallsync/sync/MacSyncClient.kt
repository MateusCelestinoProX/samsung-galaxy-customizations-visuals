package com.mateus.glasswallsync.sync

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.os.Build
import com.mateus.glasswallsync.data.MacStatus
import com.mateus.glasswallsync.data.WallpaperRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.concurrent.atomic.AtomicReference

class MacSyncClient(
    private val context: Context,
    private val repository: WallpaperRepository
) {
    private val nsdManager: NsdManager? =
        context.getSystemService(Context.NSD_SERVICE) as? NsdManager
    private val discoveredEndpoint = AtomicReference<String?>(null)
    private var discoveryActive = false
    private var lastWorkingEndpoint: String? = null
    private var lastEtag: String? = null
    private var lastCachedStatus: MacStatus? = null

    private val discoveryListener = object : NsdManager.DiscoveryListener {
        override fun onDiscoveryStarted(regType: String) {}

        override fun onServiceFound(service: NsdServiceInfo) {
            if (service.serviceType.contains("wallpaperglass")) {
                try {
                    @Suppress("DEPRECATION")
                    nsdManager?.resolveService(service, object : NsdManager.ResolveListener {
                        override fun onResolveFailed(serviceInfo: NsdServiceInfo, errorCode: Int) {}
                        override fun onServiceResolved(serviceInfo: NsdServiceInfo) {
                            @Suppress("DEPRECATION")
                            val host = serviceInfo.host?.hostAddress ?: return
                            val port = serviceInfo.port
                            discoveredEndpoint.set("$host:$port")
                            // Stop multicast discovery immediately once resolved to save battery
                            stopDiscovery()
                        }
                    })
                } catch (_: Exception) {
                }
            }
        }

        override fun onServiceLost(service: NsdServiceInfo) {}
        override fun onDiscoveryStopped(serviceType: String) {}
        override fun onStartDiscoveryFailed(serviceType: String, errorCode: Int) {
            discoveryActive = false
        }

        override fun onStopDiscoveryFailed(serviceType: String, errorCode: Int) {
            discoveryActive = false
        }
    }

    fun startDiscovery() {
        if (discoveryActive) return
        try {
            discoveryActive = true
            nsdManager?.discoverServices(
                "_wallpaperglass._tcp.",
                NsdManager.PROTOCOL_DNS_SD,
                discoveryListener
            )
        } catch (_: Exception) {
            discoveryActive = false
        }
    }

    fun stopDiscovery() {
        if (!discoveryActive) return
        try {
            nsdManager?.stopServiceDiscovery(discoveryListener)
        } catch (_: Exception) {
        } finally {
            discoveryActive = false
        }
    }

    suspend fun fetchStatus(): MacStatus = withContext(Dispatchers.IO) {
        val settings = repository.settings.value
        val candidates = buildList {
            lastWorkingEndpoint?.let { add(it) }
            if (settings.autoDiscovery) {
                discoveredEndpoint.get()?.let { add(it) }
            }
            if (settings.macHost.isNotBlank()) add(settings.macHost.trim())
            add("192.168.15.23:8765")
            add("100.73.17.95:8765")
            add("127.0.0.1:8765")
        }.distinct()

        for (endpoint in candidates) {
            val status = tryFetchFrom(endpoint)
            if (status != null) {
                lastWorkingEndpoint = endpoint
                repository.updateMacStatus(status)
                return@withContext status
            }
        }

        val offlineStatus = MacStatus(
            connected = false,
            macHostname = "",
            endpointUsed = settings.macHost,
            currentMacFile = "",
            macIntervalSeconds = settings.intervalSeconds,
            totalMacFiles = repository.wallpapers.value.size,
            lastCheckedMs = System.currentTimeMillis(),
            statusMessage = "Mac offline — modo autônomo ativo"
        )
        repository.updateMacStatus(offlineStatus)
        offlineStatus
    }

    private fun tryFetchFrom(rawEndpoint: String): MacStatus? {
        val normalized = normalizeEndpoint(rawEndpoint)
        var conn: HttpURLConnection? = null
        return try {
            val url = URL("http://$normalized/api/status")
            conn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 1600
                readTimeout = 2000
                requestMethod = "GET"
                lastEtag?.let { setRequestProperty("If-None-Match", it) }
            }
            val code = conn.responseCode
            if (code == 304 && lastCachedStatus != null) {
                return lastCachedStatus!!.copy(lastCheckedMs = System.currentTimeMillis())
            }
            if (code != 200) return null
            val etag = conn.getHeaderField("ETag")
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val currentFile = json.optString("current_file", "")
            val hostname = json.optString("mac_hostname", "Apple Mac")
            val intervalSec = json.optInt("interval_seconds", 64)
            val totalFiles = json.optInt("total_files", 79)

            MacStatus(
                connected = true,
                macHostname = hostname,
                endpointUsed = normalized,
                currentMacFile = currentFile,
                macIntervalSeconds = intervalSec,
                totalMacFiles = totalFiles,
                lastCheckedMs = System.currentTimeMillis(),
                statusMessage = "Conectado ao $hostname ($normalized)"
            ).also {
                lastEtag = etag
                lastCachedStatus = it
            }
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }

    suspend fun downloadExtraWallpaper(endpoint: String, filename: String): Boolean =
        withContext(Dispatchers.IO) {
            var conn: HttpURLConnection? = null
            try {
                val encoded = URLEncoder.encode(filename, "UTF-8").replace("+", "%20")
                val url = URL("http://${normalizeEndpoint(endpoint)}/api/wallpaper/$encoded")
                conn = (url.openConnection() as HttpURLConnection).apply {
                    connectTimeout = 4000
                    readTimeout = 20000
                    requestMethod = "GET"
                }
                if (conn.responseCode != 200) return@withContext false
                val targetFile = repository.extraWallpaperFile(filename)
                val tmpFile = java.io.File(targetFile.parentFile, "$filename.part")
                conn.inputStream.use { input ->
                    FileOutputStream(tmpFile).use { output ->
                        input.copyTo(output, bufferSize = 32 * 1024)
                    }
                }
                if (tmpFile.renameTo(targetFile)) {
                    repository.reloadCatalog()
                    repository.addLog("Novo wallpaper baixado do Mac: $filename")
                    true
                } else {
                    tmpFile.delete()
                    false
                }
            } catch (_: Exception) {
                false
            } finally {
                conn?.disconnect()
            }
        }

    suspend fun requestMacNext(): Boolean = withContext(Dispatchers.IO) {
        val endpoint = lastWorkingEndpoint ?: repository.settings.value.macHost
        if (endpoint.isBlank()) return@withContext false
        var conn: HttpURLConnection? = null
        try {
            val url = URL("http://${normalizeEndpoint(endpoint)}/api/next")
            conn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 2000
                readTimeout = 3000
                requestMethod = "POST"
            }
            conn.responseCode in 200..299
        } catch (_: Exception) {
            false
        } finally {
            conn?.disconnect()
        }
    }

    suspend fun applyIconPackOnMac(
        packName: String,
        packageName: String,
        source: String
    ): Boolean = withContext(Dispatchers.IO) {
        val endpoint = lastWorkingEndpoint ?: repository.settings.value.macHost
        if (endpoint.isBlank()) return@withContext false
        var conn: HttpURLConnection? = null
        try {
            val payload = JSONObject()
                .put("pack_name", packName)
                .put("package_name", packageName)
                .put("source", source)
                .toString()
                .toByteArray(Charsets.UTF_8)
            val url = URL("http://${normalizeEndpoint(endpoint)}/api/icon-pack/apply")
            conn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 2000
                readTimeout = 8000
                requestMethod = "POST"
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                setFixedLengthStreamingMode(payload.size)
            }
            conn.outputStream.use { it.write(payload) }
            conn.responseCode in 200..299
        } catch (_: Exception) {
            false
        } finally {
            conn?.disconnect()
        }
    }

    private fun normalizeEndpoint(raw: String): String {
        val cleaned = raw.trim()
            .removePrefix("http://")
            .removePrefix("https://")
            .trimEnd('/')
        return if (cleaned.contains(":")) cleaned else "$cleaned:8765"
    }
}
