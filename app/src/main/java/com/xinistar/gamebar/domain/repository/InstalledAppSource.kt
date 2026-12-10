package com.xinistar.gamebar.domain.repository

import com.xinistar.gamebar.domain.model.InstalledApp

interface InstalledAppSource {
    suspend fun launchableApps(): List<InstalledApp>
}
