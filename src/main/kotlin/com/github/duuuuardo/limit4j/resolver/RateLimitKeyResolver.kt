package com.github.duuuuardo.limit4j.resolver

interface RateLimitKeyResolver {
    fun resolve(args: KeyResolverContext): String
}
