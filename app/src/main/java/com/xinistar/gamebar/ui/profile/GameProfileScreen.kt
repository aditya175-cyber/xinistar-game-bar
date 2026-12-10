package com.xinistar.gamebar.ui.profile

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.xinistar.gamebar.R
import com.xinistar.gamebar.domain.model.DndMode
import com.xinistar.gamebar.domain.model.GameProfile
import com.xinistar.gamebar.domain.model.GameProfile.Companion.SYSTEM_DEFAULT
import com.xinistar.gamebar.ui.Vm
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameProfileScreen(
    onDone: () -> Unit,
    vm: GameProfileViewModel = viewModel(factory = Vm.profile()),
) {
    val draft by vm.draft.collectAsStateWithLifecycle()
    val notFound by vm.notFound.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(draft?.appName.orEmpty()) },
                navigationIcon = {
                    IconButton(onClick = onDone) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.profile_back))
                    }
                },
            )
        },
    ) { padding ->
        val profile = draft
        when {
            profile != null -> ProfileForm(
                profile = profile,
                onChange = vm::update,
                onSave = { vm.save(onDone) },
                onDelete = { vm.delete(onDone) },
                modifier = Modifier.padding(padding),
            )
            notFound -> Text(stringResource(R.string.profile_not_found), Modifier.padding(padding).padding(16.dp))
        }
    }
}

@Composable
private fun ProfileForm(
    profile: GameProfile,
    onChange: ((GameProfile) -> GameProfile) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        SwitchRow(R.string.profile_enabled, profile.isEnabled) { v -> onChange { it.copy(isEnabled = v) } }

        Text(stringResource(R.string.profile_dnd), style = MaterialTheme.typography.titleSmall)
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            DndMode.entries.forEachIndexed { index, mode ->
                SegmentedButton(
                    selected = profile.dndMode == mode,
                    onClick = { onChange { it.copy(dndMode = mode) } },
                    shape = SegmentedButtonDefaults.itemShape(index, DndMode.entries.size),
                ) { Text(stringResource(mode.labelRes())) }
            }
        }

        SwitchRow(R.string.profile_brightness, profile.targetBrightness != SYSTEM_DEFAULT) { on ->
            onChange { it.copy(targetBrightness = if (on) 128 else SYSTEM_DEFAULT) }
        }
        if (profile.targetBrightness != SYSTEM_DEFAULT) {
            val percent = (profile.targetBrightness * 100f / 255f).coerceIn(1f, 100f)
            Text(stringResource(R.string.profile_brightness_value, percent.roundToInt()))
            Slider(
                value = percent,
                valueRange = 1f..100f,
                // Batas bawah 3/255 agar layar tidak pernah benar-benar gelap.
                onValueChange = { v ->
                    onChange { it.copy(targetBrightness = (v * 255f / 100f).roundToInt().coerceIn(3, 255)) }
                },
            )
        }

        SwitchRow(R.string.profile_volume, profile.targetMediaVolume != SYSTEM_DEFAULT) { on ->
            onChange { it.copy(targetMediaVolume = if (on) 50 else SYSTEM_DEFAULT) }
        }
        if (profile.targetMediaVolume != SYSTEM_DEFAULT) {
            Text(stringResource(R.string.profile_volume_value, profile.targetMediaVolume))
            Slider(
                value = profile.targetMediaVolume.toFloat(),
                valueRange = 0f..100f,
                onValueChange = { v -> onChange { it.copy(targetMediaVolume = v.roundToInt()) } },
            )
        }

        SwitchRow(R.string.profile_gamebar, profile.showGameBar) { v -> onChange { it.copy(showGameBar = v) } }

        Button(onClick = onSave, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.profile_save))
        }
        TextButton(
            onClick = onDelete,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
        ) { Text(stringResource(R.string.profile_delete)) }
    }
}

@Composable
private fun SwitchRow(@StringRes label: Int, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(label), Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@StringRes
private fun DndMode.labelRes(): Int = when (this) {
    DndMode.OFF -> R.string.dnd_off
    DndMode.PRIORITY -> R.string.dnd_priority
    DndMode.TOTAL_SILENCE -> R.string.dnd_silence
}
