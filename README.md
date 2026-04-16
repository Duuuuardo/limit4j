# limit4j

Declarative rate limiting for Spring Boot. Annotate your methods, pick a key strategy, choose a backend. That's it.

## Getting started

### Gradle (Kotlin DSL)

```kotlin
implementation("com.github.duuuuardo:limit4j:1.0.0")
```

### Gradle (Groovy)

```groovy
implementation 'com.github.duuuuardo:limit4j:1.0.0'
```

### Maven

```xml
<dependency>
    <groupId>com.github.duuuuardo</groupId>
    <artifactId>limit4j</artifactId>
    <version>1.0.0</version>
</dependency>
```

If you need Redis as backend, also add `spring-boot-starter-data-redis` to your classpath.

## Usage

```java
@RestController
public class CheckoutController {

    @RateLimit(requests = 10, window = "1m")
    @PostMapping("/checkout")
    public ResponseEntity<?> checkout() { ... }

    @RateLimit(requests = 5, window = "1m", keys = KeyType.USER)
    @PostMapping("/orders")
    public ResponseEntity<?> placeOrder() { ... }

    @RateLimit(requests = 100, window = "1h", keys = KeyType.CUSTOM, key = "#userId")
    @GetMapping("/products/{userId}")
    public ResponseEntity<?> getProducts(@PathVariable String userId) { ... }
}
```

Same thing in Kotlin:

```kotlin
@RestController
class CheckoutController {

    @RateLimit(requests = 10, window = "1m")
    @PostMapping("/checkout")
    fun checkout(): ResponseEntity<*> { ... }

    @RateLimit(requests = 5, window = "1m", keys = KeyType.USER)
    @PostMapping("/orders")
    fun placeOrder(): ResponseEntity<*> { ... }
}
```

## `@RateLimit`

| Parameter  | Type      | Default     | Description                                |
|------------|-----------|-------------|--------------------------------------------|
| `requests` | `Int`     | required    | Max number of requests allowed             |
| `window`   | `String`  | required    | Time window: `1s`, `30s`, `1m`, `5m`, `1h`, `1d` |
| `keys`     | `KeyType` | `IP`        | Key strategy                               |
| `key`      | `String`  | `""`        | SpEL expression (used with `CUSTOM`)       |
| `message`  | `String`  | `""`        | Custom error message                       |

## Key strategies

| `KeyType`    | Description                                              |
|--------------|----------------------------------------------------------|
| `IP`         | Client IP (respects `X-Forwarded-For`, `X-Real-IP`)      |
| `USER`       | Authenticated user via Spring Security                   |
| `USER_AND_IP`| Combination of user + IP                                 |
| `CUSTOM`     | SpEL expression defined in `key`                         |
| `GLOBAL`     | Single shared counter across all clients                 |

### SpEL examples

```java
// Path variable
@RateLimit(requests = 10, window = "1m", keys = KeyType.CUSTOM, key = "#userId")

// Request header
@RateLimit(requests = 10, window = "1m", keys = KeyType.CUSTOM, key = "#request.getHeader('X-Tenant-Id')")

// Method argument field
@RateLimit(requests = 5, window = "1m", keys = KeyType.CUSTOM, key = "#order.customerId")
```

## What happens when the limit is exceeded

On controller methods, the response is automatic:

```
HTTP/1.1 429 Too Many Requests
Retry-After: 42
Content-Type: application/json

{
  "status": 429,
  "error": "Too Many Requests",
  "message": "Rate limit exceeded. Try again in 42 seconds.",
  "retryAfter": 42
}
```

On service or any other bean, a `RateLimitExceededException` is thrown:

```java
try {
    checkoutService.process(order);
} catch (RateLimitExceededException e) {
    log.warn("Retry after {}s", e.getRetryAfterSeconds());
}
```

## Configuration

```yaml
ratelimit:
  backend: memory        # memory (default) or redis
  key-prefix: "rl:"      # prefix for Redis keys
  include-headers: true  # X-RateLimit-* response headers
```

### Response headers

When `include-headers` is `true` (default):

```
X-RateLimit-Limit: 10
X-RateLimit-Remaining: 7
X-RateLimit-Reset: 1714000860
```

### Redis backend

```yaml
ratelimit:
  backend: redis

spring:
  data:
    redis:
      host: localhost
      port: 6379
```

The Redis backend uses a Lua script with sorted sets (`ZADD` + `ZREMRANGEBYSCORE`) to implement a sliding window atomically. No race conditions.

## Backends

### In-memory

Default. Uses `ConcurrentHashMap` with a sliding window based on timestamps. Good for single-instance deployments and development.

### Redis

Distributed sliding window using sorted sets and a Lua script for atomicity. Requires `spring-boot-starter-data-redis`.

Switching between them is a single config property. Both implement the same `RateLimitBackend` interface, so you can also provide your own.

## Requirements

- Java 17+
- Spring Boot 3.x
- Redis (optional)

## License

MIT
