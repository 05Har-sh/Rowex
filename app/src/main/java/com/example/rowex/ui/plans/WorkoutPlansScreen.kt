package com.example.rowex.ui.plans

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.rowex.domain.model.WorkoutPlan
import com.example.rowex.ui.components.*
import com.example.rowex.ui.theme.RowexThemeTokens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutPlansScreen(
    viewModel: WorkoutPlansViewModel,
    onStartEmptyWorkout: () -> Unit,
    onCreateNewPlan: () -> Unit,
    onStartWorkoutFromPlan: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val view = LocalView.current
    val spacing = RowexThemeTokens.spacing
    var planToDelete by remember { mutableStateOf<WorkoutPlan?>(null) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                title = {
                    Column {
                        Text(
                            text = "Workout",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                actions = {
                    Surface(
                        color = Color(0xFFFFD60A),
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.padding(end = 16.dp)
                    ) {
                        Text(
                            text = "PRO",
                            color = Color(0xFF222000),
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            )
        }
    ) { padding ->
        if (state.isLoading) {
            RowexLoadingState(
                modifier = Modifier.padding(padding),
                message = "Loading routines…"
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(
                    start = spacing.lg,
                    end = spacing.lg,
                    top = spacing.sm,
                    bottom = spacing.xl
                ),
                verticalArrangement = Arrangement.spacedBy(spacing.lg)
            ) {
                item {
                    Surface(
                        onClick = {
                            view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                            onStartEmptyWorkout()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(24.dp))
                            Text("Start Empty Workout", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }

                item { RowexSectionHeader(title = "Routines") }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(spacing.md)) {
                        RoutineActionCard(
                            title = "New Routine",
                            icon = Icons.Default.Description,
                            onClick = onCreateNewPlan,
                            modifier = Modifier.weight(1f)
                        )
                        RoutineActionCard(
                            title = "Explore Routines",
                            icon = Icons.Default.Search,
                            onClick = onCreateNewPlan,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (state.plans.isNotEmpty()) {
                    item {
                        RowexSectionHeader(
                            title = "Your Routines",
                            subtitle = "${state.plans.size} saved"
                        )
                    }
                    items(state.plans, key = { it.id }) { plan ->
                        WorkoutPlanCard(
                            plan = plan,
                            onStart = {
                                view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                                onStartWorkoutFromPlan(plan.id)
                            },
                            onDuplicate = {
                                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                viewModel.duplicatePlan(plan.id)
                            },
                            onRequestDelete = {
                                planToDelete = plan
                            }
                        )
                    }
                }
            }
        }
    }

    planToDelete?.let { target ->
        RowexConfirmDialog(
            title = "Delete Routine?",
            message = "Remove \"${target.name}\"? Your completed workout history will remain intact.",
            confirmLabel = "Delete",
            isDestructive = true,
            onConfirm = {
                viewModel.deletePlan(target.id)
                planToDelete = null
            },
            onDismiss = { planToDelete = null }
        )
    }
}

@Composable
private fun RoutineActionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(112.dp),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(24.dp))
            Text(title, style = MaterialTheme.typography.titleSmall)
        }
    }
}

@Composable
private fun WorkoutPlanCard(
    plan: WorkoutPlan,
    onStart: () -> Unit,
    onDuplicate: () -> Unit,
    onRequestDelete: () -> Unit
) {
    RowexCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = plan.name,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (plan.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = plan.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            RowexBadge(
                text = "${plan.exercises.size} exercises",
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }

        if (plan.exercises.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            plan.exercises.take(3).forEach { ex ->
                Text(
                    text = "• ${ex.exerciseName} (${ex.targetSets} × ${ex.targetRepsMin}-${ex.targetRepsMax})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (plan.exercises.size > 3) {
                Text(
                    text = "+ ${plan.exercises.size - 3} more",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = RowexThemeTokens.colors.subtleDivider)
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(
                    onClick = onDuplicate,
                    contentPadding = PaddingValues(horizontal = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Duplicate")
                }
                IconButton(
                    onClick = onRequestDelete,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Delete ${plan.name}",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            Button(
                onClick = onStart,
                modifier = Modifier.heightIn(min = 44.dp),
                contentPadding = PaddingValues(horizontal = 16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Start")
            }
        }
    }
}
