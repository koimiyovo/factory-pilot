package com.kyovo.factory.pilot.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.architecture.KoArchitectureCreator.assertArchitecture
import com.lemonappdev.konsist.api.architecture.Layer
import com.lemonappdev.konsist.api.verify.assertFalse
import org.junit.jupiter.api.Test

class LayeringTest {
    private val productionCode = Konsist.scopeFromProduction()

    @Test
    fun `when inspecting the production code then each module depends only on the modules it is allowed to see`() {
        // Given
        val domain = Layer("Domain", "$BASE_PACKAGE.domain..")
        val application = Layer("Application", "$BASE_PACKAGE.application..")
        val infrastructure = Layer("Infrastructure", "$BASE_PACKAGE.infrastructure..")
        val main = Layer("Main", "$BASE_PACKAGE.main..")

        // Then
        productionCode.assertArchitecture {
            domain.dependsOnNothing()
            application.dependsOn(domain)
            infrastructure.dependsOn(domain)
            main.dependsOn(infrastructure, application, domain)
        }
    }

    @Test
    fun `when inspecting an infrastructure module then it imports no other infrastructure module`() {
        // When
        val infrastructureFiles = productionCode.files.filter { it.packagee?.name?.startsWith("$BASE_PACKAGE.infrastructure.") == true }

        // Then
        infrastructureFiles.assertFalse(
            additionalMessage = "Rule architecture-boundaries: an infrastructure-* module depends on domain only.",
        ) { file ->
            val ownModule = file.packagee?.name.orEmpty().split(".").take(INFRASTRUCTURE_MODULE_DEPTH).joinToString(".")
            file.imports.any { it.name.startsWith("$BASE_PACKAGE.infrastructure.") && !it.name.startsWith("$ownModule.") }
        }
    }

    @Test
    fun `when inspecting the domain and the application then they import no framework`() {
        // When
        val innerFiles = productionCode.files.filter { file ->
            val packageName = file.packagee?.name.orEmpty()
            packageName.startsWith("$BASE_PACKAGE.domain") || packageName.startsWith("$BASE_PACKAGE.application")
        }

        // Then
        innerFiles.assertFalse(
            additionalMessage = "Rule architecture-boundaries: domain and application import no framework.",
        ) { file ->
            file.imports.any { import -> frameworkPackages.any { import.name.startsWith(it) } }
        }
    }

    private companion object {
        const val BASE_PACKAGE = "com.kyovo.factory.pilot"
        const val INFRASTRUCTURE_MODULE_DEPTH = 5
        val frameworkPackages =
            listOf("io.ktor", "org.springframework", "kotlinx.serialization", "tools.jackson", "com.fasterxml.jackson", "jakarta.")
    }
}
