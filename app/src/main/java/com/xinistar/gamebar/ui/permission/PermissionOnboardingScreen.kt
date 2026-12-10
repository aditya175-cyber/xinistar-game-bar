package com.xinistar.gamebar.ui.permission

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.xinistar.gamebar.R
import com.xinistar.gamebar.domain.model.AppPermission
import com.xinistar.gamebar.ui.Vm

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PermissionOnboardingScreen(
    onContinue: () -> Unit,
    vm: PermissionViewModel = viewModel(factory = Vm.permission()),
) {
    val granted by vm.granted.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var pending by remember { mutableStateOf<AppPermission?>(null) }
    var askedNotification by rememberSaveable { mutableStateOf(false) }
    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { vm.refresh() }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.refresh() }

    val requiredDone = AppPermission.entries.filter { it.required }.all { granted[it] == true }

    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.perm_title)) }) }) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item { Text(stringResource(R.string.perm_intro)) }
                items(AppPermission.entries, key = { it.name }) { permission ->
                    PermissionItem(permission, granted[permission] == true) { pending = permission }
                }
            }
            Button(
                onClick = onContinue,
                enabled = requiredDone,
                modifier = Modifier.fillMaxWidth().padding(16.dp),
            ) { Text(stringResource(R.string.perm_continue)) }
        }
    }

    pending?.let { permission ->
        // Prominent disclosure: penjelasan tampil sebelum pengguna dibawa ke Settings.
        AlertDialog(
            onDismissRequest = { pending = null },
            title = { Text(stringResource(R.string.perm_disclosure_title)) },
            text = {
                Text(stringResource(permission.descRes()) + "\n\n" + stringResource(R.string.perm_disclosure_footer))
            },
            confirmButton = {
                TextButton(onClick = {
                    pending = null
                    if (permission == AppPermission.POST_NOTIFICATIONS && !askedNotification) {
                        askedNotification = true
                        notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        openSettings(context, vm.settingsIntent(permission))
                    }
                }) { Text(stringResource(R.string.perm_disclosure_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { pending = null }) { Text(stringResource(R.string.perm_cancel)) }
            },
        )
    }
}

@Composable
private fun PermissionItem(permission: AppPermission, granted: Boolean, onEnable: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(permission.titleRes()), style = MaterialTheme.typography.titleMedium)
            if (!permission.required) {
                Text(
                    stringResource(R.string.perm_optional),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(stringResource(permission.descRes()), style = MaterialTheme.typography.bodyMedium)
            if (permission == AppPermission.BATTERY_UNRESTRICTED) {
                oemBatteryHintRes(Build.MANUFACTURER)?.let {
                    Text(
                        stringResource(it),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    stringResource(if (granted) R.string.perm_status_on else R.string.perm_status_off),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (granted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                )
                if (!granted) {
                    Button(onClick = onEnable) { Text(stringResource(R.string.perm_enable)) }
                }
            }
        }
    }
}

private fun openSettings(context: Context, intent: Intent) {
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        // Beberapa OEM tidak punya layar spesifik; jatuh ke Settings umum.
        context.startActivity(Intent(Settings.ACTION_SETTINGS))
    }
}
