package com.obrien.thecathedral.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obrien.core.model.CathedralEntry
import com.obrien.core.model.ChecklistItem
import com.obrien.core.model.EntryType
import com.obrien.core.model.MonasticTint
import com.obrien.core.util.SmartInputParser
import com.obrien.thecathedral.ui.theme.*
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickCaptureSheet(
    initialMode: QuickCaptureMode = QuickCaptureMode.TEXT,
    activePillarId: String = "awakening",
    onDismiss: () -> Unit,
    onSaveEntry: (CathedralEntry) -> Unit,
    onSaveAndFocus: (CathedralEntry) -> Unit = {}
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var rawInput by remember { mutableStateOf("") }
    var selectedPillarId by remember { mutableStateOf(activePillarId) }
    var isPinned by remember { mutableStateOf(initialMode == QuickCaptureMode.REFLECTION) }
    var selectedTint by remember { mutableStateOf(MonasticTint.OBSIDIAN) }
    var isChecklistMode by remember { mutableStateOf(initialMode == QuickCaptureMode.CHECKLIST) }

    val checklistItems = remember { mutableStateListOf<ChecklistItem>() }
    var newChecklistText by remember { mutableStateOf("") }

    val parseResult = remember(rawInput) { SmartInputParser.parse(rawInput) }

    val annotatedText = remember(rawInput, parseResult) {
        buildAnnotatedString {
            append(rawInput)
            for (token in parseResult.tokens) {
                if (token.startIndex >= 0 && token.endIndex <= rawInput.length) {
                    addStyle(
                        style = SpanStyle(
                            color = CathedralGold,
                            fontWeight = FontWeight.Bold
                        ),
                        start = token.startIndex,
                        end = token.endIndex
                    )
                }
            }
        }
    }

    val displayPillarId = parseResult.matchedPillarId ?: selectedPillarId

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MonasteryBlack,
        scrimColor = Color.Black.copy(alpha = 0.60f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when (initialMode) {
                        QuickCaptureMode.CHECKLIST -> "NEW CHECKLIST"
                        QuickCaptureMode.SCHEDULED -> "SCHEDULED TASK"
                        QuickCaptureMode.REFLECTION -> "PILLAR VOW"
                        else -> "QUICK CAPTURE"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = CathedralGold,
                    letterSpacing = 1.2.sp
                )

                IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Parchment.copy(alpha = 0.6f)
                    )
                }
            }

            // Input Text Field
            OutlinedTextField(
                value = rawInput,
                onValueChange = { rawInput = it },
                placeholder = {
                    Text(
                        "Type reflection or task (e.g. 'Study at 15:00 for 45m')...",
                        color = Parchment.copy(alpha = 0.40f)
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CathedralGold,
                    unfocusedBorderColor = CathedralGold.copy(alpha = 0.30f),
                    focusedTextColor = Parchment,
                    unfocusedTextColor = Parchment
                ),
                shape = RoundedCornerShape(12.dp)
            )

            // Detected Smart Chips Rail
            if (parseResult.parsedTime != null || parseResult.parsedDurationMinutes != null || parseResult.matchedPillarId != null) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val chipText = buildString {
                        append("🕯️ ")
                        append(displayPillarId.replace("_", " ").uppercase())
                        if (parseResult.parsedTime != null) append(" • ").append(parseResult.parsedTime)
                        if (parseResult.parsedDurationMinutes != null) append(" • ").append(parseResult.parsedDurationMinutes).append("m")
                    }
                    AssistChip(
                        onClick = {},
                        label = { Text(chipText, color = CathedralGold, fontSize = 12.sp) },
                        colors = AssistChipDefaults.assistChipColors(containerColor = ObsidianCard),
                        border = AssistChipDefaults.assistChipBorder(borderColor = CathedralGold.copy(alpha = 0.5f), enabled = true)
                    )
                }
            }

            // Inline Checklist Section
            if (isChecklistMode || checklistItems.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    checklistItems.forEachIndexed { index, item ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Checkbox(
                                checked = item.isCompleted,
                                onCheckedChange = { checked ->
                                    checklistItems[index] = item.copy(isCompleted = checked)
                                },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = CathedralGold,
                                    checkmarkColor = MonasteryBlack
                                )
                            )
                            Text(item.text, color = Parchment, style = MaterialTheme.typography.bodyMedium)
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = newChecklistText,
                            onValueChange = { newChecklistText = it },
                            placeholder = { Text("Add checklist item...", fontSize = 13.sp) },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        IconButton(
                            onClick = {
                                if (newChecklistText.isNotBlank()) {
                                    checklistItems.add(
                                        ChecklistItem(
                                            id = UUID.randomUUID().toString(),
                                            text = newChecklistText.trim()
                                        )
                                    )
                                    newChecklistText = ""
                                }
                            }
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add Item", tint = CathedralGold)
                        }
                    }
                }
            }

            // Contextual Chip Selector Rail
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item {
                    FilterChip(
                        selected = isChecklistMode,
                        onClick = { isChecklistMode = !isChecklistMode },
                        label = { Text("☑ Checklist") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CathedralGold,
                            selectedLabelColor = MonasteryBlack
                        )
                    )
                }

                item {
                    FilterChip(
                        selected = isPinned,
                        onClick = { isPinned = !isPinned },
                        label = { Text("📌 Pin to Altar") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CathedralGold,
                            selectedLabelColor = MonasteryBlack
                        )
                    )
                }

                items(MonasticTint.entries) { tint ->
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(Color(android.graphics.Color.parseColor("#" + tint.hexColor)))
                            .border(
                                width = if (selectedTint == tint) 2.dp else 1.dp,
                                color = if (selectedTint == tint) CathedralGold else Color.Gray.copy(alpha = 0.4f),
                                shape = CircleShape
                            )
                            .clickable { selectedTint = tint }
                    )
                }
            }

            // Submit Buttons
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (parseResult.parsedDurationMinutes != null) {
                    OutlinedButton(
                        onClick = {
                            if (rawInput.isNotBlank() || checklistItems.isNotEmpty()) {
                                val entry = CathedralEntry(
                                    id = UUID.randomUUID().toString(),
                                    body = parseResult.cleanText.ifBlank { rawInput },
                                    type = EntryType.TASK,
                                    pillarId = displayPillarId,
                                    scheduledTime = parseResult.parsedTime,
                                    durationMinutes = parseResult.parsedDurationMinutes,
                                    checklistItems = checklistItems.toList(),
                                    isPinned = isPinned,
                                    cardTint = selectedTint
                                )
                                onSaveAndFocus(entry)
                                onDismiss()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = CathedralGold
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, CathedralGold),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            "SAVE & FOCUS (${parseResult.parsedDurationMinutes}M)",
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                }

                Button(
                    onClick = {
                        if (rawInput.isNotBlank() || checklistItems.isNotEmpty()) {
                            val entry = CathedralEntry(
                                id = UUID.randomUUID().toString(),
                                body = parseResult.cleanText.ifBlank { rawInput },
                                type = when {
                                    isPinned -> EntryType.VOW
                                    checklistItems.isNotEmpty() || parseResult.parsedTime != null -> EntryType.TASK
                                    else -> EntryType.JOURNAL
                                },
                                pillarId = displayPillarId,
                                scheduledTime = parseResult.parsedTime,
                                durationMinutes = parseResult.parsedDurationMinutes,
                                checklistItems = checklistItems.toList(),
                                isPinned = isPinned,
                                cardTint = selectedTint
                            )
                            onSaveEntry(entry)
                            onDismiss()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CathedralGold,
                        contentColor = MonasteryBlack
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("SAVE TO ALTAR", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(Icons.Default.ArrowUpward, contentDescription = "Submit")
                    }
                }
            }
        }
    }
}
