package com.example.rowex.ui.onboarding

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.with
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Male
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Wc
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun OnboardingScreen(
    viewModel: OnboardingViewModel,
    onOnboardingComplete: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val view = LocalView.current

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF000000)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (state.currentStep > 0) {
                    IconButton(
                        onClick = {
                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                            viewModel.previousStep()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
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
                    0 -> NameStepScreen(
                        name = state.name,
                        onNameChange = { viewModel.updateName(it) },
                        onContinue = { viewModel.nextStep(onOnboardingComplete) }
                    )
                    1 -> GoalStepScreen(
                        selectedGoal = state.topGoal,
                        onGoalSelected = { viewModel.selectGoal(it) }
                    )
                    2 -> GenderStepScreen(
                        selectedGender = state.gender,
                        onGenderSelected = { viewModel.selectGender(it) }
                    )
                    3 -> BirthdayStepScreen(
                        day = state.birthdayDay,
                        month = state.birthdayMonth,
                        year = state.birthdayYear,
                        onBirthdaySelected = { d, m, y -> viewModel.updateBirthday(d, m, y) }
                    )
                    4 -> HeightStepScreen(
                        heightUnit = state.heightUnit,
                        heightCm = state.heightValueCm,
                        heightFeet = state.heightFeet,
                        heightInches = state.heightInches,
                        onUnitChange = { viewModel.updateHeightUnit(it) },
                        onHeightCmChange = { viewModel.updateHeightCm(it) },
                        onHeightFtInChange = { ft, inch -> viewModel.updateHeightFtIn(ft, inch) }
                    )
                }
            }

            // Security note for screens 2, 3, 4
            if (state.currentStep >= 2) {
                Text(
                    text = "Your data is private and secure.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF8E8E93),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                )
            }

            // Bottom Continue Button
            val isButtonEnabled = when (state.currentStep) {
                0 -> state.name.trim().isNotBlank()
                1 -> state.topGoal.isNotBlank()
                2 -> state.gender.isNotBlank()
                3 -> true
                4 -> true
                else -> true
            }

            val buttonColor = if (state.currentStep >= 3) Color(0xFF0789F9) else if (isButtonEnabled) Color(0xFF0789F9) else Color(0xFF2C2C2E)

            Button(
                onClick = {
                    if (isButtonEnabled) {
                        view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                        viewModel.nextStep(onOnboardingComplete)
                    }
                },
                enabled = isButtonEnabled,
                colors = ButtonDefaults.buttonColors(
                    containerColor = buttonColor,
                    contentColor = Color.White,
                    disabledContainerColor = Color(0xFF8E8E93).copy(alpha = 0.3f),
                    disabledContentColor = Color.White.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp)
                    .height(56.dp)
            ) {
                Text(
                    text = if (state.currentStep == 4) "Continue" else "Continue",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun NameStepScreen(
    name: String,
    onNameChange: (String) -> Unit,
    onContinue: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "What is your name?",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Enter your name to personalize your profile and workout tracking experience.",
            fontSize = 15.sp,
            color = Color(0xFF8E8E93)
        )
        Spacer(modifier = Modifier.height(40.dp))

        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            placeholder = { Text("Enter your name", color = Color(0xFF636366)) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xFF1C1C1E),
                unfocusedContainerColor = Color(0xFF1C1C1E),
                focusedBorderColor = Color(0xFF0789F9),
                unfocusedBorderColor = Color(0xFF2C2C2E),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    if (name.trim().isNotBlank()) onContinue()
                }
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun GoalStepScreen(
    selectedGoal: String,
    onGoalSelected: (String) -> Unit
) {
    val goals = listOf(
        GoalOption("Build Muscle", Icons.Default.FitnessCenter),
        GoalOption("Gain Strength", Icons.Default.FitnessCenter),
        GoalOption("Fat Loss", Icons.Default.MonitorWeight)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "What is your top goal?",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(32.dp))

        goals.forEach { item ->
            val isSelected = selectedGoal == item.title
            OptionCard(
                title = item.title,
                icon = item.icon,
                isSelected = isSelected,
                onClick = { onGoalSelected(item.title) }
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun GenderStepScreen(
    selectedGender: String,
    onGenderSelected: (String) -> Unit
) {
    val genders = listOf(
        GenderOption("Male", Icons.Default.Male),
        GenderOption("Female", Icons.Default.Wc),
        GenderOption("Other", Icons.Default.Person)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "What is your gender?",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(32.dp))

        genders.forEach { item ->
            val isSelected = selectedGender == item.title
            OptionCard(
                title = item.title,
                icon = item.icon,
                isSelected = isSelected,
                onClick = { onGenderSelected(item.title) }
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun BirthdayStepScreen(
    day: Int,
    month: String,
    year: Int,
    onBirthdaySelected: (Int, String, Int) -> Unit
) {
    val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    val days = (1..31).toList()
    val years = (1940..2020).toList()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "When is your birthday?",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(60.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Day Wheel
            WheelPicker(
                items = days,
                selectedItem = day,
                onItemSelected = { selected -> onBirthdaySelected(selected, month, year) },
                modifier = Modifier.weight(1f),
                labelTransform = { it.toString() }
            )

            // Month Wheel
            WheelPicker(
                items = months,
                selectedItem = month,
                onItemSelected = { selected -> onBirthdaySelected(day, selected, year) },
                modifier = Modifier.weight(1f),
                labelTransform = { it }
            )

            // Year Wheel
            WheelPicker(
                items = years,
                selectedItem = year,
                onItemSelected = { selected -> onBirthdaySelected(day, month, selected) },
                modifier = Modifier.weight(1f),
                labelTransform = { it.toString() }
            )
        }
    }
}

@Composable
private fun HeightStepScreen(
    heightUnit: String,
    heightCm: Int,
    heightFeet: Int,
    heightInches: Int,
    onUnitChange: (String) -> Unit,
    onHeightCmChange: (Int) -> Unit,
    onHeightFtInChange: (Int, Int) -> Unit
) {
    val cmItems = (120..220).toList()
    val ftItems = (4..7).toList()
    val inchItems = (0..11).toList()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "What is your height?",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(24.dp))

        // Segmented Control
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF1C1C1E))
                .border(1.dp, Color(0xFF2C2C2E), RoundedCornerShape(14.dp))
                .padding(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (heightUnit == "cm") Color(0xFF0789F9) else Color.Transparent)
                    .clickable { onUnitChange("cm") },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Centimeters",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (heightUnit == "ft_in") Color(0xFF0789F9) else Color.Transparent)
                    .clickable { onUnitChange("ft_in") },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Feet and Inches",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(60.dp))

        if (heightUnit == "cm") {
            WheelPicker(
                items = cmItems,
                selectedItem = heightCm,
                onItemSelected = onHeightCmChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                labelTransform = { "$it cm" }
            )
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                WheelPicker(
                    items = ftItems,
                    selectedItem = heightFeet,
                    onItemSelected = { ft -> onHeightFtInChange(ft, heightInches) },
                    modifier = Modifier.weight(1f),
                    labelTransform = { "$it ft" }
                )
                WheelPicker(
                    items = inchItems,
                    selectedItem = heightInches,
                    onItemSelected = { inc -> onHeightFtInChange(heightFeet, inc) },
                    modifier = Modifier.weight(1f),
                    labelTransform = { "$it in" }
                )
            }
        }
    }
}

@Composable
private fun OptionCard(
    title: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF1C1C1E),
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) Color(0xFF0789F9) else Color(0xFF2C2C2E),
                shape = RoundedCornerShape(16.dp)
            )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White
                )
            }

            RadioButton(
                selected = isSelected,
                onClick = null,
                colors = RadioButtonDefaults.colors(
                    selectedColor = Color(0xFF0789F9),
                    unselectedColor = Color(0xFF48484A)
                )
            )
        }
    }
}

@Composable
private fun <T> WheelPicker(
    items: List<T>,
    selectedItem: T,
    onItemSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    labelTransform: (T) -> String = { it.toString() }
) {
    val selectedIndex = remember(items, selectedItem) {
        items.indexOf(selectedItem).coerceAtLeast(0)
    }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = selectedIndex)
    val flingBehavior = rememberSnapFlingBehavior(lazyListState = listState)

    val currentVisibleIndex by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val visibleItems = layoutInfo.visibleItemsInfo
            if (visibleItems.isEmpty()) selectedIndex
            else {
                val viewportCenter = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2
                visibleItems.minByOrNull { Math.abs((it.offset + it.size / 2) - viewportCenter) }?.index ?: selectedIndex
            }
        }
    }

    LaunchedEffect(currentVisibleIndex) {
        if (currentVisibleIndex in items.indices && items[currentVisibleIndex] != selectedItem) {
            onItemSelected(items[currentVisibleIndex])
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF1C1C1E))
            .border(1.dp, Color(0xFF2C2C2E), RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center
    ) {
        // Selection highlight box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .background(Color(0xFF2C2C2E), RoundedCornerShape(12.dp))
        )

        LazyColumn(
            state = listState,
            flingBehavior = flingBehavior,
            contentPadding = PaddingValues(vertical = 76.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize()
        ) {
            items(items.size) { index ->
                val item = items[index]
                val isSelected = index == currentVisibleIndex

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clickable { onItemSelected(item) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = labelTransform(item),
                        fontSize = if (isSelected) 19.sp else 16.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) Color.White else Color(0xFF8E8E93)
                    )
                }
            }
        }
    }
}

private data class GoalOption(val title: String, val icon: ImageVector)
private data class GenderOption(val title: String, val icon: ImageVector)
