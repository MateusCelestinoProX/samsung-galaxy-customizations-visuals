package com.mateus.glasswallsync.data

enum class SyncMode(val label: String, val subtitle: String) {
    MAC_LIVE_SYNC(
        label = "Sincronizado ao Mac",
        subtitle = "Espelha ao vivo o papel de parede da tela do macOS"
    ),
    SEQUENTIAL(
        label = "Sequencial (1 → 79)",
        subtitle = "Avança em ordem contínua por toda a coleção"
    ),
    AUTO_SHUFFLE(
        label = "Aleatório Dinâmico",
        subtitle = "Alterna em ordem aleatória sem repetição imediata"
    ),
    ULTRA_HD_ONLY(
        label = "Curadoria 5K / 8K / 10K",
        subtitle = "Rotaciona apenas os wallpapers de altíssima resolução"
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

    val isUltraHd: Boolean
        get() = badge in setOf("5K", "6K", "8K", "10K")
}

data class AppSettings(
    val engineEnabled: Boolean = true,
    val syncMode: SyncMode = SyncMode.SEQUENTIAL,
    val target: WallpaperTarget = WallpaperTarget.BOTH,
    val cropMode: CropMode = CropMode.CENTER_CROP,
    val intervalSeconds: Int = 60,
    val macHost: String = "192.168.15.23:8765",
    val autoDiscovery: Boolean = true,
    val autoStartService: Boolean = true,
    val deterministicFallback: Boolean = true,
    val currentWallpaperFilename: String = "",
    val sequentialIndex: Int = 0,
    val lastSyncTimestampMs: Long = 0L,
    val shaderId: String = "galaxybits",
    val shaderSpeedSec: Int = 10,
    val shaderBlurPx: Int = 0,
    val shaderDimPercent: Int = 15,
    val smoothTransition: Boolean = true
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
