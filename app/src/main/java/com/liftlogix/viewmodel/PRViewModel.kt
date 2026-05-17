package com.liftlogix.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.liftlogix.data.AppDatabase
import com.liftlogix.data.entity.PREntryEntity
import com.liftlogix.util.saveImageToInternalStorage
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class PRViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = AppDatabase.getInstance(app).prEntryDao()

    val allEntries: StateFlow<List<PREntryEntity>> = dao.getAllEntries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Group entries by exercise; PR = highest weight per exercise
    val prByExercise: StateFlow<Map<String, PREntryEntity>> = allEntries.map { entries ->
        entries.groupBy { it.exerciseName }
            .mapValues { (_, list) -> list.maxByOrNull { it.weight }!! }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val exerciseNames: StateFlow<List<String>> = dao.getAllExerciseNames()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun getEntriesForExercise(name: String): Flow<List<PREntryEntity>> =
        dao.getEntriesForExercise(name)

    fun addEntry(exerciseName: String, weight: Float, reps: Int, imageUri: Uri?) {
        viewModelScope.launch {
            val imagePath = imageUri?.let { saveImageToInternalStorage(getApplication(), it) }
            dao.insert(
                PREntryEntity(
                    exerciseName = exerciseName.trim(),
                    weight = weight,
                    reps = reps,
                    date = System.currentTimeMillis(),
                    imagePath = imagePath
                )
            )
        }
    }

    fun deleteEntry(entry: PREntryEntity) {
        viewModelScope.launch { dao.delete(entry) }
    }

    fun updateEntry(entry: PREntryEntity) {
        viewModelScope.launch { dao.update(entry) }
    }
}
