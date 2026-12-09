package com.example.rowex.ui.profile

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.rowex.data.local.entity.BodyMetricEntity
import com.example.rowex.ui.components.*
import com.example.rowex.ui.theme.RowexNumericTextStyles
import com.example.rowex.ui.theme.RowexThemeTokens
import java.text.SimpleDateFormat
import java.util.*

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
    val dateFormat = remember { SimpleDateFormat("MMM d, yyyy", Locale.getDefault()) }

    var showAddDialog by remember { mutableStateOf(false) }
    var weightInput by remember { mutableStateOf("") }
    var inputError by remember { mutableStateOf<String?>(null) }
    var metricToDelete by remember { mutableStateOf<BodyMetricEntity?>(null) }
    var selectedChart by remember { mutableStateOf("Duration") }
    var dashboardInfo by remember { mutableStateOf<String?>(null) }

    val latestMetric = state.metrics.firstOrNull()
    val previousMetric = state.metrics.getOrNull(1)
    val deltaKg = if (latestMetric != null && previousMetric != null) {
        latestMetric.value - previousMetric.value
    } else null

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                title = {
                    Column {
                        Text(
                            text = "danny0012",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                    actions = {
                        IconButton(onClick = { dashboardInfo = "Edit Profile" }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit profile")
                        }
                        IconButton(onClick = { dashboardInfo = "Share Profile" }) {
                            Icon(Icons.Default.Share, contentDescription = "Share profile")
                        }
                        IconButton(onClick = { dashboardInfo = "Settings" }) {
                            Icon(Icons.Default.Settings, contentDescription = "Profile settings")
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
                start = spacing.lg,
                end = spacing.lg,
                top = spacing.sm,
                bottom = spacing.xl
            ),
            verticalArrangement = Arrangement.spacedBy(spacing.lg)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = spacing.sm),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(88.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = null,
                            modifier = Modifier.size(44.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(18.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("danny0012", style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            ProfileCount("Workouts", state.sessions.size)
                            ProfileCount("Followers", 0)
                            ProfileCount("Following", 0)
                        }
                    }
                }
            }

            item {
                Surface(
                    onClick = { dashboardInfo = "Profile is 80% finished" },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = Color(0xFF2D435A)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Your profile is 80% finished", style = MaterialTheme.typography.titleMedium)
                        Text("→", style = MaterialTheme.typography.headlineSmall)
                    }
                }
            }

            item {
                RowexCard(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentPadding = PaddingValues(vertical = 30.dp)
                ) {
                    if (state.sessions.isEmpty()) {
                        RowexEmptyState(
                            icon = Icons.Default.CalendarToday,
                            title = "No data yet",
                            subtitle = ""
                        )
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth().height(100.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                "${state.sessions.size} workouts",
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Text(
                                "Your ${selectedChart.lowercase()} will appear here",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Duration", "Volume", "Reps").forEach { tab ->
                        FilterChip(
                            selected = selectedChart == tab,
                            onClick = { selectedChart = tab },
                            label = { Text(tab) }
                        )
                    }
                }
            }

            item { RowexSectionHeader(title = "Dashboard") }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.md)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(spacing.md)) {
                        ProfileDashboardTile(
                            "Statistics",
                            Icons.Default.CalendarToday,
                            Modifier.weight(1f)
                        ) { onViewStatistics() }
                        ProfileDashboardTile(
                            "Exercises",
                            Icons.Default.FitnessCenter,
                            Modifier.weight(1f)
                        ) { onViewExercises() }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(spacing.md)) {
                        ProfileDashboardTile(
                            "Measures",
                            Icons.Default.Straighten,
                            Modifier.weight(1f)
                        ) {
                            weightInput = latestMetric?.let { formatWeight(it.value) } ?: ""
                            inputError = null
                            showAddDialog = true
                        }
                        ProfileDashboardTile(
                            "Calendar",
                            Icons.Default.CalendarToday,
                            Modifier.weight(1f)
                        ) { onViewHistory() }
                    }
                }
            }

            item { RowexSectionHeader(title = "Workouts") }
            if (state.sessions.isEmpty()) {
                item {
                    RowexCard(containerColor = MaterialTheme.colorScheme.surfaceVariant) {
                        RowexEmptyState(
                            icon = Icons.Default.FitnessCenter,
                            title = "No workouts",
                            subtitle = "",
                            actionLabel = "Start tracking here",
                            onActionClick = onStartWorkout
                        )
                    }
                }
            } else {
                items(state.sessions.take(5), key = { "profile_${it.id}" }) { session ->
                    RowexCard(contentPadding = PaddingValues(14.dp)) {
                        Text(session.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${session.exercises.size} exercises · ${session.exercises.sumOf { it.sets.count { set -> set.isCompleted } }} sets",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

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
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            if (latestMetric != null) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = formatWeight(latestMetric.value),
                                        style = RowexNumericTextStyles.HeroMetric,
                                        modifier = Modifier.alignByBaseline()
                                    )
                                    Text(
                                        text = latestMetric.unit,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.alignByBaseline()
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Logged ${dateFormat.format(Date(latestMetric.timestampMs))}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (deltaKg != null) {
                                        val prefix = if (deltaKg >= 0) "+" else ""
                                        RowexBadge(
                                            text = "$prefix${String.format(Locale.US, "%.1f", deltaKg)} kg",
                                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                }
                            } else {
                                Text(
                                    text = "Not logged",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Button(
                            onClick = {
                                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                weightInput = latestMetric?.let { formatWeight(it.value) } ?: ""
                                inputError = null
                                showAddDialog = true
                            },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Log")
                        }
                    }
                }
            }

            if (state.metrics.size >= 2) {
                item {
                    BodyWeightTrendChart(metrics = state.metrics)
                }
            } else if (state.metrics.size == 1) {
                item {
                    RowexCard(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)) {
                        Text(
                            text = "Log at least one more weight entry to display your trend chart.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    RowexSectionHeader(title = "Preferences")
                    RowexCard(contentPadding = PaddingValues(vertical = 6.dp, horizontal = spacing.lg)) {
                        PreferenceRow(
                            icon = Icons.Default.Straighten,
                            title = "Measurement Units",
                            value = "Metric (kg / cm)"
                        )
                        HorizontalDivider(color = RowexThemeTokens.colors.subtleDivider)
                        PreferenceRow(
                            icon = Icons.Default.CalendarToday,
                            title = "Week Starts On",
                            value = "Monday"
                        )
                        HorizontalDivider(color = RowexThemeTokens.colors.subtleDivider)
                        PreferenceRow(
                            icon = Icons.Default.OfflinePin,
                            title = "Storage Mode",
                            value = "Offline-First Local"
                        )
                    }
                }
            }

            item {
                RowexSectionHeader(
                    title = "Recorded Entries",
                    subtitle = if (state.metrics.isNotEmpty()) "${state.metrics.size} total" else null
                )
            }

            if (state.metrics.isEmpty()) {
                item {
                    RowexCard {
                        RowexEmptyState(
                            icon = Icons.Default.MonitorWeight,
                            title = "No measurements recorded",
                            subtitle = "Track your body weight over time without altering your workout history.",
                            actionLabel = "Log Body Weight",
                            onActionClick = {
                                weightInput = ""
                                inputError = null
                                showAddDialog = true
                            }
                        )
                    }
                }
            } else {
                items(state.metrics, key = { it.id }) { metric ->
                    RowexCard(contentPadding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "${formatWeight(metric.value)} ${metric.unit}",
                                    style = RowexNumericTextStyles.InlineValue,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = dateFormat.format(Date(metric.timestampMs)),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = { metricToDelete = metric },
                                modifier = Modifier.size(44.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = "Delete measurement",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Log Body Weight") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = weightInput,
                        onValueChange = {
                            weightInput = it
                            inputError = null
                        },
                        label = { Text("Weight (kg)") },
                        placeholder = { Text("e.g. 74.5") },
                        isError = inputError != null,
                        supportingText = inputError?.let { err -> { Text(err) } },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Done
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = weightInput.trim().toDoubleOrNull()
                        when {
                            parsed == null -> inputError = "Enter a valid number"
                            parsed <= 0.0 || parsed > 400.0 -> inputError = "Enter a realistic weight (1–400 kg)"
                            else -> {
                                view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                                viewModel.logBodyWeight(parsed)
                                weightInput = ""
                                inputError = null
                                showAddDialog = false
                            }
                        }
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    metricToDelete?.let { target ->
        RowexConfirmDialog(
            title = "Delete Measurement?",
            message = "Remove ${formatWeight(target.value)} ${target.unit} recorded on ${dateFormat.format(Date(target.timestampMs))}?",
            confirmLabel = "Delete",
            isDestructive = true,
            onConfirm = {
                view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                viewModel.deleteMetric(target.id)
                metricToDelete = null
            },
            onDismiss = { metricToDelete = null }
        )
    }

    dashboardInfo?.let { title ->
        AlertDialog(
            onDismissRequest = { dashboardInfo = null },
            title = { Text(title) },
            text = { Text("Profile tools and training insights are available here.") },
            confirmButton = {
                TextButton(onClick = { dashboardInfo = null }) { Text("Done") }
            }
        )
    }
}

@Composable
private fun ProfileCount(label: String, count: Int) {
    Column {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("$count", style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun ProfileDashboardTile(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(72.dp),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(22.dp))
            Text(title, style = MaterialTheme.typography.titleSmall)
        }
    }
}

@Composable
private fun PreferenceRow(
    icon: ImageVector,
    title: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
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
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
