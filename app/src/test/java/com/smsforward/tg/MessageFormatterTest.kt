package com.smsforward.tg

import org.junit.Assert.assertTrue
import org.junit.Test

class MessageFormatterTest {
    @Test
    fun includesSenderAndBody() {
        val text = formatForwardedMessage("+79001112233", "test body", 0L)
        assertTrue(text.contains("+79001112233"))
        assertTrue(text.contains("test body"))
    }
}
