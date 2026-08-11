package com.github.braiso_22.playground

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType

data class ProxiedResponse(val status: Int, val body: String)

class CompilerClient(
    private val baseUrl: String,
    engine: HttpClientEngine = CIO.create(),
) {
    private val client = HttpClient(engine) {
        install(HttpTimeout) {
            requestTimeoutMillis = 30_000
        }
        expectSuccess = false
    }

    suspend fun versions(): ProxiedResponse =
        client.get("$baseUrl/versions").toProxied()

    suspend fun test(version: String?, body: String): ProxiedResponse {
        val url = if (version != null) {
            "$baseUrl/api/$version/compiler/test"
        } else {
            "$baseUrl/api/compiler/test"
        }
        return client.post(url) {
            contentType(ContentType.Application.Json)
            setBody(body)
        }.toProxied()
    }

    private suspend fun HttpResponse.toProxied() = ProxiedResponse(status.value, bodyAsText())
}
