package org.example.musklytrainwithmekmp.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.example.musklytrainwithmekmp.RoutineTemplate
import org.example.musklytrainwithmekmp.TrainViewModel

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TrainScreen(viewModel: TrainViewModel) {
    val routine by viewModel.routine.collectAsState()
    val error by viewModel.error.collectAsState()
    val switching by viewModel.switchingRoutine.collectAsState()
    val switchVersion by viewModel.routineSwitchVersion.collectAsState()
    var selectedDayIndex by rememberSaveable { mutableStateOf(0) }
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var showRoutineDialog by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(switchVersion) { if (switchVersion > 0) showRoutineDialog = false }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(routine?.nombre ?: "My Routine") },
                actions = {
                    IconButton(onClick = { showRoutineDialog = true }, enabled = !switching) {
                        Icon(Icons.Default.Settings, contentDescription = "Change Routine")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
            )
        },
        containerColor = MaterialTheme.colorScheme.secondaryContainer,
    ) { padding ->
        val activeRoutine = routine
        if (activeRoutine == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("No active routine yet. Complete setup to choose one.")
            }
        } else if (activeRoutine.dias.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("This routine has no training days yet.")
            }
        } else {
            val dayIndex = selectedDayIndex.coerceIn(activeRoutine.dias.indices)
            val day = activeRoutine.dias[dayIndex]
            Column(Modifier.fillMaxSize().padding(padding)) {
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                ) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth().padding(6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        activeRoutine.dias.forEachIndexed { index, routineDay ->
                            val selected = index == dayIndex
                            Button(
                                onClick = { selectedDayIndex = index },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                    contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                            ) {
                                Text(
                                    text = routineDay.titulo,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                )
                            }
                        }
                    }
                }

                Text(day.titulo, modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp), style = MaterialTheme.typography.titleLarge)
                Column(
                    modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (day.ejercicios.isEmpty()) Text("No exercises in this day yet.", modifier = Modifier.padding(12.dp))
                    day.ejercicios.forEach { exercise ->
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                                .padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(exercise.nombre, style = MaterialTheme.typography.titleMedium)
                                Text("${exercise.series} sets × ${exercise.repeticiones} reps")
                                Text(exercise.grupoMuscular, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { viewModel.removeExercise(dayIndex, exercise.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete exercise", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }

                Button(
                    onClick = { showAddDialog = true },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                ) { Text("Add Exercise") }
            }

            if (showAddDialog) {
                AddRoutineExerciseDialog(viewModel.exerciseCatalog, { showAddDialog = false }) { name ->
                    viewModel.addExercise(dayIndex, name)
                    showAddDialog = false
                }
            }
        }
    }

    if (showRoutineDialog) {
        RoutineSwitcherDialog(
            currentName = routine?.nombre,
            recommended = viewModel.recommendedRoutines,
            other = viewModel.otherRoutines,
            switching = switching,
            onDismiss = { if (!switching) showRoutineDialog = false },
            onSelect = viewModel::switchRoutine,
        )
    }
}

@Composable
private fun RoutineSwitcherDialog(
    currentName: String?,
    recommended: List<RoutineTemplate>,
    other: List<RoutineTemplate>,
    switching: Boolean,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Change Routine") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text("Recommended for Your Profile", style = MaterialTheme.typography.titleMedium)
                recommended.forEach { RoutineChoice(it, currentName, switching, onSelect) }
                Spacer(Modifier.height(12.dp))
                Text("Other Routines", style = MaterialTheme.typography.titleMedium)
                other.forEach { RoutineChoice(it, currentName, switching, onSelect) }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss, enabled = !switching) { Text("Close") } },
    )
}

@Composable
private fun RoutineChoice(routine: RoutineTemplate, currentName: String?, switching: Boolean, onSelect: (String) -> Unit) {
    val current = routine.name == currentName
    TextButton(onClick = { if (!current) onSelect(routine.id) }, enabled = !switching, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth()) {
            Text(
                text = if (current) "${routine.name} · Current" else routine.name,
                color = if (current) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                fontWeight = if (current) FontWeight.Bold else FontWeight.Medium,
            )
            Text("${routine.days.size} training days", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun AddRoutineExerciseDialog(exerciseNames: List<String>, onDismiss: () -> Unit, onAdd: (String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var catalogExpanded by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Exercise") },
        text = {
            Column {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Exercise Name") }, singleLine = true)
                Box {
                    TextButton(onClick = { catalogExpanded = true }) { Text("Choose from Catalog") }
                    DropdownMenu(expanded = catalogExpanded, onDismissRequest = { catalogExpanded = false }) {
                        exerciseNames.forEach { exercise ->
                            DropdownMenuItem(text = { Text(exercise) }, onClick = { name = exercise; catalogExpanded = false })
                        }
                    }
                }
                Text("Sets and reps are assigned based on your experience.", style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = { Button(onClick = { if (name.isNotBlank()) onAdd(name) }, enabled = name.isNotBlank()) { Text("Add") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
