package com.github.braiso_22

import com.github.braiso_22.exercises.ExerciseRegistry
import com.github.braiso_22.playground.CompilerClient
import com.github.braiso_22.playground.ConcurrencyGate
import com.github.braiso_22.playground.playgroundRoutes
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.application.log
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.cors.routing.CORS
import io.ktor.server.plugins.origin
import io.ktor.server.plugins.ratelimit.RateLimit
import io.ktor.server.plugins.ratelimit.RateLimitName
import io.ktor.server.plugins.ratelimit.rateLimit
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import java.nio.file.Path
import kotlin.time.Duration.Companion.minutes

private val PLAYGROUND_LIMIT = RateLimitName("playground")

fun main() {
    val config = AppConfig.fromEnv()
    embeddedServer(Netty, port = config.port, host = "0.0.0.0") {
        module(config)
    }.start(wait = true)
}

fun Application.module(
    config: AppConfig = AppConfig.fromEnv(),
    compilerClient: CompilerClient = CompilerClient(config.compilerServerUrl),
) {
    val registry = ExerciseRegistry.load(Path.of(config.contentDir))
    val gate = ConcurrencyGate(config.maxConcurrent, config.queueTimeoutMs)
    log.info("Loaded ${registry.size} exercises from ${config.contentDir}")

    install(CORS) {
        config.allowedHosts.forEach { allowHost(it, schemes = listOf("http", "https")) }
        allowHeader(HttpHeaders.ContentType)
        allowMethod(HttpMethod.Get)
        allowMethod(HttpMethod.Post)
    }
    install(RateLimit) {
        register(PLAYGROUND_LIMIT) {
            rateLimiter(limit = config.rateLimitPerMinute, refillPeriod = 1.minutes)
            requestKey { call -> call.request.origin.remoteHost }
        }
    }

    routing {
        get("/health") {
            call.respondText("OK")
        }
        rateLimit(PLAYGROUND_LIMIT) {
            playgroundRoutes(registry, compilerClient, config, gate)
        }
    }
}
