package com.smsforward.tg

import org.junit.Assert.assertTrue
import org.junit.Test

class MessageFormatterTest {
    @Test
    fun includesSenderToLabelAndBody() {
        val text = formatForwardedMessage("+79001112233", "SIM 1", "test body", 0L)
        assertTrue(text.contains("+79001112233"))
        assertTrue(text.contains("SIM 1"))
        assertTrue(text.contains("test body"))
    }
}
