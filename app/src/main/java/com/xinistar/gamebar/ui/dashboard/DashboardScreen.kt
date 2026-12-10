package com.xinistar.gamebar.ui.dashboard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.xinistar.gamebar.R
import com.xinistar.gamebar.domain.model.GameProfile
import com.xinistar.gamebar.ui.Vm

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onOpenPermissions: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenProfile: (String) -> Unit,
    vm: DashboardViewModel = viewModel(factory = Vm.dashboard()),
) {
    val state by vm.state.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.onResume() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                actions = { TextButton(onClick = onOpenHistory) { Text(stringResource(R.string.history_title)) } },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = vm::openPicker,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text(stringResource(R.string.dash_add)) },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding),
            contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (state.permissionsIncomplete) {
                item(key = "permission-banner") { PermissionBanner(onOpenPermissions) }
            }
            item(key = "service") {
                ServiceCard(
                    enabled = state.serviceEnabled,
                    canToggle = !state.permissionsIncomplete,
                    onToggle = vm::setServiceEnabled,
                )
            }
            if (state.profiles.isEmpty()) {
                item(key = "empty") {
                    Text(
                        stringResource(R.string.dash_empty),
                        modifier = Modifier.padding(vertical = 24.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            items(state.profiles, key = { it.packageName }) { profile ->
                GameRow(
                    profile = profile,
                    onClick = { onOpenProfile(profile.packageName) },
                    onToggle = { vm.setEnabled(profile, it) },
                )
            }
        }
    }

    state.picker?.let { picker ->
        ModalBottomSheet(onDismissRequest = vm::closePicker) {
            Text(
                stringResource(R.string.picker_title),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
            when {
                picker.loading -> Box(Modifier.fillMaxWidth().padding(32.dp), Alignment.Center) {
                    CircularProgressIndicator()
                }
                picker.apps.isEmpty() -> Text(
                    stringResource(R.string.picker_empty),
                    modifier = Modifier.padding(16.dp),
                )
                else -> LazyColumn {
                    items(picker.apps, key = { it.packageName }) { app ->
                        ListItem(
                            headlineContent = { Text(app.label) },
                            supportingContent = { Text(app.packageName) },
                            trailingContent = {
                                if (app.isGame) {
                                    Text(
                                        stringResource(R.string.picker_game_badge),
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            },
                            modifier = Modifier.clickable { vm.addGame(app) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionBanner(onOpenPermissions: () -> Unit) {
    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
    ) {
        Row(Modifier.padding(start = 16.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.dash_perm_banner),
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.onErrorContainer,
            )
            TextButton(onClick = onOpenPermissions) { Text(stringResource(R.string.dash_perm_action)) }
        }
    }
}

@Composable
private fun GameRow(profile: GameProfile, onClick: () -> Unit, onToggle: (Boolean) -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(profile.appName, style = MaterialTheme.typography.titleMedium)
                Text(
                    profile.packageName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(checked = profile.isEnabled, onCheckedChange = onToggle)
        }
    }
}

@Composable
private fun ServiceCard(enabled: Boolean, canToggle: Boolean, onToggle: (Boolean) -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.dash_service_title), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(R.string.dash_service_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(checked = enabled, onCheckedChange = onToggle, enabled = canToggle)
        }
    }
}
