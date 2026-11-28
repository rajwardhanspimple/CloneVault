package com.clonevault.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class CloneVaultRepository(
    private val dao: CloneInstanceDao,
) {
    val allClones: Flow<List<CloneInstanceEntity>> = dao.observeAllClones()

    suspend fun getCloneById(id: Long): CloneInstanceEntity? = dao.getCloneById(id)

    suspend fun nextBadgeNumber(sourcePackageName: String): Int {
        return dao.countClonesForSource(sourcePackageName) + 1
    }

    suspend fun saveClone(clone: CloneInstanceEntity): Long {
        return if (clone.id == 0L) {
            dao.insertClone(clone)
        } else {
            dao.updateClone(clone)
            clone.id
        }
    }

    suspend fun markLaunched(id: Long) {
        dao.updateLastLaunched(id, System.currentTimeMillis())
    }

    suspend fun wipeCloneData(clone: CloneInstanceEntity): Boolean {
        return withContext(Dispatchers.Main.immediate) {
            SandboxStorageManager.wipeCloneStorage(clone.storageProfileKey)
        }
    }

    suspend fun deleteClone(clone: CloneInstanceEntity) {
        withContext(Dispatchers.Main.immediate) {
            SandboxStorageManager.wipeCloneStorage(clone.storageProfileKey)
        }
        dao.deleteCloneById(clone.id)
    }
}
