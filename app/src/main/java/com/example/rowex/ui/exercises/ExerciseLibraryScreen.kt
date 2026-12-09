package com.example.rowex.ui.exercises

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.rowex.domain.model.Exercise
import com.example.rowex.domain.model.MuscleGroup
import com.example.rowex.ui.components.*
import com.example.rowex.ui.theme.RowexThemeTokens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseLibraryScreen(
    viewModel: ExerciseLibraryViewModel,
    onNavigateBack: () -> Unit,
    selectionMode: Boolean = false,
    onExercisesSelected: (List<String>) -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()
    val view = LocalView.current
    val spacing = RowexThemeTokens.spacing
    val muscleGroups = remember { listOf("All") + MuscleGroup.entries.map { it.displayName } }

    var favoritesOnly by remember { mutableStateOf(false) }
    var selectedExercise by remember { mutableStateOf<Exercise?>(null) }
    val selectedIds = remember { mutableStateListOf<String>() }

    fun finishSelection() {
        onExercisesSelected(selectedIds.toList())
    }

    val displayedExercises = remember(state.exercises, favoritesOnly) {
        if (favoritesOnly) state.exercises.filter { it.isFavorite } else state.exercises
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                title = {
                    Column {
                        Text(
                            text = if (selectionMode) "Add Exercise" else "Exercise Library",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${displayedExercises.size} movements",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    if (selectionMode) {
                        TextButton(onClick = ::finishSelection) {
                            Text("Create", color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(spacing.md)
            ) {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = viewModel::onSearchQueryChanged,
                placeholder = { Text("Search exercises or muscle groups…") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (state.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onSearchQueryChanged("") }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear search")
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.lg),
                shape = MaterialTheme.shapes.medium,
                singleLine = true
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = spacing.lg),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = favoritesOnly,
                        onClick = {
                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                            favoritesOnly = !favoritesOnly
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = if (favoritesOnly) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text("Favorites") }
                    )
                }

                items(muscleGroups) { muscle ->
                    val isSelected = (muscle == "All" && state.selectedMuscleGroup == null) ||
                        state.selectedMuscleGroup.equals(muscle, ignoreCase = true)
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                            viewModel.onMuscleGroupSelected(if (muscle == "All") null else muscle)
                        },
                        label = { Text(muscle) }
                    )
                }
            }

            when {
                state.isLoading -> {
                    RowexLoadingState(message = "Loading exercise library…")
                }

                displayedExercises.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        RowexEmptyState(
                            icon = Icons.Default.FitnessCenter,
                            title = "No matching exercises",
                            subtitle = "Try clearing your search or switching muscle group filters.",
                            actionLabel = "Reset Filters",
                            onActionClick = {
                                favoritesOnly = false
                                viewModel.onSearchQueryChanged("")
                                viewModel.onMuscleGroupSelected(null)
                            }
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = spacing.lg,
                            end = spacing.lg,
                            bottom = if (selectionMode) 88.dp else spacing.xl
                        ),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(displayedExercises, key = { it.id }) { exercise ->
                            ExerciseCard(
                                exercise = exercise,
                                selected = exercise.id in selectedIds,
                                selectionMode = selectionMode,
                                onClick = {
                                    if (selectionMode) {
                                        if (exercise.id in selectedIds) selectedIds.remove(exercise.id)
                                        else selectedIds.add(exercise.id)
                                    } else {
                                        selectedExercise = exercise
                                    }
                                },
                                onToggleFavorite = {
                                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                    viewModel.toggleFavorite(exercise.id, exercise.isFavorite)
                                }
                            )
                        }
                    }
                }
            }
            }

            if (selectionMode && selectedIds.isNotEmpty()) {
                Button(
                    onClick = ::finishSelection,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = spacing.lg, vertical = spacing.md)
                        .heightIn(min = 54.dp)
                ) {
                    Text("Add ${selectedIds.size} ${if (selectedIds.size == 1) "exercise" else "exercises"}")
                }
            }
        }
    }

    selectedExercise?.takeUnless { selectionMode }?.let { exercise ->
        val latest = state.exercises.find { it.id == exercise.id } ?: exercise
        ModalBottomSheet(
            onDismissRequest = { selectedExercise = null },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            ExerciseDetailSheet(
                exercise = latest,
                onToggleFavorite = {
                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                    viewModel.toggleFavorite(latest.id, latest.isFavorite)
                }
            )
        }
    }
}

@Composable
private fun ExerciseCard(
    exercise: Exercise,
    selected: Boolean,
    selectionMode: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val favScale by animateFloatAsState(
        targetValue = if (exercise.isFavorite) 1.12f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "favScale"
    )

    RowexCard(
        onClick = onClick,
        containerColor = if (selected) {
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.48f)
        } else {
            MaterialTheme.colorScheme.surface.copy(alpha = 0.82f)
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = exercise.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RowexBadge(
                        text = exercise.primaryMuscleGroup.displayName,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    RowexBadge(text = exercise.equipment.displayName)
                }
                if (exercise.instructions.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = exercise.instructions,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            if (selectionMode) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = if (selected) "Selected" else "Not selected",
                    modifier = Modifier
                        .size(30.dp)
                        .graphicsLayer {
                            scaleX = if (selected) favScale else 1f
                            scaleY = if (selected) favScale else 1f
                        },
                    tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .size(48.dp)
                        .graphicsLayer {
                            scaleX = favScale
                            scaleY = favScale
                        }
                ) {
                    Icon(
                        imageVector = if (exercise.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = if (exercise.isFavorite) "Remove from favorites" else "Add to favorites",
                        tint = if (exercise.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun ExerciseDetailSheet(
    exercise: Exercise,
    onToggleFavorite: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = exercise.name,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (exercise.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (exercise.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RowexBadge(
                text = exercise.primaryMuscleGroup.displayName,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
            RowexBadge(text = exercise.equipment.displayName)
            RowexBadge(text = exercise.trackingType.displayName)
        }

        if (exercise.secondaryMuscles.isNotEmpty()) {
            Text(
                text = "Secondary muscles: ${exercise.secondaryMuscles.joinToString(", ") { it.displayName }}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        HorizontalDivider(color = RowexThemeTokens.colors.subtleDivider)

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Instructions",
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                text = exercise.instructions.ifBlank { "No instructions provided." },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
