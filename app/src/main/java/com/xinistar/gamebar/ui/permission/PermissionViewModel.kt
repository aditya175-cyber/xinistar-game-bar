package com.xinistar.gamebar.ui.permission

import android.content.Intent
import androidx.lifecycle.ViewModel
import com.xinistar.gamebar.domain.model.AppPermission
import com.xinistar.gamebar.system.PermissionChecker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PermissionViewModel(private val checker: PermissionChecker) : ViewModel() {
    private val _granted = MutableStateFlow(snapshot())
    val granted: StateFlow<Map<AppPermission, Boolean>> = _granted.asStateFlow()

    /** Dipanggil saat layar kembali aktif (pengguna pulang dari Settings). */
    fun refresh() {
        _granted.value = snapshot()
    }

    fun settingsIntent(permission: AppPermission): Intent = checker.settingsIntent(permission)

    private fun snapshot() = AppPermission.entries.associateWith(checker::isGranted)
}
