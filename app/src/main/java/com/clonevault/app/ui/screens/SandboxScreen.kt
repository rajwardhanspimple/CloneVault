package com.clonevault.app.ui.screens

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Launch
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.clonevault.app.data.CloneInstanceEntity
import com.clonevault.app.data.InstalledAppScanner
import com.clonevault.app.data.RealDeviceSnapshot
import com.clonevault.app.data.SandboxStorageManager
import com.clonevault.app.ui.theme.CloneAccentPalette
import com.clonevault.app.ui.theme.MonoCompactStyle

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SandboxScreen(
    clone: CloneInstanceEntity,
    realDevice: RealDeviceSnapshot,
    onExit: () -> Unit,
    onWipeSession: (CloneInstanceEntity) -> Unit,
    onAttachUrl: (CloneInstanceEntity, String) -> Unit,
    onExportConfig: (CloneInstanceEntity) -> Unit,
    onShowMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    val accent = CloneAccentPalette[clone.accentColorIndex.coerceIn(0, CloneAccentPalette.lastIndex)]
    val effectiveUrl = remember(clone.sandboxUrl, clone.sourcePackageName, clone.sourceAppName) {
        clone.sandboxUrl.ifBlank {
            InstalledAppScanner.findWebCounterpart(clone.sourcePackageName, clone.sourceAppName).orEmpty()
        }
    }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var currentUrl by remember(clone, effectiveUrl) { mutableStateOf(effectiveUrl) }
    var pageTitle by remember(clone) { mutableStateOf(clone.displayName) }
    var loadProgress by remember { mutableIntStateOf(0) }
    var isMultiProfileBound by remember { mutableStateOf(false) }
    var showInspectorSheet by remember { mutableStateOf(false) }
    var urlDraft by remember(clone, effectiveUrl) { mutableStateOf(effectiveUrl) }

    val spaceDirPath = remember(clone.storageProfileKey) {
        SandboxStorageManager.ensureIsolatedSpaceDirectory(context, clone.storageProfileKey).absolutePath
    }

    fun handleExit() {
        if (clone.clearCookiesOnExit) {
            SandboxStorageManager.wipeCloneStorage(clone.storageProfileKey, context)
        }
        onExit()
    }

    BackHandler {
        val wv = webViewRef
        if (wv != null && wv.canGoBack()) {
            wv.goBack()
        } else {
            handleExit()
        }
    }

    DisposableEffect(clone.id, clone.sandboxUrl) {
        onDispose {
            if (clone.clearCookiesOnExit) {
                SandboxStorageManager.wipeCloneStorage(clone.storageProfileKey, context)
            }
            webViewRef?.destroy()
            webViewRef = null
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.VerifiedUser,
                                    contentDescription = "Isolated in-app Space container",
                                    tint = accent,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "${clone.displayName} #${clone.badgeNumber}",
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Text(
                                text = currentUrl.ifBlank { "In-App Space · ${clone.storageProfileKey}" }
                                    .removePrefix("https://")
                                    .removePrefix("http://"),
                                style = MonoCompactStyle,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = ::handleExit,
                            modifier = Modifier.testTag("sandbox_close_button"),
                        ) {
                            Icon(Icons.Outlined.Close, contentDescription = "Exit Space container")
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { showInspectorSheet = true },
                            modifier = Modifier.testTag("sandbox_inspector_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Fingerprint,
                                contentDescription = "Inspect active clone identity",
                                tint = accent,
                            )
                        }
                        if (effectiveUrl.isNotBlank()) {
                            IconButton(
                                onClick = { webViewRef?.reload() },
                                modifier = Modifier.testTag("sandbox_reload_button"),
                            ) {
                                Icon(Icons.Outlined.Refresh, contentDescription = "Reload page")
                            }
                        }
                        IconButton(
                            onClick = {
                                onWipeSession(clone)
                                webViewRef?.clearCache(true)
                                if (effectiveUrl.isNotBlank()) {
                                    webViewRef?.loadUrl(effectiveUrl)
                                }
                            },
                            modifier = Modifier.testTag("sandbox_wipe_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CleaningServices,
                                contentDescription = "Wipe clone session data",
                                tint = MaterialTheme.colorScheme.tertiary,
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                )
                if (loadProgress in 1..99) {
                    LinearProgressIndicator(
                        progress = { loadProgress / 100f },
                        color = accent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp),
                    )
                }
            }
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        IconButton(
                            onClick = {
                                val wv = webViewRef
                                if (wv != null && wv.canGoBack()) wv.goBack() else handleExit()
                            },
                            modifier = Modifier.testTag("sandbox_back_nav"),
                        ) {
                            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                        }
                        Column {
                            Text(
                                text = if (isMultiProfileBound) "Isolated Space: ${clone.storageProfileKey}" else "In-App Space Active",
                                style = MonoCompactStyle,
                                color = accent,
                            )
                            Text(
                                text = "${clone.deviceBrand} ${clone.deviceModel} (${clone.deviceName}) · ${clone.deviceId}",
                                style = MonoCompactStyle,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Text(
                        text = pageTitle.take(14),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            if (effectiveUrl.isNotBlank()) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        WebView(ctx).apply {
                            isMultiProfileBound = SandboxStorageManager.attachIsolatedProfile(this, clone)
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.useWideViewPort = true
                            settings.loadWithOverviewMode = true
                            settings.userAgentString = clone.synthesizedUserAgent()

                            webViewClient = object : WebViewClient() {
                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    request: WebResourceRequest?,
                                ): Boolean = false

                                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                    if (!url.isNullOrBlank()) currentUrl = url
                                }

                                override fun onPageFinished(view: WebView?, url: String?) {
                                    if (!url.isNullOrBlank()) currentUrl = url
                                    pageTitle = view?.title.orEmpty().ifBlank { clone.displayName }
                                }
                            }

                            webChromeClient = object : WebChromeClient() {
                                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                    loadProgress = newProgress
                                }
                            }

                            webViewRef = this
                            loadUrl(effectiveUrl)
                        }
                    },
                )
            } else {
                // Native-only app container: direct launch + optional isolated web URL binding
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 620.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(
                                text = "Launch ${clone.sourceAppName}",
                                style = MaterialTheme.typography.titleLarge,
                            )
                            Text(
                                text = "Android prevents unprivileged apps from executing another app's native APK binary inside a virtual process. You can launch the installed app directly, or attach a web URL below to run an isolated session inside this Space.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )

                            Button(
                                onClick = {
                                    val ok = SandboxStorageManager.launchHostApp(context, clone.sourcePackageName)
                                    if (!ok) onShowMessage("Unable to launch '${clone.sourcePackageName}' directly.")
                                },
                                shape = CircleShape,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("in_space_launch_host_button"),
                            ) {
                                Icon(Icons.AutoMirrored.Outlined.Launch, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Open Installed ${clone.sourceAppName}")
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                            Text(
                                text = "Or Run Isolated Web Session Inside Space",
                                style = MaterialTheme.typography.titleSmall,
                            )
                            OutlinedTextField(
                                value = urlDraft,
                                onValueChange = { urlDraft = it },
                                label = { Text("Web URL for ${clone.sourceAppName}") },
                                placeholder = { Text("https://...") },
                                leadingIcon = { Icon(Icons.Outlined.Language, contentDescription = null) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("in_space_url_input"),
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        val query = android.net.Uri.encode("${clone.sourceAppName} web login")
                                        onAttachUrl(clone, "https://duckduckgo.com/?q=$query")
                                    },
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("in_space_find_web_button"),
                                ) {
                                    Text("Find Web App")
                                }
                                Button(
                                    onClick = {
                                        if (urlDraft.isNotBlank()) {
                                            onAttachUrl(clone, urlDraft)
                                        }
                                    },
                                    enabled = urlDraft.isNotBlank(),
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("in_space_launch_url_button"),
                                ) {
                                    Text("Open URL")
                                }
                            }
                        }
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text("Active Space Identity", style = MaterialTheme.typography.titleMedium)
                            DiffSpecRow("Device ID", "Isolated", clone.deviceId)
                            DiffSpecRow("Android ID", realDevice.androidId, clone.androidId)
                            DiffSpecRow("Bluetooth / Wi-Fi MAC", "Isolated", "${clone.bluetoothMac} / ${clone.wifiMac}")
                            DiffSpecRow("Brand / Model / Device", "${realDevice.brand} ${realDevice.model}", "${clone.deviceBrand} ${clone.deviceModel} (${clone.deviceName})")
                            Text(
                                text = "Isolated Space Dir: $spaceDirPath",
                                style = MonoCompactStyle,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )

                            OutlinedButton(
                                onClick = { onExportConfig(clone) },
                                shape = CircleShape,
                                modifier = Modifier.fillMaxWidth().height(46.dp),
                            ) {
                                Icon(Icons.Outlined.FileDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Export Identity Profile (JSON / build.prop)")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showInspectorSheet) {
        ModalBottomSheet(
            onDismissRequest = { showInspectorSheet = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "Active Space Identity",
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = if (isMultiProfileBound) {
                        "Dedicated Multi-Profile '${clone.storageProfileKey}' is mounted with separate cookies, localStorage, and cache."
                    } else {
                        "Running inside CloneVault in-app Space '${clone.storageProfileKey}' with custom User-Agent headers."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary,
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                DiffSpecRow("Device ID", "OS Restricted", clone.deviceId)
                DiffSpecRow("Android ID", realDevice.androidId, clone.androidId)
                DiffSpecRow("Bluetooth MAC", "OS Restricted", clone.bluetoothMac)
                DiffSpecRow("Wi-Fi MAC", "OS Restricted", clone.wifiMac)
                DiffSpecRow("Serial", "OS Restricted", clone.serialNumber)
                DiffSpecRow("Build Properties", "Host Default", if (clone.buildPropertiesEnabled) "Enabled" else "Disabled")
                DiffSpecRow("Brand", realDevice.brand, clone.deviceBrand)
                DiffSpecRow("Model", realDevice.model, clone.deviceModel)
                DiffSpecRow("Product", realDevice.product, clone.deviceProduct)
                DiffSpecRow("Device", realDevice.device, clone.deviceName)
                DiffSpecRow("Build ID", realDevice.buildId, clone.buildId)

                Surface(
                    color = MaterialTheme.colorScheme.background,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "ACTIVE USER-AGENT SENT BY THIS SPACE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = clone.synthesizedUserAgent(),
                            style = MonoCompactStyle,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DiffSpecRow(
    label: String,
    realValue: String,
    cloneValue: String,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Real: ${realValue.ifBlank { "—" }}",
                    style = MonoCompactStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Space: ${cloneValue.ifBlank { "—" }}",
                    style = MonoCompactStyle,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
