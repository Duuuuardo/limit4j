package com.github.duuuuardo.limit4j.backend

import java.time.Instant
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList

class InMemoryRateLimitBackend : RateLimitBackend {

    private val windows = ConcurrentHashMap<String, CopyOnWriteArrayList<Long>>()

    override fun tryConsume(key: String, limit: Int, windowSeconds: Long): RateLimitResult {
        val now = Instant.now().toEpochMilli()
        val windowMillis = windowSeconds * 1000
        val cutoff = now - windowMillis

        val timestamps = windows.computeIfAbsent(key) { CopyOnWriteArrayList() }

        timestamps.removeIf { it <= cutoff }

        val currentCount = timestamps.size
        val resetEpoch = (now / 1000) + windowSeconds

        if (currentCount >= limit) {
            val oldestInWindow = timestamps.minOrNull() ?: now
            val retryReset = (oldestInWindow / 1000) + windowSeconds
            return RateLimitResult(
                allowed = false,
                limit = limit,
                remaining = 0,
                resetEpochSeconds = retryReset
            )
        }

        timestamps.add(now)

        return RateLimitResult(
            allowed = true,
            limit = limit,
            remaining = limit - timestamps.size,
            resetEpochSeconds = resetEpoch
        )
    }
}
