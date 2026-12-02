package com.obrien.core.util

data class ParsedToken(
    val rawToken: String,
    val startIndex: Int,
    val endIndex: Int
)

data class SmartInputResult(
    val originalText: String,
    val cleanText: String,
    val parsedTime: String? = null,            // e.g. "14:00"
    val parsedDurationMinutes: Int? = null,     // e.g. 45
    val matchedPillarId: String? = null,        // e.g. "deep_work"
    val wikiLinks: List<String> = emptyList(),  // e.g. ["Stoicism", "The Odyssey"]
    val tokens: List<ParsedToken> = emptyList()
)

object SmartInputParser {

    private val TIME_REGEX = Regex("""(?i)\b(?:at\s+)?([0-1]?[0-9]|2[0-3]):([0-5][0-9])\b|\b(?:at\s+)?(1[0-2]|[1-9])\s*(am|pm)\b""")
    private val DURATION_REGEX = Regex("""(?i)\b(?:for\s+)?(\d+)\s*(m|min|mins|minutes|h|hr|hrs|hours)\b""")
    private val WIKI_LINK_REGEX = Regex("""\[\[(.*?)\]\]""")

    private val PILLAR_KEYWORDS = mapOf(
        "awakening" to "awakening",
        "morning" to "awakening",
        "deep work" to "deep_work",
        "study" to "deep_work",
        "work" to "deep_work",
        "coding" to "deep_work",
        "creation" to "creation",
        "creative" to "creation",
        "sanctuary" to "sanctuary",
        "evening" to "sanctuary",
        "rest" to "sanctuary",
        "contemplation" to "contemplation",
        "philosophy" to "contemplation",
        "physical" to "physical",
        "gym" to "physical",
        "body" to "physical"
    )

    fun parse(input: String): SmartInputResult {
        if (input.isBlank()) {
            return SmartInputResult(originalText = input, cleanText = "")
        }

        val tokens = mutableListOf<ParsedToken>()
        var parsedTime: String? = null
        var parsedDuration: Int? = null
        var matchedPillarId: String? = null
        val wikiLinks = mutableListOf<String>()

        // Parse Wiki Links [[...]]
        val wikiMatches = WIKI_LINK_REGEX.findAll(input)
        for (match in wikiMatches) {
            val linkText = match.groupValues[1]
            wikiLinks.add(linkText)
            tokens.add(
                ParsedToken(
                    rawToken = match.value,
                    startIndex = match.range.first,
                    endIndex = match.range.last + 1
                )
            )
        }

        // Parse Time
        val timeMatch = TIME_REGEX.find(input)
        if (timeMatch != null) {
            tokens.add(
                ParsedToken(
                    rawToken = timeMatch.value,
                    startIndex = timeMatch.range.first,
                    endIndex = timeMatch.range.last + 1
                )
            )
            parsedTime = formatTimeMatch(timeMatch)
        }

        // Parse Duration
        val durationMatch = DURATION_REGEX.find(input)
        if (durationMatch != null) {
            tokens.add(
                ParsedToken(
                    rawToken = durationMatch.value,
                    startIndex = durationMatch.range.first,
                    endIndex = durationMatch.range.last + 1
                )
            )
            val num = durationMatch.groupValues[1].toIntOrNull() ?: 0
            val unit = durationMatch.groupValues[2].lowercase()
            parsedDuration = if (unit.startsWith("h")) num * 60 else num
        }

        // Parse Pillar Keywords
        val lowercaseInput = input.lowercase()
        for ((keyword, pillarId) in PILLAR_KEYWORDS) {
            if (lowercaseInput.contains(keyword)) {
                matchedPillarId = pillarId
                val idx = lowercaseInput.indexOf(keyword)
                tokens.add(
                    ParsedToken(
                        rawToken = input.substring(idx, idx + keyword.length),
                        startIndex = idx,
                        endIndex = idx + keyword.length
                    )
                )
                break
            }
        }

        // Clean Text by removing matched token substrings
        var clean = input
        for (token in tokens) {
            clean = clean.replace(token.rawToken, "")
        }
        clean = clean.replace(Regex("""\s+"""), " ").trim()

        return SmartInputResult(
            originalText = input,
            cleanText = clean,
            parsedTime = parsedTime,
            parsedDurationMinutes = parsedDuration,
            matchedPillarId = matchedPillarId,
            wikiLinks = wikiLinks,
            tokens = tokens
        )
    }

    private fun formatTimeMatch(match: MatchResult): String? {
        return try {
            val fullMatch = match.value.lowercase().removePrefix("at").trim()
            if (fullMatch.contains("am") || fullMatch.contains("pm")) {
                val isPm = fullMatch.contains("pm")
                val hourStr = fullMatch.replace("am", "").replace("pm", "").trim()
                var hour = hourStr.toIntOrNull() ?: return null
                if (isPm && hour < 12) hour += 12
                if (!isPm && hour == 12) hour = 0
                String.format("%02d:00", hour)
            } else {
                val parts = fullMatch.split(":")
                val h = parts[0].toInt()
                val m = parts[1].toInt()
                String.format("%02d:%02d", h, m)
            }
        } catch (_: Exception) {
            null
        }
    }
}
