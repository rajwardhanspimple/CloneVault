package com.clonevault.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.clonevault.app.data.CloneInstanceEntity
import com.clonevault.app.data.CloneSpaceEntity
import com.clonevault.app.data.DefaultDeviceConfig
import com.clonevault.app.data.DeviceIdentityTools
import com.clonevault.app.data.IsolationMode
import com.clonevault.app.data.RealDeviceSnapshot
import com.clonevault.app.ui.components.PinUnlockDialog
import com.clonevault.app.ui.screens.CloneEditorScreen
import com.clonevault.app.ui.screens.VaultHomeScreen
import com.clonevault.app.ui.theme.CloneVaultTheme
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
            sourcePackageName = "com.clonevault.app.space",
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

        // Verify Expressive Profile Card shows exact default config from screenshot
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

        // Scroll to Build Properties card and verify Brand/Model/Product/Device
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

        val saved = requireNotNull(savedEntity)
        assertEquals(DefaultDeviceConfig.DEVICE_ID, saved.deviceId)
        assertEquals(DefaultDeviceConfig.ANDROID_ID, saved.androidId)
        assertEquals(DefaultDeviceConfig.BLUETOOTH_MAC, saved.bluetoothMac)
        assertEquals(DefaultDeviceConfig.WIFI_MAC, saved.wifiMac)
        assertEquals(DefaultDeviceConfig.SERIAL, saved.serialNumber)
        assertTrue(saved.buildPropertiesEnabled)
        assertEquals("Sony", saved.deviceBrand)
        assertEquals("SO-51E", saved.deviceModel)
        assertEquals("SO-51E", saved.deviceProduct)
        assertEquals("PDX-245", saved.deviceName)
    }

    @Test
    fun editorScreen_togglesInlineEditModeAndSupportsRandomizeAndRestore() {
        val draft = DeviceIdentityTools.createDraftClone(
            sourceAppName = "Space",
            sourcePackageName = "com.clonevault.app.space",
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

        // Toggle Expressive Edit pencil mode -> verify per-field shuffle button appears
        composeTestRule.onNodeWithTag("editor_toggle_edit_mode").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("editor_shuffle_device_id").assertExists()

        // Tap Randomize -> Save
        composeTestRule.onNodeWithTag("editor_randomize_all_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("editor_save_button").performClick()
        composeTestRule.waitForIdle()

        val randomized = requireNotNull(savedAfterRandomize)
        assertNotEquals(DefaultDeviceConfig.DEVICE_ID, randomized.deviceId)
        assertNotEquals(DefaultDeviceConfig.ANDROID_ID, randomized.androidId)
        assertNotEquals(DefaultDeviceConfig.SERIAL, randomized.serialNumber)

        // Tap Restore -> Save
        composeTestRule.onNodeWithTag("editor_restore_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("editor_save_button").performClick()
        composeTestRule.waitForIdle()

        val restored = requireNotNull(savedAfterRestore)
        assertEquals(DefaultDeviceConfig.DEVICE_ID, restored.deviceId)
        assertEquals(DefaultDeviceConfig.ANDROID_ID, restored.androidId)
        assertEquals(DefaultDeviceConfig.BLUETOOTH_MAC, restored.bluetoothMac)
        assertEquals(DefaultDeviceConfig.WIFI_MAC, restored.wifiMac)
        assertEquals(DefaultDeviceConfig.SERIAL, restored.serialNumber)
        assertEquals(DefaultDeviceConfig.BRAND, restored.deviceBrand)
        assertEquals(DefaultDeviceConfig.MODEL, restored.deviceModel)
        assertEquals(DefaultDeviceConfig.PRODUCT, restored.deviceProduct)
        assertEquals(DefaultDeviceConfig.DEVICE, restored.deviceName)
    }

    @Test
    fun pinUnlockDialog_rejectsWrongPinAndUnlocksWithCorrectPin() {
        val salt = DeviceIdentityTools.generateSalt()
        val lockedClone = DeviceIdentityTools.createDraftClone(
            sourceAppName = "Private Space",
            sourcePackageName = "com.clonevault.app.private",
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

        repeat(4) {
            composeTestRule.onNodeWithTag("pin_key_1").performClick()
        }
        composeTestRule.waitForIdle()
        assertFalse(unlocked)
        composeTestRule.onNodeWithText("Incorrect PIN. Try again.").assertIsDisplayed()

        composeTestRule.onNodeWithTag("pin_key_1").performClick()
        composeTestRule.onNodeWithTag("pin_key_3").performClick()
        composeTestRule.onNodeWithTag("pin_key_5").performClick()
        composeTestRule.onNodeWithTag("pin_key_7").performClick()
        composeTestRule.waitForIdle()
        assertTrue(unlocked)
    }

    @Test
    fun vaultHomeScreen_displaysInAppSpacesAndSavedCloneCardWithSonySo51eMetadata() {
        val space1 = CloneSpaceEntity(
            id = 1L,
            spaceNumber = 1,
            name = "Space 1",
            storageProfileKey = "cv_space_1",
        )
        val space2 = CloneSpaceEntity(
            id = 2L,
            spaceNumber = 2,
            name = "Space 2",
            storageProfileKey = "cv_space_2",
        )
        val clone = DeviceIdentityTools.createDraftClone(
            sourceAppName = "Space",
            sourcePackageName = "com.clonevault.app.space",
            badgeNumber = 2,
            isolationMode = IsolationMode.SANDBOX_WEB,
            sandboxUrl = "https://example.com",
        ).copy(id = 42L, spaceId = 1L)
        var launchedId = -1L
        var createdNewSpace = false
        var editedSpaceId = -1L

        composeTestRule.setContent {
            CloneVaultTheme(darkTheme = true) {
                VaultHomeScreen(
                    spaces = listOf(space1, space2),
                    activeSpaceId = 1L,
                    clones = listOf(clone),
                    multiProfileSupported = true,
                    onSelectSpace = {},
                    onCreateSpace = { createdNewSpace = true },
                    onEditSpaceProfile = { editedSpaceId = it.id },
                    onWipeSpace = {},
                    onDeleteSpace = {},
                    onAddNewClone = {},
                    onLaunchClone = { launchedId = it.id },
                    onEditClone = {},
                    onWipeCloneData = {},
                    onPinShortcut = {},
                    onExportClone = {},
                    onDeleteClone = {},
                )
            }
        }
        composeTestRule.waitForIdle()

        // Verify in-app Space switcher chips and create button
        composeTestRule.onNodeWithTag("space_chip_1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("space_chip_2").assertIsDisplayed()
        composeTestRule.onNodeWithTag("create_new_space_button").performClick()
        composeTestRule.waitForIdle()
        assertTrue(createdNewSpace)

        composeTestRule.onNodeWithTag("space_device_profile_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals(1L, editedSpaceId)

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
