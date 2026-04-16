package com.github.duuuuardo.limit4j.resolver

import jakarta.servlet.http.HttpServletRequest
import org.aspectj.lang.JoinPoint
import org.aspectj.lang.reflect.MethodSignature
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`

object TestContextFactory {

    fun create(
        methodName: String = "testMethod",
        parameterNames: Array<String>? = emptyArray(),
        args: Array<Any?> = emptyArray(),
        request: HttpServletRequest? = null,
        spelExpression: String = ""
    ): KeyResolverContext {
        val joinPoint = mock(JoinPoint::class.java)
        val signature = mock(MethodSignature::class.java)

        `when`(signature.name).thenReturn(methodName)
        `when`(signature.parameterNames).thenReturn(parameterNames)
        `when`(signature.declaringType).thenReturn(TestContextFactory::class.java as Class<*>)
        `when`(joinPoint.args).thenReturn(args)
        `when`(joinPoint.signature).thenReturn(signature)

        return KeyResolverContext(
            joinPoint = joinPoint,
            methodSignature = signature,
            request = request,
            spelExpression = spelExpression
        )
    }
}
