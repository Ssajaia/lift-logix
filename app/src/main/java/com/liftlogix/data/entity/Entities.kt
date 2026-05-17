package com.liftlogix.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val heightCm: Float,
    val weightKg: Float
)

@Entity(tableName = "pr_entries")
data class PREntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val exerciseName: String,
    val weight: Float,
    val reps: Int,
    val date: Long,
    val imagePath: String?
)

@Entity(tableName = "calorie_entries")
data class CalorieEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val calories: Int,
    val date: Long,
    val mode: String
)

@Entity(tableName = "streak_entries")
data class StreakEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: Long,
    val imagePath: String?,
    val mode: String
)
