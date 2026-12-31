package com.example.rowex.ui.exercises

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rowex.domain.model.Difficulty
import com.example.rowex.domain.model.EquipmentCategory
import com.example.rowex.domain.model.Exercise
import com.example.rowex.domain.model.ExerciseCategory
import com.example.rowex.domain.model.Mechanics
import com.example.rowex.domain.model.MuscleGroup
import com.example.rowex.domain.model.TrackingType
import com.example.rowex.domain.repository.ExerciseRepository
import com.example.rowex.ui.exercises.builder.BuilderBodyweightMode
import com.example.rowex.ui.exercises.builder.BuilderExerciseType
import com.example.rowex.ui.exercises.builder.BuilderMuscleGroup
import com.example.rowex.ui.exercises.builder.BuilderTrackingMetric
import com.example.rowex.ui.exercises.builder.CustomBuilderUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class ExerciseLibraryUiState(
    val exercises: List<Exercise> = emptyList(),
    val searchQuery: String = "",
    val favoritesOnly: Boolean = false,
    val selectedMuscleGroup: String? = null,
    val selectedEquipment: String? = null,
    val muscleCounts: Map<String, Int> = emptyMap(),
    val equipmentCounts: Map<String, Int> = emptyMap(),
    val isLoading: Boolean = false
)

@HiltViewModel
class ExerciseLibraryViewModel @Inject constructor(
    private val exerciseRepository: ExerciseRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _favoritesOnly = MutableStateFlow(false)
    private val _selectedMuscleGroup = MutableStateFlow<String?>(null)
    private val _selectedEquipment = MutableStateFlow<String?>(null)

    val muscleCategories = listOf("All Muscles", "Chest", "Back", "Shoulders", "Arms", "Legs", "Glutes", "Core", "Full Body", "Cardio")
    val equipmentCategories = listOf("All Equipment", "Barbell", "Dumbbell", "Cable", "Machine", "Bodyweight", "Kettlebell", "Other")

    val uiState: StateFlow<ExerciseLibraryUiState> = combine(
        exerciseRepository.getAllExercises(),
        _searchQuery,
        _favoritesOnly,
        _selectedMuscleGroup,
        _selectedEquipment
    ) { rawExercises, query, favs, muscle, equip ->

        // Muscle Counts (query + favs + equipment, ignoring muscle)
        val muscleBase = rawExercises.filter { ex ->
            val matchesQuery = query.isBlank() || ex.name.contains(query, ignoreCase = true) || ex.primaryMuscleGroup.displayName.contains(query, ignoreCase = true)
            val matchesFav = !favs || ex.isFavorite
            val matchesEquip = equip == null || ex.equipment.displayName.equals(equip, ignoreCase = true) || (equip == "Other" && isOtherEquipment(ex.equipment.displayName))
            matchesQuery && matchesFav && matchesEquip
        }
        val mCounts = muscleCategories.associateWith { mCat ->
            if (mCat == "All Muscles") muscleBase.size
            else muscleBase.count { matchesMuscleCategory(it.primaryMuscleGroup.displayName, mCat) }
        }

        // Equipment Counts (query + favs + muscle, ignoring equipment)
        val equipBase = rawExercises.filter { ex ->
            val matchesQuery = query.isBlank() || ex.name.contains(query, ignoreCase = true) || ex.primaryMuscleGroup.displayName.contains(query, ignoreCase = true)
            val matchesFav = !favs || ex.isFavorite
            val matchesMuscle = muscle == null || matchesMuscleCategory(ex.primaryMuscleGroup.displayName, muscle)
            matchesQuery && matchesFav && matchesMuscle
        }
        val eCounts = equipmentCategories.associateWith { eCat ->
            if (eCat == "All Equipment") equipBase.size
            else if (eCat == "Other") equipBase.count { isOtherEquipment(it.equipment.displayName) }
            else equipBase.count { it.equipment.displayName.equals(eCat, ignoreCase = true) }
        }

        // Filtered Exercises (all filters combined)
        val filtered = rawExercises.filter { ex ->
            val matchesQuery = query.isBlank() || ex.name.contains(query, ignoreCase = true) || ex.primaryMuscleGroup.displayName.contains(query, ignoreCase = true)
            val matchesFav = !favs || ex.isFavorite
            val matchesMuscle = muscle == null || matchesMuscleCategory(ex.primaryMuscleGroup.displayName, muscle)
            val matchesEquip = equip == null || ex.equipment.displayName.equals(equip, ignoreCase = true) || (equip == "Other" && isOtherEquipment(ex.equipment.displayName))
            matchesQuery && matchesFav && matchesMuscle && matchesEquip
        }

        ExerciseLibraryUiState(
            exercises = filtered,
            searchQuery = query,
            favoritesOnly = favs,
            selectedMuscleGroup = muscle,
            selectedEquipment = equip,
            muscleCounts = mCounts,
            equipmentCounts = eCounts,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ExerciseLibraryUiState(isLoading = true)
    )

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun toggleFavoritesOnly() {
        _favoritesOnly.value = !_favoritesOnly.value
    }

    fun onMuscleGroupSelected(muscle: String?) {
        _selectedMuscleGroup.value = muscle
    }

    fun onEquipmentSelected(equip: String?) {
        _selectedEquipment.value = equip
    }

    fun resetAllFilters() {
        _favoritesOnly.value = false
        _selectedMuscleGroup.value = null
        _selectedEquipment.value = null
        _searchQuery.value = ""
    }

    fun toggleFavorite(exerciseId: String, currentFavorite: Boolean) {
        viewModelScope.launch {
            exerciseRepository.toggleFavorite(exerciseId, !currentFavorite)
        }
    }

    fun saveCustomExercise(builderState: CustomBuilderUiState) {
        viewModelScope.launch {
            val name = builderState.name.trim()
            if (name.isBlank()) return@launch

            val existing = builderState.editingId?.let { exerciseRepository.getExerciseById(it) }
            if (builderState.editingId != null && existing?.isCustom != true) return@launch
            exerciseRepository.insertExercise(builderState.toExercise(name, existing))
        }
    }

    fun deleteCustomExercise(exerciseId: String) {
        viewModelScope.launch {
            exerciseRepository.deleteCustomExercise(exerciseId)
        }
    }

    private fun isOtherEquipment(eqDisplayName: String): Boolean {
        val standard = setOf("Barbell", "Dumbbell", "Cable", "Machine", "Bodyweight", "Kettlebell")
        return !standard.contains(eqDisplayName)
    }

    private fun CustomBuilderUiState.toExercise(name: String, existing: Exercise?): Exercise {
        val primaryBuilderGroup = primaryMuscles.firstOrNull() ?: BuilderMuscleGroup.CHEST
        val primaryMuscle = when (primaryBuilderGroup) {
            BuilderMuscleGroup.ARMS ->
                if (subgroups.any { it.contains("triceps", ignoreCase = true) }) MuscleGroup.TRICEPS
                else MuscleGroup.BICEPS
            BuilderMuscleGroup.LEGS ->
                if (subgroups.any { it.contains("glute", ignoreCase = true) }) MuscleGroup.GLUTES
                else MuscleGroup.LEGS
            BuilderMuscleGroup.CHEST -> MuscleGroup.CHEST
            BuilderMuscleGroup.BACK -> MuscleGroup.BACK
            BuilderMuscleGroup.SHOULDERS -> MuscleGroup.SHOULDERS
            BuilderMuscleGroup.CORE -> MuscleGroup.CORE
        }
        val trackingType = when (type) {
            BuilderExerciseType.WEIGHTED ->
                if (unilateral) TrackingType.WEIGHT_REPS_EACH else TrackingType.WEIGHT_REPS
            BuilderExerciseType.BODYWEIGHT -> when (bodyweightMode) {
                BuilderBodyweightMode.ADDED -> TrackingType.WEIGHT_REPS
                BuilderBodyweightMode.ASSISTED -> TrackingType.ASSISTED_BW_REPS
                else -> TrackingType.BW_REPS
            }
            BuilderExerciseType.TIMED -> TrackingType.DURATION
            BuilderExerciseType.DISTANCE -> TrackingType.CARDIO_RUN
            BuilderExerciseType.ASSISTED -> TrackingType.ASSISTED_BW_REPS
            BuilderExerciseType.OTHER ->
                if (metrics.contains(BuilderTrackingMetric.DURATION)) TrackingType.DURATION
                else TrackingType.WEIGHT_REPS
        }
        val equipment = EquipmentCategory.entries.firstOrNull {
            it.displayName.equals(selectedEquipment, ignoreCase = true)
        } ?: when (selectedEquipment.trim().lowercase()) {
            "bands" -> EquipmentCategory.RESISTANCE_BAND
            "none" -> EquipmentCategory.BODYWEIGHT
            else -> EquipmentCategory.OTHER
        }
        val category = if (type == BuilderExerciseType.DISTANCE) {
            ExerciseCategory.CARDIO
        } else {
            runCatching { ExerciseCategory.valueOf(primaryMuscle.name) }
                .getOrDefault(ExerciseCategory.FULL_BODY)
        }

        return Exercise(
            id = existing?.id ?: editingId ?: "custom_${UUID.randomUUID()}",
            name = name,
            primaryMuscleGroup = primaryMuscle,
            secondaryMuscles = secondaryMuscles.mapNotNull { group ->
                when (group) {
                    BuilderMuscleGroup.ARMS -> MuscleGroup.BICEPS
                    BuilderMuscleGroup.LEGS -> MuscleGroup.LEGS
                    BuilderMuscleGroup.CHEST -> MuscleGroup.CHEST
                    BuilderMuscleGroup.BACK -> MuscleGroup.BACK
                    BuilderMuscleGroup.SHOULDERS -> MuscleGroup.SHOULDERS
                    BuilderMuscleGroup.CORE -> MuscleGroup.CORE
                }
            }.filterNot { it == primaryMuscle }.distinct(),
            equipment = equipment,
            category = category,
            instructions = subgroups.joinToString(", "),
            trackingType = trackingType,
            isFavorite = existing?.isFavorite ?: false,
            isRecentlyUsed = existing?.isRecentlyUsed ?: false,
            aliases = customMetrics,
            primaryMuscles = primaryMuscles.map { it.displayName },
            mechanics = existing?.mechanics ?: Mechanics.COMPOUND,
            difficulty = existing?.difficulty ?: Difficulty.BEG,
            isUnilateral = unilateral,
            volumeMultiplier = if (unilateral) 2 else 1,
            supports1RM = type == BuilderExerciseType.WEIGHTED,
            defaultRestSec = existing?.defaultRestSec ?: 90,
            howTo = existing?.howTo.orEmpty(),
            commonMistakes = existing?.commonMistakes.orEmpty(),
            breathingCue = existing?.breathingCue.orEmpty(),
            alternativeIds = existing?.alternativeIds.orEmpty(),
            isCustom = true,
            equipmentLabel = selectedEquipment.takeIf { equipment == EquipmentCategory.OTHER }
        )
    }

    private fun matchesMuscleCategory(muscleDisplayName: String, selectedCategory: String): Boolean {
        if (selectedCategory.equals("Arms", ignoreCase = true)) {
            return muscleDisplayName.equals("Biceps", ignoreCase = true) ||
                muscleDisplayName.equals("Triceps", ignoreCase = true) ||
                muscleDisplayName.equals("Arms", ignoreCase = true)
        }
        return muscleDisplayName.equals(selectedCategory, ignoreCase = true)
    }
}

internal fun Exercise.toCustomBuilderState(): CustomBuilderUiState {
    val builderType = when (trackingType) {
        TrackingType.ASSISTED_BW_REPS -> BuilderExerciseType.ASSISTED
        TrackingType.BW_REPS -> BuilderExerciseType.BODYWEIGHT
        TrackingType.DURATION -> BuilderExerciseType.TIMED
        TrackingType.CARDIO_RUN,
        TrackingType.CARDIO_CYCLE,
        TrackingType.CARDIO_SWIM,
        TrackingType.CARDIO_ROW,
        TrackingType.CARDIO_STAIRS,
        TrackingType.CARDIO_HIIT,
        TrackingType.WEIGHTED_DISTANCE -> BuilderExerciseType.DISTANCE
        else -> if (equipment == EquipmentCategory.BODYWEIGHT) {
            BuilderExerciseType.BODYWEIGHT
        } else {
            BuilderExerciseType.WEIGHTED
        }
    }
    val primaryGroup = when (primaryMuscleGroup) {
        MuscleGroup.BICEPS, MuscleGroup.TRICEPS -> BuilderMuscleGroup.ARMS
        MuscleGroup.LEGS, MuscleGroup.GLUTES -> BuilderMuscleGroup.LEGS
        MuscleGroup.BACK -> BuilderMuscleGroup.BACK
        MuscleGroup.SHOULDERS -> BuilderMuscleGroup.SHOULDERS
        MuscleGroup.CORE -> BuilderMuscleGroup.CORE
        else -> BuilderMuscleGroup.CHEST
    }
    val equipmentDisplayName = equipmentLabel ?: equipment.displayName
    val equipmentOptions = (com.example.rowex.ui.exercises.builder.DEFAULT_BUILDER_EQUIPMENT_OPTIONS +
        equipmentDisplayName).distinct()
    val normalizedInstructions = instructions.split(",").map { it.trim() }.filter { it.isNotBlank() }

    return CustomBuilderUiState(
        editingId = id,
        name = name,
        type = builderType,
        bodyweightMode = when (trackingType) {
            TrackingType.ASSISTED_BW_REPS -> BuilderBodyweightMode.ASSISTED
            TrackingType.WEIGHT_REPS -> if (equipment == EquipmentCategory.BODYWEIGHT) BuilderBodyweightMode.ADDED else null
            else -> BuilderBodyweightMode.PURE.takeIf { builderType == BuilderExerciseType.BODYWEIGHT }
        },
        metrics = when (builderType) {
            BuilderExerciseType.WEIGHTED -> listOf(BuilderTrackingMetric.WEIGHT, BuilderTrackingMetric.REPS)
            BuilderExerciseType.BODYWEIGHT -> if (trackingType == TrackingType.WEIGHT_REPS) {
                listOf(BuilderTrackingMetric.REPS, BuilderTrackingMetric.WEIGHT)
            } else {
                listOf(BuilderTrackingMetric.REPS)
            }
            BuilderExerciseType.TIMED -> listOf(BuilderTrackingMetric.DURATION)
            BuilderExerciseType.DISTANCE -> listOf(BuilderTrackingMetric.DISTANCE, BuilderTrackingMetric.DURATION)
            BuilderExerciseType.ASSISTED -> listOf(BuilderTrackingMetric.REPS, BuilderTrackingMetric.ASSISTANCE)
            BuilderExerciseType.OTHER -> listOf(BuilderTrackingMetric.REPS)
        },
        customMetrics = aliases,
        primaryMuscles = setOf(primaryGroup),
        secondaryMuscles = secondaryMuscles.mapNotNull { group ->
            when (group) {
                MuscleGroup.BICEPS, MuscleGroup.TRICEPS -> BuilderMuscleGroup.ARMS
                MuscleGroup.LEGS, MuscleGroup.GLUTES -> BuilderMuscleGroup.LEGS
                MuscleGroup.BACK -> BuilderMuscleGroup.BACK
                MuscleGroup.SHOULDERS -> BuilderMuscleGroup.SHOULDERS
                MuscleGroup.CORE -> BuilderMuscleGroup.CORE
                MuscleGroup.CHEST -> BuilderMuscleGroup.CHEST
                else -> null
            }
        }.toSet() - primaryGroup,
        subgroups = normalizedInstructions.toSet(),
        equipmentOptions = equipmentOptions,
        selectedEquipment = equipmentDisplayName,
        showCustomEquipmentInput = equipment == EquipmentCategory.OTHER,
        customEquipmentDraft = "",
        unilateral = isUnilateral
    )
}
