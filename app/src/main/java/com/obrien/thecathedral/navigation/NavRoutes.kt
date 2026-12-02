package com.obrien.thecathedral.navigation

import kotlinx.serialization.Serializable

@Serializable
object HomeRoute

@Serializable
object ScheduleRoute

@Serializable
data class FocusRoute(
    val entryId: String? = null,
    val pillarId: String = "awakening",
    val taskTitle: String? = null,
    val durationMinutes: Int? = null,
    val autoStart: Boolean = true
)

@Serializable
object FocusModeRoute

@Serializable
object JournalRoute

@Serializable
object PhilosophyRoute

@Serializable
object SkillTreeRoute

@Serializable
object WeeklyReviewRoute

@Serializable
object SettingsRoute

@Serializable
object WeeklyIntentionRoute
