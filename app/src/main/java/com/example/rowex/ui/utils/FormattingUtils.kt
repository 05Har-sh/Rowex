package com.example.rowex.ui.utils

import android.content.Context
import android.text.format.DateFormat
import com.example.rowex.domain.model.MuscleGroup
import com.example.rowex.domain.model.WorkoutExercise
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

fun formatCount(count: Int, singular: String, plural: String): String {
    return "$count ${if (count == 1) singular else plural}"
}

fun formatPlural(count: Int, singular: String, plural: String): String {
    return formatCount(count, singular, plural)
}

fun formatLocaleDateTime(context: Context, epochMs: Long): String {
    val date = Date(epochMs)
    val is24 = DateFormat.is24HourFormat(context)
    val pattern = if (is24) "EEE, MMM d, yyyy · HH:mm" else "EEE, MMM d, yyyy · h:mm a"
    return SimpleDateFormat(pattern, Locale.getDefault()).format(date)
}

fun formatLocaleDate(context: Context, epochMs: Long): String {
    val date = Date(epochMs)
    return SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(date)
}

fun generateSmartWorkoutName(exercises: List<WorkoutExercise>): String {
    if (exercises.isEmpty()) {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 5..11 -> "Morning Workout"
            in 12..16 -> "Afternoon Workout"
            in 17..22 -> "Evening Workout"
            else -> "Night Session"
        }
    }

    val muscleGroups = exercises.map { it.primaryMuscleGroup }.toSet()

    val isPush = muscleGroups.contains(MuscleGroup.CHEST) || muscleGroups.contains(MuscleGroup.SHOULDERS) || muscleGroups.contains(MuscleGroup.TRICEPS)
    val isPull = muscleGroups.contains(MuscleGroup.BACK) || muscleGroups.contains(MuscleGroup.BICEPS)
    val isLegs = muscleGroups.contains(MuscleGroup.LEGS) || muscleGroups.contains(MuscleGroup.GLUTES) || muscleGroups.contains(MuscleGroup.CORE)

    if (isPush && !isPull && !isLegs) return "Push Session"
    if (isPull && !isPush && !isLegs) return "Pull Session"
    if (isLegs && !isPush && !isPull) return "Leg Day"
    if (isPush && isPull) return "Upper Body Session"

    val primaryNames = exercises.take(2).map { it.exerciseName }
    return primaryNames.joinToString(" & ")
}

const val KG_TO_LBS = 2.20462
const val METERS_PER_MILE = 1609.344

fun kgToDisplayWeight(weightKg: Double, weightUnit: String): Double {
    return if (weightUnit == "lbs") weightKg * KG_TO_LBS else weightKg
}

fun displayWeightToKg(displayWeight: Double, weightUnit: String): Double {
    return if (weightUnit == "lbs") displayWeight / KG_TO_LBS else displayWeight
}

fun metersToDisplayDistance(meters: Double, distanceUnit: String): Double {
    return if (distanceUnit == "miles") meters / METERS_PER_MILE else meters / 1000.0
}

fun displayDistanceToMeters(displayDist: Double, distanceUnit: String): Double {
    return if (distanceUnit == "miles") displayDist * METERS_PER_MILE else displayDist * 1000.0
}

fun distanceShortLabel(distanceUnit: String): String {
    return if (distanceUnit == "miles") "mi" else "km"
}

fun formatDurationTimer(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    val hrs = safe / 3600
    val mins = (safe % 3600) / 60
    val secs = safe % 60
    return if (hrs > 0) {
        String.format(Locale.US, "%d:%02d:%02d", hrs, mins, secs)
    } else {
        String.format(Locale.US, "%02d:%02d", mins, secs)
    }
}

