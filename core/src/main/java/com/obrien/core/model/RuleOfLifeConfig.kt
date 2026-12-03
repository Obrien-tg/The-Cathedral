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
    val pillarDurationsMinutes: Map<String, Int> = mapOf(
        "awakening" to 30,
        "forge" to 270,
        "archive" to 90,
        "afternoon_grind" to 150,
        "arena" to 120,
        "sanctuary" to 240
    ),
    val customPillarWindows: Map<String, PillarTimeWindow> = emptyMap()
) {
    val wakeUpTime: LocalTime
        get() = LocalTime.of(wakeUpHour, wakeUpMinute)

    companion object {
        fun default(): RuleOfLifeConfig = RuleOfLifeConfig()

        fun presetStandard(): RuleOfLifeConfig = RuleOfLifeConfig(
            wakeUpHour = 7,
            wakeUpMinute = 0,
            pillarDurationsMinutes = mapOf(
                "awakening" to 30,
                "forge" to 270,
                "archive" to 90,
                "afternoon_grind" to 150,
                "arena" to 120,
                "sanctuary" to 240
            )
        )

        fun presetEarlyVigil(): RuleOfLifeConfig = RuleOfLifeConfig(
            wakeUpHour = 5,
            wakeUpMinute = 30,
            pillarDurationsMinutes = mapOf(
                "awakening" to 30,
                "forge" to 300,
                "archive" to 90,
                "afternoon_grind" to 120,
                "arena" to 90,
                "sanctuary" to 210
            )
        )

        fun presetRestoration(): RuleOfLifeConfig = RuleOfLifeConfig(
            wakeUpHour = 8,
            wakeUpMinute = 0,
            pillarDurationsMinutes = mapOf(
                "awakening" to 30,
                "forge" to 240,
                "archive" to 120,
                "afternoon_grind" to 120,
                "arena" to 90,
                "sanctuary" to 210
            )
        )
    }
}
