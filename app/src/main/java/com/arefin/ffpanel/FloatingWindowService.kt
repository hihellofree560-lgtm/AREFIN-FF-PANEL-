package com.arefin.ffpanel

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager

class FloatingWindowService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Create floating window logic here
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
    }
}
