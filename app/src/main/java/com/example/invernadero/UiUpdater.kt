package com.example.invernadero

import android.app.Activity
import android.os.Handler
import android.os.Looper

class UiUpdater(private val activity: Activity, private val block: () -> Unit) {
    private val handler = Handler(Looper.getMainLooper())
    private var running = false
    private val runnable = object : Runnable {
        override fun run() {
            if (!activity.isFinishing) block()
            if (running) handler.postDelayed(this, 500) // refresca 2 veces por segundo
        }
    }

    fun start() { if (!running) { running = true; handler.post(runnable) } }
    fun stop()  { running = false; handler.removeCallbacks(runnable) }
}
