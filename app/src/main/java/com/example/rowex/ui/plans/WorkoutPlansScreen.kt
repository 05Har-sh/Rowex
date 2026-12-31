package com.example.rowex.ui.plans

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rowex.R
import com.example.rowex.domain.model.WorkoutPlan
import com.example.rowex.ui.components.GlassCard
import com.example.rowex.ui.components.RowexBadge
import com.example.rowex.ui.components.RowexConfirmDialog
import com.example.rowex.ui.components.RowexLoadingState
import com.example.rowex.ui.components.RowexSectionHeader
import com.example.rowex.ui.theme.RowexAccent
import com.example.rowex.ui.theme.RowexBorder
import com.example.rowex.ui.theme.RowexMuted
import com.example.rowex.ui.theme.RowexOnAccent

data class StarterTemplate(
    val planId: String,
    val title: String,
    val description: String,
    val exerciseCount: Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutPlansScreen(
    viewModel: WorkoutPlansViewModel,
    onStartEmptyWorkout: () -> Unit,
    onCreateNewPlan: () -> Unit,
    onExploreExercises: () -> Unit,
    onEditPlan: (String) -> Unit,
    onStartWorkoutFromPlan: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val view = LocalView.current
    var planToDelete by remember { mutableStateOf<WorkoutPlan?>(null) }

    val starterTemplates = remember {
        listOf(
            StarterTemplate("starter_push", "Push Day", "Chest, Shoulders & Triceps focus", 4),
            StarterTemplate("starter_pull", "Pull Day", "Back & Biceps focus", 4),
            StarterTemplate("starter_legs", "Legs & Core", "Quads, Hamstrings & Calves", 4),
            StarterTemplate("starter_upper", "Upper Body", "Chest, Back & Arms Hypertrophy", 5)
        )
    }

    Scaffold(
        containerColor = Color(0xFF111111),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF111111)
                ),
                title = {
                    Column {
                        Text(
                            text = "Workouts",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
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
                    start = 16.dp,
                    end = 16.dp,
                    top = 8.dp,
                    bottom = 120.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Prominent Vibrant Primary CTA for "+ Start Empty Workout"
                item {
                    Button(
                        onClick = {
                            view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                            onStartEmptyWorkout()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RowexAccent, contentColor = RowexOnAccent),
                        shape = RoundedCornerShape(50)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = RowexOnAccent,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Start Empty Workout",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = RowexOnAccent
                        )
                    }
                }

                item { RowexSectionHeader(title = "Routines") }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        // New Routine Card: Secondary Pink #F5D5FF
                        RoutineActionCardWithPlus(
                            title = "New Routine",
                            onClick = onCreateNewPlan,
                            containerColor = Color(0xFFFFFFFF), // Secondary Pink #F5D5FF
                            contentColor = Color(0xFF111111),
                            modifier = Modifier.weight(1f)
                        )
                        // Explore Exercises Card: Apricot #FFC699
                        RoutineActionCardWithPainter(
                            title = "Explore Exercises",
                            painter = painterResource(id = R.drawable.ic_explore_exercises),
                            onClick = onExploreExercises,
                            containerColor = Color(0xFFFFC699), // Apricot #FFC699
                            contentColor = Color(0xFF111111),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (state.plans.isNotEmpty()) {
                    item {
                        RowexSectionHeader(
                            title = "Your Saved Routines",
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
                            onEdit = { onEditPlan(plan.id) },
                            onRequestDelete = {
                                planToDelete = plan
                            }
                        )
                    }
                }

                // Pre-built Starter Routines
                item {
                    RowexSectionHeader(
                        title = "Starter Templates",
                        subtitle = "Quick pre-configured workout splits"
                    )
                }

                items(starterTemplates, key = { it.title }) { template ->
                    StarterTemplateCard(
                        template = template,
                        onStart = {
                            view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                            onStartWorkoutFromPlan(template.planId)
                        }
                    )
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
private fun StarterTemplateCard(
    template: StarterTemplate,
    onStart: () -> Unit
) {
    GlassCard(onClick = onStart) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = template.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = template.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = RowexMuted
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Button(
                onClick = onStart,
                colors = ButtonDefaults.buttonColors(containerColor = RowexAccent, contentColor = RowexOnAccent),
                shape = RoundedCornerShape(50)
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = RowexOnAccent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Start", color = RowexOnAccent, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun RoutineActionCardWithPlus(
    title: String,
    onClick: () -> Unit,
    containerColor: Color = Color(0xFFF5D5FF),
    contentColor: Color = Color(0xFF111111),
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        modifier = modifier.height(104.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = contentColor
            )
        }
    }
}

@Composable
private fun RoutineActionCardWithPainter(
    title: String,
    painter: Painter,
    onClick: () -> Unit,
    containerColor: Color = Color(0xFFFFC699),
    contentColor: Color = Color(0xFF111111),
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        modifier = modifier.height(104.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Icon(
                painter = painter,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = contentColor
            )
        }
    }
}

@Composable
private fun WorkoutPlanCard(
    plan: WorkoutPlan,
    onStart: () -> Unit,
    onDuplicate: () -> Unit,
    onEdit: () -> Unit,
    onRequestDelete: () -> Unit
) {
    GlassCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = plan.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (plan.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = plan.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = RowexMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            RowexBadge(
                text = "${plan.exercises.size} exercises",
                containerColor = Color(0x33D8FF9C),
                contentColor = RowexAccent
            )
        }

        if (plan.exercises.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            plan.exercises.take(3).forEach { ex ->
                Text(
                    text = "• ${ex.exerciseName} (${ex.targetSets} × ${ex.targetRepsMin}-${ex.targetRepsMax})",
                    style = MaterialTheme.typography.bodySmall,
                    color = RowexMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (plan.exercises.size > 3) {
                Text(
                    text = "+ ${plan.exercises.size - 3} more",
                    style = MaterialTheme.typography.labelSmall,
                    color = RowexAccent,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = RowexBorder)
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit ${plan.name}",
                        tint = RowexMuted
                    )
                }
                TextButton(
                    onClick = onDuplicate,
                    contentPadding = PaddingValues(horizontal = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = null,
                        tint = RowexMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Duplicate", color = RowexMuted)
                }
                IconButton(
                    onClick = onRequestDelete,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Delete ${plan.name}",
                        tint = Color(0xFFFF3B30)
                    )
                }
            }

            Button(
                onClick = onStart,
                modifier = Modifier.heightIn(min = 44.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = RowexAccent, contentColor = RowexOnAccent),
                contentPadding = PaddingValues(horizontal = 16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = RowexOnAccent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Start", color = RowexOnAccent, fontWeight = FontWeight.Bold)
            }
        }
    }
}
