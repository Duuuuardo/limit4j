package com.github.duuuuardo.limit4j.backend

import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.data.redis.core.script.DefaultRedisScript
import java.time.Instant

class RedisRateLimitBackend(
    private val redisTemplate: StringRedisTemplate,
    private val keyPrefix: String = "rl:"
) : RateLimitBackend {

    private val script = DefaultRedisScript<List<*>>().apply {
        setScriptText(LUA_SCRIPT)
        setResultType(List::class.java)
    }

    override fun tryConsume(key: String, limit: Int, windowSeconds: Long): RateLimitResult {
        val redisKey = "$keyPrefix$key"
        val now = Instant.now().toEpochMilli().toString()
        val windowMillis = (windowSeconds * 1000).toString()

        val result = redisTemplate.execute(
            script,
            listOf(redisKey),
            now,
            windowMillis,
            limit.toString()
        ) ?: return RateLimitResult(true, limit, limit - 1, Instant.now().epochSecond + windowSeconds)

        val count = (result[0] as Long).toInt()
        val allowed = count <= limit
        val remaining = if (allowed) limit - count else 0
        val resetEpoch = Instant.now().epochSecond + windowSeconds

        return RateLimitResult(
            allowed = allowed,
            limit = limit,
            remaining = remaining,
            resetEpochSeconds = resetEpoch
        )
    }

    companion object {
        private val LUA_SCRIPT = """
            local key = KEYS[1]
            local now = tonumber(ARGV[1])
            local window = tonumber(ARGV[2])
            local limit = tonumber(ARGV[3])
            local cutoff = now - window
            redis.call('ZREMRANGEBYSCORE', key, '-inf', cutoff)
            local count = redis.call('ZCARD', key)
            if count < limit then
                redis.call('ZADD', key, now, now .. ':' .. math.random(1000000))
                count = count + 1
            end
            redis.call('PEXPIRE', key, window)
            return {count}
        """.trimIndent()
    }
}
