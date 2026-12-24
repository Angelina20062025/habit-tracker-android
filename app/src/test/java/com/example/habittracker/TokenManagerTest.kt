package com.example.habittracker

import com.example.habittracker.network.TokenManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TokenManagerTest {

    @Test
    fun tokenInitiallyNull() {
        TokenManager.token = null
        assertNull(TokenManager.token)
    }

    @Test
    fun tokenCanBeSetAndRead() {
        TokenManager.token = "abc.def.ghi"
        assertEquals("abc.def.ghi", TokenManager.token)
    }

    @Test
    fun tokenCanBeCleared() {
        TokenManager.token = "some-token"
        TokenManager.token = null
        assertNull(TokenManager.token)
    }
}