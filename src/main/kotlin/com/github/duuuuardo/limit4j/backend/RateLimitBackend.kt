package com.github.duuuuardo.limit4j.backend

interface RateLimitBackend {
    fun tryConsume(key: String, limit: Int, windowSeconds: Long): RateLimitResult
}
