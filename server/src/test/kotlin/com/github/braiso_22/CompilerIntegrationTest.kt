package com.github.braiso_22

import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.testApplication
import java.nio.file.Files
import kotlin.io.path.createDirectories
import kotlin.io.path.writeText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CompilerIntegrationTest {

    private val enabled = System.getenv("COMPILER_INTEGRATION") == "true"
    private val compilerUrl = System.getenv("COMPILER_SERVER_URL") ?: "http://localhost:8082"

    private fun contentDir(): String {
        val root = Files.createTempDirectory("integration")
        val dir = root.resolve("demo").resolve("exercises").resolve("sum")
        dir.createDirectories()
        dir.resolve("starter.kt").writeText("fun sum(a: Int, b: Int): Int = TODO()")
        dir.resolve("Tests.kt").writeText(
            """
            import org.junit.Assert
            import org.junit.Test

            class SumTest {
                @Test
                fun sumsPositives() { Assert.assertEquals(5, sum(2, 3)) }
                @Test
                fun sumsNegatives() { Assert.assertEquals(-5, sum(-2, -3)) }
            }
            """.trimIndent()
        )
        return root.toString()
    }

    private fun body(code: String) =
        """{"args":"","files":[{"name":"File.kt","text":"$code"}],"confType":"junit"}"""

    private fun runCase(code: String, check: (HttpStatusCode, String) -> Unit) {
        if (!enabled) {
            println("SKIPPED: set COMPILER_INTEGRATION=true and start docker compose to run")
            return
        }
        testApplication {
            val config = AppConfig(contentDir = contentDir(), compilerServerUrl = compilerUrl)
            application { module(config) }
            val response = client.post("/playground/sum/api/compiler/test") { setBody(body(code)) }
            check(response.status, response.bodyAsText())
        }
    }

    @Test
    fun `correct solution passes all tests`() = runCase("fun sum(a: Int, b: Int): Int = a + b") { status, text ->
        assertEquals(HttpStatusCode.OK, status)
        assertTrue("OK" in text, "expected passing tests in: $text")
        assertFalse("FAIL" in text, "expected no failures in: $text")
        assertFalse("sumsPositives() { Assert" in text, "hidden test source leaked!")
    }

    @Test
    fun `wrong solution reports failing test`() = runCase("fun sum(a: Int, b: Int): Int = a - b") { status, text ->
        assertEquals(HttpStatusCode.OK, status)
        assertTrue("FAIL" in text, "expected failing tests in: $text")
    }

    @Test
    fun `wrong signature reports sanitized friendly error`() = runCase("fun suma(a: Int, b: Int): Int = a + b") { _, text ->
        assertFalse("Tests.kt" in text, "hidden file name leaked: $text")
        assertTrue("no encaja" in text, "expected friendly error in: $text")
    }
}
