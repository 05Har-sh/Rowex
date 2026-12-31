package com.example.rowex.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class UsernameTest {

    @Test
    fun `username generation removes whitespace and punctuation without a fixed suffix`() {
        assertEquals("harshrowex", usernameFromName("Harsh Rowex!"))
        assertEquals("", usernameFromName("  "))
    }
}
