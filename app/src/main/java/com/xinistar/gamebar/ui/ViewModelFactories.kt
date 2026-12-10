package com.xinistar.gamebar.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.xinistar.gamebar.XinistarApp
import com.xinistar.gamebar.ui.dashboard.DashboardViewModel
import com.xinistar.gamebar.ui.history.HistoryViewModel
import com.xinistar.gamebar.ui.permission.PermissionViewModel
import com.xinistar.gamebar.ui.profile.GameProfileViewModel

object Vm {
    fun permission() = viewModelFactory {
        initializer { PermissionViewModel(app().container.permissionChecker) }
    }

    fun dashboard() = viewModelFactory {
        initializer {
            val c = app().container
            DashboardViewModel(
                c.gameRepository, c.getAddableApps, c.permissionChecker, c.settingsStore, c.serviceController,
            )
        }
    }

    fun history() = viewModelFactory {
        initializer { HistoryViewModel(app().container.sessionRepository) }
    }

    fun profile() = viewModelFactory {
        initializer { GameProfileViewModel(createSavedStateHandle(), app().container.gameRepository) }
    }
}

private fun CreationExtras.app() = this[APPLICATION_KEY] as XinistarApp
