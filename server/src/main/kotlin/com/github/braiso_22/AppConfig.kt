package com.github.braiso_22

data class AppConfig(
    val port: Int = 8081,
    val compilerServerUrl: String = "http://localhost:8082",
    val contentDir: String = "content/articles",
    val allowedHosts: List<String> = listOf("localhost:8080"),
    val maxCodeBytes: Int = 65536,
    val rateLimitPerMinute: Int = 10,
    val maxConcurrent: Int = 2,
    val queueTimeoutMs: Long = 10_000,
) {
    companion object {
        fun fromEnv(get: (String) -> String? = System::getenv): AppConfig {
            val defaults = AppConfig()
            return AppConfig(
                port = get("PORT")?.toInt() ?: defaults.port,
                compilerServerUrl = get("COMPILER_SERVER_URL") ?: defaults.compilerServerUrl,
                contentDir = get("CONTENT_DIR") ?: defaults.contentDir,
                allowedHosts = get("ALLOWED_HOSTS")?.split(",")?.map { it.trim() }
                    ?: defaults.allowedHosts,
                maxCodeBytes = get("MAX_CODE_BYTES")?.toInt() ?: defaults.maxCodeBytes,
                rateLimitPerMinute = get("RATE_LIMIT_PER_MINUTE")?.toInt()
                    ?: defaults.rateLimitPerMinute,
                maxConcurrent = get("MAX_CONCURRENT")?.toInt() ?: defaults.maxConcurrent,
                queueTimeoutMs = get("QUEUE_TIMEOUT_MS")?.toLong() ?: defaults.queueTimeoutMs,
            )
        }
    }
}
