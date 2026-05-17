package com.liftlogix.ui.statistics

import android.graphics.Color
import android.widget.LinearLayout
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.data.*
import com.liftlogix.data.entity.CalorieEntryEntity
import com.liftlogix.data.entity.PREntryEntity
import com.liftlogix.util.*
import com.liftlogix.viewmodel.StatisticsViewModel
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(vm: StatisticsViewModel = viewModel()) {
    val allCalories by vm.allCalorieEntries.collectAsState()
    val exerciseNames by vm.exerciseNames.collectAsState()
    val profile by vm.profile.collectAsState()

    var selectedExercise by remember { mutableStateOf<String?>(null) }
    var exerciseEntries by remember { mutableStateOf<List<PREntryEntity>>(emptyList()) }

    LaunchedEffect(exerciseNames) {
        if (selectedExercise == null && exerciseNames.isNotEmpty()) {
            selectedExercise = exerciseNames.first()
        }
    }

    LaunchedEffect(selectedExercise) {
        selectedExercise?.let { name ->
            vm.getEntriesForExercise(name).collect { entries ->
                exerciseEntries = entries
            }
        }
    }

    // Calorie stats
    val now = System.currentTimeMillis()
    val weekAgo = now - TimeUnit.DAYS.toMillis(7)
    val monthAgo = now - TimeUnit.DAYS.toMillis(30)

    val weeklyEntries = allCalories.filter { it.date >= weekAgo }
    val monthlyEntries = allCalories.filter { it.date >= monthAgo }

    val weeklyAvg = if (weeklyEntries.isEmpty()) 0 else weeklyEntries.sumOf { it.calories } / weeklyEntries.size
    val monthlyAvg = if (monthlyEntries.isEmpty()) 0 else monthlyEntries.sumOf { it.calories } / monthlyEntries.size

    val heightCm = profile?.heightCm ?: 175f
    val weightKg = profile?.weightKg ?: 75f
    val bmi = calculateBmi(weightKg, heightCm)
    val maintenance = calculateMaintenance(weightKg, heightCm)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Statistics", style = MaterialTheme.typography.headlineMedium)

        // Calorie stats
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Calories", style = MaterialTheme.typography.titleMedium)
                Text("Weekly average: $weeklyAvg kcal")
                Text("Monthly average: $monthlyAvg kcal")
            }
        }

        if (allCalories.isNotEmpty()) {
            Text("Calorie History", style = MaterialTheme.typography.titleSmall)
            SimpleLineChart(
                points = allCalories.sortedBy { it.date }.mapIndexed { i, e -> Pair(i.toFloat(), e.calories.toFloat()) },
                label = "Calories"
            )
        }

        // BMI / weight
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Body Status", style = MaterialTheme.typography.titleMedium)
                Text("BMI: %.1f (${bmiCategory(bmi)})".format(bmi))
                Text("Maintenance: $maintenance kcal")
                Text("Cut target: ${calculateCut(maintenance)} kcal")
                Text("Bulk target: ${calculateBulk(maintenance)} kcal")
            }
        }

        // PR Progress
        Text("PR Progression", style = MaterialTheme.typography.titleMedium)

        if (exerciseNames.isNotEmpty()) {
            var expanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = selectedExercise ?: "",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Exercise") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    exerciseNames.forEach { name ->
                        DropdownMenuItem(
                            text = { Text(name) },
                            onClick = {
                                selectedExercise = name
                                expanded = false
                            }
                        )
                    }
                }
            }

            if (exerciseEntries.size >= 2) {
                SimpleLineChart(
                    points = exerciseEntries.sortedBy { it.date }.mapIndexed { i, e ->
                        Pair(i.toFloat(), e.weight)
                    },
                    label = "Weight (kg)"
                )
            } else if (exerciseEntries.size == 1) {
                Text("Only 1 entry — need more data for chart.")
            }
        } else {
            Text("No PR entries yet.")
        }
    }
}

@Composable
fun SimpleLineChart(points: List<Pair<Float, Float>>, label: String) {
    AndroidView(
        factory = { context ->
            LineChart(context).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    600
                )
                description.isEnabled = false
                setTouchEnabled(false)
                isDragEnabled = false
                setScaleEnabled(false)
            }
        },
        update = { chart ->
            val entries = points.map { (x, y) -> Entry(x, y) }
            val dataSet = LineDataSet(entries, label).apply {
                color = Color.BLUE
                setCircleColor(Color.BLUE)
                setDrawValues(false)
            }
            chart.data = LineData(dataSet)
            chart.invalidate()
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
    )
}
