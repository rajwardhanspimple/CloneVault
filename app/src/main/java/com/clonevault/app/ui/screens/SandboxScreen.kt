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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.clonevault.app.data.CloneInstanceEntity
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
) {
    val accent = CloneAccentPalette[clone.accentColorIndex.coerceIn(0, CloneAccentPalette.lastIndex)]
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var currentUrl by remember(clone) { mutableStateOf(clone.sandboxUrl) }
    var pageTitle by remember(clone) { mutableStateOf(clone.displayName) }
    var loadProgress by remember { mutableIntStateOf(0) }
    var isMultiProfileBound by remember { mutableStateOf(false) }
    var showInspectorSheet by remember { mutableStateOf(false) }

    fun handleExit() {
        if (clone.clearCookiesOnExit) {
            SandboxStorageManager.wipeCloneStorage(clone.storageProfileKey)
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

    DisposableEffect(clone.id) {
        onDispose {
            if (clone.clearCookiesOnExit) {
                SandboxStorageManager.wipeCloneStorage(clone.storageProfileKey)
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
                                    contentDescription = "Isolated container",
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
                                text = currentUrl.removePrefix("https://").removePrefix("http://"),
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
                            Icon(Icons.Outlined.Close, contentDescription = "Exit sandbox")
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
                        IconButton(
                            onClick = { webViewRef?.reload() },
                            modifier = Modifier.testTag("sandbox_reload_button"),
                        ) {
                            Icon(Icons.Outlined.Refresh, contentDescription = "Reload page")
                        }
                        IconButton(
                            onClick = {
                                onWipeSession(clone)
                                webViewRef?.clearCache(true)
                                webViewRef?.loadUrl(clone.sandboxUrl)
                            },
                            modifier = Modifier.testTag("sandbox_wipe_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CleaningServices,
                                contentDescription = "Wipe clone session data",
                                tint = MaterialTheme.colorScheme.secondary,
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
                                if (wv != null && wv.canGoBack()) wv.goBack()
                            },
                            modifier = Modifier.testTag("sandbox_back_nav"),
                        ) {
                            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Web back")
                        }
                        Column {
                            Text(
                                text = if (isMultiProfileBound) "Isolated Profile: ${clone.storageProfileKey}" else "Sandbox Active",
                                style = MonoCompactStyle,
                                color = accent,
                            )
                            Text(
                                text = "${clone.deviceBrand} ${clone.deviceModel} · ${clone.buildId}",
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
        ) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    WebView(ctx).apply {
                        isMultiProfileBound = SandboxStorageManager.attachIsolatedProfile(this, clone)
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.databaseEnabled = true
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
                        loadUrl(clone.sandboxUrl)
                    }
                },
            )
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
                    text = "Active Sandbox Identity",
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = if (isMultiProfileBound) {
                        "Dedicated WebView Multi-Profile '${clone.storageProfileKey}' is mounted with separate cookies, localStorage, and cache."
                    } else {
                        "Running inside CloneVault container with custom User-Agent headers."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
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
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "ACTIVE USER-AGENT SENT BY THIS SANDBOX",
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
        shape = RoundedCornerShape(10.dp),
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
                    text = "Clone: ${cloneValue.ifBlank { "—" }}",
                    style = MonoCompactStyle,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
