package com.github.duuuuardo.limit4j.aspect

import com.github.duuuuardo.limit4j.annotation.KeyType
import com.github.duuuuardo.limit4j.annotation.RateLimit
import com.github.duuuuardo.limit4j.backend.RateLimitBackend
import com.github.duuuuardo.limit4j.config.RateLimitProperties
import com.github.duuuuardo.limit4j.exception.RateLimitExceededException
import com.github.duuuuardo.limit4j.resolver.*
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.aspectj.lang.ProceedingJoinPoint
import org.aspectj.lang.annotation.Around
import org.aspectj.lang.annotation.Aspect
import org.aspectj.lang.reflect.MethodSignature
import org.springframework.web.context.request.RequestContextHolder
import org.springframework.web.context.request.ServletRequestAttributes
import java.time.Instant

@Aspect
class RateLimitAspect(
    private val backend: RateLimitBackend,
    private val properties: RateLimitProperties
) {

    private val resolvers = mapOf(
        KeyType.IP to IpKeyResolver(),
        KeyType.USER to UserKeyResolver(),
        KeyType.USER_AND_IP to UserAndIpKeyResolver(),
        KeyType.CUSTOM to CustomSpelKeyResolver(),
        KeyType.GLOBAL to GlobalKeyResolver()
    )

    @Around("@annotation(rateLimit)")
    fun enforce(joinPoint: ProceedingJoinPoint, rateLimit: RateLimit): Any? {
        val windowSeconds = parseWindow(rateLimit.window)
        val methodSignature = joinPoint.signature as MethodSignature
        val request = currentRequest()

        val context = KeyResolverContext(
            joinPoint = joinPoint,
            methodSignature = methodSignature,
            request = request,
            spelExpression = rateLimit.key
        )

        val resolver = resolvers[rateLimit.keys]
            ?: throw IllegalArgumentException("Unsupported key type: ${rateLimit.keys}")

        val methodKey = "${methodSignature.declaringType.simpleName}.${methodSignature.name}"
        val resolvedKey = "$methodKey:${resolver.resolve(context)}"

        val result = backend.tryConsume(resolvedKey, rateLimit.requests, windowSeconds)

        if (properties.includeHeaders) {
            currentResponse()?.let { response ->
                response.setIntHeader("X-RateLimit-Limit", result.limit)
                response.setIntHeader("X-RateLimit-Remaining", result.remaining)
                response.setHeader("X-RateLimit-Reset", result.resetEpochSeconds.toString())
            }
        }

        if (!result.allowed) {
            val retryAfter = maxOf(0, result.resetEpochSeconds - Instant.now().epochSecond)
            val message = rateLimit.message.ifBlank {
                "Rate limit exceeded. Try again in $retryAfter seconds."
            }
            throw RateLimitExceededException(retryAfter, message)
        }

        return joinPoint.proceed()
    }

    private fun parseWindow(window: String): Long {
        val value = window.dropLast(1).toLongOrNull()
            ?: throw IllegalArgumentException("Invalid window format: $window")

        return when (window.last()) {
            's' -> value
            'm' -> value * 60
            'h' -> value * 3600
            'd' -> value * 86400
            else -> throw IllegalArgumentException("Invalid window unit: ${window.last()}. Use s, m, h, or d.")
        }
    }

    private fun currentRequest(): HttpServletRequest? {
        return (RequestContextHolder.getRequestAttributes() as? ServletRequestAttributes)?.request
    }

    private fun currentResponse(): HttpServletResponse? {
        return (RequestContextHolder.getRequestAttributes() as? ServletRequestAttributes)?.response
    }
}
