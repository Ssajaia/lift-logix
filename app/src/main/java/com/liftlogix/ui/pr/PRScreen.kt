package com.liftlogix.ui.pr

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.liftlogix.data.entity.PREntryEntity
import com.liftlogix.viewmodel.PRViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PRScreen(vm: PRViewModel = viewModel()) {
    val prByExercise by vm.prByExercise.collectAsState()
    val allEntries by vm.allEntries.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var quickAddTarget by remember { mutableStateOf<Pair<String, PREntryEntity?>?>(null) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("PR Tracking") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Filled.Add, contentDescription = "Add Exercise")
            }
        }
    ) { padding ->
        val groupedEntries = allEntries.groupBy { it.exerciseName }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            groupedEntries.forEach { (exerciseName, entries) ->
                val pr = prByExercise[exerciseName]
                item(key = exerciseName) {
                    ExerciseCard(
                        exerciseName = exerciseName,
                        pr = pr,
                        entries = entries,
                        onDelete = { vm.deleteEntry(it) },
                        onQuickAdd = {
                            quickAddTarget = Pair(exerciseName, pr)
                        }
                    )
                }
            }
            item { Spacer(Modifier.height(80.dp)) }
        }
    }

    if (showAddDialog) {
        AddPRDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { name, weight, reps, uri ->
                vm.addEntry(name, weight, reps, uri)
                showAddDialog = false
            }
        )
    }

    quickAddTarget?.let { (exerciseName, lastPr) ->
        QuickAddBottomSheet(
            exerciseName = exerciseName,
            lastWeight = lastPr?.weight,
            lastReps = lastPr?.reps,
            onDismiss = { quickAddTarget = null },
            onConfirm = { weight, reps, uri ->
                vm.addEntry(exerciseName, weight, reps, uri)
                quickAddTarget = null
            }
        )
    }
}

@Composable
fun ExerciseCard(
    exerciseName: String,
    pr: PREntryEntity?,
    entries: List<PREntryEntity>,
    onDelete: (PREntryEntity) -> Unit,
    onQuickAdd: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val fmt = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    val prId = pr?.id

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(exerciseName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    pr?.let {
                        Text(
                            "PR: ${it.weight} kg × ${it.reps} reps",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(fmt.format(Date(it.date)), style = MaterialTheme.typography.bodySmall)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onQuickAdd) {
                        Icon(
                            Icons.Filled.Add,
                            contentDescription = "Add new set",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Icon(
                        if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = null
                    )
                }
            }

            if (expanded) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                entries.sortedByDescending { it.date }.forEach { entry ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            if (entry.id == prId) {
                                Icon(
                                    Icons.Filled.EmojiEvents,
                                    contentDescription = "PR",
                                    tint = Color(0xFFFFB300),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                            }
                            Column {
                                Text(
                                    "${entry.weight} kg × ${entry.reps} reps",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (entry.id == prId) FontWeight.Bold else FontWeight.Normal
                                )
                                Text(fmt.format(Date(entry.date)), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (entry.imagePath != null) {
                                AsyncImage(
                                    model = File(entry.imagePath),
                                    contentDescription = null,
                                    modifier = Modifier.size(48.dp),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(Modifier.width(8.dp))
                            }
                            IconButton(onClick = { onDelete(entry) }) {
                                Icon(
                                    Icons.Filled.Delete,
                                    contentDescription = "Delete",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickAddBottomSheet(
    exerciseName: String,
    lastWeight: Float?,
    lastReps: Int?,
    onDismiss: () -> Unit,
    onConfirm: (Float, Int, Uri?) -> Unit
) {
    var weight by remember { mutableStateOf(lastWeight?.toString() ?: "") }
    var reps by remember { mutableStateOf(lastReps?.toString() ?: "") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        imageUri = uri
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                exerciseName,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            if (lastWeight != null) {
                Text(
                    "Last: $lastWeight kg × $lastReps reps",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = weight,
                    onValueChange = { weight = it },
                    label = { Text("Weight (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = reps,
                    onValueChange = { reps = it },
                    label = { Text("Reps") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }

            OutlinedButton(
                onClick = { imagePicker.launch("image/*") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (imageUri != null) "✓ Image Selected" else "Attach Image (Optional)")
            }

            Button(
                onClick = {
                    val w = weight.toFloatOrNull() ?: return@Button
                    val r = reps.toIntOrNull() ?: return@Button
                    onConfirm(w, r, imageUri)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Save Entry", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            }
        }
    }
}

@Composable
fun AddPRDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, Float, Int, Uri?) -> Unit
) {
    var exerciseName by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var reps by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        imageUri = uri
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Exercise") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = exerciseName,
                    onValueChange = { exerciseName = it },
                    label = { Text("Exercise Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = weight,
                    onValueChange = { weight = it },
                    label = { Text("Weight (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = reps,
                    onValueChange = { reps = it },
                    label = { Text("Reps") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedButton(
                    onClick = { imagePicker.launch("image/*") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(if (imageUri != null) "✓ Image Selected" else "Pick Image (Optional)")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val w = weight.toFloatOrNull() ?: return@Button
                    val r = reps.toIntOrNull() ?: return@Button
                    if (exerciseName.isBlank()) return@Button
                    onConfirm(exerciseName, w, r, imageUri)
                }
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}