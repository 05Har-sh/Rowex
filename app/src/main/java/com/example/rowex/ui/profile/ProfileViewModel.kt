package com.example.rowex.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rowex.data.local.entity.BodyMetricEntity
import com.example.rowex.domain.model.UserProfile
import com.example.rowex.domain.model.WorkoutSession
import com.example.rowex.domain.repository.BodyMetricRepository
import com.example.rowex.domain.repository.UserPreferencesRepository
import com.example.rowex.domain.repository.WorkoutSessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val userProfile: UserProfile = UserProfile(),
    val metrics: List<BodyMetricEntity> = emptyList(),
    val sessions: List<WorkoutSession> = emptyList(),
    val isLoading: Boolean = false
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val bodyMetricRepository: BodyMetricRepository,
    private val sessionRepository: WorkoutSessionRepository,
    private val planRepository: com.example.rowex.domain.repository.WorkoutPlanRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    val uiState: StateFlow<ProfileUiState> = combine(
        userPreferencesRepository.userProfile,
        bodyMetricRepository.getAllMetrics(),
        sessionRepository.getAllSessions()
    ) { profile, metrics, sessions ->
        val completedSessions = sessions.filter { session ->
            session.status.name == "COMPLETED" &&
                session.exercises.any { ex -> ex.sets.any { s -> s.isCompleted } }
        }
        ProfileUiState(
            userProfile = profile,
            metrics = metrics,
            sessions = completedSessions,
            isLoading = false
        )
    }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ProfileUiState(isLoading = true)
        )

    fun logBodyWeight(weightKg: Double) {
        viewModelScope.launch {
            bodyMetricRepository.saveMetric("WEIGHT", weightKg, "kg")
        }
    }

    fun deleteMetric(id: String) {
        viewModelScope.launch {
            bodyMetricRepository.deleteMetric(id)
        }
    }

    fun updateName(name: String) {
        viewModelScope.launch {
            userPreferencesRepository.updateName(name)
        }
    }

    fun saveUserProfile(profile: UserProfile) {
        viewModelScope.launch {
            userPreferencesRepository.saveUserProfile(profile)
        }
    }

    fun resetAllData() {
        viewModelScope.launch {
            sessionRepository.deleteAllSessions()
            planRepository.deleteAllPlans()
            userPreferencesRepository.clearAllPreferences()
        }
    }

    suspend fun getExportJsonString(): String {
        val sessions = sessionRepository.getAllSessions().first()
        val plans = planRepository.getAllWorkoutPlans().first()
        val metrics = bodyMetricRepository.getAllMetrics().first()

        val json = org.json.JSONObject()
        json.put("version", 1)
        json.put("timestamp", System.currentTimeMillis())

        val sessionsArray = org.json.JSONArray()
        for (session in sessions) {
            val sObj = org.json.JSONObject()
            sObj.put("id", session.id)
            sObj.put("name", session.name)
            sObj.put("startTimeEpochMs", session.startTimeEpochMs)
            sObj.put("endTimeEpochMs", session.endTimeEpochMs ?: org.json.JSONObject.NULL)
            sObj.put("status", session.status.name)
            sObj.put("notes", session.notes)
            val exArray = org.json.JSONArray()
            for (ex in session.exercises) {
                val eObj = org.json.JSONObject()
                eObj.put("id", ex.id)
                eObj.put("exerciseId", ex.exerciseId)
                eObj.put("exerciseName", ex.exerciseName)
                eObj.put("primaryMuscleGroup", ex.primaryMuscleGroup.name)
                eObj.put("trackingType", ex.trackingType.name)
                eObj.put("orderIndex", ex.orderIndex)
                eObj.put("notes", ex.notes)
                val setsArray = org.json.JSONArray()
                for (set in ex.sets) {
                    val setObj = org.json.JSONObject()
                    setObj.put("id", set.id)
                    setObj.put("setNumber", set.setNumber)
                    setObj.put("weightKg", set.weightKg ?: org.json.JSONObject.NULL)
                    setObj.put("reps", set.reps ?: org.json.JSONObject.NULL)
                    setObj.put("durationSeconds", set.durationSeconds ?: org.json.JSONObject.NULL)
                    setObj.put("distanceMeters", set.distanceMeters ?: org.json.JSONObject.NULL)
                    setObj.put("setType", set.setType.name)
                    setObj.put("isCompleted", set.isCompleted)
                    setObj.put("rpe", set.rpe ?: org.json.JSONObject.NULL)
                    setsArray.put(setObj)
                }
                eObj.put("sets", setsArray)
                exArray.put(eObj)
            }
            sObj.put("exercises", exArray)
            sessionsArray.put(sObj)
        }
        json.put("sessions", sessionsArray)

        val plansArray = org.json.JSONArray()
        for (plan in plans) {
            val pObj = org.json.JSONObject()
            pObj.put("id", plan.id)
            pObj.put("name", plan.name)
            pObj.put("description", plan.description)
            pObj.put("createdAt", plan.createdAt)
            val exArray = org.json.JSONArray()
            for (ex in plan.exercises) {
                val eObj = org.json.JSONObject()
                eObj.put("id", ex.id)
                eObj.put("exerciseId", ex.exerciseId)
                eObj.put("exerciseName", ex.exerciseName)
                eObj.put("targetSets", ex.targetSets)
                eObj.put("targetRepsMin", ex.targetRepsMin)
                eObj.put("targetRepsMax", ex.targetRepsMax)
                eObj.put("suggestedWeightKg", ex.suggestedWeightKg ?: org.json.JSONObject.NULL)
                exArray.put(eObj)
            }
            pObj.put("exercises", exArray)
            plansArray.put(pObj)
        }
        json.put("plans", plansArray)

        return json.toString(2)
    }

    suspend fun importJsonString(jsonString: String): Boolean {
        return try {
            val json = org.json.JSONObject(jsonString)
            val sessionsArray = json.optJSONArray("sessions") ?: org.json.JSONArray()
            for (i in 0 until sessionsArray.length()) {
                val sObj = sessionsArray.getJSONObject(i)
                val name = sObj.optString("name", "Workout")
                val exercisesList = mutableListOf<com.example.rowex.domain.model.WorkoutExercise>()
                val exArray = sObj.optJSONArray("exercises") ?: org.json.JSONArray()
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
                    val setsArray = eObj.optJSONArray("sets") ?: org.json.JSONArray()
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
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun importHevyCsvString(csvContent: String): Boolean {
        return try {
            val lines = csvContent.lines().filter { it.isNotBlank() }
            if (lines.size <= 1) return false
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
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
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
