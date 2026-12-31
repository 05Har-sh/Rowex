package com.example.rowex.data.local

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppDatabaseMigrationTest {

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AppDatabase::class.java,
        emptyList(),
        FrameworkSQLiteOpenHelperFactory()
    )

    @Test
    fun migrationFromVersion1To3PreservesRowsAndUsesNewColumnDefaults() {
        helper.createDatabase(TEST_DATABASE, 1).apply {
            execSQL(
                """
                INSERT INTO exercises (
                    id, name, primaryMuscleGroup, secondaryMuscles, equipment,
                    category, instructions, trackingType, isFavorite, isRecentlyUsed
                ) VALUES ('exercise-1', 'Bench Press', 'CHEST', '', 'BARBELL',
                    'CHEST', '', 'WEIGHT_REPS', 1, 0)
                """.trimIndent()
            )
            execSQL(
                """
                INSERT INTO workout_plans (id, name, description, isArchived, createdAt)
                VALUES ('plan-1', 'Push Day', '', 0, 100)
                """.trimIndent()
            )
            execSQL(
                """
                INSERT INTO template_exercises (
                    id, planId, exerciseId, exerciseNameSnapshot, targetSets,
                    targetRepsMin, targetRepsMax, suggestedWeightKg,
                    restDurationSeconds, notes, orderIndex
                ) VALUES ('template-exercise-1', 'plan-1', 'exercise-1',
                    'Bench Press', 3, 8, 12, NULL, 90, '', 0)
                """.trimIndent()
            )
            execSQL(
                """
                INSERT INTO workout_sessions (
                    id, name, templateId, startTimeEpochMs, endTimeEpochMs, status, notes
                ) VALUES ('session-1', 'Imported Workout', NULL, 1000, 2000, 'COMPLETED', '')
                """.trimIndent()
            )
            execSQL(
                """
                INSERT INTO workout_exercises (
                    id, sessionId, exerciseId, exerciseNameSnapshot, primaryMuscleGroup,
                    trackingType, orderIndex, notes
                ) VALUES ('workout-exercise-1', 'session-1', 'exercise-1',
                    'Bench Press', 'CHEST', 'WEIGHT_REPS', 0, '')
                """.trimIndent()
            )
            execSQL(
                """
                INSERT INTO workout_sets (
                    id, workoutExerciseId, setNumber, weightKg, reps, durationSeconds,
                    distanceMeters, setType, isCompleted, completedAtMs, notes
                ) VALUES ('set-1', 'workout-exercise-1', 1, 80, 8, NULL, NULL,
                    'WORKING', 1, 1500, '')
                """.trimIndent()
            )
            close()
        }

        helper.runMigrationsAndValidate(
            TEST_DATABASE,
            3,
            true,
            AppDatabase.MIGRATION_1_2,
            AppDatabase.MIGRATION_2_3
        ).use { db ->
            db.query(
                """
                SELECT aliases, volumeMultiplier, defaultRestSec, isFavorite
                FROM exercises WHERE id = 'exercise-1'
                """.trimIndent()
            ).use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals("", cursor.getString(0))
                assertEquals(1, cursor.getInt(1))
                assertEquals(90, cursor.getInt(2))
                assertEquals(1, cursor.getInt(3))
            }
            db.query(
                """
                SELECT primaryMuscleGroup, trackingType
                FROM template_exercises WHERE id = 'template-exercise-1'
                """.trimIndent()
            ).use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals("CHEST", cursor.getString(0))
                assertEquals("WEIGHT_REPS", cursor.getString(1))
            }
            db.query("SELECT status, endTimeEpochMs FROM workout_sessions WHERE id = 'session-1'")
                .use { cursor ->
                    assertTrue(cursor.moveToFirst())
                    assertEquals("COMPLETED", cursor.getString(0))
                    assertEquals(2000L, cursor.getLong(1))
                }
            db.query("SELECT weightKg, reps FROM workout_sets WHERE id = 'set-1'").use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals(80.0, cursor.getDouble(0), 0.0)
                assertEquals(8, cursor.getInt(1))
            }
        }
    }

    private companion object {
        const val TEST_DATABASE = "rowex-migration-test"
    }
}
