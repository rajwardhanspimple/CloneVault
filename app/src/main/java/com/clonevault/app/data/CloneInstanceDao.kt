package com.clonevault.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CloneInstanceDao {
    @Query("SELECT * FROM clone_instances ORDER BY lastLaunchedAt DESC, createdAt DESC")
    fun observeAllClones(): Flow<List<CloneInstanceEntity>>

    @Query("SELECT * FROM clone_instances WHERE spaceId = :spaceId ORDER BY lastLaunchedAt DESC, createdAt DESC")
    fun observeClonesInSpace(spaceId: Long): Flow<List<CloneInstanceEntity>>

    @Query("SELECT * FROM clone_instances WHERE spaceId = :spaceId")
    suspend fun getClonesInSpace(spaceId: Long): List<CloneInstanceEntity>

    @Query("SELECT * FROM clone_instances WHERE id = :id LIMIT 1")
    suspend fun getCloneById(id: Long): CloneInstanceEntity?

    @Query("SELECT COUNT(*) FROM clone_instances WHERE sourcePackageName = :packageName")
    suspend fun countClonesForSource(packageName: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClone(clone: CloneInstanceEntity): Long

    @Update
    suspend fun updateClone(clone: CloneInstanceEntity)

    @Query("UPDATE clone_instances SET lastLaunchedAt = :timestamp WHERE id = :id")
    suspend fun updateLastLaunched(id: Long, timestamp: Long)

    @Query("DELETE FROM clone_instances WHERE id = :id")
    suspend fun deleteCloneById(id: Long)

    @Query("DELETE FROM clone_instances WHERE spaceId = :spaceId")
    suspend fun deleteClonesInSpace(spaceId: Long)
}
