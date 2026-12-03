package com.obrien.thecathedral.model

import com.obrien.core.model.WeeklyIntention

data class PillarDefinition(
    val id: String,
    val title: String,
    val purpose: String,
    val meaning: String,
    val recordHint: String
)

object PillarCodex {
    val pillars = listOf(
        PillarDefinition(
            id = "awakening",
            title = "THE AWAKENING",
            purpose = "Ignition & Grounding",
            meaning = "Seize the dawn without hesitation.",
            recordHint = "Inscribe a morning reflection or wake ritual..."
        ),
        PillarDefinition(
            id = "forge",
            title = "THE FORGE · TECHNE",
            purpose = "Deep Engineering & Craft",
            meaning = "Unbroken focus in service of absolute mastery.",
            recordHint = "Inscribe deep work milestones, code shipped, or theory proofs..."
        ),
        PillarDefinition(
            id = "archive",
            title = "THE ARCHIVE · HISTORIA",
            purpose = "Primary Sources & Historical Evidence",
            meaning = "Study the past to defend the dignity of free men.",
            recordHint = "Inscribe passages read, historical notes, or primary evidence..."
        ),
        PillarDefinition(
            id = "afternoon_grind",
            title = "THE AFTERNOON GRIND",
            purpose = "Execution & Logistics",
            meaning = "Dispatch administrative friction with silent efficiency.",
            recordHint = "Inscribe completed duties, resolved bugs, or task notes..."
        ),
        PillarDefinition(
            id = "arena",
            title = "THE ARENA · GYMNOS",
            purpose = "Physical Fortitude & Strength",
            meaning = "Forge a body capable of enduring the mind's decree.",
            recordHint = "Inscribe physical feats, training logs, or bodily status..."
        ),
        PillarDefinition(
            id = "sanctuary",
            title = "THE SANCTUARY · SOPHIA",
            purpose = "Digital Sunset & Quiet Contemplation",
            meaning = "Guard your rest, silence digital noise, cultivate wisdom.",
            recordHint = "Inscribe evening thoughts, philosophy notes, or quiet vows..."
        )
    )

    fun getById(id: String): PillarDefinition? = pillars.find { it.id.equals(id, ignoreCase = true) }

    fun getVowForPillar(pillarId: String, intention: WeeklyIntention): String? = when (pillarId.lowercase()) {
        "awakening" -> intention.weeklyAim.ifBlank { null }
        "forge" -> intention.techneFocus.ifBlank { null }
        "archive" -> {
            val book = intention.historiaBook.trim()
            val research = intention.historiaResearch.trim()
            when {
                book.isNotBlank() && research.isNotBlank() -> "$book · $research"
                book.isNotBlank() -> book
                research.isNotBlank() -> research
                else -> null
            }
        }
        "arena" -> intention.gymnosFocus.ifBlank { null }
        "sanctuary" -> intention.sophiaTheme.ifBlank { null }
        else -> null
    }
}
