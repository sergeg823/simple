package com.example.tvminibrowser

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        // Отправить широковещательный сигнал для обновления WebView
        context.sendBroadcast(Intent("com.example.tvminibrowser.REFRESH_PAGE"))
        // Перепланировать будильник на следующие сутки
        scheduleDailyAlarm(context)
    }
}
