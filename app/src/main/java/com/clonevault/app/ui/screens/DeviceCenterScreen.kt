package com.clonevault.app.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.clonevault.app.data.RealDeviceSnapshot
import com.clonevault.app.data.SandboxStorageManager
import com.clonevault.app.ui.components.copyToClipboard
import com.clonevault.app.ui.theme.MonoCodeStyle
import com.clonevault.app.ui.theme.MonoCompactStyle

@Composable
fun DeviceCenterScreen(
    realDevice: RealDeviceSnapshot,
    multiProfileSupported: Boolean,
    managedProfileSupported: Boolean,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "header") {
                Column {
                    Text(
                        text = "Device & Isolation",
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    Text(
                        text = "Live hardware fingerprint & Android OS isolation controls",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Engine & OS Work Profile Status
            item(key = "engine_status") {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Outlined.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("Isolation Capabilities", style = MaterialTheme.typography.titleMedium)
                        }

                        CapabilityRow(
                            title = "WebView Multi-Profile Storage",
                            detail = if (multiProfileSupported) {
                                "Active — each web clone gets its own isolated disk directory & cookie jar."
                            } else {
                                "Fallback cookie container active (upgrade Android System WebView for multi-profile)."
                            },
                            active = multiProfileSupported,
                        )

                        CapabilityRow(
                            title = "Android Work Profile (Managed Users)",
                            detail = if (managedProfileSupported) {
                                "Supported by this device for OS-level native app data separation."
                            } else {
                                "Managed profiles are disabled or unsupported on this Android build."
                            },
                            active = managedProfileSupported,
                        )

                        Button(
                            onClick = {
                                val ok = SandboxStorageManager.openDeviceProvisioningGuide(context)
                                if (!ok) {
                                    onShowMessage("Open Android Settings > Accounts or Users to manage Work Profiles.")
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("device_open_work_profile_button"),
                        ) {
                            Icon(Icons.Outlined.WorkOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Configure Android Work Profile")
                        }
                    }
                }
            }

            // Real Device Hardware Properties
            item(key = "real_hardware") {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(Icons.Outlined.Memory, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                Text("Host Device Identity (Live)", style = MaterialTheme.typography.titleMedium)
                            }
                            IconButton(
                                onClick = {
                                    val summary = buildString {
                                        appendLine("Build.ID=${realDevice.buildId}")
                                        appendLine("ANDROID_ID=${realDevice.androidId}")
                                        appendLine("Model=${realDevice.model}")
                                        appendLine("Brand=${realDevice.brand}")
                                        appendLine("Product=${realDevice.product}")
                                        appendLine("Device=${realDevice.device}")
                                        appendLine("Manufacturer=${realDevice.manufacturer}")
                                        appendLine("Hardware=${realDevice.hardware}")
                                        appendLine("Board=${realDevice.board}")
                                        appendLine("Fingerprint=${realDevice.fingerprint}")
                                    }
                                    copyToClipboard(context, "Host Device Info", summary)
                                    onShowMessage("Copied live host device properties")
                                },
                                modifier = Modifier.testTag("device_copy_all_button"),
                            ) {
                                Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy all device properties")
                            }
                        }

                        RealPropRow("Build ID", realDevice.buildId)
                        RealPropRow("Android ID (App-Scoped)", realDevice.androidId)
                        RealPropRow("Model", realDevice.model)
                        RealPropRow("Brand", realDevice.brand)
                        RealPropRow("Product", realDevice.product)
                        RealPropRow("Device", realDevice.device)
                        RealPropRow("Manufacturer", realDevice.manufacturer)
                        RealPropRow("Hardware / Board", "${realDevice.hardware} / ${realDevice.board}")
                        RealPropRow("Android Version", "Android ${realDevice.androidRelease} (API ${realDevice.sdkInt})")
                        RealPropRow("Wi-Fi / BT MAC", "Protected by Android OS (Randomized per network)")

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "BUILD FINGERPRINT",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = realDevice.fingerprint,
                                style = MonoCompactStyle,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }

            // Transparent Platform Security Note
            item(key = "security_boundary") {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(20.dp),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Android Isolation Architecture",
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Text(
                                text = "Web App Clones run inside genuinely isolated per-clone storage profiles with custom User-Agent headers derived from your customized Model, Brand, and Build ID. For native third-party APKs, Android's kernel sandbox prevents unprivileged apps from patching APK binaries or overriding hardware MAC/Build props system-wide—use Android Work Profile for native OS separation, or export your CloneVault JSON / build.prop identity profile for rooted or emulator test environments.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(72.dp)) }
        }
    }
}

@Composable
private fun CapabilityRow(
    title: String,
    detail: String,
    active: Boolean,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            imageVector = if (active) Icons.Outlined.CheckCircle else Icons.Outlined.Info,
            contentDescription = null,
            tint = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
            modifier = Modifier.padding(top = 2.dp).size(18.dp),
        )
        Column {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun RealPropRow(
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.44f),
        )
        Text(
            text = value.ifBlank { "—" },
            style = MonoCodeStyle,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(0.56f),
        )
    }
}
