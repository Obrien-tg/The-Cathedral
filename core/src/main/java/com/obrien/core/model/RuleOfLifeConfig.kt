package com.obrien.core.model

import kotlinx.serialization.Serializable
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Serializable
data class PillarTimeWindow(
    val startHour: Int,
    val startMinute: Int,
    val endHour: Int,
    val endMinute: Int
) {
    val startTime: LocalTime
        get() = LocalTime.of(startHour, startMinute)

    val endTime: LocalTime
        get() = LocalTime.of(endHour, endMinute)

    val timeRangeString: String
        get() = String.format(Locale.getDefault(), "%02d:%02d - %02d:%02d", startHour, startMinute, endHour, endMinute)
}

@Serializable
data class RuleOfLifeConfig(
    val wakeUpHour: Int = 7,
    val wakeUpMinute: Int = 0,
    val autoShiftPillarsWithWakeUp: Boolean = true,
    val customPillarWindows: Map<String, PillarTimeWindow> = emptyMap()
) {
    val wakeUpTime: LocalTime
        get() = LocalTime.of(wakeUpHour, wakeUpMinute)

    companion object {
        fun default(): RuleOfLifeConfig = RuleOfLifeConfig()
    }
}
