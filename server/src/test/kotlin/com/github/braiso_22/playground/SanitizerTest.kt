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
