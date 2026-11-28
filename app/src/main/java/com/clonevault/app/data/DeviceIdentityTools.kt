package com.clonevault.app.data

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.provider.Settings
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Locale

object DefaultDeviceConfig {
    const val DEVICE_ID = "351271483796944"
    const val ANDROID_ID = "31326au20c64c8c5"
    const val BLUETOOTH_MAC = "6c:0e:0d:70:94:37"
    const val WIFI_MAC = "6c:0e:0d:70:94:36"
    const val SERIAL = "88554952204695684216"
    const val BUILD_PROPERTIES_ENABLED = true
    const val BRAND = "Sony"
    const val MODEL = "SO-51E"
    const val PRODUCT = "SO-51E"
    const val DEVICE = "PDX-245"
    const val MANUFACTURER = "Sony"
    const val HARDWARE = "qcom"
    const val BOARD = "pineapple"
    const val BUILD_ID = "69.0.A.2.54"
    const val ANDROID_RELEASE = "14"
    const val FINGERPRINT = "Sony/SO-51E/PDX-245:14/69.0.A.2.54/069000A0020054:user/release-keys"
}

data class DeviceIdentityPreset(
    val id: String,
    val label: String,
    val model: String,
    val brand: String,
    val product: String,
    val device: String,
    val manufacturer: String,
    val hardware: String,
    val board: String,
    val buildId: String,
    val androidRelease: String,
    val fingerprint: String,
)

data class RealDeviceSnapshot(
    val buildId: String,
    val androidId: String,
    val model: String,
    val brand: String,
    val product: String,
    val device: String,
    val manufacturer: String,
    val hardware: String,
    val board: String,
    val fingerprint: String,
    val androidRelease: String,
    val sdkInt: Int,
    val securityPatch: String,
)

object DeviceIdentityTools {
    private val secureRandom = SecureRandom()
    private val hexChars = "0123456789abcdef"
    private val macRegex = Regex("^([0-9A-Fa-f]{2}:){5}[0-9A-Fa-f]{2}$")
    private val androidIdRegex = Regex("^[0-9a-zA-Z]{16}$")
    private val deviceIdRegex = Regex("^[0-9A-Za-z]{8,20}$")
    private val serialRegex = Regex("^[0-9A-Za-z_-]{6,24}$")

    val defaultPreset = DeviceIdentityPreset(
        id = "sony_so51e_default",
        label = "Sony SO-51E (Default)",
        model = DefaultDeviceConfig.MODEL,
        brand = DefaultDeviceConfig.BRAND,
        product = DefaultDeviceConfig.PRODUCT,
        device = DefaultDeviceConfig.DEVICE,
        manufacturer = DefaultDeviceConfig.MANUFACTURER,
        hardware = DefaultDeviceConfig.HARDWARE,
        board = DefaultDeviceConfig.BOARD,
        buildId = DefaultDeviceConfig.BUILD_ID,
        androidRelease = DefaultDeviceConfig.ANDROID_RELEASE,
        fingerprint = DefaultDeviceConfig.FINGERPRINT,
    )

    val presets: List<DeviceIdentityPreset> = listOf(
        defaultPreset,
        DeviceIdentityPreset(
            id = "pixel9pro",
            label = "Pixel 9 Pro",
            model = "Pixel 9 Pro",
            brand = "google",
            product = "komodo",
            device = "komodo",
            manufacturer = "Google",
            hardware = "komodo",
            board = "komodo",
            buildId = "AP3A.241105.008",
            androidRelease = "15",
            fingerprint = "google/komodo/komodo:15/AP3A.241105.008/12485368:user/release-keys",
        ),
        DeviceIdentityPreset(
            id = "s25ultra",
            label = "Galaxy S25 Ultra",
            model = "SM-S938B",
            brand = "samsung",
            product = "pa3qxxx",
            device = "pa3q",
            manufacturer = "samsung",
            hardware = "qcom",
            board = "sun",
            buildId = "AP3A.250105.002",
            androidRelease = "15",
            fingerprint = "samsung/pa3qxxx/pa3q:15/AP3A.250105.002/S938BXXU1AYB3:user/release-keys",
        ),
        DeviceIdentityPreset(
            id = "oneplus13",
            label = "OnePlus 13",
            model = "CPH2655",
            brand = "OnePlus",
            product = "CPH2655EEA",
            device = "OP5D0DL1",
            manufacturer = "OnePlus",
            hardware = "qcom",
            board = "sun",
            buildId = "UKQ1.240924.001",
            androidRelease = "15",
            fingerprint = "OnePlus/CPH2655EEA/OP5D0DL1:15/UKQ1.240924.001/U.1b2c3d4:user/release-keys",
        ),
        DeviceIdentityPreset(
            id = "xiaomi15pro",
            label = "Xiaomi 15 Pro",
            model = "24101PNB7G",
            brand = "Xiaomi",
            product = "haotian_global",
            device = "haotian",
            manufacturer = "Xiaomi",
            hardware = "qcom",
            board = "haotian",
            buildId = "AQ3A.240912.001",
            androidRelease = "15",
            fingerprint = "Xiaomi/haotian_global/haotian:15/AQ3A.240912.001/OS2.0.102.0:user/release-keys",
        ),
        DeviceIdentityPreset(
            id = "nothing2a",
            label = "Nothing Phone (2a)",
            model = "A142",
            brand = "Nothing",
            product = "Pacman",
            device = "Pacman",
            manufacturer = "Nothing",
            hardware = "mt6886",
            board = "k6886v1_64",
            buildId = "AP2A.240805.005",
            androidRelease = "14",
            fingerprint = "Nothing/Pacman/Pacman:14/AP2A.240805.005/2410161420:user/release-keys",
        ),
    )

    @SuppressLint("HardwareIds")
    fun readRealDeviceSnapshot(context: Context): RealDeviceSnapshot {
        val rawAndroidId = runCatching {
            Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
        }.getOrNull().orEmpty().ifBlank { "unavailable" }

        return RealDeviceSnapshot(
            buildId = Build.ID.orEmpty(),
            androidId = rawAndroidId,
            model = Build.MODEL.orEmpty(),
            brand = Build.BRAND.orEmpty(),
            product = Build.PRODUCT.orEmpty(),
            device = Build.DEVICE.orEmpty(),
            manufacturer = Build.MANUFACTURER.orEmpty(),
            hardware = Build.HARDWARE.orEmpty(),
            board = Build.BOARD.orEmpty(),
            fingerprint = Build.FINGERPRINT.orEmpty(),
            androidRelease = Build.VERSION.RELEASE.orEmpty(),
            sdkInt = Build.VERSION.SDK_INT,
            securityPatch = Build.VERSION.SECURITY_PATCH.orEmpty(),
        )
    }

    fun generateProfileKey(): String {
        val sb = StringBuilder("cv_")
        repeat(10) {
            sb.append(hexChars[secureRandom.nextInt(hexChars.length)])
        }
        return sb.toString()
    }

    /** Generates a 15-digit IMEI-style numeric Device ID with a valid Luhn check digit. */
    fun generateRandomDeviceId(): String {
        val digits = IntArray(15)
        digits[0] = 3
        digits[1] = 5
        for (i in 2 until 14) {
            digits[i] = secureRandom.nextInt(10)
        }
        var sum = 0
        for (i in 0 until 14) {
            var d = digits[i]
            if (i % 2 == 1) {
                d *= 2
                if (d > 9) d -= 9
            }
            sum += d
        }
        digits[14] = (10 - (sum % 10)) % 10
        return digits.joinToString("")
    }

    /** Generates a 20-digit hardware serial number. */
    fun generateRandomSerial(): String {
        val sb = StringBuilder(20)
        sb.append(1 + secureRandom.nextInt(9))
        repeat(19) {
            sb.append(secureRandom.nextInt(10))
        }
        return sb.toString()
    }

    fun generateRandomAndroidId(): String {
        val sb = StringBuilder(16)
        repeat(16) {
            sb.append(hexChars[secureRandom.nextInt(hexChars.length)])
        }
        return sb.toString()
    }

    /** Generates a valid locally-administered unicast MAC address (bit 1 = 1, bit 0 = 0). */
    fun generateRandomMacAddress(): String {
        val bytes = ByteArray(6)
        secureRandom.nextBytes(bytes)
        bytes[0] = ((bytes[0].toInt() or 0x02) and 0xFE).toByte()
        return bytes.joinToString(":") { b ->
            String.format(Locale.US, "%02x", b.toInt() and 0xFF)
        }
    }

    fun generateRandomBuildId(): String {
        val prefixes = listOf("AP3A", "AP4A", "BP1A", "UKQ1", "UP1A", "AQ3A")
        val prefix = prefixes[secureRandom.nextInt(prefixes.size)]
        val year = 24 + secureRandom.nextInt(2)
        val month = 1 + secureRandom.nextInt(12)
        val day = 1 + secureRandom.nextInt(28)
        val patch = 1 + secureRandom.nextInt(39)
        return String.format(Locale.US, "%s.%02d%02d%02d.%03d", prefix, year, month, day, patch)
    }

    fun composeFingerprint(
        brand: String,
        product: String,
        device: String,
        androidRelease: String,
        buildId: String,
    ): String {
        val b = brand.trim().ifBlank { DefaultDeviceConfig.BRAND }
        val p = product.trim().ifBlank { DefaultDeviceConfig.PRODUCT }
        val d = device.trim().ifBlank { DefaultDeviceConfig.DEVICE }
        val r = androidRelease.trim().ifBlank { DefaultDeviceConfig.ANDROID_RELEASE }
        val id = buildId.trim().ifBlank { DefaultDeviceConfig.BUILD_ID }
        val incremental = 10000000 + secureRandom.nextInt(89999999)
        return "$b/$p/$d:$r/$id/$incremental:user/release-keys"
    }

    fun isValidMac(value: String): Boolean = macRegex.matches(value.trim())

    fun isValidAndroidId(value: String): Boolean = androidIdRegex.matches(value.trim())

    fun isValidDeviceId(value: String): Boolean = deviceIdRegex.matches(value.trim())

    fun isValidSerial(value: String): Boolean = serialRegex.matches(value.trim())

    fun generateSalt(): String {
        val bytes = ByteArray(16)
        secureRandom.nextBytes(bytes)
        return bytes.joinToString("") { String.format(Locale.US, "%02x", it.toInt() and 0xFF) }
    }

    fun hashPin(pin: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest("$salt:$pin".toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { String.format(Locale.US, "%02x", it.toInt() and 0xFF) }
    }

    fun verifyPin(inputPin: String, storedHash: String, storedSalt: String): Boolean {
        if (storedHash.isBlank() || storedSalt.isBlank()) return true
        return hashPin(inputPin, storedSalt) == storedHash
    }

    /** Creates a new clone draft pre-populated with the exact Sony SO-51E DefaultDeviceConfig. */
    fun createDraftClone(
        sourceAppName: String,
        sourcePackageName: String,
        badgeNumber: Int,
        isolationMode: String,
        sandboxUrl: String,
        accentIndex: Int = (badgeNumber - 1).coerceAtLeast(0) % 8,
    ): CloneInstanceEntity {
        return CloneInstanceEntity(
            storageProfileKey = generateProfileKey(),
            displayName = if (badgeNumber <= 1) "$sourceAppName Clone" else "$sourceAppName #$badgeNumber",
            badgeNumber = badgeNumber,
            accentColorIndex = accentIndex,
            sourcePackageName = sourcePackageName,
            sourceAppName = sourceAppName,
            isolationMode = isolationMode,
            sandboxUrl = sandboxUrl,
            deviceId = DefaultDeviceConfig.DEVICE_ID,
            buildId = DefaultDeviceConfig.BUILD_ID,
            androidId = DefaultDeviceConfig.ANDROID_ID,
            wifiMac = DefaultDeviceConfig.WIFI_MAC,
            bluetoothMac = DefaultDeviceConfig.BLUETOOTH_MAC,
            serialNumber = DefaultDeviceConfig.SERIAL,
            buildPropertiesEnabled = DefaultDeviceConfig.BUILD_PROPERTIES_ENABLED,
            deviceModel = DefaultDeviceConfig.MODEL,
            deviceBrand = DefaultDeviceConfig.BRAND,
            deviceProduct = DefaultDeviceConfig.PRODUCT,
            deviceName = DefaultDeviceConfig.DEVICE,
            manufacturer = DefaultDeviceConfig.MANUFACTURER,
            hardware = DefaultDeviceConfig.HARDWARE,
            board = DefaultDeviceConfig.BOARD,
            buildFingerprint = DefaultDeviceConfig.FINGERPRINT,
            androidRelease = DefaultDeviceConfig.ANDROID_RELEASE,
        )
    }

    fun formatExportJson(clone: CloneInstanceEntity): String {
        fun esc(v: String) = v.replace("\\", "\\\\").replace("\"", "\\\"")
        return """
{
  "cloneVaultVersion": 2,
  "instance": {
    "displayName": "${esc(clone.displayName)}",
    "badgeNumber": ${clone.badgeNumber},
    "storageProfileKey": "${esc(clone.storageProfileKey)}",
    "sourcePackage": "${esc(clone.sourcePackageName)}",
    "isolationMode": "${esc(clone.isolationMode)}",
    "sandboxUrl": "${esc(clone.sandboxUrl)}"
  },
  "identifiers": {
    "deviceId": "${esc(clone.deviceId)}",
    "androidId": "${esc(clone.androidId)}",
    "bluetoothMac": "${esc(clone.bluetoothMac)}",
    "wifiMac": "${esc(clone.wifiMac)}",
    "serial": "${esc(clone.serialNumber)}",
    "buildId": "${esc(clone.buildId)}"
  },
  "buildProperties": {
    "enabled": ${clone.buildPropertiesEnabled},
    "brand": "${esc(clone.deviceBrand)}",
    "model": "${esc(clone.deviceModel)}",
    "product": "${esc(clone.deviceProduct)}",
    "device": "${esc(clone.deviceName)}",
    "manufacturer": "${esc(clone.manufacturer)}",
    "hardware": "${esc(clone.hardware)}",
    "board": "${esc(clone.board)}",
    "androidRelease": "${esc(clone.androidRelease)}",
    "fingerprint": "${esc(clone.buildFingerprint)}"
  },
  "sandboxUserAgent": "${esc(clone.synthesizedUserAgent())}"
}
        """.trimIndent()
    }

    fun formatBuildProp(clone: CloneInstanceEntity): String {
        return buildString {
            appendLine("# CloneVault Device Profile: ${clone.displayName}")
            appendLine("# Target Package: ${clone.sourcePackageName}")
            appendLine("clonevault.build_properties_enabled=${clone.buildPropertiesEnabled}")
            appendLine("ro.build.id=${clone.buildId}")
            appendLine("ro.product.brand=${clone.deviceBrand}")
            appendLine("ro.product.model=${clone.deviceModel}")
            appendLine("ro.product.name=${clone.deviceProduct}")
            appendLine("ro.product.device=${clone.deviceName}")
            appendLine("ro.product.manufacturer=${clone.manufacturer}")
            appendLine("ro.hardware=${clone.hardware}")
            appendLine("ro.product.board=${clone.board}")
            appendLine("ro.serialno=${clone.serialNumber}")
            appendLine("ro.build.version.release=${clone.androidRelease}")
            appendLine("ro.build.fingerprint=${clone.buildFingerprint}")
            appendLine("# Custom Per-Instance Identifiers")
            appendLine("clonevault.device_id=${clone.deviceId}")
            appendLine("clonevault.android_id=${clone.androidId}")
            appendLine("clonevault.bluetooth_mac=${clone.bluetoothMac}")
            appendLine("clonevault.wifi_mac=${clone.wifiMac}")
        }.trimEnd()
    }
}
