package com.example.focus

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    @Query("SELECT * FROM Goal ORDER BY id DESC") fun goals(): Flow<List<Goal>>
    @Insert suspend fun insertGoal(g: Goal): Long
    @Delete suspend fun deleteGoal(g: Goal)

    @Query("SELECT * FROM Level WHERE goalId = :goalId ORDER BY number") fun levels(goalId: Long): Flow<List<Level>>
    @Insert suspend fun insertLevels(l: List<Level>)
    @Insert suspend fun insertLevel(l: Level)
    @Update suspend fun updateLevel(l: Level)
    @Delete suspend fun deleteLevel(l: Level)

    @Query("SELECT * FROM DailyUpdate WHERE goalId = :goalId ORDER BY date DESC") fun updates(goalId: Long): Flow<List<DailyUpdate>>
    @Insert suspend fun insertUpdate(u: DailyUpdate)
    @Delete suspend fun deleteUpdate(u: DailyUpdate)
}

@Database(entities = [Goal::class, Level::class, DailyUpdate::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): AppDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null
        fun get(context: Context): AppDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "levelup.db")
                .build().also { INSTANCE = it }
        }
    }
}