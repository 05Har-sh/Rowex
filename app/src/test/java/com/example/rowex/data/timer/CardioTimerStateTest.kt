package com.example.rowex.data.timer

import org.junit.Assert.assertEquals
import org.junit.Test

class CardioTimerStateTest {

    @Test
    fun `running cardio timer calculates elapsed duration from monotonic timestamps`() {
        val timer = CardioTimerState(
            isRunning = true,
            startedElapsedRealtimeMs = 1_000L,
            accumulatedSecs = 7
        )

        assertEquals(12, timer.currentElapsedSecs(nowElapsedRealtimeMs = 6_100L))
        assertEquals(7, timer.currentElapsedSecs(nowElapsedRealtimeMs = 500L))
    }
}
