package com.example.rowex.ui.exercises

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rowex.domain.model.Exercise
import com.example.rowex.ui.components.RowexBadge
import com.example.rowex.ui.components.RowexEmptyState
import com.example.rowex.ui.components.RowexLoadingState
import com.example.rowex.ui.theme.RowexThemeTokens
import com.example.rowex.ui.utils.formatPlural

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

    var showMuscleSheet by remember { mutableStateOf(false) }
    var showEquipmentSheet by remember { mutableStateOf(false) }
    var showCreateCustomSheet by remember { mutableStateOf(false) }
    var selectedExerciseForDetail by remember { mutableStateOf<Exercise?>(null) }
    val selectedIds = remember { mutableStateListOf<String>() }

    fun finishSelection() {
        onExercisesSelected(selectedIds.toList())
    }

    val activeMuscle = state.selectedMuscleGroup
    val activeEquipment = state.selectedEquipment
    val isAnyFilterActive = state.favoritesOnly || activeMuscle != null || activeEquipment != null || state.searchQuery.isNotEmpty()

    Scaffold(
        containerColor = Color(0xFF000000),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF000000)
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
                            color = Color(0xFF8E8E93)
                        )
                    }
                },
                actions = {
                    Button(
                        onClick = { showCreateCustomSheet = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2C2C2E)),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = Color(0xFF0A84FF), modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Custom", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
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
                    placeholder = { Text("Search exercises or muscle groups…", color = Color(0xFF636366)) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF8E8E93)) },
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onSearchQueryChanged("") }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear search", tint = Color(0xFF8E8E93))
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFF1C1C1E),
                        unfocusedContainerColor = Color(0xFF1C1C1E),
                        focusedBorderColor = Color(0xFF0A84FF),
                        unfocusedBorderColor = Color(0xFF2C2C2E),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.lg),
                    shape = MaterialTheme.shapes.medium,
                    singleLine = true
                )

                // Fixed, Non-Scrolling Filter Row (Favorites + Muscle Group Pill + Equipment Pill)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.lg),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Favorites Toggle Chip
                    FilterChip(
                        selected = state.favoritesOnly,
                        onClick = {
                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                            viewModel.toggleFavoritesOnly()
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = if (state.favoritesOnly) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = null,
                                tint = if (state.favoritesOnly) Color(0xFFFF3B30) else Color(0xFF8E8E93),
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text("Favorites") }
                    )

                    // Muscle Group Pill (Opens Bottom Sheet Grid)
                    Surface(
                        onClick = {
                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                            showMuscleSheet = true
                        },
                        shape = RoundedCornerShape(20.dp),
                        color = if (activeMuscle != null) Color(0xFF0A84FF).copy(alpha = 0.2f) else Color(0xFF1C1C1E),
                        border = BorderStroke(
                            width = if (activeMuscle != null) 1.5.dp else 1.dp,
                            color = if (activeMuscle != null) Color(0xFF0A84FF) else Color(0xFF2C2C2E)
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = activeMuscle ?: "All Muscles",
                                fontSize = 13.sp,
                                fontWeight = if (activeMuscle != null) FontWeight.Bold else FontWeight.Medium,
                                color = if (activeMuscle != null) Color(0xFF0A84FF) else Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            if (activeMuscle != null) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear Muscle Filter",
                                    tint = Color(0xFF0A84FF),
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
                                    tint = Color(0xFF8E8E93),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    // Equipment Pill (Opens Bottom Sheet Grid)
                    Surface(
                        onClick = {
                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                            showEquipmentSheet = true
                        },
                        shape = RoundedCornerShape(20.dp),
                        color = if (activeEquipment != null) Color(0xFF0A84FF).copy(alpha = 0.2f) else Color(0xFF1C1C1E),
                        border = BorderStroke(
                            width = if (activeEquipment != null) 1.5.dp else 1.dp,
                            color = if (activeEquipment != null) Color(0xFF0A84FF) else Color(0xFF2C2C2E)
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = activeEquipment ?: "All Equipment",
                                fontSize = 13.sp,
                                fontWeight = if (activeEquipment != null) FontWeight.Bold else FontWeight.Medium,
                                color = if (activeEquipment != null) Color(0xFF0A84FF) else Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            if (activeEquipment != null) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear Equipment Filter",
                                    tint = Color(0xFF0A84FF),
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
                                    tint = Color(0xFF8E8E93),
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
                                    color = Color(0xFF8E8E93),
                                    fontSize = 14.sp,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(16.dp))
                                Button(
                                    onClick = viewModel::resetAllFilters,
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0A84FF))
                                ) {
                                    Text("Reset Filters", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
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
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0A84FF)),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = spacing.lg, vertical = spacing.md)
                        .height(54.dp)
                ) {
                    Text(
                        "Add ${formatPlural(selectedIds.size, "Exercise", "Exercises")}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }

    // Modal Bottom Sheet Grid for Muscle Groups
    if (showMuscleSheet) {
        ModalBottomSheet(
            onDismissRequest = { showMuscleSheet = false },
            containerColor = Color(0xFF1C1C1E)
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
                            Text("Reset All", color = Color(0xFF0A84FF), fontWeight = FontWeight.Bold)
                        }
                    }
                }

                HorizontalDivider(color = Color(0xFF2C2C2E))

                // 2-Column Grid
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
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) Color(0xFF0A84FF).copy(alpha = 0.2f) else Color(0xFF2C2C2E),
                                    border = BorderStroke(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) Color(0xFF0A84FF) else Color(0xFF3A3A3C)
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
                                            color = if (isSelected) Color(0xFF0A84FF) else Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "($count)",
                                            fontSize = 12.sp,
                                            color = if (isSelected) Color(0xFF0A84FF) else Color(0xFF8E8E93)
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
            containerColor = Color(0xFF1C1C1E)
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
                            Text("Reset All", color = Color(0xFF0A84FF), fontWeight = FontWeight.Bold)
                        }
                    }
                }

                HorizontalDivider(color = Color(0xFF2C2C2E))

                // 2-Column Grid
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
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) Color(0xFF0A84FF).copy(alpha = 0.2f) else Color(0xFF2C2C2E),
                                    border = BorderStroke(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) Color(0xFF0A84FF) else Color(0xFF3A3A3C)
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
                                            color = if (isSelected) Color(0xFF0A84FF) else Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "($count)",
                                            fontSize = 12.sp,
                                            color = if (isSelected) Color(0xFF0A84FF) else Color(0xFF8E8E93)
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
        CreateCustomExerciseSheet(
            onDismiss = { showCreateCustomSheet = false },
            onCreate = { cName, cCat, cEq, cTrack ->
                showCreateCustomSheet = false
            }
        )
    }

    selectedExerciseForDetail?.let { exercise ->
        ExerciseDetailSheet(
            exercise = exercise,
            onToggleFavorite = {
                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                viewModel.toggleFavorite(exercise.id, exercise.isFavorite)
            },
            onDismiss = { selectedExerciseForDetail = null }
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
    val favScale by animateFloatAsState(
        targetValue = if (exercise.isFavorite) 1.12f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "favScale"
    )

    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = if (selected) Color(0xFF0A84FF).copy(alpha = 0.2f) else Color(0xFF1C1C1E),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) Color(0xFF0A84FF) else Color(0xFF2C2C2E)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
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
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RowexBadge(
                        text = exercise.primaryMuscleGroup.displayName,
                        containerColor = Color(0xFF2C2C2E),
                        contentColor = Color.White
                    )
                    RowexBadge(
                        text = exercise.equipment.displayName,
                        containerColor = Color(0xFF2C2C2E),
                        contentColor = Color(0xFF8E8E93)
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                IconButton(onClick = onOpenDetail, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Details",
                        tint = Color(0xFF8E8E93),
                        modifier = Modifier.size(20.dp)
                    )
                }

                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .size(36.dp)
                        .graphicsLayer {
                            scaleX = favScale
                            scaleY = favScale
                        }
                ) {
                    Icon(
                        imageVector = if (exercise.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (exercise.isFavorite) Color(0xFFFF3B30) else Color(0xFF636366),
                        modifier = Modifier.size(20.dp)
                    )
                }

                if (selectionMode) {
                    Icon(
                        imageVector = if (selected) Icons.Default.Check else Icons.Default.Add,
                        contentDescription = if (selected) "Selected" else "Add",
                        modifier = Modifier.size(24.dp),
                        tint = if (selected) Color(0xFF0A84FF) else Color(0xFF8E8E93)
                    )
                }
            }
        }
    }
}
