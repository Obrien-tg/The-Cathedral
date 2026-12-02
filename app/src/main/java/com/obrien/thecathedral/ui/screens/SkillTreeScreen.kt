package com.obrien.thecathedral.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obrien.core.model.GraphNodeType
import com.obrien.core.model.MindMapNode
import com.obrien.core.model.SkillNode
import com.obrien.core.model.SkillProgress
import com.obrien.thecathedral.model.SkillTreeData
import com.obrien.thecathedral.ui.skilltree.ObsidianGraphCanvas
import com.obrien.thecathedral.ui.theme.*
import com.obrien.thecathedral.viewmodel.SkillTreeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SkillTreeScreen(
    viewModel: SkillTreeViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Scaffold(
        containerColor = MonasteryBlack,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Obsidian Formation Graph",
                        color = CathedralGold,
                        fontWeight = FontWeight.SemiBold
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
            val defaultNodes = remember(uiState.skillProgress) {
                SkillTreeData.nodes.map { skillNode ->
                    MindMapNode(
                        id = skillNode.id,
                        label = skillNode.title,
                        detailText = skillNode.description,
                        type = GraphNodeType.FORMATION_ANCHOR,
                        pillarId = skillNode.pillar,
                        masterScore = if (uiState.skillProgress.find { it.nodeId == skillNode.id }?.completed == true) 1f else 0.2f
                    )
                }
            }

            ObsidianGraphCanvas(
                nodes = uiState.mindMapNodes.ifEmpty { defaultNodes },
                edges = uiState.mindMapEdges,
                onNodeSelected = { node -> viewModel.selectNode(node.id) },
                modifier = Modifier.fillMaxSize()
            )

            // Subtle hint at the bottom
            Text(
                text = "Pan & Pinch to zoom · Tap node to inspect",
                color = Parchment.copy(alpha = 0.35f),
                fontSize = 11.sp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 16.dp)
            )
        }
    }

    // Detail bottom sheet
    if (uiState.selectedNodeId != null) {
        val node = uiState.selectedNode
        val progress = uiState.selectedProgress
        if (node != null) {
            ModalBottomSheet(
                onDismissRequest = { viewModel.clearSelection() },
                sheetState = sheetState,
                containerColor = MonasteryBlack,
                contentColor = Parchment,
                dragHandle = {
                    Box(
                        modifier = Modifier
                            .padding(vertical = 12.dp)
                            .width(40.dp)
                            .height(4.dp)
                            .background(Bronze.copy(alpha = 0.6f), RoundedCornerShape(2.dp))
                    )
                }
            ) {
                NodeDetailContent(
                    node = node,
                    progress = progress,
                    currentCounts = uiState.currentCountsFor(node),
                    onDismiss = { viewModel.clearSelection() }
                )
            }
        }
    }
}

@Composable
private fun NodeDetailContent(
    node: SkillNode,
    progress: SkillProgress?,
    currentCounts: Triple<Int, Int, Int>,
    onDismiss: () -> Unit
) {
    val (alarmHits, focusSessions, journalDays) = currentCounts
    val unlocked = progress?.unlocked ?: false
    val completed = progress?.completed ?: false
    val progressValue = progress?.progress ?: 0f

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(bottom = 32.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatusChip(
                text = when {
                    completed -> "COMPLETED"
                    unlocked -> "UNLOCKED"
                    else -> "LOCKED"
                },
                color = when {
                    completed -> RitualSuccess
                    unlocked -> CathedralGold
                    else -> Bronze
                }
            )
            Text(
                text = "Tier ${node.tier} · ${node.pillar}",
                color = MutedStone,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = node.title,
            color = CathedralGold,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (node.description.isNotBlank()) {
            Text(
                text = node.description,
                color = Parchment.copy(alpha = 0.85f),
                fontSize = 15.sp,
                lineHeight = 22.sp
            )
            Spacer(modifier = Modifier.height(20.dp))
        }

        Text(
            text = "Overall Progress",
            color = MutedStone,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { progressValue },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp),
            color = CathedralGold,
            trackColor = Bronze.copy(alpha = 0.3f),
        )
        Text(
            text = "${(progressValue * 100).toInt()}%",
            color = Parchment.copy(alpha = 0.7f),
            fontSize = 12.sp,
            modifier = Modifier.padding(top = 4.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Requirements",
            color = MutedStone,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(12.dp))

        RequirementRow(
            label = "Ritual Completions",
            current = alarmHits,
            required = node.requiredCompletions
        )
        if (node.requiredFocusSessions > 0) {
            Spacer(modifier = Modifier.height(10.dp))
            RequirementRow(
                label = "Focus Sessions",
                current = focusSessions,
                required = node.requiredFocusSessions
            )
        }
        if (node.requiredJournalDays > 0) {
            Spacer(modifier = Modifier.height(10.dp))
            RequirementRow(
                label = "Journal Days",
                current = journalDays,
                required = node.requiredJournalDays
            )
        }

        if (!unlocked) {
            Spacer(modifier = Modifier.height(20.dp))
            val parents = SkillTreeData.parentsOf(node.id)
            val parentNames = parents.mapNotNull { SkillTreeData.nodeById(it)?.title }
            Text(
                text = if (parentNames.isEmpty()) {
                    "This is the root of the path."
                } else {
                    "Locked until completed: ${parentNames.joinToString(" · ")}"
                },
                color = Bronze,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun StatusChip(text: String, color: Color) {
    Surface(
        color = color.copy(alpha = 0.15f),
        shape = RoundedCornerShape(4.dp)
    ) {
        Text(
            text = text,
            color = color,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun RequirementRow(
    label: String,
    current: Int,
    required: Int
) {
    val ratio = (current.toFloat() / required.coerceAtLeast(1)).coerceIn(0f, 1f)
    val met = current >= required

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, color = Parchment.copy(alpha = 0.8f), fontSize = 13.sp)
            Text(
                text = "$current / $required",
                color = if (met) RitualSuccess else CathedralGold,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { ratio },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp),
            color = if (met) RitualSuccess else CathedralGold,
            trackColor = Bronze.copy(alpha = 0.25f),
        )
    }
}
