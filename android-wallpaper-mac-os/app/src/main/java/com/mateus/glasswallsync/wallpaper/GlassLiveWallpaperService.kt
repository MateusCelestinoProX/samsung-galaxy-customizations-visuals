package com.mateus.glasswallsync.wallpaper

import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.service.wallpaper.WallpaperService
import android.view.Choreographer
import android.view.SurfaceHolder
import android.view.WindowManager
import com.mateus.glasswallsync.GlassWallApp
import com.mateus.glasswallsync.data.SyncMode
import com.mateus.glasswallsync.data.WallpaperItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import java.util.concurrent.CopyOnWriteArraySet
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt

object LiveWallpaperBridge {
    private val _wallpaperEvents = MutableSharedFlow<WallpaperItem>(extraBufferCapacity = 2)
    val wallpaperEvents = _wallpaperEvents.asSharedFlow()

    fun emitWallpaperChange(item: WallpaperItem) {
        _wallpaperEvents.tryEmit(item)
    }
}

/**
 * Zero-idle-cost Live Wallpaper Engine hardened for Android 14 / One UI rotation transitions.
 * Uses pure full-frame software Surface locking (`holder.lockCanvas(null)`) to completely eliminate
 * the HWUI `lockHardwareCanvas()` stale-buffer / half-black-screen bug on landscape <-> portrait switches.
 * Draws once on creation/change/stabilization, animates only during cross-dissolve, then idles at 0%.
 */
class GlassLiveWallpaperService : WallpaperService() {

    private val activeEngines = CopyOnWriteArraySet<GlassEngine>()

    override fun onCreateEngine(): Engine = GlassEngine()

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        activeEngines.forEach { it.onHostConfigurationChanged() }
    }

    inner class GlassEngine : Engine(), Choreographer.FrameCallback {
        private val mainHandler = Handler(Looper.getMainLooper())
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        private var eventJob: Job? = null
        private var decodeJob: Job? = null

        private var surfaceWidth = 0
        private var surfaceHeight = 0
        private var lastDrawnWidth = 0
        private var lastDrawnHeight = 0
        private var lastDrawnFilename = ""

        private var isSurfaceCreated = false
        private var isSurfaceVisible = false
        private var isAnimating = false
        private var isDestroyed = false
        private var pendingCinematicReveal = false

        private var currentItem: WallpaperItem? = null
        private var currentBitmap: Bitmap? = null
        private var currentBitmapReqW = 0
        private var currentBitmapReqH = 0
        private var currentFilename: String = ""

        private var previousBitmap: Bitmap? = null

        private var transitionStartMs = 0L
        private val transitionDurationMs = 2400L
        private val stabilizationDelaysMs = longArrayOf(80L, 250L, 550L)

        private val basePaint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.DITHER_FLAG)
        private val directPaint = Paint(Paint.DITHER_FLAG)
        private val overlayPaint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.DITHER_FLAG)
        private val drawMatrix = Matrix()

        private val stabilizationRunnables = mutableListOf<Runnable>()

        override fun onCreate(surfaceHolder: SurfaceHolder) {
            super.onCreate(surfaceHolder)
            activeEngines.add(this)

            val (initW, initH) = resolveDisplaySize()
            surfaceWidth = initW
            surfaceHeight = initH

            val app = applicationContext as? GlassWallApp ?: return
            val settings = app.repository.settings.value
            val initialItem = app.repository.findByFilename(settings.currentWallpaperFilename)
                ?: app.repository.wallpapers.value.firstOrNull()

            if (initialItem != null) {
                currentItem = initialItem
                loadAndTransitionTo(initialItem, animate = false, forceReload = true)
            }

            eventJob = scope.launch {
                LiveWallpaperBridge.wallpaperEvents.collect { item ->
                    mainHandler.post {
                        if (isDestroyed) return@post
                        currentItem = item
                        val smooth = app.repository.settings.value.smoothTransition
                        loadAndTransitionTo(item, animate = smooth, forceReload = false)
                    }
                }
            }
        }

        override fun onSurfaceCreated(holder: SurfaceHolder) {
            super.onSurfaceCreated(holder)
            isSurfaceCreated = true
            syncSurfaceSize(holder, 0, 0)
            ensureBitmapMatchesSurface()
            drawStaticFrame(allowRetry = true)
            scheduleStabilizationRedraws()
        }

        override fun onSurfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
            super.onSurfaceChanged(holder, format, width, height)
            isSurfaceCreated = true
            val prevW = surfaceWidth
            val prevH = surfaceHeight
            syncSurfaceSize(holder, width, height)
            val sizeChanged = prevW != surfaceWidth || prevH != surfaceHeight

            if (sizeChanged && isAnimating) {
                // Stop stale-dimension animation immediately so rotation never paints half-sized frames
                stopAnimation(clearPrevious = true)
            }

            ensureBitmapMatchesSurface()
            drawStaticFrame(allowRetry = true)
            scheduleStabilizationRedraws()
        }

        override fun onSurfaceRedrawNeeded(holder: SurfaceHolder) {
            super.onSurfaceRedrawNeeded(holder)
            isSurfaceCreated = true
            syncSurfaceSize(holder, 0, 0)
            if (isAnimating && (lastDrawnWidth != surfaceWidth || lastDrawnHeight != surfaceHeight)) {
                stopAnimation(clearPrevious = true)
            }
            ensureBitmapMatchesSurface()
            drawStaticFrame(allowRetry = true)
            scheduleStabilizationRedraws()
        }

        override fun onDesiredSizeChanged(desiredWidth: Int, desiredHeight: Int) {
            super.onDesiredSizeChanged(desiredWidth, desiredHeight)
            if (isSurfaceCreated) {
                syncSurfaceSize(surfaceHolder, 0, 0)
                ensureBitmapMatchesSurface()
                scheduleStabilizationRedraws()
            }
        }

        fun onHostConfigurationChanged() {
            mainHandler.post {
                if (isDestroyed || !isSurfaceCreated) return@post
                syncSurfaceSize(surfaceHolder, 0, 0)
                ensureBitmapMatchesSurface()
                drawStaticFrame(allowRetry = true)
                scheduleStabilizationRedraws()
            }
        }

        override fun onVisibilityChanged(visible: Boolean) {
            isSurfaceVisible = visible
            if (visible) {
                val prevW = surfaceWidth
                val prevH = surfaceHeight
                syncSurfaceSize(surfaceHolder, 0, 0)
                val sizeChangedWhileHidden = prevW != surfaceWidth || prevH != surfaceHeight
                val staleDrawnFrame = lastDrawnWidth != surfaceWidth ||
                    lastDrawnHeight != surfaceHeight ||
                    lastDrawnFilename != currentFilename

                if (sizeChangedWhileHidden) {
                    stopAnimation(clearPrevious = true)
                    ensureBitmapMatchesSurface()
                }

                if (pendingCinematicReveal &&
                    !sizeChangedWhileHidden &&
                    previousBitmap != null &&
                    !previousBitmap!!.isRecycled &&
                    currentBitmap != null &&
                    !currentBitmap!!.isRecycled
                ) {
                    pendingCinematicReveal = false
                    transitionStartMs = SystemClock.uptimeMillis()
                    isAnimating = true
                    Choreographer.getInstance().removeFrameCallback(this)
                    Choreographer.getInstance().postFrameCallback(this)
                } else if (isAnimating && !sizeChangedWhileHidden) {
                    Choreographer.getInstance().postFrameCallback(this)
                } else {
                    pendingCinematicReveal = false
                    ensureBitmapMatchesSurface()
                    if (staleDrawnFrame || sizeChangedWhileHidden || !isAnimating) {
                        drawStaticFrame(allowRetry = true)
                    }
                    scheduleStabilizationRedraws()
                }

                // Catch up if Samsung Doze throttled background alarms while in an app / screen off
                val app = applicationContext as? GlassWallApp
                if (app != null) {
                    val s = app.repository.settings.value
                    val elapsedSec = (System.currentTimeMillis() - s.lastSyncTimestampMs) / 1000L
                    if (s.engineEnabled && s.autoStartService &&
                        s.syncMode != SyncMode.MANUAL &&
                        elapsedSec >= s.intervalSeconds
                    ) {
                        scope.launch { runCatching { app.coordinator.syncTick(forceApply = false) } }
                    }
                }
            } else {
                cancelStabilizationRedraws()
                Choreographer.getInstance().removeFrameCallback(this)
                if (isAnimating) {
                    stopAnimation(clearPrevious = true)
                }
            }
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            isSurfaceCreated = false
            cancelStabilizationRedraws()
            Choreographer.getInstance().removeFrameCallback(this)
            stopAnimation(clearPrevious = true)
            super.onSurfaceDestroyed(holder)
        }

        override fun onDestroy() {
            isDestroyed = true
            isSurfaceCreated = false
            activeEngines.remove(this)
            cancelStabilizationRedraws()
            mainHandler.removeCallbacksAndMessages(null)
            Choreographer.getInstance().removeFrameCallback(this)
            decodeJob?.cancel()
            eventJob?.cancel()
            scope.cancel()
            recycleSafely(previousBitmap)
            recycleSafely(currentBitmap)
            previousBitmap = null
            currentBitmap = null
            super.onDestroy()
        }

        private fun stopAnimation(clearPrevious: Boolean) {
            isAnimating = false
            pendingCinematicReveal = false
            Choreographer.getInstance().removeFrameCallback(this)
            if (clearPrevious) {
                if (previousBitmap !== currentBitmap) {
                    recycleSafely(previousBitmap)
                }
                previousBitmap = null
            }
        }

        private fun cancelStabilizationRedraws() {
            stabilizationRunnables.forEach { mainHandler.removeCallbacks(it) }
            stabilizationRunnables.clear()
        }

        private fun scheduleStabilizationRedraws() {
            cancelStabilizationRedraws()
            if (isDestroyed || !isSurfaceCreated) return
            stabilizationDelaysMs.forEach { delayMs ->
                lateinit var runnable: Runnable
                runnable = Runnable {
                    stabilizationRunnables.remove(runnable)
                    if (isDestroyed || !isSurfaceCreated) return@Runnable
                    val prevW = surfaceWidth
                    val prevH = surfaceHeight
                    syncSurfaceSize(surfaceHolder, 0, 0)
                    val changed = prevW != surfaceWidth || prevH != surfaceHeight
                    val needsRedraw = changed ||
                        lastDrawnWidth != surfaceWidth ||
                        lastDrawnHeight != surfaceHeight ||
                        lastDrawnFilename != currentFilename
                    if (changed) {
                        ensureBitmapMatchesSurface()
                    }
                    if (needsRedraw && !isAnimating) {
                        drawStaticFrame(allowRetry = false)
                    }
                }
                stabilizationRunnables.add(runnable)
                mainHandler.postDelayed(runnable, delayMs)
            }
        }

        private fun scheduleSingleRetry(delayMs: Long = 100L) {
            if (isDestroyed || !isSurfaceCreated) return
            lateinit var runnable: Runnable
            runnable = Runnable {
                stabilizationRunnables.remove(runnable)
                if (isDestroyed || !isSurfaceCreated) return@Runnable
                syncSurfaceSize(surfaceHolder, 0, 0)
                if (!isAnimating) {
                    drawStaticFrame(allowRetry = false)
                }
            }
            stabilizationRunnables.add(runnable)
            mainHandler.postDelayed(runnable, delayMs)
        }

        private fun ensureBitmapMatchesSurface() {
            val item = currentItem ?: return
            if (surfaceWidth <= 0 || surfaceHeight <= 0) return
            if (needsRedecodeForSurface(item.filename, surfaceWidth, surfaceHeight)) {
                loadAndTransitionTo(item, animate = false, forceReload = true)
            }
        }

        private fun needsRedecodeForSurface(filename: String, reqW: Int, reqH: Int): Boolean {
            val bmp = currentBitmap
            if (bmp == null || bmp.isRecycled || filename != currentFilename) return true
            val wasLandscape = currentBitmapReqW > currentBitmapReqH
            val nowLandscape = reqW > reqH
            if (wasLandscape != nowLandscape) return true
            val widthGrowth = reqW.toFloat() / currentBitmapReqW.coerceAtLeast(1).toFloat()
            val heightGrowth = reqH.toFloat() / currentBitmapReqH.coerceAtLeast(1).toFloat()
            val widthRatioDiff = abs(reqW - currentBitmapReqW).toFloat() / reqW.coerceAtLeast(1).toFloat()
            val heightRatioDiff = abs(reqH - currentBitmapReqH).toFloat() / reqH.coerceAtLeast(1).toFloat()
            return widthGrowth > 1.12f || heightGrowth > 1.12f || widthRatioDiff > 0.15f || heightRatioDiff > 0.15f
        }

        private fun loadAndTransitionTo(item: WallpaperItem, animate: Boolean, forceReload: Boolean) {
            val targetW = surfaceWidth.takeIf { it > 0 } ?: resolveDisplaySize().first
            val targetH = surfaceHeight.takeIf { it > 0 } ?: resolveDisplaySize().second

            if (!forceReload && !needsRedecodeForSurface(item.filename, targetW, targetH)) {
                return
            }

            decodeJob?.cancel()
            decodeJob = scope.launch {
                val app = applicationContext as? GlassWallApp ?: return@launch
                val bmp = decodeForSurface(app, item, targetW, targetH) ?: return@launch

                mainHandler.post {
                    if (isDestroyed) {
                        recycleSafely(bmp)
                        return@post
                    }
                    // Discard if orientation/dimensions changed significantly while decoding
                    val latestW = surfaceWidth.takeIf { it > 0 } ?: targetW
                    val latestH = surfaceHeight.takeIf { it > 0 } ?: targetH
                    val decodedLandscape = targetW > targetH
                    val latestLandscape = latestW > latestH
                    if (decodedLandscape != latestLandscape) {
                        recycleSafely(bmp)
                        currentItem?.let { loadAndTransitionTo(it, animate = false, forceReload = true) }
                        return@post
                    }

                    val canAnimate = animate &&
                        currentBitmap != null &&
                        !currentBitmap!!.isRecycled &&
                        currentFilename != item.filename &&
                        currentBitmap!!.width == bmp.width &&
                        currentBitmap!!.height == bmp.height

                    if (canAnimate) {
                        if (previousBitmap !== currentBitmap) {
                            recycleSafely(previousBitmap)
                        }
                        previousBitmap = currentBitmap
                        currentBitmap = bmp
                        currentBitmapReqW = targetW
                        currentBitmapReqH = targetH
                        currentFilename = item.filename
                        if (isSurfaceVisible && isSurfaceCreated) {
                            pendingCinematicReveal = false
                            transitionStartMs = SystemClock.uptimeMillis()
                            isAnimating = true
                            Choreographer.getInstance().removeFrameCallback(this@GlassEngine)
                            Choreographer.getInstance().postFrameCallback(this@GlassEngine)
                        } else {
                            // Queue cross-dissolve for when Home becomes visible
                            pendingCinematicReveal = true
                            isAnimating = false
                            drawStaticFrame(allowRetry = false)
                        }
                    } else {
                        stopAnimation(clearPrevious = true)
                        recycleSafely(currentBitmap)
                        currentBitmap = bmp
                        currentBitmapReqW = targetW
                        currentBitmapReqH = targetH
                        currentFilename = item.filename
                        drawStaticFrame(allowRetry = true)
                    }
                }
            }
        }

        override fun doFrame(frameTimeNanos: Long) {
            if (isDestroyed || !isAnimating || !isSurfaceVisible || !isSurfaceCreated) return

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
            stopAnimation(clearPrevious = true)
            drawStaticFrame(allowRetry = true)
        }

        private fun drawStaticFrame(allowRetry: Boolean) {
            if (isDestroyed || !isSurfaceCreated) return
            val bmp = currentBitmap ?: return
            if (bmp.isRecycled) return
            val holder = surfaceHolder
            val canvas = lockFullSoftwareCanvas(holder)
            if (canvas == null) {
                if (allowRetry) scheduleSingleRetry(100L)
                return
            }

            var mismatchDetected = false
            try {
                val cw = canvas.width
                val ch = canvas.height
                if (cw <= 0 || ch <= 0) {
                    mismatchDetected = true
                    return
                }
                canvas.drawColor(Color.BLACK)
                drawCover(canvas, bmp, scaleBoost = 1f, alpha = 255)
                lastDrawnWidth = cw
                lastDrawnHeight = ch
                lastDrawnFilename = currentFilename
                if (surfaceWidth > 0 && surfaceHeight > 0 && (cw != surfaceWidth || ch != surfaceHeight)) {
                    mismatchDetected = true
                }
            } finally {
                runCatching { holder.unlockCanvasAndPost(canvas) }
            }

            if (mismatchDetected && allowRetry) {
                scheduleSingleRetry(120L)
            }
        }

        private fun drawTransitionFrame(alphaT: Float, scaleT: Float) {
            if (isDestroyed || !isSurfaceCreated) return
            val prev = previousBitmap
            val curr = currentBitmap
            if (curr == null || curr.isRecycled) return
            val holder = surfaceHolder
            val canvas = lockFullSoftwareCanvas(holder) ?: return
            try {
                if (canvas.width <= 0 || canvas.height <= 0) return
                // Draw previous frame fully opaque as background to avoid black bleed and cut blend cost
                if (prev != null && !prev.isRecycled) {
                    drawCover(canvas, prev, scaleBoost = 1f, alpha = 255)
                } else {
                    canvas.drawColor(Color.BLACK)
                }
                val currScale = 1.028f - (0.028f * scaleT)
                val currAlpha = (alphaT * 255f).toInt().coerceIn(0, 255)
                drawCover(canvas, curr, scaleBoost = currScale, alpha = currAlpha)
                lastDrawnWidth = canvas.width
                lastDrawnHeight = canvas.height
                lastDrawnFilename = currentFilename
            } finally {
                runCatching { holder.unlockCanvasAndPost(canvas) }
            }
        }

        private fun drawCover(canvas: Canvas, bmp: Bitmap, scaleBoost: Float, alpha: Int) {
            val cw = canvas.width
            val ch = canvas.height
            if (cw <= 0 || ch <= 0 || bmp.isRecycled) return
            val bw = bmp.width
            val bh = bmp.height
            if (bw <= 0 || bh <= 0) return

            if (scaleBoost == 1f && bw == cw && bh == ch) {
                val paint = if (alpha >= 255) directPaint else overlayPaint.apply { this.alpha = alpha }
                canvas.drawBitmap(bmp, 0f, 0f, paint)
                return
            }

            val scale = max(cw.toFloat() / bw.toFloat(), ch.toFloat() / bh.toFloat()) * scaleBoost
            val dx = (cw.toFloat() - bw.toFloat() * scale) / 2f
            val dy = (ch.toFloat() - bh.toFloat() * scale) / 2f
            drawMatrix.reset()
            drawMatrix.postScale(scale, scale)
            drawMatrix.postTranslate(dx, dy)
            val paint = if (alpha >= 255) basePaint else overlayPaint.apply { this.alpha = alpha }
            canvas.drawBitmap(bmp, drawMatrix, paint)
        }

        private fun lockFullSoftwareCanvas(holder: SurfaceHolder): Canvas? {
            if (!isSurfaceCreated) return null
            val surface = holder.surface ?: return null
            if (!surface.isValid) return null
            // Pure full-frame software canvas avoids Android 14 / One UI HWUI rotation half-black bug
            return runCatching { holder.lockCanvas(null) }.getOrNull()
        }

        private fun syncSurfaceSize(holder: SurfaceHolder, widthHint: Int, heightHint: Int) {
            if (widthHint > 0 && heightHint > 0) {
                surfaceWidth = widthHint
                surfaceHeight = heightHint
                return
            }
            val frame = holder.surfaceFrame
            if (frame != null && frame.width() > 0 && frame.height() > 0) {
                surfaceWidth = frame.width()
                surfaceHeight = frame.height()
                return
            }
            if (surfaceWidth <= 0 || surfaceHeight <= 0) {
                val (w, h) = resolveDisplaySize()
                surfaceWidth = w
                surfaceHeight = h
            }
        }

        private fun resolveDisplaySize(): Pair<Int, Int> {
            return runCatching {
                val wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    val b = wm.currentWindowMetrics.bounds
                    b.width().coerceAtLeast(720) to b.height().coerceAtLeast(720)
                } else {
                    val dm = resources.displayMetrics
                    dm.widthPixels.coerceAtLeast(720) to dm.heightPixels.coerceAtLeast(720)
                }
            }.getOrElse { 1080 to 2400 }
        }

        private fun decodeForSurface(
            app: GlassWallApp,
            item: WallpaperItem,
            reqW: Int,
            reqH: Int
        ): Bitmap? {
            return runCatching {
                val isLandscape = reqW > reqH
                val targetW = if (isLandscape) reqW.coerceIn(1280, 3840) else reqW.coerceIn(720, 2160)
                val targetH = if (isLandscape) reqH.coerceIn(720, 2160) else reqH.coerceIn(1280, 3840)

                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                app.repository.openWallpaperStream(item).use { BitmapFactory.decodeStream(it, null, bounds) }
                if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@runCatching null

                val sample = app.repository.calculateInSampleSize(
                    bounds.outWidth,
                    bounds.outHeight,
                    targetW,
                    targetH
                )
                val opts = BitmapFactory.Options().apply {
                    inSampleSize = sample
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                }
                val raw = app.repository.openWallpaperStream(item).use {
                    BitmapFactory.decodeStream(it, null, opts)
                } ?: return@runCatching null

                // Pre-crop to exact target surface dimensions for instant 1:1 blit & smooth cross-dissolve
                val outW = targetW.coerceAtLeast(1)
                val outH = targetH.coerceAtLeast(1)
                if (raw.width == outW && raw.height == outH) {
                    return@runCatching raw
                }

                val out = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(out)
                val scale = max(outW.toFloat() / raw.width.toFloat(), outH.toFloat() / raw.height.toFloat())
                val dx = (outW - raw.width * scale) / 2f
                val dy = (outH - raw.height * scale) / 2f
                val matrix = Matrix().apply {
                    postScale(scale, scale)
                    postTranslate(dx, dy)
                }
                val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG or Paint.DITHER_FLAG)
                canvas.drawBitmap(raw, matrix, paint)
                if (out !== raw) {
                    raw.recycle()
                }
                out
            }.getOrNull()
        }

        private fun recycleSafely(bmp: Bitmap?) {
            if (bmp != null && !bmp.isRecycled) {
                runCatching { bmp.recycle() }
            }
        }
    }
}
