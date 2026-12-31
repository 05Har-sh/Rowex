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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SettingsMainScreen(
    userProfile: UserProfile,
    onDismiss: () -> Unit,
    onNavigate: (ProfileSubScreen) -> Unit,
    onSaveProfile: (UserProfile) -> Unit,
    onResetAllData: () -> Unit
) {
    var showRestTimerDialog by remember { mutableStateOf(false) }
    var showBarbellDialog by remember { mutableStateOf(false) }
    var showAutoFillDialog by remember { mutableStateOf(false) }
    var showResetConfirmation by remember { mutableStateOf(false) }
    var showPrivacyPolicy by remember { mutableStateOf(false) }
    var showStorageInfo by remember { mutableStateOf(false) }
    var barbellInput by remember(userProfile.defaultBarbellKg, userProfile.weightUnit) {
        mutableStateOf(
            formatWeight(kgToDisplayWeight(userProfile.defaultBarbellKg, userProfile.weightUnit))
        )
    }
    val context = LocalContext.current

    Scaffold(
        containerColor = Color(0xFF111111),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF111111)),
                title = { Text(stringResource(R.string.settings_title), color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back), tint = Color.White)
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 140.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                SettingsCategorySection(stringResource(R.string.settings_personal)) {
                    SettingsRow(
                        title = stringResource(R.string.settings_edit_profile),
                        subtitle = stringResource(R.string.settings_edit_profile_summary),
                        onClick = { onNavigate(ProfileSubScreen.EDIT_PROFILE) }
                    )
                    HorizontalDivider(color = RowexBorder)
                    SettingsRow(
                        title = stringResource(R.string.settings_training_goal),
                        subtitle = userProfile.topGoal.ifBlank { stringResource(R.string.goal_build_muscle) },
                        onClick = { onNavigate(ProfileSubScreen.GOAL) }
                    )
                }
            }

            item {
                SettingsCategorySection(stringResource(R.string.settings_workout)) {
                    SettingsRow(
                        title = stringResource(R.string.settings_rest_timer_defaults),
                        subtitle = stringResource(R.string.settings_rest_timer_summary, userProfile.defaultRestSeconds),
                        onClick = { showRestTimerDialog = true }
                    )
                    HorizontalDivider(color = RowexBorder)
                    SettingsToggleRow(
                        title = stringResource(R.string.settings_keep_awake),
                        subtitle = stringResource(R.string.settings_keep_awake_summary),
                        checked = userProfile.keepScreenAwake,
                        onCheckedChange = { onSaveProfile(userProfile.copy(keepScreenAwake = it)) }
                    )
                    HorizontalDivider(color = RowexBorder)
                    SettingsToggleRow(
                        title = stringResource(R.string.settings_sound_haptics),
                        subtitle = stringResource(R.string.settings_sound_haptics_summary),
                        checked = userProfile.soundAndHapticsEnabled,
                        onCheckedChange = { onSaveProfile(userProfile.copy(soundAndHapticsEnabled = it)) }
                    )
                    HorizontalDivider(color = RowexBorder)
                    SettingsRow(
                        title = stringResource(R.string.settings_barbell_defaults),
                        subtitle = stringResource(
                            R.string.settings_barbell_summary,
                            formatWeight(kgToDisplayWeight(userProfile.defaultBarbellKg, userProfile.weightUnit)),
                            userProfile.weightUnit
                        ),
                        onClick = {
                            barbellInput = formatWeight(
                                kgToDisplayWeight(userProfile.defaultBarbellKg, userProfile.weightUnit)
                            )
                            showBarbellDialog = true
                        }
                    )
                    HorizontalDivider(color = RowexBorder)
                    SettingsRow(
                        title = stringResource(R.string.settings_warmup_autofill),
                        subtitle = stringResource(
                            if (userProfile.autoFillPreviousSets) {
                                R.string.settings_autofill_on_summary
                            } else {
                                R.string.settings_autofill_off_summary
                            }
                        ),
                        onClick = { showAutoFillDialog = true }
                    )
                }
            }

            item {
                SettingsCategorySection(stringResource(R.string.settings_preferences)) {
                    SettingsRow(
                        title = stringResource(R.string.settings_units),
                        subtitle = stringResource(
                            if (userProfile.weightUnit == "lbs") {
                                R.string.settings_units_imperial
                            } else {
                                R.string.settings_units_metric
                            }
                        ),
                        onClick = { onNavigate(ProfileSubScreen.UNITS) }
                    )
                    HorizontalDivider(color = RowexBorder)
                    SettingsRow(
                        title = stringResource(R.string.settings_theme_accent),
                        subtitle = stringResource(
                            when (userProfile.themeMode) {
                                "Light" -> R.string.theme_mode_light
                                "System" -> R.string.theme_mode_system
                                else -> R.string.theme_mode_dark
                            }
                        ),
                        onClick = { onNavigate(ProfileSubScreen.THEME) }
                    )
                    HorizontalDivider(color = RowexBorder)
                    SettingsRow(
                        title = stringResource(R.string.settings_notifications),
                        subtitle = stringResource(R.string.settings_notifications_summary),
                        onClick = { onNavigate(ProfileSubScreen.NOTIFICATIONS) }
                    )
                }
            }

            item {
                SettingsCategorySection(stringResource(R.string.settings_data_storage)) {
                    SettingsRow(
                        title = stringResource(R.string.settings_storage),
                        subtitle = stringResource(R.string.settings_storage_summary),
                        onClick = { showStorageInfo = true }
                    )
                    HorizontalDivider(color = RowexBorder)
                    SettingsRow(
                        title = stringResource(R.string.settings_export_import),
                        subtitle = stringResource(R.string.settings_export_import_summary),
                        onClick = { onNavigate(ProfileSubScreen.EXPORT_IMPORT) }
                    )
                    HorizontalDivider(color = RowexBorder)
                    SettingsRow(
                        title = stringResource(R.string.settings_reset_data),
                        subtitle = stringResource(R.string.settings_reset_summary),
                        onClick = { showResetConfirmation = true }
                    )
                }
            }

            item {
                SettingsCategorySection(stringResource(R.string.settings_about)) {
                    SettingsRow(
                        title = stringResource(R.string.settings_support),
                        subtitle = stringResource(R.string.settings_support_summary),
                        onClick = {
                            try {
                                context.startActivity(
                                    Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse("https://github.com/05Har-sh/Rowex/issues/new")
                                    )
                                )
                            } catch (_: ActivityNotFoundException) {
                                Toast.makeText(context, R.string.settings_no_browser, Toast.LENGTH_LONG).show()
                            }
                        }
                    )
                    HorizontalDivider(color = RowexBorder)
                    SettingsRow(
                        title = stringResource(R.string.settings_privacy),
                        subtitle = stringResource(R.string.settings_privacy_summary),
                        onClick = { showPrivacyPolicy = true }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.settings_version, BuildConfig.VERSION_NAME),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = RowexMuted
                    )
                    Text(
                        text = stringResource(R.string.settings_credit),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal,
                        color = RowexMuted.copy(alpha = 0.7f)
                    )
                }
            }
        }

        if (showRestTimerDialog) {
            AlertDialog(
                    onDismissRequest = { showRestTimerDialog = false },
                    title = { Text(stringResource(R.string.settings_rest_timer_defaults), color = Color.White, fontWeight = FontWeight.Bold) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(stringResource(R.string.settings_default_rest_period), color = RowexMuted)
                            Text(stringResource(R.string.settings_manual_rest_note), color = RowexMuted)
                            listOf(30, 60, 90, 120, 180).forEach { seconds ->
                                TextButton(
                                    onClick = {
                                        onSaveProfile(userProfile.copy(defaultRestSeconds = seconds))
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(stringResource(R.string.settings_seconds, seconds))
                                        if (seconds == userProfile.defaultRestSeconds) {
                                            Text(stringResource(R.string.settings_selected))
                                        }
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showRestTimerDialog = false }) {
                            Text(stringResource(R.string.action_done), color = RowexAccent)
                        }
                    },
                    containerColor = GlassTokens.Overlay.containerColor
            )
        }

        if (showBarbellDialog) {
            val enteredWeight = barbellInput.toDoubleOrNull()
            AlertDialog(
                    onDismissRequest = { showBarbellDialog = false },
                    title = { Text(stringResource(R.string.settings_barbell_defaults), color = Color.White, fontWeight = FontWeight.Bold) },
                    text = {
                        OutlinedTextField(
                            value = barbellInput,
                            onValueChange = { barbellInput = it },
                            label = { Text(stringResource(R.string.settings_bar_weight, userProfile.weightUnit)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true
                        )
                    },
                    confirmButton = {
                        TextButton(
                            enabled = enteredWeight != null && enteredWeight > 0.0,
                            onClick = {
                                val validWeight = enteredWeight ?: return@TextButton
                                onSaveProfile(
                                    userProfile.copy(
                                        defaultBarbellKg = displayWeightToKg(validWeight, userProfile.weightUnit)
                                    )
                                )
                                showBarbellDialog = false
                            }
                        ) {
                            Text(stringResource(R.string.settings_save), color = RowexAccent)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showBarbellDialog = false }) {
                            Text(stringResource(R.string.settings_cancel), color = RowexMuted)
                        }
                    },
                    containerColor = GlassTokens.Overlay.containerColor
            )
        }

        if (showAutoFillDialog) {
            AlertDialog(
                    onDismissRequest = { showAutoFillDialog = false },
                    title = { Text(stringResource(R.string.settings_warmup_autofill), color = Color.White, fontWeight = FontWeight.Bold) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                stringResource(R.string.settings_autofill_description),
                                color = RowexMuted
                            )
                            SettingsToggleRow(
                                title = stringResource(R.string.settings_autofill_previous),
                                subtitle = stringResource(R.string.settings_autofill_previous_summary),
                                checked = userProfile.autoFillPreviousSets,
                                onCheckedChange = { onSaveProfile(userProfile.copy(autoFillPreviousSets = it)) }
                            )
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showAutoFillDialog = false }) {
                            Text(stringResource(R.string.action_done), color = RowexAccent)
                        }
                    },
                    containerColor = GlassTokens.Overlay.containerColor
            )
        }

        if (showResetConfirmation) {
            AlertDialog(
                    onDismissRequest = { showResetConfirmation = false },
                    title = { Text(stringResource(R.string.settings_reset_title), color = Color.White, fontWeight = FontWeight.Bold) },
                    text = {
                        Text(
                            stringResource(R.string.settings_reset_message),
                            color = RowexMuted
                        )
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                showResetConfirmation = false
                                onResetAllData()
                            }
                        ) {
                            Text(stringResource(R.string.settings_delete_data), color = Color(0xFFFF6B6B))
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showResetConfirmation = false }) {
                            Text(stringResource(R.string.settings_cancel), color = RowexMuted)
                        }
                    },
                    containerColor = GlassTokens.Overlay.containerColor
            )
        }

        if (showPrivacyPolicy) {
            AlertDialog(
                    onDismissRequest = { showPrivacyPolicy = false },
                    title = { Text(stringResource(R.string.settings_privacy), color = Color.White, fontWeight = FontWeight.Bold) },
                    text = {
                        Text(
                            text = PrivacyPolicyText,
                            color = RowexMuted,
                            modifier = Modifier
                                .height(360.dp)
                                .verticalScroll(rememberScrollState())
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = { showPrivacyPolicy = false }) {
                            Text(stringResource(R.string.settings_close), color = RowexAccent)
                        }
                    },
                    containerColor = GlassTokens.Overlay.containerColor
            )
        }

        if (showStorageInfo) {
            AlertDialog(
                    onDismissRequest = { showStorageInfo = false },
                    title = { Text(stringResource(R.string.settings_storage), color = Color.White, fontWeight = FontWeight.Bold) },
                    text = {
                        Text(
                            stringResource(R.string.settings_storage_details),
                            color = RowexMuted
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = { showStorageInfo = false }) {
                            Text(stringResource(R.string.settings_close), color = RowexAccent)
                        }
                    },
                    containerColor = GlassTokens.Overlay.containerColor
            )
        }
    }
}

@Composable
private fun SettingsCategorySection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, color = RowexMuted, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 4.dp))
        GlassCard(contentPadding = PaddingValues(0.dp), content = content)
    }
}

@Composable
private fun SettingsRow(
    title: String,
    subtitle: String,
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
            Text(title, color = Color.White, fontWeight = FontWeight.Medium, fontSize = 15.sp)
            Text(subtitle, color = RowexMuted, fontSize = 13.sp)
        }
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = RowexMuted, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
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
            Text(title, color = Color.White, fontWeight = FontWeight.Medium, fontSize = 15.sp)
            Text(subtitle, color = RowexMuted, fontSize = 13.sp)
        }
        Spacer(Modifier.width(8.dp))
        PillToggle(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun EditProfileScreen(
    profile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (UserProfile) -> Unit
) {
    var name by remember { mutableStateOf(profile.name) }
    var ageInput by remember { mutableStateOf(if (profile.age > 0) profile.age.toString() else "") }
    var weightInput by remember { mutableStateOf(profile.weightValue.toString()) }

    Scaffold(
        containerColor = Color(0xFF111111),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF111111)),
                title = { Text(stringResource(R.string.settings_edit_profile), color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back), tint = Color.White)
                    }
                },
                actions = {
                    Button(
                        onClick = {
                            val w = weightInput.toDoubleOrNull() ?: profile.weightValue
                            val a = ageInput.toIntOrNull() ?: profile.age
                            onSave(profile.copy(name = name, age = a, weightValue = w))
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RowexAccent, contentColor = RowexOnAccent),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Text(stringResource(R.string.action_done), color = RowexOnAccent, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(88.dp)
                            .clip(CircleShape)
                            .background(RowexSurface)
                            .border(1.dp, RowexBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(48.dp), tint = Color.White)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(stringResource(R.string.profile_avatar_symbol), color = RowexAccent, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(R.string.profile_display_name), color = RowexMuted) },
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = RowexSurface,
                    unfocusedContainerColor = RowexSurface,
                    focusedBorderColor = RowexAccent,
                    unfocusedBorderColor = RowexBorder,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = ageInput,
                onValueChange = { ageInput = it },
                label = { Text(stringResource(R.string.profile_age), color = RowexMuted) },
                shape = RoundedCornerShape(20.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = RowexSurface,
                    unfocusedContainerColor = RowexSurface,
                    focusedBorderColor = RowexAccent,
                    unfocusedBorderColor = RowexBorder,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = weightInput,
                onValueChange = { weightInput = it },
                label = { Text(stringResource(R.string.profile_body_weight, profile.weightUnit), color = RowexMuted) },
                shape = RoundedCornerShape(20.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = RowexSurface,
                    unfocusedContainerColor = RowexSurface,
                    focusedBorderColor = RowexAccent,
                    unfocusedBorderColor = RowexBorder,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SelectUnitsScreen(
    profile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (UserProfile) -> Unit
) {
    var weightUnit by remember { mutableStateOf(profile.weightUnit) }

    Scaffold(
        containerColor = Color(0xFF111111),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF111111)),
                navigationIcon = {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back), tint = Color.White)
                    }
                },
                title = { Text(stringResource(R.string.settings_units), color = Color.White, fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            listOf(
                "kg" to R.string.profile_kilograms,
                "lbs" to R.string.profile_pounds
            ).forEach { (unit, labelResource) ->
                val isSelected = weightUnit == unit
                GlassCard(
                    onClick = { weightUnit = unit },
                    borderColor = if (isSelected) RowexAccent else RowexBorder,
                    containerColor = if (isSelected) Color(0x33D8FF9C) else RowexSurface
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(stringResource(labelResource), color = if (isSelected) RowexAccent else Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        if (isSelected) {
                            Icon(Icons.Default.OfflinePin, contentDescription = null, tint = RowexAccent)
                        }
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            Button(
                onClick = { onSave(profile.copy(weightUnit = weightUnit)) },
                colors = ButtonDefaults.buttonColors(containerColor = RowexAccent, contentColor = RowexOnAccent),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text(stringResource(R.string.profile_save_units), fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun GoalSelectionScreen(
    profile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (UserProfile) -> Unit
) {
    var goal by remember { mutableStateOf(profile.topGoal) }
    val goals = listOf(
        "Build Muscle" to R.string.goal_build_muscle,
        "Lose Weight" to R.string.goal_lose_weight,
        "Get Stronger" to R.string.goal_get_stronger,
        "Stay Fit" to R.string.goal_stay_fit
    )

    Scaffold(
        containerColor = Color(0xFF111111),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF111111)),
                navigationIcon = {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back), tint = Color.White)
                    }
                },
                title = { Text(stringResource(R.string.profile_primary_goal), color = Color.White, fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            goals.forEach { (goalValue, labelResource) ->
                val isSelected = goal == goalValue
                GlassCard(
                    onClick = { goal = goalValue },
                    borderColor = if (isSelected) RowexAccent else RowexBorder,
                    containerColor = if (isSelected) Color(0x33D8FF9C) else RowexSurface
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(stringResource(labelResource), color = if (isSelected) RowexAccent else Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        if (isSelected) {
                            Icon(Icons.Default.OfflinePin, contentDescription = null, tint = RowexAccent)
                        }
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            Button(
                onClick = { onSave(profile.copy(topGoal = goal)) },
                colors = ButtonDefaults.buttonColors(containerColor = RowexAccent, contentColor = RowexOnAccent),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text(stringResource(R.string.profile_save_goal), fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun NotificationsSettingsScreen(
    profile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (UserProfile) -> Unit
) {
    var remindersEnabled by remember { mutableStateOf(true) }

    Scaffold(
        containerColor = Color(0xFF111111),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF111111)),
                navigationIcon = {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back), tint = Color.White)
                    }
                },
                title = { Text(stringResource(R.string.settings_notifications), color = Color.White, fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.profile_workout_reminders), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(stringResource(R.string.profile_reminders_description), color = RowexMuted, fontSize = 13.sp)
                    }
                    PillToggle(
                        checked = remindersEnabled,
                        onCheckedChange = { remindersEnabled = it }
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            Button(
                onClick = { onSave(profile) },
                colors = ButtonDefaults.buttonColors(containerColor = RowexAccent, contentColor = RowexOnAccent),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text(stringResource(R.string.profile_save_preferences), fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ExportImportDataScreen(
    viewModel: ProfileViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val exportFailureTemplate = stringResource(R.string.backup_export_failed)
    val importFailureTemplate = stringResource(R.string.backup_import_failed)

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val jsonStr = viewModel.getExportJsonString()
                    context.contentResolver.openOutputStream(uri)?.use { stream ->
                        stream.write(jsonStr.toByteArray())
                    }
                    Toast.makeText(context, R.string.backup_export_success, Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(
                        context,
                        String.format(Locale.getDefault(), exportFailureTemplate, e.localizedMessage.orEmpty()),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    val importJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val jsonStr = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: ""
                    val success = viewModel.importJsonString(jsonStr)
                    if (success) {
                        Toast.makeText(context, R.string.backup_restore_success, Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, R.string.backup_import_invalid, Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(
                        context,
                        String.format(Locale.getDefault(), importFailureTemplate, e.localizedMessage.orEmpty()),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    val importCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val csvStr = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: ""
                    val success = viewModel.importHevyCsvString(csvStr)
                    if (success) {
                        Toast.makeText(context, R.string.backup_hevy_success, Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, R.string.backup_hevy_failed, Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(
                        context,
                        String.format(Locale.getDefault(), importFailureTemplate, e.localizedMessage.orEmpty()),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    Scaffold(
        containerColor = Color(0xFF111111),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF111111)),
                navigationIcon = {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back), tint = Color.White)
                    }
                },
                title = { Text(stringResource(R.string.backup_restore_title), color = Color.White, fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.backup_export_title), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(stringResource(R.string.backup_export_description), color = RowexMuted, fontSize = 13.sp)
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { exportLauncher.launch("rowex_backup_${System.currentTimeMillis()}.json") },
                        colors = ButtonDefaults.buttonColors(containerColor = RowexAccent, contentColor = RowexOnAccent),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.SaveAlt, contentDescription = null, tint = RowexOnAccent)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.backup_export_action), fontWeight = FontWeight.Bold)
                    }
                }
            }

            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.backup_import_title), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(stringResource(R.string.backup_import_description), color = RowexMuted, fontSize = 13.sp)
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { importJsonLauncher.launch(arrayOf("application/json", "*/*")) },
                        colors = ButtonDefaults.buttonColors(containerColor = RowexSurface, contentColor = Color.White),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, RowexBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.OfflinePin, contentDescription = null, tint = RowexAccent)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.backup_import_action), fontWeight = FontWeight.Bold)
                    }
                }
            }

            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.backup_hevy_title), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(stringResource(R.string.backup_hevy_description), color = RowexMuted, fontSize = 13.sp)
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { importCsvLauncher.launch(arrayOf("text/csv", "text/comma-separated-values", "*/*")) },
                        colors = ButtonDefaults.buttonColors(containerColor = RowexSurface, contentColor = Color.White),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, RowexBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.SaveAlt, contentDescription = null, tint = RowexAccent)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.backup_hevy_action), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
