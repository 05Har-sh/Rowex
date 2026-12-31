package com.example.rowex.ui.exercises

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.example.rowex.R
import com.example.rowex.domain.model.Exercise
import com.example.rowex.ui.components.RowexBadge
import com.example.rowex.ui.components.RowexCard
import com.example.rowex.ui.theme.GlassTokens
import com.example.rowex.ui.theme.glassHighlight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseDetailSheet(
    exercise: Exercise,
    onToggleFavorite: () -> Unit,
    onEditCustom: (() -> Unit)? = null,
    onDeleteCustom: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0: About, 1: History, 2: Charts & PRs

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = GlassTokens.Overlay.containerColor,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = exercise.name,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (exercise.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (exercise.isFavorite) Color(0xFFFF3B30) else Color(0xFF8E8E93)
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("About", "History", "Charts & PRs").forEachIndexed { index, title ->
                    FilterChip(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        label = { Text(title) }
                    )
                }
            }

            HorizontalDivider(color = Color(0xFF2C2C2E))

            when (selectedTab) {
                0 -> {
                    // About Tab
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            RowexBadge(
                                text = exercise.primaryMuscleGroup.displayName,
                                containerColor = Color(0xFF2C2C2E),
                                contentColor = Color.White
                            )
                            RowexBadge(
                                text = exercise.equipment.displayName,
                                containerColor = Color(0xFF2C2C2E),
                                contentColor = Color(0xFF8E8E93)
                            )
                            RowexBadge(
                                text = exercise.mechanics.displayName,
                                containerColor = Color(0xFF2C2C2E),
                                contentColor = Color(0xFF8E8E93)
                            )
                        }

                        if (exercise.instructions.isNotBlank()) {
                            Text("Instructions", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White)
                            Text(exercise.instructions, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF8E8E93))
                        }

                        if (exercise.howTo.isNotBlank()) {
                            Text("Form Steps", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White)
                            Text(exercise.howTo, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF8E8E93))
                        }

                        if (exercise.commonMistakes.isNotBlank()) {
                            Text("Common Mistakes to Avoid", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color(0xFFFF3B30))
                            Text(exercise.commonMistakes, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF8E8E93))
                        }
                    }
                }
                1 -> {
                    // History Tab
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Session History", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("Logged sessions for this exercise will appear here.", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF8E8E93))
                    }
                }
                else -> {
                    // Charts & PRs Tab
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF2C2C2E),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(24.dp))
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text("Est. 1RM Record", color = Color(0xFF8E8E93), fontSize = 12.sp)
                                    Text("Calculated from best set", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                }
                            }

                            if (onEditCustom != null || onDeleteCustom != null) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    onEditCustom?.let { onEdit ->
                                        TextButton(onClick = onEdit) {
                                            Icon(Icons.Default.Edit, contentDescription = null)
                                            Spacer(Modifier.width(6.dp))
                                            Text(stringResource(R.string.action_edit))
                                        }
                                    }
                                    onDeleteCustom?.let { onDelete ->
                                        TextButton(onClick = onDelete) {
                                            Icon(Icons.Default.DeleteOutline, contentDescription = null)
                                            Spacer(Modifier.width(6.dp))
                                            Text(stringResource(R.string.action_delete))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
