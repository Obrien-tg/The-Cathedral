package com.obrien.thecathedral.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obrien.thecathedral.data.ScheduleData
import com.obrien.thecathedral.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class RuleArchetype(
    val title: String,
    val description: String,
    val icon: String,
    val defaultPillarIds: List<String>
)

val RULE_ARCHETYPES = listOf(
    RuleArchetype("⚔️ Iron Discipline", "Complete every scheduled block without negotiation.", "⚔️", listOf("awakening", "forge")),
    RuleArchetype("🧠 Deep Mastery", "Protect 90 minutes of unbroken Deep Work daily.", "🧠", listOf("forge")),
    RuleArchetype("🌅 Dawn Awakening", "Rise on time and win the first pillar of every day.", "🌅", listOf("awakening")),
    RuleArchetype("🕯️ Quiet Sanctuary", "Digital stillness after 21:00; guard your rest.", "🕯️", listOf("sanctuary"))
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeeklyRuleSheet(
    initialDecree: String = "",
    initialAmplifiedPillars: List<String> = emptyList(),
    onDismiss: () -> Unit,
    onSealRule: (String, List<String>) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var decreeText by remember { mutableStateOf(initialDecree) }
    var selectedArchetype by remember { mutableStateOf<String?>(null) }
    val amplifiedPillars = remember { mutableStateOf(initialAmplifiedPillars.toSet()) }
    var isSealing by remember { mutableStateOf(false) }

    val shimmerProgress = remember { Animatable(0f) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MonasteryBlack,
        scrimColor = Color.Black.copy(alpha = 0.70f)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            if (isSealing) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val width = size.width
                    val height = size.height
                    val x = width * shimmerProgress.value
                    drawRect(
                        brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                            colors = listOf(Color.Transparent, ChampagneGold.copy(alpha = 0.6f), Color.Transparent),
                            startX = x - 150f,
                            endX = x + 150f
                        )
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "INSCRIBE YOUR WEEKLY RULE",
                        style = MaterialTheme.typography.labelMedium,
                        color = CathedralGold,
                        letterSpacing = 1.5.sp
                    )

                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Parchment.copy(alpha = 0.6f)
                        )
                    }
                }

                Text(
                    text = "Choose a focus archetype or write a single, non-negotiable standard. Your daily schedule will subtly adapt around it.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Parchment.copy(alpha = 0.7f),
                    fontFamily = FontFamily.Serif
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(RULE_ARCHETYPES) { archetype ->
                        val isSelected = selectedArchetype == archetype.title
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                selectedArchetype = archetype.title
                                decreeText = archetype.description
                                amplifiedPillars.value = archetype.defaultPillarIds.toSet()
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            },
                            label = { Text(archetype.title, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CathedralGold,
                                selectedLabelColor = MonasteryBlack,
                                containerColor = ObsidianCard,
                                labelColor = Parchment
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = decreeText,
                    onValueChange = {
                        decreeText = it
                        selectedArchetype = null
                    },
                    placeholder = {
                        Text(
                            "e.g., No screens before Awakening, or 90m of Deep Work daily...",
                            color = Parchment.copy(alpha = 0.35f)
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 100.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CathedralGold,
                        unfocusedBorderColor = CathedralGold.copy(alpha = 0.3f),
                        focusedTextColor = Parchment,
                        unfocusedTextColor = Parchment
                    ),
                    shape = RoundedCornerShape(12.dp),
                    textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Serif, lineHeight = 22.sp)
                )

                Text(
                    text = "AMPLIFIED SACRED PILLARS",
                    style = MaterialTheme.typography.labelSmall,
                    color = CathedralGold.copy(alpha = 0.8f),
                    letterSpacing = 1.2.sp
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ScheduleData.pillars) { pillar ->
                        val isAmplified = amplifiedPillars.value.contains(pillar.id)
                        val scale = remember { Animatable(1f) }

                        LaunchedEffect(isAmplified) {
                            if (isAmplified) {
                                scale.animateTo(1.08f, spring(dampingRatio = 0.4f))
                                scale.animateTo(1f, spring(dampingRatio = 0.6f))
                            }
                        }

                        FilterChip(
                            selected = isAmplified,
                            onClick = {
                                val current = amplifiedPillars.value
                                amplifiedPillars.value = if (isAmplified) current - pillar.id else current + pillar.id
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            },
                            label = { Text(pillar.name, fontSize = 11.sp, fontWeight = if (isAmplified) FontWeight.Bold else FontWeight.Normal) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CathedralGold,
                                selectedLabelColor = MonasteryBlack,
                                containerColor = ObsidianCard,
                                labelColor = Parchment
                            )
                        )
                    }
                }

                Button(
                    onClick = {
                        if (decreeText.isNotBlank()) {
                            isSealing = true
                            scope.launch {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                shimmerProgress.animateTo(1f, tween(450))
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                delay(100)
                                onSealRule(decreeText, amplifiedPillars.value.toList())
                                onDismiss()
                            }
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
                        Text("SEAL THIS RULE", fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(Icons.Default.Done, contentDescription = "Seal")
                    }
                }
            }
        }
    }
}
