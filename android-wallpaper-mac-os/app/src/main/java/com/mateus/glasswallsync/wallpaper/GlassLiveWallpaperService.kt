package com.mateus.glasswallsync.wallpaper

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.os.Build
import android.os.SystemClock
import android.service.wallpaper.WallpaperService
import android.view.Choreographer
import android.view.SurfaceHolder
import com.mateus.glasswallsync.GlassWallApp
import com.mateus.glasswallsync.data.CropMode
import com.mateus.glasswallsync.data.WallpaperItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.pow

object LiveWallpaperBridge {
    private val _wallpaperEvents = MutableSharedFlow<WallpaperItem>(extraBufferCapacity = 2)
    val wallpaperEvents = _wallpaperEvents.asSharedFlow()

    fun emitWallpaperChange(item: WallpaperItem) {
        _wallpaperEvents.tryEmit(item)
    }
}

/**
 * Zero-idle-cost Live Wallpaper Engine.
 * Draws once on surface creation/change, animates at display refresh rate ONLY during
 * the 2.2-second cinematic cross-dissolve, then halts all frame callbacks (0% CPU/GPU).
 */
class GlassLiveWallpaperService : WallpaperService() {

    override fun onCreateEngine(): Engine = GlassEngine()

    inner class GlassEngine : Engine(), Choreographer.FrameCallback {
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        private var eventJob: Job? = null
        private var decodeJob: Job? = null

        private var surfaceWidth = 1080
        private var surfaceHeight = 2400
        private var isSurfaceVisible = false
        private var isAnimating = false
        private var pendingCinematicReveal = false

        private var currentBitmap: Bitmap? = null
        private var previousBitmap: Bitmap? = null
        private var currentFilename: String = ""

        private var transitionStartMs = 0L
        private val transitionDurationMs = 2400L

        private val basePaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG or Paint.DITHER_FLAG)
        private val overlayPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG or Paint.DITHER_FLAG)
        private val drawMatrix = Matrix()

        override fun onCreate(surfaceHolder: SurfaceHolder) {
            super.onCreate(surfaceHolder)
            val app = applicationContext as? GlassWallApp ?: return
            val settings = app.repository.settings.value
            val initialItem = app.repository.findByFilename(settings.currentWallpaperFilename)
                ?: app.repository.wallpapers.value.firstOrNull()

            if (initialItem != null) {
                loadAndTransitionTo(initialItem, animate = false)
            }

            eventJob = scope.launch {
                LiveWallpaperBridge.wallpaperEvents.collect { item ->
                    val smooth = app.repository.settings.value.smoothTransition
                    loadAndTransitionTo(item, animate = smooth)
                }
            }
        }

        override fun onSurfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
            super.onSurfaceChanged(holder, format, width, height)
            surfaceWidth = width.coerceAtLeast(1)
            surfaceHeight = height.coerceAtLeast(1)
            drawStaticFrame()
        }

        override fun onVisibilityChanged(visible: Boolean) {
            isSurfaceVisible = visible
            if (visible) {
                if (pendingCinematicReveal && previousBitmap != null && currentBitmap != null) {
                    pendingCinematicReveal = false
                    transitionStartMs = SystemClock.uptimeMillis()
                    isAnimating = true
                    Choreographer.getInstance().removeFrameCallback(this)
                    Choreographer.getInstance().postFrameCallback(this)
                } else if (isAnimating) {
                    Choreographer.getInstance().postFrameCallback(this)
                } else {
                    drawStaticFrame()
                }
                // Catch up if Samsung Doze throttled background alarms while in an app / screen off
                val app = applicationContext as? GlassWallApp
                if (app != null) {
                    val s = app.repository.settings.value
                    val elapsedSec = (System.currentTimeMillis() - s.lastSyncTimestampMs) / 1000L
                    if (s.engineEnabled && s.autoStartService &&
                        s.syncMode != com.mateus.glasswallsync.data.SyncMode.MANUAL &&
                        elapsedSec >= s.intervalSeconds
                    ) {
                        scope.launch { runCatching { app.coordinator.syncTick(forceApply = false) } }
                    }
                }
            } else {
                Choreographer.getInstance().removeFrameCallback(this)
                if (isAnimating) {
                    finishTransition()
                }
            }
        }

        override fun onDestroy() {
            Choreographer.getInstance().removeFrameCallback(this)
            decodeJob?.cancel()
            eventJob?.cancel()
            scope.cancel()
            previousBitmap?.let { if (!it.isRecycled) it.recycle() }
            currentBitmap?.let { if (!it.isRecycled) it.recycle() }
            previousBitmap = null
            currentBitmap = null
            super.onDestroy()
        }

        private fun loadAndTransitionTo(item: WallpaperItem, animate: Boolean) {
            if (item.filename == currentFilename && currentBitmap != null) return
            decodeJob?.cancel()
            decodeJob = scope.launch {
                val app = applicationContext as? GlassWallApp ?: return@launch
                val bmp = decodeForSurface(app, item, surfaceWidth, surfaceHeight) ?: return@launch

                android.os.Handler(mainLooper).post {
                    if (animate && currentBitmap != null && !currentBitmap!!.isRecycled) {
                        previousBitmap?.let { old -> if (!old.isRecycled && old !== currentBitmap) old.recycle() }
                        previousBitmap = currentBitmap
                        currentBitmap = bmp
                        currentFilename = item.filename
                        if (isSurfaceVisible) {
                            pendingCinematicReveal = false
                            transitionStartMs = SystemClock.uptimeMillis()
                            isAnimating = true
                            Choreographer.getInstance().removeFrameCallback(this@GlassEngine)
                            Choreographer.getInstance().postFrameCallback(this@GlassEngine)
                        } else {
                            // Queue the cinematic cross-dissolve for the exact moment Home becomes visible
                            pendingCinematicReveal = true
                            isAnimating = false
                        }
                    } else {
                        pendingCinematicReveal = false
                        previousBitmap?.let { old -> if (!old.isRecycled) old.recycle() }
                        previousBitmap = null
                        currentBitmap?.let { old -> if (!old.isRecycled) old.recycle() }
                        currentBitmap = bmp
                        currentFilename = item.filename
                        isAnimating = false
                        drawStaticFrame()
                    }
                }
            }
        }

        override fun doFrame(frameTimeNanos: Long) {
            if (!isAnimating || !isSurfaceVisible) return

            val elapsed = SystemClock.uptimeMillis() - transitionStartMs
            val rawT = (elapsed.toFloat() / transitionDurationMs.toFloat()).coerceIn(0f, 1f)
            // Quintic S-curve (smootherstep) for silky-smooth perceptual cross-dissolve
            val alphaT = rawT * rawT * rawT * (rawT * (rawT * 6f - 15f) + 10f)
            // Cubic ease-out for subtle Ken Burns camera settle
            val scaleT = 1f - (1f - rawT).pow(3f)

            drawTransitionFrame(alphaT, scaleT)

            if (rawT >= 1f) {
                finishTransition()
            } else {
                Choreographer.getInstance().postFrameCallback(this)
            }
        }

        private fun finishTransition() {
            isAnimating = false
            pendingCinematicReveal = false
            Choreographer.getInstance().removeFrameCallback(this)
            previousBitmap?.let { if (!it.isRecycled) it.recycle() }
            previousBitmap = null
            drawStaticFrame()
        }

        private fun drawStaticFrame() {
            val bmp = currentBitmap ?: return
            if (bmp.isRecycled) return
            val holder = surfaceHolder
            val canvas = lockBestCanvas(holder) ?: return
            try {
                canvas.drawColor(android.graphics.Color.BLACK)
                drawCenterCrop(canvas, bmp, scaleBoost = 1f, alpha = 255)
            } finally {
                holder.unlockCanvasAndPost(canvas)
            }
        }

        private fun drawTransitionFrame(alphaT: Float, scaleT: Float) {
            val prev = previousBitmap
            val curr = currentBitmap
            if (curr == null || curr.isRecycled) return
            val holder = surfaceHolder
            val canvas = lockBestCanvas(holder) ?: return
            try {
                canvas.drawColor(android.graphics.Color.BLACK)
                if (prev != null && !prev.isRecycled) {
                    val prevScale = 1f - (0.012f * scaleT)
                    val prevAlpha = ((1f - alphaT * 0.2f) * 255f).toInt().coerceIn(0, 255)
                    drawCenterCrop(canvas, prev, scaleBoost = prevScale, alpha = prevAlpha)
                }
                val currScale = 1.028f - (0.028f * scaleT)
                val currAlpha = (alphaT * 255f).toInt().coerceIn(0, 255)
                drawCenterCrop(canvas, curr, scaleBoost = currScale, alpha = currAlpha)
            } finally {
                holder.unlockCanvasAndPost(canvas)
            }
        }

        private fun drawCenterCrop(canvas: Canvas, bmp: Bitmap, scaleBoost: Float, alpha: Int) {
            val w = canvas.width.toFloat()
            val h = canvas.height.toFloat()
            val bw = bmp.width.toFloat()
            val bh = bmp.height.toFloat()
            val scale = max(w / bw, h / bh) * scaleBoost
            val dx = (w - bw * scale) / 2f
            val dy = (h - bh * scale) / 2f
            drawMatrix.reset()
            drawMatrix.postScale(scale, scale)
            drawMatrix.postTranslate(dx, dy)
            val paint = if (alpha >= 255) basePaint else overlayPaint.apply { this.alpha = alpha }
            canvas.drawBitmap(bmp, drawMatrix, paint)
        }

        private fun lockBestCanvas(holder: SurfaceHolder): Canvas? {
            return runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    holder.lockHardwareCanvas()
                } else {
                    holder.lockCanvas()
                }
            }.getOrNull()
        }

        private fun decodeForSurface(
            app: GlassWallApp,
            item: WallpaperItem,
            reqW: Int,
            reqH: Int
        ): Bitmap? {
            return runCatching {
                val targetW = reqW.coerceIn(720, 2160)
                val targetH = reqH.coerceIn(1280, 3840)
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                app.repository.openWallpaperStream(item).use { BitmapFactory.decodeStream(it, null, bounds) }
                val sample = app.repository.calculateInSampleSize(
                    bounds.outWidth.coerceAtLeast(1),
                    bounds.outHeight.coerceAtLeast(1),
                    targetW,
                    targetH
                )
                val opts = BitmapFactory.Options().apply {
                    inSampleSize = sample
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                }
                app.repository.openWallpaperStream(item).use {
                    BitmapFactory.decodeStream(it, null, opts)
                }
            }.getOrNull()
        }
    }
}
