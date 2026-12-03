package com.obrien.thecathedral.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obrien.core.model.WeeklyIntention
import com.obrien.thecathedral.ui.theme.*

@Composable
fun ActiveCodexBookmarkCard(
    intention: WeeklyIntention,
    onAdvanceBookmark: (pagesAdded: Int) -> Unit,
    onSetPage: (newPage: Int) -> Unit,
    onConsecrateVolume: () -> Unit,
    onInscribeLesson: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!intention.hasActiveBook) return

    val shape = RoundedCornerShape(14.dp)
    var showSetPageDialog by remember { mutableStateOf(false) }
    var newPageInput by remember(intention.historiaCurrentPage) { mutableStateOf(intention.historiaCurrentPage.toString()) }
    val haptic = LocalHapticFeedback.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, CathedralGold.copy(alpha = 0.45f), shape)
            .background(ObsidianCard, shape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(
                    imageVector = Icons.Default.Bookmark,
                    contentDescription = null,
                    tint = CathedralGold,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "ACTIVE CODEX · HISTORIA",
                    style = MaterialTheme.typography.labelSmall,
                    color = CathedralGold,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                )
            }

            if (intention.isBookCompleted) {
                Surface(
                    color = ChampagneGold.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "VOLUME COMPLETED",
                        color = ChampagneGold,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }

        Text(
            text = intention.historiaBook,
            style = MaterialTheme.typography.titleMedium,
            color = Parchment,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif
        )

        // Weekly Progress Target Bar
        if (intention.historiaWeeklyPageTarget > 0) {
            LinearProgressIndicator(
                progress = { intention.weeklyBookProgressFraction },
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
                    text = "${intention.historiaPagesReadThisWeek} / ${intention.historiaWeeklyPageTarget} PAGES THIS WEEK",
                    fontSize = 11.sp,
                    color = ChampagneGold.copy(alpha = 0.9f),
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold
                )

                if (intention.historiaTotalPages > 0) {
                    Text(
                        text = "BOOK: PAGE ${intention.historiaCurrentPage} / ${intention.historiaTotalPages}",
                        fontSize = 10.sp,
                        color = Parchment.copy(alpha = 0.6f),
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        } else if (intention.historiaTotalPages > 0) {
            LinearProgressIndicator(
                progress = { intention.bookProgressFraction },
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
                    text = "PAGE ${intention.historiaCurrentPage} / ${intention.historiaTotalPages}",
                    fontSize = 11.sp,
                    color = Parchment.copy(alpha = 0.7f),
                    fontFamily = FontFamily.Monospace
                )

                Text(
                    text = "${(intention.bookProgressFraction * 100).toInt()}%",
                    fontSize = 11.sp,
                    color = CathedralGold,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        HorizontalDivider(color = CathedralGold.copy(alpha = 0.2f), thickness = 0.5.dp)

        if (intention.isBookCompleted) {
            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onConsecrateVolume()
                },
                modifier = Modifier.fillMaxWidth().height(42.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CathedralGold, contentColor = MonasteryBlack),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.AutoStories, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("CONSECRATE VOLUME", fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.sp)
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onAdvanceBookmark(5)
                    },
                    modifier = Modifier.weight(1f).height(36.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CathedralGold),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CathedralGold.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("+5P", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onAdvanceBookmark(10)
                    },
                    modifier = Modifier.weight(1f).height(36.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CathedralGold),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CathedralGold.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("+10P", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = { showSetPageDialog = true },
                    modifier = Modifier.weight(1.2f).height(36.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CathedralGold),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CathedralGold.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("LOG PAGES", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }

                IconButton(
                    onClick = onInscribeLesson,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Inscribe Lesson",
                        tint = CathedralGold,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }

    if (showSetPageDialog) {
        AlertDialog(
            onDismissRequest = { showSetPageDialog = false },
            title = {
                Text(
                    "LOG PAGES READ",
                    color = CathedralGold,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Enter current page reached for ${intention.historiaBook}:",
                        color = Parchment,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Serif
                    )

                    OutlinedTextField(
                        value = newPageInput,
                        onValueChange = { newPageInput = it.filter { c -> c.isDigit() } },
                        label = { Text("Page Number", color = CathedralGold.copy(alpha = 0.7f)) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CathedralGold,
                            unfocusedBorderColor = CathedralGold.copy(alpha = 0.3f),
                            focusedTextColor = Parchment,
                            unfocusedTextColor = Parchment
                        ),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        newPageInput.toIntOrNull()?.let { newPage ->
                            onSetPage(newPage)
                        }
                        showSetPageDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CathedralGold, contentColor = MonasteryBlack)
                ) {
                    Text("UPDATE & SEAL", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSetPageDialog = false }) {
                    Text("CANCEL", color = Parchment.copy(alpha = 0.7f))
                }
            },
            containerColor = MonasteryBlack
        )
    }
}
