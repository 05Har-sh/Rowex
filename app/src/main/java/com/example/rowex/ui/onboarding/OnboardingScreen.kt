package com.example.rowex.ui.onboarding

import android.view.HapticFeedbackConstants
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.with
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rowex.R
import com.example.rowex.ui.components.GlassCard
import com.example.rowex.ui.components.PillToggle
import com.example.rowex.ui.theme.RowexAccent
import com.example.rowex.ui.theme.RowexBorder
import com.example.rowex.ui.theme.RowexMuted
import com.example.rowex.ui.theme.RowexOnAccent
import com.example.rowex.ui.theme.RowexSurface
import kotlinx.coroutines.launch

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun OnboardingScreen(
    viewModel: OnboardingViewModel,
    onOnboardingComplete: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val view = LocalView.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val restoreBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val content = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: ""
                    viewModel.restoreBackup(content, onOnboardingComplete)
                    Toast.makeText(context, "Backup restored successfully!", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(context, "Restore failed: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val stepNumberDisplay = when (state.currentStep) {
        0 -> 1
        1 -> 2
        2 -> 3
        3 -> 4
        4 -> 5
        5 -> 7
        6 -> 8
        7 -> 9
        else -> state.currentStep + 1
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF111111)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top Bar Progress & Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            ) {
                StepProgressBar(
                    currentStep = stepNumberDisplay - 1,
                    totalSteps = 9
                )

                if (state.currentStep > 0) {
                    Spacer(Modifier.height(12.dp))
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        IconButton(
                            onClick = {
                                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                viewModel.previousStep()
                            },
                            modifier = Modifier.align(Alignment.CenterStart)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(RowexSurface)
                                    .border(1.dp, RowexBorder, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Text(
                            text = "Step $stepNumberDisplay of 9",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = RowexMuted
                        )

                        if (state.currentStep == 6) {
                            TextButton(
                                onClick = {
                                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                    viewModel.nextStep(onOnboardingComplete)
                                },
                                modifier = Modifier.align(Alignment.CenterEnd)
                            ) {
                                Text("Skip", color = RowexMuted, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Step Content
            AnimatedContent(
                targetState = state.currentStep,
                transitionSpec = {
                    if (targetState > initialState) {
                        slideInHorizontally { width -> width } + fadeIn() with
                                slideOutHorizontally { width -> -width } + fadeOut()
                    } else {
                        slideInHorizontally { width -> -width } + fadeIn() with
                                slideOutHorizontally { width -> width } + fadeOut()
                    }
                },
                modifier = Modifier.weight(1f)
            ) { step ->
                when (step) {
                    0 -> Step1WelcomeScreen(
                        onGetStarted = {
                            view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                            viewModel.nextStep(onOnboardingComplete)
                        },
                        onRestoreBackup = {
                            restoreBackupLauncher.launch(arrayOf("application/json", "text/csv", "*/*"))
                        }
                    )
                    1 -> Step2AboutYouScreen(
                        state = state,
                        onNameChange = { viewModel.updateName(it) },
                        onUnitsChange = { viewModel.updateUnitsMode(it) },
                        onAgeChange = { viewModel.updateAge(it) },
                        onSexChange = { viewModel.selectSex(it) },
                        onHeightChange = { viewModel.updateHeight(it) },
                        onWeightChange = { viewModel.updateWeight(it) }
                    )
                    2 -> Step3GoalScreen(
                        selectedGoal = state.topGoal,
                        onGoalSelected = { viewModel.selectGoal(it) }
                    )
                    3 -> Step4ExperienceScreen(
                        selectedLevel = state.experienceLevel,
                        onLevelSelected = { viewModel.selectExperience(it) }
                    )
                    4 -> Step5TrainingSetupScreen(
                        state = state,
                        onDaysPerWeekSelect = { viewModel.selectDaysPerWeek(it) },
                        onDayToggle = { viewModel.toggleDaySelection(it) },
                        onDurationSelect = { viewModel.selectSessionDuration(it) },
                        onLocationSelect = { viewModel.selectTrainLocation(it) }
                    )
                    5 -> Step6ChoosePlanScreen(
                        state = state,
                        onPlanSelect = { viewModel.selectPlan(it) }
                    )
                    6 -> Step7RemindersScreen(
                        state = state,
                        onWorkoutNotifToggle = { viewModel.toggleWorkoutNotif(it) },
                        onReminderDayToggle = { viewModel.toggleReminderDay(it) },
                        onTimeSelect = { viewModel.updateReminderTime(it) }
                    )
                    7 -> Step8AllSetScreen(
                        state = state,
                        onStartTraining = {
                            view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                            viewModel.completeOnboarding(onOnboardingComplete)
                        }
                    )
                }
            }

            // Bottom CTA Button (Steps 1 to 6)
            if (state.currentStep in 1..6) {
                val buttonText = if (state.currentStep == 6) "Allow & continue" else "Continue"
                Button(
                    onClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                        viewModel.nextStep(onOnboardingComplete)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RowexAccent,
                        contentColor = RowexOnAccent
                    ),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp)
                        .height(54.dp)
                ) {
                    Text(
                        text = buttonText,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = RowexOnAccent
                    )
                }
            }
        }
    }
}

@Composable
private fun StepProgressBar(
    currentStep: Int,
    totalSteps: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        for (i in 0 until totalSteps) {
            val isFilled = i <= currentStep
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (isFilled) RowexAccent else Color(0x3328292D))
            )
        }
    }
}

@Composable
private fun Step1WelcomeScreen(
    onGetStarted: () -> Unit,
    onRestoreBackup: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(Modifier.height(20.dp))

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .clip(CircleShape)
                    .background(RowexSurface)
                    .border(1.dp, Color(0x33D8FF9C), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_launcher_foreground),
                    contentDescription = "Rowex Icon",
                    tint = Color.Unspecified,
                    modifier = Modifier.size(110.dp)
                )
            }

            Text(
                text = "ROWEX",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = RowexAccent,
                letterSpacing = 1.sp
            )

            Text(
                text = "Welcome to Rowex",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Log sets, time rest, and track your gym strength progress in seconds.",
                fontSize = 15.sp,
                color = RowexMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            Spacer(Modifier.height(8.dp))

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = RowexSurface,
                border = BorderStroke(1.dp, RowexBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFD2FAEB)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = null,
                            tint = Color(0xFF111111),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Text(
                        text = "Works offline, your data stays on your phone.",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onGetStarted,
                colors = ButtonDefaults.buttonColors(containerColor = RowexAccent, contentColor = RowexOnAccent),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text("Get started", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = RowexOnAccent)
            }

            Button(
                onClick = onRestoreBackup,
                colors = ButtonDefaults.buttonColors(containerColor = RowexSurface, contentColor = Color.White),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, RowexBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text("Restore from backup", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

@Composable
private fun Step2AboutYouScreen(
    state: OnboardingUiState,
    onNameChange: (String) -> Unit,
    onUnitsChange: (String) -> Unit,
    onAgeChange: (String) -> Unit,
    onSexChange: (String) -> Unit,
    onHeightChange: (String) -> Unit,
    onWeightChange: (String) -> Unit
) {
    val isMetric = state.unitsMode == "metric"

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "About you",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Only units are required—everything else is optional.",
                    fontSize = 14.sp,
                    color = RowexMuted
                )
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("What should we call you?", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text("Optional", color = RowexMuted, fontSize = 12.sp)
                }
                OutlinedTextField(
                    value = state.nameText,
                    onValueChange = onNameChange,
                    placeholder = { Text("Alex", color = RowexMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = RowexSurface,
                        unfocusedContainerColor = RowexSurface,
                        focusedBorderColor = RowexAccent,
                        unfocusedBorderColor = RowexBorder,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = RowexSurface,
                border = BorderStroke(1.dp, RowexBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Units", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("Used for all logging", color = RowexMuted, fontSize = 13.sp)
                    }

                    Row(
                        modifier = Modifier
                            .height(40.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFF111111))
                            .border(1.dp, RowexBorder, RoundedCornerShape(50))
                            .padding(3.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(50))
                                .background(if (isMetric) RowexAccent else Color.Transparent)
                                .clickable { onUnitsChange("metric") },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("kg / cm", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (isMetric) RowexOnAccent else Color.White)
                        }
                        Spacer(Modifier.width(4.dp))
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(50))
                                .background(if (!isMetric) RowexAccent else Color.Transparent)
                                .clickable { onUnitsChange("imperial") },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("lb / in", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (!isMetric) RowexOnAccent else Color.White)
                        }
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Age", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text("Optional · age-suited defaults", color = RowexMuted, fontSize = 12.sp)
                }
                OutlinedTextField(
                    value = state.ageText,
                    onValueChange = onAgeChange,
                    placeholder = { Text("26", color = RowexMuted) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = RowexSurface,
                        unfocusedContainerColor = RowexSurface,
                        focusedBorderColor = RowexAccent,
                        unfocusedBorderColor = RowexBorder,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Sex", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text("Optional · strength standards", color = RowexMuted, fontSize = 12.sp)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Male", "Female", "Prefer not").forEach { option ->
                        val isSelected = state.sex == option
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .clip(RoundedCornerShape(50))
                                .background(if (isSelected) RowexSurface else RowexSurface.copy(alpha = 0.5f))
                                .border(1.dp, if (isSelected) RowexAccent else RowexBorder, RoundedCornerShape(50))
                                .clickable { onSexChange(option) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = option,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else RowexMuted
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(if (isMetric) "Height (cm)" else "Height (in)", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = state.heightText,
                        onValueChange = onHeightChange,
                        placeholder = { Text(if (isMetric) "178" else "70", color = RowexMuted) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = RowexSurface,
                            unfocusedContainerColor = RowexSurface,
                            focusedBorderColor = RowexAccent,
                            unfocusedBorderColor = RowexBorder,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(if (isMetric) "Weight (kg)" else "Weight (lb)", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = state.weightText,
                        onValueChange = onWeightChange,
                        placeholder = { Text(if (isMetric) "76" else "167", color = RowexMuted) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = RowexSurface,
                            unfocusedContainerColor = RowexSurface,
                            focusedBorderColor = RowexAccent,
                            unfocusedBorderColor = RowexBorder,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun Step3GoalScreen(
    selectedGoal: String,
    onGoalSelected: (String) -> Unit
) {
    val goals = listOf(
        "Build muscle" to Icons.Default.FitnessCenter,
        "Get stronger" to Icons.Default.Bolt,
        "Lose fat" to Icons.Default.LocalFireDepartment,
        "General fitness" to Icons.Default.Favorite,
        "Just track my workouts" to Icons.AutoMirrored.Filled.FormatListBulleted
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(
                text = "Your goal",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Pick one primary focus for your training.",
                fontSize = 14.sp,
                color = RowexMuted
            )
        }

        goals.forEach { (title, icon) ->
            val isSelected = selectedGoal == title
            Surface(
                onClick = { onGoalSelected(title) },
                shape = RoundedCornerShape(20.dp),
                color = if (isSelected) Color(0xFFF9CFFB) else RowexSurface,
                border = BorderStroke(1.dp, if (isSelected) Color(0xFFF9CFFB) else RowexBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (isSelected) Color(0xFF111111) else Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = title,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color(0xFF111111) else Color.White
                        )
                    }

                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF111111)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Step4ExperienceScreen(
    selectedLevel: String,
    onLevelSelected: (String) -> Unit
) {
    val levels = listOf(
        "Beginner" to "Under 6 months of consistent lifting",
        "Intermediate" to "6 months to 2 years of training",
        "Advanced" to "2+ years of structured training"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(
                text = "Experience",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Helps us tune starting volume and plan suggestions.",
                fontSize = 14.sp,
                color = RowexMuted
            )
        }

        levels.forEach { (title, subtitle) ->
            val isSelected = selectedLevel == title
            Surface(
                onClick = { onLevelSelected(title) },
                shape = RoundedCornerShape(20.dp),
                color = if (isSelected) Color(0xFFD2FAEB) else RowexSurface,
                border = BorderStroke(1.dp, if (isSelected) Color(0xFFD2FAEB) else RowexBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color(0xFF111111) else Color.White
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = subtitle,
                            fontSize = 13.sp,
                            color = if (isSelected) Color(0xFF111111).copy(alpha = 0.75f) else RowexMuted
                        )
                    }

                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF111111)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Step5TrainingSetupScreen(
    state: OnboardingUiState,
    onDaysPerWeekSelect: (Int) -> Unit,
    onDayToggle: (String) -> Unit,
    onDurationSelect: (String) -> Unit,
    onLocationSelect: (String) -> Unit
) {
    val dayLabels = listOf("M", "T", "W", "T", "F", "S", "S")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Training setup",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Set your weekly rhythm and available gear.",
                    fontSize = 14.sp,
                    color = RowexMuted
                )
            }
        }

        // Section 1: How many days a week?
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "How many days a week?",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    (1..7).forEach { num ->
                        val isSelected = state.daysPerWeek == num
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) RowexAccent else RowexSurface)
                                .border(1.dp, if (isSelected) RowexAccent else RowexBorder, CircleShape)
                                .clickable { onDaysPerWeekSelect(num) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = num.toString(),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) RowexOnAccent else Color.White
                            )
                        }
                    }
                }
            }
        }

        // Section 2: Which days? (Optional)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Which days?",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Optional",
                        color = RowexMuted,
                        fontSize = 13.sp
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    dayLabels.forEachIndexed { idx, day ->
                        val dayKey = "$day-$idx"
                        val isSelected = state.selectedDays.contains(dayKey)
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) Color(0xFFF9CFFB) else RowexSurface)
                                .border(1.dp, if (isSelected) Color(0xFFF9CFFB) else RowexBorder, CircleShape)
                                .clickable { onDayToggle(dayKey) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = day,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color(0xFF111111) else RowexMuted
                            )
                        }
                    }
                }
            }
        }

        // Section 3: How long is a session?
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "How long is a session?",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("30 min", "45 min", "60 min", "90 min").forEach { option ->
                        val isSelected = state.sessionDuration == option
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .clip(RoundedCornerShape(50))
                                .background(if (isSelected) RowexAccent else RowexSurface)
                                .border(1.dp, if (isSelected) RowexAccent else RowexBorder, RoundedCornerShape(50))
                                .clickable { onDurationSelect(option) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = option,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) RowexOnAccent else Color.White
                            )
                        }
                    }
                }
            }
        }

        // Section 4: Where do you train?
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Where do you train?",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                listOf("Full gym", "Home with dumbbells", "Bodyweight only").forEach { option ->
                    val isSelected = state.trainLocation == option
                    Surface(
                        onClick = { onLocationSelect(option) },
                        shape = RoundedCornerShape(20.dp),
                        color = if (isSelected) Color(0xFFD2FAEB) else RowexSurface,
                        border = BorderStroke(1.dp, if (isSelected) Color(0xFFD2FAEB) else RowexBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = option,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color(0xFF111111) else Color.White
                            )

                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF111111)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .border(1.5.dp, RowexMuted, CircleShape)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun Step6ChoosePlanScreen(
    state: OnboardingUiState,
    onPlanSelect: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column {
            Text(
                text = "Choose your plan",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Matched to ${state.daysPerWeek} days/week and ${state.experienceLevel.lowercase()} experience.",
                fontSize = 14.sp,
                color = RowexMuted
            )
        }

        // Card 1: Recommended (Upper / Lower)
        val isCard1 = state.selectedPlan == "Upper / Lower"
        Surface(
            onClick = { onPlanSelect("Upper / Lower") },
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Recommended · ${state.daysPerWeek} days/wk",
                        fontSize = 12.sp,
                        color = Color(0xFF666666),
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Upper / Lower",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF111111)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Balanced hypertrophy & strength split",
                        fontSize = 13.sp,
                        color = Color(0xFF555555)
                    )
                }

                if (isCard1) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFD2FAEB)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = null,
                            tint = Color(0xFF111111),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // Card 2: Full Body (Soft Pink)
        val isCard2 = state.selectedPlan == "Full Body"
        Surface(
            onClick = { onPlanSelect("Full Body") },
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFFF9CFFB),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "2-3 days/wk",
                        fontSize = 12.sp,
                        color = Color(0xFF666666),
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Full Body",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF111111)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Compound lifts every session",
                        fontSize = 13.sp,
                        color = Color(0xFF555555)
                    )
                }

                if (isCard2) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF111111)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // Card 3: Push / Pull / Legs (Soft Mint)
        val isCard3 = state.selectedPlan == "Push / Pull / Legs"
        Surface(
            onClick = { onPlanSelect("Push / Pull / Legs") },
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFFD2FAEB),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "5-6 days/wk",
                        fontSize = 12.sp,
                        color = Color(0xFF666666),
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Push / Pull / Legs",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF111111)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "High-volume muscle group rotation",
                        fontSize = 13.sp,
                        color = Color(0xFF555555)
                    )
                }

                if (isCard3) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF111111)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // 2-Column Row for "Build my own" and "Start an empty workout"
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val isBuildOwn = state.selectedPlan == "Build my own"
            Surface(
                onClick = { onPlanSelect("Build my own") },
                shape = RoundedCornerShape(20.dp),
                color = if (isBuildOwn) RowexAccent else RowexSurface,
                border = BorderStroke(1.dp, if (isBuildOwn) RowexAccent else RowexBorder),
                modifier = Modifier
                    .weight(1f)
                    .height(95.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Icon(
                        Icons.Default.Tune,
                        contentDescription = null,
                        tint = if (isBuildOwn) RowexOnAccent else RowexAccent,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "Build my own",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isBuildOwn) RowexOnAccent else Color.White
                    )
                }
            }

            val isEmptyWorkout = state.selectedPlan == "Start an empty workout"
            Surface(
                onClick = { onPlanSelect("Start an empty workout") },
                shape = RoundedCornerShape(20.dp),
                color = if (isEmptyWorkout) RowexAccent else RowexSurface,
                border = BorderStroke(1.dp, if (isEmptyWorkout) RowexAccent else RowexBorder),
                modifier = Modifier
                    .weight(1f)
                    .height(95.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Icon(
                        Icons.Default.Bolt,
                        contentDescription = null,
                        tint = if (isEmptyWorkout) RowexOnAccent else RowexAccent,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "Start an empty workout",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isEmptyWorkout) RowexOnAccent else Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun Step7RemindersScreen(
    state: OnboardingUiState,
    onWorkoutNotifToggle: (Boolean) -> Unit,
    onReminderDayToggle: (String) -> Unit,
    onTimeSelect: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Reminders",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Optional nudges on your training days. No spam, ever.",
                    fontSize = 14.sp,
                    color = RowexMuted
                )
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = RowexSurface,
                border = BorderStroke(1.dp, RowexBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFF9CFFB)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Notifications,
                                contentDescription = null,
                                tint = Color(0xFF111111),
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Column {
                            Text("Workout reminders", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("Local phone notifications", color = RowexMuted, fontSize = 13.sp)
                        }
                    }

                    PillToggle(checked = state.workoutNotif, onCheckedChange = onWorkoutNotifToggle)
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Reminder days",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val dayLabels = listOf("M", "T", "W", "T", "F", "S", "S")
                    dayLabels.forEachIndexed { idx, day ->
                        val dayKey = "$day-$idx"
                        val isSelected = state.reminderDays.contains(dayKey)
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) RowexAccent else RowexSurface)
                                .border(1.dp, if (isSelected) RowexAccent else RowexBorder, CircleShape)
                                .clickable { onReminderDayToggle(dayKey) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = day,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) RowexOnAccent else RowexMuted
                            )
                        }
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = RowexSurface,
                border = BorderStroke(1.dp, RowexBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Reminder time",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )

                    val timeOptions = listOf("08:00", "17:00", "18:00", "20:00")
                    Surface(
                        onClick = {
                            val curIdx = timeOptions.indexOf(state.reminderTime)
                            val nextIdx = if (curIdx >= 0) (curIdx + 1) % timeOptions.size else 0
                            onTimeSelect(timeOptions[nextIdx])
                        },
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF111111),
                        border = BorderStroke(1.dp, RowexBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = state.reminderTime,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Icon(
                                Icons.Default.AccessTime,
                                contentDescription = null,
                                tint = RowexMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFFD2FAEB),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF111111).copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Shield,
                            contentDescription = null,
                            tint = Color(0xFF111111),
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Text(
                        text = "We'll ask for Android notification permission when you tap Continue.",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF111111),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun Step8AllSetScreen(
    state: OnboardingUiState,
    onStartTraining: () -> Unit
) {
    val displayName = state.nameText.ifBlank { "Athlete" }
    val formattedDays = remember(state.reminderDays) {
        if (state.reminderDays.isEmpty()) "None"
        else state.reminderDays.map { it.substringBefore("-") }.joinToString(" ")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(Modifier.height(10.dp))

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(RowexAccent),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = null,
                    tint = RowexOnAccent,
                    modifier = Modifier.size(48.dp)
                )
            }

            Text(
                text = "You're all set, $displayName",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Everything is saved offline on your phone.",
                fontSize = 14.sp,
                color = RowexMuted,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(4.dp))

            // 2-Column Row: Goal & Experience
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFFF9CFFB),
                    modifier = Modifier
                        .weight(1f)
                        .height(72.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Goal", fontSize = 12.sp, color = Color(0xFF555555), fontWeight = FontWeight.Medium)
                        Text(
                            text = state.topGoal.ifBlank { "Build muscle" },
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF111111)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFFD2FAEB),
                    modifier = Modifier
                        .weight(1f)
                        .height(72.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Experience", fontSize = 12.sp, color = Color(0xFF555555), fontWeight = FontWeight.Medium)
                        Text(
                            text = state.experienceLevel.ifBlank { "Intermediate" },
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF111111)
                        )
                    }
                }
            }

            // Middle Card: Selected Plan
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Selected plan", fontSize = 12.sp, color = Color(0xFF666666), fontWeight = FontWeight.Medium)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = state.selectedPlan,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF111111)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFF111111))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "${state.daysPerWeek} days/wk",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            // Bottom Details Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = RowexSurface,
                border = BorderStroke(1.dp, RowexBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Session & gear", fontSize = 13.sp, color = RowexMuted)
                        Text("${state.sessionDuration} · ${state.trainLocation}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Safety", fontSize = 13.sp, color = RowexMuted)
                        Text("No restrictions", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Units", fontSize = 13.sp, color = RowexMuted)
                        Text(if (state.unitsMode == "imperial") "lb / in" else "kg / cm", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Reminders", fontSize = 13.sp, color = RowexMuted)
                        Text("$formattedDays · ${state.reminderTime}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }

        Button(
            onClick = onStartTraining,
            colors = ButtonDefaults.buttonColors(containerColor = RowexAccent, contentColor = RowexOnAccent),
            shape = RoundedCornerShape(50),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
                .height(54.dp)
        ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = RowexOnAccent, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text("Start first workout", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = RowexOnAccent)
        }
    }
}
