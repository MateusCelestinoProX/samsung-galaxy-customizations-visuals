package com.mateus.glasswallsync.ui.components

import android.annotation.SuppressLint
import android.graphics.Color as AndroidColor
import android.view.View
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.webkit.WebViewAssetLoader
import org.json.JSONObject
import java.lang.ref.WeakReference

object BinauralShaderBridge {
    private var webViewRef: WeakReference<WebView> = WeakReference(null)

    fun attach(webView: WebView) {
        webViewRef = WeakReference(webView)
    }

    fun setSuspended(suspend: Boolean) {
        val wv = webViewRef.get() ?: return
        wv.post {
            wv.evaluateJavascript(
                "if (window.suspendBinauralVisuals) { window.suspendBinauralVisuals($suspend); }",
                null
            )
            if (suspend) {
                wv.onPause()
            } else {
                wv.onResume()
            }
        }
    }

    fun nextShader() {
        val wv = webViewRef.get() ?: return
        wv.post {
            wv.evaluateJavascript(
                "if (window.nextBinauralShader) { window.nextBinauralShader(); }",
                null
            )
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun BinauralShaderBackdrop(
    shaderId: String,
    speedSec: Int,
    blurPx: Int,
    dimPercent: Int,
    suspended: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var pageLoaded by remember { mutableStateOf(false) }

    val assetLoader = remember(context) {
        WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(context))
            .build()
    }

    val webView = remember(context) {
        WebView(context).apply {
            setBackgroundColor(AndroidColor.BLACK)
            setLayerType(View.LAYER_TYPE_HARDWARE, null)
            isVerticalScrollBarEnabled = false
            isHorizontalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_NEVER
            setOnTouchListener { _, _ -> false }

            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                allowFileAccess = false
                allowContentAccess = false
                useWideViewPort = true
                loadWithOverviewMode = true
                cacheMode = WebSettings.LOAD_DEFAULT
                mediaPlaybackRequiresUserGesture = false
            }

            webViewClient = object : WebViewClient() {
                override fun shouldInterceptRequest(
                    view: WebView?,
                    request: WebResourceRequest
                ): WebResourceResponse? {
                    return assetLoader.shouldInterceptRequest(request.url)
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    pageLoaded = true
                }
            }

            BinauralShaderBridge.attach(this)
            loadUrl("https://appassets.androidplatform.net/assets/binaural_shaders/shader_host.html")
        }
    }

    LaunchedEffect(pageLoaded, shaderId, speedSec, blurPx, dimPercent) {
        if (!pageLoaded) return@LaunchedEffect
        val payload = JSONObject()
            .put("shaderId", shaderId)
            .put("speedMs", speedSec.coerceIn(3, 60) * 1000)
            .put("blurPx", blurPx.coerceIn(0, 25))
            .put("dimPercent", dimPercent.coerceIn(0, 90))
            .toString()
        webView.evaluateJavascript(
            "if (window.applyBinauralShaderConfig) { window.applyBinauralShaderConfig($payload); }",
            null
        )
    }

    LaunchedEffect(pageLoaded, suspended) {
        if (!pageLoaded) return@LaunchedEffect
        BinauralShaderBridge.setSuspended(suspended)
    }

    DisposableEffect(webView) {
        onDispose {
            webView.evaluateJavascript(
                "if (window.stopWebGLBackground) { window.stopWebGLBackground(); }",
                null
            )
            webView.destroy()
        }
    }

    AndroidView(
        factory = { webView },
        modifier = modifier.fillMaxSize()
    )
}
