package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.ExportIdentityDialog
import com.example.ui.components.PinUnlockDialog
import com.example.ui.screens.AppCatalogScreen
import com.example.ui.screens.CloneEditorScreen
import com.example.ui.screens.DeviceCenterScreen
import com.example.ui.screens.SandboxScreen
import com.example.ui.screens.VaultHomeScreen

@Composable
fun CloneVaultApp(
    viewModel: CloneVaultViewModel,
) {
    val clones by viewModel.clones.collectAsStateWithLifecycle()
    val installedApps by viewModel.installedApps.collectAsStateWithLifecycle()
    val isScanningApps by viewModel.isScanningApps.collectAsStateWithLifecycle()
    val destination by viewModel.destination.collectAsStateWithLifecycle()
    val pinChallenge by viewModel.pinChallenge.collectAsStateWithLifecycle()
    val exportTarget by viewModel.exportTarget.collectAsStateWithLifecycle()
    val nativeLaunchSheetTarget by viewModel.nativeLaunchSheetTarget.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.toastEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    when (val current = destination) {
        is VaultDestination.Editor -> {
            CloneEditorScreen(
                initialDraft = current.draft,
                isNew = current.isNew,
                realDevice = viewModel.realDeviceSnapshot,
                onBack = { viewModel.navigateBackToVault(VaultTab.VAULT) },
                onSave = { updated -> viewModel.saveClone(updated, current.isNew) },
                onExportPreview = { preview -> viewModel.openExportDialog(preview) },
            )
        }

        is VaultDestination.Sandbox -> {
            SandboxScreen(
                clone = current.clone,
                realDevice = viewModel.realDeviceSnapshot,
                onExit = { viewModel.navigateBackToVault(VaultTab.VAULT) },
                onWipeSession = { viewModel.wipeCloneData(it) },
            )
        }

        is VaultDestination.Tabs -> {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavigationRail = maxWidth >= 600.dp

                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    bottomBar = {
                        if (!useNavigationRail) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                            ) {
                                VaultNavSpec.entries.forEach { item ->
                                    val selected = current.tab == item.tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(item.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.label,
                                            )
                                        },
                                        label = { Text(item.label) },
                                        modifier = Modifier.testTag("nav_tab_${item.tab.name.lowercase()}"),
                                    )
                                }
                            }
                        }
                    },
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                    ) {
                        if (useNavigationRail) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surface,
                            ) {
                                VaultNavSpec.entries.forEach { item ->
                                    val selected = current.tab == item.tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(item.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.label,
                                            )
                                        },
                                        label = { Text(item.label) },
                                        modifier = Modifier.testTag("nav_tab_${item.tab.name.lowercase()}"),
                                    )
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                            when (current.tab) {
                                VaultTab.VAULT -> VaultHomeScreen(
                                    clones = clones,
                                    multiProfileSupported = viewModel.multiProfileSupported,
                                    nativeLaunchSheetTarget = nativeLaunchSheetTarget,
                                    onAddNewClone = { viewModel.selectTab(VaultTab.CATALOG) },
                                    onLaunchClone = { viewModel.requestLaunchClone(it) },
                                    onEditClone = { viewModel.requestEditClone(it) },
                                    onWipeCloneData = { viewModel.wipeCloneData(it) },
                                    onPinShortcut = { viewModel.pinShortcut(it) },
                                    onExportClone = { viewModel.openExportDialog(it) },
                                    onDeleteClone = { viewModel.deleteClone(it) },
                                    onDismissNativeSheet = { viewModel.dismissNativeLaunchSheet() },
                                    onLaunchSandboxFromSheet = { viewModel.launchSandboxDirectly(it) },
                                    onShowMessage = { viewModel.showToast(it) },
                                )

                                VaultTab.CATALOG -> AppCatalogScreen(
                                    installedApps = installedApps,
                                    isScanningApps = isScanningApps,
                                    onRefreshApps = { viewModel.refreshInstalledApps() },
                                    onSelectWebTemplate = { viewModel.startCloneFromWebTemplate(it) },
                                    onCreateCustomWebClone = { name, url ->
                                        viewModel.startCloneFromCustomUrl(name, url)
                                    },
                                    onSelectInstalledApp = { viewModel.startCloneFromInstalledApp(it) },
                                )

                                VaultTab.DEVICE -> DeviceCenterScreen(
                                    realDevice = viewModel.realDeviceSnapshot,
                                    multiProfileSupported = viewModel.multiProfileSupported,
                                    managedProfileSupported = viewModel.managedProfileSupported,
                                    onShowMessage = { viewModel.showToast(it) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    pinChallenge?.let { challenge ->
        PinUnlockDialog(
            clone = challenge.clone,
            onDismiss = { viewModel.dismissPinChallenge() },
            onVerified = { viewModel.onPinVerified(challenge) },
        )
    }

    exportTarget?.let { target ->
        ExportIdentityDialog(
            clone = target,
            onDismiss = { viewModel.dismissExportDialog() },
            onCopied = { msg -> viewModel.showToast(msg) },
        )
    }
}

private enum class VaultNavSpec(
    val tab: VaultTab,
    val label: String,
    val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
) {
    VAULT(VaultTab.VAULT, "Vault", Icons.Filled.Shield, Icons.Outlined.Shield),
    CATALOG(VaultTab.CATALOG, "Clone App", Icons.Filled.AddBox, Icons.Outlined.AddBox),
    DEVICE(VaultTab.DEVICE, "Device", Icons.Filled.Memory, Icons.Outlined.Memory),
}
