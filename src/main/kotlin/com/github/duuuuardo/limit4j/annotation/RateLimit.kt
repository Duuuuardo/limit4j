package com.github.duuuuardo.limit4j.annotation

@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class RateLimit(
    val requests: Int,
    val window: String,
    val keys: KeyType = KeyType.IP,
    val key: String = "",
    val message: String = ""
)
