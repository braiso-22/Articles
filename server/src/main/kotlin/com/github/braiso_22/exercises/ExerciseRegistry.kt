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
