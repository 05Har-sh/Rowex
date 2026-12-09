package com.example.rowex.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.rowex.data.local.dao.BodyMetricDao
import com.example.rowex.data.local.dao.ExerciseDao
import com.example.rowex.data.local.dao.WorkoutPlanDao
import com.example.rowex.data.local.dao.WorkoutSessionDao
import com.example.rowex.data.local.entity.BodyMetricEntity
import com.example.rowex.data.local.entity.ExerciseEntity
import com.example.rowex.data.local.entity.TemplateExerciseEntity
import com.example.rowex.data.local.entity.WorkoutPlanEntity
import com.example.rowex.data.local.entity.WorkoutSessionEntity
import com.example.rowex.data.local.entity.WorkoutExerciseEntity
import com.example.rowex.data.local.entity.WorkoutSetEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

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
    exportSchema = false
)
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
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `body_metrics` (
                        `id` TEXT NOT NULL,
                        `metricType` TEXT NOT NULL,
                        `value` REAL NOT NULL,
                        `unit` TEXT NOT NULL,
                        `timestampMs` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `workout_exercises` ADD COLUMN `notes` TEXT NOT NULL DEFAULT ''"
                )
            }
        }

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "rowex_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .addMigrations(MIGRATION_2_3)
                    .addCallback(SeedDatabaseCallback(scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class SeedDatabaseCallback(
        private val scope: CoroutineScope
    ) : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateInitialExercises(database.exerciseDao())
                }
            }
        }

        suspend fun populateInitialExercises(dao: ExerciseDao) {
            val curatedExercises = listOf(
                ExerciseEntity(
                    id = "ex_bench_press",
                    name = "Barbell Bench Press",
                    primaryMuscleGroup = "Chest",
                    secondaryMuscles = "Shoulders,Triceps",
                    equipment = "Barbell",
                    category = "Chest",
                    instructions = "Lie on bench, grip barbell slightly wider than shoulder-width, lower to mid-chest, and press back up.",
                    trackingType = "Weight & Reps",
                    isFavorite = true
                ),
                ExerciseEntity(
                    id = "ex_incline_db_press",
                    name = "Incline Dumbbell Press",
                    primaryMuscleGroup = "Chest",
                    secondaryMuscles = "Shoulders,Triceps",
                    equipment = "Dumbbell",
                    category = "Chest",
                    instructions = "Set bench to 30-45 degree incline, press dumbbells up over upper chest.",
                    trackingType = "Weight & Reps"
                ),
                ExerciseEntity(
                    id = "ex_overhead_press",
                    name = "Overhead Barbell Press",
                    primaryMuscleGroup = "Shoulders",
                    secondaryMuscles = "Triceps,Core",
                    equipment = "Barbell",
                    category = "Shoulders",
                    instructions = "Hold barbell at collarbone height, press overhead until arms are locked out.",
                    trackingType = "Weight & Reps"
                ),
                ExerciseEntity(
                    id = "ex_lateral_raises",
                    name = "Dumbbell Lateral Raise",
                    primaryMuscleGroup = "Shoulders",
                    secondaryMuscles = "Core",
                    equipment = "Dumbbell",
                    category = "Shoulders",
                    instructions = "Stand tall, raise dumbbells out to the sides until arms are parallel to the floor.",
                    trackingType = "Weight & Reps"
                ),
                ExerciseEntity(
                    id = "ex_squat",
                    name = "Barbell Back Squat",
                    primaryMuscleGroup = "Legs",
                    secondaryMuscles = "Glutes,Core",
                    equipment = "Barbell",
                    category = "Legs",
                    instructions = "Position barbell across upper back, squat down by bending knees and hips, return to standing.",
                    trackingType = "Weight & Reps",
                    isFavorite = true
                ),
                ExerciseEntity(
                    id = "ex_leg_press",
                    name = "Leg Press",
                    primaryMuscleGroup = "Legs",
                    secondaryMuscles = "Glutes",
                    equipment = "Machine",
                    category = "Legs",
                    instructions = "Sit on machine with feet shoulder-width on platform, lower sled and press back up.",
                    trackingType = "Weight & Reps"
                ),
                ExerciseEntity(
                    id = "ex_rdl",
                    name = "Romanian Deadlift",
                    primaryMuscleGroup = "Glutes",
                    secondaryMuscles = "Back,Legs",
                    equipment = "Barbell",
                    category = "Legs",
                    instructions = "Hold barbell, hinge at hips with slight knee bend until stretch is felt in hamstrings, return up.",
                    trackingType = "Weight & Reps"
                ),
                ExerciseEntity(
                    id = "ex_pullup",
                    name = "Pull-up",
                    primaryMuscleGroup = "Back",
                    secondaryMuscles = "Biceps",
                    equipment = "Bodyweight",
                    category = "Back",
                    instructions = "Grip pull-up bar with overhand grip, pull body up until chin clears the bar.",
                    trackingType = "Bodyweight Reps",
                    isFavorite = true
                ),
                ExerciseEntity(
                    id = "ex_barbell_row",
                    name = "Barbell Row",
                    primaryMuscleGroup = "Back",
                    secondaryMuscles = "Biceps",
                    equipment = "Barbell",
                    category = "Back",
                    instructions = "Hinge forward at torso, pull barbell towards lower ribcage, squeeze shoulder blades.",
                    trackingType = "Weight & Reps"
                ),
                ExerciseEntity(
                    id = "ex_bicep_curl",
                    name = "Barbell Bicep Curl",
                    primaryMuscleGroup = "Biceps",
                    secondaryMuscles = "",
                    equipment = "Barbell",
                    category = "Biceps",
                    instructions = "Hold barbell with supinated grip, curl weight up towards shoulders.",
                    trackingType = "Weight & Reps"
                ),
                ExerciseEntity(
                    id = "ex_tricep_pushdown",
                    name = "Triceps Cable Pushdown",
                    primaryMuscleGroup = "Triceps",
                    secondaryMuscles = "",
                    equipment = "Cable",
                    category = "Triceps",
                    instructions = "Attach bar to high cable pulley, keep elbows fixed at sides, push down until arms straighten.",
                    trackingType = "Weight & Reps"
                ),
                ExerciseEntity(
                    id = "ex_plank",
                    name = "Plank",
                    primaryMuscleGroup = "Core",
                    secondaryMuscles = "Shoulders",
                    equipment = "Bodyweight",
                    category = "Core",
                    instructions = "Hold forearm plank position with tight core and straight body.",
                    trackingType = "Duration"
                )
            )
            dao.insertExercises(curatedExercises)
        }
    }
}
