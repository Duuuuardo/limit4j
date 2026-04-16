package com.github.duuuuardo.limit4j.config

import com.github.duuuuardo.limit4j.aspect.RateLimitAspect
import com.github.duuuuardo.limit4j.backend.InMemoryRateLimitBackend
import com.github.duuuuardo.limit4j.backend.RateLimitBackend
import com.github.duuuuardo.limit4j.backend.RedisRateLimitBackend
import com.github.duuuuardo.limit4j.web.RateLimitExceptionHandler
import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.data.redis.core.StringRedisTemplate

@AutoConfiguration
@EnableConfigurationProperties(RateLimitProperties::class)
class RateLimitAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(RateLimitBackend::class)
    @ConditionalOnProperty(prefix = "ratelimit", name = ["backend"], havingValue = "memory", matchIfMissing = true)
    fun inMemoryRateLimitBackend(): RateLimitBackend {
        return InMemoryRateLimitBackend()
    }

    @Bean
    @ConditionalOnMissingBean(RateLimitBackend::class)
    @ConditionalOnProperty(prefix = "ratelimit", name = ["backend"], havingValue = "redis")
    @ConditionalOnClass(StringRedisTemplate::class)
    fun redisRateLimitBackend(
        redisTemplate: StringRedisTemplate,
        properties: RateLimitProperties
    ): RateLimitBackend {
        return RedisRateLimitBackend(redisTemplate, properties.keyPrefix)
    }

    @Bean
    @ConditionalOnMissingBean
    fun rateLimitAspect(backend: RateLimitBackend, properties: RateLimitProperties): RateLimitAspect {
        return RateLimitAspect(backend, properties)
    }

    @Bean
    @ConditionalOnMissingBean
    fun rateLimitExceptionHandler(): RateLimitExceptionHandler {
        return RateLimitExceptionHandler()
    }
}
