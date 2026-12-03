package com.obrien.thecathedral.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obrien.core.focus.FocusSessionSeed
import com.obrien.core.model.Alarm
import com.obrien.core.model.Pillar
import com.obrien.core.model.PillarStatus
import com.obrien.core.model.WeeklyIntention
import com.obrien.thecathedral.data.ScheduleData
import com.obrien.thecathedral.ui.components.ActiveCodexBookmarkCard
import com.obrien.thecathedral.ui.components.GoldDustPillarContainer
import com.obrien.thecathedral.ui.components.RuleOfLifeSheet
import com.obrien.thecathedral.ui.theme.*
import com.obrien.thecathedral.util.isActiveAt
import com.obrien.thecathedral.util.parseTimeRange
import com.obrien.thecathedral.viewmodel.CodexViewModel
import kotlinx.coroutines.delay
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FullScheduleScreen(
    viewModel: CodexViewModel,
    onBack: () -> Unit = {},
    onStartFocus: (FocusSessionSeed) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val activePillar by viewModel.activePillar.collectAsState()
    val listState = rememberLazyListState()

    var inscribeTargetPillarId by remember { mutableStateOf<String?>(null) }
    var inscribeText by remember { mutableStateOf("") }
    var showRuleOfLifeSheet by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current

    // Auto-scroll to active pillar on open (accounting for banner item at index 0)
    LaunchedEffect(activePillar) {
        val activeIndex = uiState.pillars.indexOfFirst { it.id.equals(activePillar?.id, ignoreCase = true) }
        if (activeIndex >= 0) {
            listState.animateScrollToItem(activeIndex + 1)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            "MONASTIC HORARIUM",
                            style = MaterialTheme.typography.titleMedium,
                            letterSpacing = 2.sp,
                            color = CathedralGold,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = java.time.LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm · EEE dd MMM", Locale.getDefault())).uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = CathedralGold.copy(alpha = 0.5f),
                            letterSpacing = 1.sp
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = CathedralGold
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MonasteryBlack)
            )
        },
        containerColor = MonasteryBlack
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            AmbientDust()

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                contentPadding = PaddingValues(vertical = 20.dp)
            ) {
                // Rule of Life Banner Card at the top of timeline
                item {
                    Surface(
                        onClick = { showRuleOfLifeSheet = true },
                        color = ObsidianCard,
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, CathedralGold.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Icon(
                                    imageVector = Icons.Default.AccessTime,
                                    contentDescription = null,
                                    tint = CathedralGold,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "RULE OF LIFE · HORARIUM",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CathedralGold,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.2.sp
                                    )
                                    Text(
                                        text = "Wake: ${String.format(Locale.getDefault(), "%02d:%02d", uiState.ruleOfLife.wakeUpHour, uiState.ruleOfLife.wakeUpMinute)} · Tap to adjust windows",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Parchment.copy(alpha = 0.75f),
                                        fontFamily = FontFamily.Serif
                                    )
                                }
                            }
                            Text(
                                text = "ADJUST →",
                                color = CathedralGold,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }
                    }
                }

                itemsIndexed(uiState.pillars, key = { _, p -> p.id }) { _, pillar ->
                    val isActive = pillar.isActiveAt(uiState.currentTime)
                    val isAmplified = pillar.id.lowercase() in uiState.weeklyIntention.amplifiedPillarIds.map { it.lowercase() }

                    val timeRange = pillar.parseTimeRange()
                    val isPast = timeRange != null && uiState.currentTime.isAfter(timeRange.second)
                    val pillarAlarmIds = pillar.alarms.map { it.id }
                    val completedCount = pillarAlarmIds.count { it in uiState.completedIds }
                    val isSealed = completedCount > 0
                    val isWindowClosed = isPast && !isSealed

                    HorariumPillarVessel(
                        pillar = pillar,
                        isActive = isActive,
                        isAmplified = isAmplified,
                        isSealed = isSealed,
                        isWindowClosed = isWindowClosed,
                        currentTime = uiState.currentTime,
                        intention = uiState.weeklyIntention,
                        viewModel = viewModel,
                        onCommenceFocus = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onStartFocus(
                                FocusSessionSeed(
                                    entryId = null,
                                    pillarId = pillar.id,
                                    taskTitle = "${pillar.name} — Focused Block",
                                    durationMinutes = 25,
                                    autoStart = true
                                )
                            )
                        },
                        onInscribeRecord = {
                            inscribeTargetPillarId = pillar.id
                        },
                        onAdvanceBookmark = { viewModel.advanceBookmark(it) },
                        onSetBookmarkPage = { viewModel.setBookmarkPage(it) },
                        onConsecrateVolume = { viewModel.consecrateVolume() }
                    )
                }
            }
        }
    }

    if (showRuleOfLifeSheet) {
        RuleOfLifeSheet(
            initialConfig = uiState.ruleOfLife,
            onDismiss = { showRuleOfLifeSheet = false },
            onSealRuleOfLife = { config ->
                viewModel.saveRuleOfLife(config)
            }
        )
    }

    // Inscribe Record Dialog
    inscribeTargetPillarId?.let { pillarId ->
        AlertDialog(
            onDismissRequest = { inscribeTargetPillarId = null },
            title = { Text("INSCRIBE RECORD", color = CathedralGold, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Inscribe a record directly into this pillar's archive board:", color = Parchment, fontSize = 13.sp, fontFamily = FontFamily.Serif)
                    OutlinedTextField(
                        value = inscribeText,
                        onValueChange = { inscribeText = it },
                        placeholder = { Text("Record body...", color = Parchment.copy(alpha = 0.35f)) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 100.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CathedralGold,
                            unfocusedBorderColor = CathedralGold.copy(alpha = 0.3f),
                            focusedTextColor = Parchment,
                            unfocusedTextColor = Parchment
                        ),
                        textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Serif, fontSize = 14.sp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (inscribeText.isNotBlank()) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.inscribeRecord(pillarId, inscribeText)
                            inscribeText = ""
                            inscribeTargetPillarId = null
                        }
                    },
                    enabled = inscribeText.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = CathedralGold, contentColor = MonasteryBlack)
                ) {
                    Text("SEAL RECORD", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { inscribeTargetPillarId = null }) {
                    Text("CANCEL", color = CathedralGold)
                }
            },
            containerColor = MonasteryBlack
        )
    }
}

@Composable
fun HorariumPillarVessel(
    pillar: Pillar,
    isActive: Boolean,
    isAmplified: Boolean,
    isSealed: Boolean,
    isWindowClosed: Boolean,
    currentTime: LocalTime,
    intention: WeeklyIntention,
    viewModel: CodexViewModel,
    onCommenceFocus: () -> Unit,
    onInscribeRecord: () -> Unit,
    onAdvanceBookmark: (Int) -> Unit,
    onSetBookmarkPage: (Int) -> Unit,
    onConsecrateVolume: () -> Unit
) {
    var expanded by remember { mutableStateOf(isActive) }
    val timeRange = pillar.parseTimeRange()
    val remainingMinutes = if (isActive && timeRange != null) {
        java.time.Duration.between(currentTime, timeRange.second).toMinutes().coerceAtLeast(0)
    } else 0

    val borderColor = when {
        isActive -> CathedralGold
        isSealed -> CathedralGold.copy(alpha = 0.7f)
        isAmplified -> CathedralGold.copy(alpha = 0.5f)
        else -> Bronze.copy(alpha = 0.35f)
    }

    val containerColor = if (isActive) ObsidianCard else MonasteryBlack

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(width = if (isActive) 1.5.dp else 1.dp, color = borderColor, shape = RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .clickable { expanded = !expanded }
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = pillar.timeRange,
                            style = MaterialTheme.typography.labelMedium,
                            color = CathedralGold,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )

                        if (isActive) {
                            Surface(
                                color = CathedralGold.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = "$remainingMinutes M REMAINING",
                                    color = CathedralGold,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        } else if (isSealed) {
                            Surface(
                                color = CathedralGold.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = "SEALED",
                                    color = CathedralGold,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        } else if (isWindowClosed) {
                            Surface(
                                color = Bronze.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = "WINDOW CLOSED",
                                    color = Bronze,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        if (isAmplified) {
                            Surface(
                                color = ChampagneGold.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = "AMPLIFIED",
                                    color = ChampagneGold,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = pillar.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = CathedralGold,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif
                    )
                }

                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = CathedralGold.copy(alpha = 0.7f),
                    modifier = Modifier.size(24.dp)
                )
            }

            // Live "Now" Meridian Line if active
            if (isActive) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = CathedralGold,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "NOW · ${currentTime.format(DateTimeFormatter.ofPattern("HH:mm"))}",
                            color = MonasteryBlack,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    HorizontalDivider(color = CathedralGold, thickness = 1.5.dp, modifier = Modifier.weight(1f))
                }
            }

            // Alarms & Tasks
            if (expanded || isActive) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    pillar.alarms.forEach { alarm ->
                        AlarmDetail(alarm = alarm, viewModel = viewModel)
                    }

                    // Special Bookmark Preview for Archive Pillar
                    if (pillar.id.equals("archive", ignoreCase = true) && intention.hasActiveBook) {
                        Spacer(modifier = Modifier.height(4.dp))
                        ActiveCodexBookmarkCard(
                            intention = intention,
                            onAdvanceBookmark = onAdvanceBookmark,
                            onSetPage = onSetBookmarkPage,
                            onConsecrateVolume = onConsecrateVolume,
                            onInscribeLesson = onInscribeRecord
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    HorizontalDivider(color = CathedralGold.copy(alpha = 0.2f), thickness = 0.5.dp)
                    Spacer(modifier = Modifier.height(6.dp))

                    // Zero-Dead-End Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = onInscribeRecord,
                            modifier = Modifier.weight(1f).height(42.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CathedralGold),
                            border = androidx.compose.foundation.BorderStroke(1.dp, CathedralGold.copy(alpha = 0.4f)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("INSCRIBE RECORD", fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                        }

                        Button(
                            onClick = onCommenceFocus,
                            modifier = Modifier.weight(1f).height(42.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CathedralGold, contentColor = MonasteryBlack),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Timer, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("COMMENCE FOCUS", fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AlarmDetail(
    alarm: Alarm,
    viewModel: CodexViewModel
) {
    val haptic = LocalHapticFeedback.current
    val status = viewModel.getAlarmStatus(alarm)
    val isCompleted = status == PillarStatus.COMPLETE
    val isSkipped = status == PillarStatus.SKIPPED

    val statusColor = when (status) {
        PillarStatus.COMPLETE -> RitualSuccess
        PillarStatus.SKIPPED -> Color.Gray.copy(alpha = 0.6f)
        PillarStatus.MISSED -> RitualMiss
        PillarStatus.ACTIVE -> CathedralGold
        PillarStatus.PENDING -> Parchment.copy(alpha = 0.8f)
        else -> Parchment.copy(alpha = 0.8f)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (isSkipped) 0.5f else 1f)
            .background(MonasteryBlack.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .background(statusColor, RoundedCornerShape(4.dp))
            )
            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${alarm.time} — ${alarm.name}${if (isSkipped) " (SKIPPED)" else ""}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = statusColor,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!isCompleted) {
                    TextButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.toggleSkip(alarm.id)
                        },
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Text(
                            text = if (isSkipped) "RESTORE" else "SKIP",
                            fontSize = 11.sp,
                            color = CathedralGold.copy(alpha = 0.7f)
                        )
                    }
                }

                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        if (!isSkipped) viewModel.toggleAlarm(alarm.id) else viewModel.toggleSkip(alarm.id)
                    },
                    modifier = Modifier
                        .size(34.dp)
                        .semantics {
                            stateDescription = if (isCompleted) "Completed" else if (isSkipped) "Skipped" else "Pending"
                        }
                ) {
                    Icon(
                        imageVector = if (isCompleted)
                            Icons.Filled.CheckCircle
                        else
                            Icons.Outlined.RadioButtonUnchecked,
                        contentDescription = if (isCompleted) "Mark incomplete" else "Mark complete",
                        tint = if (isCompleted) RitualSuccess else CathedralGold.copy(alpha = 0.5f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(2.dp))
        alarm.tasks.forEach { task ->
            Text(
                text = "• $task",
                style = MaterialTheme.typography.bodyMedium,
                color = if (isCompleted || isSkipped) Parchment.copy(alpha = 0.4f) else Parchment.copy(alpha = 0.9f),
                modifier = Modifier.padding(start = 19.dp, top = 2.dp),
                fontFamily = FontFamily.Serif,
                lineHeight = 20.sp
            )
        }
    }
}
