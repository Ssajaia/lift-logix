package com.liftlogix.ui.home

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.liftlogix.viewmodel.HomeViewModel
import java.io.File

@Composable
fun HomeScreen(
    onNavigateToPR: () -> Unit,
    onNavigateToCalories: () -> Unit,
    vm: HomeViewModel = viewModel()
) {
    val streak by vm.streakCount.collectAsState()
    val todayCalories by vm.todayCalorieEntry.collectAsState()
    val todayStreak by vm.todayStreakEntry.collectAsState()

    var showStreakDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Lift Logix", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

        // Streak card with gradient
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(Color(0xFFFF6D00), Color(0xFFFF8F00))
                    )
                )
                .padding(20.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "Current Streak",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                "$streak",
                                color = Color.White,
                                fontSize = 48.sp,
                                fontWeight = FontWeight.ExtraBold,
                                lineHeight = 48.sp
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "days",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                        }
                    }
                    Icon(
                        Icons.Filled.Whatshot,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.4f),
                        modifier = Modifier.size(64.dp)
                    )
                }

                todayStreak?.imagePath?.let { path ->
                    Spacer(Modifier.height(12.dp))
                    AsyncImage(
                        model = File(path),
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(10.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }

        // Calories card
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Today's Calories", style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.height(4.dp))
                if (todayCalories != null) {
                    Text("${todayCalories!!.calories} kcal", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Text("Mode: ${todayCalories!!.mode}", style = MaterialTheme.typography.bodyMedium)
                } else {
                    Text("No entry yet", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        Text("Quick Add", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickAddButton(
                label = "Log PR",
                icon = Icons.Filled.FitnessCenter,
                onClick = onNavigateToPR,
                modifier = Modifier.weight(1f)
            )
            QuickAddButton(
                label = "Calories",
                icon = Icons.Filled.LocalFireDepartment,
                onClick = onNavigateToCalories,
                modifier = Modifier.weight(1f)
            )
        }

        Button(
            onClick = { showStreakDialog = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFFF6D00)
            )
        ) {
            Icon(Icons.Filled.Whatshot, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text("Log Today's Streak", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        }
    }

    if (showStreakDialog) {
        AddStreakDialog(
            onDismiss = { showStreakDialog = false },
            onConfirm = { mode, uri ->
                vm.addStreak(mode, uri)
                showStreakDialog = false
            }
        )
    }
}

@Composable
fun QuickAddButton(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(56.dp),
        shape = RoundedCornerShape(14.dp)
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun AddStreakDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, Uri?) -> Unit
) {
    var selectedMode by remember { mutableStateOf("MAINTAIN") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        selectedImageUri = uri
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Whatshot, contentDescription = null, tint = Color(0xFFFF6D00))
                Spacer(Modifier.width(8.dp))
                Text("Log Streak")
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Select today's mode", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("CUT", "MAINTAIN", "BULK").forEach { mode ->
                        FilterChip(
                            selected = selectedMode == mode,
                            onClick = { selectedMode = mode },
                            label = { Text(mode) }
                        )
                    }
                }
                OutlinedButton(
                    onClick = { imagePicker.launch("image/*") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (selectedImageUri != null) "✓ Image Selected" else "Attach Image (Optional)")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selectedMode, selectedImageUri) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6D00))
            ) {
                Text("Save", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}