package com.obrien.thecathedral.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.obrien.core.model.WeeklyIntention
import com.obrien.thecathedral.data.ScheduleData
import com.obrien.thecathedral.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class RuleArchetype(
    val title: String,
    val description: String,
    val defaultPillarIds: List<String>
)

val RULE_ARCHETYPES = listOf(
    RuleArchetype("IRON DISCIPLINE", "Complete every scheduled block without negotiation.", listOf("awakening", "forge")),
    RuleArchetype("DEEP MASTERY", "Protect 90 minutes of unbroken Deep Work daily.", listOf("forge")),
    RuleArchetype("DAWN AWAKENING", "Rise on time and win the first pillar of every day.", listOf("awakening")),
    RuleArchetype("QUIET SANCTUARY", "Digital stillness after 21:00; guard your rest.", listOf("sanctuary"))
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeeklyRuleSheet(
    initialIntention: WeeklyIntention = WeeklyIntention.emptyForCurrentWeek(),
    onDismiss: () -> Unit,
    onSealRule: (WeeklyIntention) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var weeklyAimText by remember { mutableStateOf(initialIntention.weeklyAim) }
    var techneFocusText by remember { mutableStateOf(initialIntention.techneFocus) }
    var historiaBookText by remember { mutableStateOf(initialIntention.historiaBook) }
    var historiaTotalPagesText by remember {
        mutableStateOf(if (initialIntention.historiaTotalPages > 0) initialIntention.historiaTotalPages.toString() else "")
    }
    var historiaCurrentPageText by remember {
        mutableStateOf(if (initialIntention.historiaCurrentPage > 0) initialIntention.historiaCurrentPage.toString() else "")
    }
    var historiaWeeklyPageTargetText by remember {
        mutableStateOf(if (initialIntention.historiaWeeklyPageTarget > 0) initialIntention.historiaWeeklyPageTarget.toString() else "")
    }

    var gymnosFocusText by remember { mutableStateOf(initialIntention.gymnosFocus) }
    var sophiaThemeText by remember { mutableStateOf(initialIntention.sophiaTheme) }
    var selectedArchetype by remember { mutableStateOf<String?>(null) }
    val amplifiedPillars = remember { mutableStateOf(initialIntention.amplifiedPillarIds.toSet()) }
    var isSealing by remember { mutableStateOf(false) }

    val shimmerProgress = remember { Animatable(0f) }

    val canSeal = weeklyAimText.isNotBlank() ||
            techneFocusText.isNotBlank() ||
            historiaBookText.isNotBlank() ||
            gymnosFocusText.isNotBlank() ||
            sophiaThemeText.isNotBlank() ||
            amplifiedPillars.value.isNotEmpty()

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
                    .verticalScroll(rememberScrollState())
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
                    text = "Set a binding week aim and optional per-pillar vows. Your daily schedule and pillar records will adapt around them.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Parchment.copy(alpha = 0.7f),
                    fontFamily = FontFamily.Serif
                )

                Text(
                    text = "FOCUS ARCHETYPES",
                    style = MaterialTheme.typography.labelSmall,
                    color = CathedralGold.copy(alpha = 0.8f),
                    letterSpacing = 1.2.sp
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(RULE_ARCHETYPES) { archetype ->
                        val isSelected = selectedArchetype == archetype.title
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                selectedArchetype = archetype.title
                                weeklyAimText = archetype.description
                                amplifiedPillars.value = archetype.defaultPillarIds.toSet()
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            },
                            label = { Text(archetype.title, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CathedralGold,
                                selectedLabelColor = MonasteryBlack,
                                containerColor = ObsidianCard,
                                labelColor = Parchment
                            )
                        )
                    }
                }

                Text(
                    text = "WEEK AIM",
                    style = MaterialTheme.typography.labelSmall,
                    color = CathedralGold.copy(alpha = 0.8f),
                    letterSpacing = 1.2.sp
                )

                OutlinedTextField(
                    value = weeklyAimText,
                    onValueChange = {
                        weeklyAimText = it
                        selectedArchetype = null
                    },
                    placeholder = {
                        Text(
                            "e.g., No screens before Awakening, or 90m of Deep Work daily...",
                            color = Parchment.copy(alpha = 0.35f)
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CathedralGold,
                        unfocusedBorderColor = CathedralGold.copy(alpha = 0.3f),
                        focusedTextColor = Parchment,
                        unfocusedTextColor = Parchment
                    ),
                    shape = RoundedCornerShape(12.dp),
                    textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Serif, lineHeight = 20.sp)
                )

                Text(
                    text = "PILLAR VOWS (OPTIONAL)",
                    style = MaterialTheme.typography.labelSmall,
                    color = CathedralGold.copy(alpha = 0.8f),
                    letterSpacing = 1.2.sp
                )

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    PillarVowField(
                        label = "TECHNE · THE FORGE",
                        value = techneFocusText,
                        placeholder = "code the Formation graph / learn linear algebra — 5 proofs",
                        onValueChange = { techneFocusText = it }
                    )

                    // HISTORIA · LIVING CODEX & BOOK SECTION
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        PillarVowField(
                            label = "HISTORIA · THE ARCHIVE (ACTIVE BOOK)",
                            value = historiaBookText,
                            placeholder = "Thucydides — Book I",
                            onValueChange = { historiaBookText = it }
                        )

                        OutlinedTextField(
                            value = historiaWeeklyPageTargetText,
                            onValueChange = { historiaWeeklyPageTargetText = it.filter { c -> c.isDigit() } },
                            label = { Text("PAGES THIS WEEK (WEEKLY GOAL)", fontSize = 10.sp, color = CathedralGold.copy(alpha = 0.7f)) },
                            placeholder = { Text("e.g. 50", color = Parchment.copy(alpha = 0.35f), fontSize = 13.sp) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CathedralGold,
                                unfocusedBorderColor = CathedralGold.copy(alpha = 0.25f),
                                focusedTextColor = Parchment,
                                unfocusedTextColor = Parchment
                            ),
                            shape = RoundedCornerShape(8.dp),
                            singleLine = true,
                            textStyle = LocalTextStyle.current.copy(fontSize = 14.sp)
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("QUICK TARGET:", fontSize = 10.sp, color = CathedralGold.copy(alpha = 0.6f), fontWeight = FontWeight.Bold)
                            listOf(25, 50, 100).forEach { target ->
                                FilterChip(
                                    selected = historiaWeeklyPageTargetText == target.toString(),
                                    onClick = {
                                        historiaWeeklyPageTargetText = target.toString()
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    },
                                    label = { Text("${target}P", fontSize = 10.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CathedralGold,
                                        selectedLabelColor = MonasteryBlack,
                                        containerColor = ObsidianCard,
                                        labelColor = Parchment
                                    )
                                )
                            }
                            val targetInt = historiaWeeklyPageTargetText.toIntOrNull() ?: 0
                            if (targetInt > 0) {
                                val dailyPace = targetInt / 7
                                Text("(~${dailyPace} pages/day)", fontSize = 10.sp, color = ChampagneGold.copy(alpha = 0.8f))
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = historiaCurrentPageText,
                                onValueChange = { historiaCurrentPageText = it.filter { c -> c.isDigit() } },
                                label = { Text("Current Page", fontSize = 10.sp, color = CathedralGold.copy(alpha = 0.7f)) },
                                placeholder = { Text("e.g. 42", color = Parchment.copy(alpha = 0.35f), fontSize = 12.sp) },
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CathedralGold,
                                    unfocusedBorderColor = CathedralGold.copy(alpha = 0.25f),
                                    focusedTextColor = Parchment,
                                    unfocusedTextColor = Parchment
                                ),
                                shape = RoundedCornerShape(8.dp),
                                singleLine = true,
                                textStyle = LocalTextStyle.current.copy(fontSize = 13.sp)
                            )

                            OutlinedTextField(
                                value = historiaTotalPagesText,
                                onValueChange = { historiaTotalPagesText = it.filter { c -> c.isDigit() } },
                                label = { Text("Total Pages", fontSize = 10.sp, color = CathedralGold.copy(alpha = 0.7f)) },
                                placeholder = { Text("e.g. 320", color = Parchment.copy(alpha = 0.35f), fontSize = 12.sp) },
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CathedralGold,
                                    unfocusedBorderColor = CathedralGold.copy(alpha = 0.25f),
                                    focusedTextColor = Parchment,
                                    unfocusedTextColor = Parchment
                                ),
                                shape = RoundedCornerShape(8.dp),
                                singleLine = true,
                                textStyle = LocalTextStyle.current.copy(fontSize = 13.sp)
                            )
                        }
                    }

                    PillarVowField(
                        label = "GYMNOS · THE ARENA",
                        value = gymnosFocusText,
                        placeholder = "100 push-ups daily",
                        onValueChange = { gymnosFocusText = it }
                    )

                    PillarVowField(
                        label = "SOPHIA · THE SANCTUARY",
                        value = sophiaThemeText,
                        placeholder = "fewer inputs, longer silence",
                        onValueChange = { sophiaThemeText = it }
                    )
                }

                Text(
                    text = "AMPLIFIED SACRED PILLARS",
                    style = MaterialTheme.typography.labelSmall,
                    color = CathedralGold.copy(alpha = 0.8f),
                    letterSpacing = 1.2.sp
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ScheduleData.pillars) { pillar ->
                        val isAmplified = amplifiedPillars.value.contains(pillar.id)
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
                        if (canSeal) {
                            isSealing = true
                            scope.launch {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                shimmerProgress.animateTo(1f, tween(450))
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                delay(100)
                                val totalPages = historiaTotalPagesText.toIntOrNull() ?: 0
                                val currentPage = historiaCurrentPageText.toIntOrNull() ?: 0
                                val pageTarget = historiaWeeklyPageTargetText.toIntOrNull() ?: 0

                                val isSameBook = initialIntention.historiaBook.isNotBlank() &&
                                        initialIntention.historiaBook.trim().equals(historiaBookText.trim(), ignoreCase = true)
                                val pagesRead = if (isSameBook) initialIntention.historiaPagesReadThisWeek else 0

                                val sealedIntention = initialIntention.copy(
                                    weekStartDate = WeeklyIntention.weekStartForSave(),
                                    weeklyAim = weeklyAimText.trim(),
                                    techneFocus = techneFocusText.trim(),
                                    historiaBook = historiaBookText.trim(),
                                    historiaTotalPages = totalPages,
                                    historiaCurrentPage = currentPage,
                                    historiaWeeklyPageTarget = pageTarget,
                                    historiaPagesReadThisWeek = pagesRead,
                                    gymnosFocus = gymnosFocusText.trim(),
                                    sophiaTheme = sophiaThemeText.trim(),
                                    amplifiedPillarIds = amplifiedPillars.value.toList()
                                )
                                onSealRule(sealedIntention)
                                onDismiss()
                            }
                        }
                    },
                    enabled = canSeal,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CathedralGold,
                        contentColor = MonasteryBlack,
                        disabledContainerColor = Bronze.copy(alpha = 0.3f),
                        disabledContentColor = Parchment.copy(alpha = 0.4f)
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

@Composable
private fun PillarVowField(
    label: String,
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit
) {
    Column {
        Text(
            text = label,
            fontSize = 10.sp,
            color = CathedralGold.copy(alpha = 0.6f),
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.sp
        )
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(placeholder, color = Parchment.copy(alpha = 0.35f), fontSize = 13.sp)
            },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CathedralGold,
                unfocusedBorderColor = CathedralGold.copy(alpha = 0.25f),
                focusedTextColor = Parchment,
                unfocusedTextColor = Parchment
            ),
            shape = RoundedCornerShape(8.dp),
            singleLine = true,
            textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Serif, fontSize = 14.sp)
        )
    }
}

@Composable
fun WeeklyRuleSheet(
    initialDecree: String = "",
    initialAmplifiedPillars: List<String> = emptyList(),
    onDismiss: () -> Unit,
    onSealRule: (String, List<String>) -> Unit
) {
    val initialIntention = WeeklyIntention.emptyForCurrentWeek().copy(
        weeklyAim = initialDecree,
        amplifiedPillarIds = initialAmplifiedPillars
    )
    WeeklyRuleSheet(
        initialIntention = initialIntention,
        onDismiss = onDismiss,
        onSealRule = { intention ->
            onSealRule(intention.weeklyAim.ifBlank { intention.techneFocus }, intention.amplifiedPillarIds)
        }
    )
}
