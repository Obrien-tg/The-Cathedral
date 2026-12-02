package com.obrien.thecathedral.ui.skilltree

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obrien.core.model.GraphNodeType
import com.obrien.core.model.MindMapEdge
import com.obrien.core.model.MindMapNode
import com.obrien.thecathedral.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin

data class PillarCoreDef(
    val id: String,
    val name: String,
    val iconVector: androidx.compose.ui.graphics.vector.ImageVector,
    val angleDeg: Float
)

val SACRED_PILLARS = listOf(
    PillarCoreDef("awakening", "Awakening", Icons.Rounded.WbSunny, 0f),
    PillarCoreDef("forge", "Techne (Forge)", Icons.Rounded.Build, 60f),
    PillarCoreDef("archive", "Historia (Archive)", Icons.Rounded.Book, 120f),
    PillarCoreDef("grind", "Study (Grind)", Icons.Rounded.Psychology, 180f),
    PillarCoreDef("gymnos", "Gymnos (Body)", Icons.Rounded.FitnessCenter, 240f),
    PillarCoreDef("sophia", "Sophia (Sanctuary)", Icons.Rounded.SelfImprovement, 300f)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ObsidianGraphCanvas(
    nodes: List<MindMapNode>,
    edges: List<MindMapEdge>,
    onNodeSelected: (MindMapNode) -> Unit,
    modifier: Modifier = Modifier
) {
    var zoom by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }
    var selectedNode by remember { mutableStateOf<MindMapNode?>(null) }
    var focusedPillarId by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MonasteryBlack)
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoomChange, _ ->
                    zoom = (zoom * zoomChange).coerceIn(0.5f, 3.0f)
                    offsetX += pan.x
                    offsetY += pan.y
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            translate(left = offsetX, top = offsetY) {
                scale(scaleX = zoom, scaleY = zoom, pivot = center) {
                    val centerOffset = center
                    val hexRadius = 240f

                    // 1. Calculate Positions for 6 Sacred Pillars in Hex Ring
                    val pillarPositions = SACRED_PILLARS.mapIndexed { _, pillar ->
                        val rad = Math.toRadians(pillar.angleDeg.toDouble())
                        val px = centerOffset.x + hexRadius * cos(rad).toFloat()
                        val py = centerOffset.y + hexRadius * sin(rad).toFloat()
                        pillar.id to Offset(px, py)
                    }.toMap()

                    // 2. Calculate Positions for Nodes & Satellites
                    val placedNodes = mutableMapOf<String, Offset>()
                    nodes.forEachIndexed { index, node ->
                        val parentPillarId = node.pillarId.ifBlank { SACRED_PILLARS[index % SACRED_PILLARS.size].id }
                        val pillarPos = pillarPositions[parentPillarId] ?: centerOffset

                        if (node.type == GraphNodeType.PILLAR_CORE || SACRED_PILLARS.any { it.id == node.id }) {
                            pillarPositions[node.id]?.let { placedNodes[node.id] = it }
                        } else {
                            val satelliteAngle = (index * 45.0 * Math.PI / 180.0).toFloat()
                            val orbitDist = 110f + (index % 3) * 40f
                            val sx = pillarPos.x + orbitDist * cos(satelliteAngle)
                            val sy = pillarPos.y + orbitDist * sin(satelliteAngle)
                            placedNodes[node.id] = Offset(sx, sy)
                        }
                    }

                    // 3. Draw Filaments (Edges)
                    edges.forEach { edge ->
                        val srcPos = placedNodes[edge.sourceId]
                        val tgtPos = placedNodes[edge.targetId]
                        if (srcPos != null && tgtPos != null) {
                            val isHighlighted = selectedNode?.id == edge.sourceId || selectedNode?.id == edge.targetId
                            val stroke = if (isHighlighted) 2.5.dp.toPx() else 1.dp.toPx()
                            val color = if (isHighlighted) ChampagneGold.copy(alpha = 0.85f) else CathedralGold.copy(alpha = 0.22f)

                            drawLine(
                                color = color,
                                start = srcPos,
                                end = tgtPos,
                                strokeWidth = stroke
                            )
                        }
                    }

                    pillarPositions.forEach { (_, pos) ->
                        drawLine(
                            color = CathedralGold.copy(alpha = 0.12f),
                            start = centerOffset,
                            end = pos,
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    // 4. Draw 6 Sacred Pillar Cores
                    SACRED_PILLARS.forEach { pillar ->
                        val pos = pillarPositions[pillar.id] ?: centerOffset
                        val isFocused = focusedPillarId == pillar.id
                        val coreRadius = 38f

                        drawCircle(
                            color = CathedralGold.copy(alpha = if (isFocused) 0.5f else 0.2f),
                            radius = coreRadius + 8f,
                            center = pos
                        )

                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(ObsidianCard, MonasteryBlack),
                                center = pos,
                                radius = coreRadius
                            ),
                            radius = coreRadius,
                            center = pos
                        )

                        drawCircle(
                            color = if (isFocused) ChampagneGold else CathedralGold,
                            radius = coreRadius,
                            center = pos,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
                        )
                    }

                    // 5. Draw Satellite / Formation Nodes
                    placedNodes.forEach { (nodeId, pos) ->
                        if (SACRED_PILLARS.any { it.id == nodeId }) return@forEach
                        val node = nodes.find { it.id == nodeId } ?: return@forEach
                        val isSelected = selectedNode?.id == node.id

                        val nodeRadius = when (node.type) {
                            GraphNodeType.FORMATION_ANCHOR -> 20f
                            GraphNodeType.BOOK_SOURCE -> 22f
                            else -> 14f
                        }

                        val nodeColor = when (node.type) {
                            GraphNodeType.BOOK_SOURCE -> ChampagneGold
                            GraphNodeType.BOOK_LESSON -> AntiqueGold
                            else -> MutedStone
                        }

                        if (isSelected) {
                            drawCircle(
                                color = ChampagneGold.copy(alpha = 0.5f),
                                radius = nodeRadius + 8f,
                                center = pos
                            )
                        }

                        drawCircle(
                            color = nodeColor,
                            radius = nodeRadius,
                            center = pos
                        )

                        drawCircle(
                            color = CathedralGold.copy(alpha = 0.6f),
                            radius = nodeRadius,
                            center = pos,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5.dp.toPx())
                        )
                    }
                }
            }
        }

        // Bottom Inspection Sheet
        selectedNode?.let { node ->
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(16.dp),
                color = ObsidianCard,
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, CathedralGold.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = node.type.name.replace("_", " "),
                            style = MaterialTheme.typography.labelSmall,
                            color = CathedralGold,
                            letterSpacing = 1.2.sp
                        )
                        TextButton(onClick = { selectedNode = null }) {
                            Text("Close", color = Parchment.copy(alpha = 0.6f))
                        }
                    }

                    Text(
                        text = node.label,
                        style = MaterialTheme.typography.titleMedium,
                        color = Parchment,
                        fontWeight = FontWeight.Bold
                    )

                    node.detailText?.let { detail ->
                        if (detail.isNotBlank()) {
                            Text(
                                text = detail,
                                style = MaterialTheme.typography.bodySmall,
                                color = Parchment.copy(alpha = 0.8f),
                                fontFamily = FontFamily.Serif
                            )
                        }
                    }

                    if (node.wikiTags.isNotEmpty()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            node.wikiTags.forEach { tag ->
                                AssistChip(
                                    onClick = {},
                                    label = { Text("[[$tag]]", fontSize = 10.sp, color = CathedralGold) },
                                    colors = AssistChipDefaults.assistChipColors(containerColor = MonasteryBlack)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
