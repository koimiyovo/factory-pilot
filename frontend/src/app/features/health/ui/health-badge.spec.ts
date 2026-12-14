import { render, screen } from '@testing-library/angular';
import { of } from 'rxjs';
import { HealthGateway } from '../application/health-gateway';
import { HealthStatus } from '../domain/health-status';
import { HealthBadge } from './health-badge';

describe('HealthBadge', () => {
  it('given the service is up when the badge renders then it says the service is up', async () => {
    // Given
    const gateway = gatewayReporting('UP');

    // When
    await render(HealthBadge, { providers: [{ provide: HealthGateway, useValue: gateway }] });

    // Then
    expect(screen.getByRole('status').textContent).toBe('Service up');
  });

  it('given the service is down when the badge renders then it says the service is down', async () => {
    // Given
    const gateway = gatewayReporting('DOWN');

    // When
    await render(HealthBadge, { providers: [{ provide: HealthGateway, useValue: gateway }] });

    // Then
    expect(screen.getByRole('status').textContent).toBe('Service down');
  });
});

function gatewayReporting(status: HealthStatus): HealthGateway {
  return {
    currentStatus: () => {
      return of(status);
    },
  };
}
