package com.clonevault.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Launch
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.clonevault.app.data.CloneInstanceEntity
import com.clonevault.app.data.IsolationMode
import com.clonevault.app.data.SandboxStorageManager
import com.clonevault.app.ui.components.CloneAvatarBadge
import com.clonevault.app.ui.components.IdentitySpecTag
import com.clonevault.app.ui.components.IsolationModePill
import com.clonevault.app.ui.theme.CloneAccentPalette
import com.clonevault.app.ui.theme.MonoCompactStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VaultHomeScreen(
    clones: List<CloneInstanceEntity>,
    multiProfileSupported: Boolean,
    nativeLaunchSheetTarget: CloneInstanceEntity?,
    onAddNewClone: () -> Unit,
    onLaunchClone: (CloneInstanceEntity) -> Unit,
    onEditClone: (CloneInstanceEntity) -> Unit,
    onWipeCloneData: (CloneInstanceEntity) -> Unit,
    onPinShortcut: (CloneInstanceEntity) -> Unit,
    onExportClone: (CloneInstanceEntity) -> Unit,
    onDeleteClone: (CloneInstanceEntity) -> Unit,
    onDismissNativeSheet: () -> Unit,
    onLaunchSandboxFromSheet: (CloneInstanceEntity) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var pendingDelete by remember { mutableStateOf<CloneInstanceEntity?>(null) }

    val isolatedCount = remember(clones) { clones.count { it.isolationMode == IsolationMode.SANDBOX_WEB } }
    val lockedCount = remember(clones) { clones.count { it.isPinLocked } }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .testTag("vault_clone_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "vault_hero") {
                VaultStatusBanner(
                    totalClones = clones.size,
                    isolatedCount = isolatedCount,
                    lockedCount = lockedCount,
                    multiProfileSupported = multiProfileSupported,
                    onAddNewClone = onAddNewClone,
                )
            }

            if (clones.isEmpty()) {
                item(key = "empty_state") {
                    VaultEmptyStateCard(onAddNewClone = onAddNewClone)
                }
            } else {
                item(key = "section_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "CLONED INSTANCES (${clones.size})",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "Original app data isolated",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }

                items(clones, key = { it.id }) { clone ->
                    CloneInstanceCard(
                        clone = clone,
                        onLaunch = { onLaunchClone(clone) },
                        onEdit = { onEditClone(clone) },
                        onWipe = { onWipeCloneData(clone) },
                        onPin = { onPinShortcut(clone) },
                        onExport = { onExportClone(clone) },
                        onDelete = { pendingDelete = clone },
                    )
                }
            }

            item { Spacer(Modifier.height(72.dp)) }
        }
    }

    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            title = { Text("Delete '${target.displayName}'?") },
            text = {
                Text(
                    "This removes the clone profile and wipes its isolated sandbox cookies & storage. Your original app data will not be affected."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteClone(target)
                        pendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                    modifier = Modifier.testTag("confirm_delete_clone_button"),
                ) {
                    Text("Delete & Wipe")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text("Cancel")
                }
            },
        )
    }

    nativeLaunchSheetTarget?.let { target ->
        ModalBottomSheet(
            onDismissRequest = onDismissNativeSheet,
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CloneAvatarBadge(
                        displayName = target.displayName,
                        badgeNumber = target.badgeNumber,
                        accentColorIndex = target.accentColorIndex,
                        isLocked = target.isPinLocked,
                        size = 48.dp,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(target.displayName, style = MaterialTheme.typography.titleLarge)
                        Text(
                            target.sourcePackageName,
                            style = MonoCompactStyle,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Text(
                        text = "Android's kernel sandbox keeps third-party native APK binaries isolated from modification. Choose how to isolate or use this custom device profile:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(12.dp),
                    )
                }

                if (target.sandboxUrl.isNotBlank()) {
                    Button(
                        onClick = { onLaunchSandboxFromSheet(target) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("native_sheet_open_sandbox"),
                    ) {
                        Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Open Isolated Web Sandbox")
                    }
                }

                FilledTonalButton(
                    onClick = {
                        onDismissNativeSheet()
                        val ok = SandboxStorageManager.openDeviceProvisioningGuide(context)
                        if (!ok) onShowMessage("Open Android Settings > Accounts/Work Profile to manage isolated profiles.")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("native_sheet_work_profile"),
                ) {
                    Icon(Icons.Outlined.WorkOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Isolate via Android Work Profile")
                }

                OutlinedButton(
                    onClick = {
                        onDismissNativeSheet()
                        onExportClone(target)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("native_sheet_export_profile"),
                ) {
                    Icon(Icons.Outlined.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Export Build / MAC / Android ID Config")
                }

                OutlinedButton(
                    onClick = {
                        onDismissNativeSheet()
                        val launched = SandboxStorageManager.launchOriginalApp(context, target.sourcePackageName)
                        if (!launched) {
                            onShowMessage("Original app '${target.sourcePackageName}' is not launchable directly.")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("native_sheet_launch_original"),
                ) {
                    Icon(Icons.AutoMirrored.Outlined.Launch, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Launch Original App")
                }
            }
        }
    }
}

@Composable
private fun VaultStatusBanner(
    totalClones: Int,
    isolatedCount: Int,
    lockedCount: Int,
    multiProfileSupported: Boolean,
    onAddNewClone: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                            MaterialTheme.colorScheme.surfaceContainer,
                            MaterialTheme.colorScheme.tertiary.copy(alpha = 0.08f),
                        )
                    )
                )
                .padding(18.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "CloneVault",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (multiProfileSupported) {
                                "Multi-Profile Storage Engine Active"
                            } else {
                                "Sandbox Isolation Engine Ready"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }

                    Button(
                        onClick = onAddNewClone,
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("vault_new_clone_button"),
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Clone")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    StatMiniTile(
                        value = "$totalClones",
                        label = "Clones",
                        modifier = Modifier.weight(1f),
                    )
                    StatMiniTile(
                        value = "$isolatedCount",
                        label = "Sandboxes",
                        modifier = Modifier.weight(1f),
                    )
                    StatMiniTile(
                        value = "$lockedCount",
                        label = "PIN Locked",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun StatMiniTile(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.background.copy(alpha = 0.55f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun VaultEmptyStateCard(
    onAddNewClone: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.size(64.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Security,
                        contentDescription = "Vault shield",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp),
                    )
                }
            }
            Text(
                text = "Your Clone Vault is Empty",
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = "Create an isolated clone with its own separate storage, custom name, PIN lock, and customized Build ID, Android ID, Wi-Fi MAC, Bluetooth MAC, Model, Brand, Product, and Device identity.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = onAddNewClone,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("empty_create_first_clone_button"),
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Create First Cloned Instance")
            }
        }
    }
}

@Composable
private fun CloneInstanceCard(
    clone: CloneInstanceEntity,
    onLaunch: () -> Unit,
    onEdit: () -> Unit,
    onWipe: () -> Unit,
    onPin: () -> Unit,
    onExport: () -> Unit,
    onDelete: () -> Unit,
) {
    val accent = CloneAccentPalette[clone.accentColorIndex.coerceIn(0, CloneAccentPalette.lastIndex)]

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("clone_card_${clone.id}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onLaunch),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CloneAvatarBadge(
                    displayName = clone.displayName,
                    badgeNumber = clone.badgeNumber,
                    accentColorIndex = clone.accentColorIndex,
                    isLocked = clone.isPinLocked,
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = clone.displayName,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = clone.sourceAppName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    IsolationModePill(isolationMode = clone.isolationMode)
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("clone_delete_${clone.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "Delete clone",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Custom Device Identity Grid Snapshot
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IdentitySpecTag(
                    label = "Brand / Model",
                    value = "${clone.deviceBrand} ${clone.deviceModel} (${clone.deviceName})",
                    modifier = Modifier.weight(1f),
                )
                IdentitySpecTag(
                    label = "Device ID",
                    value = clone.deviceId,
                    modifier = Modifier.weight(1f),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IdentitySpecTag(
                    label = "Android ID",
                    value = clone.androidId,
                    modifier = Modifier.weight(1f),
                )
                IdentitySpecTag(
                    label = "Wi-Fi / BT MAC",
                    value = "${clone.wifiMac} · ${clone.bluetoothMac.takeLast(5)}",
                    modifier = Modifier.weight(1f),
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Primary Actions Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onLaunch,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = MaterialTheme.colorScheme.background,
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("clone_launch_${clone.id}"),
                ) {
                    Icon(
                        imageVector = if (clone.isPinLocked) Icons.Outlined.Lock else Icons.Outlined.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Launch", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onEdit,
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("clone_edit_${clone.id}"),
                ) {
                    Icon(Icons.Outlined.Tune, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Identity")
                }

                IconButton(
                    onClick = onWipe,
                    modifier = Modifier.testTag("clone_wipe_${clone.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CleaningServices,
                        contentDescription = "Wipe clone data",
                        tint = MaterialTheme.colorScheme.secondary,
                    )
                }

                IconButton(
                    onClick = onPin,
                    modifier = Modifier.testTag("clone_pin_${clone.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PushPin,
                        contentDescription = "Pin shortcut to home screen",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                IconButton(
                    onClick = onExport,
                    modifier = Modifier.testTag("clone_export_${clone.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.FileDownload,
                        contentDescription = "Export identity config",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
