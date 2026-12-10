package com.xinistar.gamebar.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xinistar.gamebar.domain.model.GameStats
import com.xinistar.gamebar.domain.repository.SessionRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HistoryViewModel(private val sessions: SessionRepository) : ViewModel() {
    /** null = masih memuat. */
    val stats: StateFlow<List<GameStats>?> =
        sessions.observeStats().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun clear() {
        viewModelScope.launch { sessions.clear() }
    }
}
