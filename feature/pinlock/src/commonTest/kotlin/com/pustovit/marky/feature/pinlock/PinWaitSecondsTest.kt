package com.pustovit.marky.feature.pinlock

import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlin.test.Test

class PinWaitSecondsTest {
    @Test
    fun `remaining milliseconds round up to a second and zero is not a wait`() {
        listOf(
            0L to 0,
            1L to 1,
            999L to 1,
            1_000L to 1,
            1_001L to 2,
            12_000L to 12,
            12_001L to 13,
        ).forEach { (remaining, seconds) ->
            assertThat(pinWaitSeconds(remaining, 0L), name = "remaining=$remaining")
                .isEqualTo(seconds)
        }
        assertThat(pinWaitSeconds(999L, 1_000L)).isEqualTo(0)
    }

    @Test
    fun `a span that does not fit in a long still reports a wait`() {
        assertThat(pinWaitSeconds(Long.MAX_VALUE, Long.MIN_VALUE)).isEqualTo(Int.MAX_VALUE)
        assertThat(pinWaitSeconds(Long.MAX_VALUE, -1L)).isEqualTo(Int.MAX_VALUE)
    }
}
