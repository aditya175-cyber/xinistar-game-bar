package com.xinistar.gamebar.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.xinistar.gamebar.AppContainer
import com.xinistar.gamebar.XinistarApp

/** Pengganti Hilt: membuat ViewModel dari AppContainer (extras tersedia untuk SavedStateHandle). */
@Composable
inline fun <reified VM : ViewModel> appViewModel(
    crossinline create: CreationExtras.(AppContainer) -> VM,
): VM {
    val container = (LocalContext.current.applicationContext as XinistarApp).container
    return viewModel(factory = viewModelFactory { initializer { create(this, container) } })
}
