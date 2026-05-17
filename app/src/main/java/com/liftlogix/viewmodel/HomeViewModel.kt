package com.liftlogix.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.liftlogix.data.AppDatabase
import com.liftlogix.data.entity.StreakEntryEntity
import com.liftlogix.util.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class HomeViewModel(app: Application) : AndroidViewModel(app) {

    private val db = AppDatabase.getInstance(app)
    private val streakDao = db.streakEntryDao()
    private val calorieDao = db.calorieEntryDao()

    val todayCalorieEntry = calorieDao.getEntryForDayFlow(todayStart(), endOfDay(todayStart()))
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val todayStreakEntry: StateFlow<StreakEntryEntity?> = streakDao.getEntryForDayFlow(todayStart(), endOfDay(todayStart()))
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val streakCount: StateFlow<Int> = streakDao.getAllEntries()
        .map { entries ->
            if (entries.isEmpty()) return@map 0
            val days = entries.map { startOfDay(it.date) }.toSortedSet().reversed()
            var streak = 0
            var expected = startOfDay(System.currentTimeMillis())
            for (day in days) {
                if (day == expected) {
                    streak++
                    expected -= 86_400_000L
                } else if (day < expected) {
                    break
                }
            }
            streak
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun addStreak(mode: String, imageUri: Uri?) {
        viewModelScope.launch {
            val imagePath = imageUri?.let { saveImageToInternalStorage(getApplication(), it) }
            val now = System.currentTimeMillis()
            val start = todayStart()
            val end = endOfDay(start)
            val existing = streakDao.getEntryForDay(start, end)
            if (existing != null) {
                streakDao.update(existing.copy(imagePath = imagePath ?: existing.imagePath, mode = mode))
            } else {
                streakDao.insert(StreakEntryEntity(date = now, imagePath = imagePath, mode = mode))
            }
        }
    }
}