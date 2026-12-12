package com.kyovo.factory.pilot.application

import com.kyovo.factory.pilot.application.port.HealthProbe
import com.kyovo.factory.pilot.domain.HealthStatus
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class CheckHealthTest {
    @Test
    fun `given a probe reporting down when checking health then the status is down`() {
        // Given
        val checkHealth = CheckHealth(HealthProbe { HealthStatus.DOWN })

        // When
        val status = checkHealth.execute()

        // Then
        assertThat(status).isEqualTo(HealthStatus.DOWN)
    }
}
