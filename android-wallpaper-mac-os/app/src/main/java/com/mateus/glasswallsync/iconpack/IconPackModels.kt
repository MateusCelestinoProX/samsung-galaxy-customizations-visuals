package com.mateus.glasswallsync.iconpack

enum class IconPackSource(val label: String) {
    THEME_PARK("Good Lock Theme Park"),
    SAMSUNG_THEMES("Samsung Themes"),
    ICON_PACK_STUDIO("Icon Pack Studio"),
    INSTALLED_APK("APK Instalado")
}

enum class IconPackRotationMode(val label: String) {
    SEQUENTIAL("Sequencial"),
    RANDOM("Aleatório")
}

data class IconPackEntry(
    val id: String,
    val name: String,
    val packageName: String,
    val source: IconPackSource,
    val enabledInQueue: Boolean = true,
    val isCustomEntry: Boolean = false
)

data class IconPackSettings(
    val autoRotateEnabled: Boolean = true,
    val intervalHours: Int = 12,
    val rotationMode: IconPackRotationMode = IconPackRotationMode.SEQUENTIAL,
    val activePackId: String = "",
    val lastRotationMs: Long = 0L,
    val nextRotationMs: Long = 0L,
    val useMacAdbBridge: Boolean = true,
    val useOnDeviceAccessibility: Boolean = true
)
