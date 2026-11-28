package com.clonevault.app.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.clonevault.app.ui.components.ExportIdentityDialog
import com.clonevault.app.ui.components.PinUnlockDialog
import com.clonevault.app.ui.screens.AppCatalogScreen
import com.clonevault.app.ui.screens.CloneEditorScreen
import com.clonevault.app.ui.screens.DeviceCenterScreen
import com.clonevault.app.ui.screens.SandboxScreen
import com.clonevault.app.ui.screens.VaultHomeScreen

@Composable
fun CloneVaultApp(
    viewModel: CloneVaultViewModel,
) {
    val spaces by viewModel.spaces.collectAsStateWithLifecycle()
    val activeSpaceId by viewModel.activeSpaceId.collectAsStateWithLifecycle()
    val clones by viewModel.clones.collectAsStateWithLifecycle()
    val installedApps by viewModel.installedApps.collectAsStateWithLifecycle()
    val isScanningApps by viewModel.isScanningApps.collectAsStateWithLifecycle()
    val destination by viewModel.destination.collectAsStateWithLifecycle()
    val pinChallenge by viewModel.pinChallenge.collectAsStateWithLifecycle()
    val exportTarget by viewModel.exportTarget.collectAsStateWithLifecycle()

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
                onSave = { updated ->
                    viewModel.saveEditorResult(updated, current.isNew, current.editingSpace)
                },
                onExportPreview = { preview -> viewModel.openExportDialog(preview) },
            )
        }

        is VaultDestination.Sandbox -> {
            SandboxScreen(
                clone = current.clone,
                realDevice = viewModel.realDeviceSnapshot,
                onExit = { viewModel.navigateBackToVault(VaultTab.VAULT) },
                onWipeSession = { viewModel.wipeCloneData(it) },
                onAttachUrl = { clone, url -> viewModel.updateCloneSandboxUrl(clone, url) },
                onExportConfig = { viewModel.openExportDialog(it) },
                onShowMessage = { viewModel.showToast(it) },
            )
        }

        is VaultDestination.Tabs -> {
            val primaryGlow = MaterialTheme.colorScheme.primary
            val secondaryGlow = MaterialTheme.colorScheme.secondary
            val bgColor = MaterialTheme.colorScheme.background

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        drawRect(color = bgColor)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    primaryGlow.copy(alpha = 0.14f),
                                    Color.Transparent,
                                ),
                                center = Offset(size.width * 0.2f, size.height * 0.04f),
                                radius = size.width * 0.85f,
                            ),
                            radius = size.width * 0.85f,
                            center = Offset(size.width * 0.2f, size.height * 0.04f),
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    secondaryGlow.copy(alpha = 0.10f),
                                    Color.Transparent,
                                ),
                                center = Offset(size.width * 0.88f, size.height * 0.12f),
                                radius = size.width * 0.65f,
                            ),
                            radius = size.width * 0.65f,
                            center = Offset(size.width * 0.88f, size.height * 0.12f),
                        )
                    },
            ) {
                val useNavigationRail = maxWidth >= 600.dp

                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    bottomBar = {
                        if (!useNavigationRail) {
                            ExpressiveFloatingPillDock(
                                selectedTab = current.tab,
                                onSelectTab = { viewModel.selectTab(it) },
                            )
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
                                    spaces = spaces,
                                    activeSpaceId = activeSpaceId,
                                    clones = clones,
                                    multiProfileSupported = viewModel.multiProfileSupported,
                                    onSelectSpace = { viewModel.selectSpace(it) },
                                    onCreateSpace = { viewModel.createNewSpace() },
                                    onEditSpaceProfile = { viewModel.editSpaceProfile(it) },
                                    onWipeSpace = { viewModel.wipeSpaceData(it) },
                                    onDeleteSpace = { viewModel.deleteSpace(it) },
                                    onAddNewClone = { viewModel.selectTab(VaultTab.CATALOG) },
                                    onLaunchClone = { viewModel.requestLaunchClone(it) },
                                    onEditClone = { viewModel.requestEditClone(it) },
                                    onWipeCloneData = { viewModel.wipeCloneData(it) },
                                    onPinShortcut = { viewModel.pinShortcut(it) },
                                    onExportClone = { viewModel.openExportDialog(it) },
                                    onDeleteClone = { viewModel.deleteClone(it) },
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
                                    spaceCount = spaces.size,
                                    cloneCount = clones.size,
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

@Composable
private fun ExpressiveFloatingPillDock(
    selectedTab: VaultTab,
    onSelectTab: (VaultTab) -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.95f),
            shape = CircleShape,
            tonalElevation = 8.dp,
            shadowElevation = 14.dp,
            border = BorderStroke(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f),
                    )
                ),
            ),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                VaultNavSpec.entries.forEach { item ->
                    val selected = selectedTab == item.tab
                    val pillColor by animateColorAsState(
                        targetValue = if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            Color.Transparent
                        },
                        animationSpec = spring(),
                        label = "dock_pill_bg",
                    )
                    val contentColor by animateColorAsState(
                        targetValue = if (selected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        animationSpec = spring(),
                        label = "dock_pill_fg",
                    )

                    Surface(
                        color = pillColor,
                        contentColor = contentColor,
                        shape = CircleShape,
                        modifier = Modifier
                            .height(48.dp)
                            .clip(CircleShape)
                            .testTag("nav_tab_${item.tab.name.lowercase()}")
                            .clickable { onSelectTab(item.tab) },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.label,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(7.dp))
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            )
                        }
                    }
                }
            }
        }
    }
}

private enum class VaultNavSpec(
    val tab: VaultTab,
    val label: String,
    val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
) {
    VAULT(VaultTab.VAULT, "Vault", Icons.Filled.Shield, Icons.Outlined.Shield),
    CATALOG(VaultTab.CATALOG, "Clone", Icons.Filled.AddBox, Icons.Outlined.AddBox),
    DEVICE(VaultTab.DEVICE, "Device", Icons.Filled.Memory, Icons.Outlined.Memory),
}
