package com.obrien.thecathedral.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obrien.core.model.PillarTimeWindow
import com.obrien.core.model.RuleOfLifeConfig
import com.obrien.thecathedral.data.ScheduleData
import com.obrien.thecathedral.ui.theme.*
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RuleOfLifeSheet(
    initialConfig: RuleOfLifeConfig,
    onDismiss: () -> Unit,
    onSealRuleOfLife: (RuleOfLifeConfig) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var wakeHour by remember { mutableIntStateOf(initialConfig.wakeUpHour) }
    var wakeMinute by remember { mutableIntStateOf(initialConfig.wakeUpMinute) }
    var autoShift by remember { mutableStateOf(initialConfig.autoShiftPillarsWithWakeUp) }
    val durationsMap = remember { mutableStateMapOf<String, Int>().apply { putAll(initialConfig.pillarDurationsMinutes) } }
    val customWindows = remember { mutableStateOf(initialConfig.customPillarWindows.toMutableMap()) }

    var isEditingWakeTime by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current

    // Compute live windows for preview in sheet
    val previewWindows = remember(wakeHour, wakeMinute, durationsMap.toMap(), customWindows.value) {
        val formatter = DateTimeFormatter.ofPattern("HH:mm")
        var cursor = LocalTime.of(wakeHour.coerceIn(0, 23), wakeMinute.coerceIn(0, 59))
        ScheduleData.pillars.map { p ->
            val pid = p.id.lowercase()
            val custom = customWindows.value[pid]
            val dur = durationsMap[pid] ?: when (pid) {
                "awakening" -> 30
                "forge" -> 270
                "archive" -> 90
                "afternoon_grind" -> 150
                "arena" -> 120
                "sanctuary" -> 240
                else -> 120
            }
            val start = custom?.startTime ?: cursor
            val end = custom?.endTime ?: start.plusMinutes(dur.toLong())
            if (custom == null) {
                cursor = end
            }
            pid to (start.format(formatter) to end.format(formatter))
        }.toMap()
    }

    val digitalSunsetTime = previewWindows["sanctuary"]?.second ?: "22:00"
    val totalWakingMinutes = remember(wakeHour, wakeMinute, digitalSunsetTime) {
        try {
            val wake = LocalTime.of(wakeHour.coerceIn(0, 23), wakeMinute.coerceIn(0, 59))
            val sunset = LocalTime.parse(digitalSunsetTime)
            java.time.Duration.between(wake, sunset).toMinutes().toInt().coerceAtLeast(0)
        } catch (_: Exception) {
            900
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MonasteryBlack,
        scrimColor = Color.Black.copy(alpha = 0.75f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "RULE OF LIFE · HORARIUM",
                    style = MaterialTheme.typography.titleMedium,
                    color = CathedralGold,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Parchment.copy(alpha = 0.6f))
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Rhythm Presets
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("PRESETS:", fontSize = 10.sp, color = CathedralGold.copy(alpha = 0.7f), fontWeight = FontWeight.Bold)
                listOf(
                    "STANDARD" to RuleOfLifeConfig.presetStandard(),
                    "EARLY VIGIL" to RuleOfLifeConfig.presetEarlyVigil(),
                    "RESTORATION" to RuleOfLifeConfig.presetRestoration()
                ).forEach { (label, preset) ->
                    FilterChip(
                        selected = wakeHour == preset.wakeUpHour && wakeMinute == preset.wakeUpMinute,
                        onClick = {
                            wakeHour = preset.wakeUpHour
                            wakeMinute = preset.wakeUpMinute
                            durationsMap.clear()
                            durationsMap.putAll(preset.pillarDurationsMinutes)
                            customWindows.value.clear()
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        },
                        label = { Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CathedralGold,
                            selectedLabelColor = MonasteryBlack,
                            containerColor = ObsidianCard,
                            labelColor = Parchment
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Wake-Up Time Section
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CathedralGold.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                            .background(ObsidianCard, RoundedCornerShape(14.dp))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "PRIMARY WAKE-UP TIME",
                            style = MaterialTheme.typography.labelSmall,
                            color = CathedralGold,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = String.format(Locale.getDefault(), "%02d:%02d", wakeHour, wakeMinute),
                                style = MaterialTheme.typography.displayMedium,
                                color = Parchment,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Light
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        val totalMins = (wakeHour * 60 + wakeMinute - 15 + 1440) % 1440
                                        wakeHour = totalMins / 60
                                        wakeMinute = totalMins % 60
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    },
                                    modifier = Modifier.height(36.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CathedralGold),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, CathedralGold.copy(alpha = 0.4f))
                                ) {
                                    Text("-15M", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }

                                OutlinedButton(
                                    onClick = {
                                        val totalMins = (wakeHour * 60 + wakeMinute + 15) % 1440
                                        wakeHour = totalMins / 60
                                        wakeMinute = totalMins % 60
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    },
                                    modifier = Modifier.height(36.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CathedralGold),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, CathedralGold.copy(alpha = 0.4f))
                                ) {
                                    Text("+15M", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = { isEditingWakeTime = true },
                                    modifier = Modifier.height(36.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = CathedralGold, contentColor = MonasteryBlack),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                                ) {
                                    Icon(Icons.Default.AccessTime, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("SET", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Pillar Windows & Adjustable Durations Section
                item {
                    Text(
                        text = "STEADY SKELETON · PILLAR WINDOWS",
                        style = MaterialTheme.typography.labelSmall,
                        color = CathedralGold,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                }

                items(ScheduleData.pillars) { pillar ->
                    val pid = pillar.id.lowercase()
                    val range = previewWindows[pid] ?: (pillar.timeRange.substringBefore("-").trim() to pillar.timeRange.substringAfter("-").trim())
                    val currentDur = durationsMap[pid] ?: 120

                    Card(
                        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                        border = androidx.compose.foundation.BorderStroke(1.dp, CathedralGold.copy(alpha = 0.3f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = pillar.name,
                                    color = CathedralGold,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    fontFamily = FontFamily.Serif
                                )
                                Text(
                                    text = "${range.first} - ${range.second} · ${currentDur}m",
                                    color = Parchment.copy(alpha = 0.8f),
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedButton(
                                    onClick = {
                                        val nextDur = (currentDur - 15).coerceAtLeast(15)
                                        durationsMap[pid] = nextDur
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    },
                                    modifier = Modifier.height(30.dp),
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CathedralGold),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, CathedralGold.copy(alpha = 0.4f))
                                ) {
                                    Text("-15M", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }

                                Text(
                                    text = "${currentDur}M",
                                    color = ChampagneGold,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.width(36.dp),
                                    textAlign = TextAlign.Center
                                )

                                OutlinedButton(
                                    onClick = {
                                        val nextDur = (currentDur + 15).coerceAtMost(600)
                                        durationsMap[pid] = nextDur
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    },
                                    modifier = Modifier.height(30.dp),
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CathedralGold),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, CathedralGold.copy(alpha = 0.4f))
                                ) {
                                    Text("+15M", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Total Day Summary Footer
            Surface(
                color = CathedralGold.copy(alpha = 0.1f),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Waking: ${totalWakingMinutes / 60}h ${totalWakingMinutes % 60}m",
                        color = Parchment,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "Digital Sunset: $digitalSunsetTime",
                        color = CathedralGold,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Footer Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = {
                        wakeHour = 7
                        wakeMinute = 0
                        autoShift = true
                        durationsMap.clear()
                        durationsMap.putAll(RuleOfLifeConfig.default().pillarDurationsMinutes)
                        customWindows.value.clear()
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                ) {
                    Text("RESTORE DEFAULT", color = Bronze, fontSize = 11.sp, letterSpacing = 1.sp)
                }

                Button(
                    onClick = {
                        val config = RuleOfLifeConfig(
                            wakeUpHour = wakeHour,
                            wakeUpMinute = wakeMinute,
                            autoShiftPillarsWithWakeUp = autoShift,
                            pillarDurationsMinutes = durationsMap.toMap(),
                            customPillarWindows = customWindows.value
                        )
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onSealRuleOfLife(config)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CathedralGold, contentColor = MonasteryBlack),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("SEAL HORARIUM", fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.Default.Done, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }
        }
    }

    // Wake Time Picker Dialog
    if (isEditingWakeTime) {
        val timePickerState = rememberTimePickerState(
            initialHour = wakeHour.coerceIn(0, 23),
            initialMinute = wakeMinute.coerceIn(0, 59),
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { isEditingWakeTime = false },
            title = { Text("SET WAKE-UP TIME", color = CathedralGold, fontWeight = FontWeight.Bold) },
            text = {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TimePicker(state = timePickerState)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        wakeHour = timePickerState.hour
                        wakeMinute = timePickerState.minute
                        isEditingWakeTime = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CathedralGold, contentColor = MonasteryBlack)
                ) {
                    Text("SET", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { isEditingWakeTime = false }) {
                    Text("CANCEL", color = CathedralGold)
                }
            },
            containerColor = MonasteryBlack
        )
    }
}
