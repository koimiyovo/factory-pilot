package com.kyovo.factory.pilot.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.architecture.KoArchitectureCreator.assertArchitecture
import com.lemonappdev.konsist.api.architecture.Layer
import org.junit.jupiter.api.Test

class LayeringTest {
    @Test
    fun `when inspecting the production code then each layer depends only on the layers inside it`() {
        // Given
        val domain = Layer("Domain", "com.kyovo.factory.pilot.domain..")
        val application = Layer("Application", "com.kyovo.factory.pilot.application..")
        val infrastructure = Layer("Infrastructure", "com.kyovo.factory.pilot.infrastructure..")
        val app = Layer("App", "com.kyovo.factory.pilot.app..")

        // When
        val productionCode = Konsist.scopeFromProduction()

        // Then
        productionCode.assertArchitecture {
            domain.dependsOnNothing()
            application.dependsOn(domain)
            infrastructure.dependsOn(application, domain)
            app.dependsOn(infrastructure, application, domain)
        }
    }

    @Test
    fun `when inspecting the domain then it imports no framework`() {
        // When
        val domainFiles = Konsist
            .scopeFromProduction()
            .files
            .filter { it.packagee?.name?.startsWith("com.kyovo.factory.pilot.domain") == true }

        // Then
        domainFiles.forEach { file ->
            val frameworkImports = file.imports.filter { it.name.startsWith("io.ktor") || it.name.startsWith("kotlinx.serialization") }
            assert(frameworkImports.isEmpty()) { "${file.path} imports a framework: ${frameworkImports.map { it.name }}" }
        }
    }
}
