package com.obrien.thecathedral.domain.usecase

import com.obrien.core.data.ScheduleRepository
import com.obrien.core.model.Pillar
import com.obrien.core.model.RuleOfLifeConfig
import com.obrien.core.model.WeeklyIntention
import com.obrien.thecathedral.data.ScheduleData
import com.obrien.thecathedral.data.ScheduleShaper
import com.obrien.thecathedral.util.parseTimeRange
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.Duration
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

class GetPersonalizedScheduleUseCase @Inject constructor(
    private val repository: ScheduleRepository
) {
    operator fun invoke(): Flow<List<Pillar>> = combine(
        repository.ruleOfLife,
        repository.weeklyIntention
    ) { config: RuleOfLifeConfig, intention: WeeklyIntention ->
        try {
            val basePillars = ScheduleShaper.shape(intention)
            applyHorariumSkeleton(basePillars, config)
        } catch (_: Exception) {
            ScheduleData.pillars
        }
    }

    private fun applyHorariumSkeleton(pillars: List<Pillar>, config: RuleOfLifeConfig): List<Pillar> {
        val formatter = DateTimeFormatter.ofPattern("HH:mm")
        var cursor = config.wakeUpTime

        return pillars.map { pillar ->
            val pid = pillar.id.lowercase()
            val customWindow = config.customPillarWindows[pid]

            val durationMins = if (customWindow != null) {
                Duration.between(customWindow.startTime, customWindow.endTime).toMinutes().toInt().coerceAtLeast(15)
            } else {
                config.pillarDurationsMinutes[pid] ?: when (pid) {
                    "awakening" -> 30
                    "forge" -> 270
                    "archive" -> 90
                    "afternoon_grind" -> 150
                    "arena" -> 120
                    "sanctuary" -> 240
                    else -> 120
                }
            }

            val windowStart = customWindow?.startTime ?: cursor
            val windowEnd = customWindow?.endTime ?: windowStart.plusMinutes(durationMins.toLong())
            if (customWindow == null) {
                cursor = windowEnd
            }

            val baseRange = pillar.parseTimeRange() ?: (LocalTime.of(7,0) to LocalTime.of(9,0))
            val baseDurationSecs = Duration.between(baseRange.first, baseRange.second).seconds.coerceAtLeast(1L)
            val newDurationSecs = Duration.between(windowStart, windowEnd).seconds.coerceAtLeast(1L)

            val shiftedAlarms = pillar.alarms.map { alarm ->
                val offsetFromStart = Duration.between(baseRange.first, alarm.time).seconds
                val ratio = (offsetFromStart.toDouble() / baseDurationSecs.toDouble()).coerceIn(0.0, 1.0)
                val newAlarmTime = windowStart.plusSeconds((newDurationSecs * ratio).toLong())
                alarm.copy(time = newAlarmTime)
            }

            pillar.copy(
                alarms = shiftedAlarms,
                timeRange = "${windowStart.format(formatter)} - ${windowEnd.format(formatter)}"
            )
        }
    }
}
