package com.example.rowex.ui.exercises

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.foundation.border
import com.example.rowex.ui.theme.GlassTokens
import com.example.rowex.ui.theme.glassHighlight
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rowex.R
import com.example.rowex.domain.model.Exercise
import com.example.rowex.ui.components.GlassCard
import com.example.rowex.ui.components.LimeFilterChip
import com.example.rowex.ui.components.RowexBadge
import com.example.rowex.ui.components.RowexLoadingState
import com.example.rowex.ui.components.RowexConfirmDialog
import com.example.rowex.ui.theme.RowexAccent
import com.example.rowex.ui.theme.RowexBorder
import com.example.rowex.ui.theme.RowexMuted
import com.example.rowex.ui.theme.RowexOnAccent
import com.example.rowex.ui.theme.RowexSurface
import com.example.rowex.ui.utils.formatPlural
import com.example.rowex.ui.exercises.builder.CustomBuilderUiState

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

    var showMuscleSheet by remember { mutableStateOf(false) }
    var showEquipmentSheet by remember { mutableStateOf(false) }
    var showCreateCustomSheet by remember { mutableStateOf(false) }
    var selectedExerciseForDetail by remember { mutableStateOf<Exercise?>(null) }
    var exerciseToEdit by remember { mutableStateOf<Exercise?>(null) }
    var exerciseToDelete by remember { mutableStateOf<Exercise?>(null) }
    val selectedIds = remember { mutableStateListOf<String>() }

    fun finishSelection() {
        onExercisesSelected(selectedIds.toList())
    }

    val activeMuscle = state.selectedMuscleGroup
    val activeEquipment = state.selectedEquipment
    val isAnyFilterActive = state.favoritesOnly || activeMuscle != null || activeEquipment != null || state.searchQuery.isNotEmpty()

    Scaffold(
        containerColor = Color(0xFF111111),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF111111)
                ),
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                title = {
                    Column {
                        Text(
                            text = if (selectionMode) "Select Exercises" else "Exercise Library",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = formatPlural(state.exercises.size, "exercise", "exercises"),
                            style = MaterialTheme.typography.bodySmall,
                            color = RowexMuted
                        )
                    }
                },
                actions = {
                    Button(
                        onClick = { showCreateCustomSheet = true },
                        colors = ButtonDefaults.buttonColors(containerColor = RowexAccent, contentColor = RowexOnAccent),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(50)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = RowexOnAccent, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Custom", color = RowexOnAccent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Search Input Box
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = viewModel::onSearchQueryChanged,
                    placeholder = { Text("Search exercises or muscle groups…", color = Color(0x66FFFFFF)) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = RowexMuted) },
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onSearchQueryChanged("") }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear search", tint = RowexMuted)
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = RowexSurface,
                        unfocusedContainerColor = RowexSurface,
                        focusedBorderColor = RowexAccent,
                        unfocusedBorderColor = RowexBorder,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(50),
                    singleLine = true
                )

                // Filter Row (Favorites + Muscle Group Pill + Equipment Pill)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Favorites Toggle Chip
                    LimeFilterChip(
                        selected = state.favoritesOnly,
                        onClick = {
                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                            viewModel.toggleFavoritesOnly()
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = if (state.favoritesOnly) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = null,
                                tint = if (state.favoritesOnly) RowexOnAccent else RowexMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text("Favorites") }
                    )

                    // Muscle Group Pill
                    Surface(
                        onClick = {
                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                            showMuscleSheet = true
                        },
                        shape = RoundedCornerShape(50),
                        color = if (activeMuscle != null) Color(0x33D8FF9C) else RowexSurface,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (activeMuscle != null) RowexAccent else RowexBorder
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = activeMuscle ?: "All Muscles",
                                fontSize = 13.sp,
                                fontWeight = if (activeMuscle != null) FontWeight.Bold else FontWeight.Medium,
                                color = if (activeMuscle != null) RowexAccent else Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            if (activeMuscle != null) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear Muscle Filter",
                                    tint = RowexAccent,
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clickable {
                                            viewModel.onMuscleGroupSelected(null)
                                        }
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = RowexMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    // Equipment Pill
                    Surface(
                        onClick = {
                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                            showEquipmentSheet = true
                        },
                        shape = RoundedCornerShape(50),
                        color = if (activeEquipment != null) Color(0x33D8FF9C) else RowexSurface,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (activeEquipment != null) RowexAccent else RowexBorder
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = activeEquipment ?: "All Equipment",
                                fontSize = 13.sp,
                                fontWeight = if (activeEquipment != null) FontWeight.Bold else FontWeight.Medium,
                                color = if (activeEquipment != null) RowexAccent else Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            if (activeEquipment != null) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear Equipment Filter",
                                    tint = RowexAccent,
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clickable {
                                            viewModel.onEquipmentSelected(null)
                                        }
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = RowexMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                when {
                    state.isLoading -> {
                        RowexLoadingState(message = "Loading exercise library…")
                    }

                    state.exercises.isEmpty() -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(24.dp)
                            ) {
                                Text("No exercises found", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = if (isAnyFilterActive) "Try resetting your active filters or create a custom exercise." else "No exercises match your search query.",
                                    color = RowexMuted,
                                    fontSize = 14.sp,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(16.dp))
                                Button(
                                    onClick = viewModel::resetAllFilters,
                                    colors = ButtonDefaults.buttonColors(containerColor = RowexAccent, contentColor = RowexOnAccent),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text("Reset Filters", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 8.dp,
                                bottom = 120.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(state.exercises, key = { it.id }) { exercise ->
                                ExerciseCard(
                                    exercise = exercise,
                                    selected = exercise.id in selectedIds,
                                    selectionMode = selectionMode,
                                    onClick = {
                                        if (selectionMode) {
                                            if (exercise.id in selectedIds) selectedIds.remove(exercise.id)
                                            else selectedIds.add(exercise.id)
                                        } else {
                                            selectedExerciseForDetail = exercise
                                        }
                                    },
                                    onOpenDetail = {
                                        selectedExerciseForDetail = exercise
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
                    colors = ButtonDefaults.buttonColors(containerColor = RowexAccent, contentColor = RowexOnAccent),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp)
                        .height(54.dp)
                ) {
                    Text(
                        "Add ${formatPlural(selectedIds.size, "Exercise", "Exercises")}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    // Modal Bottom Sheet Grid for Muscle Groups
    if (showMuscleSheet) {
        ModalBottomSheet(
            onDismissRequest = { showMuscleSheet = false },
            containerColor = GlassTokens.Overlay.containerColor,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Select Muscle Group", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    if (isAnyFilterActive) {
                        TextButton(onClick = {
                            viewModel.resetAllFilters()
                            showMuscleSheet = false
                        }) {
                            Text("Reset All", color = RowexAccent, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                HorizontalDivider(color = RowexBorder)

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    viewModel.muscleCategories.chunked(2).forEach { rowItems ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            rowItems.forEach { cat ->
                                val displayName = if (cat == "All Muscles") "All Muscles" else cat
                                val rawMuscleKey = if (cat == "All Muscles") null else cat
                                val count = state.muscleCounts[cat] ?: 0
                                val isSelected = (rawMuscleKey == null && state.selectedMuscleGroup == null) ||
                                    (rawMuscleKey != null && state.selectedMuscleGroup.equals(rawMuscleKey, ignoreCase = true))

                                Surface(
                                    onClick = {
                                        if (count > 0 || cat == "All Muscles") {
                                            viewModel.onMuscleGroupSelected(rawMuscleKey)
                                            showMuscleSheet = false
                                        }
                                    },
                                    enabled = count > 0 || cat == "All Muscles",
                                    shape = RoundedCornerShape(50),
                                    color = if (isSelected) Color(0x33D8FF9C) else RowexBorder,
                                    border = BorderStroke(
                                        width = 1.dp,
                                        color = if (isSelected) RowexAccent else RowexBorder
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .alpha(if (count > 0 || cat == "All Muscles") 1f else 0.4f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = displayName,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isSelected) RowexAccent else Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "($count)",
                                            fontSize = 12.sp,
                                            color = if (isSelected) RowexAccent else RowexMuted
                                        )
                                    }
                                }
                            }
                            if (rowItems.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal Bottom Sheet Grid for Equipment
    if (showEquipmentSheet) {
        ModalBottomSheet(
            onDismissRequest = { showEquipmentSheet = false },
            containerColor = GlassTokens.Overlay.containerColor,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Select Equipment", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    if (isAnyFilterActive) {
                        TextButton(onClick = {
                            viewModel.resetAllFilters()
                            showEquipmentSheet = false
                        }) {
                            Text("Reset All", color = RowexAccent, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                HorizontalDivider(color = RowexBorder)

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    viewModel.equipmentCategories.chunked(2).forEach { rowItems ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            rowItems.forEach { cat ->
                                val displayName = if (cat == "All Equipment") "All Equipment" else cat
                                val rawEquipKey = if (cat == "All Equipment") null else cat
                                val count = state.equipmentCounts[cat] ?: 0
                                val isSelected = (rawEquipKey == null && state.selectedEquipment == null) ||
                                    (rawEquipKey != null && state.selectedEquipment.equals(rawEquipKey, ignoreCase = true))

                                Surface(
                                    onClick = {
                                        if (count > 0 || cat == "All Equipment") {
                                            viewModel.onEquipmentSelected(rawEquipKey)
                                            showEquipmentSheet = false
                                        }
                                    },
                                    enabled = count > 0 || cat == "All Equipment",
                                    shape = RoundedCornerShape(50),
                                    color = if (isSelected) Color(0x33D8FF9C) else RowexBorder,
                                    border = BorderStroke(
                                        width = 1.dp,
                                        color = if (isSelected) RowexAccent else RowexBorder
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .alpha(if (count > 0 || cat == "All Equipment") 1f else 0.4f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = displayName,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isSelected) RowexAccent else Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "($count)",
                                            fontSize = 12.sp,
                                            color = if (isSelected) RowexAccent else RowexMuted
                                        )
                                    }
                                }
                            }
                            if (rowItems.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateCustomSheet) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { showCreateCustomSheet = false },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            com.example.rowex.ui.exercises.builder.CustomExerciseBuilderScreen(
                initialState = exerciseToEdit?.toCustomBuilderState() ?: CustomBuilderUiState(),
                onDismiss = {
                    showCreateCustomSheet = false
                    exerciseToEdit = null
                },
                onSaveExercise = { builderState ->
                    viewModel.saveCustomExercise(builderState)
                    showCreateCustomSheet = false
                    exerciseToEdit = null
                }
            )
        }
    }

    selectedExerciseForDetail?.let { exercise ->
        ExerciseDetailSheet(
            exercise = exercise,
            onToggleFavorite = {
                viewModel.toggleFavorite(exercise.id, exercise.isFavorite)
            },
            onEditCustom = if (exercise.isCustom) {
                {
                    selectedExerciseForDetail = null
                    exerciseToEdit = exercise
                    showCreateCustomSheet = true
                }
            } else null,
            onDeleteCustom = if (exercise.isCustom) {
                {
                    selectedExerciseForDetail = null
                    exerciseToDelete = exercise
                }
            } else null,
            onDismiss = { selectedExerciseForDetail = null }
        )
    }

    exerciseToDelete?.let { exercise ->
        RowexConfirmDialog(
            title = stringResource(R.string.delete_custom_exercise_title),
            message = stringResource(R.string.delete_custom_exercise_message, exercise.name),
            confirmLabel = stringResource(R.string.action_delete),
            isDestructive = true,
            onConfirm = {
                viewModel.deleteCustomExercise(exercise.id)
                exerciseToDelete = null
            },
            onDismiss = { exerciseToDelete = null }
        )
    }
}

@Composable
private fun ExerciseCard(
    exercise: Exercise,
    selected: Boolean,
    selectionMode: Boolean,
    onClick: () -> Unit,
    onOpenDetail: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    GlassCard(
        onClick = onClick,
        borderColor = if (selected) RowexAccent else RowexBorder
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
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RowexBadge(
                        text = exercise.primaryMuscleGroup.displayName,
                        containerColor = RowexBorder,
                        contentColor = RowexMuted
                    )
                    RowexBadge(
                        text = exercise.equipment.displayName,
                        containerColor = RowexBorder,
                        contentColor = RowexMuted
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onOpenDetail) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Exercise Details",
                        tint = RowexMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }

                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (exercise.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (exercise.isFavorite) RowexAccent else RowexMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }

                if (selectionMode) {
                    Box(
                        modifier = Modifier
                            .padding(start = 4.dp)
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(if (selected) RowexAccent else RowexBorder)
                            .border(1.dp, if (selected) RowexAccent else RowexBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = RowexOnAccent,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
