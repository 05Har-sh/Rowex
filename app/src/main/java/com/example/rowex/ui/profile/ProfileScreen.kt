package com.example.rowex.ui.profile

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.view.HapticFeedbackConstants
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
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
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.border
import com.example.rowex.ui.theme.GlassTokens
import com.example.rowex.ui.theme.glassHighlight
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rowex.R
import com.example.rowex.BuildConfig
import com.example.rowex.domain.model.UserProfile
import com.example.rowex.ui.components.BodyWeightTrendChart
import com.example.rowex.ui.components.GlassCard
import com.example.rowex.ui.components.LimeFilterChip
import com.example.rowex.ui.components.PillToggle
import com.example.rowex.ui.components.RowexBadge
import com.example.rowex.ui.components.RowexCard
import com.example.rowex.ui.components.RowexConfirmDialog
import com.example.rowex.ui.components.RowexLoadingState
import com.example.rowex.ui.components.RowexSectionHeader
import com.example.rowex.ui.components.StripedActivityChart
import com.example.rowex.ui.components.formatWeight
import com.example.rowex.ui.theme.RowexAccent
import com.example.rowex.ui.theme.RowexBorder
import com.example.rowex.ui.theme.RowexMuted
import com.example.rowex.ui.theme.RowexNumericTextStyles
import com.example.rowex.ui.theme.RowexOnAccent
import com.example.rowex.ui.theme.RowexSurface
import com.example.rowex.ui.theme.RowexThemeTokens
import com.example.rowex.ui.utils.displayWeightToKg
import com.example.rowex.ui.utils.kgToDisplayWeight
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

internal enum class ProfileSubScreen {
    SETTINGS,
    EDIT_PROFILE,
    UNITS,
    GOAL,
    NOTIFICATIONS,
    THEME,
    EXPORT_IMPORT
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onStartWorkout: () -> Unit,
    onViewStatistics: () -> Unit,
    onViewExercises: () -> Unit,
    onViewHistory: () -> Unit,
    onResetDataComplete: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()
    val view = LocalView.current
    val spacing = RowexThemeTokens.spacing

    var showEditNameDialog by remember { mutableStateOf(false) }
    var nameInput by remember { mutableStateOf("") }
    var showLogWeightSheet by remember { mutableStateOf(false) }

    var currentSubScreen by remember { mutableStateOf<ProfileSubScreen?>(null) }

    var selectedChartMetric by remember { mutableStateOf("Duration") }
    var selectedTimeframe by remember { mutableStateOf("Last 3 months") }
    var showTimeframeDropdown by remember { mutableStateOf(false) }
    var selectedBarIndex by remember { mutableIntStateOf(3) } // Default Wednesday

    val displayName = state.userProfile.name.ifBlank {
        state.userProfile.username.ifBlank { "Athlete" }
    }

    when (currentSubScreen) {
        ProfileSubScreen.SETTINGS -> {
            SettingsMainScreen(
                userProfile = state.userProfile,
                onDismiss = { currentSubScreen = null },
                onNavigate = { sub -> currentSubScreen = sub },
                onSaveProfile = viewModel::saveUserProfile,
                onResetAllData = { viewModel.resetAllData(onResetDataComplete) }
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
                viewModel = viewModel,
                onDismiss = { currentSubScreen = ProfileSubScreen.SETTINGS }
            )
            return
        }
        null -> {}
    }

    Scaffold(
        containerColor = Color(0xFF111111),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF111111)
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
                bottom = 120.dp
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
                            .background(RowexSurface)
                            .border(1.dp, RowexBorder, CircleShape),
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
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        val age = state.userProfile.age
                        if (age > 0) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "$age years old",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Normal,
                                color = Color(0xB3FFFFFF)
                            )
                        } else {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Age not specified",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Normal,
                                color = RowexMuted
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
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

                val (chartValues, chartLabels, chartFormatter) = remember(filteredTimeframeSessions, selectedChartMetric) {
                    val labels = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
                    val cal = Calendar.getInstance()
                    val valuesByDay = FloatArray(7) { 0f }

                    for (session in filteredTimeframeSessions) {
                        cal.timeInMillis = session.startTimeEpochMs
                        val dayIndex = cal.get(Calendar.DAY_OF_WEEK) - 1

                        val metricVal = when (selectedChartMetric) {
                            "Duration" -> {
                                val durMs = (session.endTimeEpochMs ?: session.startTimeEpochMs) - session.startTimeEpochMs
                                (durMs / 60000f).coerceAtLeast(1f)
                            }
                            "Volume" -> {
                                val volKg = session.exercises.sumOf { ex ->
                                    ex.sets.filter { it.isCompleted }.sumOf { set ->
                                        (set.weightKg ?: 0.0) * (set.reps ?: 0)
                                    }
                                }
                                if (state.userProfile.weightUnit == "lbs") (volKg * 2.20462).toFloat() else volKg.toFloat()
                            }
                            else -> {
                                session.exercises.sumOf { ex ->
                                    ex.sets.filter { it.isCompleted }.sumOf { it.reps ?: 0 }
                                }.toFloat()
                            }
                        }
                        valuesByDay[dayIndex] += metricVal
                    }

                    val finalValues = valuesByDay.toList()

                    val formatter: (Float) -> String = { valFloat ->
                        when (selectedChartMetric) {
                            "Duration" -> "${valFloat.toInt()}m"
                            "Volume" -> if (valFloat >= 1000f) String.format(Locale.US, "%.1fk", valFloat / 1000f) else "${valFloat.toInt()}"
                            else -> "${valFloat.toInt()}"
                        }
                    }

                    Triple(finalValues, labels, formatter)
                }

                GlassCard {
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
                                color = RowexMuted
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
                                    color = RowexAccent,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = RowexAccent,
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

                    StripedActivityChart(
                        values = chartValues,
                        labels = chartLabels,
                        selectedIndex = selectedBarIndex,
                        onSelected = { idx ->
                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                            selectedBarIndex = idx
                        },
                        valueText = chartFormatter,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Duration", "Volume", "Reps").forEach { chipLabel ->
                            val isSelected = selectedChartMetric == chipLabel
                            LimeFilterChip(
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
                                }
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
                        containerColor = Color(0xFFD2FAEB), // Tertiary Mint #D2FAEB from provided image
                        contentColor = Color(0xFF111111),   // Dark Ink text
                        iconTint = Color(0xFF111111),       // Dark Ink icon
                        modifier = Modifier.weight(1f)
                    ) { onViewStatistics() }

                    ProfileDashboardTile(
                        title = "Workout History",
                        painter = painterResource(id = R.drawable.ic_workout_history),
                        containerColor = Color(0xFFFFFFFF), // Card White #FFFFFF from provided image
                        contentColor = Color(0xFF111111),   // Dark Ink text
                        iconTint = Color(0xFF111111),       // Dark Ink icon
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
                                color = RowexMuted
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            val currentWeightVal = if (state.userProfile.weightUnit == "lbs") state.userProfile.weightValue * 2.20462 else state.userProfile.weightValue
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = formatWeight(currentWeightVal),
                                    style = RowexNumericTextStyles.HeroMetric,
                                    color = Color.White,
                                    modifier = Modifier.alignByBaseline()
                                )
                                Text(
                                    text = state.userProfile.weightUnit,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = RowexMuted,
                                    modifier = Modifier.alignByBaseline()
                                )
                            }
                        }

                        Button(
                            onClick = { showLogWeightSheet = true },
                            colors = ButtonDefaults.buttonColors(containerColor = RowexBorder),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = RowexAccent, modifier = Modifier.size(16.dp))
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
            containerColor = GlassTokens.Overlay.containerColor,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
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
                    label = { Text("Weight (${state.userProfile.weightUnit})", color = RowexMuted) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = RowexBorder,
                        unfocusedContainerColor = RowexBorder,
                        focusedBorderColor = RowexAccent,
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
                    colors = ButtonDefaults.buttonColors(containerColor = RowexAccent, contentColor = RowexOnAccent),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("Save Weight", color = RowexOnAccent, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ProfileStatItem(
    label: String,
    value: String
) {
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
            color = RowexMuted
        )
    }
}

@Composable
private fun ProfileDashboardTile(
    title: String,
    painter: Painter,
    modifier: Modifier = Modifier,
    containerColor: Color = RowexSurface,
    contentColor: Color = Color.White,
    iconTint: Color = RowexAccent,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(68.dp),
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = BorderStroke(1.dp, if (containerColor == RowexSurface) RowexBorder else Color.Transparent)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                painter = painter,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = contentColor,
                maxLines = 2
            )
        }
    }
}

@Composable
private fun PreferenceRow(
    icon: ImageVector,
    title: String,
    value: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = RowexAccent,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White,
                fontWeight = FontWeight.Medium
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall,
                color = RowexMuted
            )
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = RowexMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
