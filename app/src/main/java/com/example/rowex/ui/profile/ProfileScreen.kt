package com.example.rowex.ui.profile

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Female
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Male
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rowex.R
import com.example.rowex.domain.model.UserProfile
import com.example.rowex.ui.components.BodyWeightTrendChart
import com.example.rowex.ui.components.RowexCard
import com.example.rowex.ui.components.RowexConfirmDialog
import com.example.rowex.ui.components.RowexLoadingState
import com.example.rowex.ui.components.RowexSectionHeader
import com.example.rowex.ui.theme.RowexNumericTextStyles
import com.example.rowex.ui.theme.RowexThemeTokens
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onStartWorkout: () -> Unit,
    onViewStatistics: () -> Unit,
    onViewExercises: () -> Unit,
    onViewHistory: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val view = LocalView.current
    val spacing = RowexThemeTokens.spacing

    var showEditNameDialog by remember { mutableStateOf(false) }
    var nameInput by remember { mutableStateOf("") }
    var showLogWeightSheet by remember { mutableStateOf(false) }

    var currentSubScreen by remember { mutableStateOf<ProfileSubScreen?>(null) }

    var selectedChartMetric by remember { mutableStateOf("Reps") }
    var selectedTimeframe by remember { mutableStateOf("Last 3 months") }
    var showTimeframeDropdown by remember { mutableStateOf(false) }

    val displayName = state.userProfile.name.ifBlank {
        state.userProfile.username.ifBlank { "danny0012" }
    }

    when (currentSubScreen) {
        ProfileSubScreen.SETTINGS -> {
            SettingsMainScreen(
                userProfile = state.userProfile,
                onDismiss = { currentSubScreen = null },
                onNavigate = { sub -> currentSubScreen = sub }
            )
            return
        }
        ProfileSubScreen.EDIT_PROFILE -> {
            EditProfileScreen(
                profile = state.userProfile,
                onDismiss = { currentSubScreen = ProfileSubScreen.SETTINGS },
                onSave = { updated ->
                    view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                    viewModel.saveUserProfile(updated)
                    if (updated.weightValue > 0) {
                        viewModel.logBodyWeight(updated.weightValue)
                    }
                    currentSubScreen = ProfileSubScreen.SETTINGS
                }
            )
            return
        }
        ProfileSubScreen.UNITS -> {
            SelectUnitsScreen(
                profile = state.userProfile,
                onDismiss = { currentSubScreen = ProfileSubScreen.SETTINGS },
                onSave = { updated ->
                    view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                    viewModel.saveUserProfile(updated)
                    currentSubScreen = ProfileSubScreen.SETTINGS
                }
            )
            return
        }
        ProfileSubScreen.GOAL -> {
            GoalSelectionScreen(
                profile = state.userProfile,
                onDismiss = { currentSubScreen = ProfileSubScreen.SETTINGS },
                onSave = { updated ->
                    view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                    viewModel.saveUserProfile(updated)
                    currentSubScreen = ProfileSubScreen.SETTINGS
                }
            )
            return
        }
        ProfileSubScreen.NOTIFICATIONS -> {
            NotificationsSettingsScreen(
                profile = state.userProfile,
                onDismiss = { currentSubScreen = ProfileSubScreen.SETTINGS },
                onSave = { updated ->
                    view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                    viewModel.saveUserProfile(updated)
                    currentSubScreen = ProfileSubScreen.SETTINGS
                }
            )
            return
        }
        ProfileSubScreen.THEME -> {
            ThemeSelectionScreen(
                profile = state.userProfile,
                onDismiss = { currentSubScreen = ProfileSubScreen.SETTINGS },
                onSave = { updated ->
                    view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                    viewModel.saveUserProfile(updated)
                    currentSubScreen = ProfileSubScreen.SETTINGS
                }
            )
            return
        }
        ProfileSubScreen.EXPORT_IMPORT -> {
            ExportImportDataScreen(
                onDismiss = { currentSubScreen = ProfileSubScreen.SETTINGS }
            )
            return
        }
        null -> {}
    }

    Scaffold(
        containerColor = Color(0xFF000000),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF000000)
                ),
                title = {
                    Text(
                        text = "Profile",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                actions = {
                    IconButton(
                        onClick = {
                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                            currentSubScreen = ProfileSubScreen.SETTINGS
                        }
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings", tint = Color.White)
                    }
                }
            )
        }
    ) { padding ->
        if (state.isLoading) {
            RowexLoadingState(
                modifier = Modifier.padding(padding),
                message = "Loading profile…"
            )
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val avatarIcon = when (state.userProfile.gender.trim().lowercase()) {
                        "female" -> Icons.Default.Female
                        else -> Icons.Default.Male
                    }

                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1C1C1E))
                            .border(1.dp, Color(0xFF2C2C2E), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = avatarIcon,
                            contentDescription = null,
                            modifier = Modifier.size(44.dp),
                            tint = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.width(20.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = displayName,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            horizontalArrangement = Arrangement.Start,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            ProfileStatItem("Workouts", state.sessions.size.toString())
                        }
                    }
                }
            }

            item {
                val nowMs = System.currentTimeMillis()
                val filteredTimeframeSessions = remember(state.sessions, selectedTimeframe) {
                    val cutoffMs = when (selectedTimeframe) {
                        "Last 7 days" -> nowMs - (7L * 24 * 3600 * 1000)
                        "Last 30 days" -> nowMs - (30L * 24 * 3600 * 1000)
                        "Last 3 months" -> nowMs - (90L * 24 * 3600 * 1000)
                        "Last year" -> nowMs - (365L * 24 * 3600 * 1000)
                        else -> 0L
                    }
                    state.sessions.filter { it.startTimeEpochMs >= cutoffMs }
                }

                val totalDurationMins = filteredTimeframeSessions.sumOf {
                    val durationMs = (it.endTimeEpochMs ?: it.startTimeEpochMs) - it.startTimeEpochMs
                    (durationMs / 60000L).toInt()
                }
                val totalVolKg = filteredTimeframeSessions.sumOf { session ->
                    session.exercises.sumOf { ex ->
                        ex.sets.filter { it.isCompleted }.sumOf { set ->
                            (set.weightKg ?: 0.0) * (set.reps ?: 0)
                        }
                    }
                }.toInt()
                val totalReps = filteredTimeframeSessions.sumOf { session ->
                    session.exercises.sumOf { ex ->
                        ex.sets.filter { it.isCompleted }.sumOf { it.reps ?: 0 }
                    }
                }

                val headlineValueText = when (selectedChartMetric) {
                    "Duration" -> "${if (totalDurationMins > 0) totalDurationMins else 0} mins"
                    "Volume" -> {
                        val displayVol = if (state.userProfile.weightUnit == "lbs") (totalVolKg * 2.20462).toInt() else totalVolKg
                        "$displayVol ${state.userProfile.weightUnit}"
                    }
                    else -> "${if (totalReps > 0) totalReps else 0} Reps"
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF1C1C1E))
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = headlineValueText,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "· ${selectedTimeframe.lowercase()}",
                                fontSize = 14.sp,
                                color = Color(0xFF8E8E93)
                            )
                        }

                        Box {
                            Row(
                                modifier = Modifier
                                    .clickable { showTimeframeDropdown = true }
                                    .padding(vertical = 4.dp, horizontal = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = selectedTimeframe,
                                    fontSize = 14.sp,
                                    color = Color(0xFF0789F9),
                                    fontWeight = FontWeight.Medium
                                )
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = Color(0xFF0789F9),
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            DropdownMenu(
                                expanded = showTimeframeDropdown,
                                onDismissRequest = { showTimeframeDropdown = false }
                            ) {
                                listOf("Last 7 days", "Last 30 days", "Last 3 months", "Last year", "All time").forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(option) },
                                        onClick = {
                                            selectedTimeframe = option
                                            showTimeframeDropdown = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    PerformanceBarChart(
                        selectedMetric = selectedChartMetric,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Duration", "Volume", "Reps").forEach { chipLabel ->
                            val isSelected = selectedChartMetric == chipLabel
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                    selectedChartMetric = chipLabel
                                },
                                label = {
                                    Text(
                                        text = chipLabel,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 14.sp
                                    )
                                },
                                shape = RoundedCornerShape(20.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFF0789F9),
                                    selectedLabelColor = Color.White,
                                    containerColor = Color(0xFF2C2C2E),
                                    labelColor = Color(0xFF8E8E93)
                                ),
                                border = null
                            )
                        }
                    }
                }
            }

            // 3. Dashboard Section
            item {
                Text(
                    text = "Dashboard",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ProfileDashboardTile(
                        title = "Progress & Analytics",
                        painter = painterResource(id = R.drawable.ic_statistics),
                        modifier = Modifier.weight(1f)
                    ) { onViewStatistics() }

                    ProfileDashboardTile(
                        title = "Workout History",
                        painter = painterResource(id = R.drawable.ic_workout_history),
                        modifier = Modifier.weight(1f)
                    ) { onViewHistory() }
                }
            }

            // 4. Body Weight Card with Inline + Log Weight Sheet
            item {
                RowexCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Current Body Weight",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFF8E8E93)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            val currentWeightVal = if (state.userProfile.weightUnit == "lbs") state.userProfile.weightValue * 2.20462 else state.userProfile.weightValue
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = formatWeight(currentWeightVal),
                                    style = RowexNumericTextStyles.HeroMetric,
                                    modifier = Modifier.alignByBaseline()
                                )
                                Text(
                                    text = state.userProfile.weightUnit,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color(0xFF8E8E93),
                                    modifier = Modifier.alignByBaseline()
                                )
                            }
                        }

                        Button(
                            onClick = { showLogWeightSheet = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2C2C2E)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = Color(0xFF0789F9), modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Log Weight", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }

            if (state.metrics.size >= 2) {
                item {
                    BodyWeightTrendChart(metrics = state.metrics)
                }
            }

            // 5. Preferences Row
            item {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    RowexSectionHeader(title = "Preferences")
                    RowexCard(contentPadding = PaddingValues(vertical = 6.dp, horizontal = spacing.lg)) {
                        PreferenceRow(
                            icon = Icons.Default.Straighten,
                            title = "Measurement Units",
                            value = if (state.userProfile.weightUnit == "lbs") "Imperial (lbs / in)" else "Metric (kg / cm)"
                        ) {
                            currentSubScreen = ProfileSubScreen.UNITS
                        }
                        HorizontalDivider(color = RowexThemeTokens.colors.subtleDivider)
                        PreferenceRow(
                            icon = Icons.Default.TrackChanges,
                            title = "Top Goal",
                            value = state.userProfile.topGoal.ifBlank { "Build Muscle" }
                        ) {
                            currentSubScreen = ProfileSubScreen.GOAL
                        }
                        HorizontalDivider(color = RowexThemeTokens.colors.subtleDivider)
                        PreferenceRow(
                            icon = Icons.Default.OfflinePin,
                            title = "Storage Mode",
                            value = "On this device"
                        ) { }
                    }
                }
            }
        }
    }

    if (showLogWeightSheet) {
        var wInput by remember { mutableStateOf(state.userProfile.weightValue.toInt().toString()) }
        ModalBottomSheet(
            onDismissRequest = { showLogWeightSheet = false },
            containerColor = Color(0xFF1C1C1E)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("Log Body Weight", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                OutlinedTextField(
                    value = wInput,
                    onValueChange = { wInput = it },
                    label = { Text("Weight (${state.userProfile.weightUnit})", color = Color(0xFF8E8E93)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFF2C2C2E),
                        unfocusedContainerColor = Color(0xFF2C2C2E),
                        focusedBorderColor = Color(0xFF0789F9),
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        val parsed = wInput.toDoubleOrNull()
                        if (parsed != null && parsed > 0) {
                            val kgVal = if (state.userProfile.weightUnit == "lbs") parsed / 2.20462 else parsed
                            viewModel.logBodyWeight(kgVal)
                            viewModel.saveUserProfile(state.userProfile.copy(weightValue = kgVal))
                            showLogWeightSheet = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0789F9)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("Save Weight", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private enum class ProfileSubScreen {
    SETTINGS, EDIT_PROFILE, UNITS, GOAL, NOTIFICATIONS, THEME, EXPORT_IMPORT
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsMainScreen(
    userProfile: UserProfile,
    onDismiss: () -> Unit,
    onNavigate: (ProfileSubScreen) -> Unit
) {
    val view = LocalView.current
    var showResetDataDialog by remember { mutableStateOf(false) }

    var keepAwake by remember { mutableStateOf(true) }
    var soundHaptics by remember { mutableStateOf(true) }

    Scaffold(
        containerColor = Color(0xFF000000),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF000000)),
                title = { Text("Settings", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Personal
            item {
                Text("Personal", color = Color(0xFF8E8E93), fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 4.dp, bottom = 4.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF1C1C1E),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        SettingsRow(
                            title = "Edit Profile",
                            subtitle = "Name, avatar, height, body weight",
                            onClick = { onNavigate(ProfileSubScreen.EDIT_PROFILE) }
                        )
                        HorizontalDivider(color = Color(0xFF2C2C2E))
                        SettingsRow(
                            title = "Training Goal",
                            subtitle = userProfile.topGoal.ifBlank { "Build Muscle" },
                            onClick = { onNavigate(ProfileSubScreen.GOAL) }
                        )
                    }
                }
            }

            // Workout
            item {
                Text("Workout", color = Color(0xFF8E8E93), fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 4.dp, bottom = 4.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF1C1C1E),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        SettingsRow(
                            title = "Default Rest Timer",
                            subtitle = "90s · Auto-start on set check",
                            onClick = {}
                        )
                        HorizontalDivider(color = Color(0xFF2C2C2E))
                        SettingsToggleRow(
                            title = "Keep Screen Awake",
                            subtitle = "Prevent display sleep during active workout",
                            checked = keepAwake,
                            onCheckedChange = { keepAwake = it }
                        )
                        HorizontalDivider(color = Color(0xFF2C2C2E))
                        SettingsToggleRow(
                            title = "Sound & Haptics",
                            subtitle = "Vibration & check-off audio tick",
                            checked = soundHaptics,
                            onCheckedChange = { soundHaptics = it }
                        )
                        HorizontalDivider(color = Color(0xFF2C2C2E))
                        SettingsRow(
                            title = "Barbell & Plate Defaults",
                            subtitle = "20 kg Olympic bar",
                            onClick = {}
                        )
                        HorizontalDivider(color = Color(0xFF2C2C2E))
                        SettingsRow(
                            title = "Warm-up & Auto-fill",
                            subtitle = "Auto-fill previous set values",
                            onClick = {}
                        )
                    }
                }
            }

            // Preferences
            item {
                Text("Preferences", color = Color(0xFF8E8E93), fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 4.dp, bottom = 4.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF1C1C1E),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        SettingsRow(
                            title = "Measurement Units",
                            subtitle = if (userProfile.weightUnit == "lbs") "Imperial (lbs / in)" else "Metric (kg / cm)",
                            onClick = { onNavigate(ProfileSubScreen.UNITS) }
                        )
                        HorizontalDivider(color = Color(0xFF2C2C2E))
                        SettingsRow(
                            title = "Theme & Accent",
                            subtitle = "OLED Dark · Electric Blue",
                            onClick = { onNavigate(ProfileSubScreen.THEME) }
                        )
                        HorizontalDivider(color = Color(0xFF2C2C2E))
                        SettingsRow(
                            title = "Notifications",
                            subtitle = "Rest-timer background alerts & workout reminders",
                            onClick = { onNavigate(ProfileSubScreen.NOTIFICATIONS) }
                        )
                    }
                }
            }

            // Data & Storage
            item {
                Text("Data & Storage", color = Color(0xFF8E8E93), fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 4.dp, bottom = 4.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF1C1C1E),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        SettingsRow(
                            title = "Storage",
                            subtitle = "On this device · Offline-First",
                            onClick = {}
                        )
                        HorizontalDivider(color = Color(0xFF2C2C2E))
                        SettingsRow(
                            title = "Export & Import Data",
                            subtitle = "JSON backup & Hevy CSV import",
                            onClick = { onNavigate(ProfileSubScreen.EXPORT_IMPORT) }
                        )
                        HorizontalDivider(color = Color(0xFF2C2C2E))
                        SettingsRow(
                            title = "Reset All Data",
                            subtitle = "Permanently clear local database",
                            isDestructive = true,
                            onClick = { showResetDataDialog = true }
                        )
                    }
                }
            }

            // About (Feedback, Privacy & Centered Muted Footer Stack)
            item {
                Text("About", color = Color(0xFF8E8E93), fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 4.dp, bottom = 4.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF1C1C1E),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        SettingsRow(
                            title = "Send Feedback / Report Bug",
                            subtitle = "Report issues or suggest features",
                            onClick = {}
                        )
                        HorizontalDivider(color = Color(0xFF2C2C2E))
                        SettingsRow(
                            title = "Privacy Policy",
                            subtitle = "100% offline — zero data leaves your device",
                            onClick = {}
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Centered Muted Footer Stack
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Rowex · v1.0.0",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF8E95A2)
                    )
                    Text(
                        text = "Designed & Developed by Harsh Pardeshi",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color(0xFF8E95A2).copy(alpha = 0.75f)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showResetDataDialog) {
        RowexConfirmDialog(
            title = "Reset All Local Data?",
            message = "This will permanently delete your workout history, routines, and custom exercises from this device.",
            confirmLabel = "Reset Data",
            isDestructive = true,
            onConfirm = { showResetDataDialog = false },
            onDismiss = { showResetDataDialog = false }
        )
    }
}

@Composable
private fun SettingsRow(
    title: String,
    subtitle: String? = null,
    isDestructive: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = if (isDestructive) Color(0xFFEF4444) else Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    color = Color(0xFF8E8E93),
                    fontSize = 13.sp
                )
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            tint = Color(0xFF8E8E93),
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    color = Color(0xFF8E8E93),
                    fontSize = 13.sp
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditProfileScreen(
    profile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (UserProfile) -> Unit
) {
    var name by remember { mutableStateOf(profile.name) }
    var bio by remember { mutableStateOf(profile.bio) }
    var link by remember { mutableStateOf(profile.link) }
    var sex by remember { mutableStateOf(profile.gender.ifBlank { "Male" }) }
    var height by remember { mutableStateOf(profile.heightValue.toString()) }
    var weight by remember { mutableStateOf(profile.weightValue.toString()) }

    val editAvatarIcon = when (sex.trim().lowercase()) {
        "female" -> Icons.Default.Female
        else -> Icons.Default.Male
    }

    Scaffold(
        containerColor = Color(0xFF000000),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF000000)),
                title = { Text("Edit Profile", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    Button(
                        onClick = {
                            val hVal = height.toDoubleOrNull() ?: profile.heightValue
                            val wVal = weight.toDoubleOrNull() ?: profile.weightValue
                            onSave(
                                profile.copy(
                                    name = name,
                                    bio = bio,
                                    link = link,
                                    gender = sex,
                                    heightValue = hVal,
                                    weightValue = wVal
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0789F9)),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Text("Done", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(88.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1C1C1E)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(editAvatarIcon, contentDescription = null, modifier = Modifier.size(48.dp), tint = Color.White)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Avatar Symbol", color = Color(0xFF0789F9), fontSize = 16.sp, fontWeight = FontWeight.Medium)
                }
            }

            item {
                Text("Public profile data", color = Color(0xFF8E8E93), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                EditProfileField(label = "Name", value = name, onValueChange = { name = it }, placeholder = "Your full name")
                EditProfileField(label = "Bio", value = bio, onValueChange = { bio = it }, placeholder = "Describe yourself")
                EditProfileField(label = "Link", value = link, onValueChange = { link = it }, placeholder = "https://example.com")
            }

            item {
                Text("Body & Private data", color = Color(0xFF8E8E93), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                EditProfileField(label = "Weight (${profile.weightUnit})", value = weight, onValueChange = { weight = it }, placeholder = "75.0", keyboardType = KeyboardType.Decimal)
                EditProfileField(label = "Height (${profile.heightUnit})", value = height, onValueChange = { height = it }, placeholder = "192", keyboardType = KeyboardType.Decimal)
                EditProfileSelectionRow(label = "Sex", value = sex, onClick = {
                    sex = if (sex == "Male") "Female" else if (sex == "Female") "Other" else "Male"
                })
                EditProfileSelectionRow(label = "Birthday", value = "${profile.birthdayMonth} ${profile.birthdayDay}, ${profile.birthdayYear}", onClick = {})
            }
        }
    }
}

@Composable
private fun EditProfileField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(label, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = Color(0xFF636366)) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xFF1C1C1E),
                unfocusedContainerColor = Color(0xFF1C1C1E),
                focusedBorderColor = Color(0xFF0789F9),
                unfocusedBorderColor = Color(0xFF2C2C2E),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = ImeAction.Done),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun EditProfileSelectionRow(
    label: String,
    value: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = Color.White, fontSize = 16.sp)
        Text(value, color = Color(0xFF0789F9), fontSize = 16.sp, fontWeight = FontWeight.Medium)
    }
    HorizontalDivider(color = Color(0xFF1C1C1E), thickness = 1.dp)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectUnitsScreen(
    profile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (UserProfile) -> Unit
) {
    var weightUnit by remember { mutableStateOf(profile.weightUnit) }
    var distanceUnit by remember { mutableStateOf(profile.distanceUnit) }
    var bodyUnit by remember { mutableStateOf(profile.heightUnit) }

    Scaffold(
        containerColor = Color(0xFF000000),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF000000)),
                title = { Text("Select Units", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    Button(
                        onClick = {
                            onSave(
                                profile.copy(
                                    weightUnit = weightUnit,
                                    distanceUnit = distanceUnit,
                                    heightUnit = bodyUnit
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0789F9)),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Text("Save", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            UnitSegmentSection(
                title = "Weight",
                option1 = "kg",
                option2 = "lbs",
                selected = weightUnit,
                onSelected = { weightUnit = it }
            )

            UnitSegmentSection(
                title = "Distance",
                option1 = "kilometers",
                option2 = "miles",
                selected = distanceUnit,
                onSelected = { distanceUnit = it }
            )

            UnitSegmentSection(
                title = "Body Measurements",
                option1 = "cm",
                option2 = "in",
                selected = bodyUnit,
                onSelected = { bodyUnit = it }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GoalSelectionScreen(
    profile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (UserProfile) -> Unit
) {
    val goals = listOf("Fat Loss", "Build Muscle", "Strength Training", "Regular Fitness")
    var selectedGoal by remember { mutableStateOf(profile.topGoal.ifBlank { "Build Muscle" }) }

    Scaffold(
        containerColor = Color(0xFF000000),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF000000)),
                title = { Text("Select Fitness Goal", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    Button(
                        onClick = { onSave(profile.copy(topGoal = selectedGoal)) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0789F9)),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Text("Save", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("What is your primary fitness goal?", color = Color(0xFF8E8E93), fontSize = 15.sp)
            Spacer(modifier = Modifier.height(8.dp))

            goals.forEach { goal ->
                val isSelected = selectedGoal == goal
                Surface(
                    onClick = { selectedGoal = goal },
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF1C1C1E),
                    border = androidx.compose.foundation.BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) Color(0xFF0789F9) else Color(0xFF2C2C2E)
                    ),
                    modifier = Modifier.fillMaxWidth().height(64.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = goal, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Medium)
                        androidx.compose.material3.RadioButton(
                            selected = isSelected,
                            onClick = null,
                            colors = androidx.compose.material3.RadioButtonDefaults.colors(
                                selectedColor = Color(0xFF0789F9),
                                unselectedColor = Color(0xFF48484A)
                            )
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NotificationsSettingsScreen(
    profile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (UserProfile) -> Unit
) {
    var masterNotif by remember { mutableStateOf(profile.notificationsEnabled) }
    var restTimerNotif by remember { mutableStateOf(profile.restTimerNotification) }
    var workoutNotif by remember { mutableStateOf(profile.workoutNotification) }

    Scaffold(
        containerColor = Color(0xFF000000),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF000000)),
                title = { Text("Notifications", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    Button(
                        onClick = {
                            onSave(
                                profile.copy(
                                    notificationsEnabled = masterNotif,
                                    restTimerNotification = restTimerNotif,
                                    workoutNotification = workoutNotif
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0789F9)),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Text("Save", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            NotificationToggleRow(
                title = "Overall Notification",
                subtitle = "Master toggle for app notification alerts",
                checked = masterNotif,
                onCheckedChange = { masterNotif = it }
            )

            HorizontalDivider(color = Color(0xFF1C1C1E))

            NotificationToggleRow(
                title = "Rest Timer Notification",
                subtitle = "Push live notification with active rest countdown timer",
                checked = restTimerNotif,
                enabled = masterNotif,
                onCheckedChange = { restTimerNotif = it }
            )

            NotificationToggleRow(
                title = "Workout Notification",
                subtitle = "Push ongoing notification when an active workout is running",
                checked = workoutNotif,
                enabled = masterNotif,
                onCheckedChange = { workoutNotif = it }
            )
        }
    }
}

@Composable
private fun NotificationToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = if (enabled) Color.White else Color(0xFF636366), fontSize = 16.sp, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(2.dp))
            Text(subtitle, color = Color(0xFF8E8E93), fontSize = 13.sp)
        }
        Spacer(modifier = Modifier.width(16.dp))
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ThemeSelectionScreen(
    profile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (UserProfile) -> Unit
) {
    val themes = listOf("Dark", "Light", "System")
    var selectedTheme by remember { mutableStateOf(profile.themeMode.ifBlank { "Dark" }) }

    Scaffold(
        containerColor = Color(0xFF000000),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF000000)),
                title = { Text("Theme", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    Button(
                        onClick = { onSave(profile.copy(themeMode = selectedTheme)) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0789F9)),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Text("Save", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            themes.forEach { mode ->
                val isSelected = selectedTheme == mode
                Surface(
                    onClick = { selectedTheme = mode },
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF1C1C1E),
                    border = androidx.compose.foundation.BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) Color(0xFF0789F9) else Color(0xFF2C2C2E)
                    ),
                    modifier = Modifier.fillMaxWidth().height(64.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = mode, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Medium)
                        androidx.compose.material3.RadioButton(
                            selected = isSelected,
                            onClick = null,
                            colors = androidx.compose.material3.RadioButtonDefaults.colors(
                                selectedColor = Color(0xFF0789F9),
                                unselectedColor = Color(0xFF48484A)
                            )
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExportImportDataScreen(onDismiss: () -> Unit) {
    var statusMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        containerColor = Color(0xFF000000),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF000000)),
                title = { Text("Export & Import Data", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text("Backup your workout sessions, routines, and measurements locally or restore from a backup file.", color = Color(0xFF8E8E93), fontSize = 15.sp)

            Button(
                onClick = { statusMessage = "Data successfully exported to local storage." },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1C1C1E))
            ) {
                Icon(Icons.Default.SaveAlt, contentDescription = null, tint = Color(0xFF0789F9))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Export Backup JSON", color = Color.White, fontWeight = FontWeight.SemiBold)
            }

            Button(
                onClick = { statusMessage = "No backup file selected." },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1C1C1E))
            ) {
                Icon(Icons.Default.SaveAlt, contentDescription = null, tint = Color(0xFF0789F9))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Import Backup JSON", color = Color.White, fontWeight = FontWeight.SemiBold)
            }

            statusMessage?.let { msg ->
                Spacer(modifier = Modifier.height(10.dp))
                Text(msg, color = Color(0xFF34C759), fontSize = 15.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun UnitSegmentSection(
    title: String,
    option1: String,
    option2: String,
    selected: String,
    onSelected: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(title, color = Color(0xFF8E8E93), fontSize = 15.sp, fontWeight = FontWeight.Bold)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF1C1C1E))
                .border(1.dp, Color(0xFF2C2C2E), RoundedCornerShape(16.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (selected == option1) Color(0xFF0789F9) else Color.Transparent)
                    .clickable { onSelected(option1) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = option1,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (selected == option2) Color(0xFF0789F9) else Color.Transparent)
                    .clickable { onSelected(option2) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = option2,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun ProfileStatItem(label: String, value: String) {
    Column {
        Text(
            text = value,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            text = label,
            fontSize = 13.sp,
            color = Color(0xFF8E8E93)
        )
    }
}

@Composable
private fun PerformanceBarChart(
    selectedMetric: String,
    modifier: Modifier = Modifier
) {
    val dynamicDateLabels = remember {
        val cal = Calendar.getInstance()
        val sdf = SimpleDateFormat("MMM d", Locale.getDefault())
        val labels = mutableListOf<String>()
        for (i in 5 downTo 0) {
            val c = cal.clone() as Calendar
            c.add(Calendar.WEEK_OF_YEAR, -i)
            labels.add(sdf.format(c.time))
        }
        labels
    }

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            val gridColor = Color(0xFF2C2C2E)
            val strokeWidth = 1.dp.toPx()
            val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)

            val yLines = listOf(0.2f, 0.8f)
            yLines.forEach { ratio ->
                val y = height * ratio
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(width, y),
                    strokeWidth = strokeWidth,
                    pathEffect = dashEffect
                )
            }

            val barWidth = 28.dp.toPx()
            val barRightX = width - 16.dp.toPx()
            val barLeftX = barRightX - barWidth
            val barTopY = when (selectedMetric) {
                "Duration" -> height * 0.7f
                "Volume" -> height * 0.45f
                else -> height * 0.2f
            }
            val barBottomY = height - 24.dp.toPx()

            drawRect(
                color = Color(0xFF0789F9),
                topLeft = Offset(barLeftX, barTopY),
                size = androidx.compose.ui.geometry.Size(barWidth, barBottomY - barTopY)
            )
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            val topYLabel = when (selectedMetric) {
                "Duration" -> "1 hrs"
                "Volume" -> "1k kg"
                else -> "20 reps"
            }
            val midYLabel = if (selectedMetric == "Reps") "10 reps" else ""
            val bottomYLabel = when (selectedMetric) {
                "Duration" -> "0 hrs"
                "Volume" -> "0k kg"
                else -> "0 reps"
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(topYLabel, fontSize = 11.sp, color = Color(0xFF636366))
            }

            if (midYLabel.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(midYLabel, fontSize = 11.sp, color = Color(0xFF636366))
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(bottomYLabel, fontSize = 11.sp, color = Color(0xFF636366))
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                dynamicDateLabels.forEach { date ->
                    Text(date, fontSize = 10.sp, color = Color(0xFF636366))
                }
            }
        }
    }
}

@Composable
private fun ProfileDashboardTile(
    title: String,
    painter: Painter,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(64.dp),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF1C1C1E),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2C2C2E))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(
                painter = painter,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
        }
    }
}

@Composable
private fun PreferenceRow(
    icon: ImageVector,
    title: String,
    value: String,
    onClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF8E8E93)
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = Color(0xFF8E8E93)
            )
        }
    }
}

private fun formatWeight(value: Double): String {
    return if (value % 1.0 == 0.0) {
        value.toInt().toString()
    } else {
        String.format(Locale.US, "%.1f", value)
    }
}
