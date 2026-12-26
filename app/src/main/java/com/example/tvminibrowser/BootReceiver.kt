package com.example.tvminibrowser

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            // После включения питания заново планируем будильник на 8:00
            AlarmReceiver.scheduleDailyAlarm(context)
        }
    }
}
