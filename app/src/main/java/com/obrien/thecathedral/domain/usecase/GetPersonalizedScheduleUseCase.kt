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
            val wakeStr = if (intention.targetWakeTime.isNotBlank() && !config.autoShiftPillarsWithWakeUp) {
                intention.targetWakeTime
            } else {
                String.format(Locale.getDefault(), "%02d:%02d", config.wakeUpHour, config.wakeUpMinute)
            }

            val effectiveIntention = intention.copy(targetWakeTime = wakeStr)

            val basePillars = if (DayScheduler.hasStructuralPlan(effectiveIntention)) {
                when (val result = DayScheduler.build(effectiveIntention)) {
                    is DayScheduler.Result.Schedule -> result.pillars
                    is DayScheduler.Result.Invalid -> ScheduleShaper.shape(effectiveIntention)
                }
            } else {
                ScheduleShaper.shape(effectiveIntention)
            }

            applyCustomWindows(basePillars, config)
        } catch (_: Exception) {
            ScheduleData.pillars
        }
    }

    private fun applyCustomWindows(pillars: List<Pillar>, config: RuleOfLifeConfig): List<Pillar> {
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
            } else {
                pillar
            }
        }
    }
}
