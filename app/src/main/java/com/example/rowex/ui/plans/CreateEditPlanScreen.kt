package com.example.rowex.ui.plans

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rowex.domain.model.TemplateExercise
import com.example.rowex.ui.components.GlassCard
import com.example.rowex.ui.components.RowexLoadingState
import com.example.rowex.ui.theme.RowexAccent
import com.example.rowex.ui.theme.RowexMuted
import com.example.rowex.ui.theme.RowexOnAccent
import com.example.rowex.ui.theme.RowexSurface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateEditPlanScreen(
    viewModel: CreateEditPlanViewModel,
    onNavigateBack: () -> Unit,
    onAddExercises: () -> Unit,
    onSaved: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = Color(0xFF111111),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (state.planId == null) "New Routine" else "Edit Routine",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF111111))
            )
        },
        bottomBar = {
            Button(
                onClick = { viewModel.savePlan(onSaved) },
                enabled = !state.isLoading && !state.isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .height(54.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RowexAccent,
                    contentColor = RowexOnAccent
                )
            ) {
                Text(
                    if (state.isSaving) "Saving…" else "Save Routine",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    ) { padding ->
        when {
            state.isLoading -> RowexLoadingState(
                modifier = Modifier.padding(padding),
                message = "Loading routine…"
            )
            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = state.name,
                        onValueChange = viewModel::updateName,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Routine name") },
                        singleLine = true
                    )
                }
                item {
                    OutlinedTextField(
                        value = state.description,
                        onValueChange = viewModel::updateDescription,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Description (optional)") },
                        minLines = 2
                    )
                }
                if (state.errorMessage != null) {
                    item {
                        Text(
                            state.errorMessage.orEmpty(),
                            color = Color(0xFFFF6B6B),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Exercises", color = Color.White, fontWeight = FontWeight.Bold)
                            Text("${state.exercises.size} selected", color = RowexMuted, fontSize = 13.sp)
                        }
                        Button(
                            onClick = onAddExercises,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RowexAccent,
                                contentColor = RowexOnAccent
                            )
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Add exercises")
                        }
                    }
                }
                if (state.exercises.isEmpty()) {
                    item {
                        Surface(
                            color = RowexSurface,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "Add exercises to build your routine.",
                                color = RowexMuted,
                                modifier = Modifier.padding(18.dp)
                            )
                        }
                    }
                }
                items(state.exercises, key = { it.id }) { exercise ->
                    RoutineExerciseCard(
                        exercise = exercise,
                        onDecreaseSets = { viewModel.adjustTargetSets(exercise.id, -1) },
                        onIncreaseSets = { viewModel.adjustTargetSets(exercise.id, 1) },
                        onDecreaseReps = { viewModel.adjustTargetReps(exercise.id, -1) },
                        onIncreaseReps = { viewModel.adjustTargetReps(exercise.id, 1) },
                        onRemove = { viewModel.removeExercise(exercise.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun RoutineExerciseCard(
    exercise: TemplateExercise,
    onDecreaseSets: () -> Unit,
    onIncreaseSets: () -> Unit,
    onDecreaseReps: () -> Unit,
    onIncreaseReps: () -> Unit,
    onRemove: () -> Unit
) {
    GlassCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(exercise.exerciseName, color = Color.White, fontWeight = FontWeight.SemiBold)
                Text(
                    "${exercise.primaryMuscleGroup.displayName} · ${exercise.trackingType.displayName}",
                    color = RowexMuted,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            IconButton(onClick = onRemove) {
                Icon(Icons.Default.DeleteOutline, contentDescription = "Remove ${exercise.exerciseName}", tint = Color(0xFFFF6B6B))
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TargetAdjuster(
                label = "Sets",
                value = exercise.targetSets.toString(),
                onDecrease = onDecreaseSets,
                onIncrease = onIncreaseSets
            )
            TargetAdjuster(
                label = "Reps",
                value = if (exercise.targetRepsMin == exercise.targetRepsMax) {
                    exercise.targetRepsMin.toString()
                } else {
                    "${exercise.targetRepsMin}–${exercise.targetRepsMax}"
                },
                onDecrease = onDecreaseReps,
                onIncrease = onIncreaseReps
            )
        }
    }
}

@Composable
private fun TargetAdjuster(
    label: String,
    value: String,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("$label:", color = RowexMuted, fontSize = 13.sp)
        IconButton(onClick = onDecrease, modifier = Modifier.size(36.dp)) {
            Icon(Icons.Default.Remove, contentDescription = "Decrease $label", tint = Color.White)
        }
        Text(value, color = Color.White, fontWeight = FontWeight.SemiBold)
        IconButton(onClick = onIncrease, modifier = Modifier.size(36.dp)) {
            Icon(Icons.Default.Add, contentDescription = "Increase $label", tint = Color.White)
        }
    }
}
