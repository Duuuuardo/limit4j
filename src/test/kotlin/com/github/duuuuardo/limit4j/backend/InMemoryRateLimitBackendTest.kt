package com.github.duuuuardo.limit4j.backend

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class InMemoryRateLimitBackendTest {

    private lateinit var backend: InMemoryRateLimitBackend

    @BeforeEach
    fun setUp() {
        backend = InMemoryRateLimitBackend()
    }

    @Test
    fun `should allow requests within limit`() {
        repeat(5) { i ->
            val result = backend.tryConsume("test-key", 5, 60)
            assertTrue(result.allowed, "Request ${i + 1} should be allowed")
            assertEquals(5, result.limit)
            assertEquals(5 - (i + 1), result.remaining)
        }
    }

    @Test
    fun `should reject requests exceeding limit`() {
        repeat(3) {
            backend.tryConsume("test-key", 3, 60)
        }

        val result = backend.tryConsume("test-key", 3, 60)
        assertFalse(result.allowed)
        assertEquals(0, result.remaining)
    }

    @Test
    fun `should track keys independently`() {
        repeat(3) {
            backend.tryConsume("key-a", 3, 60)
        }

        val result = backend.tryConsume("key-b", 3, 60)
        assertTrue(result.allowed)
        assertEquals(2, result.remaining)
    }

    @Test
    fun `should expire old entries outside window`() {
        val shortWindow = 1L

        repeat(3) {
            backend.tryConsume("test-key", 3, shortWindow)
        }

        val rejected = backend.tryConsume("test-key", 3, shortWindow)
        assertFalse(rejected.allowed)

        Thread.sleep(1100)

        val allowed = backend.tryConsume("test-key", 3, shortWindow)
        assertTrue(allowed.allowed)
    }

    @Test
    fun `should return correct reset epoch`() {
        val result = backend.tryConsume("test-key", 10, 60)
        val now = System.currentTimeMillis() / 1000
        assertTrue(result.resetEpochSeconds >= now + 59)
        assertTrue(result.resetEpochSeconds <= now + 61)
    }
}
