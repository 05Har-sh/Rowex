package com.example.rowex.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.rowex.domain.model.UserProfile
import com.example.rowex.domain.model.usernameFromName
import com.example.rowex.domain.repository.UserPreferencesRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

@Singleton
class UserPreferencesRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : UserPreferencesRepository {

    private object PreferencesKeys {
        val IS_ONBOARDING_COMPLETED = booleanPreferencesKey("is_onboarding_completed")
        val NAME = stringPreferencesKey("name")
        val AGE = intPreferencesKey("age")
        val USERNAME = stringPreferencesKey("username")
        val BIO = stringPreferencesKey("bio")
        val LINK = stringPreferencesKey("link")
        val TOP_GOAL = stringPreferencesKey("top_goal")
        val WEEKLY_WORKOUT_GOAL = intPreferencesKey("weekly_workout_goal")
        val GENDER = stringPreferencesKey("gender")
        val BIRTHDAY_DAY = intPreferencesKey("birthday_day")
        val BIRTHDAY_MONTH = stringPreferencesKey("birthday_month")
        val BIRTHDAY_YEAR = intPreferencesKey("birthday_year")
        val HEIGHT_VALUE = doublePreferencesKey("height_value")
        val HEIGHT_UNIT = stringPreferencesKey("height_unit")
        val WEIGHT_VALUE = doublePreferencesKey("weight_value")
        val WEIGHT_UNIT = stringPreferencesKey("weight_unit")
        val DISTANCE_UNIT = stringPreferencesKey("distance_unit")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val REST_TIMER_NOTIF = booleanPreferencesKey("rest_timer_notif")
        val WORKOUT_NOTIF = booleanPreferencesKey("workout_notif")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DEFAULT_REST_SECONDS = intPreferencesKey("default_rest_seconds")
        val AUTO_START_REST_TIMER = booleanPreferencesKey("auto_start_rest_timer")
        val KEEP_SCREEN_AWAKE = booleanPreferencesKey("keep_screen_awake")
        val SOUND_AND_HAPTICS = booleanPreferencesKey("sound_and_haptics")
        val DEFAULT_BARBELL_KG = doublePreferencesKey("default_barbell_kg")
        val AUTO_FILL_PREVIOUS_SETS = booleanPreferencesKey("auto_fill_previous_sets")
    }

    override val userProfile: Flow<UserProfile> = context.dataStore.data
        .map { prefs ->
            val name = prefs[PreferencesKeys.NAME] ?: ""
            val age = prefs[PreferencesKeys.AGE] ?: 0
            val username = prefs[PreferencesKeys.USERNAME] ?: ""
            UserProfile(
                isOnboardingCompleted = prefs[PreferencesKeys.IS_ONBOARDING_COMPLETED] ?: false,
                name = name,
                age = age,
                username = username,
                bio = prefs[PreferencesKeys.BIO] ?: "",
                link = prefs[PreferencesKeys.LINK] ?: "",
                topGoal = prefs[PreferencesKeys.TOP_GOAL] ?: "",
                weeklyWorkoutGoal = prefs[PreferencesKeys.WEEKLY_WORKOUT_GOAL] ?: 4,
                gender = prefs[PreferencesKeys.GENDER] ?: "",
                birthdayDay = prefs[PreferencesKeys.BIRTHDAY_DAY] ?: 0,
                birthdayMonth = prefs[PreferencesKeys.BIRTHDAY_MONTH] ?: "",
                birthdayYear = prefs[PreferencesKeys.BIRTHDAY_YEAR] ?: 0,
                heightValue = prefs[PreferencesKeys.HEIGHT_VALUE] ?: 0.0,
                heightUnit = prefs[PreferencesKeys.HEIGHT_UNIT] ?: "cm",
                weightValue = prefs[PreferencesKeys.WEIGHT_VALUE] ?: 0.0,
                weightUnit = prefs[PreferencesKeys.WEIGHT_UNIT] ?: "kg",
                distanceUnit = prefs[PreferencesKeys.DISTANCE_UNIT] ?: "kilometers",
                notificationsEnabled = prefs[PreferencesKeys.NOTIFICATIONS_ENABLED] ?: true,
                restTimerNotification = prefs[PreferencesKeys.REST_TIMER_NOTIF] ?: true,
                workoutNotification = prefs[PreferencesKeys.WORKOUT_NOTIF] ?: true,
                themeMode = prefs[PreferencesKeys.THEME_MODE] ?: "Dark",
                defaultRestSeconds = prefs[PreferencesKeys.DEFAULT_REST_SECONDS] ?: 90,
                autoStartRestTimer = prefs[PreferencesKeys.AUTO_START_REST_TIMER] ?: true,
                keepScreenAwake = prefs[PreferencesKeys.KEEP_SCREEN_AWAKE] ?: true,
                soundAndHapticsEnabled = prefs[PreferencesKeys.SOUND_AND_HAPTICS] ?: true,
                defaultBarbellKg = prefs[PreferencesKeys.DEFAULT_BARBELL_KG] ?: 20.0,
                autoFillPreviousSets = prefs[PreferencesKeys.AUTO_FILL_PREVIOUS_SETS] ?: true
            )
        }

    override suspend fun saveUserProfile(profile: UserProfile) {
        context.dataStore.edit { prefs ->
            prefs[PreferencesKeys.IS_ONBOARDING_COMPLETED] = profile.isOnboardingCompleted
            prefs[PreferencesKeys.NAME] = profile.name
            prefs[PreferencesKeys.AGE] = profile.age
            prefs[PreferencesKeys.USERNAME] = profile.username.ifBlank { usernameFromName(profile.name) }
            prefs[PreferencesKeys.BIO] = profile.bio
            prefs[PreferencesKeys.LINK] = profile.link
            prefs[PreferencesKeys.TOP_GOAL] = profile.topGoal
            prefs[PreferencesKeys.WEEKLY_WORKOUT_GOAL] = profile.weeklyWorkoutGoal.coerceIn(1, 7)
            prefs[PreferencesKeys.GENDER] = profile.gender
            prefs[PreferencesKeys.BIRTHDAY_DAY] = profile.birthdayDay
            prefs[PreferencesKeys.BIRTHDAY_MONTH] = profile.birthdayMonth
            prefs[PreferencesKeys.BIRTHDAY_YEAR] = profile.birthdayYear
            prefs[PreferencesKeys.HEIGHT_VALUE] = profile.heightValue
            prefs[PreferencesKeys.HEIGHT_UNIT] = profile.heightUnit
            prefs[PreferencesKeys.WEIGHT_VALUE] = profile.weightValue
            prefs[PreferencesKeys.WEIGHT_UNIT] = profile.weightUnit
            prefs[PreferencesKeys.DISTANCE_UNIT] = profile.distanceUnit
            prefs[PreferencesKeys.NOTIFICATIONS_ENABLED] = profile.notificationsEnabled
            prefs[PreferencesKeys.REST_TIMER_NOTIF] = profile.restTimerNotification
            prefs[PreferencesKeys.WORKOUT_NOTIF] = profile.workoutNotification
            prefs[PreferencesKeys.THEME_MODE] = profile.themeMode
            prefs[PreferencesKeys.DEFAULT_REST_SECONDS] = profile.defaultRestSeconds
            prefs[PreferencesKeys.AUTO_START_REST_TIMER] = profile.autoStartRestTimer
            prefs[PreferencesKeys.KEEP_SCREEN_AWAKE] = profile.keepScreenAwake
            prefs[PreferencesKeys.SOUND_AND_HAPTICS] = profile.soundAndHapticsEnabled
            prefs[PreferencesKeys.DEFAULT_BARBELL_KG] = profile.defaultBarbellKg
            prefs[PreferencesKeys.AUTO_FILL_PREVIOUS_SETS] = profile.autoFillPreviousSets
        }
    }

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[PreferencesKeys.IS_ONBOARDING_COMPLETED] = completed
        }
    }

    override suspend fun updateName(name: String) {
        context.dataStore.edit { prefs ->
            prefs[PreferencesKeys.NAME] = name
            val username = usernameFromName(name)
            prefs[PreferencesKeys.USERNAME] = username
        }
    }

    override suspend fun updateWeeklyWorkoutGoal(goal: Int) {
        context.dataStore.edit { prefs ->
            prefs[PreferencesKeys.WEEKLY_WORKOUT_GOAL] = goal.coerceIn(1, 7)
        }
    }

    override suspend fun clearAllPreferences() {
        context.dataStore.edit { prefs ->
            prefs.clear()
            prefs[PreferencesKeys.IS_ONBOARDING_COMPLETED] = false
        }
    }
}
