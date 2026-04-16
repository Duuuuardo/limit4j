package com.github.duuuuardo.limit4j.resolver

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class GlobalKeyResolverTest {

    @Test
    fun `should produce key containing class and method name`() {
        val resolver = GlobalKeyResolver()
        val context = TestContextFactory.create("testMethod")
        val key = resolver.resolve(context)
        assertTrue(key.startsWith("global:"))
        assertTrue(key.contains("testMethod"))
    }
}
