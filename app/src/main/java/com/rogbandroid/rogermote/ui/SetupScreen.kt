package com.rogbandroid.rogermote.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.material3.AlertDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.rogbandroid.rogermote.data.TvDevice
import com.rogbandroid.rogermote.data.isValidMacAddress
import com.rogbandroid.rogermote.tv.ConnectionState
import com.rogbandroid.rogermote.tv.displayText
import com.rogbandroid.rogermote.viewmodel.RemoteUiState

@Composable
fun SetupScreen(
    uiState: RemoteUiState,
    onIpAddressChange: (String) -> Unit,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit,
    onForgetSavedTv: () -> Unit,
    onScanForTvs: () -> Unit,
    onSelectTv: (TvDevice) -> Unit,
    onRemoveTv: (TvDevice) -> Unit,
    onAliasChange: (TvDevice, String) -> Unit,
    onMacAddressChange: (TvDevice, String) -> Unit,
    onPowerOn: (TvDevice) -> Unit,
    onPowerOff: (TvDevice) -> Unit,
    onHapticsEnabledChange: (Boolean) -> Unit,
    onOpenRemote: () -> Unit,
) {
    var manualExpanded by rememberSaveable { mutableStateOf(false) }
    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.Top,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onOpenRemote, enabled = uiState.hasSavedConfiguration) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Remote control")
                }
                Text(
                    text = "TV Setup",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            TextButton(onClick = { manualExpanded = !manualExpanded }) {
                Icon(if (manualExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, null)
                Text("Manual connection")
            }
            if (manualExpanded) {
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = uiState.ipAddress,
                onValueChange = onIpAddressChange,
                enabled = !uiState.isConnectionInProgress && !uiState.isConnected,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("TV IP") },
                placeholder = { Text("192.168.x.x") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Button(
                    onClick = onConnect,
                    enabled = uiState.ipAddress.isNotBlank() &&
                        !uiState.isConnectionInProgress && !uiState.isConnected,
                    modifier = Modifier.weight(1f),
                ) { Text("Connect") }
                OutlinedButton(
                    onClick = onDisconnect,
                    enabled = uiState.connectionState != ConnectionState.Disconnected,
                    modifier = Modifier.weight(1f),
                ) { Text("Disconnect") }
            }
            Spacer(modifier = Modifier.height(8.dp))
            }
            OutlinedButton(
                onClick = onScanForTvs,
                enabled = !uiState.isDiscovering,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Default.Search, contentDescription = null)
                Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                Text(if (uiState.isDiscovering) "Scanning..." else "Scan for TVs")
            }

            uiState.discoveryError?.let { error ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(error, color = MaterialTheme.colorScheme.error)
            }

            if (uiState.discoveredDevices.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Your TVs", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(4.dp))
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(
                        items = uiState.discoveredDevices,
                        key = { it.ipAddress },
                    ) { device ->
                        var editing by rememberSaveable(device.ipAddress) { mutableStateOf(false) }
                        var confirmRemoval by rememberSaveable(device.ipAddress) { mutableStateOf(false) }
                        var aliasValue by rememberSaveable(device.ipAddress, stateSaver = TextFieldValue.Saver) {
                            mutableStateOf(TextFieldValue(device.alias))
                        }
                        val aliasFocus = remember { FocusRequester() }
                        if (confirmRemoval) {
                            AlertDialog(
                                onDismissRequest = { confirmRemoval = false },
                                title = { Text("Remove TV?") },
                                text = { Text("Remove '${device.alias.ifBlank { device.friendlyName }}' from your saved TVs?") },
                                confirmButton = {
                                    TextButton(
                                        enabled = !uiState.isDiscovering,
                                        onClick = {
                                            confirmRemoval = false
                                            onRemoveTv(device)
                                        },
                                    ) { Text("Remove") }
                                },
                                dismissButton = {
                                    TextButton(onClick = { confirmRemoval = false }) { Text("Cancel") }
                                },
                            )
                        }
                        val connected = uiState.isConnected && uiState.ipAddress == device.ipAddress
                        val online = connected || device.ipAddress in uiState.onlineTvAddresses
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(8.dp),
                                )
                                .border(
                                    width = 1.dp,
                                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.75f),
                                    shape = RoundedCornerShape(8.dp),
                                )
                                .padding(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                OutlinedButton(
                                    onClick = { onSelectTv(device) },
                                    enabled = !uiState.isConnectionInProgress,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                                    ),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = MaterialTheme.colorScheme.onSurface,
                                        containerColor = MaterialTheme.colorScheme.surface,
                                    ),
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(device.alias.ifBlank { device.friendlyName }, style = MaterialTheme.typography.titleSmall)
                                        device.modelName?.takeIf { it.isNotBlank() }?.let {
                                            Text(it, style = MaterialTheme.typography.bodySmall, color = Color(0xFFAAB4BA))
                                        }
                                        Text(device.ipAddress, style = MaterialTheme.typography.bodySmall, color = Color(0xFFAAB4BA))
                                        Text(
                                            if (connected) "Connected" else if (online) "Online" else "Offline",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (online) {
                                                Color(0xFF66BB6A)
                                            } else {
                                                Color(0xFFEF5350)
                                            },
                                        )
                                    }
                                    if (online) Icon(
                                        Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = if (connected) "Open remote" else "Connect to TV",
                                    )
                                }
                                IconButton(onClick = {
                                    if (!editing) aliasValue = TextFieldValue(device.alias, TextRange(0, device.alias.length))
                                    editing = !editing
                                }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit TV details")
                                }
                                if (editing) {
                                IconButton(
                                    onClick = { confirmRemoval = true },
                                    enabled = !uiState.isDiscovering,
                                ) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Remove ${device.friendlyName} (${device.ipAddress})",
                                    )
                                }
                                }
                            }
                            if (editing) {
                            LaunchedEffect(Unit) {
                                aliasFocus.requestFocus()
                            }
                            OutlinedTextField(
                                value = aliasValue,
                                onValueChange = {
                                    aliasValue = it
                                    if (it.text != device.alias) onAliasChange(device, it.text)
                                },
                                label = { Text("Alias") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().focusRequester(aliasFocus),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                ),
                            )
                            if (editing || (!online && !device.macAddress.isValidMacAddress())) {
                            OutlinedTextField(
                                value = device.macAddress,
                                onValueChange = { onMacAddressChange(device, it) },
                                label = { Text("MAC address") },
                                placeholder = { Text("AA:BB:CC:DD:EE:FF") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                ),
                            )
                            }
                            }
                            if (online) {
                                OutlinedButton(
                                    onClick = { onPowerOff(device) },
                                    enabled = !uiState.isConnectionInProgress && uiState.poweringOffAddress == null,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = MaterialTheme.colorScheme.onSurface,
                                        containerColor = MaterialTheme.colorScheme.surface,
                                    ),
                                ) {
                                    Icon(Icons.Default.PowerSettingsNew, contentDescription = null, tint = Color(0xFFEF5350))
                                    Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                                    Text(if (uiState.poweringOffAddress == device.ipAddress) "Connecting to power off..." else "Power Off")
                                }
                            } else if (!online) {
                                val powerOnEnabled = device.macAddress.isValidMacAddress() && !uiState.isDiscovering
                                OutlinedButton(
                                    onClick = { onPowerOn(device) },
                                    enabled = powerOnEnabled,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = MaterialTheme.colorScheme.surface,
                                        contentColor = MaterialTheme.colorScheme.onSurface,
                                    ),
                                ) {
                                    Icon(Icons.Default.PowerSettingsNew, contentDescription = null,
                                        tint = if (powerOnEnabled) Color(0xFF66BB6A) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f))
                                    Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                                    Text("Power On")
                                }
                                if (!powerOnEnabled) Text(
                                    if (uiState.isDiscovering) "Scanning..." else if (device.macAddress.isBlank())
                                        "MAC address required" else "Invalid MAC address",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            } else {
                Text("No saved TVs", modifier = Modifier.padding(vertical = 16.dp))
                Spacer(Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (uiState.isConnected) {
                    val tvName = uiState.selectedTvAlias.ifBlank {
                        uiState.discoveredDevices.firstOrNull { it.ipAddress == uiState.ipAddress }
                            ?.friendlyName ?: uiState.ipAddress
                    }
                    "Connected to '$tvName'"
                } else uiState.connectionState.displayText(),
                color = if (uiState.isConnected) Color(0xFF66BB6A) else Color(0xFFEF5350),
                style = MaterialTheme.typography.bodySmall,
            )
            if (uiState.hasSavedConfiguration || uiState.isConnected) {
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = onOpenRemote, modifier = Modifier.fillMaxWidth()) {
                    Text("Open remote control")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider()
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Haptic feedback", style = MaterialTheme.typography.titleMedium)
                }
                Switch(
                    checked = uiState.hapticsEnabled,
                    onCheckedChange = onHapticsEnabledChange,
                )
            }

            if (manualExpanded) OutlinedButton(
                onClick = onForgetSavedTv,
                enabled = uiState.hasSavedConfiguration,
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Forget saved TV") }
        }
    }
}
