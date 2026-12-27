package com.example.rowex.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.rowex.data.local.converter.RoomTypeConverters
import com.example.rowex.data.local.dao.BodyMetricDao
import com.example.rowex.data.local.dao.ExerciseDao
import com.example.rowex.data.local.dao.WorkoutPlanDao
import com.example.rowex.data.local.dao.WorkoutSessionDao
import com.example.rowex.data.local.entity.BodyMetricEntity
import com.example.rowex.data.local.entity.ExerciseEntity
import com.example.rowex.data.local.entity.TemplateExerciseEntity
import com.example.rowex.data.local.entity.WorkoutExerciseEntity
import com.example.rowex.data.local.entity.WorkoutPlanEntity
import com.example.rowex.data.local.entity.WorkoutSessionEntity
import com.example.rowex.data.local.entity.WorkoutSetEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONObject

@Database(
    entities = [
        ExerciseEntity::class,
        WorkoutPlanEntity::class,
        TemplateExerciseEntity::class,
        WorkoutSessionEntity::class,
        WorkoutExerciseEntity::class,
        WorkoutSetEntity::class,
        BodyMetricEntity::class
    ],
    version = 3,
    exportSchema = true
)
@TypeConverters(RoomTypeConverters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun exerciseDao(): ExerciseDao
    abstract fun workoutPlanDao(): WorkoutPlanDao
    abstract fun workoutSessionDao(): WorkoutSessionDao
    abstract fun bodyMetricDao(): BodyMetricDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Add new columns to exercises
                db.execSQL("ALTER TABLE exercises ADD COLUMN aliases TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE exercises ADD COLUMN primaryMuscles TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE exercises ADD COLUMN mechanics TEXT NOT NULL DEFAULT 'COMPOUND'")
                db.execSQL("ALTER TABLE exercises ADD COLUMN difficulty TEXT NOT NULL DEFAULT 'BEG'")
                db.execSQL("ALTER TABLE exercises ADD COLUMN isUnilateral INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE exercises ADD COLUMN volumeMultiplier INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE exercises ADD COLUMN supports1RM INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE exercises ADD COLUMN defaultRestSec INTEGER NOT NULL DEFAULT 90")
                db.execSQL("ALTER TABLE exercises ADD COLUMN howTo TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE exercises ADD COLUMN commonMistakes TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE exercises ADD COLUMN breathingCue TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE exercises ADD COLUMN alternativeIds TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE exercises ADD COLUMN isCustom INTEGER NOT NULL DEFAULT 0")

                // Add new columns to workout_sets
                db.execSQL("ALTER TABLE workout_sets ADD COLUMN rpe REAL DEFAULT NULL")
                db.execSQL("ALTER TABLE workout_sets ADD COLUMN elevationMeters REAL DEFAULT NULL")
                db.execSQL("ALTER TABLE workout_sets ADD COLUMN inclinePct REAL DEFAULT NULL")
                db.execSQL("ALTER TABLE workout_sets ADD COLUMN resistanceLevel INTEGER DEFAULT NULL")
                db.execSQL("ALTER TABLE workout_sets ADD COLUMN avgHr INTEGER DEFAULT NULL")
                db.execSQL("ALTER TABLE workout_sets ADD COLUMN cadence INTEGER DEFAULT NULL")
                db.execSQL("ALTER TABLE workout_sets ADD COLUMN avgWatts INTEGER DEFAULT NULL")
                db.execSQL("ALTER TABLE workout_sets ADD COLUMN poolLengthMeters INTEGER DEFAULT NULL")
                db.execSQL("ALTER TABLE workout_sets ADD COLUMN laps INTEGER DEFAULT NULL")
                db.execSQL("ALTER TABLE workout_sets ADD COLUMN strokeType TEXT DEFAULT NULL")
                db.execSQL("ALTER TABLE workout_sets ADD COLUMN damper INTEGER DEFAULT NULL")
                db.execSQL("ALTER TABLE workout_sets ADD COLUMN floors INTEGER DEFAULT NULL")
                db.execSQL("ALTER TABLE workout_sets ADD COLUMN jumps INTEGER DEFAULT NULL")
                db.execSQL("ALTER TABLE workout_sets ADD COLUMN rounds INTEGER DEFAULT NULL")
                db.execSQL("ALTER TABLE workout_sets ADD COLUMN restSec INTEGER DEFAULT NULL")
                db.execSQL("ALTER TABLE workout_sets ADD COLUMN cardioMode TEXT DEFAULT NULL")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE template_exercises ADD COLUMN primaryMuscleGroup TEXT NOT NULL DEFAULT 'CHEST'")
                db.execSQL("ALTER TABLE template_exercises ADD COLUMN trackingType TEXT NOT NULL DEFAULT 'WEIGHT_REPS'")
            }
        }

        fun getDatabase(
            context: Context,
            scope: CoroutineScope
        ): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "rowex_database"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .addCallback(AppDatabaseCallback(context.applicationContext, scope))
                    .build()
                INSTANCE = instance

                // Trigger background seed check on startup
                scope.launch(Dispatchers.IO) {
                    seedDatabaseFromAssets(context.applicationContext, instance.exerciseDao())
                }

                instance
            }
        }

        suspend fun seedDatabaseFromAssets(context: Context, dao: ExerciseDao) {
            try {
                val inputStream = context.assets.open("exercises_seed.json")
                val jsonString = inputStream.bufferedReader().use { it.readText() }
                val jsonObject = JSONObject(jsonString)
                val exercisesArray = jsonObject.optJSONArray("exercises") ?: return

                val entitiesToInsert = mutableListOf<ExerciseEntity>()

                for (i in 0 until exercisesArray.length()) {
                    val obj = exercisesArray.getJSONObject(i)
                    val id = obj.optString("id")
                    if (id.isEmpty()) continue

                    val name = obj.optString("name")
                    val cat = obj.optString("cat")
                    val aliases = jsonArrayToStringList(obj.optJSONArray("aliases")).joinToString(",")
                    val pri = jsonArrayToStringList(obj.optJSONArray("pri")).joinToString(",")
                    val sec = jsonArrayToStringList(obj.optJSONArray("sec")).joinToString(",")
                    val eq = jsonArrayToStringList(obj.optJSONArray("eq")).joinToString(",")
                    val mech = obj.optString("mech", "COMPOUND")
                    val diff = obj.optString("diff", "BEG")
                    val track = obj.optString("track", "WEIGHT_REPS")
                    val uni = obj.optBoolean("uni", false)
                    val mult = obj.optInt("mult", 1)
                    val orm = obj.optBoolean("orm", false)
                    val rest = obj.optInt("rest", 90)
                    val how = obj.optString("how", "")
                    val err = obj.optString("err", "")
                    val breath = obj.optString("breath", "")
                    val alts = jsonArrayToStringList(obj.optJSONArray("alts")).joinToString(",")

                    val existing = dao.getExerciseById(id)
                    val isFavorite = existing?.isFavorite ?: false
                    val isRecentlyUsed = existing?.isRecentlyUsed ?: false
                    val isCustom = existing?.isCustom ?: false

                    val entity = ExerciseEntity(
                        id = id,
                        name = name,
                        primaryMuscleGroup = cat,
                        secondaryMuscles = sec,
                        equipment = if (eq.isNotEmpty()) eq else "BARBELL",
                        category = cat,
                        instructions = how,
                        trackingType = track,
                        isFavorite = isFavorite,
                        isRecentlyUsed = isRecentlyUsed,
                        aliases = aliases,
                        primaryMuscles = pri,
                        mechanics = mech,
                        difficulty = diff,
                        isUnilateral = uni,
                        volumeMultiplier = mult,
                        supports1RM = orm,
                        defaultRestSec = rest,
                        howTo = how,
                        commonMistakes = err,
                        breathingCue = breath,
                        alternativeIds = alts,
                        isCustom = isCustom
                    )
                    entitiesToInsert.add(entity)
                }

                if (entitiesToInsert.isNotEmpty()) {
                    dao.insertExercisesIgnore(entitiesToInsert)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        private fun jsonArrayToStringList(array: org.json.JSONArray?): List<String> {
            if (array == null) return emptyList()
            val list = mutableListOf<String>()
            for (i in 0 until array.length()) {
                list.add(array.optString(i))
            }
            return list
        }
    }

    private class AppDatabaseCallback(
        private val context: Context,
        private val scope: CoroutineScope
    ) : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    seedDatabaseFromAssets(context, database.exerciseDao())
                }
            }
        }
    }
}
