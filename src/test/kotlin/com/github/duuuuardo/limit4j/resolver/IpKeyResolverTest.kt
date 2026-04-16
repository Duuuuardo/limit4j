package com.github.duuuuardo.limit4j.resolver

import jakarta.servlet.http.HttpServletRequest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`

class IpKeyResolverTest {

    @Test
    fun `should resolve from remoteAddr`() {
        val request = mock(HttpServletRequest::class.java)
        `when`(request.remoteAddr).thenReturn("192.168.1.1")

        val context = TestContextFactory.create("test", request = request)
        val key = IpKeyResolver().resolve(context)

        assertEquals("ip:192.168.1.1", key)
    }

    @Test
    fun `should prefer X-Forwarded-For header`() {
        val request = mock(HttpServletRequest::class.java)
        `when`(request.getHeader("X-Forwarded-For")).thenReturn("10.0.0.1, 10.0.0.2")
        `when`(request.remoteAddr).thenReturn("192.168.1.1")

        val context = TestContextFactory.create("test", request = request)
        val key = IpKeyResolver().resolve(context)

        assertEquals("ip:10.0.0.1", key)
    }

    @Test
    fun `should fallback to X-Real-IP`() {
        val request = mock(HttpServletRequest::class.java)
        `when`(request.getHeader("X-Real-IP")).thenReturn("172.16.0.1")
        `when`(request.remoteAddr).thenReturn("192.168.1.1")

        val context = TestContextFactory.create("test", request = request)
        val key = IpKeyResolver().resolve(context)

        assertEquals("ip:172.16.0.1", key)
    }
}
