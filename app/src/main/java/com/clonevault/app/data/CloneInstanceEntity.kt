package com.clonevault.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

object IsolationMode {
    const val SANDBOX_WEB = "SANDBOX_WEB"
    const val IN_APP_SPACE = "IN_APP_SPACE"
}

@Entity(tableName = "clone_instances")
data class CloneInstanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val spaceId: Long = 1L,
    val storageProfileKey: String,
    val displayName: String,
    val badgeNumber: Int = 1,
    val accentColorIndex: Int = 0,
    val sourcePackageName: String,
    val sourceAppName: String,
    val isolationMode: String = IsolationMode.SANDBOX_WEB,
    val sandboxUrl: String = "",
    val isPinLocked: Boolean = false,
    val pinHash: String = "",
    val pinSalt: String = "",
    val clearCookiesOnExit: Boolean = false,
    val blockThirdPartyCookies: Boolean = true,
    // Custom Device Identity & Hardware Identifiers
    val deviceId: String = DefaultDeviceConfig.DEVICE_ID,
    val buildId: String = DefaultDeviceConfig.BUILD_ID,
    val androidId: String = DefaultDeviceConfig.ANDROID_ID,
    val wifiMac: String = DefaultDeviceConfig.WIFI_MAC,
    val bluetoothMac: String = DefaultDeviceConfig.BLUETOOTH_MAC,
    val serialNumber: String = DefaultDeviceConfig.SERIAL,
    val buildPropertiesEnabled: Boolean = DefaultDeviceConfig.BUILD_PROPERTIES_ENABLED,
    val deviceModel: String = DefaultDeviceConfig.MODEL,
    val deviceBrand: String = DefaultDeviceConfig.BRAND,
    val deviceProduct: String = DefaultDeviceConfig.PRODUCT,
    val deviceName: String = DefaultDeviceConfig.DEVICE,
    val manufacturer: String = DefaultDeviceConfig.MANUFACTURER,
    val hardware: String = DefaultDeviceConfig.HARDWARE,
    val board: String = DefaultDeviceConfig.BOARD,
    val buildFingerprint: String = DefaultDeviceConfig.FINGERPRINT,
    val androidRelease: String = DefaultDeviceConfig.ANDROID_RELEASE,
    val createdAt: Long = System.currentTimeMillis(),
    val lastLaunchedAt: Long = 0L,
) {
    fun synthesizedUserAgent(): String {
        val cleanModel = deviceModel.ifBlank { DefaultDeviceConfig.MODEL }
        val cleanBuild = buildId.ifBlank { DefaultDeviceConfig.BUILD_ID }
        val cleanRelease = androidRelease.ifBlank { DefaultDeviceConfig.ANDROID_RELEASE }
        return "Mozilla/5.0 (Linux; Android $cleanRelease; $cleanModel Build/$cleanBuild) " +
            "AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36"
    }
}
