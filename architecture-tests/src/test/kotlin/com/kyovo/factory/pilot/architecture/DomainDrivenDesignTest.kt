package com.kyovo.factory.pilot.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.declaration.KoClassDeclaration
import com.lemonappdev.konsist.api.declaration.type.KoTypeDeclaration
import com.lemonappdev.konsist.api.ext.list.withNameEndingWith
import com.lemonappdev.konsist.api.verify.assertFalse
import com.lemonappdev.konsist.api.verify.assertTrue
import org.junit.jupiter.api.Test

class DomainDrivenDesignTest {
    private val productionCode = Konsist.scopeFromProduction()
    private val useCases = productionCode.interfaces().filter { it.resideInPackage("$BASE_PACKAGE.domain.port.primary..") }
    private val secondaryPorts = productionCode.interfaces().filter { it.resideInPackage("$BASE_PACKAGE.domain.port.secondary..") }

    @Test
    fun `when inspecting the domain then every file lives in the model or in a primary or secondary port package`() {
        // When
        val domainFiles = productionCode.files.filter { it.packagee?.name?.startsWith("$BASE_PACKAGE.domain") == true }

        // Then
        domainFiles.assertTrue(
            additionalMessage = "Skill hexagonal-architecture: domain code lives in model, port.primary or port.secondary.",
        ) { file ->
            val packageName = file.packagee?.name.orEmpty()
            allowedDomainPackages.any { packageName == it || packageName.startsWith("$it.") }
        }
    }

    @Test
    fun `when inspecting the primary ports then each interface is a use case with a single execute function`() {
        // Then
        useCases.assertTrue(
            additionalMessage = "Skill hexagonal-architecture: a primary port is an XxxUseCase with a single execute function.",
        ) { useCase ->
            useCase.name.endsWith("UseCase") && useCase.functions().map { it.name } == listOf("execute")
        }
    }

    @Test
    fun `when inspecting the primary ports then every other type is a command or a query`() {
        // When
        val portTypes = productionCode.classes().filter { it.resideInPackage("$BASE_PACKAGE.domain.port.primary..") }

        // Then
        portTypes.assertTrue(
            strict = false,
            additionalMessage = "Skill hexagonal-architecture: besides use cases, primary ports hold only Commands and Queries.",
        ) {
            it.name.endsWith("Command") ||
                it.name.endsWith("Query")
        }
    }

    @Test
    fun `when inspecting every use case then the application implements it in a service with the matching name`() {
        // When
        val services = productionCode.classes().filter { it.resideInPackage("$BASE_PACKAGE.application..") }

        // Then
        useCases.assertTrue(
            additionalMessage = "Skill hexagonal-architecture: implement each XxxUseCase in an XxxService in application.",
        ) { useCase ->
            val serviceName = useCase.name.removeSuffix("UseCase") + "Service"
            services.any { it.name == serviceName && it.hasParentWithName(useCase.name) }
        }
    }

    @Test
    fun `when inspecting every service then it lives in the application and implements a use case`() {
        // When
        val services = productionCode.classes().withNameEndingWith("Service")

        // Then
        services.assertTrue(
            additionalMessage = "Skill hexagonal-architecture: an XxxService lives in application and implements XxxUseCase.",
        ) { service ->
            val useCaseName = service.name.removeSuffix("Service") + "UseCase"
            service.resideInPackage("$BASE_PACKAGE.application..") && service.hasParentWithName(useCaseName)
        }
    }

    @Test
    fun `when inspecting every secondary port implementation then it is an adapter in an infrastructure module`() {
        // When
        val portNames = secondaryPorts.map { it.name }
        val adapters = productionCode.classes().filter { adapter -> portNames.any { adapter.hasParentWithName(it) } }

        // Then
        adapters.assertTrue(
            strict = false,
            additionalMessage = "Skill hexagonal-architecture: secondary ports are implemented in an infrastructure-* module.",
        ) {
            it.resideInPackage("$BASE_PACKAGE.infrastructure..")
        }
    }

    @Test
    fun `when inspecting the domain types then only value objects hold primitive values`() {
        // When
        val domainTypes = productionCode.classes().filter { it.resideInPackage("$BASE_PACKAGE.domain..") && !isPrimitiveHolder(it) }
        val properties = domainTypes.flatMap { it.properties(includeNested = false) }

        // Then
        properties.assertFalse(
            strict = false,
            additionalMessage = "Skill domain-driven-design: wrap primitive values in a @JvmInline value class value object.",
        ) {
            isPrimitive(it.type)
        }
    }

    @Test
    fun `when inspecting the port signatures then they use value objects rather than primitive values`() {
        // When
        val functions = (useCases + secondaryPorts).flatMap { it.functions() }

        // Then
        functions.assertFalse(
            additionalMessage = "Skill domain-driven-design: port signatures use value objects, not primitive values.",
        ) { function ->
            val parameterTypes = function.parameters.map { it.type }
            (parameterTypes + listOfNotNull(function.returnType)).any { isPrimitive(it) }
        }
    }

    private fun isPrimitiveHolder(type: KoClassDeclaration): Boolean {
        return type.hasValueModifier || type.hasEnumModifier || type.name.endsWith("Exception")
    }

    private fun isPrimitive(type: KoTypeDeclaration?): Boolean {
        val tokens = type?.text.orEmpty().split(Regex("[^A-Za-z0-9_]+"))
        return tokens.any { it in primitiveTypes }
    }

    private companion object {
        const val BASE_PACKAGE = "com.kyovo.factory.pilot"
        val allowedDomainPackages =
            listOf("$BASE_PACKAGE.domain.model", "$BASE_PACKAGE.domain.port.primary", "$BASE_PACKAGE.domain.port.secondary")
        val primitiveTypes = setOf(
            "String",
            "Int",
            "Long",
            "Short",
            "Byte",
            "Double",
            "Float",
            "Char",
            "UInt",
            "ULong",
            "UUID",
            "Instant",
            "LocalDate",
            "LocalDateTime",
            "OffsetDateTime",
            "ZonedDateTime",
            "BigDecimal",
            "BigInteger",
        )
    }
}
