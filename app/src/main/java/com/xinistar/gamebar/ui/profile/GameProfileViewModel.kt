package com.xinistar.gamebar.ui.profile

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xinistar.gamebar.domain.model.GameProfile
import com.xinistar.gamebar.domain.repository.GameRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Menyunting draf di memori; baru ditulis ke database saat Simpan. */
class GameProfileViewModel(
    savedState: SavedStateHandle,
    private val games: GameRepository,
) : ViewModel() {
    private val packageName: String = checkNotNull(savedState["pkg"])

    private val _draft = MutableStateFlow<GameProfile?>(null)
    val draft: StateFlow<GameProfile?> = _draft.asStateFlow()

    private val _notFound = MutableStateFlow(false)
    val notFound: StateFlow<Boolean> = _notFound.asStateFlow()

    init {
        viewModelScope.launch {
            val profile = games.getProfile(packageName)
            _draft.value = profile
            _notFound.value = profile == null
        }
    }

    fun update(transform: (GameProfile) -> GameProfile) {
        _draft.update { it?.let(transform) }
    }

    fun save(onDone: () -> Unit) {
        viewModelScope.launch {
            _draft.value?.let { games.upsert(it) }
            onDone()
        }
    }

    fun delete(onDone: () -> Unit) {
        viewModelScope.launch {
            games.delete(packageName)
            onDone()
        }
    }
}
