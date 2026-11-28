package com.clonevault.app

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.clonevault.app.data.CloneInstanceDao
import com.clonevault.app.data.CloneSpaceDao
import com.clonevault.app.data.CloneSpaceEntity
import com.clonevault.app.data.CloneVaultDatabase
import com.clonevault.app.data.DefaultDeviceConfig
import com.clonevault.app.data.DeviceIdentityTools
import com.clonevault.app.data.IsolationMode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CloneVaultDatabaseTest {

    private lateinit var database: CloneVaultDatabase
    private lateinit var dao: CloneInstanceDao
    private lateinit var spaceDao: CloneSpaceDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, CloneVaultDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = database.cloneInstanceDao()
        spaceDao = database.cloneSpaceDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertAndObserveClone_persistsAllDefaultConfigFields() = runTest {
        val draft = DeviceIdentityTools.createDraftClone(
            sourceAppName = "Space",
            sourcePackageName = "com.clonevault.app.space",
            badgeNumber = 2,
            isolationMode = IsolationMode.SANDBOX_WEB,
            sandboxUrl = "https://web.telegram.org",
        )

        val insertedId = dao.insertClone(draft)
        val loaded = dao.getCloneById(insertedId)

        assertNotNull(loaded)
        assertEquals(DefaultDeviceConfig.DEVICE_ID, loaded!!.deviceId)
        assertEquals(DefaultDeviceConfig.ANDROID_ID, loaded.androidId)
        assertEquals(DefaultDeviceConfig.BLUETOOTH_MAC, loaded.bluetoothMac)
        assertEquals(DefaultDeviceConfig.WIFI_MAC, loaded.wifiMac)
        assertEquals(DefaultDeviceConfig.SERIAL, loaded.serialNumber)
        assertTrue(loaded.buildPropertiesEnabled)
        assertEquals(DefaultDeviceConfig.BRAND, loaded.deviceBrand)
        assertEquals(DefaultDeviceConfig.MODEL, loaded.deviceModel)
        assertEquals(DefaultDeviceConfig.PRODUCT, loaded.deviceProduct)
        assertEquals(DefaultDeviceConfig.DEVICE, loaded.deviceName)

        val all = dao.observeAllClones().first()
        assertEquals(1, all.size)
        assertEquals(insertedId, all.first().id)
    }

    @Test
    fun updateCloneAndLaunchTimestamp_reflectsCustomIdentityChanges() = runTest {
        val draft = DeviceIdentityTools.createDraftClone(
            sourceAppName = "Work Mail",
            sourcePackageName = "com.google.android.gm",
            badgeNumber = 1,
            isolationMode = IsolationMode.SANDBOX_WEB,
            sandboxUrl = "https://mail.google.com",
        )
        val id = dao.insertClone(draft)
        val stored = dao.getCloneById(id)!!

        val updated = stored.copy(
            displayName = "Space 2 Custom",
            deviceId = "359876543210123",
            androidId = "abcdef1234567890",
            bluetoothMac = "aa:bb:cc:dd:ee:02",
            wifiMac = "aa:bb:cc:dd:ee:01",
            serialNumber = "11223344556677889900",
            buildPropertiesEnabled = false,
            deviceBrand = "google",
            deviceModel = "Pixel 9 Pro",
            deviceProduct = "komodo",
            deviceName = "komodo",
        )
        dao.updateClone(updated)
        dao.updateLastLaunched(id, 1795858000000L)

        val reloaded = dao.getCloneById(id)!!
        assertEquals("Space 2 Custom", reloaded.displayName)
        assertEquals("359876543210123", reloaded.deviceId)
        assertEquals("abcdef1234567890", reloaded.androidId)
        assertEquals("aa:bb:cc:dd:ee:02", reloaded.bluetoothMac)
        assertEquals("aa:bb:cc:dd:ee:01", reloaded.wifiMac)
        assertEquals("11223344556677889900", reloaded.serialNumber)
        assertEquals(false, reloaded.buildPropertiesEnabled)
        assertEquals("google", reloaded.deviceBrand)
        assertEquals("Pixel 9 Pro", reloaded.deviceModel)
        assertEquals(1795858000000L, reloaded.lastLaunchedAt)
    }

    @Test
    fun countAndDeleteClones_keepsSourceCountsAccurate() = runTest {
        val first = DeviceIdentityTools.createDraftClone(
            sourceAppName = "WhatsApp",
            sourcePackageName = "com.whatsapp",
            badgeNumber = 1,
            isolationMode = IsolationMode.SANDBOX_WEB,
            sandboxUrl = "https://web.whatsapp.com",
        )
        val second = DeviceIdentityTools.createDraftClone(
            sourceAppName = "WhatsApp",
            sourcePackageName = "com.whatsapp",
            badgeNumber = 2,
            isolationMode = IsolationMode.SANDBOX_WEB,
            sandboxUrl = "https://web.whatsapp.com",
        )

        val id1 = dao.insertClone(first)
        dao.insertClone(second)
        assertEquals(2, dao.countClonesForSource("com.whatsapp"))

        dao.deleteCloneById(id1)
        assertEquals(1, dao.countClonesForSource("com.whatsapp"))
        assertNull(dao.getCloneById(id1))
    }

    @Test
    fun inAppSpaces_isolateClonesPerSpaceAndCascadeCleanup() = runTest {
        val space1Id = spaceDao.insertSpace(
            CloneSpaceEntity(spaceNumber = 1, name = "Space 1", storageProfileKey = "cv_space_1")
        )
        val space2Id = spaceDao.insertSpace(
            CloneSpaceEntity(spaceNumber = 2, name = "Space 2", storageProfileKey = "cv_space_2")
        )

        assertEquals(2, spaceDao.countSpaces())
        assertEquals(2, spaceDao.maxSpaceNumber())

        val cloneInSpace1 = DeviceIdentityTools.createDraftClone(
            sourceAppName = "Telegram",
            sourcePackageName = "org.telegram.messenger",
            badgeNumber = 1,
            isolationMode = IsolationMode.SANDBOX_WEB,
            sandboxUrl = "https://web.telegram.org",
        ).copy(spaceId = space1Id)
        val cloneInSpace2 = DeviceIdentityTools.createDraftClone(
            sourceAppName = "Discord",
            sourcePackageName = "com.discord",
            badgeNumber = 1,
            isolationMode = IsolationMode.IN_APP_SPACE,
            sandboxUrl = "",
        ).copy(spaceId = space2Id)

        dao.insertClone(cloneInSpace1)
        dao.insertClone(cloneInSpace2)

        val space1Clones = dao.observeClonesInSpace(space1Id).first()
        val space2Clones = dao.observeClonesInSpace(space2Id).first()
        assertEquals(1, space1Clones.size)
        assertEquals("Telegram", space1Clones.first().sourceAppName)
        assertEquals(1, space2Clones.size)
        assertEquals("Discord", space2Clones.first().sourceAppName)

        dao.deleteClonesInSpace(space2Id)
        spaceDao.deleteSpaceById(space2Id)
        assertEquals(0, dao.getClonesInSpace(space2Id).size)
        assertEquals(1, spaceDao.observeAllSpaces().first().size)
    }
}
