package com.example.rowex.ui.exercises

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rowex.domain.model.EquipmentCategory
import com.example.rowex.domain.model.ExerciseCategory
import com.example.rowex.domain.model.MuscleGroup
import com.example.rowex.domain.model.TrackingType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateCustomExerciseSheet(
    onDismiss: () -> Unit,
    onCreate: (name: String, category: String, equipment: String, trackingType: TrackingType) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("CHEST") }
    var selectedEquipment by remember { mutableStateOf("BARBELL") }
    var selectedTrackingType by remember { mutableStateOf(TrackingType.WEIGHT_REPS) }

    val categories = remember {
        listOf("CHEST", "BACK", "SHOULDERS", "ARMS", "LEGS", "GLUTES", "CORE", "FULL_BODY", "CARDIO")
    }

    val equipmentList = remember {
        listOf("BARBELL", "DUMBBELL", "CABLE", "MACHINE", "BODYWEIGHT", "KETTLEBELL")
    }

    val trackingTypes = remember {
        listOf(
            TrackingType.WEIGHT_REPS to "Weighted",
            TrackingType.WEIGHT_REPS_EACH to "Weighted Each Side",
            TrackingType.BW_REPS to "Bodyweight Reps",
            TrackingType.DURATION to "Timed Hold",
            TrackingType.CARDIO_RUN to "Run/Walk",
            TrackingType.CARDIO_CYCLE to "Bike/Row",
            TrackingType.CARDIO_SWIM to "Swim"
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1C1C1E)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Create Custom Exercise",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Exercise Name *", color = Color(0xFF8E8E93)) },
                placeholder = { Text("e.g. Incline Cable Fly", color = Color(0xFF636366)) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFF2C2C2E),
                    unfocusedContainerColor = Color(0xFF2C2C2E),
                    focusedBorderColor = Color(0xFF0A84FF),
                    unfocusedBorderColor = Color.Transparent,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Column {
                Text("Category *", color = Color(0xFF8E8E93), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) }
                        )
                    }
                }
            }

            Column {
                Text("Equipment *", color = Color(0xFF8E8E93), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(equipmentList) { eq ->
                        FilterChip(
                            selected = selectedEquipment == eq,
                            onClick = { selectedEquipment = eq },
                            label = { Text(eq) }
                        )
                    }
                }
            }

            Column {
                Text("Tracking Type *", color = Color(0xFF8E8E93), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(trackingTypes) { (type, label) ->
                        FilterChip(
                            selected = selectedTrackingType == type,
                            onClick = { selectedTrackingType = type },
                            label = { Text(label) }
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = {
                    if (name.trim().isNotBlank()) {
                        onCreate(name.trim(), selectedCategory, selectedEquipment, selectedTrackingType)
                        onDismiss()
                    }
                },
                enabled = name.trim().isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0A84FF)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Create Exercise", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}
