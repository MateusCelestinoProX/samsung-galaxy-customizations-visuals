package com.mateus.glasswallsync.data

enum class SyncMode(val label: String, val subtitle: String) {
    MAC_LIVE_SYNC(
        label = "Sincronizado ao Mac",
        subtitle = "Espelha ao vivo o papel de parede da tela do macOS"
    ),
    AUTO_SHUFFLE(
        label = "Aleatório Dinâmico",
        subtitle = "Alterna automaticamente entre os 79 wallpapers embutidos"
    ),
    MANUAL(
        label = "Manual",
        subtitle = "Troca somente quando você selecionar"
    )
}

enum class WallpaperTarget(val label: String) {
    BOTH("Inicial + Bloqueio"),
    HOME("Tela Inicial"),
    LOCK("Tela de Bloqueio")
}

enum class CropMode(val label: String, val description: String) {
    CENTER_CROP("Preencher Tela", "Ajusta em alta definição sem bordas pretas"),
    SMART_WIDE("Panorâmico 5K", "Permite rolagem lateral nas telas iniciais")
}

data class WallpaperItem(
    val index: Int,
    val filename: String,
    val title: String,
    val width: Int,
    val height: Int,
    val sizeBytes: Long,
    val badge: String,
    val sha256: String,
    val isExtraFromMac: Boolean = false
) {
    val assetPath: String
        get() = "wallpapers/$filename"

    val resolutionText: String
        get() = "${width}×${height}"

    val formattedSize: String
        get() {
            val mb = sizeBytes / (1024.0 * 1024.0)
            return if (mb >= 10.0) String.format("%.0f MB", mb) else String.format("%.1f MB", mb)
        }
}

data class AppSettings(
    val syncMode: SyncMode = SyncMode.MAC_LIVE_SYNC,
    val target: WallpaperTarget = WallpaperTarget.BOTH,
    val cropMode: CropMode = CropMode.CENTER_CROP,
    val intervalSeconds: Int = 60,
    val macHost: String = "192.168.15.23:8765",
    val autoDiscovery: Boolean = true,
    val autoStartService: Boolean = true,
    val deterministicFallback: Boolean = true,
    val currentWallpaperFilename: String = "",
    val lastSyncTimestampMs: Long = 0L
)

data class MacStatus(
    val connected: Boolean = false,
    val macHostname: String = "",
    val endpointUsed: String = "",
    val currentMacFile: String = "",
    val macIntervalSeconds: Int = 64,
    val totalMacFiles: Int = 0,
    val lastCheckedMs: Long = 0L,
    val statusMessage: String = "Procurando Mac na rede..."
)
