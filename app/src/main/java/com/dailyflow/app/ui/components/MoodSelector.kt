package com.dailyflow.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class MoodItem(val name: String, val emoji: String, val color: Color)

@Composable
fun MoodSelector(
    selectedMood: String?,
    onMoodSelected: (String) -> Unit
) {
    val moods = listOf(
        MoodItem("Awful", "😢", Color(0xFFEF4444)),
        MoodItem("Bad", "🙁", Color(0xFFF97316)),
        MoodItem("Okay", "😐", Color(0xFFEAB308)),
        MoodItem("Good", "🙂", Color(0xFF22C55E)),
        MoodItem("Excellent", "😊", Color(0xFF06B6D4))
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        moods.forEach { mood ->
            val isSelected = selectedMood == mood.name
            val scale by animateFloatAsState(if (isSelected) 1.25f else 1.0f)
            val borderCol by animateColorAsState(
                if (isSelected) mood.color else Color.Transparent
            )
            val bgCol by animateColorAsState(
                if (isSelected) mood.color.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .clickable { onMoodSelected(mood.name) }
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .scale(scale)
                        .clip(CircleShape)
                        .background(bgCol)
                        .border(2.dp, borderCol, CircleShape)
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = mood.emoji,
                        fontSize = 26.sp
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = mood.name,
                    fontSize = 11.sp,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}
