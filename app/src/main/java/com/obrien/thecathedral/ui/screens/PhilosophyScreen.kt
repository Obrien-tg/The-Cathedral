package com.obrien.thecathedral.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obrien.core.focus.FocusSessionSeed
import com.obrien.core.model.CathedralEntry
import com.obrien.thecathedral.data.ScheduleData
import com.obrien.thecathedral.model.PrimarySource
import com.obrien.thecathedral.model.PrimarySources
import com.obrien.thecathedral.ui.theme.*
import com.obrien.thecathedral.viewmodel.PhilosophyViewModel
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhilosophyScreen(
    viewModel: PhilosophyViewModel,
    onBack: () -> Unit = {},
    onWeeklyReview: () -> Unit = {},
    onStartFocus: (FocusSessionSeed) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val activeIndex = uiState.activeSourceIndex
    val activePage = uiState.activeSourcePage
    val weeklyIntention = uiState.weeklyIntention

    val activeSource = PrimarySources.curriculum.getOrNull(activeIndex)
        ?: PrimarySources.curriculum.first()

    var pageInput by remember(activePage) {
        mutableStateOf(if (activePage > 0) activePage.toString() else "")
    }

    val isPageValid = pageInput.toIntOrNull()?.let { it in 0..activeSource.totalPages } ?: false
    val showError = pageInput.isNotBlank() && !isPageValid

    var inscriptionText by remember { mutableStateOf("") }
    var inscriptionTitle by remember { mutableStateOf("") }
    var targetPillar by remember { mutableStateOf("sanctuary") }
    var isContemplationExpanded by remember { mutableStateOf(false) }

    var selectedEntryForEdit by remember { mutableStateOf<CathedralEntry?>(null) }
    var entryToDelete by remember { mutableStateOf<CathedralEntry?>(null) }

    val captureFocusRequester = remember { FocusRequester() }
    val haptic = LocalHapticFeedback.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "THE SANCTUARY",
                        style = MaterialTheme.typography.titleMedium,
                        letterSpacing = 3.sp,
                        color = CathedralGold,
                        fontWeight = FontWeight.Bold
                    )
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
        Box(modifier = Modifier.fillMaxSize()) {
            AmbientDust()

            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // 1. PURPOSE ALTAR (TOP ANCHOR CARD)
                PurposeAltarCard()

                if (weeklyIntention.hasActiveBook) {
                    com.obrien.thecathedral.ui.components.ActiveCodexBookmarkCard(
                        intention = weeklyIntention,
                        onAdvanceBookmark = { viewModel.advanceBookmark(it) },
                        onSetPage = { viewModel.setBookmarkPage(it) },
                        onConsecrateVolume = { viewModel.consecrateVolume() },
                        onInscribeLesson = {
                            targetPillar = "archive"
                            captureFocusRequester.requestFocus()
                        }
                    )
                }

                // 2. CONTEMPLATION & DIRECT ACTION BRIDGES
                ContemplationCard(
                    weeklyTheme = weeklyIntention.sophiaTheme.ifBlank { weeklyIntention.weeklyAim },
                    isExpanded = isContemplationExpanded,
                    onToggleExpand = { isContemplationExpanded = !isContemplationExpanded },
                    onInscribeReflection = {
                        targetPillar = "sanctuary"
                        captureFocusRequester.requestFocus()
                    },
                    onCommenceStillness = {
                        val stillnessTitle = if (weeklyIntention.sophiaTheme.isNotBlank()) {
                            "Sanctuary Stillness — ${weeklyIntention.sophiaTheme}"
                        } else {
                            "Sanctuary Stillness & Contemplation"
                        }
                        onStartFocus(
                            FocusSessionSeed(
                                entryId = null,
                                pillarId = "sanctuary",
                                taskTitle = stillnessTitle,
                                durationMinutes = 20,
                                autoStart = true
                            )
                        )
                    }
                )

                // 3. LIVING PRIMARY SOURCE & CANON (KEEP-STYLE INSCRIPTION)
                LivingSourceCard(
                    activeSource = activeSource,
                    activePage = activePage,
                    pageInput = pageInput,
                    isPageValid = isPageValid,
                    showError = showError,
                    weeklyBook = weeklyIntention.historiaBook,
                    weeklyResearch = weeklyIntention.historiaResearch,
                    inscriptionText = inscriptionText,
                    targetPillar = targetPillar,
                    focusRequester = captureFocusRequester,
                    onPageInputChange = { pageInput = it },
                    onPageUpdate = { page -> viewModel.setActiveSourcePage(page) },
                    onInscriptionChange = { inscriptionText = it },
                    onTargetPillarChange = { targetPillar = it },
                    onSealInscription = { text, pillar ->
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        viewModel.inscribePassage(text, pillar, inscriptionTitle.ifBlank { null })
                        inscriptionText = ""
                        inscriptionTitle = ""
                    }
                )

                // 4. RECENT SANCTUARY & ARCHIVE INSCRIPTIONS (KEEP-LIKE CARDS)
                SanctuaryInscriptionsSection(
                    entries = uiState.sanctuaryEntries,
                    onEntryClick = { selectedEntryForEdit = it },
                    onTogglePin = { entryId, isPinned -> viewModel.togglePin(entryId, isPinned) },
                    onDelete = { entryToDelete = it }
                )

                // 5. EMERGENCY PROTOCOLS
                EmergencyProtocolsCard(onWeeklyReview = onWeeklyReview)

                // 6. THE TABLE OF PIONEERS & ROTATING CURRICULUM
                PioneersTableCard(
                    curriculum = PrimarySources.curriculum,
                    activeIndex = activeIndex,
                    onSelectSource = { viewModel.setActiveSource(it) }
                )

                RotatingCurriculumCard()
            }
        }
    }

    // Edit Inscription Dialog
    selectedEntryForEdit?.let { entry ->
        EditInscriptionDialog(
            entry = entry,
            onDismiss = { selectedEntryForEdit = null },
            onSave = { newBody, newTitle ->
                viewModel.updateEntry(entry, newBody, newTitle)
                selectedEntryForEdit = null
            },
            onTogglePin = {
                viewModel.togglePin(entry.id, entry.isPinned)
                selectedEntryForEdit = null
            },
            onArchive = {
                viewModel.archiveEntry(entry.id)
                selectedEntryForEdit = null
            },
            onDelete = {
                entryToDelete = entry
                selectedEntryForEdit = null
            }
        )
    }

    // Delete Confirmation Dialog
    entryToDelete?.let { entry ->
        AlertDialog(
            onDismissRequest = { entryToDelete = null },
            title = { Text("PURGE INSCRIPTION?", color = CathedralGold) },
            text = { Text("This will permanently remove this record from the Sanctuary and Pillars Archive.", color = Parchment) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteEntry(entry)
                    entryToDelete = null
                }) {
                    Text("PURGE", color = Color.Red, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { entryToDelete = null }) {
                    Text("CANCEL", color = CathedralGold)
                }
            },
            containerColor = MonasteryBlack
        )
    }
}

@Composable
private fun PurposeAltarCard() {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(width = 1.dp, color = CathedralGold.copy(alpha = 0.65f), shape = shape)
            .background(ObsidianCard, shape)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "THE PURPOSE",
            style = MaterialTheme.typography.labelMedium,
            color = CathedralGold,
            letterSpacing = 3.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = """"${ScheduleData.PURPOSE_STATEMENT}"""",
            style = MaterialTheme.typography.bodyLarge,
            color = Parchment,
            textAlign = TextAlign.Center,
            fontFamily = FontFamily.Serif,
            lineHeight = 26.sp
        )
    }
}

@Composable
private fun ContemplationCard(
    weeklyTheme: String,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onInscribeReflection: () -> Unit,
    onCommenceStillness: () -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = spring(dampingRatio = 0.8f))
            .border(width = 1.dp, color = CathedralGold.copy(alpha = 0.45f), shape = shape)
            .background(ObsidianCard, shape)
            .clickable(onClick = onToggleExpand)
            .padding(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "GUIDED CONTEMPLATION",
                style = MaterialTheme.typography.labelSmall,
                color = CathedralGold,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
            Text(
                text = if (isExpanded) "LESS ▲" else "MORE ▼",
                color = CathedralGold.copy(alpha = 0.6f),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = if (weeklyTheme.isNotBlank()) """"${weeklyTheme}"""" else """"Stillness is not withdrawal from duty. It is the clarity to perform it."— Marcus Aurelius""",
            style = MaterialTheme.typography.bodyMedium,
            color = Parchment,
            fontFamily = FontFamily.Serif,
            fontStyle = FontStyle.Italic,
            lineHeight = 22.sp
        )

        if (isExpanded) {
            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = CathedralGold.copy(alpha = 0.2f))
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onInscribeReflection,
                    modifier = Modifier.weight(1f).height(42.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CathedralGold),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CathedralGold.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("INSCRIBE REFLECTION", fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                }

                Button(
                    onClick = onCommenceStillness,
                    modifier = Modifier.weight(1f).height(42.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CathedralGold, contentColor = MonasteryBlack),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.SelfImprovement, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("COMMENCE STILLNESS", fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                }
            }
        }
    }
}

@Composable
private fun LivingSourceCard(
    activeSource: PrimarySource,
    activePage: Int,
    pageInput: String,
    isPageValid: Boolean,
    showError: Boolean,
    weeklyBook: String,
    weeklyResearch: String,
    inscriptionText: String,
    targetPillar: String,
    focusRequester: FocusRequester?,
    onPageInputChange: (String) -> Unit,
    onPageUpdate: (Int) -> Unit,
    onInscriptionChange: (String) -> Unit,
    onTargetPillarChange: (String) -> Unit,
    onSealInscription: (String, String) -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(width = 1.dp, color = Bronze.copy(alpha = 0.4f), shape = shape)
            .background(ObsidianCard, shape)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "LIVING PRIMARY SOURCE & CANON",
            style = MaterialTheme.typography.labelSmall,
            color = CathedralGold,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp
        )

        if (weeklyBook.isNotBlank() || weeklyResearch.isNotBlank()) {
            Surface(
                color = CathedralGold.copy(alpha = 0.12f),
                shape = RoundedCornerShape(8.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, CathedralGold.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                    Text(
                        text = "THIS WEEK'S CANON:",
                        color = CathedralGold,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    if (weeklyBook.isNotBlank()) {
                        Text(text = "Book: $weeklyBook", color = ChampagneGold, fontSize = 12.sp, fontFamily = FontFamily.Serif)
                    }
                    if (weeklyResearch.isNotBlank()) {
                        Text(text = "Research: $weeklyResearch", color = ChampagneGold, fontSize = 12.sp, fontFamily = FontFamily.Serif)
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = activeSource.book,
                    style = MaterialTheme.typography.titleMedium,
                    color = CathedralGold,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif
                )
                Text(
                    text = "by ${activeSource.pioneer}  •  ${activeSource.field}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Parchment.copy(alpha = 0.6f)
                )
            }
        }

        val progress = if (activeSource.totalPages > 0) activePage.toFloat() / activeSource.totalPages else 0f
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp),
            color = CathedralGold,
            trackColor = CathedralGold.copy(alpha = 0.15f)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$activePage / ${activeSource.totalPages} pages",
                style = MaterialTheme.typography.labelSmall,
                color = Parchment.copy(alpha = 0.6f)
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = pageInput,
                    onValueChange = { onPageInputChange(it.filter { c -> c.isDigit() }) },
                    placeholder = { Text("Page", color = CathedralGold.copy(alpha = 0.4f), fontSize = 11.sp) },
                    isError = showError,
                    modifier = Modifier.width(76.dp).height(40.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CathedralGold,
                        unfocusedBorderColor = CathedralGold.copy(alpha = 0.3f),
                        focusedTextColor = Parchment,
                        unfocusedTextColor = Parchment
                    ),
                    singleLine = true,
                    textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
                )
                Button(
                    onClick = {
                        pageInput.toIntOrNull()?.let { page ->
                            if (page in 0..activeSource.totalPages) {
                                onPageUpdate(page)
                            }
                        }
                    },
                    enabled = isPageValid,
                    colors = ButtonDefaults.buttonColors(containerColor = CathedralGold, contentColor = MonasteryBlack),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                    modifier = Modifier.height(40.dp)
                ) {
                    Text("SET", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
        }

        HorizontalDivider(color = CathedralGold.copy(alpha = 0.2f), thickness = 0.5.dp)

        // Keep-style Quick Capture Bar
        Text(
            text = "INSCRIBE PASSAGE / LESSON",
            style = MaterialTheme.typography.labelSmall,
            color = CathedralGold.copy(alpha = 0.8f),
            letterSpacing = 1.2.sp
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            val modifierWithFocus = if (focusRequester != null) Modifier.fillMaxWidth().focusRequester(focusRequester) else Modifier.fillMaxWidth()
            OutlinedTextField(
                value = inscriptionText,
                onValueChange = onInscriptionChange,
                placeholder = {
                    Text(
                        "Inscribe a passage, principle, or page milestone...",
                        color = Parchment.copy(alpha = 0.35f),
                        fontSize = 13.sp
                    )
                },
                modifier = modifierWithFocus.heightIn(min = 72.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CathedralGold,
                    unfocusedBorderColor = CathedralGold.copy(alpha = 0.3f),
                    focusedTextColor = Parchment,
                    unfocusedTextColor = Parchment
                ),
                shape = RoundedCornerShape(10.dp),
                textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Serif, fontSize = 14.sp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("sanctuary" to "SANCTUARY", "archive" to "ARCHIVE")) { (id, label) ->
                        val selected = targetPillar == id
                        FilterChip(
                            selected = selected,
                            onClick = { onTargetPillarChange(id) },
                            label = { Text(label, fontSize = 10.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CathedralGold,
                                selectedLabelColor = MonasteryBlack,
                                containerColor = MonasteryBlack,
                                labelColor = Parchment
                            )
                        )
                    }
                }

                Button(
                    onClick = { onSealInscription(inscriptionText, targetPillar) },
                    enabled = inscriptionText.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = CathedralGold, contentColor = MonasteryBlack),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text("SEAL INSCRIPTION", fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.sp)
                }
            }
        }
    }
}

@Composable
private fun SanctuaryInscriptionsSection(
    entries: List<CathedralEntry>,
    onEntryClick: (CathedralEntry) -> Unit,
    onTogglePin: (String, Boolean) -> Unit,
    onDelete: (CathedralEntry) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "SANCTUARY & ARCHIVE INSCRIPTIONS",
            style = MaterialTheme.typography.labelSmall,
            color = CathedralGold,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp
        )

        if (entries.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ObsidianCard, RoundedCornerShape(12.dp))
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "THE SANCTUARY HAS NO INSCRIPTIONS YET.\nSEAL YOUR FIRST PASSAGE ABOVE.",
                    color = Parchment.copy(alpha = 0.4f),
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Serif,
                    fontStyle = FontStyle.Italic,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            entries.take(8).forEach { entry ->
                SanctuaryEntryCard(
                    entry = entry,
                    onClick = { onEntryClick(entry) },
                    onTogglePin = { onTogglePin(entry.id, entry.isPinned) },
                    onDelete = { onDelete(entry) }
                )
            }
        }
    }
}

@Composable
private fun SanctuaryEntryCard(
    entry: CathedralEntry,
    onClick: () -> Unit,
    onTogglePin: () -> Unit,
    onDelete: () -> Unit
) {
    val formattedTime = remember(entry.createdAt) {
        val instant = Instant.ofEpochMilli(entry.createdAt)
        val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy · HH:mm", Locale.getDefault())
        instant.atZone(ZoneId.systemDefault()).format(formatter)
    }

    val title = entry.title
    val pillarLabel = if (entry.pillarId.equals("archive", ignoreCase = true)) "HISTORIA" else "SOPHIA"
    val shape = RoundedCornerShape(12.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CathedralGold.copy(alpha = if (entry.isPinned) 0.6f else 0.25f), shape)
            .background(ObsidianCard, shape)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    color = CathedralGold.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = pillarLabel,
                        color = CathedralGold,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Text(
                    text = formattedTime,
                    fontSize = 11.sp,
                    color = CathedralGold.copy(alpha = 0.7f),
                    fontFamily = FontFamily.Monospace
                )
            }

            IconButton(onClick = onTogglePin, modifier = Modifier.size(24.dp)) {
                Icon(
                    imageVector = Icons.Default.PushPin,
                    contentDescription = "Pin",
                    tint = if (entry.isPinned) CathedralGold else Parchment.copy(alpha = 0.3f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        if (!title.isNullOrBlank()) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                color = ChampagneGold,
                fontSize = 14.sp
            )
        }

        Text(
            text = entry.body,
            color = Parchment,
            fontSize = 14.sp,
            fontFamily = FontFamily.Serif,
            lineHeight = 20.sp
        )
    }
}

@Composable
private fun EmergencyProtocolsCard(onWeeklyReview: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
        border = androidx.compose.foundation.BorderStroke(1.dp, CathedralGold.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "EMERGENCY PROTOCOLS",
                style = MaterialTheme.typography.labelSmall,
                color = CathedralGold,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )

            ProtocolItem(
                title = "The 2-Day Rule",
                description = "Miss one day: fine. Miss two days: you have broken the contract. Read your purpose aloud and take the smallest possible action to restart."
            )
            ProtocolItem(
                title = "The 5-Minute Rescue",
                description = "Feel resistance? Commit to just 5 minutes. After 5 minutes, you are free to stop. 90% of the time, you will not want to."
            )
            ProtocolItem(
                title = "The Weekly Review",
                description = "Every Sunday, ask: 'Am I closer to the complete man than I was 7 days ago?' Then adjust one thing."
            )

            OutlinedButton(
                onClick = onWeeklyReview,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = CathedralGold),
                border = androidx.compose.foundation.BorderStroke(1.dp, CathedralGold.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("COMMENCE WEEKLY REVIEW", fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            }
        }
    }
}

@Composable
private fun PioneersTableCard(
    curriculum: List<PrimarySource>,
    activeIndex: Int,
    onSelectSource: (Int) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
        border = androidx.compose.foundation.BorderStroke(1.dp, Bronze.copy(alpha = 0.35f)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "THE TABLE OF PIONEERS",
                style = MaterialTheme.typography.labelSmall,
                color = CathedralGold,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
                modifier = Modifier.padding(bottom = 10.dp)
            )

            curriculum.forEachIndexed { index, source ->
                val isActive = index == activeIndex
                SourceRow(
                    source = source,
                    isActive = isActive,
                    onSelect = { onSelectSource(index) }
                )
                if (index < curriculum.lastIndex) {
                    HorizontalDivider(
                        color = CathedralGold.copy(alpha = 0.1f),
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun RotatingCurriculumCard() {
    Card(
        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
        border = androidx.compose.foundation.BorderStroke(1.dp, Bronze.copy(alpha = 0.35f)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "THE ROTATING CURRICULUM",
                style = MaterialTheme.typography.labelSmall,
                color = CathedralGold,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
                modifier = Modifier.padding(bottom = 10.dp)
            )

            val days = listOf(
                "Monday" to "Natural Science — Feynman essays, 3Blue1Brown",
                "Tuesday" to "Literature — Shakespeare, Poetry",
                "Wednesday" to "Logic & Rhetoric — Aristotle, Clear thinking",
                "Thursday" to "Art & Music — Classical pieces, Visual beauty",
                "Friday" to "Theology & Mythology — Stories that shape souls",
                "Saturday" to "Freestyle — Follow the rabbit hole",
                "Sunday" to "Freestyle — Rest or deep dive"
            )
            days.forEach { (day, topic) ->
                Row(modifier = Modifier.padding(vertical = 4.dp)) {
                    Text(
                        text = day,
                        modifier = Modifier.width(80.dp),
                        color = CathedralGold.copy(alpha = 0.7f),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                    Text(
                        text = topic,
                        color = Parchment.copy(alpha = 0.75f),
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Serif
                    )
                }
            }
        }
    }
}

@Composable
private fun ProtocolItem(title: String, description: String) {
    Column {
        Text(
            text = title,
            color = CathedralGold,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            fontFamily = FontFamily.Serif
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = description,
            color = Parchment.copy(alpha = 0.7f),
            fontSize = 12.sp,
            lineHeight = 17.sp,
            fontFamily = FontFamily.Serif
        )
    }
}

@Composable
private fun SourceRow(
    source: PrimarySource,
    isActive: Boolean,
    onSelect: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() }
            .padding(vertical = 4.dp)
    ) {
        Icon(
            imageVector = if (isActive) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (isActive) RitualSuccess else CathedralGold.copy(alpha = 0.3f),
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = source.book,
                color = if (isActive) CathedralGold else Parchment.copy(alpha = 0.75f),
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                fontFamily = FontFamily.Serif,
                fontSize = 13.sp
            )
            Text(
                text = "${source.pioneer}  •  ${source.field}",
                color = Parchment.copy(alpha = 0.45f),
                fontSize = 11.sp
            )
        }
        if (isActive) {
            Text(
                text = "READING",
                color = RitualSuccess,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }
    }
}

@Composable
private fun EditInscriptionDialog(
    entry: CathedralEntry,
    onDismiss: () -> Unit,
    onSave: (String, String?) -> Unit,
    onTogglePin: () -> Unit,
    onArchive: () -> Unit,
    onDelete: () -> Unit
) {
    var bodyText by remember { mutableStateOf(entry.body) }
    var titleText by remember { mutableStateOf(entry.title ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "INSPECT INSCRIPTION",
                color = CathedralGold,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = titleText,
                    onValueChange = { titleText = it },
                    placeholder = { Text("Title / Passage Header (Optional)", color = Parchment.copy(alpha = 0.35f)) },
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
                    value = bodyText,
                    onValueChange = { bodyText = it },
                    placeholder = { Text("Inscription body...", color = Parchment.copy(alpha = 0.35f)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 100.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CathedralGold,
                        unfocusedBorderColor = CathedralGold.copy(alpha = 0.3f),
                        focusedTextColor = Parchment,
                        unfocusedTextColor = Parchment
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = onTogglePin) {
                        Icon(Icons.Default.PushPin, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (entry.isPinned) "UNPIN" else "PIN", color = CathedralGold, fontSize = 11.sp)
                    }

                    TextButton(onClick = onArchive) {
                        Icon(Icons.Default.Archive, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("ARCHIVE", color = Parchment.copy(alpha = 0.7f), fontSize = 11.sp)
                    }

                    TextButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("DELETE", color = Color.Red, fontSize = 11.sp)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(bodyText, titleText.ifBlank { null }) },
                enabled = bodyText.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = CathedralGold, contentColor = MonasteryBlack)
            ) {
                Text("SEAL CHANGES", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = Parchment.copy(alpha = 0.7f))
            }
        },
        containerColor = MonasteryBlack
    )
}


