package com.obrien.core.model

import kotlinx.serialization.Serializable
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

@Serializable
data class WeeklyIntention(
    val weekStartDate: String = "",
    val weeklyAim: String = "",
    val techneFocus: String = "",
    val historiaBook: String = "",
    val historiaResearch: String = "",
    val gymnosFocus: String = "",
    val sophiaTheme: String = "",
    val subjectFocus: String = "",
    val bodyFocus: String = "",
    val characterAim: String = "",
    // Quest of the Week — "things to try", free-text, comma-separated or plain
    val explorations: String = "",
    // The Hours — structural vows for the week's day (blank = undeclared).
    // Old saves deserialize cleanly: kotlinx.serialization fills defaults.
    val targetWakeTime: String = "",
    val targetSleepTime: String = "",
    val dailyFocusHours: Float = 0f,
    val amplifiedPillarIds: List<String> = emptyList(),
    val historiaTotalPages: Int = 0,
    val historiaCurrentPage: Int = 0,
    val historiaWeeklyPageTarget: Int = 0,
    val historiaPagesReadThisWeek: Int = 0
) {
    val hasActiveBook: Boolean
        get() = historiaBook.isNotBlank()

    val weeklyBookProgressFraction: Float
        get() = if (historiaWeeklyPageTarget > 0) (historiaPagesReadThisWeek.toFloat() / historiaWeeklyPageTarget).coerceIn(0f, 1f) else 0f

    val overallBookProgressFraction: Float
        get() = if (historiaTotalPages > 0) (historiaCurrentPage.toFloat() / historiaTotalPages).coerceIn(0f, 1f) else 0f

    val bookProgressFraction: Float
        get() = overallBookProgressFraction

    val remainingPages: Int
        get() = (historiaTotalPages - historiaCurrentPage).coerceAtLeast(0)

    val isBookCompleted: Boolean
        get() = historiaTotalPages > 0 && historiaCurrentPage >= historiaTotalPages

    val displayRuleLine: String
        get() {
            if (weeklyAim.isNotBlank()) return weeklyAim
            return pillarVows().firstOrNull()?.second ?: "Protect your focus and honor the Sacred Pillars."
        }

    fun pillarVows(): List<Pair<String, String>> {
        val vows = mutableListOf<Pair<String, String>>()
        if (techneFocus.isNotBlank()) vows.add("TECHNE" to techneFocus)
        val historiaText = listOf(historiaBook, historiaResearch).filter { it.isNotBlank() }.joinToString(" · ")
        if (historiaText.isNotBlank()) vows.add("HISTORIA" to historiaText)
        if (gymnosFocus.isNotBlank()) vows.add("GYMNOS" to gymnosFocus)
        if (sophiaTheme.isNotBlank()) vows.add("SOPHIA" to sophiaTheme)
        return vows
    }

    val hasAnyFocus: Boolean
        get() = listOf(
            weeklyAim, techneFocus, historiaBook, historiaResearch,
            gymnosFocus, sophiaTheme, subjectFocus, bodyFocus, characterAim,
            explorations, targetWakeTime, targetSleepTime
        ).any { it.isNotBlank() } || dailyFocusHours > 0f || amplifiedPillarIds.isNotEmpty()

    fun isActiveForCurrentWeek(): Boolean {
        if (weekStartDate.isBlank() || !hasAnyFocus) return false
        return weekStartDate == currentWeekStart()
    }

    companion object {
        fun currentWeekStart(): String =
            LocalDate.now()
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                .toString()

        fun nextWeekStart(): String =
            LocalDate.now()
                .with(TemporalAdjusters.next(DayOfWeek.MONDAY))
                .toString()

        /**
         * The week a newly saved intention belongs to.
         * On Sunday, planning happens for the week that begins tomorrow —
         * stamping the current (ending) week would silently expire overnight.
         */
        fun weekStartForSave(): String =
            if (LocalDate.now().dayOfWeek == DayOfWeek.SUNDAY) nextWeekStart()
            else currentWeekStart()

        fun emptyForCurrentWeek(): WeeklyIntention =
            WeeklyIntention(weekStartDate = weekStartForSave())
    }
}
