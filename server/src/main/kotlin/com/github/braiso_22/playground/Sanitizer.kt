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
