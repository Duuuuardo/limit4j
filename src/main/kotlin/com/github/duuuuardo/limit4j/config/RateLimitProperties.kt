package com.github.duuuuardo.limit4j.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "ratelimit")
data class RateLimitProperties(
    val backend: String = "memory",
    val keyPrefix: String = "rl:",
    val includeHeaders: Boolean = true
)
