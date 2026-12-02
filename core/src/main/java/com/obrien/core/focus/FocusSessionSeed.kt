package com.obrien.core.focus

import kotlinx.serialization.Serializable

@Serializable
data class FocusSessionSeed(
    val entryId: String? = null,
    val taskTitle: String,
    val pillarId: String,
    val durationMinutes: Int = 25,
    val autoStart: Boolean = true
)
