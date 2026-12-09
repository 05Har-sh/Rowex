package com.example.rowex.ui.navigation

sealed class Screen(val route: String) {
    object Onboarding : Screen("onboarding")
    object Home : Screen("home")
    object Workouts : Screen("workouts")
    object History : Screen("history")
    object Progress : Screen("progress")
    object Profile : Screen("profile")
    object ExerciseLibrary : Screen("exercise_library?selectForWorkout={selectForWorkout}") {
        fun createRoute(selectForWorkout: Boolean = false) =
            "exercise_library?selectForWorkout=$selectForWorkout"
    }
    object CreateEditPlan : Screen("create_edit_plan?planId={planId}") {
        fun createRoute(planId: String? = null) = if (planId != null) "create_edit_plan?planId=$planId" else "create_edit_plan"
    }
    object ActiveWorkout : Screen("active_workout?templateId={templateId}&sessionId={sessionId}") {
        fun createRoute(templateId: String? = null, sessionId: String? = null) =
            "active_workout?templateId=${templateId ?: ""}&sessionId=${sessionId ?: ""}"
    }
}
