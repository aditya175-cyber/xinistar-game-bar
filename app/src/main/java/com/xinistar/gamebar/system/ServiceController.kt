package com.xinistar.gamebar.system

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.xinistar.gamebar.service.XinistarMonitorService

class ServiceController(context: Context) {
    private val appContext = context.applicationContext
    private val intent get() = Intent(appContext, XinistarMonitorService::class.java)

    fun start() = ContextCompat.startForegroundService(appContext, intent)
    fun stop() {
        appContext.stopService(intent)
    }
}
