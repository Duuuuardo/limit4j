package com.github.duuuuardo.limit4j.resolver

class IpKeyResolver : RateLimitKeyResolver {

    override fun resolve(args: KeyResolverContext): String {
        val request = args.request
            ?: throw IllegalStateException("HttpServletRequest not available for IP-based rate limiting")

        val ip = request.getHeader("X-Forwarded-For")?.split(",")?.first()?.trim()
            ?: request.getHeader("X-Real-IP")
            ?: request.remoteAddr

        return "ip:$ip"
    }
}
