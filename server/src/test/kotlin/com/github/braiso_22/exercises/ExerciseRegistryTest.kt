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
