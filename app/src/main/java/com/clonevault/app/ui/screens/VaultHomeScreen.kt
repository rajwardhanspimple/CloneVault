package com.clonevault.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.clonevault.app.R
import com.clonevault.app.data.CloneInstanceEntity
import com.clonevault.app.data.CloneSpaceEntity
import com.clonevault.app.ui.components.CloneAvatarBadge
import com.clonevault.app.ui.components.IdentitySpecTag
import com.clonevault.app.ui.components.IsolationModePill
import com.clonevault.app.ui.theme.CloneAccentPalette
import com.clonevault.app.ui.theme.MonoCompactStyle

@Composable
fun VaultHomeScreen(
    spaces: List<CloneSpaceEntity>,
    activeSpaceId: Long,
    clones: List<CloneInstanceEntity>,
    multiProfileSupported: Boolean,
    onSelectSpace: (Long) -> Unit,
    onCreateSpace: () -> Unit,
    onEditSpaceProfile: (CloneSpaceEntity) -> Unit,
    onWipeSpace: (CloneSpaceEntity) -> Unit,
    onDeleteSpace: (CloneSpaceEntity) -> Unit,
    onAddNewClone: () -> Unit,
    onLaunchClone: (CloneInstanceEntity) -> Unit,
    onEditClone: (CloneInstanceEntity) -> Unit,
    onWipeCloneData: (CloneInstanceEntity) -> Unit,
    onPinShortcut: (CloneInstanceEntity) -> Unit,
    onExportClone: (CloneInstanceEntity) -> Unit,
    onDeleteClone: (CloneInstanceEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    var pendingDeleteClone by remember { mutableStateOf<CloneInstanceEntity?>(null) }
    var pendingDeleteSpace by remember { mutableStateOf<CloneSpaceEntity?>(null) }

    val activeSpace = remember(spaces, activeSpaceId) {
        spaces.firstOrNull { it.id == activeSpaceId } ?: spaces.firstOrNull()
    }
    val visibleClones = remember(clones, activeSpace) {
        if (activeSpace == null) clones
        else clones.filter { it.spaceId == activeSpace.id }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .testTag("vault_clone_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Flagship Brand Header with Live Engine Pill
            item(key = "brand_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                            modifier = Modifier.size(40.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Shield,
                                    contentDescription = "CloneVault",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "CloneVault",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "${spaces.size} space${if (spaces.size == 1) "" else "s"} · ${clones.size} isolated app${if (clones.size == 1) "" else "s"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.secondary),
                            )
                            Text(
                                text = if (multiProfileSupported) "Sandbox Ready" else "Space Active",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }

            // Expressive Pill Space Switcher (Space 1, Space 2, + New Space)
            item(key = "space_switcher") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    spaces.forEach { space ->
                        val selected = space.id == activeSpace?.id
                        val spaceAccent = CloneAccentPalette[space.accentColorIndex.coerceIn(0, CloneAccentPalette.lastIndex)]
                        val pillBg by animateColorAsState(
                            targetValue = if (selected) {
                                spaceAccent.copy(alpha = 0.18f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainer
                            },
                            animationSpec = spring(),
                            label = "space_pill_bg",
                        )
                        val borderColor by animateColorAsState(
                            targetValue = if (selected) {
                                spaceAccent.copy(alpha = 0.7f)
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            },
                            animationSpec = spring(),
                            label = "space_pill_border",
                        )

                        Surface(
                            color = pillBg,
                            shape = CircleShape,
                            border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
                            modifier = Modifier
                                .height(42.dp)
                                .clip(CircleShape)
                                .testTag("space_chip_${space.spaceNumber}")
                                .clickable { onSelectSpace(space.id) },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(if (selected) spaceAccent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)),
                                )
                                Text(
                                    text = space.name,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                )
                            }
                        }
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
                        contentColor = MaterialTheme.colorScheme.primary,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .height(42.dp)
                            .clip(CircleShape)
                            .testTag("create_new_space_button")
                            .clickable(onClick = onCreateSpace),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text("New Space", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // Active In-App Space Hero Banner with Layered Artwork
            item(key = "space_hero") {
                ActiveSpaceBanner(
                    space = activeSpace,
                    cloneCountInSpace = visibleClones.size,
                    totalSpaces = spaces.size,
                    multiProfileSupported = multiProfileSupported,
                    onEditSpaceProfile = { activeSpace?.let(onEditSpaceProfile) },
                    onWipeSpace = { activeSpace?.let(onWipeSpace) },
                    onDeleteSpace = { activeSpace?.let { pendingDeleteSpace = it } },
                    onAddNewClone = onAddNewClone,
                )
            }

            if (visibleClones.isEmpty()) {
                item(key = "empty_state") {
                    SpaceEmptyStateCard(
                        spaceName = activeSpace?.name ?: "Space 1",
                        onAddNewClone = onAddNewClone,
                    )
                }
            } else {
                item(key = "section_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "APPS IN ${(activeSpace?.name ?: "SPACE").uppercase()} (${visibleClones.size})",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "Isolated storage",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                }

                items(visibleClones, key = { it.id }) { clone ->
                    CloneInstanceCard(
                        clone = clone,
                        onLaunch = { onLaunchClone(clone) },
                        onEdit = { onEditClone(clone) },
                        onWipe = { onWipeCloneData(clone) },
                        onPin = { onPinShortcut(clone) },
                        onExport = { onExportClone(clone) },
                        onDelete = { pendingDeleteClone = clone },
                    )
                }
            }

            item { Spacer(Modifier.height(96.dp)) }
        }
    }

    pendingDeleteClone?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeleteClone = null },
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            title = { Text("Remove '${target.displayName}'?") },
            text = {
                Text(
                    "This removes the cloned instance from this Space and wipes its isolated cookies & storage. Your host app data stays untouched."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteClone(target)
                        pendingDeleteClone = null
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                    modifier = Modifier.testTag("confirm_delete_clone_button"),
                ) {
                    Text("Remove & Wipe")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteClone = null }) {
                    Text("Cancel")
                }
            },
        )
    }

    pendingDeleteSpace?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeleteSpace = null },
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            title = { Text("Delete '${target.name}'?") },
            text = {
                Text(
                    "This deletes '${target.name}', removes all cloned apps inside it, and wipes its isolated in-app storage directory."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteSpace(target)
                        pendingDeleteSpace = null
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                    modifier = Modifier.testTag("confirm_delete_space_button"),
                ) {
                    Text("Delete Space")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteSpace = null }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun ActiveSpaceBanner(
    space: CloneSpaceEntity?,
    cloneCountInSpace: Int,
    totalSpaces: Int,
    multiProfileSupported: Boolean,
    onEditSpaceProfile: () -> Unit,
    onWipeSpace: () -> Unit,
    onDeleteSpace: () -> Unit,
    onAddNewClone: () -> Unit,
) {
    val accent = CloneAccentPalette[(space?.accentColorIndex ?: 0).coerceIn(0, CloneAccentPalette.lastIndex)]

    Surface(
        shape = RoundedCornerShape(28.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_space_hero_bg),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = 0.42f,
                modifier = Modifier.matchParentSize(),
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.background.copy(alpha = 0.88f),
                                MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.72f),
                                accent.copy(alpha = 0.14f),
                            )
                        )
                    ),
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = space?.name ?: "Space 1",
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.height(4.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.background.copy(alpha = 0.65f),
                            shape = CircleShape,
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                        ) {
                            Text(
                                text = if (multiProfileSupported) {
                                    "ISOLATED · ${space?.storageProfileKey ?: "cv_space_1"}"
                                } else {
                                    "IN-APP CLONE SPACE"
                                },
                                style = MonoCompactStyle,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }

                    Button(
                        onClick = onAddNewClone,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accent,
                            contentColor = MaterialTheme.colorScheme.background,
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 11.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("vault_new_clone_button"),
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Add App", fontWeight = FontWeight.Bold)
                    }
                }

                if (space != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        IdentitySpecTag(
                            label = "Space Device",
                            value = "${space.deviceBrand} ${space.deviceModel} (${space.deviceName})",
                            modifier = Modifier.weight(1f),
                        )
                        IdentitySpecTag(
                            label = "Device ID",
                            value = space.deviceId,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        FilledTonalButton(
                            onClick = onEditSpaceProfile,
                            shape = CircleShape,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.92f),
                                contentColor = MaterialTheme.colorScheme.onSurface,
                            ),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("space_device_profile_button"),
                        ) {
                            Icon(Icons.Outlined.Tune, contentDescription = null, modifier = Modifier.size(17.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Device profile · $cloneCountInSpace app${if (cloneCountInSpace == 1) "" else "s"}",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.size(46.dp),
                        ) {
                            IconButton(
                                onClick = onWipeSpace,
                                modifier = Modifier.testTag("space_wipe_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CleaningServices,
                                    contentDescription = "Wipe this Space data",
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }

                        if (totalSpaces > 1) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.size(46.dp),
                            ) {
                                IconButton(
                                    onClick = onDeleteSpace,
                                    modifier = Modifier.testTag("space_delete_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = "Delete this Space",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpaceEmptyStateCard(
    spaceName: String,
    onAddNewClone: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_empty_vault_art),
                    contentDescription = "Isolated Space Vault",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Transparent,
                                    Color.Transparent,
                                    MaterialTheme.colorScheme.surfaceContainer,
                                )
                            )
                        ),
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "$spaceName is Ready",
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "Add apps into $spaceName to run isolated accounts with separate cookies, storage, and custom Sony SO-51E device profiles.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(6.dp))
                Button(
                    onClick = onAddNewClone,
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("empty_create_first_clone_button"),
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Add App to $spaceName", fontWeight = FontWeight.SemiBold)
                }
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
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("clone_card_${clone.id}"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(
                            accent.copy(alpha = 0.09f),
                            Color.Transparent,
                            Color.Transparent,
                        )
                    )
                ),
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
                        .clip(RoundedCornerShape(14.dp))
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = clone.sourceAppName,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                            IsolationModePill(isolationMode = clone.isolationMode)
                        }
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

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))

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
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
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
                        Text("Open", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = onEdit,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("clone_edit_${clone.id}"),
                    ) {
                        Icon(Icons.Outlined.Tune, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Profile")
                    }

                    CompactCircleAction(
                        onClick = onWipe,
                        tag = "clone_wipe_${clone.id}",
                        icon = Icons.Outlined.CleaningServices,
                        contentDescription = "Wipe clone data",
                        tint = MaterialTheme.colorScheme.tertiary,
                    )

                    CompactCircleAction(
                        onClick = onPin,
                        tag = "clone_pin_${clone.id}",
                        icon = Icons.Outlined.PushPin,
                        contentDescription = "Pin shortcut to home screen",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    CompactCircleAction(
                        onClick = onExport,
                        tag = "clone_export_${clone.id}",
                        icon = Icons.Outlined.FileDownload,
                        contentDescription = "Export identity config",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactCircleAction(
    onClick: () -> Unit,
    tag: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    tint: Color,
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(44.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
            .testTag(tag)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(18.dp),
        )
    }
}
