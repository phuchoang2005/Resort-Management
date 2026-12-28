package org.mobile.resort.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MessageTimelineTest {
    @Test
    fun cursorDoesNotAdvanceAcrossGapAndDuplicateIsIgnored() {
        val initial = MessageTimeline().withInitialPage(listOf(message(10)))
        val gap = initial.merge(listOf(message(12)))
        assertEquals(10, gap.contiguous)
        assertTrue(gap.hasGap)
        val recovered = gap.merge(listOf(message(11), message(12)))
        assertEquals(12, recovered.contiguous)
        assertFalse(recovered.hasGap)
        assertEquals(listOf(10, 11, 12), recovered.messages.map { it.seq })
    }

    private fun message(seq: Int) =
        ChatMessage("message-$seq", "thread", seq, "sender", null, emptyList(), "2027-01-15T00:00:00Z")
}
