package com.github.braiso_22.playground

import com.github.braiso_22.AppConfig
import com.github.braiso_22.exercises.Exercise
import com.github.braiso_22.exercises.ExerciseRegistry
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.install
import io.ktor.server.plugins.bodylimit.RequestBodyLimit
import io.ktor.server.request.receiveText
import io.ktor.server.response.respondText
import io.ktor.server.routing.Route
import io.ktor.server.routing.RoutingContext
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.put

fun Route.playgroundRoutes(
    registry: ExerciseRegistry,
    client: CompilerClient,
    config: AppConfig,
    gate: ConcurrencyGate,
) {
    route("/playground/{exerciseId}") {
        install(RequestBodyLimit) {
            bodyLimit { config.maxCodeBytes.toLong() }
        }
        get("/versions") {
            val response = runCatching { client.versions() }.getOrNull()
                ?: return@get call.respondText("Execution service unavailable", status = HttpStatusCode.ServiceUnavailable)
            call.respondText(response.body, ContentType.Application.Json, HttpStatusCode.fromValue(response.status))
        }
        post("/api/{version}/compiler/test") {
            handleTest(registry, client, config, gate, call.parameters["version"])
        }
        post("/api/compiler/test") {
            handleTest(registry, client, config, gate, version = null)
        }
    }
}

private suspend fun RoutingContext.handleTest(
    registry: ExerciseRegistry,
    client: CompilerClient,
    config: AppConfig,
    gate: ConcurrencyGate,
    version: String?,
) {
    val exercise: Exercise = registry.byId(call.parameters["exerciseId"] ?: "")
        ?: return call.respondText("Unknown exercise", status = HttpStatusCode.NotFound)

    val raw = call.receiveText()
    if (raw.length > config.maxCodeBytes) {
        return call.respondText("Code too large", status = HttpStatusCode.PayloadTooLarge)
    }
    val project = runCatching { Json.parseToJsonElement(raw) }.getOrNull() as? JsonObject
        ?: return call.respondText("Body must be a JSON object", status = HttpStatusCode.BadRequest)

    val userFiles = project["files"]?.jsonArray ?: JsonArray(emptyList())
    val hiddenFile = buildJsonObject {
        put("name", exercise.testFileName)
        put("text", exercise.testCode)
        put("publicId", "")
    }
    val enriched = JsonObject(project + ("files" to JsonArray(userFiles + hiddenFile)))

    val upstream = gate.withPermit {
        runCatching { client.test(version, enriched.toString()) }
    } ?: return call.respondText("Too many concurrent executions, try again", status = HttpStatusCode.ServiceUnavailable)

    upstream.fold(
        onSuccess = { response ->
            val sanitized = runCatching { Json.parseToJsonElement(response.body) }
                .map { sanitizeCompilerResponse(it, exercise.testFileName).toString() }
                .getOrDefault(response.body)
            call.respondText(sanitized, ContentType.Application.Json, HttpStatusCode.fromValue(response.status))
        },
        onFailure = { cause ->
            if (cause is CancellationException) throw cause
            when (cause) {
                is HttpRequestTimeoutException ->
                    call.respondText("Execution timed out", status = HttpStatusCode.GatewayTimeout)
                else ->
                    call.respondText("Execution service unavailable", status = HttpStatusCode.ServiceUnavailable)
            }
        },
    )
}
