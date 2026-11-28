package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.example.data.CloneInstanceEntity
import com.example.data.DefaultDeviceConfig
import com.example.data.DeviceIdentityTools
import com.example.data.IsolationMode
import com.example.data.RealDeviceSnapshot
import com.example.ui.components.PinUnlockDialog
import com.example.ui.screens.CloneEditorScreen
import com.example.ui.screens.VaultHomeScreen
import com.example.ui.theme.CloneVaultTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CloneVaultUiRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val fakeRealDevice = RealDeviceSnapshot(
        buildId = "TEST.250101.001",
        androidId = "0123456789abcdef",
        model = "HostPixel",
        brand = "google",
        product = "host_prod",
        device = "host_dev",
        manufacturer = "Google",
        hardware = "tensor",
        board = "host_board",
        fingerprint = "google/host_prod/host_dev:15/TEST.250101.001/1:user/release-keys",
        androidRelease = "15",
        sdkInt = 36,
        securityPatch = "2026-11-01",
    )

    @Test
    fun editorScreen_displaysDefaultSonySo51eConfigAndSavesAccurately() {
        val draft = DeviceIdentityTools.createDraftClone(
            sourceAppName = "Space",
            sourcePackageName = "com.example.space",
            badgeNumber = 2,
            isolationMode = IsolationMode.SANDBOX_WEB,
            sandboxUrl = "https://example.com",
        )
        var savedEntity: CloneInstanceEntity? = null

        composeTestRule.setContent {
            CloneVaultTheme(darkTheme = true) {
                CloneEditorScreen(
                    initialDraft = draft,
                    isNew = true,
                    realDevice = fakeRealDevice,
                    onBack = {},
                    onSave = { savedEntity = it },
                    onExportPreview = {},
                )
            }
        }
        composeTestRule.waitForIdle()

        // Verify top identifier fields show exact default config from screenshot
        composeTestRule.onNodeWithTag("editor_device_id_input")
            .assertTextContains(DefaultDeviceConfig.DEVICE_ID)
        composeTestRule.onNodeWithTag("editor_android_id_input")
            .assertTextContains(DefaultDeviceConfig.ANDROID_ID)
        composeTestRule.onNodeWithTag("editor_bt_mac_input")
            .assertTextContains(DefaultDeviceConfig.BLUETOOTH_MAC)
        composeTestRule.onNodeWithTag("editor_wifi_mac_input")
            .assertTextContains(DefaultDeviceConfig.WIFI_MAC)
        composeTestRule.onNodeWithTag("editor_serial_input")
            .assertTextContains(DefaultDeviceConfig.SERIAL)

        // Scroll to Build Properties section and verify Brand/Model/Product/Device
        composeTestRule.onNodeWithTag("editor_scroll_list")
            .performScrollToNode(hasTestTag("editor_device_input"))
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("editor_brand_input")
            .assertTextContains(DefaultDeviceConfig.BRAND)
        composeTestRule.onNodeWithTag("editor_model_input")
            .assertTextContains(DefaultDeviceConfig.MODEL)
        composeTestRule.onNodeWithTag("editor_product_input")
            .assertTextContains(DefaultDeviceConfig.PRODUCT)
        composeTestRule.onNodeWithTag("editor_device_input")
            .assertTextContains(DefaultDeviceConfig.DEVICE)

        // Save and verify emitted entity preserves every default field
        composeTestRule.onNodeWithTag("editor_save_button").performClick()
        composeTestRule.waitForIdle()

        assertNotNull(savedEntity)
        assertEquals(DefaultDeviceConfig.DEVICE_ID, savedEntity!!.deviceId)
        assertEquals(DefaultDeviceConfig.ANDROID_ID, savedEntity!!.androidId)
        assertEquals(DefaultDeviceConfig.BLUETOOTH_MAC, savedEntity!!.bluetoothMac)
        assertEquals(DefaultDeviceConfig.WIFI_MAC, savedEntity!!.wifiMac)
        assertEquals(DefaultDeviceConfig.SERIAL, savedEntity!!.serialNumber)
        assertTrue(savedEntity!!.buildPropertiesEnabled)
        assertEquals("Sony", savedEntity!!.deviceBrand)
        assertEquals("SO-51E", savedEntity!!.deviceModel)
        assertEquals("SO-51E", savedEntity!!.deviceProduct)
        assertEquals("PDX-245", savedEntity!!.deviceName)
    }

    @Test
    fun editorScreen_randomizeAndRestoreButtonsWorkDeterministically() {
        val draft = DeviceIdentityTools.createDraftClone(
            sourceAppName = "Space",
            sourcePackageName = "com.example.space",
            badgeNumber = 2,
            isolationMode = IsolationMode.SANDBOX_WEB,
            sandboxUrl = "https://example.com",
        )
        var savedAfterRandomize: CloneInstanceEntity? = null
        var savedAfterRestore: CloneInstanceEntity? = null
        var saveCount = 0

        composeTestRule.setContent {
            CloneVaultTheme(darkTheme = true) {
                CloneEditorScreen(
                    initialDraft = draft,
                    isNew = true,
                    realDevice = fakeRealDevice,
                    onBack = {},
                    onSave = {
                        saveCount++
                        if (saveCount == 1) savedAfterRandomize = it
                        else savedAfterRestore = it
                    },
                    onExportPreview = {},
                )
            }
        }
        composeTestRule.waitForIdle()

        // Tap Randomize -> Save
        composeTestRule.onNodeWithTag("editor_randomize_all_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("editor_save_button").performClick()
        composeTestRule.waitForIdle()

        assertNotNull(savedAfterRandomize)
        assertNotEquals(DefaultDeviceConfig.DEVICE_ID, savedAfterRandomize!!.deviceId)
        assertNotEquals(DefaultDeviceConfig.ANDROID_ID, savedAfterRandomize!!.androidId)
        assertNotEquals(DefaultDeviceConfig.SERIAL, savedAfterRandomize!!.serialNumber)

        // Tap Restore -> Save
        composeTestRule.onNodeWithTag("editor_restore_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("editor_save_button").performClick()
        composeTestRule.waitForIdle()

        assertNotNull(savedAfterRestore)
        assertEquals(DefaultDeviceConfig.DEVICE_ID, savedAfterRestore!!.deviceId)
        assertEquals(DefaultDeviceConfig.ANDROID_ID, savedAfterRestore!!.androidId)
        assertEquals(DefaultDeviceConfig.BLUETOOTH_MAC, savedAfterRestore!!.bluetoothMac)
        assertEquals(DefaultDeviceConfig.WIFI_MAC, savedAfterRestore!!.wifiMac)
        assertEquals(DefaultDeviceConfig.SERIAL, savedAfterRestore!!.serialNumber)
        assertEquals(DefaultDeviceConfig.BRAND, savedAfterRestore!!.deviceBrand)
        assertEquals(DefaultDeviceConfig.MODEL, savedAfterRestore!!.deviceModel)
        assertEquals(DefaultDeviceConfig.PRODUCT, savedAfterRestore!!.deviceProduct)
        assertEquals(DefaultDeviceConfig.DEVICE, savedAfterRestore!!.deviceName)
    }

    @Test
    fun pinUnlockDialog_rejectsWrongPinAndUnlocksWithCorrectPin() {
        val salt = DeviceIdentityTools.generateSalt()
        val lockedClone = DeviceIdentityTools.createDraftClone(
            sourceAppName = "Private Space",
            sourcePackageName = "com.example.private",
            badgeNumber = 1,
            isolationMode = IsolationMode.SANDBOX_WEB,
            sandboxUrl = "https://example.com",
        ).copy(
            isPinLocked = true,
            pinSalt = salt,
            pinHash = DeviceIdentityTools.hashPin("1357", salt),
        )
        var unlocked = false

        composeTestRule.setContent {
            CloneVaultTheme(darkTheme = true) {
                PinUnlockDialog(
                    clone = lockedClone,
                    onDismiss = {},
                    onVerified = { unlocked = true },
                )
            }
        }
        composeTestRule.waitForIdle()

        // Enter wrong PIN: 1111
        repeat(4) {
            composeTestRule.onNodeWithTag("pin_key_1").performClick()
        }
        composeTestRule.waitForIdle()
        assertFalse(unlocked)
        composeTestRule.onNodeWithText("Incorrect PIN. Try again.").assertIsDisplayed()

        // Enter correct PIN: 1357
        composeTestRule.onNodeWithTag("pin_key_1").performClick()
        composeTestRule.onNodeWithTag("pin_key_3").performClick()
        composeTestRule.onNodeWithTag("pin_key_5").performClick()
        composeTestRule.onNodeWithTag("pin_key_7").performClick()
        composeTestRule.waitForIdle()
        assertTrue(unlocked)
    }

    @Test
    fun vaultHomeScreen_displaysSavedCloneCardWithSonySo51eMetadata() {
        val clone = DeviceIdentityTools.createDraftClone(
            sourceAppName = "Space",
            sourcePackageName = "com.example.space",
            badgeNumber = 2,
            isolationMode = IsolationMode.SANDBOX_WEB,
            sandboxUrl = "https://example.com",
        ).copy(id = 42L)
        var launchedId = -1L

        composeTestRule.setContent {
            CloneVaultTheme(darkTheme = true) {
                VaultHomeScreen(
                    clones = listOf(clone),
                    multiProfileSupported = true,
                    nativeLaunchSheetTarget = null,
                    onAddNewClone = {},
                    onLaunchClone = { launchedId = it.id },
                    onEditClone = {},
                    onWipeCloneData = {},
                    onPinShortcut = {},
                    onExportClone = {},
                    onDeleteClone = {},
                    onDismissNativeSheet = {},
                    onLaunchSandboxFromSheet = {},
                    onShowMessage = {},
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("vault_clone_list")
            .performScrollToNode(hasTestTag("clone_card_42"))
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("clone_card_42").assertIsDisplayed()
        composeTestRule.onNodeWithText("Space #2").assertIsDisplayed()
        composeTestRule.onNodeWithText(DefaultDeviceConfig.DEVICE_ID).assertExists()
        composeTestRule.onNodeWithText(DefaultDeviceConfig.ANDROID_ID).assertExists()

        composeTestRule.onNodeWithTag("clone_launch_42").performClick()
        composeTestRule.waitForIdle()
        assertEquals(42L, launchedId)
    }
}
