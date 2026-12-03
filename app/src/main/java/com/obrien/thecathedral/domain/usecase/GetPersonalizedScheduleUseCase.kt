package com.obrien.thecathedral.domain.usecase

import com.obrien.core.data.ScheduleRepository
import com.obrien.core.model.Pillar
import com.obrien.core.model.RuleOfLifeConfig
import com.obrien.core.model.WeeklyIntention
import com.obrien.thecathedral.data.DayScheduler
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
        val globalOffset = Duration.between(defaultWake, config.wakeUpTime)
        val formatter = DateTimeFormatter.ofPattern("HH:mm")

        return pillars.map { pillar ->
            val customWindow = config.customPillarWindows[pillar.id.lowercase()]
            val baseTimeRange = pillar.parseTimeRange()
            val baseStart = baseTimeRange?.first ?: LocalTime.of(7, 0)

            if (customWindow != null) {
                val newStart = customWindow.startTime
                val newEnd = customWindow.endTime
                val delta = Duration.between(baseStart, newStart)

                val shiftedAlarms = pillar.alarms.map { alarm ->
                    alarm.copy(time = alarm.time.plus(delta))
                }

                pillar.copy(
                    alarms = shiftedAlarms,
                    timeRange = "${newStart.format(formatter)} - ${newEnd.format(formatter)}"
                )
            } else if (config.autoShiftPillarsWithWakeUp) {
                val shiftedAlarms = pillar.alarms.map { alarm ->
                    alarm.copy(time = alarm.time.plus(globalOffset))
                }
                val (start, end) = baseTimeRange ?: (LocalTime.of(7,0) to LocalTime.of(9,0))
                val shiftedStart = start.plus(globalOffset)
                val shiftedEnd = end.plus(globalOffset)

                pillar.copy(
                    alarms = shiftedAlarms,
                    timeRange = "${shiftedStart.format(formatter)} - ${shiftedEnd.format(formatter)}"
                )
            } else {
                pillar
            }
        }
    }
}
