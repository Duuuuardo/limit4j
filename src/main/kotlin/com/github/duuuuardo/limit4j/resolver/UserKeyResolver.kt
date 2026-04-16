package com.github.duuuuardo.limit4j.resolver

import org.springframework.security.core.context.SecurityContextHolder

class UserKeyResolver : RateLimitKeyResolver {

    override fun resolve(args: KeyResolverContext): String {
        val authentication = SecurityContextHolder.getContext().authentication
            ?: throw IllegalStateException("No authentication found for USER-based rate limiting")

        val username = authentication.name
            ?: throw IllegalStateException("Authentication has no name for USER-based rate limiting")

        return "user:$username"
    }
}
