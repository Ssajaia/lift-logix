package com.liftlogix.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.liftlogix.data.AppDatabase
import com.liftlogix.data.entity.CalorieEntryEntity
import com.liftlogix.data.entity.PREntryEntity
import com.liftlogix.data.entity.StreakEntryEntity
import com.liftlogix.util.endOfDay
import com.liftlogix.util.startOfDay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class DayDetail(
    val calorieEntry: CalorieEntryEntity?,
    val streakEntry: StreakEntryEntity?,
    val prEntries: List<PREntryEntity>
)

class CalendarViewModel(app: Application) : AndroidViewModel(app) {

    private val calorieDao = AppDatabase.getInstance(app).calorieEntryDao()
    private val streakDao = AppDatabase.getInstance(app).streakEntryDao()
    private val prDao = AppDatabase.getInstance(app).prEntryDao()

    val allStreakEntries: StateFlow<List<StreakEntryEntity>> = streakDao.getAllEntries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCalorieEntries: StateFlow<List<CalorieEntryEntity>> = calorieDao.getAllEntries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allPrEntries: StateFlow<List<PREntryEntity>> = prDao.getAllEntries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    suspend fun getDayDetail(dayEpoch: Long): DayDetail {
        val start = startOfDay(dayEpoch)
        val end = endOfDay(dayEpoch)
        val calorie = calorieDao.getEntryForDay(start, end)
        val streak = streakDao.getEntryForDay(start, end)
        val prs = prDao.getEntriesForDay(start, end)
        return DayDetail(calorie, streak, prs)
    }
}
