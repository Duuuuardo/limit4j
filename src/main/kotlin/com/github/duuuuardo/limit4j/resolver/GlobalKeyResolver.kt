package com.github.duuuuardo.limit4j.resolver

class GlobalKeyResolver : RateLimitKeyResolver {

    override fun resolve(args: KeyResolverContext): String {
        val methodName = args.methodSignature.declaringType.name + "." + args.methodSignature.name
        return "global:$methodName"
    }
}
