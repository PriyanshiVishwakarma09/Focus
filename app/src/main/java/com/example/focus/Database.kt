package com.example.focus

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    @Query("SELECT * FROM Goal ORDER BY id DESC")
    fun goals(): Flow<List<Goal>>

    @Insert
    suspend fun insertGoal(g: Goal): Long

    @Update
    suspend fun updateGoal(g: Goal)

    @Delete
    suspend fun deleteGoal(g: Goal)

    @Query("SELECT * FROM Level WHERE goalId = :goalId ORDER BY number")
    fun levels(goalId: Long): Flow<List<Level>>

    @Insert
    suspend fun insertLevels(l: List<Level>)

    @Insert
    suspend fun insertLevel(l: Level)

    @Update
    suspend fun updateLevel(l: Level)

    @Delete
    suspend fun deleteLevel(l: Level)

    @Query("SELECT * FROM DailyUpdate WHERE goalId = :goalId ORDER BY date DESC")
    fun updates(goalId: Long): Flow<List<DailyUpdate>>

    @Insert
    suspend fun insertUpdate(u: DailyUpdate)

    @Delete
    suspend fun deleteUpdate(u: DailyUpdate)

    @Query("SELECT COUNT(*) FROM DailyUpdate WHERE date >= :since")
    suspend fun updatesSince(since: Long): Int

    @Query("SELECT * FROM Crown ORDER BY earnedAt DESC")
    fun crowns(): Flow<List<Crown>>

    @Insert
    suspend fun insertCrown(c: Crown)
}

@Database(
    entities = [Goal::class, Level::class, DailyUpdate::class, Crown::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): AppDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun get(context: Context): AppDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "focus.db"
            )
                .fallbackToDestructiveMigration()
                .build()
                .also { INSTANCE = it }
        }
    }
}