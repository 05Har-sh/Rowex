package com.example.rowex.ui.active

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlateCalculatorSheet(
    initialTargetKg: Double = 60.0,
    onDismiss: () -> Unit
) {
    var barWeightKg by remember { mutableDoubleStateOf(20.0) }
    var targetWeightInput by remember { mutableStateOf(initialTargetKg.toInt().toString()) }

    val targetKg = targetWeightInput.toDoubleOrNull() ?: 0.0
    val weightPerSide = ((targetKg - barWeightKg) / 2.0).coerceAtLeast(0.0)

    val availablePlates = listOf(25.0, 20.0, 15.0, 10.0, 5.0, 2.5, 1.25)
    val platesPerSide = remember(weightPerSide) {
        var rem = weightPerSide
        val result = mutableListOf<Double>()
        for (plate in availablePlates) {
            while (rem >= plate) {
                result.add(plate)
                rem -= plate
            }
        }
        result
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1C1C1E)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Plate Calculator",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(Modifier.height(16.dp))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF2C2C2E)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    BasicTextField(
                        value = targetWeightInput,
                        onValueChange = { targetWeightInput = it },
                        textStyle = TextStyle(
                            color = Color.White,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        cursorBrush = SolidColor(Color(0xFF0A84FF)),
                        decorationBox = { innerTextField ->
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                if (targetWeightInput.isEmpty()) {
                                    Text(
                                        text = "Target Weight (KG)",
                                        style = TextStyle(
                                            color = Color(0xFF636366),
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                                        )
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Text("Barbell Weight", color = Color(0xFF8E8E93), fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(20.0 to "20 kg (Olympic)", 15.0 to "15 kg (Women)", 10.0 to "10 kg (EZ-Bar)").forEach { (w, label) ->
                    FilterChip(
                        selected = barWeightKg == w,
                        onClick = { barWeightKg = w },
                        label = { Text(label) }
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF2C2C2E),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "EACH SIDE NEEDED",
                        color = Color(0xFF8E8E93),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "${String.format(Locale.US, "%.1f", weightPerSide)} kg",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0A84FF)
                    )

                    Spacer(Modifier.height(16.dp))

                    if (platesPerSide.isEmpty()) {
                        Text("Just the bar!", color = Color.White, fontSize = 15.sp)
                    } else {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            platesPerSide.forEach { p ->
                                val (pColor, pSize) = when (p) {
                                    25.0 -> Color(0xFFEF4444) to 38.dp
                                    20.0 -> Color(0xFF3B82F6) to 34.dp
                                    15.0 -> Color(0xFFEAB308) to 30.dp
                                    10.0 -> Color(0xFF22C55E) to 26.dp
                                    5.0 -> Color(0xFFF97316) to 22.dp
                                    else -> Color(0xFF9CA3AF) to 18.dp
                                }
                                Box(
                                    modifier = Modifier
                                        .size(pSize)
                                        .clip(CircleShape)
                                        .background(pColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (p % 1.0 == 0.0) "${p.toInt()}" else "$p",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0A84FF)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Got It", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}
