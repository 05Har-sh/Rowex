package com.example.rowex.ui.active

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.rowex.ui.theme.GlassTokens
import com.example.rowex.ui.theme.glassHighlight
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
import com.example.rowex.ui.components.formatWeight
import com.example.rowex.ui.theme.RowexAccent
import com.example.rowex.ui.theme.RowexBorder
import com.example.rowex.ui.theme.RowexField
import com.example.rowex.ui.theme.RowexMuted
import com.example.rowex.ui.theme.RowexOnAccent
import com.example.rowex.ui.theme.RowexSurface
import com.example.rowex.ui.utils.kgToDisplayWeight
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PlateCalculatorSheet(
    initialTargetKg: Double = 60.0,
    weightUnit: String = "kg",
    defaultBarKg: Double = 20.0,
    onDismiss: () -> Unit
) {
    val isLbs = weightUnit == "lbs"
    val defaultDisplayBar = remember(isLbs, defaultBarKg) {
        if (isLbs) {
            val displayWeight = kgToDisplayWeight(defaultBarKg, weightUnit)
            when {
                displayWeight <= 30.0 -> 25.0
                displayWeight <= 40.0 -> 35.0
                else -> 45.0
            }
        } else {
            defaultBarKg
        }
    }
    val initialDisplayTarget = remember(initialTargetKg, isLbs) {
        val raw = kgToDisplayWeight(initialTargetKg, weightUnit)
        if (isLbs) (raw / 5.0).roundToInt() * 5 else raw.roundToInt()
    }

    var barWeight by remember(defaultDisplayBar) { mutableDoubleStateOf(defaultDisplayBar) }
    var targetWeightInput by remember(initialDisplayTarget) { mutableStateOf(initialDisplayTarget.toString()) }

    val targetWeight = targetWeightInput.toDoubleOrNull() ?: 0.0
    val weightPerSide = ((targetWeight - barWeight) / 2.0).coerceAtLeast(0.0)

    val availablePlates = remember(isLbs) {
        if (isLbs) listOf(45.0, 35.0, 25.0, 10.0, 5.0, 2.5)
        else listOf(25.0, 20.0, 15.0, 10.0, 5.0, 2.5, 1.25)
    }

    val barOptions = remember(isLbs) {
        if (isLbs) {
            listOf(
                45.0 to "45 lb (Olympic)",
                35.0 to "35 lb (Women)",
                25.0 to "25 lb (EZ-Bar)"
            )
        } else {
            listOf(
                20.0 to "20 kg (Olympic)",
                15.0 to "15 kg (Women)",
                10.0 to "10 kg (EZ-Bar)"
            )
        }
    }

    val platesPerSide = remember(weightPerSide, availablePlates) {
        var rem = weightPerSide + 1e-6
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
        containerColor = GlassTokens.Overlay.containerColor,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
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
                shape = RoundedCornerShape(50),
                color = RowexField,
                border = BorderStroke(1.dp, RowexBorder)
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
                        cursorBrush = SolidColor(RowexAccent),
                        decorationBox = { innerTextField ->
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                if (targetWeightInput.isEmpty()) {
                                    Text(
                                        text = "Target Weight (${weightUnit.uppercase()})",
                                        style = TextStyle(
                                            color = RowexMuted,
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

            Text("Barbell Weight", color = RowexMuted, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                barOptions.forEach { (w, label) ->
                    val isSelected = barWeight == w
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (isSelected) RowexAccent else RowexField)
                            .border(1.dp, if (isSelected) RowexAccent else RowexBorder, RoundedCornerShape(50))
                            .clickable { barWeight = w }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isSelected) RowexOnAccent else Color.White
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = RowexField,
                border = BorderStroke(1.dp, RowexBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "EACH SIDE NEEDED",
                        color = RowexMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "${String.format(Locale.US, "%.1f", weightPerSide)} $weightUnit",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = RowexAccent
                    )

                    Spacer(Modifier.height(16.dp))

                    if (platesPerSide.isEmpty()) {
                        Text("Just the bar!", color = Color.White, fontSize = 15.sp)
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            platesPerSide.forEach { p ->
                                val (pColor, pTextColor, pSize) = when {
                                    p >= 45.0 -> Triple(Color(0xFF3B82F6), Color.White, 38.dp)
                                    p >= 35.0 -> Triple(Color(0xFFEAB308), Color(0xFF111111), 34.dp)
                                    p >= 25.0 -> Triple(Color(0xFFEF4444), Color.White, 32.dp)
                                    p >= 20.0 -> Triple(Color(0xFF3B82F6), Color.White, 30.dp)
                                    p >= 15.0 -> Triple(Color(0xFFEAB308), Color(0xFF111111), 28.dp)
                                    p >= 10.0 -> Triple(Color(0xFF22C55E), Color(0xFF111111), 26.dp)
                                    p >= 5.0 -> Triple(Color(0xFFF97316), Color.White, 22.dp)
                                    else -> Triple(Color(0xFF9CA3AF), Color(0xFF111111), 20.dp)
                                }
                                Box(
                                    modifier = Modifier
                                        .size(pSize)
                                        .clip(CircleShape)
                                        .background(pColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = formatWeight(p),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = pTextColor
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
                colors = ButtonDefaults.buttonColors(
                    containerColor = RowexAccent,
                    contentColor = RowexOnAccent
                ),
                shape = RoundedCornerShape(50),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Got It", color = RowexOnAccent, fontWeight = FontWeight.Bold)
            }
        }
    }
}
