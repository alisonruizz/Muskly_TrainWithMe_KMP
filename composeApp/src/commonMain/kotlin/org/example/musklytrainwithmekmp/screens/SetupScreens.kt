package org.example.musklytrainwithmekmp.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import org.example.musklytrainwithmekmp.OnboardingViewModel
import org.example.musklytrainwithmekmp.RoutineSelectionViewModel
import org.example.musklytrainwithmekmp.UserDataRepository
import org.example.musklytrainwithmekmp.UserProfile

@Composable
fun OnboardingScreen(viewModel: OnboardingViewModel, onContinue: (UserProfile) -> Unit) {
    val form by viewModel.form.collectAsState()
    val error by viewModel.error.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.secondaryContainer)
            .verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("Set Up Your Training", style = MaterialTheme.typography.headlineMedium)
        Text("Tell us a little about yourself so we can recommend a routine.")
        OutlinedTextField(
            value = form.age,
            onValueChange = viewModel::updateAge,
            label = { Text("Age") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        ChoiceField("Training Experience", form.experience, UserDataRepository.EXPERIENCES, viewModel::updateExperience)
        OutlinedTextField(
            value = form.bodyWeight,
            onValueChange = viewModel::updateWeight,
            label = { Text("Body Weight (kg)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        ChoiceField("Gym Goal", form.purpose, UserDataRepository.PURPOSES, viewModel::updatePurpose)
        OutlinedTextField(
            value = form.petName,
            onValueChange = viewModel::updatePetName,
            label = { Text("Name Your Mascot") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(onClick = { viewModel.createProfile()?.let(onContinue) }, modifier = Modifier.fillMaxWidth()) {
            Text("Continue")
        }
    }
}

@Composable
private fun ChoiceField(label: String, selected: String, options: List<String>, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            modifier = Modifier.fillMaxWidth(),
        )
        Box(Modifier.matchParentSize()) {
            TextButton(onClick = { expanded = true }, modifier = Modifier.fillMaxSize()) { }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { option ->
                    DropdownMenuItem(text = { Text(option) }, onClick = { onSelect(option); expanded = false })
                }
            }
        }
    }
}

@Composable
fun RoutineSelectionScreen(viewModel: RoutineSelectionViewModel, onComplete: () -> Unit) {
    val saving by viewModel.saving.collectAsState()
    val error by viewModel.error.collectAsState()
    val completed by viewModel.completed.collectAsState()
    LaunchedEffect(completed) { if (completed) onComplete() }

    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.secondaryContainer)
            .verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Choose Your Routine", style = MaterialTheme.typography.headlineMedium)
        Text("Recommendations for ${viewModel.profile.proposito} · ${viewModel.profile.experiencia}")
        Text("Recommended for Your Profile", style = MaterialTheme.typography.titleLarge)
        viewModel.recommendedRoutines.forEach { routine ->
            RoutineOption(routine.name, routine.days.size, true, !saving) { viewModel.chooseRoutine(routine.id) }
        }
        Text("Other Routines", style = MaterialTheme.typography.titleLarge)
        viewModel.otherRoutines.forEach { routine ->
            RoutineOption(routine.name, routine.days.size, false, !saving) { viewModel.chooseRoutine(routine.id) }
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    }
}

@Composable
private fun RoutineOption(name: String, days: Int, recommended: Boolean, enabled: Boolean, onSelect: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (recommended) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        ),
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Column(Modifier.weight(1f)) {
                Text(name, style = MaterialTheme.typography.titleMedium)
                Text("$days days · sets and reps matched to your experience")
                if (recommended) Text("Recommended", color = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.padding(horizontal = 4.dp))
            Button(onClick = onSelect, enabled = enabled) { Text("Choose") }
        }
    }
}
