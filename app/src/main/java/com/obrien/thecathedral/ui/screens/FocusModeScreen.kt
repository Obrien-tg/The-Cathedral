package com.obrien.thecathedral.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obrien.core.focus.FocusKind
import com.obrien.core.model.WeeklyIntention
import com.obrien.thecathedral.model.PillarCodex
import com.obrien.thecathedral.ui.theme.*
import com.obrien.thecathedral.viewmodel.FocusViewModel

@Composable
fun FocusModeScreen(
    viewModel: FocusViewModel,
    onBack: () -> Unit = {}
) {
    val isRunning by viewModel.isRunning.collectAsState()
    val isSessionCompleted by viewModel.isSessionCompleted.collectAsState()

    if (isSessionCompleted) {
        PostSessionCeremonyContent(viewModel, onBack)
    } else if (isRunning) {
        FocusSessionContent(viewModel, onBack)
    } else {
        FocusSetupContent(viewModel, onBack)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FocusSetupContent(
    viewModel: FocusViewModel,
    onBack: () -> Unit
) {
    var selectedKind by remember { mutableStateOf<FocusKind?>(null) }
    val targetPillarId by viewModel.targetPillarId.collectAsState()
    val dictatedIntention by viewModel.dictatedIntention.collectAsState()
    val remainingMinutes by viewModel.remainingPillarMinutes.collectAsState()
    val activeEntries by viewModel.activeEntries.collectAsState()

    var customTarget by remember(dictatedIntention) { mutableStateOf(dictatedIntention) }
    var selectedDuration by remember { mutableIntStateOf(25) }
    var isAdjustFocusExpanded by remember { mutableStateOf(false) }

    val activeCodexPillar = remember(targetPillarId) {
        PillarCodex.getById(targetPillarId) ?: PillarCodex.pillars.first()
    }

    val pillarTasks = remember(targetPillarId, activeEntries) {
        activeEntries.filter { it.pillarId.equals(targetPillarId, ignoreCase = true) && !it.isArchived }
    }

    val haptic = LocalHapticFeedback.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("FOCUS MODE", letterSpacing = 2.sp, color = CathedralGold, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = CathedralGold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MonasteryBlack)
            )
        },
        containerColor = MonasteryBlack
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Time Window Status Line & Pillar Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = CathedralGold.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CathedralGold.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = "${activeCodexPillar.title} · ${remainingMinutes}M REMAINING",
                        color = CathedralGold,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                if (selectedDuration > remainingMinutes && remainingMinutes > 10) {
                    OutlinedButton(
                        onClick = {
                            selectedDuration = remainingMinutes.coerceAtLeast(10)
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.height(28.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ChampagneGold),
                        border = androidx.compose.foundation.BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text("FIT WINDOW (${remainingMinutes}M)", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (selectedKind == null) {
                Text(
                    "Choose your energy:",
                    style = MaterialTheme.typography.labelMedium,
                    color = CathedralGold.copy(alpha = 0.6f)
                )

                LocalFocusModeCard(
                    title = "Deep Work",
                    description = "${activeCodexPillar.title}. Build, write, or solve.",
                    icon = Icons.Default.Handyman,
                    color = CathedralGold,
                    onClick = { selectedKind = FocusKind.DEEP_WORK }
                )

                LocalFocusModeCard(
                    title = "Mindfulness",
                    description = "Sophia Sanctuary. Sit, breathe, or reflect.",
                    icon = Icons.Default.SelfImprovement,
                    color = Bronze,
                    onClick = {
                        selectedKind = FocusKind.MINDFULNESS
                        selectedDuration = 10
                    }
                )
            } else {
                Text(
                    text = if (selectedKind == FocusKind.DEEP_WORK) activeCodexPillar.title else "THE SANCTUARY",
                    style = MaterialTheme.typography.headlineSmall,
                    color = CathedralGold,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                if (selectedKind == FocusKind.DEEP_WORK) {
                    // Auto-dictated focus intention card with "ADJUST FOCUS" strip
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize(animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy))
                            .border(1.dp, CathedralGold.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                            .background(ObsidianCard, RoundedCornerShape(14.dp))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "AUTO-DICTATED INTENTION",
                                fontSize = 10.sp,
                                color = CathedralGold,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp
                            )
                            TextButton(
                                onClick = { isAdjustFocusExpanded = !isAdjustFocusExpanded },
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier.height(24.dp)
                            ) {
                                Text(
                                    text = if (isAdjustFocusExpanded) "CLOSE ▲" else "ADJUST FOCUS ▼",
                                    fontSize = 10.sp,
                                    color = ChampagneGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Text(
                            text = customTarget.ifBlank { dictatedIntention },
                            style = MaterialTheme.typography.bodyLarge,
                            color = Parchment,
                            fontFamily = FontFamily.Serif,
                            lineHeight = 22.sp
                        )

                        if (isAdjustFocusExpanded) {
                            HorizontalDivider(color = CathedralGold.copy(alpha = 0.2f))
                            Spacer(modifier = Modifier.height(4.dp))

                            Text("SWITCH PILLAR:", fontSize = 10.sp, color = CathedralGold.copy(alpha = 0.7f), fontWeight = FontWeight.Bold)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(PillarCodex.pillars) { p ->
                                    val isSelected = targetPillarId.equals(p.id, ignoreCase = true)
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = {
                                            viewModel.setPillar(p.id)
                                            customTarget = ""
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        },
                                        label = { Text(p.title.substringBefore("·").trim(), fontSize = 10.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = CathedralGold,
                                            selectedLabelColor = MonasteryBlack,
                                            containerColor = MonasteryBlack,
                                            labelColor = Parchment
                                        )
                                    )
                                }
                            }

                            if (pillarTasks.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("OR PICK UNCOMPLETED TASK:", fontSize = 10.sp, color = CathedralGold.copy(alpha = 0.7f), fontWeight = FontWeight.Bold)
                                pillarTasks.take(3).forEach { task ->
                                    Surface(
                                        onClick = {
                                            customTarget = task.body
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        },
                                        color = MonasteryBlack,
                                        shape = RoundedCornerShape(8.dp),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, CathedralGold.copy(alpha = 0.3f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = task.body,
                                            color = Parchment,
                                            fontSize = 12.sp,
                                            modifier = Modifier.padding(10.dp),
                                            fontFamily = FontFamily.Serif,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = customTarget,
                                onValueChange = { customTarget = it },
                                placeholder = { Text(activeCodexPillar.recordHint, color = Parchment.copy(alpha = 0.35f), fontSize = 12.sp) },
                                label = { Text("Custom Focus Override", color = CathedralGold.copy(alpha = 0.7f), fontSize = 11.sp) },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CathedralGold,
                                    unfocusedBorderColor = CathedralGold.copy(alpha = 0.3f),
                                    focusedTextColor = Parchment,
                                    unfocusedTextColor = Parchment
                                ),
                                shape = RoundedCornerShape(8.dp),
                                textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Serif, fontSize = 13.sp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "DURATION (MINUTES)",
                        style = MaterialTheme.typography.labelSmall,
                        color = CathedralGold.copy(alpha = 0.7f),
                        letterSpacing = 1.sp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        listOf(15, 25, 45, 60, 90).forEach { mins ->
                            LocalDurationOption(
                                minutes = mins,
                                selected = selectedDuration == mins,
                                color = CathedralGold,
                                onClick = { selectedDuration = mins }
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        listOf(5, 10, 15, 20).forEach { mins ->
                            LocalDurationOption(
                                minutes = mins,
                                selected = selectedDuration == mins,
                                color = Bronze,
                                onClick = { selectedDuration = mins }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        if (selectedKind == FocusKind.DEEP_WORK) {
                            viewModel.startDeepWork(customTarget.ifBlank { dictatedIntention }, selectedDuration)
                        } else {
                            viewModel.startMindfulness(selectedDuration)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selectedKind == FocusKind.DEEP_WORK) CathedralGold else Bronze,
                        contentColor = MonasteryBlack
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("COMMENCE SESSION", fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                }

                TextButton(
                    onClick = { selectedKind = null },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("Change Mode", color = CathedralGold.copy(alpha = 0.5f))
                }
            }
        }
    }
}

@Composable
fun LocalFocusModeCard(
    title: String,
    description: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f)),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(36.dp)
            )
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = color,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.7f),
                    fontFamily = FontFamily.Serif
                )
            }
        }
    }
}

@Composable
fun LocalDurationOption(
    minutes: Int,
    selected: Boolean,
    color: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) color else Color.Transparent,
        border = if (selected) null else androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.4f)),
        modifier = Modifier.size(54.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = "${minutes}m",
                color = if (selected) MonasteryBlack else color,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FocusSessionContent(
    viewModel: FocusViewModel,
    onBack: () -> Unit
) {
    val timeRemaining by viewModel.timeRemaining.collectAsState()
    val currentKind by viewModel.currentKind.collectAsState()
    val currentTarget by viewModel.currentTarget.collectAsState()
    val targetPillarId by viewModel.targetPillarId.collectAsState()

    val codexPillar = remember(targetPillarId) {
        PillarCodex.getById(targetPillarId) ?: PillarCodex.pillars.first()
    }

    val minutes = timeRemaining / 60
    val seconds = timeRemaining % 60
    val themeColor = if (currentKind == FocusKind.DEEP_WORK) CathedralGold else Bronze

    Scaffold(
        containerColor = MonasteryBlack
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    color = themeColor.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, themeColor.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = "RECORDING TO ${codexPillar.title}",
                        color = themeColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = if (currentKind == FocusKind.DEEP_WORK) "DEEP WORK" else "MINDFULNESS",
                    style = MaterialTheme.typography.labelLarge,
                    color = themeColor.copy(alpha = 0.8f),
                    letterSpacing = 4.sp
                )
                if (currentTarget.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = currentTarget,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        fontFamily = FontFamily.Serif
                    )
                }
            }

            Text(
                text = String.format("%02d:%02d", minutes, seconds),
                style = MaterialTheme.typography.displayLarge,
                fontSize = 80.sp,
                color = if (timeRemaining <= 60 && timeRemaining > 0) RitualMiss else Color.White,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Light
            )

            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                IconButton(
                    onClick = { viewModel.pauseFocus() },
                    modifier = Modifier.size(72.dp).background(themeColor, CircleShape)
                ) {
                    Icon(Icons.Default.Pause, contentDescription = "Pause", tint = MonasteryBlack, modifier = Modifier.size(32.dp))
                }

                Button(
                    onClick = { viewModel.sealSessionRecord() },
                    colors = ButtonDefaults.buttonColors(containerColor = themeColor, contentColor = MonasteryBlack),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("SEAL & COMPLETE", fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                }
            }
        }
    }
}

@Composable
private fun PostSessionCeremonyContent(
    viewModel: FocusViewModel,
    onBack: () -> Unit
) {
    val sealedEntry by viewModel.lastSealedEntry.collectAsState()
    val targetPillarId by viewModel.targetPillarId.collectAsState()
    val weeklyIntention by viewModel.weeklyIntention.collectAsState()
    val currentTarget by viewModel.currentTarget.collectAsState()

    val codexPillar = remember(targetPillarId) {
        PillarCodex.getById(targetPillarId) ?: PillarCodex.pillars.first()
    }

    var amendText by remember(sealedEntry) { mutableStateOf(sealedEntry?.body ?: "") }
    var isAmending by remember { mutableStateOf(false) }

    val isArchiveReading = targetPillarId.equals("archive", ignoreCase = true) && weeklyIntention.hasActiveBook
    var pageCompletedInput by remember { mutableStateOf("10") }
    var noteInput by remember { mutableStateOf("") }

    val defaultSummary = remember(targetPillarId, currentTarget, weeklyIntention) {
        when (targetPillarId.lowercase()) {
            "forge" -> currentTarget.ifBlank { weeklyIntention.techneFocus.ifBlank { "Deep Work session" } }
            "arena" -> currentTarget.ifBlank { weeklyIntention.gymnosFocus.ifBlank { "Physical training" } }
            "sanctuary" -> currentTarget.ifBlank { weeklyIntention.sophiaTheme.ifBlank { "Quiet reflection" } }
            else -> currentTarget.ifBlank { codexPillar.purpose }
        }
    }
    var pillarSummaryInput by remember(defaultSummary) { mutableStateOf(defaultSummary) }

    val haptic = LocalHapticFeedback.current
    val needsArchiveInput = isArchiveReading && sealedEntry == null

    Scaffold(
        containerColor = MonasteryBlack
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            Icon(
                imageVector = Icons.Default.Done,
                contentDescription = "Sealed",
                tint = CathedralGold,
                modifier = Modifier.size(56.dp)
            )

            Text(
                text = "SEALED IN ${codexPillar.title}",
                style = MaterialTheme.typography.titleLarge,
                color = CathedralGold,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                textAlign = TextAlign.Center
            )

            if (needsArchiveInput) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CathedralGold.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "HISTORIA ARCHIVE — ${weeklyIntention.historiaBook}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CathedralGold,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )

                        OutlinedTextField(
                            value = pageCompletedInput,
                            onValueChange = { pageCompletedInput = it.filter { c -> c.isDigit() } },
                            label = { Text("PAGES COMPLETED IN THIS SESSION", color = CathedralGold.copy(alpha = 0.7f), fontSize = 11.sp) },
                            placeholder = { Text("e.g. 12", color = Parchment.copy(alpha = 0.35f)) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CathedralGold,
                                unfocusedBorderColor = CathedralGold.copy(alpha = 0.3f),
                                focusedTextColor = Parchment,
                                unfocusedTextColor = Parchment
                            ),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = noteInput,
                            onValueChange = { noteInput = it },
                            label = { Text("Key Insight or Chapter Note (Optional)", color = CathedralGold.copy(alpha = 0.7f), fontSize = 11.sp) },
                            placeholder = { Text("e.g., Chapter 3 synthesis...", color = Parchment.copy(alpha = 0.35f)) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CathedralGold,
                                unfocusedBorderColor = CathedralGold.copy(alpha = 0.3f),
                                focusedTextColor = Parchment,
                                unfocusedTextColor = Parchment
                            ),
                            singleLine = true
                        )

                        Button(
                            onClick = {
                                val pages = pageCompletedInput.toIntOrNull() ?: 0
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                viewModel.sealPillarSpecificRecord(targetPillarId, "", viewModel.initialDurationMinutes.value, pages, noteInput.ifBlank { null })
                            },
                            modifier = Modifier.fillMaxWidth().height(46.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CathedralGold, contentColor = MonasteryBlack),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("SEAL RECORD & UPDATE BOOKMARK", fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.sp)
                        }
                    }
                }
            } else if (sealedEntry == null) {
                val promptTitle = when (targetPillarId.lowercase()) {
                    "forge" -> "WHAT WAS FORGED?"
                    "arena" -> "RECORD FROM THE ARENA"
                    else -> "WHAT WAS ACCOMPLISHED?"
                }
                val hint = codexPillar.recordHint

                Card(
                    colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CathedralGold.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = promptTitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = CathedralGold,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )

                        OutlinedTextField(
                            value = pillarSummaryInput,
                            onValueChange = { pillarSummaryInput = it },
                            placeholder = { Text(hint, color = Parchment.copy(alpha = 0.35f), fontSize = 13.sp) },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 80.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CathedralGold,
                                unfocusedBorderColor = CathedralGold.copy(alpha = 0.3f),
                                focusedTextColor = Parchment,
                                unfocusedTextColor = Parchment
                            ),
                            textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Serif, fontSize = 14.sp)
                        )

                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                viewModel.sealPillarSpecificRecord(targetPillarId, pillarSummaryInput, viewModel.initialDurationMinutes.value, null, null)
                            },
                            enabled = pillarSummaryInput.isNotBlank(),
                            modifier = Modifier.fillMaxWidth().height(46.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CathedralGold, contentColor = MonasteryBlack),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("SEAL RECORD INTO ${codexPillar.title}", fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.sp)
                        }
                    }
                }
            } else {
                Text(
                    text = "Your effort has been permanently recorded inside ${codexPillar.title} in your Pillars Archive.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Parchment.copy(alpha = 0.75f),
                    textAlign = TextAlign.Center,
                    fontFamily = FontFamily.Serif
                )

                Card(
                    colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CathedralGold.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "PERMANENT RECORD:",
                            style = MaterialTheme.typography.labelSmall,
                            color = CathedralGold,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )

                        if (isAmending) {
                            OutlinedTextField(
                                value = amendText,
                                onValueChange = { amendText = it },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CathedralGold,
                                    unfocusedBorderColor = CathedralGold.copy(alpha = 0.3f),
                                    focusedTextColor = Parchment,
                                    unfocusedTextColor = Parchment
                                ),
                                textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Serif, fontSize = 14.sp)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Button(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        viewModel.amendSealedRecord(amendText)
                                        isAmending = false
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = CathedralGold, contentColor = MonasteryBlack),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("SAVE AMENDMENT", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                            }
                        } else {
                            Text(
                                text = sealedEntry?.body ?: "",
                                style = MaterialTheme.typography.bodyLarge,
                                color = Parchment,
                                fontFamily = FontFamily.Serif,
                                lineHeight = 22.sp
                            )

                            TextButton(
                                onClick = { isAmending = true },
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("AMEND RECORD", color = CathedralGold, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    viewModel.resetCompletedState()
                    onBack()
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CathedralGold, contentColor = MonasteryBlack),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("RETURN TO CATHEDRAL", fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            }
        }
    }
}
