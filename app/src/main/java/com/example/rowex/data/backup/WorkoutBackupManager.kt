package com.example.rowex.data.backup

import android.util.Log
import com.example.rowex.domain.model.BodyMetric
import com.example.rowex.domain.model.Difficulty
import com.example.rowex.domain.model.EquipmentCategory
import com.example.rowex.domain.model.Exercise
import com.example.rowex.domain.model.ExerciseCategory
import com.example.rowex.domain.model.Mechanics
import com.example.rowex.domain.model.MuscleGroup
import com.example.rowex.domain.model.SessionStatus
import com.example.rowex.domain.model.SetType
import com.example.rowex.domain.model.TemplateExercise
import com.example.rowex.domain.model.TrackingType
import com.example.rowex.domain.model.UserProfile
import com.example.rowex.domain.model.WorkoutExercise
import com.example.rowex.domain.model.WorkoutPlan
import com.example.rowex.domain.model.WorkoutSession
import com.example.rowex.domain.model.WorkoutSet
import com.example.rowex.domain.repository.BodyMetricRepository
import com.example.rowex.domain.repository.ExerciseRepository
import com.example.rowex.domain.repository.UserPreferencesRepository
import com.example.rowex.domain.repository.WorkoutPlanRepository
import com.example.rowex.domain.repository.WorkoutSessionRepository
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WorkoutBackupManager @Inject constructor(
    private val sessionRepository: WorkoutSessionRepository,
    private val planRepository: WorkoutPlanRepository,
    private val bodyMetricRepository: BodyMetricRepository,
    private val exerciseRepository: ExerciseRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) {

    suspend fun exportJsonString(): String {
        val sessions = sessionRepository.getAllSessions().first()
        val plans = planRepository.getAllWorkoutPlans().first()
        val metrics = bodyMetricRepository.getAllMetrics().first()
        val customExercises = exerciseRepository.getAllExercises().first().filter { it.isCustom }
        val userProfile = userPreferencesRepository.userProfile.first()

        val json = JSONObject()
        json.put("version", BACKUP_VERSION)
        json.put("timestamp", System.currentTimeMillis())

        val sessionsArray = JSONArray()
        for (session in sessions) {
            sessionsArray.put(session.toJson())
        }
        json.put("sessions", sessionsArray)

        val plansArray = JSONArray()
        for (plan in plans) {
            plansArray.put(plan.toJson())
        }
        json.put("plans", plansArray)

        val metricsArray = JSONArray()
        for (metric in metrics) {
            metricsArray.put(
                JSONObject().apply {
                    put("id", metric.id)
                    put("metricType", metric.metricType)
                    put("value", metric.value)
                    put("unit", metric.unit)
                    put("timestampMs", metric.timestampMs)
                }
            )
        }
        json.put("metrics", metricsArray)

        val customExercisesArray = JSONArray()
        for (exercise in customExercises) {
            customExercisesArray.put(exercise.toJson())
        }
        json.put("customExercises", customExercisesArray)

        json.put("userProfile", userProfile.toJson())

        return json.toString(2)
    }

    suspend fun importBackup(content: String): Boolean {
        return if (content.trim().startsWith("{")) {
            importJsonString(content)
        } else {
            importHevyCsvString(content)
        }
    }

    suspend fun importJsonString(jsonString: String): Boolean {
        return try {
            val json = JSONObject(jsonString)

            // Restore custom exercises first so session lookups resolve volumeMultiplier and metadata.
            val customExercisesArray = json.optJSONArray("customExercises") ?: JSONArray()
            for (i in 0 until customExercisesArray.length()) {
                val obj = customExercisesArray.optJSONObject(i) ?: continue
                exerciseRepository.insertExercise(obj.toExercise())
            }

            // Restore workout plans (v2 includes full template exercise metadata).
            val plansArray = json.optJSONArray("plans") ?: JSONArray()
            for (i in 0 until plansArray.length()) {
                val pObj = plansArray.optJSONObject(i) ?: continue
                planRepository.saveWorkoutPlan(pObj.toWorkoutPlan())
            }

            // Restore body metrics preserving original ids and timestamps.
            val metricsArray = json.optJSONArray("metrics") ?: JSONArray()
            for (i in 0 until metricsArray.length()) {
                val mObj = metricsArray.optJSONObject(i) ?: continue
                val id = mObj.optString("id").ifBlank { UUID.randomUUID().toString() }
                val metricType = mObj.optString("metricType", "WEIGHT")
                if (mObj.isNull("value")) continue
                val value = mObj.optDouble("value", Double.NaN)
                if (value.isNaN()) continue
                val unit = mObj.optString("unit", "kg")
                val timestampMs = mObj.optLong("timestampMs", System.currentTimeMillis())
                bodyMetricRepository.restoreMetric(
                    BodyMetric(
                        id = id,
                        metricType = metricType,
                        value = value,
                        unit = unit,
                        timestampMs = timestampMs
                    )
                )
            }

            // Restore sessions preserving ids, timestamps, status, notes, and all extended set columns.
            val sessionsArray = json.optJSONArray("sessions") ?: JSONArray()
            for (i in 0 until sessionsArray.length()) {
                val sObj = sessionsArray.optJSONObject(i) ?: continue
                sessionRepository.restoreSession(sObj.toWorkoutSession())
            }

            // Restore user profile settings if present in backup.
            json.optJSONObject("userProfile")?.let { profileObj ->
                val current = userPreferencesRepository.userProfile.first()
                userPreferencesRepository.saveUserProfile(profileObj.toUserProfile(current))
            }

            true
        } catch (e: Exception) {
            Log.e("WorkoutBackupManager", "Failed to import JSON backup", e)
            false
        }
    }

    suspend fun importHevyCsvString(csvContent: String): Boolean {
        return try {
            val lines = csvContent.lines().filter { it.isNotBlank() }
            if (lines.size <= 1) return false

            val headerCols = parseCsvLine(lines.first()).map { it.lowercase(Locale.ROOT) }
            val titleIdx = headerCols.indexOfAny("title").takeIf { it >= 0 } ?: 0
            val startIdx = headerCols.indexOfAny("start_time", "start time").takeIf { it >= 0 } ?: 1
            val endIdx = headerCols.indexOfAny("end_time", "end time").takeIf { it >= 0 } ?: 2
            val descIdx = headerCols.indexOfAny("description").takeIf { it >= 0 } ?: -1
            val exNameIdx = headerCols.indexOfAny("exercise_title", "exercise title", "exercise").takeIf { it >= 0 } ?: 4
            val setOrderIdx = headerCols.indexOfAny("set_index", "set_order", "set order").takeIf { it >= 0 } ?: 5
            val setTypeIdx = headerCols.indexOfAny("set_type", "set type").takeIf { it >= 0 } ?: -1
            val weightIdx = headerCols.indexOfAny("weight_kg", "weight").takeIf { it >= 0 } ?: 6
            val repsIdx = headerCols.indexOfAny("reps").takeIf { it >= 0 } ?: 8
            val distanceKmIdx = headerCols.indexOfAny("distance_km", "distance").takeIf { it >= 0 } ?: -1
            val durationIdx = headerCols.indexOfAny("duration_seconds", "seconds").takeIf { it >= 0 } ?: 11
            val rpeIdx = headerCols.indexOfAny("rpe").takeIf { it >= 0 } ?: 13
            val exNotesIdx = headerCols.indexOfAny("exercise_notes", "notes").takeIf { it >= 0 } ?: -1

            val catalog = exerciseRepository.getAllExercises().first()
            val catalogByName = buildMap {
                catalog.forEach { ex ->
                    put(ex.name.trim().lowercase(Locale.ROOT), ex)
                    ex.aliases.forEach { alias ->
                        if (alias.isNotBlank()) {
                            putIfAbsent(alias.trim().lowercase(Locale.ROOT), ex)
                        }
                    }
                }
            }

            data class CsvSetRow(
                val exerciseName: String,
                val setOrder: Int,
                val setType: SetType,
                val weightKg: Double?,
                val reps: Int?,
                val distanceMeters: Double?,
                val durationSeconds: Int?,
                val rpe: Float?,
                val notes: String
            )

            data class SessionKey(val title: String, val startTimeRaw: String)
            data class SessionMeta(val startMs: Long, val endMs: Long?, val description: String)

            val workoutsMap = linkedMapOf<SessionKey, MutableList<CsvSetRow>>()
            val metaMap = mutableMapOf<SessionKey, SessionMeta>()

            for (i in 1 until lines.size) {
                val cols = parseCsvLine(lines[i])
                if (cols.size <= maxOf(titleIdx, exNameIdx)) continue

                val title = cols.getOrNull(titleIdx)?.ifBlank { "Hevy Workout" } ?: "Hevy Workout"
                val startRaw = cols.getOrNull(startIdx).orEmpty()
                val endRaw = cols.getOrNull(endIdx).orEmpty()
                val desc = if (descIdx >= 0) cols.getOrNull(descIdx).orEmpty() else ""
                val exerciseName = cols.getOrNull(exNameIdx)?.trim().orEmpty()
                if (exerciseName.isBlank()) continue

                val setOrder = cols.getOrNull(setOrderIdx)?.toIntOrNull() ?: 1
                val setType = if (setTypeIdx >= 0) {
                    parseHevySetType(cols.getOrNull(setTypeIdx).orEmpty())
                } else {
                    SetType.WORKING
                }
                val weightKg = cols.getOrNull(weightIdx)?.toDoubleOrNull()?.takeIf { it > 0.0 || cols.getOrNull(weightIdx)?.trim() == "0" }
                val reps = cols.getOrNull(repsIdx)?.toIntOrNull()
                val distanceMeters = if (distanceKmIdx >= 0) {
                    cols.getOrNull(distanceKmIdx)?.toDoubleOrNull()?.let { it * 1000.0 }
                } else null
                val durationSeconds = cols.getOrNull(durationIdx)?.toIntOrNull()
                val rpe = cols.getOrNull(rpeIdx)?.toFloatOrNull()
                val notes = if (exNotesIdx >= 0) cols.getOrNull(exNotesIdx).orEmpty() else ""

                val key = SessionKey(title, startRaw)
                metaMap.getOrPut(key) {
                    val startMs = parseTimestampMs(startRaw) ?: return false
                    val endMs = if (endRaw.isBlank()) null else parseTimestampMs(endRaw) ?: return false
                    SessionMeta(startMs = startMs, endMs = endMs, description = desc)
                }
                workoutsMap.getOrPut(key) { mutableListOf() }.add(
                    CsvSetRow(
                        exerciseName = exerciseName,
                        setOrder = setOrder,
                        setType = setType,
                        weightKg = weightKg,
                        reps = reps,
                        distanceMeters = distanceMeters,
                        durationSeconds = durationSeconds,
                        rpe = rpe,
                        notes = notes
                    )
                )
            }

            if (workoutsMap.isEmpty()) return false

            for ((key, rows) in workoutsMap) {
                val meta = metaMap.getValue(key)
                val sessionId = UUID.randomUUID().toString()
                val exercisesGrouped = rows.groupBy { it.exerciseName }
                val exercisesList = mutableListOf<WorkoutExercise>()

                var exIndex = 0
                for ((exName, setRows) in exercisesGrouped) {
                    val matched = catalogByName[exName.trim().lowercase(Locale.ROOT)]
                    val resolvedExerciseId = matched?.id ?: exName.lowercase(Locale.ROOT)
                        .replace(Regex("[^a-z0-9]+"), "_")
                        .trim('_')
                        .ifBlank { "exercise" }
                    val resolvedMuscle = matched?.primaryMuscleGroup ?: inferMuscleGroup(exName)
                    val resolvedTracking = matched?.trackingType ?: inferTrackingType(
                        exerciseName = exName,
                        hasDistance = setRows.any { it.distanceMeters != null && it.distanceMeters > 0.0 },
                        hasDuration = setRows.any { it.durationSeconds != null && it.durationSeconds > 0 },
                        hasWeight = setRows.any { it.weightKg != null && it.weightKg > 0.0 },
                        hasReps = setRows.any { it.reps != null && it.reps > 0 }
                    )
                    val workoutExerciseId = UUID.randomUUID().toString()
                    val firstNote = setRows.firstOrNull { it.notes.isNotBlank() }?.notes.orEmpty()

                    val sortedSets = setRows.sortedBy { it.setOrder }
                    val setsList = sortedSets.mapIndexed { idx, row ->
                        WorkoutSet(
                            id = UUID.randomUUID().toString(),
                            workoutExerciseId = workoutExerciseId,
                            setNumber = idx + 1,
                            weightKg = row.weightKg,
                            reps = row.reps,
                            durationSeconds = row.durationSeconds,
                            distanceMeters = row.distanceMeters,
                            setType = row.setType,
                            isCompleted = true,
                            completedAtMs = meta.endMs ?: meta.startMs,
                            notes = row.notes,
                            rpe = row.rpe
                        )
                    }
                    exercisesList.add(
                        WorkoutExercise(
                            id = workoutExerciseId,
                            sessionId = sessionId,
                            exerciseId = resolvedExerciseId,
                            exerciseName = matched?.name ?: exName,
                            primaryMuscleGroup = resolvedMuscle,
                            trackingType = resolvedTracking,
                            volumeMultiplier = matched?.volumeMultiplier ?: 1,
                            orderIndex = exIndex++,
                            notes = firstNote,
                            sets = setsList
                        )
                    )
                }

                sessionRepository.restoreSession(
                    WorkoutSession(
                        id = sessionId,
                        name = key.title,
                        templateId = null,
                        startTimeEpochMs = meta.startMs,
                        endTimeEpochMs = meta.endMs,
                        status = SessionStatus.COMPLETED,
                        exercises = exercisesList,
                        notes = meta.description
                    )
                )
            }
            true
        } catch (e: Exception) {
            Log.e("WorkoutBackupManager", "Failed to import Hevy CSV backup", e)
            false
        }
    }

    private fun inferTrackingType(
        exerciseName: String,
        hasDistance: Boolean,
        hasDuration: Boolean,
        hasWeight: Boolean,
        hasReps: Boolean
    ): TrackingType {
        return when {
            (hasDistance || hasDuration) && exerciseName.contains("swim", ignoreCase = true) -> TrackingType.CARDIO_SWIM
            (hasDistance || hasDuration) && listOf("bike", "cycle", "cycling").any { exerciseName.contains(it, ignoreCase = true) } -> TrackingType.CARDIO_CYCLE
            (hasDistance || hasDuration) && listOf("rower", "rowing", "erg").any { exerciseName.contains(it, ignoreCase = true) } -> TrackingType.CARDIO_ROW
            (hasDistance || hasDuration) && listOf("stair", "stepmill").any { exerciseName.contains(it, ignoreCase = true) } -> TrackingType.CARDIO_STAIRS
            (hasDistance || hasDuration) && exerciseName.contains("hiit", ignoreCase = true) -> TrackingType.CARDIO_HIIT
            hasDistance -> TrackingType.CARDIO_RUN
            hasDuration && !hasWeight && !hasReps && listOf("run", "treadmill", "cardio", "elliptical").any { exerciseName.contains(it, ignoreCase = true) } -> TrackingType.CARDIO_RUN
            hasDuration && !hasWeight && !hasReps -> TrackingType.DURATION
            !hasWeight && hasReps -> TrackingType.BW_REPS
            else -> TrackingType.WEIGHT_REPS
        }
    }

    private fun inferMuscleGroup(exerciseName: String): MuscleGroup {
        val name = exerciseName.lowercase(Locale.ROOT)
        return when {
            listOf("run", "jog", "cycle", "cycling", "bike", "swim", "rower", "rowing", "stair", "elliptical", "treadmill").any(name::contains) -> MuscleGroup.CARDIO
            listOf("bench", "chest", "push-up", "push up", "fly").any(name::contains) -> MuscleGroup.CHEST
            listOf("row", "pull", "lat", "deadlift").any(name::contains) -> MuscleGroup.BACK
            listOf("shoulder", "overhead", "lateral raise").any(name::contains) -> MuscleGroup.SHOULDERS
            listOf("bicep", "curl").any(name::contains) -> MuscleGroup.BICEPS
            listOf("tricep", "pushdown").any(name::contains) -> MuscleGroup.TRICEPS
            listOf("squat", "leg", "lunge", "calf").any(name::contains) -> MuscleGroup.LEGS
            listOf("glute", "hip thrust").any(name::contains) -> MuscleGroup.GLUTES
            listOf("plank", "crunch", "ab ").any(name::contains) -> MuscleGroup.CORE
            else -> MuscleGroup.FULL_BODY
        }
    }

    private fun parseHevySetType(raw: String): SetType {
        return when (raw.trim().lowercase(Locale.ROOT)) {
            "warmup", "warm_up", "warm-up" -> SetType.WARMUP
            "dropset", "drop_set", "drop" -> SetType.DROP
            "failure" -> SetType.FAILURE
            else -> SetType.WORKING
        }
    }

    private fun parseTimestampMs(raw: String): Long? {
        val trimmed = raw.trim()
        if (trimmed.isBlank()) return null
        trimmed.toLongOrNull()?.let { return it }
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "d MMM yyyy, HH:mm",
            "dd MMM yyyy, HH:mm",
            "d MMM yyyy HH:mm",
            "yyyy-MM-dd HH:mm:ss",
            "yyyy-MM-dd HH:mm",
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ss",
            "yyyy-MM-dd",
            "MM/dd/yyyy HH:mm:ss",
            "MM/dd/yyyy"
        )
        for (pattern in patterns) {
            try {
                val sdf = SimpleDateFormat(pattern, Locale.ENGLISH).apply {
                    isLenient = false
                    if (pattern.endsWith("'Z'")) {
                        timeZone = TimeZone.getTimeZone("UTC")
                    }
                }
                val parsed = sdf.parse(trimmed)
                if (parsed != null) return parsed.time
            } catch (_: Exception) {
                // Try next format.
            }
        }
        return null
    }

    private fun List<String>.indexOfAny(vararg candidates: String): Int {
        for (candidate in candidates) {
            val idx = indexOf(candidate.lowercase(Locale.ROOT))
            if (idx >= 0) return idx
        }
        return -1
    }

    private fun parseCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        val cur = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            when {
                c == '"' && inQuotes && i + 1 < line.length && line[i + 1] == '"' -> {
                    cur.append('"')
                    i++
                }
                c == '"' -> inQuotes = !inQuotes
                c == ',' && !inQuotes -> {
                    result.add(cur.toString().trim())
                    cur.clear()
                }
                else -> cur.append(c)
            }
            i++
        }
        result.add(cur.toString().trim())
        return result
    }

    private fun WorkoutSession.toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("name", name)
        put("templateId", templateId ?: JSONObject.NULL)
        put("startTimeEpochMs", startTimeEpochMs)
        put("endTimeEpochMs", endTimeEpochMs ?: JSONObject.NULL)
        put("status", status.name)
        put("notes", notes)
        val exArray = JSONArray()
        for (ex in exercises) {
            exArray.put(ex.toJson())
        }
        put("exercises", exArray)
    }

    private fun WorkoutExercise.toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("exerciseId", exerciseId)
        put("exerciseName", exerciseName)
        put("primaryMuscleGroup", primaryMuscleGroup.name)
        put("trackingType", trackingType.name)
        put("volumeMultiplier", volumeMultiplier)
        put("orderIndex", orderIndex)
        put("notes", notes)
        val setsArray = JSONArray()
        for (set in sets) {
            setsArray.put(set.toJson())
        }
        put("sets", setsArray)
    }

    private fun WorkoutSet.toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("setNumber", setNumber)
        put("weightKg", weightKg ?: JSONObject.NULL)
        put("reps", reps ?: JSONObject.NULL)
        put("durationSeconds", durationSeconds ?: JSONObject.NULL)
        put("distanceMeters", distanceMeters ?: JSONObject.NULL)
        put("setType", setType.name)
        put("isCompleted", isCompleted)
        put("completedAtMs", completedAtMs ?: JSONObject.NULL)
        put("notes", notes)
        put("rpe", rpe ?: JSONObject.NULL)
        put("elevationMeters", elevationMeters ?: JSONObject.NULL)
        put("inclinePct", inclinePct ?: JSONObject.NULL)
        put("resistanceLevel", resistanceLevel ?: JSONObject.NULL)
        put("avgHr", avgHr ?: JSONObject.NULL)
        put("cadence", cadence ?: JSONObject.NULL)
        put("avgWatts", avgWatts ?: JSONObject.NULL)
        put("poolLengthMeters", poolLengthMeters ?: JSONObject.NULL)
        put("laps", laps ?: JSONObject.NULL)
        put("strokeType", strokeType ?: JSONObject.NULL)
        put("damper", damper ?: JSONObject.NULL)
        put("floors", floors ?: JSONObject.NULL)
        put("jumps", jumps ?: JSONObject.NULL)
        put("rounds", rounds ?: JSONObject.NULL)
        put("restSec", restSec ?: JSONObject.NULL)
        put("cardioMode", cardioMode ?: JSONObject.NULL)
    }

    private fun WorkoutPlan.toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("name", name)
        put("description", description)
        put("isArchived", isArchived)
        put("createdAt", createdAt)
        val exArray = JSONArray()
        for (ex in exercises) {
            exArray.put(
                JSONObject().apply {
                    put("id", ex.id)
                    put("exerciseId", ex.exerciseId)
                    put("exerciseName", ex.exerciseName)
                    put("primaryMuscleGroup", ex.primaryMuscleGroup.name)
                    put("trackingType", ex.trackingType.name)
                    put("targetSets", ex.targetSets)
                    put("targetRepsMin", ex.targetRepsMin)
                    put("targetRepsMax", ex.targetRepsMax)
                    put("suggestedWeightKg", ex.suggestedWeightKg ?: JSONObject.NULL)
                    put("restDurationSeconds", ex.restDurationSeconds)
                    put("notes", ex.notes)
                    put("orderIndex", ex.orderIndex)
                }
            )
        }
        put("exercises", exArray)
    }

    private fun Exercise.toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("name", name)
        put("primaryMuscleGroup", primaryMuscleGroup.name)
        put("secondaryMuscles", JSONArray(secondaryMuscles.map { it.name }))
        put("equipment", equipmentLabel ?: equipment.name)
        put("category", category.name)
        put("instructions", instructions)
        put("trackingType", trackingType.name)
        put("isFavorite", isFavorite)
        put("isRecentlyUsed", isRecentlyUsed)
        put("aliases", JSONArray(aliases))
        put("primaryMuscles", JSONArray(primaryMuscles))
        put("mechanics", mechanics.name)
        put("difficulty", difficulty.name)
        put("isUnilateral", isUnilateral)
        put("volumeMultiplier", volumeMultiplier)
        put("supports1RM", supports1RM)
        put("defaultRestSec", defaultRestSec)
        put("howTo", howTo)
        put("commonMistakes", commonMistakes)
        put("breathingCue", breathingCue)
        put("alternativeIds", JSONArray(alternativeIds))
        put("isCustom", isCustom)
    }

    private fun UserProfile.toJson(): JSONObject = JSONObject().apply {
        put("isOnboardingCompleted", isOnboardingCompleted)
        put("name", name)
        put("age", age)
        put("username", username)
        put("bio", bio)
        put("link", link)
        put("topGoal", topGoal)
        put("weeklyWorkoutGoal", weeklyWorkoutGoal)
        put("gender", gender)
        put("birthdayDay", birthdayDay)
        put("birthdayMonth", birthdayMonth)
        put("birthdayYear", birthdayYear)
        put("heightValue", heightValue)
        put("heightUnit", heightUnit)
        put("weightValue", weightValue)
        put("weightUnit", weightUnit)
        put("distanceUnit", distanceUnit)
        put("notificationsEnabled", notificationsEnabled)
        put("restTimerNotification", restTimerNotification)
        put("workoutNotification", workoutNotification)
        put("themeMode", themeMode)
        put("defaultRestSeconds", defaultRestSeconds)
        put("autoStartRestTimer", autoStartRestTimer)
        put("keepScreenAwake", keepScreenAwake)
        put("soundAndHapticsEnabled", soundAndHapticsEnabled)
        put("defaultBarbellKg", defaultBarbellKg)
        put("autoFillPreviousSets", autoFillPreviousSets)
    }

    private fun JSONObject.toWorkoutSession(): WorkoutSession {
        val sessionId = optString("id").ifBlank { UUID.randomUUID().toString() }
        val name = optString("name", "Workout")
        val templateId = if (isNull("templateId")) null else optString("templateId").takeIf { it.isNotBlank() }
        val startMs = optLong("startTimeEpochMs", System.currentTimeMillis())
        val endMs = if (isNull("endTimeEpochMs")) null else optLong("endTimeEpochMs")
        val status = try {
            SessionStatus.valueOf(optString("status", SessionStatus.COMPLETED.name))
        } catch (_: Exception) {
            SessionStatus.COMPLETED
        }
        val notes = optString("notes", "")
        val exArray = optJSONArray("exercises") ?: JSONArray()
        val exercisesList = mutableListOf<WorkoutExercise>()
        for (j in 0 until exArray.length()) {
            val eObj = exArray.optJSONObject(j) ?: continue
            exercisesList.add(eObj.toWorkoutExercise(sessionId = sessionId, defaultOrderIndex = j))
        }
        return WorkoutSession(
            id = sessionId,
            name = name,
            templateId = templateId,
            startTimeEpochMs = startMs,
            endTimeEpochMs = endMs,
            status = status,
            exercises = exercisesList,
            notes = notes
        )
    }

    private fun JSONObject.toWorkoutExercise(sessionId: String, defaultOrderIndex: Int): WorkoutExercise {
        val exId = optString("id").ifBlank { UUID.randomUUID().toString() }
        val exerciseId = optString("exerciseId", "barbell_bench_press")
        val exerciseName = optString("exerciseName", "Exercise")
        val muscle = try {
            MuscleGroup.valueOf(optString("primaryMuscleGroup", MuscleGroup.CHEST.name))
        } catch (_: Exception) {
            MuscleGroup.CHEST
        }
        val tracking = try {
            TrackingType.valueOf(optString("trackingType", TrackingType.WEIGHT_REPS.name))
        } catch (_: Exception) {
            TrackingType.WEIGHT_REPS
        }
        val volumeMultiplier = optInt("volumeMultiplier", 1).coerceAtLeast(1)
        val orderIndex = optInt("orderIndex", defaultOrderIndex)
        val exNotes = optString("notes", "")

        val setsList = mutableListOf<WorkoutSet>()
        val setsArray = optJSONArray("sets") ?: JSONArray()
        for (k in 0 until setsArray.length()) {
            val setObj = setsArray.optJSONObject(k) ?: continue
            setsList.add(setObj.toWorkoutSet(workoutExerciseId = exId, defaultSetNumber = k + 1))
        }

        return WorkoutExercise(
            id = exId,
            sessionId = sessionId,
            exerciseId = exerciseId,
            exerciseName = exerciseName,
            primaryMuscleGroup = muscle,
            trackingType = tracking,
            volumeMultiplier = volumeMultiplier,
            orderIndex = orderIndex,
            notes = exNotes,
            sets = setsList
        )
    }

    private fun JSONObject.toWorkoutSet(workoutExerciseId: String, defaultSetNumber: Int): WorkoutSet {
        return WorkoutSet(
            id = optString("id").ifBlank { UUID.randomUUID().toString() },
            workoutExerciseId = workoutExerciseId,
            setNumber = optInt("setNumber", defaultSetNumber),
            weightKg = optNullableDouble("weightKg"),
            reps = optNullableInt("reps"),
            durationSeconds = optNullableInt("durationSeconds"),
            distanceMeters = optNullableDouble("distanceMeters"),
            setType = try {
                SetType.valueOf(optString("setType", SetType.WORKING.name))
            } catch (_: Exception) {
                SetType.WORKING
            },
            isCompleted = optBoolean("isCompleted", true),
            completedAtMs = optNullableLong("completedAtMs"),
            notes = optString("notes", ""),
            rpe = optNullableDouble("rpe")?.toFloat(),
            elevationMeters = optNullableDouble("elevationMeters"),
            inclinePct = optNullableDouble("inclinePct")?.toFloat(),
            resistanceLevel = optNullableInt("resistanceLevel"),
            avgHr = optNullableInt("avgHr"),
            cadence = optNullableInt("cadence"),
            avgWatts = optNullableInt("avgWatts"),
            poolLengthMeters = optNullableInt("poolLengthMeters"),
            laps = optNullableInt("laps"),
            strokeType = optNullableString("strokeType"),
            damper = optNullableInt("damper"),
            floors = optNullableInt("floors"),
            jumps = optNullableInt("jumps"),
            rounds = optNullableInt("rounds"),
            restSec = optNullableInt("restSec"),
            cardioMode = optNullableString("cardioMode")
        )
    }

    private fun JSONObject.toWorkoutPlan(): WorkoutPlan {
        val planId = optString("id").ifBlank { UUID.randomUUID().toString() }
        val exArray = optJSONArray("exercises") ?: JSONArray()
        val exercises = mutableListOf<TemplateExercise>()
        for (i in 0 until exArray.length()) {
            val eObj = exArray.optJSONObject(i) ?: continue
            exercises.add(
                TemplateExercise(
                    id = eObj.optString("id").ifBlank { UUID.randomUUID().toString() },
                    exerciseId = eObj.optString("exerciseId", "barbell_bench_press"),
                    exerciseName = eObj.optString("exerciseName", "Exercise"),
                    primaryMuscleGroup = try {
                        MuscleGroup.valueOf(eObj.optString("primaryMuscleGroup", MuscleGroup.CHEST.name))
                    } catch (_: Exception) {
                        MuscleGroup.CHEST
                    },
                    trackingType = try {
                        TrackingType.valueOf(eObj.optString("trackingType", TrackingType.WEIGHT_REPS.name))
                    } catch (_: Exception) {
                        TrackingType.WEIGHT_REPS
                    },
                    targetSets = eObj.optInt("targetSets", 3),
                    targetRepsMin = eObj.optInt("targetRepsMin", 8),
                    targetRepsMax = eObj.optInt("targetRepsMax", 12),
                    suggestedWeightKg = eObj.optNullableDouble("suggestedWeightKg"),
                    restDurationSeconds = eObj.optInt("restDurationSeconds", 90),
                    notes = eObj.optString("notes", ""),
                    orderIndex = eObj.optInt("orderIndex", i)
                )
            )
        }
        return WorkoutPlan(
            id = planId,
            name = optString("name", "Workout Plan"),
            description = optString("description", ""),
            exercises = exercises,
            isArchived = optBoolean("isArchived", false),
            createdAt = optLong("createdAt", System.currentTimeMillis())
        )
    }

    private fun JSONObject.toExercise(): Exercise {
        val primaryMuscles = optStringList("primaryMuscles")
        val rawPrimary = optString("primaryMuscleGroup", MuscleGroup.CHEST.name)
        val primaryMuscle = when (rawPrimary.trim().uppercase().replace(" ", "_")) {
            "ARMS" -> if (primaryMuscles.any { it.contains("TRICEPS", ignoreCase = true) }) {
                MuscleGroup.TRICEPS
            } else {
                MuscleGroup.BICEPS
            }
            else -> runCatching {
                MuscleGroup.valueOf(rawPrimary.trim().uppercase().replace(" ", "_"))
            }.getOrDefault(MuscleGroup.CHEST)
        }
        val rawEquipmentLabel = optString("equipment", EquipmentCategory.BARBELL.name)
        val rawEquipment = rawEquipmentLabel.trim().uppercase().replace(" ", "_").replace("-", "_")
        val equipment = when (rawEquipment) {
            "BANDS" -> EquipmentCategory.RESISTANCE_BAND
            "NONE" -> EquipmentCategory.BODYWEIGHT
            else -> runCatching { EquipmentCategory.valueOf(rawEquipment) }
                .getOrDefault(EquipmentCategory.OTHER)
        }
        val category = runCatching {
            ExerciseCategory.valueOf(
                optString("category", primaryMuscle.name).trim().uppercase().replace(" ", "_")
            )
        }.getOrDefault(ExerciseCategory.CHEST)
        val trackingType = runCatching {
            TrackingType.valueOf(optString("trackingType", TrackingType.WEIGHT_REPS.name))
        }.getOrDefault(TrackingType.WEIGHT_REPS)

        return Exercise(
            id = optString("id").ifBlank { UUID.randomUUID().toString() },
            name = optString("name", "Custom Exercise"),
            primaryMuscleGroup = primaryMuscle,
            secondaryMuscles = optStringList("secondaryMuscles").mapNotNull { raw ->
                runCatching { MuscleGroup.valueOf(raw.trim().uppercase().replace(" ", "_")) }.getOrNull()
            },
            equipment = equipment,
            equipmentLabel = rawEquipmentLabel.takeIf { equipment == EquipmentCategory.OTHER },
            category = category,
            instructions = optString("instructions", ""),
            trackingType = trackingType,
            isFavorite = optBoolean("isFavorite", false),
            isRecentlyUsed = optBoolean("isRecentlyUsed", false),
            aliases = optStringList("aliases"),
            primaryMuscles = primaryMuscles,
            mechanics = runCatching { Mechanics.valueOf(optString("mechanics", Mechanics.COMPOUND.name)) }
                .getOrDefault(Mechanics.COMPOUND),
            difficulty = runCatching { Difficulty.valueOf(optString("difficulty", Difficulty.BEG.name)) }
                .getOrDefault(Difficulty.BEG),
            isUnilateral = optBoolean("isUnilateral", false),
            volumeMultiplier = optInt("volumeMultiplier", 1).coerceAtLeast(1),
            supports1RM = optBoolean("supports1RM", false),
            defaultRestSec = optInt("defaultRestSec", 90),
            howTo = optString("howTo", ""),
            commonMistakes = optString("commonMistakes", ""),
            breathingCue = optString("breathingCue", ""),
            alternativeIds = optStringList("alternativeIds"),
            isCustom = optBoolean("isCustom", true)
        )
    }

    private fun JSONObject.optStringList(key: String): List<String> {
        val array = optJSONArray(key)
        return if (array != null) {
            (0 until array.length()).map { array.optString(it) }
        } else {
            optString(key, "")
                .split(',')
                .map(String::trim)
                .filter(String::isNotBlank)
        }
    }

    private fun JSONObject.toUserProfile(fallback: UserProfile): UserProfile {
        return fallback.copy(
            isOnboardingCompleted = optBoolean("isOnboardingCompleted", true),
            name = optString("name", fallback.name),
            age = optInt("age", fallback.age),
            username = optString("username", fallback.username),
            bio = optString("bio", fallback.bio),
            link = optString("link", fallback.link),
            topGoal = optString("topGoal", fallback.topGoal),
            weeklyWorkoutGoal = optInt("weeklyWorkoutGoal", fallback.weeklyWorkoutGoal).coerceIn(1, 7),
            gender = optString("gender", fallback.gender),
            birthdayDay = optInt("birthdayDay", fallback.birthdayDay),
            birthdayMonth = optString("birthdayMonth", fallback.birthdayMonth),
            birthdayYear = optInt("birthdayYear", fallback.birthdayYear),
            heightValue = optDouble("heightValue", fallback.heightValue),
            heightUnit = optString("heightUnit", fallback.heightUnit),
            weightValue = optDouble("weightValue", fallback.weightValue),
            weightUnit = optString("weightUnit", fallback.weightUnit),
            distanceUnit = optString("distanceUnit", fallback.distanceUnit),
            notificationsEnabled = optBoolean("notificationsEnabled", fallback.notificationsEnabled),
            restTimerNotification = optBoolean("restTimerNotification", fallback.restTimerNotification),
            workoutNotification = optBoolean("workoutNotification", fallback.workoutNotification),
            themeMode = optString("themeMode", fallback.themeMode),
            defaultRestSeconds = optInt("defaultRestSeconds", fallback.defaultRestSeconds),
            autoStartRestTimer = optBoolean("autoStartRestTimer", fallback.autoStartRestTimer),
            keepScreenAwake = optBoolean("keepScreenAwake", fallback.keepScreenAwake),
            soundAndHapticsEnabled = optBoolean("soundAndHapticsEnabled", fallback.soundAndHapticsEnabled),
            defaultBarbellKg = optDouble("defaultBarbellKg", fallback.defaultBarbellKg),
            autoFillPreviousSets = optBoolean("autoFillPreviousSets", fallback.autoFillPreviousSets)
        )
    }

    private fun JSONObject.optNullableDouble(key: String): Double? =
        if (!has(key) || isNull(key)) null else optDouble(key).takeUnless { it.isNaN() }

    private fun JSONObject.optNullableInt(key: String): Int? =
        if (!has(key) || isNull(key)) null else optInt(key)

    private fun JSONObject.optNullableLong(key: String): Long? =
        if (!has(key) || isNull(key)) null else optLong(key)

    private fun JSONObject.optNullableString(key: String): String? =
        if (!has(key) || isNull(key)) null else optString(key).takeIf { it.isNotBlank() }

    companion object {
        const val BACKUP_VERSION = 2
    }
}
