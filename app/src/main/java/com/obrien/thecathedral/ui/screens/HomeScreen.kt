package com.obrien.thecathedral.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obrien.core.focus.FocusSessionSeed
import com.obrien.core.focus.PillarProgressEngine
import com.obrien.core.model.CathedralEntry
import com.obrien.core.model.Pillar
import com.obrien.core.model.WeeklyIntention
import com.obrien.core.ui.components.SunflowerParticle
import com.obrien.thecathedral.data.ScheduleData
import com.obrien.thecathedral.data.ScheduleShaper
import com.obrien.thecathedral.domain.usecase.DailyScore
import com.obrien.thecathedral.model.DailyCounsel
import com.obrien.thecathedral.model.DailyCounselData
import com.obrien.thecathedral.ui.components.FidelityHeatmap
import com.obrien.thecathedral.ui.components.GoldDustPillarContainer
import com.obrien.thecathedral.ui.theme.AmbientDust
import com.obrien.thecathedral.ui.theme.Bronze
import com.obrien.thecathedral.ui.theme.CathedralGold
import com.obrien.thecathedral.ui.theme.ChampagneGold
import com.obrien.thecathedral.ui.theme.MonasteryBlack
import com.obrien.thecathedral.ui.theme.ObsidianCard
import com.obrien.thecathedral.ui.theme.Parchment
import com.obrien.thecathedral.ui.theme.TheCathedralTheme
import com.obrien.thecathedral.ui.theme.glassCard
import com.obrien.thecathedral.viewmodel.HomeUiState
import com.obrien.thecathedral.viewmodel.HomeViewModel

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel,
    onViewFullSchedule: () -> Unit = {},
    onFocusMode: () -> Unit = {},
    onJournal: () -> Unit = {},
    onPhilosophy: () -> Unit = {},
    onSkillTree: () -> Unit = {},
    onWeeklyReview: () -> Unit = {},
    onWeeklyIntention: () -> Unit = {},
    onSettings: () -> Unit = {},
    onStartFocus: (FocusSessionSeed) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    var showResetConfirm by remember { mutableStateOf(false) }
    var showWeeklyRuleSheet by remember { mutableStateOf(false) }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("PURGE ALL PROGRESS?", color = CathedralGold) },
            text = { Text("This will clear today's rituals and reading progress. The historical record remains untouched.", color = Color.White) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.clearAllProgress()
                    showResetConfirm = false
                }) { Text("PURGE", color = Color.Red) }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("CANCEL", color = CathedralGold) }
            },
            containerColor = MonasteryBlack
        )
    }

    if (showWeeklyRuleSheet) {
        com.obrien.thecathedral.ui.components.WeeklyRuleSheet(
            initialIntention = uiState.weeklyIntention,
            onDismiss = { showWeeklyRuleSheet = false },
            onSealRule = { intention ->
                viewModel.saveWeeklyIntention(intention)
                showWeeklyRuleSheet = false
            }
        )
    }

    HomeScreenContent(
        modifier = modifier,
        uiState = uiState,
        onViewFullSchedule = onViewFullSchedule,
        onFocusMode = onFocusMode,
        onJournal = onJournal,
        onPhilosophy = onPhilosophy,
        onSkillTree = onSkillTree,
        onWeeklyReview = onWeeklyReview,
        onWeeklyIntention = { showWeeklyRuleSheet = true },
        onSettings = onSettings,
        onDismissAccountability = { viewModel.acknowledgeAccountability() },
        onResetDay = { showResetConfirm = true },
        onStartFocus = onStartFocus,
        onAdvanceBookmark = { viewModel.advanceBookmark(it) },
        onSetBookmarkPage = { viewModel.setBookmarkPage(it) },
        onConsecrateVolume = { viewModel.consecrateVolume() }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreenContent(
    modifier: Modifier = Modifier,
    uiState: HomeUiState,
    onViewFullSchedule: () -> Unit = {},
    onFocusMode: () -> Unit = {},
    onJournal: () -> Unit = {},
    onPhilosophy: () -> Unit = {},
    onSkillTree: () -> Unit = {},
    onWeeklyReview: () -> Unit = {},
    onWeeklyIntention: () -> Unit = {},
    onSettings: () -> Unit = {},
    onDismissAccountability: () -> Unit = {},
    onResetDay: () -> Unit = {},
    onStartFocus: (FocusSessionSeed) -> Unit = {},
    onAdvanceBookmark: (Int) -> Unit = {},
    onSetBookmarkPage: (Int) -> Unit = {},
    onConsecrateVolume: () -> Unit = {}
) {
    if (uiState.showAccountabilityDialog) {
        AlertDialog(
            onDismissRequest = onDismissAccountability,
            title = {
                Text(
                    "THE BROKEN CONTRACT",
                    style = MaterialTheme.typography.titleMedium,
                    color = CathedralGold
                )
            },
            text = {
                Column {
                    Text(
                        text = "Two days have passed without discipline. The walls of your Cathedral are weakening.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = """"${ScheduleData.PURPOSE_STATEMENT}"""",
                        style = MaterialTheme.typography.bodySmall,
                        color = CathedralGold.copy(alpha = 0.7f),
                        fontStyle = FontStyle.Italic
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Are you still committed to the path?",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = onDismissAccountability) {
                    Text("I AM COMMITTED", color = CathedralGold)
                }
            },
            containerColor = MonasteryBlack
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MonasteryBlack,
        topBar = {
            TopAppBar(
                title = {},
                actions = {
                    IconButton(onClick = onSettings) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = CathedralGold.copy(alpha = 0.6f)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            AmbientDust()

            SunflowerParticle(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 12.dp),
                size = 18f,
                color = CathedralGold,
                drift = true
            )

            LazyColumn(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                item { PurposeSection() }

                item {
                    WeekRuleCard(
                        hasWeekRule = uiState.hasWeekRule,
                        intention = uiState.weeklyIntention,
                        onClick = onWeeklyIntention
                    )
                }

                if (uiState.weeklyIntention.hasActiveBook) {
                    item {
                        com.obrien.thecathedral.ui.components.ActiveCodexBookmarkCard(
                            intention = uiState.weeklyIntention,
                            onAdvanceBookmark = onAdvanceBookmark,
                            onSetPage = onSetBookmarkPage,
                            onConsecrateVolume = onConsecrateVolume,
                            onInscribeLesson = onPhilosophy
                        )
                    }
                }

                item { DailyCounselCard(counsel = uiState.todayCounsel) }

                item {
                    FidelityHeatmap(
                        completionHistory = uiState.completionHistory,
                        totalRituals = uiState.score.totalCount.coerceAtLeast(1),
                        modifier = Modifier.fillMaxWidth(),
                        weeksToShow = 8
                    )
                }

                item {
                    val isSunday = java.time.LocalDate.now().dayOfWeek == java.time.DayOfWeek.SUNDAY
                    if (isSunday) {
                        Button(
                            onClick = onWeeklyReview,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CathedralGold,
                                contentColor = MonasteryBlack
                            )
                        ) {
                            Icon(Icons.Default.AutoStories, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("COMMENCE WEEKLY REVIEW", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        }
                    }
                }

                item {
                    val pillar = uiState.activePillar
                    if (pillar != null) {
                        ActivePillarSection(
                            pillar = pillar,
                            isActive = true,
                            tasks = uiState.activePillarTasks,
                            completedAlarms = uiState.completedAlarms,
                            morningPrompt = uiState.todayCounsel.morningPrompt,
                            eveningPrompt = uiState.todayCounsel.eveningPrompt,
                            onStartFocus = onStartFocus
                        )
                    } else {
                        uiState.nextPillar?.let {
                            ActivePillarSection(
                                pillar = it,
                                isActive = false,
                                tasks = emptyList(),
                                completedAlarms = uiState.completedAlarms,
                                morningPrompt = uiState.todayCounsel.morningPrompt,
                                eveningPrompt = uiState.todayCounsel.eveningPrompt,
                                onStartFocus = onStartFocus
                            )
                        } ?: RestSection()
                    }
                }

                item {
                    ProgressSection(
                        completed = uiState.score.completedCount,
                        total = uiState.score.totalCount
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuickActionButton(
                            icon = Icons.Default.Timer,
                            label = "FOCUS",
                            onClick = onFocusMode,
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionButton(
                            icon = Icons.Default.Edit,
                            label = "JOURNAL",
                            onClick = onJournal,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuickActionButton(
                            icon = Icons.AutoMirrored.Filled.MenuBook,
                            label = "SCHEDULE",
                            onClick = onViewFullSchedule,
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionButton(
                            icon = Icons.Default.AutoStories,
                            label = "PHILOSOPHY",
                            onClick = onPhilosophy,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    QuickActionButton(
                        icon = Icons.Default.AccountTree,
                        label = "PILLARS",
                        onClick = onSkillTree,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    TextButton(
                        onClick = onResetDay,
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Text(
                            "Reset Day",
                            color = CathedralGold.copy(alpha = 0.5f),
                            fontSize = 12.sp,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun QuickActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(64.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = CathedralGold
        ),
        border = ButtonDefaults.outlinedButtonBorder.copy(
            brush = androidx.compose.ui.graphics.SolidColor(CathedralGold.copy(alpha = 0.3f))
        )
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = CathedralGold,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }
    }
}

@Composable
fun PurposeSection() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "THE PURPOSE",
            style = MaterialTheme.typography.labelMedium,
            color = CathedralGold,
            letterSpacing = 3.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = ScheduleData.PURPOSE_STATEMENT,
            style = MaterialTheme.typography.bodyLarge,
            color = Parchment,
            textAlign = TextAlign.Center,
            fontFamily = FontFamily.Serif,
            lineHeight = 28.sp
        )
        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider(color = CathedralGold.copy(alpha = 0.3f), thickness = 1.dp)
    }
}

@Composable
fun ActivePillarSection(
    pillar: Pillar,
    isActive: Boolean,
    tasks: List<CathedralEntry> = emptyList(),
    completedAlarms: Set<String> = emptySet(),
    morningPrompt: String? = null,
    eveningPrompt: String? = null,
    onStartFocus: (FocusSessionSeed) -> Unit = {}
) {
    val progressState = remember(pillar, completedAlarms) { 
        PillarProgressEngine.calculateProgress(pillar, completedAlarms = completedAlarms) 
    }
    val hasUrgentTasks = progressState.fillFraction >= 0.90f && tasks.any { it.body.isNotBlank() }

    GoldDustPillarContainer(
        progressState = progressState,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (isActive) "CURRENT PILLAR" else "UPCOMING PILLAR",
                style = MaterialTheme.typography.labelSmall,
                color = if (hasUrgentTasks) Color(0xFFFFD54F) else CathedralGold
            )
            Text(
                text = pillar.name,
                style = MaterialTheme.typography.headlineSmall,
                color = CathedralGold,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = pillar.timeRange,
                style = MaterialTheme.typography.titleMedium,
                color = CathedralGold,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )

            if (tasks.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = CathedralGold.copy(alpha = 0.2f), thickness = 0.5.dp)
                Spacer(modifier = Modifier.height(12.dp))
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tasks.forEach { task ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MonasteryBlack.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = task.body,
                                style = MaterialTheme.typography.bodySmall,
                                color = Parchment,
                                modifier = Modifier.weight(1f),
                                maxLines = 2
                            )
                            val duration = task.durationMinutes ?: 25
                            OutlinedButton(
                                onClick = {
                                    onStartFocus(
                                        FocusSessionSeed(
                                            entryId = task.id,
                                            taskTitle = task.body,
                                            pillarId = pillar.id,
                                            durationMinutes = duration,
                                            autoStart = true
                                        )
                                    )
                                },
                                modifier = Modifier.height(32.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = CathedralGold),
                                border = androidx.compose.foundation.BorderStroke(1.dp, CathedralGold.copy(alpha = 0.5f))
                            ) {
                                Text("▶ ${duration}m", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            val prompt = if (pillar.id == "awakening") morningPrompt else if (pillar.id == "sanctuary") eveningPrompt else null
            if (prompt != null) {
                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = CathedralGold.copy(alpha = 0.2f), thickness = 0.5.dp)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "CONTEMPLATION",
                    style = MaterialTheme.typography.labelSmall,
                    color = CathedralGold.copy(alpha = 0.85f),
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = prompt,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Parchment,
                    textAlign = TextAlign.Center,
                    fontStyle = FontStyle.Italic,
                    fontFamily = FontFamily.Serif
                )
            }
        }
    }
}

@Composable
fun NextPillarSection(pillar: Pillar) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .glassCard()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "NEXT PILLAR",
                style = MaterialTheme.typography.labelSmall,
                color = CathedralGold.copy(alpha = 0.85f)
            )
            Text(
                text = pillar.name,
                style = MaterialTheme.typography.headlineSmall,
                color = CathedralGold,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = pillar.timeRange,
                style = MaterialTheme.typography.titleMedium,
                color = Parchment,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Composable
fun RestSection() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .glassCard()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "THE SANCTUARY",
                style = MaterialTheme.typography.labelSmall,
                color = CathedralGold.copy(alpha = 0.85f)
            )
            Text(
                text = "Rest. The day is done.",
                style = MaterialTheme.typography.headlineSmall,
                color = CathedralGold,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = ScheduleData.MANTRA,
                style = MaterialTheme.typography.bodyMedium,
                color = Parchment,
                textAlign = TextAlign.Center,
                fontFamily = FontFamily.Serif
            )
        }
    }
}

@Composable
fun ProgressSection(completed: Int, total: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "DAILY SCORE: $completed OF $total",
            style = MaterialTheme.typography.labelMedium,
            color = CathedralGold
        )
        Spacer(modifier = Modifier.height(12.dp))
        LinearProgressIndicator(
            progress = { if (total > 0) completed.toFloat() / total else 0f },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp),
            color = CathedralGold,
            trackColor = CathedralGold.copy(alpha = 0.1f)
        )
    }
}

@Composable
fun DailyCounselCard(counsel: DailyCounsel) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .glassCard()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "DAILY COUNSEL — ${counsel.theme.uppercase()}",
                style = MaterialTheme.typography.labelSmall,
                color = CathedralGold.copy(alpha = 0.6f),
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = """"${counsel.quote}"""",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.9f),
                textAlign = TextAlign.Center,
                fontFamily = FontFamily.Serif,
                fontStyle = FontStyle.Italic,
                lineHeight = 24.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "— ${counsel.author}, ${counsel.source}",
                style = MaterialTheme.typography.labelSmall,
                color = CathedralGold.copy(alpha = 0.5f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun WeekRuleCard(
    hasWeekRule: Boolean,
    intention: WeeklyIntention,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    var isExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = spring(dampingRatio = 0.6f))
            .border(
                width = 1.dp,
                color = if (hasWeekRule) CathedralGold.copy(alpha = 0.65f) else Bronze.copy(alpha = 0.45f),
                shape = shape
            )
            .background(ObsidianCard, shape)
            .clickable(onClick = { isExpanded = !isExpanded })
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (hasWeekRule) "THIS WEEK'S RULE" else "THE WEEK AWAITS ITS RULE",
                color = CathedralGold,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp,
                style = MaterialTheme.typography.labelSmall
            )
            if (hasWeekRule) {
                Text(
                    text = "4 days remaining",
                    color = ChampagneGold.copy(alpha = 0.7f),
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        if (!hasWeekRule) {
            Text(
                text = "One binding law to govern your six pillars this week.",
                color = Parchment.copy(alpha = 0.75f),
                style = MaterialTheme.typography.bodyMedium,
                lineHeight = 20.sp,
                fontFamily = FontFamily.Serif
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onClick,
                colors = ButtonDefaults.buttonColors(containerColor = CathedralGold, contentColor = MonasteryBlack),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("+ Inscribe This Week's Rule", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            }
        } else {
            Text(
                text = intention.displayRuleLine,
                color = Parchment,
                style = MaterialTheme.typography.bodyMedium,
                fontFamily = FontFamily.Serif,
                lineHeight = 22.sp
            )
            if (isExpanded) {
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = CathedralGold.copy(alpha = 0.2f))
                Spacer(modifier = Modifier.height(8.dp))

                val vows = intention.pillarVows()
                if (vows.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        vows.forEach { (pillarName, vow) ->
                            Row {
                                Text(
                                    text = "$pillarName · ",
                                    color = CathedralGold,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = vow,
                                    color = Parchment.copy(alpha = 0.9f),
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily.Serif
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                val amplifiedNames = intention.amplifiedPillarIds.mapNotNull { id ->
                    ScheduleData.pillars.find { it.id.equals(id, ignoreCase = true) }?.name
                }
                if (amplifiedNames.isNotEmpty()) {
                    Text(
                        text = "Amplified Pillars: ${amplifiedNames.joinToString(", ")}",
                        color = CathedralGold.copy(alpha = 0.8f),
                        style = MaterialTheme.typography.labelSmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                TextButton(onClick = onClick) {
                    Text("Revise Rule →", color = CathedralGold, fontSize = 12.sp)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    TheCathedralTheme(darkTheme = true) {
        HomeScreenContent(
            uiState = HomeUiState(
                activePillar = ScheduleData.pillars.first(),
                score = DailyScore(3, 15, 0.2f)
            )
        )
    }
}
