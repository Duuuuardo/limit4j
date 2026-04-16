package com.github.duuuuardo.limit4j.resolver

import org.springframework.security.core.context.SecurityContextHolder

class UserAndIpKeyResolver : RateLimitKeyResolver {

    private val ipResolver = IpKeyResolver()

    override fun resolve(args: KeyResolverContext): String {
        val authentication = SecurityContextHolder.getContext().authentication
            ?: throw IllegalStateException("No authentication found for USER_AND_IP-based rate limiting")

        val username = authentication.name
            ?: throw IllegalStateException("Authentication has no name for USER_AND_IP-based rate limiting")

        val ipKey = ipResolver.resolve(args)

        return "user_ip:$username:${ipKey.removePrefix("ip:")}"
    }
}
