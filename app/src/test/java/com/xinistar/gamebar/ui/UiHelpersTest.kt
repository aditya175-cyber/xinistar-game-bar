package com.xinistar.gamebar.ui

import com.xinistar.gamebar.ui.history.splitDuration
import org.junit.Assert.assertEquals
import org.junit.Test

class UiHelpersTest {
    @Test
    fun `durasi dipecah jam dan menit, minimal satu menit`() {
        assertEquals(2L to 15L, splitDuration(135 * 60_000L))
        assertEquals(0L to 5L, splitDuration(5 * 60_000L + 30_000L))
        assertEquals(0L to 1L, splitDuration(10_000L))
    }
}
