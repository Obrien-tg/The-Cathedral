package com.obrien.core.focus

import com.obrien.core.model.Pillar
import com.obrien.core.model.PillarStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.time.LocalTime
import java.time.format.DateTimeFormatter

data class PillarProgressState(
    val pillarId: String,
    val status: PillarStatus,
    val fillFraction: Float,       // 0.0f (empty) to 1.0f (full)
    val remainingMillis: Long,
    val isTransitionMoment: Boolean = false
)

object PillarProgressEngine {

    fun calculateProgress(
        pillar: Pillar,
        now: LocalTime = LocalTime.now()
    ): PillarProgressState {
        val times = parseTimeRange(pillar.timeRange)
            ?: return PillarProgressState(
                pillarId = pillar.id,
                status = PillarStatus.PENDING,
                fillFraction = 0f,
                remainingMillis = 0L
            )

        val (start, end) = times
        val nowSec = now.toSecondOfDay()
        val startSec = start.toSecondOfDay()
        val endSec = end.toSecondOfDay()

        return when {
            nowSec < startSec -> {
                PillarProgressState(
                    pillarId = pillar.id,
                    status = PillarStatus.PENDING,
                    fillFraction = 0f,
                    remainingMillis = ((startSec - nowSec) * 1000L)
                )
            }
            nowSec >= endSec -> {
                PillarProgressState(
                    pillarId = pillar.id,
                    status = PillarStatus.COMPLETE,
                    fillFraction = 1f,
                    remainingMillis = 0L
                )
            }
            else -> {
                val duration = (endSec - startSec).toFloat()
                val elapsed = (nowSec - startSec).toFloat()
                val fraction = if (duration > 0) (elapsed / duration).coerceIn(0f, 1f) else 1f
                val remaining = ((endSec - nowSec) * 1000L).coerceAtLeast(0L)
                PillarProgressState(
                    pillarId = pillar.id,
                    status = PillarStatus.ACTIVE,
                    fillFraction = fraction,
                    remainingMillis = remaining
                )
            }
        }
    }

    fun observePillarProgress(
        pillar: Pillar,
        periodMillis: Long = 1000L
    ): Flow<PillarProgressState> = flow {
        var wasActive = false

        while (true) {
            val progress = calculateProgress(pillar)
            val isTransition = wasActive && progress.status == PillarStatus.COMPLETE
            wasActive = progress.status == PillarStatus.ACTIVE

            emit(progress.copy(isTransitionMoment = isTransition))
            delay(periodMillis)
        }
    }

    private fun parseTimeRange(timeRange: String): Pair<LocalTime, LocalTime>? {
        return try {
            val parts = timeRange.split("-", "–").map { it.trim() }
            if (parts.size != 2) return null
            val formatter = DateTimeFormatter.ofPattern("[H:mm][HH:mm][h:mm a][hh:mm a]")
            val start = LocalTime.parse(parts[0], formatter)
            val end = LocalTime.parse(parts[1], formatter)
            start to end
        } catch (_: Exception) {
            null
        }
    }
}
