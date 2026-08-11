package com.github.braiso_22

import com.github.braiso_22.playground.CompilerClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.options
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.testApplication
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import java.nio.file.Files
import kotlin.io.path.createDirectories
import kotlin.io.path.writeText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ApplicationTest {

    private fun contentDirWithExercise(): String {
        val root = Files.createTempDirectory("app-test")
        val dir = root.resolve("serie").resolve("exercises").resolve("sum")
        dir.createDirectories()
        dir.resolve("starter.kt").writeText("fun sum(a: Int, b: Int): Int = TODO()")
        dir.resolve("Tests.kt").writeText("class SumTest")
        return root.toString()
    }

    @Test
    fun `health endpoint responds ok`() = testApplication {
        val config = AppConfig(contentDir = contentDirWithExercise())
        application { module(config, CompilerClient("http://c", MockEngine { respond("{}") })) }

        val response = client.get("/health")

        assertEquals(HttpStatusCode.OK, response.status)
    }

    @Test
    fun `requests over the rate limit get 429`() = testApplication {
        val config = AppConfig(contentDir = contentDirWithExercise(), rateLimitPerMinute = 2)
        application { module(config, CompilerClient("http://c", MockEngine { respond("{}") })) }

        client.post("/playground/sum/api/compiler/test") { setBody("""{"files":[]}""") }
        client.post("/playground/sum/api/compiler/test") { setBody("""{"files":[]}""") }
        val third = client.post("/playground/sum/api/compiler/test") { setBody("""{"files":[]}""") }

        assertEquals(HttpStatusCode.TooManyRequests, third.status)
    }

    @Test
    fun `saturated gate returns 503`() = testApplication {
        val slowEngine = MockEngine { delay(2_000); respond("{}") }
        val config = AppConfig(contentDir = contentDirWithExercise(), maxConcurrent = 1, queueTimeoutMs = 100)
        application { module(config, CompilerClient("http://c", slowEngine)) }

        val statuses = coroutineScope {
            (1..2).map {
                async { client.post("/playground/sum/api/compiler/test") { setBody("""{"files":[]}""") }.status }
            }.awaitAll()
        }

        assertTrue(HttpStatusCode.ServiceUnavailable in statuses)
    }

    @Test
    fun `cors preflight allows configured host`() = testApplication {
        val config = AppConfig(contentDir = contentDirWithExercise(), allowedHosts = listOf("localhost:8080"))
        application { module(config, CompilerClient("http://c", MockEngine { respond("{}") })) }

        val response = client.options("/playground/sum/api/compiler/test") {
            header(HttpHeaders.Origin, "http://localhost:8080")
            header(HttpHeaders.AccessControlRequestMethod, "POST")
        }

        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals("http://localhost:8080", response.headers[HttpHeaders.AccessControlAllowOrigin])
    }
}
