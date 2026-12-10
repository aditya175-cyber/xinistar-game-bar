package com.xinistar.gamebar.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.content.res.Configuration
import android.os.Build
import android.os.PowerManager
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.lifecycleScope
import com.xinistar.gamebar.R
import com.xinistar.gamebar.XinistarApp
import com.xinistar.gamebar.domain.model.AppPermission
import com.xinistar.gamebar.domain.session.GameSessionEngine
import com.xinistar.gamebar.overlay.XinistarOverlayManager
import com.xinistar.gamebar.ui.MainActivity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class XinistarMonitorService : LifecycleService() {
    private lateinit var engine: GameSessionEngine
    private lateinit var overlay: XinistarOverlayManager
    private val screenOn = MutableStateFlow(true)

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            screenOn.value = intent.action == Intent.ACTION_SCREEN_ON
        }
    }

    override fun onCreate() {
        super.onCreate()
        startInForeground() // wajib dalam 5 detik setelah startForegroundService
        val container = (application as XinistarApp).container
        engine = container.newSessionEngine()
        overlay = container.newOverlayManager(this)
        lifecycleScope.launch {
            engine.state.collect { state ->
                if (state != null && state.showGameBar) overlay.show(state) else overlay.hide()
            }
        }
        screenOn.value = getSystemService(PowerManager::class.java).isInteractive
        ContextCompat.registerReceiver(
            this, screenReceiver,
            IntentFilter().apply {
                addAction(Intent.ACTION_SCREEN_ON)
                addAction(Intent.ACTION_SCREEN_OFF)
            },
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        lifecycleScope.launch { monitor() }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        return START_STICKY
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        overlay.onConfigurationChanged()
    }

    override fun onDestroy() {
        overlay.hide()
        unregisterReceiver(screenReceiver)
        // Scope service ikut dibatalkan; pemulihan pengaturan harus selesai di scope aplikasi.
        (application as XinistarApp).container.applicationScope.launch { engine.shutdown() }
        super.onDestroy()
    }

    private suspend fun monitor() {
        val container = (application as XinistarApp).container
        if (!container.permissionChecker.isGranted(AppPermission.USAGE_ACCESS)) {
            container.settingsStore.setServiceEnabled(false)
            stopSelf()
            return
        }
        if (!container.settingsStore.serviceEnabled.first()) {
            stopSelf()
            return
        }
        engine.restoreFromStore()
        val detector = ForegroundAppDetector(this)
        // Layar mati -> loop dibatalkan (tanpa polling); layar menyala -> langsung poll lagi.
        screenOn.collectLatest { on ->
            while (on) {
                try {
                    engine.onForeground(withContext(Dispatchers.Default) { detector.current() })
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e(TAG, "Gagal memproses poll; mencoba lagi", e)
                }
                delay(POLL_INTERVAL_MS)
            }
        }
    }

    private fun startInForeground() {
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, getString(R.string.notif_channel_name), NotificationManager.IMPORTANCE_LOW),
        )
        val tap = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(getString(R.string.notif_title))
            .setContentText(getString(R.string.notif_text))
            .setContentIntent(tap)
            .setOngoing(true)
            .setSilent(true)
            .build()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private companion object {
        const val TAG = "XinistarMonitor"
        const val CHANNEL_ID = "monitor"
        const val NOTIFICATION_ID = 1
        const val POLL_INTERVAL_MS = 2_000L
    }
}
