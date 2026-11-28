package com.clonevault.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [CloneSpaceEntity::class, CloneInstanceEntity::class],
    version = 3,
    exportSchema = false,
)
abstract class CloneVaultDatabase : RoomDatabase() {
    abstract fun cloneSpaceDao(): CloneSpaceDao
    abstract fun cloneInstanceDao(): CloneInstanceDao

    companion object {
        @Volatile
        private var instance: CloneVaultDatabase? = null

        fun getInstance(context: Context): CloneVaultDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    CloneVaultDatabase::class.java,
                    "clone_vault.db",
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
