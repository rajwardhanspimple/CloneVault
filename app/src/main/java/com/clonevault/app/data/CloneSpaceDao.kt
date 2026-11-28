package com.clonevault.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CloneSpaceDao {
    @Query("SELECT * FROM clone_spaces ORDER BY spaceNumber ASC, createdAt ASC")
    fun observeAllSpaces(): Flow<List<CloneSpaceEntity>>

    @Query("SELECT * FROM clone_spaces WHERE id = :id LIMIT 1")
    suspend fun getSpaceById(id: Long): CloneSpaceEntity?

    @Query("SELECT COUNT(*) FROM clone_spaces")
    suspend fun countSpaces(): Int

    @Query("SELECT COALESCE(MAX(spaceNumber), 0) FROM clone_spaces")
    suspend fun maxSpaceNumber(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSpace(space: CloneSpaceEntity): Long

    @Update
    suspend fun updateSpace(space: CloneSpaceEntity)

    @Query("DELETE FROM clone_spaces WHERE id = :id")
    suspend fun deleteSpaceById(id: Long)
}
