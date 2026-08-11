package com.github.braiso_22.playground

import com.github.braiso_22.AppConfig
import com.github.braiso_22.exercises.Exercise
import com.github.braiso_22.exercises.ExerciseRegistry
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.TextContent
import io.ktor.http.headersOf
import io.ktor.server.routing.routing
import io.ktor.server.testing.testApplication
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.nio.file.Files
import kotlin.io.path.createDirectories
import kotlin.io.path.writeText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PlaygroundRoutesTest {

    private val config = AppConfig(maxCodeBytes = 500)

    private fun registryWith(vararg exercises: Exercise): ExerciseRegistry {
        val root = Files.createTempDirectory("routes-test")
        exercises.forEach { exercise ->
            val dir = root.resolve("serie").resolve("exercises").resolve(exercise.id)
            dir.createDirectories()
            dir.resolve("starter.kt").writeText(exercise.starterCode)
            dir.resolve("Tests.kt").writeText(exercise.testCode)
        }
        return ExerciseRegistry.load(root)
    }

    private val sumExercise = Exercise("sum", "fun sum(a: Int, b: Int): Int = TODO()", "class SumTest { fun secret() {} }")

    @Test
    fun `injects hidden tests into files array before forwarding`() = testApplication {
        var forwardedBody: String? = null
        val engine = MockEngine { request ->
            forwardedBody = (request.body as TextContent).text
            respond("""{"testResults":{}}""", HttpStatusCode.OK, headersOf("Content-Type", "application/json"))
        }
        application {
            routing {
                playgroundRoutes(registryWith(sumExercise), CompilerClient("http://c", engine), config, ConcurrencyGate(2, 1000))
            }
        }

        val response = client.post("/playground/sum/api/2.4.10/compiler/test") {
            setBody("""{"args":"","files":[{"name":"File.kt","text":"fun sum(a: Int, b: Int) = a + b"}],"confType":"junit"}""")
        }

        assertEquals(HttpStatusCode.OK, response.status)
        val files = Json.parseToJsonElement(forwardedBody!!).jsonObject.getValue("files").jsonArray
        assertEquals(2, files.size)
        assertEquals("Tests.kt", files[1].jsonObject.getValue("name").jsonPrimitive.content)
        assertTrue("secret" in files[1].jsonObject.getValue("text").jsonPrimitive.content)
    }

    @Test
    fun `unknown exercise returns 404 without calling upstream`() = testApplication {
        var upstreamCalled = false
        val engine = MockEngine { upstreamCalled = true; respond("{}", HttpStatusCode.OK) }
        application {
            routing {
                playgroundRoutes(registryWith(sumExercise), CompilerClient("http://c", engine), config, ConcurrencyGate(2, 1000))
            }
        }

        val response = client.post("/playground/nope/api/compiler/test") { setBody("""{"files":[]}""") }

        assertEquals(HttpStatusCode.NotFound, response.status)
        assertFalse(upstreamCalled)
    }

    @Test
    fun `oversized body returns 413`() = testApplication {
        val engine = MockEngine { respond("{}", HttpStatusCode.OK) }
        application {
            routing {
                playgroundRoutes(registryWith(sumExercise), CompilerClient("http://c", engine), config, ConcurrencyGate(2, 1000))
            }
        }

        val bigCode = "x".repeat(600)
        val response = client.post("/playground/sum/api/compiler/test") { setBody("""{"files":[{"text":"$bigCode"}]}""") }

        assertEquals(HttpStatusCode.PayloadTooLarge, response.status)
    }

    @Test
    fun `non json body returns 400`() = testApplication {
        val engine = MockEngine { respond("{}", HttpStatusCode.OK) }
        application {
            routing {
                playgroundRoutes(registryWith(sumExercise), CompilerClient("http://c", engine), config, ConcurrencyGate(2, 1000))
            }
        }

        val response = client.post("/playground/sum/api/compiler/test") { setBody("esto no es json") }

        assertEquals(HttpStatusCode.BadRequest, response.status)
    }

    @Test
    fun `hidden file errors are sanitized in the response`() = testApplication {
        val engine = MockEngine {
            respond(
                """{"File.kt":[],"Tests.kt":[{"message":"unresolved reference 'sum'","severity":"ERROR"}]}""",
                HttpStatusCode.OK,
                headersOf("Content-Type", "application/json"),
            )
        }
        application {
            routing {
                playgroundRoutes(registryWith(sumExercise), CompilerClient("http://c", engine), config, ConcurrencyGate(2, 1000))
            }
        }

        val response = client.post("/playground/sum/api/compiler/test") { setBody("""{"files":[{"name":"File.kt","text":""}]}""") }

        val body = response.bodyAsText()
        assertFalse("Tests.kt" in body)
        assertTrue(HIDDEN_TESTS_MISMATCH_MESSAGE in body)
    }

    @Test
    fun `versions endpoint proxies upstream`() = testApplication {
        val engine = MockEngine { request ->
            assertEquals("http://c/versions", request.url.toString())
            respond("""[{"version":"2.4.10"}]""", HttpStatusCode.OK)
        }
        application {
            routing {
                playgroundRoutes(registryWith(sumExercise), CompilerClient("http://c", engine), config, ConcurrencyGate(2, 1000))
            }
        }

        val response = client.get("/playground/sum/versions")

        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals("""[{"version":"2.4.10"}]""", response.bodyAsText())
    }

    @Test
    fun `versions endpoint returns 503 when compiler server is down`() = testApplication {
        val engine = MockEngine { throw java.io.IOException("connection refused") }
        application {
            routing {
                playgroundRoutes(registryWith(sumExercise), CompilerClient("http://c", engine), config, ConcurrencyGate(2, 1000))
            }
        }

        val response = client.get("/playground/sum/versions")

        assertEquals(HttpStatusCode.ServiceUnavailable, response.status)
        assertEquals("Execution service unavailable", response.bodyAsText())
    }
}
