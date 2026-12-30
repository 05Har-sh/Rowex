package com.example.rowex.ui.exercises.builder

import androidx.annotation.StringRes
import com.example.rowex.R

enum class BuilderExerciseType(
    @StringRes val labelRes: Int,
    @StringRes val badgeRes: Int,
    @StringRes val examplesRes: Int,
    val defaultMetrics: List<BuilderTrackingMetric>,
    val defaultBwMode: BuilderBodyweightMode?
) {
    WEIGHTED(
        labelRes = R.string.type_weighted,
        badgeRes = R.string.type_weighted_badge,
        examplesRes = R.string.type_weighted_examples,
        defaultMetrics = listOf(BuilderTrackingMetric.WEIGHT, BuilderTrackingMetric.REPS),
        defaultBwMode = null
    ),
    BODYWEIGHT(
        labelRes = R.string.type_bodyweight,
        badgeRes = R.string.type_bodyweight_badge,
        examplesRes = R.string.type_bodyweight_examples,
        defaultMetrics = listOf(BuilderTrackingMetric.REPS),
        defaultBwMode = BuilderBodyweightMode.PURE
    ),
    TIMED(
        labelRes = R.string.type_timed,
        badgeRes = R.string.type_timed_badge,
        examplesRes = R.string.type_timed_examples,
        defaultMetrics = listOf(BuilderTrackingMetric.DURATION),
        defaultBwMode = null
    ),
    DISTANCE(
        labelRes = R.string.type_distance,
        badgeRes = R.string.type_distance_badge,
        examplesRes = R.string.type_distance_examples,
        defaultMetrics = listOf(BuilderTrackingMetric.DISTANCE, BuilderTrackingMetric.DURATION),
        defaultBwMode = null
    ),
    ASSISTED(
        labelRes = R.string.type_assisted,
        badgeRes = R.string.type_assisted_badge,
        examplesRes = R.string.type_assisted_examples,
        defaultMetrics = listOf(BuilderTrackingMetric.REPS, BuilderTrackingMetric.ASSISTANCE),
        defaultBwMode = BuilderBodyweightMode.ASSISTED
    ),
    OTHER(
        labelRes = R.string.type_other,
        badgeRes = R.string.type_other_badge,
        examplesRes = R.string.type_other_examples,
        defaultMetrics = listOf(BuilderTrackingMetric.REPS),
        defaultBwMode = null
    )
}

enum class BuilderBodyweightMode(@StringRes val labelRes: Int) {
    PURE(R.string.bw_mode_pure),
    ADDED(R.string.bw_mode_added),
    ASSISTED(R.string.bw_mode_assisted)
}

enum class BuilderTrackingMetric(
    @StringRes val pillLabelRes: Int,
    val columnCode: String,
    val sampleValue: String
) {
    WEIGHT(R.string.metric_weight, "KG", "15"),
    REPS(R.string.metric_reps, "REPS", "8"),
    DURATION(R.string.metric_duration, "TIME", "0:45"),
    DISTANCE(R.string.metric_distance, "DIST", "1.2 km"),
    ASSISTANCE(R.string.metric_assistance, "-KG", "20");

    fun summaryLabel(exerciseType: BuilderExerciseType): String = when {
        this == WEIGHT && exerciseType == BuilderExerciseType.BODYWEIGHT -> "+Weight"
        this == WEIGHT -> "Weight"
        this == REPS -> "Reps"
        this == DURATION -> "Duration"
        this == DISTANCE -> "Distance"
        this == ASSISTANCE -> "Assistance"
        else -> name
    }

    fun previewCode(exerciseType: BuilderExerciseType): String =
        if (this == WEIGHT && exerciseType == BuilderExerciseType.BODYWEIGHT) "+KG" else columnCode
}

enum class BuilderMuscleSelectionMode {
    PRIMARY,
    SECONDARY
}

enum class BuilderMuscleGroup(
    @StringRes val labelRes: Int,
    @StringRes val allLabelRes: Int,
    val displayName: String,
    val subgroups: List<String>
) {
    CHEST(
        labelRes = R.string.muscle_chest,
        allLabelRes = R.string.muscle_all_chest,
        displayName = "Chest",
        subgroups = listOf("Upper Chest", "Middle Chest", "Lower Chest")
    ),
    BACK(
        labelRes = R.string.muscle_back,
        allLabelRes = R.string.muscle_all_back,
        displayName = "Back",
        subgroups = listOf("Lats", "Upper Back", "Lower Back")
    ),
    SHOULDERS(
        labelRes = R.string.muscle_shoulders,
        allLabelRes = R.string.muscle_all_shoulders,
        displayName = "Shoulders",
        subgroups = listOf("Front Delts", "Side Delts", "Rear Delts")
    ),
    ARMS(
        labelRes = R.string.muscle_arms,
        allLabelRes = R.string.muscle_all_arms,
        displayName = "Arms",
        subgroups = listOf("Biceps", "Triceps", "Forearms")
    ),
    CORE(
        labelRes = R.string.muscle_core,
        allLabelRes = R.string.muscle_all_core,
        displayName = "Core",
        subgroups = listOf("Abs", "Obliques")
    ),
    LEGS(
        labelRes = R.string.muscle_legs,
        allLabelRes = R.string.muscle_all_legs,
        displayName = "Legs",
        subgroups = listOf("Quads", "Hamstrings", "Glutes", "Calves")
    )
}

val DEFAULT_BUILDER_EQUIPMENT_OPTIONS = listOf(
    "Barbell",
    "Dumbbell",
    "Machine",
    "Cable",
    "Kettlebell",
    "Pull-up Bar",
    "Bands",
    "None"
)

data class CustomBuilderUiState(
    val editingId: String? = null,
    val name: String = "",
    val nameError: Boolean = false,
    val type: BuilderExerciseType = BuilderExerciseType.WEIGHTED,
    val bodyweightMode: BuilderBodyweightMode? = null,
    val metrics: List<BuilderTrackingMetric> = listOf(BuilderTrackingMetric.WEIGHT, BuilderTrackingMetric.REPS),
    val customMetrics: List<String> = emptyList(),
    val customMetricDraft: String = "",
    val muscleMode: BuilderMuscleSelectionMode = BuilderMuscleSelectionMode.PRIMARY,
    val primaryMuscles: Set<BuilderMuscleGroup> = setOf(BuilderMuscleGroup.CHEST),
    val secondaryMuscles: Set<BuilderMuscleGroup> = emptySet(),
    val subgroups: Set<String> = emptySet(),
    val showSubgroups: Boolean = true,
    val equipmentOptions: List<String> = DEFAULT_BUILDER_EQUIPMENT_OPTIONS,
    val selectedEquipment: String = "Dumbbell",
    val showCustomEquipmentInput: Boolean = false,
    val customEquipmentDraft: String = "",
    val unilateral: Boolean = false
) {
    val activeMetricCount: Int get() = metrics.size + customMetrics.size
    val isEditing: Boolean get() = editingId != null
    val showsBodyweightOptions: Boolean
        get() = type == BuilderExerciseType.BODYWEIGHT || type == BuilderExerciseType.ASSISTED
    val showsCustomMetricInput: Boolean
        get() = type == BuilderExerciseType.OTHER
}
