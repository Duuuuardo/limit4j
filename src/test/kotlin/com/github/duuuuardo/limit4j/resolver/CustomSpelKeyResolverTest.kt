package com.github.duuuuardo.limit4j.resolver

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class CustomSpelKeyResolverTest {

    @Test
    fun `should resolve SpEL expression from method arguments`() {
        val context = TestContextFactory.create(
            parameterNames = arrayOf("userId"),
            args = arrayOf("user-42"),
            spelExpression = "#userId"
        )

        val key = CustomSpelKeyResolver().resolve(context)
        assertEquals("custom:user-42", key)
    }

    @Test
    fun `should resolve nested field access`() {
        val order = mapOf("customerId" to "cust-99")
        val context = TestContextFactory.create(
            parameterNames = arrayOf("order"),
            args = arrayOf(order),
            spelExpression = "#order['customerId']"
        )

        val key = CustomSpelKeyResolver().resolve(context)
        assertEquals("custom:cust-99", key)
    }
}
