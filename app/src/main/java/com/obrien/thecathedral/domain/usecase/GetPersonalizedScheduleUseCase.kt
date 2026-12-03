package com.obrien.thecathedral.domain.usecase

import com.obrien.core.data.ScheduleRepository
import com.obrien.core.model.Pillar
import com.obrien.core.model.RuleOfLifeConfig
import com.obrien.core.model.WeeklyIntention
import com.obrien.thecathedral.data.DayScheduler
import com.obrien.thecathedral.data.ScheduleData
import com.obrien.thecathedral.data.ScheduleShaper
import com.obrien.thecathedral.util.parseTimeRange
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.Duration
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject

class GetPersonalizedScheduleUseCase @Inject constructor(
    private val repository: ScheduleRepository
) {
    operator fun invoke(): Flow<List<Pillar>> = combine(
        repository.ruleOfLife,
        repository.weeklyIntention
    ) { config: RuleOfLifeConfig, intention: WeeklyIntention ->

        if (DayScheduler.hasStructuralPlan(intention)) {
            when (val result = DayScheduler.build(intention)) {
                is DayScheduler.Result.Schedule -> applyConfig(result.pillars, config)
                is DayScheduler.Result.Invalid -> applyConfig(ScheduleShaper.shape(intention), config)
            }
        } else {
            val shapedPillars = ScheduleShaper.shape(intention)
            applyConfig(shapedPillars, config)
        }
    }

    private fun applyConfig(pillars: List<Pillar>, config: RuleOfLifeConfig): List<Pillar> {
        val defaultWake = LocalTime.of(7, 0)
        val offset = Duration.between(defaultWake, config.wakeUpTime)
        val formatter = DateTimeFormatter.ofPattern("HH:mm")

        return pillars.map { pillar ->
            val customWindow = config.customPillarWindows[pillar.id.lowercase()]
            if (customWindow != null) {
                val newStart = customWindow.startTime
                val newEnd = customWindow.endTime
                val baseTimeRange = pillar.parseTimeRange()
                val baseDuration = if (baseTimeRange != null) Duration.between(baseTimeRange.first, baseTimeRange.second) else Duration.ofHours(2)
                val newDuration = Duration.between(newStart, newEnd).coerceAtPositive()

                val shiftedAlarms = pillar.alarms.map { alarm ->
                    val baseRange = baseTimeRange ?: (LocalTime.of(7,0) to LocalTime.of(9,0))
                    val alarmOffsetFromStart = Duration.between(baseRange.first, alarm.time)
                    val ratio = if (baseDuration.seconds > 0) alarmOffsetFromStart.seconds.toDouble() / baseDuration.seconds.toDouble() else 0.0
                    val newAlarmTime = newStart.plusSeconds((newDuration.seconds * ratio).toLong())
                    alarm.copy(time = newAlarmTime)
                }

                pillar.copy(
                    alarms = shiftedAlarms,
                    timeRange = "${newStart.format(formatter)} - ${newEnd.format(formatter)}"
                )
            } else if (config.autoShiftPillarsWithWakeUp) {
                val shiftedAlarms = pillar.alarms.map { alarm ->
                    alarm.copy(time = alarm.time.plus(offset))
                }
                val (start, end) = pillar.parseTimeRange() ?: (LocalTime.of(7,0) to LocalTime.of(9,0))
                val shiftedStart = start.plus(offset)
                val shiftedEnd = end.plus(offset)

                pillar.copy(
                    alarms = shiftedAlarms,
                    timeRange = "${shiftedStart.format(formatter)} - ${shiftedEnd.format(formatter)}"
                )
            } else {
                pillar
            }
        }
    }

    private fun Duration.coerceAtPositive(): Duration = if (this.isNegative || this.isZero) Duration.ofMinutes(30) else this
}
