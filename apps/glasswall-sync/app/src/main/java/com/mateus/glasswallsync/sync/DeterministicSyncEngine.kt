package com.mateus.glasswallsync.sync

import com.mateus.glasswallsync.data.WallpaperItem
import kotlin.random.Random

object DeterministicSyncEngine {

    /**
     * Picks a wallpaper deterministically for the current epoch bucket so macOS and Android
     * stay aligned even without LAN connectivity when using identical intervals.
     */
    fun pickSyncedFallback(
        items: List<WallpaperItem>,
        intervalSeconds: Int,
        nowMs: Long = System.currentTimeMillis()
    ): WallpaperItem? {
        if (items.isEmpty()) return null
        val safeInterval = intervalSeconds.coerceAtLeast(15)
        val bucket = (nowMs / 1000L) / safeInterval
        // SplitMix64 hash over epoch bucket -> uniform, deterministic order
        var z = bucket + 0x9E3779B97F4A7C15UL.toLong()
        z = (z xor (z ushr 30)) * -0x40a7b892e31b1a47L
        z = (z xor (z ushr 27)) * -0x6b2fb644ecceee15L
        z = z xor (z ushr 31)
        val idx = ((z and Long.MAX_VALUE) % items.size.toLong()).toInt()
        return items[idx]
    }

    /**
     * Picks a random wallpaper excluding the currently active one.
     */
    fun pickRandomNext(
        items: List<WallpaperItem>,
        currentFilename: String
    ): WallpaperItem? {
        if (items.isEmpty()) return null
        if (items.size == 1) return items.first()
        val candidates = items.filter { it.filename != currentFilename }
        return candidates[Random.nextInt(candidates.size)]
    }
}
