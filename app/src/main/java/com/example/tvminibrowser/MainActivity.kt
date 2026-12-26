package com.example.tvminibrowser

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.view.KeyEvent
import android.view.WindowManager
import android.webkit.WebView
import android.webkit.WebViewClient

class MainActivity : Activity() {

    private lateinit var webView: WebView
    private var refreshReceiver: BroadcastReceiver? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Не даём экрану погаснуть, пока приложение на переднем плане
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.databaseEnabled = true
            webViewClient = WebViewClient()
            loadUrl("http://display.emias.mosreg.ru/MOPD/devices/KDOTV")
            isFocusable = true
            isFocusableInTouchMode = true
            requestFocus()
        }

        setContentView(webView)

        // Приёмник сигнала от AlarmManager: обновляем страницу в 8:00
        refreshReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                if (intent?.action == AlarmReceiver.ACTION_REFRESH) {
                    webView.reload()
                }
            }
        }
        registerReceiver(refreshReceiver, IntentFilter(AlarmReceiver.ACTION_REFRESH))

        // Планируем ежедневный будильник на 8:00
        AlarmReceiver.scheduleDailyAlarm(this)
    }

    override fun onDestroy() {
        super.onDestroy()
        refreshReceiver?.let { unregisterReceiver(it) }
        refreshReceiver = null
    }

    // Кнопка «Назад» на пульте: назад по истории WebView, иначе — выход
    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK && webView.canGoBack()) {
            webView.goBack()
            return true
        }
        return super.onKeyDown(keyCode, event)
    }
}
