package com.example.focus

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity
data class Goal(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val crowned: Boolean = false
)

@Entity(
    foreignKeys = [ForeignKey(Goal::class, ["id"], ["goalId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("goalId")]
)
data class Level(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val goalId: Long,
    val number: Int,
    val name: String,
    val description: String,
    val completed: Boolean = false
)

@Entity(
    foreignKeys = [ForeignKey(Goal::class, ["id"], ["goalId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("goalId")]
)
data class DailyUpdate(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val goalId: Long,
    val text: String,
    val date: Long = System.currentTimeMillis(),
    val mood: Int = 2
)

/** Earned crowns live in their own table, so they stay even if the goal is deleted later. */
@Entity
data class Crown(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val goalTitle: String,
    val earnedAt: Long = System.currentTimeMillis()
)