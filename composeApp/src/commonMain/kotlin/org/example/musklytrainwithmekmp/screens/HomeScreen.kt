package org.example.musklytrainwithmekmp.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import muskly_trainwithme_kmp.composeapp.generated.resources.Res
import muskly_trainwithme_kmp.composeapp.generated.resources.capybara_train_png
import org.example.musklytrainwithmekmp.HomeState
import org.example.musklytrainwithmekmp.HomeViewModel
import org.example.musklytrainwithmekmp.WorkoutSessionStatus
import org.jetbrains.compose.resources.painterResource

@Composable
fun Home_Screen(viewModel: HomeViewModel) {
    val state by viewModel.state.collectAsState()
    Scaffold(containerColor = MaterialTheme.colorScheme.secondaryContainer) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).background(MaterialTheme.colorScheme.secondaryContainer)
                .verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Text("${state.petName} XP", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                LinearProgressIndicator(
                    progress = state.xpProgress,
                    modifier = Modifier.fillMaxWidth().height(12.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.outlineVariant,
                )
                Text("${state.xp} XP", modifier = Modifier.align(Alignment.End), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            when (state.sessionStatus) {
                WorkoutSessionStatus.Idle -> IdleWorkoutHome(state, viewModel)
                WorkoutSessionStatus.Active -> ActiveWorkoutCard(state, viewModel)
                WorkoutSessionStatus.Completed -> CompletedWorkoutCard(state, viewModel)
            }
        }
    }
}

@Composable
private fun IdleWorkoutHome(state: HomeState, viewModel: HomeViewModel) {
    Image(
        painter = painterResource(Res.drawable.capybara_train_png),
        contentDescription = "Your training mascot",
        modifier = Modifier.size(150.dp),
    )
    Text("Welcome, ${state.petName}!", style = MaterialTheme.typography.titleLarge)

    val routine = state.routine
    if (routine == null || routine.dias.isEmpty()) {
        Text("Choose a routine to start training.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        return
    }

    Text("Today's Workout", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        routine.dias.forEachIndexed { index, day ->
            FilterChip(
                selected = state.selectedDayIndex == index,
                onClick = { viewModel.selectDay(index) },
                label = { Text(day.titulo.substringBefore(" -")) },
            )
        }
    }
    val selectedDay = routine.dias.getOrNull(state.selectedDayIndex)
    selectedDay?.let { day ->
        Text(day.titulo, style = MaterialTheme.typography.titleMedium)
        Text("${day.ejercicios.size} exercises", color = MaterialTheme.colorScheme.onSurfaceVariant)
        day.ejercicios.take(3).forEach { exercise ->
            Text("${exercise.nombre} · ${exercise.series} sets × ${exercise.repeticiones} reps", style = MaterialTheme.typography.bodyMedium)
        }
        if (day.ejercicios.size > 3) Text("+ ${day.ejercicios.size - 3} more exercises", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Button(onClick = viewModel::startWorkout, enabled = day.ejercicios.isNotEmpty(), modifier = Modifier.fillMaxWidth()) {
            Text("Start Train")
        }
    }
}

@Composable
private fun ActiveWorkoutCard(state: HomeState, viewModel: HomeViewModel) {
    val day = state.routine?.dias?.getOrNull(state.selectedDayIndex)
    val exercise = day?.ejercicios?.getOrNull(state.currentExerciseIndex)
    if (day == null || exercise == null) return

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(day.titulo, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Text("Exercise ${state.currentExerciseIndex + 1} of ${day.ejercicios.size}", style = MaterialTheme.typography.labelLarge)
            LinearProgressIndicator(
                progress = state.progress,
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.outlineVariant,
            )
            Text(exercise.nombre, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(exercise.grupoMuscular, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Set ${state.currentSet} of ${exercise.series}", style = MaterialTheme.typography.titleLarge)
            Text("${exercise.repeticiones} reps", style = MaterialTheme.typography.titleMedium)
            Button(onClick = viewModel::completeSet, modifier = Modifier.fillMaxWidth()) { Text("Complete Set") }
            androidx.compose.material3.OutlinedButton(onClick = viewModel::cancelWorkout, modifier = Modifier.fillMaxWidth()) {
                Text("Cancel Workout")
            }
        }
    }
}

@Composable
private fun CompletedWorkoutCard(state: HomeState, viewModel: HomeViewModel) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text("Workout Complete! Great job!", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
            Text("You earned ${viewModel.sessionXpReward} XP. ${state.petName} is proud of you!", color = MaterialTheme.colorScheme.onPrimaryContainer)
            Button(onClick = viewModel::finishWorkout) { Text("Finish") }
        }
    }
}
