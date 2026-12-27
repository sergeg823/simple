package com.example.tvminibrowser

import android.app.Activity
import android.graphics.Bitmap
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.WindowManager
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient

class MainActivity : Activity() {

    private lateinit var webView: WebView
    private val targetUrl = "https://google.com" // <-- Впишите сюда адрес вашего сайта

    private val handler = Handler(Looper.getMainLooper())
    private val retryDelayMs = 60_000L // Повтор через 1 минуту при ошибке
    private val loadTimeoutMs = 30_000L // Максимальное время ожидания загрузки (30 сек)
    private var isRetryScheduled = false

    private val reloadRunnable = Runnable {
        isRetryScheduled = false
        webView.clearCache(false)
        if (webView.url == null || webView.url == "about:blank") {
            webView.loadUrl(targetUrl)
        } else {
            webView.reload()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Не даём экрану телевизора погаснуть
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.databaseEnabled = true

            webViewClient = object : WebViewClient() {

                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                    super.onPageStarted(view, url, favicon)
                    cancelTimers()
                    // Сторожевой таймер: если за 30 сек страница зависла и не догрузилась — перезагрузим через минуту
                    scheduleReload(loadTimeoutMs + retryDelayMs)
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    cancelTimers()

                    // Через 3 секунды после загрузки проверяем, не остался ли экран пустым
                    handler.postDelayed({
                        view?.evaluateJavascript("(function() { return document.body.innerText.trim(); })();") { result ->
                            val text = result?.trim('"') ?: ""
                            if (text.length < 10 || text.contains("Ошибка", ignoreCase = true)) {
                                scheduleReload(retryDelayMs)
                            }
                        }
                    }, 3_000L)
                }

                // Сетевые ошибки и недоступность сервера
                override fun onReceivedError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    error: WebResourceError?
                ) {
                    super.onReceivedError(view, request, error)
                    if (request?.isForMainFrame == true) {
                        scheduleReload(retryDelayMs)
                    }
                }

                // HTTP-ошибки сервера (500, 502, 503, 404 и т.д.)
                override fun onReceivedHttpError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    errorResponse: WebResourceResponse?
                ) {
                    super.onReceivedHttpError(view, request, errorResponse)
                    if (request?.isForMainFrame == true) {
                        scheduleReload(retryDelayMs)
                    }
                }

                // Восстановление при внутреннем сбое движка Chromium
                override fun onRenderProcessGone(
                    view: WebView?,
                    detail: RenderProcessGoneDetail?
                ): Boolean {
                    recreate()
                    return true
                }
            }

            loadUrl(targetUrl)
            isFocusable = true
            isFocusableInTouchMode = true
            requestFocus()
        }

        setContentView(webView)
    }

    private fun scheduleReload(delayMs: Long) {
        if (!isRetryScheduled) {
            isRetryScheduled = true
            handler.postDelayed(reloadRunnable, delayMs)
        }
    }

    private fun cancelTimers() {
        handler.removeCallbacksAndMessages(null)
        isRetryScheduled = false
    }

    override fun onDestroy() {
        super.onDestroy()
        cancelTimers()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK && webView.canGoBack()) {
            webView.goBack()
            return true
        }
        return super.onKeyDown(keyCode, event)
    }
}
