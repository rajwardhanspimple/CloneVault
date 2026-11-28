package com.clonevault.app.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class CloneVaultRepository(
    private val spaceDao: CloneSpaceDao,
    private val cloneDao: CloneInstanceDao,
    private val appContext: Context? = null,
) {
    val allSpaces: Flow<List<CloneSpaceEntity>> = spaceDao.observeAllSpaces()
    val allClones: Flow<List<CloneInstanceEntity>> = cloneDao.observeAllClones()

    suspend fun ensureDefaultSpace(): Long {
        if (spaceDao.countSpaces() == 0) {
            val space1 = CloneSpaceEntity(
                name = "Space 1",
                spaceNumber = 1,
                storageProfileKey = DeviceIdentityTools.generateProfileKey(),
                accentColorIndex = 0,
            )
            val id = spaceDao.insertSpace(space1)
            appContext?.let { SandboxStorageManager.ensureIsolatedSpaceDirectory(it, space1.storageProfileKey) }
            return id
        }
        return 1L
    }

    suspend fun createNewSpace(): CloneSpaceEntity {
        val nextNum = spaceDao.maxSpaceNumber() + 1
        val newSpace = CloneSpaceEntity(
            name = "Space $nextNum",
            spaceNumber = nextNum,
            storageProfileKey = DeviceIdentityTools.generateProfileKey(),
            accentColorIndex = (nextNum - 1) % 8,
        )
        val id = spaceDao.insertSpace(newSpace)
        appContext?.let { SandboxStorageManager.ensureIsolatedSpaceDirectory(it, newSpace.storageProfileKey) }
        return newSpace.copy(id = id)
    }

    suspend fun updateSpace(space: CloneSpaceEntity) {
        spaceDao.updateSpace(space)
    }

    suspend fun wipeSpaceData(space: CloneSpaceEntity) {
        val clonesInSpace = cloneDao.getClonesInSpace(space.id)
        withContext(Dispatchers.Main.immediate) {
            SandboxStorageManager.wipeCloneStorage(space.storageProfileKey, appContext)
            clonesInSpace.forEach { clone ->
                SandboxStorageManager.wipeCloneStorage(clone.storageProfileKey, appContext)
            }
        }
    }

    suspend fun deleteSpace(space: CloneSpaceEntity) {
        wipeSpaceData(space)
        cloneDao.deleteClonesInSpace(space.id)
        spaceDao.deleteSpaceById(space.id)
    }

    suspend fun getCloneById(id: Long): CloneInstanceEntity? = cloneDao.getCloneById(id)

    suspend fun nextBadgeNumber(sourcePackageName: String): Int {
        return cloneDao.countClonesForSource(sourcePackageName) + 1
    }

    suspend fun saveClone(clone: CloneInstanceEntity): Long {
        appContext?.let { SandboxStorageManager.ensureIsolatedSpaceDirectory(it, clone.storageProfileKey) }
        return if (clone.id == 0L) {
            cloneDao.insertClone(clone)
        } else {
            cloneDao.updateClone(clone)
            clone.id
        }
    }

    suspend fun markLaunched(id: Long) {
        cloneDao.updateLastLaunched(id, System.currentTimeMillis())
    }

    suspend fun wipeCloneData(clone: CloneInstanceEntity): Boolean {
        return withContext(Dispatchers.Main.immediate) {
            SandboxStorageManager.wipeCloneStorage(clone.storageProfileKey, appContext)
        }
    }

    suspend fun deleteClone(clone: CloneInstanceEntity) {
        withContext(Dispatchers.Main.immediate) {
            SandboxStorageManager.wipeCloneStorage(clone.storageProfileKey, appContext)
        }
        cloneDao.deleteCloneById(clone.id)
    }
}
