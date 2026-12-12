package com.kyovo.factory.pilot.application.health

import com.kyovo.factory.pilot.domain.model.health.HealthStatus
import com.kyovo.factory.pilot.domain.port.secondary.HealthProbe
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class CheckHealthServiceTest {
    @Test
    fun `given a probe reporting down when checking health then the status is down`() {
        // Given
        val checkHealth = CheckHealthService(HealthProbe { HealthStatus.DOWN })

        // When
        val status = checkHealth.execute()

        // Then
        assertThat(status).isEqualTo(HealthStatus.DOWN)
    }
}
