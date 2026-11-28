package com.clonevault.app

import com.clonevault.app.data.CloneSpaceEntity
import com.clonevault.app.data.DefaultDeviceConfig
import com.clonevault.app.data.DeviceIdentityTools
import com.clonevault.app.data.IsolationMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DeviceIdentityToolsTest {

    @Test
    fun defaultConfig_matchesSonySo51eProfile() {
        assertEquals("351271483796944", DefaultDeviceConfig.DEVICE_ID)
        assertEquals("31326au20c64c8c5", DefaultDeviceConfig.ANDROID_ID)
        assertEquals("6c:0e:0d:70:94:37", DefaultDeviceConfig.BLUETOOTH_MAC)
        assertEquals("6c:0e:0d:70:94:36", DefaultDeviceConfig.WIFI_MAC)
        assertEquals("88554952204695684216", DefaultDeviceConfig.SERIAL)
        assertTrue(DefaultDeviceConfig.BUILD_PROPERTIES_ENABLED)
        assertEquals("Sony", DefaultDeviceConfig.BRAND)
        assertEquals("SO-51E", DefaultDeviceConfig.MODEL)
        assertEquals("SO-51E", DefaultDeviceConfig.PRODUCT)
        assertEquals("PDX-245", DefaultDeviceConfig.DEVICE)
        assertEquals("Sony/SO-51E/PDX-245:14/69.0.A.2.54/1:user/release-keys", DefaultDeviceConfig.FINGERPRINT)
    }

    @Test
    fun createDraftClone_populatesExactDefaultConfig() {
        val draft = DeviceIdentityTools.createDraftClone(
            sourceAppName = "Space",
            sourcePackageName = "com.clonevault.app.space",
            badgeNumber = 2,
            isolationMode = IsolationMode.SANDBOX_WEB,
            sandboxUrl = "https://example.com",
        )

        assertEquals("Space #2", draft.displayName)
        assertEquals(2, draft.badgeNumber)
        assertEquals(DefaultDeviceConfig.DEVICE_ID, draft.deviceId)
        assertEquals(DefaultDeviceConfig.ANDROID_ID, draft.androidId)
        assertEquals(DefaultDeviceConfig.BLUETOOTH_MAC, draft.bluetoothMac)
        assertEquals(DefaultDeviceConfig.WIFI_MAC, draft.wifiMac)
        assertEquals(DefaultDeviceConfig.SERIAL, draft.serialNumber)
        assertTrue(draft.buildPropertiesEnabled)
        assertEquals(DefaultDeviceConfig.BRAND, draft.deviceBrand)
        assertEquals(DefaultDeviceConfig.MODEL, draft.deviceModel)
        assertEquals(DefaultDeviceConfig.PRODUCT, draft.deviceProduct)
        assertEquals(DefaultDeviceConfig.DEVICE, draft.deviceName)
        assertTrue(draft.storageProfileKey.startsWith("cv_"))
    }

    @Test
    fun validators_acceptDefaultValuesAndRejectMalformedInputs() {
        assertTrue(DeviceIdentityTools.isValidDeviceId(DefaultDeviceConfig.DEVICE_ID))
        assertTrue(DeviceIdentityTools.isValidAndroidId(DefaultDeviceConfig.ANDROID_ID))
        assertTrue(DeviceIdentityTools.isValidMac(DefaultDeviceConfig.BLUETOOTH_MAC))
        assertTrue(DeviceIdentityTools.isValidMac(DefaultDeviceConfig.WIFI_MAC))
        assertTrue(DeviceIdentityTools.isValidSerial(DefaultDeviceConfig.SERIAL))

        assertFalse(DeviceIdentityTools.isValidDeviceId("123"))
        assertFalse(DeviceIdentityTools.isValidAndroidId("short"))
        assertFalse(DeviceIdentityTools.isValidAndroidId("not-valid-chars!"))
        assertFalse(DeviceIdentityTools.isValidMac("6c:0e:0d:70:94"))
        assertFalse(DeviceIdentityTools.isValidMac("zz:0e:0d:70:94:36"))
        assertFalse(DeviceIdentityTools.isValidSerial("123"))
    }

    @Test
    fun randomGenerators_produceValidIdentifiers() {
        val deviceId = DeviceIdentityTools.generateRandomDeviceId()
        val androidId = DeviceIdentityTools.generateRandomAndroidId()
        val wifiMac = DeviceIdentityTools.generateRandomMacAddress()
        val btMac = DeviceIdentityTools.generateRandomMacAddress()
        val serial = DeviceIdentityTools.generateRandomSerial()
        val buildId = DeviceIdentityTools.generateRandomBuildId()

        assertEquals(15, deviceId.length)
        assertTrue(deviceId.all { it.isDigit() })
        assertTrue(DeviceIdentityTools.isValidDeviceId(deviceId))
        assertTrue(isValidLuhn(deviceId))

        assertEquals(16, androidId.length)
        assertTrue(DeviceIdentityTools.isValidAndroidId(androidId))

        assertTrue(DeviceIdentityTools.isValidMac(wifiMac))
        assertTrue(DeviceIdentityTools.isValidMac(btMac))
        // Locally administered unicast bit checks: (firstByte & 0x02) != 0 and (firstByte & 0x01) == 0
        val firstOctet = wifiMac.substring(0, 2).toInt(16)
        assertEquals(2, firstOctet and 0x03)

        assertEquals(20, serial.length)
        assertTrue(serial.all { it.isDigit() })
        assertTrue(DeviceIdentityTools.isValidSerial(serial))

        assertTrue(buildId.contains("."))
    }

    @Test
    fun pinHashing_verifiesCorrectPinAndRejectsWrongPin() {
        val salt = DeviceIdentityTools.generateSalt()
        val hash = DeviceIdentityTools.hashPin("4829", salt)

        assertNotEquals("4829", hash)
        assertTrue(DeviceIdentityTools.verifyPin("4829", hash, salt))
        assertFalse(DeviceIdentityTools.verifyPin("0000", hash, salt))
        assertFalse(DeviceIdentityTools.verifyPin("4828", hash, salt))
    }

    @Test
    fun exportFormatsAndUserAgent_includeAllCustomDeviceFields() {
        val clone = DeviceIdentityTools.createDraftClone(
            sourceAppName = "Space 2",
            sourcePackageName = "com.clonevault.app.space2",
            badgeNumber = 1,
            isolationMode = IsolationMode.SANDBOX_WEB,
            sandboxUrl = "https://example.org",
        )

        val ua = clone.synthesizedUserAgent()
        assertTrue(ua.contains("Android ${DefaultDeviceConfig.ANDROID_RELEASE}"))
        assertTrue(ua.contains(DefaultDeviceConfig.MODEL))
        assertTrue(ua.contains("Build/${DefaultDeviceConfig.BUILD_ID}"))

        val json = DeviceIdentityTools.formatExportJson(clone)
        assertTrue(json.contains(DefaultDeviceConfig.DEVICE_ID))
        assertTrue(json.contains(DefaultDeviceConfig.ANDROID_ID))
        assertTrue(json.contains(DefaultDeviceConfig.BLUETOOTH_MAC))
        assertTrue(json.contains(DefaultDeviceConfig.WIFI_MAC))
        assertTrue(json.contains(DefaultDeviceConfig.SERIAL))
        assertTrue(json.contains("\"brand\": \"Sony\""))
        assertTrue(json.contains("\"model\": \"SO-51E\""))
        assertTrue(json.contains("\"product\": \"SO-51E\""))
        assertTrue(json.contains("\"device\": \"PDX-245\""))

        val props = DeviceIdentityTools.formatBuildProp(clone)
        assertTrue(props.contains("ro.product.brand=Sony"))
        assertTrue(props.contains("ro.product.model=SO-51E"))
        assertTrue(props.contains("ro.product.name=SO-51E"))
        assertTrue(props.contains("ro.product.device=PDX-245"))
        assertTrue(props.contains("ro.serialno=${DefaultDeviceConfig.SERIAL}"))
        assertTrue(props.contains("clonevault.device_id=${DefaultDeviceConfig.DEVICE_ID}"))
        assertTrue(props.contains("clonevault.android_id=${DefaultDeviceConfig.ANDROID_ID}"))
        assertTrue(props.contains("clonevault.bluetooth_mac=${DefaultDeviceConfig.BLUETOOTH_MAC}"))
        assertTrue(props.contains("clonevault.wifi_mac=${DefaultDeviceConfig.WIFI_MAC}"))
    }

    @Test
    fun cloneSpaceEntity_defaultsToSonySo51eAndRoundTripsProfileEdits() {
        val space = CloneSpaceEntity(
            id = 2L,
            spaceNumber = 2,
            name = "Space 2",
            storageProfileKey = "cv_space_2",
        )
        assertEquals(DefaultDeviceConfig.DEVICE_ID, space.deviceId)
        assertEquals(DefaultDeviceConfig.ANDROID_ID, space.androidId)
        assertEquals(DefaultDeviceConfig.BLUETOOTH_MAC, space.bluetoothMac)
        assertEquals(DefaultDeviceConfig.WIFI_MAC, space.wifiMac)
        assertEquals(DefaultDeviceConfig.SERIAL, space.serialNumber)
        assertEquals("Sony", space.deviceBrand)
        assertEquals("SO-51E", space.deviceModel)
        assertEquals("PDX-245", space.deviceName)

        val editedAdapter = space.toProfileAdapter().copy(
            displayName = "Gaming Space",
            deviceModel = "Pixel 9 Pro",
            deviceBrand = "google",
            deviceId = "359876543210123",
        )
        val updatedSpace = space.applyFromProfileAdapter(editedAdapter)
        assertEquals("Gaming Space", updatedSpace.name)
        assertEquals("Pixel 9 Pro", updatedSpace.deviceModel)
        assertEquals("google", updatedSpace.deviceBrand)
        assertEquals("359876543210123", updatedSpace.deviceId)
        assertEquals("cv_space_2", updatedSpace.storageProfileKey)
    }

    private fun isValidLuhn(number: String): Boolean {
        var sum = 0
        for (i in number.indices) {
            var d = number[i].digitToInt()
            if (i % 2 == 1) {
                d *= 2
                if (d > 9) d -= 9
            }
            sum += d
        }
        return sum % 10 == 0
    }
}
