package com.github.braiso_22.playground

import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.TextContent
import io.ktor.http.headersOf
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals

class CompilerClientTest {

    @Test
    fun `test posts body to versioned endpoint`() = runBlocking {
        val engine = MockEngine { request ->
            assertEquals(HttpMethod.Post, request.method)
            assertEquals("http://compiler:8080/api/2.4.10/compiler/test", request.url.toString())
            assertEquals("""{"files":[]}""", (request.body as TextContent).text)
            respond("""{"testResults":{}}""", HttpStatusCode.OK, headersOf("Content-Type", "application/json"))
        }

        val response = CompilerClient("http://compiler:8080", engine).test("2.4.10", """{"files":[]}""")

        assertEquals(200, response.status)
        assertEquals("""{"testResults":{}}""", response.body)
    }

    @Test
    fun `test without version uses unversioned endpoint`() = runBlocking {
        val engine = MockEngine { request ->
            assertEquals("http://compiler:8080/api/compiler/test", request.url.toString())
            respond("{}", HttpStatusCode.OK)
        }

        val response = CompilerClient("http://compiler:8080", engine).test(null, "{}")

        assertEquals(200, response.status)
    }

    @Test
    fun `versions forwards upstream body and status`() = runBlocking {
        val engine = MockEngine { request ->
            assertEquals("http://compiler:8080/versions", request.url.toString())
            respond("""[{"version":"2.4.10"}]""", HttpStatusCode.OK)
        }

        val response = CompilerClient("http://compiler:8080", engine).versions()

        assertEquals(200, response.status)
        assertEquals("""[{"version":"2.4.10"}]""", response.body)
    }

    @Test
    fun `upstream error status is forwarded not thrown`() = runBlocking {
        val engine = MockEngine { respond("boom", HttpStatusCode.InternalServerError) }

        val response = CompilerClient("http://compiler:8080", engine).test(null, "{}")

        assertEquals(500, response.status)
        assertEquals("boom", response.body)
    }
}
