package com.obrien.thecathedral.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obrien.core.model.CathedralEntry
import com.obrien.thecathedral.model.PillarCodex
import com.obrien.thecathedral.model.PillarDefinition
import com.obrien.thecathedral.ui.theme.*
import com.obrien.thecathedral.viewmodel.PillarsArchiveViewModel
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PillarsArchiveScreen(
    viewModel: PillarsArchiveViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val selectedPillar = uiState.selectedPillar

    Scaffold(
        containerColor = MonasteryBlack,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "THE PILLARS",
                        color = CathedralGold,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Parchment
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MonasteryBlack)
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            AmbientDust()

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Column {
                        Text(
                            text = "THE SACRED ARCHIVE",
                            style = MaterialTheme.typography.labelSmall,
                            color = CathedralGold.copy(alpha = 0.7f),
                            letterSpacing = 1.5.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Six structural anchors of your Rule of Life. Tap any pillar to inspect its vow and inscribe Keep-style records.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Parchment.copy(alpha = 0.75f),
                            fontFamily = FontFamily.Serif
                        )
                    }
                }

                items(uiState.pillars) { pillar ->
                    val vow = PillarCodex.getVowForPillar(pillar.id, uiState.weeklyIntention)
                    val entriesCount = (uiState.entriesByPillar[pillar.id.lowercase()] ?: emptyList()).size
                    PillarSummaryCard(
                        pillar = pillar,
                        weekVow = vow,
                        recordCount = entriesCount,
                        onClick = { viewModel.selectPillar(pillar.id) }
                    )
                }
            }
        }

        if (selectedPillar != null) {
            PillarBoardSheet(
                pillar = selectedPillar,
                weekVow = uiState.selectedPillarVow,
                entries = uiState.selectedPillarEntries,
                onDismiss = { viewModel.clearSelection() },
                onAddNote = { text, title -> viewModel.addNote(selectedPillar.id, text, title) },
                onUpdateNote = { entry, newBody, newTitle -> viewModel.updateNote(entry, newBody, newTitle) },
                onTogglePin = { entryId, isPinned -> viewModel.togglePin(entryId, isPinned) },
                onArchiveNote = { entryId -> viewModel.archiveNote(entryId) },
                onDeleteNote = { entry -> viewModel.deleteNote(entry) }
            )
        }
    }
}

@Composable
private fun PillarSummaryCard(
    pillar: PillarDefinition,
    weekVow: String?,
    recordCount: Int,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = if (weekVow != null) CathedralGold.copy(alpha = 0.6f) else Bronze.copy(alpha = 0.35f),
                shape = shape
            )
            .background(ObsidianCard, shape)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = pillar.title,
                color = CathedralGold,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                letterSpacing = 1.1.sp,
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Surface(
                color = CathedralGold.copy(alpha = 0.12f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = if (recordCount > 0) "$recordCount RECORD${if (recordCount > 1) "S" else ""}" else "EMPTY",
                    color = CathedralGold,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    letterSpacing = 1.sp
                )
            }
        }

        Text(
            text = "${pillar.purpose} — ${pillar.meaning}",
            color = Parchment.copy(alpha = 0.75f),
            fontSize = 13.sp,
            fontFamily = FontFamily.Serif
        )

        if (weekVow != null) {
            HorizontalDivider(color = CathedralGold.copy(alpha = 0.2f), thickness = 0.5.dp)
            Text(
                text = "THIS WEEK · $weekVow",
                color = ChampagneGold,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.8.sp
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PillarBoardSheet(
    pillar: PillarDefinition,
    weekVow: String?,
    entries: List<CathedralEntry>,
    onDismiss: () -> Unit,
    onAddNote: (String, String?) -> Unit,
    onUpdateNote: (CathedralEntry, String, String?) -> Unit,
    onTogglePin: (String, Boolean) -> Unit,
    onArchiveNote: (String) -> Unit,
    onDeleteNote: (CathedralEntry) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var newNoteText by remember { mutableStateOf("") }
    var newNoteTitle by remember { mutableStateOf("") }
    var selectedEntryForEdit by remember { mutableStateOf<CathedralEntry?>(null) }
    var entryToDelete by remember { mutableStateOf<CathedralEntry?>(null) }
    val haptic = LocalHapticFeedback.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MonasteryBlack,
        scrimColor = Color.Black.copy(alpha = 0.75f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            // Sheet Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = pillar.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = CathedralGold,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                    Text(
                        text = pillar.purpose,
                        style = MaterialTheme.typography.bodySmall,
                        color = Parchment.copy(alpha = 0.6f)
                    )
                }

                IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Parchment.copy(alpha = 0.6f)
                    )
                }
            }

            if (weekVow != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = CathedralGold.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CathedralGold.copy(alpha = 0.3f))
                ) {
                    Text(
                        text = "THIS WEEK VOW: $weekVow",
                        color = ChampagneGold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Quick Add Capture Field (Keep-like speed)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ObsidianCard, RoundedCornerShape(12.dp))
                    .border(1.dp, CathedralGold.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = newNoteText,
                    onValueChange = { newNoteText = it },
                    placeholder = {
                        Text(pillar.recordHint, color = Parchment.copy(alpha = 0.35f), fontSize = 13.sp)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = Parchment,
                        unfocusedTextColor = Parchment
                    ),
                    textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Serif, fontSize = 14.sp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            if (newNoteText.isNotBlank()) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onAddNote(newNoteText, newNoteTitle.ifBlank { null })
                                newNoteText = ""
                                newNoteTitle = ""
                            }
                        },
                        enabled = newNoteText.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CathedralGold,
                            contentColor = MonasteryBlack
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Text("SEAL RECORD", fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Notes List
            if (entries.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${pillar.title} IS QUIET.\nINSCRIBE YOUR FIRST RECORD ABOVE.",
                        color = Parchment.copy(alpha = 0.4f),
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Serif,
                        fontStyle = FontStyle.Italic,
                        letterSpacing = 1.sp
                    )
                }
            } else {
                val pinnedEntries = entries.filter { it.isPinned }
                val unpinnedEntries = entries.filter { !it.isPinned }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(1),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (pinnedEntries.isNotEmpty()) {
                        item {
                            Text(
                                text = "PINNED",
                                style = MaterialTheme.typography.labelSmall,
                                color = CathedralGold,
                                letterSpacing = 1.5.sp,
                                modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)
                            )
                        }

                        items(pinnedEntries, key = { it.id }) { entry ->
                            NoteCard(
                                entry = entry,
                                onClick = { selectedEntryForEdit = entry },
                                onTogglePin = { onTogglePin(entry.id, entry.isPinned) },
                                onDelete = { entryToDelete = entry }
                            )
                        }

                        if (unpinnedEntries.isNotEmpty()) {
                            item {
                                Text(
                                    text = "OTHERS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Parchment.copy(alpha = 0.5f),
                                    letterSpacing = 1.5.sp,
                                    modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
                                )
                            }
                        }
                    }

                    items(unpinnedEntries, key = { it.id }) { entry ->
                        NoteCard(
                            entry = entry,
                            onClick = { selectedEntryForEdit = entry },
                            onTogglePin = { onTogglePin(entry.id, entry.isPinned) },
                            onDelete = { entryToDelete = entry }
                        )
                    }
                }
            }
        }
    }

    // Edit Note Dialog
    selectedEntryForEdit?.let { entry ->
        EditNoteDialog(
            entry = entry,
            onDismiss = { selectedEntryForEdit = null },
            onSave = { newBody, newTitle ->
                onUpdateNote(entry, newBody, newTitle)
                selectedEntryForEdit = null
            },
            onTogglePin = {
                onTogglePin(entry.id, entry.isPinned)
                selectedEntryForEdit = null
            },
            onArchive = {
                onArchiveNote(entry.id)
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
            title = { Text("PURGE RECORD?", color = CathedralGold) },
            text = { Text("This will permanently remove this record from the pillar board.", color = Parchment) },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteNote(entry)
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
private fun NoteCard(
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
            Text(
                text = formattedTime,
                fontSize = 11.sp,
                color = CathedralGold.copy(alpha = 0.7f),
                fontFamily = FontFamily.Monospace
            )

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = onTogglePin, modifier = Modifier.size(24.dp)) {
                    Icon(
                        imageVector = Icons.Default.PushPin,
                        contentDescription = "Pin",
                        tint = if (entry.isPinned) CathedralGold else Parchment.copy(alpha = 0.3f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        val title = entry.title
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

private val String?.isNotBlank: Boolean
    get() = !this.isNullOrBlank()

@Composable
private fun EditNoteDialog(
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
                "INSPECT RECORD",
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
                    placeholder = { Text("Title (Optional)", color = Parchment.copy(alpha = 0.35f)) },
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
                    placeholder = { Text("Record body...", color = Parchment.copy(alpha = 0.35f)) },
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
