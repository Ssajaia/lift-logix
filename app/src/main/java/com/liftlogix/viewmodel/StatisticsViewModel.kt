package com.liftlogix.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.liftlogix.data.AppDatabase
import com.liftlogix.data.entity.CalorieEntryEntity
import com.liftlogix.data.entity.PREntryEntity
import com.liftlogix.data.entity.UserProfileEntity
import kotlinx.coroutines.flow.*

class StatisticsViewModel(app: Application) : AndroidViewModel(app) {

    private val calorieDao = AppDatabase.getInstance(app).calorieEntryDao()
    private val prDao = AppDatabase.getInstance(app).prEntryDao()
    private val profileDao = AppDatabase.getInstance(app).userProfileDao()

    val allCalorieEntries: StateFlow<List<CalorieEntryEntity>> = calorieDao.getAllEntries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val exerciseNames: StateFlow<List<String>> = prDao.getAllExerciseNames()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val profile: StateFlow<UserProfileEntity?> = profileDao.getProfile()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun getEntriesForExercise(name: String): Flow<List<PREntryEntity>> =
        prDao.getEntriesForExercise(name)
}
