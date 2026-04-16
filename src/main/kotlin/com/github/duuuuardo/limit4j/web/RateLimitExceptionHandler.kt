package com.github.duuuuardo.limit4j.web

import com.github.duuuuardo.limit4j.exception.RateLimitExceededException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class RateLimitExceptionHandler {

    @ExceptionHandler(RateLimitExceededException::class)
    fun handle(ex: RateLimitExceededException): ResponseEntity<Map<String, Any>> {
        val body = mapOf(
            "status" to 429,
            "error" to "Too Many Requests",
            "message" to ex.message,
            "retryAfter" to ex.retryAfterSeconds
        )
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
            .header("Retry-After", ex.retryAfterSeconds.toString())
            .body(body)
    }
}
