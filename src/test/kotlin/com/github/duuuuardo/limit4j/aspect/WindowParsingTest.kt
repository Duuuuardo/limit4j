package com.github.duuuuardo.limit4j.aspect

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Method

class WindowParsingTest {

    @Test
    fun `should parse seconds`() {
        assertEquals(30L, parseWindow("30s"))
    }

    @Test
    fun `should parse minutes`() {
        assertEquals(60L, parseWindow("1m"))
        assertEquals(300L, parseWindow("5m"))
    }

    @Test
    fun `should parse hours`() {
        assertEquals(3600L, parseWindow("1h"))
    }

    @Test
    fun `should parse days`() {
        assertEquals(86400L, parseWindow("1d"))
    }

    @Test
    fun `should reject invalid format`() {
        val ex = assertThrows(InvocationTargetException::class.java) {
            parseWindow("abc")
        }
        assertEquals(IllegalArgumentException::class.java, ex.cause!!::class.java)
    }

    @Test
    fun `should reject invalid unit`() {
        val ex = assertThrows(InvocationTargetException::class.java) {
            parseWindow("10x")
        }
        assertEquals(IllegalArgumentException::class.java, ex.cause!!::class.java)
    }

    private fun parseWindow(window: String): Long {
        val method: Method = RateLimitAspect::class.java.getDeclaredMethod("parseWindow", String::class.java)
        method.isAccessible = true
        val instance = RateLimitAspect::class.java.getDeclaredConstructor(
            com.github.duuuuardo.limit4j.backend.RateLimitBackend::class.java,
            com.github.duuuuardo.limit4j.config.RateLimitProperties::class.java
        ).newInstance(
            com.github.duuuuardo.limit4j.backend.InMemoryRateLimitBackend(),
            com.github.duuuuardo.limit4j.config.RateLimitProperties()
        )
        return method.invoke(instance, window) as Long
    }
}
