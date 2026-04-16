package com.github.duuuuardo.limit4j.exception

class RateLimitExceededException(
    val retryAfterSeconds: Long,
    override val message: String = "Rate limit exceeded. Try again in $retryAfterSeconds seconds."
) : RuntimeException(message)
