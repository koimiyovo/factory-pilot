package com.kyovo.factory.pilot.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.verify.assertFalse
import org.junit.jupiter.api.Test

class CodingConventionsTest {
    private val allCode = Konsist.scopeFromProject()

    @Test
    fun `when inspecting every function then each one has a block body`() {
        // When
        val functions = allCode.functions(includeNested = true, includeLocal = true)

        // Then
        functions.assertFalse { it.hasExpressionBody }
    }

    @Test
    fun `when inspecting every parameter then none has a default value`() {
        // When
        val functionParameters = allCode.functions(includeNested = true, includeLocal = true).flatMap { it.parameters }
        val constructorParameters = allCode.classes(includeNested = true).flatMap { it.constructors }.flatMap { it.parameters }

        // Then
        (functionParameters + constructorParameters).assertFalse { it.hasDefaultValue() }
    }

    @Test
    fun `when inspecting every file then none contains a comment other than the given when then markers`() {
        // When
        val files = allCode.files

        // Then
        files.assertFalse { file -> file.text.lines().any { line -> isForbiddenComment(line) } }
    }

    @Test
    fun `when inspecting every file then none uses the not null assertion operator`() {
        // When
        val files = allCode.files.filterNot { it.path.contains("/architecture-tests/") }

        // Then
        files.assertFalse { it.text.contains("!!") }
    }

    private fun isForbiddenComment(line: String): Boolean {
        val trimmed = line.trim()
        val isComment = trimmed.startsWith("//") || trimmed.startsWith("/*") || trimmed.startsWith("*")
        val isTestMarker = trimmed in setOf("// Given", "// When", "// Then")
        return isComment && !isTestMarker
    }
}
