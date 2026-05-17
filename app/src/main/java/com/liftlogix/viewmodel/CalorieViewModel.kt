package com.liftlogix.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.liftlogix.data.AppDatabase
import com.liftlogix.data.entity.CalorieEntryEntity
import com.liftlogix.data.entity.UserProfileEntity
import com.liftlogix.util.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class CalorieViewModel(app: Application) : AndroidViewModel(app) {

    private val calorieDao = AppDatabase.getInstance(app).calorieEntryDao()
    private val profileDao = AppDatabase.getInstance(app).userProfileDao()

    val profile: StateFlow<UserProfileEntity?> = profileDao.getProfile()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allCalorieEntries: StateFlow<List<CalorieEntryEntity>> = calorieDao.getAllEntries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayEntry: StateFlow<CalorieEntryEntity?> =
        calorieDao.getEntryForDayFlow(todayStart(), endOfDay(todayStart()))
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun saveCalorieEntry(calories: Int, mode: String) {
        viewModelScope.launch {
            val start = todayStart()
            val end = endOfDay(start)
            val existing = calorieDao.getEntryForDay(start, end)
            if (existing != null) {
                calorieDao.update(existing.copy(calories = calories, mode = mode))
            } else {
                calorieDao.insert(CalorieEntryEntity(calories = calories, date = System.currentTimeMillis(), mode = mode))
            }
        }
    }

    fun saveProfile(heightCm: Float, weightKg: Float) {
        viewModelScope.launch {
            profileDao.upsert(UserProfileEntity(id = 1, heightCm = heightCm, weightKg = weightKg))
        }
    }
}
