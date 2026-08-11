package com.github.braiso_22

import kotlin.test.Test
import kotlin.test.assertEquals

class AppConfigTest {

    @Test
    fun `defaults when env is empty`() {
        val config = AppConfig.fromEnv { null }
        assertEquals(8081, config.port)
        assertEquals("http://localhost:8082", config.compilerServerUrl)
        assertEquals("content/articles", config.contentDir)
        assertEquals(listOf("localhost:8080"), config.allowedHosts)
        assertEquals(65536, config.maxCodeBytes)
        assertEquals(10, config.rateLimitPerMinute)
        assertEquals(2, config.maxConcurrent)
        assertEquals(10_000L, config.queueTimeoutMs)
    }

    @Test
    fun `env values override defaults`() {
        val env = mapOf(
            "PORT" to "9000",
            "COMPILER_SERVER_URL" to "http://compiler:8080",
            "CONTENT_DIR" to "/content",
            "ALLOWED_HOSTS" to "blog.example.com,localhost:4321",
            "MAX_CODE_BYTES" to "1000",
            "RATE_LIMIT_PER_MINUTE" to "3",
            "MAX_CONCURRENT" to "1",
            "QUEUE_TIMEOUT_MS" to "500",
        )
        val config = AppConfig.fromEnv { env[it] }
        assertEquals(9000, config.port)
        assertEquals("http://compiler:8080", config.compilerServerUrl)
        assertEquals("/content", config.contentDir)
        assertEquals(listOf("blog.example.com", "localhost:4321"), config.allowedHosts)
        assertEquals(1000, config.maxCodeBytes)
        assertEquals(3, config.rateLimitPerMinute)
        assertEquals(1, config.maxConcurrent)
        assertEquals(500L, config.queueTimeoutMs)
    }
}
