package com.liftlogix.ui.calories

import android.graphics.Color
import android.widget.LinearLayout
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.data.*
import com.liftlogix.data.entity.CalorieEntryEntity
import com.liftlogix.util.*
import com.liftlogix.viewmodel.CalorieViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalorieScreen(vm: CalorieViewModel = viewModel()) {
    val profile by vm.profile.collectAsState()
    val allEntries by vm.allCalorieEntries.collectAsState()
    val todayEntry by vm.todayEntry.collectAsState()

    var calories by remember { mutableStateOf("") }
    var selectedMode by remember { mutableStateOf("MAINTAIN") }
    var heightInput by remember { mutableStateOf("") }
    var weightInput by remember { mutableStateOf("") }

    LaunchedEffect(profile) {
        profile?.let {
            if (heightInput.isEmpty()) heightInput = it.heightCm.toInt().toString()
            if (weightInput.isEmpty()) weightInput = it.weightKg.toInt().toString()
        }
    }

    LaunchedEffect(todayEntry) {
        todayEntry?.let {
            calories = it.calories.toString()
            selectedMode = it.mode
        }
    }

    val heightCm = heightInput.toFloatOrNull() ?: (profile?.heightCm ?: 175f)
    val weightKg = weightInput.toFloatOrNull() ?: (profile?.weightKg ?: 75f)
    val bmi = calculateBmi(weightKg, heightCm)
    val maintenance = calculateMaintenance(weightKg, heightCm)
    val cut = calculateCut(maintenance)
    val bulk = calculateBulk(maintenance)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Calorie Tracking", style = MaterialTheme.typography.headlineMedium)

        // Body metrics
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Body Metrics", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = heightInput,
                        onValueChange = { heightInput = it },
                        label = { Text("Height (cm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = weightInput,
                        onValueChange = { weightInput = it },
                        label = { Text("Weight (kg)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
                Button(onClick = {
                    val h = heightInput.toFloatOrNull() ?: return@Button
                    val w = weightInput.toFloatOrNull() ?: return@Button
                    vm.saveProfile(h, w)
                }) { Text("Save Metrics") }
            }
        }

        // BMI & calorie targets
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("BMI: %.1f (${bmiCategory(bmi)})".format(bmi), style = MaterialTheme.typography.titleMedium)
                Text("Maintenance: $maintenance kcal")
                Text("Cut: $cut kcal")
                Text("Bulk: $bulk kcal")
            }
        }

        // Daily log
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Today's Log", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = calories,
                    onValueChange = { calories = it },
                    label = { Text("Calories") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Mode")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("CUT", "MAINTAIN", "BULK").forEach { mode ->
                        FilterChip(
                            selected = selectedMode == mode,
                            onClick = { selectedMode = mode },
                            label = { Text(mode) }
                        )
                    }
                }
                Button(
                    onClick = {
                        val c = calories.toIntOrNull() ?: return@Button
                        vm.saveCalorieEntry(c, selectedMode)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Save") }
            }
        }

        // Line chart
        if (allEntries.isNotEmpty()) {
            Text("Calorie History", style = MaterialTheme.typography.titleMedium)
            CalorieLineChart(entries = allEntries)
        }
    }
}

@Composable
fun CalorieLineChart(entries: List<CalorieEntryEntity>) {
    val sorted = entries.sortedBy { it.date }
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
            val dataPoints = sorted.mapIndexed { i, e ->
                Entry(i.toFloat(), e.calories.toFloat())
            }
            val dataSet = LineDataSet(dataPoints, "Calories").apply {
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
