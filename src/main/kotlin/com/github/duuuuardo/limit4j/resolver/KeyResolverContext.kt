package com.github.duuuuardo.limit4j.resolver

import jakarta.servlet.http.HttpServletRequest
import org.aspectj.lang.JoinPoint
import org.aspectj.lang.reflect.MethodSignature

data class KeyResolverContext(
    val joinPoint: JoinPoint,
    val methodSignature: MethodSignature,
    val request: HttpServletRequest?,
    val spelExpression: String = ""
)
