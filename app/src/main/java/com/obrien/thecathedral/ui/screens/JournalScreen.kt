package com.obrien.thecathedral.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obrien.core.focus.FocusSessionSeed
import com.obrien.core.model.CathedralEntry
import com.obrien.core.model.ChecklistItem
import com.obrien.core.model.EntryType
import com.obrien.core.model.JournalEntry
import com.obrien.thecathedral.ui.components.QuickCaptureBar
import com.obrien.thecathedral.ui.components.QuickCaptureMode
import com.obrien.thecathedral.ui.components.QuickCaptureSheet
import com.obrien.thecathedral.ui.theme.*
import com.obrien.thecathedral.viewmodel.JournalViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JournalScreen(
    viewModel: JournalViewModel,
    onBack: () -> Unit = {},
    onStartFocus: (FocusSessionSeed) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val today = LocalDate.now()

    var activeCaptureMode by remember { mutableStateOf<QuickCaptureMode?>(null) }

    val pinnedEntries = uiState.pinnedEntries
    val regularEntries = uiState.cathedralEntries.filter { !it.isPinned }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "THE CODEX & ALTAR",
                        style = MaterialTheme.typography.titleMedium,
                        letterSpacing = 3.sp,
                        color = CathedralGold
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
        bottomBar = {
            QuickCaptureBar(
                onOpenCapture = { mode -> activeCaptureMode = mode },
                modifier = Modifier.navigationBarsPadding()
            )
        },
        containerColor = MonasteryBlack
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            LazyVerticalStaggeredGrid(
                columns = StaggeredGridCells.Fixed(2),
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalItemSpacing = 12.dp
            ) {
                item(span = StaggeredGridItemSpan.FullLine) {
                    Column(
                        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = today.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL)).uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = CathedralGold.copy(alpha = 0.7f),
                            letterSpacing = 1.2.sp
                        )
                    }
                }

                // Pinned Section ("Today's Altar")
                if (pinnedEntries.isNotEmpty()) {
                    item(span = StaggeredGridItemSpan.FullLine) {
                        Text(
                            text = "TODAY'S ALTAR (PINNED VOWS)",
                            style = MaterialTheme.typography.labelMedium,
                            color = CathedralGold,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp,
                            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                        )
                    }

                    items(pinnedEntries) { entry ->
                        CathedralEntryCard(
                            entry = entry,
                            onToggleChecklistItem = { itemId, checked ->
                                val updated = entry.checklistItems.map {
                                    if (it.id == itemId) it.copy(isCompleted = checked) else it
                                }
                                viewModel.upsertCathedralEntry(entry.copy(checklistItems = updated))
                            }
                        )
                    }
                }

                // Regular Journal Entries
                item(span = StaggeredGridItemSpan.FullLine) {
                    Text(
                        text = "REFLECTIONS & RECORDS",
                        style = MaterialTheme.typography.labelMedium,
                        color = CathedralGold,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp,
                        modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
                    )
                }

                if (regularEntries.isEmpty() && pinnedEntries.isEmpty()) {
                    item(span = StaggeredGridItemSpan.FullLine) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "“The sanctuary is quiet. Set your intention.”",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Parchment.copy(alpha = 0.4f),
                                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                    textAlign = TextAlign.Center,
                                    fontFamily = FontFamily.Serif
                                )
                            }
                        }
                    }
                } else {
                    items(regularEntries) { entry ->
                        CathedralEntryCard(
                            entry = entry,
                            onToggleChecklistItem = { itemId, checked ->
                                val updated = entry.checklistItems.map {
                                    if (it.id == itemId) it.copy(isCompleted = checked) else it
                                }
                                viewModel.upsertCathedralEntry(entry.copy(checklistItems = updated))
                            }
                        )
                    }
                }
            }

            activeCaptureMode?.let { mode ->
                QuickCaptureSheet(
                    initialMode = mode,
                    onDismiss = { activeCaptureMode = null },
                    onSaveEntry = { newEntry ->
                        viewModel.upsertCathedralEntry(newEntry)
                        activeCaptureMode = null
                    },
                    onSaveAndFocus = { newEntry ->
                        viewModel.upsertCathedralEntry(newEntry)
                        activeCaptureMode = null
                        onStartFocus(
                            FocusSessionSeed(
                                entryId = newEntry.id,
                                taskTitle = newEntry.body,
                                pillarId = newEntry.pillarId.ifBlank { "awakening" },
                                durationMinutes = newEntry.durationMinutes ?: 25,
                                autoStart = true
                            )
                        )
                    }
                )
            }
        }
    }
}

@Composable
fun CathedralEntryCard(
    entry: CathedralEntry,
    onToggleChecklistItem: (String, Boolean) -> Unit
) {
    val cardColor = Color(android.graphics.Color.parseColor("#" + entry.cardTint.hexColor))

    Card(
        colors = CardDefaults.cardColors(containerColor = cardColor),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            CathedralGold.copy(alpha = if (entry.isPinned) 0.50f else 0.22f)
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!entry.pillarId.isNullInBlank()) {
                    Text(
                        text = entry.pillarId.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = CathedralGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                }
                if (entry.isPinned) {
                    Icon(
                        imageVector = Icons.Default.PushPin,
                        contentDescription = "Pinned",
                        tint = CathedralGold,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            entry.title?.let { title ->
                if (title.isNotBlank()) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = Parchment,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (entry.body.isNotBlank()) {
                Text(
                    text = entry.body,
                    style = MaterialTheme.typography.bodySmall,
                    color = Parchment.copy(alpha = 0.85f),
                    fontFamily = FontFamily.Serif,
                    maxLines = 6,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (entry.checklistItems.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    entry.checklistItems.forEach { item ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Checkbox(
                                checked = item.isCompleted,
                                onCheckedChange = { checked -> onToggleChecklistItem(item.id, checked) },
                                modifier = Modifier.size(20.dp),
                                colors = CheckboxDefaults.colors(
                                    checkedColor = CathedralGold,
                                    checkmarkColor = MonasteryBlack
                                )
                            )
                            Text(
                                text = item.text,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (item.isCompleted) Parchment.copy(alpha = 0.4f) else Parchment,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            if (entry.scheduledTime != null || entry.durationMinutes != null) {
                val metaText = buildString {
                    if (entry.scheduledTime != null) append("⏱ ").append(entry.scheduledTime)
                    if (entry.durationMinutes != null) append(" (").append(entry.durationMinutes).append("m)")
                }
                Text(
                    text = metaText,
                    style = MaterialTheme.typography.labelSmall,
                    color = ChampagneGold,
                    fontSize = 10.sp
                )
            }
        }
    }
}

private fun String?.isNullInBlank(): Boolean = this.isNullOrBlank()
