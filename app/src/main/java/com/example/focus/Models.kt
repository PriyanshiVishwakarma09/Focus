package com.example.focus

import androidx.room.*

@Entity
data class Goal(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String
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
    val date: Long = System.currentTimeMillis()
)