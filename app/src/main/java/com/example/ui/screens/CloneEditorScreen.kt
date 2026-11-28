package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CloneInstanceEntity
import com.example.data.DefaultDeviceConfig
import com.example.data.DeviceIdentityPreset
import com.example.data.DeviceIdentityTools
import com.example.data.IsolationMode
import com.example.data.RealDeviceSnapshot
import com.example.ui.components.CloneAvatarBadge
import com.example.ui.theme.CloneAccentNames
import com.example.ui.theme.CloneAccentPalette
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.MonoCompactStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CloneEditorScreen(
    initialDraft: CloneInstanceEntity,
    isNew: Boolean,
    realDevice: RealDeviceSnapshot,
    onBack: () -> Unit,
    onSave: (CloneInstanceEntity) -> Unit,
    onExportPreview: (CloneInstanceEntity) -> Unit,
) {
    BackHandler(onBack = onBack)

    var displayName by remember(initialDraft) { mutableStateOf(initialDraft.displayName) }
    var badgeNumber by remember(initialDraft) { mutableIntStateOf(initialDraft.badgeNumber) }
    var accentIndex by remember(initialDraft) { mutableIntStateOf(initialDraft.accentColorIndex) }
    var isolationMode by remember(initialDraft) { mutableStateOf(initialDraft.isolationMode) }
    var sandboxUrl by remember(initialDraft) { mutableStateOf(initialDraft.sandboxUrl) }
    var clearCookiesOnExit by remember(initialDraft) { mutableStateOf(initialDraft.clearCookiesOnExit) }
    var blockThirdPartyCookies by remember(initialDraft) { mutableStateOf(initialDraft.blockThirdPartyCookies) }

    // PIN security state
    var isPinLocked by remember(initialDraft) { mutableStateOf(initialDraft.isPinLocked) }
    var existingPinHash by remember(initialDraft) { mutableStateOf(initialDraft.pinHash) }
    var existingPinSalt by remember(initialDraft) { mutableStateOf(initialDraft.pinSalt) }
    var newPinInput by remember(initialDraft) { mutableStateOf("") }

    // Device Identifiers (matching Device Profile screenshot layout)
    var deviceId by remember(initialDraft) { mutableStateOf(initialDraft.deviceId) }
    var androidId by remember(initialDraft) { mutableStateOf(initialDraft.androidId) }
    var bluetoothMac by remember(initialDraft) { mutableStateOf(initialDraft.bluetoothMac) }
    var wifiMac by remember(initialDraft) { mutableStateOf(initialDraft.wifiMac) }
    var serialNumber by remember(initialDraft) { mutableStateOf(initialDraft.serialNumber) }
    var buildId by remember(initialDraft) { mutableStateOf(initialDraft.buildId) }

    // Hardware & Build Properties
    var buildPropertiesEnabled by remember(initialDraft) { mutableStateOf(initialDraft.buildPropertiesEnabled) }
    var deviceBrand by remember(initialDraft) { mutableStateOf(initialDraft.deviceBrand) }
    var deviceModel by remember(initialDraft) { mutableStateOf(initialDraft.deviceModel) }
    var deviceProduct by remember(initialDraft) { mutableStateOf(initialDraft.deviceProduct) }
    var deviceName by remember(initialDraft) { mutableStateOf(initialDraft.deviceName) }
    var manufacturer by remember(initialDraft) { mutableStateOf(initialDraft.manufacturer) }
    var hardware by remember(initialDraft) { mutableStateOf(initialDraft.hardware) }
    var board by remember(initialDraft) { mutableStateOf(initialDraft.board) }
    var androidRelease by remember(initialDraft) { mutableStateOf(initialDraft.androidRelease) }
    var buildFingerprint by remember(initialDraft) { mutableStateOf(initialDraft.buildFingerprint) }

    val deviceIdValid = DeviceIdentityTools.isValidDeviceId(deviceId)
    val androidIdValid = DeviceIdentityTools.isValidAndroidId(androidId)
    val wifiMacValid = DeviceIdentityTools.isValidMac(wifiMac)
    val btMacValid = DeviceIdentityTools.isValidMac(bluetoothMac)
    val serialValid = DeviceIdentityTools.isValidSerial(serialNumber)
    val pinValid = !isPinLocked || existingPinHash.isNotBlank() || newPinInput.length == 4
    val canSave = displayName.isNotBlank() &&
        deviceIdValid &&
        androidIdValid &&
        wifiMacValid &&
        btMacValid &&
        serialValid &&
        pinValid

    fun buildCurrentEntity(): CloneInstanceEntity {
        val finalSalt = if (isPinLocked && newPinInput.length == 4) {
            DeviceIdentityTools.generateSalt()
        } else if (isPinLocked) {
            existingPinSalt
        } else {
            ""
        }
        val finalHash = if (isPinLocked && newPinInput.length == 4) {
            DeviceIdentityTools.hashPin(newPinInput, finalSalt)
        } else if (isPinLocked) {
            existingPinHash
        } else {
            ""
        }
        return initialDraft.copy(
            displayName = displayName.trim(),
            badgeNumber = badgeNumber.coerceIn(1, 99),
            accentColorIndex = accentIndex,
            isolationMode = isolationMode,
            sandboxUrl = sandboxUrl.trim(),
            isPinLocked = isPinLocked && finalHash.isNotBlank(),
            pinHash = finalHash,
            pinSalt = finalSalt,
            clearCookiesOnExit = clearCookiesOnExit,
            blockThirdPartyCookies = blockThirdPartyCookies,
            deviceId = deviceId.trim(),
            buildId = buildId.trim(),
            androidId = androidId.trim(),
            wifiMac = wifiMac.trim().lowercase(),
            bluetoothMac = bluetoothMac.trim().lowercase(),
            serialNumber = serialNumber.trim(),
            buildPropertiesEnabled = buildPropertiesEnabled,
            deviceModel = deviceModel.trim(),
            deviceBrand = deviceBrand.trim(),
            deviceProduct = deviceProduct.trim(),
            deviceName = deviceName.trim(),
            manufacturer = manufacturer.trim(),
            hardware = hardware.trim(),
            board = board.trim(),
            androidRelease = androidRelease.trim().ifBlank { DefaultDeviceConfig.ANDROID_RELEASE },
            buildFingerprint = buildFingerprint.trim(),
        )
    }

    fun applyPreset(preset: DeviceIdentityPreset) {
        buildPropertiesEnabled = true
        deviceModel = preset.model
        deviceBrand = preset.brand
        deviceProduct = preset.product
        deviceName = preset.device
        manufacturer = preset.manufacturer
        hardware = preset.hardware
        board = preset.board
        buildId = preset.buildId
        androidRelease = preset.androidRelease
        buildFingerprint = preset.fingerprint
    }

    fun restoreDefaultConfig() {
        deviceId = DefaultDeviceConfig.DEVICE_ID
        androidId = DefaultDeviceConfig.ANDROID_ID
        bluetoothMac = DefaultDeviceConfig.BLUETOOTH_MAC
        wifiMac = DefaultDeviceConfig.WIFI_MAC
        serialNumber = DefaultDeviceConfig.SERIAL
        buildPropertiesEnabled = DefaultDeviceConfig.BUILD_PROPERTIES_ENABLED
        deviceBrand = DefaultDeviceConfig.BRAND
        deviceModel = DefaultDeviceConfig.MODEL
        deviceProduct = DefaultDeviceConfig.PRODUCT
        deviceName = DefaultDeviceConfig.DEVICE
        manufacturer = DefaultDeviceConfig.MANUFACTURER
        hardware = DefaultDeviceConfig.HARDWARE
        board = DefaultDeviceConfig.BOARD
        buildId = DefaultDeviceConfig.BUILD_ID
        androidRelease = DefaultDeviceConfig.ANDROID_RELEASE
        buildFingerprint = DefaultDeviceConfig.FINGERPRINT
    }

    fun applyRealDevice() {
        deviceModel = realDevice.model
        deviceBrand = realDevice.brand
        deviceProduct = realDevice.product
        deviceName = realDevice.device
        manufacturer = realDevice.manufacturer
        hardware = realDevice.hardware
        board = realDevice.board
        buildId = realDevice.buildId
        androidRelease = realDevice.androidRelease
        buildFingerprint = realDevice.fingerprint
    }

    fun randomizeAllIdentifiers() {
        val newBuild = DeviceIdentityTools.generateRandomBuildId()
        deviceId = DeviceIdentityTools.generateRandomDeviceId()
        androidId = DeviceIdentityTools.generateRandomAndroidId()
        bluetoothMac = DeviceIdentityTools.generateRandomMacAddress()
        wifiMac = DeviceIdentityTools.generateRandomMacAddress()
        serialNumber = DeviceIdentityTools.generateRandomSerial()
        buildId = newBuild
        buildFingerprint = DeviceIdentityTools.composeFingerprint(
            brand = deviceBrand,
            product = deviceProduct,
            device = deviceName,
            androidRelease = androidRelease,
            buildId = newBuild,
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (isNew) "Device Profile" else "Customize Identity",
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Text(
                            text = displayName.ifBlank { initialDraft.sourcePackageName },
                            style = MonoCompactStyle,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("editor_back_button"),
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { onExportPreview(buildCurrentEntity()) },
                        modifier = Modifier.testTag("editor_export_button"),
                    ) {
                        Icon(Icons.Outlined.FileDownload, contentDescription = "Export identity profile")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = ::restoreDefaultConfig,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("editor_restore_button"),
                        ) {
                            Icon(Icons.Outlined.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Restore")
                        }

                        FilledTonalButton(
                            onClick = ::randomizeAllIdentifiers,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("editor_randomize_all_button"),
                        ) {
                            Icon(Icons.Outlined.Casino, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Randomize")
                        }
                    }

                    Button(
                        onClick = { onSave(buildCurrentEntity()) },
                        enabled = canSave,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("editor_save_button"),
                    ) {
                        Icon(Icons.Outlined.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (isNew) "Create Cloned Instance" else "Save Changes")
                    }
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
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
                    .testTag("editor_scroll_list"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Live Instance Header Preview
                item(key = "preview") {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            CloneAvatarBadge(
                                displayName = displayName.ifBlank { initialDraft.sourceAppName },
                                badgeNumber = badgeNumber,
                                accentColorIndex = accentIndex,
                                isLocked = isPinLocked,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = displayName.ifBlank { "Unnamed Instance" },
                                    style = MaterialTheme.typography.titleLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "Profile ID: ${initialDraft.storageProfileKey}",
                                    style = MonoCompactStyle,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = "$deviceBrand $deviceModel ($deviceName) · $buildId",
                                    style = MonoCompactStyle,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }

                // Section 1: Device ID, Android ID, Bluetooth MAC, Wi-Fi MAC, Serial, Build ID
                item(key = "unique_identifiers") {
                    EditorSectionCard(
                        title = "Device Identifiers",
                        icon = Icons.Outlined.Wifi,
                    ) {
                        IdentifierInputField(
                            label = "Device ID",
                            value = deviceId,
                            onValueChange = { deviceId = it },
                            onRandomize = { deviceId = DeviceIdentityTools.generateRandomDeviceId() },
                            isError = !deviceIdValid,
                            supportingText = if (!deviceIdValid) "Must be 8–20 alphanumeric characters" else null,
                            testTag = "editor_device_id_input",
                            shuffleTag = "editor_shuffle_device_id",
                        )

                        IdentifierInputField(
                            label = "Android ID",
                            value = androidId,
                            onValueChange = { androidId = it },
                            onRandomize = { androidId = DeviceIdentityTools.generateRandomAndroidId() },
                            isError = !androidIdValid,
                            supportingText = if (!androidIdValid) "Must be exactly 16 alphanumeric characters" else null,
                            testTag = "editor_android_id_input",
                            shuffleTag = "editor_shuffle_android_id",
                        )

                        IdentifierInputField(
                            label = "Bluetooth MAC",
                            value = bluetoothMac,
                            onValueChange = { bluetoothMac = it },
                            onRandomize = { bluetoothMac = DeviceIdentityTools.generateRandomMacAddress() },
                            isError = !btMacValid,
                            supportingText = if (!btMacValid) "Format: xx:xx:xx:xx:xx:xx" else null,
                            testTag = "editor_bt_mac_input",
                            shuffleTag = "editor_shuffle_bt_mac",
                        )

                        IdentifierInputField(
                            label = "Wi-Fi MAC",
                            value = wifiMac,
                            onValueChange = { wifiMac = it },
                            onRandomize = { wifiMac = DeviceIdentityTools.generateRandomMacAddress() },
                            isError = !wifiMacValid,
                            supportingText = if (!wifiMacValid) "Format: xx:xx:xx:xx:xx:xx" else null,
                            testTag = "editor_wifi_mac_input",
                            shuffleTag = "editor_shuffle_wifi_mac",
                        )

                        IdentifierInputField(
                            label = "Serial",
                            value = serialNumber,
                            onValueChange = { serialNumber = it },
                            onRandomize = { serialNumber = DeviceIdentityTools.generateRandomSerial() },
                            isError = !serialValid,
                            supportingText = if (!serialValid) "Must be 6–24 alphanumeric characters" else null,
                            testTag = "editor_serial_input",
                            shuffleTag = "editor_shuffle_serial",
                        )

                        IdentifierInputField(
                            label = "Build ID (Build.ID)",
                            value = buildId,
                            onValueChange = { buildId = it },
                            onRandomize = {
                                val next = DeviceIdentityTools.generateRandomBuildId()
                                buildId = next
                                buildFingerprint = DeviceIdentityTools.composeFingerprint(
                                    brand = deviceBrand,
                                    product = deviceProduct,
                                    device = deviceName,
                                    androidRelease = androidRelease,
                                    buildId = next,
                                )
                            },
                            testTag = "editor_build_id_input",
                            shuffleTag = "editor_shuffle_build_id",
                        )
                    }
                }

                // Section 2: Build Properties (Brand, Model, Product, Device, etc.)
                item(key = "device_properties") {
                    EditorSectionCard(
                        title = "Build Properties",
                        icon = Icons.Outlined.Smartphone,
                    ) {
                        ToggleRow(
                            title = "Build properties",
                            subtitle = if (buildPropertiesEnabled) "Enabled — custom Brand, Model, Product & Device active" else "Disabled",
                            checked = buildPropertiesEnabled,
                            onCheckedChange = { buildPropertiesEnabled = it },
                            tag = "editor_toggle_build_props",
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MonoOutlinedField(
                                label = "Brand",
                                value = deviceBrand,
                                onValueChange = { deviceBrand = it },
                                enabled = buildPropertiesEnabled,
                                modifier = Modifier.weight(1f).testTag("editor_brand_input"),
                            )
                            MonoOutlinedField(
                                label = "Model",
                                value = deviceModel,
                                onValueChange = { deviceModel = it },
                                enabled = buildPropertiesEnabled,
                                modifier = Modifier.weight(1f).testTag("editor_model_input"),
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MonoOutlinedField(
                                label = "Product",
                                value = deviceProduct,
                                onValueChange = { deviceProduct = it },
                                enabled = buildPropertiesEnabled,
                                modifier = Modifier.weight(1f).testTag("editor_product_input"),
                            )
                            MonoOutlinedField(
                                label = "Device",
                                value = deviceName,
                                onValueChange = { deviceName = it },
                                enabled = buildPropertiesEnabled,
                                modifier = Modifier.weight(1f).testTag("editor_device_input"),
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MonoOutlinedField(
                                label = "Manufacturer",
                                value = manufacturer,
                                onValueChange = { manufacturer = it },
                                enabled = buildPropertiesEnabled,
                                modifier = Modifier.weight(1f).testTag("editor_manufacturer_input"),
                            )
                            MonoOutlinedField(
                                label = "Android Ver.",
                                value = androidRelease,
                                onValueChange = { androidRelease = it },
                                enabled = buildPropertiesEnabled,
                                modifier = Modifier.weight(1f).testTag("editor_android_ver_input"),
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MonoOutlinedField(
                                label = "Hardware",
                                value = hardware,
                                onValueChange = { hardware = it },
                                enabled = buildPropertiesEnabled,
                                modifier = Modifier.weight(1f).testTag("editor_hardware_input"),
                            )
                            MonoOutlinedField(
                                label = "Board",
                                value = board,
                                onValueChange = { board = it },
                                enabled = buildPropertiesEnabled,
                                modifier = Modifier.weight(1f).testTag("editor_board_input"),
                            )
                        }

                        IdentifierInputField(
                            label = "Build Fingerprint",
                            value = buildFingerprint,
                            onValueChange = { buildFingerprint = it },
                            onRandomize = {
                                buildFingerprint = DeviceIdentityTools.composeFingerprint(
                                    brand = deviceBrand,
                                    product = deviceProduct,
                                    device = deviceName,
                                    androidRelease = androidRelease,
                                    buildId = buildId,
                                )
                            },
                            singleLine = false,
                            testTag = "editor_fingerprint_input",
                            shuffleTag = "editor_shuffle_fingerprint",
                        )

                        // Synthesized User-Agent Preview
                        Surface(
                            color = MaterialTheme.colorScheme.background,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = "ACTIVE SANDBOX USER-AGENT PREVIEW",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = buildCurrentEntity().synthesizedUserAgent(),
                                    style = MonoCompactStyle,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }

                // Section 3: Quick Device Identity Presets
                item(key = "device_presets") {
                    EditorSectionCard(
                        title = "Device Profile Presets",
                        icon = Icons.Outlined.PhoneAndroid,
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                        ) {
                            DeviceIdentityTools.presets.forEach { preset ->
                                FilledTonalButton(
                                    onClick = { applyPreset(preset) },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier.testTag("preset_${preset.id}"),
                                ) {
                                    Text(preset.label, style = MaterialTheme.typography.labelLarge)
                                }
                            }
                            OutlinedButton(
                                onClick = ::applyRealDevice,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier.testTag("preset_real_device"),
                            ) {
                                Text("Real Device")
                            }
                        }
                    }
                }

                // Section 4: Appearance & Data Isolation
                item(key = "appearance_isolation") {
                    EditorSectionCard(
                        title = "Instance & Isolation",
                        icon = Icons.Outlined.Security,
                    ) {
                        OutlinedTextField(
                            value = displayName,
                            onValueChange = { displayName = it },
                            label = { Text("Cloned Instance Name") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("editor_display_name_input"),
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("Badge Number", style = MaterialTheme.typography.bodyMedium)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                OutlinedButton(
                                    onClick = { if (badgeNumber > 1) badgeNumber-- },
                                    contentPadding = PaddingValues(0.dp),
                                    modifier = Modifier.size(40.dp),
                                ) { Text("-") }
                                Text("#$badgeNumber", style = MonoCodeStyle)
                                OutlinedButton(
                                    onClick = { if (badgeNumber < 99) badgeNumber++ },
                                    contentPadding = PaddingValues(0.dp),
                                    modifier = Modifier.size(40.dp),
                                ) { Text("+") }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Instance Accent Color (${CloneAccentNames[accentIndex.coerceIn(0, CloneAccentNames.lastIndex)]})",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                            ) {
                                CloneAccentPalette.forEachIndexed { idx, color ->
                                    val selected = idx == accentIndex
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(color)
                                            .border(
                                                width = if (selected) 3.dp else 1.dp,
                                                color = if (selected) MaterialTheme.colorScheme.onSurface
                                                else MaterialTheme.colorScheme.outline,
                                                shape = CircleShape,
                                            )
                                            .testTag("editor_color_$idx")
                                            .clickable { accentIndex = idx },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Outlined.Check,
                                                contentDescription = "Selected color",
                                                tint = MaterialTheme.colorScheme.background,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = isolationMode == IsolationMode.SANDBOX_WEB,
                                onClick = { isolationMode = IsolationMode.SANDBOX_WEB },
                                label = { Text("Isolated Web Sandbox") },
                                modifier = Modifier.testTag("editor_mode_sandbox"),
                            )
                            FilterChip(
                                selected = isolationMode == IsolationMode.NATIVE_PROFILE,
                                onClick = { isolationMode = IsolationMode.NATIVE_PROFILE },
                                label = { Text("Native / Work Profile") },
                                modifier = Modifier.testTag("editor_mode_native"),
                            )
                        }

                        OutlinedTextField(
                            value = sandboxUrl,
                            onValueChange = { sandboxUrl = it },
                            label = { Text("Sandbox Web URL (for isolated container)") },
                            placeholder = { Text("https://...") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("editor_sandbox_url_input"),
                        )

                        ToggleRow(
                            title = "Block Third-Party Cookies",
                            subtitle = "Prevent cross-site tracking inside this isolated container",
                            checked = blockThirdPartyCookies,
                            onCheckedChange = { blockThirdPartyCookies = it },
                            tag = "editor_toggle_block_3p_cookies",
                        )

                        ToggleRow(
                            title = "Auto-Wipe Cookies on Sandbox Exit",
                            subtitle = "Ephemeral session mode for maximum data separation",
                            checked = clearCookiesOnExit,
                            onCheckedChange = { clearCookiesOnExit = it },
                            tag = "editor_toggle_wipe_on_exit",
                        )

                        ToggleRow(
                            title = "Vault PIN Lock",
                            subtitle = "Require a 4-digit PIN before opening or editing this clone",
                            checked = isPinLocked,
                            onCheckedChange = { enabled ->
                                isPinLocked = enabled
                                if (!enabled) {
                                    newPinInput = ""
                                    existingPinHash = ""
                                    existingPinSalt = ""
                                }
                            },
                            tag = "editor_toggle_pin_lock",
                        )

                        if (isPinLocked) {
                            OutlinedTextField(
                                value = newPinInput,
                                onValueChange = { input ->
                                    if (input.length <= 4 && input.all { it.isDigit() }) {
                                        newPinInput = input
                                    }
                                },
                                label = {
                                    Text(
                                        if (existingPinHash.isNotBlank()) "Change 4-Digit PIN (leave blank to keep)"
                                        else "Set 4-Digit PIN (required)"
                                    )
                                },
                                leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                isError = !pinValid,
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("editor_pin_input"),
                            )
                        }
                    }
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun EditorSectionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable () -> Unit,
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            content()
        }
    }
}

@Composable
private fun IdentifierInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    onRandomize: () -> Unit,
    isError: Boolean = false,
    supportingText: String? = null,
    singleLine: Boolean = true,
    testTag: String,
    shuffleTag: String,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        textStyle = MonoCodeStyle,
        isError = isError,
        supportingText = supportingText?.let { msg -> { Text(msg) } },
        singleLine = singleLine,
        trailingIcon = {
            IconButton(
                onClick = onRandomize,
                modifier = Modifier.testTag(shuffleTag),
            ) {
                Icon(
                    imageVector = Icons.Outlined.AutoFixHigh,
                    contentDescription = "Generate random $label",
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
    )
}

@Composable
private fun MonoOutlinedField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        textStyle = MonoCodeStyle,
        enabled = enabled,
        singleLine = true,
        modifier = modifier,
    )
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.bodyMedium)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag),
        )
    }
}
