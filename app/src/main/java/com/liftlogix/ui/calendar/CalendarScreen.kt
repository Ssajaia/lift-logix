package com.liftlogix.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.liftlogix.data.entity.CalorieEntryEntity
import com.liftlogix.data.entity.PREntryEntity
import com.liftlogix.data.entity.StreakEntryEntity
import com.liftlogix.util.startOfDay
import com.liftlogix.viewmodel.CalendarViewModel
import com.liftlogix.viewmodel.DayDetail
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(vm: CalendarViewModel = viewModel()) {
    val allStreakEntries by vm.allStreakEntries.collectAsState()
    val allCalorieEntries by vm.allCalorieEntries.collectAsState()
    val allPrEntries by vm.allPrEntries.collectAsState()

    val scope = rememberCoroutineScope()
    var selectedDayDetail by remember { mutableStateOf<DayDetail?>(null) }
    var selectedDayLabel by remember { mutableStateOf("") }

    val calendar = Calendar.getInstance()
    val year = calendar.get(Calendar.YEAR)
    val month = calendar.get(Calendar.MONTH)
    val daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)

    // Get first day of month (day of week: 1=Sun, 2=Mon...)
    calendar.set(year, month, 1)
    val firstDayOfWeek = calendar.get(Calendar.DAY_OF_WEEK) - 1 // 0-indexed, 0=Sun

    val monthFmt = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
    calendar.set(year, month, 1)
    val monthLabel = monthFmt.format(calendar.time)

    // Build lookup maps
    val streakMap = allStreakEntries.associateBy { startOfDay(it.date) }
    val calorieMap = allCalorieEntries.associateBy { startOfDay(it.date) }

    val dayLabels = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(monthLabel, style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            dayLabels.forEach { label ->
                Text(
                    label,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelSmall,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }

        Spacer(Modifier.height(4.dp))

        // Build cells: empty prefix + days
        val cells = buildList<Int?> {
            repeat(firstDayOfWeek) { add(null) }
            for (d in 1..daysInMonth) add(d)
        }

        LazyVerticalGrid(columns = GridCells.Fixed(7)) {
            items(cells) { day ->
                if (day == null) {
                    Box(modifier = Modifier.aspectRatio(1f))
                } else {
                    val cal2 = Calendar.getInstance()
                    cal2.set(year, month, day, 0, 0, 0)
                    cal2.set(Calendar.MILLISECOND, 0)
                    val dayStart = cal2.timeInMillis

                    val streak = streakMap[dayStart]
                    val calorie = calorieMap[dayStart]

                    DayCell(
                        day = day,
                        streak = streak,
                        calorie = calorie,
                        onClick = {
                            scope.launch {
                                selectedDayLabel = "$day $monthLabel"
                                selectedDayDetail = vm.getDayDetail(dayStart)
                            }
                        }
                    )
                }
            }
        }
    }

    selectedDayDetail?.let { detail ->
        DayDetailDialog(
            label = selectedDayLabel,
            detail = detail,
            onDismiss = { selectedDayDetail = null }
        )
    }
}

@Composable
fun DayCell(
    day: Int,
    streak: StreakEntryEntity?,
    calorie: CalorieEntryEntity?,
    onClick: () -> Unit
) {
    val bgColor = when {
        streak != null -> when (streak.mode) {
            "MAINTAIN" -> Color(0xFF4CAF50)
            "CUT"      -> Color(0xFFF44336)
            "BULK"     -> Color(0xFFFFEB3B)
            else       -> Color.LightGray
        }
        calorie != null -> when (calorie.mode) {
            "MAINTAIN" -> Color(0xFF4CAF50)
            "CUT"      -> Color(0xFFF44336)
            "BULK"     -> Color(0xFFFFEB3B)
            else       -> Color.LightGray
        }
        else -> Color.Transparent
    }

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .padding(2.dp)
            .background(bgColor, shape = MaterialTheme.shapes.small)
            .clickable { onClick() }
    ) {
        if (streak?.imagePath != null) {
            AsyncImage(
                model = File(streak.imagePath),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            // Dark overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x66000000), shape = MaterialTheme.shapes.small)
            )
        }
        Text(
            text = day.toString(),
            modifier = Modifier.padding(3.dp).align(Alignment.TopStart),
            style = MaterialTheme.typography.labelSmall,
            color = if (streak?.imagePath != null || bgColor != Color.Transparent) Color.Black else Color.Yellow
        )
    }
}

@Composable
fun DayDetailDialog(label: String, detail: DayDetail, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(label) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                detail.calorieEntry?.let {
                    Text("Calories: ${it.calories} kcal")
                    Text("Mode: ${it.mode}")
                } ?: Text("No calorie entry")

                if (detail.prEntries.isNotEmpty()) {
                    Text("PRs logged:", style = MaterialTheme.typography.titleSmall)
                    detail.prEntries.forEach { pr ->
                        Text("• ${pr.exerciseName}: ${pr.weight} kg × ${pr.reps}")
                    }
                }

                detail.streakEntry?.imagePath?.let { path ->
                    AsyncImage(
                        model = File(path),
                        contentDescription = null,
                        modifier = Modifier.fillMaxWidth().height(160.dp),
                        contentScale = ContentScale.Crop
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
