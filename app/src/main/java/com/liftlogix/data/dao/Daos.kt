package com.liftlogix.data.dao

import androidx.room.*
import com.liftlogix.data.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun getProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun getProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: UserProfileEntity)
}

@Dao
interface PREntryDao {
    @Query("SELECT * FROM pr_entries ORDER BY date DESC")
    fun getAllEntries(): Flow<List<PREntryEntity>>

    @Query("SELECT * FROM pr_entries WHERE date >= :startOfDay AND date < :endOfDay")
    suspend fun getEntriesForDay(startOfDay: Long, endOfDay: Long): List<PREntryEntity>

    @Insert
    suspend fun insert(entry: PREntryEntity)

    @Update
    suspend fun update(entry: PREntryEntity)

    @Delete
    suspend fun delete(entry: PREntryEntity)

    @Query("SELECT DISTINCT exerciseName FROM pr_entries ORDER BY exerciseName ASC")
    fun getAllExerciseNames(): Flow<List<String>>

    @Query("SELECT * FROM pr_entries WHERE exerciseName = :name ORDER BY date ASC")
    fun getEntriesForExercise(name: String): Flow<List<PREntryEntity>>
}

@Dao
interface CalorieEntryDao {
    @Query("SELECT * FROM calorie_entries ORDER BY date DESC")
    fun getAllEntries(): Flow<List<CalorieEntryEntity>>

    @Query("SELECT * FROM calorie_entries WHERE date >= :startOfDay AND date < :endOfDay LIMIT 1")
    suspend fun getEntryForDay(startOfDay: Long, endOfDay: Long): CalorieEntryEntity?

    @Query("SELECT * FROM calorie_entries WHERE date >= :startOfDay AND date < :endOfDay LIMIT 1")
    fun getEntryForDayFlow(startOfDay: Long, endOfDay: Long): Flow<CalorieEntryEntity?>

    @Insert
    suspend fun insert(entry: CalorieEntryEntity)

    @Update
    suspend fun update(entry: CalorieEntryEntity)

    @Query("SELECT * FROM calorie_entries WHERE date >= :from ORDER BY date ASC")
    suspend fun getEntriesFrom(from: Long): List<CalorieEntryEntity>
}

@Dao
interface StreakEntryDao {
    @Query("SELECT * FROM streak_entries ORDER BY date DESC")
    fun getAllEntries(): Flow<List<StreakEntryEntity>>

    @Query("SELECT * FROM streak_entries WHERE date >= :startOfDay AND date < :endOfDay LIMIT 1")
    suspend fun getEntryForDay(startOfDay: Long, endOfDay: Long): StreakEntryEntity?

    @Query("SELECT * FROM streak_entries WHERE date >= :startOfDay AND date < :endOfDay LIMIT 1")
    fun getEntryForDayFlow(startOfDay: Long, endOfDay: Long): Flow<StreakEntryEntity?>

    @Insert
    suspend fun insert(entry: StreakEntryEntity)

    @Update
    suspend fun update(entry: StreakEntryEntity)

    @Query("SELECT date FROM streak_entries ORDER BY date DESC")
    suspend fun getAllDates(): List<Long>
}
