package org.mobile.resort.navigation

internal data class MessageTimeline(
    val messages: List<ChatMessage> = emptyList(),
    val contiguous: Int? = null,
) {
    val hasGap: Boolean
        get() = contiguous?.let { latest -> messages.any { it.seq > latest } } == true

    fun withInitialPage(page: List<ChatMessage>): MessageTimeline {
        val precedingSeq = page.minOfOrNull { it.seq - 1 } ?: 0
        return copy(contiguous = precedingSeq).merge(page)
    }

    fun merge(incoming: List<ChatMessage>): MessageTimeline {
        val merged = (messages + incoming).distinctBy { it.id }.sortedBy { it.seq }
        var cursor = contiguous ?: return copy(messages = merged)
        for (message in merged) {
            if (message.seq > cursor + 1) break
            if (message.seq == cursor + 1) cursor++
        }
        return MessageTimeline(merged, cursor)
    }
}
