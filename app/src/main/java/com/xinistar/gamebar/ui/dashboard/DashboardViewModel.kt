package com.xinistar.gamebar.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xinistar.gamebar.data.local.prefs.SettingsDataStore
import com.xinistar.gamebar.domain.model.GameProfile
import com.xinistar.gamebar.domain.model.InstalledApp
import com.xinistar.gamebar.domain.repository.GameRepository
import com.xinistar.gamebar.domain.usecase.GetAddableAppsUseCase
import com.xinistar.gamebar.system.PermissionChecker
import com.xinistar.gamebar.system.ServiceController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val games: GameRepository,
    private val getAddableApps: GetAddableAppsUseCase,
    private val permissions: PermissionChecker,
    private val settings: SettingsDataStore,
    private val service: ServiceController,
) : ViewModel() {

    data class Picker(val loading: Boolean = true, val apps: List<InstalledApp> = emptyList())
    data class UiState(
        val profiles: List<GameProfile> = emptyList(),
        val permissionsIncomplete: Boolean = false,
        val picker: Picker? = null,
        val serviceEnabled: Boolean = false,
    )

    private val permissionsIncomplete = MutableStateFlow(!permissions.allRequiredGranted())
    private val picker = MutableStateFlow<Picker?>(null)

    val state: StateFlow<UiState> =
        combine(games.observeProfiles(), permissionsIncomplete, picker, settings.serviceEnabled, ::UiState)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState())

    /** Dipanggil tiap layar kembali aktif: segarkan izin, dan hidupkan lagi service bila sempat dimatikan sistem. */
    fun onResume() {
        val incomplete = !permissions.allRequiredGranted()
        permissionsIncomplete.value = incomplete
        if (!incomplete) {
            viewModelScope.launch { if (settings.serviceEnabled.first()) service.start() }
        }
    }

    fun setServiceEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settings.setServiceEnabled(enabled)
            if (enabled) service.start() else service.stop()
        }
    }

    fun setEnabled(profile: GameProfile, enabled: Boolean) {
        viewModelScope.launch { games.upsert(profile.copy(isEnabled = enabled)) }
    }

    fun openPicker() {
        picker.value = Picker()
        viewModelScope.launch { picker.value = Picker(loading = false, apps = getAddableApps()) }
    }

    fun closePicker() {
        picker.value = null
    }

    fun addGame(app: InstalledApp) {
        viewModelScope.launch {
            games.upsert(GameProfile(packageName = app.packageName, appName = app.label))
            picker.value = null
        }
    }
}
