package com.github.duuuuardo.limit4j.resolver

import org.springframework.expression.spel.standard.SpelExpressionParser
import org.springframework.expression.spel.support.StandardEvaluationContext

class CustomSpelKeyResolver : RateLimitKeyResolver {

    private val parser = SpelExpressionParser()

    override fun resolve(args: KeyResolverContext): String {
        if (args.spelExpression.isBlank()) {
            throw IllegalArgumentException("SpEL expression is required for CUSTOM key type")
        }

        val context = StandardEvaluationContext()

        val parameterNames = args.methodSignature.parameterNames
        val arguments = args.joinPoint.args

        if (parameterNames != null) {
            parameterNames.forEachIndexed { index, name ->
                context.setVariable(name, arguments[index])
            }
        }

        if (args.request != null) {
            context.setVariable("request", args.request)
        }

        val expression = parser.parseExpression(args.spelExpression)
        val value = expression.getValue(context)
            ?: throw IllegalStateException("SpEL expression '${args.spelExpression}' evaluated to null")

        return "custom:$value"
    }
}
