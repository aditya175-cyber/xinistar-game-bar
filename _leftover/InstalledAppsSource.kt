package com.xinistar.gamebar.data.repository

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import com.xinistar.gamebar.domain.model.InstalledApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Memindai aplikasi ber-launcher (cukup dengan <queries> di manifest, tanpa QUERY_ALL_PACKAGES). */
class InstalledAppsSource(private val context: Context) {
    suspend fun load(): List<InstalledApp> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        pm.queryIntentActivities(launcher, 0)
            .map { it.activityInfo.applicationInfo }
            .filter { it.packageName != context.packageName }
            .distinctBy { it.packageName }
            .map {
                InstalledApp(
                    packageName = it.packageName,
                    appName = it.loadLabel(pm).toString(),
                    isGame = it.category == ApplicationInfo.CATEGORY_GAME,
                )
            }
    }
}
