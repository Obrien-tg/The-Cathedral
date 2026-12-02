package com.obrien.thecathedral.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obrien.thecathedral.ui.theme.*

enum class QuickCaptureMode {
    TEXT,
    CHECKLIST,
    SCHEDULED,
    REFLECTION
}

@Composable
fun QuickCaptureBar(
    onOpenCapture: (QuickCaptureMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(28.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(shape)
            .background(MonasteryBlack.copy(alpha = 0.90f))
            .border(width = 1.dp, color = CathedralGold.copy(alpha = 0.35f), shape = shape)
            .clickable { onOpenCapture(QuickCaptureMode.TEXT) }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "Capture task or reflection...",
            style = MaterialTheme.typography.bodyMedium,
            color = Parchment.copy(alpha = 0.60f),
            fontFamily = FontFamily.Serif,
            fontSize = 14.sp
        )

        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            IconButton(
                onClick = { onOpenCapture(QuickCaptureMode.CHECKLIST) },
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Checklist,
                    contentDescription = "Checklist",
                    tint = CathedralGold,
                    modifier = Modifier.size(18.dp)
                )
            }

            IconButton(
                onClick = { onOpenCapture(QuickCaptureMode.SCHEDULED) },
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = "Schedule",
                    tint = CathedralGold,
                    modifier = Modifier.size(18.dp)
                )
            }

            IconButton(
                onClick = { onOpenCapture(QuickCaptureMode.REFLECTION) },
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = "Pillar Reflection",
                    tint = ChampagneGold,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
