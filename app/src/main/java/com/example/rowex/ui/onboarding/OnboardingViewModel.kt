package com.example.rowex.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rowex.domain.model.UserProfile
import com.example.rowex.domain.repository.UserPreferencesRepository
import com.example.rowex.domain.repository.WorkoutSessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject

data class OnboardingUiState(
    val currentStep: Int = 0,
    val nameText: String = "",
    val unitsMode: String = "metric", // "metric" (kg/cm) or "imperial" (lb/in)
    val ageText: String = "",
    val sex: String = "Prefer not", // "Male", "Female", "Prefer not"
    val heightText: String = "",
    val weightText: String = "",
    val topGoal: String = "Build muscle",
    val experienceLevel: String = "Intermediate",
    val daysPerWeek: Int = 4,
    val selectedDays: Set<String> = setOf("M-0", "W-2", "F-4", "S-5"),
    val sessionDuration: String = "60 min",
    val trainLocation: String = "Full gym",
    val selectedPlan: String = "Upper / Lower",
    val reminderDays: Set<String> = setOf("M-0", "W-2", "F-4", "S-5"),
    val reminderTime: String = "18:00",
    val defaultRestSec: Int = 90,
    val restTimerNotif: Boolean = true,
    val workoutNotif: Boolean = true
)

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val sessionRepository: WorkoutSessionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    fun updateName(name: String) {
        _uiState.update { it.copy(nameText = name) }
    }

    fun updateUnitsMode(mode: String) {
        _uiState.update { it.copy(unitsMode = mode) }
    }

    fun updateAge(age: String) {
        _uiState.update { it.copy(ageText = age) }
    }

    fun selectSex(sex: String) {
        _uiState.update { it.copy(sex = sex) }
    }

    fun updateHeight(height: String) {
        _uiState.update { it.copy(heightText = height) }
    }

    fun updateWeight(weight: String) {
        _uiState.update { it.copy(weightText = weight) }
    }

    fun selectGoal(goal: String) {
        _uiState.update { it.copy(topGoal = goal) }
    }

    fun selectExperience(level: String) {
        _uiState.update { it.copy(experienceLevel = level) }
    }

    fun selectDaysPerWeek(days: Int) {
        _uiState.update { it.copy(daysPerWeek = days) }
    }

    fun toggleDaySelection(day: String) {
        _uiState.update { state ->
            val updated = if (state.selectedDays.contains(day)) {
                state.selectedDays - day
            } else {
                state.selectedDays + day
            }
            state.copy(selectedDays = updated, reminderDays = updated)
        }
    }

    fun selectSessionDuration(dur: String) {
        _uiState.update { it.copy(sessionDuration = dur) }
    }

    fun selectTrainLocation(loc: String) {
        _uiState.update { it.copy(trainLocation = loc) }
    }

    fun selectPlan(plan: String) {
        _uiState.update { it.copy(selectedPlan = plan) }
    }

    fun toggleReminderDay(day: String) {
        _uiState.update { state ->
            val updated = if (state.reminderDays.contains(day)) {
                state.reminderDays - day
            } else {
                state.reminderDays + day
            }
            state.copy(reminderDays = updated)
        }
    }

    fun updateReminderTime(time: String) {
        _uiState.update { it.copy(reminderTime = time) }
    }

    fun selectRestSec(sec: Int) {
        _uiState.update { it.copy(defaultRestSec = sec) }
    }

    fun toggleRestTimerNotif(enabled: Boolean) {
        _uiState.update { it.copy(restTimerNotif = enabled) }
    }

    fun toggleWorkoutNotif(enabled: Boolean) {
        _uiState.update { it.copy(workoutNotif = enabled) }
    }

    fun previousStep() {
        if (_uiState.value.currentStep > 0) {
            _uiState.update { it.copy(currentStep = it.currentStep - 1) }
        }
    }

    fun nextStep(onComplete: () -> Unit) {
        val state = _uiState.value
        if (state.currentStep < 7) {
            _uiState.update { it.copy(currentStep = it.currentStep + 1) }
        } else {
            completeOnboarding(onComplete)
        }
    }

    fun completeOnboarding(onComplete: () -> Unit) {
        viewModelScope.launch {
            val state = _uiState.value
            val weightUnit = if (state.unitsMode == "imperial") "lbs" else "kg"
            val heightUnit = if (state.unitsMode == "imperial") "in" else "cm"
            val distanceUnit = if (state.unitsMode == "imperial") "miles" else "kilometers"

            val heightVal = state.heightText.toDoubleOrNull() ?: 0.0
            val weightVal = state.weightText.toDoubleOrNull() ?: 0.0

            val restSec = when (state.sessionDuration) {
                "30 min" -> 60
                "45 min" -> 75
                "60 min" -> 90
                "90 min" -> 120
                else -> state.defaultRestSec
            }

            val username = if (state.nameText.isNotBlank()) {
                state.nameText.lowercase().replace(" ", "") + "0012"
            } else ""

            val ageVal = state.ageText.toIntOrNull() ?: 0

            val profile = UserProfile(
                isOnboardingCompleted = true,
                name = state.nameText.trim(),
                age = ageVal,
                username = username,
                topGoal = state.topGoal,
                gender = state.sex,
                heightValue = heightVal,
                heightUnit = heightUnit,
                weightValue = weightVal,
                weightUnit = weightUnit,
                distanceUnit = distanceUnit,
                defaultRestSeconds = restSec,
                restTimerNotification = state.restTimerNotif,
                workoutNotification = state.workoutNotif
            )
            userPreferencesRepository.saveUserProfile(profile)
            onComplete()
        }
    }

    fun restoreBackup(jsonOrCsvContent: String, onComplete: () -> Unit) {
        viewModelScope.launch {
            try {
                if (jsonOrCsvContent.trim().startsWith("{")) {
                    importJsonString(jsonOrCsvContent)
                } else {
                    importCsvString(jsonOrCsvContent)
                }
                userPreferencesRepository.setOnboardingCompleted(true)
                onComplete()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private suspend fun importJsonString(jsonString: String) {
        val json = JSONObject(jsonString)
        val sessionsArray = json.optJSONArray("sessions") ?: JSONArray()
        for (i in 0 until sessionsArray.length()) {
            val sObj = sessionsArray.getJSONObject(i)
            val name = sObj.optString("name", "Workout")
            val exercisesList = mutableListOf<com.example.rowex.domain.model.WorkoutExercise>()
            val exArray = sObj.optJSONArray("exercises") ?: JSONArray()
            for (j in 0 until exArray.length()) {
                val eObj = exArray.getJSONObject(j)
                val exId = eObj.optString("id")
                val exerciseId = eObj.optString("exerciseId", "barbell_bench_press")
                val exerciseName = eObj.optString("exerciseName", "Exercise")
                val muscle = try { com.example.rowex.domain.model.MuscleGroup.valueOf(eObj.optString("primaryMuscleGroup", "CHEST")) } catch (_: Exception) { com.example.rowex.domain.model.MuscleGroup.CHEST }
                val tracking = try { com.example.rowex.domain.model.TrackingType.valueOf(eObj.optString("trackingType", "WEIGHT_REPS")) } catch (_: Exception) { com.example.rowex.domain.model.TrackingType.WEIGHT_REPS }
                val orderIndex = eObj.optInt("orderIndex", j)
                val exNotes = eObj.optString("notes", "")

                val setsList = mutableListOf<com.example.rowex.domain.model.WorkoutSet>()
                val setsArray = eObj.optJSONArray("sets") ?: JSONArray()
                for (k in 0 until setsArray.length()) {
                    val setObj = setsArray.getJSONObject(k)
                    val setId = setObj.optString("id")
                    val setNum = setObj.optInt("setNumber", k + 1)
                    val weight = if (setObj.isNull("weightKg")) null else setObj.optDouble("weightKg")
                    val reps = if (setObj.isNull("reps")) null else setObj.optInt("reps")
                    val dur = if (setObj.isNull("durationSeconds")) null else setObj.optInt("durationSeconds")
                    val dist = if (setObj.isNull("distanceMeters")) null else setObj.optDouble("distanceMeters")
                    val setType = try { com.example.rowex.domain.model.SetType.valueOf(setObj.optString("setType", "WORKING")) } catch (_: Exception) { com.example.rowex.domain.model.SetType.WORKING }
                    val isCompleted = setObj.optBoolean("isCompleted", true)
                    val rpe = if (setObj.isNull("rpe")) null else setObj.optDouble("rpe").toFloat()

                    setsList.add(
                        com.example.rowex.domain.model.WorkoutSet(
                            id = setId.ifBlank { java.util.UUID.randomUUID().toString() },
                            workoutExerciseId = exId,
                            setNumber = setNum,
                            weightKg = weight,
                            reps = reps,
                            durationSeconds = dur,
                            distanceMeters = dist,
                            setType = setType,
                            isCompleted = isCompleted,
                            rpe = rpe
                        )
                    )
                }

                exercisesList.add(
                    com.example.rowex.domain.model.WorkoutExercise(
                        id = exId.ifBlank { java.util.UUID.randomUUID().toString() },
                        sessionId = "",
                        exerciseId = exerciseId,
                        exerciseName = exerciseName,
                        primaryMuscleGroup = muscle,
                        trackingType = tracking,
                        orderIndex = orderIndex,
                        notes = exNotes,
                        sets = setsList
                    )
                )
            }
            sessionRepository.startSession(name, null, exercisesList)
        }
    }

    private suspend fun importCsvString(csvContent: String) {
        val lines = csvContent.lines().filter { it.isNotBlank() }
        if (lines.size <= 1) return
        val workoutsMap = mutableMapOf<Pair<String, String>, MutableList<Map<String, String>>>()

        for (i in 1 until lines.size) {
            val line = lines[i]
            val cols = parseCsvLine(line)
            if (cols.size >= 9) {
                val title = cols.getOrElse(0) { "Hevy Workout" }
                val startTime = cols.getOrElse(1) { System.currentTimeMillis().toString() }
                val exerciseName = cols.getOrElse(4) { "Exercise" }
                val setOrder = cols.getOrElse(5) { "1" }.toIntOrNull() ?: 1
                val weight = cols.getOrElse(6) { "0" }.toDoubleOrNull()
                val reps = cols.getOrElse(8) { "0" }.toIntOrNull()
                val seconds = cols.getOrElse(11) { "0" }.toIntOrNull()
                val rpe = cols.getOrElse(13) { "" }.toFloatOrNull()

                val key = title to startTime
                val list = workoutsMap.getOrPut(key) { mutableListOf() }
                list.add(
                    mapOf(
                        "exerciseName" to exerciseName,
                        "setOrder" to setOrder.toString(),
                        "weight" to (weight?.toString() ?: ""),
                        "reps" to (reps?.toString() ?: ""),
                        "seconds" to (seconds?.toString() ?: ""),
                        "rpe" to (rpe?.toString() ?: "")
                    )
                )
            }
        }

        for ((key, rows) in workoutsMap) {
            val title = key.first
            val exercisesGrouped = rows.groupBy { it["exerciseName"] }
            val exercisesList = mutableListOf<com.example.rowex.domain.model.WorkoutExercise>()

            var exIndex = 0
            for ((exName, setRows) in exercisesGrouped) {
                val setsList = setRows.mapIndexed { idx, sMap ->
                    com.example.rowex.domain.model.WorkoutSet(
                        id = java.util.UUID.randomUUID().toString(),
                        workoutExerciseId = "",
                        setNumber = idx + 1,
                        weightKg = sMap["weight"]?.toDoubleOrNull(),
                        reps = sMap["reps"]?.toIntOrNull(),
                        durationSeconds = sMap["seconds"]?.toIntOrNull(),
                        rpe = sMap["rpe"]?.toFloatOrNull(),
                        isCompleted = true
                    )
                }
                exercisesList.add(
                    com.example.rowex.domain.model.WorkoutExercise(
                        id = java.util.UUID.randomUUID().toString(),
                        sessionId = "",
                        exerciseId = exName?.lowercase()?.replace(" ", "_") ?: "exercise",
                        exerciseName = exName ?: "Exercise",
                        primaryMuscleGroup = com.example.rowex.domain.model.MuscleGroup.CHEST,
                        trackingType = com.example.rowex.domain.model.TrackingType.WEIGHT_REPS,
                        orderIndex = exIndex++,
                        sets = setsList
                    )
                )
            }
            sessionRepository.startSession(title, null, exercisesList)
        }
    }

    private fun parseCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        var cur = StringBuilder()
        var inQuotes = false
        for (c in line) {
            when {
                c == '"' -> inQuotes = !inQuotes
                c == ',' && !inQuotes -> {
                    result.add(cur.toString().trim())
                    cur = StringBuilder()
                }
                else -> cur.append(c)
            }
        }
        result.add(cur.toString().trim())
        return result
    }
}
