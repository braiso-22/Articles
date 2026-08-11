# Plan B: Backend de ejecución (proxy Ktor + kotlin-compiler-server)

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Backend que recibe código Kotlin del widget kotlin-playground, le inyecta la suite de tests oculta del ejercicio, la ejecuta en un kotlin-compiler-server dockerizado y devuelve los resultados saneados — con rate limit, límite de tamaño, cola de concurrencia y timeout.

**Architecture:** El módulo `server` (Ktor) expone rutas compatibles con la API que espera el widget bajo el prefijo `/playground/{exerciseId}` (el id del ejercicio viaja en la URL base que se pasa como `data-server`; el widget le añade `/versions` y `/api/{version}/compiler/test`). El proxy carga los ejercicios desde `content/articles/*/exercises/*` al arrancar, manipula el JSON como `JsonElement` (schema-agnóstico: añade ficheros y sanea, sin modelar todo el contrato), y reenvía al kotlin-compiler-server que corre como contenedor Docker.

**Tech Stack:** Kotlin 2.4.10, Ktor 3.5.1 (server Netty + client CIO), kotlinx-serialization-json (runtime, sin plugin), kotlin-test-junit (JUnit 4), Docker Compose.

## Global Constraints

- **Paquete**: todo bajo `com.github.braiso_22` (convención del módulo existente).
- **Puertos**: Ktor server **8081** (el 8080 lo usa Astro dev); kotlin-compiler-server **8082** en el host (8080 dentro del contenedor).
- **Configuración solo por variables de entorno** con defaults: `PORT`, `COMPILER_SERVER_URL`, `CONTENT_DIR`, `ALLOWED_HOSTS`, `MAX_CODE_BYTES`, `RATE_LIMIT_PER_MINUTE`, `MAX_CONCURRENT`, `QUEUE_TIMEOUT_MS`. Nada hardcodeado en las rutas.
- **JSON schema-agnóstico**: el body del widget y la respuesta del compiler-server se tratan como `JsonElement`; solo se toca lo imprescindible (array `files`, mapa de errores). No crear data classes espejo del contrato del playground.
- **Tests**: `./gradlew :server:test` desde la raíz. Los tests de integración contra el compiler-server real solo corren con `COMPILER_INTEGRATION=true`.
- **Los tests ocultos jamás salen del servidor**: ninguna respuesta puede contener el texto de `Tests.kt`.
- Comandos desde la raíz del repo salvo indicación contraria.

---

### Task 1: Dependencias y configuración por entorno

**Files:**
- Modify: `gradle/libs.versions.toml`
- Modify: `server/build.gradle.kts`
- Create: `server/src/main/kotlin/com/github/braiso_22/AppConfig.kt`
- Test: `server/src/test/kotlin/com/github/braiso_22/AppConfigTest.kt`

**Interfaces:**
- Produces: `AppConfig` (data class) con `port: Int`, `compilerServerUrl: String`, `contentDir: String`, `allowedHosts: List<String>`, `maxCodeBytes: Int`, `rateLimitPerMinute: Int`, `maxConcurrent: Int`, `queueTimeoutMs: Long` y `AppConfig.fromEnv(get: (String) -> String?): AppConfig`. Lo consumen las Tasks 4, 5, 6 y 7.

- [ ] **Step 1: Añadir dependencias al catálogo**

En `gradle/libs.versions.toml`, sección `[versions]`, añadir:

```toml
kotlinx-serializationJson = "1.9.0"
```

En `[libraries]`, añadir:

```toml
ktor-serverCors = { module = "io.ktor:ktor-server-cors-jvm", version.ref = "ktor" }
ktor-serverRateLimit = { module = "io.ktor:ktor-server-rate-limit-jvm", version.ref = "ktor" }
ktor-clientCore = { module = "io.ktor:ktor-client-core-jvm", version.ref = "ktor" }
ktor-clientCio = { module = "io.ktor:ktor-client-cio-jvm", version.ref = "ktor" }
ktor-clientMock = { module = "io.ktor:ktor-client-mock-jvm", version.ref = "ktor" }
kotlinx-serializationJson = { module = "org.jetbrains.kotlinx:kotlinx-serialization-json", version.ref = "kotlinx-serializationJson" }
```

En `server/build.gradle.kts`, dentro de `dependencies {}`, añadir:

```kotlin
implementation(libs.ktor.serverCors)
implementation(libs.ktor.serverRateLimit)
implementation(libs.ktor.clientCore)
implementation(libs.ktor.clientCio)
implementation(libs.kotlinx.serializationJson)
testImplementation(libs.ktor.clientMock)
```

- [ ] **Step 2: Verificar que el proyecto compila con las dependencias nuevas**

Run: `./gradlew :server:compileKotlin`
Expected: BUILD SUCCESSFUL.

- [ ] **Step 3: Escribir el test de AppConfig (falla)**

`server/src/test/kotlin/com/github/braiso_22/AppConfigTest.kt`:

```kotlin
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
```

- [ ] **Step 4: Ejecutar y verificar que falla**

Run: `./gradlew :server:test --tests 'com.github.braiso_22.AppConfigTest'`
Expected: FAIL — `Unresolved reference: AppConfig` (error de compilación).

- [ ] **Step 5: Implementar AppConfig**

`server/src/main/kotlin/com/github/braiso_22/AppConfig.kt`:

```kotlin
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
```

- [ ] **Step 6: Ejecutar y verificar que pasa**

Run: `./gradlew :server:test --tests 'com.github.braiso_22.AppConfigTest'`
Expected: PASS (2 tests).

- [ ] **Step 7: Commit**

```bash
git add gradle/libs.versions.toml server/build.gradle.kts server/src/main/kotlin/com/github/braiso_22/AppConfig.kt server/src/test/kotlin/com/github/braiso_22/AppConfigTest.kt
git commit -m "feat(server): playground dependencies and env-based AppConfig"
```

---

### Task 2: Registro de ejercicios

**Files:**
- Create: `server/src/main/kotlin/com/github/braiso_22/exercises/ExerciseRegistry.kt`
- Test: `server/src/test/kotlin/com/github/braiso_22/exercises/ExerciseRegistryTest.kt`

**Interfaces:**
- Produces: `Exercise(id: String, starterCode: String, testCode: String)` con `val testFileName: String = "Tests.kt"`; `ExerciseRegistry` con `fun byId(id: String): Exercise?`, `val size: Int` y `companion object { fun load(root: Path): ExerciseRegistry }`. Lo consumen las Tasks 5 y 7.
- Estructura en disco que lee: `<root>/<serie>/exercises/<exercise-id>/starter.kt` + `Tests.kt` (la definida en la spec). Los ids de ejercicio son globales: duplicados entre series → error al arrancar.

- [ ] **Step 1: Escribir el test (falla)**

`server/src/test/kotlin/com/github/braiso_22/exercises/ExerciseRegistryTest.kt`:

```kotlin
package com.github.braiso_22.exercises

import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.writeText
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class ExerciseRegistryTest {

    private val root: Path = Files.createTempDirectory("exercises-test")

    @AfterTest
    fun cleanup() {
        root.toFile().deleteRecursively()
    }

    private fun writeExercise(series: String, id: String, starter: String = "fun f() {}", tests: String = "class T") {
        val dir = root.resolve(series).resolve("exercises").resolve(id)
        dir.createDirectories()
        dir.resolve("starter.kt").writeText(starter)
        dir.resolve("Tests.kt").writeText(tests)
    }

    @Test
    fun `loads exercises from series folders`() {
        writeExercise("serie-a", "sum", starter = "fun sum() = TODO()", tests = "class SumTest")
        writeExercise("serie-b", "flows", starter = "fun flows() = TODO()", tests = "class FlowsTest")

        val registry = ExerciseRegistry.load(root)

        assertEquals(2, registry.size)
        assertEquals("fun sum() = TODO()", registry.byId("sum")?.starterCode)
        assertEquals("class FlowsTest", registry.byId("flows")?.testCode)
        assertEquals("Tests.kt", registry.byId("sum")?.testFileName)
    }

    @Test
    fun `unknown id returns null`() {
        writeExercise("serie-a", "sum")
        assertNull(ExerciseRegistry.load(root).byId("nope"))
    }

    @Test
    fun `series without exercises folder are skipped`() {
        root.resolve("serie-sin-ejercicios").resolve("es").createDirectories()
        writeExercise("serie-a", "sum")
        assertEquals(1, ExerciseRegistry.load(root).size)
    }

    @Test
    fun `missing root yields empty registry`() {
        assertEquals(0, ExerciseRegistry.load(root.resolve("no-existe")).size)
    }

    @Test
    fun `duplicate exercise id across series fails`() {
        writeExercise("serie-a", "sum")
        writeExercise("serie-b", "sum")
        assertFailsWith<IllegalStateException> { ExerciseRegistry.load(root) }
    }

    @Test
    fun `exercise missing Tests kt fails`() {
        val dir = root.resolve("serie-a").resolve("exercises").resolve("roto")
        dir.createDirectories()
        dir.resolve("starter.kt").writeText("fun f() {}")
        assertFailsWith<IllegalStateException> { ExerciseRegistry.load(root) }
    }
}
```

- [ ] **Step 2: Ejecutar y verificar que falla**

Run: `./gradlew :server:test --tests 'com.github.braiso_22.exercises.ExerciseRegistryTest'`
Expected: FAIL — `Unresolved reference: ExerciseRegistry`.

- [ ] **Step 3: Implementar el registro**

`server/src/main/kotlin/com/github/braiso_22/exercises/ExerciseRegistry.kt`:

```kotlin
package com.github.braiso_22.exercises

import java.nio.file.Path
import kotlin.io.path.exists
import kotlin.io.path.isDirectory
import kotlin.io.path.listDirectoryEntries
import kotlin.io.path.name
import kotlin.io.path.readText

data class Exercise(
    val id: String,
    val starterCode: String,
    val testCode: String,
) {
    val testFileName: String = "Tests.kt"
}

class ExerciseRegistry private constructor(private val exercises: Map<String, Exercise>) {

    fun byId(id: String): Exercise? = exercises[id]

    val size: Int get() = exercises.size

    companion object {
        fun load(root: Path): ExerciseRegistry {
            if (!root.isDirectory()) return ExerciseRegistry(emptyMap())
            val found = mutableMapOf<String, Exercise>()
            for (series in root.listDirectoryEntries().filter { it.isDirectory() }) {
                val exercisesDir = series.resolve("exercises")
                if (!exercisesDir.isDirectory()) continue
                for (dir in exercisesDir.listDirectoryEntries().filter { it.isDirectory() }) {
                    val id = dir.name
                    val starter = dir.resolve("starter.kt")
                    val tests = dir.resolve("Tests.kt")
                    check(starter.exists()) { "Exercise '$id' is missing starter.kt" }
                    check(tests.exists()) { "Exercise '$id' is missing Tests.kt" }
                    check(id !in found) { "Duplicate exercise id '$id' (exercise ids are global)" }
                    found[id] = Exercise(id, starter.readText(), tests.readText())
                }
            }
            return ExerciseRegistry(found)
        }
    }
}
```

- [ ] **Step 4: Ejecutar y verificar que pasa**

Run: `./gradlew :server:test --tests 'com.github.braiso_22.exercises.ExerciseRegistryTest'`
Expected: PASS (6 tests).

- [ ] **Step 5: Commit**

```bash
git add server/src/main/kotlin/com/github/braiso_22/exercises/ server/src/test/kotlin/com/github/braiso_22/exercises/
git commit -m "feat(server): exercise registry loading starter and hidden tests from content dir"
```

---

### Task 3: Sanitizador de respuestas

El compiler-server devuelve dos formas relevantes: un **mapa de errores por fichero** (`{"File.kt": [{message, severity, interval...}], "Tests.kt": [...]}`) cuando hay errores de compilación, y resultados de tests en otro caso. Si el código del usuario no encaja con los tests ocultos (p. ej. nombre de función mal), los errores aparecen atribuidos a `Tests.kt` — un fichero que el widget no conoce y cuyo contenido no debe filtrarse. El sanitizador elimina esas entradas y las sustituye por un error amigable en el fichero del usuario.

**Files:**
- Create: `server/src/main/kotlin/com/github/braiso_22/playground/Sanitizer.kt`
- Test: `server/src/test/kotlin/com/github/braiso_22/playground/SanitizerTest.kt`

**Interfaces:**
- Produces: `fun sanitizeCompilerResponse(response: JsonElement, hiddenFileName: String): JsonElement`. Regla: si `response` es un objeto cuyos valores son todos arrays (forma "mapa de errores por fichero") y contiene `hiddenFileName`, se elimina esa clave; si su array contenía algún elemento con `"severity": "ERROR"`, se añade un error sintético al primer fichero restante (o a una clave `"File.kt"` creada si no queda ninguno). Cualquier otra forma pasa intacta. Lo consume la Task 5.
- Produces: `const val HIDDEN_TESTS_MISMATCH_MESSAGE` — el texto del error sintético.

- [ ] **Step 1: Escribir los tests (fallan)**

`server/src/test/kotlin/com/github/braiso_22/playground/SanitizerTest.kt`:

```kotlin
package com.github.braiso_22.playground

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SanitizerTest {

    private val json = Json

    @Test
    fun `removes hidden file errors and adds friendly error to user file`() {
        val response = json.parseToJsonElement(
            """
            {
              "File.kt": [],
              "Tests.kt": [
                {"interval": {"start": {"line": 3, "ch": 8}, "end": {"line": 3, "ch": 11}},
                 "message": "unresolved reference 'sum'", "severity": "ERROR"}
              ]
            }
            """
        )

        val result = sanitizeCompilerResponse(response, "Tests.kt").jsonObject

        assertFalse("Tests.kt" in result)
        val userErrors = result.getValue("File.kt").jsonArray
        assertEquals(1, userErrors.size)
        val error = userErrors[0].jsonObject
        assertEquals("ERROR", error.getValue("severity").jsonPrimitive.content)
        assertEquals(HIDDEN_TESTS_MISMATCH_MESSAGE, error.getValue("message").jsonPrimitive.content)
    }

    @Test
    fun `hidden file warnings are dropped silently`() {
        val response = json.parseToJsonElement(
            """
            {
              "File.kt": [],
              "Tests.kt": [{"message": "unused variable", "severity": "WARNING"}]
            }
            """
        )

        val result = sanitizeCompilerResponse(response, "Tests.kt").jsonObject

        assertFalse("Tests.kt" in result)
        assertTrue(result.getValue("File.kt").jsonArray.isEmpty())
    }

    @Test
    fun `user errors in other files are preserved`() {
        val response = json.parseToJsonElement(
            """
            {"File.kt": [{"message": "expecting a top level declaration", "severity": "ERROR"}]}
            """
        )

        val result = sanitizeCompilerResponse(response, "Tests.kt").jsonObject

        assertEquals(
            "expecting a top level declaration",
            result.getValue("File.kt").jsonArray[0].jsonObject.getValue("message").jsonPrimitive.content,
        )
    }

    @Test
    fun `test results shape passes through untouched`() {
        val response = json.parseToJsonElement(
            """
            {"testResults": {"SumTest": [{"methodName": "sums", "status": "OK"}]}, "text": ""}
            """
        )

        val result = sanitizeCompilerResponse(response, "Tests.kt")

        assertEquals(response, result)
    }

    @Test
    fun `non-object responses pass through untouched`() {
        val response = json.parseToJsonElement("""[{"anything": 1}]""")
        assertEquals(response, sanitizeCompilerResponse(response, "Tests.kt"))
    }
}
```

- [ ] **Step 2: Ejecutar y verificar que fallan**

Run: `./gradlew :server:test --tests 'com.github.braiso_22.playground.SanitizerTest'`
Expected: FAIL — `Unresolved reference: sanitizeCompilerResponse`.

- [ ] **Step 3: Implementar el sanitizador**

`server/src/main/kotlin/com/github/braiso_22/playground/Sanitizer.kt`:

```kotlin
package com.github.braiso_22.playground

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject

const val HIDDEN_TESTS_MISMATCH_MESSAGE =
    "Tu código no encaja con lo que esperan los tests: revisa el nombre y la firma exactos que pide el enunciado."

fun sanitizeCompilerResponse(response: JsonElement, hiddenFileName: String): JsonElement {
    if (response !is JsonObject) return response
    val isErrorsByFileMap = response.isNotEmpty() && response.values.all { it is JsonArray }
    if (!isErrorsByFileMap || hiddenFileName !in response) return response

    val hiddenErrors = response.getValue(hiddenFileName) as JsonArray
    val hiddenHasErrors = hiddenErrors.any {
        it is JsonObject && it["severity"]?.jsonPrimitive?.content == "ERROR"
    }

    val remaining = response.filterKeys { it != hiddenFileName }.toMutableMap()
    if (hiddenHasErrors) {
        val targetFile = remaining.keys.firstOrNull() ?: "File.kt"
        val syntheticError = buildJsonObject {
            putJsonObject("interval") {
                putJsonObject("start") { put("line", 0); put("ch", 0) }
                putJsonObject("end") { put("line", 0); put("ch", 1) }
            }
            put("message", HIDDEN_TESTS_MISMATCH_MESSAGE)
            put("severity", "ERROR")
            put("className", "red_wavy_line")
        }
        val existing = remaining[targetFile] as? JsonArray ?: JsonArray(emptyList())
        remaining[targetFile] = JsonArray(existing + syntheticError)
    }
    return JsonObject(remaining)
}
```

- [ ] **Step 4: Ejecutar y verificar que pasan**

Run: `./gradlew :server:test --tests 'com.github.braiso_22.playground.SanitizerTest'`
Expected: PASS (5 tests).

- [ ] **Step 5: Commit**

```bash
git add server/src/main/kotlin/com/github/braiso_22/playground/Sanitizer.kt server/src/test/kotlin/com/github/braiso_22/playground/SanitizerTest.kt
git commit -m "feat(server): sanitize compiler responses so hidden tests never leak"
```

---

### Task 4: Cliente HTTP hacia el compiler-server

**Files:**
- Create: `server/src/main/kotlin/com/github/braiso_22/playground/CompilerClient.kt`
- Test: `server/src/test/kotlin/com/github/braiso_22/playground/CompilerClientTest.kt`

**Interfaces:**
- Produces: `class CompilerClient(baseUrl: String, engine: HttpClientEngine = CIO.create())` con `suspend fun versions(): ProxiedResponse` (GET `{baseUrl}/versions`) y `suspend fun test(version: String?, body: String): ProxiedResponse` (POST `{baseUrl}/api/{version}/compiler/test`, o `{baseUrl}/api/compiler/test` si `version == null`); `data class ProxiedResponse(val status: Int, val body: String)`. Timeout de petición: 30 s. Lo consumen las Tasks 5, 6 y 7.

- [ ] **Step 1: Escribir los tests (fallan)**

`server/src/test/kotlin/com/github/braiso_22/playground/CompilerClientTest.kt`:

```kotlin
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
```

- [ ] **Step 2: Ejecutar y verificar que fallan**

Run: `./gradlew :server:test --tests 'com.github.braiso_22.playground.CompilerClientTest'`
Expected: FAIL — `Unresolved reference: CompilerClient`.

- [ ] **Step 3: Implementar el cliente**

`server/src/main/kotlin/com/github/braiso_22/playground/CompilerClient.kt`:

```kotlin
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
```

- [ ] **Step 4: Ejecutar y verificar que pasan**

Run: `./gradlew :server:test --tests 'com.github.braiso_22.playground.CompilerClientTest'`
Expected: PASS (4 tests).

- [ ] **Step 5: Commit**

```bash
git add server/src/main/kotlin/com/github/braiso_22/playground/CompilerClient.kt server/src/test/kotlin/com/github/braiso_22/playground/CompilerClientTest.kt
git commit -m "feat(server): http client towards kotlin-compiler-server with timeout"
```

---

### Task 5: Rutas del playground con inyección de tests ocultos

**Files:**
- Create: `server/src/main/kotlin/com/github/braiso_22/playground/ConcurrencyGate.kt`
- Create: `server/src/main/kotlin/com/github/braiso_22/playground/PlaygroundRoutes.kt`
- Test: `server/src/test/kotlin/com/github/braiso_22/playground/PlaygroundRoutesTest.kt`

**Interfaces:**
- Consumes: `ExerciseRegistry`/`Exercise` (Task 2), `sanitizeCompilerResponse` (Task 3), `CompilerClient`/`ProxiedResponse` (Task 4), `AppConfig` (Task 1).
- Produces:
  - `class ConcurrencyGate(permits: Int, acquireTimeoutMs: Long)` con `suspend fun <T> withPermit(block: suspend () -> T): T?` (null = cola llena/timeout de espera).
  - `fun Route.playgroundRoutes(registry: ExerciseRegistry, client: CompilerClient, config: AppConfig, gate: ConcurrencyGate)` que monta: `GET /playground/{exerciseId}/versions`, `POST /playground/{exerciseId}/api/{version}/compiler/test` y `POST /playground/{exerciseId}/api/compiler/test`. Lo consume la Task 6.
- Comportamiento del POST: 404 si el ejercicio no existe; 413 si el body supera `config.maxCodeBytes`; 400 si el body no es JSON objeto; añade `{name: "Tests.kt", text: <testCode>}` al array `files`; 503 (gate) si no hay hueco; 504 si upstream supera el timeout; si no, reenvía el status y el body saneado del upstream.

- [ ] **Step 1: Escribir los tests (fallan)**

`server/src/test/kotlin/com/github/braiso_22/playground/PlaygroundRoutesTest.kt`:

```kotlin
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
}
```

- [ ] **Step 2: Ejecutar y verificar que fallan**

Run: `./gradlew :server:test --tests 'com.github.braiso_22.playground.PlaygroundRoutesTest'`
Expected: FAIL — `Unresolved reference: playgroundRoutes` / `ConcurrencyGate`.

- [ ] **Step 3: Implementar el gate de concurrencia**

`server/src/main/kotlin/com/github/braiso_22/playground/ConcurrencyGate.kt`:

```kotlin
package com.github.braiso_22.playground

import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.withTimeoutOrNull

class ConcurrencyGate(permits: Int, private val acquireTimeoutMs: Long) {
    private val semaphore = Semaphore(permits)

    suspend fun <T> withPermit(block: suspend () -> T): T? {
        withTimeoutOrNull(acquireTimeoutMs) { semaphore.acquire() } ?: return null
        try {
            return block()
        } finally {
            semaphore.release()
        }
    }
}
```

- [ ] **Step 4: Implementar las rutas**

`server/src/main/kotlin/com/github/braiso_22/playground/PlaygroundRoutes.kt`:

```kotlin
package com.github.braiso_22.playground

import com.github.braiso_22.AppConfig
import com.github.braiso_22.exercises.Exercise
import com.github.braiso_22.exercises.ExerciseRegistry
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receiveText
import io.ktor.server.response.respondText
import io.ktor.server.routing.Route
import io.ktor.server.routing.RoutingContext
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route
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
        get("/versions") {
            val response = client.versions()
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
            when (cause) {
                is HttpRequestTimeoutException ->
                    call.respondText("Execution timed out", status = HttpStatusCode.GatewayTimeout)
                else ->
                    call.respondText("Execution service unavailable", status = HttpStatusCode.ServiceUnavailable)
            }
        },
    )
}
```

- [ ] **Step 5: Ejecutar y verificar que pasan**

Run: `./gradlew :server:test --tests 'com.github.braiso_22.playground.PlaygroundRoutesTest'`
Expected: PASS (6 tests).

- [ ] **Step 6: Commit**

```bash
git add server/src/main/kotlin/com/github/braiso_22/playground/ server/src/test/kotlin/com/github/braiso_22/playground/
git commit -m "feat(server): playground proxy routes injecting hidden tests per exercise"
```

---

### Task 6: Módulo de aplicación con anti-abuso y CORS

**Files:**
- Modify: `server/src/main/kotlin/com/github/braiso_22/Application.kt` (reemplazo completo)
- Modify: `server/src/test/kotlin/com/github/braiso_22/ApplicationTest.kt` (reemplazo completo)

**Interfaces:**
- Consumes: todo lo anterior.
- Produces: `fun Application.module(config: AppConfig = AppConfig.fromEnv(), compilerClient: CompilerClient = CompilerClient(config.compilerServerUrl))` — instala CORS (hosts de `config.allowedHosts`, métodos GET/POST, header Content-Type) y RateLimit (`config.rateLimitPerMinute` por IP y minuto sobre las rutas del playground), monta `GET /health` y las rutas de la Task 5; `fun main()` que arranca Netty en `config.port`. Lo consume la Task 7 y el Plan C.

- [ ] **Step 1: Escribir los tests (fallan)**

`server/src/test/kotlin/com/github/braiso_22/ApplicationTest.kt` (reemplaza el existente del "hello Ktor"):

```kotlin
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

        val response = options("/playground/sum/api/compiler/test") {
            header(HttpHeaders.Origin, "http://localhost:8080")
            header(HttpHeaders.AccessControlRequestMethod, "POST")
        }

        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals("http://localhost:8080", response.headers[HttpHeaders.AccessControlAllowOrigin])
    }
}
```

- [ ] **Step 2: Ejecutar y verificar que fallan**

Run: `./gradlew :server:test --tests 'com.github.braiso_22.ApplicationTest'`
Expected: FAIL — `module` no acepta esos parámetros todavía.

- [ ] **Step 3: Implementar el módulo**

`server/src/main/kotlin/com/github/braiso_22/Application.kt` (reemplazo completo):

```kotlin
package com.github.braiso_22

import com.github.braiso_22.exercises.ExerciseRegistry
import com.github.braiso_22.playground.CompilerClient
import com.github.braiso_22.playground.ConcurrencyGate
import com.github.braiso_22.playground.playgroundRoutes
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.server.application.Application
import io.ktor.server.application.install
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
```

- [ ] **Step 4: Ejecutar y verificar que pasan (toda la suite)**

Run: `./gradlew :server:test`
Expected: PASS — los 4 tests nuevos más los 23 de tasks anteriores (27 en total).

- [ ] **Step 5: Commit**

```bash
git add server/src/main/kotlin/com/github/braiso_22/Application.kt server/src/test/kotlin/com/github/braiso_22/ApplicationTest.kt
git commit -m "feat(server): application module with CORS, per-IP rate limit and concurrency gate"
```

---

### Task 7: Ejercicio demo, Docker Compose y documentación

**Files:**
- Create: `content/articles/playground-demo/exercises/sum/starter.kt`
- Create: `content/articles/playground-demo/exercises/sum/Tests.kt`
- Create: `docker-compose.yml`
- Modify: `README.md` (sección del server)

**Interfaces:**
- Consumes: la estructura de disco de la Task 2 (por eso el ejercicio vive en `content/articles/<serie>/exercises/<id>/`).
- Produces: el ejercicio `sum` usable para la verificación manual y el Plan C; servicio Docker `compiler-server` accesible en `http://localhost:8082`. Nota: la carpeta `playground-demo` no tiene `series.json` ni páginas, así que **no aparece en la web** (los globs de Astro la ignoran).

- [ ] **Step 1: Crear el ejercicio demo**

`content/articles/playground-demo/exercises/sum/starter.kt`:

```kotlin
fun sum(a: Int, b: Int): Int = TODO("Implementa la suma")
```

`content/articles/playground-demo/exercises/sum/Tests.kt`:

```kotlin
import org.junit.Assert
import org.junit.Test

class SumTest {
    @Test
    fun sumsPositives() {
        Assert.assertEquals(5, sum(2, 3))
    }

    @Test
    fun sumsNegatives() {
        Assert.assertEquals(-5, sum(-2, -3))
    }
}
```

- [ ] **Step 2: Crear docker-compose.yml**

`docker-compose.yml` (raíz del repo):

```yaml
services:
  compiler-server:
    image: prendota/kotlin-compiler-server:latest
    platform: linux/amd64
    ports:
      - "8082:8080"
    mem_limit: 4g
    cpus: 2
    pids_limit: 512
    restart: unless-stopped
```

Notas:
- Se usa la imagen pública del fork (`prendota/kotlin-compiler-server`). Si su versión de Kotlin se queda corta, el plan de mejora es construir la imagen desde el repo oficial de JetBrains (`git clone https://github.com/JetBrains/kotlin-compiler-server && ./docker-image-build.sh`) y cambiar `image:` por la etiqueta local — no cambia nada más del diseño.
- Exponer `8082` al host es **solo para desarrollo** (el proxy Ktor corre fuera de Docker con `gradlew run`). El requisito de la spec de que el compiler-server viva en una red interna solo accesible desde Ktor se cumple en el Plan C, cuando el compose completo meta también al server y a los estáticos y este servicio pierda la sección `ports`.

- [ ] **Step 3: Verificar que el compiler-server arranca y responde**

Run: `docker compose up -d compiler-server && sleep 60 && curl -s http://localhost:8082/versions`
Expected: JSON con al menos una versión de Kotlin (p. ej. `[{"version":"..."...}]`). La primera vez tarda: descarga la imagen (~2 GB) y el servidor calienta al arrancar. Si `curl` devuelve vacío, esperar 30 s más y reintentar.

- [ ] **Step 4: Verificación manual del proxy completo**

Run (terminal 1): `CONTENT_DIR=content/articles ./gradlew :server:run`
Expected: log `Loaded 1 exercises from content/articles`.

Run (terminal 2, solución correcta):

```bash
curl -s -X POST http://localhost:8081/playground/sum/api/compiler/test \
  -H 'Content-Type: application/json' \
  -d '{"args":"","files":[{"name":"File.kt","text":"fun sum(a: Int, b: Int): Int = a + b"}],"confType":"junit"}'
```

Expected: JSON con resultados de tests donde ambos métodos (`sumsPositives`, `sumsNegatives`) aparecen con status `OK`, y **sin rastro** del texto de `Tests.kt`.

Run (terminal 2, solución incorrecta):

```bash
curl -s -X POST http://localhost:8081/playground/sum/api/compiler/test \
  -H 'Content-Type: application/json' \
  -d '{"args":"","files":[{"name":"File.kt","text":"fun sum(a: Int, b: Int): Int = a - b"}],"confType":"junit"}'
```

Expected: al menos un test con status `FAIL` y su mensaje de aserción (expected/actual).

Run (terminal 2, firma equivocada — activa la sanitización):

```bash
curl -s -X POST http://localhost:8081/playground/sum/api/compiler/test \
  -H 'Content-Type: application/json' \
  -d '{"args":"","files":[{"name":"File.kt","text":"fun suma(a: Int, b: Int): Int = a + b"}],"confType":"junit"}'
```

Expected: errores solo bajo `File.kt` (nada de `Tests.kt`), incluyendo el mensaje amigable "Tu código no encaja con lo que esperan los tests...".

- [ ] **Step 5: Documentar en el README**

En `README.md`, reemplazar el bullet del server (`- Server: ./gradlew :server:run`) por:

```markdown
- Server (playground execution proxy):
  1. Start the Kotlin compiler sandbox: `docker compose up -d compiler-server`
  2. Run the proxy: `./gradlew :server:run` (port 8081; see `AppConfig` for env vars)
```

- [ ] **Step 6: Commit**

```bash
git add content/articles/playground-demo/ docker-compose.yml README.md
git commit -m "feat(server): demo exercise, dockerized compiler-server and run docs"
```

---

### Task 8: Test de integración contra el compiler-server real

**Files:**
- Create: `server/src/test/kotlin/com/github/braiso_22/CompilerIntegrationTest.kt`

**Interfaces:**
- Consumes: `module(config, compilerClient)` de la Task 6 y el servicio Docker de la Task 7.
- Produces: verificación reproducible de los tres flujos (pasa / falla / no compila) que el Plan C dará por buenos. Solo corre con `COMPILER_INTEGRATION=true` y el contenedor levantado.

- [ ] **Step 1: Escribir el test de integración**

`server/src/test/kotlin/com/github/braiso_22/CompilerIntegrationTest.kt`:

```kotlin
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
```

- [ ] **Step 2: Ejecutar sin el flag y verificar que se salta**

Run: `./gradlew :server:test --tests 'com.github.braiso_22.CompilerIntegrationTest'`
Expected: PASS (3 tests que imprimen SKIPPED, sin llamadas de red).

- [ ] **Step 3: Ejecutar contra el contenedor real**

Run: `docker compose up -d compiler-server && COMPILER_INTEGRATION=true ./gradlew :server:test --tests 'com.github.braiso_22.CompilerIntegrationTest' --rerun`
Expected: PASS (3 tests reales). Si la forma del JSON del compiler-server no coincide con lo asumido por el sanitizador (Task 3), ESTE es el punto donde se detecta: ajustar los fixtures de `SanitizerTest` a la forma real observada y re-ejecutar — el diseño schema-agnóstico limita el ajuste a ese fichero.

- [ ] **Step 4: Suite completa y commit**

Run: `./gradlew :server:test`
Expected: PASS completo.

```bash
git add server/src/test/kotlin/com/github/braiso_22/CompilerIntegrationTest.kt
git commit -m "test(server): gated integration tests against real kotlin-compiler-server"
```
