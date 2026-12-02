package com.obrien.thecathedral.ui.skilltree

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.obrien.core.model.EdgeType
import com.obrien.core.model.GraphNodeType
import com.obrien.core.model.MindMapEdge
import com.obrien.core.model.MindMapNode
import com.obrien.thecathedral.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin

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

                    // Draw background grid dots
                    val gridSize = 80f
                    val left = -offsetX - size.width
                    val top = -offsetY - size.height
                    val right = left + size.width * 3
                    val bottom = top + size.height * 3

                    var x = left - (left % gridSize)
                    while (x < right) {
                        var y = top - (top % gridSize)
                        while (y < bottom) {
                            drawCircle(Color.White.copy(alpha = 0.04f), radius = 1.5f, center = Offset(x, y))
                            y += gridSize
                        }
                        x += gridSize
                    }

                    // Layout nodes in a radial constellation if positions are 0
                    val radiusStep = 180f
                    val placedNodes = nodes.mapIndexed { index, node ->
                        if (node.posX != 0f && node.posY != 0f) {
                            node to Offset(node.posX, node.posY)
                        } else {
                            val angle = (index * 2.0 * Math.PI / nodes.size.coerceAtLeast(1)).toFloat()
                            val ring = (index % 3 + 1) * radiusStep
                            val px = centerOffset.x + ring * cos(angle)
                            val py = centerOffset.y + ring * sin(angle)
                            node to Offset(px, py)
                        }
                    }.toMap()

                    // Draw Edges (Filaments)
                    edges.forEach { edge ->
                        val srcPos = placedNodes[nodes.find { it.id == edge.sourceId }]
                        val tgtPos = placedNodes[nodes.find { it.id == edge.targetId }]
                        if (srcPos != null && tgtPos != null) {
                            val isHighlighted = selectedNode?.id == edge.sourceId || selectedNode?.id == edge.targetId
                            val stroke = if (isHighlighted) 2.5.dp.toPx() else 1.dp.toPx()
                            val color = if (isHighlighted) ChampagneGold.copy(alpha = 0.8f) else CathedralGold.copy(alpha = 0.22f)

                            drawLine(
                                color = color,
                                start = srcPos,
                                end = tgtPos,
                                strokeWidth = stroke
                            )
                        }
                    }

                    // Draw Nodes
                    placedNodes.forEach { (node, pos) ->
                        val isSelected = selectedNode?.id == node.id
                        val baseRadius = when (node.type) {
                            GraphNodeType.PILLAR_CORE -> 28f
                            GraphNodeType.FORMATION_ANCHOR -> 20f
                            GraphNodeType.BOOK_SOURCE -> 24f
                            else -> 16f
                        }
                        val nodeRadius = baseRadius * (1f + node.masterScore * 0.4f)

                        val nodeColor = when (node.type) {
                            GraphNodeType.PILLAR_CORE -> CathedralGold
                            GraphNodeType.BOOK_SOURCE -> ChampagneGold
                            GraphNodeType.BOOK_LESSON -> AntiqueGold
                            else -> MutedStone
                        }

                        // Outer Glow if selected
                        if (isSelected) {
                            drawCircle(
                                color = ChampagneGold.copy(alpha = 0.4f),
                                radius = nodeRadius + 10f,
                                center = pos
                            )
                        }

                        // Node Core Fill
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(nodeColor, MonasteryBlack),
                                center = pos,
                                radius = nodeRadius
                            ),
                            radius = nodeRadius,
                            center = pos
                        )

                        // Outline
                        drawCircle(
                            color = if (isSelected) ChampagneGold else CathedralGold.copy(alpha = 0.6f),
                            radius = nodeRadius,
                            center = pos,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5.dp.toPx())
                        )
                    }
                }
            }
        }

        // Selected Node Inspection Sheet / Bottom Overlay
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
