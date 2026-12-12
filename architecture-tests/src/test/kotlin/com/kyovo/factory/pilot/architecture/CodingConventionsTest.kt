package com.kyovo.factory.pilot.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.declaration.KoFunctionDeclaration
import com.lemonappdev.konsist.api.verify.assertFalse
import com.lemonappdev.konsist.api.verify.assertTrue
import org.junit.jupiter.api.Test

class CodingConventionsTest {
    private val allCode = Konsist.scopeFromProject()

    @Test
    fun `when inspecting every function then each one has a block body`() {
        // When
        val functions = allCode.functions(includeNested = true, includeLocal = true)

        // Then
        functions.assertFalse(
            additionalMessage = "Rule block-bodies: write a block body with an explicit return.",
        ) { it.hasExpressionBody }
    }

    @Test
    fun `when inspecting every parameter then none has a default value`() {
        // When
        val functionParameters = allCode.functions(includeNested = true, includeLocal = true).flatMap { it.parameters }
        val constructorParameters = allCode.classes(includeNested = true).flatMap { it.constructors }.flatMap { it.parameters }

        // Then
        (functionParameters + constructorParameters).assertFalse(
            additionalMessage = "Rule no-default-parameters: pass every argument explicitly, or write a second function.",
        ) {
            it.hasDefaultValue()
        }
    }

    @Test
    fun `when inspecting every file then none contains a comment other than the test markers and the justified why comments`() {
        // When
        val files = allCode.files

        // Then
        files.assertFalse(
            additionalMessage = "Rule no-comments: rename or extract; only a one-line // Why: comment is allowed.",
        ) { file ->
            file.text.lines().any { line -> isForbiddenComment(line) }
        }
    }

    @Test
    fun `when inspecting every file then none uses the not null assertion operator`() {
        // When
        val files = allCode.files.filterNot { it.path.contains("/architecture-tests/") }

        // Then
        files.assertFalse(
            additionalMessage = "Rule no-not-null-assertion: handle absence with ?., ?: or when.",
        ) { it.text.contains("!!") }
    }

    @Test
    fun `when inspecting every file then each one declares at most one top level class or object`() {
        // When
        val files = allCode.files

        // Then
        files.assertTrue(
            additionalMessage = "Rule one-class-per-file: move each top-level type to its own file named after it.",
        ) { file ->
            val classes = file.classes(includeNested = false).size
            val interfaces = file.interfaces(includeNested = false).size
            val objects = file.objects(includeNested = false).size
            val topLevelTypes = classes + interfaces + objects
            topLevelTypes <= 1
        }
    }

    @Test
    fun `when inspecting every file and class then each function is declared after the first function that calls it`() {
        // When
        val topLevelUnits = allCode.files.map { it.functions(includeNested = false, includeLocal = false) }
        val classUnits = allCode.classes(includeNested = true).map { it.functions(includeNested = false, includeLocal = false) }
        val objectUnits = allCode.objects(includeNested = true).map { it.functions(includeNested = false, includeLocal = false) }

        // Then
        (topLevelUnits + classUnits + objectUnits).flatMap {
            calledBeforeTheirFirstCaller(it)
        }.assertFalse(
            strict = false,
            additionalMessage = "Rule read-like-a-book: move each listed function below the first function that calls it.",
        ) {
            true
        }
    }

    private fun isForbiddenComment(line: String): Boolean {
        val trimmed = line.trim()
        val isComment = trimmed.startsWith("//") || trimmed.startsWith("/*") || trimmed.startsWith("*")
        val isTestMarker = trimmed in setOf("// Given", "// When", "// Then")
        val isJustification = trimmed.startsWith("// Why: ")
        return isComment && !isTestMarker && !isJustification
    }

    private fun calledBeforeTheirFirstCaller(functions: List<KoFunctionDeclaration>): List<KoFunctionDeclaration> {
        val ordered = functions.sortedBy { lineOf(it) }
        return ordered.filterIndexed { index, function ->
            val call = Regex("(?<![.\\w])${Regex.escape(function.name)}\\(")
            val firstCaller = ordered.indexOfFirst { it !== function && call.containsMatchIn(bodyOf(it)) }
            firstCaller > index
        }
    }

    private fun lineOf(function: KoFunctionDeclaration): Int {
        return function.location.split(":").dropLast(1).last().toInt()
    }

    private fun bodyOf(function: KoFunctionDeclaration): String {
        return function.text.substringAfter("(")
    }
}
