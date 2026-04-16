package com.github.duuuuardo.limit4j.backend

data class RateLimitResult(
    val allowed: Boolean,
    val limit: Int,
    val remaining: Int,
    val resetEpochSeconds: Long
)
