package com.example.rowex.ui.exercises.builder

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.rowex.R

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomExerciseBuilderScreen(
    onDismiss: () -> Unit,
    onSaveExercise: (CustomBuilderUiState) -> Unit,
    initialState: CustomBuilderUiState = CustomBuilderUiState(),
    modifier: Modifier = Modifier
) {
    var state by remember(initialState) { mutableStateOf(initialState) }

    val scrollState = rememberScrollState()
    val focusManager = LocalFocusManager.current
    val nameFocusRequester = remember { FocusRequester() }

    val summaryTitle = state.name.trim().ifEmpty { stringResource(R.string.untitled_exercise) }
    val typeLabel = stringResource(state.type.labelRes)
    val metricsSummary = remember(state.metrics, state.customMetrics, state.type) {
        buildList {
            state.metrics.forEach { add(it.summaryLabel(state.type)) }
            addAll(state.customMetrics)
        }.joinToString(" & ").ifEmpty { "No metrics" }
    }
    val muscleSummary = remember(state.primaryMuscles) {
        state.primaryMuscles
            .joinToString(", ") { it.displayName }
            .ifEmpty { "No muscle" }
    }
    val summaryMeta = "$typeLabel · $metricsSummary · $muscleSummary"

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Sticky Top Header
            Surface(
                color = MaterialTheme.colorScheme.background.copy(alpha = 0.96f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.statusBarsPadding()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 600.dp)
                            .align(Alignment.CenterHorizontally)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HeaderCircleButton(
                            icon = Icons.Outlined.Close,
                            contentDescription = stringResource(R.string.cd_close_builder),
                            tint = MaterialTheme.colorScheme.onSurface,
                            onClick = onDismiss,
                            testTag = "close_builder_button"
                        )

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = stringResource(
                                    if (state.isEditing) R.string.builder_title_edit
                                    else R.string.builder_title_new
                                ),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(
                                    if (state.isEditing) R.string.builder_subtitle_edit
                                    else R.string.builder_subtitle
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        HeaderCircleButton(
                            icon = Icons.Outlined.RestartAlt,
                            contentDescription = stringResource(R.string.cd_reset_form),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            onClick = {
                                state = state.copy(name = "", nameError = false)
                                nameFocusRequester.requestFocus()
                            },
                            testTag = "reset_form_button"
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }

            // Scrollable Builder Form
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    // 1. Exercise Name
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.section_exercise_name),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.label_required),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (state.nameError) MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.primary
                            )
                        }

                        OutlinedTextField(
                            value = state.name,
                            onValueChange = { newName ->
                                state = state.copy(
                                    name = newName,
                                    nameError = if (newName.isNotBlank()) false else state.nameError
                                )
                            },
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.placeholder_exercise_name),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            isError = state.nameError,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            shape = RoundedCornerShape(16.dp),
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { focusManager.clearFocus() }
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                errorContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                errorBorderColor = MaterialTheme.colorScheme.error,
                                cursorColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(nameFocusRequester)
                                .testTag("exercise_name_input")
                        )

                        AnimatedVisibility(visible = state.nameError) {
                            Text(
                                text = stringResource(R.string.error_exercise_name_required),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(start = 4.dp)
                            )
                        }
                    }

                    // 2. Exercise Type (2x3 Grid)
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Text(
                                text = stringResource(R.string.section_exercise_type),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.subtitle_exercise_type),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            BuilderExerciseType.entries.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    pair.forEach { type ->
                                        ExerciseTypeCard(
                                            type = type,
                                            selected = state.type == type,
                                            onClick = {
                                                state = state.copy(
                                                    type = type,
                                                    bodyweightMode = type.defaultBwMode,
                                                    metrics = type.defaultMetrics
                                                )
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 3. Tracking Metrics Card
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.section_tracking_metrics),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = stringResource(R.string.subtitle_tracking_metrics),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.tertiary
                                ) {
                                    Text(
                                        text = stringResource(
                                            R.string.badge_active_count,
                                            state.activeMetricCount
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onTertiary,
                                        modifier = Modifier
                                            .padding(horizontal = 12.dp, vertical = 5.dp)
                                            .testTag("tracking_active_badge")
                                    )
                                }
                            }

                            // Bodyweight Load Option
                            AnimatedVisibility(
                                visible = state.showsBodyweightOptions,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut()
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = stringResource(R.string.label_bw_load_option),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    BodyweightModeSegmentedControl(
                                        selectedMode = state.bodyweightMode,
                                        onSelectMode = { mode ->
                                            state = state.copy(bodyweightMode = mode)
                                        }
                                    )
                                }
                            }

                            // Toggleable Metric Pills
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                BuilderTrackingMetric.entries.forEach { metric ->
                                    val label = if (metric == BuilderTrackingMetric.WEIGHT &&
                                        state.type == BuilderExerciseType.BODYWEIGHT
                                    ) {
                                        stringResource(R.string.metric_additional_weight)
                                    } else {
                                        stringResource(metric.pillLabelRes)
                                    }
                                    MetricPillChip(
                                        label = label,
                                        active = state.metrics.contains(metric),
                                        onClick = {
                                            val current = state.metrics
                                            val next = if (current.contains(metric)) {
                                                if (current.size + state.customMetrics.size > 1) current - metric else current
                                            } else {
                                                current + metric
                                            }
                                            state = state.copy(metrics = next)
                                        },
                                        modifier = Modifier.testTag("metric_pill_${metric.name.lowercase()}")
                                    )
                                }
                                state.customMetrics.forEach { customMetric ->
                                    RemovableCustomMetricPill(
                                        label = customMetric,
                                        onRemove = {
                                            state = state.copy(
                                                customMetrics = state.customMetrics - customMetric
                                            )
                                        }
                                    )
                                }
                            }

                            // Custom Metric Input (for Other / User-defined)
                            AnimatedVisibility(
                                visible = state.showsCustomMetricInput,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = state.customMetricDraft,
                                        onValueChange = { state = state.copy(customMetricDraft = it) },
                                        placeholder = {
                                            Text(
                                                text = stringResource(R.string.placeholder_custom_metric),
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        },
                                        singleLine = true,
                                        shape = CircleShape,
                                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                                            color = MaterialTheme.colorScheme.onSurface
                                        ),
                                        keyboardOptions = KeyboardOptions(
                                            capitalization = KeyboardCapitalization.Words,
                                            imeAction = ImeAction.Done
                                        ),
                                        keyboardActions = KeyboardActions(
                                            onDone = {
                                                val draft = state.customMetricDraft.trim()
                                                if (draft.isNotBlank() && !state.customMetrics.contains(draft)) {
                                                    state = state.copy(
                                                        customMetrics = state.customMetrics + draft,
                                                        customMetricDraft = ""
                                                    )
                                                }
                                            }
                                        ),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                            cursorColor = MaterialTheme.colorScheme.primary
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("custom_metric_input")
                                    )
                                    Surface(
                                        onClick = {
                                            val draft = state.customMetricDraft.trim()
                                            if (draft.isNotBlank() && !state.customMetrics.contains(draft)) {
                                                state = state.copy(
                                                    customMetrics = state.customMetrics + draft,
                                                    customMetricDraft = ""
                                                )
                                            }
                                        },
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("add_custom_metric_button")
                                    ) {
                                        Text(
                                            text = stringResource(R.string.action_add),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                                        )
                                    }
                                }
                            }

                            // Live Workout Log Preview
                            WorkoutLogPreviewCard(
                                exerciseType = state.type,
                                metrics = state.metrics,
                                customMetrics = state.customMetrics
                            )
                        }
                    }

                    // 4. Muscle Groups
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.section_muscle_groups),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = stringResource(R.string.subtitle_muscle_groups),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            // Primary / Secondary Toggle
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier.padding(4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    MuscleModePill(
                                        label = stringResource(R.string.muscle_mode_primary),
                                        active = state.muscleMode == BuilderMuscleSelectionMode.PRIMARY,
                                        activeContainer = MaterialTheme.colorScheme.primary,
                                        activeContent = MaterialTheme.colorScheme.onPrimary,
                                        onClick = {
                                            state = state.copy(muscleMode = BuilderMuscleSelectionMode.PRIMARY)
                                        },
                                        testTag = "muscle_mode_primary"
                                    )
                                    MuscleModePill(
                                        label = stringResource(R.string.muscle_mode_secondary),
                                        active = state.muscleMode == BuilderMuscleSelectionMode.SECONDARY,
                                        activeContainer = MaterialTheme.colorScheme.secondary,
                                        activeContent = MaterialTheme.colorScheme.onSecondary,
                                        onClick = {
                                            state = state.copy(muscleMode = BuilderMuscleSelectionMode.SECONDARY)
                                        },
                                        testTag = "muscle_mode_secondary"
                                    )
                                }
                            }
                        }

                        // 3x2 Muscle Grid
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            BuilderMuscleGroup.entries.chunked(3).forEach { row ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    row.forEach { muscle ->
                                        val isPrim = state.primaryMuscles.contains(muscle)
                                        val isSec = state.secondaryMuscles.contains(muscle)
                                        val activeSub = muscle.subgroups.firstOrNull {
                                            state.subgroups.contains(it)
                                        }
                                        MuscleGroupCard(
                                            muscle = muscle,
                                            isPrimary = isPrim,
                                            isSecondary = isSec,
                                            activeSubgroup = activeSub,
                                            onClick = {
                                                if (state.muscleMode == BuilderMuscleSelectionMode.PRIMARY) {
                                                    val nextPrim = if (isPrim) {
                                                        if (state.primaryMuscles.size > 1) state.primaryMuscles - muscle else state.primaryMuscles
                                                    } else {
                                                        state.primaryMuscles + muscle
                                                    }
                                                    state = state.copy(
                                                        primaryMuscles = nextPrim,
                                                        secondaryMuscles = state.secondaryMuscles - muscle
                                                    )
                                                } else {
                                                    val nextSec = if (isSec) {
                                                        state.secondaryMuscles - muscle
                                                    } else {
                                                        state.secondaryMuscles + muscle
                                                    }
                                                    state = state.copy(
                                                        secondaryMuscles = nextSec,
                                                        primaryMuscles = state.primaryMuscles - muscle
                                                    )
                                                }
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }

                        // Optional Subgroups Drawer
                        val selectedParents = remember(state.primaryMuscles, state.secondaryMuscles) {
                            (state.primaryMuscles + state.secondaryMuscles).toList()
                        }
                        AnimatedVisibility(
                            visible = selectedParents.isNotEmpty(),
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = stringResource(R.string.label_refine_subgroups),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Box(
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .clip(CircleShape)
                                                .clickable {
                                                    state = state.copy(showSubgroups = !state.showSubgroups)
                                                }
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                                .testTag("toggle_subgroups_button"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = stringResource(
                                                    if (state.showSubgroups) R.string.action_hide
                                                    else R.string.action_show
                                                ),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }

                                    AnimatedVisibility(visible = state.showSubgroups) {
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            selectedParents.forEach { parent ->
                                                parent.subgroups.forEach { sub ->
                                                    val active = state.subgroups.contains(sub)
                                                    val tertiary = MaterialTheme.colorScheme.tertiary
                                                    Box(
                                                        modifier = Modifier
                                                            .minimumInteractiveComponentSize()
                                                            .clip(CircleShape)
                                                            .background(
                                                                if (active) tertiary.copy(alpha = 0.15f)
                                                                else MaterialTheme.colorScheme.surfaceContainerHigh
                                                            )
                                                            .border(
                                                                1.dp,
                                                                if (active) tertiary
                                                                else MaterialTheme.colorScheme.outlineVariant,
                                                                CircleShape
                                                            )
                                                            .clickable {
                                                                val next = if (active) state.subgroups - sub else state.subgroups + sub
                                                                state = state.copy(subgroups = next)
                                                            }
                                                            .padding(horizontal = 12.dp, vertical = 7.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = sub,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = if (active) tertiary
                                                            else MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 5. Equipment
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Text(
                                text = stringResource(R.string.section_equipment),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.subtitle_equipment),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            state.equipmentOptions.forEach { eq ->
                                EquipmentChip(
                                    label = eq,
                                    selected = state.selectedEquipment == eq,
                                    onClick = { state = state.copy(selectedEquipment = eq) }
                                )
                            }
                            DashedCustomChip(
                                label = stringResource(R.string.action_custom),
                                onClick = {
                                    state = state.copy(showCustomEquipmentInput = !state.showCustomEquipmentInput)
                                },
                                modifier = Modifier.testTag("add_custom_equipment_trigger")
                            )
                        }

                        AnimatedVisibility(
                            visible = state.showCustomEquipmentInput,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = state.customEquipmentDraft,
                                    onValueChange = { state = state.copy(customEquipmentDraft = it) },
                                    placeholder = {
                                        Text(
                                            text = stringResource(R.string.placeholder_custom_equipment),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    },
                                    singleLine = true,
                                    shape = CircleShape,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                                        color = MaterialTheme.colorScheme.onSurface
                                    ),
                                    keyboardOptions = KeyboardOptions(
                                        capitalization = KeyboardCapitalization.Words,
                                        imeAction = ImeAction.Done
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onDone = {
                                            val draft = state.customEquipmentDraft.trim()
                                            if (draft.isNotBlank()) {
                                                state = state.copy(
                                                    equipmentOptions = state.equipmentOptions + draft,
                                                    selectedEquipment = draft,
                                                    customEquipmentDraft = "",
                                                    showCustomEquipmentInput = false
                                                )
                                            }
                                        }
                                    ),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                        cursorColor = MaterialTheme.colorScheme.primary
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("custom_equipment_input")
                                )
                                Button(
                                    onClick = {
                                        val draft = state.customEquipmentDraft.trim()
                                        if (draft.isNotBlank()) {
                                            state = state.copy(
                                                equipmentOptions = state.equipmentOptions + draft,
                                                selectedEquipment = draft,
                                                customEquipmentDraft = "",
                                                showCustomEquipmentInput = false
                                            )
                                        }
                                    },
                                    shape = CircleShape,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                                    modifier = Modifier.testTag("save_custom_equipment_button")
                                ) {
                                    Text(
                                        text = stringResource(R.string.action_add),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }
                    }

                    // 6. Training Options
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.section_training_options),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.label_unilateral),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = stringResource(R.string.subtitle_unilateral),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                RowexToggleSwitch(
                                    checked = state.unilateral,
                                    onCheckedChange = { checked ->
                                        state = state.copy(unilateral = checked)
                                    },
                                    contentDescriptionText = stringResource(R.string.cd_toggle_unilateral)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            // Sticky Bottom Save Bar
            Surface(
                color = MaterialTheme.colorScheme.background.copy(alpha = 0.96f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .imePadding()
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 600.dp)
                            .align(Alignment.CenterHorizontally)
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = summaryTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("summary_title")
                            )
                            Text(
                                text = summaryMeta,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("summary_meta")
                            )
                        }

                        Button(
                            onClick = {
                                if (state.name.trim().isBlank()) {
                                    state = state.copy(nameError = true)
                                } else {
                                    onSaveExercise(state)
                                }
                            },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            contentPadding = PaddingValues(horizontal = 28.dp, vertical = 14.dp),
                            modifier = Modifier.testTag("save_exercise_button")
                        ) {
                            Text(
                                text = stringResource(
                                    if (state.isEditing) R.string.action_update
                                    else R.string.action_save
                                ),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}
