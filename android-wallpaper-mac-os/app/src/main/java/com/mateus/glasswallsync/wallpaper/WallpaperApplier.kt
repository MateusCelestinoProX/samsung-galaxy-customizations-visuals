package com.mateus.glasswallsync.wallpaper

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Rect
import android.os.Build
import android.view.WindowManager
import com.mateus.glasswallsync.data.CropMode
import com.mateus.glasswallsync.data.WallpaperItem
import com.mateus.glasswallsync.data.WallpaperRepository
import com.mateus.glasswallsync.data.WallpaperTarget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

class WallpaperApplier(
    private val context: Context,
    private val repository: WallpaperRepository
) {
    private val applyMutex = Mutex()
    private val lastAppliedCacheFile = File(context.filesDir, "last_applied_wallpaper.jpg")

    suspend fun applyWallpaper(
        item: WallpaperItem,
        target: WallpaperTarget = repository.settings.value.target,
        cropMode: CropMode = repository.settings.value.cropMode,
        reason: String = "Sincronizado"
    ): Result<Unit> = withContext(Dispatchers.IO) {
        applyMutex.withLock {
            runCatching {
                val wm = WallpaperManager.getInstance(context)
                val (screenW, screenH) = getDeviceDisplaySize()
                val settings = repository.settings.value

                val maxDecodeW = if (cropMode == CropMode.SMART_WIDE) screenW * 2 else screenW
                val maxDecodeH = screenH

                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                repository.openWallpaperStream(item).use { BitmapFactory.decodeStream(it, null, bounds) }

                val sampleSize = repository.calculateInSampleSize(
                    bounds.outWidth.coerceAtLeast(1),
                    bounds.outHeight.coerceAtLeast(1),
                    maxDecodeW,
                    maxDecodeH
                )

                val decodeOpts = BitmapFactory.Options().apply {
                    inSampleSize = sampleSize
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                }

                val rawBitmap = repository.openWallpaperStream(item).use {
                    BitmapFactory.decodeStream(it, null, decodeOpts)
                } ?: error("Falha ao decodificar ${item.filename}")

                val preparedBitmap = prepareWallpaperBitmap(rawBitmap, screenW, screenH, cropMode)
                if (preparedBitmap !== rawBitmap) {
                    rawBitmap.recycle()
                }

                try {
                    val wmFlags = when (target) {
                        WallpaperTarget.HOME -> WallpaperManager.FLAG_SYSTEM
                        WallpaperTarget.LOCK -> WallpaperManager.FLAG_LOCK
                        WallpaperTarget.BOTH -> WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK
                    }

                    // Cinematic smooth cross-dissolve on Android Home/Lock when transitioning from previous wallpaper
                    if (settings.smoothTransition &&
                        settings.currentWallpaperFilename.isNotBlank() &&
                        settings.currentWallpaperFilename != item.filename &&
                        lastAppliedCacheFile.exists()
                    ) {
                        runSmoothCrossfadeFrames(wm, preparedBitmap, wmFlags)
                    }

                    val visibleHint = Rect(0, 0, preparedBitmap.width, preparedBitmap.height)
                    wm.setBitmap(preparedBitmap, visibleHint, true, wmFlags)
                    saveLastAppliedSnapshot(preparedBitmap)
                } finally {
                    if (!preparedBitmap.isRecycled) {
                        preparedBitmap.recycle()
                    }
                }

                repository.updateSettings {
                    it.copy(
                        currentWallpaperFilename = item.filename,
                        lastSyncTimestampMs = System.currentTimeMillis()
                    )
                }
                repository.addLog("$reason: ${item.title} (${item.badge}) → ${target.label}")
            }
        }
    }

    private suspend fun runSmoothCrossfadeFrames(
        wm: WallpaperManager,
        targetBitmap: Bitmap,
        wmFlags: Int
    ) {
        val prevBitmap = runCatching {
            BitmapFactory.decodeFile(lastAppliedCacheFile.absolutePath)
        }.getOrNull() ?: return

        val stepW = prevBitmap.width.coerceAtLeast(360)
        val stepH = prevBitmap.height.coerceAtLeast(640)
        val nextSmall = Bitmap.createScaledBitmap(targetBitmap, stepW, stepH, true)
        val frame = Bitmap.createBitmap(stepW, stepH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(frame)
        val basePaint = Paint(Paint.FILTER_BITMAP_FLAG)
        val blendPaint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.DITHER_FLAG)
        val hint = Rect(0, 0, stepW, stepH)

        try {
            val alphas = listOf(72, 148, 214)
            for (alpha in alphas) {
                canvas.drawBitmap(prevBitmap, 0f, 0f, basePaint)
                blendPaint.alpha = alpha
                canvas.drawBitmap(nextSmall, 0f, 0f, blendPaint)
                wm.setBitmap(frame, hint, false, wmFlags)
                delay(90L)
            }
        } catch (_: Exception) {
            // Fall through safely to full-resolution final frame
        } finally {
            if (!prevBitmap.isRecycled) prevBitmap.recycle()
            if (!nextSmall.isRecycled) nextSmall.recycle()
            if (!frame.isRecycled) frame.recycle()
        }
    }

    private fun saveLastAppliedSnapshot(fullBitmap: Bitmap) {
        runCatching {
            val snapW = 720
            val snapH = ((fullBitmap.height.toFloat() / fullBitmap.width.toFloat()) * snapW)
                .roundToInt()
                .coerceIn(720, 1600)
            val snap = Bitmap.createScaledBitmap(fullBitmap, snapW, snapH, true)
            try {
                FileOutputStream(lastAppliedCacheFile).use { out ->
                    snap.compress(Bitmap.CompressFormat.JPEG, 86, out)
                }
            } finally {
                if (snap !== fullBitmap && !snap.isRecycled) snap.recycle()
            }
        }
    }

    private fun prepareWallpaperBitmap(
        src: Bitmap,
        screenW: Int,
        screenH: Int,
        cropMode: CropMode
    ): Bitmap {
        return when (cropMode) {
            CropMode.CENTER_CROP -> {
                val out = Bitmap.createBitmap(screenW, screenH, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(out)
                val scale = max(
                    screenW.toFloat() / src.width.toFloat(),
                    screenH.toFloat() / src.height.toFloat()
                )
                val dx = (screenW - src.width * scale) / 2f
                val dy = (screenH - src.height * scale) / 2f
                val matrix = Matrix().apply {
                    postScale(scale, scale)
                    postTranslate(dx, dy)
                }
                val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG or Paint.DITHER_FLAG)
                canvas.drawBitmap(src, matrix, paint)
                out
            }
            CropMode.SMART_WIDE -> {
                val scale = screenH.toFloat() / src.height.toFloat()
                val targetW = (src.width * scale).roundToInt().coerceIn(screenW, (screenW * 2.5f).roundToInt())
                val out = Bitmap.createBitmap(targetW, screenH, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(out)
                val drawScale = max(
                    targetW.toFloat() / src.width.toFloat(),
                    screenH.toFloat() / src.height.toFloat()
                )
                val dx = (targetW - src.width * drawScale) / 2f
                val dy = (screenH - src.height * drawScale) / 2f
                val matrix = Matrix().apply {
                    postScale(drawScale, drawScale)
                    postTranslate(dx, dy)
                }
                val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG or Paint.DITHER_FLAG)
                canvas.drawBitmap(src, matrix, paint)
                out
            }
        }
    }

    private fun getDeviceDisplaySize(): Pair<Int, Int> {
        val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val bounds = windowManager.currentWindowMetrics.bounds
            bounds.width().coerceAtLeast(1080) to bounds.height().coerceAtLeast(1920)
        } else {
            val dm = context.resources.displayMetrics
            min(dm.widthPixels, 2160).coerceAtLeast(1080) to
                min(dm.heightPixels, 3840).coerceAtLeast(1920)
        }
    }
}
