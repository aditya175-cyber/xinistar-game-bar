package com.xinistar.gamebar.system

import android.app.NotificationManager
import android.content.Context
import android.media.AudioManager
import android.provider.Settings
import android.util.Log
import com.xinistar.gamebar.domain.model.DndMode
import com.xinistar.gamebar.domain.model.GameProfile
import com.xinistar.gamebar.domain.model.GameProfile.Companion.SYSTEM_DEFAULT
import com.xinistar.gamebar.domain.model.SettingsSnapshot
import com.xinistar.gamebar.domain.repository.SystemSettings
import kotlin.math.roundToInt

/** Hanya memakai API resmi Android: AudioManager, NotificationManager (DND), Settings.System. */
class SystemSettingsController(private val context: Context) : SystemSettings {
    private val audio = context.getSystemService(AudioManager::class.java)
    private val notifications = context.getSystemService(NotificationManager::class.java)
    private val resolver = context.contentResolver

    private val canChangeDnd get() = notifications.isNotificationPolicyAccessGranted
    private val canWriteSettings get() = Settings.System.canWrite(context)

    // ---- snapshot & restore (dipakai engine sesi) ----

    override fun capture() = SettingsSnapshot(
        interruptionFilter = if (canChangeDnd) notifications.currentInterruptionFilter else null,
        mediaVolumeIndex = audio.getStreamVolume(AudioManager.STREAM_MUSIC),
        brightness = if (canWriteSettings) {
            Settings.System.getInt(resolver, Settings.System.SCREEN_BRIGHTNESS, 128)
        } else null,
        brightnessMode = if (canWriteSettings) {
            Settings.System.getInt(
                resolver, Settings.System.SCREEN_BRIGHTNESS_MODE, Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL,
            )
        } else null,
    )

    override fun apply(profile: GameProfile) {
        setDndMode(profile.dndMode)
        if (profile.targetMediaVolume != SYSTEM_DEFAULT) setMediaVolumePercent(profile.targetMediaVolume)
        if (profile.targetBrightness != SYSTEM_DEFAULT) setBrightnessRaw(profile.targetBrightness)
    }

    override fun restore(snapshot: SettingsSnapshot) {
        snapshot.interruptionFilter?.let { if (canChangeDnd) notifications.setInterruptionFilter(it) }
        snapshot.mediaVolumeIndex?.let { audio.setStreamVolume(AudioManager.STREAM_MUSIC, it, 0) }
        // Nilai dulu, mode terakhir: bila semula otomatis, sistem menghitung ulang sendiri.
        snapshot.brightness?.let { putSystemInt(Settings.System.SCREEN_BRIGHTNESS, it) }
        snapshot.brightnessMode?.let { putSystemInt(Settings.System.SCREEN_BRIGHTNESS_MODE, it) }
    }

    // ---- kontrol cepat (dipakai panel overlay) ----

    /** null = izin "Ubah Pengaturan Sistem" belum aktif. */
    fun brightnessPercent(): Int? = if (!canWriteSettings) null else {
        (Settings.System.getInt(resolver, Settings.System.SCREEN_BRIGHTNESS, 128) * 100f / 255f)
            .roundToInt().coerceIn(1, 100)
    }

    fun setBrightnessPercent(percent: Int) = setBrightnessRaw((percent * 255f / 100f).roundToInt())

    fun mediaVolumePercent(): Int {
        val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        return (audio.getStreamVolume(AudioManager.STREAM_MUSIC) * 100f / max).roundToInt()
    }

    fun setMediaVolumePercent(percent: Int) {
        val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        audio.setStreamVolume(AudioManager.STREAM_MUSIC, (percent * max / 100f).roundToInt(), 0)
    }

    /** null = izin akses DND belum aktif. */
    fun dndMode(): DndMode? = if (!canChangeDnd) null else when (notifications.currentInterruptionFilter) {
        NotificationManager.INTERRUPTION_FILTER_PRIORITY -> DndMode.PRIORITY
        NotificationManager.INTERRUPTION_FILTER_NONE,
        NotificationManager.INTERRUPTION_FILTER_ALARMS -> DndMode.TOTAL_SILENCE
        else -> DndMode.OFF
    }

    fun setDndMode(mode: DndMode) {
        if (!canChangeDnd) return
        notifications.setInterruptionFilter(
            when (mode) {
                DndMode.OFF -> NotificationManager.INTERRUPTION_FILTER_ALL
                DndMode.PRIORITY -> NotificationManager.INTERRUPTION_FILTER_PRIORITY
                DndMode.TOTAL_SILENCE -> NotificationManager.INTERRUPTION_FILTER_NONE
            },
        )
    }

    private fun setBrightnessRaw(value: Int) {
        if (!canWriteSettings) return
        putSystemInt(Settings.System.SCREEN_BRIGHTNESS_MODE, Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL)
        // Batas bawah 3/255 agar layar tidak pernah benar-benar gelap.
        putSystemInt(Settings.System.SCREEN_BRIGHTNESS, value.coerceIn(3, 255))
    }

    private fun putSystemInt(name: String, value: Int) {
        try {
            Settings.System.putInt(resolver, name, value)
        } catch (e: SecurityException) {
            Log.w(TAG, "Izin ubah pengaturan sistem dicabut saat sesi berjalan", e)
        }
    }

    private companion object {
        const val TAG = "SystemSettings"
    }
}
