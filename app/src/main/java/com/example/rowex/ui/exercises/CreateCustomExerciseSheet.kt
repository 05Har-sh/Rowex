package com.example.rowex.ui.exercises

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.rowex.ui.theme.GlassTokens
import com.example.rowex.ui.theme.glassHighlight
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
        containerColor = GlassTokens.Overlay.containerColor,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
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
                label = { Text("Exercise Name *", color = Color(0xB3FFFFFF)) },
                placeholder = { Text("e.g. Incline Cable Fly", color = Color(0x66FFFFFF)) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0x33FFFFFF),
                    unfocusedContainerColor = Color(0x33FFFFFF),
                    focusedBorderColor = Color(0xFFF66C3F),
                    unfocusedBorderColor = Color(0x26FFFFFF),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Column {
                Text("Category *", color = Color(0xB3FFFFFF), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { cat ->
                        val isSelected = selectedCategory == cat
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (isSelected) Color(0xFFF66C3F) else Color(0x33FFFFFF))
                                .border(1.dp, if (isSelected) Color(0xFFF66C3F) else Color(0x26FFFFFF), RoundedCornerShape(50))
                                .clickable { selectedCategory = cat }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = cat,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            Column {
                Text("Equipment *", color = Color(0xB3FFFFFF), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(equipmentList) { eq ->
                        val isSelected = selectedEquipment == eq
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (isSelected) Color(0xFFF66C3F) else Color(0x33FFFFFF))
                                .border(1.dp, if (isSelected) Color(0xFFF66C3F) else Color(0x26FFFFFF), RoundedCornerShape(50))
                                .clickable { selectedEquipment = eq }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = eq,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            Column {
                Text("Tracking Type *", color = Color(0xB3FFFFFF), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(trackingTypes) { (type, label) ->
                        val isSelected = selectedTrackingType == type
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (isSelected) Color(0xFFF66C3F) else Color(0x33FFFFFF))
                                .border(1.dp, if (isSelected) Color(0xFFF66C3F) else Color(0x26FFFFFF), RoundedCornerShape(50))
                                .clickable { selectedTrackingType = type }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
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
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF66C3F)),
                shape = RoundedCornerShape(50),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Create Exercise", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}
